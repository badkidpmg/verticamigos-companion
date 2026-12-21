package com.verticamigos.companion.mixin;

import com.verticamigos.companion.sprint.TemporarySprintManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntitySprintMixin {
    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void verticamigoscompanion$keepTemporarySprint(boolean sprinting, CallbackInfo ci) {
        if (!sprinting && (Object) this instanceof ServerPlayerEntity player && TemporarySprintManager.isActive(player)) {
            ci.cancel();
        }
    }
}
