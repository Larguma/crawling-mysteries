package dev.larguma.crawlingmysteries.datagen.recipe;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.block.ModBlocks;
import dev.larguma.crawlingmysteries.data.ModDataComponents;
import dev.larguma.crawlingmysteries.data.custom.HorseshoeDataComponent;
import dev.larguma.crawlingmysteries.item.ModItems;
import dev.larguma.crawlingmysteries.tag.ModTags;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;

public class ModRecipeProvider extends RecipeProvider {

  public ModRecipeProvider(PackOutput output, CompletableFuture<Provider> registries) {
    super(output, registries);
  }

  @Override
  protected void buildRecipes(RecipeOutput recipeOutput) {
    ShapedRecipeBuilder.shaped(RecipeCategory.FOOD,
        ModBlocks.COOKING_ALTAR_TIER_1.get())
        .define('C', Items.CAMPFIRE)
        .define('D', Items.CAULDRON)
        .define('L', ItemTags.LOGS)
        .define('M', ModBlocks.MYSTERIOUS_STONE.get())
        .pattern("LML")
        .pattern("LDL")
        .pattern("LCL")
        .unlockedBy("has_campfire", has(Items.CAMPFIRE))
        .unlockedBy("has_cauldron", has(Items.CAULDRON))
        .unlockedBy("has_log", has(ItemTags.LOGS))
        .unlockedBy("has_mysterious_stone", has(ModBlocks.MYSTERIOUS_STONE.get()))
        .save(recipeOutput);

    ShapedRecipeBuilder.shaped(RecipeCategory.FOOD,
        ModBlocks.COOKING_ALTAR_TIER_2.get())
        .define('A', ModBlocks.COOKING_ALTAR_TIER_1.get())
        .define('B', Items.BREWING_STAND)
        .define('C', Items.CAULDRON)
        .define('G', Items.GLASS_BOTTLE)
        .define('Q', Items.QUARTZ)
        .define('I', Items.IRON_INGOT)
        .pattern("GBG")
        .pattern("QAQ")
        .pattern("ICI")
        .unlockedBy("has_cooking_altar_tier_1", has(ModBlocks.COOKING_ALTAR_TIER_1.get()))
        .unlockedBy("has_brewing_stand", has(Items.BREWING_STAND))
        .unlockedBy("has_cauldron", has(Items.CAULDRON))
        .unlockedBy("has_quartz", has(Items.QUARTZ))
        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
        .save(recipeOutput);

    ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.ETERNAL_GUARDIAN_MASK.get())
        .define('L', Items.LEATHER)
        .define('H', ModItems.ETERNAL_GUARDIAN_HEAD)
        .pattern("LHL")
        .unlockedBy("has_leather", has(Items.LEATHER))
        .unlockedBy("has_eternal_guardian_head", has(ModItems.ETERNAL_GUARDIAN_HEAD))
        .save(recipeOutput);

    buildHorseshoeUpgradeRecipes(recipeOutput);

    ShapedRecipeBuilder.shaped(RecipeCategory.BREWING, ModBlocks.BEER_KEG.get())
        .define('B', ModItems.BEER_BARREL.get())
        .define('I', Items.IRON_INGOT)
        .pattern(" I ")
        .pattern("IBI")
        .pattern(" I ")
        .unlockedBy("has_beer_barrel", has(ModItems.BEER_BARREL.get()))
        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
        .save(recipeOutput);

    ShapedRecipeBuilder.shaped(RecipeCategory.BREWING, ModItems.BEER_BARREL.get())
        .define('O', Items.OAK_PLANKS)
        .define('H', Items.IRON_BARS)
        .pattern("OOO")
        .pattern("OHO")
        .pattern("OOO")
        .unlockedBy("has_oak_planks", has(Items.OAK_PLANKS))
        .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
        .save(recipeOutput);

    ShapedRecipeBuilder.shaped(RecipeCategory.BREWING, ModBlocks.BEER_MUG.get())
        .define('B', Tags.Items.BARRELS)
        .define('S', Items.STICK)
        .pattern("BS ")
        .unlockedBy("has_barrel", has(Tags.Items.BARRELS))
        .unlockedBy("has_stick", has(Items.STICK))
        .save(recipeOutput);

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.OCULUS_LENS.get(), 2)
        .define('G', Tags.Items.GLASS_BLOCKS)
        .define('S', Items.ECHO_SHARD)
        .define('E', ModItems.AWAKENED_EYE.get())
        .define('D', Items.COBBLED_DEEPSLATE)
        .pattern(" G ")
        .pattern("SES")
        .pattern("DDD")
        .unlockedBy("has_awakened_eye", has(ModItems.AWAKENED_EYE.get()))
        .unlockedBy("has_echo_shard", has(Items.ECHO_SHARD))
        .save(recipeOutput);

    ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.WATCHER_LECTERN.get())
        .define('S', Items.ECHO_SHARD)
        .define('E', ModItems.AWAKENED_EYE.get())
        .define('L', Items.LECTERN)
        .define('M', ModBlocks.MYSTERIOUS_STONE.get())
        .pattern("SES")
        .pattern(" L ")
        .pattern("MMM")
        .unlockedBy("has_awakened_eye", has(ModItems.AWAKENED_EYE.get()))
        .unlockedBy("has_mysterious_stone", has(ModBlocks.MYSTERIOUS_STONE.get()))
        .save(recipeOutput);

    SmithingAwakeningRecipeBuilder.smithing(
        Ingredient.of(Items.ECHO_SHARD),
        Ingredient.of(ModTags.Items.CAN_BE_SENTIENT),
        Ingredient.of(ModItems.AWAKENED_EYE.get()),
        RecipeCategory.MISC,
        ModItems.AWAKENED_EYE.get())
        .unlockedBy("has_echo_shard", has(Items.ECHO_SHARD))
        .unlockedBy("has_can_be_sentient", has(ModTags.Items.CAN_BE_SENTIENT))
        .unlockedBy("has_awakened_eye", has(ModItems.AWAKENED_EYE.get()))
        .save(recipeOutput, CrawlingMysteries.MOD_ID + ":awakening_recipe");

    GrindstoneGrindRecipeBuilder.grindstoneGrind(
        Ingredient.of(ModItems.PETRIFIED_EYE.get()),
        ModItems.AWAKENED_EYE.get(),
        Items.GRAVEL,
        0.3F,
        RecipeCategory.MISC)
        .unlockedBy("has_petrified_eye", has(ModItems.PETRIFIED_EYE.get()))
        .save(recipeOutput, CrawlingMysteries.MOD_ID + ":grindstone_grind/petrified_eye_awakening");

    CookingAltarTier1RecipeBuilder.cookingAltarTier1(
        Ingredient.of(Tags.Items.FOODS_RAW_MEAT),
        Ingredient.of(Items.BOWL),
        ModItems.SOUL_STEW.get(),
        100,
        RecipeCategory.FOOD)
        .unlockedBy("has_cooking_altar_tier_1", has(ModBlocks.COOKING_ALTAR_TIER_1.get()))
        .save(recipeOutput, CrawlingMysteries.MOD_ID + ":cooking_altar_tier_1/soul_stew");

    CookingAltarTier2RecipeBuilder.cookingAltarTier2(
        List.of(
            Ingredient.of(Tags.Items.FOODS_VEGETABLE),
            Ingredient.of(Tags.Items.FOODS_FRUIT),
            Ingredient.of(Tags.Items.FOODS_RAW_MEAT),
            Ingredient.of(Tags.Items.FOODS_BREAD)),
        ModItems.ALCHEMICAL_STEW.get(),
        Items.ROTTEN_FLESH,
        200,
        RecipeCategory.FOOD)
        .unlockedBy("has_cooking_altar_tier_2", has(ModBlocks.COOKING_ALTAR_TIER_2.get()))
        .save(recipeOutput, CrawlingMysteries.MOD_ID + ":cooking_altar_tier_2/alchemical_stew");
  }

  private void buildHorseshoeUpgradeRecipes(RecipeOutput recipeOutput) {
    // Tier X -> Tier 2 (Emeralds)
    DataComponentPatch tier2 = DataComponentPatch.builder()
        .set(ModDataComponents.HORSESHOE_TIER.get(), new HorseshoeDataComponent(2))
        .build();

    ComponentShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LUCKY_HORSESHOE.get(), tier2)
        .define('E', Items.EMERALD)
        .define('H', ModItems.LUCKY_HORSESHOE.get())
        .pattern("EEE")
        .pattern("EHE")
        .pattern("EEE")
        .unlockedBy("has_lucky_horseshoe", has(ModItems.LUCKY_HORSESHOE.get()))
        .unlockedBy("has_emerald", has(Items.EMERALD))
        .save(recipeOutput, CrawlingMysteries.MOD_ID + ":lucky_horseshoe_upgrade_tier_2");

    // Tier X -> Tier 3 (Diamonds)
    DataComponentPatch tier3 = DataComponentPatch.builder()
        .set(ModDataComponents.HORSESHOE_TIER.get(), new HorseshoeDataComponent(3))
        .build();

    ComponentShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LUCKY_HORSESHOE.get(), tier3)
        .define('D', Items.DIAMOND)
        .define('H', ModItems.LUCKY_HORSESHOE.get())
        .pattern("DDD")
        .pattern("DHD")
        .pattern("DDD")
        .unlockedBy("has_lucky_horseshoe", has(ModItems.LUCKY_HORSESHOE.get()))
        .unlockedBy("has_diamond", has(Items.DIAMOND))
        .save(recipeOutput, CrawlingMysteries.MOD_ID + ":lucky_horseshoe_upgrade_tier_3");

    // Tier X -> Tier 4 (Netherite Ingots)
    DataComponentPatch tier4 = DataComponentPatch.builder()
        .set(ModDataComponents.HORSESHOE_TIER.get(), new HorseshoeDataComponent(4))
        .build();

    ComponentShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LUCKY_HORSESHOE.get(), tier4)
        .define('N', Items.NETHERITE_INGOT)
        .define('H', ModItems.LUCKY_HORSESHOE.get())
        .pattern("NNN")
        .pattern("NHN")
        .pattern("NNN")
        .unlockedBy("has_lucky_horseshoe", has(ModItems.LUCKY_HORSESHOE.get()))
        .unlockedBy("has_netherite_ingot", has(Items.NETHERITE_INGOT))
        .save(recipeOutput, CrawlingMysteries.MOD_ID + ":lucky_horseshoe_upgrade_tier_4");
  }

}