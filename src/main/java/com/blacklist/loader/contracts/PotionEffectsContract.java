package com.blacklist.loader.contracts;

public interface PotionEffectsContract {
   String name(String var1, int var2);

   String time(int var1, boolean var2);

   int durationOrder(int var1, boolean var2);

   boolean ending(int var1, boolean var2);

   float blink(boolean var1, boolean var2, float var3);

   float ringFraction(int var1);
}
