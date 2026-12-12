package com.example.minecraftmod.client.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
	@Redirect(
		method = "extractRenderState",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/SplashRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;ILnet/minecraft/client/gui/Font;F)V"
		)
	)
	private void minecraftmod$renderCustomSplash(SplashRenderer splashRenderer, GuiGraphicsExtractor guiGraphics, int width, Font font, float alpha) {
		// Source-only note from the user; intentionally never rendered in game:
		// "Evet o sayıdan nefret ediyorum. Genellikle o sayı benim uğursuz sayım oluyor.. neden hala buradasın?"
	}
}
