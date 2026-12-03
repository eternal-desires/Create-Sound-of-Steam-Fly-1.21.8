package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.content.base.BaseBlock;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayBlock;
import com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherBlock;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarBlock;
import com.finchy.pipeorgans.content.noteLink.NoteLinkBlock;
import com.finchy.pipeorgans.content.pipes.*;
import com.finchy.pipeorgans.content.pipes.generic.GenericExtensionBlock;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlock;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlockItem;
import com.finchy.pipeorgans.content.pipes.generic.StopSize;
import com.finchy.pipeorgans.content.windchest.WindchestBlock;
import com.finchy.pipeorgans.content.windchest.WindchestMasterBlock;
import com.finchy.pipeorgans.registry.BlockEntry;
import com.finchy.pipeorgans.registry.PORegistration;
import com.zurrtum.create.api.stress.BlockStressValues;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class AllBlocks {

    public static final BlockEntry<BaseBlock> BASE = PORegistration.block("base", BaseBlock::new,
            () -> Blocks.COPPER_BLOCK, BlockBehaviour.Properties::requiresCorrectToolForDrops);

    public static final BlockEntry<KeyboardRelayBlock> KEYBOARD_RELAY = PORegistration.block("keyboard_relay", KeyboardRelayBlock::new,
            () -> Blocks.COPPER_BLOCK, BlockBehaviour.Properties::requiresCorrectToolForDrops);

    public static final BlockEntry<TrackerBarBlock> TRACKER_BAR = PORegistration.block("tracker_bar", TrackerBarBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK, p -> p);

    public static final BlockEntry<WindchestBlock> WINDCHEST = PORegistration.block("windchest", WindchestBlock::new,
            () -> Blocks.OAK_PLANKS, p -> p.requiresCorrectToolForDrops().noOcclusion());

    public static final BlockEntry<WindchestMasterBlock> WINDCHEST_MASTER = PORegistration.block("windchest_master", WindchestMasterBlock::new,
            () -> Blocks.OAK_PLANKS, p -> p.requiresCorrectToolForDrops().noOcclusion());

    public static final BlockEntry<RollPuncherBlock> ROLL_PUNCHER = PORegistration.block("roll_puncher", RollPuncherBlock::new,
            () -> Blocks.LECTERN, p -> p.pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));

    @SuppressWarnings("removal")
    public static final BlockEntry<NoteLinkBlock> NOTE_LINK = PORegistration.block("note_link", NoteLinkBlock::new,
            () -> Blocks.SPRUCE_PLANKS, p -> p.mapColor(MapColor.TERRACOTTA_BROWN).forceSolidOn());

    static {
        PORegistration.afterRegistration(() -> {
            // Registrate's onRegister / displaySource transforms of the original
            BlockStressValues.IMPACTS.register(TRACKER_BAR.get(), () -> 4.0); // todo: add stress config for this.
            com.zurrtum.create.AllDisplaySources.register(AllDisplaySources.TRACKER_BAR_FILENAME.get(), TRACKER_BAR.get());
            com.zurrtum.create.AllDisplaySources.register(AllDisplaySources.TRACKER_BAR_BPM.get(), TRACKER_BAR.get());
        });
    }

    //Pipes go here
    public static List<BlockEntry<? extends GenericPipeBlock>> PIPE_BLOCKS = new ArrayList<>();

    public static final BlockEntry<Diapason.DiapasonBlock> DIAPASON = registerPipeBlock(
            "diapason",
            Diapason.DiapasonBlock::new,
            () -> com.zurrtum.create.AllBlocks.ZINC_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Diapason.DiapasonExtensionBlock> DIAPASON_EXTENSION = registerExtensionBlock(
            "diapason_extension",
            Diapason.DiapasonExtensionBlock::new,
            () -> com.zurrtum.create.AllBlocks.ZINC_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<HauntedWhistle.HauntedWhistleBlock> HAUNTED_WHISTLE = registerPipeBlock(
            "haunted_whistle",
            HauntedWhistle.HauntedWhistleBlock::new,
            () -> Blocks.COPPER_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<HauntedWhistle.HauntedWhistleExtensionBlock> HAUNTED_WHISTLE_EXTENSION = registerExtensionBlock(
            "haunted_whistle_extension",
            HauntedWhistle.HauntedWhistleExtensionBlock::new,
            () -> Blocks.COPPER_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Prestant.PrestantBlock> PRESTANT = registerPipeBlock(
            "prestant",
            Prestant.PrestantBlock::new,
            () -> com.zurrtum.create.AllBlocks.ZINC_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.FOUR,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Prestant.PrestantExtensionBlock> PRESTANT_EXTENSION = registerExtensionBlock(
            "prestant_extension",
            Prestant.PrestantExtensionBlock::new,
            () -> com.zurrtum.create.AllBlocks.ZINC_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Gamba.GambaBlock> GAMBA = registerPipeBlock(
            "gamba",
            Gamba.GambaBlock::new,
            () -> Blocks.IRON_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.FOUR,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Gamba.GambaExtensionBlock> GAMBA_EXTENSION = registerExtensionBlock(
            "gamba_extension",
            Gamba.GambaExtensionBlock::new,
            () -> Blocks.IRON_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Gedeckt.GedecktBlock> GEDECKT = registerPipeBlock(
            "gedeckt",
            Gedeckt.GedecktBlock::new,
            () -> Blocks.SPRUCE_PLANKS,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_AXE);


    public static final BlockEntry<Gedeckt.GedecktExtensionBlock> GEDECKT_EXTENSION = registerExtensionBlock(
            "gedeckt_extension",
            Gedeckt.GedecktExtensionBlock::new,
            () -> Blocks.SPRUCE_PLANKS,
            BlockTags.MINEABLE_WITH_AXE);

    public static final BlockEntry<Hohlflute.HohlfluteBlock> HOHLFLUTE = registerPipeBlock(
            "hohlflute",
            Hohlflute.HohlfluteBlock::new,
            () -> Blocks.BIRCH_PLANKS,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.FOUR,
            BlockTags.MINEABLE_WITH_AXE);


    public static final BlockEntry<Hohlflute.HohlfluteExtensionBlock> HOHLFLUTE_EXTENSION = registerExtensionBlock(
            "hohlflute_extension",
            Hohlflute.HohlfluteExtensionBlock::new,
            () -> Blocks.BIRCH_PLANKS,
            BlockTags.MINEABLE_WITH_AXE);

    public static final BlockEntry<Rohrflote.RohrfloteBlock> ROHRFLOTE = registerPipeBlock(
            "rohrflote",
            Rohrflote.RohrfloteBlock::new,
            () -> Blocks.IRON_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Rohrflote.RohrfloteExtensionBlock> ROHRFLOTE_EXTENSION = registerExtensionBlock(
            "rohrflote_extension",
            Rohrflote.RohrfloteExtensionBlock::new,
            () -> Blocks.IRON_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Nasard.NasardBlock> NASARD = registerPipeBlock(
            "nasard",
            Nasard.NasardBlock::new,
            () -> Blocks.COPPER_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.TWOANDTWOTHIRDS,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Nasard.NasardExtensionBlock> NASARD_EXTENSION = registerExtensionBlock(
            "nasard_extension",
            Nasard.NasardExtensionBlock::new,
            () -> Blocks.COPPER_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Tierce.TierceBlock> TIERCE = registerPipeBlock(
            "tierce",
            Tierce.TierceBlock::new,
            () -> Blocks.GOLD_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.ONEANDTHREEFIFTHS,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Tierce.TierceExtensionBlock> TIERCE_EXTENSION = registerExtensionBlock(
            "tierce_extension",
            Tierce.TierceExtensionBlock::new,
            () -> Blocks.GOLD_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Piccolo.PiccoloBlock> PICCOLO = registerPipeBlock(
            "piccolo",
            Piccolo.PiccoloBlock::new,
            () -> Blocks.IRON_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.TWO,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Piccolo.PiccoloExtensionBlock> PICCOLO_EXTENSION = registerExtensionBlock(
            "piccolo_extension",
            Piccolo.PiccoloExtensionBlock::new,
            () -> Blocks.IRON_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);
    
    /*
    public static final BlockEntry<Oktav.OktavBlock> OKTAV = registerPipeBlock(
            "oktav",
            Oktav.OktavBlock::new,
            () -> Blocks.IRON_BLOCK,
            StopSize.TWO,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Oktav.OktavExtensionBlock> OKTAV_EXTENSION = registerExtensionBlock(
            "oktav_extension",
            Oktav.OktavExtensionBlock::new,
            () -> Blocks.IRON_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);
     */

    public static final BlockEntry<Posaune.PosauneBlock> POSAUNE = registerPipeBlock(
            "posaune",
            Posaune.PosauneBlock::new,
            () -> Blocks.DARK_OAK_PLANKS,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.THIRTYTWO,
            BlockTags.MINEABLE_WITH_AXE);


    public static final BlockEntry<Posaune.PosauneExtensionBlock> POSAUNE_EXTENSION = registerExtensionBlock(
            "posaune_extension",
            Posaune.PosauneExtensionBlock::new,
            () -> Blocks.DARK_OAK_PLANKS,
            BlockTags.MINEABLE_WITH_AXE);

    public static final BlockEntry<Bassoon.BassoonBlock> BASSOON = registerPipeBlock(
            "bassoon",
            Bassoon.BassoonBlock::new,
            () -> Blocks.IRON_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.SIXTEEN,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Bassoon.BassoonExtensionBlock> BASSOON_EXTENSION = registerExtensionBlock(
            "bassoon_extension",
            Bassoon.BassoonExtensionBlock::new,
            () -> Blocks.IRON_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Subbass.SubbassBlock> SUBBASS = registerPipeBlock(
            "subbass",
            Subbass.SubbassBlock::new,
            () -> Blocks.DARK_OAK_PLANKS,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.SIXTEEN,
            BlockTags.MINEABLE_WITH_AXE);


    public static final BlockEntry<Subbass.SubbassExtensionBlock> SUBBASS_EXTENSION = registerExtensionBlock(
            "subbass_extension",
            Subbass.SubbassExtensionBlock::new,
            () -> Blocks.DARK_OAK_PLANKS,
            BlockTags.MINEABLE_WITH_AXE);
    
    /*
    public static final BlockEntry<Untersatz.UntersatzBlock> UNTERSATZ = registerPipeBlock(
            "untersatz",
            Untersatz.UntersatzBlock::new,
            () -> Blocks.DARK_OAK_PLANKS,
            StopSize.THIRTYTWO,
            BlockTags.MINEABLE_WITH_AXE);

    public static final BlockEntry<Untersatz.UntersatzExtensionBlock> UNTERSATZ_EXTENSION = registerExtensionBlock(
            "untersatz_extension",
            Untersatz.UntersatzExtensionBlock::new,
            () -> Blocks.DARK_OAK_PLANKS,
            BlockTags.MINEABLE_WITH_AXE);
     */

    public static final BlockEntry<OpenWood.OpenWoodBlock> OPEN_WOOD = registerPipeBlock(
            "open_wood",
            OpenWood.OpenWoodBlock::new,
            () -> Blocks.MANGROVE_PLANKS,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.SIXTEEN,
            BlockTags.MINEABLE_WITH_AXE);


    public static final BlockEntry<OpenWood.OpenWoodExtensionBlock> OPEN_WOOD_EXTENSION = registerExtensionBlock(
            "open_wood_extension",
            OpenWood.OpenWoodExtensionBlock::new,
            () -> Blocks.MANGROVE_PLANKS,
            BlockTags.MINEABLE_WITH_AXE);

    public static final BlockEntry<Trompette.TrompetteBlock> TROMPETTE = registerPipeBlock(
            "trompette",
            Trompette.TrompetteBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Trompette.TrompetteExtensionBlock> TROMPETTE_EXTENSION = registerExtensionBlock(
            "trompette_extension",
            Trompette.TrompetteExtensionBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Chamade.ChamadeBlock> CHAMADE = registerPipeBlock(
            "chamade",
            Chamade.ChamadeBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Chamade.ChamadeExtensionBlock> CHAMADE_EXTENSION = registerExtensionBlock(
            "chamade_extension",
            Chamade.ChamadeExtensionBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Krummhorn.KrummhornBlock> KRUMMHORN = registerPipeBlock(
            "krummhorn",
            Krummhorn.KrummhornBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Krummhorn.KrummhornExtensionBlock> KRUMMHORN_EXTENSION = registerExtensionBlock(
            "krummhorn_extension",
            Krummhorn.KrummhornExtensionBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<EnglishHorn.EnglishHornBlock> ENGLISH_HORN = registerPipeBlock(
            "english_horn",
            EnglishHorn.EnglishHornBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<EnglishHorn.EnglishHornExtensionBlock> ENGLISH_HORN_EXTENSION = registerExtensionBlock(
            "english_horn_extension",
            EnglishHorn.EnglishHornExtensionBlock::new,
            () -> com.zurrtum.create.AllBlocks.BRASS_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<Viola.ViolaBlock> VIOLA = registerPipeBlock(
            "viola",
            Viola.ViolaBlock::new,
            () -> com.zurrtum.create.AllBlocks.INDUSTRIAL_IRON_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);


    public static final BlockEntry<Viola.ViolaExtensionBlock> VIOLA_EXTENSION = registerExtensionBlock(
            "viola_extension",
            Viola.ViolaExtensionBlock::new,
            () -> com.zurrtum.create.AllBlocks.INDUSTRIAL_IRON_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<VoxCeleste.VoxCelesteBlock> VOX_CELESTE = registerPipeBlock(
            "vox_celeste",
            VoxCeleste.VoxCelesteBlock::new,
            () -> com.zurrtum.create.AllBlocks.WEATHERED_IRON_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE,
            "Voix Celeste"); //I didn't misspell it... I SWEAR

    public static final BlockEntry<VoxCeleste.VoxCelesteExtensionBlock> VOX_CELESTE_EXTENSION = registerExtensionBlock(
            "vox_celeste_extension",
            VoxCeleste.VoxCelesteExtensionBlock::new,
            () -> com.zurrtum.create.AllBlocks.WEATHERED_IRON_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE,
            "Voix Celeste Extension");

    public static final BlockEntry<VoxHumana.VoxHumanaBlock> VOX_HUMANA = registerPipeBlock(
            "vox_humana",
            VoxHumana.VoxHumanaBlock::new,
            () -> Blocks.COPPER_BLOCK,
            com.finchy.pipeorgans.content.pipes.generic.StopSize.EIGHT,
            BlockTags.MINEABLE_WITH_PICKAXE);

    public static final BlockEntry<VoxHumana.VoxHumanaExtensionBlock> VOX_HUMANA_EXTENSION = registerExtensionBlock(
            "vox_humana_extension",
            VoxHumana.VoxHumanaExtensionBlock::new,
            () -> Blocks.COPPER_BLOCK,
            BlockTags.MINEABLE_WITH_PICKAXE);

    //register pipe block
    private static <T extends GenericPipeBlock> BlockEntry<T> registerPipeBlock(
            String name, Function<BlockBehaviour.Properties, T> factory,
            Supplier<? extends Block> initialPropertiesCopier,
            StopSize stopsize, TagKey<Block> toolTag) {
        // tags (valid_whistle, the tool tag) come from the data files
        BlockEntry<T> entry = PORegistration.block(name, factory, initialPropertiesCopier, p -> p,
                (b, p) -> new GenericPipeBlockItem(b, p, stopsize));
        PIPE_BLOCKS.add(entry);
        return entry;
    }

    private static <T extends GenericPipeBlock> BlockEntry<T> registerPipeBlock(
            String name, Function<BlockBehaviour.Properties, T> factory,
            Supplier<? extends Block> initialPropertiesCopier,
            StopSize stopsize, TagKey<Block> toolTag,
            @NotNull String nameOverride) {
        return registerPipeBlock(name, factory, initialPropertiesCopier, stopsize, toolTag);
    }

    // register extension block
    private static <T extends GenericExtensionBlock<?>> BlockEntry<T> registerExtensionBlock(
            String name, Function<BlockBehaviour.Properties, T> factory,
            Supplier<? extends Block> initialPropertiesCopier,
            TagKey<Block> toolTag) {
        return PORegistration.block(name, factory, initialPropertiesCopier, p -> p, null);
    }

    private static <T extends GenericExtensionBlock<?>> BlockEntry<T> registerExtensionBlock(
            String name, Function<BlockBehaviour.Properties, T> factory,
            Supplier<? extends Block> initialPropertiesCopier,
            TagKey<Block> toolTag,
            @NotNull String nameOverride) {
        return registerExtensionBlock(name, factory, initialPropertiesCopier, toolTag);
    }

    public static void register() {
    }
}
