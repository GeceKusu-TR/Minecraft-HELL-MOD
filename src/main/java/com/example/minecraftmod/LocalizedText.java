package com.example.minecraftmod;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/** Keeps player-facing server messages in the language selected by that player. */
public final class LocalizedText {
	private LocalizedText() {
	}

	public static boolean isEnglish(ServerPlayer player) {
		return player != null && CreditsLanguageRules.isEnglish(player);
	}

	public static String text(ServerPlayer player, String turkish, String english) {
		return isEnglish(player) ? english : turkish;
	}

	public static MutableComponent component(ServerPlayer player, String turkish, String english) {
		return Component.literal(text(player, turkish, english));
	}
}
