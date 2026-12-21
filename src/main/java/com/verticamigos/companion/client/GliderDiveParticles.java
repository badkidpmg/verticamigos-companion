package com.verticamigos.companion.client;

import com.verticamigos.companion.glider.GliderDivePose;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.venturecraft.gliders.util.GliderUtil;

/** Spawns small speed-trail puffs at both sides of the glider during a dive. */
public final class GliderDiveParticles {
    private static final double SIDE_OFFSET = 0.85;
    private static final double BACK_OFFSET = 0.35;
    private static final double HEIGHT_OFFSET = 1.9;

    private GliderDiveParticles() {
    }

    public static void tick(ClientPlayerEntity player) {
        if (!GliderUtil.isGlidingWithActiveGlider(player) || GliderUtil.isFlyingBlocked(player)) {
            return;
        }
        float tuck = GliderDivePose.tuckAmount(player.getVelocity().y);
        if (tuck <= 0.0f) {
            return;
        }
        if (!(player.getWorld() instanceof ClientWorld world)) {
            return;
        }
        int period = tuck > 0.66f ? 1 : 2;
        if (player.age % period != 0) {
            return;
        }

        double yaw = Math.toRadians(player.getYaw());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double rightX = -Math.cos(yaw);
        double rightZ = -Math.sin(yaw);
        double centerX = player.getX() - forwardX * BACK_OFFSET;
        double centerZ = player.getZ() - forwardZ * BACK_OFFSET;
        double y = player.getY() + HEIGHT_OFFSET;
        double velocityX = -player.getVelocity().x * 0.15;
        double velocityY = -player.getVelocity().y * 0.10;
        double velocityZ = -player.getVelocity().z * 0.15;

        spawnSide(world, player, centerX + rightX * SIDE_OFFSET, y, centerZ + rightZ * SIDE_OFFSET,
                velocityX, velocityY, velocityZ);
        spawnSide(world, player, centerX - rightX * SIDE_OFFSET, y, centerZ - rightZ * SIDE_OFFSET,
                velocityX, velocityY, velocityZ);
    }

    private static void spawnSide(ClientWorld world, ClientPlayerEntity player,
            double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        world.addParticle(
                ParticleTypes.CLOUD,
                x + player.getRandom().nextGaussian() * 0.04,
                y + player.getRandom().nextGaussian() * 0.04,
                z + player.getRandom().nextGaussian() * 0.04,
                velocityX,
                velocityY,
                velocityZ);
    }
}
