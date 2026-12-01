package com.blacklistclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ClientState419 {
   public static final int E = 45;
   public static final int j = 32;

   private ClientState419() {
   }

   public static ClientState419.a l(String var0) {
      String var1 = w(var0);
      if (var1.startsWith("orders (page")) {
         return ClientState419.a.f;
      }

      if (!var1.startsWith("orders ->")) {
         return ClientState419.a.b;
      }

      String var2 = var1.substring("orders ->".length()).trim();

      return switch (var2) {
         case "your orders" -> ClientState419.a.i;
         case "edit order" -> ClientState419.a.V;
         case "collect items" -> ClientState419.a.k;
         default -> ClientState419.a.b;
      };
   }

   public static ClientState419.w N(String var0, String var1) {
      String var2 = w(var1);
      if (var2.equals("sell") || var2.contains("sell") || "minecraft:emerald".equals(var0)) {
         return ClientState419.w.h;
      } else if ("minecraft:chest".equals(var0) && var2.equals("your orders")) {
         return ClientState419.w.W;
      } else if ("minecraft:chest".equals(var0) && var2.equals("collect")) {
         return ClientState419.w.c;
      } else if ("minecraft:dropper".equals(var0) && var2.equals("drop")) {
         return ClientState419.w.A;
      } else {
         return "minecraft:arrow".equals(var0) && var2.equals("next page") ? ClientState419.w.t : ClientState419.w.v;
      }
   }

   public static boolean k(String var0, String var1, List<String> var2) {
      if (!var0.equals(var1)) {
         return false;
      }

      for (String var4 : var2) {
         if (w(var4).endsWith("delivered")) {
            return true;
         }
      }

      return false;
   }

   public static String X(String var0) {
      String var1 = var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
      if (var1.isEmpty()) {
         return "";
      } else if (!var1.matches("([a-z0-9_.-]+:)?[a-z0-9_./-]+")) {
         return "";
      } else {
         return var1.contains(":") ? var1 : "minecraft:" + var1;
      }
   }

   public static List<ClientState419.f> J(ClientState419.f var0, ClientState419.f var1) {
      int var2 = Math.abs(var0.x() - var1.x());
      int var3 = Math.abs(var0.y() - var1.y());
      int var4 = Math.abs(var0.z() - var1.z());
      if (var2 < 32 && var3 < 32 && var4 < 32) {
         int var5 = Integer.signum(var1.x() - var0.x());
         int var6 = Integer.signum(var1.y() - var0.y());
         int var7 = Integer.signum(var1.z() - var0.z());
         ArrayList<com.blacklistclient.ClientState419.f> var8 = new ArrayList<>((var2 + 1) * (var3 + 1) * (var4 + 1));

         for (int var9 = 0; var9 <= var3; var9++) {
            for (int var10 = 0; var10 <= var2; var10++) {
               for (int var11 = 0; var11 <= var4; var11++) {
                  var8.add(new ClientState419.f(var0.x() + var5 * var10, var0.y() + var6 * var9, var0.z() + var7 * var11));
               }
            }
         }

         return List.copyOf(var8);
      } else {
         return List.of();
      }
   }

   public static String w(String var0) {
      return var0 == null ? "" : var0.replaceAll("§.", "").trim().toLowerCase(Locale.ROOT);
   }

   public enum a {
      f,
      i,
      V,
      k,
      b;
   }

   public record f(int x, int y, int z) {
   }

   public enum w {
      W,
      c,
      A,
      t,
      h,
      v;
   }
}
