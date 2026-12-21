package com.verticamigos.companion.client;

import com.verticamigos.companion.glider.GliderDivePose;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.venturecraft.gliders.util.GliderUtil;

/** Tilts and tucks the player pose based on glider descent speed. */
public final class GliderDiveAnimation implements IAnimation {
    private static final float MAX_BODY_PITCH = (float) Math.toRadians(GliderDivePose.MAX_BODY_PITCH_DEGREES);
    private static final float MAX_ARM_TUCK = (float) Math.toRadians(145.0);
    private static final float MAX_ARM_BACK = (float) Math.toRadians(17.0);
    private static final float MAX_LEG_TUCK = (float) Math.toRadians(31.0);
    private static final float LEFT_LEG_Z_OFFSET = (float) Math.toRadians(2.5);

    private final AbstractClientPlayerEntity player;

    public GliderDiveAnimation(AbstractClientPlayerEntity player) {
        this.player = player;
    }

    @Override
    public boolean isActive() {
        return GliderUtil.isGlidingWithActiveGlider(player);
    }

    @Override
    public Vec3f get3DTransform(String modelName, TransformType type, float tickDelta, Vec3f value0) {
        if (type != TransformType.ROTATION) {
            return value0;
        }
        float tuck = GliderDivePose.tuckAmount(player.lerpVelocity(tickDelta).y);
        if (tuck <= 0.0f) {
            return value0;
        }
        return switch (modelName) {
            case "body" -> new Vec3f(value0.getX() - MAX_BODY_PITCH * tuck, value0.getY(), value0.getZ());
            case "right_arm" -> new Vec3f(
                    value0.getX() + MAX_ARM_BACK * tuck,
                    value0.getY(),
                    value0.getZ() - MAX_ARM_TUCK * tuck);
            case "left_arm" -> new Vec3f(
                    value0.getX() + MAX_ARM_BACK * tuck,
                    value0.getY(),
                    value0.getZ() + MAX_ARM_TUCK * tuck);
            case "right_leg" -> new Vec3f(value0.getX() + MAX_LEG_TUCK * tuck, value0.getY(), value0.getZ());
            case "left_leg" -> new Vec3f(
                    value0.getX() + MAX_LEG_TUCK * tuck,
                    value0.getY(),
                    value0.getZ() + LEFT_LEG_Z_OFFSET * tuck);
            default -> value0;
        };
    }

    @Override
    public void setupAnim(float tickDelta) {
    }
}
