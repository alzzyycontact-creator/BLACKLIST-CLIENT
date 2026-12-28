package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Names the player who threw each ender pearl, and how far it still has left to fall.
 *
 * <p>A pearl in flight is the only warning you get before someone arrives, so the name is
 * the useful part; the distance is what tells you whether it will land somewhere you can
 * reach. Both are drawn where the pearl is, not where the thrower is.
 */
public final class PearlNameTags
extends Module {
    private final BooleanSetting names = this.addSetting(new BooleanSetting(
            "Names", "Show who threw the pearl", true));
    private final BooleanSetting distance = this.addSetting(new BooleanSetting(
            "Distance", "Show how many blocks the pearl is from you", true));
    private final BooleanSetting ownerOnly = this.addSetting(new BooleanSetting(
            "Others Only", "Skip your own pearls", true));
    private final NumberSetting range = this.addSetting(new NumberSetting(
            "Range", "How far away a pearl is labelled", 64.0, 8.0, 256.0, 8.0));

    private final EspStyle style = new EspStyle(this::addSetting);

    public PearlNameTags() {
        super("Pearl Name Tags", "Names the player behind every ender pearl in flight",
                Category.RENDER, -1);
        WorldRenderEvents.END_MAIN.register(context -> this.draw());
    }

    private void draw() {
        MinecraftClient client = getMc();
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            return;
        }
        double limit = this.range.getValue();
        Vec3d eye = client.player.getEntityPos();
        for (Entity entity : world.getEntities()) {
            if (!(entity instanceof EnderPearlEntity pearl)) {
                continue;
            }
            if (pearl.getOwner() instanceof AbstractClientPlayerEntity owner) {
                if (this.ownerOnly.getValue() && owner == client.player) {
                    continue;
                }
            }
            if (pearl.getEntityPos().squaredDistanceTo(eye) > limit * limit) {
                continue;
            }
            StringBuilder label = new StringBuilder();
            if (this.names.getValue() && pearl.getOwner() != null) {
                label.append(pearl.getOwner().getName().getString());
            }
            if (this.distance.getValue()) {
                if (label.length() > 0) {
                    label.append(" \u00a77");
                }
                label.append(Math.round(Math.sqrt(pearl.getEntityPos().squaredDistanceTo(eye))))
                        .append('m');
            }
            if (label.length() == 0) {
                continue;
            }
            Box box = pearl.getBoundingBox();
            this.style.label(new Vec3d((box.minX + box.maxX) / 2.0, box.maxY + 0.35,
                    (box.minZ + box.maxZ) / 2.0), label.toString(), 0xFF9BE7FF);
        }
    }
}
