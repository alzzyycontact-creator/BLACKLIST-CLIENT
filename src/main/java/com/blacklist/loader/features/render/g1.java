/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.LyricPlanes
 *  com.blacklist.loader.LyricPlanes$Options
 *  com.blacklist.music.SpotifyLyricsService$State
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ParticleContact
 *  com.blacklist.render.ParticleContact$Hit
 *  com.blacklist.render.RenderFrameContext
 *  com.blacklist.render.Theme
 *  org.joml.Quaterniond
 *  org.joml.Quaterniondc
 *  org.joml.Quaternionfc
 *  org.joml.Vector3d
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.LyricPlanes;
import com.blacklist.loader.features.render.gr;
import com.blacklist.loader.features.render.ra;
import com.blacklist.loader.features.render.ry;
import com.blacklist.music.SpotifyLyricsService;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleContact;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.Theme;
import java.util.List;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Quaternionfc;
import org.joml.Vector3d;

public final class g1
implements LyricPlanes {
    private static final double I = 0.75;
    private static final double q = 0.22;
    private final ry l = new ry();
    private final ra F = new ra();
    private final Quaterniond Y = new Quaterniond();
    private gr U;
    private Object K;
    private Object g;
    private boolean y;
    private boolean S;
    private long t;
    private double j;

    public void clear() {
        this.l.clear();
        this.F.clear();
        if (this.U != null) {
            this.U.close();
            this.U = null;
        }
        this.g = null;
        this.K = null;
        this.y = false;
        this.S = false;
        this.t = 0L;
        this.j = 0.0;
    }

    public void hide() {
        this.y = false;
        this.S = false;
    }

    public void prepare(CameraRenderState cameraRenderState, ClientWorld clientWorld, Object object, boolean bl, SpotifyLyricsService.State state, LyricPlanes.Options options) {
        String string;
        if (this.K != clientWorld || this.g != object) {
            this.clear();
            this.K = clientWorld;
            this.g = object;
            BlacklistLog.info((String)"WorldLyrics", (String)("Lyric planes initialized; player-following placement, per-letter motion, " + (options.throughWalls() ? "drawn through blocks" : "native scene depth with surface-aware birth")), (Object[])new Object[0]);
        }
        long l9 = System.nanoTime();
        double d2 = this.t == 0L ? 0.0 : Math.clamp((double)(l9 - this.t) / 1.0E9, 0.0, 0.1);
        this.t = l9;
        if (bl) {
            d2 = 0.0;
        }
        this.j += d2;
        this.F.R(options.density());
        if (state != null) {
            boolean bl2 = this.l.S(state, l9, options.words(), options.offset());
            if (this.l.E()) {
                this.F.clear();
            }
            if (bl2 || this.l.E()) {
                if (!this.l.V().isEmpty()) {
                    this.F.C(options.throughWalls() ? 8.0 : this.E(cameraRenderState, clientWorld));
                }
                this.F.e(this.l.V(), this.l.f());
            }
        }
        if (this.U == null) {
            this.U = new gr();
        }
        double d3 = (string = options.style()).equals("Floating") ? 1.5 : (string.equals("Dreamy") ? 2.2 : 0.65);
        List<ra.l> list = this.F.V(cameraRenderState.pos.x, cameraRenderState.pos.y, cameraRenderState.pos.z, (Quaterniondc)this.Y.set((Quaternionfc)cameraRenderState.orientation), 1.0f / RenderFrameContext.projection().m00(), 1.0f / RenderFrameContext.projection().m11(), options.size(), d3, d2, this.U::m);
        String string2 = options.motion();
        int n2 = string2.equals("Pop") ? 1 : (string2.equals("Wave") ? 2 : 0);
        int n3 = options.gradient() ? Theme.accent | 0xFF000000 : 0;
        double d4 = options.words() ? 0.22 : 0.75;
        int n4 = options.color();
        List<gr.s> list2 = list.stream().map(l5 -> new gr.s(l5.Y(), l5.r(), l5.R(), l5.T(), l5.L(), ColorUtil.fade((int)n4, (double)(n2 == 0 ? l5.P() : 1.0)), (float)l5.b(), (float)l5.N(), (float)l5.B(), (float)l5.U(), true, (gr.q)(n2 == 0 && n3 == 0 ? null : new gr.q(n2, Math.min(1.0, l5.A() / d4), l5.n(), this.j, n3)))).toList();
        this.U.J(list2, cameraRenderState);
        this.S = !list2.isEmpty();
        this.y = this.S && options.glow();
    }

    private double E(CameraRenderState cameraRenderState, ClientWorld clientWorld) {
        Vector3d vector3d = new Vector3d(0.0, 0.0, -1.0).rotate((Quaterniondc)this.Y.set((Quaternionfc)cameraRenderState.orientation)).normalize();
        Vec3d vec3d = cameraRenderState.pos.add(vector3d.x * 7.99, vector3d.y * 7.99, vector3d.z * 7.99);
        ParticleContact.Hit hit = ParticleContact.trace((ClientWorld)clientWorld, (Vec3d)cameraRenderState.pos, (Vec3d)vec3d);
        return hit == null ? 8.0 : Math.max(0.6, cameraRenderState.pos.distanceTo(hit.point()) - 0.35);
    }

    public boolean glowing() {
        return this.y && this.U != null && this.U.i();
    }

    public void render(MatrixStack matrixStack, CameraRenderState cameraRenderState, Object object, boolean bl, boolean bl2) {
        if (!this.S || this.U == null || this.K != object) {
            return;
        }
        if (!bl || this.y) {
            this.U.r(matrixStack, cameraRenderState, bl2, !bl, bl ? 0.3 : 1.0);
        }
    }

    public void endFrame() {
        if (this.U != null) {
            this.U.endFrame();
        }
    }
}

