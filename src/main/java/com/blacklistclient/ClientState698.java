package com.blacklistclient;

public enum ClientState698 {
   t("nebula", "BlackList Nebula"),
   W("golden-hour", "Golden Hour"),
   P("midnight", "Midnight");

   public final String X;
   public final String G;

   ClientState698(String var3, String var4) {
      this.X = var3;
      this.G = var4;
   }

   public static ClientState698 S(String var0) {
      for (ClientState698 var4 : values()) {
         if (var4.X.equals(var0)) {
            return var4;
         }
      }

      return t;
   }
}
