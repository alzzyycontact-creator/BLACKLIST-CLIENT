/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.world.ClientWorld
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.render.emote;

import com.blacklist.module.modules.render.YartHit;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.emote.HitProp;
import com.blacklist.render.emote.Smoke;
import com.blacklist.render.emote.Yart;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class YartSmoke {
    private static final int n = -4208428;
    private static final int Z = -30150;
    private static final int r = 3;
    private static final List<Trail> d = new ArrayList<Trail>();
    private static Frame C;

    private YartSmoke() {
    }

    public static void clear() {
        C = null;
        d.clear();
    }

    public static void prepare(float f) {
        Vector3f vector3f;
        Vec3d trail222d;
        C = null;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientWorld clientWorld = minecraftClient.world;
        if (clientWorld == null) {
            d.clear();
            return;
        }
        double d = (float)clientWorld.getTime() + f;
        YartHit.SmokeSource smokeSource = YartHit.smokeSource(f);
        if (smokeSource != null) {
            Trail trail3 = null;
            for (Trail existingTrail : YartSmoke.d) {
                if (existingTrail.track != smokeSource.track()) continue;
                trail3 = existingTrail;
            }
            if (trail3 == null) {
                trail3 = new Trail(smokeSource.track(), clientWorld);
                YartSmoke.d.add(trail3);
                while (YartSmoke.d.size() > 3) {
                    YartSmoke.d.removeFirst();
                }
            }
            trail3.age = smokeSource.age();
            trail3.time = d;
            trail3.lastEmission = smokeSource.lastEmission();
        }
        YartSmoke.d.removeIf(trail -> trail.level != clientWorld || (smokeSource == null || trail.track != smokeSource.track()) && trail.expired(d));
        if (YartSmoke.d.isEmpty()) {
            return;
        }
        boolean bl = minecraftClient.options.getPerspective().isFirstPerson();
        ArrayList<Drawn> arrayList = new ArrayList<>();
        trail222d = null;
        for (Trail trail4 : YartSmoke.d) {
            boolean bl2 = smokeSource != null && trail4.track == smokeSource.track();
            float f2 = bl2 ? smokeSource.age() : trail4.ageAt(d);
            int n = bl2 ? trail4.lastEmission : Math.min(trail4.lastEmission, (int)Math.floor(trail4.age));
            boolean bl3 = bl2 && !smokeSource.stopping() && !bl;
            Smoke.Track track = trail4.track;
            int n2 = track.emitters.prop.style.color();
            for (Smoke.Puff puff : Smoke.puffs(track, f2, n, bl3)) {
                arrayList.add(new Drawn(track.anchorX + (double)puff.x(), track.anchorY + (double)puff.y(), track.anchorZ + (double)puff.z(), puff.size(), puff.angle(), puff.alpha(), puff.tip() ? -4208428 : n2));
            }
            if (trail222d != null || track.recorded() <= 0) continue;
            vector3f = track.place(Math.min(track.recorded() - 1, Math.max(0, (int)f2)), track.emitters.lips(Math.max(0, (int)f2)));
            trail222d = new Vec3d(track.anchorX + (double)vector3f.x, track.anchorY + (double)vector3f.y, track.anchorZ + (double)vector3f.z);
        }
        if (trail222d == null) {
            return;
        }
        Vec3d vec3d = minecraftClient.gameRenderer.getCamera().getCameraPos();
        arrayList.replaceAll(drawn -> {
            double d2d = Math.sqrt((drawn.x - vec3d.x) * (drawn.x - vec3d.x) + (drawn.y - vec3d.y) * (drawn.y - vec3d.y) + (drawn.z - vec3d.z) * (drawn.z - vec3d.z));
            float f2d = (float)Math.clamp((d2d - (double)drawn.size * 0.5 - 0.2) / 0.8, 0.0, 1.0);
            return new Drawn(drawn.x, drawn.y, drawn.z, drawn.size, drawn.angle, drawn.alpha * f2d * f2d * (3.0f - 2.0f * f2d), drawn.color);
        });
        arrayList.removeIf(drawn -> drawn.alpha <= 0.004f);
        int n = clientWorld.getBaseLightLevel(BlockPos.ofFloored((double)((Vec3d)trail222d).x, (double)((Vec3d)trail222d).y, (double)((Vec3d)trail222d).z), clientWorld.getAmbientDarkness());
        float f3 = 0.22f + 0.78f * (float)Math.pow((double)n / 15.0, 1.3);
        int n3 = arrayList.size();
        double[] dArray = new double[n3 * 3];
        float[] fArray = new float[n3 * 3];
        for (int i = 0; i < n3; ++i) {
            Drawn drawn2 = (Drawn)arrayList.get(i);
            dArray[i * 3] = drawn2.x;
            dArray[i * 3 + 1] = drawn2.y;
            dArray[i * 3 + 2] = drawn2.z;
            fArray[i * 3] = drawn2.size;
            fArray[i * 3 + 1] = drawn2.angle;
            fArray[i * 3 + 2] = Float.intBitsToFloat(ColorUtil.alpha(YartSmoke.V(drawn2.color, f3), Math.clamp(drawn2.alpha, 0.0f, 1.0f)));
        }
        Vec3d vec3d2 = null;
        float f4 = 0.0f;
        if (smokeSource != null && !smokeSource.stopping() && !bl && smokeSource.track().emitters.prop == HitProp.YART) {
            vector3f = Smoke.facing(smokeSource.facing()).transform(new Vector3f((Vector3fc)smokeSource.track().emitters.tip(smokeSource.age())).mul(smokeSource.scale()));
            vec3d2 = smokeSource.feet().add((double)vector3f.x, (double)(vector3f.y - smokeSource.drop()), (double)vector3f.z);
            f4 = Yart.glow(smokeSource.age()) * smokeSource.weight();
        }
        C = new Frame(dArray, fArray, n3, vec3d2, f4);
    }

    private static int V(int n, float f) {
        int n2 = Math.round((float)(n >> 16 & 0xFF) * f);
        int n3 = Math.round((float)(n >> 8 & 0xFF) * f);
        int n4 = Math.round((float)(n & 0xFF) * f);
        return 0xFF000000 | n2 << 16 | n3 << 8 | n4;
    }

    public static void render(Render3D render3D, boolean bl) {
        Frame frame = C;
        if (frame == null) {
            return;
        }
        if (!bl && frame.count > 0) {
            render3D.blend(ParticleEmitter.Blend.ALPHA);
            render3D.softParticles(true);
            for (int i = 0; i < frame.count; ++i) {
                render3D.particle(frame.at[i * 3], frame.at[i * 3 + 1], frame.at[i * 3 + 2], frame.puffs[i * 3], frame.puffs[i * 3 + 1], Float.floatToRawIntBits(frame.puffs[i * 3 + 2]), ParticleEngine.Style.Smoke, 0.0, 0.0, 0.0);
            }
            render3D.softParticles(false);
            RenderProfiler.add("Yart smoke puffs", frame.count);
        }
        if (frame.ember != null && frame.emberGlow > 0.0f) {
            render3D.blend(ParticleEmitter.Blend.ADDITIVE);
            render3D.particle(frame.ember.x, frame.ember.y, frame.ember.z, 0.035 + 0.035 * (double)frame.emberGlow, 0.0, ColorUtil.alpha(-30150, 0.35f + 0.5f * frame.emberGlow), ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
        }
    }

    private record Frame(double[] at, float[] puffs, int count, Vec3d ember, float emberGlow) {
    }

    private static final class Trail {
        final Smoke.Track track;
        final Object level;
        float age;
        double time;
        int lastEmission;

        Trail(Smoke.Track track, Object object) {
            this.track = track;
            this.level = object;
        }

        float ageAt(double d) {
            return this.age + (float)(d - this.time);
        }

        boolean expired(double d) {
            float f = Math.max(this.track.emitters.prop.style.life(), 34.0f);
            return this.ageAt(d) - Math.min(this.age, (float)(this.lastEmission + 1)) > f;
        }
    }

    private record Drawn(double x, double y, double z, float size, float angle, float alpha, int color) {
    }
}

