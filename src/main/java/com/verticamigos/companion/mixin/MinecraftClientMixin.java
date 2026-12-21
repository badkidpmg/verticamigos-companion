package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.GliderDiveClientInput;
import com.verticamigos.companion.client.sound.SlideSoundController;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void verticamigoscompanion$tickSlideSounds(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        SlideSoundController.tick(client);
        if (client.player == null) {
            GliderDiveClientInput.reset();
        }
    }
}
