package com.verticamigos.companion.client;

import com.verticamigos.companion.config.CompanionConfigManager;
import com.verticamigos.companion.gouge.WallkickSprintPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class VerticamigosCompanionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CompanionConfigManager.load();
        ClientPlayNetworking.registerGlobalReceiver(WallkickSprintPayload.ID, (payload, context) ->
                context.client().execute(() -> WallkickSprintClientState.set(payload.ticks())));
    }
}
