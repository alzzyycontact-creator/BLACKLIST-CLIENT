package com.blacklistclient;

import net.minecraft.class_243;

public final class ti {
   public ti.Collision K = ti.Collision.w;
   public double S = Double.NaN;
   public class_243 m = new class_243(0.0, 1.0, 0.0);
   public ti.Atlas p = ti.Atlas.P;
   public ti.SpawnShape z = ti.SpawnShape.G;
   public gd.Shape Q = gd.Shape.f;
   public ti.Blend x = ti.Blend.l;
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
   public boolean a = true;

   public enum SpawnShape {
      G,
      g,
      L,
      O,
      t;
   }

   public enum Blend {
      G,
      l,
      j;
   }

   public enum Atlas {
      P("effects.png"),
      R("hitfx.png"),
      j("bloom.png"),
      BLACKLIST("blacklist-wordmark.png", 4.0),
      BL_EMBLEM("blacklist-emblem.png", 2.0),
      ON_TOP("blacklist-on-top.png", 256.0 / 96.0);

      public final String E;
      public final double aspect;

      Atlas(String var3) {
         this(var3, 1.0);
      }

      Atlas(String filename, double aspect) {
         this.E = filename;
         this.aspect = aspect;
      }
   }

   public enum Collision {
      w,
      u,
      o;
   }
}
