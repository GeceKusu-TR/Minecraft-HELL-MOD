package com.example.minecraftmod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;

/** Entity type handles for vanilla types whose public static constants were removed in 26.1. */
public final class ModEntityTypes {
	public static final EntityType<Ghast> GHAST = get("ghast");
	public static final EntityType<Enderman> ENDERMAN = get("enderman");
	public static final EntityType<Endermite> ENDERMITE = get("endermite");
	public static final EntityType<IronGolem> IRON_GOLEM = get("iron_golem");
	public static final EntityType<LightningBolt> LIGHTNING_BOLT = get("lightning_bolt");
	public static final EntityType<Silverfish> SILVERFISH = get("silverfish");
	public static final EntityType<SnowGolem> SNOW_GOLEM = get("snow_golem");
	public static final EntityType<WitherSkull> WITHER_SKULL = get("wither_skull");
	public static final EntityType<Zombie> ZOMBIE = get("zombie");

	private ModEntityTypes() {
	}

	@SuppressWarnings("unchecked")
	private static <T extends Entity> EntityType<T> get(String path) {
		return (EntityType<T>) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(path));
	}
}

