package com.verticamigos.companion.client;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;

/** Client-side mirror of the temporary sprint window. */
public final class TemporarySprintClientState {
    private static final Identifier SPRINTING_MODIFIER_ID = Identifier.ofVanilla("sprinting");
    private static int remainingTicks;

    private TemporarySprintClientState() {
    }

    public static void set(int ticks) {
        remainingTicks = ticks <= 0 ? 0 : Math.max(remainingTicks, ticks);
    }

    public static boolean isActive() {
        return remainingTicks > 0;
    }

    public static void tick(ClientPlayerEntity player) {
        boolean sprinting = player.isSprinting();
        boolean hasSprintBoost = hasSprintBoost(player);
        if (remainingTicks > 0) {
            remainingTicks--;
            if (!sprinting || !hasSprintBoost) {
                player.setSprinting(true);
                sprinting = true;
                hasSprintBoost = true;
            }
        }

        if (sprinting != hasSprintBoost) {
            player.setSprinting(sprinting);
        }
    }

    private static boolean hasSprintBoost(ClientPlayerEntity player) {
        EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        return speed != null && speed.getModifier(SPRINTING_MODIFIER_ID) != null;
    }
}
