package com.example.minecraftmod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.level.GameType;

/** Runs the one-shot countdown that begins after the real End credits. */
public final class PostCreditsCountdownRules {
	private static final long COUNTDOWN_TICKS = 20L * 60L * 60L;
	private static final String DEADLINE_TAG = "minecraftmod_post_credits_deadline:";
	private static final String FINISHED_TAG = "minecraftmod_post_credits_finished";
	private static final String CREDITS_PENDING_TAG = "minecraftmod_post_credits_pending";
	private static final Map<UUID, CountdownState> ACTIVE = new HashMap<>();

	private PostCreditsCountdownRules() {
	}

	public static void registerEvents() {
		ServerTickEvents.END_SERVER_TICK.register(PostCreditsCountdownRules::onServerTick);
	}

	public static void markCreditsShown(ServerPlayer player) {
		player.addTag(CREDITS_PENDING_TAG);
	}

	public static void onPlayerJoin(ServerPlayer player) {
		removeActive(player.getUUID());
		player.removeTag(CREDITS_PENDING_TAG);
		if (player.entityTags().contains(FINISHED_TAG)) {
			player.setGameMode(GameType.SPECTATOR);
			return;
		}

		long deadline = readLongTag(player, DEADLINE_TAG, -1L);
		if (deadline < 0L) {
			return;
		}

		long now = currentWorldTick(player);
		if (deadline <= now) {
			expire(player, null);
			return;
		}
		attach(player, deadline, now);
	}

	public static void onPlayerDisconnect(ServerPlayer player) {
		removeActive(player.getUUID());
		player.removeTag(CREDITS_PENDING_TAG);
	}

	public static void onServerStopping(MinecraftServer server) {
		for (CountdownState state : ACTIVE.values()) {
			state.bossBar.removeAllPlayers();
		}
		ACTIVE.clear();
	}

	public static boolean startAfterCredits(ServerPlayer player) {
		if (!player.entityTags().contains(CREDITS_PENDING_TAG)) {
			return false;
		}
		player.removeTag(CREDITS_PENDING_TAG);
		return startCountdown(player);
	}

	public static boolean startFromCommand(ServerPlayer player) {
		resetForCommand(player);
		return startCountdown(player);
	}

	public static boolean hasActiveCountdown(ServerPlayer player) {
		long deadline = readLongTag(player, DEADLINE_TAG, -1L);
		return deadline >= 0L && deadline > currentWorldTick(player)
			&& !player.entityTags().contains(FINISHED_TAG);
	}

	public static boolean hasFinished(ServerPlayer player) {
		return player.entityTags().contains(FINISHED_TAG);
	}

	public static boolean isSpectatorLocked(ServerPlayer player) {
		return player.entityTags().contains(FINISHED_TAG);
	}

	public static long remainingTicks(ServerPlayer player) {
		long deadline = readLongTag(player, DEADLINE_TAG, -1L);
		if (deadline < 0L || player.entityTags().contains(FINISHED_TAG)) {
			return -1L;
		}
		return Math.max(0L, deadline - currentWorldTick(player));
	}

	public static CancelResult cancelFromCommand(ServerPlayer player) {
		CancelResult result = cancelResult(isSpectatorLocked(player), remainingTicks(player));
		switch (result) {
			case CANCELLED -> {
				removeActive(player.getUUID());
				removeTagsWithPrefix(player, DEADLINE_TAG);
				player.removeTag(CREDITS_PENDING_TAG);
			}
			case UNLOCKED -> resetForCommand(player);
			case NOT_ACTIVE -> { }
		}
		return result;
	}

	static CancelResult cancelResult(boolean spectatorLocked, long remainingTicks) {
		if (spectatorLocked) {
			return CancelResult.UNLOCKED;
		}
		return remainingTicks > 0L ? CancelResult.CANCELLED : CancelResult.NOT_ACTIVE;
	}

	public enum CancelResult {
		CANCELLED,
		UNLOCKED,
		NOT_ACTIVE
	}

	public static boolean finishFromCommand(ServerPlayer player) {
		if (player.entityTags().contains(FINISHED_TAG)) {
			player.setGameMode(GameType.SPECTATOR);
			return true;
		}
		if (readLongTag(player, DEADLINE_TAG, -1L) < 0L) {
			return false;
		}
		CountdownState state = ACTIVE.remove(player.getUUID());
		expire(player, state);
		return true;
	}

	private static void resetForCommand(ServerPlayer player) {
		removeActive(player.getUUID());
		removeTagsWithPrefix(player, DEADLINE_TAG);
		player.removeTag(CREDITS_PENDING_TAG);
		player.removeTag(FINISHED_TAG);
		if (player.gameMode() == GameType.SPECTATOR) {
			player.setGameMode(GameType.SURVIVAL);
		}
	}

	private static boolean startCountdown(ServerPlayer player) {
		if (!EndCompletionRules.isCompleted(player) || player.entityTags().contains(FINISHED_TAG)) {
			return false;
		}

		long now = currentWorldTick(player);
		long existingDeadline = readLongTag(player, DEADLINE_TAG, -1L);
		if (existingDeadline >= 0L) {
			if (existingDeadline > now) {
				attach(player, existingDeadline, now);
				return false;
			}
			expire(player, ACTIVE.remove(player.getUUID()));
			return false;
		}

		long deadline = now + COUNTDOWN_TICKS;
		writeDeadline(player, deadline);
		attach(player, deadline, now);
		return true;
	}

	private static void onServerTick(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (isSpectatorLocked(player) && player.gameMode() != GameType.SPECTATOR) {
				player.setGameMode(GameType.SPECTATOR);
			}
		}
		Iterator<Map.Entry<UUID, CountdownState>> iterator = ACTIVE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, CountdownState> entry = iterator.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player == null) {
				entry.getValue().bossBar.removeAllPlayers();
				iterator.remove();
				continue;
			}

			CountdownState state = entry.getValue();
			if (state.deadline <= now) {
				iterator.remove();
				expire(player, state);
			} else {
				updateBossBar(player, state, now);
			}
		}
	}

	private static CountdownState attach(ServerPlayer player, long deadline, long now) {
		removeActive(player.getUUID());
		CountdownState state = new CountdownState(
			deadline,
			new ServerBossEvent(
				UUID.randomUUID(),
				LocalizedText.component(player, "Geri sayım", "Countdown").withStyle(ChatFormatting.GREEN),
				BossBarColor.GREEN,
				BossBarOverlay.PROGRESS
			)
		);
		state.bossBar.addPlayer(player);
		ACTIVE.put(player.getUUID(), state);
		updateBossBar(player, state, now);
		return state;
	}

	private static void updateBossBar(ServerPlayer player, CountdownState state, long now) {
		long remainingTicks = Math.max(0L, state.deadline - now);
		long remainingSeconds = (remainingTicks + 19L) / 20L;
		if (remainingSeconds == state.lastDisplayedSecond) {
			return;
		}

		float progress = Math.max(0.0F, Math.min(1.0F, remainingTicks / (float)COUNTDOWN_TICKS));
		BossBarColor color = colorFor(progress);
		state.bossBar.setProgress(progress);
		if (state.color != color) {
			state.bossBar.setColor(color);
			state.color = color;
		}
		state.bossBar.setName(Component.literal(LocalizedText.text(player, "Kalan Süre: ", "Time Remaining: ") + formatRemaining(remainingTicks))
			.withStyle(color.getFormatting()));
		state.lastDisplayedSecond = remainingSeconds;
	}

	private static BossBarColor colorFor(float progress) {
		if (progress <= 0.25F) {
			return BossBarColor.RED;
		}
		if (progress <= 0.50F) {
			return BossBarColor.YELLOW;
		}
		return BossBarColor.GREEN;
	}

	private static String formatRemaining(long ticks) {
		long totalSeconds = (ticks + 19L) / 20L;
		long minutes = totalSeconds / 60L;
		long seconds = totalSeconds % 60L;
		return String.format(Locale.ROOT, "%02d:%02d", minutes, seconds);
	}

	private static void expire(ServerPlayer player, CountdownState state) {
		if (state != null) {
			state.bossBar.removeAllPlayers();
		}
		removeTagsWithPrefix(player, DEADLINE_TAG);
		player.removeTag(CREDITS_PENDING_TAG);
		player.addTag(FINISHED_TAG);
		player.sendSystemMessage(LocalizedText.component(player, "Süre doldu. Dünya artık seyirlik.", "Time is up. The world is now for viewing only.")
			.withStyle(ChatFormatting.RED), true);

		if (player.gameMode() != GameType.SPECTATOR) {
			if (player.gameMode() != GameType.SURVIVAL && player.gameMode() != GameType.ADVENTURE) {
				player.setGameMode(GameType.SURVIVAL);
			}
			if (player.isAlive()) {
				player.kill(player.level());
			}
			player.setGameMode(GameType.SPECTATOR);
		}
	}

	private static void removeActive(UUID playerId) {
		CountdownState state = ACTIVE.remove(playerId);
		if (state != null) {
			state.bossBar.removeAllPlayers();
		}
	}

	private static long currentWorldTick(ServerPlayer player) {
		return player.level().getServer().overworld().getGameTime();
	}

	private static long readLongTag(ServerPlayer player, String prefix, long fallback) {
		for (String tag : player.entityTags()) {
			if (tag.startsWith(prefix)) {
				try {
					return Long.parseLong(tag.substring(prefix.length()));
				} catch (NumberFormatException ignored) {
					return fallback;
				}
			}
		}
		return fallback;
	}

	private static void writeDeadline(ServerPlayer player, long deadline) {
		removeTagsWithPrefix(player, DEADLINE_TAG);
		player.addTag(DEADLINE_TAG + deadline);
	}

	private static void removeTagsWithPrefix(ServerPlayer player, String prefix) {
		for (String tag : new HashSet<>(player.entityTags())) {
			if (tag.startsWith(prefix)) {
				player.removeTag(tag);
			}
		}
	}

	private static final class CountdownState {
		private final long deadline;
		private final ServerBossEvent bossBar;
		private BossBarColor color = BossBarColor.GREEN;
		private long lastDisplayedSecond = -1L;

		private CountdownState(long deadline, ServerBossEvent bossBar) {
			this.deadline = deadline;
			this.bossBar = bossBar;
		}
	}
}
