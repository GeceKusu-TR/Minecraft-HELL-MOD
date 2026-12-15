package com.example.minecraftmod.client.mixin;

import com.example.minecraftmod.client.DeathMessageHudState;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenDeathMessageCleanupMixin {
	@Inject(method = "removed", at = @At("TAIL"))
	private void minecraftmod$clearDeathMessageWhenDeathScreenCloses(CallbackInfo ci) {
		if ((Object)this instanceof DeathScreen) {
			DeathMessageHudState.clear();
		}
	}
}
