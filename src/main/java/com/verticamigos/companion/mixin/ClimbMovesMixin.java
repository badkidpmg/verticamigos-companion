package com.verticamigos.companion.mixin;

import com.verticamigos.companion.sprint.TemporarySprintManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.gouge.physics.ClimbMoves", remap = false)
public class ClimbMovesMixin {
    @Inject(method = "wallKick", at = @At("RETURN"), remap = false)
    private static void verticamigoscompanion$startSprintOnWallKick(
            ServerPlayerEntity player,
            ServerWorld world,
            BlockHitResult hitResult,
            int[] state,
            CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            TemporarySprintManager.startWallkick(player);
        }
    }
}
