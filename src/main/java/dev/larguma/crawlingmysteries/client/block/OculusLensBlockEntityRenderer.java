package dev.larguma.crawlingmysteries.client.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.larguma.crawlingmysteries.block.custom.OculusLensBlock;
import dev.larguma.crawlingmysteries.block.entity.custom.OculusLensBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class OculusLensBlockEntityRenderer extends GeoBlockRenderer<OculusLensBlockEntity> {

  public OculusLensBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    super(new OculusLensBlockEntityModel());
  }

  @Override
  protected Direction getFacing(OculusLensBlockEntity block) {
    return block.getBlockState().getValue(OculusLensBlock.FACING);
  }

  @Override
  protected void rotateBlock(Direction facing, PoseStack poseStack) {
    poseStack.translate(0.0F, 0.5F, 0.0F);
    switch (facing) {
      case DOWN -> poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
      case NORTH -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
      case SOUTH -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
      case WEST -> poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
      case EAST -> poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
      case UP -> {
        // Default
      }
    }
    poseStack.translate(0.0F, -0.5F, 0.0F);
  }
}
