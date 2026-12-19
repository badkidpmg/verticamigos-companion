package com.verticamigos.companion.client;

import com.verticamigos.companion.config.CompanionConfigManager;
import net.fabricmc.api.ClientModInitializer;

public final class VerticamigosCompanionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CompanionConfigManager.load();
    }
}
