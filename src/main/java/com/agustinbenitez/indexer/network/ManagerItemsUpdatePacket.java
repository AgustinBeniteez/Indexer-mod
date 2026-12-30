package com.agustinbenitez.indexer.network;

import com.agustinbenitez.indexer.IndexerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record ManagerItemsUpdatePacket(List<Entry> entries) implements CustomPacketPayload {
    public static final Type<ManagerItemsUpdatePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(IndexerMod.MOD_ID, "manager_items_update"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ManagerItemsUpdatePacket> STREAM_CODEC = StreamCodec
            .composite(
                    Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), ManagerItemsUpdatePacket::entries,
                    ManagerItemsUpdatePacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public record Entry(ItemStack stackVariant, int count, boolean pending) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Entry::stackVariant,
                ByteBufCodecs.INT, Entry::count,
                ByteBufCodecs.BOOL, Entry::pending,
                Entry::new);
    }
}
