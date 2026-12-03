package com.finchy.pipeorgans.init;

import com.finchy.pipeorgans.content.base.BaseBlockEntity;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayBlockEntity;
import com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherBlockEntity;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarBlockEntity;
import com.finchy.pipeorgans.content.noteLink.NoteLinkBlockEntity;
import com.finchy.pipeorgans.content.pipes.*;
import com.finchy.pipeorgans.content.pipes.generic.GenericPipeBlockEntity;
import com.finchy.pipeorgans.registry.BlockEntityEntry;
import com.finchy.pipeorgans.registry.PORegistration;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Renderers and visuals are registered on the client: {@code client.PipeOrgansClientRegistry}. */
public class AllBlockEntities {

    /** Every pipe block entity type, for the client registration of the pipe renderers. */
    public static final List<BlockEntityEntry<? extends GenericPipeBlockEntity>> PIPE_BLOCK_ENTITIES = new ArrayList<>();

    public static final BlockEntityEntry<BaseBlockEntity> BASE_BLOCK_ENTITY = PORegistration
            .blockEntity("base_block_entity", BaseBlockEntity::new, AllBlocks.BASE);

    public static final BlockEntityEntry<KeyboardRelayBlockEntity> KEYBOARD_RELAY_BLOCK_ENTITY = PORegistration
            .blockEntity("keyboard_relay_block_entity", KeyboardRelayBlockEntity::new, AllBlocks.KEYBOARD_RELAY);

    public static final BlockEntityEntry<TrackerBarBlockEntity> TRACKER_BAR_BLOCK_ENTITY = PORegistration
            .blockEntity("tracker_bar_block_entity", TrackerBarBlockEntity::new, AllBlocks.TRACKER_BAR);

    public static final BlockEntityEntry<RollPuncherBlockEntity> ROLL_PUNCHER_BLOCK_ENTITY = PORegistration
            .blockEntity("roll_puncher_block_entity", RollPuncherBlockEntity::new, AllBlocks.ROLL_PUNCHER);

    public static final BlockEntityEntry<NoteLinkBlockEntity> NOTE_LINK_BLOCK_ENTITY = PORegistration
            .blockEntity("note_link", NoteLinkBlockEntity::new, AllBlocks.NOTE_LINK);

    public static final BlockEntityEntry<Diapason.DiapasonBlockEntity> DIAPASON_BLOCK_ENTITY = registerPipeBlockEntity(
            "diapason_block_entity",
            Diapason.DiapasonBlockEntity::new,
            AllBlocks.DIAPASON);

    public static final BlockEntityEntry<HauntedWhistle.HauntedWhistleBlockEntity> HAUNTED_WHISTLE_BLOCK_ENTITY = registerPipeBlockEntity(
            "haunted_whistle_block_entity",
            HauntedWhistle.HauntedWhistleBlockEntity::new,
            AllBlocks.HAUNTED_WHISTLE);

    public static final BlockEntityEntry<Prestant.PrestantBlockEntity> PRESTANT_BLOCK_ENTITY = registerPipeBlockEntity(
            "prestant_block_entity",
            Prestant.PrestantBlockEntity::new,
            AllBlocks.PRESTANT);

    public static final BlockEntityEntry<Gamba.GambaBlockEntity> GAMBA_BLOCK_ENTITY = registerPipeBlockEntity(
            "gamba_block_entity",
            Gamba.GambaBlockEntity::new,
            AllBlocks.GAMBA);

    public static final BlockEntityEntry<Gedeckt.GedecktBlockEntity> GEDECKT_BLOCK_ENTITY = registerPipeBlockEntity(
            "gedeckt_block_entity",
            Gedeckt.GedecktBlockEntity::new,
            AllBlocks.GEDECKT);

    public static final BlockEntityEntry<Hohlflute.HohlfluteBlockEntity> HOHLFLUTE_BLOCK_ENTITY = registerPipeBlockEntity(
            "hohlflute_block_entity",
            Hohlflute.HohlfluteBlockEntity::new,
            AllBlocks.HOHLFLUTE);

    public static final BlockEntityEntry<Rohrflote.RohrfloteBlockEntity> ROHRFLOTE_BLOCK_ENTITY = registerPipeBlockEntity(
            "rohrflote_block_entity",
            Rohrflote.RohrfloteBlockEntity::new,
            AllBlocks.ROHRFLOTE);

    public static final BlockEntityEntry<Nasard.NasardBlockEntity> NASARD_BLOCK_ENTITY = registerPipeBlockEntity(
            "nasard_block_entity",
            Nasard.NasardBlockEntity::new,
            AllBlocks.NASARD);

    public static final BlockEntityEntry<Tierce.TierceBlockEntity> TIERCE_BLOCK_ENTITY = registerPipeBlockEntity(
            "tierce_block_entity",
            Tierce.TierceBlockEntity::new,
            AllBlocks.TIERCE);

    public static final BlockEntityEntry<Piccolo.PiccoloBlockEntity> PICCOLO_BLOCK_ENTITY = registerPipeBlockEntity(
            "piccolo_block_entity",
            Piccolo.PiccoloBlockEntity::new,
            AllBlocks.PICCOLO);

    /*
    public static final BlockEntityEntry<Oktav.OktavBlockEntity> OKTAV_BLOCK_ENTITY = registerPipeBlockEntity(
            "oktav_block_entity",
            Oktav.OktavBlockEntity::new,
            AllBlocks.OKTAV);
     */

    public static final BlockEntityEntry<Posaune.PosauneBlockEntity> POSAUNE_BLOCK_ENTITY = registerPipeBlockEntity(
            "posaune_block_entity",
            Posaune.PosauneBlockEntity::new,
            AllBlocks.POSAUNE);

    public static final BlockEntityEntry<Bassoon.BassoonBlockEntity> BASSOON_BLOCK_ENTITY = registerPipeBlockEntity(
            "bassoon_block_entity",
            Bassoon.BassoonBlockEntity::new,
            AllBlocks.BASSOON);

    public static final BlockEntityEntry<Subbass.SubbassBlockEntity> SUBBASS_BLOCK_ENTITY = registerPipeBlockEntity(
            "subbass_block_entity",
            Subbass.SubbassBlockEntity::new,
            AllBlocks.SUBBASS);
    
    /*
    public static final BlockEntityEntry<Untersatz.UntersatzBlockEntity> UNTERSATZ_BLOCK_ENTITY = registerPipeBlockEntity(
            "untersatz_block_entity",
            Untersatz.UntersatzBlockEntity::new,
            AllBlocks.UNTERSATZ);
     */

    public static final BlockEntityEntry<OpenWood.OpenWoodBlockEntity> OPEN_WOOD_BLOCK_ENTITY = registerPipeBlockEntity(
            "open_wood_block_entity",
            OpenWood.OpenWoodBlockEntity::new,
            AllBlocks.OPEN_WOOD);

    public static final BlockEntityEntry<Trompette.TrompetteBlockEntity> TROMPETTE_BLOCK_ENTITY = registerPipeBlockEntity(
            "trompette_block_entity",
            Trompette.TrompetteBlockEntity::new,
            AllBlocks.TROMPETTE);

    public static final BlockEntityEntry<Chamade.ChamadeBlockEntity> CHAMADE_BLOCK_ENTITY = registerPipeBlockEntity(
            "chamade_block_entity",
            Chamade.ChamadeBlockEntity::new,
            AllBlocks.CHAMADE);

    public static final BlockEntityEntry<Krummhorn.KrummhornBlockEntity> KRUMMHORN_BLOCK_ENTITY = registerPipeBlockEntity(
            "krumhorn_block_entity",
            Krummhorn.KrummhornBlockEntity::new,
            AllBlocks.KRUMMHORN);

    public static final BlockEntityEntry<EnglishHorn.EnglishHornBlockEntity> ENGLISH_HORN_BLOCK_ENTITY = registerPipeBlockEntity(
            "english_horn_block_entity",
            EnglishHorn.EnglishHornBlockEntity::new,
            AllBlocks.ENGLISH_HORN);

    public static final BlockEntityEntry<Viola.ViolaBlockEntity> VIOLA_BLOCK_ENTITY = registerPipeBlockEntity(
            "viola_block_entity",
            Viola.ViolaBlockEntity::new,
            AllBlocks.VIOLA);

    public static final BlockEntityEntry<VoxCeleste.VoxCelesteBlockEntity> VOX_CELESTE_BLOCK_ENTITY = registerPipeBlockEntity(
            "vox_celeste_block_entity",
            VoxCeleste.VoxCelesteBlockEntity::new,
            AllBlocks.VOX_CELESTE);

    public static final BlockEntityEntry<VoxHumana.VoxHumanaBlockEntity> VOX_HUMANA_BLOCK_ENTITY = registerPipeBlockEntity(
            "vox_humana_block_entity",
            VoxHumana.VoxHumanaBlockEntity::new,
            AllBlocks.VOX_HUMANA);

    private static <T extends GenericPipeBlockEntity> BlockEntityEntry<T> registerPipeBlockEntity(
            String name, PORegistration.BlockEntityFactory<T> factory, Supplier<? extends Block> block) {
        BlockEntityEntry<T> entry = PORegistration.blockEntity(name, factory, block);
        PIPE_BLOCK_ENTITIES.add(entry);
        return entry;
    }

    public static void register() {
    }
}
