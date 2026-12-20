package com.verticamigos.companion.client;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;

/** Client-side mirror of the temporary wallkick sprint window. */
public final class WallkickSprintClientState {
    private static final Identifier SPRINTING_MODIFIER_ID = Identifier.ofVanilla("sprinting");
    private static int remainingTicks;

    private WallkickSprintClientState() {
    }

    public static void set(int ticks) {
        remainingTicks = ticks <= 0 ? 0 : Math.max(remainingTicks, ticks);
    }

    public static boolean isActive() {
        return remainingTicks > 0;
    }

    public static void tick(ClientPlayerEntity player) {
        if (remainingTicks > 0) {
            remainingTicks--;
            if (!player.isSprinting() || !hasSprintBoost(player)) {
                player.setSprinting(true);
            }
        }

        if (player.isSprinting() != hasSprintBoost(player)) {
            player.setSprinting(player.isSprinting());
        }
    }

    private static boolean hasSprintBoost(ClientPlayerEntity player) {
        EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        return speed != null && speed.getModifier(SPRINTING_MODIFIER_ID) != null;
    }
}
