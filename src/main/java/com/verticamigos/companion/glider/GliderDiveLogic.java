package com.verticamigos.companion.glider;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.venturecraft.gliders.util.GliderUtil;

/** Converts a sprint-held downward look into a faster forward glider dive. */
public final class GliderDiveLogic {
    public static final double MIN_PITCH_DEGREES = 15.0;
    public static final double FULL_PITCH_DEGREES = 75.0;
    public static final double GLIDE_DESCENT_FLOOR = -0.05;
    public static final double MAX_EXTRA_DESCENT = 0.30;
    public static final double MAX_FORWARD_ACCEL = 0.06;
    public static final double MAX_FORWARD_SPEED = 0.65;

    private GliderDiveLogic() {
    }

    public static void apply(LivingEntity entity) {
        if (!(entity instanceof PlayerEntity player)) {
            return;
        }
        if (!GliderUtil.isGlidingWithActiveGlider(player)
                || GliderUtil.isFlyingBlocked(player)
                || player.getAbilities().flying
                || !GliderDiveState.isSprintHeld(player.getUuid())) {
            return;
        }
        Vec3d velocity = player.getVelocity();
        if (velocity.y > 0.0) {
            return;
        }
        double dive = diveFactor(player.getPitch());
        if (dive <= 0.0) {
            return;
        }
        double yaw = Math.toRadians(player.getYaw());
        Vec3d next = applyToVelocity(velocity, -Math.sin(yaw), Math.cos(yaw), dive);
        player.setVelocity(next.x, next.y, next.z);
    }

    public static double diveFactor(float pitch) {
        if (pitch <= MIN_PITCH_DEGREES) {
            return 0.0;
        }
        return Math.min(1.0, (pitch - MIN_PITCH_DEGREES) / (FULL_PITCH_DEGREES - MIN_PITCH_DEGREES));
    }

    public static Vec3d applyToVelocity(Vec3d velocity, double forwardX, double forwardZ, double dive) {
        double targetY = Math.min(velocity.y, GLIDE_DESCENT_FLOOR - MAX_EXTRA_DESCENT * dive);
        double forwardSpeed = velocity.x * forwardX + velocity.z * forwardZ;
        double added = Math.min(MAX_FORWARD_ACCEL * dive, Math.max(0.0, MAX_FORWARD_SPEED - forwardSpeed));
        return new Vec3d(
                velocity.x + forwardX * added,
                targetY,
                velocity.z + forwardZ * added);
    }
}
