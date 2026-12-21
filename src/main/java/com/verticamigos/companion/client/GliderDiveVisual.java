package com.verticamigos.companion.client;

import com.verticamigos.companion.glider.GliderDiveLogic;
import com.verticamigos.companion.glider.GliderDivePose;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public final class GliderDiveVisual {
    private GliderDiveVisual() {
    }

    public static float tuck(AbstractClientPlayerEntity player, float tickDelta) {
        if (!GliderDiveLogic.isDeploymentSettled(player)) {
            return 0.0f;
        }
        return GliderDivePose.tuckAmount(player.lerpVelocity(tickDelta).y);
    }
}
