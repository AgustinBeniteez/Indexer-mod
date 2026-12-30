package com.agustinbenitez.indexer.network;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.menu.IndexerManagerMenu;
import com.agustinbenitez.indexer.block.entity.IndexerManagerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RequestManagerItemsPacket(BlockPos managerPos) implements CustomPacketPayload {
    public static final Type<RequestManagerItemsPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(IndexerMod.MOD_ID, "request_manager_items"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestManagerItemsPacket> STREAM_CODEC = StreamCodec
            .composite(
                    BlockPos.STREAM_CODEC, RequestManagerItemsPacket::managerPos,
                    RequestManagerItemsPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof IndexerManagerMenu menu
                && menu.stillValid(player) && menu.getBlockEntity().getBlockPos().equals(managerPos)) {
            IndexerManagerBlockEntity manager = menu.getBlockEntity();
            manager.sendItemsTo(player);
        }
    }
}
