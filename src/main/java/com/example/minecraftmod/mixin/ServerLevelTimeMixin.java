package com.example.minecraftmod.mixin;

import com.example.minecraftmod.SnowRules;
import com.example.minecraftmod.SkeletonLeaderRules;
import com.example.minecraftmod.DragonRules;
import com.example.minecraftmod.EndPortalRitualRules;
import com.example.minecraftmod.GhastRules;
import com.example.minecraftmod.GrassCurseRules;
import com.example.minecraftmod.LightningWaveRules;
import com.example.minecraftmod.PerformanceRules;
import com.example.minecraftmod.WorldAnnoyanceRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ServerLevel.class)
public abstract class ServerLevelTimeMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void minecraftmod$keepDayTimeAtNoon(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
		ServerLevel serverLevel = (ServerLevel)(Object)this;
		if (serverLevel.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
			Holder<WorldClock> clock = serverLevel.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
			ServerClockManager clockManager = serverLevel.clockManager();
			long currentTicks = clockManager.getInstance(clock).totalTicks();
			long currentTimeOfDay = Math.floorMod(currentTicks, 24_000L);
			long forcedTime = GrassCurseRules.forcedTime(serverLevel);
			clockManager.setTotalTicks(clock, currentTicks + Math.floorMod(forcedTime - currentTimeOfDay, 24_000L));
		}
		LightningWaveRules.tick(serverLevel);
		SnowRules.applyAroundPlayers(serverLevel);
		SkeletonLeaderRules.tick(serverLevel);
		DragonRules.tick(serverLevel);
		GhastRules.tick(serverLevel);
		EndPortalRitualRules.tick(serverLevel);
		WorldAnnoyanceRules.tick(serverLevel);
		PerformanceRules.enforceEndEndermanLimit(serverLevel);
	}
}

