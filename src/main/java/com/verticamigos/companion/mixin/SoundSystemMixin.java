package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.sound.AirPufferSoundLogic;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SoundSystem.class)
public abstract class SoundSystemMixin {
    @Redirect(
            method = {
                    "play(Lnet/minecraft/client/sound/SoundInstance;)V",
                    "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/sound/SoundInstance;getVolume()F"))
    private float verticamigoscompanion$quietAirPufferSounds(SoundInstance sound) {
        float volume = sound.getVolume();
        if (AirPufferSoundLogic.isAirPufferSound(sound.getId().getNamespace())) {
            return AirPufferSoundLogic.scaleVolume(volume);
        }
        return volume;
    }
}
