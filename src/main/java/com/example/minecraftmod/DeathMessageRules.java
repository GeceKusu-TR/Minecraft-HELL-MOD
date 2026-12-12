/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LightningBolt
 *  net.minecraft.world.entity.animal.golem.SnowGolem
 *  net.minecraft.world.entity.monster.Creeper
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.monster.Phantom
 *  net.minecraft.world.entity.monster.skeleton.AbstractSkeleton
 *  net.minecraft.world.entity.monster.spider.Spider
 *  net.minecraft.world.entity.monster.zombie.Zombie
 */
package com.example.minecraftmod;

import com.example.minecraftmod.DeathMessagePayload;
import com.example.minecraftmod.FireRules;
import com.example.minecraftmod.MinecraftMod;
import com.example.minecraftmod.OxygenDamageTypes;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;

public final class DeathMessageRules {
    private static final Map<String, List<String>> MESSAGES = DeathMessageRules.loadMessages();

    private DeathMessageRules() {
    }

    public static void showRandomMessage(ServerPlayer player, DamageSource damageSource) {
        if (!(player.level() instanceof ServerLevel)) {
            return;
        }
        List<String> categoryMessages = MESSAGES.get(DeathMessageRules.categoryFor(damageSource));
        if (categoryMessages == null || categoryMessages.isEmpty()) {
            categoryMessages = MESSAGES.get("Bilinmeyen");
        }
        if (categoryMessages == null || categoryMessages.isEmpty()) {
            return;
        }
        Object message = categoryMessages.get(player.getRandom().nextInt(categoryMessages.size()));
        String elapsed = DeathMessageRules.formatGameTime(player.tickCount);
        if (!((String)(message = ((String)message).replace("[OYUN \u0130\u00c7\u0130 S\u00dcRE]", elapsed))).contains(elapsed)) {
            message = "Oyunda " + elapsed + " dayanabildin. " + (String)message;
        }
        if (ServerPlayNetworking.canSend((ServerPlayer)player, DeathMessagePayload.TYPE)) {
            ServerPlayNetworking.send((ServerPlayer)player, (CustomPacketPayload)new DeathMessagePayload((String)message));
        }
    }

    private static String formatGameTime(long gameTimeTicks) {
        long totalSeconds = Math.max(0L, gameTimeTicks) / 20L;
        long hours = totalSeconds / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return hours + " saat " + minutes + " dakika " + seconds + " saniye";
        }
        return minutes + " dakika " + seconds + " saniye";
    }

    private static String categoryFor(DamageSource damageSource) {
        AbstractSkeleton skeleton;
        if (damageSource.is(DamageTypes.CACTUS)) {
            return "Modlu Kakt\u00fcs";
        }
        if (damageSource.is(DamageTypes.LAVA)) {
            return "Lav";
        }
        if (damageSource.is(DamageTypes.LIGHTNING_BOLT)) {
            LightningBolt bolt;
            Entity source = damageSource.getEntity();
            return source instanceof LightningBolt && (bolt = (LightningBolt)source).entityTags().contains("minecraftmod_ultra_thunder") ? "Ultra Y\u0131ld\u0131r\u0131m Dalgas\u0131" : "Y\u0131ld\u0131r\u0131m";
        }
        if (damageSource.is(DamageTypes.FALL)) {
            return "D\u00fc\u015fme";
        }
        if (damageSource.is(DamageTypes.DROWN)) {
            return "Bo\u011fulma";
        }
        if (damageSource.is(DamageTypeTags.IS_EXPLOSION)) {
            return "TNT ve Patlama";
        }
        if (damageSource.is(DamageTypes.IN_WALL)) {
            return "S\u0131k\u0131\u015fma";
        }
        if (damageSource.is(DamageTypes.FLY_INTO_WALL)) {
            return "D\u00fc\u015fme";
        }
        if (damageSource.is(DamageTypes.MAGIC) || damageSource.is(DamageTypes.INDIRECT_MAGIC)) {
            return "Zehir";
        }
        if (damageSource.is(OxygenDamageTypes.OXYGEN_DEPRIVATION)) {
            return "Oksijen ve Y\u00fcksek \u0130rtifa";
        }
        if (damageSource.is(DamageTypes.FREEZE)) {
            return "Donma";
        }
        Entity source = damageSource.getEntity();
        if (source instanceof SnowGolem) {
            return "Kardan Golem";
        }
        if (source instanceof AbstractSkeleton && (skeleton = (AbstractSkeleton)source).entityTags().stream().anyMatch(tag -> tag.equals("minecraftmod_skeleton_leader"))) {
            return "Lider \u0130skelet";
        }
        if (source instanceof Spider) {
            return "\u00d6r\u00fcmcek";
        }
        if (source instanceof Phantom) {
            return "Phantom";
        }
        if (source instanceof Zombie) {
            return "Zombi";
        }
        if (source instanceof Creeper) {
            return "Patlama";
        }
        if (source instanceof Monster) {
            return "Genel Mob";
        }
        if (damageSource.is(DamageTypes.STARVE)) {
            return "A\u00e7l\u0131k";
        }
        if (FireRules.isFireDamage(damageSource)) {
            return "Ate\u015f";
        }
        return "Bilinmeyen";
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static Map<String, List<String>> loadMessages() {
        try (InputStream stream = DeathMessageRules.class.getResourceAsStream("/minecraftmod/death_messages.txt");){
            if (stream == null) {
                MinecraftMod.LOGGER.error("Death message resource is missing.");
                Map<String, List<String>> map2 = Map.of();
                return map2;
            }
            Map<String, List<String>> messages = new HashMap<>();
            String[] currentCategory = new String[]{"Bilinmeyen"};
            new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).lines().map(String::trim).forEach(line -> {
                if (line.startsWith("===") && line.endsWith("===")) {
                    currentCategory[0] = line.substring(3, line.length() - 3).trim();
                } else if (!line.isEmpty() && !line.startsWith("#")) {
                    messages.computeIfAbsent(currentCategory[0], ignored -> new ArrayList<>()).add(line);
                }
            });
            Map<String, List<String>> map = messages.entrySet().stream().collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> List.copyOf(entry.getValue())));
            return map;
        }
        catch (IOException exception) {
            MinecraftMod.LOGGER.error("Could not load death messages.", (Throwable)exception);
            return Map.of();
        }
    }
}


