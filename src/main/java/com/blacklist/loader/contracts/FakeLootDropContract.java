package com.blacklist.loader.contracts;

import java.util.Map;

public interface FakeLootDropContract {
   void configure(Map<Integer, Integer> var1);

   int target(int var1);
}
