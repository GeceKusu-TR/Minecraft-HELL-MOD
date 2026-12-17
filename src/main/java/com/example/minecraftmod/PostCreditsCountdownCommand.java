package com.example.minecraftmod;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class PostCreditsCountdownCommand {
	private PostCreditsCountdownCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("hell")
			.then(Commands.literal("countdown")
				.requires(CommandPermissionChecks.GAMEMASTER)
				.then(Commands.literal("start").executes(context -> start(context.getSource())))
				.then(Commands.literal("status").executes(context -> status(context.getSource())))
				.then(Commands.literal("cancel").executes(context -> cancel(context.getSource())))
				.then(Commands.literal("finish").executes(context -> finish(context.getSource())))
				.then(Commands.literal("bitir").executes(context -> finish(context.getSource())))));
	}

	private static int start(CommandSourceStack source) {
		ServerPlayer player = getPlayer(source);
		if (player == null) {
			return 0;
		}
		if (!EndCompletionRules.isCompleted(player)) {
			source.sendFailure(LocalizedText.component(player, "Geri sayım End tamamlandıktan sonra kullanılabilir.", "The countdown is available after completing the End."));
			return 0;
		}
		if (PostCreditsCountdownRules.hasActiveCountdown(player)) {
			source.sendFailure(LocalizedText.component(player, "Geri sayım zaten çalışıyor.", "The countdown is already running."));
			return 0;
		}
		if (!PostCreditsCountdownRules.startFromCommand(player)) {
			source.sendFailure(LocalizedText.component(player, "Geri sayım başlatılamadı.", "The countdown could not be started."));
			return 0;
		}
		source.sendSuccess(() -> LocalizedText.component(player, "Yeni bir saatlik geri sayım başladı.", "A new one-hour countdown has started."), false);
		return 1;
	}

	private static int status(CommandSourceStack source) {
		ServerPlayer player = getPlayer(source);
		if (player == null) {
			return 0;
		}
		long remaining = PostCreditsCountdownRules.remainingTicks(player);
		if (remaining < 0L) {
			String message = PostCreditsCountdownRules.hasFinished(player)
				? LocalizedText.text(player, "Geri sayım sona erdi.", "The countdown has ended.")
				: LocalizedText.text(player, "Aktif bir geri sayım yok.", "There is no active countdown.");
			source.sendSuccess(() -> Component.literal(message), false);
			return 1;
		}
		long seconds = (remaining + 19L) / 20L;
		source.sendSuccess(() -> Component.literal(LocalizedText.text(player, "Kalan Süre: ", "Time Remaining: ")
			+ String.format(java.util.Locale.ROOT, "%02d:%02d", seconds / 60L, seconds % 60L)), false);
		return 1;
	}

	private static int cancel(CommandSourceStack source) {
		ServerPlayer player = getPlayer(source);
		if (player == null) {
			return 0;
		}
		switch (PostCreditsCountdownRules.cancelFromCommand(player)) {
			case CANCELLED -> source.sendSuccess(() -> LocalizedText.component(player,
				"Geri sayım iptal edildi.", "The countdown was cancelled."), false);
			case UNLOCKED -> source.sendSuccess(() -> LocalizedText.component(player,
				"Seyirci modu kilidi kaldırıldı.", "The spectator mode lock was removed."), false);
			case NOT_ACTIVE -> {
				source.sendFailure(LocalizedText.component(player, "Aktif bir geri sayım yok.", "There is no active countdown."));
				return 0;
			}
		}
		return 1;
	}

	private static int finish(CommandSourceStack source) {
		ServerPlayer player = getPlayer(source);
		if (player == null) {
			return 0;
		}
		if (!PostCreditsCountdownRules.finishFromCommand(player)) {
			source.sendFailure(LocalizedText.component(player, "Bitirilecek aktif bir geri sayım yok.", "There is no active countdown to finish."));
			return 0;
		}
		source.sendSuccess(() -> LocalizedText.component(player, "Geri sayım zorla bitirildi.", "The countdown was force-finished."), false);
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
