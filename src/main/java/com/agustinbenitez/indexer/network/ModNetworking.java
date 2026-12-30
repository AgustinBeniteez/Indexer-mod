package com.agustinbenitez.indexer.network;

import com.agustinbenitez.indexer.client.ClientSetup;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(ToggleControllerPacket.TYPE, ToggleControllerPacket.STREAM_CODEC,
                ToggleControllerPacket::handle);
        registrar.playToServer(TransferAllItemsPacket.TYPE, TransferAllItemsPacket.STREAM_CODEC,
                TransferAllItemsPacket::handle);
        registrar.playToServer(RefreshNetworkPacket.TYPE, RefreshNetworkPacket.STREAM_CODEC,
                RefreshNetworkPacket::handle);
        registrar.playToServer(CustomTagFilterPacket.TYPE, CustomTagFilterPacket.STREAM_CODEC,
                CustomTagFilterPacket::handle);
        registrar.playToServer(AttributeFilterPacket.TYPE, AttributeFilterPacket.STREAM_CODEC,
                AttributeFilterPacket::handle);
        registrar.playToServer(NameFilterPacket.TYPE, NameFilterPacket.STREAM_CODEC,
                NameFilterPacket::handle);
        registrar.playToServer(RequestManagerItemsPacket.TYPE, RequestManagerItemsPacket.STREAM_CODEC,
                RequestManagerItemsPacket::handle);
        registrar.playToServer(ExtractItemFromManagerPacket.TYPE, ExtractItemFromManagerPacket.STREAM_CODEC,
                ExtractItemFromManagerPacket::handle);
        registrar.playToServer(CancelExtractionFromManagerPacket.TYPE, CancelExtractionFromManagerPacket.STREAM_CODEC,
                CancelExtractionFromManagerPacket::handle);
        registrar.playToClient(ContainerListUpdatePacket.TYPE, ContainerListUpdatePacket.STREAM_CODEC,
                (packet, context) -> ClientSetup.updateContainers(packet));
        registrar.playToClient(ManagerItemsUpdatePacket.TYPE, ManagerItemsUpdatePacket.STREAM_CODEC,
                (packet, context) -> ClientSetup.updateManagerItems(packet));
    }

    public static void sendToServer(CustomPacketPayload message) {
        PacketDistributor.sendToServer(message);
    }

    public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, message);
    }
}
