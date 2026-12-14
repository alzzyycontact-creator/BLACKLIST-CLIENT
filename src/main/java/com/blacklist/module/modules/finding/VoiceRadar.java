package com.blacklist.module.modules.finding;


import com.blacklist.basefinding.HudEditScreen;
import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.HudBox;
import com.blacklist.module.Category;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VoiceRadar extends BaseModule implements HudElement {
   private static final Map<UUID, Long> ACTIVE = new ConcurrentHashMap<>();
   private static volatile boolean enabled;
   private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Range (chunks)", 8.0, 1.0, 16.0, 1.0));
   private final BaseSetting.Num hold = this.setting(new BaseSetting.Num("Hold (seconds)", 5.0, 1.0, 30.0, 1.0));
   private final BaseSetting.Num x = this.setting(new BaseSetting.Num("HUD X", 12.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num y = this.setting(new BaseSetting.Num("HUD Y", 210.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num scale = this.setting(new BaseSetting.Num("HUD Scale", 1.0, 0.5, 2.0, 0.05));
   private List<String> rows = List.of();
   private Object world;

   public VoiceRadar() {
      super("Voice Radar", "Shows voice chat activity on the radar", Category.RENDER);
   }

   public static void received(UUID id) {
      if (enabled && id != null) {
         if (ACTIVE.size() < 128 || ACTIVE.containsKey(id)) {
            ACTIVE.put(id, System.nanoTime());
         }
      }
   }

   @Override
   public void onEnable() {
      ACTIVE.clear();
      enabled = true;
   }

   @Override
   public void onDisable() {
      enabled = false;
      ACTIVE.clear();
      this.rows = List.of();
      this.world = null;
   }

   @Override
   public void onTick() {
      if (this.world != mc.world) {
         ACTIVE.clear();
         this.rows = List.of();
         this.world = mc.world;
      }

      if (mc.world != null && mc.player != null) {
         long now = System.nanoTime();
         long ttl = this.hold.intValue() * 1000000000L;
         ACTIVE.entrySet().removeIf(e -> now - e.getValue() > ttl);
         ArrayList<String> out = new ArrayList<>();

         for (UUID id : ACTIVE.keySet()) {
            PlayerEntity p = mc.world.getPlayerByUuid(id);
            if (p != null && p != mc.player && !(p.getY() >= 0.0)) {
               ChunkPos c = p.getChunkPos();
               ChunkPos me = mc.player.getChunkPos();
               if (Math.abs((long)c.x - me.x) <= this.range.intValue() && Math.abs((long)c.z - me.z) <= this.range.intValue()) {
                  BlockPos pos = p.getBlockPos();
                  out.add(p.getName().getString() + "  " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
               }
            }
         }

         out.sort(String.CASE_INSENSITIVE_ORDER);
         this.rows = List.copyOf(out.subList(0, Math.min(8, out.size())));
      } else {
         ACTIVE.clear();
         this.rows = List.of();
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (!mc.options.hudHidden && (!this.rows.isEmpty() || HudEditScreen.editing())) {
         int px = this.drawX();
         int py = this.drawY();
         HudBox.frame(g, px, py, this.hudW(), this.hudH(), "Voice Radar", this.rows.size() + (this.rows.size() == 1 ? " player" : " players"));
         if (this.rows.isEmpty()) {
            HudBox.row(g, px, py, 0, "Nobody nearby", -7432797);
         }

         for (int i = 0; i < this.rows.size(); i++) {
            HudBox.row(g, px, py, i, this.rows.get(i), -920584);
         }
      }
   }

   @Override
   public BaseSetting.Num hudX() {
      return this.x;
   }

   @Override
   public BaseSetting.Num hudY() {
      return this.y;
   }

   @Override
   public BaseSetting.Num hudScale() {
      return this.scale;
   }

   @Override
   public int hudW() {
      return 220;
   }

   @Override
   public int hudH() {
      return HudBox.height(this.rows.size());
   }

   @Override
   public String hudName() {
      return this.getName();
   }
}
