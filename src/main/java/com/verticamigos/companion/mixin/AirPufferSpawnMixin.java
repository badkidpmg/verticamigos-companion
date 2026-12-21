package com.verticamigos.companion.mixin;

import com.verticamigos.companion.spawn.AirPufferSpawnLogic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "com.cosmic.air_puffers.world.gen.ModEntitySpawns")
public abstract class AirPufferSpawnMixin {
    @ModifyArg(
            method = "addSpawns",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/fabricmc/fabric/api/biome/v1/BiomeModifications;addSpawn(Ljava/util/function/Predicate;Lnet/minecraft/entity/SpawnGroup;Lnet/minecraft/entity/EntityType;III)V"),
            index = 3)
    private static int verticamigoscompanion$makeAirPuffersRarer(int weight) {
        return AirPufferSpawnLogic.rarerSpawnWeight(weight);
    }
}
