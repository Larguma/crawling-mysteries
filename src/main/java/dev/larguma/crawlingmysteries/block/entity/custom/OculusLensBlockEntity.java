package dev.larguma.crawlingmysteries.block.entity.custom;

import dev.larguma.crawlingmysteries.Config;
import dev.larguma.crawlingmysteries.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtil;

public class OculusLensBlockEntity extends AbstractWatcherNodeBlockEntity implements GeoBlockEntity {

  protected static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

  // Client-only smoothed eye tracking state
  private float eyeRotX = 0.0F;
  private float eyeRotZ = 0.0F;
  private double lastEyeUpdateTime = -1.0;

  public OculusLensBlockEntity(BlockPos pos, BlockState blockState) {
    super(ModBlockEntities.OCULUS_LENS_BE.get(), pos, blockState);
  }

  public float getEyeRotX() {
    return this.eyeRotX;
  }

  public float getEyeRotZ() {
    return this.eyeRotZ;
  }

  public double getLastEyeUpdateTime() {
    return this.lastEyeUpdateTime;
  }

  public void setEyeRotationState(float rotX, float rotZ, double updateTime) {
    this.eyeRotX = rotX;
    this.eyeRotZ = rotZ;
    this.lastEyeUpdateTime = updateTime;
  }

  @Override
  public int getVisionRange() {
    return Config.SERVER.oculusLensRange.get();
  }

  // #region Gecko
  @Override
  public void registerControllers(ControllerRegistrar controllers) {
    controllers.add(new AnimationController<>(this, "Idle", 0, this::idleAnimController));
  }

  protected <E extends OculusLensBlockEntity> PlayState idleAnimController(final AnimationState<E> state) {
    return state.setAndContinue(IDLE_ANIM);
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return this.cache;
  }

  @Override
  public double getTick(Object blockEntity) {
    return RenderUtil.getCurrentTick();
  }
  // #endregion Gecko
}
