package com.verticamigos.companion.crouch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CrouchCushionLogicTest {
    private static final double EPSILON = 1.0e-5;

    @Test
    void matchesCrouchCushionDamageMultiplierFormula() {
        double perfect = CrouchCushionLogic.damageMultiplier(0.35, false, 0.02, 5.0, 0, 10);
        double late = CrouchCushionLogic.damageMultiplier(0.35, false, 0.02, 5.0, 10, 10);
        assertEquals(0.35, perfect, EPSILON);
        assertEquals(1.0, late, EPSILON);
    }

    @Test
    void addsFallDistanceScalingWhenEnabled() {
        double scaled = CrouchCushionLogic.damageMultiplier(0.35, true, 0.02, 10.0, 5, 10);
        assertEquals(0.775, scaled, EPSILON);
        double unscaled = CrouchCushionLogic.damageMultiplier(0.35, false, 0.02, 10.0, 5, 10);
        assertEquals(0.675, unscaled, EPSILON);
    }

    @Test
    void clampsMultiplierAndDetectsRealReduction() {
        assertEquals(2.85, CrouchCushionLogic.rawMultiplier(0.35, true, 0.25, 10.0, 0, 10), EPSILON);
        assertEquals(1.0, CrouchCushionLogic.damageMultiplier(0.35, true, 0.25, 10.0, 0, 10), EPSILON);
        assertFalse(CrouchCushionLogic.reducesDamage(0.35, true, 0.25, 10.0, 0, 10));
        assertTrue(CrouchCushionLogic.reducesDamage(0.35, true, 0.02, 10.0, 0, 10));
        assertFalse(CrouchCushionLogic.reducesDamage(0.35, false, 0.02, 10.0, 11, 10));
        assertFalse(CrouchCushionLogic.reducesDamage(0.35, false, 0.02, 10.0, 10, 10));
    }
}
