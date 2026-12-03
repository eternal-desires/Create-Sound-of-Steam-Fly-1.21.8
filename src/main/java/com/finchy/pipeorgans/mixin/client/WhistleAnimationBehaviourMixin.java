package com.finchy.pipeorgans.mixin.client;

import com.finchy.pipeorgans.content.windchest.WindchestBlock;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.animation.WhistleAnimationBehaviour;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleBlock;
import com.zurrtum.create.content.decoration.steamWhistle.WhistleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets Create's steam whistle sound on a Sound of Steam windchest. Upstream changed WhistleBlockEntity#tick; Create Fly
 * moved the whistle's sound and animation into client behaviours, so both get the same change.
 */
@Mixin(value = WhistleAnimationBehaviour.class, remap = false)
public class WhistleAnimationBehaviourMixin {

    @ModifyExpressionValue(
            method = "tickAnimation",
            at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/content/decoration/steamWhistle/WhistleBlockEntity;isVirtual()Z")
    )
    private boolean pipeorgans$virtualOrWindchestActive(boolean original) {
        @SuppressWarnings("unchecked")
        WhistleBlockEntity self = ((BlockEntityBehaviour<WhistleBlockEntity>) (Object) this).blockEntity;
        if (original || self.getLevel() == null)
            return original;

        BlockPos attachedPos = self.getBlockPos().relative(
                WhistleBlock.getAttachedDirection(self.getBlockState())
        );
        BlockState attachedState = self.getLevel().getBlockState(attachedPos);
        return (attachedState.getBlock() instanceof WindchestBlock windchest)
                && windchest.isMasterActive(self.getLevel(), attachedState.getValue(WhistleBlock.FACING), attachedPos);
    }
}
