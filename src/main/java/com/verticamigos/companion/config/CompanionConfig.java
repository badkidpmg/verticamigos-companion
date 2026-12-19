package com.verticamigos.companion.config;

public final class CompanionConfig {
    public Slide slide = new Slide();

    public static final class Slide {
        public SlideHudMode hudMode = SlideHudMode.CONTEXTUAL;
    }
}
