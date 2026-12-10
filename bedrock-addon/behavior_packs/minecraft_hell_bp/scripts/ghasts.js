import { Difficulty, GameMode, world } from "@minecraft/server";

export const GHAST_TYPE = "minecraft:ghast";
const OVERWORLD = "minecraft:overworld";
const NETHER = "minecraft:nether";
const SPAWN_INTERVAL = 200;
const MAX_GHASTS_NEAR_PLAYER = 3;
const SPAWN_ATTEMPTS = 12;

export function isSurvivalTarget(player) {
  const mode = player.getGameMode();
  return player.isValid && mode !== GameMode.Creative && mode !== GameMode.Spectator;
}

function distanceSquared(a, b) {
  return (a.x - b.x) ** 2 + (a.y - b.y) ** 2 + (a.z - b.z) ** 2;
}

function isOpenAir(dimension, position) {
  // Vanilla Bedrock ghasts have a 4.02 x 4 block collision box.
  if (!dimension.getBlock(position)?.isAir) return false;
  for (let x = -2; x <= 2; x += 1) {
    for (let z = -2; z <= 2; z += 1) {
      const column = { x: position.x + x, y: position.y, z: position.z + z };
      if (!dimension.isChunkLoaded(column)) return false;
      for (let y = 0; y < 5; y += 1) {
        if (!dimension.getBlock({ ...column, y: column.y + y })?.isAir) return false;
      }
    }
  }
  return true;
}

function canSeePlayer(dimension, position, head) {
  const start = { ...position, y: position.y + 2.5 };
  const delta = { x: head.x - start.x, y: head.y - start.y, z: head.z - start.z };
  const length = Math.hypot(delta.x, delta.y, delta.z);
  return !dimension.getBlockFromRay(start, {
    x: delta.x / length,
    y: delta.y / length,
    z: delta.z / length
  }, {
    maxDistance: length,
    includeLiquidBlocks: true
  });
}

function findSpawn(player, radius) {
  const dimension = player.dimension;
  const location = player.location;
  const head = player.getHeadLocation();
  const maxY = dimension.heightRange.max - 8;
  for (let attempt = 0; attempt < SPAWN_ATTEMPTS; attempt += 1) {
    const angle = Math.random() * Math.PI * 2;
    // Try local air first so Bedrock's native ghast AI can acquire a target.
    const distance = 8 + Math.random() * ((attempt < 4 ? 16 : radius) - 8);
    const height = 18 + Math.floor(Math.random() * (attempt < 4 ? 5 : 18));
    const position = {
      x: Math.floor(location.x + Math.cos(angle) * distance),
      y: Math.min(maxY, Math.floor(location.y) + height),
      z: Math.floor(location.z + Math.sin(angle) * distance)
    };
    const center = { x: position.x + 0.5, y: position.y, z: position.z + 0.5 };
    try {
      if (distanceSquared(center, location) >= 16 ** 2 &&
          dimension.isChunkLoaded(position) &&
          canSeePlayer(dimension, center, head) &&
          isOpenAir(dimension, position)) {
        return center;
      }
    } catch {
      // Chunks may unload between the raycast and the clearance check.
    }
  }
  return undefined;
}

export function createGhastRules(isNoMobPlayerNearby, log) {
  let nextSpawnTick = 0;
  let spawned = 0;

  return {
    get spawned() { return spawned; },

    blocksSpawn(entity) {
      return entity.typeId === GHAST_TYPE && entity.dimension.id === NETHER;
    },

    tick(tick, multiplier, players) {
      if (tick < nextSpawnTick) return;
      nextSpawnTick = tick + Math.floor(SPAWN_INTERVAL / multiplier);
      if (world.getDifficulty() === Difficulty.Peaceful || !world.gameRules.doMobSpawning) return;

      const radius = Math.ceil(48 * multiplier);
      const limit = Math.ceil(MAX_GHASTS_NEAR_PLAYER * multiplier);
      for (const player of players) {
        try {
          const dimension = player.dimension;
          if (dimension.id !== OVERWORLD || !isSurvivalTarget(player) ||
              isNoMobPlayerNearby(dimension.id, player.location, players)) continue;

          const nearby = dimension.getEntities({
            type: GHAST_TYPE,
            location: player.location,
            maxDistance: radius,
            closest: limit
          });
          if (nearby.length >= limit) continue;

          const position = findSpawn(player, radius);
          if (!position || isNoMobPlayerNearby(dimension.id, position, players)) continue;
          dimension.spawnEntity(GHAST_TYPE, position);
          spawned += 1;
        } catch (error) {
          log(`Ghast spawn failed: ${error}`);
        }
      }
    }
  };
}
