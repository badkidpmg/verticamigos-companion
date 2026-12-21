package com.verticamigos.companion.mapstitch;

import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Creates a MapStitch pin at the player's death location. */
public final class DeathPinHandler {
    private static final String PIN_NAME = "Death";
    private static final int PIN_COLOR = 0xFF5555;
    private static final int PIN_UNPAID = -1;
    private static final Logger LOGGER = LoggerFactory.getLogger("verticamigos-companion");

    private DeathPinHandler() {
    }

    public static void onDeath(ServerPlayerEntity player) {
        Identifier dimension = player.getServerWorld().getRegistryKey().getValue();
        try {
            Class<?> pinClass = Class.forName("me.pajic.mapstitch.pin.Pin");
            Class<?> storageClass = Class.forName("me.pajic.mapstitch.pin.PinStorage");
            Object pin = pinClass
                    .getConstructor(UUID.class, String.class, int.class, Identifier.class, int.class, int.class, int.class)
                    .newInstance(
                            UUID.randomUUID(),
                            PIN_NAME,
                            PIN_COLOR,
                            dimension,
                            player.getBlockX(),
                            player.getBlockZ(),
                            PIN_UNPAID);
            boolean added = (boolean) storageClass
                    .getMethod("add", ServerPlayerEntity.class, pinClass)
                    .invoke(null, player, pin);
            if (added) {
                storageClass.getMethod("sync", ServerPlayerEntity.class).invoke(null, player);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("Could not create MapStitch death pin", e);
        }
    }
}
