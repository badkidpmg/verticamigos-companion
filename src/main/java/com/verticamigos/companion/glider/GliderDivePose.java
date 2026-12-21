package com.verticamigos.companion.glider;

/** Maps glider vertical speed to a normalized dive pose weight. */
public final class GliderDivePose {
    public static final double MAX_BODY_PITCH_DEGREES = 55.0;
    public static final double BODY_PIVOT_HEIGHT = 0.7;
    public static final double NORMAL_DESCENT = 0.15;
    public static final double FULL_DIVE_DESCENT = 0.42;

    private GliderDivePose() {
    }

    public static float tuckAmount(double verticalSpeed) {
        double descent = -verticalSpeed;
        if (descent <= NORMAL_DESCENT) {
            return 0.0f;
        }
        return (float) Math.min(1.0, (descent - NORMAL_DESCENT) / (FULL_DIVE_DESCENT - NORMAL_DESCENT));
    }

    public static CameraShift cameraShift(double localForward, double localHeight, float tuck) {
        double angle = Math.toRadians(MAX_BODY_PITCH_DEGREES * tuck);
        double fromPivot = localHeight - BODY_PIVOT_HEIGHT;
        double rotatedForward = localForward * Math.cos(angle) + fromPivot * Math.sin(angle);
        double rotatedHeight = -localForward * Math.sin(angle) + fromPivot * Math.cos(angle) + BODY_PIVOT_HEIGHT;
        return new CameraShift(rotatedForward - localForward, rotatedHeight - localHeight);
    }

    public record CameraShift(double forward, double vertical) {
    }
}
