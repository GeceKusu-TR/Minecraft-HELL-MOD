package com.example.minecraftmod.mixin;

import com.example.minecraftmod.HyperthermiaRules;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackWaterBottleMixin {
	@Inject(
		method = "finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;",
		at = @At("HEAD")
	)
	private void minecraftmod$coolHyperthermiaWithWaterBottle(
		Level level,
		LivingEntity entity,
		CallbackInfoReturnable<ItemStack> cir
	) {
		if (!(level instanceof ServerLevel)
			|| !(entity instanceof ServerPlayer player)
			|| !isWaterBottle((ItemStack)(Object)this)) {
			return;
		}

		HyperthermiaRules.coolWithWaterBottle(player);
		if (player.level().dimension() == Level.NETHER && player.isOnFire()) {
			player.clearFire();
		}
	}

	private static boolean isWaterBottle(ItemStack stack) {
		if (!stack.is(Items.POTION)) {
			return false;
		}

		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
		return contents != null && contents.is(Potions.WATER);
	}
}
