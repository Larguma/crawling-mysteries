package dev.larguma.crawlingmysteries.client.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.larguma.crawlingmysteries.item.helper.ItemDataHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

public class AwakenedShieldRenderer extends BlockEntityWithoutLevelRenderer {

  private static final ResourceLocation WHITE_TEXTURE = ResourceLocation
      .withDefaultNamespace("textures/block/white_concrete.png");

  private final ShieldModel shieldModel;

  public AwakenedShieldRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
    super(dispatcher, modelSet);
    this.shieldModel = new ShieldModel(modelSet.bakeLayer(ModelLayers.SHIELD));
  }

  @Override
  public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
      MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
    if (!stack.is(Items.SHIELD)) {
      super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
      return;
    }

    poseStack.pushPose();
    poseStack.scale(1.0F, -1.0F, -1.0F);

    BannerPatternLayers bannerLayers = stack.get(DataComponents.BANNER_PATTERNS);
    DyeColor baseColor = stack.get(DataComponents.BASE_COLOR);
    boolean hasBanner = bannerLayers != null || baseColor != null;

    Material material = hasBanner ? ModelBakery.SHIELD_BASE : ModelBakery.NO_PATTERN_SHIELD;
    VertexConsumer consumer = material.sprite().wrap(ItemRenderer.getFoilBufferDirect(bufferSource,
        this.shieldModel.renderType(material.atlasLocation()), true, stack.hasFoil()));

    this.shieldModel.handle().render(poseStack, consumer, packedLight, packedOverlay);

    if (hasBanner) {
      BannerRenderer.renderPatterns(poseStack, bufferSource, packedLight, packedOverlay,
          this.shieldModel.plate(), material, false,
          baseColor != null ? baseColor : DyeColor.WHITE,
          bannerLayers != null ? bannerLayers : BannerPatternLayers.EMPTY,
          stack.hasFoil());
    } else {
      this.shieldModel.plate().render(poseStack, consumer, packedLight, packedOverlay);
    }

    if (ItemDataHelper.isSentient(stack)) {
      renderCentralEye(poseStack, bufferSource, packedLight, packedOverlay);
    }

    poseStack.popPose();
  }

  private void renderCentralEye(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
      int packedOverlay) {
    VertexConsumer builder = bufferSource.getBuffer(RenderType.entityCutoutNoCull(WHITE_TEXTURE));

    float time = 0;
    if (Minecraft.getInstance().level != null) {
      time = ((float) Minecraft.getInstance().level.getGameTime());
      if (Minecraft.getInstance().getTimer() != null) {
        time += Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
      }
    }

    poseStack.pushPose();
    poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
    poseStack.translate(0.0F, -1.0F, -2.02F);

    float pupilOffsetX = Mth.sin(time * 0.08F) * 0.5F;
    float pupilOffsetY = Mth.cos(time * 0.11F) * 0.5F;

    PoseStack.Pose pose = poseStack.last();

    // white
    drawQuad(pose, builder, -2.3F, -2.3F, 0.0F, 4.6F, 4.6F, 0xFFFFFFFF, packedLight, packedOverlay);

    // cyan
    drawQuad(pose, builder, pupilOffsetX - 1.3F, pupilOffsetY - 1.3F, -0.02F, 2.6F, 2.6F, 0xFF00E5FF, 0xF000F0,
        packedOverlay);

    // black
    drawQuad(pose, builder, pupilOffsetX - 0.8F, pupilOffsetY - 0.8F, -0.04F, 1.6F, 1.6F, 0xFF0A0A12, packedLight,
        packedOverlay);

    // white shine thingy
    drawQuad(pose, builder, pupilOffsetX + 0.1F, pupilOffsetY - 0.6F, -0.06F, 0.5F, 0.5F, 0xFFFFFFFF, 0xF000F0,
        packedOverlay);

    poseStack.popPose();
  }

  private void drawQuad(PoseStack.Pose pose, VertexConsumer builder, float x, float y, float z, float w, float h,
      int color, int light, int overlay) {
    float a = ((color >> 24) & 0xFF) / 255.0F;
    float r = ((color >> 16) & 0xFF) / 255.0F;
    float g = ((color >> 8) & 0xFF) / 255.0F;
    float b = (color & 0xFF) / 255.0F;

    builder.addVertex(pose.pose(), x, y, z).setColor(r, g, b, a).setUv(0, 0).setOverlay(overlay).setLight(light)
        .setNormal(pose, 0, 0, -1);
    builder.addVertex(pose.pose(), x, y + h, z).setColor(r, g, b, a).setUv(0, 1).setOverlay(overlay).setLight(light)
        .setNormal(pose, 0, 0, -1);
    builder.addVertex(pose.pose(), x + w, y + h, z).setColor(r, g, b, a).setUv(1, 1).setOverlay(overlay).setLight(light)
        .setNormal(pose, 0, 0, -1);
    builder.addVertex(pose.pose(), x + w, y, z).setColor(r, g, b, a).setUv(1, 0).setOverlay(overlay).setLight(light)
        .setNormal(pose, 0, 0, -1);
  }
}
