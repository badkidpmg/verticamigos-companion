package com.verticamigos.companion.client.sound;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import slide.animation.SlideAnimationController;
import slide.client.animation.SlideVisualState;

public final class SlideSoundController {
    private static final double MAX_SOUND_DISTANCE_SQUARED = 48.0 * 48.0;
    private static final Set<Integer> ACTIVE_SLIDE_IDS = ConcurrentHashMap.newKeySet();
    private static final Map<Integer, SlideLoopSound> LOOPS = new HashMap<>();
    private static ClientWorld currentWorld;

    private SlideSoundController() {
    }

    public static void handleAnimation(int entityId, String animationName) {
        if (SlideAnimationController.CANCEL_ANIMATION.equals(animationName)) {
            ACTIVE_SLIDE_IDS.remove(entityId);
        } else if (SlideAnimationController.SLIDE_START_ANIMATION.equals(animationName)
                || SlideAnimationController.SLIDE_LOOP_ANIMATION.equals(animationName)) {
            ACTIVE_SLIDE_IDS.add(entityId);
        }
    }

    public static boolean isSliding(int entityId) {
        return ACTIVE_SLIDE_IDS.contains(entityId);
    }

    public static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            stopAll(client);
            ACTIVE_SLIDE_IDS.clear();
            currentWorld = null;
            return;
        }
        if (world != currentWorld) {
            stopAll(client);
            ACTIVE_SLIDE_IDS.clear();
            currentWorld = world;
        }

        Iterator<Map.Entry<Integer, SlideLoopSound>> iterator = LOOPS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, SlideLoopSound> entry = iterator.next();
            int entityId = entry.getKey();
            SlideLoopSound loop = entry.getValue();
            Entity entity = world.getEntityById(entityId);
            boolean keep = ACTIVE_SLIDE_IDS.contains(entityId)
                    && SlideVisualState.shouldSuppressVanillaSwim(entityId)
                    && entity != null
                    && !entity.isRemoved()
                    && client.player.squaredDistanceTo(entity) <= MAX_SOUND_DISTANCE_SQUARED;
            if (!keep) {
                loop.stop();
                client.getSoundManager().stop(loop);
                iterator.remove();
            }
        }

        for (Integer entityId : ACTIVE_SLIDE_IDS) {
            if (LOOPS.containsKey(entityId)) {
                continue;
            }
            Entity entity = world.getEntityById(entityId);
            if (entity == null || entity.isRemoved()) {
                continue;
            }
            if (!SlideVisualState.shouldSuppressVanillaSwim(entityId)) {
                continue;
            }
            if (client.player.squaredDistanceTo(entity) > MAX_SOUND_DISTANCE_SQUARED) {
                continue;
            }
            SlideLoopSound loop = new SlideLoopSound(client, entity);
            LOOPS.put(entityId, loop);
            client.getSoundManager().play(loop);
        }
    }

    private static void stopAll(MinecraftClient client) {
        for (SlideLoopSound loop : LOOPS.values()) {
            loop.stop();
            if (client != null) {
                client.getSoundManager().stop(loop);
            }
        }
        LOOPS.clear();
    }
}
