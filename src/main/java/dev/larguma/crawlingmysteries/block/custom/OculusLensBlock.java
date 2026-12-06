package dev.larguma.crawlingmysteries.block.custom;

import java.util.EnumMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import dev.larguma.crawlingmysteries.block.entity.custom.OculusLensBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class OculusLensBlock extends AbstractWatcherNodeBlock {
  public static final MapCodec<OculusLensBlock> CODEC = simpleCodec(OculusLensBlock::new);
  public static final DirectionProperty FACING = BlockStateProperties.FACING;

  private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

  static {
    SHAPES.put(Direction.UP, Block.box(0, 0, 0, 16, 8, 16));
    SHAPES.put(Direction.DOWN, Block.box(0, 8, 0, 16, 16, 16));
    SHAPES.put(Direction.NORTH, Block.box(0, 0, 8, 16, 16, 16));
    SHAPES.put(Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 8));
    SHAPES.put(Direction.WEST, Block.box(8, 0, 0, 16, 16, 16));
    SHAPES.put(Direction.EAST, Block.box(0, 0, 0, 8, 16, 16));
  }

  public OculusLensBlock() {
    this(BlockBehaviour.Properties.of()
        .noOcclusion()
        .strength(2.5F, 6.0F)
        .requiresCorrectToolForDrops()
        .lightLevel(state -> 6));
  }

  protected OculusLensBlock(Properties properties) {
    super(properties);
    this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return this.defaultBlockState().setValue(FACING, context.getClickedFace());
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.ENTITYBLOCK_ANIMATED;
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return SHAPES.getOrDefault(state.getValue(FACING), SHAPES.get(Direction.UP));
  }

  @Override
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  public BlockState mirror(BlockState state, Mirror mirror) {
    return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
  }

  @Override
  public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    if (random.nextInt(5) == 0) {
      double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
      double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
      double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
      level.addParticle(ParticleTypes.PORTAL, x, y, z, 0.0, 0.02, 0.0);
    }
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new OculusLensBlockEntity(pos, state);
  }
}
