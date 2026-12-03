package com.finchy.pipeorgans.content.noteLink;

import com.zurrtum.create.catnip.math.AngleHelper;
import com.zurrtum.create.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * Positions of a note link's key and pitch slots. Upstream kept them in two ValueBoxTransforms, which are client-only
 * in Create Fly; the server needs the key slot for hit tests, so the geometry lives here and the client transforms
 * ({@code client.noteLink.NoteLinkSlotTransforms}) use it.
 */
public final class NoteLinkSlots {
    public static final float SLOT_OUTWARD_OFFSET = 2.5f;
    /** ValueBoxTransform's default scale; a hit counts within half of it. */
    public static final float SLOT_SCALE = 0.5f;

    private NoteLinkSlots() {
    }

    public static Vec3 keySlotOffset(BlockState state) {
        return slotOffset(state, 11f);
    }

    // TODO (upstream): adjust to actual model, this is just a placeholder from the RedstoneLink
    public static Vec3 pitchSlotOffset(BlockState state) {
        return slotOffset(state, 6f);
    }

    private static Vec3 slotOffset(BlockState state, float along) {
        Direction facing = state.getValue(NoteLinkBlock.FACING);
        Vec3 location = VecHelper.voxelSpace(8f, SLOT_OUTWARD_OFFSET, along);

        if (facing.getAxis().isHorizontal()) {
            location = VecHelper.voxelSpace(8f, along, SLOT_OUTWARD_OFFSET);
            return rotateHorizontally(state, location);
        }

        return VecHelper.rotateCentered(location, facing == Direction.DOWN ? 180 : 0, Direction.Axis.X);
    }

    /** Same as Create's ValueBoxTransform#rotateHorizontally. */
    private static Vec3 rotateHorizontally(BlockState state, Vec3 vec) {
        float yRot = 0;
        if (state.hasProperty(BlockStateProperties.FACING))
            yRot = AngleHelper.horizontalAngle(state.getValue(BlockStateProperties.FACING));
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
            yRot = AngleHelper.horizontalAngle(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        return VecHelper.rotateCentered(vec, yRot, Direction.Axis.Y);
    }

    public static boolean testKeyHit(BlockState state, BlockPos pos, Vec3 hit) {
        Vec3 localHit = hit.subtract(Vec3.atLowerCornerOf(pos));
        return localHit.distanceTo(keySlotOffset(state)) < SLOT_SCALE / 2;
    }
}
