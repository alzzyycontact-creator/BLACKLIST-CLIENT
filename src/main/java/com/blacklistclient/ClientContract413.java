package com.blacklistclient;

import java.io.IOException;

public interface ClientContract413 extends AutoCloseable {
   void render(ClientSupport417 var1) throws IOException;

   void reload();

   @Override
   void close();
}
