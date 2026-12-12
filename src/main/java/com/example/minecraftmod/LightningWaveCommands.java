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
            source.sendFailure((Component)Component.literal((String)"Ultra-Thunder yaln\u0131zca Overworld'de kullan\u0131labilir."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal((String)"Ultra-Thunder ba\u015flat\u0131ld\u0131. Y\u0131ld\u0131r\u0131m Dalgas\u0131 do\u011frudan tetiklendi."), true);
        return 1;
    }
}


