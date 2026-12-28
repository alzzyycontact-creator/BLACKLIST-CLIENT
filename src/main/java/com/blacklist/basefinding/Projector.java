package com.blacklist.basefinding;

import com.blacklist.render.ZoomFactor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

public final class Projector {
   public static Vec3d camPos = Vec3d.ZERO;
   public static float tickProgress;
   private static double fx;
   private static double fy;
   private static double fz;
   private static double rx;
   private static double rz;
   private static double ux;
   private static double uy;
   private static double uz;
   private static double tanHalf;
   private static double aspect;
   private static double sw;
   private static double sh;
   private static final double[] TMP = new double[2];
   public static float guiScale = 1.0F;
   private static final double NEAR = 0.06;
   private static final double[] PX = new double[16];
   private static final double[] PY = new double[16];
   private static final double[] PZ = new double[16];

   private Projector() {
   }

   public static int width() {
      return (int)sw;
   }

   public static int height() {
      return (int)sh;
   }

   public static boolean begin(MinecraftClient mc) {
      Camera cam = mc.gameRenderer.getCamera();
      if (cam != null && cam.isReady()) {
         camPos = cam.getCameraPos();
         tickProgress = cam.getLastTickProgress();
         double yaw = Math.toRadians(cam.getYaw());
         double pitch = Math.toRadians(cam.getPitch());
         double sy = Math.sin(yaw);
         double cy = Math.cos(yaw);
         double sp = Math.sin(pitch);
         double cp = Math.cos(pitch);
         fx = -sy * cp;
         fy = -sp;
         fz = cy * cp;
         rx = -cy;
         rz = -sy;
         ux = -sy * sp;
         uy = cp;
         uz = cy * sp;
         tanHalf = Math.tan(Math.toRadians(((Integer)mc.options.getFov().getValue()).intValue()) / 2.0) / ZoomFactor.factor();
         sw = mc.getWindow().getScaledWidth();
         sh = mc.getWindow().getScaledHeight();
         aspect = sw / sh;
         guiScale = mc.getWindow().getScaleFactor();
         return true;
      } else {
         return false;
      }
   }

   public static boolean project(double x, double y, double z, double[] out) {
      double dx = x - camPos.x;
      double dy = y - camPos.y;
      double dz = z - camPos.z;
      double zc = dx * fx + dy * fy + dz * fz;
      if (zc < 0.05) {
         return false;
      } else {
         double xc = dx * rx + dz * rz;
         double yc = dx * ux + dy * uy + dz * uz;
         out[0] = (xc / (zc * tanHalf * aspect) * 0.5 + 0.5) * sw;
         out[1] = (0.5 - yc / (zc * tanHalf) * 0.5) * sh;
         return true;
      }
   }

   public static double depth(double x, double y, double z) {
      return (x - camPos.x) * fx + (y - camPos.y) * fy + (z - camPos.z) * fz;
   }

   public static double pixelsPerUnit(double depth) {
      return sh / (2.0 * tanHalf * depth);
   }

   public static boolean segment(double ax, double ay, double az, double bx, double by, double bz, double[] out) {
      double da = depth(ax, ay, az);
      double db = depth(bx, by, bz);
      if (da < 0.06 && db < 0.06) {
         return false;
      } else {
         if (da < 0.06) {
            double t = (0.06 - da) / (db - da);
            ax += (bx - ax) * t;
            ay += (by - ay) * t;
            az += (bz - az) * t;
         } else if (db < 0.06) {
            double t = (0.06 - db) / (da - db);
            bx += (ax - bx) * t;
            by += (ay - by) * t;
            bz += (az - bz) * t;
         }

         if (!project(ax, ay, az, TMP)) {
            return false;
         } else {
            out[0] = TMP[0];
            out[1] = TMP[1];
            if (!project(bx, by, bz, TMP)) {
               return false;
            } else {
               out[2] = TMP[0];
               out[3] = TMP[1];
               return true;
            }
         }
      }
   }

   public static int polygon(double[] wx, double[] wy, double[] wz, int n, double[] sx, double[] sy) {
      int m = 0;

      for (int i = 0; i < n && m < 14; i++) {
         int j = (i + 1) % n;
         double da = depth(wx[i], wy[i], wz[i]) - 0.06;
         double db = depth(wx[j], wy[j], wz[j]) - 0.06;
         if (da >= 0.0) {
            PX[m] = wx[i];
            PY[m] = wy[i];
            PZ[m] = wz[i];
            m++;
         }

         if (da >= 0.0 != db >= 0.0) {
            double t = da / (da - db);
            PX[m] = wx[i] + (wx[j] - wx[i]) * t;
            PY[m] = wy[i] + (wy[j] - wy[i]) * t;
            PZ[m] = wz[i] + (wz[j] - wz[i]) * t;
            m++;
         }
      }

      int k = 0;

      for (int i = 0; i < m; i++) {
         if (project(PX[i], PY[i], PZ[i], TMP)) {
            sx[k] = TMP[0];
            sy[k] = TMP[1];
            k++;
         }
      }

      return k;
   }

   public static void projectOrPoint(double x, double y, double z, double[] out) {
      if (!project(x, y, z, out)) {
         double dx = x - camPos.x;
         double dy = y - camPos.y;
         double dz = z - camPos.z;
         double zc = dx * fx + dy * fy + dz * fz;
         double xc = dx * rx + dz * rz;
         double yc = dx * ux + dy * uy + dz * uz;
         if (zc < 0.0) {
            xc = -xc;
            yc = -yc;
         }

         double screenDx = xc;
         double screenDy = yc;
         if (Math.hypot(xc, yc) < 1.0E-6) {
            screenDx = 0.0;
            screenDy = -1.0;
         }

         double halfW = Math.max(1.0, sw * 0.5 - 4.0);
         double halfH = Math.max(1.0, sh * 0.5 - 4.0);
         double scaleX = Math.abs(screenDx) < 1.0E-9 ? Double.POSITIVE_INFINITY : halfW / Math.abs(screenDx);
         double scaleY = Math.abs(screenDy) < 1.0E-9 ? Double.POSITIVE_INFINITY : halfH / Math.abs(screenDy);
         double edgeScale = Math.min(scaleX, scaleY);
         out[0] = sw * 0.5 + screenDx * edgeScale;
         out[1] = sh * 0.5 - screenDy * edgeScale;
      }
   }

   public static void forward(double[] out) {
      out[0] = fx;
      out[1] = fy;
      out[2] = fz;
   }

   public static double rayBox(double x1, double y1, double z1, double x2, double y2, double z2, double maxDist) {
      double t0 = 0.0;
      double t1 = maxDist;
      double[] o = new double[]{camPos.x, camPos.y, camPos.z};
      double[] d = new double[]{fx, fy, fz};
      double[] lo = new double[]{x1, y1, z1};
      double[] hi = new double[]{x2, y2, z2};

      for (int i = 0; i < 3; i++) {
         if (Math.abs(d[i]) < 1.0E-9) {
            if (o[i] < lo[i] || o[i] > hi[i]) {
               return -1.0;
            }
         } else {
            double a = (lo[i] - o[i]) / d[i];
            double b = (hi[i] - o[i]) / d[i];
            if (a > b) {
               double t = a;
               a = b;
               b = t;
            }

            t0 = Math.max(t0, a);
            t1 = Math.min(t1, b);
            if (t0 > t1) {
               return -1.0;
            }
         }
      }

      return t0;
   }

   public static boolean bounds(double x1, double y1, double z1, double x2, double y2, double z2, double[] out) {
      double minX = Double.MAX_VALUE;
      double minY = Double.MAX_VALUE;
      double maxX = -Double.MAX_VALUE;
      double maxY = -Double.MAX_VALUE;

      for (int i = 0; i < 8; i++) {
         if (!project((i & 1) == 0 ? x1 : x2, (i & 2) == 0 ? y1 : y2, (i & 4) == 0 ? z1 : z2, TMP)) {
            return false;
         }

         minX = Math.min(minX, TMP[0]);
         maxX = Math.max(maxX, TMP[0]);
         minY = Math.min(minY, TMP[1]);
         maxY = Math.max(maxY, TMP[1]);
      }

      out[0] = minX;
      out[1] = minY;
      out[2] = maxX;
      out[3] = maxY;
      return true;
   }
}
