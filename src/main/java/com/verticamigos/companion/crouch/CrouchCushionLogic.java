package com.verticamigos.companion.crouch;

public final class CrouchCushionLogic {
    private CrouchCushionLogic() {
    }

    public static double rawMultiplier(
            double minDamageMultiplier,
            boolean enableFallDistanceScaling,
            double fallDistanceScalingFactor,
            double fallDistanceOrAmount,
            int durationTicks,
            int windowTicks) {
        if (windowTicks <= 0) {
            return 1.0;
        }
        double base = minDamageMultiplier;
        if (enableFallDistanceScaling) {
            base += fallDistanceOrAmount * fallDistanceScalingFactor;
        }
        double progress = (double) durationTicks / (double) windowTicks;
        return base + (1.0 - base) * progress;
    }

    public static double damageMultiplier(
            double minDamageMultiplier,
            boolean enableFallDistanceScaling,
            double fallDistanceScalingFactor,
            double fallDistanceOrAmount,
            int durationTicks,
            int windowTicks) {
        double raw = rawMultiplier(
                minDamageMultiplier,
                enableFallDistanceScaling,
                fallDistanceScalingFactor,
                fallDistanceOrAmount,
                durationTicks,
                windowTicks);
        return Math.max(0.0, Math.min(1.0, raw));
    }

    public static boolean reducesDamage(
            double minDamageMultiplier,
            boolean enableFallDistanceScaling,
            double fallDistanceScalingFactor,
            double fallDistanceOrAmount,
            int durationTicks,
            int windowTicks) {
        if (windowTicks <= 0 || durationTicks < 0 || durationTicks > windowTicks) {
            return false;
        }
        return damageMultiplier(
                minDamageMultiplier,
                enableFallDistanceScaling,
                fallDistanceScalingFactor,
                fallDistanceOrAmount,
                durationTicks,
                windowTicks) < 1.0;
    }
}
