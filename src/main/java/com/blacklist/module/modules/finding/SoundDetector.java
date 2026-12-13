package com.blacklist.module.modules.finding;

import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.HudBox;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.SoundDetectorSettings;
import dev.donut.client.sound.SoundDetectorController;
import dev.donut.client.sound.SoundIncident;


import com.blacklist.module.Category;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;


import com.blacklist.basefinding.WorldGfx;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class SoundDetector extends BaseModule implements HudElement {
   private static final Gson GSON = new GsonBuilder().create();
   private static SoundDetector instance;
   private final ClientConfig soundConfig;
   private final SoundDetectorController controller;
   private final BaseSetting.Bool containers = this.setting(new BaseSetting.Bool("Containers", true));
   private final BaseSetting.Bool machinery = this.setting(new BaseSetting.Bool("Machinery", true));
   private final BaseSetting.Bool playersOnly = this.setting(new BaseSetting.Bool("Players only", false));
   private final BaseSetting.Bool clientSounds = this.setting(new BaseSetting.Bool("Client-derived sounds", false));
   private final BaseSetting.Bool chat = this.setting(new BaseSetting.Bool("Chat alerts", false));
   private final BaseSetting.Bool chime = this.setting(new BaseSetting.Bool("Sound alerts", true));
   private final BaseSetting.Bool markers = this.setting(new BaseSetting.Bool("World markers", false));
   private final BaseSetting.Bool coordinates = this.setting(new BaseSetting.Bool("Show coordinates", false));
   private final BaseSetting.Bool hideNames = this.setting(new BaseSetting.Bool("Hide actor names", false));
   private final BaseSetting.Bool radarHud = this.setting(new BaseSetting.Bool("Sound history HUD", true));
   private final BaseSetting.Num range = this.setting(new BaseSetting.Num("Detection range", 128.0, 0.0, 512.0, 8.0));
   private final BaseSetting.Num warnScore = this.setting(new BaseSetting.Num("Warning score", 50.0, 1.0, 100.0, 1.0));
   private final BaseSetting.Num historyLimit = this.setting(new BaseSetting.Num("History limit", 500.0, 1.0, 2000.0, 25.0));
   private final BaseSetting.Num x = this.setting(new BaseSetting.Num("X", 12.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num y = this.setting(new BaseSetting.Num("Y", 170.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num scale = this.setting(new BaseSetting.Num("HUD scale", 1.0, 0.5, 2.0, 0.05));
   private String lastPersisted;

   public SoundDetector() {
      super("Sound Detector", "Reports sounds that suggest a player nearby", Category.RENDER);
      instance = this;
      this.soundConfig = PameskaSoundSettingsStore.load();
      this.soundConfig.soundDetector.enabled = false;
      this.controller = new SoundDetectorController(this.soundConfig);
      this.pushSettingsToUi();
      this.pullSettings();
      this.setting(new BaseSetting.Button("Show recent evidence", this::showEvidence));
      this.setting(new BaseSetting.Button("Clear sound history", this.controller::clearHistory));
      this.setting(new BaseSetting.Button("Export sound history", this::exportHistory));
      this.setting(new BaseSetting.Button("Export sound catalog", this::exportCatalog));
      this.lastPersisted = GSON.toJson(this.soundConfig);
   }

   public static void disconnected() {
      if (instance != null) {
         instance.controller.disconnect();
         instance.persistIfChanged(true);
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
   public boolean selfScaled() {
      return true;
   }

   @Override
   public int hudW() {
      return Math.round(240.0F * (float)this.scale.value());
   }

   @Override
   public int hudH() {
      return Math.round(HudBox.height(1) * (float)this.scale.value());
   }

   @Override
   public String hudName() {
      return this.getName();
   }

   @Override
   public void onEnable() {
      this.soundConfig.soundDetector.enabled = true;
      this.pullSettings();
      this.persistIfChanged(true);
   }

   @Override
   public void onDisable() {
      this.soundConfig.soundDetector.enabled = false;
      this.controller.disconnect();
      this.persistIfChanged(true);
   }

   @Override
   public void onTick() {
      if (mc.player != null && mc.world != null) {
         this.pullSettings();
         this.controller.tick(mc);
         this.persistIfChanged(false);
      } else {
         this.controller.tick(mc);
      }
   }

   private void pullSettings() {
      SoundDetectorSettings settings = this.soundConfig.soundDetector;
      settings.enabled = this.isEnabled();
      settings.range = this.range.value();
      settings.warningThreshold = this.warnScore.intValue();
      settings.historyLimit = this.historyLimit.intValue();
      settings.playersOnly = this.playersOnly.value();
      settings.includeClientDerived = this.clientSounds.value();
      settings.popup = true;
      settings.chat = this.chat.value();
      settings.chime = this.chime.value();
      settings.worldMarkers = this.markers.value();
      settings.showCoordinates = this.coordinates.value();
      settings.hideCoordinates = !this.coordinates.value();
      settings.hideNames = this.hideNames.value();
      settings.categories.put("containers", this.containers.value());

      for (String category : List.of("machinery", "switches", "music")) {
         settings.categories.put(category, this.machinery.value());
      }

      settings.categories.put("workstations", this.machinery.value());
      if (mc.options != null) {
         this.soundConfig.showHud = !mc.options.hudHidden;
      }

      // The original read a "Username Hider" module to decide whether the sound list should
      // show who was heard. This client keeps that decision in the chat itself, so the flag
      // stays off and names are always reported as heard.
      this.soundConfig.nameHider.enabled = false;

      settings.sanitize();
   }

   private void pushSettingsToUi() {
      SoundDetectorSettings settings = this.soundConfig.soundDetector;
      this.containers.value() = settings.categoryEnabled("containers");
      this.machinery.value() = settings.categoryEnabled("machinery")
         || settings.categoryEnabled("switches")
         || settings.categoryEnabled("music")
         || settings.categoryEnabled("workstations");
      this.playersOnly.value() = settings.playersOnly;
      this.clientSounds.value() = settings.includeClientDerived;
      this.chat.value() = settings.chat;
      this.chime.value() = settings.chime;
      this.markers.value() = settings.worldMarkers;
      this.coordinates.value() = settings.showCoordinates && !settings.hideCoordinates;
      this.hideNames.value() = settings.hideNames;
      this.radarHud.value() = true;
      this.range.value() = settings.range;
      this.warnScore.value() = settings.warningThreshold;
      this.historyLimit.value() = settings.historyLimit;
   }

   private void persistIfChanged(boolean force) {
      String current = GSON.toJson(this.soundConfig);
      if (force || !current.equals(this.lastPersisted)) {
         PameskaSoundSettingsStore.save(this.soundConfig);
         this.lastPersisted = current;
      }
   }

   private void showEvidence() {
      if (mc.player != null) {
         List<SoundIncident> history = this.controller.history();
         if (history.isEmpty()) {
            this.say("No recorded sound events yet.");
         } else {
            for (SoundIncident incident : history.stream().limit(6L).toList()) {
               String where = incident.located()
                  ? String.format(Locale.ROOT, " @ %.1f %.1f %.1f", incident.x(), incident.y(), incident.z())
                  : " @ unknown position";
               this.say(incident.label() + where + " · " + incident.reason() + " · score " + incident.score());
            }
         }
      }
   }

   private void exportHistory() {
      try {
         this.say("History exported to " + this.controller.exportHistory());
      } catch (IOException var2) {
         this.say("Could not export sound history: " + var2.getMessage());
      }
   }

   private void exportCatalog() {
      try {
         this.say("Catalog exported to " + this.controller.exportCatalog());
      } catch (IOException var2) {
         this.say("Could not export sound catalog: " + var2.getMessage());
      }
   }

   private void say(String text) {
      if (mc.player != null) {
         mc.player.sendMessage(Text.literal("[Sound Detector] " + text), false);
      }
   }

   @Override
   public void onWorld() {
      if (this.markers.value()) {
         for (SoundIncident incident : this.controller.markers()) {
            int rgb = incident.priority() == SoundIncident.Priority.CRITICAL
               ? -42649
               : (incident.priority() == SoundIncident.Priority.WARNING ? -14249 : -10364732);
            double r = 0.18;
            WorldGfx.box(
               incident.x() - r,
               incident.y() - r,
               incident.z() - r,
               incident.x() + r,
               incident.y() + r,
               incident.z() + r,
               rgb,
               rgb & 16777215 | 805306368,
               1,
               false
            );
         }
      }
   }

   @Override
   public void onHud(DrawContext graphics) {
      if (this.radarHud.value() && mc.player != null) {
         List<SoundIncident> history = this.controller.history().stream().limit(4L).toList();
         float s = (float)this.scale.value();
         int panelWidth = 240;
         int panelHeight = HudBox.height(history.size());
         int left = HudElement.clampX(this.x, Math.round(panelWidth * s));
         int top = HudElement.clampY(this.y, Math.round(panelHeight * s));
         graphics.getMatrices().pushMatrix();
         graphics.getMatrices().translate(left, top);
         graphics.getMatrices().scale(s, s);
         HudBox.frame(graphics, 0, 0, panelWidth, panelHeight, "Sound Detector", history.size() + " recent");
         if (history.isEmpty()) {
            HudBox.row(graphics, 0, 0, 0, "Quiet", -7432797);
         }

         int i = 0;

         for (SoundIncident incident : history) {
            String row = incident.label();
            if (this.coordinates.value() && incident.located()) {
               row = row + String.format(Locale.ROOT, "  %.0f %.0f %.0f", incident.x(), incident.y(), incident.z());
            }

            row = mc.textRenderer.trimToWidth(row, panelWidth - 16);
            int color = incident.priority() == SoundIncident.Priority.CRITICAL
               ? -43928
               : (incident.priority() == SoundIncident.Priority.WARNING ? -14249 : -920584);
            HudBox.row(graphics, 0, 0, i++, row, color);
         }

         graphics.getMatrices().popMatrix();
      }
   }
}
