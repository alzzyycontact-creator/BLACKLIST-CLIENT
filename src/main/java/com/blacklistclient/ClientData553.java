package com.blacklistclient;

public record ClientData553(int zenith, int horizon) {
   public static ClientData553 of(String var0, int var1, float var2) {
      return switch (var0) {
         case "Theme" -> new ClientData553(AwtGeometrySupport329.W(-16315882, ClientData346.a, 0.16), AwtGeometrySupport329.W(-15263703, ClientData346.f, 0.48));
         case "Sunset" -> new ClientData553(-14609097, -3245717);
         case "Ocean" -> new ClientData553(-16378327, -12349780);
         case "Purple" -> new ClientData553(-15725786, -8955221);
         case "Red" -> new ClientData553(-14678256, -5486497);
         case "Black" -> new ClientData553(-16645368, -15460316);
         case "Rainbow" -> new ClientData553(AwtGeometrySupport329.X(var2, 0.65F, 0.13F), AwtGeometrySupport329.X(var2, 0.42F, 0.58F));
         case "Custom" -> new ClientData553(AwtGeometrySupport329.W(-16579055, var1 | 0xFF000000, 0.2), var1 | 0xFF000000);
         default -> new ClientData553(-16446431, -12758401);
      };
   }
}
