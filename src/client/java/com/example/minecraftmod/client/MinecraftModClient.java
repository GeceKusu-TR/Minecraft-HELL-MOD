package com.example.minecraftmod.client;

import com.example.minecraftmod.CompletionHudPayload;
import com.example.minecraftmod.ClientLanguagePayload;
import com.example.minecraftmod.CreditsLanguagePayload;
import com.example.minecraftmod.LightningWaveFlashPayload;
import com.example.minecraftmod.DeathMessagePayload;
import com.example.minecraftmod.EndPoemDataPayload;
import com.example.minecraftmod.MinecraftMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.network.chat.Component;

public class MinecraftModClient implements ClientModInitializer {
	private static final Component HARD_MODE_LABEL = Component.literal("[1.5x HARD]");
	private static final int HARD_MODE_RED = 0xFFFF3333;

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(CompletionHudPayload.TYPE, (payload, context) ->
			context.client().execute(() -> HardModeHudState.setCompleted(payload.completed(), payload.hardcoreEscalated())));
		ClientPlayNetworking.registerGlobalReceiver(LightningWaveFlashPayload.TYPE, (payload, context) ->
			context.client().execute(() -> {
				if (context.client().level != null) {
					context.client().level.setSkyFlashTime(payload.durationTicks());
				}
			}));
		ClientPlayNetworking.registerGlobalReceiver(DeathMessagePayload.TYPE, (payload, context) ->
			context.client().execute(() -> DeathMessageHudState.setMessage(payload.message())));
		ClientPlayNetworking.registerGlobalReceiver(EndPoemDataPayload.TYPE, (payload, context) -> {
			// Keep the snapshot in packet order with the following vanilla WIN_GAME event.
			EndPoemTextState.update(payload);
			if (payload.preview()) {
				Minecraft client = context.client();
				client.setScreenAndShow(new WinScreen(true, () -> client.setScreenAndShow(null)));
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(CreditsLanguagePayload.TYPE, (payload, context) ->
			context.client().execute(() -> CreditsLanguageState.update(payload.language())));
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			if (ClientPlayNetworking.canSend(ClientLanguagePayload.TYPE)) {
				String languageCode = client.options.languageCode;
				String language = languageCode != null
					&& languageCode.toLowerCase(java.util.Locale.ROOT).startsWith("tr")
					? "tr"
					: "en";
				ClientPlayNetworking.send(new ClientLanguagePayload(language));
			}
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			HardModeHudState.setCompleted(false, false);
			DeathMessageHudState.clear();
			EndPoemTextState.clear();
			CreditsLanguageState.clear();
		});
		HudElementRegistry.addFirst(MinecraftMod.id("hard_mode_label"), guiGraphics -> {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft.level != null && HardModeHudState.shouldRender()) {
				guiGraphics.text(minecraft.font, HardModeHudState.label(), 4, 4, HARD_MODE_RED, true);
			}
		});
	}
}
