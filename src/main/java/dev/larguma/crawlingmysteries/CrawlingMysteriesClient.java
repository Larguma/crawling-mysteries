package dev.larguma.crawlingmysteries;

import dev.larguma.crawlingmysteries.client.CurioRenderers;
import dev.larguma.crawlingmysteries.client.ModBlockRenderers;
import dev.larguma.crawlingmysteries.client.ModEntityRenderers;
import dev.larguma.crawlingmysteries.client.gui.BetterToastOverlay;
import dev.larguma.crawlingmysteries.client.gui.PassiveSpellHudOverlay;
import dev.larguma.crawlingmysteries.client.item.AwakenedShieldRenderer;
import dev.larguma.crawlingmysteries.client.item.ItemProperty;
import dev.larguma.crawlingmysteries.client.screen.AlchemicalDistilleryScreen;
import dev.larguma.crawlingmysteries.client.screen.WatcherStorageScreen;
import dev.larguma.crawlingmysteries.particle.ModParticles;
import dev.larguma.crawlingmysteries.particle.custom.BeerFlowParticle;
import dev.larguma.crawlingmysteries.particle.custom.SoulSuckleParticles;
import dev.larguma.crawlingmysteries.screen.ModMenuTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@Mod(value = CrawlingMysteries.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = CrawlingMysteries.MOD_ID, value = Dist.CLIENT)
public class CrawlingMysteriesClient {
  public CrawlingMysteriesClient(ModContainer container) {
    container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
  }

  @SubscribeEvent
  public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
    ModBlockRenderers.register(event);
    ModEntityRenderers.register(event);
  }

  @SubscribeEvent
  public static void registerGuiLayers(RegisterGuiLayersEvent event) {
    event.registerAbove(VanillaGuiLayers.HOTBAR, PassiveSpellHudOverlay.ID, new PassiveSpellHudOverlay());
    event.registerAbove(VanillaGuiLayers.TITLE, BetterToastOverlay.ID, new BetterToastOverlay());
  }

  @SubscribeEvent
  public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
    event.registerSpriteSet(ModParticles.SOUL_SUCKLE.get(), SoulSuckleParticles.Provider::new);
    event.registerSpriteSet(ModParticles.BEER_FLOW.get(), BeerFlowParticle.Provider::new);
  }

  @SubscribeEvent
  public static void registerMenuScreens(RegisterMenuScreensEvent event) {
    event.register(ModMenuTypes.ALCHEMICAL_DISTILLERY_MENU.get(), AlchemicalDistilleryScreen::new);
    event.register(ModMenuTypes.WATCHER_STORAGE_MENU.get(), WatcherStorageScreen::new);
  }

  @SubscribeEvent
  public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
    event.registerItem(new IClientItemExtensions() {
      private AwakenedShieldRenderer renderer;

      @Override
      public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (renderer == null) {
          renderer = new AwakenedShieldRenderer(
              Minecraft.getInstance().getBlockEntityRenderDispatcher(),
              Minecraft.getInstance().getEntityModels());
        }
        return renderer;
      }
    }, Items.SHIELD);
  }

  @SubscribeEvent
  static void onClientSetup(FMLClientSetupEvent event) {
    CurioRenderers.register();
    ItemProperty.register(event);
  }
}
