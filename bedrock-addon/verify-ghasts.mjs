import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import test from "node:test";
import { SourceTextModule, SyntheticModule } from "node:vm";

const source = await readFile(
  new URL("./behavior_packs/minecraft_hell_bp/scripts/ghasts.js", import.meta.url),
  "utf8"
);

async function scenario({ mode = "Survival", difficulty = "Hard", spawning = true, noMob = false,
  dimensionId = "minecraft:overworld", solid = false, blocked = false, loaded = true } = {}) {
  const entities = [];
  const dimension = {
    id: dimensionId,
    heightRange: { max: 320 },
    isChunkLoaded: () => loaded,
    getBlock: () => ({ isAir: !solid }),
    getBlockFromRay: () => blocked ? {} : undefined,
    getEntities: ({ maxDistance }) => entities.filter(({ location }) =>
      Math.hypot(location.x, location.y - 64, location.z) <= maxDistance),
    spawnEntity: (typeId, location) => entities.push({ typeId, location })
  };
  const player = {
    dimension,
    isValid: true,
    location: { x: 0, y: 64, z: 0 },
    getGameMode: () => mode,
    getHeadLocation: () => ({ x: 0, y: 65.6, z: 0 })
  };
  const mockServer = {
    Difficulty: { Peaceful: "Peaceful" },
    GameMode: { Creative: "Creative", Spectator: "Spectator" },
    world: { getDifficulty: () => difficulty, gameRules: { doMobSpawning: spawning } }
  };
  const mock = new SyntheticModule(Object.keys(mockServer), function () {
    for (const [key, value] of Object.entries(mockServer)) this.setExport(key, value);
  });
  const script = new SourceTextModule(source);
  await script.link(() => mock);
  await script.evaluate();
  return {
    entities,
    player,
    rules: script.namespace.createGhastRules(() => noMob, assert.fail)
  };
}

test("Overworld ghasts spawn automatically with a stage-scaled cadence and cap", async () => {
  for (const [multiplier, expectedCap] of [[1, 3], [1.5, 5], [2, 6]]) {
    const { rules, entities, player } = await scenario();
    const interval = Math.floor(200 / multiplier);
    rules.tick(0, multiplier, [player]);
    rules.tick(interval - 1, multiplier, [player]);
    assert.equal(entities.length, 1);
    for (let i = 1; i <= expectedCap; i += 1) rules.tick(i * interval, multiplier, [player]);
    assert.equal(entities.length, expectedCap);
    assert.equal(rules.spawned, expectedCap);
    assert.ok(entities.every(entity => entity.typeId === "minecraft:ghast"));
  }
});

test("Ghasts respect difficulty, mob spawning, No-Mob, game mode, dimension, and clearance", async () => {
  for (const options of [
    { mode: "Creative" }, { mode: "Spectator" }, { difficulty: "Peaceful" },
    { spawning: false }, { noMob: true }, { dimensionId: "minecraft:nether" },
    { dimensionId: "minecraft:the_end" }, { solid: true }, { blocked: true }, { loaded: false }
  ]) {
    const { rules, entities, player } = await scenario(options);
    rules.tick(0, 1, [player]);
    assert.equal(entities.length, 0, JSON.stringify(options));
  }
});

test("Nether suppresses Ghasts and leaves other entities to their normal rules", async () => {
  const { rules } = await scenario();
  const nether = { id: "minecraft:nether" };
  const overworld = { id: "minecraft:overworld" };
  assert.equal(rules.blocksSpawn({ typeId: "minecraft:ghast", dimension: nether }), true);
  assert.equal(rules.blocksSpawn({ typeId: "minecraft:blaze", dimension: nether }), false);
  assert.equal(rules.blocksSpawn({ typeId: "minecraft:ghast", dimension: overworld }), false);
});
