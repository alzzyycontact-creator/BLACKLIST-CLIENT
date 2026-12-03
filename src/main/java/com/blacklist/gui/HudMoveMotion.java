/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.gui.HudPlacement;

public final class HudMoveMotion {
    private double G;
    private double h;
    private double K;
    private double q;
    private int p;

    public void begin(double d, double d2) {
        this.G = this.K = d;
        this.h = this.q = d2;
        this.p = 0;
    }

    public HudPlacement.Placement advance(double d, double d2, boolean bl, double d3) {
        if (bl) {
            if (this.p == 0 && Math.max(Math.abs(d - this.K), Math.abs(d2 - this.q)) > 2.0) {
                int n = this.p = Math.abs(d - this.K) >= Math.abs(d2 - this.q) ? 1 : 2;
            }
            if (this.p == 1) {
                d2 = this.q;
            }
            if (this.p == 2) {
                d = this.K;
            }
        } else {
            this.p = 0;
        }
        double d4 = 1.0 - Math.pow(0.85, Math.clamp(d3, 0.0, 0.25) * 60.0);
        this.G += (d - this.G) * d4;
        this.h += (d2 - this.h) * d4;
        if (Math.abs(d - this.G) < 0.25) {
            this.G = d;
        }
        if (Math.abs(d2 - this.h) < 0.25) {
            this.h = d2;
        }
        return new HudPlacement.Placement((int)Math.round(this.G), (int)Math.round(this.h), -1, -1);
    }

    public static double resize(HudPlacement.Resize resize, double d, double d2) {
        double d3 = (d - resize.mouseX()) / Math.max(20.0, (double)resize.bounds().width() / resize.initialScale());
        double d4 = (d2 - resize.mouseY()) / Math.max(20.0, (double)resize.bounds().height() / resize.initialScale());
        return Math.clamp((double)Math.round((resize.initialScale() + (Math.abs(d3) > Math.abs(d4) ? d3 : d4)) / 0.02) * 0.02, 0.2, 4.0);
    }
}

