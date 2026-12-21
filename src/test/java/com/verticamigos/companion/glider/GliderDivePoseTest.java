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
}
