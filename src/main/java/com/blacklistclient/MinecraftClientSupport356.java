package com.blacklistclient;

import com.blacklistclient.module.CustomSkyModule;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_276;
import net.minecraft.class_310;

public final class MinecraftClientSupport356 implements AutoCloseable {
   private static MinecraftClientSupport356 j;
   private static final Set<String> g = new HashSet<>();
   private static int E = -1;
   private static boolean f;
   private final ClientSupport417 F = new ClientSupport417();
   private final Map<String, ClientContract413> M = new HashMap<>();
   private ClientContract413 t;
   private String h;
   private int q = -1;
   private double y = Double.NaN;

   public MinecraftClientSupport356() {
      j = this;
   }

   public static boolean Y(String var0) {
      return f || E != RenderPipelineSupport686.g || !g.contains(var0);
   }

   public static boolean P() {
      return Y("Nebula");
   }

   public static void R() {
      f = true;
   }

   public static void m() {
      if (f || E != RenderPipelineSupport686.g) {
         g.clear();
         E = RenderPipelineSupport686.g;
         f = false;
         if (j != null) {
            j.x();
         }
      }

      CustomSkyModule var0 = CustomSkyModule.M$asCustomSkyModule();
      if (j != null && (var0 == null || !var0.isOperational() || class_310.method_1551().field_1687 == null) && j.t != null) {
         j.close();
         ClientLog.G("Sky", "Sky renderer disabled; GPU resources released");
      }
   }

   public boolean J(class_276 var1, CustomSkyModule var2) {
      if (!Y(var2.V$asString())) {
         return false;
      }

      long var3 = ClientSupport277.X();

      try {
         if (this.q != RenderPipelineSupport686.g) {
            this.x();
         }

         if (!var2.V$asString().equals(this.h)) {
            if (this.t != null) {
               this.t.close();
            }

            this.y = Double.NaN;
            this.h = var2.V$asString();
            this.t = this.M.computeIfAbsent(this.h, var0 -> {
               return switch (var0) {
                  case "Ocean" -> new BinaryBufferSupport474();
                  case "Israel Flag" -> new BinaryBufferSupport448();
                  default -> new BinaryBufferSupport455();
               };
            });
            ClientLog.G("Sky", "Sky mode switched: {}; resource generation={}", this.h, this.q);
         }

         double var5 = ClientSupport628.x();
         this.F.t = Double.isNaN(this.y) ? 0.0 : Math.clamp(var5 - this.y, 0.0, 0.1);
         this.y = var5;
         this.F.X = var1;
         this.F.w = var2;
         this.t.render(this.F);
         return true;
      } catch (RuntimeException | IOException var11) {
         g.add(var2.V$asString());
         E = RenderPipelineSupport686.g;
         this.close();
         ClientLog.u("Sky", var2.V$asString() + " failed; using vanilla sky until F3+T or disable/enable; generation=" + this.q, var11);
         return false;
      } finally {
         this.F.X = null;
         this.F.w = null;
         ClientSupport277.w("Sky", var3);
      }
   }

   private void x() {
      for (ClientContract413 var2 : this.M.values()) {
         var2.reload();
      }

      this.F.z.close();
      this.q = RenderPipelineSupport686.g;
      this.y = Double.NaN;
   }

   @Override
   public void close() {
      for (ClientContract413 var2 : this.M.values()) {
         var2.close();
      }

      this.t = null;
      this.F.z.close();
      this.h = null;
      this.y = Double.NaN;
   }
}
