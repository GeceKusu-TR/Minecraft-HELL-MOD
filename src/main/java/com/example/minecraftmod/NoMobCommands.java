/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.exceptions.CommandSyntaxException
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.monster.Enemy
 *  net.minecraft.world.level.entity.EntityTypeTest
 */
package com.example.minecraftmod;

import com.example.minecraftmod.CommandPermissionChecks;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.entity.EntityTypeTest;

public final class NoMobCommands {
    private static final double SPAWN_BLOCK_RADIUS = 128.0;
    private static final double SPAWN_BLOCK_RADIUS_SQR = 16384.0;
    private static final Set<UUID> NO_MOB_PLAYERS = ConcurrentHashMap.newKeySet();

    private NoMobCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"nomob").requires(CommandPermissionChecks.GAMEMASTER)).executes(context -> NoMobCommands.enableNoMob((CommandSourceStack)context.getSource()))).then(Commands.literal((String)"off").executes(context -> NoMobCommands.disableNoMob((CommandSourceStack)context.getSource()))));
    }

    public static boolean isNoMobEnabled(ServerPlayer player) {
        return NO_MOB_PLAYERS.contains(player.getUUID());
    }

    public static void clearPlayer(UUID playerId) {
        NO_MOB_PLAYERS.remove(playerId);
    }

    public static boolean shouldBlockHostileSpawn(ServerLevel level, BlockPos pos) {
        for (ServerPlayer player : level.players()) {
            if (!NoMobCommands.isNoMobSpawnBlockedNear(player, (double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5)) continue;
            return true;
        }
        return false;
    }

    public static boolean shouldBlockHostileSpawn(ServerLevel level, Entity entity) {
        if (!(entity instanceof Enemy)) {
            return false;
        }
        for (ServerPlayer player : level.players()) {
            if (!NoMobCommands.isNoMobSpawnBlockedNear(player, entity.getX(), entity.getY(), entity.getZ())) continue;
            return true;
        }
        return false;
    }

    private static boolean isNoMobSpawnBlockedNear(ServerPlayer player, double x, double y, double z) {
        double dz;
        double dy;
        if (!NoMobCommands.isNoMobEnabled(player) || player.isCreative() || player.isSpectator()) {
            return false;
        }
        double dx = player.getX() - x;
        return dx * dx + (dy = player.getY() - y) * dy + (dz = player.getZ() - z) * dz <= 16384.0;
    }

    private static int enableNoMob(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        NO_MOB_PLAYERS.add(player.getUUID());
        int removedCount = NoMobCommands.removeMobsTargetingPlayer(player);
        source.sendSuccess(() -> Component.literal(LocalizedText.text(player,
            "NoMob açıldı. " + removedCount + " saldırgan mob yok edildi.",
            "NoMob enabled. " + removedCount + " hostile mobs were removed.")), true);
        return removedCount;
    }

    private static int disableNoMob(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        NO_MOB_PLAYERS.remove(player.getUUID());
        source.sendSuccess(() -> LocalizedText.component(player, "NoMob kapatıldı.", "NoMob disabled."), true);
        return 1;
    }

    private static int removeMobsTargetingPlayer(ServerPlayer player) {
        ServerLevel level = player.level();
        List<? extends Mob> attackers = level.getEntities(EntityTypeTest.forClass(Mob.class), mob -> mob.isAlive() && mob.getTarget() == player);
        for (Mob attacker : attackers) {
            attacker.setTarget(null);
            attacker.discard();
        }
        return attackers.size();
    }
}


