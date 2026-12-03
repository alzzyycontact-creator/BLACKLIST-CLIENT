/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.HandChams;
import com.blacklist.render.GradientChamsPass;
import com.blacklist.render.GradientChamsSettings;
import net.minecraft.client.MinecraftClient;

public final class HandChamsRenderer {
    private static final GradientChamsPass l = new GradientChamsPass("HandChams");
    private static GradientChamsSettings.Frame a;
    private static Object I;
    private static Object r;

    public static boolean eligible() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        HandChams handChams = HandChams.getInstance();
        return handChams != null && handChams.isRuntimeActive() && minecraftClient.world != null && minecraftClient.player != null && minecraftClient.options.getPerspective().isFirstPerson() && !minecraftClient.options.hudHidden && !minecraftClient.player.isSleeping() && !minecraftClient.player.isSpectator();
    }

    public static boolean beforeHand() {
        if (!HandChamsRenderer.eligible()) {
            HandChamsRenderer.close();
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (I != minecraftClient.world || r != minecraftClient.player) {
            HandChamsRenderer.close();
        }
        I = minecraftClient.world;
        r = minecraftClient.player;
        a = HandChams.getInstance().appearance.frame(false);
        if (l.beforeHand()) {
            return true;
        }
        a = null;
        return false;
    }

    public static void afterHand() {
        if (a == null) {
            return;
        }
        if (!HandChamsRenderer.eligible() || I != MinecraftClient.getInstance().world || r != MinecraftClient.getInstance().player) {
            HandChamsRenderer.close();
            return;
        }
        GradientChamsSettings.Frame frame = a;
        a = null;
        l.afterHand(frame);
    }

    public static void validateContext() {
        if (!HandChamsRenderer.eligible() || I != null && (I != MinecraftClient.getInstance().world || r != MinecraftClient.getInstance().player)) {
            HandChamsRenderer.close();
        }
    }

    public static void close() {
        a = null;
        r = null;
        I = null;
        l.close();
    }

    private HandChamsRenderer() {
    }
}

