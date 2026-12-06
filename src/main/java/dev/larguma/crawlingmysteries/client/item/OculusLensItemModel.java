package dev.larguma.crawlingmysteries.client.item;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.item.custom.OculusLensItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class OculusLensItemModel extends GeoModel<OculusLensItem> {

  @Override
  public ResourceLocation getModelResource(OculusLensItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "geo/block/oculus_lens.geo.json");
  }

  @Override
  public ResourceLocation getTextureResource(OculusLensItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "textures/block/oculus_lens.png");
  }

  @Override
  public ResourceLocation getAnimationResource(OculusLensItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID,
        "animations/block/oculus_lens.animation.json");
  }
}
