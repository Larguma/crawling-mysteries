package dev.larguma.crawlingmysteries.client.storage;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Renders pulsing spectral outlines around containers located via the Watcher storage UI.
 */
@EventBusSubscriber(modid = CrawlingMysteries.MOD_ID, value = Dist.CLIENT)
public final class ClientWatcherHighlightManager {
  private static final List<BlockPos> HIGHLIGHTED = new ArrayList<>();
  private static int remainingTicks = 0;

  private ClientWatcherHighlightManager() {
  }

  public static void setHighlights(List<BlockPos> positions, int durationTicks) {
    HIGHLIGHTED.clear();
    HIGHLIGHTED.addAll(positions);
    remainingTicks = durationTicks;
  }

  public static void clear() {
    HIGHLIGHTED.clear();
    remainingTicks = 0;
  }

  @SubscribeEvent
  public static void onClientTick(ClientTickEvent.Post event) {
    if (remainingTicks > 0) {
      remainingTicks--;
      if (remainingTicks == 0) {
        HIGHLIGHTED.clear();
      }
    }
  }

  @SubscribeEvent
  public static void onRenderLevelStage(RenderLevelStageEvent event) {
    if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || HIGHLIGHTED.isEmpty()) {
      return;
    }

    Minecraft mc = Minecraft.getInstance();
    if (mc.level == null) {
      return;
    }

    PoseStack poseStack = event.getPoseStack();
    Vec3 cam = event.getCamera().getPosition();
    MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
    VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());

    float pulse = 0.55F + 0.45F * (float) Math.sin((mc.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(true)) * 0.25F);

    poseStack.pushPose();
    poseStack.translate(-cam.x, -cam.y, -cam.z);

    for (BlockPos pos : HIGHLIGHTED) {
      AABB box = new AABB(pos).inflate(0.01);
      LevelRenderer.renderLineBox(poseStack, consumer, box, 0.72F, 0.35F, 1.0F, pulse);
    }

    poseStack.popPose();

    RenderSystem.disableDepthTest();
    bufferSource.endBatch(RenderType.lines());
    RenderSystem.enableDepthTest();
  }
}
