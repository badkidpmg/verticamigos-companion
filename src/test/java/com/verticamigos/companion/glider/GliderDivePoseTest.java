package com.verticamigos.companion.glider;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GliderDivePoseTest {
    @Test
    void normalGlideAndRisingHaveNoTuck() {
        assertEquals(0.0f, GliderDivePose.tuckAmount(-0.127));
        assertEquals(0.0f, GliderDivePose.tuckAmount(0.5));
        assertEquals(0.0f, GliderDivePose.tuckAmount(-0.15));
    }

    @Test
    void tuckScalesWithDescentAndCapsAtFullDive() {
        assertEquals(0.5f, GliderDivePose.tuckAmount(-0.285), 1e-5f);
        assertEquals(1.0f, GliderDivePose.tuckAmount(-0.42));
        assertEquals(1.0f, GliderDivePose.tuckAmount(-0.6));
    }

    @Test
    void cameraFollowsAnimatedHeadForwardAndDown() {
        GliderDivePose.CameraShift shift = GliderDivePose.cameraShift(0.0, 1.62, 1.0f);
        assertEquals(0.754, shift.forward(), 0.001);
        assertEquals(-0.392, shift.vertical(), 0.001);

        GliderDivePose.CameraShift withFirstPersonOffset = GliderDivePose.cameraShift(0.34, 1.62, 1.0f);
        assertEquals(0.609, withFirstPersonOffset.forward(), 0.001);
        assertEquals(-0.671, withFirstPersonOffset.vertical(), 0.001);
    }
}
