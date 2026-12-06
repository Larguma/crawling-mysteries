package dev.larguma.crawlingmysteries.client.item;

import dev.larguma.crawlingmysteries.item.custom.WatcherLecternItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class WatcherLecternItemRenderer extends GeoItemRenderer<WatcherLecternItem> {

  public WatcherLecternItemRenderer() {
    super(new WatcherLecternItemModel());
  }
}
