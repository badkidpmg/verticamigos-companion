package com.verticamigos.companion.client;

import com.verticamigos.companion.client.hud.SlideHudLogic;
import com.verticamigos.companion.config.CompanionConfigManager;
import com.verticamigos.companion.config.SlideHudMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class SlideStaminaHud {
    private static final int ICON_SIZE = 7;
    private static final int ICON_GAP = 3;
    private static final int BAR_BORDER = 1;
    private static final int BAR_INNER_WIDTH = 100;
    private static final int BAR_INNER_HEIGHT = 6;
    private static final int BAR_WIDTH = BAR_INNER_WIDTH + 2 * BAR_BORDER;
    private static final int BAR_HEIGHT = BAR_INNER_HEIGHT + 2 * BAR_BORDER;
    private static final int CLUSTER_WIDTH = ICON_SIZE + ICON_GAP + BAR_WIDTH;
    private static final int CLUSTER_BOTTOM_OFFSET = 50;
    private static final int COLOR_BAR_BORDER = 0x161616;
    private static final int COLOR_BAR_TRACK = 0x101010;
    private static final int COLOR_NOTCH = 0x080808;
    private static final int COLOR_NORMAL = 0x5CE08C;
    private static final int COLOR_WARNING = 0xF2C14E;
    private static final int COLOR_CRITICAL = 0xF25C54;
    private static final int COLOR_BOOST = 0xFFD24A;
    private static final int COLOR_TRAIL = 0xE8E4D8;
    private static final int COLOR_SHADOW = 0x000000;
    private static final int COLOR_SHIMMER = 0xFFFFFF;
    private static final String[] STAMINA_ICON = {
            "...###.",
            "..###..",
            ".###...",
            "#######",
            "...###.",
            "..###..",
            ".###..."
    };
    private static final SlideHudLogic.ContextualFade CONTEXTUAL_FADE = new SlideHudLogic.ContextualFade();
    private static final SlideHudLogic.RecentSlideWindow RECENT_SLIDE_WINDOW = new SlideHudLogic.RecentSlideWindow();
    private static final SlideHudLogic.DrainTrail DRAIN_TRAIL = new SlideHudLogic.DrainTrail();
    private static final SlideHudLogic.RecoveryFlash RECOVERY_FLASH = new SlideHudLogic.RecoveryFlash();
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

        if (!fresh) {
            DRAIN_TRAIL.reset(stamina);
            RECOVERY_FLASH.reset();
        } else {
            DRAIN_TRAIL.update(stamina, deltaSeconds);
            RECOVERY_FLASH.update(stamina, deltaSeconds);
        }

        float opacity = switch (mode) {
            case HIDDEN -> 0.0f;
            case CONTEXTUAL -> fadeAlpha;
            case ALWAYS_VISIBLE -> alwaysRelevant ? 1.0f : SlideHudLogic.ALWAYS_IDLE_ALPHA;
        };

        if (!fresh || opacity <= 0.001f) {
            return;
        }

        double nowSeconds = now / 1_000_000_000.0;
        int centerX = context.getScaledWindowWidth() / 2;
        int barX = centerX - CLUSTER_WIDTH / 2 + ICON_SIZE + ICON_GAP;
        int barY = context.getScaledWindowHeight() - CLUSTER_BOTTOM_OFFSET - BAR_HEIGHT;
        int iconX = centerX - CLUSTER_WIDTH / 2;
        int iconY = barY + (BAR_HEIGHT - ICON_SIZE) / 2;

        SlideHudLogic.StaminaState state = SlideHudLogic.staminaState(stamina, boostReady);
        float lowPulse = state == SlideHudLogic.StaminaState.CRITICAL
                ? 0.65f + 0.35f * (0.5f + 0.5f * (float) Math.sin(nowSeconds * Math.PI * 2.0 * 2.2))
                : 1.0f;
        int fillRgb = switch (state) {
            case NORMAL -> COLOR_NORMAL;
            case WARNING -> COLOR_WARNING;
            case CRITICAL -> COLOR_CRITICAL;
            case BOOST_READY -> COLOR_BOOST;
        };

        drawBarBase(context, barX, barY, argb(COLOR_BAR_BORDER, opacity * 0.90f), argb(COLOR_BAR_TRACK, opacity * 0.68f));

        int staminaOffset = Math.round((float) (Math.max(0.0, Math.min(SlideHudLogic.MAX_STAMINA, stamina))
                / SlideHudLogic.MAX_STAMINA * BAR_INNER_WIDTH));
        int trailOffset = Math.round((float) (Math.max(0.0, Math.min(SlideHudLogic.MAX_STAMINA, DRAIN_TRAIL.value()))
                / SlideHudLogic.MAX_STAMINA * BAR_INNER_WIDTH));

        if (trailOffset > staminaOffset) {
            fillBarPixels(context, barX, barY, staminaOffset, trailOffset, argb(COLOR_TRAIL, opacity * 0.58f));
        }
        if (staminaOffset > 0) {
            fillBarPixels(context, barX, barY, 0, staminaOffset, argb(fillRgb, opacity * lowPulse));
        }

        if (state == SlideHudLogic.StaminaState.BOOST_READY) {
            double phase = (nowSeconds % 1.8) / 1.8;
            int bandStart = (int) Math.round(-10.0 + phase * (BAR_INNER_WIDTH + 20.0));
            fillBarPixels(context, barX, barY, bandStart, bandStart + 8, argb(COLOR_SHIMMER, opacity * 0.30f));
        }

        float flashAlpha = RECOVERY_FLASH.alpha();
        if (flashAlpha > 0.001f && staminaOffset > 0) {
            fillBarPixels(context, barX, barY, 0, staminaOffset, argb(COLOR_SHIMMER, opacity * flashAlpha * 0.42f));
        }

        int notchColor = argb(COLOR_NOTCH, opacity * 0.55f);
        for (int i = 1; i < SlideHudLogic.SEGMENT_COUNT; i++) {
            int notchX = barX + BAR_BORDER + (BAR_INNER_WIDTH * i) / SlideHudLogic.SEGMENT_COUNT;
            context.fill(notchX, barY + BAR_BORDER + 1, notchX + 1, barY + BAR_HEIGHT - BAR_BORDER - 1, notchColor);
        }

        float iconAlpha = state == SlideHudLogic.StaminaState.BOOST_READY
                ? 0.80f + 0.20f * (0.5f + 0.5f * (float) Math.sin(nowSeconds * Math.PI * 2.0 * 1.4))
                : lowPulse;
        int iconRgb = switch (state) {
            case NORMAL -> COLOR_NORMAL;
            case WARNING -> COLOR_WARNING;
            case CRITICAL -> COLOR_CRITICAL;
            case BOOST_READY -> COLOR_BOOST;
        };
        drawShadowedIcon(context, iconX, iconY, iconRgb, opacity * iconAlpha);

        if (state == SlideHudLogic.StaminaState.BOOST_READY) {
            float starPulse = 0.55f + 0.45f * (0.5f + 0.5f * (float) Math.sin(nowSeconds * Math.PI * 2.0 * 1.4));
            int starX = barX + BAR_WIDTH / 2 - 2;
            int starY = barY - 7;
            drawStar(context, starX + 1, starY + 1, argb(COLOR_SHADOW, opacity * 0.55f));
            drawStar(context, starX, starY, argb(COLOR_BOOST, opacity * starPulse));
        }
    }

    private static void drawBarBase(DrawContext context, int x, int y, int borderColor, int trackColor) {
        context.fill(x + 1, y, x + BAR_WIDTH - 1, y + 1, borderColor);
        context.fill(x, y + 1, x + BAR_WIDTH, y + BAR_HEIGHT - 1, borderColor);
        context.fill(x + 1, y + BAR_HEIGHT - 1, x + BAR_WIDTH - 1, y + BAR_HEIGHT, borderColor);

        int innerX = x + BAR_BORDER;
        int innerRight = x + BAR_WIDTH - BAR_BORDER;
        context.fill(innerX + 1, y + 1, innerRight - 1, y + 2, trackColor);
        context.fill(innerX, y + 2, innerRight, y + BAR_HEIGHT - 2, trackColor);
        context.fill(innerX + 1, y + BAR_HEIGHT - 2, innerRight - 1, y + BAR_HEIGHT - 1, trackColor);
    }

    private static void fillBarPixels(DrawContext context, int barX, int barY, int fromOffset, int toOffset, int color) {
        int startOffset = Math.max(0, Math.min(BAR_INNER_WIDTH, fromOffset));
        int endOffset = Math.max(0, Math.min(BAR_INNER_WIDTH, toOffset));
        if (startOffset >= endOffset) {
            return;
        }
        int innerX = barX + BAR_BORDER;
        int startX = innerX + startOffset;
        int endX = innerX + endOffset;
        int innerRight = barX + BAR_WIDTH - BAR_BORDER;
        fillClippedRow(context, startX, endX, barY + 1, barY + 2, innerX + 1, innerRight - 1, color);
        fillClippedRow(context, startX, endX, barY + 2, barY + BAR_HEIGHT - 2, innerX, innerRight, color);
        fillClippedRow(context, startX, endX, barY + BAR_HEIGHT - 2, barY + BAR_HEIGHT - 1, innerX + 1, innerRight - 1, color);
    }

    private static void fillClippedRow(
            DrawContext context,
            int startX,
            int endX,
            int y1,
            int y2,
            int minX,
            int maxX,
            int color) {
        int clippedStart = Math.max(startX, minX);
        int clippedEnd = Math.min(endX, maxX);
        if (clippedStart < clippedEnd) {
            context.fill(clippedStart, y1, clippedEnd, y2, color);
        }
    }

    private static void drawShadowedIcon(DrawContext context, int x, int y, int rgb, float alpha) {
        int shadowColor = argb(COLOR_SHADOW, alpha * 0.55f);
        drawIcon(context, x + 1, y + 1, shadowColor);
        drawIcon(context, x, y, argb(rgb, alpha));
    }

    private static void drawIcon(DrawContext context, int x, int y, int color) {
        for (int row = 0; row < STAMINA_ICON.length; row++) {
            String line = STAMINA_ICON[row];
            int column = 0;
            while (column < line.length()) {
                if (line.charAt(column) == '#') {
                    int start = column;
                    while (column < line.length() && line.charAt(column) == '#') {
                        column++;
                    }
                    context.fill(x + start, y + row, x + column, y + row + 1, color);
                } else {
                    column++;
                }
            }
        }
    }

    private static void drawStar(DrawContext context, int x, int y, int color) {
        context.fill(x + 2, y, x + 3, y + 1, color);
        context.fill(x + 1, y + 1, x + 4, y + 2, color);
        context.fill(x, y + 2, x + 5, y + 3, color);
        context.fill(x + 1, y + 3, x + 4, y + 4, color);
        context.fill(x + 2, y + 4, x + 3, y + 5, color);
    }

    private static int argb(int rgb, float alpha) {
        int a = Math.round(Math.max(0.0f, Math.min(1.0f, alpha)) * 255.0f);
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
