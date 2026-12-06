package dev.larguma.crawlingmysteries.datagen;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.block.ModBlocks;
import dev.larguma.crawlingmysteries.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {

  public ModItemModelProvider(PackOutput output, ExistingFileHelper exFileHelper) {
    super(output, CrawlingMysteries.MOD_ID, exFileHelper);
  }

  @Override
  protected void registerModels() {
    this.basicItem(ModItems.MUSIC_DISC_OST_01.get());
    this.basicItem(ModItems.MUSIC_DISC_OST_02.get());
    this.basicItem(ModItems.BEER_BARREL.get());
    this.basicItem(ModItems.PETRIFIED_EYE.get());
    this.basicItem(ModItems.AWAKENED_EYE.get());
    this.basicItem(ModItems.SOUL_STEW.get());
    this.basicItem(ModItems.ALCHEMICAL_STEW.get());

    this.withExistingParent(ModItems.ETERNAL_GUARDIAN_SPAWN_EGG.getId().toString(), mcLoc("item/template_spawn_egg"));
    this.withExistingParent(ModBlocks.TOMBSTONE.getId().toString(), modLoc("block/tombstone"));
    this.withExistingParent(ModBlocks.BEER_MUG.getId().toString(), modLoc("block/beer_mug"));
    this.withExistingParent(ModBlocks.BEER_KEG.getId().toString(), modLoc("block/beer_keg"));
    this.withExistingParent(ModBlocks.COOKING_ALTAR_TIER_1.getId().toString(), modLoc("block/cooking_altar_tier_1"));
    this.withExistingParent(ModBlocks.COOKING_ALTAR_TIER_2.getId().toString(), modLoc("block/cooking_altar_tier_2"));
    this.withExistingParent(ModBlocks.OCULUS_LENS.getId().toString(), modLoc("block/oculus_lens"));
    this.withExistingParent(ModBlocks.WATCHER_LECTERN.getId().toString(), modLoc("block/watcher_lectern"));

    this.withExistingParent(ModItems.CRYPTIC_EYE.getId().toString() + "_2d", mcLoc("item/generated"))
        .texture("layer0", "item/cryptic_eye_2d");
    this.getBuilder(ModItems.CRYPTIC_EYE.getId().toString())
        .parent(getExistingFile(mcLoc("item/handheld")))
        .customLoader(SeparateTransformsModelBuilder::begin)
        .base(nested().parent(getExistingFile(modLoc("item/cryptic_eye_3d"))))
        .perspective(ItemDisplayContext.GUI,
            nested().parent(getExistingFile(modLoc("item/cryptic_eye_2d"))))
        .perspective(ItemDisplayContext.FIXED,
            nested().parent(getExistingFile(modLoc("item/cryptic_eye_2d"))))
        .end();

    this.withExistingParent(ModItems.ETERNAL_GUARDIANS_BAND.getId().toString() + "_2d", mcLoc("item/generated"))
        .texture("layer0", "item/eternal_guardians_band_2d");
    this.getBuilder(ModItems.ETERNAL_GUARDIANS_BAND.getId().toString())
        .parent(getExistingFile(mcLoc("item/handheld")))
        .customLoader(SeparateTransformsModelBuilder::begin)
        .base(nested().parent(getExistingFile(modLoc("item/eternal_guardians_band_3d"))))
        .perspective(ItemDisplayContext.GUI,
            nested().parent(getExistingFile(modLoc("item/eternal_guardians_band_2d"))))
        .perspective(ItemDisplayContext.FIXED,
            nested().parent(getExistingFile(modLoc("item/eternal_guardians_band_2d"))))
        .end();

    this.withExistingParent(ModItems.ETERNAL_GUARDIAN_HEAD.getId().toString() + "_2d", mcLoc("item/generated"))
        .texture("layer0", "item/eternal_guardian_head_2d");
    this.getBuilder(ModItems.ETERNAL_GUARDIAN_HEAD.getId().toString())
        .parent(getExistingFile(mcLoc("item/handheld")))
        .customLoader(SeparateTransformsModelBuilder::begin)
        .base(nested().parent(getExistingFile(modLoc("item/eternal_guardian_head_3d"))))
        .perspective(ItemDisplayContext.GUI,
            nested().parent(getExistingFile(modLoc("item/eternal_guardian_head_2d"))))
        .perspective(ItemDisplayContext.FIXED,
            nested().parent(getExistingFile(modLoc("item/eternal_guardian_head_2d"))))
        .end();

    this.withExistingParent(ModItems.ETERNAL_GUARDIAN_MASK.getId().toString() + "_2d", mcLoc("item/generated"))
        .texture("layer0", "item/eternal_guardian_mask_2d");
    this.getBuilder(ModItems.ETERNAL_GUARDIAN_MASK.getId().toString())
        .parent(getExistingFile(mcLoc("item/handheld")))
        .customLoader(SeparateTransformsModelBuilder::begin)
        .base(nested().parent(getExistingFile(modLoc("item/eternal_guardian_mask_3d"))))
        .perspective(ItemDisplayContext.GUI,
            nested().parent(getExistingFile(modLoc("item/eternal_guardian_mask_2d"))))
        .perspective(ItemDisplayContext.FIXED,
            nested().parent(getExistingFile(modLoc("item/eternal_guardian_mask_2d"))))
        .end();

    this.withExistingParent(ModItems.LUCKY_HORSESHOE.getId().toString() + "_tier_1", mcLoc("item/generated"))
        .texture("layer0", "item/lucky_horseshoe_tier_1");
    this.withExistingParent(ModItems.LUCKY_HORSESHOE.getId().toString() + "_tier_2", mcLoc("item/generated"))
        .texture("layer0", "item/lucky_horseshoe_tier_2");
    this.withExistingParent(ModItems.LUCKY_HORSESHOE.getId().toString() + "_tier_3", mcLoc("item/generated"))
        .texture("layer0", "item/lucky_horseshoe_tier_3");
    this.withExistingParent(ModItems.LUCKY_HORSESHOE.getId().toString() + "_tier_4", mcLoc("item/generated"))
        .texture("layer0", "item/lucky_horseshoe_tier_4");
    this.withExistingParent(ModItems.LUCKY_HORSESHOE.getId().toString() + "_tier_1_eyes", mcLoc("item/generated"))
        .texture("layer0", "item/lucky_horseshoe_tier_1")
        .texture("layer1", "item/lucky_horseshoe_eyes");
    this.withExistingParent(ModItems.LUCKY_HORSESHOE.getId().toString() + "_tier_2_eyes", mcLoc("item/generated"))
        .texture("layer0", "item/lucky_horseshoe_tier_2")
        .texture("layer1", "item/lucky_horseshoe_eyes");
    this.withExistingParent(ModItems.LUCKY_HORSESHOE.getId().toString() + "_tier_3_eyes", mcLoc("item/generated"))
        .texture("layer0", "item/lucky_horseshoe_tier_3")
        .texture("layer1", "item/lucky_horseshoe_eyes");
    this.withExistingParent(ModItems.LUCKY_HORSESHOE.getId().toString() + "_tier_4_eyes", mcLoc("item/generated"))
        .texture("layer0", "item/lucky_horseshoe_tier_4")
        .texture("layer1", "item/lucky_horseshoe_eyes");
    luckyHorseshoeWithTiers();
  }

  private void luckyHorseshoeWithTiers() {
    // Create base model with Tier 1 texture
    ItemModelBuilder builder = withExistingParent("lucky_horseshoe", mcLoc("item/generated"))
        .texture("layer0", modLoc("item/lucky_horseshoe_tier_1"));

    builder.override()
        .predicate(modLoc("googly_eyes"), 1)
        .model(getBuilder("lucky_horseshoe_tier_1_eyes")
            .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/lucky_horseshoe_tier_1"))
            .texture("layer1", modLoc("item/lucky_horseshoe_eyes")))
        .end();

    // Add overrides for each tier
    builder.override()
        .predicate(modLoc("tier"), 2)
        .model(getBuilder("lucky_horseshoe_tier_2")
            .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/lucky_horseshoe_tier_2")))
        .end();

    builder.override()
        .predicate(modLoc("tier"), 2)
        .predicate(modLoc("googly_eyes"), 1)
        .model(getBuilder("lucky_horseshoe_tier_2_eyes")
            .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/lucky_horseshoe_tier_2"))
            .texture("layer1", modLoc("item/lucky_horseshoe_eyes")))
        .end();

    builder.override()
        .predicate(modLoc("tier"), 3)
        .model(getBuilder("lucky_horseshoe_tier_3")
            .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/lucky_horseshoe_tier_3")))
        .end();

    builder.override()
        .predicate(modLoc("tier"), 3)
        .predicate(modLoc("googly_eyes"), 1)
        .model(getBuilder("lucky_horseshoe_tier_3_eyes")
            .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/lucky_horseshoe_tier_3"))
            .texture("layer1", modLoc("item/lucky_horseshoe_eyes")))
        .end();

    builder.override()
        .predicate(modLoc("tier"), 4)
        .model(getBuilder("lucky_horseshoe_tier_4")
            .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/lucky_horseshoe_tier_4")))
        .end();

    builder.override()
        .predicate(modLoc("tier"), 4)
        .predicate(modLoc("googly_eyes"), 1)
        .model(getBuilder("lucky_horseshoe_tier_4_eyes")
            .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
            .texture("layer0", modLoc("item/lucky_horseshoe_tier_4"))
            .texture("layer1", modLoc("item/lucky_horseshoe_eyes")))
        .end();
  }
}
