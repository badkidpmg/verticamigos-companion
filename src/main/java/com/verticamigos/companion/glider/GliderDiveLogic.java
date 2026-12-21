package com.verticamigos.companion.glider;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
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
    public static final int DEPLOY_GRACE_TICKS = 12;
    public static final float DIVE_RAMP_PER_TICK = 0.05f;
    private static final Map<PlayerEntity, DiveState> STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private GliderDiveLogic() {
    }

    public static void apply(LivingEntity entity) {
        if (!(entity instanceof PlayerEntity player)) {
            return;
        }
        DiveState state = state(player);
        if (!GliderUtil.isGlidingWithActiveGlider(player)
                || GliderUtil.isFlyingBlocked(player)
                || player.getAbilities().flying) {
            state.glideTicks = 0;
            state.diveProgress = 0.0f;
            return;
        }
        state.glideTicks = Math.min(DEPLOY_GRACE_TICKS + 1, state.glideTicks + 1);
        if (!isGraceComplete(state.glideTicks)) {
            state.diveProgress = 0.0f;
            return;
        }

        Vec3d velocity = player.getVelocity();
        float target = 0.0f;
        if (GliderDiveState.isSprintHeld(player.getUuid()) && velocity.y <= 0.0) {
            target = (float) diveFactor(player.getPitch());
        }
        state.diveProgress = approachDive(state.diveProgress, target);
        if (state.diveProgress <= 0.0f || velocity.y > 0.0) {
            return;
        }

        double yaw = Math.toRadians(player.getYaw());
        Vec3d next = applyToVelocity(velocity, -Math.sin(yaw), Math.cos(yaw), state.diveProgress);
        player.setVelocity(next.x, next.y, next.z);
    }

    public static boolean isDeploymentSettled(PlayerEntity player) {
        DiveState state = existingState(player);
        return state != null && isGraceComplete(state.glideTicks);
    }

    public static boolean isGraceComplete(int glideTicks) {
        return glideTicks > DEPLOY_GRACE_TICKS;
    }

    public static float approachDive(float current, float target) {
        float delta = Math.max(-DIVE_RAMP_PER_TICK, Math.min(DIVE_RAMP_PER_TICK, target - current));
        return Math.max(0.0f, Math.min(1.0f, current + delta));
    }

    private static DiveState state(PlayerEntity player) {
        synchronized (STATES) {
            DiveState state = STATES.get(player);
            if (state == null) {
                state = new DiveState();
                STATES.put(player, state);
            }
            return state;
        }
    }

    private static DiveState existingState(PlayerEntity player) {
        synchronized (STATES) {
            return STATES.get(player);
        }
    }

    private static final class DiveState {
        private int glideTicks;
        private float diveProgress;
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
