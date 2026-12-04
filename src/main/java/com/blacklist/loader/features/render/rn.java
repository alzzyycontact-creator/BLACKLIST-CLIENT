/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CustomSkyPass
 *  com.blacklist.module.modules.render.CustomSky
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.VisualClock
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.CustomSkyPass;
import com.blacklist.loader.features.render.f;
import com.blacklist.loader.features.render.ge;
import com.blacklist.loader.features.render.p;
import com.blacklist.loader.features.render.q;
import com.blacklist.loader.features.render.wd;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.VisualClock;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gl.Framebuffer;

public final class rn
implements CustomSkyPass {
    private final Set<String> R = new HashSet<String>();
    private int M = -1;
    private boolean Q;
    private final ge t = new ge();
    private final Map<String, wd> m = new HashMap<String, wd>();
    private wd z;
    private String h;
    private int K = -1;
    private double E = Double.NaN;

    public boolean available(String string) {
        return this.Q || this.M != PostEffects.resourceGeneration || !this.R.contains(string);
    }

    public void requestRetry() {
        this.Q = true;
    }

    public void beginFrame(boolean bl) {
        if (this.Q || this.M != PostEffects.resourceGeneration) {
            this.R.clear();
            this.M = PostEffects.resourceGeneration;
            this.Q = false;
            this.V();
        }
        if (!bl && this.z != null) {
            this.close();
            BlacklistLog.info((String)"Sky", (String)"Sky renderer disabled; GPU resources released", (Object[])new Object[0]);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean render(Framebuffer framebuffer, CustomSky customSky) {
        if (!this.available(customSky.mode())) {
            return false;
        }
        long l5 = RenderProfiler.begin();
        try {
            if (this.K != PostEffects.resourceGeneration) {
                this.V();
            }
            if (!customSky.mode().equals(this.h)) {
                if (this.z != null) {
                    this.z.close();
                }
                this.E = Double.NaN;
                this.h = customSky.mode();
                this.z = this.m.computeIfAbsent(this.h, string -> switch (string) {
                    case "Ocean" -> new q();
                    case "Blacklist Flag" -> new p();
                    default -> new f();
                });
                BlacklistLog.info((String)"Sky", (String)"Sky mode switched: {}; resource generation={}", (Object[])new Object[]{this.h, this.K});
            }
            double d2 = VisualClock.time();
            this.t.l = Double.isNaN(this.E) ? 0.0 : Math.clamp(d2 - this.E, 0.0, 0.1);
            this.E = d2;
            this.t.u = framebuffer;
            this.t.B = customSky;
            this.z.k(this.t);
            boolean bl = true;
            return bl;
        }
        catch (IOException | RuntimeException exception) {
            this.R.add(customSky.mode());
            this.M = PostEffects.resourceGeneration;
            this.close();
            BlacklistLog.error((String)"Sky", (String)(customSky.mode() + " failed; using vanilla sky until F3+T or disable/enable; generation=" + this.K), (Throwable)exception);
            boolean bl = false;
            return bl;
        }
        finally {
            this.t.u = null;
            this.t.B = null;
            RenderProfiler.end((String)"Sky", (long)l5);
        }
    }

    private void V() {
        for (wd wd2 : this.m.values()) {
            wd2.reload();
        }
        this.t.R.close();
        this.K = PostEffects.resourceGeneration;
        this.E = Double.NaN;
    }

    public void close() {
        for (wd wd2 : this.m.values()) {
            wd2.close();
        }
        this.z = null;
        this.t.R.close();
        this.h = null;
        this.E = Double.NaN;
    }
}

