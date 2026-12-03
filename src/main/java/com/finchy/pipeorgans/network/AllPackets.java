package com.finchy.pipeorgans.network;

import com.finchy.pipeorgans.PipeOrgans;
import com.finchy.pipeorgans.network.packet.MidiUploadPacket;
import com.finchy.pipeorgans.network.packet.TrackerBarGUIPacket;
import com.finchy.pipeorgans.network.packet.kbr.KBRMidiMessagePacket;
import com.finchy.pipeorgans.network.packet.kbr.KBRStopUsingPacket;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.Locale;

public enum AllPackets {

    // client to server
    MIDI_MESSAGE(KBRMidiMessagePacket.STREAM_CODEC),
    KBR_STOP(KBRStopUsingPacket.STREAM_CODEC),
    MIDI_UPLOAD(MidiUploadPacket.STREAM_CODEC),
    TRACKER_BAR_GUI(TrackerBarGUIPacket.STREAM_CODEC);

    private final CustomPacketPayload.Type<POPacket> type;
    private final StreamCodec<? super RegistryFriendlyByteBuf, ? extends POPacket> codec;

    AllPackets(StreamCodec<? super RegistryFriendlyByteBuf, ? extends POPacket> codec) {
        this.type = new CustomPacketPayload.Type<>(PipeOrgans.asResource(name().toLowerCase(Locale.ROOT)));
        this.codec = codec;
    }

    @SuppressWarnings("unchecked")
    public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> getType() {
        return (CustomPacketPayload.Type<T>) type;
    }

    @SuppressWarnings("unchecked")
    public static void register() {
        for (AllPackets packet : values()) {
            PayloadTypeRegistry.playC2S().register(packet.type, (StreamCodec<? super RegistryFriendlyByteBuf, POPacket>) packet.codec);
            ServerPlayNetworking.registerGlobalReceiver(packet.type, (payload, context) -> payload.handle(context.player()));
        }
    }
}
