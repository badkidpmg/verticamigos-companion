package com.verticamigos.companion.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "slide.impl.MinecraftPlayerAccess", remap = false)
public interface MinecraftPlayerAccessMixin {
    @Accessor("player")
    ServerPlayerEntity verticamigoscompanion$getPlayer();
}
