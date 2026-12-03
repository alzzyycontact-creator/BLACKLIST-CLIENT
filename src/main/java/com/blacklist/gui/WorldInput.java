/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.input.MouseInput
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import java.util.Arrays;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.gui.DrawContext;

public final class WorldInput {
    private static Panel[] o = new Panel[0];

    private WorldInput() {
    }

    public static void register(Panel panel) {
        for (Panel panel2 : o) {
            if (panel2 != panel) continue;
            return;
        }
        Panel[] panelArray = Arrays.copyOf(o, o.length + 1);
        panelArray[WorldInput.o.length] = panel;
        o = panelArray;
    }

    public static boolean typing() {
        for (Panel panel : o) {
            if (!panel.typing()) continue;
            return true;
        }
        return false;
    }

    public static String typingName() {
        for (Panel panel : o) {
            if (!panel.typing()) continue;
            return panel.inputName();
        }
        return null;
    }

    public static boolean key(int n, KeyInput keyInput) {
        for (Panel panel : o) {
            if (!panel.key(n, keyInput)) continue;
            return true;
        }
        return false;
    }

    public static boolean character(CharInput charInput) {
        for (Panel panel : o) {
            if (!panel.character(charInput)) continue;
            return true;
        }
        return false;
    }

    public static boolean button(MouseInput mouseInput, int n) {
        boolean bl = false;
        for (Panel panel : o) {
            bl |= panel.button(mouseInput, n);
        }
        return bl;
    }

    public static boolean pointed() {
        for (Panel panel : o) {
            if (!panel.pointed()) continue;
            return true;
        }
        return false;
    }

    public static void extract(DrawContext drawContext, float f) {
        for (Panel panel : o) {
            panel.extract(drawContext, f);
        }
    }

    public static interface Panel {
        public String inputName();

        public boolean typing();

        public boolean key(int var1, KeyInput var2);

        public boolean character(CharInput var1);

        public boolean button(MouseInput var1, int var2);

        public boolean pointed();

        public void extract(DrawContext var1, float var2);
    }
}

