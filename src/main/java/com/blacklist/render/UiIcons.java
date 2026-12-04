/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.render;

import com.blacklist.module.Category;
import com.blacklist.render.UiOpacity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;

public final class UiIcons {
    public static final Identifier TOGGLE_OFF = UiIcons.icon("toggle-left");
    public static final Identifier TOGGLE_ON = UiIcons.icon("toggle-right");
    public static final Identifier CHEVRON_DOWN = UiIcons.icon("chevron-down");
    public static final Identifier CHEVRON_UP = UiIcons.icon("chevron-up");
    private static final Map<String, Identifier> Z = new HashMap<String, Identifier>();

    public static Identifier named(String string) {
        return Z.computeIfAbsent(string, UiIcons::icon);
    }

    public static String category(Category category) {
        return switch (category) {
            default -> throw new MatchException(null, null);
            case COMBAT -> "swords";
            case MOVEMENT -> "footprints";
            case RENDER -> "eye";
            case VISUALS -> "sparkles";
            case PLAYER -> "user";
        };
    }

    public static String overlay(String string) {
        return switch (string) {
            case "watermark" -> "gauge";
            case "info" -> "map-pin";
            case "speed", "cooldowns" -> "gauge";
            case "staffs" -> "user";
            case "inventory" -> "panels-top-left";
            case "radar" -> "crosshair";
            case "music", "island" -> "bell";
            case "modules" -> "list";
            case "target", "crosshair" -> "crosshair";
            case "keybinds", "keystrokes" -> "keyboard";
            case "effects" -> "flask-conical";
            case "armor" -> "shield";
            case "casino" -> "store";
            case "miner", "builder", "pilot", "hunter" -> "scan";
            default -> "bell";
        };
    }

    private UiIcons() {
    }

    public static Identifier icon(String string) {
        return Identifier.of((String)"blacklist-client", (String)("textures/gui/icons/" + string + ".png"));
    }

    public static void draw(DrawContext drawContext, Identifier identifier, int n, int n2, int n3, int n4) {
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, n, n2, 0.0f, 0.0f, n3, n3, 96, 96, 96, 96, UiOpacity.color(n4));
    }
}

