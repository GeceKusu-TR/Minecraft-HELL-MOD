package com.example.minecraftmod.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import com.example.minecraftmod.EndPoemDataPayload;
import com.example.minecraftmod.MinecraftMod;

public final class EndPoemTextState {
	private static EndPoemDataPayload pending;
	private static boolean lastConsumedPreview;

	private EndPoemTextState() {
	}

	public static void update(EndPoemDataPayload payload) {
		pending = payload;
		lastConsumedPreview = false;
	}

	public static void clear() {
		pending = null;
		lastConsumedPreview = false;
	}

	public static boolean consumeLastPreview() {
		boolean preview = lastConsumedPreview;
		lastConsumedPreview = false;
		return preview;
	}

	public static BufferedReader consumePoem() {
		EndPoemDataPayload snapshot = pending;
		pending = null;
		if (snapshot == null) {
			return null;
		}
		lastConsumedPreview = snapshot.preview();

		try (InputStream stream = CreditsLanguageState.openLanguageResource("end_tr.txt", "end_en.txt")) {
			if (stream == null) {
				MinecraftMod.LOGGER.error("End poem resource is missing; using the vanilla poem.");
				return null;
			}

			String poem = new String(stream.readAllBytes(), StandardCharsets.UTF_8)
				.replace("[OYUN BİTİRME SÜRESİ]", formatPlayTime(Math.max(0L, snapshot.playTimeTicks())))
				.replace("[ÖLME SAYISI]", Integer.toString(Math.max(0, snapshot.deaths())))
				.replace("[PLAY TIME]", formatPlayTime(Math.max(0L, snapshot.playTimeTicks())))
				.replace("[DEATH COUNT]", Integer.toString(Math.max(0, snapshot.deaths())));
			return new BufferedReader(new StringReader(poem));
		} catch (IOException exception) {
			MinecraftMod.LOGGER.error("Could not load the custom End poem; using the vanilla poem.", exception);
			return null;
		}
	}

	private static String formatPlayTime(long ticks) {
		long seconds = ticks / 20L;
		long days = seconds / 86_400L;
		long hours = seconds % 86_400L / 3_600L;
		long minutes = seconds % 3_600L / 60L;
		long remainingSeconds = seconds % 60L;
		boolean english = CreditsLanguageState.isEnglish();
		StringBuilder text = new StringBuilder();
		if (days > 0L) text.append(days).append(english ? " days " : " gün ");
		if (hours > 0L || days > 0L) text.append(hours).append(english ? " hours " : " saat ");
		if (minutes > 0L || hours > 0L || days > 0L) text.append(minutes).append(english ? " minutes " : " dakika ");
		return text.append(remainingSeconds).append(english ? " seconds" : " saniye").toString();
	}
}
