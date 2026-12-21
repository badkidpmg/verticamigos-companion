package com.verticamigos.companion.sprint;

import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

/** Keeps a player sprinting briefly after wallkicks and slide jumps. */
public final class TemporarySprintManager {
    public static final int WALLKICK_SPRINT_TICKS = 40;
    public static final int SLIDEJUMP_SPRINT_TICKS = 20;
    private static final Map<ServerPlayerEntity, Integer> REMAINING = new WeakHashMap<>();

    private TemporarySprintManager() {
    }

    public static void startWallkick(ServerPlayerEntity player) {
        start(player, WALLKICK_SPRINT_TICKS);
    }

    public static void startSlideJump(ServerPlayerEntity player) {
        start(player, SLIDEJUMP_SPRINT_TICKS);
    }

    private static void start(ServerPlayerEntity player, int ticks) {
        int remaining = Math.max(REMAINING.getOrDefault(player, 0), ticks);
        REMAINING.put(player, remaining);
        player.setSprinting(true);
        send(player, remaining);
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

    private static void send(ServerPlayerEntity player, int ticks) {
        if (ServerPlayNetworking.canSend(player, TemporarySprintPayload.ID)) {
            ServerPlayNetworking.send(player, new TemporarySprintPayload(ticks));
        }
    }
}
