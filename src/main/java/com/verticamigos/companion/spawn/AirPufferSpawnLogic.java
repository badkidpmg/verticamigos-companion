package com.verticamigos.companion.spawn;

public final class AirPufferSpawnLogic {
    private static final int WEIGHT_DIVISOR = 10;

    private AirPufferSpawnLogic() {
    }

    public static int rarerSpawnWeight(int originalWeight) {
        return Math.max(1, originalWeight / WEIGHT_DIVISOR);
    }
}
