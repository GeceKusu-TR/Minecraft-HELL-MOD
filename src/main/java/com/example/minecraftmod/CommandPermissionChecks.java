/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.server.permissions.PermissionCheck
 *  net.minecraft.server.permissions.PermissionCheck$Require
 *  net.minecraft.server.permissions.PermissionProviderCheck
 *  net.minecraft.server.permissions.Permissions
 */
package com.example.minecraftmod;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.Permissions;

public final class CommandPermissionChecks {
    public static final PermissionProviderCheck<CommandSourceStack> GAMEMASTER = new PermissionProviderCheck((PermissionCheck)new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));

    private CommandPermissionChecks() {
    }
}


