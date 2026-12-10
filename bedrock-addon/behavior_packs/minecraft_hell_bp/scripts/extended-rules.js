import {
  Difficulty,
  EntityDamageCause,
  EquipmentSlot,
  GameMode,
  ItemStack,
  system,
  world
} from "@minecraft/server";

const OVERWORLD = "minecraft:overworld";
const NETHER = "minecraft:nether";
const END = "minecraft:the_end";
const PLAYER = "minecraft:player";
const WITHER = "minecraft:wither";
const ENDER_DRAGON = "minecraft:ender_dragon";
const ENDSTONE = "minecraft:end_stone";
const WATER = new Set(["minecraft:water", "minecraft:flowing_water"]);
const FIRE_CAUSES = new Set(["fire", "fireTick", "lava", "campfire", "soulCampfire"]);
const UNDEAD = new Set([
  "minecraft:zombie",
  "minecraft:zombie_villager",
  "minecraft:husk",
  "minecraft:drowned",
  "minecraft:skeleton",
  "minecraft:stray",
  "minecraft:wither_skeleton"
]);
const ANIMALS = new Set([
  "minecraft:chicken", "minecraft:cow", "minecraft:donkey", "minecraft:fox",
  "minecraft:goat", "minecraft:horse", "minecraft:llama", "minecraft:mooshroom",
  "minecraft:mule", "minecraft:ocelot", "minecraft:panda", "minecraft:parrot",
  "minecraft:pig", "minecraft:polar_bear", "minecraft:rabbit", "minecraft:sheep",
  "minecraft:sniffer", "minecraft:trader_llama", "minecraft:turtle", "minecraft:wolf"
]);
const SHOVELS = new Set([
  "minecraft:wooden_shovel", "minecraft:stone_shovel", "minecraft:iron_shovel",
  "minecraft:golden_shovel", "minecraft:diamond_shovel", "minecraft:netherite_shovel"
]);
const PICKAXES = new Set([
  "minecraft:wooden_pickaxe", "minecraft:stone_pickaxe", "minecraft:iron_pickaxe",
  "minecraft:golden_pickaxe", "minecraft:diamond_pickaxe", "minecraft:netherite_pickaxe"
]);
const DIRT_BLOCKS = new Set([
  "minecraft:dirt", "minecraft:grass_block", "minecraft:podzol", "minecraft:mycelium",
  "minecraft:coarse_dirt", "minecraft:rooted_dirt", "minecraft:mud"
]);
const STONE_BLOCKS = new Set([
  "minecraft:stone", "minecraft:cobblestone", "minecraft:smooth_stone",
  "minecraft:granite", "minecraft:polished_granite", "minecraft:diorite",
  "minecraft:polished_diorite", "minecraft:andesite", "minecraft:polished_andesite",
  "minecraft:tuff", "minecraft:polished_tuff", "minecraft:tuff_bricks",
  "minecraft:chiseled_tuff", "minecraft:chiseled_tuff_bricks", "minecraft:stone_bricks",
  "minecraft:mossy_stone_bricks", "minecraft:cracked_stone_bricks",
  "minecraft:chiseled_stone_bricks", "minecraft:deepslate", "minecraft:cobbled_deepslate",
  "minecraft:polished_deepslate", "minecraft:deepslate_bricks", "minecraft:chiseled_deepslate",
  "minecraft:cracked_deepslate_bricks", "minecraft:deepslate_tiles", "minecraft:cracked_deepslate_tiles",
  "minecraft:reinforced_deepslate", "minecraft:obsidian", "minecraft:coal_ore",
  "minecraft:iron_ore", "minecraft:copper_ore", "minecraft:gold_ore", "minecraft:redstone_ore",
  "minecraft:lapis_ore", "minecraft:diamond_ore", "minecraft:emerald_ore",
  "minecraft:deepslate_coal_ore", "minecraft:deepslate_iron_ore", "minecraft:deepslate_copper_ore",
  "minecraft:deepslate_gold_ore", "minecraft:deepslate_redstone_ore", "minecraft:deepslate_lapis_ore",
  "minecraft:deepslate_diamond_ore", "minecraft:deepslate_emerald_ore",
  "minecraft:nether_gold_ore", "minecraft:nether_quartz_ore", "minecraft:ancient_debris"
]);
const DEEPSLATE_BLOCKS = new Set([
  "minecraft:deepslate", "minecraft:cobbled_deepslate", "minecraft:polished_deepslate",
  "minecraft:deepslate_bricks", "minecraft:chiseled_deepslate", "minecraft:cracked_deepslate_bricks",
  "minecraft:deepslate_tiles", "minecraft:cracked_deepslate_tiles", "minecraft:reinforced_deepslate",
  "minecraft:deepslate_coal_ore", "minecraft:deepslate_iron_ore", "minecraft:deepslate_copper_ore",
  "minecraft:deepslate_gold_ore", "minecraft:deepslate_redstone_ore", "minecraft:deepslate_lapis_ore",
  "minecraft:deepslate_diamond_ore", "minecraft:deepslate_emerald_ore"
]);

function isSurvival(player) {
  try {
    const mode = player.getGameMode();
    return player.typeId === PLAYER && player.isValid &&
      mode !== GameMode.Creative && mode !== GameMode.Spectator &&
      world.getDifficulty() !== Difficulty.Peaceful;
  } catch {
    return false;
  }
}

function addEffect(entity, type, duration, amplifier = 0) {
  try {
    entity.addEffect(type, duration, { amplifier, showParticles: false });
  } catch {
    // Some entities or server builds do not expose every effect.
  }
}

function distanceSquared(a, b) {
  return (a.x - b.x) ** 2 + (a.y - b.y) ** 2 + (a.z - b.z) ** 2;
}

function isWaterAt(dimension, location) {
  try {
    const x = Math.floor(location.x);
    const y = Math.floor(location.y);
    const z = Math.floor(location.z);
    return WATER.has(dimension.getBlock({ x, y, z })?.typeId) ||
      WATER.has(dimension.getBlock({ x, y: y + 1, z })?.typeId);
  } catch {
    return false;
  }
}

function durability(item) {
  try {
    return item?.getComponent("minecraft:durability");
  } catch {
    return undefined;
  }
}

function damageItem(item, amount) {
  const component = durability(item);
  if (!component || component.unbreakable) return true;
  try {
    component.damage += Math.max(0, Math.floor(amount));
    return component.damage < component.maxDurability;
  } catch {
    return true;
  }
}

function damageContainerSlot(slot, amount) {
  try {
    const item = slot?.getItem();
    if (!item || !durability(item)) return;
    slot.setItem(damageItem(item, amount) ? item : undefined);
  } catch {
    // An inventory may be closed or invalid during respawn.
  }
}

function equipmentSlot(player, slot) {
  try {
    return player.getComponent("minecraft:equippable")?.getEquipmentSlot(slot);
  } catch {
    return undefined;
  }
}

function damageEquipmentAndInventory(player, mainDamage) {
  const equippable = player.getComponent("minecraft:equippable");
  const leatherHelmet = equippable?.getEquipment(EquipmentSlot.Head)?.typeId === "minecraft:leather_helmet";
  for (const slot of [EquipmentSlot.Mainhand, EquipmentSlot.Offhand, EquipmentSlot.Head, EquipmentSlot.Chest, EquipmentSlot.Legs, EquipmentSlot.Feet]) {
    const amount = slot === EquipmentSlot.Head && leatherHelmet ? Math.max(1, Math.floor(mainDamage * 0.35)) : mainDamage;
    damageContainerSlot(equipmentSlot(player, slot), amount);
  }

  try {
    const inventory = player.getComponent("minecraft:inventory")?.container;
    if (!inventory) return;
    const amount = leatherHelmet ? Math.max(1, Math.ceil(mainDamage * 0.35)) : mainDamage;
    for (let index = 0; index < inventory.size; index += 1) {
      const slot = inventory.getSlot(index);
      const item = slot.getItem();
      if (!item || item.typeId === "minecraft:grass_block") continue;
      slot.setItem(damageItem(item, amount) ? item : undefined);
    }
  } catch {
    // Inventory access is best effort.
  }
}

function heldSlot(player) {
  try {
    const inventory = player.getComponent("minecraft:inventory")?.container;
    return inventory?.getSlot(player.selectedSlotIndex);
  } catch {
    return undefined;
  }
}

function heldItem(player) {
  try {
    return heldSlot(player)?.getItem();
  } catch {
    return undefined;
  }
}

function isFireImmune(player) {
  try {
    return Boolean(player.getComponent("minecraft:fire_immune"));
  } catch {
    return false;
  }
}

function hasEffect(player, id) {
  try {
    return Boolean(player.getEffect(id));
  } catch {
    return false;
  }
}

function showTitle(player, title, subtitle) {
  try {
    player.onScreenDisplay.setTitle(title, {
      subtitle,
      fadeInDuration: 0,
      stayDuration: 60,
      fadeOutDuration: 15
    });
  } catch {
    // UI is optional on server-only contexts.
  }
}

function damageHeldTool(player, amount) {
  damageContainerSlot(heldSlot(player), amount);
}

function isStoneLike(typeId) {
  return STONE_BLOCKS.has(typeId) || typeId.endsWith("_ore") || typeId.endsWith("_deepslate");
}

function isDeepslate(typeId) {
  return DEEPSLATE_BLOCKS.has(typeId);
}

function isVisible(dimension, from, target) {
  try {
    const start = { x: from.x, y: from.y + 1.6, z: from.z };
    const end = { x: target.x, y: target.y + 1, z: target.z };
    const delta = { x: end.x - start.x, y: end.y - start.y, z: end.z - start.z };
    const length = Math.hypot(delta.x, delta.y, delta.z);
    if (length < 0.001) return true;
    return !dimension.getBlockFromRay(start, {
      x: delta.x / length,
      y: delta.y / length,
      z: delta.z / length
    }, { maxDistance: length, includeLiquidBlocks: true });
  } catch {
    return true;
  }
}

function ensureUndeadHelmet(entity) {
  if (!UNDEAD.has(entity.typeId)) return;
  try {
    const equippable = entity.getComponent("minecraft:equippable");
    if (!equippable?.getEquipment(EquipmentSlot.Head)) {
      equippable.setEquipment(EquipmentSlot.Head, new ItemStack("minecraft:leather_helmet", 1));
    }
  } catch {
    // Some mob variants do not expose equipment slots.
  }
}

function strengthenWither(entity) {
  try {
    entity.addTag("minecraftmod_wither_strengthened");
    addEffect(entity, "health_boost", 20 * 60 * 10, 18);
    addEffect(entity, "resistance", 20 * 60 * 10, 0);
    system.runTimeout(() => {
      try {
        const health = entity.getComponent("minecraft:health");
        if (health && health.currentValue < health.effectiveMax) {
          health.setCurrentValue(health.effectiveMax);
        }
      } catch {
        // Wither may have despawned before the deferred health update.
      }
    }, 1);
  } catch {
    // Strengthening is best effort.
  }
}

function spawnWitherEndermites(wither, multiplier) {
  try {
    const nearby = wither.dimension.getEntities({
      type: "minecraft:endermite",
      location: wither.location,
      maxDistance: 96
    });
    if (nearby.length >= Math.ceil(50 * multiplier)) return;
    const count = Math.min(4, Math.ceil(50 * multiplier) - nearby.length);
    for (let index = 0; index < count; index += 1) {
      const location = {
        x: wither.location.x + (Math.random() - 0.5) * 6,
        y: wither.location.y + 0.5,
        z: wither.location.z + (Math.random() - 0.5) * 6
      };
      const endermite = wither.dimension.spawnEntity("minecraft:endermite", location);
      endermite.addTag("minecraftmod_wither_endermite");
    }
  } catch {
    // The spawn location may be unloaded or obstructed.
  }
}

function spawnFishingTrident(player, multiplier) {
  try {
    const view = player.getViewDirection();
    const side = { x: -view.z, y: 0, z: view.x };
    const sideLength = Math.hypot(side.x, side.z) || 1;
    const sign = Math.random() < 0.5 ? -1 : 1;
    const origin = {
      x: player.location.x + view.x * 9 + (side.x / sideLength) * sign * 2.5,
      y: player.location.y + 2.4,
      z: player.location.z + view.z * 9 + (side.z / sideLength) * sign * 2.5
    };
    const trident = player.dimension.spawnEntity("minecraft:thrown_trident", origin);
    trident.addTag("minecraftmod_fishing_trident");
    trident.applyImpulse({ x: view.x * 2.8 * multiplier, y: view.y * 2.8 * multiplier, z: view.z * 2.8 * multiplier });
  } catch {
    // A Bedrock build may not allow script-spawned thrown tridents.
  }
}

function grantDirtMilestone(player) {
  try {
    if (player.hasTag("minecraftmod_adv_dirt_shovel")) return;
    player.addTag("minecraftmod_adv_dirt_shovel");
    showTitle(player, "§6Gerçek Hayatta Böyle", "Toprağı kürekle kırdın ve pişman olacaksın.");
    player.sendMessage("§c[HELL]§r Advancement: Gerçek Hayatta Böyle");
  } catch {
    // Milestones are best effort.
  }
}

function applyUnderwaterGoldenApple(player) {
  for (const [effect, duration, amplifier] of [
    ["fire_resistance", 200, 0], ["resistance", 200, 0], ["absorption", 400, 3],
    ["water_breathing", 200, 0], ["regeneration", 100, 1], ["speed", 200, 1],
    ["strength", 200, 2], ["haste", 200, 4], ["night_vision", 200, 0],
    ["invisibility", 200, 0], ["jump_boost", 200, 2], ["saturation", 200, 4],
    ["luck", 200, 1], ["dolphins_grace", 200, 0], ["conduit_power", 200, 0],
    ["hero_of_the_village", 200, 2]
  ]) addEffect(player, effect, duration, amplifier);
  showTitle(player, "§bSU ALTI ALTINI", "Altın elma burada normal davranmıyor.");
}

export function createExtendedRules(log) {
  const playerStates = new Map();
  const nextVillagerAttack = new Map();
  const nextWitherSpawn = new Map();

  function stateFor(player) {
    let state = playerStates.get(player.id);
    if (!state) {
      state = {
        sprintTicks: 0,
        sprintLock: 0,
        fallStartY: undefined,
        fallDamageStep: 0,
        fallAccelerationStep: 0,
        waterTicks: 0,
        waterSeconds: 0,
        sleepTicks: 0,
        sleepChanges: 0,
        sleepInput: ""
      };
      playerStates.set(player.id, state);
    }
    return state;
  }

  function resetFall(state) {
    state.fallStartY = undefined;
    state.fallDamageStep = 0;
    state.fallAccelerationStep = 0;
  }

  function tickPlayer(player, multiplier, tick) {
    if (!isSurvival(player)) {
      playerStates.delete(player.id);
      return;
    }
    const state = stateFor(player);
    const restrictedDimension = player.dimension.id === OVERWORLD || world.isHardcore;

    if (!restrictedDimension) {
      state.sprintTicks = 0;
      state.sprintLock = 0;
    } else if (state.sprintLock > 0) {
      state.sprintLock -= 20;
      addEffect(player, "slowness", 40, 2);
    } else if (player.isSprinting) {
      state.sprintTicks += 20;
      if (state.sprintTicks >= 60) {
        state.sprintTicks = 0;
        state.sprintLock = 40;
        addEffect(player, "slowness", 40, 2);
        try { player.sendMessage("§c[HELL]§r Çok uzun süre koştun; kısa süre yavaşladın."); } catch { }
      }
    } else {
      state.sprintTicks = 0;
    }

    const falling = Boolean(player.isFalling) && !player.isGliding && !player.isFlying &&
      !player.isInWater && !hasEffect(player, "slow_falling") && !hasEffect(player, "levitation");
    if (!falling || player.isOnGround) {
      resetFall(state);
    } else {
      if (state.fallStartY === undefined) state.fallStartY = player.location.y;
      const distance = Math.max(0, state.fallStartY - player.location.y);
      const step = Math.floor(distance);
      if (step > state.fallDamageStep) {
        const extra = (step - state.fallDamageStep) * multiplier;
        try { player.applyDamage(extra, { cause: EntityDamageCause.fall }); } catch { }
        state.fallDamageStep = step;
      }
      if (step >= 5 && step > state.fallAccelerationStep) {
        try { player.applyImpulse({ x: 0, y: -Math.min(0.35, 0.05 * (step - state.fallAccelerationStep)), z: 0 }); } catch { }
        state.fallAccelerationStep = step;
      }
    }

    if (tick % 20 === 0) {
      const onFire = player.getComponent("minecraft:onfire");
      if (onFire && !player.isInWater && !isFireImmune(player)) {
        try { player.applyDamage(2 * multiplier, { cause: EntityDamageCause.fireTick }); } catch { }
      }
    }

    if (isWaterAt(player.dimension, player.location)) {
      state.waterTicks += 20;
      const interval = Math.max(20, Math.floor(20 / multiplier));
      if (state.waterTicks >= interval) {
        state.waterTicks = 0;
        const damage = Math.min(100 * multiplier, (2 ** Math.min(state.waterSeconds, 6)) * multiplier);
        damageEquipmentAndInventory(player, damage);
        state.waterSeconds += 1;
        try { player.onScreenDisplay.setActionBar("§cHELL§r | Su vergisi ekipmanını aşındırıyor"); } catch { }
      }
    } else {
      state.waterTicks = 0;
      state.waterSeconds = 0;
    }

    if (player.isSleeping) {
      const input = [player.isSprinting, player.isSneaking, player.isJumping, player.isSwimming].join(":");
      if (state.sleepInput && state.sleepInput !== input) state.sleepChanges += 1;
      state.sleepInput = input;
      state.sleepTicks += 20;
      if (state.sleepTicks >= 80 && state.sleepChanges < 4) {
        showTitle(player, "§cUYKU İPTAL", "Uyumak için biraz hareket etmen gerekiyor.");
      }
    } else {
      state.sleepTicks = 0;
      state.sleepChanges = 0;
      state.sleepInput = "";
    }
  }

  function tickVillagers(players, tick, multiplier) {
    if (world.getDifficulty() === Difficulty.Peaceful || tick % 40 !== 0) return;
    for (const player of players) {
      if (!isSurvival(player)) continue;
      try {
        const villagers = player.dimension.getEntities({ type: "minecraft:villager", location: player.location, maxDistance: 20 });
        for (const villager of villagers) {
          if (!isVisible(player.dimension, villager.location, player.location)) continue;
          const ready = nextVillagerAttack.get(villager.id) || 0;
          if (tick < ready) continue;
          nextVillagerAttack.set(villager.id, tick + 40);
          try { player.applyDamage(8 * multiplier, { cause: EntityDamageCause.projectile, damagingEntity: villager }); } catch { }
          showTitle(player, "§cKÖYLÜ İNTİKAMI", "Köylüler artık seni görüyor.");
        }
      } catch (error) {
        log("Villager combat failed: " + error);
      }
    }
  }

  function tickWithers(multiplier, tick) {
    if (tick % 20 !== 0) return;
    for (const dimensionId of [OVERWORLD, NETHER, END]) {
      try {
        const dimension = world.getDimension(dimensionId);
        for (const wither of dimension.getEntities({ type: WITHER })) {
          const health = wither.getComponent("minecraft:health");
          if (!health || health.effectiveMax <= 0) continue;
          if (health.currentValue / health.effectiveMax > 0.25) continue;
          const next = nextWitherSpawn.get(wither.id) || 0;
          if (tick < next) continue;
          nextWitherSpawn.set(wither.id, tick + Math.max(20, Math.floor(20 / multiplier)));
          spawnWitherEndermites(wither, multiplier);
        }
      } catch (error) {
        log("Wither phase rule failed: " + error);
      }
    }
  }

  return {
    tick(players, multiplier, tick) {
      for (const player of players) {
        try { tickPlayer(player, multiplier, tick); } catch (error) { log("Player parity rule failed: " + error); }
      }
      tickVillagers(players, tick, multiplier);
      tickWithers(multiplier, tick);
      if (tick % 20 === 0) {
        for (const dimensionId of [OVERWORLD, NETHER, END]) {
          try {
            for (const entity of world.getDimension(dimensionId).getEntities()) {
              if (UNDEAD.has(entity.typeId) && entity.getComponent("minecraft:onfire")) entity.extinguishFire(false);
            }
          } catch { }
        }
      }
    },

    onPlayerSpawn(event) {
      try {
        playerStates.delete(event.player.id);
        if (event.initialSpawn) return;
        const player = event.player;
        if (player.hasTag("minecraftmod_grass_curse")) {
          player.sendMessage("§c[HELL]§r Ağaçtan döndün; çim laneti hâlâ peşinde.");
        }
      } catch { }
    },

    onPlayerLeave(event) {
      const playerId = typeof event === "string" ? event : event.playerId;
      playerStates.delete(playerId);
      nextVillagerAttack.delete(playerId);
    },

    onEntitySpawn(event) {
      const entity = event.entity;
      ensureUndeadHelmet(entity);
      if (entity.typeId === WITHER) strengthenWither(entity);
    },

    onEntityHurt(event) {
      try {
        const target = event.hurtEntity;
        const source = event.damageSource?.damagingEntity;
        if (target.typeId === PLAYER && source?.typeId === "minecraft:snowball") {
          const owner = source.getComponent("minecraft:projectile")?.owner;
          if (owner?.typeId === "minecraft:snow_golem") {
            target.applyDamage(Math.random() < 0.10 ? 8 : 1, { cause: EntityDamageCause.projectile, damagingEntity: owner });
          }
        }
      } catch { }
    },

    onEntityHurtBefore(event, multiplier) {
      try {
        const target = event.hurtEntity;
        const source = event.damageSource?.damagingEntity;
        const cause = String(event.damageSource?.cause || "");
        if (UNDEAD.has(target.typeId) && FIRE_CAUSES.has(cause)) {
          event.cancel = true;
          try { target.extinguishFire(false); } catch { }
          return;
        }
        const projectile = event.damageSource?.damagingProjectile;
        const owner = projectile?.getComponent?.("minecraft:projectile")?.owner;
        if (target.typeId === PLAYER && cause === EntityDamageCause.projectile && owner && UNDEAD.has(owner.typeId)) {
          event.damage = Math.min(Number(event.damage) || 2, 2 * multiplier);
        }
        if (target.typeId === PLAYER && cause === EntityDamageCause.wither && target.getEffect("wither")) {
          addEffect(target, "wither", 20 * 20, 2);
        }
        void source;
      } catch { }
    },

    onEntityDie(event) {
      try {
        const dead = event.deadEntity;
        if (dead.typeId === WITHER) {
          dead.dimension.spawnItem(new ItemStack("minecraft:ender_pearl", 12), dead.location);
        }
        const killer = event.damageSource?.damagingEntity;
        if (dead.typeId === "minecraft:villager" && killer?.typeId === PLAYER) {
          const witnesses = dead.dimension.getEntities({ type: "minecraft:villager", location: dead.location, maxDistance: 24 });
          if (witnesses.length > 0) {
            const golem = dead.dimension.spawnEntity("minecraft:iron_golem", dead.location);
            golem.addTag("minecraftmod_angry_witness_golem");
            try { golem.lookAt(killer.location); } catch { }
            killer.sendMessage("§c[HELL]§r Köylü cinayetine şahit olundu; demir golem doğdu.");
          }
        }
      } catch { }
    },

    onPlayerBreakBlock(event) {
      try {
        const player = event.player;
        const blockId = event.block.typeId;
        const itemId = event.itemStackBeforeBreak?.typeId || heldItem(player)?.typeId;
        if (DIRT_BLOCKS.has(blockId) && SHOVELS.has(itemId)) {
          grantDirtMilestone(player);
        }
        if (!PICKAXES.has(itemId) || !isStoneLike(blockId)) return;
        let extraDamage = 1;
        if (isDeepslate(blockId)) {
          if (itemId === "minecraft:netherite_pickaxe") extraDamage = 0;
          else if (itemId === "minecraft:diamond_pickaxe") extraDamage = 1;
          else extraDamage = 999999;
        }
        if (extraDamage > 0) damageHeldTool(player, extraDamage);
      } catch (error) {
        log("Tool durability rule failed: " + error);
      }
    },

    onItemUse(event) {
      try {
        const player = event.source;
        if (player?.typeId !== PLAYER) return;
        const itemId = event.itemStack?.typeId;
        if (itemId === "minecraft:fishing_rod") {
          player.setDynamicProperty("minecraftmod_unlucky_rod", true);
          if (Math.random() < 0.25) spawnFishingTrident(player, 1);
        }
      } catch { }
    },

    onItemCompleteUse(event) {
      try {
        const player = event.source;
        if (player?.typeId === PLAYER && player.isInWater && event.itemStack?.typeId === "minecraft:enchanted_golden_apple") {
          applyUnderwaterGoldenApple(player);
        }
      } catch { }
    },

    onPlayerDimensionChange({ player, toDimension }) {
      try {
        if (toDimension.id === END) showTitle(player, "§5END YÜKLENİYOR...", "Ejderha uyanıyor; bekleme süresi yok.");
      } catch { }
    }
  };
}
