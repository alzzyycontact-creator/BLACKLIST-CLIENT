/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.BlacklistSkyPass
 *  com.blacklist.module.modules.render.SkyShader
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.VisualClock
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.BlacklistSkyPass;
import com.blacklist.loader.features.render.a;
import com.blacklist.loader.features.render.ge;
import com.blacklist.loader.features.render.v;
import com.blacklist.loader.features.render.wv;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.VisualClock;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import net.minecraft.client.gl.Framebuffer;

public final class gw
implements BlacklistSkyPass {
    private final ge h = new ge();
    private final HashMap<String, v> r = new HashMap();
    private final HashSet<String> Z = new HashSet();
    private double U = Double.NaN;
    private String a;

    public void clear() {
        this.G();
        this.r.clear();
        this.Z.clear();
        this.a = null;
        this.U = Double.NaN;
    }

    public void suspend() {
        this.G();
        this.U = Double.NaN;
    }

    public boolean available(String string) {
        return !this.Z.contains(string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean render(Framebuffer framebuffer, String string, SkyShader skyShader) {
        if (!string.equals(this.a)) {
            this.U = Double.NaN;
            this.a = string;
        }
        try {
            String string3 = switch (string) {
                case "Core Caustic" -> "core_caustic";
                case "Core Nebula" -> "core_nebula";
                default -> string.toLowerCase(Locale.ROOT);
            };
            Object object = this.r.computeIfAbsent(string, string2 -> new v(string3, skyShader));
            double d2 = VisualClock.time();
            this.h.l = Double.isNaN(this.U) ? 0.0 : Math.clamp(d2 - this.U, 0.0, 0.1);
            this.U = d2;
            this.h.u = framebuffer;
            ((a)object).k(this.h);
            boolean bl = true;
            return bl;
        }
        catch (IOException | RuntimeException exception) {
            this.Z.add(string);
            this.G();
            BlacklistLog.error((String)"SkyShader", (String)(string + " failed; vanilla sky until resource reload or disable/enable"), (Throwable)exception);
            boolean bl = false;
            return bl;
        }
        finally {
            this.h.u = null;
        }
    }

    public int horizon(String string, int n2, float f2) {
        return wv.n(string, n2, f2);
    }

    private void G() {
        for (v v2 : this.r.values()) {
            v2.close();
        }
        this.h.R.close();
    }
}

