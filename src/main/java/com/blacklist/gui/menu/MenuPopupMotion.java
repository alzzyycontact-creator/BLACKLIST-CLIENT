/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.menu.MenuMotion;
import com.blacklist.render.Animation;

public final class MenuPopupMotion {
    public static final int DURATION_MS = 240;
    private long p = -1L;
    private double R;
    private boolean i;
    private boolean Z;
    private MenuMotion.Pose a = MenuMotion.Pose.REST;

    public MenuMotion.Pose drawn() {
        return this.a;
    }

    public double elapsed() {
        return this.R;
    }

    public boolean finished() {
        return this.Z;
    }

    public MenuMotion.Pose update(long l, boolean bl, boolean bl2) {
        if (this.Z) {
            return this.a;
        }
        if (!bl2) {
            this.finish();
            return this.a;
        }
        if (bl && this.i && this.p >= 0L && l >= this.p && l - this.p <= 500000000L) {
            this.R += (double)(l - this.p) / 1000000.0;
        }
        this.p = l;
        this.i = bl;
        if (this.R >= 240.0) {
            this.finish();
            return this.a;
        }
        if (bl) {
            double d = Animation.Ease.BACK_OUT.apply(this.R / 240.0);
            this.a = new MenuMotion.Pose(0.965 + 0.035 * d, 7.0 * (1.0 - d));
        }
        return this.a;
    }

    public void finish() {
        this.Z = true;
        this.R = 240.0;
        this.a = MenuMotion.Pose.REST;
    }
}

