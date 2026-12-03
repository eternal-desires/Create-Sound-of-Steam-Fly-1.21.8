package com.finchy.pipeorgans;

import com.finchy.pipeorgans.client.PipeOrgansClientRegistry;
import com.finchy.pipeorgans.midi.client.ClientMidiFileLoader;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PipeOrgansClient implements ClientModInitializer {

    public static final ClientMidiFileLoader MIDI_SENDER = new ClientMidiFileLoader();

    @Override
    public void onInitializeClient() {
        PipeOrgansClientRegistry.register();
    }
}
