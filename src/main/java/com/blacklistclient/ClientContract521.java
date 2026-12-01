package com.blacklistclient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class ClientContract521 {
   public static final String w = "no standing spot within reach";
   public static final String Y = "keep walking";
   public static final double b = 1.62;
   public static final int z = 6;
   public static final int t = 8;
   public static final int W = 3000;
   public static final int e = 3;
   static final int E = 3;
   static final int R = 600;
   public static final int J = 8;
   static final double I = 1.2;
   private static final int r = 256;
   private static final double[] p = new double[]{-0.35, 0.0, 0.35};
   static final int o = 24;
   static final double j = 0.05;
   public static final int d = 3;

   private ClientContract521() {
   }

   public static int b(ClientContract521.i var0, ClientContract521.i var1) {
      int var2 = Math.abs(var1.x() - var0.x());
      int var3 = Math.abs(var1.y() - var0.y());
      int var4 = Math.abs(var1.z() - var0.z());
      if (var2 + var3 + var4 == 1) {
         return 0;
      }

      int var5 = Math.max(var2, Math.max(var3, var4));
      return var5 <= 1 ? 1 : var5 + 1;
   }

   public static int b(List<ClientContract521.i> var0, Predicate<ClientContract521.i> var1) {
      int var2 = Integer.MAX_VALUE;

      for (ClientContract521.i var4 : var0) {
         if (var4.y() < var2 && var1.test(var4)) {
            var2 = var4.y();
         }
      }

      return var2;
   }

   static boolean N(ClientContract393.s var0, ClientContract521.i var1) {
      return var0.loaded(var1.x(), var1.y() + 1, var1.z()) && !var0.open(var1.x(), var1.y() + 1, var1.z());
   }

   public static double j(int var0, int var1, int var2, ClientContract521.i var3) {
      double var4 = var3.x() - var0;
      double var6 = var3.y() + 0.5 - (var1 + 1.62);
      double var8 = var3.z() - var2;
      return var4 * var4 + var6 * var6 + var8 * var8;
   }

   public static List<ClientContract521.i> k(List<ClientContract521.i> var0, int var1, int var2, int var3, int var4, double var5) {
      ArrayList<com.blacklistclient.ClientContract521.i> var7 = new ArrayList<>();
      double var8 = var5 * var5;

      for (ClientContract521.i var11 : var0) {
         if (var11.y() == var1 && j(var2, var3, var4, var11) <= var8) {
            var7.add(var11);
         }
      }

      var7.sort(Comparator.<ClientContract521.i>comparingDouble(var3x -> -j(var2, var3, var4, var3x)).thenComparingInt(ClientContract521.i::x).thenComparingInt(ClientContract521.i::z));
      return var7;
   }

   public static boolean K(ClientContract521.i var0, int var1, int var2, int var3) {
      return var0.x() == var1 && var0.z() == var3 && (var0.y() == var2 || var0.y() == var2 + 1);
   }

   public static ClientContract521.g C(
      ClientContract393.s var0,
      List<ClientContract521.i> var1,
      Set<Integer> var2,
      int var3,
      int var4,
      int var5,
      double var6,
      BuilderTraversalLayout.o var8,
      Predicate<ClientContract521.i> var9,
      ClientContract521.Type_b var10,
      ClientContract521.Type_b var11,
      int var12
   ) {
      return r(var0, var1, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12, true, Set.of(), null);
   }

   public static ClientContract521.g J(
      ClientContract393.s var0,
      List<ClientContract521.i> var1,
      Set<Integer> var2,
      int var3,
      int var4,
      int var5,
      double var6,
      BuilderTraversalLayout.o var8,
      Predicate<ClientContract521.i> var9,
      ClientContract521.Type_b var10,
      ClientContract521.Type_b var11,
      int var12,
      boolean var13,
      Set<Long> var14
   ) {
      return r(var0, var1, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12, var13, var14, null);
   }

   public static ClientContract521.g r(
      ClientContract393.s var0,
      List<ClientContract521.i> var1,
      Set<Integer> var2,
      int var3,
      int var4,
      int var5,
      double var6,
      BuilderTraversalLayout.o var8,
      Predicate<ClientContract521.i> var9,
      ClientContract521.Type_b var10,
      ClientContract521.Type_b var11,
      int var12,
      boolean var13,
      Set<Long> var14,
      ClientContract521.i var15
   ) {
      return O(var0, var1, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12, var13, var14, var15, true);
   }

   public static ClientContract521.g O(
      ClientContract393.s var0,
      List<ClientContract521.i> var1,
      Set<Integer> var2,
      int var3,
      int var4,
      int var5,
      double var6,
      BuilderTraversalLayout.o var8,
      Predicate<ClientContract521.i> var9,
      ClientContract521.Type_b var10,
      ClientContract521.Type_b var11,
      int var12,
      boolean var13,
      Set<Long> var14,
      ClientContract521.i var15,
      boolean var16
   ) {
      int var17 = b(var1, var9);
      if (var17 == Integer.MAX_VALUE) {
         return ClientContract521.g.none(var1.isEmpty() ? null : "nothing to place the blocks against", var1);
      }

      ArrayList<com.blacklistclient.ClientContract521.i> var18 = new ArrayList<>();
      int var19 = 0;

      for (ClientContract521.i var21 : var1) {
         if (var21.y() == var17) {
            var19++;
            if (var9.test(var21) && N(var0, var21)) {
               var18.add(var21);
            }
         }
      }

      if (!var18.isEmpty() && var18.size() < var19) {
         ClientContract521.g var33 = O(var0, var18, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12, var13, var14, var15, var16);
         if (var33.place() != null || var16 && (var33.walk() || "keep walking".equals(var33.reason()))) {
            return var33;
         }
      }

      Boolean var34 = null;
      int var35 = 0;
      List<com.blacklistclient.ClientContract521.i> var22 = k(var1, var17, var3, var4, var5, var6);
      Comparator<ClientContract521.i> var23 = Comparator.comparing(var1x -> !N(var0, var1x));
      if (var15 != null) {
         var23 = var23.thenComparingInt(var1x -> b(var15, var1x));
      }

      var22.sort(var23);
      HashSet<java.lang.Long> var24 = new HashSet<>();

      for (ClientContract521.i var26 : var1) {
         var24.add(ClientContract393.M(var26.x(), var26.y(), var26.z()));
      }

      for (ClientContract521.i var38 : var22) {
         if (!K(var38, var3, var4, var5) && var9.test(var38) && (!var2.contains(var38.id()) || !var8.containsColumn(var3, var5))) {
            if (var35++ < var12) {
               if (!var10.V(var38, var3, var4, var5)) {
                  continue;
               }

               if (var38.y() >= var4 && var38.y() <= var4 + 2) {
                  if (var34 == null) {
                     var34 = p(var0, var3, var4, var5, var8);
                  }

                  if (var34 && !p(p(var0, var38), var3, var4, var5, var8)) {
                     var2.add(var38.id());
                     continue;
                  }
               }

               ClientContract521.i var43 = A(var0, var1, var38, var3, var4, var5, var9, var10, var8, var34);
               if (var43 != null) {
                  return ClientContract521.g.placing(var43);
               }

               if (var16 && var15 != null && b(var15, var38) > 3) {
                  ArrayList<com.blacklistclient.ClientContract521.i> var44 = new ArrayList<>();

                  for (ClientContract521.i var50 : var1) {
                     if (var50.y() == var17 && b(var15, var50) <= 3 && var9.test(var50)) {
                        var44.add(var50);
                     }
                  }

                  if (!var44.isEmpty()) {
                     if (!var13) {
                        return ClientContract521.g.none("keep walking", List.of());
                     }

                     var44.sort(Comparator.<ClientContract521.i>comparingInt(var1x -> b(var15, var1x)).thenComparingDouble(var3x -> j(var3, var4, var5, var3x)));
                     List<com.blacklistclient.ClientContract521.i> var47 = var44.subList(0, Math.min(6, var44.size()));
                     HashSet<java.lang.Long> var51 = new HashSet<>();

                     for (ClientContract521.i var55 : var47) {
                        var51.addAll(E(var0, var55, var6, var8, var2.contains(var55.id()), var11, var24));
                     }

                     var51.remove(ClientContract393.M(var3, var4, var5));
                     var51.removeAll(var14);
                     if (!var51.isEmpty()) {
                        return ClientContract521.g.walking(var51, (ClientContract521.i)var47.getFirst(), new ArrayList<>(var47));
                     }
                  }
               }

               return ClientContract521.g.placing(var38);
            }
            break;
         }
      }

      if (!var13) {
         return ClientContract521.g.none("keep walking", List.of());
      }

      ArrayList<com.blacklistclient.ClientContract521.i> var37 = new ArrayList<>();

      for (ClientContract521.i var27 : var1) {
         if (var27.y() == var17 && var9.test(var27)) {
            var37.add(var27);
         }
      }

      Comparator<ClientContract521.i> var40 = Comparator.comparing(var1x -> !N(var0, var1x));
      if (var15 != null) {
         var40 = var40.thenComparingInt(var1x -> b(var15, var1x));
      }

      var37.sort(var40.thenComparingDouble(var3x -> j(var3, var4, var5, var3x)));
      List<com.blacklistclient.ClientContract521.i> var41 = var37.subList(0, Math.min(6, var37.size()));
      HashSet<java.lang.Long> var28 = new HashSet<>();

      for (ClientContract521.i var30 : var41) {
         var28.addAll(E(var0, var30, var6, var8, var2.contains(var30.id()), var11, var24));
      }

      var28.remove(ClientContract393.M(var3, var4, var5));
      var28.removeAll(var14);
      List<com.blacklistclient.ClientContract521.i> var45 = var41;

      for (byte var48 = 6; var28.isEmpty() && var16 && var48 < Math.min(var37.size(), 48); var48 += 6) {
         var41 = var37.subList(var48, Math.min(var48 + 6, var37.size()));

         for (ClientContract521.i var32 : var41) {
            var28.addAll(E(var0, var32, var6, var8, var2.contains(var32.id()), var11, var24));
         }

         var28.remove(ClientContract393.M(var3, var4, var5));
         var28.removeAll(var14);
      }

      if (var28.isEmpty()) {
         var41 = var45;
         byte var49 = 1;

         for (ClientContract521.i var54 : var41) {
            if (!var2.contains(var54.id())) {
               var49 = 0;
            }
         }

         return ClientContract521.g.none(var49 != 0 ? "it would wall you in, and no spot outside reaches it" : "no standing spot within reach", new ArrayList<>(var41));
      } else {
         return ClientContract521.g.walking(var28, (ClientContract521.i)var41.getFirst(), new ArrayList<>(var41));
      }
   }

   static ClientContract521.i A(ClientContract393.s var0, List<ClientContract521.i> var1, ClientContract521.i var2, int var3, int var4, int var5, Predicate<ClientContract521.i> var6, ClientContract521.Type_b var7, BuilderTraversalLayout.o var8, Boolean var9) {
      int[][] var10 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

      for (int[] var14 : var10) {
         int var15 = var2.x() + var14[0];
         int var16 = var2.z() + var14[1];
         ClientContract521.i var17 = null;

         for (ClientContract521.i var19 : var1) {
            if (var19.x() == var15 && var19.y() == var2.y() && var19.z() == var16) {
               var17 = var19;
               break;
            }
         }

         if (var17 != null && !K(var17, var3, var4, var5) && var6.test(var17)) {
            int var25 = 1;
            if (var0.loaded(var15, var2.y() + 1, var16) && !var0.open(var15, var2.y() + 1, var16)) {
               var25++;
            }

            for (int[] var22 : var10) {
               int var23 = var15 + var22[0];
               int var24 = var16 + var22[1];
               if ((var23 != var2.x() || var24 != var2.z()) && var0.loaded(var23, var2.y(), var24) && !var0.open(var23, var2.y(), var24)) {
                  var25++;
               }
            }

            if (var25 >= 2
               && var7.V(var17, var3, var4, var5)
               && (
                  var17.y() < var4
                     || var17.y() > var4 + 2
                     || (var9 == null ? !p(var0, var3, var4, var5, var8) : !var9)
                     || p(p(var0, var17), var3, var4, var5, var8)
               )) {
               return var17;
            }
         }
      }

      return null;
   }

   public static Set<Long> E(ClientContract393.s var0, ClientContract521.i var1, double var2, BuilderTraversalLayout.o var4, boolean var5, ClientContract521.Type_b var6, Set<Long> var7) {
      HashSet<java.lang.Long> var8 = new HashSet<>();
      int var9 = (int)Math.ceil(var2);
      double var10 = (var2 - 0.3) * (var2 - 0.3);

      for (int var12 = -var9 - 1; var12 <= 1; var12++) {
         for (int var13 = -var9; var13 <= var9; var13++) {
            for (int var14 = -var9; var14 <= var9; var14++) {
               int var15 = var1.x() + var13;
               int var16 = var1.y() + var12;
               int var17 = var1.z() + var14;
               if (!K(var1, var15, var16, var17)
                  && !(j(var15, var16, var17, var1) > var10)
                  && (!var5 || !var4.containsColumn(var15, var17))
                  && var0.loaded(var15, var16, var17)
                  && var0.floor(var15, var16 - 1, var17)
                  && var0.open(var15, var16, var17)
                  && var0.open(var15, var16 + 1, var17)
                  && !var7.contains(ClientContract393.M(var15, var16, var17))
                  && !var7.contains(ClientContract393.M(var15, var16 + 1, var17))
                  && var6.V(var1, var15, var16, var17)) {
                  var8.add(ClientContract393.M(var15, var16, var17));
               }
            }
         }
      }

      return var8.isEmpty() && !var7.isEmpty() && var1.y() < var4.maxY() ? E(var0, var1, var2, var4, var5, var6, Set.of()) : var8;
   }

   public static ClientContract521.Type_e k(
      ClientContract393.s var0, List<ClientContract521.i> var1, int var2, int var3, int var4, double var5, int var7, ClientContract521.l var8, ClientContract521.Type_b var9, Set<Long> var10, int var11
   ) {
      return q(var0, var1, var1, var2, var3, var4, var5, var7, var8, var9, var10, var11);
   }

   public static ClientContract521.Type_e q(
      ClientContract393.s var0, List<ClientContract521.i> var1, List<ClientContract521.i> var2, int var3, int var4, int var5, double var6, int var8, ClientContract521.l var9, ClientContract521.Type_b var10, Set<Long> var11, int var12
   ) {
      ClientContract521.Type_e var13 = Q(var0, var1, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12, false, var4 + 1);
      return var13 != null ? var13 : Q(var0, var1, var2, var3, var4, var5, var6, var8, var9, var10, var11, var12, true, var4 + 1);
   }

   private static ClientContract521.Type_e Q(
      ClientContract393.s var0,
      List<ClientContract521.i> var1,
      List<ClientContract521.i> var2,
      int var3,
      int var4,
      int var5,
      double var6,
      int var8,
      ClientContract521.l var9,
      ClientContract521.Type_b var10,
      Set<Long> var11,
      int var12,
      boolean var13,
      int var14
   ) {
      ClientContract521.Type_e var15 = null;
      double var16 = -1.0;
      int var18 = Integer.MAX_VALUE;
      int var19 = 0;
      HashSet<java.lang.Long> var20 = new HashSet<>();
      int var21 = (int)Math.floor(var6);

      for (ClientContract521.i var23 : var1) {
         for (int var24 = -var21; var24 <= var21; var24++) {
            for (int var25 = -var21; var25 <= var21; var25++) {
               int var26 = var23.x() + var24;
               int var27 = var23.z() + var25;
               long var28 = ClientContract393.M(var26, 0, var27);
               if (!(var24 * var24 + var25 * var25 > var6 * var6) && !var11.contains(var28) && var20.add(var28)) {
                  int var30 = Integer.MIN_VALUE;

                  for (int var31 = Math.min(var23.y(), var14); var31 >= var23.y() - var8 - 3; var31--) {
                     if (var0.loaded(var26, var31, var27)
                        && var0.floor(var26, var31 - 1, var27)
                        && var0.open(var26, var31, var27)
                        && var0.open(var26, var31 + 1, var27)) {
                        var30 = var31;
                        break;
                     }
                  }

                  if (var30 != Integer.MIN_VALUE && !var9.G(var26, var30, var27) && !var9.G(var26, var30 + 1, var27)) {
                     int var42 = Math.max(1, var23.y() - var30 - 2);
                     int var32 = Math.min(var8, var23.y() - var30 + 1);

                     for (int var33 = var42; var33 <= var32 && Y(var0, var26, var30, var27, var33, var9, var13 ? var23.y() : Integer.MAX_VALUE); var33++) {
                        if (var19++ >= var12) {
                           return var15;
                        }

                        if (var10.V(var23, var26, var30 + var33, var27)) {
                           ArrayList<com.blacklistclient.ClientContract521.i> var34 = new ArrayList<>();

                           for (ClientContract521.i var36 : var1) {
                              if (var36 == var23 || var10.V(var36, var26, var30 + var33, var27)) {
                                 var34.add(var36);
                              }
                           }

                           var19 += var1.size() - 1;
                           int var43 = 0;
                           double var44 = var6 * var6;

                           for (ClientContract521.i var39 : var2) {
                              if (j(var26, var30 + var33, var27, var39) <= var44) {
                                 var43++;
                              }
                           }

                           double var45 = (double)(var34.size() * 2 + var43) / (var33 + 3);
                           int var40 = Math.abs(var26 - var3) + Math.abs(var27 - var5) + Math.abs(var30 - var4);
                           int var41 = Math.abs(var45 - var16) < 1.0E-9 ? 1 : 0;
                           if (var45 > var16 && var41 == 0 || var41 != 0 && (var33 < var15.height() || var33 == var15.height() && var40 < var18)) {
                              var15 = new ClientContract521.Type_e(var26, var30, var27, var33, var34);
                              var16 = var45;
                              var18 = var40;
                           }
                           break;
                        }
                     }
                  }
               }
            }
         }
      }

      return var15;
   }

   public static int m(ClientContract393.s var0, List<ClientContract521.i> var1, ClientContract521.Type_e var2, int var3, int var4, ClientContract521.l var5, ClientContract521.Type_b var6) {
      int var7 = Math.min(var3, var2.height() + Math.min(2, var4));

      for (int var8 = var2.height() + 1; var8 <= var7; var8++) {
         for (int var9 = var2.topY(); var9 <= var2.ground() + var8 + 1; var9++) {
            if (!var0.loaded(var2.x(), var9, var2.z()) || !var0.open(var2.x(), var9, var2.z()) || var5.G(var2.x(), var9, var2.z())) {
               return 0;
            }
         }

         for (ClientContract521.i var10 : var1) {
            if (var6.V(var10, var2.x(), var2.ground() + var8, var2.z())) {
               return var8;
            }
         }
      }

      return 0;
   }

   public static int[] l(ClientContract393.s var0, List<ClientContract521.i> var1, int var2, int var3, int var4, int var5, double var6, ClientContract521.l var8, ClientContract521.Type_b var9) {
      return h(var0, var1, var2, var3, var4, var5, var6, var8, var9, Set.of());
   }

   public static int[] h(ClientContract393.s var0, List<ClientContract521.i> var1, int var2, int var3, int var4, int var5, double var6, ClientContract521.l var8, ClientContract521.Type_b var9, Set<Long> var10) {
      int[][] var11 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      HashSet<java.lang.Long> var12 = new HashSet<>(var10);
      var12.add(ClientContract393.M(var2, 0, var4));
      ArrayList<int[]> var13 = new ArrayList<>();
      var13.add(new int[]{var2, var4, 0, 0});
      int var14 = 0;

      for (int var15 = 1; var15 <= var5; var15++) {
         ArrayList<int[]> var16 = new ArrayList<>();

         for (int[] var18 : var13) {
            for (int[] var22 : var11) {
               int var23 = var18[0] + var22[0];
               int var24 = var18[1] + var22[1];
               if (var12.add(ClientContract393.M(var23, 0, var24)) && q(var0, var23, var3, var24, var8)) {
                  var16.add(new int[]{var23, var24, var15 == 1 ? var22[0] : var18[2], var15 == 1 ? var22[1] : var18[3]});
               }
            }
         }

         for (int[] var26 : var16) {
            for (ClientContract521.i var28 : var1) {
               if (!(j(var26[0], var3, var26[1], var28) > var6 * var6)) {
                  if (var14++ >= 600) {
                     return null;
                  }

                  if (var9.V(var28, var26[0], var3, var26[1])) {
                     return new int[]{var26[2], var26[3]};
                  }
               }
            }
         }

         var13 = var16;
      }

      return null;
   }

   static boolean q(ClientContract393.s var0, int var1, int var2, int var3, ClientContract521.l var4) {
      for (int var5 = var2; var5 <= var2 + 1; var5++) {
         if (!var0.loaded(var1, var5, var3) || !var0.open(var1, var5, var3) || var4.G(var1, var5, var3)) {
            return false;
         }
      }

      return !var0.loaded(var1, var2 - 1, var3) ? false : var0.floor(var1, var2 - 1, var3) || var0.open(var1, var2 - 1, var3) && !var4.G(var1, var2 - 1, var3);
   }

   public static ClientContract521.Type_e O(ClientContract393.s var0, Set<Long> var1, List<ClientContract521.i> var2, int var3, ClientContract521.l var4, Set<Long> var5) {
      int[][] var6 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      ClientContract521.Type_e var7 = null;
      int var8 = Integer.MAX_VALUE;

      for (long var10 : var1) {
         int var12 = ClientContract393.T(var10);
         HashSet<java.lang.Long> var13 = new HashSet<>(Set.of(ClientContract393.M(ClientContract393.x(var10), 0, ClientContract393.G(var10))));
         ArrayList<int[]> var14 = new ArrayList<>();
         var14.add(new int[]{ClientContract393.x(var10), ClientContract393.G(var10)});

         for (int var15 = 0; var15 <= 8 && !var14.isEmpty(); var15++) {
            ArrayList<int[]> var16 = new ArrayList<>();

            for (int[] var18 : var14) {
               for (int[] var22 : var6) {
                  int var23 = var18[0] + var22[0];
                  int var24 = var18[1] + var22[1];
                  if (var13.add(ClientContract393.M(var23, 0, var24))) {
                     if (var0.loaded(var23, var12 - 1, var24)
                        && var0.floor(var23, var12 - 1, var24)
                        && var0.loaded(var23, var12, var24)
                        && var0.open(var23, var12, var24)
                        && var0.open(var23, var12 + 1, var24)) {
                        var16.add(new int[]{var23, var24});
                     } else if (!var5.contains(ClientContract393.M(var23, 0, var24))) {
                        int var25 = Z(var0, var23, var12, var24, var3, var4);
                        if (var25 != Integer.MIN_VALUE) {
                           int var26 = (var12 - var25) * 4 + var15;
                           if (var26 < var8) {
                              var8 = var26;
                              var7 = new ClientContract521.Type_e(var23, var25, var24, var12 - var25, var2);
                           }
                        }
                     }
                  }
               }
            }

            var14 = var16;
         }
      }

      return var7;
   }

   public static ClientContract521.Type_e e(ClientContract393.s var0, ClientContract521.c var1, int var2, ClientContract521.l var3, List<ClientContract521.i> var4) {
      int var5 = Z(var0, var1.outX(), var1.outY(), var1.outZ(), var2, var3);
      return var5 == Integer.MIN_VALUE ? null : new ClientContract521.Type_e(var1.outX(), var5, var1.outZ(), var1.outY() - var5, var4);
   }

   private static int Z(ClientContract393.s var0, int var1, int var2, int var3, int var4, ClientContract521.l var5) {
      for (int var6 = var2 + 1; var6 >= var2 - var4; var6--) {
         if (!var0.loaded(var1, var6, var3) || !var0.open(var1, var6, var3) || var5.G(var1, var6, var3)) {
            return Integer.MIN_VALUE;
         }

         if (var6 < var2 && var0.floor(var1, var6 - 1, var3)) {
            return var6;
         }
      }

      return Integer.MIN_VALUE;
   }

   public static List<ClientContract521.c> M(ClientContract521.l var0, ClientContract521.l var1, List<ClientContract521.i> var2, BuilderTraversalLayout.o var3, double var4) {
      ArrayList<com.blacklistclient.ClientContract521.c> var6 = new ArrayList<>();
      ArrayList var7 = new ArrayList<>(var2);

      while (!var7.isEmpty()) {
         ClientContract521.i var8 = (ClientContract521.i)var7.removeFirst();
         Set<java.lang.Long> var9 = q(var0, var8, var4);
         var var10 = var9.isEmpty() ? null : o(var0, var9, var3);
         if (var10 != null) {
            ArrayList<com.blacklistclient.ClientContract521.i> var11 = new ArrayList<>(List.of(var8));
            Iterator var12 = var7.iterator();

            while (var12.hasNext()) {
               ClientContract521.i var13 = (ClientContract521.i)var12.next();
               if (q(var0, var13, var4).stream().anyMatch(var10::contains)) {
                  var11.add(var13);
                  var12.remove();
               }
            }

            ClientContract521.c var14 = U(var0, var1, var10, var11);
            if (var14 != null) {
               var6.add(var14);
            }
         }
      }

      return var6;
   }

   static Set<Long> q(ClientContract521.l var0, ClientContract521.i var1, double var2) {
      HashSet<java.lang.Long> var4 = new HashSet<>();
      if (var0.G(var1.x(), var1.y() + 1, var1.z())) {
         return var4;
      }

      int var5 = (int)Math.ceil(var2);

      for (int var6 = var1.y() - var5 - 1; var6 < var1.y(); var6++) {
         for (int var7 = var1.x() - var5; var7 <= var1.x() + var5; var7++) {
            for (int var8 = var1.z() - var5; var8 <= var1.z() + var5; var8++) {
               if (!var0.G(var7, var6 - 1, var8) && var0.G(var7, var6, var8) && var0.G(var7, var6 + 1, var8) && Z(var0, var1, var7, var6, var8, var2)) {
                  var4.add(ClientContract393.M(var7, var6, var8));
               }
            }
         }
      }

      return var4;
   }

   private static boolean Z(ClientContract521.l var0, ClientContract521.i var1, int var2, int var3, int var4, double var5) {
      double var7 = var2 + 0.5;
      double var9 = var3 + 1.62;
      double var11 = var4 + 0.5;
      double var13 = var1.y() + 1 - 0.001;

      for (double var18 : p) {
         for (double var23 : p) {
            double var25 = var1.x() + 0.5 + var18 - var7;
            double var27 = var13 - var9;
            double var29 = var1.z() + 0.5 + var23 - var11;
            double var31 = Math.sqrt(var25 * var25 + var27 * var27 + var29 * var29);
            if (!(var31 > var5) && !(var27 < Math.max(Math.abs(var25), Math.abs(var29)) * 1.2)) {
               byte var33 = 1;

               for (double var34 = 0.0; var34 < 1.0 && var33 != 0; var34 += 0.04 / var31) {
                  int var36 = (int)Math.floor(var7 + var25 * var34);
                  int var37 = (int)Math.floor(var9 + var27 * var34);
                  int var38 = (int)Math.floor(var11 + var29 * var34);
                  if ((var36 != var1.x() || var37 != var1.y() || var38 != var1.z()) && !var0.G(var36, var37, var38)) {
                     var33 = 0;
                  }
               }

               if (var33 != 0) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static Set<Long> o(ClientContract521.l var0, Set<Long> var1, BuilderTraversalLayout.o var2) {
      int[][] var3 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      HashSet<java.lang.Long> var4 = new HashSet<>(var1);
      ArrayList<java.lang.Long> var5 = new ArrayList<>(var1);

      while (!var5.isEmpty()) {
         long var6 = (Long)var5.removeLast();
         int var8 = ClientContract393.x(var6);
         int var9 = ClientContract393.T(var6);
         int var10 = ClientContract393.G(var6);
         if (!var2.containsColumn(var8, var10) || var4.size() > 256) {
            return null;
         }

         for (int[] var14 : var3) {
            int var15 = var8 + var14[0];
            int var16 = var10 + var14[1];
            int var17;
            if (var0.G(var15, var9, var16) && var0.G(var15, var9 + 1, var16)) {
               if (!var0.G(var15, var9 - 1, var16)) {
                  var17 = var9;
               } else {
                  if (var0.G(var15, var9 - 2, var16)) {
                     return null;
                  }

                  var17 = var9 - 1;
               }
            } else {
               if (var0.G(var15, var9, var16) || !var0.G(var15, var9 + 1, var16) || !var0.G(var15, var9 + 2, var16) || !var0.G(var8, var9 + 2, var10)) {
                  continue;
               }

               var17 = var9 + 1;
            }

            if (var4.add(ClientContract393.M(var15, var17, var16))) {
               var5.add(ClientContract393.M(var15, var17, var16));
            }
         }
      }

      return var4;
   }

   private static ClientContract521.c U(ClientContract521.l var0, ClientContract521.l var1, Set<Long> var2, List<ClientContract521.i> var3) {
      int[][] var4 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      ClientContract521.c var5 = null;
      int var6 = Integer.MAX_VALUE;

      for (long var8 : var2) {
         int var10 = ClientContract393.x(var8);
         int var11 = ClientContract393.T(var8);
         int var12 = ClientContract393.G(var8);

         for (int[] var16 : var4) {
            int var17 = var10 + var16[0];
            int var18 = var12 + var16[1];
            int var19 = var17 + var16[0];
            int var20 = var18 + var16[1];
            if (!var0.G(var17, var11 - 1, var18)) {
               boolean var21 = var0.G(var17, var11, var18);
               boolean var22 = var0.G(var17, var11 + 1, var18);
               if ((!var21 || !var22)
                  && (var21 || var1.G(var17, var11, var18))
                  && (var22 || var1.G(var17, var11 + 1, var18))
                  && var0.G(var19, var11, var20)
                  && var0.G(var19, var11 + 1, var20)) {
                  int var23 = 0;

                  while (var23 < 4 && var0.G(var19, var11 + 2 + var23, var20)) {
                     var23++;
                  }

                  int var24 = ((var21 ? 0 : 1) + (var22 ? 0 : 1)) * 100 + (4 - var23) * 10;
                  if (var24 < var6) {
                     var6 = var24;
                     ArrayList<int[]> var25 = new ArrayList<>();
                     if (!var21) {
                        var25.add(new int[]{var17, var11, var18});
                     }

                     if (!var22) {
                        var25.add(new int[]{var17, var11 + 1, var18});
                     }

                     var5 = new ClientContract521.c(var25, var19, var11, var20, var3, var2);
                  }
               }
            }
         }
      }

      return var5;
   }

   public static ClientContract521.f i(ClientContract393.s var0, List<ClientContract521.i> var1, ClientContract521.l var2, ClientContract521.l var3, Predicate<ClientContract521.i> var4, Set<Long> var5, int var6, int var7, int var8) {
      return d(var0, var1, var2, var3, var4, var5, var6, var7, var8, var0x -> true);
   }

   public static ClientContract521.f d(
      ClientContract393.s var0, List<ClientContract521.i> var1, ClientContract521.l var2, ClientContract521.l var3, Predicate<ClientContract521.i> var4, Set<Long> var5, int var6, int var7, int var8, Predicate<ClientContract521.f> var9
   ) {
      int[][] var10 = new int[][]{{0, -1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
      ArrayList<com.blacklistclient.ClientContract521.f> var11 = new ArrayList<>();
      HashMap<com.blacklistclient.ClientContract521.f, java.lang.Integer> var12 = new HashMap<>();

      for (ClientContract521.i var14 : var1) {
         if (!var5.contains(ClientContract393.M(var14.x(), var14.y(), var14.z())) && var4.test(var14)) {
            for (int var15 = 0; var15 < var10.length; var15++) {
               int var16 = var14.x() + var10[var15][0];
               int var17 = var14.y() + var10[var15][1];
               int var18 = var14.z() + var10[var15][2];
               int var19 = A(var0, var16, var17, var18, var2, var3);
               if (var19 != 0) {
                  ClientContract521.f var20 = new ClientContract521.f(var14, var16, var17 - var19 + 1, var18, var19);
                  var11.add(var20);
                  var12.put(var20, var19 * 1000 + (var15 == 0 ? 0 : 500) + Math.abs(var16 - var6) + Math.abs(var17 - var7) + Math.abs(var18 - var8));
               }
            }
         }
      }

      var11.sort(Comparator.comparingInt(var12::get));
      int var21 = 0;

      for (ClientContract521.f var23 : var11) {
         if (var21++ >= 24) {
            return null;
         }

         if (var9.test(var23)) {
            return var23;
         }
      }

      return null;
   }

   public static boolean X(ClientContract521.f var0, int var1, int var2, int var3) {
      ClientContract521.i var4 = var0.seed();
      if (var1 == var0.x() && var3 == var0.z()) {
         return false;
      }

      int var5 = var0.x() == var4.x() && var0.z() == var4.z() ? 1 : 0;
      return var5 == 0 && var0.height() == 1 || var2 + 1.62 > var4.y() + 0.05;
   }

   public static ClientContract521.Type_e I(
      ClientContract393.s var0,
      List<ClientContract521.i> var1,
      int var2,
      int var3,
      int var4,
      double var5,
      int var7,
      ClientContract521.l var8,
      ClientContract521.l var9,
      Predicate<ClientContract521.i> var10,
      ClientContract521.v var11,
      Set<Long> var12,
      Set<Long> var13,
      int var14
   ) {
      ArrayList<com.blacklistclient.ClientContract521.i> var15 = new ArrayList<>();
      HashMap<com.blacklistclient.ClientContract521.i, com.blacklistclient.ClientContract521.f> var16 = new HashMap<>();

      for (ClientContract521.i var18 : var1) {
         if (!var12.contains(ClientContract393.M(var18.x(), var18.y(), var18.z())) && var10.test(var18)) {
            int var19 = A(var0, var18.x(), var18.y() - 1, var18.z(), var8, var9);
            if (var19 != 0) {
               var15.add(var18);
               var16.put(var18, new ClientContract521.f(var18, var18.x(), var18.y() - var19, var18.z(), var19));
            }
         }
      }

      return q(
         var0,
         var15,
         var1,
         var2,
         var3,
         var4,
         var5,
         var7,
         var8,
         (var2x, var3x, var4x, var5x) -> var16.containsKey(var2x)
            && X((ClientContract521.f)var16.get(var2x), var3x, var4x, var5x)
            && var11.w((ClientContract521.f)var16.get(var2x), var3x, var4x, var5x),
         var13,
         var14
      );
   }

   static int A(ClientContract393.s var0, int var1, int var2, int var3, ClientContract521.l var4, ClientContract521.l var5) {
      int var6 = 1;

      while (var6 <= 3) {
         int var7 = var2 - var6 + 1;
         if (var0.loaded(var1, var7, var3) && var0.open(var1, var7, var3) && !var4.G(var1, var7, var3)) {
            if (!var0.floor(var1, var7 - 1, var3) && !var5.G(var1, var7, var3)) {
               var6++;
               continue;
            }

            return var6;
         }

         return 0;
      }

      return 0;
   }

   static boolean H(ClientContract393.s var0, int var1, int var2, int var3, int var4, ClientContract521.l var5) {
      return Y(var0, var1, var2, var3, var4, var5, Integer.MAX_VALUE);
   }

   static boolean Y(ClientContract393.s var0, int var1, int var2, int var3, int var4, ClientContract521.l var5, int var6) {
      for (int var7 = var2; var7 <= var2 + var4 + 1; var7++) {
         if (!var0.loaded(var1, var7, var3) || !var0.open(var1, var7, var3) || (var7 < var2 + var4 || var7 <= var6) && var5.G(var1, var7, var3)) {
            return false;
         }
      }

      return true;
   }

   public static boolean p(ClientContract393.s var0, int var1, int var2, int var3, final BuilderTraversalLayout.o var4) {
      if (!var4.containsColumn(var1, var3)) {
         return true;
      }

      ClientContract393.i var5 = new ClientContract393.i() {
         @Override
         public boolean reached(int var1, int var2x, int var3x) {
            return !var4.containsColumn(var1, var3x);
         }

         @Override
         public double estimate(int var1, int var2x, int var3x) {
            return Math.max(0, Math.min(Math.min(var1 - var4.minX() + 1, var4.maxX() + 1 - var1), Math.min(var3x - var4.minZ() + 1, var4.maxZ() + 1 - var3x)));
         }
      };
      ClientContract393.l var6 = new ClientContract393.l(var4.minX() - 3, Math.min(var2, var4.minY()) - 4, var4.minZ() - 3, var4.maxX() + 3, Math.max(var2, var4.maxY()) + 4, var4.maxZ() + 3);
      return ClientContract393.O(var0, var1, var2, var3, var5, var6, ClientContract393.b.walking(3000)).found();
   }

   public static ClientContract393.s p(final ClientContract393.s var0, ClientContract521.i var1) {
      final long var2 = ClientContract393.M(var1.x(), var1.y(), var1.z());
      return new ClientContract393.s() {
         @Override
         public boolean loaded(int var1, int var2x, int var3) {
            return var0.loaded(var1, var2x, var3);
         }

         @Override
         public boolean open(int var1, int var2x, int var3) {
            return ClientContract393.M(var1, var2x, var3) != var2 && var0.open(var1, var2x, var3);
         }

         @Override
         public boolean floor(int var1, int var2x, int var3) {
            return ClientContract393.M(var1, var2x, var3) == var2 || var0.floor(var1, var2x, var3);
         }

         @Override
         public double digCost(int var1, int var2x, int var3) {
            return ClientContract393.M(var1, var2x, var3) == var2 ? -1.0 : var0.digCost(var1, var2x, var3);
         }

         @Override
         public double penalty(int var1, int var2x, int var3) {
            return var0.penalty(var1, var2x, var3);
         }

         @Override
         public boolean swim(int var1, int var2x, int var3) {
            return ClientContract393.M(var1, var2x, var3) != var2 && var0.swim(var1, var2x, var3);
         }
      };
   }

   public interface Type_b {
      boolean V(ClientContract521.i var1, int var2, int var3, int var4);
   }

   public record Type_e(int x, int ground, int z, int height, List<ClientContract521.i> unlocks) {
      public int topY() {
         return this.ground + this.height;
      }
   }

   public record c(List<int[]> cells, int outX, int outY, int outZ, List<ClientContract521.i> aims, Set<Long> space) {
   }

   public record f(ClientContract521.i seed, int x, int ground, int z, int height) {
      public int top() {
         return this.ground + this.height - 1;
      }
   }

   public record g(ClientContract521.i place, Set<Long> stands, ClientContract521.i toward, List<ClientContract521.i> walkingFor, String reason) {
      static ClientContract521.g placing(ClientContract521.i var0) {
         return new ClientContract521.g(var0, Set.of(), null, List.of(), null);
      }

      static ClientContract521.g walking(Set<Long> var0, ClientContract521.i var1, List<ClientContract521.i> var2) {
         return new ClientContract521.g(null, var0, var1, var2, null);
      }

      static ClientContract521.g none(String var0, List<ClientContract521.i> var1) {
         return new ClientContract521.g(null, Set.of(), null, var1, var0);
      }

      public boolean walk() {
         return !this.stands.isEmpty();
      }
   }

   public record i(int x, int y, int z, int id) {
   }

   public interface l {
      boolean G(int var1, int var2, int var3);
   }

   public static final class u {
      private static final long m = Long.MIN_VALUE;
      private final Set<Long> n = new HashSet<>();
      private long e = Long.MIN_VALUE;

      public void e(int var1, int var2, int var3) {
         this.e = ClientContract393.M(var1, var2, var3);
      }

      public void x() {
         this.n.clear();
         this.e = Long.MIN_VALUE;
      }

      public boolean Y() {
         if (this.e == Long.MIN_VALUE) {
            return false;
         }

         this.n.add(this.e);
         this.e = Long.MIN_VALUE;
         return true;
      }

      public void J(int var1, int var2, int var3) {
         this.n.add(ClientContract393.M(var1, var2, var3));
      }

      public Set<Long> t() {
         return this.n;
      }

      public void i() {
         this.n.clear();
         this.e = Long.MIN_VALUE;
      }
   }

   public interface v {
      boolean w(ClientContract521.f var1, int var2, int var3, int var4);
   }
}
