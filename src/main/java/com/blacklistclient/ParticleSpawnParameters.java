package com.blacklistclient;

import net.minecraft.class_243;

public final class ParticleSpawnParameters {
   public ParticleSpawnParameters.Collision K = ParticleSpawnParameters.Collision.w;
   public double S = Double.NaN;
   public class_243 m = new class_243(0.0, 1.0, 0.0);
   public ParticleSpawnParameters.Atlas p = ParticleSpawnParameters.Atlas.P;
   public ParticleSpawnParameters.SpawnShape z = ParticleSpawnParameters.SpawnShape.G;
   public ParticleSimulation.Shape Q = ParticleSimulation.Shape.f;
   public ParticleSpawnParameters.Blend x = ParticleSpawnParameters.Blend.l;
   public ClientState722.u D = ClientState722.u.r;
   public ClientState722.o W = ClientState722.o.I;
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
      j("bloom.png");

      public final String E;

      Atlas(String var3) {
         this.E = var3;
      }
   }

   public enum Collision {
      w,
      u,
      o;
   }
}
