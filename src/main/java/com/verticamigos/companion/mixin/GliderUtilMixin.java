package com.verticamigos.companion.mixin;

import com.verticamigos.companion.glider.GliderDiveLogic;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.venturecraft.gliders.util.GliderUtil", remap = false)
public class GliderUtilMixin {
    @Inject(method = "onTickPlayerGlide", at = @At("RETURN"), remap = false)
    private static void verticamigoscompanion$applyDive(World world, LivingEntity player, CallbackInfo ci) {
        GliderDiveLogic.apply(player);
    }
}
