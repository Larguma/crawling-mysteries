package dev.larguma.crawlingmysteries.networking.packet;

import java.util.ArrayList;
import java.util.List;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.storage.OculusNetworkHelper.StoredItemEntry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record WatcherStorageSyncPacket(
    int containerId,
    int containerCount,
    int nodeCount,
    List<StoredItemEntry> entries) implements CustomPacketPayload {

  public static final CustomPacketPayload.Type<WatcherStorageSyncPacket> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "watcher_storage_sync"));

  private static final StreamCodec<RegistryFriendlyByteBuf, StoredItemEntry> ENTRY_CODEC = StreamCodec.composite(
      ItemStack.OPTIONAL_STREAM_CODEC, StoredItemEntry::template,
      ByteBufCodecs.VAR_INT, StoredItemEntry::count,
      StoredItemEntry::new);

  public static final StreamCodec<RegistryFriendlyByteBuf, WatcherStorageSyncPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, WatcherStorageSyncPacket::containerId,
      ByteBufCodecs.VAR_INT, WatcherStorageSyncPacket::containerCount,
      ByteBufCodecs.VAR_INT, WatcherStorageSyncPacket::nodeCount,
      ENTRY_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)), WatcherStorageSyncPacket::entries,
      WatcherStorageSyncPacket::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return PAYLOAD_TYPE;
  }
}
