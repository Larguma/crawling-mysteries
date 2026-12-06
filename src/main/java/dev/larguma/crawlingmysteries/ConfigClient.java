package dev.larguma.crawlingmysteries;

import org.apache.commons.lang3.tuple.Pair;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ConfigClient {

  public static final ModConfigSpec CLIENT_SPEC;
  public static final Client CLIENT;
  private static final String CONFIG_PREFIX = "config." + CrawlingMysteries.MOD_ID;

  static {
    final Pair<Client, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(Client::new);
    CLIENT = pair.getLeft();
    CLIENT_SPEC = pair.getRight();
  }

  public enum WatcherSortMode {
    COUNT("∑"),
    NAME("A"),
    MOD("@");

    private final String symbol;

    WatcherSortMode(String symbol) {
      this.symbol = symbol;
    }

    public String symbol() {
      return this.symbol;
    }

    public WatcherSortMode next() {
      WatcherSortMode[] values = values();
      return values[(this.ordinal() + 1) % values.length];
    }
  }

  public static class Client {

    public final ModConfigSpec.BooleanValue renderTrinkets;
    public final ModConfigSpec.BooleanValue renderPassiveSpellHud;
    public final ModConfigSpec.BooleanValue renderScreenAnimations;
    public final ModConfigSpec.EnumValue<WatcherSortMode> watcherSortMode;

    Client(ModConfigSpec.Builder builder) {

      builder.comment(" CLIENT ONLY SETTINGS, MOSTLY RENDERING");
      builder.comment(" [Client]");
      // builder.push("client"); to make subcategories

      renderTrinkets = builder
          .comment(" Whether trinkets should be rendered on players")
          .translation(CONFIG_PREFIX + ".render_trinkets")
          .define("render_trinkets", true);

      renderPassiveSpellHud = builder
          .comment(" Whether the passive spell HUD should be rendered")
          .translation(CONFIG_PREFIX + ".render_passive_spell_hud")
          .define("render_passive_spell_hud", true);

      renderScreenAnimations = builder
          .comment(" Whether screen animations should be rendered")
          .translation(CONFIG_PREFIX + ".render_screen_animations")
          .define("render_screen_animations", true);

      watcherSortMode = builder
          .comment(" Last selected sort mode for the Watcher storage screen")
          .translation(CONFIG_PREFIX + ".watcher_sort_mode")
          .defineEnum("watcher_sort_mode", WatcherSortMode.COUNT);
    }
  }
}
