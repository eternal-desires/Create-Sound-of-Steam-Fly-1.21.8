package com.finchy.pipeorgans.network.packet.kbr;

import com.finchy.pipeorgans.content.midi.keyboardRelay.KeyboardRelayBlockEntity;
import com.finchy.pipeorgans.network.AllPackets;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class KBRStopUsingPacket extends KBRPacketBase {

    public static final StreamCodec<ByteBuf, KBRStopUsingPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
            KBRStopUsingPacket::new, KBRPacketBase::getKBRPos
    );
    
    public KBRStopUsingPacket(BlockPos KBRPos) {
        super(KBRPos);
    }

    @Override
    protected void handleKBR(ServerPlayer player, KeyboardRelayBlockEntity kbr) {
        kbr.tryStopUsing(player);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return AllPackets.KBR_STOP.getType();
    }
}
