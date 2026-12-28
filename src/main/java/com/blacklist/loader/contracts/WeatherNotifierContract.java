package com.blacklist.loader.contracts;

import java.util.function.Consumer;

public interface WeatherNotifierContract {
   void reset();

   void update(boolean var1, boolean var2, boolean var3, boolean var4, Consumer<String> var5);
}
