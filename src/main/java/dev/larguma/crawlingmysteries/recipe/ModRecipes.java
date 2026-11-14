package dev.larguma.crawlingmysteries.recipe;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
  public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister
      .create(Registries.RECIPE_SERIALIZER, CrawlingMysteries.MOD_ID);

  public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE,
      CrawlingMysteries.MOD_ID);

  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SmithingAwakeningRecipe>> SMITHING_AWAKENING = SERIALIZERS
      .register("smithing_awakening", SmithingAwakeningRecipe.Serializer::new);

  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ComponentShapedRecipe>> COMPONENT_SHAPED = SERIALIZERS
      .register("component_shaped", ComponentShapedRecipe.Serializer::new);

  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GrindstoneGrindRecipe>> GRINDSTONE_GRIND = SERIALIZERS
      .register("grindstone_grind", GrindstoneGrindRecipe.Serializer::new);

  public static final DeferredHolder<RecipeType<?>, RecipeType<GrindstoneGrindRecipe>> GRINDSTONE_GRIND_TYPE = RECIPE_TYPES
      .register("grindstone_grind", () -> new RecipeType<GrindstoneGrindRecipe>() { // NOSONAR
        @Override
        public String toString() {
          return CrawlingMysteries.MOD_ID + ":grindstone_grind";
        }
      });

  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CookingAltarTier1Recipe>> COOKING_ALTAR_TIER_1 = SERIALIZERS
      .register("cooking_altar_tier_1", CookingAltarTier1Recipe.Serializer::new);

  public static final DeferredHolder<RecipeType<?>, RecipeType<CookingAltarTier1Recipe>> COOKING_ALTAR_TIER_1_TYPE = RECIPE_TYPES
      .register("cooking_altar_tier_1", () -> new RecipeType<CookingAltarTier1Recipe>() { // NOSONAR
        @Override
        public String toString() {
          return CrawlingMysteries.MOD_ID + ":cooking_altar_tier_1";
        }
      });

  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CookingAltarTier2Recipe>> COOKING_ALTAR_TIER_2 = SERIALIZERS
      .register("cooking_altar_tier_2", CookingAltarTier2Recipe.Serializer::new);

  public static final DeferredHolder<RecipeType<?>, RecipeType<CookingAltarTier2Recipe>> COOKING_ALTAR_TIER_2_TYPE = RECIPE_TYPES
      .register("cooking_altar_tier_2", () -> new RecipeType<CookingAltarTier2Recipe>() { // NOSONAR
        @Override
        public String toString() {
          return CrawlingMysteries.MOD_ID + ":cooking_altar_tier_2";
        }
      });

  public static void register(IEventBus eventBus) {
    SERIALIZERS.register(eventBus);
    RECIPE_TYPES.register(eventBus);
  }
}
