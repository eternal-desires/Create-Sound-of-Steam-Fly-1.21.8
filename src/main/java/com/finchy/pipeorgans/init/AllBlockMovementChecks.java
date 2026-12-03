package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.content.pipes.generic.GenericExtensionBlock;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlock;
import com.zurrtum.create.api.contraption.BlockMovementChecks;
import net.minecraft.core.Direction;

import static com.finchy.pipeorgans.init.AllTags.AllBlockTags.VALID_WHISTLE;

/** Backport of upstream's fix after 0.9.2.1: pipes and extensions attach to what they stand on in contraptions. */
public class AllBlockMovementChecks {
    public static void register() {
        BlockMovementChecks.registerAttachedCheck(
                (state, world, pos, direction) -> {
                    if (VALID_WHISTLE.matches(state) && state.hasProperty(GenericPipeBlock.WALL) && state.hasProperty(GenericPipeBlock.FACING))
                        return BlockMovementChecks.CheckResult.of(direction == (
                                state.getValue(GenericPipeBlock.WALL) ? state.getValue(GenericPipeBlock.FACING) : Direction.DOWN
                        ));
                    else if (state.getBlock() instanceof GenericExtensionBlock<?> extension)
                        return BlockMovementChecks.CheckResult.of(direction == extension.getAttachedDirection(state));
                    else
                        return BlockMovementChecks.CheckResult.PASS;
                }
        );
    }
}
