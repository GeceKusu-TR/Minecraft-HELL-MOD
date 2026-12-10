import { system, world } from "@minecraft/server";
import { createGhastRules, GHAST_TYPE } from "./ghasts.js";
import { createOxygenRules } from "./oxygen.js";
import { createGhastFireRules } from "./ghast-fire.js";
import { createDeathRules } from "./death-messages.js";
import { createParityRules } from "./parity-rules.js";
import { createExtendedRules } from "./extended-rules.js";

const STAGE_OBJECTIVE = "mh_stage";
const NO_MOB_TAG = "mh_no_mob";
const GRASS_CURSE_TAG = "mh_grass_curse";
const GRASS_CURSE_TICKS = 24000;
const COMPLETED_TAG = "minecraftmod_end_completed";
const VERSION = "1.5.0";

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
let dragonDefeated = false;
let tickCount = 0;
let stageObjective;
const grassTimers = new Map();
const ghasts = createGhastRules(isNearNoMobPlayer, log);
const oxygen = createOxygenRules(actionBar, log);
const ghastFire = createGhastFireRules(subscribe, difficultyMultiplier, log);
const deathRules = createDeathRules(subscribe, log);
const parityRules = createParityRules(log);
const extendedRules = createExtendedRules(log);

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

function grantMilestone(player, tag, title, description) {
  try {
    if (player.hasTag(tag)) return;
    player.addTag(tag);
    player.onScreenDisplay.setTitle("§6" + title, {
      subtitle: description,
      fadeInDuration: 0,
      stayDuration: 70,
      fadeOutDuration: 20
    });
    sendMessage(player, "Advancement: " + title + " — " + description);
  } catch {
    // Milestone UI is best-effort.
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

function isNearNoMobPlayer(dimensionId, location, players = getPlayers()) {
  for (const player of players) {
    try {
      if (
        player.dimension.id === dimensionId &&
        player.hasTag(NO_MOB_TAG) &&
        distanceSquared(player.location, location) <= 128 ** 2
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
    dragonDefeated = hellStage > 0 || objective.getScore("dragon_defeated") === 1;
  } catch {
    // A new world has no global score yet.
  }
}

function difficultyMultiplier() {
  return 1 + hellStage / 2;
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
    try {
      player.onScreenDisplay.setTitle(
        hellStage >= 2 ? "§4[2x HARD]" : "§c[1.5x HARD]",
        { subtitle: reason, fadeInDuration: 0, stayDuration: 80, fadeOutDuration: 20 }
      );
    } catch {
      // Title display is best-effort.
    }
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
  const near = player.dimension.getEntities({
    type: GHAST_TYPE,
    location: player.location,
    maxDistance: 96
  }).length;
  sendMessage(player, `v${VERSION} | Aşama: ${hellStage}/2 | No-Mob: ${player.hasTag(NO_MOB_TAG) ? "açık" : "kapalı"} | Yakındaki Ghast: ${near} | Oturumda doğan: ${ghasts.spawned} | Lav isabeti: ${ghastFire.placedLava}`);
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
      const hud = [];
      if (player.hasTag(NO_MOB_TAG)) {
        hud.push("No-Mob aktif");
      }
      if (player.hasTag(COMPLETED_TAG)) {
        hud.push(hellStage >= 2 ? "[2x HARD]" : "[1.5x HARD]");
      }
      if (hud.length > 0) {
        actionBar(player, hud.join(" | "));
      }

      if (hellStage > 0) {
        addEffect(player, "hunger", 40, hellStage - 1);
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
  const limit = Math.ceil(20 * difficultyMultiplier());
  try {
    const endermen = world.getDimension("the_end").getEntities({ type: "minecraft:enderman" });
    for (const enderman of endermen.slice(limit)) {
      enderman.remove();
    }
  } catch {
    // The End may not be loaded.
  }
}

function mainTick() {
  tickCount += 20;
  updatePlayerCurses();
  parityRules.tick(getPlayers(), difficultyMultiplier(), tickCount);
  extendedRules.tick(getPlayers(), difficultyMultiplier(), tickCount);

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
  oxygen.reset(event.player.id);
  deathRules.onPlayerSpawn(event);
  extendedRules.onPlayerSpawn(event);
  if (event.initialSpawn) {
    sendMessage(event.player, `Minecraft Hell Mode Bedrock v${VERSION} aktif. /scriptevent minecraftmod:status check`);
  }
}, "playerSpawn");

subscribe(world.afterEvents?.playerLeave, (event) => {
  oxygen.reset(event.playerId);
  deathRules.onPlayerLeave(event.playerId);
  parityRules.onPlayerLeave(event.playerId);
  extendedRules.onPlayerLeave(event);
  grassTimers.delete(event.playerId);
}, "playerLeave");

subscribe(world.afterEvents?.entitySpawn, (event) => {
  try {
    extendedRules.onEntitySpawn(event);
    parityRules.onEntitySpawn(event);
    const entity = event.entity;
    if (ghasts.blocksSpawn(entity) ||
        (HOSTILE_TYPES.has(entity.typeId) && isNearNoMobPlayer(entity.dimension.id, entity.location))) {
      entity.remove();
    }
  } catch {
    // Spawn events can race with despawns.
  }
}, "entitySpawn");

subscribe(world.afterEvents?.entityHurt, (event) => {
  try {
    extendedRules.onEntityHurt(event);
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

subscribe(world.beforeEvents?.entityHurt, (event) => {
  extendedRules.onEntityHurtBefore(event, difficultyMultiplier());
}, "entityHurtBefore");

subscribe(world.afterEvents?.entityDie, (event) => {
  try {
    extendedRules.onEntityDie(event);
    const killer = event.damageSource?.damagingEntity;
    if (event.deadEntity.typeId === GHAST_TYPE && killer?.typeId === "minecraft:player") {
      grantMilestone(killer, "minecraftmod_adv_ghast", "Ghast Avcısı", "Bir Ghast öldürdün.");
    }
    if (event.deadEntity.typeId === "minecraft:wither" && killer?.typeId === "minecraft:player") {
      grantMilestone(killer, "minecraftmod_adv_wither", "Wither Avcısı", "Wither'ı yendin.");
    }
    if (event.deadEntity.typeId === "minecraft:ender_dragon" &&
        event.deadEntity.dimension.id === "minecraft:the_end") {
      dragonDefeated = true;
      ensureStageObjective()?.setScore("dragon_defeated", 1);
    }
  } catch {
    // Death events can contain partially unloaded entities.
  }
}, "entityDie");

subscribe(world.afterEvents?.playerDimensionChange, ({ fromDimension, fromLocation, toDimension, player }) => {
  extendedRules.onPlayerDimensionChange({ player, toDimension });
  if (toDimension.id === "minecraft:the_nether") {
    grantMilestone(player, "minecraftmod_adv_nether", "Cehenneme Giriş", "Nether'a girdin.");
  }
  if (toDimension.id === "minecraft:the_end") {
    grantMilestone(player, "minecraftmod_adv_end", "Son Sınır", "End'e girdin.");
  }
  if (!dragonDefeated || fromDimension.id !== "minecraft:the_end" ||
      toDimension.id !== "minecraft:overworld" || player.hasTag(COMPLETED_TAG)) return;
  try {
    // The source must be the exit portal. Death or an admin teleport does not count.
    const location = { x: Math.floor(fromLocation.x), y: Math.floor(fromLocation.y), z: Math.floor(fromLocation.z) };
    const block = fromDimension.getBlock(location);
    if (block?.typeId !== "minecraft:end_portal" && block?.below()?.typeId !== "minecraft:end_portal") return;
    player.addTag(COMPLETED_TAG);
    setStage(world.isHardcore ? 2 : 1, "End çıkış portalından dönüldü.");
  } catch (error) {
    log(`End return check failed: ${error}`);
  }
}, "playerDimensionChange");

subscribe(world.afterEvents?.playerBreakBlock, (event) => {
  extendedRules.onPlayerBreakBlock(event);
}, "playerBreakBlock");

subscribe(world.afterEvents?.itemUse, (event) => {
  extendedRules.onItemUse(event);
}, "itemUse");

subscribe(world.afterEvents?.itemCompleteUse, (event) => {
  extendedRules.onItemCompleteUse(event);
}, "itemCompleteUse");

subscribe(system.afterEvents.scriptEventReceive, handleScriptEvent, "scriptEventReceive");

system.runTimeout(() => {
  loadStage();
  broadcast("Minecraft Hell Mode Bedrock hazır.");
}, 1);

system.runInterval(mainTick, 20);
system.runInterval(() => ghastFire.tick(), 2);

system.runInterval(() => {
  const players = getPlayers();
  if (players.length === 0) return;
  const tick = system.currentTick;
  const multiplier = difficultyMultiplier();
  ghasts.tick(tick, multiplier, players);
  oxygen.tick(tick, multiplier, players);
}, 5);
