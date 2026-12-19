package com.verticamigos.companion.client.sound;

public final class SlideSoundLogic {
    private static final double PITCH_BASE = 0.78;
    private static final double PITCH_PER_SPEED = 0.055;
    private static final double MIN_PITCH = 0.85;
    private static final double MAX_PITCH = 1.35;
    private static final double VOLUME_BASE = 0.35;
    private static final double VOLUME_PER_SPEED = 0.035;
    private static final double MIN_VOLUME = 0.45;
    private static final double MAX_VOLUME = 0.70;
    private static final double TICKS_PER_SECOND = 20.0;

    private SlideSoundLogic() {
    }

    public static float slideLoopPitch(double horizontalSpeed) {
        return (float) clamp(PITCH_BASE + PITCH_PER_SPEED * horizontalSpeed, MIN_PITCH, MAX_PITCH);
    }

    public static float slideLoopVolume(double horizontalSpeed) {
        return (float) clamp(VOLUME_BASE + VOLUME_PER_SPEED * horizontalSpeed, MIN_VOLUME, MAX_VOLUME);
    }

    public static double horizontalSpeedFromMovement(double deltaX, double deltaZ) {
        return Math.hypot(deltaX, deltaZ) * TICKS_PER_SECOND;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
