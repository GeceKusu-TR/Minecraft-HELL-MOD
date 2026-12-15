package com.example.minecraftmod;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public final class EndCompletionRules {
	private static final int PORTAL_SEARCH_RADIUS = 4;
	private static final int PORTAL_VERTICAL_RADIUS = 2;

	private EndCompletionRules() {
	}

	public static boolean isCompleted(ServerPlayer player) {
		return player.entityTags().contains("minecraftmod_end_completed");
	}

	public static boolean isHardcoreEscalated(ServerPlayer player) {
		return player.level().getLevelData().isHardcore()
			&& player.entityTags().contains("minecraftmod_hardcore_2x");
	}

	public static void onEndReturn(ServerPlayer player) {
		onEndReturn(player, null, null);
	}

	public static void onEndReturn(ServerPlayer player, ServerLevel sourceLevel, BlockPos sourcePosition) {
		ServerLevel level = player.level();
		if (level.dimension() != Level.OVERWORLD || isCompleted(player)) {
			return;
		}

		player.addTag("minecraftmod_end_completed");
		LightningWaveRules.onWorldCompleted(level);

		if (level.getLevelData().isHardcore()) {
			player.addTag("minecraftmod_hardcore_2x");
			DifficultyScalingRules.activateHardcoreEscalation();
		} else {
			DifficultyScalingRules.activateNormalEscalation();
		}

		ServerPlayNetworking.send(player,
			(CustomPacketPayload)new CompletionHudPayload(true, isHardcoreEscalated(player)));

		if (sourceLevel != null && sourcePosition != null) {
			closeNearbyEndPortal(sourceLevel, sourcePosition);
		}
	}

	private static void closeNearbyEndPortal(ServerLevel level, BlockPos center) {
		BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
		for (int y = -PORTAL_VERTICAL_RADIUS; y <= PORTAL_VERTICAL_RADIUS; y++) {
			for (int x = -PORTAL_SEARCH_RADIUS; x <= PORTAL_SEARCH_RADIUS; x++) {
				for (int z = -PORTAL_SEARCH_RADIUS; z <= PORTAL_SEARCH_RADIUS; z++) {
					mutable.set(center.getX() + x, center.getY() + y, center.getZ() + z);
					if (level.getBlockState(mutable).is(Blocks.END_PORTAL)) {
						level.setBlock(mutable, Blocks.AIR.defaultBlockState(), 3);
					}
				}
			}
		}
	}
}
