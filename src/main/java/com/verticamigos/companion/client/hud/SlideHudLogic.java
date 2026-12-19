package com.verticamigos.companion.client.hud;

public final class SlideHudLogic {
    public static final double MAX_STAMINA = 100.0;
    public static final double POINTS_PER_SEGMENT = 10.0;
    public static final int SEGMENT_COUNT = 10;
    public static final double BOOST_MIN_FATIGUE = 0.001;
    public static final double BOOST_MIN_HORIZONTAL_SPEED = 3.0;
    public static final double WARNING_STAMINA_THRESHOLD = 50.0;
    public static final double CRITICAL_STAMINA_THRESHOLD = 20.0;
    public static final double CONTEXTUAL_HOLD_SECONDS = 0.75;
    public static final double CONTEXTUAL_FADE_SECONDS = 0.5;
    public static final double RECENT_SLIDE_SECONDS = 2.0;
    public static final double DRAIN_TRAIL_HOLD_SECONDS = 0.22;
    public static final double DRAIN_TRAIL_SPEED = 110.0;
    public static final double RECOVERY_FLASH_SECONDS = 0.35;
    public static final float ALWAYS_IDLE_ALPHA = 0.55f;

    private SlideHudLogic() {
    }

    public static double staminaFromFatigue(double fatigue) {
        return clamp(MAX_STAMINA - fatigue, 0.0, MAX_STAMINA);
    }

    public static boolean isBoostReady(double fatigue, double horizontalSpeed) {
        return fatigue <= BOOST_MIN_FATIGUE && horizontalSpeed >= BOOST_MIN_HORIZONTAL_SPEED;
    }

    public static StaminaState staminaState(double stamina, boolean boostReady) {
        if (boostReady) {
            return StaminaState.BOOST_READY;
        }
        if (stamina < CRITICAL_STAMINA_THRESHOLD) {
            return StaminaState.CRITICAL;
        }
        if (stamina < WARNING_STAMINA_THRESHOLD) {
            return StaminaState.WARNING;
        }
        return StaminaState.NORMAL;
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

    public enum StaminaState {
        NORMAL,
        WARNING,
        CRITICAL,
        BOOST_READY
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

    public static final class DrainTrail {
        private double value = MAX_STAMINA;
        private double lastTarget = MAX_STAMINA;
        private double holdRemaining;

        public void update(double stamina, double deltaSeconds) {
            double target = clamp(stamina, 0.0, MAX_STAMINA);
            double remainingDelta = Math.max(0.0, deltaSeconds);
            if (target < lastTarget - 1.0e-9) {
                holdRemaining = DRAIN_TRAIL_HOLD_SECONDS;
            }
            lastTarget = target;

            if (target >= value) {
                value = target;
                holdRemaining = 0.0;
                return;
            }
            if (holdRemaining > 0.0) {
                double held = Math.min(holdRemaining, remainingDelta);
                holdRemaining -= held;
                remainingDelta -= held;
                if (remainingDelta <= 0.0) {
                    return;
                }
            }
            value = Math.max(target, value - DRAIN_TRAIL_SPEED * remainingDelta);
        }

        public double value() {
            return value;
        }

        public void reset(double stamina) {
            double clamped = clamp(stamina, 0.0, MAX_STAMINA);
            value = clamped;
            lastTarget = clamped;
            holdRemaining = 0.0;
        }
    }

    public static final class RecoveryFlash {
        private double timer;
        private double lastStamina = MAX_STAMINA;

        public void update(double stamina, double deltaSeconds) {
            double target = clamp(stamina, 0.0, MAX_STAMINA);
            if (lastStamina < MAX_STAMINA - 1.0e-6 && target >= MAX_STAMINA - 1.0e-6) {
                timer = RECOVERY_FLASH_SECONDS;
            } else {
                timer = Math.max(0.0, timer - Math.max(0.0, deltaSeconds));
            }
            lastStamina = target;
        }

        public float alpha() {
            return (float) clamp(timer / RECOVERY_FLASH_SECONDS, 0.0, 1.0);
        }

        public void reset() {
            timer = 0.0;
            lastStamina = MAX_STAMINA;
        }
    }
}
