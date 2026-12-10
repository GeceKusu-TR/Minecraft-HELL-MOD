import { Difficulty, EntityDamageCause, GameMode, world } from "@minecraft/server";

const ANIMAL_TYPES = new Set([
  "minecraft:chicken", "minecraft:cow", "minecraft:donkey", "minecraft:fox",
  "minecraft:goat", "minecraft:horse", "minecraft:llama", "minecraft:mooshroom",
  "minecraft:mule", "minecraft:ocelot", "minecraft:panda", "minecraft:parrot",
  "minecraft:pig", "minecraft:polar_bear", "minecraft:rabbit", "minecraft:sheep",
  "minecraft:sniffer", "minecraft:trader_llama", "minecraft:turtle", "minecraft:wolf"
]);
const SKELETON_TYPES = new Set([
  "minecraft:skeleton", "minecraft:stray", "minecraft:wither_skeleton"
]);
const LEADER_TAG = "minecraftmod_skeleton_leader";
const GUARD_TAG = "minecraftmod_skeleton_guard";
const OVERWORLD = "minecraft:overworld";

function distanceSquared(a, b) {
  return (a.x - b.x) ** 2 + (a.y - b.y) ** 2 + (a.z - b.z) ** 2;
}

function effect(entity, name, duration, amplifier) {
  try {
    entity.addEffect(name, duration, { amplifier, showParticles: false });
  } catch {
    // Effects are best-effort on old clients.
  }
}

function isTarget(player) {
  try {
    const mode = player.getGameMode();
    return player.isValid &&
      mode !== GameMode.Creative &&
      mode !== GameMode.Spectator &&
      world.getDifficulty() !== Difficulty.Peaceful;
  } catch {
    return false;
  }
}

function createDeathSafeDamage(player, amount, source) {
  try {
    player.applyDamage(amount, {
      cause: EntityDamageCause.entityAttack,
      damagingEntity: source
    });
  } catch {
    // The entity may unload between the query and the damage call.
  }
}

export function createParityRules(log) {
  const nextAnimalAttack = new Map();

  function tick(players, multiplier, tick) {
    if (world.getDifficulty() === Difficulty.Peaceful) return;

    for (const player of players) {
      try {
        if (!isTarget(player)) continue;
        const dimension = player.dimension;
        const nearby = dimension.getEntities({ location: player.location, maxDistance: 24 });

        if (tick % 20 === 0) {
          const animals = nearby.filter((entity) => ANIMAL_TYPES.has(entity.typeId));
          for (const animal of animals) {
            if (distanceSquared(animal.location, player.location) > 3.2 ** 2) continue;
            const readyAt = nextAnimalAttack.get(animal.id) || 0;
            if (tick < readyAt) continue;
            nextAnimalAttack.set(animal.id, tick + Math.max(5, Math.floor(10 / multiplier)));
            animal.addTag("minecraftmod_animal_attacker");
            createDeathSafeDamage(player, 2 * multiplier, animal);
          }
        }

        if (world.isHardcore && dimension.id === OVERWORLD && tick % 20 === 0) {
          maintainSkeletonGroup(dimension, player, nearby, multiplier);
          for (const entity of nearby) {
            if (entity.typeId === "minecraft:snow_golem" && entity.location.y >= 130) {
              effect(entity, "resistance", 40, 4);
            }
          }
        }
      } catch (error) {
        log("Parity rule tick failed: " + error);
      }
    }
  }

  function maintainSkeletonGroup(dimension, player, nearby, multiplier) {
    const skeletons = nearby.filter((entity) => SKELETON_TYPES.has(entity.typeId));
    if (skeletons.length < 2) return;
    const leader = skeletons.find((entity) => entity.hasTag(LEADER_TAG)) || skeletons[0];
    leader.addTag(LEADER_TAG);
    effect(leader, "health_boost", 40, Math.min(2, Math.max(1, Math.ceil(multiplier))));
    effect(leader, "strength", 40, Math.min(2, Math.max(0, Math.ceil(multiplier) - 1)));

    let guards = 0;
    for (const skeleton of skeletons) {
      if (skeleton.id === leader.id || guards >= 10) continue;
      skeleton.addTag(GUARD_TAG);
      effect(skeleton, "health_boost", 40, 0);
      effect(skeleton, "speed", 40, 0);
      if (distanceSquared(skeleton.location, leader.location) > 6 ** 2) {
        try {
          skeleton.teleport({
            x: leader.location.x + (Math.random() - 0.5) * 5,
            y: leader.location.y,
            z: leader.location.z + (Math.random() - 0.5) * 5
          });
        } catch {
          // Formation correction is best-effort.
        }
      }
      guards += 1;
    }
  }

  return {
    tick,
    onEntitySpawn(event) {
      try {
        if (event.entity.typeId === "minecraft:snow_golem" && world.isHardcore) {
          effect(event.entity, "resistance", 100, 4);
        }
      } catch (error) {
        log("Parity spawn rule failed: " + error);
      }
    },
    onPlayerLeave(playerId) {
      nextAnimalAttack.delete(playerId);
    }
  };
}
