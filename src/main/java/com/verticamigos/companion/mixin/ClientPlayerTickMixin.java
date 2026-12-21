package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.GliderDiveClientInput;
import com.verticamigos.companion.client.GliderDiveParticles;
import com.verticamigos.companion.client.TemporarySprintClientState;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerTickMixin {
    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void verticamigoscompanion$tickTemporarySprint(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        TemporarySprintClientState.tick(player);
        GliderDiveClientInput.tick(player);
        GliderDiveParticles.tick(player);
    }
}
