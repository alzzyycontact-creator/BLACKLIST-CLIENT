package com.blacklistclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_243;

public final class SharedOutlineGeometry {
   public static final List<WorldOutlineGeometry.e> W = Q();

   private static List<WorldOutlineGeometry.e> Q() {
      // Three short frame supports on either side of the full BL outline.
      List<WorldOutlineGeometry.e> supports = new ArrayList<>(6);
      for (int side = 0; side < 2; side++) {
         double x = side == 0 ? -1.12 : 1.12;
         for (int row = 0; row < 3; row++) {
            double z = (row - 1) * 0.42;
            supports.add(new WorldOutlineGeometry.e(new class_243(x, 0.0, z - 0.14), new class_243(x, 0.0, z + 0.14), 0.5));
         }
      }
      return List.copyOf(supports);
   }

   public static double A(double var0, double var2, double var4) {
      return var0 + var2 * var4;
   }

   private SharedOutlineGeometry() {
   }
}
