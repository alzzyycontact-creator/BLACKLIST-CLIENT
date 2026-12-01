package com.blacklistclient;

import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class GuiDrawingSupport549 extends GuiDrawingSupport533 {
   public String O;
   public boolean o;
   public boolean p;
   public boolean S;
   public boolean v;
   public boolean L;
   public boolean V;
   public Boolean W;
   public Runnable Y;
   public MinecraftClientSupport282.d X = MinecraftClientSupport282.d.q;
   public String T = "";
   public String n = "";
   public String z = "";
   public boolean j;
   public boolean i;
   public boolean A;
   public boolean t;
   public boolean E;
   public boolean x;
   public boolean r;
   public Object U;
   public double Q = 1.0;
   public double B = 1.0;
   public boolean h;
   private final Runnable f;
   private final ClientState615 P = new ClientState615(0.0);
   private final ClientState615 u = new ClientState615(0.0);
   private final ClientState615 c = new ClientState615(0.0);
   private final ClientState615 k = new ClientState615(0.0);
   private boolean F;
   private ClientData515 e = ClientData515.at(0.0, 0.0, ClientData346.P(this.D));
   private long K;
   private long G;
   private float H;
   private float C;
   private float s;

   public ClientData515 C() {
      return this.e;
   }

   public float P() {
      return this.s;
   }

   public double Q(int var1, int var2) {
      return this.P.a(!this.contains(var1, var2) && (!this.M || !this.q) ? 0.0 : 1.0, 160);
   }

   public GuiDrawingSupport549(String var1, Runnable var2) {
      this.O = var1;
      this.f = var2;
   }

   public static int p(int var0) {
      return (var0 < 144 ? 18 : 34) + 14;
   }

   public int I() {
      return Math.max(1, this.d - (this.i ? 82 : 54));
   }

   public int b() {
      return this.g + (this.w - 13) / 2;
   }

   @Override
   public void render(class_332 var1, int var2, int var3) {
      if (this.I) {
         double var4 = this.Q(var2, var3);
         double var6 = this.u.a(this.o && !this.V ? 1.0 : 0.0, 180);
         double var8 = this.k.a(System.nanoTime() < this.K ? 1.0 : 0.0, 100);
         if (this.x) {
            int var35 = this.v ? (this.L ? -24915 : ClientData515.readableAccent(ClientData346.P(this.D), ClientData346.d)) : ClientData346.B;
            if (!this.N) {
               var4 = 0.0;
            }

            int var36 = ClientData346.m;
            if (this.v && ClientData346.d()) {
               com.blacklistclient.GuiDrawingSupport601.a(var1, this.D, this.g, this.d, this.w, var36, 5.0F, AwtGeometrySupport329.D(var35, 0.18 + 0.14 * var4));
            }

            if (!this.v && ClientData346.d()) {
               if (var4 > 0.001) {
                  com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, var36, AwtGeometrySupport329.D(ClientData346.H, var4 * 0.045));
               }

               RenderPipelineSupport779.A(var1, this.D, this.g, this.d, this.w, var36, AwtGeometrySupport329.R(ClientData346.o, 1.3 + var4 * 0.7), AwtGeometrySupport329.R(ClientData346.J, 1.6 + var4 * 0.9));
            } else {
               com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, var36, AwtGeometrySupport329.W(var35, ClientData346.K, var4 * 0.15));
            }

            int var42 = !this.N ? ClientData346.t : (this.v ? ClientData515.controlInk(var35) : (this.L ? -24915 : AwtGeometrySupport329.W(ClientData346.PH, ClientData346.H, this.U != null ? 0.7 + 0.3 * var4 : var4)));
            if (!this.n.isEmpty()) {
               GuiDrawingSupport554.N(var1, GuiDrawingSupport554.n(this.n), this.D + (this.d - 10) / 2, this.g + (this.w - 10) / 2, 10, var42);
            } else {
               GuiDrawingSupport746.c var44 = this.U != null ? GuiDrawingSupport746.c.o : GuiDrawingSupport746.c.M;
               String var46 = GuiDrawingSupport746.X(this.O, this.d - 8, var44);
               int var48 = ClientData346.d() ? this.D + (this.d - GuiDrawingSupport746.C(var46, var44)) / 2 : this.D + 4;
               GuiDrawingSupport746.X(var1, var46, var48, this.g + (this.w - var44.b()) / 2, var42, var44);
            }

            if (this.M && this.q) {
               com.blacklistclient.GuiDrawingSupport601.C(var1, this.D, this.g, this.d, this.w, var36);
            }
         } else if (this.E) {
            int var34 = ClientData346.d() ? ClientData346.U : 6;
            if (ClientData346.d()) {
               com.blacklistclient.GuiDrawingSupport601.N(var1, this.D, this.g, this.d, this.w, var34, AwtGeometrySupport329.W(ClientData346.M, ClientData346.K, var4), 0.4 + 0.6 * var4);
            } else {
               com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, var34, AwtGeometrySupport329.W(ClientData346.d, ClientData346.K, var4 * 0.35));
            }

            int var11 = p(this.d);
            int var41 = var11 - 14;
            com.blacklistclient.GuiDrawingSupport601.B(var1, this.D + 7, this.g + 7, var41, var41, 6, ClientData346.p);
            var1.method_25293(
               class_10799.field_56883,
               class_2960.method_60655("minecraft", "textures/misc/unknown_server.png"),
               this.D + 7,
               this.g + 7,
               0.0F,
               0.0F,
               var41,
               var41,
               64,
               64,
               64,
               64,
               ClientSupport373.R(-1)
            );
            GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.O, this.d - var11 - 7, GuiDrawingSupport746.c.e), this.D + var11, this.g + 6, ClientData346.H, GuiDrawingSupport746.c.e);
            GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.T, this.d - var11 - 7, GuiDrawingSupport746.c.M), this.D + var11, this.g + 19, ClientData346.PH, GuiDrawingSupport746.c.M);
            if (this.M && this.q) {
               com.blacklistclient.GuiDrawingSupport601.C(var1, this.D, this.g, this.d, this.w, var34);
            }
         } else if (this.A) {
            this.v(var1, var4, var8);
         } else if (this.t) {
            this.J(var1, var4, var6, var8);
         } else {
            if (!this.F && this.W != null) {
               this.c.w(this.W ? 1.0 : 0.0);
               this.F = true;
            }

            double var10 = this.c.a(Boolean.TRUE.equals(this.W) ? 1.0 : 0.0, 180);
            var1.method_51448().pushMatrix();

            try {
               if (this.j && ClientData346.d()) {
                  this.e = ClientData515.at(var10, var4, ClientData346.P(this.D));
                  ClientData346.Type_j var39 = ClientData346.x();
                  int var43 = this.e.accent();
                  boolean var45 = var39.enabled().equals("Glow");
                  int var47 = !var45 && !var39.enabled().equals("Tint") ? 0 : 1;
                  int var16 = ClientData346.U;
                  this.s = var39.hoverLift() ? (float)var4 : 0.0F;
                  var1.method_51448().translate(0.0F, -this.s);
                  if (this.s > 0.01F && !var39.card().equals("Flat")) {
                     RenderPipelineSupport779.K(var1, this.D, this.g, this.d, this.w, var16, 5.0F, AwtGeometrySupport329.R(ClientData346.PX, 0.25 * this.s), AwtGeometrySupport329.R(ClientData346.PX, 0.6 * this.s));
                  }

                  if (var45 && var10 > 0.01) {
                     com.blacklistclient.GuiDrawingSupport601.a(var1, this.D, this.g, this.d, this.w, var16, 9.0F, AwtGeometrySupport329.D(var43, 0.14 * var10));
                  }

                  switch (var39.card()) {
                     case "Outline":
                        if (var4 > 0.001) {
                           com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, var16, AwtGeometrySupport329.D(ClientData346.H, 0.035 * var4));
                        }
                        break;
                     case "Flat":
                        com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, var16, AwtGeometrySupport329.R(this.e.background(), 0.75));
                        break;
                     default:
                        com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, var16, this.e.background());
                  }

                  if (var47 != 0 && var10 > 0.01) {
                     RenderPipelineSupport779.u(var1, this.D, this.g, this.d * 0.7F, this.w, var16, AwtGeometrySupport329.D(var43, (var45 ? 0.15 : 0.22) * var10), AwtGeometrySupport329.D(var43, 0.0));
                  }

                  if (!var39.card().equals("Flat")) {
                     double var49 = (var39.card().equals("Outline") ? 0.85 : 0.55) + 0.25 * var4;
                     int var19 = AwtGeometrySupport329.W(AwtGeometrySupport329.D(ClientData346.D, var49), AwtGeometrySupport329.D(var43, 0.55), var47 != 0 ? 0.8 * var10 : 0.0);
                     RenderPipelineSupport779.A(var1, this.D, this.g, this.d, this.w, var16, var19, var19);
                  }

                  double var50 = (System.nanoTime() - this.G) / 6.5E8;
                  if (var39.ripple() && var50 < 1.0) {
                     float var51 = 10.0F + (float)ClientState615.y.E.f(var50) * this.d * 0.9F;
                     RenderPipelineSupport779.u(var1, this.D, this.g, this.d, this.w, var16, this.H, this.C, var51, AwtGeometrySupport329.D(var43, 0.22 * (1.0 - var50)));
                  }

                  if (var6 > 0.001) {
                     com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, ClientData346.U, AwtGeometrySupport329.D(ClientData346.H, 0.045 * var6));
                     RenderPipelineSupport779.A(var1, this.D, this.g, this.d, this.w, ClientData346.U, AwtGeometrySupport329.D(this.e.accent(), 0.28 * var6), AwtGeometrySupport329.D(this.e.accent(), 0.18 * var6));
                     com.blacklistclient.GuiDrawingSupport601.T(var1, this.D, this.g, this.d, this.w, ClientData346.U, AwtGeometrySupport329.D(this.e.accent(), var6));
                  }

                  int var52 = AwtGeometrySupport329.W(AwtGeometrySupport329.W(this.e.subtitle(), this.e.title(), 0.75 + 0.25 * var4), this.e.title(), var10);
                  if (var39.enabled().equals("Text")) {
                     var52 = AwtGeometrySupport329.W(var52, var43, var10);
                  }

                  GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.O, this.I(), GuiDrawingSupport746.c.e), this.D + 12, this.g + this.w / 2 - 12, var52, GuiDrawingSupport746.c.e);
                  GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.T, this.I(), GuiDrawingSupport746.c.o), this.D + 12, this.g + this.w / 2 + 2, this.e.subtitle(), GuiDrawingSupport746.c.o);
                  com.blacklistclient.GuiDrawingSupport601.c(var1, this.D + this.d - 32, this.b(), var10, this.e.accent(), this.e.light());
               } else if (this.j) {
                  this.e = ClientData515.at(var10, var4, ClientData346.P(this.D));
                  com.blacklistclient.GuiDrawingSupport601.W(var1, this.D, this.g, this.d, this.w, ClientData346.U, AwtGeometrySupport329.W(this.e.background(), ClientData346.PC, var6), 0.9 + var4 * 0.6);
                  if (var6 > 0.001) {
                     RenderPipelineSupport779.A(var1, this.D, this.g, this.d, this.w, ClientData346.U, AwtGeometrySupport329.D(ClientData346.H, 0.34 * var6), AwtGeometrySupport329.D(ClientData346.H, 0.26 * var6));
                  }

                  GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.O, this.I(), GuiDrawingSupport746.c.e), this.D + 12, this.g + this.w / 2 - 12, this.e.title(), GuiDrawingSupport746.c.e);
                  GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.T, this.I(), GuiDrawingSupport746.c.o), this.D + 12, this.g + this.w / 2 + 2, this.e.subtitle(), GuiDrawingSupport746.c.o);
                  if (this.p) {
                     GuiDrawingSupport554.N(var1, GuiDrawingSupport554.n("star"), this.D + this.d - 27, this.g + (this.w - 11) / 2, 11, this.e.accent());
                  } else {
                     com.blacklistclient.GuiDrawingSupport601.c(var1, this.D + this.d - 32, this.b(), var10, this.e.accent(), this.e.light());
                  }
               } else if (this.r) {
                  if (var4 > 0.001) {
                     com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, ClientData346.m, AwtGeometrySupport329.D(ClientData346.H, var4 * 0.045));
                  }

                  RenderPipelineSupport779.A(var1, this.D, this.g, this.d, this.w, ClientData346.m, AwtGeometrySupport329.R(ClientData346.o, 1.3 + var4 * 0.7), AwtGeometrySupport329.R(ClientData346.J, 1.6 + var4 * 0.9));
                  String var38 = GuiDrawingSupport746.J(this.O, Math.max(1, this.d - 12));
                  GuiDrawingSupport746.G(var1, var38, this.D + (this.d - GuiDrawingSupport746.r(var38)) / 2, this.g + (this.w - 9) / 2, this.N ? AwtGeometrySupport329.W(ClientData346.PH, ClientData346.H, var4) : ClientData346.t);
               } else {
                  if (this.S) {
                     double var12 = Math.max(var6, var4 * 0.6);
                     if (var12 > 0.001) {
                        com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, ClientData346.m, AwtGeometrySupport329.D(ClientData346.H, 0.065 * var12));
                     }
                  } else {
                     com.blacklistclient.GuiDrawingSupport601.W(var1, this.D, this.g, this.d, this.w, ClientData346.X, AwtGeometrySupport329.W(ClientData346.M, ClientData346.K, Math.max(var6 * 0.65, var4)), 0.9 + var4 * 0.6);
                  }

                  int var37 = this.n.isEmpty() ? 8 : 27;
                  int var13 = Math.min(13, Math.max(1, this.w - 2));
                  if (!this.n.isEmpty()) {
                     GuiDrawingSupport554.N(
                        var1,
                        GuiDrawingSupport554.n(this.n),
                        this.D + (this.O.isEmpty() ? (this.d - var13) / 2 : 8),
                        this.g + (this.w - var13) / 2,
                        var13,
                        this.o ? ClientData346.H : AwtGeometrySupport329.W(ClientData346.PH, ClientData346.H, var4)
                     );
                  }

                  int var14 = this.d - var37 - (this.W == null ? 8 : 34);
                  if (var14 > 4 && this.B > 0.001) {
                     if (this.h) {
                        var1.method_44379(this.D + var37, this.g, this.D + this.d - 8, this.g + this.w);
                     }

                     try (ClientSupport373 var15 = ClientSupport373.O(this.B)) {
                        GuiDrawingSupport746.G(
                           var1,
                           this.h ? this.O : GuiDrawingSupport746.J(this.O, var14),
                           this.D + var37,
                           this.g + (this.T.isEmpty() ? (this.w - 9) / 2 : 4),
                           this.N ? (this.L ? -24915 : (this.v ? ClientData346.P(this.D) : (this.V && !this.o ? AwtGeometrySupport329.W(ClientData346.PH, ClientData346.H, var4) : ClientData346.H))) : ClientData346.PH
                        );
                     } finally {
                        if (this.h) {
                           var1.method_44380();
                        }
                     }
                  }

                  if (!this.T.isEmpty()) {
                     GuiDrawingSupport746.G(var1, GuiDrawingSupport746.J(this.T, this.d - 42), this.D + 8, this.g + 16, ClientData346.PH);
                  }

                  if (this.W != null) {
                     com.blacklistclient.GuiDrawingSupport601.s(var1, this.D + this.d - 32, this.g + (this.w - 12) / 2, var10);
                  }
               }

               int var40 = this.j ? ClientData346.U : ClientData346.m;
               if (var8 > 0.001) {
                  com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, var40, AwtGeometrySupport329.D(ClientData346.H, var8 * 0.07));
               }

               if (this.M && this.q) {
                  com.blacklistclient.GuiDrawingSupport601.C(var1, this.D, this.g, this.d, this.w, var40);
               }
            } finally {
               var1.method_51448().popMatrix();
            }
         }
      }
   }

   private void J(class_332 var1, double var2, double var4, double var6) {
      double var8 = Math.max(var2, var6) * (1.0 - var4);
      if (var8 > 0.001) {
         GuiDrawingSupport414.N(var1, this.D, this.g, this.d, this.w, ClientData346.V, AwtGeometrySupport329.D(ClientData346.H, 0.05 * var8));
      }

      int var10 = AwtGeometrySupport329.W(ClientData346.PH, ClientData346.H, 0.45);
      int var11 = AwtGeometrySupport329.W(AwtGeometrySupport329.W(var10, ClientData346.H, var2 * 0.85), ClientData346.H, var4);
      int var12 = Math.min(12, this.w - 2);
      int var13 = ClientData346.X(this.D, ClientData346.d);
      if (ClientData515.controlInk(ClientData346.d) == -1) {
         var13 = AwtGeometrySupport329.W(var13, -1, 0.12);
      }

      if (!this.n.isEmpty()) {
         GuiDrawingSupport554.N(var1, GuiDrawingSupport554.n(this.n), this.D + 8, this.g + (this.w - var12) / 2, var12, AwtGeometrySupport329.W(AwtGeometrySupport329.W(ClientData346.PH, ClientData346.H, var2 * 0.7), var13, var4));
      }

      if (this.B > 0.001) {
         byte var14 = 27;
         var1.method_44379(this.D + var14, this.g, this.D + this.d - 4, this.g + this.w);

         try (ClientSupport373 var15 = ClientSupport373.O(this.B)) {
            GuiDrawingSupport746.c var16 = GuiDrawingSupport746.c.t;
            GuiDrawingSupport746.X(var1, GuiDrawingSupport746.X(this.O, Math.max(1, this.d - var14 - 4), var16), this.D + var14, this.g + (this.w - var16.b()) / 2, var11, var16);
         } finally {
            var1.method_44380();
         }
      }

      if (this.M && this.q) {
         com.blacklistclient.GuiDrawingSupport601.C(var1, this.D, this.g, this.d, this.w, ClientData346.V);
      }
   }

   private void v(class_332 var1, double var2, double var4) {
      var1.method_51448().pushMatrix();

      try {
         var1.method_51448().translate(this.D + this.d / 2.0F, this.g + this.w / 2.0F);
         float var6 = (float)(1.0 + 0.018 * var2 - 0.025 * var4);
         var1.method_51448().scale(var6, var6);
         var1.method_51448().translate(-this.D - this.d / 2.0F, -this.g - this.w / 2.0F);
         com.blacklistclient.GuiDrawingSupport601.B(var1, this.D, this.g, this.d, this.w, 2, AwtGeometrySupport329.R(AwtGeometrySupport329.W(-2144326101, -1337177788, var2), this.Q));
         int var7 = AwtGeometrySupport329.R(this.N ? -1711656 : -6711922, this.Q);
         int var8 = this.n.isEmpty() ? 7 : 22;
         if (!this.n.isEmpty()) {
            GuiDrawingSupport554.N(var1, GuiDrawingSupport554.n(this.n), this.D + 6, this.g + (this.w - 10) / 2, 10, var7);
         }

         GuiDrawingSupport746.G(var1, GuiDrawingSupport746.J(this.O, this.d - var8 - 6), this.D + var8 + (int)Math.round(var2 * 2.0), this.g + (this.w - 9) / 2, var7);
         if (this.M && this.q) {
            com.blacklistclient.GuiDrawingSupport601.l(var1, this.D, this.g, this.d, this.w, AwtGeometrySupport329.R(-1711656, this.Q));
         }
      } finally {
         var1.method_51448().popMatrix();
      }
   }

   @Override
   public boolean click(double var1, double var3, int var5) {
      if (this.N && var5 == 0 && this.contains(var1, var3)) {
         this.K = System.nanoTime() + 110000000L;
         if (this.j) {
            this.G = System.nanoTime();
            this.H = (float)var1;
            this.C = (float)var3;
         }

         MinecraftClientSupport282.b(this.X);
         if (this.Y != null && var1 >= this.D + this.d - 38) {
            this.Y.run();
         } else {
            this.f.run();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int var1) {
      if (this.I && this.M && this.N && (var1 == 257 || var1 == 32)) {
         this.K = System.nanoTime() + 110000000L;
         MinecraftClientSupport282.b(this.X);
         if (this.j && var1 == 32 && this.Y != null) {
            this.Y.run();
         } else {
            this.f.run();
         }

         return true;
      } else {
         return false;
      }
   }
}
