package com.finchy.pipeorgans.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEntry<T extends Block> extends ItemProviderEntry<Block, T> {
    public BlockEntry(ResourceLocation id) {
        super(id);
    }

    @Override
    public Item asItem() {
        return get().asItem();
    }

    public BlockState getDefaultState() {
        return get().defaultBlockState();
    }

    public boolean has(BlockState state) {
        return state.is(get());
    }
}
