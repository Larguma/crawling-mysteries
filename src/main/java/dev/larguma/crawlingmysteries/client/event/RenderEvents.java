package dev.larguma.crawlingmysteries.client.event;

import java.util.List;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.effect.ModMobEffects;
import dev.larguma.crawlingmysteries.item.helper.ItemDataHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = CrawlingMysteries.MOD_ID, value = Dist.CLIENT)
public class RenderEvents {

  @SubscribeEvent
  public static void onRenderFoodBar(RenderGuiLayerEvent.Pre event) {
    if (!event.getName().equals(VanillaGuiLayers.FOOD_LEVEL)) {
      return;
    }

    if (Minecraft.getInstance().player != null
        && Minecraft.getInstance().player.hasEffect(ModMobEffects.IRON_STOMACH)) {
      event.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void onItemTooltip(ItemTooltipEvent event) {
    ItemStack stack = event.getItemStack();
    if (stack.is(Items.SHIELD) && ItemDataHelper.isSentient(stack)) {
      List<Component> tooltip = event.getToolTip();
      tooltip.add(Component.translatable("tooltip.crawlingmysteries.blank"));
      if (Screen.hasShiftDown()) {
        tooltip.add(Component.translatable("item.crawlingmysteries.shield.tooltip.sentient"));
        tooltip.add(Component.translatable("item.crawlingmysteries.shield.tooltip.sentient_effect"));
      } else {
        tooltip.add(Component.translatable("tooltip.crawlingmysteries.press_shift"));
      }
    }
  }
}
