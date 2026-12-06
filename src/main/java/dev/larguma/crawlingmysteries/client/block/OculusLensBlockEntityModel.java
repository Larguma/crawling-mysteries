package dev.larguma.crawlingmysteries.client.block;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.block.custom.OculusLensBlock;
import dev.larguma.crawlingmysteries.block.entity.custom.OculusLensBlockEntity;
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

public class OculusLensBlockEntityModel extends DefaultedBlockGeoModel<OculusLensBlockEntity> {

  private static final double TRACKING_RANGE = 24.0;
  private static final float MAX_TILT_RAD = 60.0F * Mth.DEG_TO_RAD;
  private static final double ORB_CENTER_OFFSET = -3.0 / 16.0;

  public OculusLensBlockEntityModel() {
    super(ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "oculus_lens"));
  }

  @Override
  public void setCustomAnimations(OculusLensBlockEntity animatable, long instanceId,
      AnimationState<OculusLensBlockEntity> animationState) {
    super.setCustomAnimations(animatable, instanceId, animationState);

    GeoBone eyeBone = getAnimationProcessor().getBone("awakened_eye");
    Level level = animatable.getLevel();
    if (eyeBone == null || level == null) {
      return;
    }

    BlockPos pos = animatable.getBlockPos();
    BlockState state = animatable.getBlockState();
    Direction facing = state.hasProperty(OculusLensBlock.FACING) ? state.getValue(OculusLensBlock.FACING)
        : Direction.UP;

    Vec3 eyeWorldPos = Vec3.atCenterOf(pos)
        .add(Vec3.atLowerCornerOf(facing.getNormal()).scale(ORB_CENTER_OFFSET));

    Player nearest = level.getNearestPlayer(eyeWorldPos.x, eyeWorldPos.y, eyeWorldPos.z, TRACKING_RANGE,
        EntitySelector.NO_SPECTATORS);

    float targetRotX = 0.0F;
    float targetRotZ = 0.0F;

    if (nearest != null) {
      float partialTick = animationState.getPartialTick();
      Vec3 targetPos = nearest.getEyePosition(partialTick);
      Vec3 worldDir = targetPos.subtract(eyeWorldPos);
      if (worldDir.lengthSqr() > 1.0E-5) {
        Vec3 localDir = toLocalSpace(worldDir.normalize(), facing);
        Vec3 clamped = clampToCone(localDir, MAX_TILT_RAD);
        targetRotX = (float) Math.atan2(clamped.z, Math.hypot(clamped.x, clamped.y));
        targetRotZ = (float) Math.atan2(-clamped.x, clamped.y);
      }
    }

    double now = animationState.getAnimationTick();
    double prevTime = animatable.getLastEyeUpdateTime();
    float dt = prevTime < 0.0 ? 1.0F : (float) Mth.clamp(now - prevTime, 0.0, 4.0);
    float alpha = 1.0F - (float) Math.exp(-0.35 * dt);

    float rotX = Mth.lerp(alpha, animatable.getEyeRotX(), targetRotX);
    float rotZ = Mth.lerp(alpha, animatable.getEyeRotZ(), targetRotZ);
    animatable.setEyeRotationState(rotX, rotZ, now);

    eyeBone.setRotX(rotX);
    eyeBone.setRotY(0.0F);
    eyeBone.setRotZ(rotZ);
  }

  /**
   * Transforms a world-space direction vector into the Oculus Lens's local block
   * coordinates (undoing {@link OculusLensBlockEntityRenderer#rotateBlock}),
   * where +Y points outward from the mount.
   */
  private static Vec3 toLocalSpace(Vec3 v, Direction facing) {
    return switch (facing) {
      case UP -> v;
      case DOWN -> new Vec3(v.x, -v.y, -v.z);
      case NORTH -> new Vec3(v.x, -v.z, v.y);
      case SOUTH -> new Vec3(v.x, v.z, -v.y);
      case WEST -> new Vec3(v.y, -v.x, v.z);
      case EAST -> new Vec3(-v.y, v.x, v.z);
    };
  }

  /**
   * Clamps a unit direction vector to within {@code maxAngleRad} of local +Y
   * so the eyeball stays inside its socket when a player moves behind the
   * mounting wall.
   */
  private static Vec3 clampToCone(Vec3 localDir, float maxAngleRad) {
    double minCos = Math.cos(maxAngleRad);
    if (localDir.y >= minCos) {
      return localDir;
    }
    double horizLen = Math.hypot(localDir.x, localDir.z);
    if (horizLen < 1.0E-5) {
      return new Vec3(0.0, minCos, Math.sin(maxAngleRad));
    }
    double sinMax = Math.sin(maxAngleRad);
    return new Vec3(
        (localDir.x / horizLen) * sinMax,
        minCos,
        (localDir.z / horizLen) * sinMax);
  }
}
