package com.verticamigos.companion.mixin;

import com.verticamigos.companion.client.FirstPersonOffsetCompat;
import com.verticamigos.companion.client.GliderDiveVisual;
import com.verticamigos.companion.glider.GliderDivePose;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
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

    @Shadow
    protected abstract void setPos(Vec3d pos);

    @Inject(method = "update", at = @At("TAIL"))
    private void verticamigoscompanion$followGliderDiveHead(
            BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (thirdPerson || !(focusedEntity instanceof ClientPlayerEntity player)) {
            return;
        }
        if (!GliderUtil.isGlidingWithActiveGlider(player) || GliderUtil.isFlyingBlocked(player)) {
            return;
        }
        float tuck = GliderDiveVisual.tuck(player, tickDelta);
        if (tuck <= 0.0f) {
            return;
        }

        Camera camera = (Camera) (Object) this;
        Vec3d cameraPos = camera.getPos();
        Vec3d bodyOrigin = player.getLerpedPos(tickDelta).add(FirstPersonOffsetCompat.get(player, tickDelta));
        Vec3d relative = cameraPos.subtract(bodyOrigin);
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevBodyYaw, player.bodyYaw);
        double yaw = Math.toRadians(bodyYaw);
        Vec3d forward = new Vec3d(-Math.sin(yaw), 0.0, Math.cos(yaw));
        double localForward = relative.x * forward.x + relative.z * forward.z;
        GliderDivePose.CameraShift shift = GliderDivePose.cameraShift(localForward, relative.y, tuck);
        setPos(cameraPos.add(forward.x * shift.forward(), shift.vertical(), forward.z * shift.forward()));

        float pitchOffset = (float) (GliderDivePose.MAX_BODY_PITCH_DEGREES * tuck);
        float pitch = MathHelper.clamp(camera.getPitch() + pitchOffset, -90.0f, 90.0f);
        setRotation(camera.getYaw(), pitch);
    }
}
