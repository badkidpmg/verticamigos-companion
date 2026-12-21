package com.verticamigos.companion;

import com.verticamigos.companion.glider.GliderDiveInputPayload;
import com.verticamigos.companion.glider.GliderDiveState;
import com.verticamigos.companion.sprint.TemporarySprintPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class VerticamigosCompanion implements ModInitializer {
    public static final Identifier SLIDE_BOOST_ID = Identifier.of("verticamigoscompanion", "slide_boost");
    public static final SoundEvent SLIDE_BOOST = Registry.register(
            Registries.SOUND_EVENT,
            SLIDE_BOOST_ID,
            SoundEvent.of(SLIDE_BOOST_ID));
    public static final Identifier CROUCH_CUSHION_ID = Identifier.of("verticamigoscompanion", "crouch_cushion");
    public static final SoundEvent CROUCH_CUSHION = Registry.register(
            Registries.SOUND_EVENT,
            CROUCH_CUSHION_ID,
            SoundEvent.of(CROUCH_CUSHION_ID));

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(TemporarySprintPayload.ID, TemporarySprintPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(GliderDiveInputPayload.ID, GliderDiveInputPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(GliderDiveInputPayload.ID, (payload, context) ->
                GliderDiveState.setSprintHeld(context.player().getUuid(), payload.sprintHeld()));
    }
}
