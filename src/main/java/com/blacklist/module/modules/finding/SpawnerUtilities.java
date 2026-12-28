package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.SpawnerSurvey;
import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.Notifications;
import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;


import com.blacklist.basefinding.Projector;

import com.blacklist.basefinding.WorldGfx;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class SpawnerUtilities {
   private static SpawnerUtilities.Notifier notifier;
   private static SpawnerUtilities.Nametags nametags;

   private SpawnerUtilities() {
   }

   /** Whether either half is running; the survey only scans when something will use it. */
   public static boolean active() {
      return notifier != null && notifier.isEnabled() || nametags != null && nametags.isEnabled();
   }

   public static final class Nametags extends BaseModule {
      private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range", 96.0, 16.0, 192.0, 8.0));
      private final BaseSetting.Num max = this.setting(new BaseSetting.Num("Max labels", 12.0, 1.0, 32.0, 1.0));
      private final BaseSetting.Bool activation = this.setting(new BaseSetting.Bool("Show default 16m range", true));
      private final double[] screen = new double[2];

      public Nametags() {
         super("Spawner Nametags", "Labels spawners with what they spawn", Category.RENDER);
         SpawnerUtilities.nametags = this;
      }

      @Override
      public void onHud(DrawContext g) {
         if (getMc().player != null) {
            int drawn = 0;

            for (SpawnerSurvey.Sighting s : SpawnerSurvey.snapshot()) {
               BlockPos p = BlockPos.fromLong(s.position());
               double d2 = getMc().player.squaredDistanceTo(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
               if (!(d2 > this.range.value() * this.range.value()) && Projector.project(p.getX() + 0.5, p.getY() + 1.3, p.getZ() + 0.5, this.screen)) {
                  if (drawn++ >= this.max.intValue()) {
                     break;
                  }

                  Look.tag(
                     g,
                     mc.textRenderer,
                     s.mob() + " / " + Math.round(Math.sqrt(d2)) + "m" + (this.activation.value() ? " / default range 16m" : ""),
                     (int)this.screen[0],
                     (int)this.screen[1],
                     -13189
                  );
               }
            }
         }
      }
   }

   public static final class Notifier extends BaseModule {
      private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range", 96.0, 16.0, 192.0, 8.0));
      private final BaseSetting.Bool boxes = this.setting(new BaseSetting.Bool("Boxes", true));
      private final BaseSetting.Num max = this.setting(new BaseSetting.Num("Max boxes", 32.0, 1.0, 128.0, 1.0));
      private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.11F).wheel());
      private final Set<Long> announced = new LinkedHashSet<>();
      private World owner;
      private long lastAlert;

      public Notifier() {
         super("Spawner Notifier", "Labels spawners with what they spawn", Category.RENDER);
         SpawnerUtilities.notifier = this;
      }

      @Override
      public void onEnable() {
         this.announced.clear();
         this.owner = mc.world;
         this.lastAlert = 0L;
      }

      @Override
      public void onDisable() {
         this.announced.clear();
         this.owner = null;
      }

      @Override
      public void onTick() {
         if (this.owner != mc.world) {
            this.owner = mc.world;
            this.announced.clear();
         }

         if (getMc().player != null) {
            long now = System.nanoTime() / 1000000L;
            if (now - this.lastAlert >= 3000L) {
               for (SpawnerSurvey.Sighting s : SpawnerSurvey.snapshot()) {
                  BlockPos p = BlockPos.fromLong(s.position());
                  if (!(getMc().player.squaredDistanceTo(p.getX(), p.getY(), p.getZ()) > this.range.value() * this.range.value())
                     && !this.announced.contains(s.position())) {
                     this.announced.add(s.position());

                     while (this.announced.size() > 256) {
                        this.announced.remove(this.announced.iterator().next());
                     }

                     Notifications.info("Spawner found", s.mob() + " / " + p.getX() + ", " + p.getY() + ", " + p.getZ(), true);
                     this.lastAlert = now;
                     break;
                  }
               }
            }
         }
      }

      @Override
      public void onWorld() {
         if (this.boxes.value() && getMc().player != null) {
            int drawn = 0;

            for (SpawnerSurvey.Sighting s : SpawnerSurvey.snapshot()) {
               BlockPos p = BlockPos.fromLong(s.position());
               if (!(getMc().player.squaredDistanceTo(p.getX(), p.getY(), p.getZ()) > this.range.value() * this.range.value())) {
                  if (drawn++ >= this.max.intValue()) {
                     break;
                  }

                  WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, this.color.argb(220), this.color.argb(25), 1, false);
               }
            }
         }
      }
   }
}
