package com.verticamigos.companion.client;

import com.verticamigos.companion.client.hud.SlideHudLogic;
import com.verticamigos.companion.config.CompanionConfigManager;
import com.verticamigos.companion.config.SlideHudMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class SlideStaminaHud {
    private static final int SEGMENT_WIDTH = 8;
    private static final int SEGMENT_HEIGHT = 4;
    private static final int SEGMENT_GAP = 1;
    private static final int BORDER = 1;
    private static final int INNER_WIDTH = SlideHudLogic.SEGMENT_COUNT * SEGMENT_WIDTH
            + (SlideHudLogic.SEGMENT_COUNT - 1) * SEGMENT_GAP;
    private static final int BOX_WIDTH = INNER_WIDTH + 2 * BORDER;
    private static final int BOX_HEIGHT = SEGMENT_HEIGHT + 2 * BORDER;
    private static final int BOX_BOTTOM_OFFSET = 50;
    private static final int COLOR_BORDER = 0x1A1A1A;
    private static final int COLOR_PANEL = 0x101010;
    private static final int COLOR_EMPTY_SEGMENT = 0x3A3A3A;
    private static final int COLOR_NORMAL = 0x5CE08C;
    private static final int COLOR_LOW = 0xF25C54;
    private static final int COLOR_BOOST = 0xFFD24A;
    private static final double LOW_STAMINA_THRESHOLD = 20.0;
    private static final SlideHudLogic.ContextualFade CONTEXTUAL_FADE = new SlideHudLogic.ContextualFade();
    private static final SlideHudLogic.RecentSlideWindow RECENT_SLIDE_WINDOW = new SlideHudLogic.RecentSlideWindow();
    private static long lastFrameNanos;

    private SlideStaminaHud() {
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }

        long now = System.nanoTime();
        double deltaSeconds = lastFrameNanos == 0L
                ? 0.0
                : Math.min(0.25, (now - lastFrameNanos) / 1_000_000_000.0);
        lastFrameNanos = now;

        boolean fresh = SlideHudState.isFresh();
        boolean sliding = fresh && SlideHudState.active();
        boolean recentSlide = RECENT_SLIDE_WINDOW.update(sliding, deltaSeconds);
        double stamina = SlideHudState.stamina();
        boolean recovering = fresh && stamina < SlideHudLogic.MAX_STAMINA - 1.0e-6;
        boolean boostReady = fresh && SlideHudState.isBoostReady();
        boolean contextualRelevant = fresh && (sliding || recovering || (boostReady && recentSlide));
        boolean alwaysRelevant = fresh && (sliding || recovering || boostReady);
        float fadeAlpha = CONTEXTUAL_FADE.update(contextualRelevant, deltaSeconds);
        SlideHudMode mode = CompanionConfigManager.get().slide.hudMode;

        float opacity = switch (mode) {
            case HIDDEN -> 0.0f;
            case CONTEXTUAL -> fadeAlpha;
            case ALWAYS_VISIBLE -> alwaysRelevant ? 1.0f : SlideHudLogic.ALWAYS_IDLE_ALPHA;
        };

        if (!fresh || opacity <= 0.001f) {
            return;
        }

        int centerX = context.getScaledWindowWidth() / 2;
        int boxX = centerX - BOX_WIDTH / 2;
        int boxY = context.getScaledWindowHeight() - BOX_BOTTOM_OFFSET - BOX_HEIGHT;

        context.fill(boxX, boxY, boxX + BOX_WIDTH, boxY + BOX_HEIGHT, argb(COLOR_BORDER, opacity * 0.90f));
        context.fill(
                boxX + BORDER,
                boxY + BORDER,
                boxX + BOX_WIDTH - BORDER,
                boxY + BOX_HEIGHT - BORDER,
                argb(COLOR_PANEL, opacity * 0.68f));

        int fillColor = boostReady
                ? COLOR_BOOST
                : stamina < LOW_STAMINA_THRESHOLD ? COLOR_LOW : COLOR_NORMAL;

        int segmentX = boxX + BORDER;
        int segmentY = boxY + BORDER;
        for (int i = 0; i < SlideHudLogic.SEGMENT_COUNT; i++) {
            int x = segmentX + i * (SEGMENT_WIDTH + SEGMENT_GAP);
            int x2 = x + SEGMENT_WIDTH;
            context.fill(x, segmentY, x2, segmentY + SEGMENT_HEIGHT, argb(COLOR_EMPTY_SEGMENT, opacity * 0.65f));

            float fill = SlideHudLogic.segmentFill(stamina, i);
            int filledWidth = Math.round(SEGMENT_WIDTH * fill);
            if (filledWidth > 0) {
                context.fill(x, segmentY, x + filledWidth, segmentY + SEGMENT_HEIGHT, argb(fillColor, opacity));
            }
        }

        if (boostReady) {
            double pulse = 0.55 + 0.45 * (0.5 + 0.5 * Math.sin((now / 1_000_000_000.0) * Math.PI * 2.8));
            int markerColor = argb(COLOR_BOOST, opacity * (float) pulse);
            int markerY = boxY - 4;
            context.fill(centerX, markerY, centerX + 1, markerY + 1, markerColor);
            context.fill(centerX - 1, markerY + 1, centerX + 2, markerY + 2, markerColor);
            context.fill(centerX - 2, markerY + 2, centerX + 3, markerY + 3, markerColor);
        }
    }

    private static int argb(int rgb, float alpha) {
        int a = Math.round(Math.max(0.0f, Math.min(1.0f, alpha)) * 255.0f);
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
