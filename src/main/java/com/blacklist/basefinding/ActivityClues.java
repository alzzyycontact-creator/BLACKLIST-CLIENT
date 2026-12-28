package com.blacklist.basefinding;

import java.util.ArrayList;
import java.util.EnumMap;
import net.minecraft.block.BeehiveBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public final class ActivityClues {
   public static ActivityClues.Kind kind(BlockState state) {
      if (state.isOf(Blocks.KELP) || state.isOf(Blocks.KELP_PLANT)) {
         return ActivityClues.Kind.KELP;
      } else if (state.isOf(Blocks.CAVE_VINES) || state.isOf(Blocks.CAVE_VINES_PLANT)) {
         return ActivityClues.Kind.CAVE_VINES;
      } else if (state.isOf(Blocks.VINE)) {
         return ActivityClues.Kind.VINES;
      } else if (state.isOf(Blocks.AMETHYST_CLUSTER)
         || state.isOf(Blocks.SMALL_AMETHYST_BUD)
         || state.isOf(Blocks.MEDIUM_AMETHYST_BUD)
         || state.isOf(Blocks.LARGE_AMETHYST_BUD)) {
         return ActivityClues.Kind.AMETHYST;
      } else if (state.isOf(Blocks.BAMBOO) || state.isOf(Blocks.BAMBOO_SAPLING)) {
         return ActivityClues.Kind.BAMBOO;
      } else if (state.isOf(Blocks.COCOA)) {
         return ActivityClues.Kind.COCOA;
      } else {
         return !state.isOf(Blocks.BEE_NEST) && !state.isOf(Blocks.BEEHIVE) ? null : ActivityClues.Kind.BEES;
      }
   }

   public static enum Kind {
      KELP("Kelp"),
      CAVE_VINES("Cave vines"),
      VINES("Vines"),
      AMETHYST("Amethyst"),
      BAMBOO("Bamboo"),
      COCOA("Cocoa"),
      BEES("Bee nests / hives");

      public final String label;

      private Kind(String label) {
         this.label = label;
      }
   }

   public static final class Summary {
      private final EnumMap<ActivityClues.Kind, Integer> counts = new EnumMap<>(ActivityClues.Kind.class);
      private int honeyNests;
      private int hives;

      public void add(BlockState state) {
         ActivityClues.Kind kind = ActivityClues.kind(state);
         if (kind != null) {
            this.counts.merge(kind, 1, Integer::sum);
            if (state.isOf(Blocks.BEE_NEST) && (Integer)state.get(BeehiveBlock.HONEY_LEVEL) > 0) {
               this.honeyNests++;
            }

            if (state.isOf(Blocks.BEEHIVE)) {
               this.hives++;
            }
         }
      }

      public int score() {
         return Math.min(4, this.honeyNests * 2) + Math.min(4, this.hives * 4);
      }

      public boolean empty() {
         return this.counts.isEmpty();
      }

      public int count(ActivityClues.Kind kind) {
         return this.counts.getOrDefault(kind, 0);
      }

      public String evidence() {
         ArrayList<String> lines = new ArrayList<>();
         if (this.honeyNests > 0) {
            lines.add("Nests with honey: " + this.honeyNests);
         }

         if (this.hives > 0) {
            lines.add("Crafted beehives: " + this.hives);
         }

         return lines.isEmpty() ? "Natural growth alone is inconclusive" : String.join(" | ", lines);
      }

      public String context() {
         ArrayList<String> lines = new ArrayList<>();
         this.counts.forEach((kind, count) -> lines.add(kind.label + ": " + count));
         return String.join(" / ", lines);
      }
   }
}
