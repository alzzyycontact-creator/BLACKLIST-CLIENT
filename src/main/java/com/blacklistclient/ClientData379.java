package com.blacklistclient;

public final class ClientData379 {
   public static final double d = 0.14;
   private static final ClientData379.i g = new ClientData379.i(0.0F, 0.0F);
   private float n;
   private float U;
   private float X;
   private double l = Double.NaN;

   public void S() {
      this.n = this.U = this.X = 0.0F;
      this.l = Double.NaN;
   }

   public ClientData379.i z(ClientState663.t var1, double var2) {
      if (var1.L == 2) {
         this.l = Double.NaN;
         this.n = var1.J;
         this.U = ClientSupport665.a(this.n);
         return new ClientData379.i(this.n, this.U);
      }

      if (var1.P && this.U > 0.0F) {
         this.l = var2;
         this.X = this.U;
         ClientLog.v("SwordModels", "Watch inspect interrupted at phase {}, releasing over {}s", String.format("%.2f", this.n), 0.14);
      }

      this.U = 0.0F;
      if (Double.isFinite(this.l) && Double.isFinite(var2)) {
         float var4 = (float)Math.clamp((var2 - this.l) / 0.14, 0.0, 1.0);
         if (!(var4 >= 1.0F) && !(var2 < this.l)) {
            float var5 = 1.0F - var4 * var4 * (3.0F - 2.0F * var4);
            return new ClientData379.i(this.n, this.X * var5);
         } else {
            this.l = Double.NaN;
            return g;
         }
      } else {
         return g;
      }
   }

   public record i(float phase, float weight) {
   }
}
