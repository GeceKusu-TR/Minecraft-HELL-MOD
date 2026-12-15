package com.example.minecraftmod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;

public final class HyperthermiaRules {
	public static final int NETHER_ENTRY_PROTECTION_TICKS = 2 * 60 * 20;
	public static final int EXPOSURE_BEFORE_HYPERTHERMIA_TICKS = 2 * 60 * 20;
	public static final int DAMAGE_INTERVAL_TICKS = 20;
	public static final float HYPERTHERMIA_DAMAGE = 1.0F;

	private static final Map<UUID, ExposureState> EXPOSURE_STATES = new ConcurrentHashMap<>();
	private static final EquipmentSlot[] ARMOR_SLOTS = {
		EquipmentSlot.HEAD,
		EquipmentSlot.CHEST,
		EquipmentSlot.LEGS,
		EquipmentSlot.FEET
	};

	private HyperthermiaRules() {
	}

	public static void tick(ServerPlayer player) {
		boolean hyperthermiaWasActive = player.hasEffect(HyperthermiaEffects.HYPERTHERMIA);
		if (hyperthermiaWasActive
			&& !player.isSpectator()
			&& !player.isCreative()
			&& player.tickCount % DAMAGE_INTERVAL_TICKS == 0) {
			player.hurtServer((ServerLevel)player.level(), player.damageSources().onFire(), HYPERTHERMIA_DAMAGE);
		}

		if (player.level().dimension() != Level.NETHER
			|| player.isSpectator()
			|| player.isCreative()) {
			clearPlayer(player);
			return;
		}

		ServerLevel level = (ServerLevel)player.level();
		UUID playerId = player.getUUID();
		ExposureState previousState = EXPOSURE_STATES.get(playerId);
		if (previousState == null || previousState.level() != level) {
			startNetherEntryProtection(player, level);
			return;
		}

		if (hasFullLevelThreeProtection(player)) {
			EXPOSURE_STATES.put(playerId, new ExposureState(level, 0, previousState.entryProtectionTicks()));
			removeAutomaticEffect(player, HyperthermiaEffects.HYPERTHERMIA);
			player.addEffect(new MobEffectInstance(
				HyperthermiaEffects.HYPERTHERMIA_PROTECTION,
				MobEffectInstance.INFINITE_DURATION,
				0,
				false,
				true,
				true
			));
			return;
		}

		if (previousState.entryProtectionTicks() > 0) {
			int remainingProtection = previousState.entryProtectionTicks() - 1;
			removeAutomaticEffect(player, HyperthermiaEffects.HYPERTHERMIA_PROTECTION);
			removeAutomaticEffect(player, HyperthermiaEffects.HYPERTHERMIA);

			if (remainingProtection > 0) {
				EXPOSURE_STATES.put(playerId, new ExposureState(level, 0, remainingProtection));
				ensureEntryProtectionEffect(player, remainingProtection);
				return;
			}

			// The grace period ends on this tick: do not leave a stale protection
			// effect behind, and start hyperthermia immediately.
			player.removeEffect(HyperthermiaEffects.HYPERTHERMIA_PROTECTION);
			EXPOSURE_STATES.put(playerId, new ExposureState(level, EXPOSURE_BEFORE_HYPERTHERMIA_TICKS, 0));
			applyHyperthermia(player, hyperthermiaWasActive);
			return;
		}

		removeAutomaticEffect(player, HyperthermiaEffects.HYPERTHERMIA_PROTECTION);
		MobEffectInstance manualProtection = player.getEffect(HyperthermiaEffects.HYPERTHERMIA_PROTECTION);
		if (manualProtection != null) {
			EXPOSURE_STATES.put(playerId, new ExposureState(level, 0, 0));
			removeAutomaticEffect(player, HyperthermiaEffects.HYPERTHERMIA);
			return;
		}

		int exposure = Math.min(
			EXPOSURE_BEFORE_HYPERTHERMIA_TICKS,
			previousState.ticks() + 1
		);
		EXPOSURE_STATES.put(playerId, new ExposureState(level, exposure, 0));

		if (exposure < EXPOSURE_BEFORE_HYPERTHERMIA_TICKS) {
			removeAutomaticEffect(player, HyperthermiaEffects.HYPERTHERMIA);
			return;
		}

		applyHyperthermia(player, hyperthermiaWasActive);
	}

	public static void coolWithWaterBottle(ServerPlayer player) {
		if (player.level() instanceof ServerLevel level && level.dimension() == Level.NETHER) {
			EXPOSURE_STATES.put(player.getUUID(), new ExposureState(level, 0, 0));
		} else {
			EXPOSURE_STATES.remove(player.getUUID());
		}
		player.removeEffect(HyperthermiaEffects.HYPERTHERMIA);
	}

	public static float reduceHeatDamage(LivingEntity entity, DamageSource damageSource, float amount) {
		if (!(entity instanceof ServerPlayer player) || !isHeatDamage(damageSource)) {
			return amount;
		}

		int reduction = totalHeatReduction(player);
		return amount * (1.0F - reduction / 100.0F);
	}

	public static int totalHeatReduction(Player player) {
		int reduction = 0;
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			reduction += reductionForLevel(heatProtectionLevel(player, player.getItemBySlot(slot)));
		}
		return Math.min(100, reduction);
	}

	public static boolean hasFullLevelThreeProtection(Player player) {
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			if (heatProtectionLevel(player, player.getItemBySlot(slot)) < 3) {
				return false;
			}
		}
		return true;
	}

	public static void onPlayerJoin(ServerPlayer player) {
		clearPlayer(player);
	}

	public static void onPlayerDisconnect(ServerPlayer player) {
		EXPOSURE_STATES.remove(player.getUUID());
	}

	public static void clearAll() {
		EXPOSURE_STATES.clear();
	}

	private static boolean isHeatDamage(DamageSource damageSource) {
		return damageSource.is(DamageTypeTags.IS_FIRE)
			|| FireRules.isFireDamage(damageSource);
	}

	private static int heatProtectionLevel(Player player, ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}

		Holder<Enchantment> enchantment = player.registryAccess()
			.lookupOrThrow(Registries.ENCHANTMENT)
			.getOrThrow(HyperthermiaEnchantmentRules.HEAT_PROTECTION_ENCHANTMENT);
		return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
	}

	private static int reductionForLevel(int level) {
		return switch (Math.min(3, level)) {
			case 1 -> 10;
			case 2 -> 25;
			case 3 -> 50;
			default -> 0;
		};
	}

	private static void clearPlayer(ServerPlayer player) {
		EXPOSURE_STATES.remove(player.getUUID());
		removeAutomaticEffect(player, HyperthermiaEffects.HYPERTHERMIA);
		player.removeEffect(HyperthermiaEffects.HYPERTHERMIA_PROTECTION);
	}

	private static void startNetherEntryProtection(ServerPlayer player, ServerLevel level) {
		EXPOSURE_STATES.put(
			player.getUUID(),
			new ExposureState(level, 0, NETHER_ENTRY_PROTECTION_TICKS)
		);
		player.removeEffect(HyperthermiaEffects.HYPERTHERMIA);
		player.addEffect(new MobEffectInstance(
			HyperthermiaEffects.HYPERTHERMIA_PROTECTION,
			NETHER_ENTRY_PROTECTION_TICKS,
			0,
			false,
			true,
			true
		));
	}

	private static void ensureEntryProtectionEffect(ServerPlayer player, int remainingProtection) {
		if (!player.hasEffect(HyperthermiaEffects.HYPERTHERMIA_PROTECTION)) {
			player.addEffect(new MobEffectInstance(
				HyperthermiaEffects.HYPERTHERMIA_PROTECTION,
				remainingProtection,
				0,
				false,
				true,
				true
			));
		}
	}

	private static void applyHyperthermia(ServerPlayer player, boolean wasActive) {
		player.addEffect(new MobEffectInstance(
			HyperthermiaEffects.HYPERTHERMIA,
			MobEffectInstance.INFINITE_DURATION,
			0,
			false,
			true,
			true
		));
		if (!wasActive && player.tickCount % DAMAGE_INTERVAL_TICKS == 0) {
			player.hurtServer((ServerLevel)player.level(), player.damageSources().onFire(), HYPERTHERMIA_DAMAGE);
		}
	}

	private static void removeAutomaticEffect(ServerPlayer player, Holder<MobEffect> effect) {
		MobEffectInstance activeEffect = player.getEffect(effect);
		if (activeEffect != null && activeEffect.isInfiniteDuration()) {
			player.removeEffect(effect);
		}
	}

	private record ExposureState(ServerLevel level, int ticks, int entryProtectionTicks) {
	}
}
