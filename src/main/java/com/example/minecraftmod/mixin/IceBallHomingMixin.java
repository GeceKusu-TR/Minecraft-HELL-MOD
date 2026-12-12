package com.example.minecraftmod.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public abstract class IceBallHomingMixin {
	private static final double TRACKING_CONE_COSINE = Math.cos(Math.toRadians(30.0));
	private static final double STEERING_STRENGTH = 0.08;
	private static final double TARGET_SCAN_RANGE = 32.0;
	private static final double TARGET_SCAN_RANGE_SQR = TARGET_SCAN_RANGE * TARGET_SCAN_RANGE;

	@Inject(method = "tick", at = @At("HEAD"))
	private void minecraftmod$slightlyTrackIceBalls(CallbackInfo ci) {
		Projectile projectile = (Projectile)(Object)this;
		if (!(projectile instanceof IceBall iceBall) || !(iceBall.level() instanceof ServerLevel level)) {
			return;
		}

		Vec3 velocity = iceBall.getDeltaMovement();
		double speed = velocity.length();
		if (speed < 1.0E-5) {
			return;
		}

		Vec3 direction = velocity.scale(1.0 / speed);
		LivingEntity target = minecraftmod$findTarget(iceBall, level, direction);
		if (target == null) {
			return;
		}

		Vec3 toTarget = target.getEyePosition().subtract(iceBall.position());
		if (toTarget.lengthSqr() < 1.0E-5) {
			return;
		}

		Vec3 targetDirection = toTarget.normalize();
		if (direction.dot(targetDirection) < TRACKING_CONE_COSINE) {
			return;
		}

		Vec3 steeredDirection = direction.lerp(targetDirection, STEERING_STRENGTH).normalize();
		iceBall.setDeltaMovement(steeredDirection.scale(speed));
	}

	private static LivingEntity minecraftmod$findTarget(IceBall iceBall, ServerLevel level, Vec3 direction) {
		Entity owner = iceBall.getOwner();
		if (owner instanceof Mob mob && mob.getTarget() instanceof ServerPlayer player
			&& player.isAlive() && minecraftmod$canTrackTarget(iceBall, level, player)) {
			return player;
		}

		if (!(owner instanceof ServerPlayer)) {
			return null;
		}

		Mob bestTarget = null;
		double bestAlignment = TRACKING_CONE_COSINE;
		double bestDistanceSqr = Double.MAX_VALUE;
		for (Mob mob : level.getEntitiesOfClass(Mob.class, iceBall.getBoundingBox().inflate(TARGET_SCAN_RANGE), Mob::isAlive)) {
			Vec3 toMob = mob.getEyePosition().subtract(iceBall.position());
			double distanceSqr = toMob.lengthSqr();
			if (distanceSqr < 1.0E-5 || distanceSqr > TARGET_SCAN_RANGE_SQR
				|| !minecraftmod$hasLineOfSight(iceBall, level, mob)) {
				continue;
			}

			double alignment = direction.dot(toMob.normalize());
			if (alignment < TRACKING_CONE_COSINE) {
				continue;
			}

			if (alignment > bestAlignment || alignment == bestAlignment && distanceSqr < bestDistanceSqr) {
				bestTarget = mob;
				bestAlignment = alignment;
				bestDistanceSqr = distanceSqr;
			}
		}
		return bestTarget;
	}

	private static boolean minecraftmod$canTrackTarget(IceBall iceBall, ServerLevel level, LivingEntity target) {
		return target.getEyePosition().distanceToSqr(iceBall.position()) <= TARGET_SCAN_RANGE_SQR
			&& minecraftmod$hasLineOfSight(iceBall, level, target);
	}

	private static boolean minecraftmod$hasLineOfSight(IceBall iceBall, ServerLevel level, LivingEntity target) {
		return level.clip(new ClipContext(
			iceBall.position(),
			target.getEyePosition(),
			ClipContext.Block.COLLIDER,
			ClipContext.Fluid.NONE,
			iceBall
		)).getType() == HitResult.Type.MISS;
	}
}
