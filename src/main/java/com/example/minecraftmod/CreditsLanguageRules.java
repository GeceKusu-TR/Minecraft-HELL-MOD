package com.example.minecraftmod;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class CreditsLanguageRules {
	public static final String AUTO = "auto";
	public static final String TURKISH = "tr";
	public static final String ENGLISH = "en";
	private static final String LANGUAGE_TAG_PREFIX = "minecraftmod_credits_language:";
	private static final Map<UUID, String> CLIENT_LANGUAGES = new ConcurrentHashMap<>();

	private CreditsLanguageRules() {
	}

	public static void onPlayerJoin(ServerPlayer player) {
		CLIENT_LANGUAGES.put(player.getUUID(), TURKISH);
		sync(player);
	}

	public static void onPlayerDisconnect(ServerPlayer player) {
		CLIENT_LANGUAGES.remove(player.getUUID());
	}

	public static void updateClientLanguage(ServerPlayer player, String language) {
		String normalized = normalize(language);
		CLIENT_LANGUAGES.put(player.getUUID(), AUTO.equals(normalized) ? languageFromClient(player) : normalized);
	}

	public static void setLanguage(ServerPlayer player, String language) {
		String normalized = normalize(language);
		for (String tag : new HashSet<>(player.entityTags())) {
			if (tag.startsWith(LANGUAGE_TAG_PREFIX)) {
				player.removeTag(tag);
			}
		}

		if (!AUTO.equals(normalized)) {
			player.addTag(LANGUAGE_TAG_PREFIX + normalized);
		}
		CLIENT_LANGUAGES.put(player.getUUID(), AUTO.equals(normalized) ? languageFromClient(player) : normalized);
		sync(player);
	}

	public static String getLanguage(ServerPlayer player) {
		for (String tag : player.entityTags()) {
			if (!tag.startsWith(LANGUAGE_TAG_PREFIX)) {
				continue;
			}

			String language = tag.substring(LANGUAGE_TAG_PREFIX.length());
			if (TURKISH.equals(language) || ENGLISH.equals(language)) {
				return language;
			}
		}
		return AUTO;
	}

	public static boolean isEnglish(ServerPlayer player) {
		String selected = getLanguage(player);
		if (AUTO.equals(selected)) {
			selected = CLIENT_LANGUAGES.getOrDefault(player.getUUID(), TURKISH);
		}
		return ENGLISH.equals(selected);
	}

	private static void sync(ServerPlayer player) {
		if (ServerPlayNetworking.canSend(player, CreditsLanguagePayload.TYPE)) {
			ServerPlayNetworking.send(player, new CreditsLanguagePayload(getLanguage(player)));
		}
	}

	private static String normalize(String language) {
		if (TURKISH.equalsIgnoreCase(language)) {
			return TURKISH;
		}
		if (ENGLISH.equalsIgnoreCase(language)) {
			return ENGLISH;
		}
		return AUTO;
	}

	private static String languageFromClient(ServerPlayer player) {
		String language = player.clientInformation().language();
		return language != null && language.toLowerCase(java.util.Locale.ROOT).startsWith("tr") ? TURKISH : ENGLISH;
	}
}
