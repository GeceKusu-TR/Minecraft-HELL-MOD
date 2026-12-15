package com.example.minecraftmod.mixin;

import com.example.minecraftmod.PostCreditsCountdownRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerPostCreditsModeLockMixin {
	@Inject(method = "setGameMode(Lnet/minecraft/world/level/GameType;)Z", at = @At("HEAD"), cancellable = true)
	private void minecraftmod$keepExpiredPlayerInSpectator(GameType requestedMode, CallbackInfoReturnable<Boolean> cir) {
		ServerPlayer player = (ServerPlayer)(Object)this;
		if (requestedMode != GameType.SPECTATOR && PostCreditsCountdownRules.isSpectatorLocked(player)) {
			cir.setReturnValue(false);
		}
	}
}
