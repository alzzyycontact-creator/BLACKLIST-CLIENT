package com.blacklist.basefinding;

public final class TunnelRoutePredictor {
   private TunnelRoutePredictor() {
   }

   public static double score(boolean explored, boolean solid, boolean activityAvailable, double activity) {
      double points = (explored ? 0 : 35) + (explored ? 0 : 20) + (solid ? 10 : 0) + 10;
      double weight = 75.0;
      if (activityAvailable) {
         points += 25.0 * Math.max(0.0, Math.min(1.0, activity));
         weight += 25.0;
      }

      return Math.max(0.0, Math.min(100.0, points * 100.0 / weight));
   }
}
