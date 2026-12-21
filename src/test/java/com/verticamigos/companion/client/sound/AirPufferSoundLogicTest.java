package com.verticamigos.companion.client.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AirPufferSoundLogicTest {
    private static final float EPSILON = 1.0e-5f;

    @Test
    void matchesAirPuffersSoundNamespaceOnly() {
        assertTrue(AirPufferSoundLogic.isAirPufferSound("air_puffers"));
        assertFalse(AirPufferSoundLogic.isAirPufferSound("minecraft"));
        assertFalse(AirPufferSoundLogic.isAirPufferSound("air_puffers_extra"));
    }

    @Test
    void scalesAirPufferVolumeDown() {
        assertEquals(0.65f, AirPufferSoundLogic.scaleVolume(1.0f), EPSILON);
        assertEquals(0.325f, AirPufferSoundLogic.scaleVolume(0.5f), EPSILON);
        assertEquals(0.0f, AirPufferSoundLogic.scaleVolume(0.0f), EPSILON);
    }
}
