package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ElytraAutopilotContract;
import java.util.Locale;

public final class ElytraAutopilotKernel implements ElytraAutopilotContract {
   public static int a;

   @Override
   public double[] target(String var1) {
      if (var1 == null) {
         return null;
      } else {
         String var3 = var1.toLowerCase(Locale.ROOT)
            .replaceAll("[xyz]\\s*[:=]", " ")
            .replaceAll("[,;/|()\\[\\]]", " ")
            .trim();
         if (var3.isEmpty()) {
            return null;
         } else {
            String[] var4 = var3.split("\\s+");
            if (var4.length >= 2 && var4.length <= 3) {
               double[] var5 = new double[var4.length];

               for (int var6 = 0; var6 < var4.length; var6++) {
                  String var7 = var4[var6];
                  double var8 = 1.0;
                  if (var7.endsWith("k")) {
                     var8 = 1000.0;
                     var7 = var7.substring(0, var7.length() - 1);
                  }

                  try {
                     var5[var6] = Double.parseDouble(var7) * var8;
                  } catch (NumberFormatException var11) {
                     return null;
                  }

                  if (!Double.isFinite(var5[var6]) || Math.abs(var5[var6]) > 3.0E7) {
                     return null;
                  }
               }

               return var4.length == 2 ? new double[]{var5[0], var5[1]} : new double[]{var5[0], var5[2]};
            } else {
               return null;
            }
         }
      }
   }

   @Override
   public float heading(double var1, double var3, float var5) {
      double var6 = Math.toDegrees(Math.atan2(-var1, var3));
      double var8 = Math.IEEEremainder(var6 - var5, 360.0);
      return var5 + (float)Math.max(-6.0, Math.min(6.0, var8));
   }
}
