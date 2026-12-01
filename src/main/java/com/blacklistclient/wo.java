package com.blacklistclient;

public final class wo {
   public static final wo K = new wo();
   public static final int P = 450;
   public static final int E = 250;
   public static final int W = 45;
   public static final int M = E + c9.w.length() * W + 200;
   public static final int H = 250;
   public static final int G = 350;
   private long z = -1L;
   private long L = -1L;

   public void n(long var1) {
      if (this.z < 0L) {
         this.z = var1;
      }
   }

   public void a(long var1) {
      if (this.L < 0L) {
         this.L = var1;
      }
   }

   public boolean j() {
      return this.L >= 0L;
   }

   public double R(long var1) {
      return this.z < 0L ? 0.0 : Math.max(0L, var1 - this.z) / 1000000.0;
   }

   public double Q(long var1) {
      return this.z >= 0L && this.L >= 0L ? Math.max(0L, var1 - Math.max(this.L, this.z + M * 1000000L)) / 1000000.0 : 0.0;
   }

   public double i(long var1, boolean var3) {
      return var3 ? C(this.R(var1) / 450.0) : 1.0;
   }

   public double q$asdouble(long var1, boolean var3) {
      return var3 ? 0.82 + 0.18 * a(this.R(var1) / (double)P) : 1.0;
   }

   public double S(long var1, boolean var3) {
      return var3 ? (-Math.PI * 2) * (1.0 - a(this.R(var1) / (double)P)) : 0.0;
   }

   public int c(long var1, boolean var3) {
      return var3 ? Math.clamp((int)((this.R(var1) - E) / W), 0, c9.w.length()) : c9.w.length();
   }

   public double P(long var1, boolean var3) {
      return this.L < 0L ? 1.0 : (var3 ? 1.0 - C(this.Q(var1) / (double)H) : 0.0);
   }

   public double z(long var1, boolean var3) {
      if (this.L < 0L) {
         return 0.0;
      } else {
         return var3 ? C((this.Q(var1) - H) / (double)G) : 1.0;
      }
   }

   public boolean q$asboolean(long var1, boolean var3) {
      return this.z(var1, var3) >= 1.0;
   }

   public wo.e L(long var1, boolean var3) {
      if (this.z < 0L) {
         return wo.e.B;
      }

      if (this.L >= 0L && (!var3 || !(this.R(var1) < M))) {
         if (this.P(var1, var3) > 0.0) {
            return wo.e.x;
         } else {
            return this.q$asboolean(var1, var3) ? wo.e.a : wo.e.m;
         }
      } else {
         return wo.e.T;
      }
   }

   public static double C(double var0) {
      var0 = Math.clamp(var0, 0.0, 1.0);
      return var0 * var0 * (3.0 - 2.0 * var0);
   }

   private static double a(double var0) {
      var0 = Math.clamp(var0, 0.0, 1.0);
      return 1.0 - Math.pow(1.0 - var0, 3.0);
   }

   public enum e {
      B,
      T,
      x,
      m,
      a;
   }
}
