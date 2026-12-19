package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.sound.SlideSoundController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "slide.client.animation.SlideVisualState", remap = false)
public class SlideVisualStateMixin {
    @Inject(method = "handleAnimationPacket", at = @At("TAIL"), remap = false)
    private static void verticamigoscompanion$trackSlideSounds(int entityId, String animationName, CallbackInfo ci) {
        SlideSoundController.handleAnimation(entityId, animationName);
    }
}
