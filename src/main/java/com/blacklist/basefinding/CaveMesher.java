package com.blacklist.basefinding;

import java.util.Arrays;

public final class CaveMesher {
   public static final int FLOATS = 16;
   private static final int[][] EDGES = new int[][]{
      {0, 0, 0, 1, 0, 0},
      {0, 1, 0, 1, 1, 0},
      {0, 0, 1, 1, 0, 1},
      {0, 1, 1, 1, 1, 1},
      {0, 0, 0, 0, 1, 0},
      {1, 0, 0, 1, 1, 0},
      {0, 0, 1, 0, 1, 1},
      {1, 0, 1, 1, 1, 1},
      {0, 0, 0, 0, 0, 1},
      {1, 0, 0, 1, 0, 1},
      {0, 1, 0, 0, 1, 1},
      {1, 1, 0, 1, 1, 1}
   };

   private CaveMesher() {
   }

   public static float[] build(SeedCaves s, int chunkX, int chunkZ, int minY, int maxY, int step, int maxQuads) {
      return build(new CaveMesher.Field() {
         @Override
         public double density(int x, int y, int z) {
            return s.density(x, y, z);
         }

         @Override
         public int surfaceY(int x, int z) {
            return s.surfaceY(x, z);
         }
      }, chunkX, chunkZ, minY, maxY, step, maxQuads);
   }

   public static float[] build(CaveMesher.Field m, int chunkX, int chunkZ, int minY, int maxY, int step, int maxQuads) {
      int bx = chunkX << 4;
      int bz = chunkZ << 4;
      int n = 16 / step;
      int sx = n + 3;
      int sy = Math.max(2, (maxY - minY) / step + 2);
      int sz = n + 3;
      float[] f = new float[sx * sy * sz];
      int[] surf = new int[sx * sz];

      for (int i = 0; i < sx; i++) {
         for (int k = 0; k < sz; k++) {
            surf[i * sz + k] = m.surfaceY(bx + (i - 1) * step, bz + (k - 1) * step) - 6;
         }
      }

      for (int i = 0; i < sx; i++) {
         for (int k = 0; k < sz; k++) {
            int x = bx + (i - 1) * step;
            int z = bz + (k - 1) * step;
            int top = surf[i * sz + k];

            for (int j = 0; j < sy; j++) {
               if (Thread.currentThread().isInterrupted()) {
                  return new float[0];
               }

               int y = minY + j * step;
               f[(i * sy + j) * sz + k] = j != 0 && j != sy - 1 && y <= top ? (float)m.density(x, y, z) : 1.0F;
            }
         }
      }

      int cx = sx - 1;
      int cy = sy - 1;
      int cz = sz - 1;
      float[] vx = new float[cx * cy * cz * 3];
      boolean[] has = new boolean[cx * cy * cz];

      for (int i = 0; i < cx; i++) {
         for (int j = 0; j < cy; j++) {
            for (int k = 0; k < cz; k++) {
               float sumX = 0.0F;
               float sumY = 0.0F;
               float sumZ = 0.0F;
               int cnt = 0;

               for (int e = 0; e < 12; e++) {
                  int[] a = EDGES[e];
                  float va = at(f, sy, sz, i + a[0], j + a[1], k + a[2]);
                  float vb = at(f, sy, sz, i + a[3], j + a[4], k + a[5]);
                  if (va < 0.0F != vb < 0.0F) {
                     float t = va / (va - vb);
                     sumX += a[0] + (a[3] - a[0]) * t;
                     sumY += a[1] + (a[4] - a[1]) * t;
                     sumZ += a[2] + (a[5] - a[2]) * t;
                     cnt++;
                  }
               }

               if (cnt != 0) {
                  int c = (i * cy + j) * cz + k;
                  has[c] = true;
                  vx[c * 3] = bx + (i - 1 + sumX / cnt) * step;
                  vx[c * 3 + 1] = minY + (j + sumY / cnt) * step;
                  vx[c * 3 + 2] = bz + (k - 1 + sumZ / cnt) * step;
               }
            }
         }
      }

      float[] out = new float[4096];
      int q = 0;

      for (int i = 1; i <= n; i++) {
         for (int j = 1; j < cy; j++) {
            for (int k = 1; k <= n; k++) {
               float v0 = at(f, sy, sz, i, j, k);

               for (int axis = 0; axis < 3; axis++) {
                  int ai = axis == 0 ? 1 : 0;
                  int aj = axis == 1 ? 1 : 0;
                  int ak = axis == 2 ? 1 : 0;
                  if (i + ai < sx && j + aj < sy && k + ak < sz) {
                     float v1 = at(f, sy, sz, i + ai, j + aj, k + ak);
                     if (v0 < 0.0F != v1 < 0.0F) {
                        int[][] cs = axis == 0
                           ? new int[][]{{i, j - 1, k - 1}, {i, j, k - 1}, {i, j, k}, {i, j - 1, k}}
                           : (
                              axis == 1
                                 ? new int[][]{{i - 1, j, k - 1}, {i, j, k - 1}, {i, j, k}, {i - 1, j, k}}
                                 : new int[][]{{i - 1, j - 1, k}, {i, j - 1, k}, {i, j, k}, {i - 1, j, k}}
                           );
                        boolean ok = true;

                        for (int[] c : cs) {
                           if (c[0] < 0 || c[1] < 0 || c[2] < 0 || c[0] >= cx || c[1] >= cy || c[2] >= cz || !has[(c[0] * cy + c[1]) * cz + c[2]]) {
                              ok = false;
                              break;
                           }
                        }

                        if (ok) {
                           if (q >= maxQuads) {
                              return Arrays.copyOf(out, q * 16);
                           }

                           if ((q + 1) * 16 > out.length) {
                              out = Arrays.copyOf(out, out.length * 2);
                           }

                           int o = q * 16;

                           for (int cxx = 0; cxx < 4; cxx++) {
                              int id = (cs[cxx][0] * cy + cs[cxx][1]) * cz + cs[cxx][2];
                              out[o + cxx * 3] = vx[id * 3];
                              out[o + cxx * 3 + 1] = vx[id * 3 + 1];
                              out[o + cxx * 3 + 2] = vx[id * 3 + 2];
                           }

                           float gx = at(f, sy, sz, Math.min(sx - 1, i + 1), j, k) - at(f, sy, sz, i - 1, j, k);
                           float gy = at(f, sy, sz, i, Math.min(sy - 1, j + 1), k) - at(f, sy, sz, i, j - 1, k);
                           float gz = at(f, sy, sz, i, j, Math.min(sz - 1, k + 1)) - at(f, sy, sz, i, j, k - 1);
                           float len = (float)Math.sqrt(gx * gx + gy * gy + gz * gz);
                           if (len < 1.0E-6F) {
                              gx = 0.0F;
                              gy = 1.0F;
                              gz = 0.0F;
                              len = 1.0F;
                           }

                           out[o + 12] = gx / len;
                           out[o + 13] = gy / len;
                           out[o + 14] = gz / len;
                           float inside = Math.min(v0, v1);
                           out[o + 15] = Math.max(0.0F, Math.min(1.0F, -inside * 4.0F));
                           q++;
                        }
                     }
                  }
               }
            }
         }
      }

      return Arrays.copyOf(out, q * 16);
   }

   private static float at(float[] f, int sy, int sz, int i, int j, int k) {
      return f[(i * sy + j) * sz + k];
   }

   public interface Field {
      double density(int i, int j, int k);

      int surfaceY(int i, int j);
   }
}
