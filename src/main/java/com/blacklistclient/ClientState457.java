package com.blacklistclient;

public final class ClientState457 {
   public int l = 32;
   public double Q = 4.0;
   public double I = 14.0;
   public double D = -2.0;
   public double v = 7.0;
   public double V = 1.8;
   public double s = 1.0;
   public double k = 0.3;
   public double L = 5.0;
   public double o = 0.1;
   public double E = 1.0;
   public double J = 3.0;
   public double f = 1.2;
   public double O = 1.2;
   public double Y = 24.0;
   public double U = 18.0;
   public double z = 28.0;
   public double C = 0.9;
   public double u = 0.35;
   public boolean G = true;
   public boolean W = false;
   public boolean n = true;
   public int w = -2109441;
   public int q = -7873035;
   public ClientState457.Type_u r = ClientState457.Type_u.T;
   public ClientState457.h m = ClientState457.h.M;
   public ClientState457.p a = ClientState457.p.n;
   public ClientState457.Type_z g = ClientState457.Type_z.H;
   public ClientState457.Type_e F = ClientState457.Type_e.L;
   public ClientState457.Type_s e = ClientState457.Type_s.z;

   public double g() {
      return Math.min(this.Q, this.I);
   }

   public double d() {
      return Math.max(this.Q, this.I);
   }

   public double I() {
      return Math.min(this.D, this.v);
   }

   public double W() {
      return Math.max(this.D, this.v);
   }

   public enum Type_e {
      L,
      i,
      v;
   }

   public enum Type_s {
      u,
      z,
      J;
   }

   public enum Type_u {
      T,
      q;
   }

   public enum Type_z {
      H,
      u,
      y,
      h,
      i;
   }

   public enum h {
      M,
      w,
      s;
   }

   public enum p {
      n,
      M,
      v;
   }
}
