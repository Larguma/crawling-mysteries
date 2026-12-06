package dev.larguma.crawlingmysteries;

import org.apache.commons.lang3.tuple.Pair;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

  public static final ModConfigSpec SERVER_SPEC;
  public static final Server SERVER;
  private static final String CONFIG_PREFIX = "config." + CrawlingMysteries.MOD_ID;

  static {
    final Pair<Server, ModConfigSpec> serverPair = new ModConfigSpec.Builder().configure(Server::new);
    SERVER_SPEC = serverPair.getRight();
    SERVER = serverPair.getLeft();
  }

  public static class Server {

    public final ModConfigSpec.BooleanValue enableTombstone;
    public final ModConfigSpec.IntValue oculusLensRange;
    public final ModConfigSpec.IntValue watcherLecternRange;
    public final ModConfigSpec.IntValue maxChainedLenses;

    public Server(ModConfigSpec.Builder builder) {

      builder.comment(" SERVER ONLY SETTINGS, MOSTLY GAMEPLAY");
      builder.comment(" [Server]");
      // builder.push("server"); to make subcategories

      enableTombstone = builder
          .comment(" Whether tombstones should be created on player death when keeping inventory is disabled")
          .translation(CONFIG_PREFIX + ".enable_tombstone")
          .define("enable_tombstone", true);

      oculusLensRange = builder
          .comment(" Maximum line-of-sight range (in blocks) for each Oculus Lens")
          .translation(CONFIG_PREFIX + ".oculus_lens_range")
          .defineInRange("oculus_lens_range", 16, 4, 64);

      watcherLecternRange = builder
          .comment(" Maximum line-of-sight range (in blocks) for the Watcher's Lectern")
          .translation(CONFIG_PREFIX + ".watcher_lectern_range")
          .defineInRange("watcher_lectern_range", 16, 4, 64);

      maxChainedLenses = builder
          .comment(" Maximum number of Oculus Lenses / Lecterns that can chain together in one network")
          .translation(CONFIG_PREFIX + ".max_chained_lenses")
          .defineInRange("max_chained_lenses", 64, 1, 256);
    }
  }
}
