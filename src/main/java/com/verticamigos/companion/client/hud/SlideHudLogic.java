package com.verticamigos.companion.client.hud;

public final class SlideHudLogic {
    public static final double MAX_STAMINA = 100.0;
    public static final double POINTS_PER_SEGMENT = 10.0;
    public static final int SEGMENT_COUNT = 10;
    public static final double BOOST_MIN_FATIGUE = 0.001;
    public static final double BOOST_MIN_HORIZONTAL_SPEED = 3.0;
    public static final double CONTEXTUAL_HOLD_SECONDS = 0.75;
    public static final double CONTEXTUAL_FADE_SECONDS = 0.5;
    public static final double RECENT_SLIDE_SECONDS = 2.0;
    public static final float ALWAYS_IDLE_ALPHA = 0.55f;

    private SlideHudLogic() {
    }

    public static double staminaFromFatigue(double fatigue) {
        return clamp(MAX_STAMINA - fatigue, 0.0, MAX_STAMINA);
    }

    public static boolean isBoostReady(double fatigue, double horizontalSpeed) {
        return fatigue <= BOOST_MIN_FATIGUE && horizontalSpeed >= BOOST_MIN_HORIZONTAL_SPEED;
    }

    public static float segmentFill(double stamina, int segmentIndex) {
        if (segmentIndex < 0 || segmentIndex >= SEGMENT_COUNT) {
            return 0.0f;
        }
        double segmentStart = segmentIndex * POINTS_PER_SEGMENT;
        double filled = clamp(stamina, 0.0, MAX_STAMINA) - segmentStart;
        return (float) clamp(filled / POINTS_PER_SEGMENT, 0.0, 1.0);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static final class ContextualFade {
        private static final double RELEVANT_TIMER = CONTEXTUAL_HOLD_SECONDS + CONTEXTUAL_FADE_SECONDS;
        private double timer;

        public float update(boolean relevant, double deltaSeconds) {
            if (relevant) {
                timer = RELEVANT_TIMER;
            } else {
                timer = Math.max(0.0, timer - Math.max(0.0, deltaSeconds));
            }
            return alpha();
        }

        public float alpha() {
            return (float) clamp(timer / CONTEXTUAL_FADE_SECONDS, 0.0, 1.0);
        }
    }

    public static final class RecentSlideWindow {
        private double timer;

        public boolean update(boolean sliding, double deltaSeconds) {
            if (sliding) {
                timer = RECENT_SLIDE_SECONDS;
                return true;
            }
            timer = Math.max(0.0, timer - Math.max(0.0, deltaSeconds));
            return timer > 0.0;
        }
    }
}
