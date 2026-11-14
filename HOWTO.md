# How to

## Add new sentient items

1. Add the item to `ModTags.Items.CAN_BE_SENTIENT` in [ModItemTagProvider.java](src/main/java/dev/larguma/crawlingmysteries/datagen/tag/ModItemTagProvider.java)
2. Add intro dialogue to `en_us.json` in `message.crawlingmysteries.<item_name>.introduction`
3. Add to the codex `"type": "item_showcase", "extra": "crawlingmysteries:beer_mug[crawlingmysteries:googly_eyes=true]",`
4. Introduce with

    ```java
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
      if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer && ItemDataHelper.isSentient(stack)) {
        ItemDataHelper.introduce(stack, serverPlayer);
      }
      super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
      if (!slotContext.entity().level().isClientSide && slotContext.entity() instanceof ServerPlayer serverPlayer
          && ItemDataHelper.isSentient(stack)) {
        ItemDataHelper.introduce(stack, serverPlayer);
      }
      ICurioItem.super.curioTick(slotContext, stack);
    }
    ```

5.
   - If 3D (GeckoLib): Attach `GooglyEyesLayer` to the item renderer with the name of the main bone. `addRenderLayer(new GooglyEyesLayer<>(this, 0.13D, 0.35D, 0D, 270F, "mug"));`
   - If 2D: Register `crawlingmysteries:googly_eyes` in [ItemProperty.java](src/main/java/dev/larguma/crawlingmysteries/client/item/ItemProperty.java) and add model overrides with `layer1` in [ModItemModelProvider.java](src/main/java/dev/larguma/crawlingmysteries/datagen/ModItemModelProvider.java)  .
