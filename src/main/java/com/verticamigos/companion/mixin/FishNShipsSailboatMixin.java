package com.verticamigos.companion.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fish 'N' Ships 1.1.2 adds sail thrust in SailboatEntity#moveWithSailDown on both sides.
 * On the server BaseBoatEntity#tick zeroes velocity first, then moveWithSailDown sets it to
 * 0.03 along server yaw. The entity tracker sends the changed server velocity every
 * update interval (10 ticks) while turning, and the client applies that velocity packet to
 * the locally controlled boat, overwriting its real velocity and causing periodic stops.
 *
 * Skipping moveWithSailDown on the server leaves velocity at zero like vanilla boats, so no
 * server velocity packets are sent; the client-side sail physics stays unchanged.
 */
@Mixin(targets = "dev.hybridlabs.fishnships.entity.vehicle.SailboatEntity", remap = false)
public abstract class FishNShipsSailboatMixin {
    @Inject(method = "moveWithSailDown", at = @At("HEAD"), cancellable = true, remap = false)
    private void verticamigoscompanion$skipServerSailVelocity(CallbackInfo ci) {
        Entity sailboat = (Entity) (Object) this;
        if (!sailboat.getWorld().isClient()) {
            ci.cancel();
        }
    }
}
