package com.agustinbenitez.indexer.network;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.menu.IndexerManagerMenu;
import com.agustinbenitez.indexer.block.entity.IndexerManagerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ExtractItemFromManagerPacket(BlockPos managerPos, ResourceLocation itemId, int count,
        ItemStack variantStack) implements CustomPacketPayload {
    public static final Type<ExtractItemFromManagerPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(IndexerMod.MOD_ID, "extract_item_from_manager"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExtractItemFromManagerPacket> STREAM_CODEC = StreamCodec
            .composite(
                    BlockPos.STREAM_CODEC, ExtractItemFromManagerPacket::managerPos,
                    ResourceLocation.STREAM_CODEC, ExtractItemFromManagerPacket::itemId,
                    ByteBufCodecs.INT, ExtractItemFromManagerPacket::count,
                    ItemStack.STREAM_CODEC, ExtractItemFromManagerPacket::variantStack,
                    ExtractItemFromManagerPacket::new);

    public static ExtractItemFromManagerPacket create(BlockPos managerPos, ResourceLocation itemId, int count,
            ItemStack variantStack) {
        ItemStack copy = variantStack.copy();
        copy.setCount(1);
        return new ExtractItemFromManagerPacket(managerPos, itemId, count, copy);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof IndexerManagerMenu menu
                && menu.stillValid(player) && menu.getBlockEntity().getBlockPos().equals(managerPos)) {
            IndexerManagerBlockEntity manager = menu.getBlockEntity();
            if (count < 1 || count > 64 || !itemId.equals(BuiltInRegistries.ITEM.getKey(variantStack.getItem()))) {
                return;
            }
            int moved = manager.extractImmediately(itemId, count, variantStack);
            int remaining = Math.max(0, count - moved);
            if (remaining > 0 && !manager.isInventoryFull()) {
                manager.queueExtraction(itemId, remaining, variantStack);
            }
            manager.sendItemsTo(player);
        }
    }
}
