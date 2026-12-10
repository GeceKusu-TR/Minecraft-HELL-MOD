import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import test from "node:test";
import { SourceTextModule, SyntheticModule } from "node:vm";

const source = await readFile(
  new URL("./behavior_packs/minecraft_hell_bp/scripts/ghast-fire.js", import.meta.url),
  "utf8"
);

test("Ghast fireballs replace explosions and respect mob griefing and occupied blocks", async () => {
  const handlers = new Map();
  const gameRules = { mobGriefing: true };
  const server = {
    Direction: { Down: "Down", Up: "Up", North: "North", South: "South", West: "West", East: "East" },
    EntityDamageCause: { projectile: "projectile" },
    system: { run: callback => callback() },
    world: {
      gameRules,
      beforeEvents: { explosion: "explosion", entityHurt: "hurt" },
      afterEvents: { entitySpawn: "spawn", projectileHitBlock: "impact" }
    }
  };
  function moduleFor(exports) {
    return new SyntheticModule(Object.keys(exports), function () {
      for (const [key, value] of Object.entries(exports)) this.setExport(key, value);
    });
  }
  const modules = {
    "@minecraft/server": moduleFor(server),
    "./ghasts.js": moduleFor({ GHAST_TYPE: "minecraft:ghast" })
  };
  const script = new SourceTextModule(source);
  await script.link(name => modules[name]);
  await script.evaluate();
  const rules = script.namespace.createGhastFireRules(
    (name, callback) => handlers.set(name, callback), () => 1.5, assert.fail
  );
  const ghast = { typeId: "minecraft:ghast" };
  const creeper = { typeId: "minecraft:creeper" };
  const projectile = { typeId: "minecraft:fireball", getComponent: () => ({ owner: ghast }) };
  const explosion = { source: projectile, cancel: false };
  handlers.get("explosion")(explosion);
  assert.equal(explosion.cancel, true);
  const creeperExplosion = { source: creeper, cancel: false };
  handlers.get("explosion")(creeperExplosion);
  assert.equal(creeperExplosion.cancel, false);

  const hurt = {
    damageSource: { cause: "projectile", damagingProjectile: projectile },
    damage: 6,
    hurtEntity: { isValid: true, setOnFire: seconds => assert.equal(seconds, 12) }
  };
  handlers.get("hurt")(hurt);
  assert.equal(hurt.damage, 12);

  const destination = { isAir: true, setType: id => assert.equal(id, "minecraft:lava") };
  const impact = {
    source: ghast,
    projectile,
    getBlockHit: () => ({ face: "North", block: { location: { x: 2, y: 65, z: 3 } } }),
    dimension: {
      getBlock(location) {
        assert.equal(JSON.stringify(location), JSON.stringify({ x: 2, y: 65, z: 2 }));
        return destination;
      }
    }
  };
  handlers.get("impact")(impact);
  assert.equal(rules.placedLava, 1);
  gameRules.mobGriefing = false;
  handlers.get("impact")(impact);
  assert.equal(rules.placedLava, 1);
  gameRules.mobGriefing = true;
  destination.isAir = false;
  handlers.get("impact")(impact);
  assert.equal(rules.placedLava, 1);
});
