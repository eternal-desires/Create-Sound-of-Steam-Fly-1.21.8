package com.finchy.pipeorgans.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class ItemEntry<T extends Item> extends ItemProviderEntry<Item, T> {
    public ItemEntry(ResourceLocation id) {
        super(id);
    }

    @Override
    public Item asItem() {
        return get();
    }
}
