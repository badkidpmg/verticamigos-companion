package com.verticamigos.companion.glider;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks clients holding the sprint key for glider dives. */
public final class GliderDiveState {
    private static final Set<UUID> SPRINT_HELD = ConcurrentHashMap.newKeySet();

    private GliderDiveState() {
    }

    public static void setSprintHeld(UUID playerId, boolean held) {
        if (held) {
            SPRINT_HELD.add(playerId);
        } else {
            SPRINT_HELD.remove(playerId);
        }
    }

    public static boolean isSprintHeld(UUID playerId) {
        return SPRINT_HELD.contains(playerId);
    }
}
