package com.example.minecraftmod.client.mixin;

import com.example.minecraftmod.client.VisibleTextRules;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Font.class)
public abstract class VisibleTextFontMixin {
	@ModifyVariable(
		method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;",
		at = @At("HEAD"),
		argsOnly = true
	)
	private String minecraftmod$replaceVisibleEightInString(String text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(
		method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
		at = @At("HEAD"),
		argsOnly = true
	)
	private FormattedCharSequence minecraftmod$replaceVisibleEightInFormattedSequence(FormattedCharSequence text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(
		method = "prepare8xTextOutline(Lnet/minecraft/util/FormattedCharSequence;FFI)Lnet/minecraft/client/gui/Font$PreparedText;",
		at = @At("HEAD"),
		argsOnly = true
	)
	private FormattedCharSequence minecraftmod$replaceVisibleEightInOutlinedText(FormattedCharSequence text) {
		return VisibleTextRules.replace(text);
	}
}
