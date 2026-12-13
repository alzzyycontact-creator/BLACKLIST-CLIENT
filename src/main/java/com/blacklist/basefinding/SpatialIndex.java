package com.blacklist.basefinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

public final class SpatialIndex<T> {
   private final double size;
   private final ToDoubleFunction<T> x;
   private final ToDoubleFunction<T> y;
   private final ToDoubleFunction<T> z;
   private final Map<SpatialIndex.Cell, List<T>> cells = new HashMap<>();

   public SpatialIndex(double size, ToDoubleFunction<T> x, ToDoubleFunction<T> y, ToDoubleFunction<T> z) {
      if (Double.isFinite(size) && !(size <= 0.0)) {
         this.size = size;
         this.x = x;
         this.y = y;
         this.z = z;
      } else {
         throw new IllegalArgumentException("cell size");
      }
   }

   private int cell(double coordinate) {
      return (int)Math.floor(coordinate / this.size);
   }

   public void add(T point) {
      this.cells
         .computeIfAbsent(
            new SpatialIndex.Cell(this.cell(this.x.applyAsDouble(point)), this.cell(this.y.applyAsDouble(point)), this.cell(this.z.applyAsDouble(point))),
            k -> new ArrayList<>()
         )
         .add(point);
   }

   public List<T> near(T point) {
      double px = this.x.applyAsDouble(point);
      double py = this.y.applyAsDouble(point);
      double pz = this.z.applyAsDouble(point);
      int cx = this.cell(px);
      int cy = this.cell(py);
      int cz = this.cell(pz);
      List<T> result = new ArrayList<>();

      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
               List<T> bucket = this.cells.get(new SpatialIndex.Cell(cx + dx, cy + dy, cz + dz));
               if (bucket != null) {
                  for (T item : bucket) {
                     double ax = this.x.applyAsDouble(item) - px;
                     double ay = this.y.applyAsDouble(item) - py;
                     double az = this.z.applyAsDouble(item) - pz;
                     if (ax * ax + ay * ay + az * az <= this.size * this.size) {
                        result.add(item);
                     }
                  }
               }
            }
         }
      }

      return result;
   }

   private record Cell(int x, int y, int z) {
   }
}
