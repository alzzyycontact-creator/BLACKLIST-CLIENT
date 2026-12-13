package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BoxVisibility;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EspStyle;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Draws targets only where they are actually visible.
 *
 * <p>A normal ESP paints a box through every wall, which is both obvious to a spectator and
 * useless in a fight: you cannot tell which of the two silhouettes is the one you can hit.
 * This one raycasts each target and fades the overlay in proportion to how much of it is
 * exposed, so a player behind a wall disappears, one in a doorway is a faint outline, and
 * one in the open is fully drawn.
 *
 * <p>The visibility test is {@link BoxVisibility}, which is deliberately a fixed nine rays
 * rather than a per-pixel check, so enabling this costs the same on a crowded screen as on
 * an empty one.
 */
public final class RaycastedEsp extends Module {
    private final NumberSetting range = addSetting(new NumberSetting(
            "Range", "Maximum target distance in blocks", 48.0, 4.0, 128.0, 4.0));
    private final NumberSetting minimum = addSetting(new NumberSetting(
            "Min Visible", "How much of a target must be exposed before it draws at all, in percent",
            25.0, 0.0, 100.0, 5.0));
    private final BooleanSetting fadeThrough = addSetting(new BooleanSetting(
            "Fade", "Fade the outline with how exposed the target is instead of hiding it outright", true));
    private final BooleanSetting playersOnly = addSetting(new BooleanSetting(
            "Players Only", "Skip mobs and other non-player targets", true));
    private final BooleanSetting boxes = addSetting(new BooleanSetting(
            "Boxes", "Outline each visible target", true));
    private final BooleanSetting names = addSetting(new BooleanSetting(
            "Names", "Write the target's name above it", true));
    private final EspStyle style;

    public RaycastedEsp() {
        super("Raycasted ESP", "Only draws targets you can actually see, so walls give nothing away",
                Category.RENDER, -1);
        this.style = new EspStyle(this::addSetting);
        style.visibility(() -> true, () -> true, () -> true, () -> false);
        WorldRenderEvents.END_MAIN.register(context -> this.render());
    }

    private void render() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        MinecraftClient client = this.getMc();
        if (client.player == null || client.world == null) {
            return;
        }
        double radius = this.range.getValue();
        double bar = this.minimum.getValue() / 100.0;
        boolean fade = this.fadeThrough.getValue();
        for (Entity entity : EspStyle.nearest(client.world.getEntities(), client.player, radius,
                64, candidate -> candidate instanceof LivingEntity living && living.isAlive()
                        && living != client.player
                        && (!this.playersOnly.getValue() || candidate instanceof PlayerEntity))) {
            Box box = EspStyle.interpolated(entity, client.getRenderTickCounter().getTickProgress(false));
            float exposed = BoxVisibility.fraction(box);
            if (exposed < bar) {
                continue;
            }
            // A fully exposed target draws at full strength; a barely exposed one is dimmed
            // rather than dropped, which is what keeps a doorway peek readable.
            double alpha = fade ? Math.max(0.25, exposed) : 1.0;
            int tint = entity instanceof PlayerEntity ? 0xFFFF6B6B : 0xFF9BE7FF;
            int colour = ColorUtil.alpha(tint, alpha);
            if (this.boxes.getValue()) {
                this.style.box(box, "Box", colour);
            }
            if (this.names.getValue()) {
                Vec3d label = new Vec3d(box.getCenter().x, box.maxY + 0.35, box.getCenter().z);
                this.style.label(label, entity.getName().getString(), colour);
            }
        }
    }
}
