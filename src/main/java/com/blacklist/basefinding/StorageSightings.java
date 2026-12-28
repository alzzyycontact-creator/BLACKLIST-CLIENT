package com.blacklist.basefinding;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.function.LongToDoubleFunction;
import java.util.function.Predicate;

public final class StorageSightings {
   public static final int STATE = 1;
   public static final int METADATA = 2;
   public static final int METADATA_STATE_MISMATCH = 4;
   private int capacity;
   private final LinkedHashMap<Long, StorageSightings.Entry> entries = new LinkedHashMap<>(16, 0.75F, true);

   public StorageSightings(int capacity) {
      if (capacity < 1) {
         throw new IllegalArgumentException("capacity");
      } else {
         this.capacity = capacity;
      }
   }

   public boolean observe(long position, String block, long now, double distance) {
      return this.observe(position, block, now, distance, 1);
   }

   public boolean observe(long position, String block, long now, double distance, int evidence) {
      Objects.requireNonNull(block);
      if (!block.isBlank() && Double.isFinite(distance) && !(distance < 0.0)) {
         StorageSightings.Entry old = this.entries.get(position);
         boolean changed = old == null || !old.block.equals(block);
         if (old == null) {
            old = new StorageSightings.Entry(position);
            this.entries.put(position, old);
         }

         if (changed) {
            old.block = block;
            old.first = now;
            old.distance = distance;
            old.observations = 0;
            old.evidence = 0;
         }

         old.last = now;
         old.observations = Math.min(2147483646, old.observations) + 1;
         old.evidence |= evidence;

         while (this.entries.size() > this.capacity) {
            this.entries.remove(this.entries.keySet().iterator().next());
         }

         return changed;
      } else {
         throw new IllegalArgumentException("observation");
      }
   }

   public List<StorageSightings.Sighting> snapshot(long now, long ttlMs) {
      this.expire(now, ttlMs);
      return this.entries.values().stream().map(StorageSightings.Entry::snapshot).toList();
   }

   public void expire(long now, long ttlMs) {
      if (ttlMs < 0L) {
         throw new IllegalArgumentException("ttl");
      } else {
         this.entries.values().removeIf(s -> now - s.last >= ttlMs);
      }
   }

   public void setCapacity(int capacity) {
      if (capacity >= 1 && capacity <= 4096) {
         this.capacity = capacity;

         while (this.entries.size() > capacity) {
            this.entries.remove(this.entries.keySet().iterator().next());
         }
      } else {
         throw new IllegalArgumentException("capacity");
      }
   }

   public List<StorageSightings.Sighting> nearest(long now, long ttlMs, int limit, Predicate<String> visible, LongToDoubleFunction squaredDistance) {
      if (limit < 0) {
         throw new IllegalArgumentException("limit");
      } else {
         this.expire(now, ttlMs);
         if (limit != 0 && !this.entries.isEmpty()) {
            Comparator<StorageSightings.Entry> order = Comparator.<StorageSightings.Entry>comparingDouble(e -> squaredDistance.applyAsDouble(e.position))
               .thenComparingLong(e -> e.position);
            PriorityQueue<StorageSightings.Entry> selected = new PriorityQueue<>(Math.min(limit, this.entries.size()), order.reversed());

            for (StorageSightings.Entry entry : this.entries.values()) {
               if (visible.test(entry.block)) {
                  if (selected.size() < limit) {
                     selected.add(entry);
                  } else if (order.compare(entry, selected.peek()) < 0) {
                     selected.poll();
                     selected.add(entry);
                  }
               }
            }

            ArrayList<StorageSightings.Entry> sorted = new ArrayList<>(selected);
            sorted.sort(order);
            return sorted.stream().map(StorageSightings.Entry::snapshot).toList();
         } else {
            return List.of();
         }
      }
   }

   public void clear() {
      this.entries.clear();
   }

   public int size() {
      return this.entries.size();
   }

   private static final class Entry {
      final long position;
      String block;
      long first;
      long last;
      double distance;
      int observations;
      int evidence;

      Entry(long position) {
         this.position = position;
      }

      StorageSightings.Sighting snapshot() {
         return new StorageSightings.Sighting(this.position, this.block, this.first, this.last, this.distance, this.observations, this.evidence);
      }
   }

   public record Sighting(long position, String block, long firstSeenMs, long lastSeenMs, double firstObservedDistance, int observations, int evidence) {
   }
}
