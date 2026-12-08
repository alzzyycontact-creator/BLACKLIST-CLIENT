package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.debug.gizmo.TextGizmo;

/** A client-only money flex. It does not alter scoreboards, chat or economy data. */
public final class ChristmasCash extends Module {
    private static boolean hudRegistered;
    private final NumberSetting amount = addSetting(new NumberSetting("Amount", "Local amount shown by the flex", 1_000_000.0, 0.0, 1.0E12, 1_000.0).compactAmount());
    private final BooleanSetting hud = addSetting(new BooleanSetting("HUD", "Show the amount in the top-right corner", true));
    private final BooleanSetting world = addSetting(new BooleanSetting("World Label", "Show the amount above your character", true));
    private final BooleanSetting selfOnly = addSetting(new BooleanSetting("Only In World", "Hide the HUD while a screen is open", true));

    public ChristmasCash() {
        super("Christmas Cash", "Client-side Christmas money flex; no server or economy changes", Category.VISUALS, -1);
        amount.onChange(value -> BlacklistLog.debug("ChristmasCash", "Local flex amount changed"));
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> drawWorldLabel());
        if (!hudRegistered) {
            hudRegistered = true;
            HudElementRegistry.addLast(Identifier.of("blacklist-client", "christmas_cash"), this::drawHud);
        }
    }

    private String value() {
        return "$" + amount.getDisplayValue();
    }

    private void drawWorldLabel() {
        if (!isRuntimeActive() || !isInGame() || !world.getValue() || StreamProofRuntime.hidingInterface()) return;
        Vec3d pos = getPlayer().getEntityPos().add(0.0, getPlayer().getHeight() + 0.55, 0.0);
        GizmoDrawing.text(value(), pos, TextGizmo.Style.left(0xFF63E6A7).scaled(0.85f)).ignoreOcclusion();
    }

    private void drawHud(DrawContext context, RenderTickCounter ticks) {
        if (!isRuntimeActive() || !hud.getValue() || !isInGame()) return;
        if (selfOnly.getValue() && getMc().currentScreen != null) return;
        context = StreamProofRuntime.route(context, false, false);
        int width = context.getScaledWindowWidth();
        String text = value();
        int textWidth = getMc().textRenderer.getWidth(text);
        int x = width - textWidth - 14;
        context.fill(x - 5, 5, width - 5, 19, 0x990B1B16);
        context.fill(x - 5, 5, x - 3, 19, 0xFF63E6A7);
        context.drawText(getMc().textRenderer, Text.literal(text), x, 9, 0xFF63E6A7, true);
    }
}
