package com.verticamigos.companion.slide;

import java.util.Map;
import java.util.WeakHashMap;
import slide.core.SlideState;

/**
 * Remembers whether a player was sprinting when a slide started so the slide
 * jump can restore sprint without granting it to players who were not sprinting.
 */
public final class SlideSprintTracker {
    private static final Map<SlideState, Boolean> SPRINT_BEFORE_SLIDE = new WeakHashMap<>();

    private SlideSprintTracker() {
    }

    public static void markSlideStart(SlideState state, boolean sprinting) {
        if (sprinting) {
            SPRINT_BEFORE_SLIDE.put(state, Boolean.TRUE);
        } else {
            SPRINT_BEFORE_SLIDE.remove(state);
        }
    }

    public static boolean consumeSprintBeforeSlide(SlideState state) {
        return Boolean.TRUE.equals(SPRINT_BEFORE_SLIDE.remove(state));
    }

    public static void clear(SlideState state) {
        SPRINT_BEFORE_SLIDE.remove(state);
    }
}
