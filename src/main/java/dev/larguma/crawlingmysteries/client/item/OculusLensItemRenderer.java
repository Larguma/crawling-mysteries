package dev.larguma.crawlingmysteries.client.item;

import dev.larguma.crawlingmysteries.item.custom.OculusLensItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class OculusLensItemRenderer extends GeoItemRenderer<OculusLensItem> {

  public OculusLensItemRenderer() {
    super(new OculusLensItemModel());
  }
}
