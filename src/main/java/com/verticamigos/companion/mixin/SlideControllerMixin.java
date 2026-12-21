package com.verticamigos.companion.mixin;

import com.verticamigos.companion.VerticamigosCompanion;
import com.verticamigos.companion.slide.SlideSprintTracker;
import com.verticamigos.companion.sprint.TemporarySprintManager;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.block.BlockState;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slide.api.IPlayerAccess;
import slide.core.SlideState;

/**
 * Keeps Slide's existing debug-state payload flowing to the client for the
 * companion HUD, and broadcasts slide-jump feedback to nearby players.
 */
@Mixin(targets = "slide.core.SlideController", remap = false)
public class SlideControllerMixin {
    @Inject(method = "tickPlayer", at = @At("HEAD"), remap = false)
    private static void verticamigoscompanion$requestDebugSync(IPlayerAccess player, SlideState state, CallbackInfo ci) {
        state.debugHudRequested = true;
    }

    @Inject(method = "applySlidePose", at = @At("HEAD"), remap = false)
    private static void verticamigoscompanion$rememberSprintBeforeSlide(
            IPlayerAccess player, SlideState state, CallbackInfo ci) {
        if (state.active && state.ticksSinceSlideStart == 0) {
            SlideSprintTracker.markSlideStart(state, player.isSprinting());
        }
    }

    @Inject(method = "stopSliding", at = @At("HEAD"), remap = false)
    private static void verticamigoscompanion$clearSprintTracker(
            IPlayerAccess player, SlideState state, CallbackInfo ci) {
        SlideSprintTracker.clear(state);
    }

    @Inject(method = "applySlideJumpBoost", at = @At("TAIL"), remap = false)
    private static void verticamigoscompanion$onSlideJumpBoost(IPlayerAccess player, SlideState state, CallbackInfo ci) {
        if (SlideSprintTracker.consumeSprintBeforeSlide(state)) {
            if (player instanceof MinecraftPlayerAccessMixin access) {
                TemporarySprintManager.startSlideJump(access.verticamigoscompanion$getPlayer());
            } else {
                player.setSprinting(true);
            }
        }

        if (player instanceof MinecraftPlayerAccessMixin access) {
            ServerPlayerEntity serverPlayer = access.verticamigoscompanion$getPlayer();
            ServerWorld world = serverPlayer.getServerWorld();
            float pitch = 0.88f + ThreadLocalRandom.current().nextFloat() * 0.14f;
            world.playSound(
                    null,
                    serverPlayer.getX(),
                    serverPlayer.getY(),
                    serverPlayer.getZ(),
                    VerticamigosCompanion.SLIDE_BOOST,
                    SoundCategory.PLAYERS,
                    0.8f,
                    pitch);
            spawnSlideJumpParticles(world, serverPlayer, state);
        }
    }

    private static void spawnSlideJumpParticles(ServerWorld world, ServerPlayerEntity player, SlideState state) {
        BlockPos belowPos = player.getBlockPos().down();
        BlockState belowState = world.getBlockState(belowPos);
        if (!belowState.isAir()) {
            BlockStateParticleEffect dust = new BlockStateParticleEffect(ParticleTypes.BLOCK, belowState);
            world.spawnParticles(
                    dust,
                    player.getX(),
                    player.getY() + 0.05,
                    player.getZ(),
                    14,
                    0.32,
                    0.05,
                    0.32,
                    0.12);
        }

        double directionX = state.slideDirection.x();
        double directionZ = state.slideDirection.z();
        world.spawnParticles(
                ParticleTypes.CLOUD,
                player.getX() - directionX * 0.3,
                player.getY() + 0.15,
                player.getZ() - directionZ * 0.3,
                6,
                0.22,
                0.08,
                0.22,
                0.03);
    }
}
