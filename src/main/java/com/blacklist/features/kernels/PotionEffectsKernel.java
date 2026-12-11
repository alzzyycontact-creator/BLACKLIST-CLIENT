package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.PotionEffectsContract;
import java.util.Locale;

public final class PotionEffectsKernel implements PotionEffectsContract {
   public static int a;
   public static boolean b;

   @Override
   public String name(String var1, int var2) {
      if (var2 <= 0) {
         return var1;
      } else {
         String var3 = switch (var2 + 1) {
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            default -> Integer.toString(var2 + 1);
         };
         return var1 + " " + var3;
      }
   }

   @Override
   public String time(int var1, boolean var2) {
      if (var2) {
         return "∞";
      } else {
         int var3 = var1 / 20;
         return var3 >= 3600
            ? String.format(Locale.ROOT, "%d:%02d:%02d", var3 / 3600, var3 / 60 % 60, var3 % 60)
            : String.format(Locale.ROOT, "%d:%02d", var3 / 60, var3 % 60);
      }
   }

   @Override
   public int durationOrder(int var1, boolean var2) {
      return var2 ? Integer.MAX_VALUE : var1;
   }

   @Override
   public boolean ending(int var1, boolean var2) {
      return !var2 && var1 < 200;
   }

   @Override
   public float blink(boolean var1, boolean var2, float var3) {
      return var1 && var2 ? 0.45F + 0.55F * (0.5F + 0.5F * (float)Math.cos(var3 * 7.0F)) : 1.0F;
   }

   @Override
   public float ringFraction(int var1) {
      return Math.min(1.0F, var1 / 1200.0F);
   }
}
