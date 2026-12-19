package com.verticamigos.companion.config;

import com.google.gson.annotations.SerializedName;
import java.util.Locale;

public enum SlideHudMode {
    @SerializedName("contextual")
    CONTEXTUAL,
    @SerializedName("always_visible")
    ALWAYS_VISIBLE,
    @SerializedName("hidden")
    HIDDEN;

    public String translationKey() {
        return "verticamigoscompanion.config.slideHudMode." + name().toLowerCase(Locale.ROOT);
    }

    public String tooltipKey() {
        return translationKey() + ".tooltip";
    }
}
