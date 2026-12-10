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

    /**
     * The smallest workspace the menu will draw into.
     *
     * <p>A phone launcher hands the game very few GUI units: the Aerix build can end
     * up around 64 across, a tenth of a desktop window. The desktop layout assumes
     * hundreds, so it would overflow the screen entirely. Below {@link #MIN_WIDTH}
     * the workspace is pinned to this base and the transform stretches the result back
     * out to fill the framebuffer, which keeps every label legible on a phone.
     */
    static final int MOBILE_BASE = 64;

    /** True when the workspace in GUI units is too small for the desktop layout. */
    static boolean cramped(int n, int n2) {
        return n < MIN_WIDTH || n2 < MIN_HEIGHT;
    }

    static ClickGuiViewport from(Window window) {
        return ClickGuiViewport.from(window, 1.0);
    }

    static ClickGuiViewport from(Window window, double d) {
        return ClickGuiViewport.calculate(window.getFramebufferWidth(), window.getFramebufferHeight(), window.getScaleFactor(), window.calculateScaleFactor(2, false), d);
    }

    static ClickGuiViewport calculate(int n, int n2, int n3, int n4) {
        return ClickGuiViewport.calculate(n, n2, n3, n4, 1.0);
    }

    /**
     * Work out the workspace size in GUI units from the framebuffer size.
     *
     * <p>On a normal window this is just the framebuffer divided by the automatic
     * scale, multiplied by the user's manual scale. On a phone the units come out
     * tiny, so the divisor is chosen to keep {@link #MOBILE_BASE} units across
     * instead of letting the layout collapse.
     */
    static ClickGuiViewport calculate(int n, int n2, int n3, int n4, double d) {
        if (!Double.isFinite(d) || d <= 0.0) {
            d = 1.0;
        }
        int guiWidth = Math.max(1, Math.ceilDiv(n, n4));
        int guiHeight = Math.max(1, Math.ceilDiv(n2, n4));
        if (ClickGuiViewport.cramped(guiWidth, guiHeight)) {
            // One unit is worth at least enough pixels to fit MOBILE_BASE across, and
            // never less than a single pixel, because a fractional divisor would round
            // the workspace back down and lose the fit we just made.
            double divisor = Math.max(1.0, (double) n / (double) ClickGuiViewport.MOBILE_BASE);
            if (Double.isFinite(d) && d != 1.0) {
                divisor = Math.max(1.0, divisor / Math.max(d, 0.25));
            }
            int mobileWidth = Math.max(1, (int) Math.ceil((double) n / divisor));
            int mobileHeight = Math.max(1, (int) Math.ceil((double) n2 / divisor));
            return new ClickGuiViewport(mobileWidth, mobileHeight, (float) (divisor / (double) n3));
        }
        if (d == 1.0) {
            return new ClickGuiViewport(guiWidth, guiHeight, (float) n4 / (float) n3);
        }
        double base = Math.max((double) n4, Math.min((double) n / (double) ClickGuiViewport.MOBILE_BASE, (double) n2 / (double) (ClickGuiViewport.MOBILE_BASE * 9 / 16)));
        double chosen = Math.min((double) n4 * d, base);
        return new ClickGuiViewport(Math.max(1, (int) Math.ceil((double) n / chosen)), Math.max(1, (int) Math.ceil((double) n2 / chosen)), (float) (chosen / (double) n3));
    }

    static ClickGuiViewport paired(Window window, double d) {
        return ClickGuiViewport.paired(ClickGuiViewport.from(window, d), window.getFramebufferWidth(), window.getFramebufferHeight(), window.getScaleFactor());
    }

    static ClickGuiViewport paired(ClickGuiViewport clickGuiViewport, int n, int n2, int n3) {
        // The two-column layout needs 766 units. A phone cannot show that without
        // shrinking every label past reading size, so it stays on one column.
        if (clickGuiViewport.width() >= ClickGuiViewport.PAIRED_WIDTH || ClickGuiViewport.cramped(clickGuiViewport.width(), clickGuiViewport.height())) {
            return clickGuiViewport;
        }
        double d = (double) n / (double) ClickGuiViewport.PAIRED_WIDTH;
        if (d < ClickGuiViewport.MIN_PAIRED_UNIT || d >= (double) (clickGuiViewport.scale() * (float) n3)) {
            return clickGuiViewport;
        }
        return new ClickGuiViewport(ClickGuiViewport.PAIRED_WIDTH, Math.max(1, (int) Math.ceil((double) n2 / d)), (float) (d / (double) n3));
    }

    Matrix3x2f transform() {
        return new Matrix3x2f().scaling(this.scale);
    }
}
