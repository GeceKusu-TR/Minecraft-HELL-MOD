package com.example.minecraftmod;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.Portal;

/** Rules for which living entities may use a Nether portal. */
public final class NetherPortalRules {
	private NetherPortalRules() {
	}

	public static boolean shouldBlock(Entity entity, Portal portal) {
		return portal instanceof NetherPortalBlock
			&& entity instanceof LivingEntity
			&& !(entity instanceof Player);
	}
}
