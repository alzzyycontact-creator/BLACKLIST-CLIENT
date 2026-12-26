package com.blacklist.loader.features.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.Render3D;
import net.minecraft.util.math.Vec3d;

/**
 * Finisher set modelled on the reference clips (Barrage, Nova Beam, One
 * Punch, Singularity, Blade Rain, Absolute Zero, Time Stop, Thunder, Blood
 * Moon, Spirit Dragon, Thousand Cuts, Skyfall): bounded procedural bursts
 * around the observed death, sharing the ribbon/ring/sprite primitives with
 * the older finishers. All randomness comes from the per-kill seed
 * ({@code state.o}) so a finisher looks identical from every angle.
 */
final class FinisherFx {
    private FinisherFx() { }

    private static double window(double t, double start, double end) {
        return w3.c(t, start, end);
    }

    private static Vec3d around(w3 s, Vec3d center, int seed, double radius, double yBase, double ySpread) {
        double a = s.o(seed) * Math.PI * 2.0;
        double r = radius * (0.35 + 0.65 * s.o(seed + 1));
        return center.add(Math.cos(a) * r, yBase + (s.o(seed + 2) - 0.5) * ySpread, Math.sin(a) * r);
    }

    /** Rapid flurry of impacts hammering the body, finishing with a shockwave. */
    static void barrage(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        double vis = window(t, 0, 4.0) * alpha;
        Vec3d center = s.P.add(0, 1.15, 0);
        for (int i = 0; i < 16; i++) {
            double hit = 0.15 + i * 0.105 - i * i * 0.0016;
            double age = t - hit;
            if (age < 0) break;
            if (age > 0.22) continue;
            double fade = (1.0 - age / 0.22) * vis;
            Vec3d p = around(s, center, 1000 + i * 17, 0.55, 0, 0.9);
            r.sprite(p.x, p.y, p.z, 0.34, i, ColorUtil.fade(pri, fade));
            r.sprite(p.x, p.y, p.z, 0.16, i * 1.7, ColorUtil.fade(-1, fade));
            for (int k = 0; k < 3; k++) {
                double a = s.o(2000 + i * 31 + k) * Math.PI * 2.0;
                Vec3d tip = p.add(Math.cos(a) * 0.42, (s.o(2100 + i * 31 + k) - 0.5) * 0.5, Math.sin(a) * 0.42);
                wj.F(r, p, tip, 0.03, pri, sec, fade * 0.8);
            }
        }
        double end = t - 1.85;
        if (end > 0) {
            Vec3d c = s.P.add(0, 1.1, 0);
            r.sprite(c.x, c.y, c.z, 0.5 + end * 0.4, t, ColorUtil.fade(sec, window(t, 1.85, 2.6) * alpha));
            wj.D(r, s, end, c, pri, sec, 36, 1.9, window(t, 1.85, 3.0) * alpha);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + end * 2.6, 0.05, pri, window(t, 1.85, 2.8) * alpha);
        }
        wj.D(r, s.P.add(0, 0.04, 0), 0.55 + Math.sin(t * 3.0) * 0.05, 0.03, pri, vis * 0.5);
    }

    /** A column of violet light spears from the sky and erupts. */
    static void novaBeam(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        double on = w3.N(t / 0.35) * w3.N((3.4 - t) / 0.8) * alpha;
        Vec3d base = s.P;
        if (on > 0.01) {
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3.0 + t * 0.7;
                Vec3d bottom = base.add(Math.cos(a) * 0.34, 0.05, Math.sin(a) * 0.34);
                Vec3d top = bottom.add(0, 7.0, 0);
                wj.F(r, bottom, top, 0.10, pri, sec, on * 0.75);
            }
            wj.F(r, base.add(0, 0.05, 0), base.add(0, 7.5, 0), 0.16, sec, -1, on);
            wj.F(r, base.add(0, 0.05, 0), base.add(0, 7.5, 0), 0.07, -1, -1, on * 0.9);
        }
        double er = t - 1.35;
        if (er > 0) {
            double f = window(t, 1.35, 3.2) * alpha;
            wj.D(r, base.add(0, 0.05, 0), 0.4 + er * 2.2, 0.07, sec, f);
            wj.D(r, base.add(0, 0.05, 0), 0.25 + er * 1.5, 0.03, pri, f * 0.8);
            wj.D(r, s, er, base.add(0, 0.4, 0), pri, sec, 44, 2.2, f);
            Vec3d c = base.add(0, 0.8 + er * 1.4, 0);
            r.sprite(c.x, c.y, c.z, 0.4, t, ColorUtil.fade(sec, f));
            r.sprite(c.x, c.y, c.z, 0.18, t, ColorUtil.fade(-1, f));
        }
        for (int i = 0; i < 18; i++) {
            double age = (t * 0.5 + s.o(i + 300)) % 1.0;
            double a = s.o(i + 320) * Math.PI * 2.0 + t * 1.2;
            double rad = 0.3 + s.o(i + 340) * 0.5;
            Vec3d p = base.add(Math.cos(a) * rad, 0.15 + age * 3.4, Math.sin(a) * rad);
            r.sprite(p.x, p.y, p.z, 0.045, a, ColorUtil.fade(sec, on * Math.sin(Math.PI * age)));
        }
    }

    /** Particles converge, then one cataclysmic punch shockwave. */
    static void onePunch(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d fwd = new Vec3d(Math.cos(s.u), 0, Math.sin(s.u));
        Vec3d punch = s.P.add(fwd.multiply(0.85)).add(0, 1.3, 0);
        double charge = w3.N(t / 0.8);
        if (t < 0.85) {
            for (int i = 0; i < 26; i++) {
                double ph = (s.o(i + 500) + t * 0.9) % 1.0;
                double a = s.o(i + 520) * Math.PI * 2.0 + t * 3.0;
                double rad = (1.0 - ph) * 2.2;
                Vec3d p = punch.add(Math.cos(a) * rad, (s.o(i + 540) - 0.5) * 2.0 + (0.5 - ph) * 0.8, Math.sin(a) * rad);
                r.sprite(p.x, p.y, p.z, 0.04, a, ColorUtil.fade(sec, charge * alpha * (0.3 + ph * 0.7)));
            }
            r.sprite(punch.x, punch.y, punch.z, 0.10 + charge * 0.25, t * 4, ColorUtil.fade(pri, charge * alpha));
            wj.D(r, s.P.add(0, 0.04, 0), 0.5 + Math.sin(t * 6.0) * 0.04, 0.025, pri, charge * alpha * 0.6);
        }
        double boom = t - 0.85;
        if (boom > 0) {
            double f = window(t, 0.85, 3.4) * alpha;
            r.sprite(punch.x, punch.y, punch.z, 0.55 + boom * 0.5, t, ColorUtil.fade(sec, f));
            r.sprite(punch.x, punch.y, punch.z, 0.28, t, ColorUtil.fade(-1, f));
            for (int k = 0; k < 3; k++) {
                double bt = boom - k * 0.16;
                if (bt > 0) {
                    wj.D(r, punch, 0.4 + bt * 3.4, 0.06 - k * 0.012, k == 0 ? pri : sec, f * (1.0 - k * 0.25));
                }
            }
            wj.D(r, s, boom, punch, pri, sec, 48, 2.4, f);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4.0 + s.o(600 + i) * 0.4;
                Vec3d from = s.P.add(0, 0.05, 0);
                Vec3d to = from.add(Math.cos(a) * (1.2 + boom * 1.8), 0.02, Math.sin(a) * (1.2 + boom * 1.8));
                wj.F(r, from, to, 0.035, pri, sec, f * 0.7);
            }
        }
    }

    /** Black hole: accretion disc, inward spiral, implosion flash. */
    static void singularity(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.15, 0);
        double vis = window(t, 0, 3.6) * alpha;
        double grow = w3.N(t / 0.5);
        double collapse = w3.N((t - 1.7) / 0.5);
        if (vis > 0.01) {
            Vec3d n = new Vec3d(0.35, 1.0, 0.25).normalize();
            double discR = (0.55 + 0.12 * Math.sin(t * 2.2)) * grow * (1.0 - collapse * 0.55);
            r.softRing(c.x, c.y, c.z, discR, 0.10, ColorUtil.fade(sec, vis * 0.85), n.x, n.y, n.z);
            r.softRing(c.x, c.y, c.z, discR * 0.62, 0.05, ColorUtil.fade(pri, vis), n.x, n.y, n.z);
            r.sprite(c.x, c.y, c.z, 0.16 + collapse * 0.3, t * 2.0, ColorUtil.fade(pri, vis));
            for (int i = 0; i < 42; i++) {
                double cyc = (t * 0.55 + s.o(i + 700)) % 1.0;
                double a = s.o(i + 720) * Math.PI * 2.0 + t * 5.0 + cyc * 4.0;
                double rad = (1.0 - cyc) * 2.0 * grow * (1.0 - collapse * 0.6) + 0.15;
                Vec3d p = c.add(Math.cos(a) * rad, (s.o(i + 740) - 0.5) * rad * 0.55, Math.sin(a) * rad);
                r.sprite(p.x, p.y, p.z, 0.03 + 0.03 * cyc, a, ColorUtil.fade(ColorUtil.mix(pri, sec, cyc), vis * (0.25 + cyc * 0.75)));
            }
            wj.D(r, s.P.add(0, 0.04, 0), 0.8 * grow, 0.04, pri, vis * 0.7);
        }
        double boom = t - 2.05;
        if (boom > 0) {
            double f = window(t, 2.05, 3.6) * alpha;
            r.sprite(c.x, c.y, c.z, 0.35 + boom * 0.4, t, ColorUtil.fade(sec, f));
            r.sprite(c.x, c.y, c.z, 0.16, t, ColorUtil.fade(-1, f));
            wj.D(r, c, 0.3 + boom * 3.2, 0.06, sec, f);
            wj.D(r, s, boom, c, pri, sec, 40, 2.0, f);
        }
    }

    /** Swords rain from the sky and lodge in the ground around the body. */
    static void bladeRain(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        double vis = window(t, 0, 4.2) * alpha;
        wj.D(r, s.P.add(0, 0.04, 0), 0.7 + Math.sin(t * 2.0) * 0.05, 0.03, pri, vis * 0.6);
        for (int i = 0; i < 13; i++) {
            double dropAt = 0.25 + i * 0.13;
            double fall = w3.N((t - dropAt) / 0.28);
            if (fall <= 0) continue;
            double a = s.o(800 + i * 13) * Math.PI * 2.0;
            double rad = 0.45 + s.o(810 + i * 13) * 1.5;
            Vec3d ground = s.P.add(Math.cos(a) * rad, 0, Math.sin(a) * rad);
            Vec3d tip = ground.add(0, 0.06, 0);
            Vec3d top = tip.add(0, 1.05, 0);
            Vec3d cur = top.lerp(tip, 1.0);
            Vec3d bladeTop = cur.add(0, (1.0 - fall) * 5.5, 0);
            Vec3d bladeBot = bladeTop.add(0, -0.85, 0);
            double tilt = (s.o(820 + i * 13) - 0.5) * 0.5;
            Vec3d dir = new Vec3d(Math.cos(a) * tilt, 1, Math.sin(a) * tilt).normalize();
            bladeBot = bladeTop.add(dir.multiply(-0.85));
            double stickFade = window(t, dropAt, 4.2) * alpha;
            wj.F(r, bladeBot, bladeTop, 0.035, pri, sec, stickFade * (fall < 1.0 ? 0.6 : 1.0));
            if (fall >= 1.0) {
                Vec3d guardC = bladeTop.add(dir.multiply(-0.85));
                Vec3d side = new Vec3d(-Math.sin(a), 0, Math.cos(a));
                wj.F(r, guardC.add(side.multiply(-0.14)), guardC.add(side.multiply(0.14)), 0.025, sec, pri, stickFade);
                Vec3d handle = guardC.add(dir.multiply(-0.22));
                wj.F(r, guardC, handle, 0.03, pri, sec, stickFade * 0.9);
                r.sprite(tip.x, tip.y + 0.08, tip.z, 0.07, i, ColorUtil.fade(sec, stickFade * 0.7));
            } else {
                Vec3d trailTop = bladeTop.add(0, 0.7, 0);
                wj.F(r, bladeTop, trailTop, 0.015, sec, pri, stickFade * 0.5);
            }
        }
        double end = t - 2.1;
        if (end > 0) {
            wj.D(r, s, end, s.P.add(0, 0.9, 0), pri, sec, 30, 1.6, window(t, 2.1, 3.4) * alpha);
        }
        for (int i = 0; i < 4; i++) {
            double slash = window(t, 0.5 + i * 0.45, 0.85 + i * 0.45) * alpha;
            if (slash <= 0) continue;
            Vec3d c = around(s, s.P.add(0, 1.1, 0), 900 + i * 7, 0.4, 0, 0.7);
            double a = s.o(950 + i) * Math.PI;
            Vec3d d = new Vec3d(Math.cos(a), (s.o(960 + i) - 0.5), Math.sin(a));
            wj.F(r, c.add(d.multiply(-0.55)), c.add(d.multiply(0.55)), 0.04, sec, -1, slash);
        }
    }

    /** Frost creeps over the body, then the ice shatters. */
    static void absoluteZero(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.05, 0);
        double freeze = w3.N(t / 1.2);
        for (int i = 0; i < 44; i++) {
            if (s.o(i + 1100) > freeze) continue;
            double a = s.o(i + 1120) * Math.PI * 2.0;
            double hgt = 0.25 + s.o(i + 1140) * 1.6;
            double rad = 0.34 + s.o(i + 1160) * 0.22;
            Vec3d p = s.P.add(Math.cos(a) * rad, hgt, Math.sin(a) * rad);
            r.sprite(p.x, p.y, p.z, 0.055, a * 3.0, ColorUtil.fade(sec, alpha * 0.85));
        }
        for (int i = 0; i < 7; i++) {
            double a = i * Math.PI * 2.0 / 7.0 + s.o(1180 + i) * 0.5;
            Vec3d base = s.P.add(Math.cos(a) * 0.55, 0.03, Math.sin(a) * 0.55);
            Vec3d tip = base.add(Math.cos(a) * 0.18 * freeze, (0.4 + s.o(1190 + i) * 0.5) * freeze, Math.sin(a) * 0.18 * freeze);
            wj.F(r, base, tip, 0.045, pri, sec, alpha * freeze * 0.9);
        }
        wj.D(r, s.P.add(0, 0.04, 0), 0.6 + freeze * 0.3, 0.03, pri, alpha * freeze * 0.6);
        double shatter = t - 1.45;
        if (shatter > 0) {
            double f = window(t, 1.45, 3.4) * alpha;
            r.sprite(c.x, c.y, c.z, 0.45, t, ColorUtil.fade(sec, f));
            wj.D(r, s, shatter, c, pri, sec, 42, 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + shatter * 2.0, 0.04, pri, f * 0.8);
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3.0 + s.o(1200 + i);
                Vec3d from = c.add(0, 0.2, 0);
                Vec3d to = from.add(Math.cos(a) * 1.3, (s.o(1210 + i) - 0.5) * 1.2, Math.sin(a) * 1.3);
                wj.F(r, from, to, 0.03, pri, sec, f * 0.8);
            }
        }
    }

    /** Time freezes: hanging motes and a clock ring, then reality cracks. */
    static void timeStop(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.2, 0);
        double frozen = w3.N(t / 0.3);
        double release = t - 1.5;
        for (int i = 0; i < 38; i++) {
            Vec3d base = around(s, c, 1300 + i * 19, 1.7, 0, 2.2);
            Vec3d p = base;
            double fa = 0.75 * alpha;
            if (release > 0) {
                Vec3d dir = base.subtract(c);
                double len = dir.length();
                if (len > 0.01) {
                    p = base.add(dir.multiply(release * 0.55));
                }
                fa = window(t, 1.5, 2.8) * alpha * 0.9;
            }
            r.sprite(p.x, p.y, p.z, 0.045, i * 1.3, ColorUtil.fade(i % 5 == 0 ? sec : pri, fa * (0.4 + frozen * 0.6)));
        }
        Vec3d fwd = new Vec3d(Math.cos(s.u), 0, Math.sin(s.u));
        Vec3d side = new Vec3d(-Math.sin(s.u), 0, Math.cos(s.u));
        Vec3d ringC = c.add(fwd.multiply(1.15));
        wj.D(r, ringC, 0.62, 0.03, pri, frozen * alpha * (release > 0 ? Math.max(0.0, 1.0 - release * 1.4) : 1.0));
        double handA = Math.min(t, 1.5) * 2.4;
        Vec3d handTip = ringC.add(side.multiply(Math.cos(handA) * 0.5)).add(0, Math.sin(handA) * 0.5, 0);
        if (release <= 0.4) {
            wj.F(r, ringC, handTip, 0.035, sec, pri, frozen * alpha);
        }
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            Vec3d p = ringC.add(side.multiply(Math.cos(a) * 0.62)).add(0, Math.sin(a) * 0.62, 0);
            r.sprite(p.x, p.y, p.z, 0.05, a, ColorUtil.fade(sec, frozen * alpha));
        }
        if (release > 0) {
            double f = window(t, 1.5, 3.2) * alpha;
            for (int i = 0; i < 7; i++) {
                double a = i * Math.PI * 2.0 / 7.0 + s.o(1400 + i) * 0.6;
                Vec3d from = c;
                Vec3d mid = from.add(Math.cos(a) * 0.5, (s.o(1410 + i) - 0.5) * 0.8, Math.sin(a) * 0.5);
                Vec3d to = mid.add(Math.cos(a + 0.5) * 0.8, (s.o(1420 + i) - 0.5) * 0.9, Math.sin(a + 0.5) * 0.8);
                wj.F(r, from, mid, 0.03, pri, sec, f);
                wj.F(r, mid, to, 0.022, pri, sec, f * 0.8);
            }
            wj.D(r, s, release, c, pri, sec, 38, 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + release * 2.2, 0.05, sec, f * 0.8);
        }
    }

    /** Jagged lightning strikes hammer the body from the sky. */
    static void thunder(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.3, 0);
        for (int i = 0; i < 3; i++) {
            double at = 0.3 + i * 0.65;
            double age = t - at;
            if (age < 0 || age > 0.5) continue;
            double f = (1.0 - age / 0.5) * alpha;
            Vec3d top = c.add((s.o(1500 + i * 7) - 0.5) * 1.6, 6.0, (s.o(1510 + i * 7) - 0.5) * 1.6);
            Vec3d prev = top;
            for (int k = 1; k <= 5; k++) {
                double tt = k / 5.0;
                Vec3d p = top.lerp(c, tt);
                if (k < 5) {
                    p = p.add((s.o(1520 + i * 31 + k) - 0.5) * 0.7 * (1.0 - tt), (s.o(1530 + i * 31 + k) - 0.5) * 0.3, (s.o(1540 + i * 31 + k) - 0.5) * 0.7 * (1.0 - tt));
                }
                wj.F(r, prev, p, 0.055 * (1.0 - tt * 0.5), pri, sec, f);
                wj.F(r, prev, p, 0.02, -1, -1, f);
                prev = p;
            }
            r.sprite(c.x, c.y, c.z, 0.5, t * 7 + i, ColorUtil.fade(sec, f));
            wj.D(r, s.P.add(0, 0.04, 0), 0.35 + age * 1.6, 0.04, pri, f * 0.8);
        }
        double end = t - 2.05;
        if (end > 0) {
            wj.D(r, s, end, c, pri, sec, 40, 2.1, window(t, 2.05, 3.4) * alpha);
        }
        for (int i = 0; i < 14; i++) {
            double ph = (t * 0.4 + s.o(1550 + i)) % 1.0;
            double a = s.o(1560 + i) * Math.PI * 2.0;
            Vec3d p = s.P.add(Math.cos(a) * 0.5, 0.1 + ph * 2.2, Math.sin(a) * 0.5);
            r.sprite(p.x, p.y, p.z, 0.04, a, ColorUtil.fade(sec, window(t, 0.3, 3.6) * alpha * (1.0 - ph) * 0.7));
        }
    }

    /** A blood moon rises over the kill; crimson rain, then a pulse. */
    static void bloodMoon(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d moon = s.P.add(0, 4.3, 0);
        double rise = w3.N(t / 1.2);
        double vis = window(t, 0, 4.3) * alpha;
        r.sprite(moon.x, moon.y, moon.z, 1.15 * rise, 0.4, ColorUtil.fade(pri, vis * 0.95));
        r.sprite(moon.x, moon.y, moon.z, 0.75 * rise, 0.4, ColorUtil.fade(ColorUtil.mix(pri, -1, 0.25), vis * 0.5));
        r.softRing(moon.x, moon.y, moon.z, 1.35 * rise, 0.05, ColorUtil.fade(sec, vis * 0.7), Math.cos(s.u), 0.15, Math.sin(s.u));
        for (int i = 0; i < 34; i++) {
            double ph = (t * 0.85 + s.o(1600 + i)) % 1.0;
            double a = s.o(1610 + i) * Math.PI * 2.0;
            double rad = 0.4 + s.o(1620 + i) * 1.4;
            Vec3d p = s.P.add(Math.cos(a) * rad, 3.6 - ph * 3.4, Math.sin(a) * rad);
            Vec3d q = p.add(0, 0.34, 0);
            wj.F(r, q, p, 0.02, pri, sec, vis * Math.sin(Math.PI * ph) * 0.75);
        }
        for (int i = 0; i < 12; i++) {
            double a = s.o(1630 + i) * Math.PI * 2.0 + t * 0.4;
            Vec3d p = s.P.add(Math.cos(a) * (0.5 + s.o(1640 + i) * 0.4), 0.25 + s.o(1650 + i) * 0.5, Math.sin(a) * (0.5 + s.o(1640 + i) * 0.4));
            r.sprite(p.x, p.y, p.z, 0.09, a, ColorUtil.fade(sec, vis * 0.35));
        }
        double pulse = t - 2.3;
        if (pulse > 0) {
            double f = window(t, 2.3, 3.8) * alpha;
            wj.D(r, s.P.add(0, 0.05, 0), 0.3 + pulse * 2.4, 0.06, pri, f);
            wj.D(r, s, pulse, s.P.add(0, 1.1, 0), pri, sec, 36, 1.9, f);
            r.sprite(moon.x, moon.y, moon.z, 1.5, 0.4 + pulse, ColorUtil.fade(pri, f * 0.8));
        }
    }

    /** An ethereal dragon coils out of the body and ascends. */
    static void spiritDragon(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        double vis = window(t, 0, 4.4) * alpha;
        Vec3d start = s.P.add(0, 1.0, 0);
        double prog = w3.N(t / 2.6);
        Vec3d prev = null;
        for (int i = 0; i <= 22; i++) {
            double seg = prog * i / 22.0;
            Vec3d p = dragonPath(s, start, seg, t);
            if (prev != null) {
                double segFade = vis * (0.35 + 0.65 * (i / 22.0));
                wj.F(r, prev, p, 0.045 * (i / 22.0), pri, sec, segFade);
            }
            double sz = 0.06 + 0.16 * (i / 22.0);
            r.sprite(p.x, p.y, p.z, sz, i * 0.7 + t * 2.0, ColorUtil.fade(i % 3 == 0 ? sec : pri, vis * (0.45 + 0.55 * (i / 22.0))));
            prev = p;
        }
        Vec3d head = dragonPath(s, start, prog, t);
        r.sprite(head.x, head.y, head.z, 0.34, t * 3.0, ColorUtil.fade(sec, vis));
        r.sprite(head.x, head.y, head.z, 0.16, t * 3.0, ColorUtil.fade(-1, vis * 0.9));
        Vec3d fwdH = dragonPath(s, start, Math.min(1.0, prog + 0.04), t).subtract(head);
        if (fwdH.lengthSquared() > 1e-6) {
            Vec3d d = fwdH.normalize();
            Vec3d side = new Vec3d(-d.z, 0.3, d.x).normalize();
            wj.F(r, head, head.add(side.multiply(0.22)).add(0, 0.16, 0), 0.025, sec, pri, vis);
            wj.F(r, head, head.add(side.multiply(-0.22)).add(0, 0.16, 0), 0.025, sec, pri, vis);
        }
        wj.D(r, s.P.add(0, 0.04, 0), 0.55 + Math.sin(t * 2.4) * 0.06, 0.03, pri, vis * 0.6);
        double end = t - 2.5;
        if (end > 0) {
            wj.D(r, s, end, head, pri, sec, 26, 1.5, window(t, 2.5, 3.8) * alpha);
        }
    }

    private static Vec3d dragonPath(w3 s, Vec3d start, double seg, double t) {
        double a = seg * Math.PI * 5.0 - t * 1.6 + s.u;
        double rad = 0.25 + seg * 1.15;
        return start.add(Math.cos(a) * rad, seg * 3.2, Math.sin(a) * rad);
    }

    /** A blizzard of slash lines shreds the body, ending in a cross-cut. */
    static void thousandCuts(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.15, 0);
        for (int i = 0; i < 42; i++) {
            double at = 0.12 + i * 0.052;
            double age = t - at;
            if (age < 0) break;
            if (age > 0.16) continue;
            double f = (1.0 - age / 0.16) * alpha;
            Vec3d p = around(s, c, 1700 + i * 23, 0.5, 0, 1.1);
            double a = s.o(1800 + i * 23) * Math.PI * 2.0;
            double tilt = (s.o(1810 + i * 23) - 0.5) * 1.4;
            Vec3d d = new Vec3d(Math.cos(a), tilt, Math.sin(a)).normalize();
            double len = 0.45 + s.o(1820 + i * 23) * 0.55;
            wj.F(r, p.add(d.multiply(-len)), p.add(d.multiply(len)), 0.032, pri, sec, f);
            if (i % 4 == 0) {
                r.sprite(p.x, p.y, p.z, 0.13, a, ColorUtil.fade(sec, f * 0.8));
            }
        }
        double end = t - 2.35;
        if (end > 0) {
            double f = window(t, 2.35, 3.6) * alpha;
            Vec3d d1 = new Vec3d(0.8, 0.55, 0.2).normalize();
            Vec3d d2 = new Vec3d(-0.8, 0.55, 0.2).normalize();
            wj.F(r, c.add(d1.multiply(-1.15)), c.add(d1.multiply(1.15)), 0.055, sec, -1, f);
            wj.F(r, c.add(d2.multiply(-1.15)), c.add(d2.multiply(1.15)), 0.055, sec, -1, f);
            r.sprite(c.x, c.y, c.z, 0.4, t, ColorUtil.fade(sec, f));
            wj.D(r, s, end, c, pri, sec, 40, 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + end * 2.4, 0.05, pri, f * 0.8);
        }
    }

    /** A meteor streaks down and detonates. */
    static void skyfall(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d target = s.P.add(0, 0.15, 0);
        Vec3d sky = target.add(-3.2, 6.5, -2.2);
        double fall = w3.N((t - 0.15) / 0.65);
        if (t > 0.15 && fall < 1.0) {
            Vec3d head = sky.lerp(target, fall);
            Vec3d prev = null;
            for (int i = 0; i <= 10; i++) {
                double tt = Math.max(0.0, fall - i * 0.035);
                Vec3d p = sky.lerp(target, tt);
                if (prev != null) {
                    wj.F(r, prev, p, 0.05 * (1.0 - i * 0.07), pri, sec, alpha * 0.9);
                }
                prev = p;
            }
            r.sprite(head.x, head.y, head.z, 0.4, t * 9.0, ColorUtil.fade(sec, alpha));
            r.sprite(head.x, head.y, head.z, 0.18, t * 9.0, ColorUtil.fade(-1, alpha));
        }
        double boom = t - 0.85;
        if (boom > 0) {
            double f = window(t, 0.85, 3.8) * alpha;
            r.sprite(target.x, target.y + 0.4, target.z, 0.6 + boom * 0.5, t, ColorUtil.fade(sec, f));
            r.sprite(target.x, target.y + 0.4, target.z, 0.3, t, ColorUtil.fade(-1, f));
            wj.D(r, s, boom, target.add(0, 0.3, 0), pri, sec, 52, 2.6, f);
            for (int k = 0; k < 3; k++) {
                double bt = boom - k * 0.18;
                if (bt > 0) {
                    wj.D(r, target, 0.35 + bt * 3.0, 0.06 - k * 0.014, k == 0 ? pri : sec, f * (1.0 - k * 0.22));
                }
            }
            for (int i = 0; i < 16; i++) {
                double a = s.o(1900 + i) * Math.PI * 2.0;
                double ph = (boom * 0.5 + s.o(1910 + i)) % 1.0;
                Vec3d p = target.add(Math.cos(a) * (0.3 + s.o(1920 + i) * 0.8), ph * 2.4, Math.sin(a) * (0.3 + s.o(1920 + i) * 0.8));
                r.sprite(p.x, p.y, p.z, 0.05, a, ColorUtil.fade(sec, f * (1.0 - ph) * 0.8));
            }
        }
    }
}
