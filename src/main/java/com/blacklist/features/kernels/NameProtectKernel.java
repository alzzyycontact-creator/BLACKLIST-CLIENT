package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.NameProtectContract;
import java.util.Locale;

public final class NameProtectKernel implements NameProtectContract {
   public static int a;

   @Override
   public String alias(String var1, String var2, boolean var3, String var4) {
      if (!var3) {
         return switch (var2) {
            case "Blank" -> "";
            case "Player #" -> "Player " + (Math.floorMod(var1.toLowerCase(Locale.ROOT).hashCode(), 99) + 1);
            default -> "Player";
         };
      } else {
         return var4 != null && !var4.isBlank() ? var4 : "You";
      }
   }
}
