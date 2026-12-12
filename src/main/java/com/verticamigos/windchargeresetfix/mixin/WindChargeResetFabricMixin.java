package com.verticamigos.windchargeresetfix.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * WindCharge Reset applies its artificial velocity with ServerPlayerEntity#addVelocity,
 * which only marks the entity as velocity-dirty. The entity tracker sends dirty velocity
 * updates to *other* nearby players, not to the player themselves, so the client that
 * actually owns the motion never receives the upward velocity.
 *
 * Setting Entity#velocityModified makes EntityTrackerEntry#sendSyncPacket send the
 * velocity update to the tracked entity's own network handler as well.
 */
@Mixin(targets = "com.windchargereset.fabric.WindChargeResetFabric", remap = false)
public class WindChargeResetFabricMixin {
    @Inject(method = "applyArtificialVelocity", at = @At("TAIL"), remap = false)
    private void verticamigos$syncVelocityToOwner(ServerPlayerEntity player, CallbackInfo ci) {
        player.velocityModified = true;
    }
}
