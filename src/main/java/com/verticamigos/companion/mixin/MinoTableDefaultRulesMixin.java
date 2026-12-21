package com.verticamigos.companion.mixin;

import cn.zbx1425.minopp.game.TableRuleConfig;
import com.verticamigos.companion.minopp.MinOppDefaultRules;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "cn.zbx1425.minopp.block.BlockEntityMinoTable", remap = false)
public abstract class MinoTableDefaultRulesMixin {
    @Shadow
    public TableRuleConfig rules;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void verticamigoscompanion$applyDefaultRules(BlockPos pos, BlockState state, CallbackInfo ci) {
        this.rules = MinOppDefaultRules.create();
    }
}
