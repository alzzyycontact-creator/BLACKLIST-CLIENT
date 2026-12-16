package com.blacklist.render.vamp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;


/**
 * Kill Effects: when something you killed dies (or anything, if "Only My Kills" is off), a finisher plays where it fell.
 *  Cards        - the deck explodes into a whirling ring of playing cards; a giant ace rises, spins, swallows them
 *                 and bursts into fluttering pieces
 *  Frost        - frost cracks race over the ground, faceted ice crystals erupt and freeze the spot, then shatter
 *                 into bouncing chunks with mist and snowflakes
 *  Soul         - a little ghost with a wispy tail rises out of the body, trailed by spiralling wisps
 *  Lightning    - three branching strikes with flashes, electric arcs crawling over the ground, a scorched crater
 *  Shatter      - the body turns to glass that cracks and explodes into glinting, tumbling shards
 *  Firework     - a rocket launches from the body and bursts into a drooping, crackling shell and a ring
 *  Black Hole   - a dark core with a glowing accretion disk swallows streaks of light, then collapses in a flash
 *  Tornado      - a twister of spiralling wind ribbons with dust and flying debris
 *  Inferno      - a column of fire with erupting flames, embers and smoke
 *  Magic Circle - a rotating rune circle draws itself on the ground, runes rise to a second circle, then a pulse
 *  Hearts       - a beating heart bursts into a shower of floating hearts
 *  Gravestone   - a gravestone with "RIP" bursts out of the ground between two candles, then sinks again
 * Natural Colors gives every effect its own palette; turn it off to tint everything with the chosen colour.
 * The art (cards, sprites, runes, the circle, the stone) is painted once into KillTex's texture.
 */
final class KillEffectsModule extends VisualModule {
    private static final String[] EFFECTS = {"Cards", "Frost", "Soul", "Lightning", "Shatter", "Firework", "Black Hole",
        "Tornado", "Inferno", "Magic Circle", "Hearts", "Gravestone"};
    /** Length of each effect in seconds. */
    private static final double[] LENGTH = {3.9, 3.0, 2.9, 2.0, 2.5, 3.0, 2.9, 2.9, 2.8, 3.0, 2.7, 3.8};
    private static final double TAU = Math.PI * 2;
    private static final double[] LIGHT = norm(new double[]{0.35, 1.0, 0.25});

    private record Kill(double x, double y, double z, double h, double w, double start, int type, long seed) {
    }

    private final List<Kill> kills = new ArrayList<>();
    private final Map<Integer, Boolean> dead = new HashMap<>();
    private Map<Integer, double[]> last = new HashMap<>();
    private boolean tex;

    KillEffectsModule() {
        super("Kill Effects", "Finishers where the things you kill die.");
        String[] modes = new String[EFFECTS.length + 1];
        System.arraycopy(EFFECTS, 0, modes, 0, EFFECTS.length);
        modes[EFFECTS.length] = "Random";
        mode("Effect", 0, modes);
        bool("Natural Colors", true);
        color(150, 200, 255);
        bool("Only My Kills", true);
        bool("Players Only", false);
        num("Size", 1.0, 0.5, 2.0, 0.05);
        num("Opacity", 1.0, 0.2, 1.0, 0.05);
    }

    @Override
    public void tick(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me) {
        double now = System.nanoTime() / 1e9;
        // fallback hit tracking (the attack hook records hits too): attack key held while aiming at an entity
        if (mc.options.attackKey.isPressed() && mc.crosshairTarget instanceof EntityHitResult hit) {
            AttackTracker.attacked(hit.getEntity());
        }
        Map<Integer, double[]> seen = new HashMap<>();
        for (Entity e : level.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == me) continue;
            if (b("Players Only") && !(e instanceof PlayerEntity)) continue;
            int id = e.getId();
            boolean isDead = le.isDead() || le.getHealth() <= 0 || le.deathTime > 0;
            seen.put(id, new double[]{e.getX(), e.getY(), e.getZ(), e.getHeight(), e.getWidth()});
            Boolean was = dead.put(id, isDead);
            if (isDead && (was == null || !was)) {
                if (was == null && le.deathTime > 2) continue; // already dying when we first saw it
                if (b("Only My Kills") && !AttackTracker.hitWithin(id, 7000)) continue;
                if (e.squaredDistanceTo(me) > 64 * 64) continue;
                spawn(id, e.getX(), e.getY(), e.getZ(), e.getHeight(), e.getWidth(), now);
            }
        }
        // many servers remove a killed player at once (no death animation): something you hit a moment ago that
        // vanishes right next to you counts as a kill too
        for (Map.Entry<Integer, double[]> en : last.entrySet()) {
            int id = en.getKey();
            if (seen.containsKey(id) || Boolean.TRUE.equals(dead.get(id))) continue;
            double[] p = en.getValue();
            double dx = p[0] - me.getX(), dy = p[1] - me.getY(), dz = p[2] - me.getZ();
            if (AttackTracker.hitWithin(id, 1500) && dx * dx + dy * dy + dz * dz < 10 * 10) {
                spawn(id, p[0], p[1], p[2], p[3], p[4], now);
            }
        }
        for (Integer id : last.keySet()) {
            if (!seen.containsKey(id)) dead.remove(id);
        }
        last = seen;
        kills.removeIf(k -> now - k.start() > LENGTH[k.type()]);
    }

    private void spawn(int id, double x, double y, double z, double h, double w, double now) {
        int type = m("Effect");
        long seed = id * 31L + (long) (now * 10);
        if (type >= EFFECTS.length) type = (int) Math.floorMod(seed, EFFECTS.length);
        kills.add(new Kill(x, y, z, h, w, now, type, seed));
    }

    @Override
    public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
        if (kills.isEmpty()) return;
        double now = System.nanoTime() / 1e9;
        tex = KillTex.ready() && Gfx.texOk();
        double size = v("Size"), op = v("Opacity");
        for (Kill k : kills) {
            double age = now - k.start();
            if (age < 0 || age > LENGTH[k.type()]) continue;
            switch (k.type()) {
                case 0 -> cards(k, age, size, op);
                case 1 -> frost(k, age, size, op);
                case 2 -> soul(k, age, size, op);
                case 3 -> lightning(k, age, size, op);
                case 4 -> shatter(k, age, size, op);
                case 5 -> firework(k, age, size, op);
                case 6 -> blackHole(k, age, size, op);
                case 7 -> tornado(k, age, size, op);
                case 8 -> inferno(k, age, size, op);
                case 9 -> magicCircle(k, age, size, op);
                case 10 -> hearts(k, age, size, op);
                default -> gravestone(k, age, size, op);
            }
        }
    }

    /** The effect's own colour, or the chosen colour when Natural Colors is off. */
    private int col(int natural) {
        return b("Natural Colors") ? natural : Gfx.mix(rgb(0), natural, 0.12);
    }

    // =================================================================== CARDS

    private void cards(Kill k, double t, double S, double a) {
        double cx = k.x(), cz = k.z(), cy = k.y() + k.h() * 0.55;
        int back = col(0xB0222F), gold = col(0xFFD37A);
        double finY = cy + 2.7 * S;
        long sd = k.seed();
        // opening flash and a golden ring on the ground
        if (t < 0.7) {
            flat(KillTex.sprite(KillTex.RING), cx, k.y() + 0.03, cz, (0.5 + t * 3.2) * S, 0, gold, a * (1 - t / 0.7));
            sprite(KillTex.sprite(KillTex.DOT), cx, cy, cz, 1.8 * S, 0, gold, a * 0.6 * (1 - smooth(0, 0.35, t)));
        }
        final int n = 26;
        for (int i = 0; i < n; i++) {
            double r1 = Fx.rand(sd, i), r2 = Fx.rand(sd, i + 100), r3 = Fx.rand(sd, i + 200);
            double a0 = i * 2.399963;
            double tb = 0.42, tc = 2.1 + r1 * 0.3, tcEnd = tc + 0.32;
            if (t > tcEnd) continue;
            double ang, rad, yy, roll, pitch;
            if (t < tb) {
                double e = easeOutCubic(t / tb);
                ang = a0 + e * 1.2;
                rad = e * 1.75 * S;
                yy = cy + (r2 - 0.5) * 1.1 * S * e;
                roll = (1 - e) * (r3 - 0.5) * 14;
                pitch = (1 - e) * (r1 - 0.5) * 6;
            } else {
                double s = t - tb, u = smooth(tb, 2.1, t);
                ang = a0 + 1.2 + s * (2.4 + r3 * 1.3);
                rad = (1.75 - 0.6 * u) * S;
                yy = cy + (r2 - 0.5) * 1.1 * S + u * (0.4 + r2 * 1.1) * S + Math.sin(t * 3 + i) * 0.08 * S;
                roll = Math.sin(t * 2.2 + i) * 0.35;
                pitch = Math.sin(t * 3.1 + i * 1.7) * 0.5;
            }
            double px = cx + Math.cos(ang) * rad, py = yy, pz = cz + Math.sin(ang) * rad;
            double yaw = Math.PI / 2 - ang; // face outward
            double sc = S * (0.9 + 0.25 * r1), al = a;
            if (t > tc) { // fly into the giant card
                double u = Math.pow((t - tc) / (tcEnd - tc), 3);
                px = lerp(px, cx, u);
                py = lerp(py, finY, u);
                pz = lerp(pz, cz, u);
                sc *= 1 - u * 0.8;
            }
            card(i % 6, px, py, pz, yaw, pitch, roll, sc, al, back);
            if (r1 > 0.6 && t > tb) { // a few sparkles trailing the cards
                sprite(KillTex.sprite(KillTex.SPARK), px, py - 0.2 * S, pz, 0.12 * S, t * 3, gold, a * 0.6 * (0.5 + 0.5 * Math.sin(t * 13 + i)));
            }
        }
        // the giant ace
        double camYaw = Math.atan2(Gfx.cx - cx, Gfx.cz - cz);
        if (t > 1.45 && t < 2.78) {
            double u = clamp01((t - 1.45) / 0.7);
            double by = lerp(cy, finY, easeOutCubic(u));
            double spin = Math.pow(1 - clamp01((t - 1.45) / 1.0), 2) * 4 * Math.PI;
            double sc = 3.1 * S * Math.max(0.01, easeOutBack(u)) * (1 + 0.16 * bump(t, 2.48, 0.1));
            sprite(KillTex.sprite(KillTex.DOT), cx, by, cz, 3.0 * S, 0, gold, a * 0.45 * u);
            sprite(KillTex.sprite(KillTex.SPARK), cx, by, cz, 3.4 * S, t * 0.8, gold, a * 0.5 * u);
            sprite(KillTex.sprite(KillTex.SPARK), cx, by, cz, 1.8 * S, -t * 1.1 + 0.6, 0xFFFFFF, a * 0.35 * u);
            card(0, cx, by, cz, camYaw + spin, 0, Math.sin(t * 2) * 0.05, sc, a, back);
            if (t > 2.35) sprite(KillTex.sprite(KillTex.DOT), cx, by, cz, 3.0 * S, 0, 0xFFFFFF, a * 0.6 * bump(t, 2.5, 0.1));
        }
        // finisher: the ace bursts into pieces, cards flutter down, sparkles
        if (t >= 2.78) {
            double s = t - 2.78;
            double fade = 1 - smooth(0.45, 1.1, s);
            double sc = 3.1 * S;
            double hw = 0.21 * sc, hh = 0.294 * sc;
            double[][] bb = basis(camYaw, 0, 0);
            float[] uvF = KillTex.uv(KillTex.card(0)), uvB = KillTex.uv(KillTex.card(6));
            int gx = 4, gy = 5;
            for (int ix = 0; ix < gx; ix++) {
                for (int iy = 0; iy < gy; iy++) {
                    int id = ix * gy + iy;
                    double lx = -hw + hw * 2 * (ix + 0.5) / gx, ly = hh - hh * 2 * (iy + 0.5) / gy;
                    double r1 = Fx.rand(sd, 500 + id), r2 = Fx.rand(sd, 600 + id), r3 = Fx.rand(sd, 700 + id);
                    double ox = cx + bb[0][0] * lx + bb[1][0] * ly, oy = finY + ly, oz = cz + bb[0][2] * lx + bb[1][2] * ly;
                    double dir = Math.atan2(ly, lx);
                    double sp = (2.6 + r1 * 2.8) * S;
                    double vx = (bb[0][0] * Math.cos(dir) + bb[2][0] * (r2 - 0.3)) * sp, vz = (bb[0][2] * Math.cos(dir) + bb[2][2] * (r2 - 0.3)) * sp;
                    double vy = Math.sin(dir) * sp + 1.2 * S;
                    double drag = 1 - Math.exp(-2.2 * s);
                    double px = ox + vx / 2.2 * drag, pz = oz + vz / 2.2 * drag;
                    double py = oy + vy / 2.2 * drag - 1.6 * s * s;
                    double[][] pb = basis(camYaw + s * (r3 - 0.5) * 8, s * (r1 - 0.5) * 9, s * (r2 - 0.5) * 10);
                    double pw = hw / gx * 0.98, ph = hh / gy * 0.98;
                    float u0 = lerpF(uvF[0], uvF[2], ix / (float) gx), u1 = lerpF(uvF[0], uvF[2], (ix + 1) / (float) gx);
                    float v0 = lerpF(uvF[1], uvF[3], iy / (float) gy), v1 = lerpF(uvF[1], uvF[3], (iy + 1) / (float) gy);
                    boolean front = dot(pb[2], Gfx.cx - px, Gfx.cy - py, Gfx.cz - pz) > 0;
                    if (!front) {
                        u0 = lerpF(uvB[0], uvB[2], 1 - ix / (float) gx);
                        u1 = lerpF(uvB[0], uvB[2], 1 - (ix + 1) / (float) gx);
                        v0 = lerpF(uvB[1], uvB[3], iy / (float) gy);
                        v1 = lerpF(uvB[1], uvB[3], (iy + 1) / (float) gy);
                    }
                    int c = front ? 0xFFFFFF : back;
                    c = Gfx.mix(0, c, 0.75 + 0.25 * Math.abs(dot(pb[2], LIGHT[0], LIGHT[1], LIGHT[2])));
                    plane(px, py, pz, pb[0], pb[1], pw, ph, u0, v0, u1, v1, c, a * fade);
                }
            }
            for (int i = 0; i < 12; i++) { // little cards fluttering down like leaves
                double r1 = Fx.rand(sd, 800 + i), r2 = Fx.rand(sd, 820 + i);
                double ang = i * TAU / 12 + r1;
                double out = (1 - Math.exp(-3 * s)) * (1.2 + r2 * 1.4) * S;
                double px = cx + Math.cos(ang) * out + Math.sin(s * 5 + i) * 0.25 * S;
                double pz = cz + Math.sin(ang) * out + Math.cos(s * 4 + i) * 0.2 * S;
                double py = finY + 1.0 * S * (1 - Math.exp(-4 * s)) - 1.3 * s * s * S;
                card((i + 2) % 6, px, py, pz, ang + s * 2, Math.sin(s * 6 + i) * 0.9, Math.cos(s * 5 + i) * 0.6, S * 0.8, a * (1 - smooth(0.6, 1.1, s)), back);
            }
            for (int i = 0; i < 40; i++) {
                double r1 = Fx.rand(sd, 900 + i), r2 = Fx.rand(sd, 950 + i), r3 = Fx.rand(sd, 990 + i);
                double th = r1 * TAU, ph = (r2 - 0.5) * Math.PI;
                double d = (1 - Math.exp(-3.5 * s)) * (1.2 + r3 * 1.8) * S;
                double px = cx + Math.cos(th) * Math.cos(ph) * d, py = finY + Math.sin(ph) * d - 0.4 * s * s, pz = cz + Math.sin(th) * Math.cos(ph) * d;
                double tw = 0.6 + 0.4 * Math.sin(s * 18 + i * 3);
                sprite(KillTex.sprite(KillTex.SPARK), px, py, pz, (0.1 + 0.1 * r3) * S, s * 4, gold, a * tw * (1 - smooth(0.4, 1.0, s)));
            }
            sprite(KillTex.sprite(KillTex.DOT), cx, finY, cz, (2 + s * 4) * S, 0, gold, a * 0.6 * (1 - smooth(0, 0.35, s)));
            sprite(KillTex.sprite(KillTex.RING), cx, finY, cz, (0.6 + s * 5) * S, 0, gold, a * (1 - smooth(0, 0.5, s)));
        }
    }

    // =================================================================== FROST

    private void frost(Kill k, double t, double S, double a) {
        int ice = col(0xC4ECFF), deep = col(0x3F8FD6), white = 0xFFFFFF;
        double gx = k.x(), gy = k.y(), gz = k.z();
        long sd = k.seed();
        double grow = smooth(0, 0.3, t);
        double decal = a * grow * (1 - smooth(2.3, 3.0, t));
        double rot = Fx.rand(sd, 1) * TAU;
        flat(KillTex.sprite(KillTex.DOT), gx, gy + 0.02, gz, 2.6 * S * grow, 0, ice, decal * 0.45);
        flat(KillTex.sprite(KillTex.CRACK), gx, gy + 0.025, gz, 2.4 * S * easeOutCubic(grow), rot, 0xE8F8FF, decal * 0.85);
        flat(KillTex.sprite(KillTex.SNOW), gx, gy + 0.03, gz, 1.1 * S * grow, rot + 0.4, white, decal * 0.55);
        if (t < 0.35) sprite(KillTex.sprite(KillTex.DOT), gx, gy + 0.8, gz, 3.2 * S, 0, ice, a * 0.7 * (1 - t / 0.35));
        double breakT = 1.4;
        final int n = 11;
        for (int i = 0; i < n; i++) {
            double r1 = Fx.rand(sd, i), r2 = Fx.rand(sd, i + 20), r3 = Fx.rand(sd, i + 40);
            double ang = i * TAU / (n - 1) + r1 * 0.5;
            boolean center = i == n - 1;
            double dist = center ? 0 : (0.35 + 0.55 * r2) * Math.max(0.6, k.w() * 1.3) * S;
            double len = center ? Math.max(1.2, k.h() * 1.05) * S : (0.6 + 0.8 * r3) * S;
            double rad = center ? 0.32 * S : (0.1 + 0.08 * r1) * S;
            double tilt = center ? 0.05 : 0.3 + 0.45 * r2;
            double bx = gx + Math.cos(ang) * dist, bz = gz + Math.sin(ang) * dist;
            double[] axis = norm(new double[]{Math.cos(ang) * Math.sin(tilt), Math.cos(tilt), Math.sin(ang) * Math.sin(tilt)});
            double delay = center ? 0.0 : 0.03 + 0.025 * i;
            double g = easeOutBack(clamp01((t - delay) / 0.3));
            if (t < breakT) {
                if (g <= 0) continue;
                crystal(bx, gy - 0.05, bz, axis, len * g, rad * Math.min(1, g * 1.3), ang * 2 + r3, ice, deep, a);
                double ph = (t * 0.9 + r1) % 1.0; // a glint running up the crystal
                sprite(KillTex.sprite(KillTex.SPARK), bx + axis[0] * len * g * ph, gy + axis[1] * len * g * ph, bz + axis[2] * len * g * ph,
                    rad * 1.6, t, white, a * 0.8 * Math.sin(ph * Math.PI));
            } else {
                double s = t - breakT;
                for (int c = 0; c < 5; c++) {
                    double u = (c + 0.5) / 5;
                    double px = bx + axis[0] * len * u, py = gy + axis[1] * len * u, pz = bz + axis[2] * len * u;
                    double q1 = Fx.rand(sd, 100 + i * 7 + c), q2 = Fx.rand(sd, 200 + i * 7 + c), q3 = Fx.rand(sd, 300 + i * 7 + c);
                    double out = ang + (q1 - 0.5) * 1.6;
                    double sp = (1.4 + 2.2 * q2) * S;
                    double[] p = fall(px, py, pz, Math.cos(out) * sp, (2.0 + 3.0 * q3) * S, Math.sin(out) * sp, s, gy + 0.04, 16);
                    double cs = rad * (1.1 - u * 0.5) * (1 - smooth(0.9, 1.55, s) * 0.6);
                    gem(p[0], p[1], p[2], cs, s * (4 + q1 * 6), s * (3 + q2 * 5), q3 * 6, ice, deep, a * (1 - smooth(1.0, 1.6, s)));
                }
            }
        }
        if (t >= breakT && t < breakT + 0.35) {
            double s = t - breakT;
            sprite(KillTex.sprite(KillTex.DOT), gx, gy + 0.7 * S, gz, 3.6 * S, 0, ice, a * 0.8 * (1 - s / 0.35));
            sprite(KillTex.sprite(KillTex.RING), gx, gy + 0.6 * S, gz, (0.6 + s * 8) * S, 0, white, a * (1 - s / 0.35));
        }
        for (int i = 0; i < 9; i++) { // low frost mist
            double r1 = Fx.rand(sd, 400 + i), r2 = Fx.rand(sd, 420 + i);
            double ang = i * TAU / 9 + t * 0.25 * (r1 - 0.5);
            double d = (0.5 + 0.9 * r2 + t * 0.25) * S;
            double fade = smooth(0.1, 0.6, t) * (1 - smooth(2.0, 3.0, t));
            sprite(KillTex.sprite(KillTex.SMOKE), gx + Math.cos(ang) * d, gy + 0.25 * S + t * 0.08, gz + Math.sin(ang) * d,
                (0.8 + 0.4 * r1 + t * 0.2) * S, r2 * 6 + t * 0.3, ice, a * 0.3 * fade);
        }
        for (int i = 0; i < 18; i++) { // falling snowflakes
            double r1 = Fx.rand(sd, 500 + i), r2 = Fx.rand(sd, 520 + i), r3 = Fx.rand(sd, 540 + i);
            double ph = (t * 0.35 + r1) % 1.0;
            double x = gx + (r2 - 0.5) * 3 * S + Math.sin(t * 2 + i) * 0.15, z = gz + (r3 - 0.5) * 3 * S + Math.cos(t * 1.7 + i) * 0.15;
            sprite(KillTex.sprite(KillTex.SNOW), x, gy + (1 - ph) * 2.6 * S, z, (0.07 + 0.06 * r3) * S, t * (r1 - 0.5) * 3, white,
                a * 0.9 * Math.sin(ph * Math.PI) * (1 - smooth(2.3, 3.0, t)));
        }
    }

    /** Hexagonal ice crystal from a base point along axis: shaded translucent sides, a pointed tip, bright edges. */
    private void crystal(double bx, double by, double bz, double[] axis, double len, double rad, double spin, int ice, int deep, double a) {
        if (len < 0.01 || rad < 0.005) return;
        double[] e1 = norm(cross(axis, Math.abs(axis[1]) > 0.9 ? new double[]{1, 0, 0} : new double[]{0, 1, 0}));
        double[] e2 = cross(axis, e1);
        double[][] base = new double[6][], top = new double[6][];
        double prism = len * 0.72;
        for (int j = 0; j < 6; j++) {
            double an = spin + j * Math.PI / 3, c = Math.cos(an), s = Math.sin(an);
            base[j] = new double[]{bx + (e1[0] * c + e2[0] * s) * rad, by + (e1[1] * c + e2[1] * s) * rad, bz + (e1[2] * c + e2[2] * s) * rad};
            top[j] = new double[]{base[j][0] + axis[0] * prism, base[j][1] + axis[1] * prism, base[j][2] + axis[2] * prism};
            // the top ring is a touch narrower
            top[j][0] += (bx + axis[0] * prism - top[j][0]) * 0.08;
            top[j][1] += (by + axis[1] * prism - top[j][1]) * 0.08;
            top[j][2] += (bz + axis[2] * prism - top[j][2]) * 0.08;
        }
        double[] apex = {bx + axis[0] * len, by + axis[1] * len, bz + axis[2] * len};
        for (int j = 0; j < 6; j++) {
            int q = (j + 1) % 6;
            double an = spin + (j + 0.5) * Math.PI / 3;
            double[] nrm = {e1[0] * Math.cos(an) + e2[0] * Math.sin(an), e1[1] * Math.cos(an) + e2[1] * Math.sin(an), e1[2] * Math.cos(an) + e2[2] * Math.sin(an)};
            double l = shade(nrm);
            int cb = Gfx.argb(Gfx.mix(deep, ice, 0.2 + 0.5 * l), a * 0.62), ct = Gfx.argb(Gfx.mix(ice, 0xFFFFFF, 0.3 * l), a * 0.72);
            Gfx.quad(base[j][0], base[j][1], base[j][2], cb, base[q][0], base[q][1], base[q][2], cb, top[q][0], top[q][1], top[q][2], ct, top[j][0], top[j][1], top[j][2], ct);
            double[] tn = norm(new double[]{nrm[0] + axis[0] * 0.8, nrm[1] + axis[1] * 0.8, nrm[2] + axis[2] * 0.8});
            int cp = Gfx.argb(Gfx.mix(ice, 0xFFFFFF, 0.25 + 0.55 * shade(tn)), a * 0.85);
            Gfx.quad(top[j][0], top[j][1], top[j][2], cp, top[q][0], top[q][1], top[q][2], cp, apex[0], apex[1], apex[2], Gfx.argb(0xFFFFFF, a * 0.95), apex[0], apex[1], apex[2], Gfx.argb(0xFFFFFF, a * 0.95));
        }
        double w = Math.max(0.006, rad * 0.06);
        for (int j = 0; j < 6; j += 2) {
            Gfx.line(base[j][0], base[j][1], base[j][2], top[j][0], top[j][1], top[j][2], w, 0xFFFFFF, a * 0.25, a * 0.7);
            Gfx.line(top[j][0], top[j][1], top[j][2], apex[0], apex[1], apex[2], w, 0xFFFFFF, a * 0.7, a * 0.9);
        }
        Gfx.line(bx, by, bz, apex[0], apex[1], apex[2], rad * 0.45, ice, a * 0.25, a * 0.35); // inner glow
    }

    /** A tumbling octahedral chunk of ice/glass. */
    private void gem(double x, double y, double z, double s, double yaw, double pitch, double roll, int light, int dark, double a) {
        if (a < 0.01 || s <= 0) return;
        double[][] b = basis(yaw, pitch, roll);
        double[][] v = new double[6][];
        double[] sc = {s, s * 1.3, s * 0.7};
        for (int i = 0; i < 3; i++) {
            v[i * 2] = new double[]{x + b[i][0] * sc[i], y + b[i][1] * sc[i], z + b[i][2] * sc[i]};
            v[i * 2 + 1] = new double[]{x - b[i][0] * sc[i], y - b[i][1] * sc[i], z - b[i][2] * sc[i]};
        }
        int[][] faces = {{0, 2, 4}, {2, 1, 4}, {1, 3, 4}, {3, 0, 4}, {2, 0, 5}, {1, 2, 5}, {3, 1, 5}, {0, 3, 5}};
        for (int[] f : faces) {
            double[] p = v[f[0]], q = v[f[1]], r = v[f[2]];
            double[] nrm = norm(cross(sub(q, p), sub(r, p)));
            int c = Gfx.argb(Gfx.mix(dark, Gfx.mix(light, 0xFFFFFF, 0.4), shade(nrm)), a * 0.78);
            Gfx.quad(p[0], p[1], p[2], c, q[0], q[1], q[2], c, r[0], r[1], r[2], c, r[0], r[1], r[2], c);
        }
    }

    // =================================================================== SOUL

    private void soul(Kill k, double t, double S, double a) {
        int ghost = col(0xC8F6FF), glow = col(0x7FE3FF);
        double gx = k.x(), gz = k.z();
        long sd = k.seed();
        double fade = smooth(0, 0.35, t) * (1 - smooth(2.2, 2.9, t));
        // a dark mark and a soft ring where the body was
        flat(KillTex.sprite(KillTex.DOT), gx, k.y() + 0.02, gz, 1.4 * S, 0, 0x0A1418, a * 0.5 * (1 - smooth(1.5, 2.9, t)));
        flat(KillTex.sprite(KillTex.RING), gx, k.y() + 0.03, gz, (0.6 + t * 0.9) * S, 0, glow, a * 0.8 * (1 - smooth(0, 1.6, t)));
        // spiralling wisps behind the ghost
        for (int w = 0; w < 3; w++) {
            double[] prev = null;
            for (int q = 0; q < 26; q++) {
                double tq = t - q * 0.035;
                if (tq < 0) break;
                double ang = tq * 5.2 + w * TAU / 3;
                double rr = (0.55 - 0.15 * ghostRise(tq)) * S;
                double[] p = {gx + Math.cos(ang) * rr, ghostY(k, tq, S) - 0.15 * S, gz + Math.sin(ang) * rr};
                if (prev != null) {
                    double f = 1 - q / 26.0;
                    Gfx.line(prev[0], prev[1], prev[2], p[0], p[1], p[2], 0.035 * S * f + 0.004, glow, a * fade * 0.7 * f, a * fade * 0.7 * (f - 1 / 26.0));
                }
                prev = p;
            }
        }
        double hy = ghostY(k, t, S);
        // the body: a rounded hood narrowing into a wavy tail, built from soft puffs
        for (int j = 14; j >= 0; j--) {
            double f = j / 14.0;
            double sway = Math.sin(t * 3.2 - j * 0.5) * 0.16 * S * f;
            double y = hy - j * 0.085 * S;
            double width = (0.62 - 0.1 * f - 0.38 * f * f) * S;
            sprite(KillTex.sprite(KillTex.SMOKE), gx + sway, y, gz + sway * 0.4, width, j * 0.7 + t * 0.5, ghost, a * fade * (0.75 - 0.55 * f));
        }
        sprite(KillTex.sprite(KillTex.DOT), gx, hy - 0.2 * S, gz, 2.0 * S, 0, glow, a * fade * 0.35);
        sprite(KillTex.sprite(KillTex.DOT), gx, hy, gz, 0.72 * S, 0, 0xFFFFFF, a * fade * 0.85);
        sprite(KillTex.sprite(KillTex.DOT), gx, hy - 0.22 * S, gz, 0.6 * S, 0, 0xFFFFFF, a * fade * 0.5);
        // face: two big eyes and a little round mouth, facing you
        Vec3d[] ax = Fx.axes(gx, hy, gz);
        double ex = 0.11 * S, ey = 0.02 * S;
        for (int s = -1; s <= 1; s += 2) {
            double px = gx + ax[0].x * ex * s + ax[1].x * ey, py = hy + ax[0].y * ex * s + ax[1].y * ey, pz = gz + ax[0].z * ex * s + ax[1].z * ey;
            sprite(KillTex.sprite(KillTex.DOT), px, py, pz, 0.15 * S, 0, 0x06161E, a * fade);
            sprite(KillTex.sprite(KillTex.DOT), px, py, pz, 0.1 * S, 0, 0x06161E, a * fade);
        }
        sprite(KillTex.sprite(KillTex.DOT), gx - ax[1].x * 0.12 * S, hy - ax[1].y * 0.12 * S, gz - ax[1].z * 0.12 * S, 0.08 * S, 0, 0x06161E, a * fade * 0.9);
        for (int i = 0; i < 22; i++) { // drifting motes
            double r1 = Fx.rand(sd, i), r2 = Fx.rand(sd, i + 30), r3 = Fx.rand(sd, i + 60);
            double ph = (t * 0.4 + r1) % 1.0;
            double ang = r2 * TAU + t * 0.8;
            double rr = (0.3 + r3 * 0.7) * S;
            Fx.firefly(gx + Math.cos(ang) * rr, k.y() + ph * 3.2 * S, gz + Math.sin(ang) * rr, 0.025 * S, glow, 1.0, a * fade * Math.sin(ph * Math.PI));
        }
    }

    private static double ghostRise(double t) {
        double u = clamp01((t - 0.15) / 2.5);
        return u * u * (3 - 2 * u);
    }

    private static double ghostY(Kill k, double t, double S) {
        return k.y() + k.h() * 0.75 + ghostRise(t) * 3.0 * S;
    }

    // =================================================================== LIGHTNING

    private void lightning(Kill k, double t, double S, double a) {
        int bolt = col(0xBFD3FF), glow = col(0x7F9CFF);
        double gx = k.x(), gy = k.y(), gz = k.z();
        long sd = k.seed();
        double[] strikes = {0, 0.13, 0.33};
        for (int si = 0; si < strikes.length; si++) {
            double ts = t - strikes[si];
            if (ts < 0) continue;
            double inten;
            if (ts < 0.1) inten = (1 - ts / 0.1) * (si == 0 ? 1 : 0.8);
            else if (si == 0 && ts < 0.6) inten = 0.12 * (1 - (ts - 0.1) / 0.5); // after-image of the first strike
            else continue;
            long bs = sd + si * 977L;
            double sx = gx + (Fx.rand(bs, 1) - 0.5) * 6 * S, sz = gz + (Fx.rand(bs, 2) - 0.5) * 6 * S;
            List<double[]> main = boltPath(new double[]{sx, gy + 30, sz}, new double[]{gx, gy, gz}, 7, 0.16, bs);
            drawBolt(main, S, bolt, glow, a * inten, 1.0);
            for (int b = 0; b < 6; b++) { // branches
                int idx = (int) (main.size() * (0.1 + 0.6 * Fx.rand(bs, 10 + b)));
                double[] p = main.get(idx);
                double ang = Fx.rand(bs, 20 + b) * TAU, len = (2.5 + 4 * Fx.rand(bs, 30 + b)) * S;
                double[] end = {p[0] + Math.cos(ang) * len * 0.7, p[1] - len, p[2] + Math.sin(ang) * len * 0.7};
                drawBolt(boltPath(p, end, 4, 0.22, bs + b * 31L), S, bolt, glow, a * inten * 0.7, 0.55);
            }
            if (ts < 0.1) {
                sprite(KillTex.sprite(KillTex.DOT), gx, gy + 1.0, gz, 7 * S, 0, glow, a * inten * 0.7);
                sprite(KillTex.sprite(KillTex.DOT), gx, gy + 0.6, gz, 2.2 * S, 0, 0xFFFFFF, a * inten);
                sprite(KillTex.sprite(KillTex.DOT), gx, gy + 7, gz, 20 * S, 0, glow, a * inten * 0.12);
            }
        }
        // electric arcs crawling over the ground, re-drawn every 50 ms
        double arcs = 1 - smooth(0.1, 1.0, t);
        if (arcs > 0) {
            long fs = sd + (long) Math.floor(t / 0.05) * 7919L;
            for (int i = 0; i < 7; i++) {
                double ang = i * TAU / 7 + Fx.rand(sd, 40 + i) * 0.6;
                double len = (1.0 + 1.4 * Fx.rand(fs, i)) * S;
                double[] prev = {gx, gy + 0.05, gz};
                for (int j = 1; j <= 8; j++) {
                    double f = j / 8.0;
                    double jit = (j == 8 ? 0 : 0.25 * S);
                    double[] p = {gx + Math.cos(ang) * len * f + (Fx.rand(fs, i * 20 + j) - 0.5) * jit, gy + 0.05 + Fx.rand(fs, i * 20 + j + 9) * 0.08,
                        gz + Math.sin(ang) * len * f + (Fx.rand(fs, i * 20 + j + 5) - 0.5) * jit};
                    Gfx.line(prev[0], prev[1], prev[2], p[0], p[1], p[2], 0.14 * S, glow, a * arcs * 0.25 * (1 - f), a * arcs * 0.25 * (1 - f));
                    Gfx.line(prev[0], prev[1], prev[2], p[0], p[1], p[2], 0.03 * S, 0xFFFFFF, a * arcs * (1 - f + 0.1), a * arcs * (1 - f));
                    prev = p;
                }
            }
        }
        // scorched crater with glowing embers
        double sf = smooth(0, 0.08, t) * (1 - smooth(1.4, 2.0, t));
        flat(KillTex.sprite(KillTex.DOT), gx, gy + 0.02, gz, 1.6 * S, 0, 0x000000, a * 0.5 * sf);
        flat(KillTex.sprite(KillTex.CRACK), gx, gy + 0.025, gz, 1.9 * S, Fx.rand(sd, 3) * TAU, 0x140E0A, a * 0.85 * sf);
        for (int i = 0; i < 12; i++) {
            double ang = Fx.rand(sd, 60 + i) * TAU, d = Fx.rand(sd, 80 + i) * 0.8 * S;
            double flick = 0.6 + 0.4 * Math.sin(t * 20 + i * 2);
            Fx.firefly(gx + Math.cos(ang) * d, gy + 0.05, gz + Math.sin(ang) * d, 0.02 * S, 0xFF8A3A, 0.8, a * flick * (1 - smooth(0.4, 1.5, t)));
        }
        // sparks bouncing away
        for (int i = 0; i < 30; i++) {
            double r1 = Fx.rand(sd, 100 + i), r2 = Fx.rand(sd, 140 + i), r3 = Fx.rand(sd, 180 + i);
            double ang = r1 * TAU, sp = (2 + 4 * r2) * S, vy = (3 + 4 * r3) * S;
            if (t > 1.3) continue;
            double[] p = fall(gx, gy + 0.2, gz, Math.cos(ang) * sp, vy, Math.sin(ang) * sp, t, gy + 0.03, 14);
            double[] q = fall(gx, gy + 0.2, gz, Math.cos(ang) * sp, vy, Math.sin(ang) * sp, Math.max(0, t - 0.03), gy + 0.03, 14);
            double f = 1 - t / 1.3;
            Gfx.line(q[0], q[1], q[2], p[0], p[1], p[2], 0.02 * S, 0xFFFFFF, 0, a * f);
            Fx.firefly(p[0], p[1], p[2], 0.015 * S, bolt, 0.8, a * f);
        }
    }

    /** A jagged path by midpoint displacement (depth levels, roughness = sideways offset per length). */
    private static List<double[]> boltPath(double[] from, double[] to, int depth, double rough, long seed) {
        List<double[]> pts = new ArrayList<>();
        pts.add(from);
        pts.add(to);
        double disp = Math.sqrt(dist2(from, to)) * rough;
        int salt = 0;
        for (int d = 0; d < depth; d++) {
            List<double[]> next = new ArrayList<>();
            for (int i = 0; i < pts.size() - 1; i++) {
                double[] p = pts.get(i), q = pts.get(i + 1);
                next.add(p);
                double[] m = {(p[0] + q[0]) / 2 + (Fx.rand(seed, salt++) - 0.5) * disp * 2, (p[1] + q[1]) / 2 + (Fx.rand(seed, salt++) - 0.5) * disp * 0.6,
                    (p[2] + q[2]) / 2 + (Fx.rand(seed, salt++) - 0.5) * disp * 2};
                next.add(m);
            }
            next.add(pts.get(pts.size() - 1));
            pts = next;
            disp *= 0.55;
        }
        return pts;
    }

    private static void drawBolt(List<double[]> pts, double S, int col, int glow, double a, double w) {
        if (a < 0.01) return;
        for (int i = 0; i < pts.size() - 1; i++) {
            double[] p = pts.get(i), q = pts.get(i + 1);
            Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], 0.5 * S * w, glow, a * 0.12, a * 0.12);
            Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], 0.15 * S * w, col, a * 0.45, a * 0.45);
            Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], 0.045 * S * w, 0xFFFFFF, a, a);
        }
    }

    // =================================================================== SHATTER (glass)

    private void shatter(Kill k, double t, double S, double a) {
        int glass = col(0xCFEFFF), edge = 0xFFFFFF;
        long sd = k.seed();
        double hw = Math.max(0.25, k.w() * 0.55) * S, H = Math.max(0.6, k.h()) * S;
        double cx = k.x(), cy = k.y(), cz = k.z();
        double crackT = 0.16;
        double fade = 1 - smooth(1.5, 2.5, t);
        double yaw0 = Fx.rand(sd, 1) * TAU;
        int cols = 3, rows = 6;
        for (int f = 0; f < 4; f++) {
            double fa = yaw0 + f * Math.PI / 2;
            double[] n = {Math.cos(fa), 0, Math.sin(fa)}, tg = {-Math.sin(fa), 0, Math.cos(fa)};
            double[][][] grid = new double[cols + 1][rows + 1][];
            for (int i = 0; i <= cols; i++) {
                for (int j = 0; j <= rows; j++) {
                    double u = -hw + hw * 2 * i / cols, v = H * j / rows;
                    if (i > 0 && i < cols) u += (Fx.rand(sd, f * 1000 + i * 31 + j) - 0.5) * hw * 0.5;
                    if (j > 0 && j < rows) v += (Fx.rand(sd, f * 1000 + i * 31 + j + 500) - 0.5) * H / rows * 0.6;
                    grid[i][j] = new double[]{cx + n[0] * hw + tg[0] * u, cy + v, cz + n[2] * hw + tg[2] * u};
                }
            }
            for (int i = 0; i < cols; i++) {
                for (int j = 0; j < rows; j++) {
                    boolean diag = ((i + j) & 1) == 0;
                    double[][][] tris = diag
                        ? new double[][][]{{grid[i][j], grid[i + 1][j], grid[i + 1][j + 1]}, {grid[i][j], grid[i + 1][j + 1], grid[i][j + 1]}}
                        : new double[][][]{{grid[i][j], grid[i + 1][j], grid[i][j + 1]}, {grid[i + 1][j], grid[i + 1][j + 1], grid[i][j + 1]}};
                    for (int q = 0; q < 2; q++) {
                        int id = f * 100 + i * 20 + j * 2 + q;
                        double[][] tri = tris[q];
                        double[] c = {(tri[0][0] + tri[1][0] + tri[2][0]) / 3, (tri[0][1] + tri[1][1] + tri[2][1]) / 3, (tri[0][2] + tri[1][2] + tri[2][2]) / 3};
                        double[][] out = new double[3][];
                        if (t < crackT) {
                            out = tri;
                        } else {
                            double s = t - crackT;
                            double r1 = Fx.rand(sd, 2000 + id), r2 = Fx.rand(sd, 3000 + id), r3 = Fx.rand(sd, 4000 + id);
                            double sp = (1.6 + 3.2 * r1) * S;
                            double[] p = fall(c[0], c[1], c[2], (n[0] + tg[0] * (r2 - 0.5)) * sp, (1.5 + 2.5 * r3) * S + (c[1] - cy) * 0.6,
                                (n[2] + tg[2] * (r2 - 0.5)) * sp, s, cy + 0.02, 13);
                            double[] axis = norm(new double[]{r1 - 0.5, r2 - 0.5, r3 - 0.5});
                            double ang = s * (4 + 9 * r1) * (p[1] <= cy + 0.03 ? 0.3 : 1);
                            for (int v = 0; v < 3; v++) out[v] = add(p, rotate(sub(tri[v], c), axis, ang));
                        }
                        double[] nrm = norm(cross(sub(out[1], out[0]), sub(out[2], out[0])));
                        double[] toCam = norm(new double[]{Gfx.cx - c[0], Gfx.cy - c[1], Gfx.cz - c[2]});
                        double[] half = norm(add(toCam, LIGHT));
                        double spec = Math.pow(Math.abs(dot(nrm, half[0], half[1], half[2])), 24);
                        double crackIn = t < crackT ? t / crackT : 1;
                        int fill = Gfx.argb(Gfx.mix(glass, 0xFFFFFF, spec), a * fade * (0.3 + 0.6 * spec));
                        Gfx.quad(out[0][0], out[0][1], out[0][2], fill, out[1][0], out[1][1], out[1][2], fill, out[2][0], out[2][1], out[2][2], fill, out[2][0], out[2][1], out[2][2], fill);
                        double ew = 0.008 * S;
                        for (int v = 0; v < 3; v++) {
                            double[] p0 = out[v], p1 = out[(v + 1) % 3];
                            Gfx.line(p0[0], p0[1], p0[2], p1[0], p1[1], p1[2], ew, edge, a * fade * 0.75 * crackIn, a * fade * 0.75 * crackIn);
                        }
                    }
                }
            }
        }
        double sf = clamp01(t / 0.6);
        flat(KillTex.sprite(KillTex.RING), cx, cy + 0.03, cz, (0.5 + sf * 3.5) * S, 0, glass, a * (1 - sf));
        if (t > crackT - 0.04 && t < crackT + 0.3) {
            double s = (t - crackT + 0.04) / 0.34;
            sprite(KillTex.sprite(KillTex.DOT), cx, cy + H * 0.5, cz, 3.5 * S, 0, glass, a * 0.7 * (1 - s));
            sprite(KillTex.sprite(KillTex.RING), cx, cy + H * 0.5, cz, (0.5 + s * 4) * S, 0, 0xFFFFFF, a * (1 - s));
        }
    }

    // =================================================================== FIREWORK

    private void firework(Kill k, double t, double S, double a) {
        long sd = k.seed();
        int[] pal = {0xFF5A7A, 0x5AD1FF, 0xFFD45A, 0xB07BFF, 0x6CFF8E, 0xFF9A4A};
        int ca = col(pal[(int) (Fx.rand(sd, 1) * pal.length)]);
        int cb = col(pal[((int) (Fx.rand(sd, 1) * pal.length) + 2 + (int) (Fx.rand(sd, 2) * 3)) % pal.length]);
        int gold = col(0xFFD27A);
        double launch = 0.7;
        double bx = k.x(), bz = k.z(), by0 = k.y() + 0.4;
        double top = by0 + 5.0 * S;
        if (t < launch + 0.05) { // the rocket and its sparkling trail
            double e = 1 - Math.pow(1 - Math.min(1, t / launch), 2);
            double ry = lerp(by0, top, e);
            for (int j = 0; j < 18; j++) {
                double tt = t - j * 0.022;
                if (tt < 0) break;
                double ee = 1 - Math.pow(1 - Math.min(1, tt / launch), 2);
                double y = lerp(by0, top, ee) - j * 0.02;
                double jx = (Fx.rand(sd, 50 + j) - 0.5) * 0.12 * j / 18.0, jz = (Fx.rand(sd, 70 + j) - 0.5) * 0.12 * j / 18.0;
                Fx.firefly(bx + jx, y, bz + jz, 0.03 * S * (1 - j / 20.0), gold, 1.0, a * (1 - j / 18.0));
            }
            Fx.firefly(bx, ry, bz, 0.06 * S, 0xFFFFFF, 1.6, a);
            if (t < 0.25) sprite(KillTex.sprite(KillTex.SMOKE), bx, by0, bz, 0.8 * S, t, 0xBBBBBB, a * 0.4 * (1 - t / 0.25));
        }
        if (t < launch) return;
        double s = t - launch;
        sprite(KillTex.sprite(KillTex.DOT), bx, top, bz, 6 * S, 0, ca, a * 0.8 * (1 - smooth(0, 0.3, s)));
        sprite(KillTex.sprite(KillTex.DOT), bx, top, bz, 2 * S, 0, 0xFFFFFF, a * (1 - smooth(0, 0.15, s)));
        double fade = 1 - smooth(1.5, 2.3, s);
        final int n = 110;
        for (int i = 0; i < n; i++) { // the main shell: a sphere of stars with trails
            double yy = 1 - 2 * (i + 0.5) / n, rr = Math.sqrt(1 - yy * yy), th = i * 2.399963 + Fx.rand(sd, i) * 0.2;
            double[] dir = {Math.cos(th) * rr, yy, Math.sin(th) * rr};
            double v = (5.2 + 1.2 * Fx.rand(sd, 200 + i)) * S;
            int c = (i % 3 == 0) ? Gfx.mix(ca, 0xFFFFFF, 0.3) : ca;
            star(bx, top, bz, dir, v, s, S, c, a * fade, sd, i);
        }
        if (s > 0.16) { // a second, flat ring
            double s2 = s - 0.16;
            for (int i = 0; i < 40; i++) {
                double th = i * TAU / 40;
                double[] dir = norm(new double[]{Math.cos(th), 0.12 * Math.sin(th * 3), Math.sin(th)});
                star(bx, top - 0.3 * S, bz, dir, 3.6 * S, s2, S, cb, a * fade, sd, 400 + i);
            }
        }
    }

    /** One firework star: drag and gravity, a fading trail, twinkling at the end. */
    private void star(double bx, double by, double bz, double[] dir, double v, double s, double S, int c, double a, long sd, int i) {
        if (a < 0.01) return;
        double k = 2.3, g = 1.9 * S;
        double d1 = v / k * (1 - Math.exp(-k * s)), s0 = Math.max(0, s - 0.2), d0 = v / k * (1 - Math.exp(-k * s0));
        double x1 = bx + dir[0] * d1, y1 = by + dir[1] * d1 - g * s * s * 0.5, z1 = bz + dir[2] * d1;
        double x0 = bx + dir[0] * d0, y0 = by + dir[1] * d0 - g * s0 * s0 * 0.5, z0 = bz + dir[2] * d0;
        double crackle = s > 1.1 ? (Fx.rand(sd + (long) (s * 22), i) > 0.45 ? 1 : 0.1) : 1;
        int head = s > 1.1 ? Gfx.mix(c, 0xFFFFFF, 0.6) : c;
        Gfx.line(x0, y0, z0, x1, y1, z1, 0.03 * S, c, 0, a * 0.8);
        Fx.firefly(x1, y1, z1, 0.035 * S, head, 1.0, a * crackle);
    }

    // =================================================================== BLACK HOLE

    private void blackHole(Kill k, double t, double S, double a) {
        int hot = col(0xFFF0C8), warm = col(0xFF8A3D), cool = col(0xB43CFF);
        long sd = k.seed();
        double cx = k.x(), cy = k.y() + k.h() * 0.6 + 0.6 * S, cz = k.z();
        double grow = Math.max(0, easeOutBack(clamp01(t / 0.5)));
        double collapseT = 2.05;
        double collapse = t > collapseT ? Math.pow(clamp01((t - collapseT) / 0.25), 3) : 0;
        double sc = grow * (1 - collapse);
        double rc = 0.38 * S * sc;
        if (sc > 0.01) {
            sprite(KillTex.sprite(KillTex.DOT), cx, cy, cz, 3.4 * S * sc, 0, cool, a * 0.35);
            // accretion disk, tilted, hotter inside, brighter on one side, with swirling streaks
            // tilt the disk toward the viewer so it is seen at a nice angle, not edge-on
            double[][] b = basis(Math.atan2(Gfx.cx - cx, Gfx.cz - cz) + 0.5, 0.95, 0.25);
            double[] e1 = b[0], e2 = b[1];
            double rin = rc * 1.25, rout = rc * 3.6;
            int seg = 56, bands = 4;
            double camAng = Math.atan2(dot(e2, Gfx.cx - cx, Gfx.cy - cy, Gfx.cz - cz), dot(e1, Gfx.cx - cx, Gfx.cy - cy, Gfx.cz - cz));
            for (int bnd = 0; bnd < bands; bnd++) {
                double f0 = bnd / (double) bands, f1 = (bnd + 1) / (double) bands;
                double r0 = lerp(rin, rout, f0), r1 = lerp(rin, rout, f1);
                for (int j = 0; j < seg; j++) {
                    double a0 = j * TAU / seg, a1 = (j + 1) * TAU / seg;
                    int c00 = diskCol(f0, a0, t, camAng, hot, warm, cool, a), c01 = diskCol(f0, a1, t, camAng, hot, warm, cool, a);
                    int c10 = diskCol(f1, a0, t, camAng, hot, warm, cool, a), c11 = diskCol(f1, a1, t, camAng, hot, warm, cool, a);
                    double[] p00 = disk(cx, cy, cz, e1, e2, r0, a0), p01 = disk(cx, cy, cz, e1, e2, r0, a1);
                    double[] p10 = disk(cx, cy, cz, e1, e2, r1, a0), p11 = disk(cx, cy, cz, e1, e2, r1, a1);
                    Gfx.quad(p00[0], p00[1], p00[2], c00, p01[0], p01[1], p01[2], c01, p11[0], p11[1], p11[2], c11, p10[0], p10[1], p10[2], c10);
                }
            }
            // bright glowing rings in the disk: the hot inner edge and two fainter lanes further out
            double[] lanes = {1.05, 1.6, 2.3};
            for (int l = 0; l < lanes.length; l++) {
                double rr = rin * lanes[l];
                for (int j = 0; j < seg; j++) {
                    double a0 = j * TAU / seg, a1 = (j + 1) * TAU / seg;
                    double[] p = disk(cx, cy, cz, e1, e2, rr, a0), q = disk(cx, cy, cz, e1, e2, rr, a1);
                    double beam = 0.5 + 0.5 * Math.cos((a0 + a1) / 2 - camAng - Math.PI / 2);
                    int c = l == 0 ? hot : Gfx.mix(warm, hot, 0.3);
                    double al = a * (l == 0 ? 0.95 : 0.45) * (0.35 + 0.65 * beam);
                    Gfx.line(p[0], p[1], p[2], q[0], q[1], q[2], (l == 0 ? 0.07 : 0.035) * S, c, al, al);
                }
            }
            // light falling in: streaks spiralling down the disk
            for (int i = 0; i < 46; i++) {
                double r1 = Fx.rand(sd, 10 + i), r2 = Fx.rand(sd, 60 + i);
                double u = (t * (0.45 + 0.3 * r2) + r1) % 1.0;
                double u0 = Math.max(0, u - 0.06);
                double rr = lerp(rout * 1.25, rin, Math.pow(u, 0.8)), rr0 = lerp(rout * 1.25, rin, Math.pow(u0, 0.8));
                double ang = r2 * TAU + u * 7, ang0 = r2 * TAU + u0 * 7;
                double[] p = disk(cx, cy, cz, e1, e2, rr, ang), q = disk(cx, cy, cz, e1, e2, rr0, ang0);
                double al = a * Math.sin(u * Math.PI) * 0.9;
                Gfx.line(q[0], q[1], q[2], p[0], p[1], p[2], 0.025 * S, Gfx.mix(warm, hot, u), 0, al);
            }
            // the dark core and the bright photon ring around it
            Vec3d[] ax = Fx.axes(cx, cy, cz);
            fan(cx, cy, cz, ax[0], ax[1], rc, 0x020005, a * 0.97, 28);
            sprite(KillTex.sprite(KillTex.RING), cx, cy, cz, rc * 2.75, t, Gfx.mix(hot, warm, 0.3), a * 0.95);
            sprite(KillTex.sprite(KillTex.RING), cx, cy, cz, rc * 3.3, -t, cool, a * 0.45);
            // matter pulled from the body below
            for (int i = 0; i < 10; i++) {
                double u = (t * 0.6 + Fx.rand(sd, 200 + i)) % 1.0;
                double ang = Fx.rand(sd, 220 + i) * TAU + u * 4;
                double rr = (1 - u) * 0.9 * S + rc;
                double y = lerp(k.y() + 0.2, cy, u * u);
                Fx.firefly(cx + Math.cos(ang) * rr, y, cz + Math.sin(ang) * rr, 0.025 * S, warm, 1.0, a * Math.sin(u * Math.PI) * (1 - collapse));
            }
        }
        if (t > collapseT + 0.22) { // collapse flash, shock ring and a burst of light
            double s = t - collapseT - 0.22;
            sprite(KillTex.sprite(KillTex.DOT), cx, cy, cz, (1 + s * 7) * S, 0, 0xFFFFFF, a * (1 - smooth(0, 0.35, s)));
            sprite(KillTex.sprite(KillTex.RING), cx, cy, cz, (0.4 + s * 8) * S, 0, cool, a * (1 - smooth(0, 0.6, s)));
            flat(KillTex.sprite(KillTex.RING), cx, k.y() + 0.03, cz, (0.5 + s * 6) * S, 0, warm, a * (1 - smooth(0, 0.6, s)));
            for (int i = 0; i < 40; i++) {
                double yy = 1 - 2 * (i + 0.5) / 40, rr = Math.sqrt(1 - yy * yy), th = i * 2.399963;
                double d = (1 - Math.exp(-4 * s)) * (1.5 + Fx.rand(sd, 300 + i) * 1.5) * S;
                Fx.firefly(cx + Math.cos(th) * rr * d, cy + yy * d, cz + Math.sin(th) * rr * d, 0.03 * S, Gfx.mix(cool, hot, Fx.rand(sd, 340 + i)), 1.0,
                    a * (1 - smooth(0.2, 0.6, s)));
            }
        }
    }

    private static int diskCol(double f, double ang, double t, double camAng, int hot, int warm, int cool, double a) {
        int c = f < 0.5 ? Gfx.mix(hot, warm, f * 2) : Gfx.mix(warm, cool, (f - 0.5) * 2);
        double beam = 0.55 + 0.45 * Math.cos(ang - camAng - Math.PI / 2); // one side brighter
        double swirl = 0.7 + 0.3 * Math.sin(ang * 3 - t * 7 + f * 9);
        double fall = f < 0.05 ? f / 0.05 : 1;
        return Gfx.argb(c, Math.min(1, a * Math.pow(1 - f, 1.3) * 2.0 * beam * swirl * fall));
    }

    private static double[] disk(double cx, double cy, double cz, double[] e1, double[] e2, double r, double ang) {
        double c = Math.cos(ang) * r, s = Math.sin(ang) * r;
        return new double[]{cx + e1[0] * c + e2[0] * s, cy + e1[1] * c + e2[1] * s, cz + e1[2] * c + e2[2] * s};
    }

    // =================================================================== TORNADO

    private void tornado(Kill k, double t, double S, double a) {
        int wind = col(0xE4E8EE), dust = col(0xB9A58A);
        long sd = k.seed();
        double gx = k.x(), gy = k.y(), gz = k.z();
        double grow = smooth(0, 0.45, t), fade = 1 - smooth(2.0, 2.9, t), lift = smooth(1.9, 2.9, t) * 1.4 * S;
        double H = 3.9 * S * grow;
        if (H < 0.05) return;
        for (int q = 0; q < 8; q++) { // spiralling wind ribbons
            double ph = q * 0.79 + Fx.rand(sd, q) * 0.5;
            double[] prev = null;
            for (int j = 0; j <= 36; j++) {
                double s = j / 36.0, yy = s * H;
                double ang = ph + s * 9 - t * 7.5;
                double rr = funnel(yy, H, S) * (0.85 + 0.25 * Math.sin(q * 2.1 + s * 5 + t * 2));
                double[] p = {gx + Math.cos(ang) * rr, gy + yy + lift, gz + Math.sin(ang) * rr};
                if (prev != null) {
                    double prof = Math.pow(Math.sin(Math.PI * s), 0.6);
                    double al = a * fade * 0.55 * prof;
                    Gfx.line(prev[0], prev[1], prev[2], p[0], p[1], p[2], (0.025 + 0.05 * s) * S, Gfx.mix(wind, 0x8A9098, 0.4 * (1 - s)), al, al);
                }
                prev = p;
            }
        }
        for (int i = 0; i < 16; i++) { // dust swirling at the base
            double r1 = Fx.rand(sd, 50 + i), r2 = Fx.rand(sd, 70 + i);
            double ang = i * TAU / 16 + t * (2.5 + r1);
            double rr = (0.5 + 0.8 * r2) * S;
            sprite(KillTex.sprite(KillTex.SMOKE), gx + Math.cos(ang) * rr, gy + 0.25 * S + r1 * 0.3 + lift * 0.3, gz + Math.sin(ang) * rr,
                (0.7 + 0.3 * r1) * S, r2 * 6 + t, dust, a * fade * grow * 0.35);
        }
        for (int i = 0; i < 6; i++) { // dark cloud on top
            double ang = i * TAU / 6 - t * 2;
            double rr = funnel(H, H, S) * 0.8;
            sprite(KillTex.sprite(KillTex.SMOKE), gx + Math.cos(ang) * rr, gy + H + lift, gz + Math.sin(ang) * rr, 1.0 * S, i + t * 0.5, 0x6E747C, a * fade * grow * 0.4);
        }
        int[] blocks = {0x7A5638, 0x5E8F3A, 0x8A8A8A, 0x6B4A2F};
        for (int i = 0; i < 16; i++) { // debris climbing the funnel
            double r1 = Fx.rand(sd, 100 + i), r2 = Fx.rand(sd, 130 + i);
            double u = (t * (0.4 + 0.2 * r2) + r1) % 1.0;
            double yy = u * H * 0.92;
            double ang = r1 * TAU + t * 6.5 * (1 + r2 * 0.5);
            double rr = funnel(yy, H, S) + 0.15 * S;
            double[][] b = basis(t * 5 + i, t * 4 + r1 * 5, t * 3 + r2 * 4);
            double hs = (0.05 + 0.04 * r2) * S;
            box(gx + Math.cos(ang) * rr, gy + yy + lift, gz + Math.sin(ang) * rr, hs, hs, hs, b, blocks[i % blocks.length], a * fade * Math.min(1, Math.sin(u * Math.PI) * 3));
        }
    }

    private static double funnel(double y, double H, double S) {
        return (0.15 + 0.8 * Math.pow(Math.max(0, y / Math.max(H, 1e-3)), 1.4)) * S;
    }

    // =================================================================== INFERNO

    private void inferno(Kill k, double t, double S, double a) {
        int core = col(0xFFF3B0), mid = col(0xFFA030), outer = col(0xE0401A);
        long sd = k.seed();
        double gx = k.x(), gy = k.y(), gz = k.z();
        double life = 1 - smooth(1.8, 2.6, t);
        flat(KillTex.sprite(KillTex.DOT), gx, gy + 0.02, gz, 2.6 * S, 0, mid, a * 0.45 * life);
        flat(KillTex.sprite(KillTex.CRACK), gx, gy + 0.025, gz, 2.0 * S, Fx.rand(sd, 1) * TAU, 0x1A0E08, a * 0.8 * smooth(0, 0.3, t) * (1 - smooth(2.2, 2.8, t)));
        if (t < 0.35) sprite(KillTex.sprite(KillTex.DOT), gx, gy + 0.8, gz, 4 * S, 0, mid, a * 0.7 * (1 - t / 0.35));
        // a ring of flames erupting around the spot
        double env = Math.sin(Math.PI * clamp01(t / 1.5));
        for (int i = 0; i < 14; i++) {
            double ang = i * TAU / 14 + Fx.rand(sd, 10 + i) * 0.3;
            double rr = (0.85 + 0.2 * Fx.rand(sd, 30 + i)) * S;
            double flick = 1 + 0.15 * Math.sin(t * 22 + i * 1.7);
            double h = (0.3 + 1.0 * env * (0.7 + 0.5 * Fx.rand(sd, 50 + i))) * S * flick;
            double x = gx + Math.cos(ang) * rr, z = gz + Math.sin(ang) * rr;
            upright(KillTex.sprite(KillTex.FLAME), x, gy, z, 0.55 * S, h, outer, a * env * 0.8);
            upright(KillTex.sprite(KillTex.FLAME), x, gy, z, 0.35 * S, h * 0.75, mid, a * env * 0.9);
            upright(KillTex.sprite(KillTex.FLAME), x, gy, z, 0.18 * S, h * 0.45, core, a * env);
        }
        // the main column: flame puffs rising and cooling from yellow to red
        for (int i = 0; i < 26; i++) {
            double r1 = Fx.rand(sd, 100 + i), r2 = Fx.rand(sd, 130 + i);
            double period = 0.55;
            double p = ((t + r1 * period) / period) % 1.0;
            double birth = t - p * period;
            if (birth > 1.9 || birth < -0.3) continue;
            double ang = r2 * TAU + t * 1.5;
            double rr = 0.28 * S * (1 - p * 0.6);
            double x = gx + Math.cos(ang) * rr, z = gz + Math.sin(ang) * rr;
            double y = gy + p * Math.max(1.2, k.h()) * 1.5 * S;
            int c = p < 0.35 ? Gfx.mix(core, mid, p / 0.35) : Gfx.mix(mid, outer, (p - 0.35) / 0.65);
            double w = 0.6 * (1 - p * 0.55) * S, h = 0.9 * (1 - p * 0.3) * S;
            upright(KillTex.sprite(KillTex.FLAME), x, y - h * 0.2, z, w, h, c, a * Math.pow(1 - p, 0.7) * 0.9);
        }
        sprite(KillTex.sprite(KillTex.DOT), gx, gy + 0.8 * S, gz, 2.4 * S, 0, mid, a * 0.35 * life);
        for (int i = 0; i < 36; i++) { // embers
            double r1 = Fx.rand(sd, 200 + i), r2 = Fx.rand(sd, 240 + i), r3 = Fx.rand(sd, 280 + i);
            double ph = (t * (0.5 + 0.4 * r3) + r1) % 1.0;
            double ang = r2 * TAU + Math.sin(t * 2 + i) * 0.5;
            double rr = (0.2 + 1.0 * r3) * S + Math.sin(t * 3 + i) * 0.1;
            double flick = 0.6 + 0.4 * Math.sin(t * 25 + i * 3);
            Fx.firefly(gx + Math.cos(ang) * rr, gy + ph * 3.2 * S, gz + Math.sin(ang) * rr, 0.018 * S, Gfx.mix(mid, core, r1), 1.0,
                a * flick * Math.sin(ph * Math.PI) * (1 - smooth(2.0, 2.7, t)));
        }
        for (int i = 0; i < 10; i++) { // smoke rising out of it
            double r1 = Fx.rand(sd, 300 + i);
            double s = t - 0.5 - r1 * 0.8;
            if (s < 0) continue;
            double y = gy + 1.4 * S + s * 1.3 * S;
            sprite(KillTex.sprite(KillTex.SMOKE), gx + Math.sin(s * 2 + i) * 0.3 * S, y, gz + Math.cos(s * 1.7 + i) * 0.3 * S, (0.7 + s * 0.8) * S, i + s,
                0x2A2522, a * 0.4 * Math.min(1, s * 3) * (1 - smooth(0.8, 1.8, s)));
        }
    }

    // =================================================================== MAGIC CIRCLE

    private void magicCircle(Kill k, double t, double S, double a) {
        int arc = col(0xB57CFF), gold = col(0xFFD27A);
        long sd = k.seed();
        double gx = k.x(), gy = k.y(), gz = k.z();
        double appear = Math.max(0, easeOutBack(clamp01(t / 0.45)));
        double end = 1 - smooth(2.3, 3.0, t);
        double pulse = bump(t, 1.8, 0.09);
        double R = 2.0 * S;
        int ring = Gfx.mix(arc, 0xFFFFFF, 0.25 + 0.6 * pulse);
        flat(KillTex.sprite(KillTex.DOT), gx, gy + 0.02, gz, R * 2.6 * appear, 0, arc, a * 0.35 * end);
        flat(KillTex.CIRCLE, gx, gy + 0.03, gz, R * 2 * appear, t * 0.5, ring, a * end);
        flat(KillTex.CIRCLE, gx, gy + 0.035, gz, R * 1.1 * appear, -t * 0.9, gold, a * 0.6 * end * smooth(0.2, 0.6, t));
        for (int i = 0; i < 12; i++) { // runes floating around the edge
            double ang = i * TAU / 12 - t * 0.7;
            double rr = R * 1.12 * appear;
            double bob = Math.sin(t * 2.5 + i) * 0.06 * S;
            sprite(KillTex.rune(i % 8), gx + Math.cos(ang) * rr, gy + 0.3 * S + bob, gz + Math.sin(ang) * rr, 0.3 * S, 0, gold,
                a * end * smooth(0.15 + i * 0.03, 0.4 + i * 0.03, t));
        }
        for (int i = 0; i < 6; i++) { // short glowing posts on the inner ring
            double ang = i * TAU / 6 + t * 0.5 - Math.PI / 2;
            double rr = R * 0.72 * appear;
            double x = gx + Math.cos(ang) * rr, z = gz + Math.sin(ang) * rr;
            double h = (0.5 + 0.5 * pulse) * S * smooth(0.3, 0.7, t);
            Gfx.line(x, gy, z, x, gy + h, z, 0.12 * S, arc, a * end * 0.5, 0);
            Gfx.line(x, gy, z, x, gy + h, z, 0.03 * S, 0xFFFFFF, a * end * 0.9, 0);
        }
        double topY = gy + Math.max(1.6, k.h()) * S + 0.9 * S;
        for (int i = 0; i < 8; i++) { // runes rising in a spiral to the upper circle
            double u = smooth(0.4 + i * 0.06, 1.5 + i * 0.06, t);
            if (u <= 0 || u >= 1) continue;
            double ang = i * TAU / 8 + u * 3;
            double rr = R * (0.9 - u * 0.6);
            sprite(KillTex.rune((i + 3) % 8), gx + Math.cos(ang) * rr, lerp(gy + 0.2, topY, u), gz + Math.sin(ang) * rr, 0.35 * S, 0, gold,
                a * Math.sin(u * Math.PI) * end);
        }
        double top = Math.max(0, easeOutBack(clamp01((t - 0.9) / 0.4)));
        if (top > 0) {
            flat(KillTex.CIRCLE, gx, topY, gz, R * 1.1 * top, -t * 1.1, Gfx.mix(gold, 0xFFFFFF, pulse * 0.6), a * end);
            sprite(KillTex.sprite(KillTex.DOT), gx, topY, gz, 1.4 * S * top, 0, gold, a * 0.3 * end);
        }
        if (t > 1.75) { // the pulse: a flash and a wave across the ground, then sparkles rising
            double s = t - 1.75;
            flat(KillTex.sprite(KillTex.RING), gx, gy + 0.04, gz, R * 2.4 * (1 + s * 1.4), 0, ring, a * (1 - smooth(0, 0.6, s)));
            sprite(KillTex.sprite(KillTex.DOT), gx, gy + 1.0 * S, gz, 4 * S, 0, arc, a * 0.6 * (1 - smooth(0, 0.4, s)));
            for (int i = 0; i < 30; i++) {
                double r1 = Fx.rand(sd, 100 + i), r2 = Fx.rand(sd, 140 + i);
                double ang = r1 * TAU, rr = Math.sqrt(r2) * R;
                double y = gy + 0.1 + s * (1.2 + r1 * 1.4) * S;
                sprite(KillTex.sprite(KillTex.SPARK), gx + Math.cos(ang) * rr, y, gz + Math.sin(ang) * rr, (0.08 + 0.08 * r2) * S, s * 3, Gfx.mix(arc, gold, r2),
                    a * (1 - smooth(0.4, 1.2, s)) * (0.6 + 0.4 * Math.sin(s * 15 + i)));
            }
        }
    }

    // =================================================================== HEARTS

    private void hearts(Kill k, double t, double S, double a) {
        int pink = col(0xFF4F7A), light = col(0xFFB3C6);
        long sd = k.seed();
        double cx = k.x(), cy = k.y() + k.h() * 0.6, cz = k.z();
        double burstT = 1.05;
        if (t < burstT) {
            double sc = Math.max(0, easeOutBack(clamp01(t / 0.35))) * (1 + 0.2 * bump(t, 0.55, 0.06) + 0.25 * bump(t, 0.85, 0.06));
            sc *= 1 - smooth(burstT - 0.08, burstT, t) * -0.3;
            sprite(KillTex.sprite(KillTex.DOT), cx, cy, cz, 1.6 * S * sc, 0, pink, a * 0.5);
            sprite(KillTex.sprite(KillTex.HEART), cx, cy, cz, 0.62 * S * sc, Math.sin(t * 3) * 0.08, pink, a);
            sprite(KillTex.sprite(KillTex.HEART), cx, cy + 0.03 * S, cz, 0.42 * S * sc, Math.sin(t * 3) * 0.08, light, a * 0.35);
            Vec3d[] ax = Fx.axes(cx, cy, cz);
            sprite(KillTex.sprite(KillTex.SPARK), cx - ax[0].x * 0.14 * S + ax[1].x * 0.1 * S, cy - ax[0].y * 0.14 * S + ax[1].y * 0.1 * S,
                cz - ax[0].z * 0.14 * S + ax[1].z * 0.1 * S, 0.16 * S * sc, t, 0xFFFFFF, a * 0.9);
            for (int i = 0; i < 8; i++) { // little hearts orbiting while it beats
                double ang = i * TAU / 8 + t * 2.5;
                sprite(KillTex.sprite(KillTex.HEART), cx + Math.cos(ang) * 0.75 * S, cy + Math.sin(t * 3 + i) * 0.15 * S, cz + Math.sin(ang) * 0.75 * S,
                    0.14 * S * sc, 0, light, a * 0.8);
            }
            return;
        }
        double s = t - burstT;
        sprite(KillTex.sprite(KillTex.DOT), cx, cy, cz, (1.5 + s * 5) * S, 0, pink, a * 0.7 * (1 - smooth(0, 0.3, s)));
        sprite(KillTex.sprite(KillTex.RING), cx, cy, cz, (0.4 + s * 5) * S, 0, light, a * (1 - smooth(0, 0.45, s)));
        for (int i = 0; i < 24; i++) {
            double r1 = Fx.rand(sd, i), r2 = Fx.rand(sd, i + 40), r3 = Fx.rand(sd, i + 80);
            double th = r1 * TAU, up = 0.2 + 0.8 * r2;
            double d = (1 - Math.exp(-3 * s)) * (1.0 + 1.0 * r3) * S;
            double x = cx + Math.cos(th) * d * (1 - up * 0.5) + Math.sin(s * 3 + i) * 0.12 * S;
            double y = cy + up * d * 0.6 + s * 0.8 * S;
            double z = cz + Math.sin(th) * d * (1 - up * 0.5);
            double fade = 1 - smooth(0.9, 1.6, s);
            double size = (0.14 + 0.12 * r3) * S * (0.9 + 0.1 * Math.sin(s * 8 + i));
            sprite(KillTex.sprite(KillTex.HEART), x, y, z, size, Math.sin(s * 3 + i) * 0.35, Gfx.mix(pink, light, r2 * 0.6), a * fade);
            if (s > 1.2 && s < 1.6) sprite(KillTex.sprite(KillTex.SPARK), x, y, z, size * 1.2, s * 5, 0xFFFFFF, a * (1 - (s - 1.2) / 0.4) * 0.8);
        }
    }

    // =================================================================== GRAVESTONE

    private void gravestone(Kill k, double t, double S, double a) {
        long sd = k.seed();
        double gx = k.x(), gy = k.y(), gz = k.z();
        double yaw = Math.atan2(Gfx.cx - gx, Gfx.cz - gz);
        double[][] b = basis(yaw, 0, 0);
        double[] right = b[0], fwd = b[2];
        double rise = easeOutCubic(clamp01((t - 0.1) / 0.6)), sink = Math.pow(clamp01((t - 2.95) / 0.75), 3);
        double W = 0.8 * S, H = W * KillTex.GRAVE[3] / KillTex.GRAVE[2], T = 0.2 * S;
        double off = -(1 - rise) * (H + 0.1) - sink * (H + 0.1);
        double shake = (1 - rise) * Math.sin(t * 70) * 0.04 * S + sink * Math.sin(t * 60) * 0.02 * S;
        double ox = gx + right[0] * shake, oy = gy + off, oz = gz + right[2] * shake;
        double fadeEnd = 1 - smooth(3.4, 3.8, t);
        // cracked ground and flying dirt
        flat(KillTex.sprite(KillTex.CRACK), gx, gy + 0.02, gz, 1.8 * S * smooth(0, 0.3, t), Fx.rand(sd, 1) * TAU, 0x1E140C, a * 0.85 * fadeEnd);
        flat(KillTex.sprite(KillTex.DOT), gx, gy + 0.015, gz, 1.6 * S, 0, 0x000000, a * 0.35 * smooth(0, 0.3, t) * fadeEnd);
        for (int i = 0; i < 20; i++) {
            if (t > 1.4) break;
            double r1 = Fx.rand(sd, 10 + i), r2 = Fx.rand(sd, 40 + i), r3 = Fx.rand(sd, 70 + i);
            double ang = r1 * TAU, sp = (1 + 2 * r2) * S;
            double[] p = fall(gx, gy + 0.1, gz, Math.cos(ang) * sp, (2.5 + 2.5 * r3) * S, Math.sin(ang) * sp, Math.max(0, t - 0.1), gy + 0.04, 15);
            double hs = (0.04 + 0.04 * r3) * S;
            box(p[0], p[1] + hs, p[2], hs, hs, hs, basis(r1 * 6 + t * 5, r2 * 6 + t * 4, 0), i % 3 == 0 ? 0x5E8F3A : 0x6B4A2F, a * (1 - smooth(0.9, 1.4, t)));
        }
        if (rise > 0.001 && sink < 0.999) {
            // the stone: textured front and back, shaded sides following the arched outline
            double archR = W / 2, archCy = H - archR;
            List<double[]> outline = new ArrayList<>();
            outline.add(new double[]{W / 2, 0});
            outline.add(new double[]{W / 2, archCy});
            for (int i = 1; i < 12; i++) {
                double an = i * Math.PI / 12;
                outline.add(new double[]{Math.cos(an) * archR, archCy + Math.sin(an) * archR});
            }
            outline.add(new double[]{-W / 2, archCy});
            outline.add(new double[]{-W / 2, 0});
            for (int i = 0; i < outline.size() - 1; i++) {
                double[] p = outline.get(i), q = outline.get(i + 1);
                double[] pf = stonePt(ox, oy, oz, right, fwd, p, T / 2), qf = stonePt(ox, oy, oz, right, fwd, q, T / 2);
                double[] pb = stonePt(ox, oy, oz, right, fwd, p, -T / 2), qb = stonePt(ox, oy, oz, right, fwd, q, -T / 2);
                double nx = q[1] - p[1], ny = -(q[0] - p[0]);
                double[] nrm = norm(new double[]{right[0] * nx, ny, right[2] * nx});
                int c = Gfx.argb(Gfx.mix(0x3A3A3E, 0x8E8E94, shade(nrm)), a * fadeEnd);
                Gfx.quad(pf[0], pf[1], pf[2], c, qf[0], qf[1], qf[2], c, qb[0], qb[1], qb[2], c, pb[0], pb[1], pb[2], c);
            }
            float[] uv = KillTex.uv(KillTex.GRAVE);
            int lit = Gfx.mix(0, 0xFFFFFF, 0.75 + 0.25 * shade(fwd));
            double[] tl = stonePt(ox, oy, oz, right, fwd, new double[]{-W / 2, H}, T / 2), tr = stonePt(ox, oy, oz, right, fwd, new double[]{W / 2, H}, T / 2);
            double[] br = stonePt(ox, oy, oz, right, fwd, new double[]{W / 2, 0}, T / 2), bl = stonePt(ox, oy, oz, right, fwd, new double[]{-W / 2, 0}, T / 2);
            texQuad(uv[0], uv[1], uv[2], uv[3], tl, tr, br, bl, lit, a * fadeEnd, 0xFFFFFF);
            double[] tlb = stonePt(ox, oy, oz, right, fwd, new double[]{W / 2, H}, -T / 2), trb = stonePt(ox, oy, oz, right, fwd, new double[]{-W / 2, H}, -T / 2);
            double[] brb = stonePt(ox, oy, oz, right, fwd, new double[]{-W / 2, 0}, -T / 2), blb = stonePt(ox, oy, oz, right, fwd, new double[]{W / 2, 0}, -T / 2);
            texQuad(uv[0], uv[1], uv[2], uv[3], tlb, trb, brb, blb, 0x9A9A9A, a * fadeEnd, 0xFFFFFF);
            // two candles in front
            double candle = Math.max(0, easeOutBack(clamp01((t - 0.65) / 0.3))) * (1 - sink);
            if (candle > 0.01) {
                for (int s = -1; s <= 1; s += 2) {
                    double cxp = gx + right[0] * s * W * 0.75 + fwd[0] * T * 1.6, czp = gz + right[2] * s * W * 0.75 + fwd[2] * T * 1.6;
                    double ch = 0.22 * S * candle * (s < 0 ? 1 : 0.8);
                    box(cxp, gy + ch / 2, czp, 0.045 * S, ch / 2, 0.045 * S, b, 0xEFE6D2, a * fadeEnd);
                    double fl = 1 + 0.15 * Math.sin(t * 24 + s * 2) + 0.1 * Math.sin(t * 37 + s);
                    upright(KillTex.sprite(KillTex.FLAME), cxp, gy + ch, czp, 0.08 * S, 0.17 * S * fl * candle, 0xFFB347, a * fadeEnd);
                    upright(KillTex.sprite(KillTex.FLAME), cxp, gy + ch, czp, 0.04 * S, 0.1 * S * fl * candle, 0xFFF4C8, a * fadeEnd);
                    sprite(KillTex.sprite(KillTex.DOT), cxp, gy + ch + 0.08 * S, czp, 0.6 * S, 0, 0xFF9A3A, a * 0.3 * fadeEnd * fl);
                }
            }
        }
        for (int i = 0; i < 9; i++) { // graveyard mist
            double r1 = Fx.rand(sd, 100 + i), r2 = Fx.rand(sd, 120 + i);
            double ang = r1 * TAU + t * 0.2;
            double rr = (0.6 + r2 * 1.2) * S;
            double fade = smooth(0.4, 1.2, t) * (1 - smooth(3.0, 3.8, t));
            sprite(KillTex.sprite(KillTex.SMOKE), gx + Math.cos(ang) * rr, gy + 0.2 * S, gz + Math.sin(ang) * rr, (1.0 + r1 * 0.5) * S, r2 * 6 + t * 0.2, 0x9FB3C0, a * 0.25 * fade);
        }
        if (sink > 0 && sink < 1) { // dust as it sinks
            for (int i = 0; i < 6; i++) {
                double ang = i * TAU / 6;
                sprite(KillTex.sprite(KillTex.SMOKE), gx + Math.cos(ang) * 0.5 * S, gy + 0.2 * S, gz + Math.sin(ang) * 0.5 * S, 0.6 * S * (1 + sink), i, 0x8A7A66, a * 0.4 * (1 - sink));
            }
        }
    }

    private static double[] stonePt(double ox, double oy, double oz, double[] right, double[] fwd, double[] p, double depth) {
        return new double[]{ox + right[0] * p[0] + fwd[0] * depth, oy + p[1], oz + right[2] * p[0] + fwd[2] * depth};
    }

    // =================================================================== drawing helpers

    /** Camera-facing textured sprite (region of the atlas), rotated by rot; falls back to a soft disc. */
    private void sprite(int[] region, double x, double y, double z, double size, double rot, int rgb, double a) {
        if (a < 0.008 || size <= 0) return;
        Vec3d[] ax = Fx.axes(x, y, z);
        if (!tex) {
            Fx.disc(x, y, z, ax[0], ax[1], size * 0.5, rgb, a * 0.6, 12);
            return;
        }
        double c = Math.cos(rot), s = Math.sin(rot), h = size * 0.5;
        double[] r = {(ax[0].x * c + ax[1].x * s) * h, (ax[0].y * c + ax[1].y * s) * h, (ax[0].z * c + ax[1].z * s) * h};
        double[] u = {(-ax[0].x * s + ax[1].x * c) * h, (-ax[0].y * s + ax[1].y * c) * h, (-ax[0].z * s + ax[1].z * c) * h};
        float[] uv = KillTex.uv(region);
        int col = Gfx.argb(rgb, a);
        Gfx.quadTex(KillTex.ID,
            x - r[0] + u[0], y - r[1] + u[1], z - r[2] + u[2], uv[0], uv[1], col,
            x + r[0] + u[0], y + r[1] + u[1], z + r[2] + u[2], uv[2], uv[1], col,
            x + r[0] - u[0], y + r[1] - u[1], z + r[2] - u[2], uv[2], uv[3], col,
            x - r[0] - u[0], y - r[1] - u[1], z - r[2] - u[2], uv[0], uv[3], col);
    }

    /** Sprite standing upright (turns only around the vertical): flames. (x, y, z) = bottom centre. */
    private void upright(int[] region, double x, double y, double z, double w, double h, int rgb, double a) {
        if (a < 0.008 || h <= 0) return;
        double dx = Gfx.cx - x, dz = Gfx.cz - z, l = Math.hypot(dx, dz);
        double rx = l > 1e-4 ? -dz / l : 1, rz = l > 1e-4 ? dx / l : 0;
        double hw = w * 0.5;
        if (!tex) {
            Gfx.line(x, y, z, x, y + h, z, hw, rgb, a * 0.8, 0);
            return;
        }
        float[] uv = KillTex.uv(region);
        int col = Gfx.argb(rgb, a);
        Gfx.quadTex(KillTex.ID,
            x - rx * hw, y + h, z - rz * hw, uv[0], uv[1], col,
            x + rx * hw, y + h, z + rz * hw, uv[2], uv[1], col,
            x + rx * hw, y, z + rz * hw, uv[2], uv[3], col,
            x - rx * hw, y, z - rz * hw, uv[0], uv[3], col);
    }

    /** Flat decal on a horizontal plane at height y; size = diameter. */
    private void flat(int[] region, double x, double y, double z, double size, double rot, int rgb, double a) {
        if (a < 0.008 || size <= 0) return;
        double h = size * 0.5, c = Math.cos(rot) * h, s = Math.sin(rot) * h;
        if (!tex) {
            Fx.disc(x, y, z, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), h, rgb, a * 0.5, 20);
            return;
        }
        float[] uv = KillTex.uv(region);
        int col = Gfx.argb(rgb, a);
        Gfx.quadTex(KillTex.ID,
            x - c - s, y, z - s + c, uv[0], uv[1], col,
            x + c - s, y, z + s + c, uv[2], uv[1], col,
            x + c + s, y, z + s - c, uv[2], uv[3], col,
            x - c + s, y, z - s - c, uv[0], uv[3], col);
    }

    /** A playing card at (x, y, z): shows the face from the front and the back from behind. */
    private void card(int face, double x, double y, double z, double yaw, double pitch, double roll, double scale, double a, int backTint) {
        if (a < 0.008 || scale <= 0) return;
        double[][] b = basis(yaw, pitch, roll);
        double hw = 0.21 * scale, hh = 0.294 * scale;
        boolean front = dot(b[2], Gfx.cx - x, Gfx.cy - y, Gfx.cz - z) > 0;
        double light = 0.72 + 0.28 * Math.abs(dot(b[2], LIGHT[0], LIGHT[1], LIGHT[2]));
        int c = Gfx.mix(0, front ? 0xFFFFFF : backTint, light);
        if (!tex) {
            int cc = Gfx.argb(front ? Gfx.mix(0, 0xF4F0E8, light) : c, a);
            double[] r = b[0], u = b[1];
            Gfx.quad(x - r[0] * hw + u[0] * hh, y - r[1] * hw + u[1] * hh, z - r[2] * hw + u[2] * hh, cc,
                x + r[0] * hw + u[0] * hh, y + r[1] * hw + u[1] * hh, z + r[2] * hw + u[2] * hh, cc,
                x + r[0] * hw - u[0] * hh, y + r[1] * hw - u[1] * hh, z + r[2] * hw - u[2] * hh, cc,
                x - r[0] * hw - u[0] * hh, y - r[1] * hw - u[1] * hh, z - r[2] * hw - u[2] * hh, cc);
            return;
        }
        float[] uv = KillTex.uv(KillTex.card(front ? face : 6));
        if (front) {
            plane(x, y, z, b[0], b[1], hw, hh, uv[0], uv[1], uv[2], uv[3], c, a);
        } else {
            plane(x, y, z, b[0], b[1], hw, hh, uv[2], uv[1], uv[0], uv[3], c, a); // mirrored so the back reads correctly
        }
    }

    /** Textured rectangle centred on (x, y, z) with half sizes along r and u. */
    private void plane(double x, double y, double z, double[] r, double[] u, double hw, double hh, float u0, float v0, float u1, float v1, int rgb, double a) {
        int c = Gfx.argb(rgb, a);
        Gfx.quadTex(KillTex.ID,
            x - r[0] * hw + u[0] * hh, y - r[1] * hw + u[1] * hh, z - r[2] * hw + u[2] * hh, u0, v0, c,
            x + r[0] * hw + u[0] * hh, y + r[1] * hw + u[1] * hh, z + r[2] * hw + u[2] * hh, u1, v0, c,
            x + r[0] * hw - u[0] * hh, y + r[1] * hw - u[1] * hh, z + r[2] * hw - u[2] * hh, u1, v1, c,
            x - r[0] * hw - u[0] * hh, y - r[1] * hw - u[1] * hh, z - r[2] * hw - u[2] * hh, u0, v1, c);
    }

    private void texQuad(float u0, float v0, float u1, float v1, double[] tl, double[] tr, double[] br, double[] bl, int rgb, double a, int fallback) {
        int c = Gfx.argb(rgb, a);
        if (!tex) {
            int f = Gfx.argb(Gfx.mix(0, 0x8A8A90, 1), a);
            Gfx.quad(tl[0], tl[1], tl[2], f, tr[0], tr[1], tr[2], f, br[0], br[1], br[2], f, bl[0], bl[1], bl[2], f);
            return;
        }
        Gfx.quadTex(KillTex.ID, tl[0], tl[1], tl[2], u0, v0, c, tr[0], tr[1], tr[2], u1, v0, c, br[0], br[1], br[2], u1, v1, c, bl[0], bl[1], bl[2], u0, v1, c);
    }

    /** Solid filled circle facing the camera (the black hole core). */
    private static void fan(double x, double y, double z, Vec3d r, Vec3d u, double rad, int rgb, double a, int seg) {
        int c = Gfx.argb(rgb, a), e = Gfx.argb(rgb, a * 0.85);
        for (int j = 0; j < seg; j++) {
            double a0 = TAU * j / seg, a1 = TAU * (j + 1) / seg;
            double c0 = Math.cos(a0) * rad, s0 = Math.sin(a0) * rad, c1 = Math.cos(a1) * rad, s1 = Math.sin(a1) * rad;
            Gfx.quad(x, y, z, c, x + r.x * c0 + u.x * s0, y + r.y * c0 + u.y * s0, z + r.z * c0 + u.z * s0, e,
                x + r.x * c1 + u.x * s1, y + r.y * c1 + u.y * s1, z + r.z * c1 + u.z * s1, e, x, y, z, c);
        }
    }

    /** A shaded box centred on (x, y, z) with half sizes along the basis axes. */
    private static void box(double x, double y, double z, double hx, double hy, double hz, double[][] b, int rgb, double a) {
        if (a < 0.01) return;
        double[][] ax = {b[0], b[1], b[2]};
        double[] hs = {hx, hy, hz};
        for (int f = 0; f < 3; f++) {
            for (int sgn = -1; sgn <= 1; sgn += 2) {
                double[] n = {ax[f][0] * sgn, ax[f][1] * sgn, ax[f][2] * sgn};
                double[] cen = {x + n[0] * hs[f], y + n[1] * hs[f], z + n[2] * hs[f]};
                double[] p = ax[(f + 1) % 3], q = ax[(f + 2) % 3];
                double hp = hs[(f + 1) % 3], hq = hs[(f + 2) % 3];
                int c = Gfx.argb(Gfx.mix(0, rgb, 0.55 + 0.45 * shade(n)), a);
                Gfx.quad(cen[0] - p[0] * hp - q[0] * hq, cen[1] - p[1] * hp - q[1] * hq, cen[2] - p[2] * hp - q[2] * hq, c,
                    cen[0] + p[0] * hp - q[0] * hq, cen[1] + p[1] * hp - q[1] * hq, cen[2] + p[2] * hp - q[2] * hq, c,
                    cen[0] + p[0] * hp + q[0] * hq, cen[1] + p[1] * hp + q[1] * hq, cen[2] + p[2] * hp + q[2] * hq, c,
                    cen[0] - p[0] * hp + q[0] * hq, cen[1] - p[1] * hp + q[1] * hq, cen[2] - p[2] * hp + q[2] * hq, c);
            }
        }
    }

    /** Position after s seconds of flight with gravity g, landing on the ground (one small bounce, then sliding to a stop). */
    private static double[] fall(double x, double y, double z, double vx, double vy, double vz, double s, double ground, double g) {
        double dt = 1 / 60.0;
        int steps = (int) Math.min(240, s / dt);
        int bounces = 0;
        for (int i = 0; i < steps; i++) {
            vy -= g * dt;
            x += vx * dt;
            y += vy * dt;
            z += vz * dt;
            if (y < ground) {
                y = ground;
                if (bounces++ < 1 && vy < -1) {
                    vy = -vy * 0.3;
                } else {
                    vy = 0;
                }
                vx *= 0.55;
                vz *= 0.55;
            }
        }
        return new double[]{x, Math.max(y, ground), z};
    }

    /** Light from above: 0 (facing away) .. 1 (facing the light), two-sided. */
    private static double shade(double[] n) {
        return 0.35 + 0.65 * Math.abs(dot(n, LIGHT[0], LIGHT[1], LIGHT[2]));
    }

    /** Right, up and normal of something turned by roll (around its normal), pitch, then yaw. */
    private static double[][] basis(double yaw, double pitch, double roll) {
        double[][] v = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
        double cr = Math.cos(roll), sr = Math.sin(roll), cp = Math.cos(pitch), sp = Math.sin(pitch), cy = Math.cos(yaw), sy = Math.sin(yaw);
        for (double[] p : v) {
            double x = p[0] * cr - p[1] * sr, y = p[0] * sr + p[1] * cr, z = p[2];
            double y2 = y * cp - z * sp, z2 = y * sp + z * cp;
            p[0] = x * cy + z2 * sy;
            p[1] = y2;
            p[2] = -x * sy + z2 * cy;
        }
        return v;
    }

    /** Rodrigues rotation of v around a unit axis. */
    private static double[] rotate(double[] v, double[] k, double ang) {
        double c = Math.cos(ang), s = Math.sin(ang);
        double[] kxv = cross(k, v);
        double kd = k[0] * v[0] + k[1] * v[1] + k[2] * v[2];
        return new double[]{v[0] * c + kxv[0] * s + k[0] * kd * (1 - c), v[1] * c + kxv[1] * s + k[1] * kd * (1 - c), v[2] * c + kxv[2] * s + k[2] * kd * (1 - c)};
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static double[] norm(double[] v) {
        double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return l < 1e-9 ? new double[]{0, 1, 0} : new double[]{v[0] / l, v[1] / l, v[2] / l};
    }

    private static double[] sub(double[] a, double[] b) {
        return new double[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    private static double[] add(double[] a, double[] b) {
        return new double[]{a[0] + b[0], a[1] + b[1], a[2] + b[2]};
    }

    private static double dot(double[] a, double x, double y, double z) {
        return a[0] * x + a[1] * y + a[2] * z;
    }

    private static double dist2(double[] a, double[] b) {
        double dx = a[0] - b[0], dy = a[1] - b[1], dz = a[2] - b[2];
        return dx * dx + dy * dy + dz * dz;
    }

    private static double smooth(double e0, double e1, double v) {
        double t = Math.max(0, Math.min(1, (v - e0) / (e1 - e0)));
        return t * t * (3 - 2 * t);
    }

    private static double clamp01(double v) {
        return Math.max(0, Math.min(1, v));
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static float lerpF(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static double easeOutCubic(double x) {
        double u = 1 - clamp01(x);
        return 1 - u * u * u;
    }

    private static double easeOutBack(double x) {
        double c1 = 1.70158, c3 = c1 + 1, u = clamp01(x) - 1;
        return 1 + c3 * u * u * u + c1 * u * u;
    }

    /** A short smooth pulse centred at c, width w. */
    private static double bump(double t, double c, double w) {
        double d = (t - c) / w;
        return Math.exp(-d * d);
    }
}
