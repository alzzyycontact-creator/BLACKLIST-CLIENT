/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.Window
 *  org.joml.Matrix3x2f
 */
package com.blacklist.gui;

import net.minecraft.client.util.Window;
import org.joml.Matrix3x2f;

record ClickGuiViewport(int width, int height, float scale) {
    static final int MIN_WIDTH = 640;
    static final int MIN_HEIGHT = 360;
    static final int PAIRED_WIDTH = 766;
    static final double MIN_PAIRED_UNIT = 1.5;

    static ClickGuiViewport from(Window window) {
        return ClickGuiViewport.from(window, 1.0);
    }

    static ClickGuiViewport from(Window window, double d) {
        return ClickGuiViewport.calculate(window.getFramebufferWidth(), window.getFramebufferHeight(), window.getScaleFactor(), window.calculateScaleFactor(2, false), d);
    }

    static ClickGuiViewport calculate(int n, int n2, int n3, int n4) {
        return new ClickGuiViewport(Math.max(1, Math.ceilDiv(n, n4)), Math.max(1, Math.ceilDiv(n2, n4)), (float)n4 / (float)n3);
    }

    static ClickGuiViewport calculate(int n, int n2, int n3, int n4, double d) {
        if (d == 1.0 || !Double.isFinite(d)) {
            return ClickGuiViewport.calculate(n, n2, n3, n4);
        }
        double d2 = Math.max((double)n4, Math.min((double)n / 640.0, (double)n2 / 360.0));
        double d3 = Math.min((double)n4 * d, d2);
        return new ClickGuiViewport(Math.max(1, (int)Math.ceil((double)n / d3)), Math.max(1, (int)Math.ceil((double)n2 / d3)), (float)(d3 / (double)n3));
    }

    static ClickGuiViewport paired(Window window, double d) {
        return ClickGuiViewport.paired(ClickGuiViewport.from(window, d), window.getFramebufferWidth(), window.getFramebufferHeight(), window.getScaleFactor());
    }

    static ClickGuiViewport paired(ClickGuiViewport clickGuiViewport, int n, int n2, int n3) {
        if (clickGuiViewport.width() >= 766) {
            return clickGuiViewport;
        }
        double d = (double)n / 766.0;
        if (d < 1.5 || d >= (double)(clickGuiViewport.scale() * (float)n3)) {
            return clickGuiViewport;
        }
        return new ClickGuiViewport(766, Math.max(1, (int)Math.ceil((double)n2 / d)), (float)(d / (double)n3));
    }

    Matrix3x2f transform() {
        return new Matrix3x2f().scaling(this.scale);
    }
}

