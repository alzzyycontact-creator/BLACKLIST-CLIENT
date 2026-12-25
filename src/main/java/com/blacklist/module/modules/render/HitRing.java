package com.blacklist.module.modules.render;

import com.blacklist.gui.HudServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.Theme;
import java.util.ArrayDeque;
import java.util.Iterator;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

/**
 * Clarity-style hit ring: an expanding ring blooms from the crosshair on every
 * swing (or only on landed hits) and fades as it grows.
 */
public final class HitRing extends Module {
    private static HitRing instance;
    private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Maximum ring radius in pixels", 22.0, 6.0, 48.0, 1.0));
    private final NumberSetting duration = this.addSetting(new NumberSetting("Duration", "Milliseconds until the ring fades out", 400.0, 150.0, 900.0, 10.0));
    private final NumberSetting thickness = this.addSetting(new NumberSetting("Thickness", "Ring width in pixels", 2.0, 1.0, 6.0, 1.0));
    private final BooleanSetting onlyOnHit = this.addSetting(new BooleanSetting("Only On Hit", "Expand the ring only when an attack lands", false));
    private final BooleanSetting themeColor = this.addSetting(new BooleanSetting("Theme Color", "Follow the interface accent color", true));
    private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Ring color and opacity", -1));
    private final ArrayDeque<Long> rings = new ArrayDeque<Long>();
    private float prevSwing;

    public HitRing() {
        super("Hit Ring", "Expands a ring from your crosshair whenever you attack", Category.RENDER, -1);
        instance = this;
        this.color.visibleWhen(() -> !Boolean.TRUE.equals(this.themeColor.getValue()));
        HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"hitring"), (drawContext, renderTickCounter) -> {
            MinecraftClient mc = HitRing.getMc();
            if (mc == null || mc.player == null) {
                return;
            }
            float swing = mc.player.getHandSwingProgress(1.0f);
            if (!Boolean.TRUE.equals(this.onlyOnHit.getValue()) && this.prevSwing <= 0.0f && swing > 0.0f) {
                this.trigger();
            }
            this.prevSwing = swing;
            if (this.rings.isEmpty()) {
                return;
            }
            DrawContext routed = HudServices.route(drawContext);
            if (routed == null) {
                this.rings.clear();
                return;
            }
            if (!this.isOperational() || !this.isInGame() || mc.options.hudHidden
                    || !mc.options.getPerspective().isFirstPerson()
                    || mc.currentScreen != null && mc.currentScreen.getClass() != ChatScreen.class) {
                return;
            }
            double cx = mc.getWindow().getScaledWidth() / 2.0;
            double cy = mc.getWindow().getScaledHeight() / 2.0;
            long now = System.nanoTime();
            double durMs = (Double)this.duration.getValue();
            int base = Boolean.TRUE.equals(this.themeColor.getValue()) ? Theme.accent : (Integer)this.color.getValue();
            int thick = ((Double)this.thickness.getValue()).intValue();
            Iterator<Long> it = this.rings.iterator();
            while (it.hasNext()) {
                long born = it.next();
                double p = (double)(now - born) / 1000000.0 / durMs;
                if (p >= 1.0) {
                    it.remove();
                    continue;
                }
                if (p < 0.0) {
                    continue;
                }
                double ease = 1.0 - Math.pow(1.0 - p, 3.0);
                double radius = Math.max(1.5, (Double)this.size.getValue() * ease);
                int alpha = (int)(255.0 * (1.0 - p));
                int col = (alpha << 24) | (base & 0xFFFFFF);
                int segs = 40;
                for (int i = 0; i < segs; i++) {
                    double a1 = (double)i / (double)segs * Math.PI * 2.0;
                    double a2 = (double)(i + 1) / (double)segs * Math.PI * 2.0;
                    int x1 = (int)Math.round(cx + Math.cos(a1) * radius);
                    int y1 = (int)Math.round(cy + Math.sin(a1) * radius);
                    int x2 = (int)Math.round(cx + Math.cos(a2) * radius);
                    int y2 = (int)Math.round(cy + Math.sin(a2) * radius);
                    routed.fill(Math.min(x1, x2) - thick / 2, Math.min(y1, y2) - thick / 2,
                            Math.max(x1, x2) + thick / 2 + 1, Math.max(y1, y2) + thick / 2 + 1, col);
                }
                if (p < 0.3) {
                    int dot = (int)(alpha * 0.8) << 24 | (base & 0xFFFFFF);
                    routed.fill((int)cx - 1, (int)cy - 1, (int)cx + 2, (int)cy + 2, dot);
                }
            }
        });
    }

    public static HitRing getInstance() {
        return instance;
    }

    public void onAttack(Entity entity) {
        if (entity != null && Boolean.TRUE.equals(this.onlyOnHit.getValue())) {
            this.trigger();
        }
    }

    public void trigger() {
        if (this.isOperational()) {
            this.rings.addLast(System.nanoTime());
        }
    }

    @Override
    public void onEnable() {
        this.rings.clear();
        this.prevSwing = 0.0f;
    }

    @Override
    public void onDisable() {
        this.rings.clear();
        this.prevSwing = 0.0f;
    }
}
