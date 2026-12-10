package com.blacklist.loader.features.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.Render3D;
import com.blacklist.render.ParticleEmitter;
import net.minecraft.util.math.Vec3d;

/** Bounded procedural finishers: all coordinates are relative to the observed death. */
final class NewFinishers {
    private NewFinishers() {}

    static Vec3d arc(Vec3d start, Vec3d end, double t) {
        t = Math.clamp(t, 0.0, 1.0);
        double height = Math.min(3.0, 0.65 + start.distanceTo(end) * 0.18);
        return start.lerp(end, t).add(0, Math.sin(Math.PI * t) * height, 0);
    }

    static void soul(Render3D r, w3 state, double time, int primary, int secondary, double alpha) {
        double visible = w3.c(time, 0, 3.8) * alpha;
        Vec3d origin = state.P.add(0, 1.1, 0);
        Vec3d start = origin.add(0, 1.0, 0);
        double rise = w3.N(time / 0.9);
        double progress = w3.N((time - 0.9) / 1.9);
        Vec3d soul = time < 0.9 ? origin.lerp(start, rise) : arc(start, state.soulDestination, progress);
        for (int i = 0; i < 20; i++) {
            double phase = time * 4 + i * Math.PI * 2 / 20;
            double spread = .13 + .16 * state.o(i + 200);
            Vec3d particle = soul.add(Math.cos(phase) * spread, (state.o(i + 230) - .5) * .45, Math.sin(phase) * spread);
            r.sprite(particle.x, particle.y, particle.z, .045, phase, ColorUtil.fade(secondary, visible * .8));
        }
        r.sprite(soul.x, soul.y, soul.z, .20, time, ColorUtil.fade(primary, visible));
        if (time >= .9) {
            Vec3d last = start;
            for (int i = 1; i <= 32; i++) {
                Vec3d next = arc(start, state.soulDestination, progress * i / 32.0);
                wj.F(r, last, next, .035, primary, secondary, visible * .7);
                last = next;
            }
        }
        wj.D(r, state.P.add(0, .04, 0), .55, .025, primary, visible * (1 - rise * .5));
    }

    static void burst(Render3D r, w3 state, double time, int primary, int secondary, double alpha) {
        double visible = w3.c(time, 0, 3.8) * alpha;
        double open = w3.N(time / .5);
        Vec3d origin = state.P.add(0, .04, 0);
        wj.D(r, origin, .65 * open, .035, primary, visible);
        for (int i = 0; i < 4; i++) {
            double angle = i * Math.PI / 2;
            Vec3d low = origin.add(Math.cos(angle) * .12, 0, Math.sin(angle) * .12);
            wj.F(r, low, low.add(0, 3.4 * open, 0), .055, primary, secondary, visible * .65);
        }
        for (int i = 0; i < 16; i++) {
            double age = (time * .35 + state.o(i + 700)) % 1.0;
            double angle = i * 2.399963 + time * 1.4;
            double radius = .22 + .34 * state.o(i + 750);
            Vec3d p = origin.add(Math.cos(angle) * radius, .25 + age * 3.1, Math.sin(angle) * radius);
            double fade = Math.sin(Math.PI * age);
            r.sprite(p.x, p.y, p.z, .055 + .035 * state.o(i + 800), angle, ColorUtil.fade(secondary, visible * fade));
        }
    }

    static void portal(Render3D r, w3 state, double time, int primary, int secondary, double alpha, boolean bloomPass) {
        double visible = w3.c(time, 0, 4.1) * alpha;
        double opening = w3.N(time / .55);
        double grab = w3.N((time - .25) / .75);
        double sink = w3.N((time - 1.1) / 2.0);
        Vec3d center = state.P.add(0, .035, 0);
        wj.D(r, center, .78 * opening, .10, primary, visible);
        wj.D(r, center.add(0, .015, 0), .56 * opening, .025, secondary, visible * .8);
        for (int i = 0; i < 20; i++) {
            double angle = i * Math.PI * 2 / 20 + time * 1.4;
            double radius = .38 + .3 * state.o(i + 500);
            Vec3d p = center.add(Math.cos(angle) * radius, .02 + state.o(i + 550) * .12, Math.sin(angle) * radius);
            r.sprite(p.x, p.y, p.z, .035, angle, ColorUtil.fade(secondary, visible * .7));
        }
        // Draw opaque-looking flesh only in the normal pass, not the bloom pass.
        // The rim and motes still glow; this prevents the hand becoming a white blob.
        if (bloomPass) return;
        r.blend(ParticleEmitter.Blend.ALPHA);
        int flesh = ColorUtil.fade(ColorUtil.mix(primary, 0xff160c28, .52), visible * .95);
        int knuckle = ColorUtil.fade(ColorUtil.mix(primary, secondary, .20), visible * .9);
        int claw = ColorUtil.fade(ColorUtil.mix(secondary, 0xff171223, .5), visible * .9);
        double y = state.P.y + .05 + .52 * grab - .48 * sink;
        Vec3d palm = state.P.add(0, y - state.P.y, -.36);
        box(r, palm.add(-.28, -.42, -.10), palm.add(.28, -.08, .10), flesh);
        box(r, palm.add(-.43, -.11, -.12), palm.add(.43, .11, .12), flesh);
        for (int i = 0; i < 4; i++) {
            double x = (i - 1.5) * .22;
            double tipY = y + .28 * grab - .14 * sink;
            box(r, new Vec3d(palm.x + x - .075, y - .02, palm.z + .08),
                    new Vec3d(palm.x + x + .075, tipY + .11, palm.z + .36), knuckle);
            box(r, new Vec3d(palm.x + x - .05, tipY + .02, palm.z + .34),
                    new Vec3d(palm.x + x + .05, tipY + .13, palm.z + .55), claw);
        }
        box(r, palm.add(-.58, -.04, -.03), palm.add(-.40, .16, .36), flesh);
        r.blend(ParticleEmitter.Blend.ADDITIVE);
    }

    private static void box(Render3D r, Vec3d a, Vec3d b, int color) {
        double x = a.x, y = a.y, z = a.z, X = b.x, Y = b.y, Z = b.z;
        face(r, color, x,y,z, X,y,z, X,Y,z, x,Y,z);
        face(r, color, X,y,Z, x,y,Z, x,Y,Z, X,Y,Z);
        face(r, color, x,y,Z, x,y,z, x,Y,z, x,Y,Z);
        face(r, color, X,y,z, X,y,Z, X,Y,Z, X,Y,z);
        face(r, color, x,Y,z, X,Y,z, X,Y,Z, x,Y,Z);
        face(r, color, x,y,Z, X,y,Z, X,y,z, x,y,z);
    }
    private static void face(Render3D r, int c, double... xyz) {
        for (int i = 0; i < 12; i += 3) r.vertex(xyz[i], xyz[i+1], xyz[i+2], c);
    }
}
