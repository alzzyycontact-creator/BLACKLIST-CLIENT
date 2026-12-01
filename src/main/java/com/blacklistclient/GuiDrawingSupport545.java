package com.blacklistclient;

import com.blacklistclient.module.GUIAnimationModule;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.lwjgl.glfw.GLFW;

public final class GuiDrawingSupport545 extends GuiDrawingSupport533 {
   public String h = "";
   private final String o;
   private final int V;
   private boolean Q;
   private final ClientState615 L = new ClientState615(0.0);
   private final ClientSupport263 i = new ClientSupport263();
   private final Consumer<String> K;
   private Runnable O;
   private Function<String, List<String>> e;
   private List<String> T = List.of();
   private String k;
   private int t;
   private boolean A;
   private boolean S;
   public String R = "";
   public int H = -1;

   public GuiDrawingSupport545 d() {
      this.S = true;
      return this;
   }

   public String e() {
      return this.S ? "*".repeat(this.h.codePointCount(0, this.h.length())) : this.h;
   }

   public GuiDrawingSupport545 G(Function<String, List<String>> var1) {
      this.e = var1;
      this.k = null;
      return this;
   }

   public String J() {
      if (!this.S && this.e != null && !this.h.isBlank()) {
         if (!this.h.equals(this.k)) {
            this.k = this.h;
            this.t = 0;
            this.A = false;
            this.T = this.e.apply(this.h).stream().filter(var1 -> var1.length() <= this.V).filter(var1 -> !var1.equalsIgnoreCase(this.h)).limit(6L).toList();
         }

         return !this.A && !this.T.isEmpty() ? this.T.get(this.t) : "";
      } else {
         return "";
      }
   }

   public boolean T$asboolean() {
      if (!this.M) {
         return false;
      }

      String var1 = this.J();
      if (var1.isEmpty()) {
         return false;
      }

      this.h = var1;
      this.Q = false;
      this.t();
      this.A = true;
      this.k = this.h;
      return true;
   }

   private void t() {
      this.k = null;
      this.A = false;
      this.K.accept(this.h);
   }

   private boolean j(int var1) {
      if (var1 == 262) {
         return this.T$asboolean();
      }

      if ((var1 == 264 || var1 == 265 || var1 == 256) && !this.J().isEmpty()) {
         if (var1 == 256) {
            this.A = true;
         } else {
            this.t = Math.floorMod(this.t + (var1 == 265 ? -1 : 1), this.T.size());
         }

         return true;
      } else {
         return false;
      }
   }

   public void T$asvoid() {
      this.Q = true;
   }

   public GuiDrawingSupport545 T(Runnable var1) {
      this.O = var1;
      return this;
   }

   public GuiDrawingSupport545(String var1, Consumer<String> var2) {
      this(var1, var2, 64);
   }

   public GuiDrawingSupport545(String var1, Consumer<String> var2, int var3) {
      this.V = var3;
      this.o = var1;
      this.K = var2;
   }

   @Override
   public void render(class_332 var1, int var2, int var3) {
      double var4 = this.L.a(this.M ? 1.0 : 0.0, 180);
      if (this.H < 0) {
         GuiDrawingSupport601.x(var1, this.D, this.g, this.d, this.w, var4);
      } else {
         GuiDrawingSupport601.j(var1, this.D, this.g, this.d, this.w, this.H, var4);
      }

      GUIAnimationModule var6 = GUIAnimationModule.Z();
      String var7 = this.e();
      this.i.r(var7, System.nanoTime(), !this.S && this.M && var6 != null && var6.r());
      int var8 = this.g + (this.w - 9) / 2;
      int var9 = this.R.isEmpty() ? 6 : 26;
      if (!this.R.isEmpty()) {
         GuiDrawingSupport554.N(var1, GuiDrawingSupport554.n(this.R), this.D + 9, this.g + (this.w - 12) / 2, 12, AwtGeometrySupport329.W(ClientData346.t, ClientData346.H, var4 * 0.6));
      }

      var1.method_44379(this.D + var9, this.g + 2, this.D + this.d - 6, this.g + this.w - 2);

      try {
         if (this.h.isEmpty()) {
            GuiDrawingSupport746.G(var1, GuiDrawingSupport746.J(this.o, this.d - var9 - 6), this.D + var9, var8, ClientData346.t);
         } else {
            int var10 = GuiDrawingSupport746.r(var7);
            int var11 = this.D + var9 - Math.max(0, var10 + (this.M ? GuiDrawingSupport746.r("_") : 0) - (this.d - var9 - 6));
            if (!this.i.q()) {
               GuiDrawingSupport746.G(var1, var7, var11, var8, ClientData346.H);
            } else {
               int var12 = 0;

               while (var12 < var7.length()) {
                  int var13 = var7.codePointAt(var12);
                  String var14 = new String(Character.toChars(var13));
                  int var15 = var11 + GuiDrawingSupport746.r(var7.substring(0, var12));
                  if (var15 + GuiDrawingSupport746.r(var14) >= this.D + var9 && var15 < this.D + this.d - 6) {
                     var1.method_51448().pushMatrix();
                     var1.method_51448().translate(0.0F, (float)this.i.j(var12));

                     try {
                        GuiDrawingSupport746.G(var1, var14, var15, var8, this.i.d(ClientData346.H, var12));
                     } finally {
                        var1.method_51448().popMatrix();
                     }
                  }

                  var12 += Character.charCount(var13);
               }
            }

            if (this.M) {
               String var24 = this.J();
               if (!var24.isEmpty()) {
                  if (var24.regionMatches(true, 0, this.h, 0, this.h.length())) {
                     GuiDrawingSupport746.G(var1, var24.substring(this.h.length()), var11 + var10, var8, AwtGeometrySupport329.R(ClientData346.PH, 0.65));
                  } else {
                     String var25 = "Tab: " + var24;
                     int var26 = GuiDrawingSupport746.C(var25, GuiDrawingSupport746.c.M);
                     if (var10 + var26 + 18 <= this.d) {
                        GuiDrawingSupport746.X(var1, var25, this.D + this.d - var26 - 6, var8, ClientData346.PH, GuiDrawingSupport746.c.M);
                     }
                  }
               }

               GuiDrawingSupport414.Z(var1, var11 + var10, var8, 1, 9, ClientData346.H);
            }
         }
      } finally {
         var1.method_44380();
      }
   }

   @Override
   public boolean click(double var1, double var3, int var5) {
      this.Q = false;
      this.M = (var5 == 0 && this.contains(var1, var3));
      return this.M;
   }

   @Override
   public boolean character(int var1) {
      if (this.M && !Character.isISOControl(var1)) {
         if (this.Q) {
            this.h = "";
            this.Q = false;
         }

         if (this.h.length() + Character.charCount(var1) > this.V) {
            return false;
         }

         this.h = this.h + new String(Character.toChars(var1));
         this.t();
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.Q);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int var1) {
      if (!this.M) {
         return false;
      }

      if (this.j(var1)) {
         return true;
      }

      if ((var1 == 257 || var1 == 335) && this.O != null) {
         this.O.run();
         return true;
      }

      class_310 var2 = class_310.method_1551();
      long var3 = var2.method_22683().method_4490();
      int var5 = GLFW.glfwGetKey(var3, 341) != 1 && GLFW.glfwGetKey(var3, 345) != 1 ? 0 : 1;
      if (var5 != 0 && var1 == 86) {
         this.v(var2.field_1774.method_1460());
      } else if (var5 != 0 && var1 == 65) {
         this.Q = true;
      } else if (var1 == 259 && !this.h.isEmpty()) {
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.Q);
         if (this.Q) {
            this.h = "";
            this.Q = false;
            this.t();
            return true;
         }

         this.h = this.h.substring(0, this.h.offsetByCodePoints(this.h.length(), -1));
         this.t();
      } else if (var1 == 256) {
         this.M = false;
      }

      return true;
   }

   public void v(String var1) {
      if (this.M && var1 != null) {
         String var2 = var1.replaceAll("[\\p{Cntrl}]", " ");
         if (this.Q) {
            this.h = "";
            this.Q = false;
         }

         int var3 = Math.min(var2.length(), Math.max(0, this.V - this.h.length()));
         if (var3 > 0 && var3 < var2.length() && Character.isHighSurrogate(var2.charAt(var3 - 1)) && Character.isLowSurrogate(var2.charAt(var3))) {
            var3--;
         }

         this.h = this.h + var2.substring(0, var3);
         this.t();
         MinecraftClientSupport282.b(MinecraftClientSupport282.d.Q);
      }
   }
}
