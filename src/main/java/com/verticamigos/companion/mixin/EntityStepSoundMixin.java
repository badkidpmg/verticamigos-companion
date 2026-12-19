package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.SlideHudState;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slide.client.animation.SlideVisualState;

@Mixin(Entity.class)
public abstract class EntityStepSoundMixin {
    @Inject(method = "playStepSounds", at = @At("HEAD"), cancellable = true)
    private void verticamigoscompanion$suppressSlideFootsteps(BlockPos pos, BlockState state, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (SlideVisualState.shouldSuppressVanillaSwim(self.getId())) {
            ci.cancel();
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == self && SlideHudState.isFresh() && SlideHudState.active()) {
            ci.cancel();
        }
    }
}
