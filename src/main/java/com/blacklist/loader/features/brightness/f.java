/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.BrightnessEffect
 *  com.blacklist.loader.BrightnessEffect$Host
 */
package com.blacklist.loader.features.brightness;

import com.blacklist.loader.BrightnessEffect;

public final class f
implements BrightnessEffect {
    private BrightnessEffect.Host X;
    private String V;

    public static BrightnessEffect c() {
        return new f();
    }

    public void update(BrightnessEffect.Host host, String string) {
        if (!host.inWorld()) {
            return;
        }
        if (this.X != host) {
            this.close();
            this.X = host;
        }
        if (!string.equals(this.V)) {
            this.C();
            this.V = string;
        }
        if (string.equals("NightVision")) {
            this.X.nightVision(true);
        }
    }

    private void C() {
        if (this.X == null) {
            return;
        }
        if ("NightVision".equals(this.V) && this.X.inWorld()) {
            this.X.nightVision(false);
        }
        this.V = null;
    }

    public void close() {
        this.C();
        this.X = null;
    }
}

