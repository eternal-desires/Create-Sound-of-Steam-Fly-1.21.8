package com.finchy.pipeorgans.client.noteLink;

import com.finchy.pipeorgans.content.noteLink.NoteLinkBlock;
import com.finchy.pipeorgans.content.noteLink.NoteLinkSlots;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Upstream's NoteLinkBlockEntity.KEY_SLOT_TRANSFORM / PITCH_SLOT_TRANSFORM. */
@Environment(EnvType.CLIENT)
public final class NoteLinkSlotTransforms {
    private NoteLinkSlotTransforms() {
    }

    public static final ValueBoxTransform KEY = new Slot() {
        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            return NoteLinkSlots.keySlotOffset(state);
        }
    };

    public static final ValueBoxTransform PITCH = new Slot() {
        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            return NoteLinkSlots.pitchSlotOffset(state);
        }
    };

    private abstract static class Slot extends ValueBoxTransform {
        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            Direction facing = state.getValue(NoteLinkBlock.FACING);
            float yRot = facing.getAxis()
                    .isVertical() ? 0 : AngleHelper.horizontalAngle(facing) + 180;
            float xRot = facing == Direction.UP ? 90 : facing == Direction.DOWN ? 270 : 0;
            TransformStack.of(ms)
                    .rotateYDegrees(yRot)
                    .rotateXDegrees(xRot);
        }
    }
}
