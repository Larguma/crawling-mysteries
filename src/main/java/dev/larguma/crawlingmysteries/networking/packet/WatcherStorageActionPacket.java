package dev.larguma.crawlingmysteries.networking.packet;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record WatcherStorageActionPacket(
    int containerId,
    Action action,
    ItemStack targetTemplate,
    int button,
    boolean shiftDown) implements CustomPacketPayload {

  public enum Action {
    CLICK_GRID,
    QUICK_STACK,
    LOCATE_ITEM,
    RESCAN
  }

  public static final CustomPacketPayload.Type<WatcherStorageActionPacket> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "watcher_storage_action"));

  public static final StreamCodec<RegistryFriendlyByteBuf, WatcherStorageActionPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, WatcherStorageActionPacket::containerId,
      ByteBufCodecs.VAR_INT.map(i -> Action.values()[i], Action::ordinal), WatcherStorageActionPacket::action,
      ItemStack.OPTIONAL_STREAM_CODEC, WatcherStorageActionPacket::targetTemplate,
      ByteBufCodecs.VAR_INT, WatcherStorageActionPacket::button,
      ByteBufCodecs.BOOL, WatcherStorageActionPacket::shiftDown,
      WatcherStorageActionPacket::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return PAYLOAD_TYPE;
  }
}
