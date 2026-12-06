package dev.larguma.crawlingmysteries.screen.custom;

import java.util.ArrayList;
import java.util.List;

import dev.larguma.crawlingmysteries.block.ModBlocks;
import dev.larguma.crawlingmysteries.block.entity.custom.AbstractWatcherNodeBlockEntity;
import dev.larguma.crawlingmysteries.networking.packet.BetterToastPacket;
import dev.larguma.crawlingmysteries.networking.packet.WatcherHighlightPacket;
import dev.larguma.crawlingmysteries.networking.packet.WatcherStorageActionPacket;
import dev.larguma.crawlingmysteries.networking.packet.WatcherStorageSyncPacket;
import dev.larguma.crawlingmysteries.screen.ModMenuTypes;
import dev.larguma.crawlingmysteries.storage.OculusNetworkHelper;
import dev.larguma.crawlingmysteries.storage.OculusNetworkHelper.NetworkScanResult;
import dev.larguma.crawlingmysteries.storage.OculusNetworkHelper.StoredItemEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Container menu for the Oculus Lens / Watcher's Lectern unified storage network.
 * Player inventory slots are standard synced slots; network containers are aggregated
 * server-side and synchronized as virtual entries.
 */
public class WatcherStorageMenu extends AbstractContainerMenu {
  public static final int GUI_WIDTH = 194;
  public static final int GUI_HEIGHT = 206;

  public static final int GRID_COLS = 9;
  public static final int GRID_ROWS = 4;
  public static final int GRID_X = 8;
  public static final int GRID_Y = 38;

  public static final int PLAYER_INV_X = 8;
  public static final int PLAYER_INV_Y = 124;
  public static final int HOTBAR_Y = 182;

  private static final int PLAYER_MAIN_SLOT_COUNT = 27;
  private static final int PLAYER_TOTAL_SLOT_COUNT = 36;

  private final BlockPos nodePos;
  private final Level level;
  private final Player player;

  // Server-side network state
  private List<BlockPos> cachedNodes = new ArrayList<>();
  private List<BlockPos> cachedContainers = new ArrayList<>();
  private boolean needsInitialSync = true;
  private int tickCounter = 0;
  private int lastSyncSignature = 0;

  // Client-side synced state
  private int clientContainerCount = 0;
  private int clientNodeCount = 0;
  private List<StoredItemEntry> clientEntries = List.of();

  public WatcherStorageMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
    this(containerId, playerInventory, extraData.readBlockPos());
  }

  public WatcherStorageMenu(int containerId, Inventory playerInventory, BlockPos nodePos) {
    super(ModMenuTypes.WATCHER_STORAGE_MENU.get(), containerId);
    this.nodePos = nodePos;
    this.level = playerInventory.player.level();
    this.player = playerInventory.player;

    addPlayerInventory(playerInventory);
    addPlayerHotbar(playerInventory);

    if (!this.level.isClientSide) {
      rescanNetwork();
    }
  }

  private void addPlayerInventory(Inventory playerInventory) {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        this.addSlot(new Slot(playerInventory, col + row * 9 + 9,
            PLAYER_INV_X + col * 18, PLAYER_INV_Y + row * 18));
      }
    }
  }

  private void addPlayerHotbar(Inventory playerInventory) {
    for (int col = 0; col < 9; col++) {
      this.addSlot(new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y));
    }
  }

  public BlockPos getNodePos() {
    return this.nodePos;
  }

  public int getClientContainerCount() {
    return this.clientContainerCount;
  }

  public int getClientNodeCount() {
    return this.clientNodeCount;
  }

  public List<StoredItemEntry> getClientEntries() {
    return this.clientEntries;
  }

  public void applyClientSync(int containerCount, int nodeCount, List<StoredItemEntry> entries) {
    this.clientContainerCount = containerCount;
    this.clientNodeCount = nodeCount;
    this.clientEntries = List.copyOf(entries);
  }

  @Override
  public void broadcastChanges() {
    super.broadcastChanges();
    if (this.level.isClientSide || !(this.player instanceof ServerPlayer serverPlayer)) {
      return;
    }

    this.tickCounter++;
    if (this.tickCounter % 40 == 0) {
      rescanNetwork();
    }

    if (this.needsInitialSync || this.tickCounter % 10 == 0) {
      syncToClient(serverPlayer, this.needsInitialSync);
      this.needsInitialSync = false;
    }
  }

  private void rescanNetwork() {
    NetworkScanResult scan = OculusNetworkHelper.collectNetwork(this.level, this.nodePos);
    this.cachedNodes = scan.nodes();
    this.cachedContainers = scan.containers();
  }

  private void syncToClient(ServerPlayer serverPlayer, boolean force) {
    List<StoredItemEntry> aggregated = OculusNetworkHelper.aggregateItems(this.level, this.cachedContainers);
    int signature = computeSignature(this.cachedContainers.size(), this.cachedNodes.size(), aggregated);
    if (!force && signature == this.lastSyncSignature) {
      return;
    }
    this.lastSyncSignature = signature;
    PacketDistributor.sendToPlayer(serverPlayer, new WatcherStorageSyncPacket(
        this.containerId,
        this.cachedContainers.size(),
        this.cachedNodes.size(),
        aggregated));
  }

  private static int computeSignature(int containerCount, int nodeCount, List<StoredItemEntry> entries) {
    int hash = 31 * containerCount + nodeCount;
    for (StoredItemEntry entry : entries) {
      hash = 31 * hash + ItemStack.hashItemAndComponents(entry.template());
      hash = 31 * hash + entry.count();
    }
    return hash;
  }

  /**
   * Processes client grid clicks, quick-stacking, chest locating, and manual rescans.
   */
  public void handleClientAction(ServerPlayer serverPlayer, WatcherStorageActionPacket packet) {
    if (!stillValid(serverPlayer)) {
      return;
    }

    switch (packet.action()) {
      case CLICK_GRID -> handleGridClick(serverPlayer, packet.targetTemplate(), packet.button(), packet.shiftDown());
      case QUICK_STACK -> handleQuickStack(serverPlayer);
      case LOCATE_ITEM -> handleLocateItem(serverPlayer, packet.targetTemplate());
      case RESCAN -> {
        rescanNetwork();
        syncToClient(serverPlayer, true);
      }
    }
  }

  private void handleGridClick(ServerPlayer serverPlayer, ItemStack targetTemplate, int button, boolean shiftDown) {
    ItemStack carried = this.getCarried();
    if (!carried.isEmpty()) {
      if (button == 1) {
        ItemStack single = carried.copyWithCount(1);
        ItemStack remainder = OculusNetworkHelper.insertIntoNetwork(this.level, this.cachedContainers, single);
        if (remainder.isEmpty()) {
          carried.shrink(1);
          this.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
        }
      } else {
        ItemStack remainder = OculusNetworkHelper.insertIntoNetwork(this.level, this.cachedContainers, carried);
        this.setCarried(remainder);
      }
      syncToClient(serverPlayer, true);
      return;
    }

    if (targetTemplate.isEmpty()) {
      return;
    }

    int available = countAvailable(targetTemplate);
    if (available <= 0) {
      syncToClient(serverPlayer, true);
      return;
    }

    int maxStack = targetTemplate.getMaxStackSize();
    int requested;
    if (shiftDown || button == 0) {
      requested = Math.min(maxStack, available);
    } else {
      requested = Math.max(1, Math.min(maxStack, available) / 2);
    }

    ItemStack extracted = OculusNetworkHelper.extractFromNetwork(this.level, this.cachedContainers, targetTemplate,
        requested);
    if (extracted.isEmpty()) {
      syncToClient(serverPlayer, true);
      return;
    }

    if (shiftDown) {
      this.moveItemStackTo(extracted, 0, PLAYER_TOTAL_SLOT_COUNT, true);
      if (!extracted.isEmpty()) {
        OculusNetworkHelper.insertIntoNetwork(this.level, this.cachedContainers, extracted);
      }
    } else {
      this.setCarried(extracted);
    }
    syncToClient(serverPlayer, true);
  }

  private void handleQuickStack(ServerPlayer serverPlayer) {
    List<StoredItemEntry> current = OculusNetworkHelper.aggregateItems(this.level, this.cachedContainers);
    if (current.isEmpty()) {
      return;
    }

    for (int i = 0; i < PLAYER_MAIN_SLOT_COUNT; i++) {
      Slot slot = this.slots.get(i);
      ItemStack stack = slot.getItem();
      if (!stack.isEmpty()) {
        boolean matchesNetwork = current.stream()
            .anyMatch(entry -> OculusNetworkHelper.isSameNetworkItem(entry.template(), stack));
        if (matchesNetwork) {
          ItemStack remainder = OculusNetworkHelper.insertIntoNetwork(this.level, this.cachedContainers, stack);
          slot.set(remainder);
        }
      }
    }
    syncToClient(serverPlayer, true);
  }

  private void handleLocateItem(ServerPlayer serverPlayer, ItemStack template) {
    List<BlockPos> matches = OculusNetworkHelper.findContainersWithItem(this.level, this.cachedContainers, template);
    if (matches.isEmpty()) {
      PacketDistributor.sendToPlayer(serverPlayer, new BetterToastPacket(
          Component.translatable("message.crawlingmysteries.oculus_network.locate_none"),
          BetterToastPacket.TYPE_WARNING));
      return;
    }

    PacketDistributor.sendToPlayer(serverPlayer, new WatcherHighlightPacket(matches, 160));
    PacketDistributor.sendToPlayer(serverPlayer, new BetterToastPacket(
        Component.translatable("message.crawlingmysteries.oculus_network.locate_found", matches.size()),
        BetterToastPacket.TYPE_INFO,
        template.getItem()));
  }

  private int countAvailable(ItemStack template) {
    int total = 0;
    for (StoredItemEntry entry : OculusNetworkHelper.aggregateItems(this.level, this.cachedContainers)) {
      if (OculusNetworkHelper.isSameNetworkItem(entry.template(), template)) {
        total += entry.count();
      }
    }
    return total;
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    if (this.level.isClientSide) {
      return ItemStack.EMPTY;
    }

    if (index < 0 || index >= this.slots.size()) {
      return ItemStack.EMPTY;
    }

    Slot slot = this.slots.get(index);
    if (!slot.hasItem()) {
      return ItemStack.EMPTY;
    }

    ItemStack stack = slot.getItem();
    ItemStack remainder = OculusNetworkHelper.insertIntoNetwork(this.level, this.cachedContainers, stack);
    if (remainder.getCount() != stack.getCount()) {
      slot.set(remainder);
      slot.setChanged();
      if (player instanceof ServerPlayer serverPlayer) {
        syncToClient(serverPlayer, true);
      }
    }
    return ItemStack.EMPTY;
  }

  @Override
  public boolean stillValid(Player player) {
    if (!(this.level.getBlockEntity(this.nodePos) instanceof AbstractWatcherNodeBlockEntity)) {
      return false;
    }
    ContainerLevelAccess access = ContainerLevelAccess.create(this.level, this.nodePos);
    return stillValid(access, player, ModBlocks.OCULUS_LENS.get())
        || stillValid(access, player, ModBlocks.WATCHER_LECTERN.get());
  }
}
