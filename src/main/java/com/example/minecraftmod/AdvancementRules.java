/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.advancements.Advancement
 *  net.minecraft.advancements.AdvancementHolder
 *  net.minecraft.advancements.AdvancementRequirements
 *  net.minecraft.advancements.AdvancementRewards
 *  net.minecraft.advancements.AdvancementType
 *  net.minecraft.advancements.CriterionTriggerInstance
 *  net.minecraft.advancements.DisplayInfo
 *  net.minecraft.advancements.triggers.CriteriaTriggers
 *  net.minecraft.advancements.triggers.Criterion
 *  net.minecraft.advancements.triggers.CriterionTrigger
 *  net.minecraft.advancements.triggers.ImpossibleTrigger$TriggerInstance
 *  net.minecraft.advancements.triggers.PlayerTrigger$TriggerInstance
 *  net.minecraft.core.ClientAsset$ResourceTexture
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.Identifier
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.TraceableEntity
 *  net.minecraft.world.entity.boss.wither.WitherBoss
 *  net.minecraft.world.entity.monster.Enderman
 *  net.minecraft.world.entity.monster.Ghast
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.ItemStackTemplate
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.Level
 */
package com.example.minecraftmod;

import com.example.minecraftmod.FireRules;
import com.example.minecraftmod.MinecraftMod;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class AdvancementRules {
    private static final Identifier VANILLA_ENTER_NETHER_ID = Identifier.withDefaultNamespace((String)"story/enter_the_nether");
    private static final Identifier VANILLA_SUMMON_WITHER_ID = Identifier.withDefaultNamespace((String)"nether/summon_wither");
    public static final Identifier ROOT_ID = MinecraftMod.id("root");
    public static final Identifier WELCOME_TO_HELL_ID = MinecraftMod.id("welcome_to_hell");
    public static final Identifier GHAST_DEATH_ID = MinecraftMod.id("ghast_death");
    public static final Identifier DIRT_SHOVEL_ID = MinecraftMod.id("dirt_shovel");
    public static final Identifier WELCOME_TO_OVERWORLD_ID = MinecraftMod.id("welcome_to_overworld");
    public static final Identifier PIGLIN_POOP_BARTER_ID = MinecraftMod.id("piglin_poop_barter");
    public static final Identifier NPC_ENDERMAN_ID = MinecraftMod.id("npc_enderman");
    public static final Identifier WITHER_SKULLS_ID = MinecraftMod.id("wither_skulls");
    public static final Identifier WITHER_SPAWN_ID = MinecraftMod.id("wither_spawn");
    public static final Identifier WITHER_KILL_ID = MinecraftMod.id("wither_kill");
    public static final Identifier BEACON_TAX_ID = MinecraftMod.id("beacon_tax");
    public static final Identifier READ_AND_ACCEPTED_ID = MinecraftMod.id("read_and_accepted");
    public static final String ROOT_CRITERION = "root";
    public static final String WELCOME_CRITERION = "welcome";
    public static final String GHAST_DEATH_CRITERION = "ghast_death";
    public static final String DIRT_SHOVEL_CRITERION = "dirt_shovel";
    public static final String WELCOME_TO_OVERWORLD_CRITERION = "welcome_to_overworld";
    public static final String PIGLIN_POOP_BARTER_CRITERION = "piglin_poop_barter";
    public static final String NPC_ENDERMAN_CRITERION = "npc_enderman";
    public static final String WITHER_SKULLS_CRITERION = "wither_skulls";
    public static final String WITHER_SPAWN_CRITERION = "wither_spawn";
    public static final String WITHER_KILL_CRITERION = "wither_kill";
    public static final String BEACON_TAX_CRITERION = "beacon_tax";
    public static final String READ_AND_ACCEPTED_CRITERION = "read_and_accepted";
    private static boolean loggedMissingWelcomeAdvancement;
    private static boolean loggedMissingDirtShovelAdvancement;
    private static final Set<UUID> GHAST_FIREBALL_BURNING_PLAYERS;
    private static final ThreadLocal<ServerPlayer> BLOCK_PLACER;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static InteractionResult duringPlacement(ServerPlayer player, Supplier<InteractionResult> action) {
        ServerPlayer previous = BLOCK_PLACER.get();
        BLOCK_PLACER.set(player);
        try {
            InteractionResult interactionResult = action.get();
            return interactionResult;
        }
        finally {
            if (previous == null) {
                BLOCK_PLACER.remove();
            } else {
                BLOCK_PLACER.set(previous);
            }
        }
    }

    public static void grantPlacedWither(Entity entity) {
        ServerPlayer player = BLOCK_PLACER.get();
        if (entity instanceof WitherBoss && player != null && player.level() == entity.level()) {
            AdvancementRules.grantWitherSpawned(player);
        }
    }

    public static void clearPlayer(UUID playerId) {
        GHAST_FIREBALL_BURNING_PLAYERS.remove(playerId);
    }

    public static void disableConflictingVanillaAdvancements(Map<Identifier, Advancement> advancements) {
        for (Identifier id : List.of(VANILLA_ENTER_NETHER_ID, VANILLA_SUMMON_WITHER_ID)) {
            advancements.computeIfPresent(id, (key, original) -> new Advancement(original.parent(), original.display(), original.rewards(), Map.of("disabled_by_minecraftmod", AdvancementRules.impossibleCriterion()), AdvancementRequirements.allOf(List.of("disabled_by_minecraftmod")), original.sendsTelemetryEvent()));
        }
    }

    private AdvancementRules() {
    }

    public static Advancement createRootAdvancement() {
        DisplayInfo display = new DisplayInfo(new ItemStackTemplate(Items.RED_NETHER_BRICKS), (Component)Component.literal((String)"MinecraftMod"), (Component)Component.literal((String)"Welcome to the HELL"), Optional.of(new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace((String)"gui/advancements/backgrounds/nether"))), AdvancementType.TASK, false, false, false);
        return new Advancement(Optional.empty(), Optional.of(display), AdvancementRewards.EMPTY, Map.of(ROOT_CRITERION, AdvancementRules.impossibleCriterion()), AdvancementRequirements.allOf(List.of(ROOT_CRITERION)), false);
    }

    public static Advancement createWelcomeToHellAdvancement() {
        DisplayInfo display = new DisplayInfo(new ItemStackTemplate(Items.RED_NETHER_BRICKS), (Component)Component.literal((String)"Welcome to the HELL"), (Component)Component.literal((String)"Oyunu ilk defa oyna ve ghastlara dikkat et"), Optional.empty(), AdvancementType.TASK, true, true, false);
        return new Advancement(Optional.of(ROOT_ID), Optional.of(display), AdvancementRewards.EMPTY, Map.of(WELCOME_CRITERION, PlayerTrigger.TriggerInstance.tick()), AdvancementRequirements.allOf(List.of(WELCOME_CRITERION)), false);
    }

    public static Advancement createGhastDeathAdvancement() {
        DisplayInfo display = new DisplayInfo(new ItemStackTemplate(Items.GHAST_TEAR), (Component)Component.literal((String)"Ben sana dikkat et demi\u015ftim.."), (Component)Component.literal((String)"D\u00fcnyada ac\u0131mas\u0131zca ghast taraf\u0131ndan \u00f6l"), Optional.empty(), AdvancementType.TASK, true, true, false);
        return new Advancement(Optional.of(WELCOME_TO_HELL_ID), Optional.of(display), AdvancementRewards.EMPTY, Map.of(GHAST_DEATH_CRITERION, AdvancementRules.impossibleCriterion()), AdvancementRequirements.allOf(List.of(GHAST_DEATH_CRITERION)), false);
    }

    public static Advancement createDirtShovelAdvancement() {
        DisplayInfo display = new DisplayInfo(new ItemStackTemplate(Items.DIRT), (Component)Component.literal((String)"Ger\u00e7ek Hayatta B\u00f6yle"), (Component)Component.literal((String)"Herhangi bir k\u00fcrekle bir topra\u011f\u0131 k\u0131r ve pi\u015fman ol"), Optional.empty(), AdvancementType.CHALLENGE, true, true, false);
        return new Advancement(Optional.of(WELCOME_TO_HELL_ID), Optional.of(display), AdvancementRewards.EMPTY, Map.of(DIRT_SHOVEL_CRITERION, AdvancementRules.impossibleCriterion()), AdvancementRequirements.allOf(List.of(DIRT_SHOVEL_CRITERION)), false);
    }

    public static Advancement createWelcomeToOverworldAdvancement() {
        return AdvancementRules.createHiddenAdvancement(DIRT_SHOVEL_ID, new ItemStackTemplate(Items.NETHERRACK), "Welcome to the OVERWORLD", "Nether ilk defa gir. D\u00fcnyaya ho\u015f geldin.", AdvancementType.TASK, 0.0f, 2.0f, WELCOME_TO_OVERWORLD_CRITERION);
    }

    public static Advancement createPiglinPoopBarterAdvancement() {
        return AdvancementRules.createHiddenAdvancement(WELCOME_TO_OVERWORLD_ID, new ItemStackTemplate(Items.ROOTED_DIRT), "Ender incisi nerede..?", "Ender incisi i\u00e7in ba\u015fka y\u00f6ntemler ara", AdvancementType.TASK, 1.0f, 3.0f, PIGLIN_POOP_BARTER_CRITERION);
    }

    public static Advancement createNpcEndermanAdvancement() {
        return AdvancementRules.createHiddenAdvancement(PIGLIN_POOP_BARTER_ID, new ItemStackTemplate(Items.ENDER_EYE), "M\u00fchendisten ne istedin?", "Katiller ender incisi alamaz. ba\u015fka y\u00f6ntemler bul", AdvancementType.TASK, 2.0f, 3.0f, NPC_ENDERMAN_CRITERION);
    }

    public static Advancement createWitherSkullsAdvancement() {
        return AdvancementRules.createHiddenAdvancement(NPC_ENDERMAN_ID, new ItemStackTemplate(Items.WITHER_SKELETON_SKULL), "\u015eimdi wither zaman\u0131", "3 Wither kafas\u0131 elde et ve ondan 12 ender incisi al.", AdvancementType.CHALLENGE, 3.0f, 3.0f, WITHER_SKULLS_CRITERION);
    }

    public static Advancement createWitherSpawnAdvancement() {
        return AdvancementRules.createHiddenAdvancement(WITHER_SKULLS_ID, new ItemStackTemplate(Items.SOUL_SAND), "Bu kadar kolay de\u011fil", "Bir wither do\u011fur ve CEHENNEM\u0130 YA\u015eA", AdvancementType.CHALLENGE, 4.0f, 3.0f, WITHER_SPAWN_CRITERION);
    }

    public static Advancement createWitherKillAdvancement() {
        return AdvancementRules.createHiddenAdvancement(WITHER_SPAWN_ID, new ItemStackTemplate(Items.NETHER_STAR), "Sen B\u0130R CANAVARSIN", "Bir wither \u00f6ld\u00fcr ve hayat\u0131n\u0131 sorgula", AdvancementType.CHALLENGE, 5.0f, 3.0f, WITHER_KILL_CRITERION);
    }

    public static Advancement createBeaconTaxAdvancement() {
        return AdvancementRules.createHiddenAdvancement(WITHER_KILL_ID, new ItemStackTemplate(Items.BEACON), "Fener mi? Vergiye ba\u011fland\u0131.", "Nether Y\u0131ld\u0131z\u0131'n\u0131 End Ge\u00e7idi vergisine teslim et", AdvancementType.CHALLENGE, 6.0f, 3.0f, BEACON_TAX_CRITERION);
    }

    public static Advancement createReadAndAcceptedAdvancement() {
        return AdvancementRules.createHiddenAdvancement(BEACON_TAX_ID, new ItemStackTemplate(Items.WRITTEN_BOOK), "Okudum ve Kabul Ediyorum", "End kullan\u0131m ko\u015fullar\u0131n\u0131 kabul et", AdvancementType.TASK, 7.0f, 3.0f, READ_AND_ACCEPTED_CRITERION);
    }

    public static void grantWelcomeToHell(ServerPlayer player) {
        ServerLevel serverLevel = player.level();
        if (!(serverLevel instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = serverLevel;
        AdvancementHolder root = level.getServer().getAdvancements().get(ROOT_ID);
        AdvancementHolder welcome = level.getServer().getAdvancements().get(WELCOME_TO_HELL_ID);
        if (root == null || welcome == null) {
            if (!loggedMissingWelcomeAdvancement) {
                MinecraftMod.LOGGER.warn("Welcome advancement could not be found: {} or {}", (Object)ROOT_ID, (Object)WELCOME_TO_HELL_ID);
                loggedMissingWelcomeAdvancement = true;
            }
            return;
        }
        if (!player.getAdvancements().getOrStartProgress(root).isDone()) {
            player.getAdvancements().award(root, ROOT_CRITERION);
        }
        if (player.getAdvancements().getOrStartProgress(welcome).isDone()) {
            return;
        }
        player.getAdvancements().award(welcome, WELCOME_CRITERION);
    }

    public static void grantGhastDeath(ServerPlayer player, DamageSource damageSource) {
        ServerLevel serverLevel;
        if (!AdvancementRules.isGhastDeath(player, damageSource) || !((serverLevel = player.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = serverLevel;
        GHAST_FIREBALL_BURNING_PLAYERS.remove(player.getUUID());
        AdvancementRules.grantWelcomeToHell(player);
        AdvancementHolder advancement = level.getServer().getAdvancements().get(GHAST_DEATH_ID);
        if (advancement == null || player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            return;
        }
        player.getAdvancements().award(advancement, GHAST_DEATH_CRITERION);
    }

    public static void grantDirtShovel(ServerPlayer player) {
        ServerLevel serverLevel = player.level();
        if (!(serverLevel instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = serverLevel;
        AdvancementRules.grantWelcomeToHell(player);
        AdvancementHolder advancement = level.getServer().getAdvancements().get(DIRT_SHOVEL_ID);
        if (advancement == null) {
            if (!loggedMissingDirtShovelAdvancement) {
                MinecraftMod.LOGGER.warn("Dirt shovel advancement could not be found: {}", (Object)DIRT_SHOVEL_ID);
                loggedMissingDirtShovelAdvancement = true;
            }
            return;
        }
        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            return;
        }
        player.getAdvancements().award(advancement, DIRT_SHOVEL_CRITERION);
    }

    public static void grantWelcomeToOverworldIfInNether(ServerPlayer player) {
        if (player.level().dimension() == Level.NETHER) {
            AdvancementRules.revokeVanillaEnterNether(player);
            AdvancementRules.grant(player, WELCOME_TO_OVERWORLD_ID, WELCOME_TO_OVERWORLD_CRITERION);
        }
    }

    public static void revokeVanillaEnterNether(ServerPlayer player) {
        AdvancementRules.revokeCompleted(player, VANILLA_ENTER_NETHER_ID);
    }

    public static void revokeVanillaSummonWither(ServerPlayer player) {
        AdvancementRules.revokeCompleted(player, VANILLA_SUMMON_WITHER_ID);
    }

    public static void grantPiglinPoopBarter(ServerPlayer player) {
        AdvancementRules.grant(player, PIGLIN_POOP_BARTER_ID, PIGLIN_POOP_BARTER_CRITERION);
    }

    public static void grantEndermanKilled(ServerPlayer player, Entity killedEntity) {
        if (killedEntity instanceof Enderman) {
            AdvancementRules.grant(player, NPC_ENDERMAN_ID, NPC_ENDERMAN_CRITERION);
        }
    }

    public static void grantWitherSpawned(ServerPlayer player) {
        AdvancementRules.revokeVanillaSummonWither(player);
        AdvancementRules.grant(player, WITHER_SPAWN_ID, WITHER_SPAWN_CRITERION);
    }

    public static void grantWitherSpawnedNear(ServerLevel level, WitherBoss wither) {
        ServerPlayer nearestPlayer = null;
        double nearestDistance = 1024.0;
        for (ServerPlayer player : level.players()) {
            double distance = player.distanceToSqr((Entity)wither);
            if (!(distance < nearestDistance)) continue;
            nearestDistance = distance;
            nearestPlayer = player;
        }
        if (nearestPlayer != null) {
            AdvancementRules.grantWitherSpawned(nearestPlayer);
        }
    }

    public static void grantWitherKilled(ServerPlayer player, Entity killedEntity) {
        if (killedEntity instanceof WitherBoss) {
            AdvancementRules.grant(player, WITHER_KILL_ID, WITHER_KILL_CRITERION);
        }
    }

    public static void grantBeaconTax(ServerPlayer player) {
        AdvancementRules.grant(player, BEACON_TAX_ID, BEACON_TAX_CRITERION);
    }

    public static void grantReadAndAccepted(ServerPlayer player) {
        AdvancementRules.grant(player, READ_AND_ACCEPTED_ID, READ_AND_ACCEPTED_CRITERION);
    }

    public static void tickInventoryAdvancements(ServerPlayer player) {
        if (AdvancementRules.countItem(player, Items.WITHER_SKELETON_SKULL) >= 3) {
            AdvancementRules.grant(player, WITHER_SKULLS_ID, WITHER_SKULLS_CRITERION);
        }
    }

    public static void markGhastFireballBurn(ServerPlayer player) {
        GHAST_FIREBALL_BURNING_PLAYERS.add(player.getUUID());
    }

    public static void clearGhastFireballBurnIfNotBurning(ServerPlayer player) {
        if (player.getRemainingFireTicks() <= 0) {
            GHAST_FIREBALL_BURNING_PLAYERS.remove(player.getUUID());
        }
    }

    private static void revokeCompleted(ServerPlayer player, Identifier id) {
        ServerLevel serverLevel = player.level();
        if (!(serverLevel instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = serverLevel;
        AdvancementHolder advancement = level.getServer().getAdvancements().get(id);
        if (advancement == null) {
            return;
        }
        ArrayList<String> completedCriteria = new ArrayList<String>();
        for (String criterion : player.getAdvancements().getOrStartProgress(advancement).getCompletedCriteria()) {
            completedCriteria.add(criterion);
        }
        for (String criterion : completedCriteria) {
            player.getAdvancements().revoke(advancement, criterion);
        }
    }

    private static boolean isGhastDeath(ServerPlayer player, DamageSource damageSource) {
        TraceableEntity traceableEntity;
        Projectile projectile;
        Entity source = damageSource.getEntity();
        Entity directSource = damageSource.getDirectEntity();
        return source instanceof Ghast || directSource instanceof Ghast || directSource instanceof Projectile && (projectile = (Projectile)directSource).getOwner() instanceof Ghast || directSource instanceof TraceableEntity && (traceableEntity = (TraceableEntity)directSource).getOwner() instanceof Ghast || GHAST_FIREBALL_BURNING_PLAYERS.contains(player.getUUID()) && FireRules.isFireDamage(damageSource);
    }

    private static Criterion<ImpossibleTrigger.TriggerInstance> impossibleCriterion() {
        return new Criterion((CriterionTrigger)CriteriaTriggers.IMPOSSIBLE, (CriterionTriggerInstance)new ImpossibleTrigger.TriggerInstance());
    }

    private static Advancement createHiddenAdvancement(Identifier parent, ItemStackTemplate icon, String title, String description, AdvancementType type, float x, float y, String criterion) {
        DisplayInfo display = new DisplayInfo(icon, (Component)Component.literal((String)title), (Component)Component.literal((String)description), Optional.empty(), type, true, true, true);
        return new Advancement(Optional.of(parent), Optional.of(display), AdvancementRewards.EMPTY, Map.of(criterion, AdvancementRules.impossibleCriterion()), AdvancementRequirements.allOf(List.of(criterion)), false);
    }

    private static void grant(ServerPlayer player, Identifier id, String criterion) {
        ServerLevel serverLevel = player.level();
        if (!(serverLevel instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = serverLevel;
        AdvancementHolder advancement = level.getServer().getAdvancements().get(id);
        if (advancement == null || player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            return;
        }
        player.getAdvancements().award(advancement, criterion);
    }

    private static int countItem(ServerPlayer player, Item item) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); ++slot) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(item)) continue;
            count += stack.getCount();
        }
        return count;
    }

    static {
        GHAST_FIREBALL_BURNING_PLAYERS = ConcurrentHashMap.newKeySet();
        BLOCK_PLACER = new ThreadLocal();
    }
}


