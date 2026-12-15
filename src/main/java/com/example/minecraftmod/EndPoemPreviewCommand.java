package com.example.minecraftmod;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Temporary, permission-gated preview command for the End poem screen. */
public final class EndPoemPreviewCommand {
	private EndPoemPreviewCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("hell")
			.then(Commands.literal("preview-end")
				.requires(CommandPermissionChecks.GAMEMASTER)
				.executes(context -> {
					CommandSourceStack source = context.getSource();
					if (!(source.getEntity() instanceof ServerPlayer player)) {
						source.sendFailure(Component.literal("This command can only be used by a player."));
						return 0;
					}

					if (!net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, EndPoemDataPayload.TYPE)) {
						source.sendFailure(LocalizedText.component(player, "End önizlemesi için modun istemcide de kurulu olması gerekir.", "The mod must also be installed on the client for the End preview."));
						return 0;
					}

					EndPoemRunTracker.sendEndPoemData(player, true);
					source.sendSuccess(() -> LocalizedText.component(player, "End sonu önizlemesi açıldı; dünya tamamlanmış sayılmaz.", "The End preview opened; the world is not marked as completed."), false);
					return 1;
				})
			));
	}
}
