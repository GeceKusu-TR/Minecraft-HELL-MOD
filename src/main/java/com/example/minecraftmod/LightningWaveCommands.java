/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.network.chat.Component
 */
package com.example.minecraftmod;

import com.example.minecraftmod.CommandPermissionChecks;
import com.example.minecraftmod.LightningWaveRules;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class LightningWaveCommands {
    private LightningWaveCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)Commands.literal((String)"weather").then(((LiteralArgumentBuilder)Commands.literal((String)"ultra-thunder").requires(CommandPermissionChecks.GAMEMASTER)).executes(context -> LightningWaveCommands.start((CommandSourceStack)context.getSource()))));
    }

    private static int start(CommandSourceStack source) {
        if (!LightningWaveRules.forceUltraThunder(source.getLevel())) {
            source.sendFailure(Component.translatable("minecraftmod.command.ultra_thunder.overworld_only"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("minecraftmod.command.ultra_thunder.started"), true);
        return 1;
    }
}


