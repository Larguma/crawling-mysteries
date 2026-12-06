package dev.larguma.crawlingmysteries.block.custom;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import dev.larguma.crawlingmysteries.block.entity.custom.WatcherLecternBlockEntity;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WatcherLecternBlock extends AbstractWatcherNodeBlock {
  public static final MapCodec<WatcherLecternBlock> CODEC = simpleCodec(WatcherLecternBlock::new);
  public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

  private static final VoxelShape SHAPE = Shapes.or(
      Block.box(1, 0, 1, 15, 2, 15),
      Block.box(3, 2, 3, 13, 4, 13),
      Block.box(5, 4, 5, 11, 10, 11),
      Block.box(1, 10, 1, 15, 14, 15));

  public WatcherLecternBlock() {
    this(BlockBehaviour.Properties.of()
        .noOcclusion()
        .strength(3.0F, 6.0F)
        .requiresCorrectToolForDrops()
        .lightLevel(state -> 8));
  }

  protected WatcherLecternBlock(Properties properties) {
    super(properties);
    this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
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
    return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  @Override
  public RenderShape getRenderShape(BlockState state) {
    return RenderShape.ENTITYBLOCK_ANIMATED;
  }

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return SHAPE;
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
    if (random.nextInt(4) == 0) {
      double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
      double y = pos.getY() + 1.1 + random.nextDouble() * 0.2;
      double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
      level.addParticle(ParticleTypes.ENCHANT, x, y, z, 0.0, 0.15, 0.0);
    }
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new WatcherLecternBlockEntity(pos, state);
  }
}
