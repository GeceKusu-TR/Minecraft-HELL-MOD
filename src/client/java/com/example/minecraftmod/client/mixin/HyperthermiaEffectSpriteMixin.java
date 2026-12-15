package com.example.minecraftmod.client.mixin;

import com.example.minecraftmod.HyperthermiaEffects;
import com.example.minecraftmod.HyperthermiaMobEffect;
import com.example.minecraftmod.HyperthermiaProtectionMobEffect;
import net.minecraft.client.gui.Hud;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Hud.class)
public abstract class HyperthermiaEffectSpriteMixin {
	@Inject(method = "getMobEffectSprite", at = @At("HEAD"), cancellable = true)
	private static void minecraftmod$forceHyperthermiaEffectSprite(
		Holder<MobEffect> effect,
		CallbackInfoReturnable<Identifier> cir
	) {
		if (effect.value() instanceof HyperthermiaMobEffect) {
			cir.setReturnValue(HyperthermiaEffects.HYPERTHERMIA_SPRITE);
		} else if (effect.value() instanceof HyperthermiaProtectionMobEffect) {
			cir.setReturnValue(HyperthermiaEffects.HYPERTHERMIA_PROTECTION_SPRITE);
		}
	}
}
