/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.Window
 *  net.minecraft.util.Hand
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.GradientChamsPass;
import com.blacklist.render.GradientChamsSettings;
import com.blacklist.render.HandPlacement;
import com.blacklist.render.Theme;
import java.util.ArrayList;
import net.minecraft.client.util.Window;
import net.minecraft.util.Hand;
import net.minecraft.client.MinecraftClient;

public final class HandOutlineRenderer {
    private static final GradientChamsPass N = new GradientChamsPass("ViewModel outline");
    private static Hand A;
    private static Hand j;
    private static boolean u;

    public static void highlight(Hand hand, Hand hand2) {
        A = hand;
        j = hand2;
    }

    private static boolean C() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return HandPlacement.capturing() && minecraftClient.options.getPerspective().isFirstPerson() && !minecraftClient.options.hudHidden;
    }

    public static boolean beforeHand() {
        if (!HandOutlineRenderer.C()) {
            HandOutlineRenderer.close();
            return false;
        }
        u = true;
        return N.beforeHand();
    }

    public static void afterHand() {
        if (!HandOutlineRenderer.C()) {
            HandOutlineRenderer.close();
            return;
        }
        Window window = MinecraftClient.getInstance().getWindow();
        double d = (double)window.getFramebufferWidth() / (double)Math.max(1, window.getScaledWidth());
        float f = (float)Math.max(2.0, d);
        int n = (int)Math.ceil(f * 2.0f) + 2;
        ArrayList<GradientChamsPass.Region> arrayList = new ArrayList<GradientChamsPass.Region>(2);
        for (Hand hand : Hand.values()) {
            HandPlacement.Bounds bounds = HandPlacement.bounds(hand);
            if (bounds == null) continue;
            int n2 = hand == A ? ColorUtil.alpha(Theme.accent, 0.95) : (hand == j ? -922746881 : 0x60FFFFFF);
            arrayList.add(new GradientChamsPass.Region((int)Math.floor((double)bounds.x() * d) - n, (int)Math.floor((double)bounds.y() * d) - n, (int)Math.ceil((double)bounds.width() * d) + n * 2, (int)Math.ceil((double)bounds.height() * d) + n * 2, new GradientChamsSettings.Frame(n2, n2, f, 1.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, false)));
        }
        N.afterHand(arrayList);
    }

    public static void close() {
        if (!u) {
            return;
        }
        u = false;
        j = null;
        A = null;
        N.close();
    }

    private HandOutlineRenderer() {
    }
}

