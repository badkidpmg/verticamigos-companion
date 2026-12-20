package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.WallkickSprintClientState;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerTickMixin {
    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void verticamigoscompanion$tickWallkickSprint(CallbackInfo ci) {
        WallkickSprintClientState.tick((ClientPlayerEntity) (Object) this);
    }
}
