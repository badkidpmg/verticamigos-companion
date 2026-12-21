package com.verticamigos.companion.glider;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GliderDiveLogicTest {
    @Test
    void pitchThresholdStartsDiveAtFifteenDegreesAndCapsAtFullDive() {
        assertEquals(0.0, GliderDiveLogic.diveFactor(0.0f));
        assertEquals(0.0, GliderDiveLogic.diveFactor(15.0f));
        assertEquals(0.5, GliderDiveLogic.diveFactor(45.0f));
        assertEquals(1.0, GliderDiveLogic.diveFactor(75.0f));
        assertEquals(1.0, GliderDiveLogic.diveFactor(90.0f));
    }

    @Test
    void diveConvertsDescentIntoForwardSpeedAndCapsIt() {
        Vec3d start = new Vec3d(0.0, -0.05, 0.2);
        Vec3d dive = GliderDiveLogic.applyToVelocity(start, 0.0, 1.0, 1.0);
        assertEquals(-0.35, dive.y);
        assertEquals(0.26, dive.z);
        assertEquals(0.0, dive.x);

        Vec3d capped = GliderDiveLogic.applyToVelocity(new Vec3d(0.0, -0.05, 0.65), 0.0, 1.0, 1.0);
        assertEquals(0.65, capped.z);
    }

    @Test
    void diveRampWaitsUntilDeploymentGraceIsComplete() {
        org.junit.jupiter.api.Assertions.assertFalse(GliderDiveLogic.isGraceComplete(0));
        org.junit.jupiter.api.Assertions.assertFalse(
                GliderDiveLogic.isGraceComplete(GliderDiveLogic.DEPLOY_GRACE_TICKS));
        org.junit.jupiter.api.Assertions.assertTrue(
                GliderDiveLogic.isGraceComplete(GliderDiveLogic.DEPLOY_GRACE_TICKS + 1));
    }

    @Test
    void leveledGlideIsUnchanged() {
        Vec3d start = new Vec3d(0.1, -0.05, 0.2);
        double dive = GliderDiveLogic.diveFactor(10.0f);
        assertEquals(start, GliderDiveLogic.applyToVelocity(start, 0.0, 1.0, dive));
    }

    @Test
    void diveProgressRampsGraduallyBothWays() {
        float step = GliderDiveLogic.DIVE_RAMP_PER_TICK;
        float progress = 0.0f;
        for (int i = 0; i < 10; i++) {
            progress = GliderDiveLogic.approachDive(progress, 1.0f);
        }
        assertEquals(step * 10.0f, progress, 1e-5f);
        for (int i = 0; i < 30; i++) {
            progress = GliderDiveLogic.approachDive(progress, 1.0f);
        }
        assertEquals(1.0f, progress, 1e-5f);

        progress = GliderDiveLogic.approachDive(progress, 0.0f);
        assertEquals(1.0f - step, progress, 1e-5f);
        progress = GliderDiveLogic.approachDive(step * 0.5f, 0.0f);
        assertEquals(0.0f, progress, 1e-5f);
    }
}
