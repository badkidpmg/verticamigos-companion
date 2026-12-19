package com.verticamigos.companion.client.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SlideHudLogicTest {
    private static final double EPSILON = 1.0e-6;

    @Test
    void convertsFatigueToClampedStamina() {
        assertEquals(100.0, SlideHudLogic.staminaFromFatigue(0.0), EPSILON);
        assertEquals(80.0, SlideHudLogic.staminaFromFatigue(20.0), EPSILON);
        assertEquals(0.0, SlideHudLogic.staminaFromFatigue(100.0), EPSILON);
        assertEquals(100.0, SlideHudLogic.staminaFromFatigue(-15.0), EPSILON);
        assertEquals(0.0, SlideHudLogic.staminaFromFatigue(140.0), EPSILON);
    }

    @Test
    void detectsBoostUsingSlideThresholds() {
        assertTrue(SlideHudLogic.isBoostReady(0.0, 3.0));
        assertTrue(SlideHudLogic.isBoostReady(0.001, 3.0));
        assertTrue(SlideHudLogic.isBoostReady(0.0, 4.5));
        assertFalse(SlideHudLogic.isBoostReady(0.0011, 4.5));
        assertFalse(SlideHudLogic.isBoostReady(20.0, 4.5));
        assertFalse(SlideHudLogic.isBoostReady(0.0, 2.999));
    }

    @Test
    void fillsTenPointSegmentsProportionally() {
        assertEquals(1.0f, SlideHudLogic.segmentFill(80.0, 0), 1.0e-6f);
        assertEquals(1.0f, SlideHudLogic.segmentFill(80.0, 7), 1.0e-6f);
        assertEquals(0.0f, SlideHudLogic.segmentFill(80.0, 8), 1.0e-6f);
        assertEquals(0.0f, SlideHudLogic.segmentFill(80.0, 9), 1.0e-6f);

        assertEquals(1.0f, SlideHudLogic.segmentFill(95.0, 8), 1.0e-6f);
        assertEquals(0.5f, SlideHudLogic.segmentFill(95.0, 9), 1.0e-6f);
        assertEquals(0.5f, SlideHudLogic.segmentFill(5.0, 0), 1.0e-6f);
        assertEquals(0.0f, SlideHudLogic.segmentFill(5.0, 1), 1.0e-6f);
        assertEquals(0.0f, SlideHudLogic.segmentFill(100.0, SlideHudLogic.SEGMENT_COUNT), 1.0e-6f);
        assertEquals(0.0f, SlideHudLogic.segmentFill(100.0, -1), 1.0e-6f);
    }

    @Test
    void contextualFadeHoldsThenFades() {
        SlideHudLogic.ContextualFade fade = new SlideHudLogic.ContextualFade();
        assertEquals(0.0f, fade.update(false, 1.0), 1.0e-6f);

        assertEquals(1.0f, fade.update(true, 0.1), 1.0e-6f);
        assertEquals(1.0f, fade.update(false, 0.5), 1.0e-6f);
        assertEquals(1.0f, fade.update(false, 0.25), 1.0e-6f);
        assertEquals(0.5f, fade.update(false, 0.25), 1.0e-6f);
        assertEquals(0.0f, fade.update(false, 0.25), 1.0e-6f);

        assertEquals(1.0f, fade.update(true, 0.016), 1.0e-6f);
        assertEquals(0.0f, fade.update(false, 10.0), 1.0e-6f);
    }

    @Test
    void alwaysVisibleIdleAlphaIsSubtle() {
        assertEquals(0.55f, SlideHudLogic.ALWAYS_IDLE_ALPHA, 1.0e-6f);
        assertEquals(10, SlideHudLogic.SEGMENT_COUNT);
    }

    @Test
    void recentSlideWindowHidesAfterTimeoutUnlessSliding() {
        SlideHudLogic.RecentSlideWindow window = new SlideHudLogic.RecentSlideWindow();
        assertFalse(window.update(false, 1.0));

        assertTrue(window.update(true, 0.016));
        assertTrue(window.update(false, 1.0));
        assertTrue(window.update(false, 0.9));
        assertFalse(window.update(false, 0.2));

        assertTrue(window.update(true, 0.016));
        assertTrue(window.update(false, 1.0));
        assertTrue(window.update(true, 0.016));
        assertTrue(window.update(false, 1.5));
        assertTrue(window.update(false, 0.4));
        assertFalse(window.update(false, 0.2));
    }

    @Test
    void classifiesStaminaStatesWithThresholds() {
        assertEquals(SlideHudLogic.StaminaState.NORMAL, SlideHudLogic.staminaState(100.0, false));
        assertEquals(SlideHudLogic.StaminaState.NORMAL, SlideHudLogic.staminaState(50.0, false));
        assertEquals(SlideHudLogic.StaminaState.WARNING, SlideHudLogic.staminaState(49.9, false));
        assertEquals(SlideHudLogic.StaminaState.WARNING, SlideHudLogic.staminaState(20.0, false));
        assertEquals(SlideHudLogic.StaminaState.CRITICAL, SlideHudLogic.staminaState(19.9, false));
        assertEquals(SlideHudLogic.StaminaState.BOOST_READY, SlideHudLogic.staminaState(100.0, true));
        assertEquals(SlideHudLogic.StaminaState.BOOST_READY, SlideHudLogic.staminaState(0.0, true));
    }

    @Test
    void drainTrailHoldsThenCatchesUpAndSnapsOnRecovery() {
        SlideHudLogic.DrainTrail trail = new SlideHudLogic.DrainTrail();
        trail.update(100.0, 0.0);
        assertEquals(100.0, trail.value(), EPSILON);

        trail.update(80.0, 0.0);
        assertEquals(100.0, trail.value(), EPSILON);
        trail.update(80.0, 0.2);
        assertEquals(100.0, trail.value(), EPSILON);
        trail.update(80.0, 0.03);
        assertEquals(98.9, trail.value(), 1.0e-4);
        trail.update(80.0, 1.0);
        assertEquals(80.0, trail.value(), EPSILON);

        trail.update(85.0, 0.016);
        assertEquals(85.0, trail.value(), EPSILON);
    }

    @Test
    void drainTrailRestartsHoldOnAnotherDrop() {
        SlideHudLogic.DrainTrail trail = new SlideHudLogic.DrainTrail();
        trail.update(80.0, 0.0);
        trail.update(80.0, 0.15);
        trail.update(60.0, 0.0);
        assertEquals(100.0, trail.value(), EPSILON);
        trail.update(60.0, 0.2);
        assertEquals(100.0, trail.value(), EPSILON);
        trail.update(60.0, 0.03);
        assertEquals(98.9, trail.value(), 1.0e-4);
    }

    @Test
    void recoveryFlashTriggersAtFullAndFades() {
        SlideHudLogic.RecoveryFlash flash = new SlideHudLogic.RecoveryFlash();
        flash.update(100.0, 0.016);
        assertEquals(0.0f, flash.alpha(), 1.0e-6f);
        flash.update(80.0, 0.016);
        assertEquals(0.0f, flash.alpha(), 1.0e-6f);
        flash.update(99.0, 0.016);
        assertEquals(0.0f, flash.alpha(), 1.0e-6f);
        flash.update(100.0, 0.016);
        assertEquals(1.0f, flash.alpha(), 1.0e-6f);
        flash.update(100.0, 0.15);
        assertEquals((0.35f - 0.15f) / 0.35f, flash.alpha(), 1.0e-4f);
        flash.update(100.0, 1.0);
        assertEquals(0.0f, flash.alpha(), 1.0e-6f);
    }
}
