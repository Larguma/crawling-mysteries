package dev.larguma.crawlingmysteries.client.block;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.block.custom.WatcherLecternBlock;
import dev.larguma.crawlingmysteries.block.entity.custom.WatcherLecternBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;

public class WatcherLecternBlockEntityModel extends DefaultedBlockGeoModel<WatcherLecternBlockEntity> {

  private static final double TRACKING_RANGE = 24.0;
  private static final double ORB_HEIGHT_OFFSET = 17.375 / 16.0;
  private static final float MIN_PITCH_RAD = -45.0F * Mth.DEG_TO_RAD;
  private static final float MAX_PITCH_RAD = 65.0F * Mth.DEG_TO_RAD;

  public WatcherLecternBlockEntityModel() {
    super(ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "watcher_lectern"));
  }

  @Override
  public void setCustomAnimations(WatcherLecternBlockEntity animatable, long instanceId,
      AnimationState<WatcherLecternBlockEntity> animationState) {
    super.setCustomAnimations(animatable, instanceId, animationState);

    GeoBone eyeBone = getAnimationProcessor().getBone("awakened_eye");
    Level level = animatable.getLevel();
    if (eyeBone == null || level == null) {
      return;
    }

    BlockPos pos = animatable.getBlockPos();
    BlockState state = animatable.getBlockState();
    Direction facing = state.hasProperty(WatcherLecternBlock.FACING)
        ? state.getValue(WatcherLecternBlock.FACING)
        : Direction.NORTH;

    Vec3 eyeWorldPos = new Vec3(pos.getX() + 0.5, pos.getY() + ORB_HEIGHT_OFFSET, pos.getZ() + 0.5);

    Player nearest = level.getNearestPlayer(eyeWorldPos.x, eyeWorldPos.y, eyeWorldPos.z, TRACKING_RANGE,
        EntitySelector.NO_SPECTATORS);

    float targetRotX = 0.0F;
    float targetRotY = 0.0F;

    if (nearest != null) {
      float partialTick = animationState.getPartialTick();
      Vec3 targetPos = nearest.getEyePosition(partialTick);
      Vec3 worldDir = targetPos.subtract(eyeWorldPos);
      if (worldDir.lengthSqr() > 1.0E-5) {
        Vec3 localDir = toLocalSpace(worldDir.normalize(), facing);
        targetRotX = Mth.clamp((float) Math.atan2(localDir.y, Math.hypot(localDir.x, localDir.z)),
            MIN_PITCH_RAD, MAX_PITCH_RAD);
        targetRotY = (float) Math.atan2(-localDir.x, -localDir.z);
      }
    }

    double now = animationState.getAnimationTick();
    double prevTime = animatable.getLastEyeUpdateTime();
    float dt = prevTime < 0.0 ? 1.0F : (float) Mth.clamp(now - prevTime, 0.0, 4.0);
    float alpha = 1.0F - (float) Math.exp(-0.35 * dt);

    float rotX = Mth.lerp(alpha, animatable.getEyeRotX(), targetRotX);
    float rotY = lerpAngleRad(alpha, animatable.getEyeRotY(), targetRotY);
    animatable.setEyeRotationState(rotX, rotY, now);

    eyeBone.setRotX(rotX);
    eyeBone.setRotY(rotY);
    eyeBone.setRotZ(0.0F);
  }

  /**
   * Transforms a world-space direction into the lectern's local block coordinates
   * (undoing {@link WatcherLecternBlockEntityRenderer#rotateBlock}), where -Z is the
   * lectern front.
   */
  private static Vec3 toLocalSpace(Vec3 v, Direction facing) {
    return switch (facing) {
      case EAST -> new Vec3(v.z, v.y, -v.x);
      case SOUTH -> new Vec3(-v.x, v.y, -v.z);
      case WEST -> new Vec3(-v.z, v.y, v.x);
      default -> v;
    };
  }

  private static float lerpAngleRad(float alpha, float current, float target) {
    float diff = Mth.wrapDegrees((target - current) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
    return current + alpha * diff;
  }
}
