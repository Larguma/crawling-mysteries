package dev.larguma.crawlingmysteries.client.item;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.item.custom.WatcherLecternItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class WatcherLecternItemModel extends GeoModel<WatcherLecternItem> {

  @Override
  public ResourceLocation getModelResource(WatcherLecternItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "geo/block/watcher_lectern.geo.json");
  }

  @Override
  public ResourceLocation getTextureResource(WatcherLecternItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "textures/block/watcher_lectern.png");
  }

  @Override
  public ResourceLocation getAnimationResource(WatcherLecternItem animatable) {
    return ResourceLocation.fromNamespaceAndPath(CrawlingMysteries.MOD_ID,
        "animations/block/watcher_lectern.animation.json");
  }
}
