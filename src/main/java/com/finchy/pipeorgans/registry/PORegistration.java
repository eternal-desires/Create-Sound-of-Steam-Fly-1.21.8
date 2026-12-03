package com.finchy.pipeorgans.registry;

import com.finchy.pipeorgans.PipeOrgans;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Stand-in for Registrate. Blocks, items and block entity types are queued while the init classes are loaded and
 * registered in that order by {@link #registerAll()}, so constructors may refer to entries declared later (as the
 * pipes and their extensions do). Datagen is not part of it: the generated resources of the original jar are used.
 */
public final class PORegistration {
    private static final List<Runnable> BLOCKS = new ArrayList<>();
    private static final List<Runnable> ITEMS = new ArrayList<>();
    private static final List<Runnable> BLOCK_ENTITIES = new ArrayList<>();
    private static final List<Runnable> AFTER = new ArrayList<>();
    private static final List<Item> ALL_ITEMS = new ArrayList<>();
    private static final List<Block> ALL_BLOCKS = new ArrayList<>();
    private static boolean registered;

    private PORegistration() {
    }

    @FunctionalInterface
    public interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
    }

    public static ResourceLocation id(String name) {
        return PipeOrgans.asResource(name);
    }

    public static Item.Properties itemProperties(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(name)));
    }

    public static <T extends Block> BlockEntry<T> block(String name, Function<BlockBehaviour.Properties, T> factory,
                                                        Supplier<? extends Block> initialProperties,
                                                        UnaryOperator<BlockBehaviour.Properties> properties,
                                                        BiFunction<T, Item.Properties, ? extends Item> itemFactory) {
        BlockEntry<T> entry = new BlockEntry<>(id(name));
        BLOCKS.add(() -> {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.ofLegacyCopy(initialProperties.get());
            props = properties.apply(props).setId(ResourceKey.create(Registries.BLOCK, entry.getId()));
            T block = Registry.register(BuiltInRegistries.BLOCK, entry.getId(), factory.apply(props));
            entry.set(block);
            ALL_BLOCKS.add(block);
            if (itemFactory != null) {
                Item item = itemFactory.apply(block, itemProperties(name).useBlockDescriptionPrefix());
                Registry.register(BuiltInRegistries.ITEM, entry.getId(), item);
                ALL_ITEMS.add(item);
            }
        });
        return entry;
    }

    public static <T extends Block> BlockEntry<T> block(String name, Function<BlockBehaviour.Properties, T> factory,
                                                        Supplier<? extends Block> initialProperties,
                                                        UnaryOperator<BlockBehaviour.Properties> properties) {
        return block(name, factory, initialProperties, properties, BlockItem::new);
    }

    public static <T extends Item> ItemEntry<T> item(String name, Function<Item.Properties, T> factory,
                                                     UnaryOperator<Item.Properties> properties) {
        ItemEntry<T> entry = new ItemEntry<>(id(name));
        ITEMS.add(() -> {
            T item = Registry.register(BuiltInRegistries.ITEM, entry.getId(), factory.apply(properties.apply(itemProperties(name))));
            entry.set(item);
            ALL_ITEMS.add(item);
        });
        return entry;
    }

    public static <T extends Item> ItemEntry<T> item(String name, Function<Item.Properties, T> factory) {
        return item(name, factory, UnaryOperator.identity());
    }

    @SafeVarargs
    public static <T extends BlockEntity> BlockEntityEntry<T> blockEntity(String name, BlockEntityFactory<T> factory,
                                                                          Supplier<? extends Block>... validBlocks) {
        BlockEntityEntry<T> entry = new BlockEntityEntry<>(id(name));
        BLOCK_ENTITIES.add(() -> {
            Block[] blocks = Arrays.stream(validBlocks).map(Supplier::get).toArray(Block[]::new);
            @SuppressWarnings("unchecked")
            BlockEntityType<T>[] holder = new BlockEntityType[1];
            holder[0] = FabricBlockEntityTypeBuilder.<T>create((pos, state) -> factory.create(holder[0], pos, state), blocks).build();
            entry.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, entry.getId(), holder[0]));
        });
        return entry;
    }

    /** Registers right away: for registries whose objects do not refer to other entries. */
    public static <R, T extends R> RegistryEntry<R, T> simple(Registry<R> registry, String name, Supplier<T> factory) {
        RegistryEntry<R, T> entry = new RegistryEntry<>(id(name));
        entry.set(Registry.register(registry, entry.getId(), factory.get()));
        return entry;
    }

    /** Runs after every block, item and block entity type is registered. */
    public static void afterRegistration(Runnable runnable) {
        if (registered)
            runnable.run();
        else
            AFTER.add(runnable);
    }

    public static void registerAll() {
        if (registered)
            throw new IllegalStateException("Sound of Steam's registration ran twice");
        BLOCKS.forEach(Runnable::run);
        ITEMS.forEach(Runnable::run);
        BLOCK_ENTITIES.forEach(Runnable::run);
        registered = true;
        AFTER.forEach(Runnable::run);
        BLOCKS.clear();
        ITEMS.clear();
        BLOCK_ENTITIES.clear();
        AFTER.clear();
    }

    public static List<Item> allItems() {
        return Collections.unmodifiableList(ALL_ITEMS);
    }

    public static List<Block> allBlocks() {
        return Collections.unmodifiableList(ALL_BLOCKS);
    }
}
