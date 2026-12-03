package com.finchy.pipeorgans.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** A client-to-server packet; handled on the server thread (replaces Catnip's ServerboundPacketPayload). */
public interface POPacket extends CustomPacketPayload {
    void handle(ServerPlayer player);
}
