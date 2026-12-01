package com.blacklistclient;

import java.io.IOException;
import java.util.Locale;

public interface ClientContract264 extends AutoCloseable {
   ClientData811 read() throws IOException, InterruptedException;

   @Override
   default void close() {
   }

   static ClientContract264 h() {
      String var0 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      if (var0.contains("linux")) {
         return new FileStorageSupport536();
      } else {
         return var0.contains("windows") ? new ClientSupport511() : () -> {
            throw new IOException("Spotify lyrics support Windows and Linux desktop apps");
         };
      }
   }
}
