package com.example.minecraftmod.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HappyGhast.class)
public abstract class HappyGhastHealthMixin {
	private static final double MINECRAFTMOD_HAPPY_GHAST_MAX_HEALTH = 2.0D;

	@ModifyConstant(method = "createAttributes", constant = @Constant(doubleValue = 20.0D))
	private static double minecraftmod$setHappyGhastMaxHealth(double original) {
		return MINECRAFTMOD_HAPPY_GHAST_MAX_HEALTH;
	}

	@Inject(method = "aiStep", at = @At("HEAD"))
	private void minecraftmod$capLoadedHappyGhastHealth(CallbackInfo ci) {
		HappyGhast happyGhast = (HappyGhast)(Object)this;
		if (!(happyGhast.level() instanceof ServerLevel)) {
			return;
		}

		AttributeInstance maxHealth = happyGhast.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null && maxHealth.getBaseValue() != MINECRAFTMOD_HAPPY_GHAST_MAX_HEALTH) {
			maxHealth.setBaseValue(MINECRAFTMOD_HAPPY_GHAST_MAX_HEALTH);
		}

		if (happyGhast.getHealth() > MINECRAFTMOD_HAPPY_GHAST_MAX_HEALTH) {
			happyGhast.setHealth((float)MINECRAFTMOD_HAPPY_GHAST_MAX_HEALTH);
		}
	}

	@Inject(method = "continuousHeal", at = @At("HEAD"), cancellable = true)
	private void minecraftmod$disableHappyGhastNaturalHealing(CallbackInfo ci) {
		ci.cancel();
	}
}
