package com.example.minecraftmod.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.IceBallItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IceBallItem.class)
public abstract class IceBallItemCooldownMixin {
	private static final int ICE_BALL_COOLDOWN_TICKS = 100;

	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void minecraftmod$blockIceBallDuringCooldown(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		ItemStack heldStack = player.getItemInHand(hand);
		if (!heldStack.isEmpty() && player.getCooldowns().isOnCooldown(heldStack)) {
			cir.setReturnValue(InteractionResult.FAIL);
		}
	}

	@Inject(method = "use", at = @At("RETURN"))
	private void minecraftmod$startIceBallCooldown(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		if (level instanceof ServerLevel && cir.getReturnValue().consumesAction()) {
			player.getCooldowns().addCooldown(new ItemStack((Item)(Object)this), ICE_BALL_COOLDOWN_TICKS);
		}
	}
}
