package com.finchy.pipeorgans.content.midi.rollPuncher;

import net.minecraft.server.level.ServerLevel;
import com.finchy.pipeorgans.init.AllBlockEntities;
import com.finchy.pipeorgans.init.AllShapes;
import com.mojang.serialization.MapCodec;
import com.zurrtum.create.foundation.block.IBE;
import com.zurrtum.create.foundation.item.ItemHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RollPuncherBlock extends HorizontalDirectionalBlock implements IBE<RollPuncherBlockEntity> {

    public static final MapCodec<RollPuncherBlock> CODEC = simpleCodec(RollPuncherBlock::new);

    public RollPuncherBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING);
        super.createBlockStateDefinition(pBuilder);
    }

    // PushReaction.BLOCK: set in the block properties (AllBlocks), 1.21.2+ has no getPistonPushReaction

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return defaultBlockState().setValue(FACING, pContext.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return AllShapes.ROLL_PUNCHER_COLLISION_BOX.get(pState.getValue(FACING));
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return AllShapes.ROLL_PUNCHER_HITBOX.get(pState.getValue(FACING));
    }

    @Override
    public InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
        if (pLevel.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(pLevel, pPos,
                be -> { if (pPlayer instanceof net.minecraft.server.level.ServerPlayer sp) be.openHandledScreen(sp); });
        return InteractionResult.SUCCESS;
    }

    // Removal: RollPuncherBlockEntity.destroy() drops the inventory (BlockEntity.preRemoveSideEffects on 1.21.8)

    @Override
    public Class<RollPuncherBlockEntity> getBlockEntityClass() {
        return RollPuncherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RollPuncherBlockEntity> getBlockEntityType() {
        return AllBlockEntities.ROLL_PUNCHER_BLOCK_ENTITY.get();
    }
}
