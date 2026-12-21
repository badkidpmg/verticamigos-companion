package com.verticamigos.companion.client;

import com.verticamigos.companion.glider.GliderDiveInputPayload;
import com.verticamigos.companion.glider.GliderDiveState;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Forwards the local sprint key state while a player is connected. */
public final class GliderDiveClientInput {
    private static boolean initialized;
    private static boolean lastSprintHeld;
    private static UUID lastPlayerId;

    private GliderDiveClientInput() {
    }

    public static void tick(ClientPlayerEntity player) {
        boolean held = MinecraftClient.getInstance().options.sprintKey.isPressed();
        GliderDiveState.setSprintHeld(player.getUuid(), held);
        if (!initialized || held != lastSprintHeld || !player.getUuid().equals(lastPlayerId)) {
            initialized = true;
            lastSprintHeld = held;
            lastPlayerId = player.getUuid();
            ClientPlayNetworking.send(new GliderDiveInputPayload(held));
        }
    }

    public static void reset() {
        initialized = false;
        lastSprintHeld = false;
        lastPlayerId = null;
    }
}
