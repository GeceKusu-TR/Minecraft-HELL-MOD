package com.example.minecraftmod.client.mixin;

import com.example.minecraftmod.EndCreditsFinishedPayload;
import com.example.minecraftmod.client.EndPoemTextState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.WinScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WinScreen.class)
public abstract class WinScreenCreditsFinishMixin {
	@Shadow @Final private boolean poem;
	@Unique
	private boolean minecraftmod$creditsFinishedNotified;

	@Inject(method = "respawn()V", at = @At("HEAD"))
	private void minecraftmod$notifyCreditsFinished(CallbackInfo ci) {
		if (!poem || minecraftmod$creditsFinishedNotified) {
			return;
		}
		minecraftmod$creditsFinishedNotified = true;
		boolean preview = EndPoemTextState.consumeLastPreview();
		if (ClientPlayNetworking.canSend(EndCreditsFinishedPayload.TYPE)) {
			ClientPlayNetworking.send(new EndCreditsFinishedPayload(preview));
		}
	}
}
