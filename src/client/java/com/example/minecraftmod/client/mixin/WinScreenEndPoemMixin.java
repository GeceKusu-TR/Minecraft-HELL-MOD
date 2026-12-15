package com.example.minecraftmod.client.mixin;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import com.example.minecraftmod.client.EndPoemTextState;
import com.example.minecraftmod.client.CreditsLanguageState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WinScreen.class)
public abstract class WinScreenEndPoemMixin {
	@Shadow @Final private static Identifier END_POEM_LOCATION;
	@Shadow @Final private static Identifier CREDITS_LOCATION;
	@Shadow @Final private static Identifier POSTCREDITS_LOCATION;

	// The opening poem and postcredits share addPoemFile, but have different resource IDs.
	@WrapOperation(method = "wrapCreditsIO", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/server/packs/resources/ResourceManager;openAsReader(Lnet/minecraft/resources/Identifier;)Ljava/io/BufferedReader;"))
	private BufferedReader minecraftmod$openEndPoem(ResourceManager resources, Identifier id,
			Operation<BufferedReader> original) {
		if (END_POEM_LOCATION.equals(id)) {
			BufferedReader poem = EndPoemTextState.consumePoem();
			if (poem != null) {
				return poem;
			}
		}
		if (CREDITS_LOCATION.equals(id)) {
			BufferedReader credits = CreditsLanguageState.openCredits();
			if (credits != null) {
				return credits;
			}
		}
		if (POSTCREDITS_LOCATION.equals(id)) {
			InputStream postCredits = CreditsLanguageState.openLanguageResource("postcredits_tr.txt", "postcredits_en.txt");
			if (postCredits != null) {
				return new BufferedReader(new InputStreamReader(postCredits, StandardCharsets.UTF_8));
			}
		}
		return original.call(resources, id);
	}
}
