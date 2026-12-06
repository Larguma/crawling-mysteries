package dev.larguma.crawlingmysteries.storage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import dev.larguma.crawlingmysteries.Config;
import dev.larguma.crawlingmysteries.block.entity.custom.AbstractWatcherNodeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Resolves line-of-sight connections between Oculus Lenses, Watcher Lecterns,
 * and visible item containers, and performs aggregated insert/extract
 * operations.
 */
public final class OculusNetworkHelper {

  private OculusNetworkHelper() {
  }

  public record NetworkScanResult(List<BlockPos> nodes, List<BlockPos> containers) {
  }

  public record StoredItemEntry(ItemStack template, int count) {
  }

  /**
   * Collects all chained watcher nodes and visible item containers reachable via
   * line-of-sight from {@code origin}.
   */
  public static NetworkScanResult collectNetwork(Level level, BlockPos origin) {
    List<BlockPos> orderedNodes = new ArrayList<>();
    List<BlockPos> orderedContainers = new ArrayList<>();
    Set<BlockPos> visitedNodes = new HashSet<>();
    Set<BlockPos> visitedContainers = new HashSet<>();
    Queue<BlockPos> queue = new ArrayDeque<>();

    if (!level.isLoaded(origin) || !(level.getBlockEntity(origin) instanceof AbstractWatcherNodeBlockEntity)) {
      return new NetworkScanResult(orderedNodes, orderedContainers);
    }

    int maxNodes = Config.SERVER.maxChainedLenses.get();
    visitedNodes.add(origin);
    orderedNodes.add(origin);
    queue.add(origin);

    while (!queue.isEmpty()) {
      BlockPos nodePos = queue.poll();
      if (level.getBlockEntity(nodePos) instanceof AbstractWatcherNodeBlockEntity nodeBe) {
        int range = nodeBe.getVisionRange();
        int rangeSq = range * range;

        for (BlockPos targetMutable : BlockPos.betweenClosed(
            nodePos.offset(-range, -range, -range),
            nodePos.offset(range, range, range))) {
          if (!targetMutable.equals(nodePos) && targetMutable.distSqr(nodePos) <= rangeSq
              && level.isLoaded(targetMutable)) {
            BlockEntity targetBe = level.getBlockEntity(targetMutable);
            if (targetBe != null) {
              BlockPos targetPos = targetMutable.immutable();
              if (targetBe instanceof AbstractWatcherNodeBlockEntity) {
                if (!visitedNodes.contains(targetPos) && visitedNodes.size() < maxNodes
                    && canSee(level, nodePos, targetPos)) {
                  visitedNodes.add(targetPos);
                  orderedNodes.add(targetPos);
                  queue.add(targetPos);
                }
              } else if (!visitedContainers.contains(targetPos)) {
                IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, targetPos, null);
                if (handler != null && canSee(level, nodePos, targetPos)) {
                  orderedContainers.add(targetPos);
                  markContainerVisited(level, targetPos, visitedContainers);
                }
              }
            }
          }
        }
      }
    }

    return new NetworkScanResult(orderedNodes, orderedContainers);
  }

  /**
   * Marks a container position (and its connected double-chest partner, if any)
   * as visited so double chests are never indexed twice.
   */
  private static void markContainerVisited(Level level, BlockPos pos, Set<BlockPos> visited) {
    visited.add(pos);
    BlockState state = level.getBlockState(pos);
    if (state.getBlock() instanceof ChestBlock && state.hasProperty(ChestBlock.TYPE)) {
      ChestType chestType = state.getValue(ChestBlock.TYPE);
      if (chestType != ChestType.SINGLE) {
        BlockPos partnerPos = pos.relative(ChestBlock.getConnectedDirection(state));
        visited.add(partnerPos);
      }
    }
  }

  /**
   * Returns true if an unobstructed visual ray can travel from {@code fromPos} to
   * {@code toPos}.
   * Blocks with empty visual shapes (such as glass, panes, torches, and watcher
   * nodes) do not block sight.
   */
  public static boolean canSee(Level level, BlockPos fromPos, BlockPos toPos) {
    Vec3 start = Vec3.atCenterOf(fromPos);
    Vec3 centerEnd = Vec3.atCenterOf(toPos);
    if (rayHitsTarget(level, start, centerEnd, toPos)) {
      return true;
    }

    Vec3 dirToOrigin = start.subtract(centerEnd).normalize();
    Vec3 faceEnd = centerEnd.add(dirToOrigin.scale(0.4));
    return rayHitsTarget(level, start, faceEnd, toPos);
  }

  private static boolean rayHitsTarget(Level level, Vec3 start, Vec3 end, BlockPos targetPos) {
    BlockHitResult hit = level.clip(new ClipContext(
        start,
        end,
        ClipContext.Block.VISUAL,
        ClipContext.Fluid.NONE,
        CollisionContext.empty()));
    return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(targetPos);
  }

  public static List<IItemHandler> resolveHandlers(Level level, List<BlockPos> containerPositions) {
    List<IItemHandler> handlers = new ArrayList<>();
    for (BlockPos pos : containerPositions) {
      if (!level.isLoaded(pos)) {
        continue;
      }
      IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
      if (handler != null) {
        handlers.add(handler);
      }
    }
    return handlers;
  }

  /**
   * Aggregates all item stacks across the given containers, merging identical
   * item + component stacks.
   */
  public static List<StoredItemEntry> aggregateItems(Level level, List<BlockPos> containerPositions) {
    Map<ItemKey, Integer> counts = new LinkedHashMap<>();
    for (IItemHandler handler : resolveHandlers(level, containerPositions)) {
      for (int slot = 0; slot < handler.getSlots(); slot++) {
        ItemStack stack = handler.getStackInSlot(slot);
        if (stack.isEmpty()) {
          continue;
        }
        ItemKey key = new ItemKey(stack.copyWithCount(1));
        counts.merge(key, stack.getCount(), Integer::sum);
      }
    }

    List<StoredItemEntry> entries = new ArrayList<>(counts.size());
    for (Map.Entry<ItemKey, Integer> entry : counts.entrySet()) {
      entries.add(new StoredItemEntry(entry.getKey().stack(), entry.getValue()));
    }
    return entries;
  }

  /**
   * Inserts {@code stack} into the network, preferring containers that already
   * hold a matching item.
   * Returns any leftover items that could not fit.
   */
  public static ItemStack insertIntoNetwork(Level level, List<BlockPos> containerPositions, ItemStack stack) {
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }

    ItemStack remaining = stack.copy();
    List<IItemHandler> handlers = resolveHandlers(level, containerPositions);
    List<IItemHandler> fallbackHandlers = new ArrayList<>();

    for (IItemHandler handler : handlers) {
      if (containsMatchingItem(handler, remaining)) {
        remaining = ItemHandlerHelper.insertItemStacked(handler, remaining, false);
        if (remaining.isEmpty()) {
          return ItemStack.EMPTY;
        }
      } else {
        fallbackHandlers.add(handler);
      }
    }

    for (IItemHandler handler : fallbackHandlers) {
      remaining = ItemHandlerHelper.insertItemStacked(handler, remaining, false);
      if (remaining.isEmpty()) {
        return ItemStack.EMPTY;
      }
    }

    return remaining;
  }

  /**
   * Extracts up to {@code maxAmount} items matching {@code template} from the
   * network.
   */
  public static ItemStack extractFromNetwork(Level level, List<BlockPos> containerPositions, ItemStack template,
      int maxAmount) {
    if (template.isEmpty() || maxAmount <= 0) {
      return ItemStack.EMPTY;
    }

    int targetLimit = Math.min(maxAmount, template.getMaxStackSize());
    ItemStack extractedTotal = ItemStack.EMPTY;

    for (IItemHandler handler : resolveHandlers(level, containerPositions)) {
      for (int slot = 0; slot < handler.getSlots(); slot++) {
        ItemStack inSlot = handler.getStackInSlot(slot);
        if (inSlot.isEmpty() || !isSameNetworkItem(inSlot, template)) {
          continue;
        }

        int needed = targetLimit - extractedTotal.getCount();
        if (needed <= 0) {
          return extractedTotal;
        }

        ItemStack pulled = handler.extractItem(slot, needed, false);
        if (!pulled.isEmpty()) {
          if (extractedTotal.isEmpty()) {
            extractedTotal = pulled.copy();
          } else {
            extractedTotal.grow(pulled.getCount());
          }
          if (extractedTotal.getCount() >= targetLimit) {
            return extractedTotal;
          }
        }
      }
    }

    return extractedTotal;
  }

  /**
   * Finds all container positions in the network that currently hold at least one
   * item matching {@code template}.
   */
  public static List<BlockPos> findContainersWithItem(Level level, List<BlockPos> containerPositions,
      ItemStack template) {
    List<BlockPos> matches = new ArrayList<>();
    if (template.isEmpty()) {
      return matches;
    }

    for (BlockPos pos : containerPositions) {
      if (!level.isLoaded(pos)) {
        continue;
      }
      IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
      if (handler != null && containsMatchingItem(handler, template)) {
        matches.add(pos);
      }
    }
    return matches;
  }

  private static boolean containsMatchingItem(IItemHandler handler, ItemStack template) {
    for (int slot = 0; slot < handler.getSlots(); slot++) {
      ItemStack inSlot = handler.getStackInSlot(slot);
      if (!inSlot.isEmpty() && isSameNetworkItem(inSlot, template)) {
        return true;
      }
    }
    return false;
  }

  public static boolean isSameNetworkItem(ItemStack a, ItemStack b) {
    if (ItemStack.isSameItemSameComponents(a, b)) {
      return true;
    }
    if (!ItemStack.isSameItem(a, b)) {
      return false;
    }
    return ItemStack.isSameItemSameComponents(a.copyWithCount(1), b.copyWithCount(1));
  }

  private record ItemKey(ItemStack stack) {
    @Override
    public boolean equals(Object obj) {
      if (this == obj) {
        return true;
      }
      if (!(obj instanceof ItemKey(ItemStack otherStack))) {
        return false;
      }
      return ItemStack.isSameItemSameComponents(this.stack, otherStack);
    }

    @Override
    public int hashCode() {
      return ItemStack.hashItemAndComponents(this.stack);
    }
  }
}
