package com.example.minecraftmod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class HyperthermiaMobEffect extends MobEffect {
	public HyperthermiaMobEffect() {
		super(MobEffectCategory.HARMFUL, 0xE5431D);
	}

	@Override
	public Component getDisplayName() {
		return Component.translatableWithFallback(getDescriptionId(), "Hipertermi");
	}
}
