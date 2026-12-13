package com.blacklist.module.modules.finding;


import com.blacklist.basefinding.LightDebugScanner;
import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.HudBox;
import com.blacklist.module.Category;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;


import com.blacklist.basefinding.WorldGfx;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.gui.DrawContext;

public final class LightDebug extends BaseModule implements HudElement {
   private final BaseSetting.Num radius = this.setting(new BaseSetting.Num("Scan radius", 4.0, 1.0, 12.0, 1.0));
   private final BaseSetting.Num minLight = this.setting(new BaseSetting.Num("Minimum light", 8.0, 1.0, 15.0, 1.0));
   private final BaseSetting.Bool denoise = this.setting(new BaseSetting.Bool("Denoise", true));
   private final BaseSetting.Num maxBoxes = this.setting(new BaseSetting.Num("Max regions", 2048.0, 64.0, 8192.0, 64.0));
   private final BaseSetting.Hue color = this.setting(new BaseSetting.Hue("Color", 0.59F).wheel());
   private final BaseSetting.Bool statusHud = this.setting(new BaseSetting.Bool("Status HUD", true));
   private final BaseSetting.Num x = this.setting(new BaseSetting.Num("HUD X", 12.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num y = this.setting(new BaseSetting.Num("HUD Y", 170.0, 0.0, 4000.0, 1.0));
   private final LightDebugScanner scanner = new LightDebugScanner();

   public LightDebug() {
      super("Light Debug", "Shows the light level of every block around you", Category.RENDER);
   }

   @Override
   public List<HudElement> hudElements() {
      return this.statusHud.value() ? List.of(this) : List.of();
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
   public int hudW() {
      return 240;
   }

   @Override
   public int hudH() {
      return HudBox.height(1);
   }

   @Override
   public String hudName() {
      return this.getName();
   }

   @Override
   public void onTick() {
      this.scanner.tick(mc, this.isEnabled(), this.radius.intValue(), this.minLight.intValue(), this.denoise.value());
   }

   @Override
   public void onDisable() {
      this.scanner.clear();
   }

   @Override
   public void onWorld() {
      if (this.isEnabled()) {
         if (mc.player != null) {
            double px = mc.player.getX();
            double py = mc.player.getY();
            double pz = mc.player.getZ();
            double reach = (this.radius.intValue() + 1) * 16.0;
            int budget = this.maxBoxes.intValue();

            for (Entry<Integer, int[]> entry : this.scanner.snapshot().entrySet()) {
               int fill = LightDebugScanner.fillColor(-973078528 | this.color.rgb(), entry.getKey());
               int rgb = fill & 16777215;
               int alpha = Math.max(40, (fill >>> 24) / 2);
               int[] m = entry.getValue();
               int perLevel = Math.max(64, budget / Math.max(1, this.scanner.snapshot().size()));
               int i = 0;

               for (int n = 0; i < m.length && n < perLevel; i += 5) {
                  double x = m[i];
                  double y = m[i + 1];
                  double z = m[i + 2];
                  if (!(Math.abs(x - px) > reach) && !(Math.abs(z - pz) > reach)) {
                     WorldGfx.ghostBlock(x, y, z, x + m[i + 3], y + 1.0, z + 1.0, rgb, alpha, m[i + 4]);
                     n++;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onHud(DrawContext graphics) {
      if (this.statusHud.value() && mc.player != null && !mc.options.hudHidden) {
         int left = HudElement.clampX(this.x, this.hudW());
         int top = HudElement.clampY(this.y, this.hudH());
         HudBox.frame(graphics, left, top, this.hudW(), this.hudH(), "Light Debug");
         HudBox.row(graphics, left, top, 0, mc.textRenderer.trimToWidth(this.scanner.status(), this.hudW() - 14), -920584);
      }
   }
}
