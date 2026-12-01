package com.blacklistclient;

public final class ClientState343 {
   private ClientState343.h U = ClientState343.h.u;
   private boolean P;
   private boolean b;
   private long d;
   private long x;
   private int R;

   public ClientState343.h E() {
      return this.U;
   }

   public boolean C() {
      return this.U != ClientState343.h.u;
   }

   public void g(long var1) {
      this.l();
      this.b = true;
      this.x = var1 + 250000000L;
   }

   public boolean S(long var1) {
      if (this.b && var1 - this.x >= 0L) {
         this.b = false;
      }

      return !this.b;
   }

   public void B(long var1, long var3, boolean var5) {
      if (this.C()) {
         throw new IllegalStateException("Rod attempt already active");
      }

      this.P = var5;
      this.d = var1 + var3;
      this.R = 0;
      this.U = ClientState343.h.B;
   }

   public ClientState343.j H(long var1, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7) {
      if (!this.C()) {
         return ClientState343.j.H;
      }

      if (var1 - this.d < 0L && ++this.R < 60) {
         if (this.U == ClientState343.h.B) {
            if (!var3) {
               return ClientState343.j.H;
            }

            this.U = ClientState343.h.s;
         }

         if (!var3 || var5) {
            return ClientState343.j.r;
         }

         if (this.U == ClientState343.h.S) {
            return ClientState343.j.H;
         }

         if (var4) {
            if (!this.P) {
               return ClientState343.j.r;
            }

            this.U = ClientState343.h.E;
            return ClientState343.j.L;
         } else {
            return !var6 && !var7 ? ClientState343.j.H : ClientState343.j.r;
         }
      } else {
         return ClientState343.j.r;
      }
   }

   public void N() {
      if (this.U != ClientState343.h.E) {
         throw new IllegalStateException("No confirmed rod hook");
      }

      this.U = ClientState343.h.S;
   }

   public void l() {
      this.U = ClientState343.h.u;
      this.b = false;
      this.R = 0;
   }

   public static final class e {
      private long h;
      private boolean r;

      public boolean E(long var1) {
         return !this.r || var1 - this.h >= 0L;
      }

      public void S(long var1, long var3) {
         this.h = var1 + var3;
         this.r = true;
      }

      public void n(long var1, long var3) {
         this.h = var1 + var3;
         this.r = true;
      }

      public void n() {
         this.r = false;
      }
   }

   public enum h {
      u,
      B,
      s,
      E,
      S;
   }

   public enum j {
      H,
      r,
      L;
   }
}
