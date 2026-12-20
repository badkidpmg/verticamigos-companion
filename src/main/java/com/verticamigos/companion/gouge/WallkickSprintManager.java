package com.verticamigos.companion.gouge;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

/** Keeps a player sprinting briefly after a successful Gouge wallkick. */
public final class WallkickSprintManager {
    public static final int SPRINT_TICKS = 40;
    private static final Map<ServerPlayerEntity, Integer> REMAINING = new WeakHashMap<>();

    private WallkickSprintManager() {
    }

    public static void start(ServerPlayerEntity player) {
        REMAINING.put(player, SPRINT_TICKS);
        player.setSprinting(true);
        send(player, SPRINT_TICKS);
    }

    public static boolean isActive(ServerPlayerEntity player) {
        return REMAINING.containsKey(player);
    }

    public static void tick(ServerPlayerEntity player) {
        Integer remaining = REMAINING.get(player);
        if (remaining == null) {
            return;
        }
        if (!player.isAlive() || remaining <= 1) {
            REMAINING.remove(player);
            return;
        }
        REMAINING.put(player, remaining - 1);
        if (!player.isSprinting()) {
            player.setSprinting(true);
        }
    }

    public static void clear(ServerPlayerEntity player) {
        if (REMAINING.remove(player) != null) {
            send(player, 0);
        }
    }

    private static void send(ServerPlayerEntity player, int ticks) {
        if (ServerPlayNetworking.canSend(player, WallkickSprintPayload.ID)) {
            ServerPlayNetworking.send(player, new WallkickSprintPayload(ticks));
        }
    }
}
