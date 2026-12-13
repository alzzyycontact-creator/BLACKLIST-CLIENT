package com.blacklist.module.modules.finding;


import com.blacklist.basefinding.CommandManager;
import com.blacklist.basefinding.Look;
import com.blacklist.basefinding.Gfx;
import com.blacklist.module.Category;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;



import com.blacklist.basefinding.Projector;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;

public class LogoutSpots extends BaseModule {
   private static LogoutSpots instance;
   private final BaseSetting.Num keepMinutes = this.setting(new BaseSetting.Num("Keep for (min)", 30.0, 1.0, 240.0, 1.0));
   private final BaseSetting.Num maxSpots = this.setting(new BaseSetting.Num("Max spots", 20.0, 1.0, 100.0, 1.0));
   private final BaseSetting.Num maxDistance = this.setting(new BaseSetting.Num("Max distance (0=any)", 0.0, 0.0, 3000.0, 100.0));
   private final BaseSetting.Bool chatMessage = this.setting(new BaseSetting.Bool("Chat message", true));
   private final BaseSetting.Bool ghostBox = this.setting(new BaseSetting.Bool("Ghost box", true));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.08F).wheel());
   private final Map<UUID, LogoutSpots.Seen> seen = new HashMap<>();
   private final Map<UUID, LogoutSpots.Pending> pending = new HashMap<>();
   private final List<LogoutSpots.Spot> spots = new ArrayList<>();
   private String lastKey = "";
   private int tick;
   private final double[] o = new double[2];

   public LogoutSpots() {
      super("Logout Spots bf", "Marks where a player was standing when they disconnected", Category.RENDER);
      instance = this;
      this.setting(new BaseSetting.Button("Clear spots", this::clear));
   }

   public static LogoutSpots get() {
      return instance;
   }

   private String worldKey() {
      String server = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "singleplayer";
      String dim = mc.world != null ? mc.world.getRegistryKey().getValue().toString() : "?";
      return server + "|" + dim;
   }

   public void clear() {
      this.spots.clear();
      CommandManager.say("Logout spots cleared.");
   }

   public void listInChat() {
      String k = this.worldKey();
      int n = 0;
      long now = System.currentTimeMillis();

      for (LogoutSpots.Spot s : this.spots) {
         if (s.key.equals(k)) {
            CommandManager.say(s.name + ": " + (int)s.x + " " + (int)s.y + " " + (int)s.z + "  (" + ago(now - s.time) + " ago)");
            n++;
         }
      }

      if (n == 0) {
         CommandManager.say("No logout spots in this world.");
      }
   }

   @Override
   public void onDisable() {
      this.seen.clear();
      this.pending.clear();
   }

   @Override
   public void onTick() {
      if (mc.world != null && getMc().player != null && mc.getNetworkHandler() != null) {
         String k = this.worldKey();
         if (!k.equals(this.lastKey)) {
            this.lastKey = k;
            this.seen.clear();
            this.pending.clear();
         }

         this.tick++;
         Set<UUID> now = new HashSet<>();

         for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p != getMc().player) {
               UUID id = p.getUuid();
               now.add(id);
               this.seen.put(id, new LogoutSpots.Seen(p.getName().getString(), p.getX(), p.getY(), p.getZ()));
               this.pending.remove(id);
            }
         }

         for (Entry<UUID, LogoutSpots.Seen> e : this.seen.entrySet()) {
            if (!now.contains(e.getKey()) && !this.pending.containsKey(e.getKey())) {
               this.pending.put(e.getKey(), new LogoutSpots.Pending(e.getValue(), this.tick));
            }
         }

         Iterator<Entry<UUID, LogoutSpots.Pending>> it = this.pending.entrySet().iterator();

         while (it.hasNext()) {
            Entry<UUID, LogoutSpots.Pending> ex = it.next();
            if (now.contains(ex.getKey())) {
               it.remove();
            } else if (this.tick - ex.getValue().since() >= 40) {
               it.remove();
               this.seen.remove(ex.getKey());
               if (mc.getNetworkHandler().getPlayerListEntry(ex.getKey()) == null) {
                  this.record(ex.getValue().seen());
               }
            }
         }

         this.seen.keySet().removeIf(idx -> !now.contains(idx) && !this.pending.containsKey(idx));
      }
   }

   private void record(LogoutSpots.Seen s) {
      this.spots.add(new LogoutSpots.Spot(s.name(), this.worldKey(), s.x(), s.y(), s.z(), System.currentTimeMillis()));
      int limit = this.maxSpots.intValue();

      while (this.spots.size() > limit) {
         this.spots.remove(0);
      }

      if (this.chatMessage.value()) {
         CommandManager.say(s.name() + " logged out at " + (int)s.x() + " " + (int)s.y() + " " + (int)s.z());
      }
   }

   private static String ago(long ms) {
      long s = ms / 1000L;
      if (s < 60L) {
         return s + "s";
      } else {
         long m = s / 60L;
         return m < 60L ? m + "m" : m / 60L + "h " + m % 60L + "m";
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (!this.spots.isEmpty()) {
         long now = System.currentTimeMillis();
         long maxMs = this.keepMinutes.intValue() * 60000L;
         this.spots.removeIf(sx -> now - sx.time > maxMs);
         String k = this.worldKey();
         TextRenderer tr = mc.textRenderer;
         int rgb = this.color.rgb();
         int col = 0xFF000000 | rgb;
         int shade = this.ghostBox.value() ? Look.withAlpha(rgb, 38) : 0;
         double md = this.maxDistance.value();

         for (LogoutSpots.Spot s : this.spots) {
            if (s.key.equals(k)) {
               double dx = s.x - Projector.camPos.x;
               double dy = s.y - Projector.camPos.y;
               double dz = s.z - Projector.camPos.z;
               double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (!(md > 0.0) || !(dist > md)) {
                  if (this.ghostBox.value()) {
                     Gfx.cube(g, s.x - 0.3, s.y, s.z - 0.3, s.x + 0.3, s.y + 1.8, s.z + 0.3, 1, col, shade, true);
                  }

                  if (Projector.project(s.x, s.y + 2.1, s.z, this.o)) {
                     String text = s.name + "  " + ago(now - s.time) + " ago  " + Math.round(dist) + "m";
                     Look.tagClamped(g, tr, text, (int)this.o[0], (int)this.o[1] - 14, col);
                  }
               }
            }
         }
      }
   }

   private record Pending(LogoutSpots.Seen seen, int since) {
   }

   private record Seen(String name, double x, double y, double z) {
   }

   private static final class Spot {
      final String name;
      final String key;
      final double x;
      final double y;
      final double z;
      final long time;

      Spot(String name, String key, double x, double y, double z, long time) {
         this.getName() = name;
         this.key = key;
         this.x = x;
         this.y = y;
         this.z = z;
         this.time = time;
      }
   }
}
