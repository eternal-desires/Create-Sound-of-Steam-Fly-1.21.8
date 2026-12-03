package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.registry.PORegistration;
import com.finchy.pipeorgans.registry.RegistryEntry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;

import com.finchy.pipeorgans.PipeOrgans;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class AllCreativeModeTabs {
    public static final ResourceKey<CreativeModeTab> PIPE_ORGANS_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, PipeOrgans.asResource("pipe_organs"));

    public static RegistryEntry<CreativeModeTab, CreativeModeTab> PIPE_ORGANS;

    public static void register() {
        PIPE_ORGANS = PORegistration.simple(BuiltInRegistries.CREATIVE_MODE_TAB, "pipe_organs",
            () -> FabricItemGroup.builder()
                    .icon(() -> new ItemStack(AllBlocks.DIAPASON.get()))
                    .title(Component.translatable("pipeorgans.creativetab.pipes"))
                    .displayItems((itemDisplayParameters, output) -> {
                        
                        output.accept(AllBlocks.DIAPASON.get());
                        output.accept(AllBlocks.PRESTANT.get());
                        output.accept(AllBlocks.TROMPETTE.get());
                        output.accept(AllBlocks.CHAMADE.get());
                        output.accept(AllBlocks.ENGLISH_HORN.get());
                        output.accept(AllBlocks.KRUMMHORN.get());
                        output.accept(AllBlocks.GEDECKT.get());
                        output.accept(AllBlocks.ROHRFLOTE.get());
                        output.accept(AllBlocks.HOHLFLUTE.get());
                        output.accept(AllBlocks.PICCOLO.get());
                        output.accept(AllBlocks.GAMBA.get());
                        output.accept(AllBlocks.NASARD.get());
                        output.accept(AllBlocks.TIERCE.get());
                        output.accept(AllBlocks.SUBBASS.get());
                        output.accept(AllBlocks.OPEN_WOOD.get());
                        output.accept(AllBlocks.BASSOON.get());
                        //output.accept(AllBlocks.UNTERSATZ.get());
                        output.accept(AllBlocks.POSAUNE.get());
                        output.accept(AllBlocks.VOX_HUMANA.get());
                        output.accept(AllBlocks.VIOLA.get());
                        output.accept(AllBlocks.VOX_CELESTE.get());
                        output.accept(com.zurrtum.create.AllItems.STEAM_WHISTLE);
                        output.accept(AllBlocks.HAUNTED_WHISTLE.get());
                        output.accept(AllBlocks.BASE.get());
                        output.accept(AllBlocks.WINDCHEST_MASTER.get());
                        output.accept(AllBlocks.WINDCHEST.get());
                        output.accept(AllBlocks.NOTE_LINK.get());
                        output.accept(AllItems.BRASS_BOOT.get());
                        output.accept(AllItems.COPPER_BOOT.get());
                        output.accept(AllItems.REINFORCED_COPPER_BOOT.get());
                        output.accept(AllItems.IRON_BOOT.get());
                        output.accept(AllItems.DARK_OAK_BOOT.get());
                        output.accept(AllItems.BRASSBOUND_BOOT.get());
                        output.accept(AllItems.BRASS_REED.get());
                        output.accept(AllItems.TUNING_WIRE.get());
                        output.accept(AllBlocks.KEYBOARD_RELAY.get());
                        output.accept(AllBlocks.TRACKER_BAR.get());
                        output.accept(AllBlocks.ROLL_PUNCHER.get());
                        output.accept(AllItems.MUSIC_ROLL.get());
                    })
                    .build());
    }
}
