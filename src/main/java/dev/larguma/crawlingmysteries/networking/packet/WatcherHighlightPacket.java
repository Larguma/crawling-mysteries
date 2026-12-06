package dev.larguma.crawlingmysteries.networking.packet;

import java.util.ArrayList;
import java.util.List;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record WatcherHighlightPacket(List<BlockPos> positions, int durationTicks) implements CustomPacketPayload {

  public static final CustomPacketPayload.Type<WatcherHighlightPacket> PAYLOAD_TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "watcher_highlight"));

  public static final StreamCodec<ByteBuf, WatcherHighlightPacket> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new)), WatcherHighlightPacket::positions,
      ByteBufCodecs.VAR_INT, WatcherHighlightPacket::durationTicks,
      WatcherHighlightPacket::new);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return PAYLOAD_TYPE;
  }
}
