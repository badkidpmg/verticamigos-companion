package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.SlideHudState;
import com.verticamigos.companion.client.WallkickSprintClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slide.network.SlidePackets;

/**
 * Captures Slide's incoming debug state before Slide checks whether its own
 * debug HUD is enabled. Companion rendering remains independent of Slide's
 * built-in debug overlay.
 */
@Mixin(targets = "slide.client.SlideClient", remap = false)
public class SlideClientMixin {
    @Inject(method = "lambda$onInitializeClient$0", at = @At("HEAD"), remap = false)
    private static void verticamigoscompanion$captureDebugState(SlidePackets.DebugStatePayload payload, CallbackInfo ci) {
        if (payload.active()) {
            WallkickSprintClientState.set(0);
        }
        SlideHudState.update(payload.fatigue(), payload.horizontalSpeed(), payload.active());
    }
}
