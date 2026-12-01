package com.blacklistclient;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class JsonConfigurationSupport666 {
   private final JsonConfigurationSupport692 y;
   String X = "";
   int d;
   int T;
   long g;
   boolean f;
   List<JsonObject> b = List.of();
   JsonObject U;

   JsonConfigurationSupport666(JsonConfigurationSupport692 var1) {
      this.y = var1;
   }

   void I() {
      this.U = null;
   }

   void C() {
      String var1 = this.X.toLowerCase(Locale.ROOT);

      for (JsonObject var3 : this.b) {
         String var4 = JsonConfigurationSupport420.f(var3, "name", 32);
         String var5 = JsonConfigurationSupport420.f(var3, "description", 4000);
         if ((var4 + " " + var5 + " " + JsonConfigurationSupport420.f(var3, "author", 160)).toLowerCase(Locale.ROOT).contains(var1)) {
            this.y.I(var4, JsonConfigurationSupport420.f(var3, "author", 160), this.U == var3, () -> {
               this.U = var3;
               this.y.f = 0;
               this.y.build();
            });
         }
      }
   }

   void p() {
      if (this.U != null) {
         String var1 = JsonConfigurationSupport420.f(this.U, "author", 160);
         this.y.m(JsonConfigurationSupport420.f(this.U, "name", 32), var1.isBlank() ? "" : "By " + var1);
         String var2 = JsonConfigurationSupport420.f(this.U, "description", 4000);
         if (!var2.isBlank()) {
            this.y.text(var2);
         }

         ArrayList<java.lang.String> var3 = new ArrayList<>();
         String var4 = JsonConfigurationSupport420.f(this.U, "minecraftVersion", 160);
         String var5 = JsonConfigurationSupport420.f(this.U, "blacklistVersion", 160);
         if (!var4.isBlank()) {
            var3.add("Minecraft " + var4);
         }

         if (!var5.isBlank()) {
            var3.add("BlackList " + var5);
         }

         if (!var3.isEmpty()) {
            this.y.text(String.join(" · ", var3));
         }

         this.y.f("Preview import", () -> this.y.c.u(JsonConfigurationSupport680.F(this.U))).v = true;
      }
   }

   void k() {
      this.y.f = 0;
      this.U = null;
      this.f = false;
      this.b = List.of();
      this.y.y("Loading marketplace...", this.y.Jd.q.V("/api/configs?limit=30&offset=" + this.d, false).thenApply(var0 -> {
         JsonConfigurationSupport345.validate(var0);
         return (JsonObject)var0;
      }), var1 -> {
         this.b = JsonConfigurationSupport345.validate(var1).items();
         this.T = var1.get("total").getAsInt();
         this.f = true;
         this.y.JK = "Search filters this loaded page (" + this.b.size() + " of " + this.T + ").";
      });
   }

   void e() {
      if (this.g != 0L && System.currentTimeMillis() >= this.g && this.y.f()) {
         this.g = 0L;
         this.y.F();
      }
   }
}
