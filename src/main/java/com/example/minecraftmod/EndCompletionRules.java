/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 */
package com.example.minecraftmod;

import com.example.minecraftmod.CommandPermissionChecks;
import com.example.minecraftmod.CompletionHudPayload;
import com.example.minecraftmod.DifficultyScalingRules;
import com.example.minecraftmod.LightningWaveRules;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public final class EndCompletionRules {
    private static final int PORTAL_SEARCH_RADIUS = 4;
    private static final int PORTAL_VERTICAL_RADIUS = 2;

    private EndCompletionRules() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)Commands.literal((String)"hell").then(Commands.literal((String)"test").then(((LiteralArgumentBuilder)Commands.literal((String)"completion").requires(CommandPermissionChecks.GAMEMASTER)).executes(context -> {
            Entity patt0$temp = ((CommandSourceStack)context.getSource()).getEntity();
            if (patt0$temp instanceof ServerPlayer) {
                ServerPlayer player = (ServerPlayer)patt0$temp;
                EndCompletionRules.sendCompletionPreview(player);
                return 1;
            }
            return 0;
        }))));
    }

    public static void sendCompletionPreview(ServerPlayer player) {
        String elapsed = EndCompletionRules.formatGameTime(player.level().getGameTime());
        StringBuilder message = new StringBuilder();
        EndCompletionRules.appendCompletionLine(message, "Neden? nas\u0131l? bunu nas\u0131l ba\u015fard\u0131n? bu imkans\u0131zd\u0131..");
        EndCompletionRules.appendCompletionLine(message, "Herneyse oyunu " + elapsed + " s\u00fcrede bitirdin.");
        EndCompletionRules.appendCompletionLine(message, "Oyun d\u0131\u015f\u0131 olan s\u00fcreyi MAALESEF G\u00d6REM\u0130YORUM O KADARDA DE\u011e\u0130L!");
        EndCompletionRules.appendCompletionLine(message, "Herneyse.. bakal\u0131m bu sefer bu modda oyunu bitirebilecek misin? Kendine olan g\u00fcvenin varsa \u015fuan oyunu kapat!");
        EndCompletionRules.send(player, message.toString());
    }

    public static boolean isCompleted(ServerPlayer player) {
        return player.entityTags().contains("minecraftmod_end_completed");
    }

    public static boolean isHardcoreEscalated(ServerPlayer player) {
        return player.level().getLevelData().isHardcore() && player.entityTags().contains("minecraftmod_hardcore_2x");
    }

    public static void onEndReturn(ServerPlayer player) {
        EndCompletionRules.onEndReturn(player, null, null);
    }

    public static void onEndReturn(ServerPlayer player, ServerLevel sourceLevel, BlockPos sourcePosition) {
        ServerLevel level;
        ServerLevel serverLevel = player.level();
        if (!(serverLevel instanceof ServerLevel) || (level = serverLevel).dimension() != Level.OVERWORLD || EndCompletionRules.isCompleted(player)) {
            return;
        }
        player.addTag("minecraftmod_end_completed");
        LightningWaveRules.onWorldCompleted(level);
        String elapsed = EndCompletionRules.formatGameTime(level.getGameTime());
        StringBuilder completionMessage = new StringBuilder();
        if (level.getLevelData().isHardcore()) {
            player.addTag("minecraftmod_hardcore_2x");
            DifficultyScalingRules.activateHardcoreEscalation();
            EndCompletionRules.appendCompletionLine(completionMessage, "Tamam.. oyunu 2 kat zorla\u015ft\u0131r\u0131yorum yiyorsa bu sefer tekrar bitir.");
            EndCompletionRules.appendCompletionLine(completionMessage, "LANET OLSUN! Oyunu " + elapsed + " s\u00fcrede bitirdin.");
            EndCompletionRules.appendCompletionLine(completionMessage, "Oyun d\u0131\u015f\u0131 olan s\u00fcreyi MAALESEF G\u00d6REM\u0130YORUM O KADARDA DE\u011e\u0130L!");
            EndCompletionRules.appendCompletionLine(completionMessage, "Herneyse.. L\u00fctfen oyunu art\u0131k kapat. \u00c7imene dokun. L\u00fctfen..");
        } else {
            EndCompletionRules.appendCompletionLine(completionMessage, "Neden? nas\u0131l? bunu nas\u0131l ba\u015fard\u0131n? bu imkans\u0131zd\u0131..");
            EndCompletionRules.appendCompletionLine(completionMessage, "Herneyse oyunu " + elapsed + " s\u00fcrede bitirdin.");
            EndCompletionRules.appendCompletionLine(completionMessage, "Oyun d\u0131\u015f\u0131 olan s\u00fcreyi MAALESEF G\u00d6REM\u0130YORUM O KADARDA DE\u011e\u0130L!");
            EndCompletionRules.appendCompletionLine(completionMessage, "Herneyse.. bakal\u0131m bu sefer bu modda oyunu bitirebilecekmisin? Kendine olan g\u00fcvenin varsa \u015fuan oyunu kapat!");
            DifficultyScalingRules.activateNormalEscalation();
        }
        EndCompletionRules.send(player, completionMessage.toString());
        ServerPlayNetworking.send((ServerPlayer)player, (CustomPacketPayload)new CompletionHudPayload(true, EndCompletionRules.isHardcoreEscalated(player)));
        if (sourceLevel != null && sourcePosition != null) {
            EndCompletionRules.closeNearbyEndPortal(sourceLevel, sourcePosition);
        }
    }

    private static void send(ServerPlayer player, String message) {
        player.sendSystemMessage((Component)Component.literal((String)"<Oyun Mod Yap\u0131mc\u0131s\u0131> ").append((Component)Component.literal((String)message)));
    }

    private static void appendCompletionLine(StringBuilder message, String line) {
        if (message.length() > 0) {
            message.append(' ');
        }
        message.append(line);
    }

    private static String formatGameTime(long gameTimeTicks) {
        long totalSeconds = Math.max(0L, gameTimeTicks) / 20L;
        long days = totalSeconds / 86400L;
        long hours = totalSeconds % 86400L / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        StringBuilder result = new StringBuilder();
        if (days > 0L) {
            result.append(days).append(" g\u00fcn ");
        }
        if (hours > 0L || days > 0L) {
            result.append(hours).append(" saat ");
        }
        if (minutes > 0L || hours > 0L || days > 0L) {
            result.append(minutes).append(" dakika ");
        }
        result.append(seconds).append(" saniye");
        return result.toString();
    }

    private static void closeNearbyEndPortal(ServerLevel level, BlockPos center) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int y = -2; y <= 2; ++y) {
            for (int x = -4; x <= 4; ++x) {
                for (int z = -4; z <= 4; ++z) {
                    mutable.set(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (!level.getBlockState(mutable).is(Blocks.END_PORTAL)) continue;
                    level.setBlock((BlockPos)mutable, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }
}


