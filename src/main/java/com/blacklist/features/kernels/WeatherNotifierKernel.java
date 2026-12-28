package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.WeatherNotifierContract;
import java.util.function.Consumer;

public final class WeatherNotifierKernel implements WeatherNotifierContract {
   private boolean l;
   private boolean k;
   private boolean a;
   public static int b;
   public static boolean X;

   @Override
   public void reset() {
      this.l = false;
   }

   @Override
   public void update(boolean var1, boolean var2, boolean var3, boolean var4, Consumer<String> var5) {
      if (this.l) {
         if (var4 && this.a != var2) {
            var5.accept(var2 ? "storm" : "calm");
         }

         if (var3 && !var2 && this.k != var1) {
            var5.accept(var1 ? "rain" : "dry");
         }
      }

      this.k = var1;
      this.a = var2;
      this.l = true;
   }
}
