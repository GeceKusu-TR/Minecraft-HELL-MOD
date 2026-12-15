package com.example.minecraftmod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class HyperthermiaProtectionMobEffect extends MobEffect {
	public HyperthermiaProtectionMobEffect() {
		super(MobEffectCategory.BENEFICIAL, 0x4BB9FF);
	}

	@Override
	public Component getDisplayName() {
		return Component.translatableWithFallback(getDescriptionId(), "Hipertermi Koruması");
	}
}
