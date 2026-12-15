package com.example.minecraftmod.mixin;

import com.example.minecraftmod.NetherPortalRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Portal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityNetherPortalRestrictionMixin {
	@Inject(method = "setAsInsidePortal", at = @At("HEAD"), cancellable = true)
	private void minecraftmod$blockNonPlayerLivingEntities(
		Portal portal,
		BlockPos pos,
		CallbackInfo ci
	) {
		Entity entity = (Entity)(Object)this;
		if (NetherPortalRules.shouldBlock(entity, portal)) {
			ci.cancel();
		}
	}
}
