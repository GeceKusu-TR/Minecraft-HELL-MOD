package com.example.minecraftmod.mixin;

import com.example.minecraftmod.AdvancementRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Ghast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class GhastTargetAdvancementMixin {
	@Inject(method = "setTarget(Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("TAIL"))
	private void minecraftmod$grantGhastEncounterAdvancement(LivingEntity target, CallbackInfo ci) {
		if ((Object)this instanceof Ghast && target instanceof ServerPlayer player) {
			AdvancementRules.grantGhastEncounter(player);
		}
	}
}
