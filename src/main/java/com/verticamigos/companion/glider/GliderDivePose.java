package com.verticamigos.companion.glider;

/** Maps glider vertical speed to a normalized dive pose weight. */
public final class GliderDivePose {
    public static final double MAX_BODY_PITCH_DEGREES = 55.0;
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
}
