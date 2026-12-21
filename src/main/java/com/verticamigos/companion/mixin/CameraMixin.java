package com.verticamigos.companion.mixin;

import com.verticamigos.companion.glider.GliderDivePose;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.venturecraft.gliders.util.GliderUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void verticamigoscompanion$applyGliderDivePitch(
            BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (thirdPerson || !(focusedEntity instanceof ClientPlayerEntity player)) {
            return;
        }
        if (!GliderUtil.isGlidingWithActiveGlider(player) || GliderUtil.isFlyingBlocked(player)) {
            return;
        }
        float tuck = GliderDivePose.tuckAmount(player.lerpVelocity(tickDelta).y);
        if (tuck <= 0.0f) {
            return;
        }
        Camera camera = (Camera) (Object) this;
        float pitchOffset = (float) (GliderDivePose.MAX_BODY_PITCH_DEGREES * tuck);
        float pitch = MathHelper.clamp(camera.getPitch() + pitchOffset, -90.0f, 90.0f);
        setRotation(camera.getYaw(), pitch);
    }
}
