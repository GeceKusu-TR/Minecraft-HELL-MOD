package com.example.minecraftmod.mixin;

import com.example.minecraftmod.AdvancementRules;
import com.example.minecraftmod.CompletionHudPayload;
import com.example.minecraftmod.DeathMessageRules;
import com.example.minecraftmod.EndCompletionRules;
import com.example.minecraftmod.EndExperienceRules;
import com.example.minecraftmod.EndTermsRules;
import com.example.minecraftmod.FakePlayerRules;
import com.example.minecraftmod.FireRules;
import com.example.minecraftmod.FishingRules;
import com.example.minecraftmod.GrassCurseRules;
import com.example.minecraftmod.HyperthermiaRules;
import com.example.minecraftmod.LeatherHelmetRules;
import com.example.minecraftmod.PlayerRules;
import com.example.minecraftmod.TaxRules;
import com.example.minecraftmod.TestBookRules;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerRulesMixin {
	@Unique
	private boolean minecraftmod$completionHudSyncInitialized;

	@Unique
	private boolean minecraftmod$completionHudCompleted;

	@Unique
	private int minecraftmod$toxicWaterTicks;

	@Unique
	private int minecraftmod$toxicWaterSeconds;

	@Unique
	private int minecraftmod$airFallDamageStep;

	@Unique
	private int minecraftmod$fallAccelerationStep;

	@Unique
	private boolean minecraftmod$wasOnGround = true;

	@Unique
	private boolean minecraftmod$suppressCurrentAirborneFall;

	@Unique
	private boolean minecraftmod$sentCustomDeathMessage;

	@Inject(method = "tick", at = @At("TAIL"))
	private void minecraftmod$tickPlayerRules(CallbackInfo ci) {
		ServerPlayer player = (ServerPlayer)(Object)this;
		minecraftmod$syncCompletionHud(player);
		if (!player.isAlive() || player.isDeadOrDying()) {
			minecraftmod$resetFallState(player);
			return;
		}

		HyperthermiaRules.tick(player);
		if (TestBookRules.tick(player)) {
			minecraftmod$resetFallState(player);
			return;
		}

		minecraftmod$tickAirborneFallState(player);
		minecraftmod$tickToxicWater(player);
		minecraftmod$tickPersistentFireDamage(player);
		AdvancementRules.clearGhastFireballBurnIfNotBurning(player);
		GrassCurseRules.tickPlayer(player);
		FakePlayerRules.tick(player);
		EndExperienceRules.tick(player);
		FishingRules.curseInventoryFishingRods(player);
		LeatherHelmetRules.tickWornHelmet(player);
		AdvancementRules.grantWelcomeToHell(player);
		AdvancementRules.grantWelcomeToOverworldIfInNether(player);
		AdvancementRules.tickInventoryAdvancements(player);
		minecraftmod$fallAccelerationStep = PlayerRules.accelerateDangerousFalls(player, minecraftmod$fallAccelerationStep, minecraftmod$suppressCurrentAirborneFall);
		minecraftmod$airFallDamageStep = PlayerRules.tickAirFallDamage(player, minecraftmod$airFallDamageStep, minecraftmod$suppressCurrentAirborneFall);
	}

	@Unique
	private void minecraftmod$syncCompletionHud(ServerPlayer player) {
		boolean completed = EndCompletionRules.isCompleted(player);
		boolean hardcoreEscalated = EndCompletionRules.isHardcoreEscalated(player);
		if (!minecraftmod$completionHudSyncInitialized
			|| minecraftmod$completionHudCompleted != completed
			|| player.tickCount % 20 == 0) {
			if (ServerPlayNetworking.canSend(player, CompletionHudPayload.TYPE)) {
				ServerPlayNetworking.send(player, new CompletionHudPayload(completed, hardcoreEscalated));
			}
			minecraftmod$completionHudSyncInitialized = true;
			minecraftmod$completionHudCompleted = completed;
		}
	}

	@Inject(method = "die", at = @At("HEAD"))
	private void minecraftmod$resetFallStateOnDeath(DamageSource damageSource, CallbackInfo ci) {
		ServerPlayer player = (ServerPlayer)(Object)this;
		minecraftmod$sentCustomDeathMessage = DeathMessageRules.showRandomMessage(player, damageSource);
		AdvancementRules.clearPlayer(player.getUUID());
		EndExperienceRules.clearPlayer(player);
		EndTermsRules.onDisconnect(player);
		minecraftmod$resetFallState(player);
	}

	@Redirect(
		method = "die",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"
		)
	)
	private void minecraftmod$suppressVanillaDeathMessage(PlayerList playerList, net.minecraft.network.chat.Component message, boolean bypassHiddenChat) {
		if (!minecraftmod$sentCustomDeathMessage) {
			playerList.broadcastSystemMessage(message, bypassHiddenChat);
		}
	}

	@Unique
	private void minecraftmod$resetFallState(ServerPlayer player) {
		minecraftmod$wasOnGround = true;
		minecraftmod$suppressCurrentAirborneFall = false;
		minecraftmod$airFallDamageStep = 0;
		minecraftmod$fallAccelerationStep = 0;
		player.fallDistance = 0.0F;
	}

	@Unique
	private void minecraftmod$tickAirborneFallState(ServerPlayer player) {
		if (player.onGround()) {
			minecraftmod$resetFallState(player);
			return;
		}

		if (minecraftmod$wasOnGround) {
			minecraftmod$suppressCurrentAirborneFall = player.getDeltaMovement().y > 0.0D;
		}

		minecraftmod$wasOnGround = false;
	}

	@Unique
	private void minecraftmod$tickToxicWater(ServerPlayer player) {
		if (!TaxRules.isInToxicWater(player)) {
			minecraftmod$toxicWaterTicks = 0;
			minecraftmod$toxicWaterSeconds = 0;
			return;
		}

		minecraftmod$toxicWaterTicks++;
		if (minecraftmod$toxicWaterTicks < TaxRules.damageIntervalTicks()) {
			return;
		}

		minecraftmod$toxicWaterTicks = 0;
		int damage = TaxRules.escalatingDamage(minecraftmod$toxicWaterSeconds);
		TaxRules.damageEquipmentAndInventory(player, damage);
		minecraftmod$toxicWaterSeconds++;
	}

	@Unique
	private void minecraftmod$tickPersistentFireDamage(ServerPlayer player) {
		if (!(player.level() instanceof ServerLevel level) || player.tickCount % FireRules.playerFireDamageInterval() != 0) {
			return;
		}

		if (FireRules.shouldTakePersistentFireDamage(player)) {
			FireRules.hurtBurningPlayer(level, player);
		}
	}
}

