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
import net.minecraft.world.entity.projectile.Projectile;

public final class DeathMessageRules {
	private static final Map<String, List<String>> MESSAGES_TR = DeathMessageRules.loadMessages("/minecraftmod/death_messages.txt");
	private static final Map<String, List<String>> MESSAGES_EN = DeathMessageRules.loadMessages("/minecraftmod/death_messages_en.txt");

    private DeathMessageRules() {
    }

    public static boolean showRandomMessage(ServerPlayer player, DamageSource damageSource) {
        if (!(player.level() instanceof ServerLevel)) {
            return false;
        }
		boolean english = CreditsLanguageRules.isEnglish(player);
		Map<String, List<String>> messages = english ? MESSAGES_EN : MESSAGES_TR;
		List<String> categoryMessages = messages.get(DeathMessageRules.categoryFor(damageSource));
        if (categoryMessages == null || categoryMessages.isEmpty()) {
			categoryMessages = messages.get("Bilinmeyen");
        }
        if (categoryMessages == null || categoryMessages.isEmpty()) {
            return false;
        }
        String message = categoryMessages.get(player.getRandom().nextInt(categoryMessages.size()));
		String elapsed = DeathMessageRules.formatGameTime(player.tickCount, english);
        message = message.replace("[OYUN \u0130\u00c7\u0130 S\u00dcRE]", elapsed);
		message = message.replace("[PLAY TIME]", elapsed);
        if (!message.contains(elapsed)) {
			message = english
				? "You lasted " + elapsed + ". " + message
				: "Oyunda " + elapsed + " dayanabildin. " + message;
        }
        if (ServerPlayNetworking.canSend((ServerPlayer)player, DeathMessagePayload.TYPE)) {
            ServerPlayNetworking.send((ServerPlayer)player, (CustomPacketPayload)new DeathMessagePayload(message));
            return true;
        }
        return false;
    }

	private static String formatGameTime(long gameTimeTicks, boolean english) {
        long totalSeconds = Math.max(0L, gameTimeTicks) / 20L;
        long hours = totalSeconds / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
			return english
				? hours + " hours " + minutes + " minutes " + seconds + " seconds"
				: hours + " saat " + minutes + " dakika " + seconds + " saniye";
        }
		return english
			? minutes + " minutes " + seconds + " seconds"
			: minutes + " dakika " + seconds + " saniye";
    }

    private static String categoryFor(DamageSource damageSource) {
        if (damageSource.is(DamageTypes.LIGHTNING_BOLT)) {
            Entity source = damageSource.getEntity();
            if (source instanceof LightningBolt bolt && bolt.entityTags().contains("minecraftmod_ultra_thunder")) {
                return "Ultra Y\u0131ld\u0131r\u0131m Dalgas\u0131";
            }
            return "Y\u0131ld\u0131r\u0131m";
        }

        String damageTypeCategory = switch (damageSource.getMsgId()) {
            case "cactus" -> "Kakt\u00fcs";
            case "lava" -> "Lava";
            case "fall", "fly_into_wall" -> "D\u00fc\u015f\u00fc\u015f";
            case "drown" -> "Bo\u011fulma";
            case "oxygen_deprivation" -> "Oksijensizlik";
            case "freeze" -> "Donma";
            case "hot_floor" -> "S\u0131cak Zemin";
            case "sweet_berry_bush" -> "Berry Bush";
            case "stalagmite" -> "Stalagmite";
            case "sonic_boom" -> "Sonic Boom";
            case "cramming" -> "Cramming";
            case "in_wall" -> "Duvara S\u0131k\u0131\u015fma";
            case "falling_block" -> "Falling Block";
            case "anvil", "falling_anvil" -> "\u00d6rs";
            case "out_of_world" -> "Void";
            case "world_border" -> "D\u00fcnya S\u0131n\u0131r\u0131";
            case "starve" -> "A\u00e7l\u0131k";
            case "magic", "indirect_magic" -> "B\u00fcy\u00fc";
            default -> null;
        };
        if (damageTypeCategory != null) {
            return damageTypeCategory;
        }

        Entity directEntity = damageSource.getDirectEntity();
        Entity damageOwner = damageSource.getEntity();
        Entity projectileOwner = directEntity instanceof Projectile projectile ? projectile.getOwner() : null;
        Entity attacker = projectileOwner != null ? projectileOwner : damageOwner;

        if (attacker instanceof AbstractSkeleton skeleton
                && skeleton.entityTags().contains("minecraftmod_skeleton_leader")) {
            return "Lider \u0130skelet";
        }
        if (directEntity != null && FishingRules.isFishingTrident(directEntity)) {
            return "Bal\u0131k\u00e7\u0131 Tridenti";
        }

        if (directEntity instanceof Projectile && attacker != null) {
            String projectileType = typeIdForEntity(directEntity);
            String attackerType = typeIdForEntity(attacker);
            if ((projectileType.equals("arrow") || projectileType.equals("spectral_arrow"))
                    && attacker instanceof AbstractSkeleton) {
                return "G\u00fcd\u00fcml\u00fc \u0130skelet Oku";
            }
            if (projectileType.equals("trident") && attackerType.equals("villager")) {
                return "K\u00f6yl\u00fc Tridenti";
            }
            if ((projectileType.equals("fireball") || projectileType.equals("small_fireball"))
                    && attackerType.equals("ghast")) {
                return "Ghast Ate\u015f Topu";
            }

            if (!(attacker instanceof net.minecraft.world.entity.player.Player)) {
                String attackerCategory = categoryForEntity(attacker);
                if (attackerCategory != null) {
                    return attackerCategory;
                }
            }
        }

        String directCategory = categoryForEntity(directEntity);
        if (directCategory != null) {
            return directCategory;
        }
        String sourceCategory = categoryForEntity(damageSource.getEntity());
        if (sourceCategory != null) {
            return sourceCategory;
        }
        if (damageSource.is(DamageTypeTags.IS_EXPLOSION)) {
            return "TNT";
        }
        if (FireRules.isFireDamage(damageSource)) {
            return "Ate\u015f";
        }
        return "Genel Canl\u0131";
    }

    private static String categoryForEntity(Entity entity) {
        if (entity == null) {
            return null;
        }
        String typeId = typeIdForEntity(entity);
        return switch (typeId) {
            case "cow" -> "\u0130nek";
            case "pig" -> "Domuz";
            case "sheep" -> "Koyun";
            case "chicken" -> "Tavuk";
            case "horse" -> "At";
            case "donkey" -> "E\u015fek";
            case "mule" -> "Kat\u0131r";
            case "wolf" -> "Kurt";
            case "goat" -> "Ke\u00e7i";
            case "bee" -> "Ar\u0131";
            case "panda" -> "Panda";
            case "polar_bear" -> "Kutup Ay\u0131s\u0131";
            case "llama" -> "Llama";
            case "hoglin" -> "Hoglin";
            case "zoglin" -> "Zoglin";
            case "piglin", "piglin_brute" -> "Piglin";
            case "zombie" -> "Zombi";
            case "zombie_villager" -> "Zombi K\u00f6yl\u00fcs\u00fc";
            case "husk" -> "Husk";
            case "drowned" -> "Bo\u011fulmu\u015f";
            case "skeleton" -> "\u0130skelet";
            case "stray" -> "Stray";
            case "bogged" -> "Bogged";
            case "wither_skeleton" -> "Wither Skeleton";
            case "creeper" -> "Creeper";
            case "spider" -> "\u00d6r\u00fcmcek";
            case "cave_spider" -> "Ma\u011fara \u00d6r\u00fcmce\u011fi";
            case "enderman" -> "Enderman";
            case "endermite" -> "Endermite";
            case "silverfish" -> "Silverfish";
            case "blaze" -> "Blaze";
            case "ghast" -> "Ghast";
            case "magma_cube" -> "Magma Cube";
            case "slime" -> "Slime";
            case "phantom" -> "Phantom";
            case "guardian" -> "Guardian";
            case "elder_guardian" -> "Elder Guardian";
            case "shulker" -> "Shulker";
            case "witch" -> "Witch";
            case "evoker" -> "Evoker";
            case "vex" -> "Vex";
            case "pillager" -> "Pillager";
            case "vindicator" -> "Vindicator";
            case "ravager" -> "Ravager";
            case "warden" -> "Warden";
            case "breeze" -> "Breeze";
            case "creaking" -> "Creaking";
            case "rabbit" -> "Katil Tav\u015fan";
            case "wither" -> "Wither";
            case "ender_dragon" -> "Ender Dragon";
            case "iron_golem" -> "Iron Golem";
            case "snow_golem" -> "Snow Golem";
            case "skeleton_horse" -> "Skeleton Horse";
            case "zombie_horse" -> "Zombie Horse";
            case "arrow" -> "Ok";
            case "spectral_arrow" -> "Spectral Arrow";
            case "trident" -> "Trident";
            case "fishing_bobber", "fishing_hook" -> "Bal\u0131k\u00e7\u0131 Tridenti";
            case "llama_spit" -> "Lama T\u00fck\u00fcr\u00fc";
            case "small_fireball", "fireball" -> "Ate\u015f Topu";
            case "dragon_fireball" -> "Dragon Fireball";
            case "wither_skull" -> "Wither Skull";
            case "shulker_bullet" -> "Shulker Bullet";
            case "wind_charge", "breeze_wind_charge" -> "Wind Charge";
            case "snowball" -> "Snowball";
            case "firework_rocket" -> "Havai Fi\u015fek";
            case "tnt" -> "TNT";
            case "end_crystal" -> "End Kristali";
            case "area_effect_cloud" -> "\u0130ksir";
            case "evoker_fangs" -> "B\u00fcy\u00fc";
            case "player" -> "Oyuncu";
            default -> null;
        };
    }

    private static String typeIdForEntity(Entity entity) {
        if (entity == null) {
            return "";
        }
        String descriptionId = entity.getType().getDescriptionId();
        int separator = descriptionId.lastIndexOf('.');
        return separator >= 0 ? descriptionId.substring(separator + 1) : descriptionId;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
	private static Map<String, List<String>> loadMessages(String resourcePath) {
		try (InputStream stream = DeathMessageRules.class.getResourceAsStream(resourcePath);){
            if (stream == null) {
				MinecraftMod.LOGGER.error("Death message resource is missing: {}", resourcePath);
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
			MinecraftMod.LOGGER.error("Could not load death messages from {}.", resourcePath, exception);
            return Map.of();
        }
    }
}


