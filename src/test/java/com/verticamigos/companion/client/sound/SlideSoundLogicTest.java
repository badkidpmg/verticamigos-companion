package com.verticamigos.companion.client.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SlideSoundLogicTest {
    private static final float EPSILON = 1.0e-5f;

    @Test
    void slidePitchScalesWithSpeedAndClamps() {
        assertEquals(0.85f, SlideSoundLogic.slideLoopPitch(0.0), EPSILON);
        assertEquals(1.0f, SlideSoundLogic.slideLoopPitch(4.0), EPSILON);
        assertEquals(1.22f, SlideSoundLogic.slideLoopPitch(8.0), EPSILON);
        assertEquals(1.35f, SlideSoundLogic.slideLoopPitch(20.0), EPSILON);
    }

    @Test
    void slideVolumeScalesWithSpeedAndClamps() {
        assertEquals(0.45f, SlideSoundLogic.slideLoopVolume(0.0), EPSILON);
        assertEquals(0.49f, SlideSoundLogic.slideLoopVolume(4.0), EPSILON);
        assertEquals(0.63f, SlideSoundLogic.slideLoopVolume(8.0), EPSILON);
        assertEquals(0.70f, SlideSoundLogic.slideLoopVolume(20.0), EPSILON);
    }

    @Test
    void convertsMovementDeltaToBlocksPerSecond() {
        assertEquals(4.472136, SlideSoundLogic.horizontalSpeedFromMovement(0.2, 0.1), 1.0e-5);
        assertEquals(0.0, SlideSoundLogic.horizontalSpeedFromMovement(0.0, 0.0), 1.0e-5);
    }
}
