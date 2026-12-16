package com.blacklist.render.vamp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

/** Registry of all visuals plus the shared helpers they use. Vamp's menu, saving and keybinds handle the rest. */
public final class Modules {
    public static final List<VisualModule> ALL = new ArrayList<>();

    public static String lastError = "none";

    static {
        ALL.add(new MistModule());
        ALL.add(new Shockwave());
        ALL.add(new FirefliesModule());
        ALL.add(new FireflySwarmModule());
        ALL.add(new CyberModule());
        ALL.add(new WingsModule());
        ALL.add(new ChinaHatModule());
        ALL.add(new HaloModule());
        ALL.add(new ShieldModule());
        ALL.add(new ConstellationModule());
        ALL.add(new AuroraModule());
        ALL.add(new PetalsModule());
        ALL.add(new LanternsModule());
        ALL.add(new StardustModule());
        ALL.add(new GridModule());
        ALL.add(new Energy());
        ALL.add(new BlockOverlay());
        ALL.add(new TargetModule());
        ALL.add(new HitParticlesModule());
        ALL.add(new KillEffectsModule());
        ALL.add(new TrailsModule());
        ALL.add(new FootstepsModule());
    }

    private Modules() {}

    /** True while Block Overlay is on and set to replace vanilla's outline. */
    public static boolean hideVanillaOutline() {
        for (VisualModule m : ALL) {
            if (m instanceof BlockOverlay && m.isActive() && m.b("Hide Vanilla")) return true;
        }
        return false;
    }

    // ------------------------------------------------------------ smooth body rotation

    // body yaw of every player at the last two ticks, so wings and reflections turn smoothly between ticks
    private static final Map<Integer, float[]> YAWS = new HashMap<>();
    private static long yawTick = Long.MIN_VALUE;

    static void resetTracking() { YAWS.clear(); yawTick=Long.MIN_VALUE; }

    static void trackYaws(ClientWorld level) {
        long now = level.getTime();
        if (now == yawTick) return;
        yawTick = now;
        Map<Integer, float[]> next = new HashMap<>();
        for (AbstractClientPlayerEntity p : level.getPlayers()) {
            float[] old = YAWS.get(p.getId());
            float cur = p.getBodyYaw();
            next.put(p.getId(), new float[]{old == null ? cur : old[1], cur});
        }
        YAWS.clear();
        YAWS.putAll(next);
    }

    /** Height of the ground surface at a column (top of the highest solid block), or NaN over water / unloaded chunks. */
    static double groundY(ClientWorld level, BlockPos.Mutable pos, int x, int z) {
        if (!level.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) return Double.NaN;
        int h = level.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z);
        pos.set(x, h - 1, z);
        if (!level.getFluidState(pos).isEmpty()) return Double.NaN;
        VoxelShape sh = level.getBlockState(pos).getCollisionShape(level, pos);
        if (sh.isEmpty()) return h;
        return (h - 1) + sh.getMax(Direction.Axis.Y);
    }

    /** Body yaw (degrees) interpolated between the last two ticks. */
    static float bodyYaw(LivingEntity e, float pt) {
        if (preview) return previewYaw;
        float[] y = YAWS.get(e.getId());
        if (y == null) return e.getBodyYaw();
        return y[0] + MathHelper.wrapDegrees(y[1] - y[0]) * pt;
    }

    // ------------------------------------------------------------ helpers

    private static double rand(long seed, int k) {
        long z = seed + (k + 1) * 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z ^= z >>> 31;
        return (z >>> 11) * (1.0 / (1L << 53));
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }

    /** A moving point: writes the position at time `time` into out[0..2]. */
    interface PathFn {
        void at(double time, double[] out);
    }

    interface PlayerFn {
        void run(AbstractClientPlayerEntity p, double footX, double footY, double footZ);
    }

    /** Menu preview: visuals draw only around your player, standing at 0, 0, 0 and facing previewYaw. */
    static boolean preview;
    static float previewYaw;

    static void eachPlayer(ClientWorld level, ClientPlayerEntity me, float pt, boolean self, boolean others, PlayerFn fn) {
        if (preview) {
            fn.run(me, 0, 0, 0);
            return;
        }
        for (AbstractClientPlayerEntity p : level.getPlayers()) {
            boolean isMe = p == me;
            if (isMe && !self) continue;
            if (!isMe && (!others || p.isInvisible() || p.squaredDistanceTo(me) > 48 * 48)) continue;
            Vec3d eye = p.getCameraPosVec(pt);
            fn.run(p, eye.x, eye.y - p.getStandingEyeHeight(), eye.z);
        }
    }

/** A glowing comet: bright head at time t, tail fading out over `length` seconds. */
    static void streak(PathFn path, double t, double length, int samples, double hw, int rgb, double alpha) {
        if (alpha < 0.01) return;
        double[] a = new double[3], b = new double[3];
        path.at(t, a);
        double hx = a[0], hy = a[1], hz = a[2];
        for (int k = 1; k <= samples; k++) {
            path.at(t - length * k / samples, b);
            double f0 = Math.pow(1.0 - (k - 1.0) / samples, 2), f1 = Math.pow(1.0 - (double) k / samples, 2);
            double w = hw * (1 - 0.6 * k / samples);
            Gfx.line(a[0], a[1], a[2], b[0], b[1], b[2], w, rgb, alpha * f0, alpha * f1);
            Gfx.line(a[0], a[1], a[2], b[0], b[1], b[2], w * 3.4, rgb, alpha * f0 * 0.2, alpha * f1 * 0.2);
            double[] tmp = a; a = b; b = tmp;
        }
        // bright spark on the head
        path.at(t - length * 0.05, b);
        Gfx.line(hx, hy, hz, b[0], b[1], b[2], hw * 2.2, Gfx.mix(rgb, 0xFFFFFF, 0.7), alpha, alpha * 0.3);
    }

    /** Flat soft line lying on the ground. */
    private static void gline(double y, double x1, double z1, double x2, double z2, double hw, int rgb, double a1, double a2) {
        double dx = x2 - x1, dz = z2 - z1, len = Math.hypot(dx, dz);
        if (len < 1e-6) return;
        double nx = -dz / len * hw, nz = dx / len * hw;
        int c1 = Gfx.argb(rgb, a1), c2 = Gfx.argb(rgb, a2), e1 = Gfx.argb(rgb, 0), e2 = Gfx.argb(rgb, 0);
        Gfx.quad(x1 - nx, y, z1 - nz, e1, x1, y, z1, c1, x2, y, z2, c2, x2 - nx, y, z2 - nz, e2);
        Gfx.quad(x1, y, z1, c1, x1 + nx, y, z1 + nz, e1, x2 + nx, y, z2 + nz, e2, x2, y, z2, c2);
    }

    // --------------------------------------------------------------- modules

    /** Ripple across the ground on jump / landing. Smooth, or block by block (optionally rising). */
    static class Shockwave extends VisualModule {
        private static class Wave {
            final double x, y, z;
            final long start = System.currentTimeMillis();
            Wave(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
        }

        private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        private final List<Wave> waves = new ArrayList<>();
        private double lastVy = 0;

        @Override public void reset() { waves.clear();lastVy=0; }

        Shockwave() {
            super("Shockwave", "Ground ripple when you jump or land.");
            bool("On Jump", true);
            bool("On Landing", true);
            bool("Blocky", false);   // OFF = smooth round wave, ON = whole blocks light up and fade
            bool("Rise", true);      // Blocky only: blocks lift up as the wave passes, then sink back
            settings.get("Rise").requires = "Blocky";
            num("Block Lift", 0.2, 0.05, 0.5, 0.05); // Blocky + Rise only
            settings.get("Block Lift").requires = "Rise";
            num("Radius", 14, 4, 40, 1);
            num("Speed", 0.7, 0.2, 2, 0.05);
            num("Width", 3, 1, 8, 0.5);
            num("Height", 0.25, 0, 1, 0.05);
            num("Opacity", 0.75, 0.1, 1, 0.05);
            color(170, 60, 255);
        }

        @Override
        public void tick(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p) {
            double vy = p.getVelocity().y;
            if (b("On Jump") && vy > 0.25 && lastVy < 0.1) {
                waves.add(new Wave(p.getX(), p.getY(), p.getZ()));
            }
            if (b("On Landing") && lastVy < -0.5 && vy > -0.2) {
                waves.add(new Wave(p.getX(), p.getY(), p.getZ()));
            }
            lastVy = vy;
            while (waves.size() > 6) waves.remove(0);
        }

        private static double profile(double dd, double width) {
            if (dd > 0) return Math.exp(-Math.pow(dd / 0.7, 2));
            return Math.exp(-Math.pow(-dd / width, 2) * 2.0);
        }

        @Override
        public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
            long now = System.currentTimeMillis();
            boolean blocky = b("Blocky");
            double maxLift = (blocky && b("Rise")) ? v("Block Lift") : 0;
            double maxR = v("Radius"), speed = v("Speed"), width = v("Width");
            double hgt = v("Height"), op = v("Opacity");
            BlockPos.Mutable pos = new BlockPos.Mutable();
            Iterator<Wave> it = waves.iterator();
            while (it.hasNext()) {
                Wave w = it.next();
                double r = (now - w.start) / 50.0 * speed;
                if (r > maxR + width) { it.remove(); continue; }
                double fade = Math.pow(Math.max(0, 1 - r / maxR), 1.1);
                int reach = (int) Math.ceil(r + 2);
                int cx = (int) Math.floor(w.x), cz = (int) Math.floor(w.z), cy = (int) Math.floor(w.y + 0.01);
                for (int dx = -reach; dx <= reach; dx++) {
                    for (int dz = -reach; dz <= reach; dz++) {
                        int bx = cx + dx, bz = cz + dz;
                        double d = Math.hypot(bx + 0.5 - w.x, bz + 0.5 - w.z);
                        double dd = d - r;
                        if (dd > 1.6 || dd < -(width * 2.2 + 1)) continue;
                        double top = findTop(level, pos, bx, cy, bz);
                        if (Double.isNaN(top)) continue;

                        if (blocky) {
                            double pr = profile(dd, width) * fade;
                            if (pr < 0.03) continue;
                            double lift = maxLift * Math.min(1, pr);
                            int c = Gfx.argb(Gfx.mix(rgb(r / maxR * 0.4), 0xFFFFFF, 0.35 * pr), op * Math.min(1, pr * 1.15) * 0.9);
                            // top height of the 4 neighbours (including their own lift), so side faces
                            // are only drawn where this block sticks out above them: no overlaps, no gaps
                            double[] nt = new double[4];
                            for (int k = 0; k < 4; k++) {
                                int nx = bx + DIRS[k][0], nz = bz + DIRS[k][1];
                                double ntop = findTop(level, pos, nx, cy, nz);
                                if (!Double.isNaN(ntop) && maxLift > 0) {
                                    double npr = profile(Math.hypot(nx + 0.5 - w.x, nz + 0.5 - w.z) - r, width) * fade;
                                    ntop += maxLift * Math.min(1, npr);
                                }
                                nt[k] = ntop;
                            }
                            tintBlock(bx, bz, top, lift, c, nt);
                            continue;
                        }

                        double[] px = {bx, bx, bx + 1, bx + 1};
                        double[] pz = {bz, bz + 1, bz + 1, bz};
                        double[] ys = new double[4];
                        int[] cs = new int[4];
                        double maxP = 0;
                        for (int k = 0; k < 4; k++) {
                            double pr = profile(Math.hypot(px[k] - w.x, pz[k] - w.z) - r, width) * fade;
                            maxP = Math.max(maxP, pr);
                            ys[k] = top + 0.02 + hgt * pr;
                            cs[k] = Gfx.argb(Gfx.mix(rgb(r / maxR * 0.4), 0xFFFFFF, 0.55 * pr), op * pr);
                        }
                        if (maxP < 0.01) continue;
                        Gfx.quad(px[0], ys[0], pz[0], cs[0], px[1], ys[1], pz[1], cs[1],
                                 px[2], ys[2], pz[2], cs[2], px[3], ys[3], pz[3], cs[3]);
                    }
                }
            }
        }

        /**
         * Colours a whole block: raised top face plus side faces. A side face only covers the part
         * above the neighbouring block's (lifted) top, so rising blocks form clean steps.
         */
        private static void tintBlock(int bx, int bz, double top, double lift, int c, double[] nt) {
            double e = 0.004;
            int yb = (int) Math.floor(top - 1e-6);
            double x0 = bx - e, x1 = bx + 1 + e, z0 = bz - e, z1 = bz + 1 + e;
            double y0 = yb - e;
            double yTop = top + lift;
            double y1 = yTop + e;
            Gfx.quad(x0, y1, z0, c, x1, y1, z0, c, x1, y1, z1, c, x0, y1, z1, c);
            int cs = (((int) ((c >>> 24) * 0.9)) << 24) | (c & 0xFFFFFF);
            for (int k = 0; k < 4; k++) {
                double from = Double.isNaN(nt[k]) ? y0 : Math.max(y0, nt[k]);
                if (yTop - from < 0.01) continue; // neighbour is as high or higher: face is hidden
                if (k == 0) Gfx.quad(x1, from, z0, cs, x1, from, z1, cs, x1, y1, z1, cs, x1, y1, z0, cs);
                else if (k == 1) Gfx.quad(x0, from, z0, cs, x0, from, z1, cs, x0, y1, z1, cs, x0, y1, z0, cs);
                else if (k == 2) Gfx.quad(x0, from, z1, cs, x1, from, z1, cs, x1, y1, z1, cs, x0, y1, z1, cs);
                else Gfx.quad(x0, from, z0, cs, x1, from, z0, cs, x1, y1, z0, cs, x0, y1, z0, cs);
            }
        }

        private static double findTop(ClientWorld level, BlockPos.Mutable pos, int x, int startY, int z) {
            for (int y = startY + 1; y >= startY - 3; y--) {
                pos.set(x, y, z);
                VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
                if (shape.isEmpty()) continue;
                return y + shape.getMax(Direction.Axis.Y);
            }
            return Double.NaN;
        }
    }

    /** Vertical streaks of light rising off a player, like a power-up aura. */
    static class Energy extends VisualModule {
        Energy() {
            super("Energy", "Light streaks rising off your body.");
            bool("Self", true);
            bool("Others", true);
            num("Radius", 0.8, 0.3, 2.5, 0.1);
            num("Count", 18, 4, 50, 1);
            num("Speed", 1.0, 0.3, 3, 0.1);
            num("Height", 2.6, 0.8, 5, 0.1);
            num("Length", 0.9, 0.2, 2.5, 0.1);
            num("Width", 0.03, 0.01, 0.1, 0.005);
            color(120, 255, 160);
        }

        @Override
        public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity me, float pt, double t) {
            int n = (int) v("Count");
            double R = v("Radius"), sp = v("Speed"), H = v("Height"), len = v("Length"), hw = v("Width");
            eachPlayer(level, me, pt, b("Self"), b("Others"), (p, fx, fy, fz) -> {
                for (int i = 0; i < n; i++) {
                    long seed = i * 104729L + 7;
                    double ang = Math.PI * 2 * i / n + rand(seed, 0) * 0.6;
                    double r = R * (0.7 + rand(seed, 1) * 0.6);
                    double speed = sp * (0.5 + rand(seed, 2));
                    double u = frac(t * speed * 0.35 + rand(seed, 3));
                    double head = u * H;
                    double tail = Math.max(0, head - len * (0.5 + rand(seed, 4)));
                    double env = Math.pow(Math.sin(u * Math.PI), 0.7);
                    double x = fx + Math.cos(ang) * r, z = fz + Math.sin(ang) * r;
                    int rgb = rgb(rand(seed, 5) * 0.4);
                    Gfx.line(x, fy + tail, z, x, fy + head, z, hw, rgb, 0, 0.95 * env);
                    Gfx.line(x, fy + tail, z, x, fy + head, z, hw * 3.4, rgb, 0, 0.2 * env);
                }
            });
        }
    }

    /** Custom coloured highlight on the block you look at, with glow, sliding smoothly between blocks. */
    static class BlockOverlay extends VisualModule {
        private final double[] cur = new double[6]; // minX, minY, minZ, maxX, maxY, maxZ (animated)
        private boolean have = false;
        private double alpha = 0;
        private long last = System.nanoTime();

        BlockOverlay() {
            super("Block Overlay", "Coloured glowing highlight on the block you look at.");
            num("Fill", 0.25, 0, 0.8, 0.05);
            num("Outline", 0.012, 0.004, 0.04, 0.002);
            num("Glow", 0.6, 0, 1, 0.05);
            num("Glow Spread", 0.04, 0.01, 0.4, 0.01);
            num("Smooth", 12, 2, 40, 1);
            bool("Pulse", true);
            bool("Hide Vanilla", true); // hide MinecraftClient's own black block outline while this is on
            bool("Patterns", false);
            mode("Pattern", 0, "Shattered", "Scales", "Hex Shield", "Circuit", "Galaxy", "Hologram", "Molten");
            req("Pattern", "Patterns");
            num("Pattern Scale", 3, 1, 6, 1);
            req("Pattern Scale", "Patterns");
            num("Pattern Opacity", 0.85, 0.1, 1.0, 0.05);
            req("Pattern Opacity", "Patterns");
            num("Pattern Brightness", 0.6, 0.0, 1.0, 0.05);
            req("Pattern Brightness", "Patterns");
            color(120, 90, 255);
        }

        @Override
        public void render(MinecraftClient mc, ClientWorld level, ClientPlayerEntity p, float pt, double t) {
            long n = System.nanoTime();
            double dt = Math.min(0.1, (n - last) / 1e9);
            last = n;

            double[] tgt = null;
            HitResult hr = mc.crosshairTarget;
            if (hr != null && hr.getType() == HitResult.Type.BLOCK && hr instanceof BlockHitResult bhr) {
                BlockPos bp = bhr.getBlockPos();
                VoxelShape shape = level.getBlockState(bp).getOutlineShape(level, bp);
                Box bb = shape.isEmpty() ? new Box(0, 0, 0, 1, 1, 1) : shape.getBoundingBox();
                tgt = new double[]{bp.getX() + bb.minX, bp.getY() + bb.minY, bp.getZ() + bb.minZ,
                        bp.getX() + bb.maxX, bp.getY() + bb.maxY, bp.getZ() + bb.maxZ};
            }

            if (tgt != null) {
                if (!have || alpha < 0.03) {
                    System.arraycopy(tgt, 0, cur, 0, 6);
                    have = true;
                } else {
                    double k = 1 - Math.exp(-v("Smooth") * dt);
                    for (int i = 0; i < 6; i++) cur[i] += (tgt[i] - cur[i]) * k;
                }
                alpha += (1 - alpha) * (1 - Math.exp(-14 * dt));
            } else {
                alpha *= Math.exp(-8 * dt);
                if (alpha < 0.01) { alpha = 0; have = false; }
            }
            if (!have || alpha < 0.01) return;

            double pulse = b("Pulse") ? 0.78 + 0.22 * Math.sin(t * 3.2) : 1.0;
            double a = alpha * pulse;
            int rgb = rgb(0);
            double fill = v("Fill"), hw = v("Outline"), glow = v("Glow"), gs = v("Glow Spread");
            double e = 0.003;
            double x0 = cur[0] - e, y0 = cur[1] - e, z0 = cur[2] - e, x1 = cur[3] + e, y1 = cur[4] + e, z1 = cur[5] + e;

            // soft glow: a few expanded shells fading outward
            if (glow > 0.01) {
                final int shells = 4;
                for (int s = 1; s <= shells; s++) {
                    double g = gs * s / shells;
                    double sa = glow * 0.2 * Math.pow(1 - (s - 1.0) / shells, 1.4) * a;
                    box(x0 - g, y0 - g, z0 - g, x1 + g, y1 + g, z1 + g, Gfx.argb(rgb, sa));
                }
            }
            // translucent fill, or the Chams pattern on every face
            if (b("Patterns")) {
                int pattern = m("Pattern") + 1;
                double cells = 1.5 + (6 - v("Pattern Scale")) * 0.8;
                double po = v("Pattern Opacity");
                int lineCol = Gfx.mix(rgb, 0xFFFFFF, v("Pattern Brightness"));
                texBox(x0, y0, z0, x1, y1, z1, PatternTex.get(pattern, cells, false), Gfx.argb(rgb, Math.max(fill, 0.15) * po * a * 1.6));
                texBox(x0, y0, z0, x1, y1, z1, PatternTex.get(pattern, cells, true), Gfx.argb(lineCol, po * a));
            } else if (fill > 0.01) {
                box(x0, y0, z0, x1, y1, z1, Gfx.argb(Gfx.mix(rgb, 0xFFFFFF, 0.15), fill * a));
            }
            // glowing outline
            for (int i = 0; i < 8; i++) {
                for (int bit : new int[]{1, 2, 4}) {
                    if ((i & bit) != 0) continue;
                    int j = i | bit;
                    double ax = (i & 1) == 0 ? x0 : x1, ay = (i & 2) == 0 ? y0 : y1, az = (i & 4) == 0 ? z0 : z1;
                    double bx = (j & 1) == 0 ? x0 : x1, by = (j & 2) == 0 ? y0 : y1, bz = (j & 4) == 0 ? z0 : z1;
                    Gfx.line(ax, ay, az, bx, by, bz, hw, Gfx.mix(rgb, 0xFFFFFF, 0.5), 0.95 * a, 0.95 * a);
                    if (glow > 0.01) Gfx.line(ax, ay, az, bx, by, bz, hw * 3, rgb, 0.4 * glow * a, 0.4 * glow * a);
                }
            }
        }

        /** The six faces with a texture stretched once over each face (u, v 0..1). */
        private static void texBox(double x0, double y0, double z0, double x1, double y1, double z1, net.minecraft.util.Identifier tex, int c) {
            Gfx.quadTex(tex, x0, y0, z0, 0, 1, c, x1, y0, z0, 1, 1, c, x1, y1, z0, 1, 0, c, x0, y1, z0, 0, 0, c);
            Gfx.quadTex(tex, x0, y0, z1, 0, 1, c, x1, y0, z1, 1, 1, c, x1, y1, z1, 1, 0, c, x0, y1, z1, 0, 0, c);
            Gfx.quadTex(tex, x0, y0, z0, 0, 1, c, x0, y0, z1, 1, 1, c, x0, y1, z1, 1, 0, c, x0, y1, z0, 0, 0, c);
            Gfx.quadTex(tex, x1, y0, z0, 0, 1, c, x1, y0, z1, 1, 1, c, x1, y1, z1, 1, 0, c, x1, y1, z0, 0, 0, c);
            Gfx.quadTex(tex, x0, y1, z0, 0, 0, c, x1, y1, z0, 1, 0, c, x1, y1, z1, 1, 1, c, x0, y1, z1, 0, 1, c);
            Gfx.quadTex(tex, x0, y0, z0, 0, 0, c, x1, y0, z0, 1, 0, c, x1, y0, z1, 1, 1, c, x0, y0, z1, 0, 1, c);
        }

        private static void box(double x0, double y0, double z0, double x1, double y1, double z1, int c) {
            Gfx.quad(x0, y0, z0, c, x1, y0, z0, c, x1, y1, z0, c, x0, y1, z0, c);
            Gfx.quad(x0, y0, z1, c, x1, y0, z1, c, x1, y1, z1, c, x0, y1, z1, c);
            Gfx.quad(x0, y0, z0, c, x0, y0, z1, c, x0, y1, z1, c, x0, y1, z0, c);
            Gfx.quad(x1, y0, z0, c, x1, y0, z1, c, x1, y1, z1, c, x1, y1, z0, c);
            Gfx.quad(x0, y1, z0, c, x1, y1, z0, c, x1, y1, z1, c, x0, y1, z1, c);
            Gfx.quad(x0, y0, z0, c, x1, y0, z0, c, x1, y0, z1, c, x0, y0, z1, c);
        }
    }
}
