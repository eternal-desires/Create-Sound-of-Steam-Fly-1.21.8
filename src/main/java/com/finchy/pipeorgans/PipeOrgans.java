package com.finchy.pipeorgans;

import com.finchy.pipeorgans.content.midi.trackerBar.TrackerBarBlockEntity;
import com.finchy.pipeorgans.init.*;
import com.finchy.pipeorgans.midi.server.ServerMidiLoader;
import com.finchy.pipeorgans.network.AllPackets;
import com.finchy.pipeorgans.registry.PORegistration;
import com.mojang.logging.LogUtils;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v5.ModConfigEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

public class PipeOrgans implements ModInitializer {

    public static final String MOD_ID = "pipeorgans";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final ServerMidiLoader MIDI_RECEIVER = new ServerMidiLoader();

    @Override
    public void onInitialize() {
        AllSoundEvents.register();
        AllTriggers.register();
        AllParticleTypes.register();
        AllDataComponents.register();
        AllDisplaySources.register();

        AllBlocks.register();
        AllItems.register();
        AllBlockEntities.register();
        PORegistration.registerAll();

        AllCreativeModeTabs.register();
        AllMenuTypes.register();
        AllBlockMovementChecks.register();
        AllPackets.register();
        TrackerBarBlockEntity.registerCapabilities();
        com.finchy.pipeorgans.content.noteLink.NoteLinkHandler.register();

        ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.SERVER, ServerConfig.SPEC);
        ModConfigEvents.loading(MOD_ID).register(config -> {
            ClientConfig.onLoad(config);
            ServerConfig.onLoad(config);
        });
        ModConfigEvents.reloading(MOD_ID).register(config -> {
            ClientConfig.onReloading(config);
            ServerConfig.onReloading(config);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> MIDI_RECEIVER.tick());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> MIDI_RECEIVER.shutdown());
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
