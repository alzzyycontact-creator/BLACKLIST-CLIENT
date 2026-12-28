package com.blacklist.basefinding;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Finds {
   private static final Map<String, List<Finds.Find>> BY_SOURCE = new LinkedHashMap<>();
   private static long revision;
   private static List<Finds.Find> snapshot = List.of();
   private static List<String> sourceSnapshot = List.of();

   private Finds() {
   }

   public static synchronized long revision() {
      return revision;
   }

   public static synchronized void clear() {
      BY_SOURCE.clear();
      refresh();
   }

   private static void refresh() {
      List<Finds.Find> all = new ArrayList<>();
      BY_SOURCE.values().forEach(all::addAll);
      snapshot = List.copyOf(all);
      sourceSnapshot = List.copyOf(BY_SOURCE.keySet());
      revision++;
   }

   public static synchronized void set(String source, List<Finds.Find> list) {
      if (!list.equals(BY_SOURCE.getOrDefault(source, List.of()))) {
         if (list.isEmpty()) {
            BY_SOURCE.remove(source);
         } else {
            BY_SOURCE.put(source, List.copyOf(list));
         }

         refresh();
      }
   }

   public static synchronized List<Finds.Find> all() {
      return snapshot;
   }

   public static synchronized List<String> sources() {
      return sourceSnapshot;
   }

   public record Find(String source, String label, int x, int y, int z, double score) {
   }
}
