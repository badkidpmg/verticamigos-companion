package com.verticamigos.companion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slide.api.IPlayerAccess;
import slide.core.SlideState;

/**
 * Keeps Slide's existing debug-state payload flowing to the client so the
 * companion HUD can show exact fatigue and speed values without adding a
 * second network protocol.
 */
@Mixin(targets = "slide.core.SlideController", remap = false)
public class SlideControllerMixin {
    @Inject(method = "tickPlayer", at = @At("HEAD"), remap = false)
    private static void verticamigoscompanion$requestDebugSync(IPlayerAccess player, SlideState state, CallbackInfo ci) {
        state.debugHudRequested = true;
    }
}
