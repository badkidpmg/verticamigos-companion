package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.TemporarySprintClientState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class ClientLivingEntitySprintMixin {
    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void verticamigoscompanion$keepTemporarySprint(boolean sprinting, CallbackInfo ci) {
        if (!sprinting && (Object) this instanceof ClientPlayerEntity && TemporarySprintClientState.isActive()) {
            ci.cancel();
        }
    }
}
