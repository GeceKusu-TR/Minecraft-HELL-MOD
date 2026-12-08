import { system, world } from "@minecraft/server";

const STAGE_OBJECTIVE = "mh_stage";
const NO_MOB_TAG = "mh_no_mob";
const GRASS_CURSE_TAG = "mh_grass_curse";
const GRASS_CURSE_TICKS = 24000;

const HOSTILE_TYPES = new Set([
  "minecraft:blaze",
  "minecraft:cave_spider",
  "minecraft:creeper",
  "minecraft:drowned",
  "minecraft:elder_guardian",
  "minecraft:enderman",
  "minecraft:endermite",
  "minecraft:evoker",
  "minecraft:ghast",
  "minecraft:guardian",
  "minecraft:hoglin",
  "minecraft:husk",
  "minecraft:magma_cube",
  "minecraft:phantom",
  "minecraft:piglin_brute",
  "minecraft:pillager",
  "minecraft:ravager",
  "minecraft:shulker",
  "minecraft:silverfish",
  "minecraft:skeleton",
  "minecraft:slime",
  "minecraft:spider",
  "minecraft:stray",
  "minecraft:vex",
  "minecraft:vindicator",
  "minecraft:warden",
  "minecraft:witch",
  "minecraft:wither_skeleton",
  "minecraft:zoglin",
  "minecraft:zombie",
  "minecraft:zombie_villager"
]);

const STRENGTH_TYPES = new Set([
  "minecraft:blaze",
  "minecraft:creeper",
  "minecraft:husk",
  "minecraft:skeleton",
  "minecraft:stray",
  "minecraft:wither_skeleton",
  "minecraft:zombie",
  "minecraft:zombie_villager"
]);

let hellStage = 0;
let tickCount = 0;
let stageObjective;
const grassTimers = new Map();

function log(message) {
  try {
    console.warn(`[Minecraft Hell Mode] ${message}`);
  } catch {
    // Logging must never stop the pack.
  }
}

function subscribe(signal, callback, label) {
  try {
    if (signal && typeof signal.subscribe === "function") {
      signal.subscribe(callback);
    } else {
      log(`Event unavailable: ${label}`);
    }
  } catch (error) {
    log(`Event registration failed (${label}): ${error}`);
  }
}

function getPlayers() {
  try {
    return world.getAllPlayers();
  } catch {
    return [];
  }
}

function sendMessage(player, message) {
  try {
    player.sendMessage(`§c[HELL]§r ${message}`);
  } catch {
    // A player can disconnect between the event and the message.
  }
}

function broadcast(message) {
  try {
    world.sendMessage(`§c[HELL]§r ${message}`);
  } catch {
    for (const player of getPlayers()) {
      sendMessage(player, message);
    }
  }
}

function actionBar(player, message) {
  try {
    player.onScreenDisplay.setActionBar(`§cHELL§r | ${message}`);
  } catch {
    // Screen display is optional on some server-only contexts.
  }
}

function addEffect(entity, effect, duration, amplifier = 0) {
  try {
    entity.addEffect(effect, duration, {
      amplifier,
      showParticles: false
    });
  } catch {
    // Effects are best-effort so one unsupported effect cannot break the tick loop.
  }
}

function distanceSquared(first, second) {
  const dx = first.x - second.x;
  const dy = first.y - second.y;
  const dz = first.z - second.z;
  return dx * dx + dy * dy + dz * dz;
}

function isNearNoMobPlayer(entity, radius = 128) {
  const entityDimension = entity.dimension?.id;
  const radiusSquared = radius * radius;
  for (const player of getPlayers()) {
    try {
      if (
        player.dimension?.id === entityDimension &&
        player.hasTag(NO_MOB_TAG) &&
        distanceSquared(player.location, entity.location) <= radiusSquared
      ) {
        return true;
      }
    } catch {
      // The entity may have disappeared during the scan.
    }
  }
  return false;
}

function ensureStageObjective() {
  try {
    stageObjective = world.scoreboard.getObjective(STAGE_OBJECTIVE);
    if (!stageObjective) {
      stageObjective = world.scoreboard.addObjective(STAGE_OBJECTIVE, "Minecraft Hell Mode stage");
    }
    return stageObjective;
  } catch (error) {
    log(`Scoreboard unavailable: ${error}`);
    return undefined;
  }
}

function loadStage() {
  const objective = ensureStageObjective();
  if (!objective) return;
  try {
    const score = objective.getScore("global");
    if (typeof score === "number") {
      hellStage = Math.max(0, Math.min(2, score));
    }
  } catch {
    // A new world has no global score yet.
  }
}

function saveStage() {
  const objective = ensureStageObjective();
  if (!objective) return;
  try {
    objective.setScore("global", hellStage);
  } catch (error) {
    log(`Stage save failed: ${error}`);
  }
}

function setStage(nextStage, reason) {
  const next = Math.max(0, Math.min(2, Number(nextStage) || 0));
  if (next <= hellStage) {
    return;
  }
  hellStage = next;
  saveStage();
  broadcast(`Hell Mode aşaması ${hellStage} oldu. ${reason}`);
  for (const player of getPlayers()) {
    actionBar(player, `Aşama ${hellStage} aktif`);
  }
}

function toggleNoMob(player) {
  try {
    if (player.hasTag(NO_MOB_TAG)) {
      player.removeTag(NO_MOB_TAG);
      sendMessage(player, "No-Mob modu kapatıldı.");
    } else {
      player.addTag(NO_MOB_TAG);
      sendMessage(player, "No-Mob modu açıldı; yakındaki düşman spawnları temizlenecek.");
    }
  } catch {
    // Player may have disconnected.
  }
}

function showStatus(player) {
  sendMessage(player, `Aşama: ${hellStage}/2 | No-Mob: ${player.hasTag(NO_MOB_TAG) ? "açık" : "kapalı"}`);
}

function spawnLightningWave(sourcePlayer) {
  const targets = sourcePlayer ? [sourcePlayer] : getPlayers();
  for (const player of targets) {
    try {
      if (player.dimension.id !== "minecraft:overworld") continue;
      actionBar(player, "Yıldırım dalgası yaklaşıyor...");
      system.runTimeout(() => {
        try {
          if (typeof player.isValid === "boolean" && !player.isValid) return;
          const strikeCount = 2 + hellStage;
          for (let index = 0; index < strikeCount; index += 1) {
            const angle = Math.random() * Math.PI * 2;
            const distance = 6 + Math.random() * 8;
            player.dimension.spawnEntity("minecraft:lightning_bolt", {
              x: player.location.x + Math.cos(angle) * distance,
              y: player.location.y,
              z: player.location.z + Math.sin(angle) * distance
            });
          }
        } catch (error) {
          log(`Lightning wave failed: ${error}`);
        }
      }, 100);
    } catch {
      // Player may have disconnected.
    }
  }
}

function handleScriptEvent(event) {
  const id = String(event.id || "").toLowerCase();
  const sourcePlayer = event.sourceEntity?.typeId === "minecraft:player" ? event.sourceEntity : undefined;

  switch (id) {
    case "minecraftmod:normal_complete":
      setStage(1, "Normal End tamamlandı.");
      break;
    case "minecraftmod:hardcore_complete":
      setStage(2, "Hardcore tamamlandı.");
      break;
    case "minecraftmod:ultra_thunder":
      spawnLightningWave(sourcePlayer);
      break;
    case "minecraftmod:nomob":
      if (sourcePlayer) toggleNoMob(sourcePlayer);
      break;
    case "minecraftmod:status":
      if (sourcePlayer) showStatus(sourcePlayer);
      break;
    default:
      break;
  }
}

function hasGrassBlock(player) {
  try {
    const inventory = player.getComponent("minecraft:inventory");
    const container = inventory?.container;
    if (!container) return false;
    for (let slot = 0; slot < container.size; slot += 1) {
      if (container.getItem(slot)?.typeId === "minecraft:grass_block") {
        return true;
      }
    }
  } catch {
    // Inventory can be unavailable during a dimension change.
  }
  return false;
}

function updatePlayerCurses() {
  for (const player of getPlayers()) {
    try {
      if (player.hasTag(NO_MOB_TAG)) {
        actionBar(player, "No-Mob aktif");
      }

      if (hellStage > 0) {
        addEffect(player, "hunger", 40, hellStage - 1);
      }

      if (player.isInWater || player.isSwimming) {
        addEffect(player, "mining_fatigue", 40, hellStage > 1 ? 1 : 0);
      }

      const carriesGrass = hasGrassBlock(player);
      if (!carriesGrass) {
        if (player.hasTag(GRASS_CURSE_TAG)) player.removeTag(GRASS_CURSE_TAG);
        grassTimers.delete(player.id);
        continue;
      }

      if (!player.hasTag(GRASS_CURSE_TAG)) player.addTag(GRASS_CURSE_TAG);
      const remaining = (grassTimers.get(player.id) ?? GRASS_CURSE_TICKS) - 20;
      grassTimers.set(player.id, remaining);

      if (remaining <= 4000 && remaining > 0 && tickCount % 100 === 0) {
        actionBar(player, `Çim laneti: ${Math.ceil(remaining / 20)} saniye`);
      }

      if (remaining <= 0) {
        addEffect(player, "darkness", 100, 0);
        addEffect(player, "hunger", 200, Math.min(2, hellStage));
        sendMessage(player, "Çim laneti tetiklendi!");
        grassTimers.set(player.id, 6000);
      }
    } catch {
      // Player may leave during this tick.
    }
  }
}

function boostNearbyHostiles() {
  if (hellStage <= 0) return;
  for (const player of getPlayers()) {
    try {
      const entities = player.dimension.getEntities({
        location: player.location,
        maxDistance: 48
      });
      for (const entity of entities) {
        if (STRENGTH_TYPES.has(entity.typeId)) {
          addEffect(entity, "strength", 160, Math.min(2, hellStage - 1));
        }
      }
    } catch {
      // A dimension can unload while it is being scanned.
    }
  }
}

function enforceEndermanLimit() {
  const limit = 20 + hellStage * 10;
  for (const dimensionId of ["overworld", "nether", "the_end"]) {
    try {
      const dimension = world.getDimension(dimensionId);
      const endermen = dimension.getEntities({ type: "minecraft:enderman" });
      for (let index = limit; index < endermen.length; index += 1) {
        endermen[index].remove();
      }
    } catch {
      // A dimension may not be available in a server-only test world.
    }
  }
}

function mainTick() {
  tickCount += 20;
  updatePlayerCurses();

  if (tickCount % 100 === 0) {
    boostNearbyHostiles();
  }

  if (tickCount % 200 === 0) {
    enforceEndermanLimit();
  }

  if (hellStage > 0 && tickCount % 600 === 0 && Math.random() < 0.08) {
    spawnLightningWave();
  }
}

subscribe(world.afterEvents?.playerSpawn, (event) => {
  if (event.initialSpawn) {
    sendMessage(event.player, "Minecraft Hell Mode Bedrock aktif. /scriptevent minecraftmod:status");
  }
}, "playerSpawn");

subscribe(world.afterEvents?.entitySpawn, (event) => {
  try {
    const entity = event.entity;
    if (HOSTILE_TYPES.has(entity.typeId) && isNearNoMobPlayer(entity)) {
      entity.remove();
    }
  } catch {
    // Spawn events can race with despawns.
  }
}, "entitySpawn");

subscribe(world.afterEvents?.entityHurt, (event) => {
  try {
    const hurtEntity = event.hurtEntity;
    const damagingEntity = event.damageSource?.damagingEntity;
    if (
      hellStage >= 2 &&
      hurtEntity.typeId === "minecraft:player" &&
      damagingEntity &&
      HOSTILE_TYPES.has(damagingEntity.typeId)
    ) {
      addEffect(hurtEntity, "weakness", 40, 0);
    }
  } catch {
    // Damage source data is not available for every damage cause.
  }
}, "entityHurt");

subscribe(world.afterEvents?.entityDie, (event) => {
  try {
    const typeId = event.deadEntity.typeId;
    if (typeId === "minecraft:ender_dragon") {
      setStage(1, "Ender Dragon yenildi.");
    } else if (typeId === "minecraft:wither") {
      setStage(2, "Wither yenildi.");
    }
  } catch {
    // Death events can contain partially unloaded entities.
  }
}, "entityDie");

subscribe(world.afterEvents?.scriptEventReceive, handleScriptEvent, "scriptEventReceive");

system.runTimeout(() => {
  loadStage();
  broadcast("Minecraft Hell Mode Bedrock hazır.");
}, 1);

system.runInterval(mainTick, 20);
