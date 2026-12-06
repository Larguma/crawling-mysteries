package dev.larguma.crawlingmysteries.block.custom;

import dev.larguma.crawlingmysteries.block.entity.custom.AbstractWatcherNodeBlockEntity;
import dev.larguma.crawlingmysteries.networking.packet.BetterToastPacket;
import dev.larguma.crawlingmysteries.storage.OculusNetworkHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Shared base block for nodes in the Oculus line-of-sight storage network.
 */
public abstract class AbstractWatcherNodeBlock extends BaseEntityBlock {

  protected AbstractWatcherNodeBlock(Properties properties) {
    super(properties);
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.MODEL;
  }

  /**
   * They don't block sightlines.
   */
  @Override
  public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return Shapes.empty();
  }

  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
      BlockHitResult hitResult) {
    if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
        && level.getBlockEntity(pos) instanceof AbstractWatcherNodeBlockEntity nodeBe) {
      if (player.isCrouching()) {
        pingNetwork(serverPlayer, level, pos);
      } else {
        level.playSound(null, pos, SoundEvents.ENDER_EYE_DEATH, SoundSource.BLOCKS, 0.5F, 1.3F);
        serverPlayer.openMenu(nodeBe, pos);
      }
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }

  private static void pingNetwork(ServerPlayer player, Level level, BlockPos origin) {
    OculusNetworkHelper.NetworkScanResult scan = OculusNetworkHelper.collectNetwork(level, origin);
    int containers = scan.containers().size();
    int nodes = scan.nodes().size();

    PacketDistributor.sendToPlayer(player, new BetterToastPacket(
        Component.translatable("message.crawlingmysteries.oculus_network.ping", containers, nodes),
        BetterToastPacket.TYPE_INFO,
        level.getBlockState(origin).getBlock().asItem()));

    level.playSound(null, origin, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.1F);

    if (level instanceof ServerLevel serverLevel) {
      Vec3 originCenter = Vec3.atCenterOf(origin);
      for (BlockPos containerPos : scan.containers()) {
        spawnSightlineBeam(serverLevel, originCenter, Vec3.atCenterOf(containerPos), false);
      }
      for (BlockPos nodePos : scan.nodes()) {
        if (!nodePos.equals(origin)) {
          spawnSightlineBeam(serverLevel, originCenter, Vec3.atCenterOf(nodePos), true);
        }
      }
    }
  }

  private static void spawnSightlineBeam(ServerLevel level, Vec3 from, Vec3 to, boolean isNodeLink) {
    Vec3 diff = to.subtract(from);
    int steps = Math.clamp((int) (diff.length() * 1.5), 4, 20);
    for (int i = 1; i <= steps; i++) {
      double t = (double) i / steps;
      Vec3 p = from.add(diff.scale(t));
      level.sendParticles(
          isNodeLink ? ParticleTypes.END_ROD : ParticleTypes.WITCH,
          p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
    }
  }
}
