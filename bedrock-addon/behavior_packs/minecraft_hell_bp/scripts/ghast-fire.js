import { Direction, EntityDamageCause, system, world } from "@minecraft/server";
import { GHAST_TYPE } from "./ghasts.js";

const FIREBALL = "minecraft:fireball";
const directions = {
  [Direction.Down]: { x: 0, y: -1, z: 0 },
  [Direction.Up]: { x: 0, y: 1, z: 0 },
  [Direction.North]: { x: 0, y: 0, z: -1 },
  [Direction.South]: { x: 0, y: 0, z: 1 },
  [Direction.West]: { x: -1, y: 0, z: 0 },
  [Direction.East]: { x: 1, y: 0, z: 0 }
};

function isGhast(entity) {
  return entity?.typeId === GHAST_TYPE;
}

function isGhastFireball(entity) {
  return entity?.typeId === FIREBALL &&
    isGhast(entity.getComponent("minecraft:projectile")?.owner);
}

export function createGhastFireRules(subscribe, difficultyMultiplier, log) {
  const projectiles = new Map();
  let placedLava = 0;

  subscribe(world.afterEvents.entitySpawn, ({ entity }) => {
    if (entity.typeId === FIREBALL) {
      projectiles.set(entity.id, { entity, expires: system.currentTick + 240 });
    }
  }, "ghastFireballSpawn");

  subscribe(world.beforeEvents.explosion, (event) => {
    try {
      if (isGhast(event.source) || isGhastFireball(event.source)) event.cancel = true;
    } catch (error) {
      log(`Ghast explosion check failed: ${error}`);
    }
  }, "ghastExplosion");

  subscribe(world.beforeEvents.entityHurt, (event) => {
    const { cause, damagingEntity, damagingProjectile } = event.damageSource;
    if (cause !== EntityDamageCause.projectile) return;
    try {
      if (!isGhast(damagingEntity) && !isGhastFireball(damagingProjectile)) return;
      const target = event.hurtEntity;
      const multiplier = difficultyMultiplier();
      event.damage = 8 * multiplier;
      system.run(() => {
        if (target.isValid) target.setOnFire(Math.ceil(8 * multiplier));
      });
    } catch (error) {
      log(`Ghast fireball hit failed: ${error}`);
    }
  }, "ghastFireballDamage");

  subscribe(world.afterEvents.projectileHitBlock, (event) => {
    try {
      if (!world.gameRules.mobGriefing || event.projectile.typeId !== FIREBALL ||
          (!isGhast(event.source) && !isGhastFireball(event.projectile))) return;
      const { block, face } = event.getBlockHit();
      const offset = directions[face];
      if (!offset) return;
      const { x, y, z } = block.location;
      const destination = event.dimension.getBlock({
        x: x + offset.x,
        y: y + offset.y,
        z: z + offset.z
      });
      if (destination?.isAir) {
        destination.setType("minecraft:lava");
        placedLava += 1;
      }
    } catch (error) {
      log(`Ghast lava impact failed: ${error}`);
    }
  }, "ghastLavaImpact");

  return {
    get placedLava() { return placedLava; },
    tick() {
      for (const [id, { entity, expires }] of projectiles) {
        if (!entity.isValid || system.currentTick >= expires) {
          projectiles.delete(id);
          continue;
        }
        try {
          if (isGhastFireball(entity)) {
            entity.dimension.spawnParticle("minecraft:lava_particle", entity.location);
          }
        } catch {
          // The projectile may unload between checking validity and spawning particles.
          projectiles.delete(id);
        }
      }
    }
  };
}
