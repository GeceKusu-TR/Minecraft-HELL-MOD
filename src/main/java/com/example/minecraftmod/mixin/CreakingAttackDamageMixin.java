package com.example.minecraftmod.mixin;

import com.example.minecraftmod.DifficultyScalingRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.creaking.Creaking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creaking.class)
public abstract class CreakingAttackDamageMixin {
	private static final double MINECRAFTMOD_CREAKING_MAX_HEALTH = 20.0D;

	@ModifyConstant(method = "createAttributes", constant = @Constant(doubleValue = 1.0D))
	private static double minecraftmod$setCreakingMaxHealth(double original) {
		return MINECRAFTMOD_CREAKING_MAX_HEALTH;
	}

	@ModifyConstant(method = "createAttributes", constant = @Constant(doubleValue = 3.0D))
	private static double minecraftmod$setBaseCreakingAttackDamage(double original) {
		return 4.0D;
	}

	@Inject(method = "customServerAiStep", at = @At("TAIL"))
	private void minecraftmod$scaleCreakingAttackDamage(ServerLevel level, CallbackInfo ci) {
		Creaking creaking = (Creaking)(Object)this;
		AttributeInstance attackDamage = creaking.getAttribute(Attributes.ATTACK_DAMAGE);
		if (attackDamage != null) {
			attackDamage.setBaseValue(DifficultyScalingRules.more(4.0D));
		}
		minecraftmod$upgradeExistingCreakingHealth(creaking);
	}

	@Unique
	private static void minecraftmod$upgradeExistingCreakingHealth(Creaking creaking) {
		AttributeInstance maxHealth = creaking.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth == null || maxHealth.getBaseValue() == MINECRAFTMOD_CREAKING_MAX_HEALTH) {
			return;
		}

		float previousMaxHealth = creaking.getMaxHealth();
		float healthRatio = previousMaxHealth > 0.0F ? creaking.getHealth() / previousMaxHealth : 1.0F;
		maxHealth.setBaseValue(MINECRAFTMOD_CREAKING_MAX_HEALTH);
		creaking.setHealth(Math.min(creaking.getMaxHealth(), healthRatio * creaking.getMaxHealth()));
	}
}
