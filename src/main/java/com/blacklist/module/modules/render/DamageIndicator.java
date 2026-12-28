package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.DamageForecast;
import com.blacklist.render.EspStyle;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * The damage a hit would take off a target, written above them.
 *
 * <p>The number is the one the player is about to deal with their current weapon, so it
 * answers "is this trade winning" at a glance instead of after the swing. It is coloured
 * by the same three bands as the health readouts: green while the target would survive
 * comfortably, amber when the hit would put them under a third, red when it kills.
 *
 * <p>Nothing here reads from the server. The estimate uses the held item, armour and
 * status effects the client already knows about, which is why it can be drawn for a target
 * through a wall while staying honest about what it does and does not know.
 */
public final class DamageIndicator extends Module {
    private final NumberSetting range = addSetting(new NumberSetting(
            "Range", "Maximum distance in blocks", 48.0, 4.0, 128.0, 4.0));
    private final NumberSetting max = addSetting(new NumberSetting(
            "Max Targets", "Nearest targets labelled", 16.0, 1.0, 64.0, 1.0));
    private final BooleanSetting showHits = addSetting(new BooleanSetting(
            "Hits Left", "Append how many more hits of this size would kill", true));
    private final BooleanSetting showHealth = addSetting(new BooleanSetting(
            "Target Health", "Append the target's remaining health", true));
    private final BooleanSetting playersOnly = addSetting(new BooleanSetting(
            "Players Only", "Skip mobs and other non-player targets", true));
    private final EspStyle style;

    public DamageIndicator() {
        super("Damage Indicator", "Shows the damage a hit would deal above each target", Category.RENDER, -1);
        style = new EspStyle(this::addSetting, true);
        style.visibility(() -> true, () -> true, () -> true, () -> false);
        WorldRenderEvents.END_MAIN.register(context -> renderLabels());
    }

    private void renderLabels() {
        if (!isRuntimeActive() || !isInGame()) {
            return;
        }
        MinecraftClient client = getMc();
        PlayerEntity self = client.player;
        if (self == null) {
            return;
        }
        double radius = range.getValue();
        boolean onlyPlayers = playersOnly.getValue();
        for (Entity entity : EspStyle.nearest(client.world.getEntities(), self, radius,
                max.getValue().intValue(), candidate -> candidate instanceof LivingEntity living
                        && living.isAlive() && living != self
                        && (!onlyPlayers || candidate instanceof PlayerEntity))) {
            if (!(entity instanceof LivingEntity target)) {
                continue;
            }
            float damage = DamageForecast.melee(self, target);
            if (damage <= 0.0f) {
                continue;
            }
            int tint = DamageForecast.tint(damage, target);
            Vec3d label = new Vec3d(target.getX(), target.getBoundingBox().maxY + 0.45, target.getZ());
            style.label(label, describe(damage, target), ColorUtil.alpha(tint, 1.0));
        }
    }

    /**
     * Builds the label text.
     *
     * <p>Kept short on purpose: a label over a moving target has to be readable in a
     * fraction of a second, so the damage leads and the supporting numbers follow only
     * when the player asked for them.
     */
    private String describe(float damage, LivingEntity target) {
        StringBuilder text = new StringBuilder();
        text.append(String.format(java.util.Locale.ROOT, "%.1f", damage));
        if (showHits.getValue()) {
            int hits = DamageForecast.hitsToKill(damage, target);
            text.append(hits >= 99 ? " -" : " " + hits + "h");
        }
        if (showHealth.getValue()) {
            text.append(String.format(java.util.Locale.ROOT, " / %.1f", DamageForecast.health(target)));
        }
        return text.toString();
    }
}
