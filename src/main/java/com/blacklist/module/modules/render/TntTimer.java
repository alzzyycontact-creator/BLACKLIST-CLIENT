package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Local TNT fuse overlay. It never changes the TNT or sends a packet. */
public final class TntTimer extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum TNT distance in blocks", 64.0, 8.0, 128.0, 4.0));
    private final NumberSetting max = addSetting(new NumberSetting("Max TNT", "Nearest primed TNT entities drawn", 64.0, 1.0, 256.0, 1.0));
    private final ModeSetting shape = addSetting(new ModeSetting("Style", "TNT outline style", "Corners", "Box", "Corners", "Filled"));
    private final BooleanSetting labels = addSetting(new BooleanSetting("Fuse Labels", "Show the remaining fuse in seconds above each TNT", true));
    private final BooleanSetting tracers = addSetting(new BooleanSetting("Tracers", "Draw a line from the camera to each TNT", false));
    private final EspStyle style;

    public TntTimer() {
        super("TNT Timer", "Shows primed TNT and its remaining fuse time", Category.RENDER, -1);
        style = new EspStyle(this::addSetting, true);
        style.visibility(() -> true, () -> true, () -> true, () -> shape.is("Filled"));
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> renderTnt());
    }

    private void renderTnt() {
        if (!isRuntimeActive() || !isInGame()) return;
        MinecraftClient client = getMc();
        double radius = range.getValue();
        Vec3d camera = client.gameRenderer.getCamera().getCameraPos();
        Box area = new Box(camera.x - radius, camera.y - radius, camera.z - radius,
                camera.x + radius, camera.y + radius, camera.z + radius);
        for (net.minecraft.entity.Entity entity : EspStyle.nearest(client.world.getEntities(), client.player, radius, max.getValue().intValue(),
                candidate -> candidate instanceof TntEntity)) {
            if (!(entity instanceof TntEntity tnt)) continue;
            float tick = client.getRenderTickCounter().getTickProgress(false);
            Box box = EspStyle.interpolated(tnt, tick);
            double distance = client.player.squaredDistanceTo(tnt);
            float seconds = Math.max(0.0f, tnt.getFuse() / 20.0f);
            double danger = 1.0 - Math.min(1.0, seconds / 4.0);
            int base = ColorUtil.mix(0xFFFFD166, 0xFFFF3B30, danger);
            int styled = style.color(0xFF66CCFF, Math.sqrt(distance), radius, danger, tnt.getId());
            int color = ColorUtil.alpha(base, Math.max(0.25, (styled >>> 24) / 255.0));
            style.box(box, shape.getValue(), color);
            Vec3d labelPos = new Vec3d(box.getCenter().x, box.maxY + 0.18, box.getCenter().z);
            if (labels.getValue()) style.label(labelPos, String.format(java.util.Locale.ROOT, "%.1fs", seconds), color);
            if (tracers.getValue()) style.line(camera, box.getCenter(), ColorUtil.fade(color, 0.55));
        }
    }
}
