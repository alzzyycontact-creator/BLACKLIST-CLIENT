/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.InputUtil$Type
 *  org.lwjgl.glfw.GLFW
 */
package com.blacklist.control;

import com.blacklist.control.KeyCodes;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class InputBinding {
    public static final int NONE = -1;
    private static final int q = 1;
    private static final int i = 8;

    public static boolean isMouse(int n) {
        return n >= 1 && n < 9;
    }

    public static boolean isKey(int n) {
        return n >= 32 && n <= 348;
    }

    public static boolean bound(int n) {
        return InputBinding.isMouse(n) || InputBinding.isKey(n);
    }

    public static int mouse(int n) {
        return n >= 0 && n < 8 ? 1 + n : -1;
    }

    public static int button(int n) {
        return InputBinding.isMouse(n) ? n - 1 : -1;
    }

    public static boolean capturable(int n) {
        return n >= 2 && n < 8;
    }

    public static boolean down(long l, int n) {
        if (InputBinding.isMouse(n)) {
            return GLFW.glfwGetMouseButton((long)l, (int)InputBinding.button(n)) == 1;
        }
        return InputBinding.isKey(n) && GLFW.glfwGetKey((long)l, (int)n) == 1;
    }

    public static String mouseName(int n) {
        return switch (InputBinding.button(n)) {
            case 0 -> "Left Mouse";
            case 1 -> "Right Mouse";
            case 2 -> "Middle Mouse";
            default -> "Mouse " + (InputBinding.button(n) + 1);
        };
    }

    public static String name(int n) {
        if (InputBinding.isMouse(n)) {
            return InputBinding.mouseName(n);
        }
        if (!InputBinding.isKey(n)) {
            return "Unbound";
        }
        return InputUtil.Type.field_1668.createFromCode(KeyCodes.toNative(n)).getLocalizedText().getString();
    }

    private InputBinding() {
    }
}

