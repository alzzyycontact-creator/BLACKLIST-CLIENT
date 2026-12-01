package com.blacklistclient;

public final class MenuRecoverySmoke {
   private static void check(boolean ok, String message) {
      if (!ok) throw new AssertionError(message);
   }

   public static void main(String[] args) {
      wo intro = new wo();
      long start = 1_000_000_000L;
      intro.n(start);
      check(intro.c(start, true) == 0, "intro starts with an empty title");
      intro.a(start);
      long complete = start + (wo.M + wo.H + wo.G + 1L) * 1_000_000L;
      check(intro.c(complete, true) == c9.w.length(), "all letters are revealed");
      check(intro.q$asboolean(complete, true), "intro finishes within its bounded duration");
      check(wo.M + wo.H + wo.G < 2000, "intro must not outlive vanilla reload fade");
      check(intro.q$asboolean(start, false), "reduced motion never holds loading");
      check(c9.t == (c9.w.length() + 1) * 96 + 256, "atlas dimensions follow title length");
      check(!new wo().q$asboolean(start + 99_000_000_000L, true), "never claim resources are ready before the ready signal");
      for (String prefix : new String[]{"BL-", "BLACKLIST-", "LARPCLIENT-", "LARP-", ""}) {
         check(ProfileShareCode.normalize(prefix + "3838933938").equals("BL-3838933938"), "decimal ID alias");
         check(ProfileShareCode.normalize(prefix + "1234abcd5678ef90").equals("BL-1234ABCD5678EF90"), "hex ID alias");
      }
      for (String value : new String[]{"BL-../secret", "BL-%2F", "BL-", "BL-ABC", "BL-1?token=2", "BL-1/2", "BL-" + "1".repeat(21)}) {
         try {
            ProfileShareCode.normalize(value);
            throw new AssertionError("invalid identifier accepted: " + value);
         } catch (IllegalArgumentException expected) { }
      }
      for (int[] viewport : new int[][]{{640, 360}, {400, 240}, {1200, 700}}) {
         double scale = 40;
         qg toy = new qg(viewport[0] / 2.0, viewport[1] / 2.0, 0);
         toy.z(viewport[0] / 2.0, viewport[1] / 2.0, scale);
         for (int frame = 0; frame < 1200; frame++) {
            if (frame < 600) toy.W((frame / 100 % 2 == 0 ? -1 : 1) * 10000, (frame / 150 % 2 == 0 ? -1 : 1) * 10000);
            if (frame == 600) check(toy.p(), "release after grabbing");
            toy.V(1.0 / 60.0, scale, viewport[1] - 8, viewport[0], viewport[0] / 2.0, 0, 0, 0, frame);
            for (double[] point : toy.X$asArraydouble(scale)) {
               check(Double.isFinite(point[0]) && Double.isFinite(point[1]), "finite physics");
               check(point[0] >= -0.001 && point[0] <= viewport[0] + 0.001, "character must stay inside horizontal edges");
               check(point[1] >= -0.001 && point[1] <= viewport[1] + 0.001, "character must stay inside vertical edges");
            }
         }
      }
      System.out.println("PASS: startup timing, config aliases and bounded drag/throw physics");
   }
}
