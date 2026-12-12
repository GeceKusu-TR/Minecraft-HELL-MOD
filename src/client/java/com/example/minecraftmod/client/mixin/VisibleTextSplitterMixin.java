package com.example.minecraftmod.client.mixin;

import com.example.minecraftmod.client.VisibleTextRules;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(StringSplitter.class)
public abstract class VisibleTextSplitterMixin {
	@ModifyVariable(method = "stringWidth(Ljava/lang/String;)F", at = @At("HEAD"), argsOnly = true)
	private String minecraftmod$replaceVisibleEightBeforeStringMeasurement(String text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(method = "stringWidth(Lnet/minecraft/network/chat/FormattedText;)F", at = @At("HEAD"), argsOnly = true)
	private FormattedText minecraftmod$replaceVisibleEightBeforeFormattedMeasurement(FormattedText text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(method = "stringWidth(Lnet/minecraft/util/FormattedCharSequence;)F", at = @At("HEAD"), argsOnly = true)
	private FormattedCharSequence minecraftmod$replaceVisibleEightBeforeSequenceMeasurement(FormattedCharSequence text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(
		method = "splitLines(Ljava/lang/String;ILnet/minecraft/network/chat/Style;ZLnet/minecraft/client/StringSplitter$LinePosConsumer;)V",
		at = @At("HEAD"),
		argsOnly = true
	)
	private String minecraftmod$replaceVisibleEightBeforeStringLineSplitting(String text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(
		method = "splitLines(Ljava/lang/String;ILnet/minecraft/network/chat/Style;)Ljava/util/List;",
		at = @At("HEAD"),
		argsOnly = true
	)
	private String minecraftmod$replaceVisibleEightBeforeStringLineList(String text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(
		method = "splitLines(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;)Ljava/util/List;",
		at = @At("HEAD"),
		argsOnly = true
	)
	private FormattedText minecraftmod$replaceVisibleEightBeforeFormattedLineList(FormattedText text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(
		method = "splitLines(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;Ljava/util/function/BiConsumer;)V",
		at = @At("HEAD"),
		argsOnly = true
	)
	private FormattedText minecraftmod$replaceVisibleEightBeforeFormattedLineCallback(FormattedText text) {
		return VisibleTextRules.replace(text);
	}

	@ModifyVariable(
		method = "headByWidth(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;)Lnet/minecraft/network/chat/FormattedText;",
		at = @At("HEAD"),
		argsOnly = true
	)
	private FormattedText minecraftmod$replaceVisibleEightBeforeFormattedHead(FormattedText text) {
		return VisibleTextRules.replace(text);
	}
}
