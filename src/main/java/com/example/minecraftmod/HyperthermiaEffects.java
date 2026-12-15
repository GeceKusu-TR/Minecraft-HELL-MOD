package com.example.minecraftmod;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public final class HyperthermiaEffects {
	private static final String MOD_ID = "minecraftmod";
	private static boolean bootstrapped;

	public static Holder<MobEffect> HYPERTHERMIA;
	public static Holder<MobEffect> HYPERTHERMIA_PROTECTION;
	public static final Identifier HYPERTHERMIA_SPRITE = MinecraftMod.id("mob_effect/hipertermi");
	public static final Identifier HYPERTHERMIA_PROTECTION_SPRITE = MinecraftMod.id("mob_effect/hipertermi_korumasi");

	private HyperthermiaEffects() {
	}

	public static synchronized void bootstrap() {
		if (bootstrapped) {
			return;
		}

		HYPERTHERMIA = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT,
			Identifier.fromNamespaceAndPath(MOD_ID, "hipertermi"),
			new HyperthermiaMobEffect()
		);
		HYPERTHERMIA_PROTECTION = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT,
			Identifier.fromNamespaceAndPath(MOD_ID, "hipertermi_korumasi"),
			new HyperthermiaProtectionMobEffect()
		);
		bootstrapped = true;
	}
}
