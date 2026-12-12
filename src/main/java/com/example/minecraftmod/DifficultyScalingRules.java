/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 */
package com.example.minecraftmod;

import net.minecraft.server.level.ServerPlayer;

public final class DifficultyScalingRules {
    public static final String COMPLETED_TAG = "minecraftmod_end_completed";
    public static final String HARDCORE_ESCALATED_TAG = "minecraftmod_hardcore_2x";
    private static final double BASE_MULTIPLIER = 1.0;
    private static final double FIRST_CLEAR_MULTIPLIER = 1.5;
    private static final double HARDCORE_CLEAR_MULTIPLIER = 2.0;
    private static volatile double activeMultiplier = 1.0;

    private DifficultyScalingRules() {
    }

    public static void reset() {
        activeMultiplier = 1.0;
    }

    public static void activateNormalEscalation() {
        activeMultiplier = 1.5;
    }

    public static void activateHardcoreEscalation() {
        activeMultiplier = 2.0;
    }

    public static void restoreFromPlayer(ServerPlayer player) {
        DifficultyScalingRules.restoreFromCompletion(player.level().getLevelData().isHardcore(), player.entityTags().contains(COMPLETED_TAG));
    }

    static void restoreFromCompletion(boolean hardcore, boolean completed) {
        if (!completed) {
            return;
        }
        if (hardcore) {
            DifficultyScalingRules.activateHardcoreEscalation();
        } else {
            DifficultyScalingRules.activateNormalEscalation();
        }
    }

    public static double multiplier() {
        return activeMultiplier;
    }

    public static int more(int base) {
        return Math.max(1, (int)Math.ceil((double)base * activeMultiplier));
    }

    public static float more(float base) {
        return (float)((double)base * activeMultiplier);
    }

    public static double more(double base) {
        return base * activeMultiplier;
    }

    public static int sooner(int base) {
        return Math.max(1, (int)Math.floor((double)base / activeMultiplier));
    }
}


