package com.example.minecraftmod.client.mixin;

import com.example.minecraftmod.HyperthermiaEffects;
import com.example.minecraftmod.MinecraftMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Hud.class)
public abstract class HyperthermiaHeartHudMixin {
	private static final int HYPERTHERMIA_HEART_COLOR = 0xFFFF9100;
	private static final Identifier HYPERTHERMIA_FULL_HEART_SPRITE = MinecraftMod.id("hud/heart/hipertermi_full");

	@Redirect(
		method = "extractHeart(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Hud$HeartType;IIZZZ)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
		)
	)
	private void minecraftmod$tintHyperthermiaHearts(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier sprite,
		int x,
		int y,
		int width,
		int height
	) {
		Player player = Minecraft.getInstance().player;
		if (player != null
			&& HyperthermiaEffects.HYPERTHERMIA != null
			&& player.hasEffect(HyperthermiaEffects.HYPERTHERMIA)
			&& isNormalHeartSprite(sprite)) {
			boolean fullHeart = isNormalFullHeartSprite(sprite);
			Identifier renderSprite = fullHeart ? HYPERTHERMIA_FULL_HEART_SPRITE : sprite;
			graphics.blitSprite(pipeline, renderSprite, x, y, width, height, fullHeart ? -1 : HYPERTHERMIA_HEART_COLOR);
			return;
		}

		graphics.blitSprite(pipeline, sprite, x, y, width, height);
	}

	private static boolean isNormalHeartSprite(Identifier sprite) {
		String path = sprite.getPath();
		return path.equals("hud/heart/full")
			|| path.equals("hud/heart/full_blinking")
			|| path.equals("hud/heart/half")
			|| path.equals("hud/heart/half_blinking")
			|| path.equals("hud/heart/hardcore_full")
			|| path.equals("hud/heart/hardcore_full_blinking")
			|| path.equals("hud/heart/hardcore_half")
			|| path.equals("hud/heart/hardcore_half_blinking");
	}

	private static boolean isNormalFullHeartSprite(Identifier sprite) {
		String path = sprite.getPath();
		return path.equals("hud/heart/full")
			|| path.equals("hud/heart/full_blinking")
			|| path.equals("hud/heart/hardcore_full")
			|| path.equals("hud/heart/hardcore_full_blinking");
	}
}
