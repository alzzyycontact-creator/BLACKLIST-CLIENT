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

    /** Violet flurry: a blinding barrage of punches wreathed in purple flame, a white finishing flash, then a purple smoke cloud. */
    static void barrage(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d C = s.P.add(0, 1.15, 0);
        Vec3d A = s.soulDestination != null && s.soulDestination.distanceTo(C) > 1.2 ? s.soulDestination : C.add(-2.4, 0.05, 0);
        Vec3d fist = A.lerp(C, 0.55).add(0, 0.12, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        double vis = window(t, 0, 4.55) * alpha;
        // Phase 1 (0-2.0s): impact discs hammer the body, fist streaks blur between hits, purple flame wreathes it.
        if (t < 2.05) {
            for (int i = 0; i < 22; i++) {
                double hit = 0.08 + i * 0.088;
                double age = t - hit;
                if (age < 0) break;
                if (age > 0.2) continue;
                double f = (1.0 - age / 0.2) * vis;
                Vec3d pp = around(s, C, 1000 + i * 17, 0.5, 0, 1.0);
                r.softRing(pp.x, pp.y, pp.z, 0.07, 0.17, ColorUtil.fade(pri, f * 0.9), camN.x, camN.y, camN.z);
                r.softRing(pp.x, pp.y, pp.z, 0.035, 0.08, ColorUtil.fade(-1, f), camN.x, camN.y, camN.z);
                wj.F(r, fist, pp, 0.03, pri, sec, f * 0.8);
                for (int k = 0; k < 2; k++) {
                    double a = s.o(2000 + i * 31 + k) * Math.PI * 2.0;
                    Vec3d tip = pp.add(Math.cos(a) * 0.4, (s.o(2100 + i * 31 + k) - 0.5) * 0.5, Math.sin(a) * 0.4);
                    wj.F(r, pp, tip, 0.028, pri, sec, f * 0.85);
                }
            }
            for (int i = 0; i < scaled(20); i++) {
                double ph = (t * 1.5 + s.o(i + 400)) % 1.0;
                double a = s.o(i + 420) * Math.PI * 2.0 + t * 2.2;
                double rad = 0.4 + s.o(i + 440) * 0.3;
                Vec3d pp = C.add(Math.cos(a) * rad, -0.75 + ph * 1.6, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.04 + ph * 0.035, a, ColorUtil.fade(i % 3 == 0 ? sec : pri, vis * Math.sin(Math.PI * ph) * 0.8));
            }
            wj.D(r, s.P.add(0, 0.04, 0), 0.55 + Math.sin(t * 7.0) * 0.05, 0.03, pri, vis * 0.45);
            r.softRing(C.x, C.y, C.z, 0.28, 0.5, ColorUtil.fade(pri, vis * 0.3), camN.x, camN.y, camN.z);
        }
        // Phase 2 (2.0-2.5s): the flurry peaks in a white radial flash.
        double boom = t - 2.0;
        if (boom > 0 && boom < 0.5) {
            double f = (1.0 - boom / 0.5) * alpha;
            double fr = 0.7 + boom * 1.4;
            r.softRing(C.x, C.y, C.z, fr * 0.62, fr * 0.62, ColorUtil.fade(sec, f * 0.85), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, fr * 0.32, fr * 0.34, ColorUtil.fade(-1, f), camN.x, camN.y, camN.z);
            int rayCount = scaled(18);
            for (int i = 0; i < rayCount; i++) {
                double a = i * Math.PI * 2.0 / rayCount + s.o(2200 + i) * 0.28;
                double rayLen = 1.45 + s.o(2220 + i) * 1.1;
                Vec3d tip = C.add(Math.cos(a) * rayLen, (s.o(2210 + i) - 0.5) * 1.35, Math.sin(a) * rayLen);
                int rc = (i % 3 == 0) ? -1 : (i % 2 == 0 ? sec : pri);
                r.ribbon(C, tip, 0.032 + s.o(2230 + i) * 0.018, ColorUtil.fade(rc, f * 0.92), ColorUtil.fade(pri, 0.0));
            }
        }
        // Phase 3 (2.2-4.55s): purple smoke hangs where the victim stood; a ground ring dies out.
        double smoke = t - 2.2;
        if (smoke > 0) {
            double f = window(t, 2.2, 4.55) * alpha;
            wj.D(r, s, Math.min(smoke, 1.19), C, pri, sec, scaled(36), 1.9, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + smoke * 1.5, 0.045, pri, f * 0.8);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            for (int i = 0; i < scaled(12); i++) {
                double a = s.o(2300 + i * 7) * Math.PI * 2.0 + t * 0.4;
                double rad = 0.25 + s.o(2310 + i * 7) * 0.6;
                Vec3d pp = C.add(Math.cos(a) * rad, -0.5 + smoke * 0.45 + s.o(2320 + i * 7) * 0.6, Math.sin(a) * rad);
                double rr = 0.22 + smoke * 0.14;
                r.softRing(pp.x, pp.y, pp.z, rr, rr, ColorUtil.fade(ColorUtil.mix(i % 2 == 0 ? sec : pri, 0xFF7A7684, 0.55), f * 0.38 * (1.0 - smoke * 0.18)), camN.x, camN.y, camN.z);
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        }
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
            // Saturated outer cyan envelope (no white core blowout) + crisp inner beam core.
            r.ribbon(chestA, through, 0.46 * flick, ColorUtil.fade(pri, beamOn * 0.48), ColorUtil.fade(sec, beamOn * 0.38));
            r.ribbon(chestA, through, 0.24 * flick, ColorUtil.fade(sec, beamOn * 0.85), ColorUtil.fade(pri, beamOn * 0.7));
            r.ribbon(chestA, through, 0.11 * flick, ColorUtil.fade(-1, beamOn * 0.92), ColorUtil.fade(sec, beamOn * 0.85));
            // Concentric shock rings travelling down the beam axis (Nova_Beam.mp4 @ 2.05s).
            double travel = ((t - 1.15) * 2.6) % 1.0;
            for (int ri = 0; ri < 4; ri++) {
                double rp = (travel + ri * 0.25) % 1.0;
                Vec3d ringP = chestA.lerp(through, rp);
                double rr = (0.34 + rp * 0.36) * flick;
                double rf = beamOn * Math.sin(Math.PI * rp) * 0.82;
                r.softRing(ringP.x, ringP.y, ringP.z, rr, rr * 0.08, ColorUtil.fade(ri % 2 == 0 ? sec : pri, rf), dir.x, dir.y, dir.z);
            }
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
        Vec3d C = s.P.add(0, 1.2, 0);
        Vec3d A = s.soulDestination != null && s.soulDestination.distanceTo(C) > 1.2 ? s.soulDestination : C.add(-2.4, 0.05, 0);
        Vec3d toA = A.subtract(C);
        Vec3d dirA = Math.hypot(toA.x, toA.z) > 0.01 ? new Vec3d(toA.x, 0, toA.z).normalize() : new Vec3d(1, 0, 0);
        Vec3d impact = C.add(dirA.multiply(0.5)).add(0, 0.1, 0);
        Vec3d fist = A.lerp(C, 0.45).add(0, 0.1, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        // Phase 1 (0-0.85s): golden flames gather at the cocked fist, sparks streaking inward.
        double charge = w3.N(t / 0.85);
        if (t < 0.9) {
            for (int i = 0; i < scaled(16); i++) {
                double ph = (t * 2.2 + s.o(i + 3000)) % 1.0;
                double a = s.o(i + 3020) * Math.PI * 2.0 + t * 5.0;
                double rad = 0.16 + ph * 0.38;
                Vec3d pp = fist.add(Math.cos(a) * rad, -0.2 + ph * 0.7, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.06 + ph * 0.07, a, ColorUtil.fade(i % 2 == 0 ? pri : sec, charge * alpha * Math.sin(Math.PI * ph) * 0.9));
            }
            for (int i = 0; i < scaled(18); i++) {
                double ph = (s.o(i + 3100) + t * 0.9) % 1.0;
                double a = s.o(i + 3120) * Math.PI * 2.0 + t * 3.0;
                double rad = (1.0 - ph) * 2.0;
                Vec3d pp = fist.add(Math.cos(a) * rad, (s.o(i + 3140) - 0.5) * 1.8 + (0.5 - ph) * 0.8, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.035, a, ColorUtil.fade(sec, charge * alpha * (0.3 + ph * 0.7)));
            }
            double fr = 0.13 + charge * 0.2;
            r.softRing(fist.x, fist.y, fist.z, fr, fr, ColorUtil.fade(pri, charge * alpha * 0.95), camN.x, camN.y, camN.z);
            r.softRing(fist.x, fist.y, fist.z, fr * 0.55, fr * 0.55, ColorUtil.fade(-1, charge * alpha), camN.x, camN.y, camN.z);
            wj.D(r, s.P.add(0, 0.04, 0), 0.5 + Math.sin(t * 6.0) * 0.04, 0.025, pri, charge * alpha * 0.6);
        }
        // Phase 2 (0.85-1.6s): the punch lands — a white dome shockwave tears outward.
        double boom = t - 0.85;
        if (boom > 0) {
            double f = window(t, 0.85, 4.27) * alpha;
            double flash = window(t, 0.85, 1.7) * alpha;
            double fr = 0.6 + Math.min(boom, 0.8) * 1.5;
            r.softRing(impact.x, impact.y, impact.z, fr * 0.66, fr * 0.66, ColorUtil.fade(sec, flash * 0.85), camN.x, camN.y, camN.z);
            r.softRing(impact.x, impact.y, impact.z, fr * 0.38, fr * 0.4, ColorUtil.fade(-1, flash), camN.x, camN.y, camN.z);
            r.softRing(impact.x, impact.y, impact.z, fr * 1.15, 0.07, ColorUtil.fade(pri, flash * 0.7), camN.x, camN.y, camN.z);
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5.0 + s.o(3200 + i) * 0.4;
                Vec3d tip = impact.add(Math.cos(a) * 1.6, (s.o(3210 + i) - 0.5) * 1.3, Math.sin(a) * 1.6);
                wj.F(r, impact, tip, 0.04, pri, sec, flash * 0.9);
            }
            for (int k = 0; k < 3; k++) {
                double bt = boom - k * 0.16;
                if (bt > 0) {
                    wj.D(r, s.P.add(0, 0.04, 0), 0.4 + bt * 3.4, 0.06 - k * 0.012, k == 0 ? pri : sec, f * (1.0 - k * 0.25));
                }
            }
            r.softRing(s.P.x, s.P.y + 0.25, s.P.z, 0.5 + Math.min(boom, 1.2) * 2.4, 0.16, ColorUtil.fade(pri, f * 0.65), 0, 1, 0);
            wj.D(r, s, Math.min(boom, 1.19), impact, pri, sec, scaled(44), 2.4, f);
            for (int i = 0; i < scaled(14); i++) {
                double ph = (boom * 0.5 + s.o(i + 3300)) % 1.0;
                double a = s.o(i + 3320) * Math.PI * 2.0;
                double rad = 0.5 + s.o(i + 3340) * 1.2;
                Vec3d pp = s.P.add(Math.cos(a) * rad, 2.6 - ph * 2.4, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.04, a, ColorUtil.fade(sec, f * (1.0 - ph) * 0.8));
            }
        }
        // Phase 3 (1.4-4.27s): dust smoke rises over the crater.
        double smoke = t - 1.4;
        if (smoke > 0) {
            double f = window(t, 1.4, 4.27) * alpha;
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            for (int i = 0; i < scaled(10); i++) {
                double a = s.o(3350 + i * 7) * Math.PI * 2.0 + t * 0.3;
                double rad = 0.3 + s.o(3360 + i * 7) * 0.8;
                Vec3d pp = s.P.add(Math.cos(a) * rad, 0.3 + smoke * 0.4 + s.o(3370 + i * 7) * 0.7, Math.sin(a) * rad);
                double rr = 0.3 + smoke * 0.16;
                r.softRing(pp.x, pp.y, pp.z, rr, rr, ColorUtil.fade(ColorUtil.mix(sec, 0xFF8A8578, 0.6), f * 0.34 * (1.0 - smoke * 0.2)), camN.x, camN.y, camN.z);
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        }
    }

    /** A seed of darkness gathers at the killer's hand, blooms into a violet singularity tearing debris in, then bursts white. */
    static void singularity(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d C = s.P.add(0, 1.25, 0);
        Vec3d A = s.soulDestination != null && s.soulDestination.distanceTo(C) > 1.2 ? s.soulDestination : C.add(-2.4, 0.05, 0);
        Vec3d fist = A.lerp(C, 0.35).add(0, 0.1, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        Vec3d tilt = camN.multiply(0.8).add(0, 0.45, 0).normalize();
        double vis = window(t, 0, 4.85) * alpha;
        // Phase 1 (0-0.7s): a tiny black orb with a glowing seed ring gathers at the killer's hand.
        if (t < 0.85) {
            double g = w3.N(t / 0.7);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            double cr = 0.05 + g * 0.13;
            r.softRing(fist.x, fist.y, fist.z, cr, cr, ColorUtil.fade(0xFF030308, vis * g), camN.x, camN.y, camN.z);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
            r.softRing(fist.x, fist.y, fist.z, 0.12 + g * 0.16, 0.03, ColorUtil.fade(sec, vis * g * 0.9), tilt.x, tilt.y, tilt.z);
            r.softRing(fist.x, fist.y, fist.z, 0.2 + g * 0.2, 0.025, ColorUtil.fade(pri, vis * g * 0.5), tilt.x, tilt.y, tilt.z);
        }
        // Phase 2 (0.7-2.8s): the singularity blooms over the victim — black core, violet accretion bands, debris spiralling in.
        double grow = w3.N((t - 0.7) / 0.6);
        double collapse = w3.N((t - 2.35) / 0.45);
        if (t > 0.6 && collapse < 1.0) {
            double f = vis * grow * (1.0 - collapse * 0.65);
            double discR = (1.0 + 0.12 * Math.sin(t * 2.2)) * grow * (1.0 - collapse * 0.3);
            r.softRing(C.x, C.y + 0.15, C.z, discR * 1.9, discR * 1.9, ColorUtil.fade(sec, f * 0.15), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, discR, 0.07, ColorUtil.fade(sec, f * 0.9), tilt.x, tilt.y, tilt.z);
            r.softRing(C.x, C.y, C.z, discR * 0.66, 0.05, ColorUtil.fade(-1, f * 0.95), tilt.x, tilt.y, tilt.z);
            r.softRing(C.x, C.y, C.z, discR * 1.28, 0.035, ColorUtil.fade(pri, f * 0.4), -tilt.x, tilt.y, -tilt.z);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            double coreR = discR * (0.4 + collapse * 0.18);
            r.softRing(C.x, C.y, C.z, coreR, coreR, ColorUtil.fade(0xFF020208, f), camN.x, camN.y, camN.z);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
            for (int i = 0; i < scaled(34); i++) {
                double cyc = (t * 0.5 + s.o(i + 700)) % 1.0;
                double a = s.o(i + 720) * Math.PI * 2.0 + t * 4.0 + cyc * 5.0;
                double rad = (1.0 - cyc) * 2.1 * grow + 0.3;
                Vec3d pp = C.add(Math.cos(a) * rad, (s.o(i + 740) - 0.5) * rad * 0.5, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.02 + 0.02 * cyc, a, ColorUtil.fade(ColorUtil.mix(pri, sec, cyc), f * (0.25 + cyc * 0.75)));
            }
            int bucket = (int) Math.floor(t * 6.0);
            for (int i = 0; i < 7; i++) {
                double a0 = s.o(6000 + bucket * 13 + i * 7) * Math.PI * 2.0;
                double y0 = (s.o(6010 + bucket * 13 + i * 7) - 0.5) * 1.2 + 0.15;
                Vec3d p1 = C.add(Math.cos(a0) * 1.15, y0, Math.sin(a0) * 1.15);
                Vec3d p2 = C.add(Math.cos(a0 + 0.9) * 0.55, y0 * 0.4, Math.sin(a0 + 0.9) * 0.55);
                wj.F(r, p1, p2, 0.025, pri, sec, f * 0.8);
            }
            wj.D(r, s.P.add(0, 0.04, 0), 0.85 * grow + 0.08 * Math.sin(t * 3.0), 0.04, sec, f * 0.75);
        }
        // Phase 3 (2.8-3.4s): the singularity detonates in a white flash.
        double boom = t - 2.8;
        if (boom > 0 && boom < 0.6) {
            double f = (1.0 - boom / 0.6) * alpha;
            double fr = 0.5 + boom * 1.9;
            r.softRing(C.x, C.y, C.z, fr * 0.66, fr * 0.66, ColorUtil.fade(sec, f * 0.85), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, fr * 0.36, fr * 0.38, ColorUtil.fade(-1, f), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, fr * 1.2, 0.06, ColorUtil.fade(pri, f * 0.7), camN.x, camN.y, camN.z);
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI / 5.0 + s.o(800 + i) * 0.4;
                Vec3d tip = C.add(Math.cos(a) * 1.6, (s.o(810 + i) - 0.5) * 1.3, Math.sin(a) * 1.6);
                wj.F(r, C, tip, 0.04, pri, sec, f * 0.9);
            }
            wj.D(r, s, Math.min(boom, 1.19), C, pri, sec, scaled(36), 2.0, f);
        }
        // Phase 4 (3.0-4.85s): violet sparks drift up from the scar in the ground.
        double scar = t - 3.0;
        if (scar > 0) {
            double f = window(t, 3.0, 4.85) * alpha;
            wj.D(r, s.P.add(0, 0.04, 0), 0.4 + scar * 0.8, 0.04, sec, f * 0.7);
            for (int i = 0; i < scaled(12); i++) {
                double ph = (scar * 0.45 + s.o(i + 900)) % 1.0;
                double a = s.o(i + 920) * Math.PI * 2.0;
                double rad = 0.2 + s.o(i + 940) * 0.7;
                Vec3d pp = s.P.add(Math.cos(a) * rad, 0.15 + ph * 1.6, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.035, a, ColorUtil.fade(i % 2 == 0 ? sec : pri, f * (1.0 - ph) * 0.8));
            }
        }
    }

    /** Golden summoning circles open around the victim, holy swords rain down, and a colossal blade of light slams home. */
    static void bladeRain(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d C = s.P.add(0, 1.1, 0);
        Vec3d A = s.soulDestination != null && s.soulDestination.distanceTo(C) > 1.2 ? s.soulDestination : C.add(-2.4, 0.05, 0);
        Vec3d toKiller = A.subtract(C);
        Vec3d nrm = toKiller.lengthSquared() > 0.01 ? toKiller.normalize() : new Vec3d(1, 0, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        double vis = window(t, 0, 4.76) * alpha;
        // Phase 1 (0-1.6s): golden summoning circles burn open in the air around the victim.
        double circles = w3.N(t / 0.5) * w3.N((1.7 - t) / 0.5);
        if (circles > 0.01) {
            for (int i = 0; i < 7; i++) {
                Vec3d pp = around(s, C, 3400 + i * 11, 1.3, 0.35, 1.3);
                double rad = 0.44 + 0.06 * Math.sin(t * 6.0 + i) + s.o(3450 + i) * 0.14;
                r.softRing(pp.x, pp.y, pp.z, rad * 1.35, rad * 1.35, ColorUtil.fade(sec, circles * alpha * 0.18), nrm.x, nrm.y, nrm.z);
                r.softRing(pp.x, pp.y, pp.z, rad, 0.035, ColorUtil.fade(pri, circles * alpha * 0.95), nrm.x, nrm.y, nrm.z);
                r.softRing(pp.x, pp.y, pp.z, rad * 0.62, 0.025, ColorUtil.fade(-1, circles * alpha * 0.8), nrm.x, nrm.y, nrm.z);
                r.softRing(pp.x, pp.y, pp.z, 0.09, 0.09, ColorUtil.fade(sec, circles * alpha * 0.8), nrm.x, nrm.y, nrm.z);
            }
        }
        wj.D(r, s.P.add(0, 0.04, 0), 0.85 + Math.sin(t * 2.0) * 0.05, 0.035, pri, vis * 0.55);
        // Phase 2 (0.4-2.8s): golden swords streak down out of the circles and skewer the ground around the victim.
        for (int i = 0; i < 18; i++) {
            double dropAt = 0.4 + i * 0.125;
            double fall = w3.N((t - dropAt) / 0.16);
            if (fall <= 0) continue;
            double a = s.o(3500 + i * 13) * Math.PI * 2.0;
            double rad = 0.35 + s.o(3510 + i * 13) * 1.5;
            Vec3d tip = s.P.add(Math.cos(a) * rad, 0.06, Math.sin(a) * rad);
            Vec3d top = tip.add(0, (1.0 - fall) * 5.0 + 0.85, 0);
            double tilt = (s.o(3520 + i * 13) - 0.5) * 0.35;
            Vec3d dir = new Vec3d(Math.cos(a) * tilt, 1, Math.sin(a) * tilt).normalize();
            Vec3d bot = top.add(dir.multiply(-0.8));
            double f = window(t, dropAt, dropAt + 1.05) * alpha * (fall < 1.0 ? 0.8 : 1.0);
            wj.F(r, bot, top, 0.055, pri, sec, f);
            wj.F(r, top, top.add(dir.multiply(0.5)).add(0, 0.4, 0), 0.016, sec, pri, f * 0.6);
            if (fall >= 1.0) {
                Vec3d guardC = bot;
                Vec3d side = new Vec3d(-Math.sin(a), 0, Math.cos(a));
                wj.F(r, guardC.add(side.multiply(-0.13)), guardC.add(side.multiply(0.13)), 0.024, sec, pri, f);
                wj.F(r, guardC, guardC.add(dir.multiply(-0.2)), 0.03, pri, sec, f * 0.9);
                r.softRing(tip.x, tip.y + 0.08, tip.z, 0.08, 0.08, ColorUtil.fade(sec, f * 0.65), camN.x, camN.y, camN.z);
            }
        }
        // Phase 3 (2.55-3.1s): the colossal blade of light slams down through the victim.
        double slam = w3.N((t - 2.55) / 0.3);
        if (slam > 0.01 && t < 3.4) {
            Vec3d tip = s.P.add(0, 0.05, 0);
            Vec3d top = tip.add(0, (1.0 - slam) * 6.0 + 3.4, 0);
            double f = window(t, 2.55, 3.5) * alpha;
            wj.F(r, tip, top, 0.17, pri, sec, f * 0.95);
            wj.F(r, tip, top, 0.055, -1, -1, f * 0.9);
            Vec3d guardC = top.add(0, -0.4, 0);
            Vec3d side = new Vec3d(Math.cos(s.u + Math.PI / 2), 0, Math.sin(s.u + Math.PI / 2));
            if (slam >= 1.0) {
                wj.F(r, guardC.add(side.multiply(-0.55)), guardC.add(side.multiply(0.55)), 0.085, sec, pri, f);
                wj.F(r, guardC, guardC.add(0, 0.6, 0), 0.075, pri, sec, f * 0.9);
                wj.F(r, tip, tip.add(0, 6.5, 0), 0.34, pri, sec, f * 0.3);
            }
        }
        // Phase 4 (2.9-4.76s): the light pillar dies into a burning rune ring on the ground.
        double end = t - 2.9;
        if (end > 0) {
            double f = window(t, 2.9, 4.76) * alpha;
            double flash = window(t, 2.9, 3.5) * alpha;
            r.softRing(C.x, C.y, C.z, 0.55, 0.55, ColorUtil.fade(sec, flash * 0.9), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, 0.28, 0.28, ColorUtil.fade(-1, flash), camN.x, camN.y, camN.z);
            wj.D(r, s, Math.min(end, 1.19), C, pri, sec, scaled(40), 2.2, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.35 + end * 1.6, 0.055, pri, f * 0.9);
            wj.D(r, s.P.add(0, 0.04, 0), 0.95, 0.035, sec, f * 0.65);
            for (int i = 0; i < scaled(10); i++) {
                double ph = (end * 0.5 + s.o(i + 3550)) % 1.0;
                double a = s.o(i + 3560) * Math.PI * 2.0;
                Vec3d pp = s.P.add(Math.cos(a) * 0.6, 0.1 + ph * 2.0, Math.sin(a) * 0.6);
                r.sprite(pp.x, pp.y, pp.z, 0.04, a, ColorUtil.fade(sec, f * (1.0 - ph) * 0.75));
            }
        }
    }

    /** Frost creeps over the body, a cathedral of ice crystals erupts around it, then the whole cage shatters. */
    static void absoluteZero(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d C = s.P.add(0, 1.1, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        double vis = window(t, 0, 4.85) * alpha;
        // Phase 1 (0-0.5s): frost races over the body.
        double frost0 = w3.N(t / 0.5);
        if (t < 0.7) {
            for (int i = 0; i < scaled(30); i++) {
                if (s.o(i + 4100) > frost0) continue;
                double a = s.o(i + 4120) * Math.PI * 2.0;
                double hgt = 0.2 + s.o(i + 4140) * 1.7;
                double rad = 0.3 + s.o(i + 4160) * 0.25;
                Vec3d pp = s.P.add(Math.cos(a) * rad, hgt, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.05, a * 3.0, ColorUtil.fade(sec, alpha * 0.9));
            }
        }
        // Phase 2 (0.4-2.3s): a cluster of crystal spikes erupts from the ground, tallest behind the victim.
        double shatterK = 1.0 - w3.N((t - 2.35) / 0.7);
        if (t > 0.35 && shatterK > 0.01) {
            // Tapered faceted spikes lean outward as they grow, in translucent glacial blue.
            int iceDeep = ColorUtil.mix(sec, 0xFF2E7FD8, 0.75);
            int ice = ColorUtil.mix(sec, 0xFF5FB8F0, 0.7);
            r.softRing(C.x, C.y - 0.2, C.z, 0.55, 0.55, ColorUtil.fade(ice, alpha * w3.N((t - 0.4) / 0.8) * shatterK * 0.12), camN.x, camN.y, camN.z);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            for (int i = 0; i < 10; i++) {
                double a = i * Math.PI * 2.0 / 10.0 + s.o(4180 + i) * 0.45 + s.u;
                double dist = i == 0 ? 0.4 : 0.5 + s.o(4185 + i) * 0.5;
                double grow = w3.N((t - 0.4 - i * 0.07) / 0.55) * shatterK;
                if (grow <= 0.01) continue;
                double hgt = (i == 0 ? 3.2 : 0.9 + s.o(4190 + i) * 1.9) * grow;
                Vec3d base = s.P.add(Math.cos(a) * dist, 0.03, Math.sin(a) * dist);
                Vec3d tip = base.add(Math.cos(a) * 0.38 * grow, hgt, Math.sin(a) * 0.38 * grow);
                double wdt = i == 0 ? 0.34 : 0.2 + s.o(4195 + i) * 0.12;
                Vec3d m1 = base.lerp(tip, 0.45);
                Vec3d m2 = base.lerp(tip, 0.78);
                r.ribbon(base, m1, wdt, ColorUtil.fade(iceDeep, alpha * grow * 0.85), ColorUtil.fade(ice, alpha * grow * 0.85));
                r.ribbon(m1, m2, wdt * 0.62, ColorUtil.fade(iceDeep, alpha * grow * 0.8), ColorUtil.fade(ice, alpha * grow * 0.8));
                r.ribbon(m2, tip, wdt * 0.3, ColorUtil.fade(ice, alpha * grow * 0.75), ColorUtil.fade(iceDeep, alpha * grow * 0.75));
                Vec3d f1 = base.add(Math.cos(a + 0.8) * 0.12, 0.02, Math.sin(a + 0.8) * 0.12);
                Vec3d ft1 = f1.add(Math.cos(a + 0.8) * 0.3 * grow, hgt * 0.82, Math.sin(a + 0.8) * 0.3 * grow);
                r.ribbon(f1, ft1, wdt * 0.4, ColorUtil.fade(ice, alpha * grow * 0.55), ColorUtil.fade(iceDeep, alpha * grow * 0.55));
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
            wj.D(r, s.P.add(0, 0.04, 0), 0.9, 0.05, sec, alpha * w3.N((t - 0.4) / 0.6) * shatterK * 0.6);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            for (int i = 0; i < scaled(10); i++) {
                double a = s.o(4240 + i * 7) * Math.PI * 2.0;
                double rad = 0.4 + s.o(4250 + i * 7) * 0.9;
                Vec3d pp = s.P.add(Math.cos(a) * rad, 0.15 + s.o(4260 + i * 7) * 0.5, Math.sin(a) * rad);
                double mr = 0.3 + s.o(4270 + i * 7) * 0.25;
                r.softRing(pp.x, pp.y, pp.z, mr, mr, ColorUtil.fade(ColorUtil.mix(sec, 0xFF9AA8B5, 0.4), alpha * shatterK * 0.28), camN.x, camN.y, camN.z);
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        }
        // Phase 3 (2.3-2.8s): white shatter flash as the cage breaks.
        double boom = t - 2.3;
        if (boom > 0 && boom < 0.55) {
            double f = (1.0 - boom / 0.55) * alpha;
            double fr = 0.6 + boom * 1.3;
            r.softRing(C.x, C.y, C.z, fr * 0.62, fr * 0.62, ColorUtil.fade(sec, f * 0.85), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, fr * 0.32, fr * 0.34, ColorUtil.fade(-1, f), camN.x, camN.y, camN.z);
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6.0 + s.o(4200 + i) * 0.4;
                Vec3d tip = C.add(Math.cos(a) * 1.5, (s.o(4210 + i) - 0.5) * 1.4, Math.sin(a) * 1.5);
                wj.F(r, C, tip, 0.045, pri, sec, f * 0.9);
            }
        }
        // Phase 4 (2.35-4.85s): shards rain out, frost mist settles over the scar.
        double shatter = t - 2.35;
        if (shatter > 0) {
            double f = window(t, 2.35, 4.85) * alpha;
            wj.D(r, s, Math.min(shatter, 1.19), C, pri, sec, scaled(42), 2.1, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + shatter * 1.6, 0.04, pri, f * 0.75);
            for (int i = 0; i < scaled(16); i++) {
                double ph = (shatter * 0.55 + s.o(i + 4280)) % 1.0;
                double a = s.o(i + 4290) * Math.PI * 2.0;
                double rad = 0.3 + ph * 1.1;
                Vec3d pp = C.add(Math.cos(a) * rad, 1.2 - ph * 1.1, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.04, a, ColorUtil.fade(sec, f * (1.0 - ph) * 0.85));
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            for (int i = 0; i < scaled(8); i++) {
                double a = s.o(4220 + i * 7) * Math.PI * 2.0 + t * 0.3;
                double rad = 0.4 + s.o(4230 + i * 7) * 0.7;
                Vec3d pp = s.P.add(Math.cos(a) * rad, 0.12 + shatter * 0.18, Math.sin(a) * rad);
                double mr = 0.3 + shatter * 0.12;
                r.softRing(pp.x, pp.y, pp.z, mr, mr, ColorUtil.fade(ColorUtil.mix(sec, 0xFF9AA8B5, 0.4), f * 0.3 * (1.0 - shatter * 0.22)), camN.x, camN.y, camN.z);
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        }
    }

    /** Time freezes: a giant clockwork dial hangs in front of the victim with dust frozen mid-air — then reality snaps back. */
    static void timeStop(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d C = s.P.add(0, 1.2, 0);
        Vec3d A = s.soulDestination != null && s.soulDestination.distanceTo(C) > 1.2 ? s.soulDestination : C.add(-2.4, 0.05, 0);
        Vec3d toA = A.subtract(C);
        Vec3d fwd = Math.hypot(toA.x, toA.z) > 0.01 ? new Vec3d(toA.x, 0, toA.z).normalize() : new Vec3d(1, 0, 0);
        Vec3d side = new Vec3d(-fwd.z, 0, fwd.x);
        Vec3d DC = C.add(fwd.multiply(1.5));
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        double dialIn = w3.N(t / 0.5);
        double release = t - 2.6;
        double dialFade = dialIn * alpha * (release > 0 ? Math.max(0.0, 1.0 - release * 1.1) : 1.0);
        // The giant clock dial hanging in front of the frozen victim.
        if (dialFade > 0.01) {
            r.softRing(DC.x, DC.y, DC.z, 1.55, 0.06, ColorUtil.fade(sec, dialFade * 0.9), fwd.x, 0, fwd.z);
            r.softRing(DC.x, DC.y, DC.z, 1.12, 0.035, ColorUtil.fade(pri, dialFade * 0.65), fwd.x, 0, fwd.z);
            r.softRing(DC.x, DC.y, DC.z, 0.09, 0.09, ColorUtil.fade(-1, dialFade * 0.95), fwd.x, 0, fwd.z);
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6.0;
                Vec3d tick = DC.add(side.multiply(Math.cos(a) * 1.55)).add(0, Math.sin(a) * 1.55, 0);
                double tr = i % 3 == 0 ? 0.075 : 0.05;
                r.softRing(tick.x, tick.y, tick.z, tr, tr, ColorUtil.fade(sec, dialFade * 0.9), fwd.x, 0, fwd.z);
            }
            double handA = Math.min(t, 0.45) * 5.0 - 0.6;
            Vec3d handTip = DC.add(side.multiply(Math.cos(handA) * 1.32)).add(0, Math.sin(handA) * 1.32, 0);
            wj.F(r, DC, handTip, 0.045, sec, pri, dialFade);
            Vec3d hand2 = DC.add(side.multiply(Math.cos(handA + 2.4) * 0.88)).add(0, Math.sin(handA + 2.4) * 0.88, 0);
            wj.F(r, DC, hand2, 0.033, pri, sec, dialFade * 0.85);
        }
        // Frozen ghost afterimages of the victim trailing toward the killer.
        if (release <= 0) {
            for (int k = 1; k <= 3; k++) {
                Vec3d gp = C.add(fwd.multiply(-0.16 * k)).add(0, (k % 2) * 0.05, 0);
                double gr = 0.58 - k * 0.06;
                r.softRing(gp.x, gp.y, gp.z, gr, gr, ColorUtil.fade(sec, dialFade * 0.2), camN.x, camN.y, camN.z);
            }
        }
        // Dust motes frozen mid-air; on release they burst outward.
        for (int i = 0; i < scaled(30); i++) {
            Vec3d base = around(s, C, 4300 + i * 19, 1.8, 0, 2.4);
            Vec3d pp = base;
            double fa = dialIn * alpha * 0.75;
            if (release > 0) {
                Vec3d dir = base.subtract(C);
                if (dir.lengthSquared() > 0.01) pp = base.add(dir.multiply(release * 0.9));
                fa = window(t, 2.6, 3.6) * alpha * 0.85;
            }
            r.sprite(pp.x, pp.y, pp.z, 0.04, i * 1.3, ColorUtil.fade(i % 5 == 0 ? sec : pri, fa));
        }
        // Clock circle etched on the ground with hour ticks.
        wj.D(r, s.P.add(0, 0.04, 0), 1.7, 0.04, pri, dialFade * 0.8);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            Vec3d tick = s.P.add(Math.cos(a) * 1.7, 0.07, Math.sin(a) * 1.7);
            r.sprite(tick.x, tick.y, tick.z, 0.055, a, ColorUtil.fade(sec, dialFade * 0.9));
        }
        // Release (2.6-5.15s): time snaps back — white burst, crack spokes, smoke at the victim.
        if (release > 0) {
            double f = window(t, 2.6, 5.15) * alpha;
            double flash = window(t, 2.6, 3.3) * alpha;
            r.softRing(C.x, C.y, C.z, 0.55, 0.55, ColorUtil.fade(sec, flash * 0.85), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, 0.28, 0.28, ColorUtil.fade(-1, flash), camN.x, camN.y, camN.z);
            for (int i = 0; i < 7; i++) {
                double a = i * Math.PI * 2.0 / 7.0 + s.o(4400 + i) * 0.6;
                Vec3d mid = C.add(Math.cos(a) * 0.5, (s.o(4410 + i) - 0.5) * 0.8, Math.sin(a) * 0.5);
                Vec3d tip = mid.add(Math.cos(a + 0.5) * 0.8, (s.o(4420 + i) - 0.5) * 0.9, Math.sin(a + 0.5) * 0.8);
                wj.F(r, C, mid, 0.03, pri, sec, flash);
                wj.F(r, mid, tip, 0.022, pri, sec, flash * 0.8);
            }
            wj.D(r, s, Math.min(release, 1.19), C, pri, sec, scaled(36), 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + release * 1.8, 0.045, sec, f * 0.8);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            for (int i = 0; i < scaled(8); i++) {
                double a = s.o(4450 + i * 7) * Math.PI * 2.0 + t * 0.3;
                double rad = 0.3 + s.o(4460 + i * 7) * 0.6;
                Vec3d pp = C.add(Math.cos(a) * rad, -0.4 + release * 0.35, Math.sin(a) * rad);
                double rr = 0.26 + release * 0.12;
                r.softRing(pp.x, pp.y, pp.z, rr, rr, ColorUtil.fade(ColorUtil.mix(sec, 0xFF8A8578, 0.5), f * 0.38 * (1.0 - release * 0.25)), camN.x, camN.y, camN.z);
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        }
    }

    /** Storm-light gathers over the victim, three branching bolts hammer down, and the sky splits in a final pillar. */
    static void thunder(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d C = s.P.add(0, 1.3, 0);
        Vec3d A = s.soulDestination != null && s.soulDestination.distanceTo(C) > 1.2 ? s.soulDestination : C.add(-2.4, 0.05, 0);
        Vec3d sword = A.lerp(C, 0.3).add(0, 0.3, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        // Phase 1 (0-0.9s): arcs crawl over the victim while storm-light swells overhead and the sword tip flares.
        double charge = w3.N(t / 0.9);
        if (t < 1.05) {
            int bucket = (int) Math.floor(t * 8.0);
            double f = window(t, 0, 1.15) * alpha * 0.9;
            for (int i = 0; i < 6; i++) {
                Vec3d a = around(s, C, 4500 + bucket * 97 + i * 13, 0.5, 0, 1.1);
                Vec3d b = around(s, C, 4600 + bucket * 97 + i * 13, 0.45, 0, 1.0);
                wj.F(r, a, bucket % 2 == 0 ? b : a.lerp(b, 0.5), 0.024, pri, sec, f);
            }
            Vec3d gp = C.add(0, 2.4 + charge * 1.6, 0);
            double gr = 0.25 + charge * 0.55;
            r.softRing(gp.x, gp.y, gp.z, gr, gr, ColorUtil.fade(sec, f * (0.4 + charge * 0.6)), camN.x, camN.y, camN.z);
            r.softRing(gp.x, gp.y, gp.z, gr * 0.5, gr * 0.5, ColorUtil.fade(-1, f * charge), camN.x, camN.y, camN.z);
            double sr = 0.1 + charge * 0.16;
            r.softRing(sword.x, sword.y, sword.z, sr, sr, ColorUtil.fade(-1, f * charge), camN.x, camN.y, camN.z);
        }
        // Phase 2 (0.95-2.6s): three branching bolts hammer down.
        for (int i = 0; i < 3; i++) {
            double at = 0.95 + i * 0.55;
            double age = t - at;
            if (age < 0 || age > 0.55) continue;
            double f = (1.0 - age / 0.55) * alpha;
            double thick = 1.0 + i * 0.5;
            Vec3d top = C.add((s.o(4700 + i * 7) - 0.5) * 1.8, 6.2, (s.o(4710 + i * 7) - 0.5) * 1.8);
            Vec3d prev = top;
            for (int k = 1; k <= 7; k++) {
                double tt = k / 7.0;
                Vec3d pp = top.lerp(C, tt);
                if (k < 7) {
                    pp = pp.add((s.o(4720 + i * 31 + k) - 0.5) * 0.8 * (1.0 - tt), (s.o(4730 + i * 31 + k) - 0.5) * 0.3, (s.o(4740 + i * 31 + k) - 0.5) * 0.8 * (1.0 - tt));
                }
                wj.F(r, prev, pp, 0.22 * thick * (1.0 - tt * 0.3), pri, sec, f);
                wj.F(r, prev, pp, 0.09 * thick, -1, -1, f);
                if (k == 3 || k == 5) {
                    Vec3d bp = pp.add((s.o(4900 + i * 41 + k) - 0.5) * 1.9, -0.9, (s.o(4910 + i * 41 + k) - 0.5) * 1.9);
                    wj.F(r, pp, pp.lerp(bp, 0.55), 0.04 * thick, pri, sec, f * 0.8);
                    wj.F(r, pp.lerp(bp, 0.55), bp, 0.024 * thick, sec, -1, f * 0.6);
                }
                prev = pp;
            }
            double ir = 0.3 + i * 0.08 + age * 0.5;
            r.softRing(C.x, C.y, C.z, ir, ir, ColorUtil.fade(sec, f * 0.8), camN.x, camN.y, camN.z);
            r.softRing(s.P.x, s.P.y + 0.06, s.P.z, 0.4 + age * 1.8, 0.13, ColorUtil.fade(pri, f * 0.75), 0, 1, 0);
            wj.D(r, s, Math.min(age, 1.19), C, pri, sec, scaled(18), 1.8, f);
        }
        // Phase 3 (2.55-3.35s): the sky splits — a blinding pillar flash.
        double mega = t - 2.55;
        if (mega > 0 && mega < 0.8) {
            double f = (1.0 - mega / 0.8) * alpha;
            double fr = 0.8 + mega * 1.1;
            r.softRing(C.x, C.y, C.z, fr * 0.66, fr * 0.66, ColorUtil.fade(sec, f * 0.9), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, fr * 0.36, fr * 0.38, ColorUtil.fade(-1, f), camN.x, camN.y, camN.z);
            wj.F(r, C.add(0, -1.2, 0), C.add(0, 5.2, 0), 0.5, pri, sec, f * 0.45);
            wj.F(r, C.add(0, -1.2, 0), C.add(0, 5.2, 0), 0.2, sec, -1, f * 0.8);
            wj.D(r, s.P.add(0, 0.04, 0), 0.4 + mega * 2.4, 0.065, pri, f * 0.9);
        }
        // Phase 4 (2.6-4.55s): residual arcs, smoke and rising sparks over the scarred ground.
        double end = t - 2.6;
        if (end > 0) {
            double f = window(t, 2.6, 4.55) * alpha;
            wj.D(r, s, Math.min(end, 1.19), C, pri, sec, scaled(34), 2.1, f);
            if (t < 3.6) {
                int bucket = (int) Math.floor(t * 7.0);
                for (int i = 0; i < 4; i++) {
                    Vec3d a = around(s, C, 4950 + bucket * 89 + i * 17, 0.55, -0.3, 1.2);
                    Vec3d b = around(s, C, 4960 + bucket * 89 + i * 17, 0.5, -0.3, 1.1);
                    wj.F(r, a, b, 0.02, pri, sec, f * 0.8);
                }
            }
            for (int i = 0; i < scaled(14); i++) {
                double ph = (end * 0.4 + s.o(4750 + i)) % 1.0;
                double a = s.o(4760 + i) * Math.PI * 2.0;
                Vec3d pp = s.P.add(Math.cos(a) * 0.5, 0.1 + ph * 2.2, Math.sin(a) * 0.5);
                r.sprite(pp.x, pp.y, pp.z, 0.04, a, ColorUtil.fade(sec, f * (1.0 - ph) * 0.75));
            }
        }
    }

    /** A blood moon swells over the kill; crimson petals fall, diagonal slashes cut through, then a red pulse finishes it. */
    static void bloodMoon(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d moon = s.P.add(0, 3.25, 0);
        Vec3d C = s.P.add(0, 1.15, 0);
        double rise = w3.N(t / 0.9);
        double vis = window(t, 0, 4.85) * alpha;
        double moonFade = vis * (1.0 - w3.N((t - 4.0) / 0.7));
        // The moon is a SOLID camera-facing disc (alpha-blended stacked rings) so it occludes
        // the sky and stays deep blood-red; additive rings alone blow out to pink over daylight.
        // The sprite texture is a star and must never be used for the moon.
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d moonNv = camPos.subtract(moon);
        Vec3d moonN = moonNv.lengthSquared() > 0.01 ? moonNv.normalize() : new Vec3d(0, 0, 1);
        Vec3d disc = moon.add(moonN.multiply(-0.07));
        r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
        for (int i = 0; i < 22; i++) {
            double rr = (0.07 + i * 0.066) * rise;
            int col = ColorUtil.mix(0xFF560A16, 0xFF8F1226, i / 21.0);
            r.softRing(disc.x, disc.y, disc.z, rr, 0.15, ColorUtil.fade(col, moonFade * 0.97), moonN.x, moonN.y, moonN.z);
        }
        // Dark cloud blotches drifting across the moon face.
        for (int i = 0; i < 3; i++) {
            double ba = t * 0.12 + i * 2.1;
            double br = (0.35 + i * 0.22) * rise;
            Vec3d bp = disc.add(new Vec3d(-moonN.z, 0, moonN.x).multiply(Math.cos(ba) * br)).add(0, Math.sin(ba) * br * 0.7, 0);
            double brr = (0.3 + i * 0.13) * rise;
            r.softRing(bp.x, bp.y, bp.z, brr, brr, ColorUtil.fade(0xFF3D0714, moonFade * 0.4), moonN.x, moonN.y, moonN.z);
        }
        r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        r.softRing(moon.x, moon.y, moon.z, 1.5 * rise, 0.08, ColorUtil.fade(ColorUtil.mix(sec, 0xFF50060F, 0.35), moonFade * 0.35), moonN.x, moonN.y, moonN.z);
        r.softRing(moon.x, moon.y, moon.z, 1.8 * rise, 0.18, ColorUtil.fade(ColorUtil.mix(pri, 0xFF20040A, 0.6), moonFade * 0.12), moonN.x, moonN.y, moonN.z);
        // Low red mist pooling over the ground.
        r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
        for (int i = 0; i < scaled(8); i++) {
            double a = s.o(4770 + i * 7) * Math.PI * 2.0 + t * 0.25;
            double rad = 0.6 + s.o(4780 + i * 7) * 1.3;
            Vec3d pp = s.P.add(Math.cos(a) * rad, 0.18 + s.o(4790 + i * 7) * 0.3, Math.sin(a) * rad);
            double mr = 0.5 + s.o(4795 + i * 7) * 0.5;
            r.softRing(pp.x, pp.y, pp.z, mr, mr, ColorUtil.fade(0xFF6E0E1E, moonFade * 0.3), moonN.x, moonN.y, moonN.z);
        }
        r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        // Falling crimson petals.
        for (int i = 0; i < scaled(34); i++) {
            double ph = (t * 0.85 + s.o(4800 + i)) % 1.0;
            double a = s.o(4810 + i) * Math.PI * 2.0;
            double rad = 0.4 + s.o(4820 + i) * 1.4;
            double sway = Math.sin(t * 3.0 + i * 1.7) * 0.18;
            Vec3d pp = s.P.add(Math.cos(a) * rad + sway, 3.6 - ph * 3.4, Math.sin(a) * rad);
            r.sprite(pp.x, pp.y, pp.z, 0.032, a + t * 2.0, ColorUtil.fade(i % 3 == 0 ? sec : pri, vis * Math.sin(Math.PI * ph) * 0.8));
        }
        // Three diagonal slashes tear through the victim under the moon, each bursting red petals.
        for (int i = 0; i < 3; i++) {
            double at = 1.2 + i * 0.65;
            double f = window(t, at, at + 0.45) * alpha;
            if (f <= 0) continue;
            Vec3d d = new Vec3d(Math.cos(s.u + 0.7 + i * 0.5), -0.75, Math.sin(s.u + 0.7 + i * 0.5)).normalize();
            wj.F(r, C.add(d.multiply(-2.0)), C.add(d.multiply(2.0)), 0.075, pri, sec, f);
            wj.F(r, C.add(d.multiply(-2.0)), C.add(d.multiply(2.0)), 0.032, -1, -1, f * 0.95);
            double age = t - at;
            for (int k = 0; k < scaled(9); k++) {
                double a = s.o(4830 + i * 97 + k * 7) * Math.PI * 2.0;
                double dist = 0.15 + age * 1.8;
                Vec3d pp = C.add(Math.cos(a) * dist, age * 0.7 - age * age * 0.6, Math.sin(a) * dist);
                r.sprite(pp.x, pp.y, pp.z, 0.04, a + age * 3.0, ColorUtil.fade(pri, f * (1.0 - age)));
            }
        }
        // Finishing pulse (2.7-4.4s).
        double pulse = t - 2.7;
        if (pulse > 0) {
            double f = window(t, 2.7, 4.4) * alpha;
            wj.D(r, s.P.add(0, 0.05, 0), 0.3 + pulse * 2.2, 0.055, pri, f);
            wj.D(r, s, Math.min(pulse, 1.19), C, pri, sec, scaled(36), 1.9, f);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            r.softRing(moon.x, moon.y, moon.z, 1.5 + pulse * 0.7, 0.09, ColorUtil.fade(0xFF8F1226, f * 0.85), moonN.x, moonN.y, moonN.z);
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
        }
    }

    /** An ethereal green dragon coils out of a ground seal, winds around the victim, constricts — then dissolves into light. */
    static void spiritDragon(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d C = s.P.add(0, 1.2, 0);
        Vec3d start = s.P.add(0, 0.25, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        double vis = window(t, 0, 5.15) * alpha;
        // The summoning seal etched on the ground.
        wj.D(r, s.P.add(0, 0.04, 0), 0.98, 0.04, pri, vis * 0.75);
        wj.D(r, s.P.add(0, 0.04, 0), 0.62, 0.025, sec, vis * 0.55);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0 + t * 0.4;
            Vec3d tick = s.P.add(Math.cos(a) * 0.98, 0.07, Math.sin(a) * 0.98);
            r.sprite(tick.x, tick.y, tick.z, 0.05, a, ColorUtil.fade(sec, vis * 0.85));
        }
        // Phase 1 (0.2-2.6s): the spirit dragon materialises and coils up around the victim.
        double prog = w3.N((t - 0.2) / 2.4);
        double constrict = w3.N((t - 2.6) / 0.5);
        double dissolve = w3.N((t - 3.1) / 1.3);
        double bodyFade = vis * (1.0 - dissolve);
        int drag = ColorUtil.mix(pri, 0xFF1ED98A, 0.45);
        int drag2 = ColorUtil.mix(sec, 0xFF1ED98A, 0.5);
        if (prog > 0.01 && bodyFade > 0.01) {
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            Vec3d prev = null;
            for (int i = 0; i <= 26; i++) {
                double seg = prog * i / 26.0;
                Vec3d pp = dragonPath(s, start, seg, t);
                Vec3d axis = new Vec3d(s.P.x, pp.y, s.P.z);
                pp = pp.lerp(axis, constrict * 0.45);
                if (prev != null) {
                    double segFade = bodyFade * (0.35 + 0.45 * (i / 26.0));
                    double wdt = 0.08 + 0.24 * (i / 26.0);
                    wj.F(r, prev, pp, wdt, drag, drag2, segFade);
                    wj.F(r, prev, pp, wdt * 0.35, sec, -1, segFade * 0.12);
                }
                if (i % 4 == 0) {
                    double gr2 = 0.14 + 0.1 * (i / 26.0);
                    r.softRing(pp.x, pp.y, pp.z, gr2, gr2, ColorUtil.fade(sec, bodyFade * 0.18), camN.x, camN.y, camN.z);
                }
                prev = pp;
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
            Vec3d head = dragonPath(s, start, prog, t);
            Vec3d haxis = new Vec3d(s.P.x, head.y, s.P.z);
            head = head.lerp(haxis, constrict * 0.45);
            r.softRing(head.x, head.y, head.z, 0.3, 0.3, ColorUtil.fade(sec, bodyFade * 0.7), camN.x, camN.y, camN.z);
            r.softRing(head.x, head.y, head.z, 0.15, 0.15, ColorUtil.fade(-1, bodyFade * 0.75), camN.x, camN.y, camN.z);
            Vec3d fwdH = dragonPath(s, start, Math.min(1.0, prog + 0.04), t).subtract(dragonPath(s, start, prog, t));
            if (fwdH.lengthSquared() > 1e-6) {
                Vec3d d = fwdH.normalize();
                Vec3d side = new Vec3d(-d.z, 0.3, d.x).normalize();
                wj.F(r, head, head.add(side.multiply(0.26)).add(0, 0.2, 0), 0.032, sec, pri, bodyFade);
                wj.F(r, head, head.add(side.multiply(-0.26)).add(0, 0.2, 0), 0.032, sec, pri, bodyFade);
                wj.F(r, head, head.add(d.multiply(0.3)).add(side.multiply(0.16)).add(0, -0.06, 0), 0.02, pri, sec, bodyFade * 0.8);
                wj.F(r, head, head.add(d.multiply(0.3)).add(side.multiply(-0.16)).add(0, -0.06, 0), 0.02, pri, sec, bodyFade * 0.8);
            }
        }
        // Phase 2 (2.85-3.55s): the constriction detonates in a green-white pillar of light.
        double boom = t - 2.85;
        if (boom > 0 && boom < 0.7) {
            double f = (1.0 - boom / 0.7) * alpha;
            Vec3d bc = C.add(0, 0.3, 0);
            double fr = 0.6 + boom * 1.3;
            r.softRing(bc.x, bc.y, bc.z, fr * 0.62, fr * 0.62, ColorUtil.fade(sec, f * 0.85), camN.x, camN.y, camN.z);
            r.softRing(bc.x, bc.y, bc.z, fr * 0.32, fr * 0.34, ColorUtil.fade(-1, f), camN.x, camN.y, camN.z);
            wj.F(r, bc.add(0, -1.4, 0), bc.add(0, 3.4, 0), 0.42, pri, sec, f * 0.5);
            wj.F(r, bc.add(0, -1.4, 0), bc.add(0, 3.4, 0), 0.17, sec, -1, f * 0.85);
            wj.D(r, s, Math.min(boom, 1.19), bc, pri, sec, scaled(36), 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + boom * 2.4, 0.05, pri, f * 0.85);
        }
        // Phase 3 (3.1-5.15s): spirit sparkles drift up as the seal dies.
        double calm = t - 3.1;
        if (calm > 0) {
            double f = window(t, 3.1, 5.15) * alpha;
            for (int i = 0; i < scaled(18); i++) {
                double ph = (calm * 0.4 + s.o(i + 4900)) % 1.0;
                double a = s.o(i + 4910) * Math.PI * 2.0;
                double rad = 0.3 + s.o(i + 4920) * 0.8;
                Vec3d pp = s.P.add(Math.cos(a) * rad, ph * 2.4, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.04, a, ColorUtil.fade(i % 3 == 0 ? -1 : sec, f * (1.0 - ph) * 0.85));
            }
        }
    }


    private static Vec3d dragonPath(w3 s, Vec3d start, double seg, double t) {
        double a = seg * Math.PI * 5.0 - t * 1.6 + s.u;
        double rad = 0.25 + seg * 1.15;
        return start.add(Math.cos(a) * rad, 0.5 + seg * 2.6, Math.sin(a) * rad);
    }

    /** A phantom dash streaks past, a thousand cuts shred the body in a white-cyan blizzard, and it bursts apart. */
    static void thousandCuts(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d C = s.P.add(0, 1.15, 0);
        Vec3d A = s.soulDestination != null && s.soulDestination.distanceTo(C) > 1.2 ? s.soulDestination : C.add(-2.4, 0.05, 0);
        Vec3d toC = C.subtract(A);
        Vec3d dir = Math.hypot(toC.x, toC.z) > 0.01 ? new Vec3d(toC.x, 0, toC.z).normalize() : new Vec3d(1, 0, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(C);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        double vis = window(t, 0, 4.16) * alpha;
        int cut = ColorUtil.mix(sec, 0xFF4FD8FF, 0.65);
        // Phase 1 (0.1-1.3s): phantom dash streaks blur horizontally through the victim.
        for (int i = 0; i < 5; i++) {
            double at = 0.12 + i * 0.22;
            double age = t - at;
            if (age < 0 || age > 0.35) continue;
            double f = (1.0 - age / 0.35) * vis;
            double yy = 0.55 + s.o(5050 + i * 13) * 1.1;
            Vec3d base = s.P.add(0, yy, 0);
            Vec3d p1 = base.add(dir.multiply(-2.3));
            Vec3d p2 = base.add(dir.multiply(2.3));
            wj.F(r, p1, p2, 0.055, cut, -1, f);
            wj.F(r, p1.add(0, 0.16, 0), p2.add(0, 0.16, 0), 0.022, pri, sec, f * 0.8);
        }
        // Phase 2 (0.15-2.3s): a blizzard of slash lines shreds the body, cut sparks flashing where they land.
        for (int i = 0; i < 46; i++) {
            double at = 0.15 + i * 0.047;
            double age = t - at;
            if (age < 0) break;
            if (age > 0.38) continue;
            double f = (1.0 - age / 0.38) * vis;
            Vec3d pp = around(s, C, 5000 + i * 23, 0.5, 0, 1.1);
            double a = s.o(5100 + i * 23) * Math.PI * 2.0;
            double tilt = (s.o(5110 + i * 23) - 0.5) * 1.4;
            Vec3d d = new Vec3d(Math.cos(a), tilt, Math.sin(a)).normalize();
            double len = 0.55 + s.o(5120 + i * 23) * 0.75;
            wj.F(r, pp.add(d.multiply(-len)), pp.add(d.multiply(len)), 0.07, cut, -1, f);
            wj.F(r, pp.add(d.multiply(-len * 0.7)), pp.add(d.multiply(len * 0.7)), 0.02, -1, -1, f);
            if (i % 2 == 0) {
                r.softRing(pp.x, pp.y, pp.z, 0.1, 0.1, ColorUtil.fade(cut, f * 0.85), camN.x, camN.y, camN.z);
            }
        }
        // Phase 3 (2.35-2.9s): the cross-cut lands and the body bursts into shards.
        double end = t - 2.35;
        if (end > 0 && end < 0.6) {
            double f = (1.0 - end / 0.6) * alpha;
            Vec3d d1 = new Vec3d(0.8, 0.55, 0.2).normalize();
            Vec3d d2 = new Vec3d(-0.8, 0.55, 0.2).normalize();
            wj.F(r, C.add(d1.multiply(-1.5)), C.add(d1.multiply(1.5)), 0.09, cut, -1, f);
            wj.F(r, C.add(d2.multiply(-1.5)), C.add(d2.multiply(1.5)), 0.09, cut, -1, f);
            r.softRing(C.x, C.y, C.z, 0.5, 0.5, ColorUtil.fade(cut, f * 0.85), camN.x, camN.y, camN.z);
            r.softRing(C.x, C.y, C.z, 0.24, 0.24, ColorUtil.fade(-1, f), camN.x, camN.y, camN.z);
            wj.D(r, s, Math.min(end, 1.19), C, pri, sec, scaled(40), 2.0, f);
            wj.D(r, s.P.add(0, 0.04, 0), 0.3 + end * 2.4, 0.045, pri, f * 0.8);
        }
        // Phase 4 (2.5-4.16s): white fragments drift down over the quiet field.
        double calm = t - 2.5;
        if (calm > 0) {
            double f = window(t, 2.5, 4.16) * alpha;
            for (int i = 0; i < scaled(14); i++) {
                double ph = (calm * 0.35 + s.o(i + 5150)) % 1.0;
                double a = s.o(i + 5160) * Math.PI * 2.0;
                Vec3d pp = C.add(Math.cos(a) * (0.5 + s.o(i + 5170) * 1.2), 1.2 - ph * 1.8, Math.sin(a) * (0.5 + s.o(i + 5170) * 1.2));
                r.sprite(pp.x, pp.y, pp.z, 0.04, a, ColorUtil.fade(i % 2 == 0 ? sec : -1, f * (1.0 - ph) * 0.8));
            }
        }
    }

    /** The victim is hurled skyward inside spiralling rings, crashes back down as a meteor, and the ground erupts. */
    static void skyfall(Render3D r, w3 s, double t, int pri, int sec, double alpha) {
        Vec3d ground = s.P.add(0, 0.1, 0);
        Vec3d camPos = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d tv = camPos.subtract(ground);
        Vec3d camN = tv.lengthSquared() > 0.01 ? tv.normalize() : new Vec3d(0, 0, 1);
        // Phase 1 (0-1.15s): the launch — energy rings spiral up around the rising victim wrapped in flame.
        double launch = w3.N(t / 1.1);
        if (t < 1.5) {
            double f = window(t, 0, 1.6) * alpha;
            for (int i = 0; i < 4; i++) {
                double ht = launch * 4.4 - i * 0.55;
                if (ht <= 0) continue;
                double rad = 0.55 + 0.08 * Math.sin(t * 7.0 + i * 1.9);
                r.softRing(ground.x, ground.y + ht, ground.z, rad, 0.045, ColorUtil.fade(i == 0 ? pri : sec, f * (0.55 + launch * 0.45)), 0, 1, 0);
            }
            for (int i = 0; i < 3; i++) {
                double a = i * Math.PI * 2.0 / 3.0 + t * 2.5;
                Vec3d b = ground.add(Math.cos(a) * 0.5, 0.05, Math.sin(a) * 0.5);
                Vec3d tp = b.add(Math.cos(a + 1.2) * 0.5, launch * 4.4, Math.sin(a + 1.2) * 0.5);
                wj.F(r, b, tp, 0.03, pri, sec, f * 0.65);
            }
            Vec3d orb = ground.add(0, launch * 4.4, 0);
            double or2 = 0.26 + launch * 0.22;
            r.softRing(orb.x, orb.y, orb.z, or2, or2, ColorUtil.fade(sec, f * launch), camN.x, camN.y, camN.z);
            r.softRing(orb.x, orb.y, orb.z, or2 * 0.55, or2 * 0.55, ColorUtil.fade(-1, f * launch), camN.x, camN.y, camN.z);
            for (int i = 0; i < 3; i++) {
                double a = i * Math.PI * 2.0 / 3.0 + t * 6.0;
                Vec3d tip = orb.add(Math.cos(a) * 0.22, -0.85 - 0.15 * Math.sin(t * 9.0 + i * 2.0), Math.sin(a) * 0.22);
                wj.F(r, orb, tip, 0.06, pri, sec, f * launch * 0.85);
            }
            wj.D(r, ground, 0.6 + Math.sin(t * 5.0) * 0.05, 0.03, pri, f * 0.7);
        }
        Vec3d peak = ground.add(0, 4.4, 0);
        // Phase 2 (1.15-1.55s): the meteor streak back down.
        double fall = w3.N((t - 1.15) / 0.4);
        if (t > 1.15 && fall < 1.0) {
            Vec3d prev = null;
            for (int i = 0; i <= 10; i++) {
                double tt = Math.max(0.0, fall - i * 0.035);
                Vec3d pp = peak.lerp(ground, tt);
                if (prev != null) {
                    wj.F(r, prev, pp, 0.06 * (1.0 - i * 0.06), pri, sec, alpha * 0.95);
                }
                prev = pp;
            }
            Vec3d head = peak.lerp(ground, fall);
            r.softRing(head.x, head.y, head.z, 0.4, 0.4, ColorUtil.fade(sec, alpha * 0.95), camN.x, camN.y, camN.z);
            r.softRing(head.x, head.y, head.z, 0.19, 0.19, ColorUtil.fade(-1, alpha), camN.x, camN.y, camN.z);
        }
        // Phase 3 (1.55-2.6s): impact eruption — flash, dust clouds and ground shockwaves.
        double boom = t - 1.55;
        if (boom > 0) {
            double f = window(t, 1.55, 4.55) * alpha;
            double flash = window(t, 1.55, 2.3) * alpha;
            Vec3d ip = ground.add(0, 0.4, 0);
            r.softRing(ip.x, ip.y, ip.z, 0.66, 0.66, ColorUtil.fade(sec, flash * 0.9), camN.x, camN.y, camN.z);
            r.softRing(ip.x, ip.y, ip.z, 0.32, 0.32, ColorUtil.fade(-1, flash), camN.x, camN.y, camN.z);
            wj.D(r, s, Math.min(boom, 1.19), ip, pri, sec, scaled(48), 2.6, f);
            for (int k = 0; k < 3; k++) {
                double bt = boom - k * 0.18;
                if (bt > 0) {
                    wj.D(r, ground, 0.35 + bt * 3.2, 0.06 - k * 0.014, k == 0 ? pri : sec, f * (1.0 - k * 0.22));
                }
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ALPHA);
            for (int i = 0; i < scaled(10); i++) {
                double a = s.o(5260 + i * 7) * Math.PI * 2.0 + t * 0.35;
                double rad = 0.5 + s.o(5270 + i * 7) * 1.1;
                Vec3d pp = ground.add(Math.cos(a) * rad, 0.25 + Math.min(boom, 1.2) * 0.5 + s.o(5280 + i * 7) * 0.5, Math.sin(a) * rad);
                double mr = 0.45 + Math.min(boom, 1.2) * 0.3;
                r.softRing(pp.x, pp.y, pp.z, mr, mr, ColorUtil.fade(ColorUtil.mix(sec, 0xFF8A8474, 0.65), f * 0.38 * (1.0 - boom * 0.3)), camN.x, camN.y, camN.z);
            }
            r.blend(com.blacklist.render.ParticleEmitter.Blend.ADDITIVE);
            for (int i = 0; i < 10; i++) {
                double a = s.o(5230 + i) * Math.PI * 2.0;
                Vec3d from = ground.add(0, 0.15, 0);
                Vec3d tip = from.add(Math.cos(a) * (0.8 + boom * 1.7), 0.03, Math.sin(a) * (0.8 + boom * 1.7));
                wj.F(r, from, tip, 0.03, pri, sec, f * 0.7);
            }
        }
        // Phase 4 (2.2-4.55s): pale spirit sparks drift up from the crater.
        double calm = t - 2.2;
        if (calm > 0) {
            double f = window(t, 2.2, 4.55) * alpha;
            for (int i = 0; i < scaled(16); i++) {
                double ph = (calm * 0.45 + s.o(i + 5200)) % 1.0;
                double a = s.o(i + 5210) * Math.PI * 2.0;
                double rad = 0.3 + s.o(i + 5220) * 1.1;
                Vec3d pp = ground.add(Math.cos(a) * rad, 0.15 + ph * 2.0, Math.sin(a) * rad);
                r.sprite(pp.x, pp.y, pp.z, 0.04, a, ColorUtil.fade(i % 2 == 0 ? sec : 0xFF9FFFC8, f * (1.0 - ph) * 0.8));
            }
        }
    }
}
