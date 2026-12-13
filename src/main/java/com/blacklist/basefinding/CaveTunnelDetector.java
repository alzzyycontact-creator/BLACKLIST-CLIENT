package com.blacklist.basefinding;

public final class CaveTunnelDetector {
   private CaveTunnelDetector() {
   }

   public static CaveTunnelDetector.Run detect(
      int x, int y, int z, CaveTunnelDetector.Axis axis, CaveTunnelDetector.Blocks blocks, int minLength, int maxLength
   ) {
      if (minLength < 1 || maxLength < minLength) {
         throw new IllegalArgumentException("Invalid tunnel length limits");
      } else if (!slice(x, y, z, axis, blocks)) {
         return null;
      } else {
         int stepX = axis == CaveTunnelDetector.Axis.X ? 1 : 0;
         int stepZ = axis == CaveTunnelDetector.Axis.Z ? 1 : 0;
         int startX = x;
         int startZ = z;

         int backtrack;
         for (backtrack = 0; backtrack < maxLength && slice(startX - stepX, y, startZ - stepZ, axis, blocks); backtrack++) {
            startX -= stepX;
            startZ -= stepZ;
         }

         if (backtrack == maxLength && slice(startX - stepX, y, startZ - stepZ, axis, blocks)) {
            return null;
         } else {
            int length = 0;

            while (length < maxLength && slice(startX + stepX * length, y, startZ + stepZ * length, axis, blocks)) {
               length++;
            }

            if (length < minLength) {
               return null;
            } else {
               int endX = startX + stepX * (length - 1);
               int endZ = startZ + stepZ * (length - 1);
               boolean closedStart = capped(startX - stepX, y, startZ - stepZ, axis, blocks);
               boolean closedEnd = capped(endX + stepX, y, endZ + stepZ, axis, blocks);
               return new CaveTunnelDetector.Run(startX, y, startZ, length, closedStart, closedEnd);
            }
         }
      }
   }

   private static boolean slice(int x, int y, int z, CaveTunnelDetector.Axis axis, CaveTunnelDetector.Blocks blocks) {
      int sideX = axis == CaveTunnelDetector.Axis.X ? 0 : -1;
      int sideZ = axis == CaveTunnelDetector.Axis.Z ? 0 : 1;
      int floorSupport = 0;
      int ceilingSupport = 0;
      int leftWall = 0;
      int rightWall = 0;

      for (int across = -1; across <= 1; across++) {
         int columnX = x + sideX * across;
         int columnZ = z + sideZ * across;
         if (blocks.solid(columnX, y - 1, columnZ)) {
            floorSupport++;
         }

         if (blocks.solid(columnX, y + 3, columnZ)) {
            ceilingSupport++;
         }

         for (int height = 0; height < 3; height++) {
            if (!blocks.open(columnX, y + height, columnZ)) {
               return false;
            }
         }
      }

      for (int heightx = 0; heightx < 3; heightx++) {
         if (blocks.solid(x - sideX * 2, y + heightx, z - sideZ * 2)) {
            leftWall++;
         }

         if (blocks.solid(x + sideX * 2, y + heightx, z + sideZ * 2)) {
            rightWall++;
         }
      }

      return floorSupport >= 2 && ceilingSupport >= 2 && leftWall >= 2 && rightWall >= 2;
   }

   private static boolean capped(int x, int y, int z, CaveTunnelDetector.Axis axis, CaveTunnelDetector.Blocks blocks) {
      int sideX = axis == CaveTunnelDetector.Axis.X ? 0 : -1;
      int sideZ = axis == CaveTunnelDetector.Axis.Z ? 0 : 1;
      int solidCount = 0;

      for (int across = -1; across <= 1; across++) {
         for (int height = 0; height < 3; height++) {
            if (blocks.solid(x + sideX * across, y + height, z + sideZ * across)) {
               solidCount++;
            }
         }
      }

      return solidCount >= 7;
   }

   public static CaveTunnelDetector.Path narrow(int x, int y, int z, int dx, int dz, CaveTunnelDetector.Blocks b, int minLength, int maxLength) {
      if (!cell(x, y, z, dx, dz, b)) {
         return null;
      } else {
         int[] back = walk(x, y, z, -dx, -dz, b, maxLength);
         int[] fwd = walk(x, y, z, dx, dz, b, maxLength);
         int length = back[3] + fwd[3] + 1;
         if (length < minLength) {
            return null;
         } else {
            boolean cs = !b.open(back[0] - dx, back[1], back[2] - dz) && !b.open(back[0] - dx, back[1] + 1, back[2] - dz);
            boolean ce = !b.open(fwd[0] + dx, fwd[1], fwd[2] + dz) && !b.open(fwd[0] + dx, fwd[1] + 1, fwd[2] + dz);
            return new CaveTunnelDetector.Path(back[0], back[1], back[2], fwd[0], fwd[1], fwd[2], length, dx, dz, cs, ce);
         }
      }
   }

   private static int[] walk(int x, int y, int z, int dx, int dz, CaveTunnelDetector.Blocks b, int max) {
      int n = 0;

      while (n < max) {
         boolean moved = false;
         int[] var9 = new int[]{0, -1, 1};
         int var10 = var9.length;
         int var11 = 0;

         while (true) {
            if (var11 < var10) {
               int dy = var9[var11];
               int nx = x + dx;
               int ny = y + dy;
               int nz = z + dz;
               if (!cell(nx, ny, nz, dx, dz, b) || !connected(x, y, z, nx, ny, nz, dx, dz, b)) {
                  var11++;
                  continue;
               }

               x = nx;
               y = ny;
               z = nz;
               n++;
               moved = true;
            }

            if (!moved) {
               return new int[]{x, y, z, n};
            }
            break;
         }
      }

      return new int[]{x, y, z, n};
   }

   private static boolean cell(int x, int y, int z, int dx, int dz, CaveTunnelDetector.Blocks b) {
      if (b.open(x, y, z) && b.open(x, y + 1, z) && b.solid(x, y - 1, z)) {
         if (b.solid(x, y + 2, z) || b.open(x, y + 2, z) && b.solid(x, y + 3, z)) {
            int px = -dz;
            return b.solid(x + px * 2, y, z + dx * 2) && b.solid(x - px * 2, y, z - dx * 2) ? !b.open(x + px, y, z + dx) || !b.open(x - px, y, z - dx) : false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean connected(int x, int y, int z, int nx, int ny, int nz, int dx, int dz, CaveTunnelDetector.Blocks b) {
      if (ny > y && !b.open(x, y + 2, z)) {
         return false;
      } else if (ny < y && !b.open(nx, ny + 2, nz)) {
         return false;
      } else {
         if (dx != 0 && dz != 0) {
            int hy = Math.max(y, ny);
            boolean a = b.open(x + dx, hy, z) && b.open(x + dx, hy + 1, z);
            boolean c = b.open(x, hy, z + dz) && b.open(x, hy + 1, z + dz);
            if (!a && !c) {
               return false;
            }
         }

         return true;
      }
   }

   public static enum Axis {
      X,
      Z;
   }

   public interface Blocks {
      boolean open(int i, int j, int k);

      boolean solid(int i, int j, int k);
   }

   public record Path(int x, int y, int z, int ex, int ey, int ez, int length, int dx, int dz, boolean closedStart, boolean closedEnd) {
   }

   public record Run(int x, int y, int z, int length, boolean closedStart, boolean closedEnd) {
   }
}
