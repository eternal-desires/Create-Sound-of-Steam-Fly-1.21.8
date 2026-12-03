package com.finchy.pipeorgans.mixin;

import com.finchy.pipeorgans.init.AllTags;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.zurrtum.create.content.fluids.tank.BoilerData;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Pipes and pipe bases count as whistles on a boiler (Create Fly: {@code attachedState.is(AllBlocks.STEAM_WHISTLE)}). */
@Mixin(BoilerData.class)
public class BoilerDataEvaluateMixin {

    @ModifyExpressionValue(method = "evaluate", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z",
            ordinal = 1, remap = true))
    private boolean checkOtherWhistleBlocks(boolean original, @Local(ordinal = 1) BlockState attachedState) {
        return original
                || attachedState.is(AllTags.AllBlockTags.VALID_WHISTLE.tag);
    }

}
