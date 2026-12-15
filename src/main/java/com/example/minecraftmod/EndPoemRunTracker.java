package com.example.minecraftmod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;

/** Tracks active in-world play time and deaths per player's save, including across reconnects. */
public final class EndPoemRunTracker {
	private static final String PLAY_TICKS_TAG = "minecraftmod_end_run_ticks:";
	private static final String DEATHS_TAG = "minecraftmod_end_run_deaths:";
	private static final long SAVE_INTERVAL_TICKS = 100L;
	private static final Map<UUID, ActiveRun> ACTIVE_RUNS = new HashMap<>();

	private EndPoemRunTracker() {
	}

	public static void registerEvents() {
		ServerTickEvents.END_SERVER_TICK.register(EndPoemRunTracker::onServerTick);
	}

	public static void onPlayerJoin(ServerPlayer player) {
		ACTIVE_RUNS.put(player.getUUID(), createRun(player));
	}

	public static void onPlayerDisconnect(ServerPlayer player) {
		ActiveRun run = ACTIVE_RUNS.remove(player.getUUID());
		if (run != null) {
			persist(player, run);
		}
	}

	public static void onServerStopping(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ActiveRun run = ACTIVE_RUNS.get(player.getUUID());
			if (run != null) {
				persist(player, run);
			}
		}
		ACTIVE_RUNS.clear();
	}

	public static void sendEndPoemData(ServerPlayer player, boolean preview) {
		ActiveRun run = ACTIVE_RUNS.computeIfAbsent(player.getUUID(), ignored -> createRun(player));
		persist(player, run);
		if (ServerPlayNetworking.canSend(player, EndPoemDataPayload.TYPE)) {
			ServerPlayNetworking.send(player, new EndPoemDataPayload(run.savedPlayTicks, run.savedDeaths, preview));
		}
	}

	private static void onServerTick(MinecraftServer server) {
		long now = server.overworld().getGameTime();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ActiveRun run = ACTIVE_RUNS.computeIfAbsent(player.getUUID(), ignored -> createRun(player));
			if (now - run.lastSavedWorldTick >= SAVE_INTERVAL_TICKS) {
				persist(player, run);
			}
		}
	}

	private static ActiveRun createRun(ServerPlayer player) {
		int currentDeaths = currentDeathStat(player);
		return new ActiveRun(
			readLongTag(player, PLAY_TICKS_TAG, currentPlayTimeStat(player)),
			readIntTag(player, DEATHS_TAG, currentDeaths),
			currentDeaths,
			currentWorldTick(player)
		);
	}

	private static void persist(ServerPlayer player, ActiveRun run) {
		long now = currentWorldTick(player);
		long elapsed = Math.max(0L, now - run.lastSavedWorldTick);
		run.savedPlayTicks = saturatingAdd(run.savedPlayTicks, elapsed);
		int newDeaths = Math.max(0, currentDeathStat(player) - run.deathStatAtSave);
		run.savedDeaths = newDeaths > Integer.MAX_VALUE - run.savedDeaths ? Integer.MAX_VALUE : run.savedDeaths + newDeaths;
		run.deathStatAtSave = currentDeathStat(player);
		run.lastSavedWorldTick = now;
		writeTag(player, PLAY_TICKS_TAG, Long.toString(run.savedPlayTicks));
		writeTag(player, DEATHS_TAG, Integer.toString(run.savedDeaths));
	}

	private static long currentWorldTick(ServerPlayer player) {
		return player.level().getServer().overworld().getGameTime();
	}

	private static int currentDeathStat(ServerPlayer player) {
		return player.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS));
	}

	private static long currentPlayTimeStat(ServerPlayer player) {
		return Math.max(0, player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)));
	}

	private static long saturatingAdd(long first, long second) {
		if (second > 0L && first > Long.MAX_VALUE - second) {
			return Long.MAX_VALUE;
		}
		return first + second;
	}

	private static long readLongTag(ServerPlayer player, String prefix, long fallback) {
		for (String tag : player.entityTags()) {
			if (tag.startsWith(prefix)) {
				try {
					return Math.max(0L, Long.parseLong(tag.substring(prefix.length())));
				} catch (NumberFormatException ignored) {
					return fallback;
				}
			}
		}
		return fallback;
	}

	private static int readIntTag(ServerPlayer player, String prefix, int fallback) {
		for (String tag : player.entityTags()) {
			if (tag.startsWith(prefix)) {
				try {
					return Math.max(0, Integer.parseInt(tag.substring(prefix.length())));
				} catch (NumberFormatException ignored) {
					return fallback;
				}
			}
		}
		return fallback;
	}

	private static void writeTag(ServerPlayer player, String prefix, String value) {
		for (String tag : new HashSet<>(player.entityTags())) {
			if (tag.startsWith(prefix)) {
				player.removeTag(tag);
			}
		}
		player.addTag(prefix + value);
	}

	private static final class ActiveRun {
		private long savedPlayTicks;
		private int savedDeaths;
		private int deathStatAtSave;
		private long lastSavedWorldTick;

		private ActiveRun(long savedPlayTicks, int savedDeaths, int deathStatAtSave, long lastSavedWorldTick) {
			this.savedPlayTicks = savedPlayTicks;
			this.savedDeaths = savedDeaths;
			this.deathStatAtSave = deathStatAtSave;
			this.lastSavedWorldTick = lastSavedWorldTick;
		}
	}
}
