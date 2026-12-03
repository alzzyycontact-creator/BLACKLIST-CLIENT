/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.Window
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.input.MouseInput
 *  net.minecraft.client.util.InputUtil
 */
package com.blacklist.control;

import net.minecraft.client.util.Window;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.util.InputUtil;

public final class KeyCodes {
    public static final int KEY_UNKNOWN = -1;
    public static final int KEY_SPACE = 32;
    public static final int KEY_B = 66;
    public static final int KEY_C = 67;
    public static final int KEY_G = 71;
    public static final int KEY_H = 72;
    public static final int KEY_RIGHT_SHIFT = 344;
    public static final int KEY_LAST = 348;
    public static final int MOUSE_LEFT = 0;
    public static final int MOUSE_RIGHT = 1;
    public static final int MOUSE_MIDDLE = 2;

    public static int toGlfw(int n) {
        return n;
    }

    public static int toNative(int n) {
        return n;
    }

    public static int buttonToGlfw(int n) {
        return n;
    }

    public static int buttonToNative(int n) {
        return n;
    }

    public static int key(KeyInput keyInput) {
        return KeyCodes.toGlfw(keyInput.comp_4795());
    }

    public static int button(Click click) {
        return KeyCodes.buttonToGlfw(click.button());
    }

    public static int button(MouseInput mouseInput) {
        return KeyCodes.buttonToGlfw(mouseInput.button());
    }

    public static boolean isDown(Window window, int n) {
        return InputUtil.isKeyPressed((Window)window, (int)n);
    }

    private KeyCodes() {
    }
}

