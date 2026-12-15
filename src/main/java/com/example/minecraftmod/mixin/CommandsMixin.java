package com.example.minecraftmod.mixin;

import com.example.minecraftmod.NoMobCommands;
import com.example.minecraftmod.EndTermsRules;
import com.example.minecraftmod.EndPoemPreviewCommand;
import com.example.minecraftmod.LightningWaveCommands;
import com.example.minecraftmod.TestBookRules;
import com.example.minecraftmod.EndCompletionRules;
import com.example.minecraftmod.PostCreditsCountdownCommand;
import com.example.minecraftmod.CreditsLanguageCommand;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {
	@Inject(method = "registerVanillaCommands", at = @At("TAIL"))
	private static void minecraftmod$registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection commandSelection, CommandBuildContext commandBuildContext, CallbackInfo ci) {
		NoMobCommands.register(dispatcher);
		EndTermsRules.register(dispatcher);
		LightningWaveCommands.register(dispatcher);
		TestBookRules.register(dispatcher);
		EndPoemPreviewCommand.register(dispatcher);
		PostCreditsCountdownCommand.register(dispatcher);
		CreditsLanguageCommand.register(dispatcher);
	}
}

