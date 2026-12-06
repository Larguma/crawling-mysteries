package dev.larguma.crawlingmysteries.client.screen;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.lwjgl.glfw.GLFW;

import dev.larguma.crawlingmysteries.ConfigClient;
import dev.larguma.crawlingmysteries.ConfigClient.WatcherSortMode;
import dev.larguma.crawlingmysteries.client.screen.render.EyeRenderer;
import dev.larguma.crawlingmysteries.client.screen.render.PanelBorderRenderer;
import dev.larguma.crawlingmysteries.networking.packet.WatcherStorageActionPacket;
import dev.larguma.crawlingmysteries.networking.packet.WatcherStorageActionPacket.Action;
import dev.larguma.crawlingmysteries.screen.custom.WatcherStorageMenu;
import dev.larguma.crawlingmysteries.storage.OculusNetworkHelper.StoredItemEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class WatcherStorageScreen extends AbstractContainerScreen<WatcherStorageMenu> {
  private static final int PRIMARY_COLOR = 0xFF9B5DE5;
  private static final int ACCENT_COLOR = 0xFF00BBF9;
  private static final int BG_COLOR = 0xEE10101D;
  private static final int SLOT_BG = 0xAA1B1B30;
  private static final int SLOT_BORDER = 0x883A2F5A;

  private static final int SCROLLBAR_X = 174;
  private static final int SCROLLBAR_Y = WatcherStorageMenu.GRID_Y;
  private static final int SCROLLBAR_W = 12;
  private static final int SCROLLBAR_H = WatcherStorageMenu.GRID_ROWS * 18;

  private EditBox searchBox;
  private WatcherSortMode sortMode = ConfigClient.CLIENT.watcherSortMode.get();
  private int scrollRow = 0;
  private boolean draggingScrollbar = false;
  private float animationTick = 0;
  private final List<ItemStack> frozenOrder = new ArrayList<>();

  public WatcherStorageScreen(WatcherStorageMenu menu, Inventory playerInventory, Component title) {
    super(menu, playerInventory, title);
    this.imageWidth = WatcherStorageMenu.GUI_WIDTH;
    this.imageHeight = WatcherStorageMenu.GUI_HEIGHT;
    this.inventoryLabelX = WatcherStorageMenu.PLAYER_INV_X;
    this.inventoryLabelY = 113;
  }

  @Override
  protected void init() {
    super.init();

    this.searchBox = new EditBox(this.font,
        this.leftPos + 39, this.topPos + 23, 85, 10,
        Component.translatable("screen.crawlingmysteries.watcher_storage.search"));
    this.searchBox.setMaxLength(50);
    this.searchBox.setBordered(false);
    this.searchBox.setTextColor(0xFFEAE0FF);
    this.searchBox.setHint(Component.translatable("screen.crawlingmysteries.watcher_storage.search_hint")
        .withStyle(ChatFormatting.DARK_GRAY));
    this.searchBox.setResponder(text -> {
      this.scrollRow = 0;
      this.frozenOrder.clear();
    });
    this.addRenderableWidget(this.searchBox);

    WatcherButton sortButton = new WatcherButton(
        this.leftPos + 138, this.topPos + 19, 15, 15,
        Component.literal(this.sortMode.symbol()),
        btn -> {
          this.sortMode = this.sortMode.next();
          ConfigClient.CLIENT.watcherSortMode.set(this.sortMode);
          ConfigClient.CLIENT.watcherSortMode.save();
          btn.setMessage(Component.literal(this.sortMode.symbol()));
          btn.setTooltip(Tooltip.create(Component.translatable(
              "screen.crawlingmysteries.watcher_storage.sort." + this.sortMode.name().toLowerCase(Locale.ROOT))));
          this.scrollRow = 0;
          this.frozenOrder.clear();
          btn.setFocused(false);
        },
        Tooltip.create(Component.translatable(
            "screen.crawlingmysteries.watcher_storage.sort." + this.sortMode.name().toLowerCase(Locale.ROOT))));
    this.addRenderableWidget(sortButton);

    WatcherButton quickStackButton = new WatcherButton(
        this.leftPos + 155, this.topPos + 19, 15, 15,
        Component.literal("↑"),
        btn -> {
          PacketDistributor.sendToServer(
              new WatcherStorageActionPacket(this.menu.containerId, Action.QUICK_STACK, ItemStack.EMPTY, 0, false));
          btn.setFocused(false);
        },
        Tooltip.create(Component.translatable("screen.crawlingmysteries.watcher_storage.quick_stack")));
    this.addRenderableWidget(quickStackButton);

  }

  private List<StoredItemEntry> getFilteredAndSortedEntries() {
    String query = this.searchBox != null ? this.searchBox.getValue().trim().toLowerCase(Locale.ROOT) : "";
    List<StoredItemEntry> source = this.menu.getClientEntries();
    List<StoredItemEntry> filtered = new ArrayList<>(source.size());

    for (StoredItemEntry entry : source) {
      if (query.isEmpty() || matchesQuery(entry.template(), query)) {
        filtered.add(entry);
      }
    }

    if (Screen.hasShiftDown() && !this.frozenOrder.isEmpty()) {
      List<StoredItemEntry> remaining = new ArrayList<>(filtered);
      List<StoredItemEntry> stabilized = new ArrayList<>(this.frozenOrder.size() + 4);

      for (ItemStack pinnedTemplate : this.frozenOrder) {
        StoredItemEntry match = null;
        for (int i = 0; i < remaining.size(); i++) {
          if (ItemStack.isSameItemSameComponents(remaining.get(i).template(), pinnedTemplate)) {
            match = remaining.remove(i);
            break;
          }
        }
        stabilized.add(match != null ? match : new StoredItemEntry(ItemStack.EMPTY, 0));
      }

      for (StoredItemEntry extra : remaining) {
        stabilized.add(extra);
        this.frozenOrder.add(extra.template());
      }
      return stabilized;
    }

    Comparator<StoredItemEntry> comparator = switch (this.sortMode) {
      case COUNT -> Comparator.comparingInt(StoredItemEntry::count).reversed()
          .thenComparing(e -> e.template().getHoverName().getString());
      case NAME -> Comparator.comparing((StoredItemEntry e) -> e.template().getHoverName().getString())
          .thenComparing(Comparator.comparingInt(StoredItemEntry::count).reversed());
      case MOD -> Comparator.comparing(
          (StoredItemEntry e) -> BuiltInRegistries.ITEM.getKey(e.template().getItem()).getNamespace())
          .thenComparing(e -> e.template().getHoverName().getString());
    };
    filtered.sort(comparator);

    this.frozenOrder.clear();
    for (StoredItemEntry entry : filtered) {
      this.frozenOrder.add(entry.template());
    }
    return filtered;
  }

  private static boolean matchesQuery(ItemStack stack, String query) {
    if (query.startsWith("@")) {
      String modQuery = query.substring(1);
      String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().toLowerCase(Locale.ROOT);
      return namespace.contains(modQuery);
    }
    return stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query);
  }

  private int getMaxScrollRow(int entryCount) {
    int totalRows = (int) Math.ceil((double) entryCount / WatcherStorageMenu.GRID_COLS);
    return Math.max(0, totalRows - WatcherStorageMenu.GRID_ROWS);
  }

  @Override
  public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    this.animationTick += partialTick;
    super.render(guiGraphics, mouseX, mouseY, partialTick);

    List<StoredItemEntry> entries = getFilteredAndSortedEntries();
    this.scrollRow = Mth.clamp(this.scrollRow, 0, getMaxScrollRow(entries.size()));

    renderNetworkGrid(guiGraphics, entries, mouseX, mouseY);
    renderScrollbar(guiGraphics, entries.size());

    StoredItemEntry hovered = getHoveredEntry(entries, mouseX, mouseY);
    if (hovered != null && this.menu.getCarried().isEmpty()) {
      List<Component> tooltip = new ArrayList<>(getTooltipFromContainerItem(hovered.template()));
      tooltip.add(Component.translatable("screen.crawlingmysteries.watcher_storage.stored_count", hovered.count())
          .withStyle(ChatFormatting.LIGHT_PURPLE));
      tooltip.add(Component.translatable("screen.crawlingmysteries.watcher_storage.locate_hint")
          .withStyle(ChatFormatting.DARK_GRAY));
      guiGraphics.renderTooltip(this.font, tooltip, hovered.template().getTooltipImage(), hovered.template(),
          mouseX, mouseY);
    } else {
      this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
  }

  @Override
  protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
    int x = this.leftPos;
    int y = this.topPos;

    guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, BG_COLOR);
    PanelBorderRenderer.renderPanelBorder(guiGraphics, x, y, this.imageWidth, this.imageHeight, PRIMARY_COLOR, 12);

    EyeRenderer.renderEye(guiGraphics, mouseX, mouseY, this.animationTick, PRIMARY_COLOR, x, y, 18);

    int searchX = x + 34;
    int searchY = y + 19;
    int searchW = 99;
    int searchH = 15;
    int searchBorder = (this.searchBox != null && this.searchBox.isFocused()) ? PRIMARY_COLOR : SLOT_BORDER;
    guiGraphics.fill(searchX, searchY, searchX + searchW, searchY + searchH, searchBorder);
    guiGraphics.fill(searchX + 1, searchY + 1, searchX + searchW - 1, searchY + searchH - 1, 0xCC131324);

    for (int row = 0; row < WatcherStorageMenu.GRID_ROWS; row++) {
      for (int col = 0; col < WatcherStorageMenu.GRID_COLS; col++) {
        drawSlotBox(guiGraphics, x + WatcherStorageMenu.GRID_X + col * 18,
            y + WatcherStorageMenu.GRID_Y + row * 18);
      }
    }

    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        drawSlotBox(guiGraphics, x + WatcherStorageMenu.PLAYER_INV_X + col * 18,
            y + WatcherStorageMenu.PLAYER_INV_Y + row * 18);
      }
    }
    for (int col = 0; col < 9; col++) {
      drawSlotBox(guiGraphics, x + WatcherStorageMenu.PLAYER_INV_X + col * 18,
          y + WatcherStorageMenu.HOTBAR_Y);
    }
  }

  private static void drawSlotBox(GuiGraphics guiGraphics, int slotX, int slotY) {
    guiGraphics.fill(slotX, slotY, slotX + 18, slotY + 18, SLOT_BORDER);
    guiGraphics.fill(slotX + 1, slotY + 1, slotX + 17, slotY + 17, SLOT_BG);
  }

  @Override
  protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    guiGraphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title) / 2, 5, 0xFFEAE0FF,
        false);

    guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFB8B0D0,
        false);

    Component status = Component.translatable("screen.crawlingmysteries.watcher_storage.status",
        this.menu.getClientContainerCount(), this.menu.getClientNodeCount());
    int statusWidth = this.font.width(status);
    guiGraphics.drawString(this.font, status, this.imageWidth - statusWidth - 8, this.inventoryLabelY, ACCENT_COLOR,
        false);
  }

  private void renderNetworkGrid(GuiGraphics guiGraphics, List<StoredItemEntry> entries, int mouseX, int mouseY) {
    int startIdx = this.scrollRow * WatcherStorageMenu.GRID_COLS;
    for (int row = 0; row < WatcherStorageMenu.GRID_ROWS; row++) {
      for (int col = 0; col < WatcherStorageMenu.GRID_COLS; col++) {
        int cellX = this.leftPos + WatcherStorageMenu.GRID_X + col * 18;
        int cellY = this.topPos + WatcherStorageMenu.GRID_Y + row * 18;
        int idx = startIdx + row * WatcherStorageMenu.GRID_COLS + col;

        if (idx < entries.size()) {
          StoredItemEntry entry = entries.get(idx);
          if (!entry.template().isEmpty()) {
            guiGraphics.renderItem(entry.template(), cellX + 1, cellY + 1);
            renderCompactCount(guiGraphics, entry.count(), cellX, cellY);
          }
        }

        if (isMouseInCell(mouseX, mouseY, cellX, cellY)) {
          guiGraphics.fill(cellX + 1, cellY + 1, cellX + 17, cellY + 17, 0x559B5DE5);
        }
      }
    }
  }

  private void renderCompactCount(GuiGraphics guiGraphics, int count, int cellX, int cellY) {
    if (count <= 1) {
      return;
    }
    String label = formatCompactCount(count);
    var pose = guiGraphics.pose();
    pose.pushPose();
    pose.translate(0.0F, 0.0F, 200.0F);
    pose.scale(0.65F, 0.65F, 1.0F);
    int textWidth = this.font.width(label);
    float drawX = (cellX + 16) / 0.65F - textWidth;
    float drawY = (cellY + 11) / 0.65F;
    guiGraphics.drawString(this.font, label, (int) drawX, (int) drawY, 0xFFFFFF, true);
    pose.popPose();
  }

  // TODO: test with more than max int items in a single stack
  private static String formatCompactCount(int count) {
    if (count >= 1_000_000_000) {
      return String.format(Locale.ROOT, "%.1fB", count / 1_000_000_000.0);
    }
    if (count >= 10_000_000) {
      return (count / 1_000_000) + "M";
    }
    if (count >= 1_000_000) {
      return String.format(Locale.ROOT, "%.1fM", count / 1_000_000.0);
    }
    if (count >= 10_000) {
      return (count / 1000) + "k";
    }
    if (count >= 1_000) {
      return String.format(Locale.ROOT, "%.1fk", count / 1000.0);
    }
    return String.valueOf(count);
  }

  private void renderScrollbar(GuiGraphics guiGraphics, int entryCount) {
    int barX = this.leftPos + SCROLLBAR_X;
    int barY = this.topPos + SCROLLBAR_Y;
    guiGraphics.fill(barX, barY, barX + SCROLLBAR_W, barY + SCROLLBAR_H, 0xAA0C0C18);
    guiGraphics.fill(barX + 1, barY + 1, barX + SCROLLBAR_W - 1, barY + SCROLLBAR_H - 1, 0xAA17172C);

    int maxScroll = getMaxScrollRow(entryCount);
    int thumbHeight = maxScroll == 0 ? SCROLLBAR_H - 2
        : Math.max(12, (SCROLLBAR_H - 2) * WatcherStorageMenu.GRID_ROWS / (WatcherStorageMenu.GRID_ROWS + maxScroll));
    int travel = (SCROLLBAR_H - 2) - thumbHeight;
    int thumbY = barY + 1 + (maxScroll == 0 ? 0 : (int) ((float) this.scrollRow / maxScroll * travel));
    int thumbColor = maxScroll == 0 ? 0x66504470 : PRIMARY_COLOR;
    guiGraphics.fill(barX + 2, thumbY, barX + SCROLLBAR_W - 2, thumbY + thumbHeight, thumbColor);
  }

  public record HoveredNetworkCell(ItemStack stack, Rect2i area) {
  }

  /**
   * Returns the hovered virtual network item and its screen bounds for JEI.
   */
  public Optional<HoveredNetworkCell> getHoveredNetworkCell(double mouseX, double mouseY) {
    int[] colRow = getGridColRow(mouseX, mouseY);
    if (colRow.length == 0) {
      return Optional.empty();
    }
    StoredItemEntry entry = getHoveredEntry(getFilteredAndSortedEntries(), mouseX, mouseY);
    if (entry == null) {
      return Optional.empty();
    }
    int cellX = this.leftPos + WatcherStorageMenu.GRID_X + colRow[0] * 18;
    int cellY = this.topPos + WatcherStorageMenu.GRID_Y + colRow[1] * 18;
    return Optional.of(new HoveredNetworkCell(entry.template(), new Rect2i(cellX, cellY, 18, 18)));
  }

  private int[] getGridColRow(double mouseX, double mouseY) {
    int relX = (int) mouseX - (this.leftPos + WatcherStorageMenu.GRID_X);
    int relY = (int) mouseY - (this.topPos + WatcherStorageMenu.GRID_Y);
    if (relX < 0 || relY < 0
        || relX >= WatcherStorageMenu.GRID_COLS * 18
        || relY >= WatcherStorageMenu.GRID_ROWS * 18) {
      return new int[0];
    }
    return new int[] { relX / 18, relY / 18 };
  }

  private StoredItemEntry getHoveredEntry(List<StoredItemEntry> entries, double mouseX, double mouseY) {
    int[] colRow = getGridColRow(mouseX, mouseY);
    if (colRow.length == 0) {
      return null;
    }
    int idx = (this.scrollRow + colRow[1]) * WatcherStorageMenu.GRID_COLS + colRow[0];
    if (idx < 0 || idx >= entries.size()) {
      return null;
    }
    StoredItemEntry entry = entries.get(idx);
    return entry.template().isEmpty() ? null : entry;
  }

  private boolean isMouseInsideGrid(double mouseX, double mouseY) {
    int gx = this.leftPos + WatcherStorageMenu.GRID_X;
    int gy = this.topPos + WatcherStorageMenu.GRID_Y;
    return mouseX >= gx && mouseX < gx + WatcherStorageMenu.GRID_COLS * 18
        && mouseY >= gy && mouseY < gy + WatcherStorageMenu.GRID_ROWS * 18;
  }

  private static boolean isMouseInCell(int mouseX, int mouseY, int cellX, int cellY) {
    return mouseX >= cellX && mouseX < cellX + 18 && mouseY >= cellY && mouseY < cellY + 18;
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    int barX = this.leftPos + SCROLLBAR_X;
    int barY = this.topPos + SCROLLBAR_Y;
    if (button == 0 && mouseX >= barX && mouseX < barX + SCROLLBAR_W && mouseY >= barY
        && mouseY < barY + SCROLLBAR_H) {
      this.draggingScrollbar = true;
      updateScrollFromMouse(mouseY);
      return true;
    }

    if (isMouseInsideGrid(mouseX, mouseY)) {
      List<StoredItemEntry> entries = getFilteredAndSortedEntries();
      StoredItemEntry hovered = getHoveredEntry(entries, mouseX, mouseY);
      if (button == 0 || button == 1) {
        ItemStack template = hovered != null ? hovered.template() : ItemStack.EMPTY;
        if (!template.isEmpty() || !this.menu.getCarried().isEmpty()) {
          PacketDistributor.sendToServer(new WatcherStorageActionPacket(
              this.menu.containerId, Action.CLICK_GRID, template, button, Screen.hasShiftDown()));
          return true;
        }
      }
    }

    boolean handled = super.mouseClicked(mouseX, mouseY, button);
    if (this.getFocused() instanceof WatcherButton) {
      this.setFocused(null);
    }
    return handled;
  }

  @Override
  public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
    if (this.draggingScrollbar) {
      updateScrollFromMouse(mouseY);
      return true;
    }
    return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int button) {
    this.draggingScrollbar = false;
    return super.mouseReleased(mouseX, mouseY, button);
  }

  private void updateScrollFromMouse(double mouseY) {
    int maxScroll = getMaxScrollRow(getFilteredAndSortedEntries().size());
    if (maxScroll <= 0) {
      this.scrollRow = 0;
      return;
    }
    int barY = this.topPos + SCROLLBAR_Y;
    float fraction = (float) ((mouseY - barY) / SCROLLBAR_H);
    this.scrollRow = Mth.clamp(Math.round(fraction * maxScroll), 0, maxScroll);
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
    int maxScroll = getMaxScrollRow(getFilteredAndSortedEntries().size());
    if (maxScroll > 0 && mouseY < this.topPos + WatcherStorageMenu.PLAYER_INV_Y) {
      this.scrollRow = Mth.clamp(this.scrollRow - (int) Math.signum(scrollY), 0, maxScroll);
      return true;
    }
    return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.searchBox != null && this.searchBox.isFocused()) {
      if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
        this.searchBox.setFocused(false);
        return true;
      }
      return this.searchBox.keyPressed(keyCode, scanCode, modifiers);
    }

    if (keyCode == GLFW.GLFW_KEY_L) {
      double mouseX = this.minecraft.mouseHandler.xpos() * this.width / this.minecraft.getWindow().getScreenWidth();
      double mouseY = this.minecraft.mouseHandler.ypos() * this.height / this.minecraft.getWindow().getScreenHeight();
      StoredItemEntry hovered = getHoveredEntry(getFilteredAndSortedEntries(), mouseX, mouseY);
      if (hovered != null) {
        PacketDistributor.sendToServer(
            new WatcherStorageActionPacket(this.menu.containerId, Action.LOCATE_ITEM, hovered.template(), 0, false));
        return true;
      }
    }

    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  private static class WatcherButton extends Button {

    protected WatcherButton(int x, int y, int width, int height, Component message, OnPress onPress,
        Tooltip tooltip) {
      super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
      setTooltip(tooltip);
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      int x = this.getX();
      int y = this.getY();
      int w = this.getWidth();
      int h = this.getHeight();
      boolean highlighted = this.isHovered();

      int borderColor = highlighted ? PRIMARY_COLOR : SLOT_BORDER;
      int fillColor = highlighted ? 0xDD2B2246 : SLOT_BG;
      int textColor = highlighted ? ACCENT_COLOR : 0xFFEAE0FF;

      guiGraphics.fill(x, y, x + w, y + h, borderColor);
      guiGraphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, fillColor);
      PanelBorderRenderer.renderPanelBorder(guiGraphics, x, y, w, h, highlighted ? ACCENT_COLOR : PRIMARY_COLOR, 4);

      Font font = Minecraft.getInstance().font;
      int textWidth = font.width(this.getMessage());
      int textX = x + (w - textWidth + 1) / 2;
      int textY = y + (h - 7) / 2;
      guiGraphics.drawString(font, this.getMessage(), textX, textY, textColor, false);
    }
  }
}
