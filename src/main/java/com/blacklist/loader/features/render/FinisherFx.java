package com.blacklist.loader.features.render;

import com.blacklist.module.modules.player.Performance;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.PostEffects;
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

    /** Particle budget from the client's Performance module: core shapes stay, sprite counts scale. */
    private static double perfScale() {
        PostEffects.Quality q = Performance.effectsCap();
        if (q == null) return 1.0;
        return switch (q) { case Off -> 0.25; case Low -> 0.4; case Medium -> 0.65; default -> 1.0; };
    }
    private static int scaled(int base) {
        return Math.max(2, (int) Math.round(base * perfScale()));
    }

    private static Vec3d around(w3 s, Vec3d center, int seed, double radius, double yBase, double ySpread) {
        double a = s.o(seed) * Math.PI * 2.0;
        double r = radius * (0.35 + 0.65 * s.o(seed + 1));
        return center.add(Math.cos(a) * r, yBase + (s.o(seed + 2) - 0.5) * ySpread, Math.sin(a) * r);
    }

    /** Violet flurry: a blinding barrage of punches wreathed in purple flame, ending in a burst and a smoke cloud. */
    static void barrage(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d center = s.P.add(0, 1.15, 0);
        double vis = window(t, 0, 3.4) * alpha;
        // Purple flame wreath licking around the body during the flurry.
        if (t < 1.9) {
            for (int i = 0; i < 22; i++) {
                double ph = (t * 1.4 + s.o(i + 400)) % 1.0;
                double a = s.o(i + 420) * Math.PI * 2.0 + t * 2.0;
                double rad = 0.42 + s.o(i + 440) * 0.3;
                Vec3d p = center.add(Math.cos(a) * rad, -0.7 + ph * 1.5, Math.sin(a) * rad);
                double f = vis * Math.sin(Math.PI * ph) * 0.8;
                r.sprite(p.x, p.y, p.z, 0.10 + ph * 0.12, a, ColorUtil.fade(i % 3 == 0 ? sec : pri, f));
            }
        }
        // Rapid impact stars hammering the body.
        for (int i = 0; i < 18; i++) {
            double hit = 0.12 + i * 0.1;
            double age = t - hit;
            if (age < 0) break;
            if (age > 0.2) continue;
            double fade = (1.0 - age / 0.2) * vis;
            Vec3d p = around(s, center, 1000 + i * 17, 0.55, 0, 0.9);
            r.sprite(p.x, p.y, p.z, 0.36, i, ColorUtil.fade(pri, fade));
            r.sprite(p.x, p.y, p.z, 0.17, i * 1.7, ColorUtil.fade(-1, fade));
            for (int k = 0; k < 3; k++) {
                double a = s.o(2000 + i * 31 + k) * Math.PI * 2.0;
                Vec3d tip = p.add(Math.cos(a) * 0.42, (s.o(2100 + i * 31 + k) - 0.5) * 0.5, Math.sin(a) * 0.42);
                wj.F(r, p, tip, 0.03, pri, sec, fade * 0.85);
            }
        }
        // Finishing burst with radial spokes.
        double boom = t - 1.9;
        if (boom > 0) {
            double f = window(t, 1.9, 3.4) * alpha;
            r.sprite(center.x, center.y, center.z, 0.55 + boom * 0.3, t * 3.0, ColorUtil.fade(sec, f));
            r.sprite(center.x, center.y, center.z, 0.26, t * 3.0, ColorUtil.fade(-1, f));
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4.0 + s.o(2200 + i) * 0.5;
                Vec3d tip = center.add(Math.cos(a) * 1.15, (s.o(2210 + i) - 0.5) * 0.9, Math.sin(a) * 1.15);
                wj.F(r, center, tip, 0.035, pri, sec, f * 0.8);
            }
            wj.D(r, s, Math.min(boom, 1.19), center, pri, sec, 36, 1.9, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + boom * 2.4, 0.05, pri, f * 0.85);
        }
        // Lingering smoke cloud drifting up.
        double smoke = t - 2.1;
        if (smoke > 0) {
            double f = window(t, 2.1, 3.6) * alpha * 0.55;
            for (int i = 0; i < 10; i++) {
                double a = s.o(2300 + i * 7) * Math.PI * 2.0 + t * 0.3;
                double rad = 0.3 + s.o(2310 + i * 7) * 0.55;
                Vec3d p = center.add(Math.cos(a) * rad, -0.5 + smoke * 0.5 + s.o(2320 + i * 7) * 0.5, Math.sin(a) * rad);
                r.sprite(p.x, p.y, p.z, 0.28 + smoke * 0.22, a, ColorUtil.fade(i % 2 == 0 ? sec : pri, f * (1.0 - smoke * 0.22)));
            }
        }
        wj.D(r, s.P.add(0, 0.04, 0), 0.55 + Math.sin(t * 3.0) * 0.05, 0.03, pri, vis * 0.5);
    }

    /** Energy charges in the victim's chest, then a horizontal beam from the killer tears through and detonates. */
    static void novaBeam(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d victim = s.P.add(0, 1.25, 0);
        // soulDestination is already at chest height (player pos + 1.2y, set at trigger in b.java).
        Vec3d base = s.soulDestination != null && s.soulDestination.distanceTo(victim) > 1.2
                ? s.soulDestination : victim.add(-2.5, 0, 0);
        Vec3d toV = victim.subtract(base);
        double hl = Math.hypot(toV.x, toV.z);
        Vec3d fwdH = hl > 0.01 ? new Vec3d(toV.x / hl, 0, toV.z / hl) : new Vec3d(1, 0, 0);
        Vec3d chestA = base.add(fwdH.multiply(0.28));
        Vec3d dirv = victim.subtract(chestA);
        double len = dirv.length();
        Vec3d dir = len > 0.01 ? dirv.multiply(1.0 / len) : new Vec3d(1, 0, 0);
        Vec3d through = victim.add(dir.multiply(2.4));
        Vec3d camNv = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos().subtract(chestA);
        Vec3d camN = camNv.lengthSquared() > 0.01 ? camNv.normalize() : new Vec3d(0, 0, 1);
        // Phase 1 (0-1.15s): the attacker gathers a crackling orb at their chest; sparks streak inward.
        double charge = w3.N(t / 1.1);
        if (t < 1.3 && charge > 0.01) {
            double orbR = 0.18 + charge * 0.5;
            r.softRing(chestA.x, chestA.y, chestA.z, orbR * 0.55, orbR * 0.55, ColorUtil.fade(pri, charge * alpha * 0.9), camN.x, camN.y, camN.z);
            r.softRing(chestA.x, chestA.y, chestA.z, orbR * 0.26, orbR * 0.3, ColorUtil.fade(-1, charge * alpha), camN.x, camN.y, camN.z);
            int bucket = (int) Math.floor(t * 10.0);
            for (int i = 0; i < scaled(6); i++) {
                Vec3d a = around(s, chestA, 2600 + bucket * 41 + i * 7, 0.25 + charge * 0.55, 0, 0.6);
                Vec3d b = around(s, chestA, 2700 + bucket * 41 + i * 7, 0.2, 0, 0.45);
                wj.F(r, a, b, 0.022, pri, sec, charge * alpha * 0.85);
            }
            for (int i = 0; i < scaled(22); i++) {
                double ph = (t * 1.6 + s.o(i + 2800)) % 1.0;
                double a = s.o(i + 2820) * Math.PI * 2.0 + t * 5.0;
                double rad = (1.0 - ph) * (0.9 + charge * 1.1);
                Vec3d pp = chestA.add(Math.cos(a) * rad, (s.o(i + 2840) - 0.5) * 1.3, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.04, a, ColorUtil.fade(sec, charge * alpha * (0.25 + ph * 0.75)));
            }
        }
        // The orb blows open in a white detonation flash.
        double fin = window(t, 1.05, 1.6) * alpha;
        if (fin > 0.01) {
            double fr = 0.55 + (t - 1.05) * 0.7;
            r.softRing(chestA.x, chestA.y, chestA.z, fr * 0.6, fr * 0.6, ColorUtil.fade(sec, fin * 0.9), camN.x, camN.y, camN.z);
            r.softRing(chestA.x, chestA.y, chestA.z, fr * 0.3, fr * 0.34, ColorUtil.fade(-1, fin), camN.x, camN.y, camN.z);
        }
        // Phase 2 (1.15-2.7s): the beam punches through the victim while an aura ball swallows them.
        double beamOn = window(t, 1.15, 2.75) * alpha;
        if (beamOn > 0.01) {
            double flick = 0.9 + 0.12 * Math.sin(t * 37.0);
            wj.F(r, chestA, through, 0.44 * flick, pri, sec, beamOn * 0.55);
            wj.F(r, chestA, through, 0.25 * flick, sec, -1, beamOn * 0.95);
            wj.F(r, chestA, through, 0.13 * flick, -1, -1, beamOn * 0.95);
            r.softRing(chestA.x, chestA.y, chestA.z, 0.22, 0.24, ColorUtil.fade(sec, beamOn * 0.95), camN.x, camN.y, camN.z);
            r.softRing(chestA.x, chestA.y, chestA.z, 0.11, 0.13, ColorUtil.fade(-1, beamOn), camN.x, camN.y, camN.z);
            double aura = 0.55 + Math.min(1.0, (t - 1.15) * 0.8) * 0.55;
            r.softRing(victim.x, victim.y, victim.z, aura * 0.62, aura * 0.6, ColorUtil.fade(pri, beamOn * 0.8), camN.x, camN.y, camN.z);
            r.softRing(victim.x, victim.y, victim.z, aura * 0.32, aura * 0.36, ColorUtil.fade(-1, beamOn * 0.9), camN.x, camN.y, camN.z);
            for (int i = 0; i < scaled(18); i++) {
                double ph = (t * 2.4 + s.o(i + 6950)) % 1.0;
                double a = s.o(i + 6970) * Math.PI * 2.0;
                double rad = 0.25 + ph * 1.5;
                Vec3d pp = victim.add(Math.cos(a) * rad, (s.o(i + 6990) - 0.5) * 1.6, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.045, a, ColorUtil.fade(sec, beamOn * (1.0 - ph) * 0.9));
            }
            for (int i = 0; i < 3; i++) {
                Vec3d gp = chestA.lerp(through, 0.3 + i * 0.28);
                wj.D(r, new Vec3d(gp.x, s.P.y + 0.04, gp.z), 0.8, 0.05, sec, beamOn * 0.5);
            }
        }
        // Phase 3 (2.7-4.4s): smoke hangs where the victim was; a crackling ring dies on the ground.
        double after = t - 2.7;
        if (after > 0) {
            double f = window(t, 2.7, 4.4) * alpha;
            wj.D(r, s, Math.min(after, 1.19), victim, pri, sec, scaled(46), 2.3, f * 0.7);
            for (int i = 0; i < scaled(14); i++) {
                double ph = (after * 0.35 + s.o(i + 7050)) % 1.0;
                double a = s.o(i + 7070) * Math.PI * 2.0;
                double rad = 0.1 + ph * 0.9;
                Vec3d pp = victim.add(Math.cos(a) * rad, -0.9 + ph * 2.1, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.035, a, ColorUtil.fade(sec, f * (1.0 - ph) * 0.8));
            }
            wj.D(r, s.P.add(0, 0.04, 0), 0.5 + after * 0.9, 0.035, sec, f * 0.8);
            for (int i = 0; i < scaled(8); i++) {
                Vec3d a = around(s, s.P.add(0, 0.15, 0), 7150 + i * 17, 0.9, 0, 0.25);
                double ang = s.o(7170 + i) * Math.PI * 2.0;
                Vec3d b = a.add(Math.cos(ang) * 0.5, 0, Math.sin(ang) * 0.5);
                wj.F(r, a, b, 0.018, sec, -1, f * 0.7);
            }
        }
    }

    /** Golden fire gathers at the fist, then one cataclysmic punch sends a dome shockwave through the ground. */
    static void onePunch(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d fwd = new Vec3d(Math.cos(s.u), 0, Math.sin(s.u));
        Vec3d punch = s.P.add(fwd.multiply(0.85)).add(0, 1.3, 0);
        double charge = w3.N(t / 0.8);
        if (t < 0.9) {
            // Flames licking around the charged fist.
            for (int i = 0; i < 16; i++) {
                double ph = (t * 2.2 + s.o(i + 3000)) % 1.0;
                double a = s.o(i + 3020) * Math.PI * 2.0 + t * 5.0;
                double rad = 0.18 + ph * 0.4;
                Vec3d p = punch.add(Math.cos(a) * rad, -0.2 + ph * 0.7, Math.sin(a) * rad);
                r.sprite(p.x, p.y, p.z, 0.09 + ph * 0.1, a, ColorUtil.fade(i % 2 == 0 ? pri : sec, charge * alpha * Math.sin(Math.PI * ph) * 0.9));
            }
            for (int i = 0; i < 22; i++) {
                double ph = (s.o(i + 3100) + t * 0.9) % 1.0;
                double a = s.o(i + 3120) * Math.PI * 2.0 + t * 3.0;
                double rad = (1.0 - ph) * 2.2;
                Vec3d p = punch.add(Math.cos(a) * rad, (s.o(i + 3140) - 0.5) * 2.0 + (0.5 - ph) * 0.8, Math.sin(a) * rad);
                r.sprite(p.x, p.y, p.z, 0.04, a, ColorUtil.fade(sec, charge * alpha * (0.3 + ph * 0.7)));
            }
            r.sprite(punch.x, punch.y, punch.z, 0.10 + charge * 0.3, t * 4, ColorUtil.fade(pri, charge * alpha));
            r.sprite(punch.x, punch.y, punch.z, 0.06 + charge * 0.14, t * 4, ColorUtil.fade(-1, charge * alpha));
            wj.D(r, s.P.add(0, 0.04, 0), 0.5 + Math.sin(t * 6.0) * 0.04, 0.025, pri, charge * alpha * 0.6);
        }
        double boom = t - 0.85;
        if (boom > 0) {
            double f = window(t, 0.85, 3.6) * alpha;
            r.sprite(punch.x, punch.y, punch.z, 0.6 + boom * 0.5, t, ColorUtil.fade(sec, f));
            r.sprite(punch.x, punch.y, punch.z, 0.3, t, ColorUtil.fade(pri, f));
            r.sprite(punch.x, punch.y, punch.z, 0.15, t, ColorUtil.fade(-1, f));
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5.0 + s.o(3200 + i) * 0.4;
                Vec3d tip = punch.add(Math.cos(a) * 1.2, (s.o(3210 + i) - 0.5) * 1.1, Math.sin(a) * 1.2);
                wj.F(r, punch, tip, 0.035, pri, sec, f * 0.85);
            }
            // Ground dome shockwaves rolling outward.
            for (int k = 0; k < 3; k++) {
                double bt = boom - k * 0.16;
                if (bt > 0) {
                    wj.D(r, s.P.add(0, 0.04, 0), 0.4 + bt * 3.2, 0.06 - k * 0.012, k == 0 ? pri : sec, f * (1.0 - k * 0.25));
                }
            }
            r.softRing(s.P.x, s.P.y + 0.25, s.P.z, 0.5 + boom * 2.2, 0.16, ColorUtil.fade(pri, f * 0.7), 0, 1, 0);
            wj.D(r, s, Math.min(boom, 1.19), punch, pri, sec, 48, 2.4, f);
            for (int i = 0; i < 16; i++) {
                double ph = (boom * 0.5 + s.o(i + 3300)) % 1.0;
                double a = s.o(i + 3320) * Math.PI * 2.0;
                Vec3d p = s.P.add(Math.cos(a) * (0.5 + s.o(i + 3340) * 1.2), 2.6 - ph * 2.4, Math.sin(a) * (0.5 + s.o(i + 3340) * 1.2));
                r.sprite(p.x, p.y, p.z, 0.045, a, ColorUtil.fade(sec, f * (1.0 - ph) * 0.8));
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
            r.softRing(c.x, c.y, c.z, discR * 1.25, 0.04, ColorUtil.fade(pri, vis * 0.45), -n.x, n.y, -n.z);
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
            wj.D(r, s, Math.min(boom, 1.19), c, pri, sec, 40, 2.0, f);
        }
    }

    /** Golden summoning circles open, holy swords rain on the victim, and a colossal blade slams down to finish. */
    static void bladeRain(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d center = s.P.add(0, 1.1, 0);
        Vec3d ground = s.P.add(0, 0.04, 0);
        double vis = window(t, 0, 4.4) * alpha;
        // Summoning circles facing the killer.
        Vec3d toKiller = s.soulDestination != null ? s.soulDestination.subtract(center) : new Vec3d(1, 0, 0);
        Vec3d nrm = toKiller.lengthSquared() > 0.01 ? toKiller.normalize() : new Vec3d(1, 0, 0);
        double circles = w3.N(t / 0.5) * w3.N((1.6 - t) / 0.5);
        if (circles > 0.01) {
            for (int i = 0; i < 6; i++) {
                Vec3d p = around(s, center, 3400 + i * 11, 1.1, 0.4, 1.2);
                double rad = 0.28 + 0.05 * Math.sin(t * 6.0 + i);
                r.softRing(p.x, p.y, p.z, rad, 0.035, ColorUtil.fade(pri, circles * alpha * 0.9), nrm.x, nrm.y, nrm.z);
                r.sprite(p.x, p.y, p.z, 0.07, i + t * 2.0, ColorUtil.fade(sec, circles * alpha * 0.7));
            }
        }
        wj.D(r, ground, 0.7 + Math.sin(t * 2.0) * 0.05, 0.03, pri, vis * 0.6);
        // Falling golden swords.
        for (int i = 0; i < 15; i++) {
            double dropAt = 0.35 + i * 0.11;
            double fall = w3.N((t - dropAt) / 0.18);
            if (fall <= 0) continue;
            double a = s.o(3500 + i * 13) * Math.PI * 2.0;
            double rad = 0.4 + s.o(3510 + i * 13) * 1.5;
            Vec3d tip = s.P.add(Math.cos(a) * rad, 0.06, Math.sin(a) * rad);
            Vec3d top = tip.add(0, (1.0 - fall) * 5.0 + 0.85, 0);
            Vec3d bot = top.add(0, -0.8, 0);
            double tilt = (s.o(3520 + i * 13) - 0.5) * 0.35;
            Vec3d dir = new Vec3d(Math.cos(a) * tilt, 1, Math.sin(a) * tilt).normalize();
            bot = top.add(dir.multiply(-0.8));
            double f = window(t, dropAt, 4.0) * alpha * (fall < 1.0 ? 0.75 : 1.0);
            wj.F(r, bot, top, 0.035, pri, sec, f);
            wj.F(r, top, top.add(dir.multiply(0.5)).add(0, 0.4, 0), 0.015, sec, pri, f * 0.6);
            if (fall >= 1.0) {
                Vec3d guardC = top.add(dir.multiply(-0.8));
                Vec3d side = new Vec3d(-Math.sin(a), 0, Math.cos(a));
                wj.F(r, guardC.add(side.multiply(-0.13)), guardC.add(side.multiply(0.13)), 0.022, sec, pri, f);
                wj.F(r, guardC, guardC.add(dir.multiply(-0.2)), 0.028, pri, sec, f * 0.9);
                r.sprite(tip.x, tip.y + 0.08, tip.z, 0.07, i, ColorUtil.fade(sec, f * 0.7));
            }
        }
        // The colossal finishing blade.
        double slam = w3.N((t - 2.0) / 0.3);
        if (slam > 0.01 && t < 3.6) {
            Vec3d tip = s.P.add(0, 0.05, 0);
            Vec3d top = tip.add(0, (1.0 - slam) * 6.0 + 3.4, 0);
            double f = window(t, 2.0, 3.9) * alpha;
            wj.F(r, tip, top, 0.16, pri, sec, f * 0.9);
            wj.F(r, tip, top, 0.05, -1, -1, f * 0.8);
            Vec3d guardC = top.add(0, -0.4, 0);
            Vec3d side = new Vec3d(Math.cos(s.u + Math.PI / 2), 0, Math.sin(s.u + Math.PI / 2));
            if (slam >= 1.0) {
                wj.F(r, guardC.add(side.multiply(-0.55)), guardC.add(side.multiply(0.55)), 0.08, sec, pri, f);
                wj.F(r, guardC, guardC.add(0, 0.6, 0), 0.07, pri, sec, f * 0.9);
                wj.F(r, tip, tip.add(0, 6.5, 0), 0.3, pri, sec, f * 0.16);
            }
        }
        double end = t - 2.35;
        if (end > 0) {
            double f = window(t, 2.35, 4.0) * alpha;
            r.sprite(center.x, center.y, center.z, 0.5, t, ColorUtil.fade(sec, f));
            wj.D(r, s, Math.min(end, 1.19), center, pri, sec, 44, 2.2, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + end * 2.6, 0.06, pri, f * 0.9);
            wj.D(r, s.P.add(0, 0.04, 0), 0.65, 0.03, sec, f * 0.6);
        }
    }

    /** Frost races over the body, a crystal cage grows around it, then the ice shatters. */
    static void absoluteZero(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.05, 0);
        double freeze = w3.N(t / 1.2);
        for (int i = 0; i < 52; i++) {
            if (s.o(i + 4100) > freeze) continue;
            double a = s.o(i + 4120) * Math.PI * 2.0;
            double hgt = 0.25 + s.o(i + 4140) * 1.6;
            double rad = 0.34 + s.o(i + 4160) * 0.22;
            Vec3d p = s.P.add(Math.cos(a) * rad, hgt, Math.sin(a) * rad);
            r.sprite(p.x, p.y, p.z, 0.09, a * 3.0, ColorUtil.fade(sec, alpha * 0.95));
        }
        // Crystal shards growing up around the body.
        for (int i = 0; i < 7; i++) {
            double a = i * Math.PI * 2.0 / 7.0 + s.o(4180 + i) * 0.5;
            Vec3d base = s.P.add(Math.cos(a) * 0.55, 0.03, Math.sin(a) * 0.55);
            double hgt = (0.5 + s.o(4190 + i) * 0.9) * freeze;
            Vec3d tip = base.add(Math.cos(a) * 0.16 * freeze, hgt, Math.sin(a) * 0.16 * freeze);
            wj.F(r, base, tip, 0.08, pri, sec, alpha * freeze * 0.9);
            wj.F(r, base.add(0, 0.02, 0), base.lerp(tip, 0.55), 0.035, sec, pri, alpha * freeze * 0.7);
            if (freeze > 0.5) {
                r.sprite(tip.x, tip.y, tip.z, 0.1, i, ColorUtil.fade(sec, alpha * freeze * 0.85));
            }
        }
        // Ice bands locking the cage around the body.
        r.softRing(s.P.x, s.P.y + 0.55, s.P.z, 0.62 * freeze + 0.01, 0.05, ColorUtil.fade(pri, alpha * freeze * 0.75), 0, 1, 0);
        r.softRing(s.P.x, s.P.y + 1.35, s.P.z, 0.5 * freeze + 0.01, 0.045, ColorUtil.fade(sec, alpha * freeze * 0.65), 0, 1, 0);
        r.softRing(s.P.x, s.P.y + 0.04, s.P.z, 0.75 * freeze + 0.01, 0.06, ColorUtil.fade(sec, alpha * freeze * 0.5), 0, 1, 0);
        // One tall central crystal behind the body.
        if (freeze > 0.05) {
            Vec3d back = new Vec3d(Math.cos(s.u + Math.PI), 0, Math.sin(s.u + Math.PI));
            Vec3d cbase = s.P.add(back.multiply(0.4)).add(0, 0.05, 0);
            Vec3d ctip0 = cbase.add(back.multiply(0.25));
            Vec3d ctip = new Vec3d(ctip0.x, cbase.y + 2.1 * freeze, ctip0.z);
            wj.F(r, cbase, ctip, 0.16, pri, sec, alpha * freeze * 0.75);
            wj.F(r, cbase, ctip.add(back.multiply(0.12)), 0.06, sec, -1, alpha * freeze * 0.5);
        }
        wj.D(r, s.P.add(0, 0.04, 0), 0.6 + freeze * 0.3, 0.03, pri, alpha * freeze * 0.6);
        double shatter = t - 1.45;
        if (shatter > 0) {
            double f = window(t, 1.45, 3.4) * alpha;
            r.sprite(c.x, c.y, c.z, 0.62, t, ColorUtil.fade(sec, f));
            wj.D(r, s, Math.min(shatter, 1.19), c, pri, sec, 42, 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + shatter * 2.0, 0.04, pri, f * 0.8);
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI * 2.0 / 12.0 + s.o(4200 + i);
                Vec3d from = c.add(0, 0.2, 0);
                Vec3d to = from.add(Math.cos(a) * 1.3, (s.o(4210 + i) - 0.5) * 1.2, Math.sin(a) * 1.3);
                wj.F(r, from, to, 0.045, pri, sec, f * 0.85);
                r.sprite(to.x, to.y, to.z, 0.08, a, ColorUtil.fade(sec, f * 0.7));
            }
        }
    }

    /** Time freezes: a clockwork seal hangs over the victim with dust frozen mid-air — then reality cracks. */
    static void timeStop(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.2, 0);
        double frozen = w3.N(t / 0.3);
        double release = t - 1.5;
        for (int i = 0; i < 38; i++) {
            Vec3d base = around(s, c, 4300 + i * 19, 1.7, 0, 2.2);
            Vec3d p = base;
            double fa = 0.75 * alpha;
            if (release > 0) {
                Vec3d dir = base.subtract(c);
                if (dir.lengthSquared() > 0.01) {
                    p = base.add(dir.multiply(release * 0.55));
                }
                fa = window(t, 1.5, 2.8) * alpha * 0.9;
            }
            r.sprite(p.x, p.y, p.z, 0.045, i * 1.3, ColorUtil.fade(i % 5 == 0 ? sec : pri, fa * (0.4 + frozen * 0.6)));
        }
        Vec3d fwd = new Vec3d(Math.cos(s.u), 0, Math.sin(s.u));
        Vec3d side = new Vec3d(-Math.sin(s.u), 0, Math.cos(s.u));
        Vec3d ringC = c.add(fwd.multiply(1.35));
        double ringFade = frozen * alpha * (release > 0 ? Math.max(0.0, 1.0 - release * 1.4) : 1.0);
        wj.D(r, ringC, 0.62, 0.03, pri, ringFade);
        double handA = Math.min(t, 1.5) * 2.4;
        Vec3d handTip = ringC.add(side.multiply(Math.cos(handA) * 0.5)).add(0, Math.sin(handA) * 0.5, 0);
        if (release <= 0.4) {
            wj.F(r, ringC, handTip, 0.035, sec, pri, frozen * alpha);
            Vec3d hand2 = ringC.add(side.multiply(Math.cos(handA + 2.2) * 0.34)).add(0, Math.sin(handA + 2.2) * 0.34, 0);
            wj.F(r, ringC, hand2, 0.025, pri, sec, frozen * alpha * 0.8);
        }
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            Vec3d p = ringC.add(side.multiply(Math.cos(a) * 0.62)).add(0, Math.sin(a) * 0.62, 0);
            r.sprite(p.x, p.y, p.z, i % 3 == 0 ? 0.07 : 0.045, a, ColorUtil.fade(sec, frozen * alpha));
        }
        // Clock circle etched on the ground.
        wj.D(r, s.P.add(0, 0.04, 0), 1.55, 0.035, pri, ringFade * 0.8);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0 + t * 0.0;
            Vec3d p = s.P.add(Math.cos(a) * 1.55, 0.07, Math.sin(a) * 1.55);
            r.sprite(p.x, p.y, p.z, 0.05, a, ColorUtil.fade(sec, ringFade * 0.85));
        }
        if (release > 0) {
            double f = window(t, 1.5, 3.2) * alpha;
            for (int i = 0; i < 7; i++) {
                double a = i * Math.PI * 2.0 / 7.0 + s.o(4400 + i) * 0.6;
                Vec3d from = c;
                Vec3d mid = from.add(Math.cos(a) * 0.5, (s.o(4410 + i) - 0.5) * 0.8, Math.sin(a) * 0.5);
                Vec3d to = mid.add(Math.cos(a + 0.5) * 0.8, (s.o(4420 + i) - 0.5) * 0.9, Math.sin(a + 0.5) * 0.8);
                wj.F(r, from, mid, 0.03, pri, sec, f);
                wj.F(r, mid, to, 0.022, pri, sec, f * 0.8);
            }
            wj.D(r, s, Math.min(release, 1.19), c, pri, sec, 38, 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + release * 2.2, 0.05, sec, f * 0.8);
        }
    }

    /** Lightning crackles over the body, then three bolts hammer it out of a dark sky. */
    static void thunder(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.3, 0);
        // Crackling arcs crawling over the victim before and between strikes.
        if (t < 2.1) {
            int bucket = (int) Math.floor(t * 8.0);
            double f = window(t, 0, 2.3) * alpha * 0.85;
            for (int i = 0; i < 6; i++) {
                Vec3d a = around(s, c, 4500 + bucket * 97 + i * 13, 0.5, 0, 1.1);
                Vec3d b = around(s, c, 4600 + bucket * 97 + i * 13, 0.45, 0, 1.0);
                wj.F(r, a, bucket % 2 == 0 ? b : a.lerp(b, 0.5), 0.022, pri, sec, f);
            }
        }
        for (int i = 0; i < 3; i++) {
            double at = 0.3 + i * 0.65;
            double age = t - at;
            if (age < 0 || age > 0.5) continue;
            double f = (1.0 - age / 0.5) * alpha;
            double thick = 1.0 + i * 0.55;
            Vec3d top = c.add((s.o(4700 + i * 7) - 0.5) * 1.6, 6.0, (s.o(4710 + i * 7) - 0.5) * 1.6);
            Vec3d prev = top;
            for (int k = 1; k <= 7; k++) {
                double tt = k / 7.0;
                Vec3d p = top.lerp(c, tt);
                if (k < 7) {
                    p = p.add((s.o(4720 + i * 31 + k) - 0.5) * 0.7 * (1.0 - tt), (s.o(4730 + i * 31 + k) - 0.5) * 0.3, (s.o(4740 + i * 31 + k) - 0.5) * 0.7 * (1.0 - tt));
                }
                wj.F(r, prev, p, 0.085 * thick * (1.0 - tt * 0.45), pri, sec, f);
                wj.F(r, prev, p, 0.034 * thick, -1, -1, f);
                if (k == 3 || k == 5) {
                    Vec3d bp = p.add((s.o(4900 + i * 41 + k) - 0.5) * 1.7, -0.9, (s.o(4910 + i * 41 + k) - 0.5) * 1.7);
                    wj.F(r, p, p.lerp(bp, 0.55), 0.035 * thick, pri, sec, f * 0.8);
                    wj.F(r, p.lerp(bp, 0.55), bp, 0.02 * thick, sec, -1, f * 0.6);
                }
                prev = p;
            }
            r.sprite(c.x, c.y, c.z, 0.34 + i * 0.08, t * 7 + i, ColorUtil.fade(sec, f * 0.85));
            wj.D(r, s.P.add(0, 0.04, 0), 0.35 + age * 1.6, 0.04 + i * 0.01, pri, f * 0.8);
        }
        double end = t - 2.05;
        if (end > 0) {
            wj.D(r, s, Math.min(end, 1.19), c, pri, sec, 40, 2.1, window(t, 2.05, 3.4) * alpha);
        }
        for (int i = 0; i < 14; i++) {
            double ph = (t * 0.4 + s.o(4750 + i)) % 1.0;
            double a = s.o(4760 + i) * Math.PI * 2.0;
            Vec3d p = s.P.add(Math.cos(a) * 0.5, 0.1 + ph * 2.2, Math.sin(a) * 0.5);
            r.sprite(p.x, p.y, p.z, 0.04, a, ColorUtil.fade(sec, window(t, 0.3, 3.6) * alpha * (1.0 - ph) * 0.7));
        }
    }

    /** A blood moon swells over the kill; crimson petals fall, a diagonal slash cuts through, then a red pulse. */
    static void bloodMoon(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d moon = s.P.add(0, 3.7, 0);
        double rise = w3.N(t / 1.2);
        double vis = window(t, 0, 4.3) * alpha;
        // The moon is a SOLID camera-facing disc (alpha-blended stacked rings) so it occludes
        // the sky and stays deep blood-red; additive rings alone blow out to pink over daylight.
        // The sprite texture is a star and must never be used for the moon.
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d moonNv = camPos.subtract(moon);
        Vec3d moonN = moonNv.lengthSquared() > 0.01 ? moonNv.normalize() : new Vec3d(0, 0, 1);
        Vec3d disc = moon.add(moonN.multiply(-0.07));
        r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
        for (int i = 0; i < 14; i++) {
            double rr = (0.10 + i * 0.11) * rise;
            int col = 0xFF7A0D1E;
            if (i == 0) col = 0xFF560A16;
            if (i >= 12) col = 0xFF8F1226;
            r.softRing(disc.x, disc.y, disc.z, rr, 0.19, ColorUtil.fade(col, vis * 0.97), moonN.x, moonN.y, moonN.z);
        }
        r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        r.softRing(moon.x, moon.y, moon.z, 1.62 * rise, 0.08, ColorUtil.fade(ColorUtil.mix(sec, 0xFF50060F, 0.35), vis * 0.35), moonN.x, moonN.y, moonN.z);
        r.softRing(moon.x, moon.y, moon.z, 1.95 * rise, 0.18, ColorUtil.fade(ColorUtil.mix(pri, 0xFF20040A, 0.6), vis * 0.12), moonN.x, moonN.y, moonN.z);
        // Falling crimson petals.
        for (int i = 0; i < 34; i++) {
            double ph = (t * 0.85 + s.o(4800 + i)) % 1.0;
            double a = s.o(4810 + i) * Math.PI * 2.0;
            double rad = 0.4 + s.o(4820 + i) * 1.4;
            double sway = Math.sin(t * 3.0 + i * 1.7) * 0.18;
            Vec3d p = s.P.add(Math.cos(a) * rad + sway, 3.6 - ph * 3.4, Math.sin(a) * rad);
            r.sprite(p.x, p.y, p.z, 0.07, a + t * 2.0, ColorUtil.fade(i % 3 == 0 ? sec : pri, vis * Math.sin(Math.PI * ph) * 0.9));
        }
        // Diagonal slash across the victim under the moon.
        for (int i = 0; i < 2; i++) {
            double at = 1.15 + i * 0.8;
            double f = window(t, at, at + 0.45) * alpha;
            if (f <= 0) continue;
            Vec3d c = s.P.add(0, 1.15, 0);
            Vec3d d = new Vec3d(Math.cos(s.u + 0.7 + i * 0.5), -0.75, Math.sin(s.u + 0.7 + i * 0.5)).normalize();
            wj.F(r, c.add(d.multiply(-1.7)), c.add(d.multiply(1.7)), 0.045, pri, sec, f);
            wj.F(r, c.add(d.multiply(-1.7)), c.add(d.multiply(1.7)), 0.018, -1, -1, f * 0.9);
            r.sprite(c.x, c.y, c.z, 0.3, i, ColorUtil.fade(sec, f * 0.8));
        }
        double pulse = t - 2.3;
        if (pulse > 0) {
            double f = window(t, 2.3, 3.8) * alpha;
            wj.D(r, s.P.add(0, 0.05, 0), 0.3 + pulse * 2.4, 0.06, pri, f);
            wj.D(r, s, Math.min(pulse, 1.19), s.P.add(0, 1.1, 0), pri, sec, 36, 1.9, f);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            r.softRing(moon.x, moon.y, moon.z, 1.6 + pulse * 0.7, 0.09, ColorUtil.fade(0xFF8F1226, f * 0.85), moonN.x, moonN.y, moonN.z);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        }
    }

    /** An ethereal dragon coils out of a ground seal, winds around the victim, then dives as a pillar of light. */
    static void spiritDragon(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        double vis = window(t, 0, 4.4) * alpha;
        Vec3d start = s.P.add(0, 0.25, 0);
        wj.D(r, s.P.add(0, 0.04, 0), 0.85, 0.035, pri, vis * 0.7);
        double prog = w3.N(t / 2.4);
        Vec3d prev = null;
        for (int i = 0; i <= 24; i++) {
            double seg = prog * i / 24.0;
            Vec3d p = dragonPath(s, start, seg, t);
            if (prev != null) {
                double segFade = vis * (0.35 + 0.65 * (i / 24.0));
                wj.F(r, prev, p, 0.02 + 0.065 * (i / 24.0), pri, sec, segFade);
                wj.F(r, prev, p, 0.010 + 0.022 * (i / 24.0), sec, pri, segFade * 0.4);
            }
            if (i % 2 == 0) {
                double sz = 0.07 + 0.13 * (i / 24.0);
                r.sprite(p.x, p.y, p.z, sz, i * 0.7 + t * 2.0, ColorUtil.fade(i % 6 == 0 ? sec : pri, vis * (0.45 + 0.55 * (i / 24.0))));
            }
            prev = p;
        }
        Vec3d head = dragonPath(s, start, prog, t);
        r.sprite(head.x, head.y, head.z, 0.36, t * 3.0, ColorUtil.fade(sec, vis));
        r.sprite(head.x, head.y, head.z, 0.17, t * 3.0, ColorUtil.fade(-1, vis * 0.9));
        Vec3d fwdH = dragonPath(s, start, Math.min(1.0, prog + 0.04), t).subtract(head);
        if (fwdH.lengthSquared() > 1e-6) {
            Vec3d d = fwdH.normalize();
            Vec3d side = new Vec3d(-d.z, 0.3, d.x).normalize();
            wj.F(r, head, head.add(side.multiply(0.24)).add(0, 0.18, 0), 0.028, sec, pri, vis);
            wj.F(r, head, head.add(side.multiply(-0.24)).add(0, 0.18, 0), 0.028, sec, pri, vis);
        }
        double dive = t - 2.5;
        if (dive > 0) {
            double f = window(t, 2.5, 4.0) * alpha;
            Vec3d victim = s.P.add(0, 1.1, 0);
            wj.F(r, head, victim, 0.13, pri, sec, f * 0.8);
            wj.F(r, head, victim, 0.05, sec, -1, f);
            r.sprite(victim.x, victim.y, victim.z, 0.5, t, ColorUtil.fade(sec, f));
            wj.D(r, s, Math.min(dive, 1.19), victim, pri, sec, 36, 1.9, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + dive * 2.2, 0.05, pri, f * 0.85);
            for (int i = 0; i < 16; i++) {
                double ph = (dive * 0.5 + s.o(4900 + i)) % 1.0;
                p2(s, r, victim, i, ph, f);
            }
        }
    }

    private static void p2(w3 s, Render3D r, Vec3d victim, int i, double ph, double f) {
        double a = s.o(4910 + i) * Math.PI * 2.0;
        Vec3d p = victim.add(Math.cos(a) * (0.3 + s.o(4920 + i) * 0.7), ph * 2.0 - 0.6, Math.sin(a) * (0.3 + s.o(4920 + i) * 0.7));
        r.sprite(p.x, p.y, p.z, 0.05, a, ColorUtil.fade(ColorUtil.mix(-1, 0xFF2EE6A8, 0.4), f * (1.0 - ph) * 0.8));
    }

    private static Vec3d dragonPath(w3 s, Vec3d start, double seg, double t) {
        double a = seg * Math.PI * 5.0 - t * 1.6 + s.u;
        double rad = 0.25 + seg * 1.15;
        return start.add(Math.cos(a) * rad, 0.5 + seg * 3.1, Math.sin(a) * rad);
    }

    /** A blizzard of slash lines shreds the body, finished by a cross-cut. */
    static void thousandCuts(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d c = s.P.add(0, 1.15, 0);
        for (int i = 0; i < 46; i++) {
            double at = 0.1 + i * 0.048;
            double age = t - at;
            if (age < 0) break;
            if (age > 0.38) continue;
            double f = (1.0 - age / 0.38) * alpha;
            Vec3d p = around(s, c, 5000 + i * 23, 0.5, 0, 1.1);
            double a = s.o(5100 + i * 23) * Math.PI * 2.0;
            double tilt = (s.o(5110 + i * 23) - 0.5) * 1.4;
            Vec3d d = new Vec3d(Math.cos(a), tilt, Math.sin(a)).normalize();
            double len = 0.55 + s.o(5120 + i * 23) * 0.75;
            wj.F(r, p.add(d.multiply(-len)), p.add(d.multiply(len)), 0.055, sec, -1, f);
            wj.F(r, p.add(d.multiply(-len * 0.7)), p.add(d.multiply(len * 0.7)), 0.02, -1, -1, f);
            if (i % 2 == 0) {
                r.sprite(p.x, p.y, p.z, 0.14, a, ColorUtil.fade(sec, f * 0.8));
            }
        }
        double end = t - 2.35;
        if (end > 0) {
            double f = window(t, 2.35, 3.6) * alpha;
            Vec3d d1 = new Vec3d(0.8, 0.55, 0.2).normalize();
            Vec3d d2 = new Vec3d(-0.8, 0.55, 0.2).normalize();
            wj.F(r, c.add(d1.multiply(-1.35)), c.add(d1.multiply(1.35)), 0.08, sec, -1, f);
            wj.F(r, c.add(d2.multiply(-1.35)), c.add(d2.multiply(1.35)), 0.08, sec, -1, f);
            r.sprite(c.x, c.y, c.z, 0.5, t, ColorUtil.fade(sec, f));
            r.sprite(c.x, c.y, c.z, 0.24, t, ColorUtil.fade(-1, f));
            wj.D(r, s, Math.min(end, 1.19), c, pri, sec, 40, 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + end * 2.4, 0.05, pri, f * 0.8);
        }
    }

    /** The victim is hurled skyward inside spiralling rings — then crashes back down as a meteor. */
    static void skyfall(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d ground = s.P.add(0, 0.1, 0);
        // Launch: energy rings spiral up around the rising victim.
        double launch = w3.N(t / 1.1);
        if (t < 1.5) {
            double f = window(t, 0, 1.7) * alpha;
            for (int i = 0; i < 4; i++) {
                double ht = launch * 4.2 - i * 0.55;
                if (ht <= 0) continue;
                double rad = 0.55 + 0.08 * Math.sin(t * 7.0 + i * 1.9);
                r.softRing(ground.x, ground.y + ht, ground.z, rad, 0.045, ColorUtil.fade(i == 0 ? pri : sec, f * (0.55 + launch * 0.45)), 0, 1, 0);
            }
            for (int i = 0; i < 3; i++) {
                double a = i * Math.PI * 2.0 / 3.0 + t * 2.5;
                Vec3d b = ground.add(Math.cos(a) * 0.5, 0.05, Math.sin(a) * 0.5);
                Vec3d tp = b.add(Math.cos(a + 1.2) * 0.5, launch * 4.2, Math.sin(a + 1.2) * 0.5);
                wj.F(r, b, tp, 0.03, pri, sec, f * 0.65);
            }
            r.sprite(ground.x, ground.y + launch * 4.2, ground.z, 0.3 + launch * 0.3, t * 5.0, ColorUtil.fade(sec, f * launch));
            wj.D(r, ground, 0.6 + Math.sin(t * 5.0) * 0.05, 0.03, pri, f * 0.7);
        }
        Vec3d peak = ground.add(0, 4.2, 0);
        // The meteor streak back down.
        double fall = w3.N((t - 1.15) / 0.4);
        if (t > 1.15 && fall < 1.0) {
            Vec3d prev = null;
            for (int i = 0; i <= 10; i++) {
                double tt = Math.max(0.0, fall - i * 0.035);
                Vec3d p = peak.lerp(ground, tt);
                if (prev != null) {
                    wj.F(r, prev, p, 0.055 * (1.0 - i * 0.06), pri, sec, alpha * 0.95);
                }
                prev = p;
            }
            Vec3d head = peak.lerp(ground, fall);
            r.sprite(head.x, head.y, head.z, 0.42, t * 9.0, ColorUtil.fade(sec, alpha));
            r.sprite(head.x, head.y, head.z, 0.19, t * 9.0, ColorUtil.fade(-1, alpha));
        }
        // Impact.
        double boom = t - 1.6;
        if (boom > 0) {
            double f = window(t, 1.6, 3.9) * alpha;
            r.sprite(ground.x, ground.y + 0.4, ground.z, 0.65 + boom * 0.5, t, ColorUtil.fade(sec, f));
            r.sprite(ground.x, ground.y + 0.4, ground.z, 0.32, t, ColorUtil.fade(-1, f));
            wj.D(r, s, Math.min(boom, 1.19), ground.add(0, 0.3, 0), pri, sec, 52, 2.6, f);
            for (int k = 0; k < 3; k++) {
                double bt = boom - k * 0.18;
                if (bt > 0) {
                    wj.D(r, ground, 0.35 + bt * 3.0, 0.06 - k * 0.014, k == 0 ? pri : sec, f * (1.0 - k * 0.22));
                }
            }
            for (int i = 0; i < 18; i++) {
                double a = s.o(5200 + i) * Math.PI * 2.0;
                double ph = (boom * 0.5 + s.o(5210 + i)) % 1.0;
                Vec3d p = ground.add(Math.cos(a) * (0.3 + s.o(5220 + i) * 0.9), ph * 2.4, Math.sin(a) * (0.3 + s.o(5220 + i) * 0.9));
                r.sprite(p.x, p.y, p.z, 0.05, a, ColorUtil.fade(sec, f * (1.0 - ph) * 0.8));
            }
            for (int i = 0; i < 10; i++) {
                double a = s.o(5230 + i) * Math.PI * 2.0;
                Vec3d from = ground.add(0, 0.15, 0);
                Vec3d to = from.add(Math.cos(a) * (0.8 + boom * 1.6), 0.03, Math.sin(a) * (0.8 + boom * 1.6));
                wj.F(r, from, to, 0.03, pri, sec, f * 0.7);
            }
        }
    }
}
