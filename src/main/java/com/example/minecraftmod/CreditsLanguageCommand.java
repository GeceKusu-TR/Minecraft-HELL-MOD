package com.example.minecraftmod;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class CreditsLanguageCommand {
	private CreditsLanguageCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("hellcredits")
			.requires(CommandPermissionChecks.GAMEMASTER)
			.then(Commands.literal("tr").executes(context -> set(context.getSource(), CreditsLanguageRules.TURKISH)))
			.then(Commands.literal("en").executes(context -> set(context.getSource(), CreditsLanguageRules.ENGLISH)))
			.then(Commands.literal("auto").executes(context -> set(context.getSource(), CreditsLanguageRules.AUTO)))
			.executes(context -> status(context.getSource())));
	}

	private static int set(CommandSourceStack source, String language) {
		ServerPlayer player = getPlayer(source);
		if (player == null) {
			return 0;
		}
		if (!ServerPlayNetworking.canSend(player, CreditsLanguagePayload.TYPE)) {
			source.sendFailure(LocalizedText.component(player, "Dil komutu için modun istemcide de kurulu olması gerekir.", "The language command requires the mod on the client."));
			return 0;
		}

		CreditsLanguageRules.setLanguage(player, language);
		source.sendSuccess(() -> Component.literal(LocalizedText.text(player, "Credits dili " + language + " olarak ayarlandı.", "Credits language set to " + language + ".")), false);
		return 1;
	}

	private static int status(CommandSourceStack source) {
		ServerPlayer player = getPlayer(source);
		if (player == null) {
			return 0;
		}

		source.sendSuccess(() -> Component.literal(LocalizedText.text(player, "Credits dili: " + CreditsLanguageRules.getLanguage(player) + ".", "Credits language: " + CreditsLanguageRules.getLanguage(player) + ".")), false);
		return 1;
	}

	private static ServerPlayer getPlayer(CommandSourceStack source) {
		if (source.getEntity() instanceof ServerPlayer player) {
			return player;
		}
		source.sendFailure(Component.literal("This command can only be used by a player."));
		return null;
	}
}
