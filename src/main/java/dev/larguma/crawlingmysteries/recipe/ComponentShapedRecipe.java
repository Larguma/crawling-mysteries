package dev.larguma.crawlingmysteries.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.larguma.crawlingmysteries.item.helper.ItemDataHelper;
import dev.larguma.crawlingmysteries.tag.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * A generic shaped crafting recipe that retains data components (sentience,
 * custom names, damage, etc.) from the input base item while applying the
 * recipe
 * result's component patch.
 */
public class ComponentShapedRecipe extends ShapedRecipe {

  final String compGroup;
  final CraftingBookCategory compCategory;
  final ShapedRecipePattern compPattern;
  final ItemStack compResult;
  final boolean compShowNotification;

  public ComponentShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern,
      ItemStack result, boolean showNotification) {
    super(group, category, pattern, result, showNotification);
    this.compGroup = group;
    this.compCategory = category;
    this.compPattern = pattern;
    this.compResult = result;
    this.compShowNotification = showNotification;
  }

  public ComponentShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern,
      ItemStack result) {
    this(group, category, pattern, result, true);
  }

  @Override
  public String getGroup() {
    return this.compGroup;
  }

  @Override
  public CraftingBookCategory category() {
    return this.compCategory;
  }

  @Override
  public ItemStack getResultItem(HolderLookup.Provider registries) {
    return this.compResult;
  }

  public ItemStack getResultItem() {
    return this.compResult;
  }

  public ShapedRecipePattern getPattern() {
    return this.compPattern;
  }

  @Override
  public NonNullList<Ingredient> getIngredients() {
    return this.compPattern.ingredients();
  }

  @Override
  public boolean showNotification() {
    return this.compShowNotification;
  }

  @Override
  public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
    ItemStack baseStack = ItemStack.EMPTY;

    // 1. First priority: find input with the same item type as result
    for (int i = 0; i < input.size(); i++) {
      ItemStack item = input.getItem(i);
      if (!item.isEmpty() && item.is(this.compResult.getItem())) {
        baseStack = item;
        break;
      }
    }

    // 2. Second priority: find an input that is sentient or can be sentient
    if (baseStack.isEmpty()) {
      for (int i = 0; i < input.size(); i++) {
        ItemStack item = input.getItem(i);
        if (!item.isEmpty() && (ItemDataHelper.isSentient(item) || item.is(ModTags.Items.CAN_BE_SENTIENT))) {
          baseStack = item;
          break;
        }
      }
    }

    // 3. Fallback: if no base item found, return a fresh result copy
    if (baseStack.isEmpty()) {
      return this.compResult.copy();
    }

    ItemStack output;
    if (baseStack.is(this.compResult.getItem())) {
      output = baseStack.copy();
      output.setCount(this.compResult.getCount());
      output.applyComponents(this.compResult.getComponentsPatch());
    } else {
      output = new ItemStack(this.compResult.getItem(), this.compResult.getCount());
      output.applyComponents(baseStack.getComponentsPatch());
      output.applyComponents(this.compResult.getComponentsPatch());
    }

    return output;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return ModRecipes.COMPONENT_SHAPED.get();
  }

  public static class Serializer implements RecipeSerializer<ComponentShapedRecipe> {
    public static final MapCodec<ComponentShapedRecipe> RECORD_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
        .group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(ComponentShapedRecipe::getGroup),
            CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC)
                .forGetter(ComponentShapedRecipe::category),
            ShapedRecipePattern.MAP_CODEC.forGetter(ComponentShapedRecipe::getPattern),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ComponentShapedRecipe::getResultItem),
            Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(ComponentShapedRecipe::showNotification))
        .apply(instance, ComponentShapedRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ComponentShapedRecipe> STREAM_CODEC = StreamCodec
        .composite(
            ByteBufCodecs.STRING_UTF8, ComponentShapedRecipe::getGroup,
            CraftingBookCategory.STREAM_CODEC, ComponentShapedRecipe::category,
            ShapedRecipePattern.STREAM_CODEC, ComponentShapedRecipe::getPattern,
            ItemStack.STREAM_CODEC, ComponentShapedRecipe::getResultItem,
            ByteBufCodecs.BOOL, ComponentShapedRecipe::showNotification,
            ComponentShapedRecipe::new);

    @Override
    public MapCodec<ComponentShapedRecipe> codec() {
      return RECORD_CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ComponentShapedRecipe> streamCodec() {
      return STREAM_CODEC;
    }
  }
}
