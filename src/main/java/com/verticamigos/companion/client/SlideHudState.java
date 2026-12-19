package com.verticamigos.companion.client;

import com.verticamigos.companion.client.hud.SlideHudLogic;

public final class SlideHudState {
    private static final long STALE_TIMEOUT_NANOS = 2_000_000_000L;
    private static double fatigue;
    private static double horizontalSpeed;
    private static boolean active;
    private static long lastUpdateNanos;
    private static boolean hasData;

    private SlideHudState() {
    }

    public static void update(double fatigue, double horizontalSpeed, boolean active) {
        SlideHudState.fatigue = fatigue;
        SlideHudState.horizontalSpeed = horizontalSpeed;
        SlideHudState.active = active;
        SlideHudState.lastUpdateNanos = System.nanoTime();
        SlideHudState.hasData = true;
    }

    public static boolean isFresh() {
        return hasData && System.nanoTime() - lastUpdateNanos <= STALE_TIMEOUT_NANOS;
    }

    public static boolean active() {
        return active;
    }

    public static double stamina() {
        return SlideHudLogic.staminaFromFatigue(fatigue);
    }

    public static boolean isBoostReady() {
        return SlideHudLogic.isBoostReady(fatigue, horizontalSpeed);
    }
}
