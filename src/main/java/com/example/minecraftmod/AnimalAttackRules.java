/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Holder
 *  net.minecraft.core.Holder$Reference
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.Difficulty
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.animal.Animal
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemInstance
 *  net.minecraft.world.item.component.SwingAnimation
 *  net.minecraft.world.item.enchantment.EnchantmentHelper
 *  net.minecraft.world.item.enchantment.Enchantments
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.example.minecraftmod;

import com.example.minecraftmod.DifficultyScalingRules;
import com.example.minecraftmod.LeatherHelmetRules;
import com.example.minecraftmod.NoMobCommands;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class AnimalAttackRules {
    public static final double ANIMAL_HEALTH = 20.0;
    private static final double TARGET_RANGE = 24.0;
    private static final double HERD_ALERT_RADIUS = 8.0;
    private static final int MAX_HERD_ATTACKERS = 3;
    private static final double ATTACK_RANGE_SQR = 4.0;
    private static final double CHASE_SPEED = 1.25;
    private static final double DIRECT_CHASE_PUSH = 0.08;
    private static final int ATTACK_INTERVAL_TICKS = 10;
    public static final float UNARMORED_ATTACK_DAMAGE = 2.0f;
    public static final float FULL_LEATHER_FINAL_ATTACK_DAMAGE = 1.0f;
    public static final float FULL_ARMOR_FINAL_ATTACK_DAMAGE = 2.0f;
    public static final float FULL_LEATHER_REFLECT_DAMAGE = 20.0f;

    private AnimalAttackRules() {
    }

    public static boolean canTarget(Player player) {
        return player.isAlive() && player.level().getDifficulty() != Difficulty.PEACEFUL && !player.isCreative() && !player.isSpectator();
    }

    public static void ensureAnimalHealth(Animal animal) {
        AttributeInstance maxHealth = animal.getAttribute(Attributes.MAX_HEALTH);
        double scaledHealth = DifficultyScalingRules.more(20.0);
        if (maxHealth == null || maxHealth.getBaseValue() == scaledHealth) {
            return;
        }
        float oldMaxHealth = animal.getMaxHealth();
        maxHealth.setBaseValue(scaledHealth);
        if (animal.getHealth() >= oldMaxHealth || animal.getHealth() > animal.getMaxHealth()) {
            animal.setHealth((float)scaledHealth);
        }
    }

    public static void tickAngryAnimal(Animal animal) {
        ServerPlayer serverPlayer;
        Level level = animal.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        AnimalAttackRules.ensureAnimalHealth(animal);
        if (level2.getDifficulty() == Difficulty.PEACEFUL || !animal.isAlive() || animal.isBaby()) {
            if (animal.getTarget() instanceof Player) {
                animal.setTarget(null);
                animal.getNavigation().stop();
            }
            return;
        }
        Player target = AnimalAttackRules.nearestTarget(level2, animal);
        if (target == null) {
            animal.setTarget(null);
            return;
        }
        if (target instanceof ServerPlayer && NoMobCommands.isNoMobEnabled(serverPlayer = (ServerPlayer)target)) {
            animal.discard();
            return;
        }
        animal.setTarget((LivingEntity)target);
        animal.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        if (animal.tickCount % DifficultyScalingRules.sooner(10) == 0 || animal.getNavigation().isDone()) {
            animal.getNavigation().moveTo((Entity)target, DifficultyScalingRules.more(1.25));
        }
        AnimalAttackRules.pushTowardTarget(animal, target);
        if (animal.distanceToSqr((Entity)target) <= DifficultyScalingRules.more(4.0) && animal.hasLineOfSight((Entity)target) && animal.tickCount % DifficultyScalingRules.sooner(10) == 0) {
            AnimalAttackRules.performAnimalAttack(level2, animal, target);
        }
    }

    public static boolean performAnimalAttack(ServerLevel level, Animal animal, Player player) {
        if (!AnimalAttackRules.canTarget(player)) {
            return false;
        }
        animal.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT);
        if (LeatherHelmetRules.hasFullLeatherArmorSet(player)) {
            boolean hurt = player.hurtServer(level, animal.damageSources().mobAttack((LivingEntity)animal), DifficultyScalingRules.more(2.0f));
            if (hurt) {
                AnimalAttackRules.hurtAnimalForLeatherSet(level, (LivingEntity)animal, player);
            }
            return hurt;
        }
        return player.hurtServer(level, animal.damageSources().mobAttack((LivingEntity)animal), DifficultyScalingRules.more(2.0f));
    }

    public static float attackDamageFor(Player player, float originalAmount) {
        if (LeatherHelmetRules.hasFullLeatherArmorSet(player)) {
            return AnimalAttackRules.rawDamageForTargetFinalDamage(player, DifficultyScalingRules.more(1.0f));
        }
        if (AnimalAttackRules.hasFullArmorSet(player)) {
            return AnimalAttackRules.rawDamageForTargetFinalDamage(player, DifficultyScalingRules.more(2.0f));
        }
        return Math.max(originalAmount, DifficultyScalingRules.more(2.0f));
    }

    public static void hurtAnimalForLeatherSet(ServerLevel level, LivingEntity animal, Player player) {
        if (LeatherHelmetRules.hasFullLeatherArmorSet(player)) {
            animal.hurtServer(level, player.damageSources().thorns((Entity)player), DifficultyScalingRules.more(20.0f));
        }
    }

    public static void triggerHerdAttack(ServerLevel level, Animal victim, Player attacker) {
        if (!victim.isAlive() || victim.isBaby() || !AnimalAttackRules.canTarget(attacker)) {
            return;
        }
        int alertedAnimals = 0;
        for (Animal animal : level.getEntitiesOfClass(Animal.class, victim.getBoundingBox().inflate(DifficultyScalingRules.more(8.0)), candidate -> candidate != victim && candidate.isAlive() && !candidate.isBaby() && candidate.getTarget() != attacker)) {
            animal.setTarget((LivingEntity)attacker);
            if (++alertedAnimals < 3) continue;
            return;
        }
    }

    private static boolean hasFullArmorSet(Player player) {
        return !player.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty() && !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty() && !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    private static Player nearestTarget(ServerLevel level, Animal animal) {
        ServerPlayer nearest = null;
        double targetRange = DifficultyScalingRules.more(24.0);
        double nearestDistance = targetRange * targetRange;
        for (ServerPlayer player : level.players()) {
            double distance;
            if (!AnimalAttackRules.canTarget((Player)player) || !((distance = animal.distanceToSqr((Entity)player)) < nearestDistance)) continue;
            nearest = player;
            nearestDistance = distance;
        }
        return nearest;
    }

    private static void pushTowardTarget(Animal animal, Player target) {
        Vec3 delta = target.position().subtract(animal.position()).multiply(1.0, 0.0, 1.0);
        if (delta.lengthSqr() < 1.0E-4) {
            return;
        }
        Vec3 movement = animal.getDeltaMovement();
        Vec3 chase = delta.normalize().scale(0.08);
        animal.setDeltaMovement(movement.x * 0.65 + chase.x, movement.y, movement.z * 0.65 + chase.z);
        animal.syncVelocity = true;
    }

    private static float rawDamageForTargetFinalDamage(Player player, float targetFinalDamage) {
        float low = targetFinalDamage;
        float high = 200.0f;
        for (int i = 0; i < 24; ++i) {
            float mid = (low + high) * 0.5f;
            if (AnimalAttackRules.estimatedFinalDamage(player, mid) < targetFinalDamage) {
                low = mid;
                continue;
            }
            high = mid;
        }
        return high;
    }

    private static float estimatedFinalDamage(Player player, float rawDamage) {
        float armor = player.getArmorValue();
        float toughness = (float)player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float armorReduction = Math.min(20.0f, Math.max(armor / 5.0f, armor - rawDamage / (2.0f + toughness / 4.0f))) / 25.0f;
        float afterArmor = rawDamage * (1.0f - armorReduction);
        float protectionReduction = (float)Math.min(20, AnimalAttackRules.protectionLevel(player)) / 25.0f;
        return afterArmor * (1.0f - protectionReduction);
    }

    private static int protectionLevel(Player player) {
        Registry enchantments = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Holder.Reference protection = enchantments.getOrThrow(Enchantments.PROTECTION);
        return EnchantmentHelper.getItemEnchantmentLevel((Holder)protection, (ItemInstance)player.getItemBySlot(EquipmentSlot.HEAD)) + EnchantmentHelper.getItemEnchantmentLevel((Holder)protection, (ItemInstance)player.getItemBySlot(EquipmentSlot.CHEST)) + EnchantmentHelper.getItemEnchantmentLevel((Holder)protection, (ItemInstance)player.getItemBySlot(EquipmentSlot.LEGS)) + EnchantmentHelper.getItemEnchantmentLevel((Holder)protection, (ItemInstance)player.getItemBySlot(EquipmentSlot.FEET));
    }
}


