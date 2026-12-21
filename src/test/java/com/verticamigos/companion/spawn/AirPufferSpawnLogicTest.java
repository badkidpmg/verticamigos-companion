package com.verticamigos.companion.spawn;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AirPufferSpawnLogicTest {
    @Test
    void reducesSpawnWeightToATenth() {
        assertEquals(6, AirPufferSpawnLogic.rarerSpawnWeight(60));
    }

    @Test
    void neverReducesSpawnWeightBelowOne() {
        assertEquals(1, AirPufferSpawnLogic.rarerSpawnWeight(1));
        assertEquals(1, AirPufferSpawnLogic.rarerSpawnWeight(9));
    }
}
