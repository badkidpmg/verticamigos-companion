package com.verticamigos.companion.mixin;

import com.verticamigos.companion.VerticamigosCompanion;
import com.verticamigos.companion.crouch.CrouchCushionLogic;
import java.util.concurrent.ThreadLocalRandom;
import net.farkas.crouch_cushion.Config;
import net.farkas.crouch_cushion.event.ModEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class CrouchCushionFeedbackMixin {
    @Inject(method = "damage", at = @At("HEAD"))
    private void verticamigoscompanion$cushionFeedback(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayerEntity player)) {
            return;
        }
        if (!Config.enableCushion
                || amount <= 0.0f
                || !source.isIn(DamageTypeTags.IS_FALL)
                || !player.isSneaking()) {
            return;
        }
        Long startTime = ModEvents.getCrouchStartTime(player.getUuid());
        if (startTime == null) {
            return;
        }
        int windowTicks = Config.cushionWindowTicks;
        if (windowTicks <= 0) {
            return;
        }
        long durationTicks = player.getWorld().getTime() - startTime;
        if (durationTicks < 0 || durationTicks > windowTicks) {
            return;
        }
        double scalingDistance = Config.enableFallDistanceScaling
                ? (player.fallDistance > 0.0f ? player.fallDistance : amount)
                : 0.0;
        if (!CrouchCushionLogic.reducesDamage(
                Config.minDamageMultiplier,
                Config.enableFallDistanceScaling,
                Config.fallDistanceScalingFactor,
                scalingDistance,
                (int) durationTicks,
                windowTicks)) {
            return;
        }
        broadcastCushionFeedback(player);
    }

    private static void broadcastCushionFeedback(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        float pitch = 0.92f + ThreadLocalRandom.current().nextFloat() * 0.16f;
        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                VerticamigosCompanion.CROUCH_CUSHION,
                SoundCategory.PLAYERS,
                0.85f,
                pitch);
        spawnCushionParticles(world, player);
    }

    private static void spawnCushionParticles(ServerWorld world, ServerPlayerEntity player) {
        BlockPos belowPos = player.getBlockPos().down();
        BlockState belowState = world.getBlockState(belowPos);
        if (!belowState.isAir()) {
            BlockStateParticleEffect dust = new BlockStateParticleEffect(ParticleTypes.BLOCK, belowState);
            world.spawnParticles(
                    dust,
                    player.getX(),
                    player.getY() + 0.05,
                    player.getZ(),
                    4,
                    0.24,
                    0.03,
                    0.24,
                    0.05);
        }

        int ringCount = 24;
        double ringRadius = 0.64;
        DustParticleEffect ringParticle = new DustParticleEffect(new Vector3f(0.96f, 0.97f, 1.0f), 0.55f);
        for (int i = 0; i < ringCount; i++) {
            double angle = (Math.PI * 2.0 * i) / ringCount;
            double ringX = player.getX() + Math.cos(angle) * ringRadius;
            double ringZ = player.getZ() + Math.sin(angle) * ringRadius;
            world.spawnParticles(
                    ringParticle,
                    ringX,
                    player.getY() + 0.03,
                    ringZ,
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0);
        }
    }
}
