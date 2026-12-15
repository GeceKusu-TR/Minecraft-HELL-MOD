package com.example.minecraftmod.client;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.example.minecraftmod.MinecraftMod;
import net.minecraft.client.Minecraft;

public final class CreditsLanguageState {
	private static final String AUTO = "auto";
	private static final String TURKISH = "tr";
	private static final String ENGLISH = "en";
	private static volatile String selectedLanguage = AUTO;

	private CreditsLanguageState() {
	}

	public static void update(String language) {
		if (TURKISH.equals(language) || ENGLISH.equals(language)) {
			selectedLanguage = language;
		} else {
			selectedLanguage = AUTO;
		}
	}

	public static void clear() {
		selectedLanguage = AUTO;
	}

	public static boolean isEnglish() {
		return ENGLISH.equals(resolvedLanguage());
	}

	public static BufferedReader openCredits() {
		InputStream stream = openLanguageResource("credits_tr.json", "credits_en.json");
		if (stream == null) {
			return null;
		}
		return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
	}

	public static InputStream openLanguageResource(String turkishFile, String englishFile) {
		String language = resolvedLanguage();
		String file = ENGLISH.equals(language) ? englishFile : turkishFile;
		String resource = "/assets/minecraftmod/texts/" + file;
		InputStream stream = CreditsLanguageState.class.getResourceAsStream(resource);
		if (stream == null) {
			MinecraftMod.LOGGER.error("Language resource is missing: {}", resource);
		}
		return stream;
	}

	private static String resolvedLanguage() {
		String language = selectedLanguage;
		return AUTO.equals(language) ? automaticLanguage() : language;
	}

	private static String automaticLanguage() {
		Minecraft minecraft = Minecraft.getInstance();
		String languageCode = minecraft.options.languageCode;
		return languageCode != null && languageCode.toLowerCase(java.util.Locale.ROOT).startsWith("tr")
			? TURKISH
			: ENGLISH;
	}
}
