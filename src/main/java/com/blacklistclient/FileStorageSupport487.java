package com.blacklistclient;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class FileStorageSupport487 {
   public static final String i = "blacklist.casino.root";

   private FileStorageSupport487() {
   }

   public static void l(Path var0) {
      if (var0 == null) {
         System.clearProperty("blacklist.casino.root");
      } else {
         System.setProperty("blacklist.casino.root", var0.toAbsolutePath().toString());
      }
   }

   public static Path r() {
      String var0 = System.getProperty("blacklist.casino.root");
      return var0 != null && !var0.isBlank() ? Path.of(var0) : FabricLoader.getInstance().getConfigDir().resolve("blacklist-client").resolve("casino");
   }

   public static Path l(String var0) {
      return r().resolve(var0);
   }
}
