package com.blacklistclient;

public final class StartupOverlayLayout {
   public static final String w = "BlackList Client";
   public static final int J = 512;
   public static final int I = 96;
   public static final int j = 256;
   public static final int U = ("BlackList Client".length() + 1) * 96;
   public static final int t = U + 256;

   private StartupOverlayLayout() {
   }

   public static StartupOverlayLayout.p r(int var0, int var1) {
      int var2 = Math.max(12, Math.min(Math.min(104, var1 / 5), var0 / 3));
      int var3 = Math.max(1, Math.min(256, var0 - 32));
      int var4 = Math.max(1, var3 * 96 / 512);
      int var5 = Math.max(8, var2 / 6);
      int var6 = (var1 - var2 - var5 - var4) / 2;
      int var7 = Math.min(Math.min(var0, var1), var2 * 2);
      ClientData728.c var8 = new ClientData728.c((var0 - var2) / 2, var6, var2, var2);
      return new StartupOverlayLayout.p(var8, new ClientData728.c((var0 - var3) / 2, var6 + var2 + var5, var3, var4), new ClientData728.c((var0 - var7) / 2, var6 + (var2 - var7) / 2, var7, var7));
   }

   public record p(ClientData728.c logo, ClientData728.c title, ClientData728.c glow) {
   }
}
