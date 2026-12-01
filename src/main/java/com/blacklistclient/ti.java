package com.blacklistclient;

import net.minecraft.class_243;

public final class ti {
   public ti.y K = ti.y.w;
   public double S = Double.NaN;
   public class_243 m = new class_243(0.0, 1.0, 0.0);
   public ti.i p = ti.i.P;
   public ti.a z = ti.a.G;
   public gd.h Q = gd.h.f;
   public ti.d x = ti.d.l;
   public u9.u D = u9.u.r;
   public u9.o W = u9.o.I;
   public int G = 8;
   public int l = -1;
   public int b = -1;
   public int t;
   public double i = 0.3;
   public double B = 0.65;
   public double M = 0.04;
   public double F = 0.1;
   public double E = 1.0;
   public double A = 1.0;
   public double h = 1.0;
   public double O = 0.7;
   public double r = 1.0;
   public double d = 0.3;
   public double R = 0.4;
   public double j = 1.2;
   public double y;
   public double v = 0.2;
   public double X;
   public double w = 3.0;
   public double o;
   public double g;
   public double c;
   public double Z = 1.0;
   public double I = 0.035;
   public double J;
   public double C;
   public double q;
   public double e = 5.0;
   public int f = 2048;
   public double k = Double.NaN;
   public boolean T;
   public boolean V;
   public double H = 1.0;
   public double P = Double.NaN;
   public boolean a = (boolean)1;

   public enum a {
      G,
      g,
      L,
      O,
      t;
   }

   public enum d {
      G,
      l,
      j;
   }

   public enum i {
      P("effects.png"),
      R("hitfx.png"),
      j("bloom.png"),
      BLACKLIST("blacklist-wordmark.png", 4.0),
      BL_EMBLEM("blacklist-emblem.png", 2.0),
      ON_TOP("blacklist-on-top.png", 256.0 / 96.0);

      public final String E;
      public final double aspect;

      i(String var3) {
         this(var3, 1.0);
      }

      i(String filename, double aspect) {
         this.E = filename;
         this.aspect = aspect;
      }
   }

   public enum y {
      w,
      u,
      o;
   }
}
