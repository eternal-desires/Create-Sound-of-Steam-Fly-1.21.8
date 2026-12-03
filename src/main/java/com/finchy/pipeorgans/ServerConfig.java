package com.finchy.pipeorgans;


import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ServerConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.IntValue MIDI_FILE_SIZE_LIMIT = BUILDER
            .comment("The maximum allowed file size of uploaded MIDI files. [in KiloBytes]")
            .defineInRange("midiFileSizeLimit", 256, 64, 1024);

    private static final ModConfigSpec.IntValue MAX_MIDI_FILES = BUILDER
            .comment("The amount of MIDI files a player can upload until previous ones are overwritten.")
            .defineInRange("maxMidiFiles", 16, 1, 128);

    private static final ModConfigSpec.IntValue MAX_MIDI_PACKET_SIZE = BUILDER
            .comment("The maximum packet size uploaded MIDI files are split into. [in Bytes]")
            .defineInRange("maxMidiPacketSize", 1024, 256, 32767);

    private static final ModConfigSpec.IntValue MIDI_IDLE_TIMEOUT = BUILDER
            .comment("Amount of game ticks without new packets arriving until an active MIDI upload process is discarded.")
            .defineInRange("midiIdleTimeout", 600, 100, 1200);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static long midiFileSizeLimit;
    public static int maxMidiFiles;
    public static long maxMidiPacketSize;
    public static int midiIdleTimeout;

    public static void onLoad(ModConfig config) {
        if (config.getSpec() == SPEC) {
            midiFileSizeLimit = MIDI_FILE_SIZE_LIMIT.get();
            maxMidiFiles = MAX_MIDI_FILES.get();
            maxMidiPacketSize = MAX_MIDI_PACKET_SIZE.get();
            midiIdleTimeout = MIDI_IDLE_TIMEOUT.get();
        }
    }
    public static void onReloading(ModConfig config) {
        if (config.getSpec() == SPEC) {
            midiFileSizeLimit = MIDI_FILE_SIZE_LIMIT.get();
            maxMidiFiles = MAX_MIDI_FILES.get();
            maxMidiPacketSize = MAX_MIDI_PACKET_SIZE.get();
            midiIdleTimeout = MIDI_IDLE_TIMEOUT.get();
        }
    }
}
