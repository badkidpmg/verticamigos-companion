package com.verticamigos.companion.mixin;

import com.verticamigos.companion.sprint.TemporarySprintManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void verticamigoscompanion$tickTemporarySprint(CallbackInfo ci) {
        TemporarySprintManager.tick((ServerPlayerEntity) (Object) this);
    }
}
