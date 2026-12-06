package dev.larguma.crawlingmysteries.client.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.larguma.crawlingmysteries.block.custom.WatcherLecternBlock;
import dev.larguma.crawlingmysteries.block.entity.custom.WatcherLecternBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class WatcherLecternBlockEntityRenderer extends GeoBlockRenderer<WatcherLecternBlockEntity> {

  public WatcherLecternBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    super(new WatcherLecternBlockEntityModel());
  }

  @Override
  protected Direction getFacing(WatcherLecternBlockEntity block) {
    return block.getBlockState().getValue(WatcherLecternBlock.FACING);
  }

  @Override
  protected void rotateBlock(Direction facing, PoseStack poseStack) {
    switch (facing) {
      case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
      case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
      case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
      default -> {
        // NORTH
      }
    }
  }

  @Override
  public AABB getRenderBoundingBox(WatcherLecternBlockEntity blockEntity) {
    BlockPos pos = blockEntity.getBlockPos();
    return AABB.encapsulatingFullBlocks(pos, pos.above());
  }
}
