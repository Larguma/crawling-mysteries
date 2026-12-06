package dev.larguma.crawlingmysteries.block.entity.custom;

import dev.larguma.crawlingmysteries.screen.custom.WatcherStorageMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared base block for nodes in the Oculus line-of-sight storage network.
 */
public abstract class AbstractWatcherNodeBlockEntity extends BlockEntity implements MenuProvider {

  protected AbstractWatcherNodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
    super(type, pos, blockState);
  }

  public abstract int getVisionRange();

  @Override
  public Component getDisplayName() {
    return Component.translatable(getBlockState().getBlock().getDescriptionId());
  }

  @Override
  public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
    return new WatcherStorageMenu(containerId, playerInventory, this.worldPosition);
  }
}
