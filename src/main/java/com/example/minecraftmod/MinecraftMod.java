package com.example.minecraftmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MinecraftMod implements ModInitializer {
	public static final String MOD_ID = "minecraftmod";
	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(CompletionHudPayload.TYPE, CompletionHudPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(LightningWaveFlashPayload.TYPE, LightningWaveFlashPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(DeathMessagePayload.TYPE, DeathMessagePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(EndPoemDataPayload.TYPE, EndPoemDataPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(CreditsLanguagePayload.TYPE, CreditsLanguagePayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ClientLanguagePayload.TYPE, ClientLanguagePayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(EndCreditsFinishedPayload.TYPE, EndCreditsFinishedPayload.CODEC);
		EndPoemRunTracker.registerEvents();
		PostCreditsCountdownRules.registerEvents();
		ServerLifecycleEvents.SERVER_STARTING.register(server -> DifficultyScalingRules.reset());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> DifficultyScalingRules.reset());
		ServerPlayNetworking.registerGlobalReceiver(EndCreditsFinishedPayload.TYPE, (payload, context) ->
			context.server().execute(() -> {
				if (!payload.preview()) {
					PostCreditsCountdownRules.startAfterCredits(context.player());
				}
			}));
		ServerPlayNetworking.registerGlobalReceiver(ClientLanguagePayload.TYPE, (payload, context) ->
			context.server().execute(() -> CreditsLanguageRules.updateClientLanguage(context.player(), payload.language())));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			EndPoemRunTracker.onPlayerJoin(handler.player);
			PostCreditsCountdownRules.onPlayerJoin(handler.player);
			HyperthermiaRules.onPlayerJoin(handler.player);
			CreditsLanguageRules.onPlayerJoin(handler.player);
			DifficultyScalingRules.restoreFromPlayer(handler.player);
			boolean completed = EndCompletionRules.isCompleted(handler.player);
			boolean hardcoreEscalated = EndCompletionRules.isHardcoreEscalated(handler.player);
			ServerPlayNetworking.send(handler.player, new CompletionHudPayload(completed, hardcoreEscalated));
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> EndPoemRunTracker.onPlayerDisconnect(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> PostCreditsCountdownRules.onPlayerDisconnect(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> HyperthermiaRules.onPlayerDisconnect(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> CreditsLanguageRules.onPlayerDisconnect(handler.player));
		ServerLifecycleEvents.SERVER_STOPPING.register(EndPoemRunTracker::onServerStopping);
		ServerLifecycleEvents.SERVER_STOPPING.register(PostCreditsCountdownRules::onServerStopping);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> HyperthermiaRules.clearAll());
		OxygenEffects.bootstrap();
		HyperthermiaEffects.bootstrap();
		LOGGER.info("Minecraft Mod baslatildi.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}

