package com.finchy.pipeorgans.client;

import com.finchy.pipeorgans.PipeOrgansClient;
import com.finchy.pipeorgans.client.noteLink.NoteLinkSlotTransforms;
import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayScreen;
import com.finchy.pipeorgans.content.midi.rollPuncher.RollPuncherScreen;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarRenderer;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarScreen;
import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarVisual;
import com.finchy.pipeorgans.content.noteLink.NoteLinkRenderer;
import com.finchy.pipeorgans.content.particles.hauntedJet.HauntedJetParticle;
import com.finchy.pipeorgans.content.pipes.*;
import com.finchy.pipeorgans.gui.ClientsideGUIWrapper;
import com.finchy.pipeorgans.infrastructure.pipePitchScrollValue.PipePitchScrollValueBehaviour;
import com.finchy.pipeorgans.infrastructure.rendering.VerySmartBlockEntityRenderer;
import com.finchy.pipeorgans.init.*;
import com.finchy.pipeorgans.ponder.POPonderPlugin;
import com.finchy.pipeorgans.registry.BlockEntityEntry;
import com.finchy.pipeorgans.registry.PORegistration;
import com.finchy.pipeorgans.util.Keybinding;
import com.zurrtum.create.client.AllBlockEntityBehaviours;
import com.zurrtum.create.client.AllMenuScreens;
import com.zurrtum.create.client.catnip.lang.FontHelper;
import com.zurrtum.create.client.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.KineticStats;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Client registration: what Registrate's renderer/visual/menu/layer/tooltip calls and the NeoForge client events did
 * upstream.
 */
@Environment(EnvType.CLIENT)
public final class PipeOrgansClientRegistry {
    private PipeOrgansClientRegistry() {
    }

    public static void register() {
        AllPartialModels.init();
        AllSpriteShifts.register();

        registerRenderers();
        registerBehaviours();
        registerScreens();

        // Registrate's addLayer(cutoutMipped) on the note link; the keyboard relay and tracker bar models asked for
        // cutout through NeoForge's "render_type", which vanilla 1.21.8 models do not read
        BlockRenderLayerMap.putBlock(AllBlocks.NOTE_LINK.get(), ChunkSectionLayer.CUTOUT_MIPPED);
        BlockRenderLayerMap.putBlock(AllBlocks.KEYBOARD_RELAY.get(), ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(AllBlocks.TRACKER_BAR.get(), ChunkSectionLayer.CUTOUT);

        ParticleFactoryRegistry.getInstance().register(AllParticleTypes.HAUNTED_JET, HauntedJetParticle.Factory::new);

        // CreateRegistrate's tooltip modifier for every item of the mod
        for (Item item : PORegistration.allItems()) {
            TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                    .andThen(TooltipModifier.mapNull(KineticStats.create(item))));
        }
        ItemDescription.useKey(AllBlocks.ROLL_PUNCHER.asItem(), "block.pipeorgans.roll_puncher");

        PonderIndex.addPlugin(new POPonderPlugin());

        KeyBindingHelper.registerKeyBinding(Keybinding.MIDI_CONFIG_KEY);
        ClientTickEvents.END_CLIENT_TICK.register(PipeOrgansClientRegistry::onClientTick);
    }

    private static void onClientTick(Minecraft mc) {
        while (Keybinding.MIDI_CONFIG_KEY.consumeClick()) {
            if (mc.level != null)
                ClientsideGUIWrapper.openMidiConfigGUI(mc.level);
        }
        if (mc.level == null || mc.player == null)
            return;
        PipeOrgansClient.MIDI_SENDER.tick();
        NoteLinkRenderer.tick();
    }

    private static void registerRenderers() {
        BlockEntityRenderers.register(AllBlockEntities.TRACKER_BAR_BLOCK_ENTITY.get(), TrackerBarRenderer::new);
        SimpleBlockEntityVisualizer.builder(AllBlockEntities.TRACKER_BAR_BLOCK_ENTITY.get())
                .factory(TrackerBarVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
        BlockEntityRenderers.register(AllBlockEntities.NOTE_LINK_BLOCK_ENTITY.get(), VerySmartBlockEntityRenderer::new);

        renderer(AllBlockEntities.DIAPASON_BLOCK_ENTITY, Diapason.DiapasonRenderer::new);
        renderer(AllBlockEntities.HAUNTED_WHISTLE_BLOCK_ENTITY, HauntedWhistle.HauntedWhistleRenderer::new);
        renderer(AllBlockEntities.PRESTANT_BLOCK_ENTITY, Prestant.PrestantRenderer::new);
        renderer(AllBlockEntities.GAMBA_BLOCK_ENTITY, Gamba.GambaRenderer::new);
        renderer(AllBlockEntities.GEDECKT_BLOCK_ENTITY, Gedeckt.GedecktRenderer::new);
        renderer(AllBlockEntities.HOHLFLUTE_BLOCK_ENTITY, Hohlflute.HohlfluteRenderer::new);
        renderer(AllBlockEntities.ROHRFLOTE_BLOCK_ENTITY, Rohrflote.RohrfloteRenderer::new);
        renderer(AllBlockEntities.NASARD_BLOCK_ENTITY, Nasard.NasardRenderer::new);
        renderer(AllBlockEntities.TIERCE_BLOCK_ENTITY, Tierce.TierceRenderer::new);
        renderer(AllBlockEntities.PICCOLO_BLOCK_ENTITY, Piccolo.PiccoloRenderer::new);
        renderer(AllBlockEntities.POSAUNE_BLOCK_ENTITY, Posaune.PosauneRenderer::new);
        renderer(AllBlockEntities.BASSOON_BLOCK_ENTITY, Bassoon.BassoonRenderer::new);
        renderer(AllBlockEntities.SUBBASS_BLOCK_ENTITY, Subbass.SubbassRenderer::new);
        renderer(AllBlockEntities.OPEN_WOOD_BLOCK_ENTITY, OpenWood.OpenWoodRenderer::new);
        renderer(AllBlockEntities.TROMPETTE_BLOCK_ENTITY, Trompette.TrompetteRenderer::new);
        renderer(AllBlockEntities.CHAMADE_BLOCK_ENTITY, Chamade.ChamadeRenderer::new);
        renderer(AllBlockEntities.KRUMMHORN_BLOCK_ENTITY, Krummhorn.KrummhornRenderer::new);
        renderer(AllBlockEntities.ENGLISH_HORN_BLOCK_ENTITY, EnglishHorn.EnglishHornRenderer::new);
        renderer(AllBlockEntities.VIOLA_BLOCK_ENTITY, Viola.ViolaRenderer::new);
        renderer(AllBlockEntities.VOX_CELESTE_BLOCK_ENTITY, VoxCeleste.VoxCelesteRenderer::new);
        renderer(AllBlockEntities.VOX_HUMANA_BLOCK_ENTITY, VoxHumana.VoxHumanaRenderer::new);

        if (REGISTERED_PIPE_RENDERERS != AllBlockEntities.PIPE_BLOCK_ENTITIES.size())
            throw new IllegalStateException("Every pipe block entity needs a renderer: " + REGISTERED_PIPE_RENDERERS
                    + " of " + AllBlockEntities.PIPE_BLOCK_ENTITIES.size());
    }

    private static int REGISTERED_PIPE_RENDERERS;

    private static <T extends BlockEntity> void renderer(BlockEntityEntry<T> entry, BlockEntityRendererProvider<T> provider) {
        BlockEntityRenderers.register(entry.get(), provider);
        REGISTERED_PIPE_RENDERERS++;
    }

    private static void registerBehaviours() {
        AllBlockEntityBehaviours.add(AllBlockEntities.NOTE_LINK_BLOCK_ENTITY.get(),
                be -> new PipePitchScrollValueBehaviour<>(be, NoteLinkSlotTransforms.PITCH,
                        Component.translatable("block.pipeorgans.note_link.pitch_slot.label")));
        AllBlockEntityBehaviours.add(AllBlockEntities.TRACKER_BAR_BLOCK_ENTITY.get(),
                KineticAudioBehaviour::new, KineticTooltipBehaviour::new);
    }

    private static void registerScreens() {
        AllMenuScreens.register(AllMenuTypes.TRACKER_BAR_MENU, TrackerBarScreen::create);
        AllMenuScreens.register(AllMenuTypes.KEYBOARD_RELAY_MENU, KeyboardRelayScreen::create);
        AllMenuScreens.register(AllMenuTypes.ROLL_PUNCHER_MENU, RollPuncherScreen::create);
    }
}
