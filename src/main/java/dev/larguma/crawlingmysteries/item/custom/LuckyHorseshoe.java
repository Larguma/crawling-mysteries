package dev.larguma.crawlingmysteries.item.custom;

import java.util.List;

import dev.larguma.crawlingmysteries.data.ModDataComponents;
import dev.larguma.crawlingmysteries.data.custom.HorseshoeDataComponent;
import dev.larguma.crawlingmysteries.item.ModItems;
import dev.larguma.crawlingmysteries.item.helper.ItemDataHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class LuckyHorseshoe extends Item implements ICurioItem {

  public LuckyHorseshoe() {
    super(new Item.Properties().stacksTo(1).component(ModDataComponents.HORSESHOE_TIER, new HorseshoeDataComponent(1)));
  }

  @Override
  public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
    if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer && ItemDataHelper.isSentient(stack)) {
      ItemDataHelper.introduce(stack, serverPlayer);
    }
    super.inventoryTick(stack, level, entity, slotId, isSelected);
  }

  @Override
  public void curioTick(SlotContext slotContext, ItemStack stack) {
    LivingEntity entity = slotContext.entity();
    if (!entity.level().isClientSide) {
      if (entity instanceof ServerPlayer serverPlayer && ItemDataHelper.isSentient(stack)) {
        ItemDataHelper.introduce(stack, serverPlayer);
      }
      if (ItemDataHelper.isSentient(stack) && entity.tickCount % 20 == 0) {
        HorseshoeDataComponent component = stack.get(ModDataComponents.HORSESHOE_TIER.get());
        int amp = component != null ? Math.max(0, component.tier() - 1) : 0;
        entity.addEffect(new MobEffectInstance(MobEffects.LUCK, 40, amp, true, false, true));
      }
    }
    ICurioItem.super.curioTick(slotContext, stack);
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents,
      TooltipFlag tooltipFlag) {
    tooltipComponents.add(Component.translatable("item.crawlingmysteries.lucky_horseshoe.tooltip.line1"));
    tooltipComponents.add(Component.translatable("item.crawlingmysteries.lucky_horseshoe.tooltip.line2"));

    tooltipComponents.add(Component.translatable("tooltip.crawlingmysteries.blank"));
    if (Screen.hasShiftDown()) {
      HorseshoeDataComponent component = stack.get(ModDataComponents.HORSESHOE_TIER.get());
      if (component != null) {
        tooltipComponents.add(Component.translatable("item.crawlingmysteries.lucky_horseshoe.tooltip.luck",
            String.format("%.0f", component.getFallReduction() * 100)).withStyle(ChatFormatting.GOLD));
      }
      if (ItemDataHelper.isSentient(stack)) {
        tooltipComponents.add(Component.translatable("tooltip.crawlingmysteries.blank"));
        tooltipComponents.add(Component.translatable("item.crawlingmysteries.lucky_horseshoe.tooltip.sentient")
            .withStyle(ChatFormatting.GREEN));
        tooltipComponents.add(Component.translatable("item.crawlingmysteries.lucky_horseshoe.tooltip.sentient_effect")
            .withStyle(ChatFormatting.AQUA));
      }
    } else {
      tooltipComponents.add(Component.translatable("tooltip.crawlingmysteries.press_shift"));
    }

    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
  }

  public static ItemStack createWithTier(int tier) {
    ItemStack stack = new ItemStack(ModItems.LUCKY_HORSESHOE.get());
    stack.set(ModDataComponents.HORSESHOE_TIER.get(), new HorseshoeDataComponent(tier));
    return stack;
  }
}