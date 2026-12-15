package com.example.minecraftmod.mixin;

import com.example.minecraftmod.HyperthermiaRules;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityHeatProtectionMixin {
	@WrapOperation(
		method = "hurtServer",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V"
		)
	)
	private void minecraftmod$reduceHeatDamage(
		LivingEntity entity,
		ServerLevel level,
		DamageSource damageSource,
		float amount,
		Operation<Void> original
	) {
		original.call(entity, level, damageSource, HyperthermiaRules.reduceHeatDamage(entity, damageSource, amount));
	}
}
