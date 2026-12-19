package com.verticamigos.companion.client.sound;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

final class SlideLoopSound extends MovingSoundInstance {
    private final MinecraftClient client;
    private final int entityId;
    private double lastX = Double.NaN;
    private double lastZ = Double.NaN;
    private double smoothedSpeed;

    SlideLoopSound(MinecraftClient client, Entity entity) {
        super(SoundEvents.ENTITY_BREEZE_SLIDE, SoundCategory.PLAYERS, SoundInstance.createRandom());
        this.client = client;
        this.entityId = entity.getId();
        this.repeat = true;
        this.repeatDelay = 0;
        this.relative = false;
        this.attenuationType = SoundInstance.AttenuationType.LINEAR;
        updatePosition(entity);
        this.pitch = SlideSoundLogic.slideLoopPitch(0.0);
        this.volume = SlideSoundLogic.slideLoopVolume(0.0);
    }

    @Override
    public void tick() {
        Entity entity = client.world == null ? null : client.world.getEntityById(entityId);
        if (entity == null || entity.isRemoved() || !SlideSoundController.isSliding(entityId)) {
            setDone();
            return;
        }

        double x = entity.getX();
        double z = entity.getZ();
        if (!Double.isNaN(lastX)) {
            double measured = SlideSoundLogic.horizontalSpeedFromMovement(x - lastX, z - lastZ);
            smoothedSpeed = smoothedSpeed * 0.55 + measured * 0.45;
        }
        lastX = x;
        lastZ = z;
        updatePosition(entity);
        this.pitch = SlideSoundLogic.slideLoopPitch(smoothedSpeed);
        this.volume = SlideSoundLogic.slideLoopVolume(smoothedSpeed);
    }

    void stop() {
        setDone();
    }

    private void updatePosition(Entity entity) {
        this.x = entity.getX();
        this.y = entity.getY() + entity.getHeight() * 0.5;
        this.z = entity.getZ();
    }
}
