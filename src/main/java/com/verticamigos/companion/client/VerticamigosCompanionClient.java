package com.verticamigos.companion.client;

import com.verticamigos.companion.config.CompanionConfigManager;
import com.verticamigos.companion.sprint.TemporarySprintPayload;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class VerticamigosCompanionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CompanionConfigManager.load();
        ClientPlayNetworking.registerGlobalReceiver(TemporarySprintPayload.ID, (payload, context) ->
                context.client().execute(() -> TemporarySprintClientState.set(payload.ticks())));
        PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.register((player, stack) ->
                stack.addAnimLayer(1100, new GliderDiveAnimation(player)));
    }
}
