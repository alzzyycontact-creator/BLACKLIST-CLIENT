package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;
import com.blacklist.basefinding.HudBox;
import com.blacklist.basefinding.DonutGoliaths;
import com.blacklist.basefinding.WorldGfx;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public final class MediaBaseFinder extends BaseModule implements HudElement {
   private final BaseSetting.Bool notifications = this.setting(new BaseSetting.Bool("Notifications", true));
   private final BaseSetting.Bool visibleMarkers = this.setting(new BaseSetting.Bool("Visible player markers", true));
   private final BaseSetting.Num refreshTicks = this.setting(new BaseSetting.Num("Refresh ticks", 20.0, 5.0, 100.0, 5.0));
   private final BaseSetting.Num x = this.setting(new BaseSetting.Num("HUD X", 240.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num y = this.setting(new BaseSetting.Num("HUD Y", 60.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num scale = this.setting(new BaseSetting.Num("HUD Scale", 1.0, 0.5, 2.0, 0.05));
   private List<MediaBaseFinder.Candidate> candidates = List.of();
   private Object lastLevel;
   private String status = "Waiting for server";
   private int tick;
   private final Set<String> announced = new HashSet<>();

   public MediaBaseFinder() {
      super("Media Base Finder", "Finds bases from media coverage in the tab list", Category.RENDER);
   }

   @Override
   public void onDisable() {
      this.candidates = List.of();
      this.announced.clear();
      this.lastLevel = null;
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
   public boolean selfScaled() {
      return true;
   }

   @Override
   public int hudW() {
      return Math.round(240.0F * (float)this.scale.value());
   }

   @Override
   public int hudH() {
      return Math.round(HudBox.height(1 + Math.min(4, this.candidates.size())) * (float)this.scale.value());
   }

   @Override
   public String hudName() {
      return this.getName();
   }

   @Override
   public void onTick() {
      if (mc.player != null && mc.world != null && mc.getNetworkHandler() != null) {
         if (this.lastLevel != mc.world) {
            this.lastLevel = mc.world;
            this.announced.clear();
         }

         if (++this.tick % this.refreshTicks.intValue() == 0) {
            if (!this.isDonutServer()) {
               this.candidates = List.of();
               this.status = "Not on DonutSMP";
            } else if (mc.world.getRegistryKey() != World.OVERWORLD) {
               this.candidates = List.of();
               this.status = "Overworld only";
            } else {
               DonutGoliaths.Goliath goliath = DonutGoliaths.at(mc.player.getX(), mc.player.getZ());
               if (goliath == null) {
                  this.candidates = List.of();
                  this.status = "Outside known goliath grid";
               } else {
                  Set<String> online = new HashSet<>();

                  for (PlayerListEntry info : mc.getNetworkHandler().getPlayerList()) {
                     if (info.getProfile() != null && info.getProfile().name() != null) {
                        online.add(info.getProfile().name().toLowerCase(Locale.ROOT));
                     }
                  }

                  Map<String, PlayerEntity> visible = new HashMap<>();

                  for (PlayerEntity player : mc.world.getPlayers()) {
                     if (player != mc.player) {
                        visible.put(player.getName().getString().toLowerCase(Locale.ROOT), player);
                     }
                  }

                  ArrayList<MediaBaseFinder.Candidate> next = new ArrayList<>();

                  for (Team team : mc.world.getScoreboard().getTeams()) {
                     if (isMediaTeam(team)) {
                        for (String member : team.getPlayerList()) {
                           if (!member.equalsIgnoreCase(mc.player.getName().getString())) {
                              String key = member.toLowerCase(Locale.ROOT);
                              PlayerEntity playerx = visible.get(key);
                              next.add(new MediaBaseFinder.Candidate(member, online.contains(key), playerx, team.getName()));
                           }
                        }
                     }
                  }

                  next.sort(Comparator.comparing(MediaBaseFinder.Candidate::name, String.CASE_INSENSITIVE_ORDER));
                  this.candidates = List.copyOf(next);
                  this.status = goliath.label() + " • " + this.candidates.size() + " media-team names";
                  if (this.notifications.value()) {
                     for (MediaBaseFinder.Candidate candidate : this.candidates) {
                        String key = goliath.label() + "/" + candidate.name;
                        if (candidate.visible != null && this.announced.add(key)) {
                           mc.player
                              .sendMessage(
                                 Text.literal(
                                    "[Media Finder] "
                                       + candidate.name
                                       + " is in your loaded world at "
                                       + candidate.visible.getBlockPos().getX()
                                       + " "
                                       + candidate.visible.getBlockPos().getY()
                                       + " "
                                       + candidate.visible.getBlockPos().getZ()
                                 ),
                                 false
                              );
                        }
                     }

                     while (this.announced.size() > 256) {
                        this.announced.remove(this.announced.iterator().next());
                     }
                  }
               }
            }
         }
      } else {
         this.candidates = List.of();
         this.status = "Waiting for server";
      }
   }

   private boolean isDonutServer() {
      ServerInfo server = mc.getCurrentServerEntry();
      return server != null && server.address != null && server.address.toLowerCase(Locale.ROOT).contains("donut");
   }

   private static boolean isMediaTeam(Team team) {
      String name = team.getName();
      String decorations = team.getPrefix().getString() + " " + team.getSuffix().getString();
      return name.startsWith("09-") || decorations.contains("\ud83d\udcf9");
   }

   @Override
   public void onWorld() {
      if (this.visibleMarkers.value()) {
         int drawn = 0;

         for (MediaBaseFinder.Candidate candidate : this.candidates) {
            if (drawn >= 32) {
               break;
            }

            PlayerEntity player = candidate.visible;
            if (player != null && player != mc.player) {
               Box box = player.getBoundingBox().expand(0.06);
               WorldGfx.cornerBox(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, -40233, 587162327, 1, 1.5);
               drawn++;
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (!mc.options.hudHidden) {
         int xx = HudElement.clampX(this.x, this.hudW());
         int yy = HudElement.clampY(this.y, this.hudH());
         int count = Math.min(4, this.candidates.size());
         float s = (float)this.scale.value();
         int w = 240;
         int h = HudBox.height(1 + count);
         g.getMatrices().pushMatrix();
         g.getMatrices().translate(xx, yy);
         g.getMatrices().scale(s, s);
         HudBox.frame(g, 0, 0, w, h, "Media Base Finder", count > 0 ? count + " found" : null);
         HudBox.row(g, 0, 0, 0, mc.textRenderer.trimToWidth(this.status, w - 14), -7432797);

         for (int i = 0; i < count; i++) {
            MediaBaseFinder.Candidate candidate = this.candidates.get(i);
            String where = candidate.visible != null ? "nearby" : (candidate.online ? "in tab" : "team only");
            HudBox.row(g, 0, 0, i + 1, candidate.name, candidate.visible != null ? -14249 : -920584, where, -7432797);
         }

         g.getMatrices().popMatrix();
      }
   }

   private record Candidate(String name, boolean online, PlayerEntity visible, String team) {
   }
}
