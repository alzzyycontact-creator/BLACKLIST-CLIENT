/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.Companion
 *  com.blacklist.loader.Companion$Look
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.ProjectedBox
 *  com.blacklist.render.ProjectedBox$Label
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderFrameContext
 *  com.blacklist.render.SahurRenderer
 *  com.blacklist.render.VisualClock
 *  org.joml.Matrix4f
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.control.Swings;
import com.blacklist.loader.Companion;
import com.blacklist.loader.features.render.r1;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ProjectedBox;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.SahurRenderer;
import com.blacklist.render.VisualClock;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class rb
implements Companion {
    private Object D;
    private Object a;
    private Vec3d S;
    private Vec3d w = Vec3d.ZERO;
    private float A = Float.NaN;
    private float l;
    private float Y;
    private double q;
    private double d;
    private double h;
    private double X;
    private double x;
    private double G;
    private double J = 6.5;
    private double y;
    private double Z;
    private double U;
    private int n;
    private boolean u;
    private int r;
    private String P;
    private final ArrayDeque<i> T = new ArrayDeque();
    private long K;
    private u g;
    private final Random t = new Random(1279349328L);
    private double W;

    /** Reuses real companion geometry, with no player/world follow simulation in a menu. */
    public static void renderMenu(Render3D render, Companion.Look look, double time) {
        if (look==null) return;
        if(look.style().equals("Tung Tung Tung Sahur")) {
            com.blacklist.render.SahurRenderer.renderMenuCompanion(render,new Vec3d(1.1,0,0),(float)Math.clamp(.65*look.scale(),.35,1.25));
            return;
        }
        r1.g(render,new u(look.style(),look.finish(),look.realism(),new Vec3d(1.05,.55,0),
                new Vec3d(-.35,.8,.45).normalize(),new Quaternionf(),.65*look.scale(),time,0,0,0,0,0,
                look.body(),look.glow(),look.glowStrength(),Vec3d.ZERO,0,List.of(),null),false);
    }

    public void clear() {
        this.g = null;
        this.K = 0L;
        this.a = null;
        this.D = null;
        this.S = null;
        this.w = Vec3d.ZERO;
        this.A = Float.NaN;
        this.T.clear();
        this.U = VisualClock.time();
        this.P = null;
        this.Z = 0.0;
        this.y = 0.0;
        this.G = 0.0;
        this.X = 0.0;
        this.h = 0.0;
        this.d = 0.0;
        this.q = 0.0;
        this.x = 1.0;
        this.J = 6.5;
        this.n = 0;
        this.u = false;
        this.r = 0;
        this.W = 0.0;
        this.t.setSeed(1279349328L);
    }

    public void react(double d2, boolean bl) {
        this.X = Math.max(this.X, d2);
        if (bl) {
            this.x = 0.0;
        }
    }

    public ProjectedBox.Label label() {
        u u2 = this.g;
        return u2 == null ? null : u2.h;
    }

    public long visibleAt() {
        return this.K;
    }

    public boolean prepare(Companion.Look look, float f2, CameraRenderState cameraRenderState) {
        Object object;
        boolean bl;
        Vec3d vec3d;
        this.g = null;
        if (look == null) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl2 = look.realism();
        String string = look.style();
        boolean bl3 = look.still();
        boolean bl4 = false;
        if (this.D != minecraftClient.world || this.a != minecraftClient.player || !Objects.equals(this.P, string + ":" + bl2)) {
            this.clear();
            bl4 = true;
            this.D = minecraftClient.world;
            this.a = minecraftClient.player;
            this.P = string + ":" + bl2;
            this.U = VisualClock.time();
        }
        double d2 = Math.clamp(VisualClock.time() - this.U, 0.0, 0.1);
        this.U = VisualClock.time();
        this.Z += d2;
        double d3 = look.scale();
        Vec3d vec3d2 = minecraftClient.player.getCameraPosVec(f2);
        Vec3d vec3d3 = minecraftClient.player.getVelocity();
        float f3 = (float)Math.toRadians(minecraftClient.player.getYaw(f2));
        if (Float.isNaN(this.A)) {
            this.A = f3;
        }
        if (vec3d3.horizontalLength() * 20.0 > 1.0) {
            this.A += rb.l((float)Math.atan2(-vec3d3.x, vec3d3.z) - this.A) * (float)Math.min(1.0, d2 * 3.0);
        } else if ((minecraftClient.options.useKey.isPressed() || minecraftClient.options.attackKey.isPressed()) && this.S != null && (vec3d = this.S.subtract(vec3d2)).length() < 6.0 && vec3d.length() > 0.001 && vec3d.normalize().dotProduct(minecraftClient.player.getRotationVec(f2)) > Math.cos(Math.toRadians(28.0))) {
            this.A += rb.l(f3 - this.A) * (float)Math.min(1.0, d2 * 6.0);
        }
        vec3d = new Vec3d(-Math.sin(this.A), 0.0, Math.cos(this.A));
        Vec3d vec3d4 = new Vec3d(-vec3d.z, 0.0, vec3d.x);
        Vec3d vec3d5 = switch (look.position()) {
            case "Orbit" -> vec3d2.add(Math.cos(this.Z * 0.9) * 1.3 * d3, -0.15 + Math.sin(this.Z * 1.7) * 0.15, Math.sin(this.Z * 0.9) * 1.3 * d3);
            case "Behind" -> vec3d2.add(vec3d.multiply(-1.4 * d3)).add(vec3d4.multiply(0.35)).add(0.0, -0.95, 0.0);
            default -> vec3d2.add(vec3d4.multiply(0.72 * d3)).add(vec3d.multiply(-0.35)).add(0.0, 0.28 * d3, 0.0);
        };
        Object object2 = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d5, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, minecraftClient.player));
        if (((BlockHitResult)object2).getType() == HitResult.Type.BLOCK) {
            vec3d5 = ((HitResult)object2).getPos().subtract(vec3d5.subtract(vec3d2).normalize().multiply(0.3 * d3));
        }
        if (this.S == null || this.S.squaredDistanceTo(vec3d5) > 400.0) {
            this.S = vec3d5;
            this.w = Vec3d.ZERO;
            this.T.clear();
        }
        int n2 = minecraftClient.player.hurtTime;
        if (!bl3 && n2 > this.n && n2 >= 6) {
            this.h = 1.0;
            this.w = this.w.add(this.S.subtract(vec3d2).normalize().multiply(2.5));
        }
        this.n = n2;
        this.h = Math.max(0.0, this.h - d2 * 1.6);
        this.X = Math.max(0.0, this.X - d2);
        boolean bl5 = Swings.swinging((LivingEntity)minecraftClient.player);
        int n3 = Swings.time((LivingEntity)minecraftClient.player);
        if (bl5 && (!this.u || n3 < this.r)) {
            this.X = Math.max(this.X, 1.1);
            this.x = 0.0;
        }
        this.u = bl5;
        this.r = n3;
        this.x = Math.min(1.0, this.x + d2 / 0.65);
        this.w = this.w.add(vec3d5.subtract(this.S).multiply(26.0 * d2)).multiply(Math.pow(0.004, d2));
        this.S = this.S.add(this.w.multiply(d2));
        double d4 = this.w.length();
        float f4 = d4 > 0.6 ? (float)Math.atan2(-this.w.x, this.w.z) : this.A;
        this.l += rb.l(f4 - this.l) * (float)Math.min(1.0, d2 * 6.0);
        this.Y += ((float)Math.clamp(-this.w.y * 0.35, -0.6, 0.6) - this.Y) * (float)Math.min(1.0, d2 * 5.0);
        Vec3d vec3d6 = this.S.add(0.0, Math.sin(this.Z * 2.1) * 0.05 * d3 + (!bl3 && this.x < 1.0 ? Math.sin(this.x * Math.PI) * 0.12 * d3 : 0.0), 0.0);
        Vec3d vec3d7 = (minecraftClient.crosshairTarget != null && minecraftClient.crosshairTarget.getType() != HitResult.Type.MISS ? minecraftClient.crosshairTarget.getPos() : vec3d2.add(minecraftClient.player.getRotationVec(f2).multiply(6.0))).subtract(vec3d6);
        double d5 = rb.l((float)(Math.atan2(-vec3d7.x, vec3d7.z) - (double)this.l));
        double d6 = -Math.atan2(vec3d7.y, vec3d7.horizontalLength());
        boolean bl6 = Math.abs(d5) < 1.6;
        this.q += ((bl6 ? Math.clamp(d5, -1.1, 1.1) : Math.sin(this.Z * 0.6) * 0.35) - this.q) * (1.0 - Math.exp(-4.0 * d2));
        this.d += ((bl6 ? Math.clamp(d6, -0.6, 0.6) : 0.0) - this.d) * (1.0 - Math.exp(-4.0 * d2));
        this.y += (Math.clamp((d4 - 2.5) / 3.0, 0.0, 1.0) - this.y) * Math.min(1.0, d2 * 3.0);
        this.J += (6.5 + Math.min(d4, 2.5) * 0.6 - this.y * 3.0 - this.J) * Math.min(1.0, d2 * 2.0);
        this.G = (this.G + d2 * this.J) % (Math.PI * 2);
        double d7 = Math.sin(this.G) * (1.0 - this.y * 0.75) + this.y * 0.15;
        boolean bl7 = bl = !minecraftClient.options.getPerspective().isFirstPerson() || look.firstPerson();
        if (!bl) {
            return bl4;
        }
        if (bl3) {
            SahurRenderer.prepare();
        }
        this.T.removeIf(i2 -> this.Z - i2.a > i2.c);
        if (look.trail() && d2 > 0.0) {
            this.W += d2 * (15.0 + Math.min(36.0, d4 * 18.0));
            while (this.W >= 1.0) {
                this.W -= 1.0;
                object = vec3d6.add(this.t.nextGaussian() * 0.06 * d3, this.t.nextGaussian() * 0.06 * d3, this.t.nextGaussian() * 0.06 * d3);
                this.T.addLast(new i((Vec3d)object, this.Z, 0.8 + this.t.nextDouble() * 0.8, 0.8 + this.t.nextDouble() * 0.8));
                while (this.T.size() > 96) {
                    this.T.removeFirst();
                }
            }
        }
        if (!look.trail()) {
            this.T.clear();
            this.W = 0.0;
        }
        Vec3d vec3d8 = ((BlockHitResult)(object = minecraftClient.world.raycast(new RaycastContext(vec3d6, vec3d6.add(0.0, -4.5, 0.0), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.ANY, minecraftClient.player)))).getType() == HitResult.Type.BLOCK ? ((HitResult)object).getPos().add(0.0, 0.012, 0.0) : null;
        double d8 = vec3d8 == null ? 0.0 : Math.pow(Math.max(0.0, 1.0 - (vec3d6.y - vec3d8.y) / 4.5), 2.0) * 0.4;
        Matrix4f matrix4f = new Matrix4f(RenderFrameContext.projection()).mul(RenderFrameContext.view());
        Vector3f vector3f = new Quaternionf((Quaternionfc)cameraRenderState.orientation).transform(new Vector3f(0.0f, 1.0f, 0.0f));
        ProjectedBox.Label label = ProjectedBox.label((Vec3d)vec3d6.add(0.0, 0.32 * d3, 0.0), (Vec3d)cameraRenderState.pos, (Matrix4f)matrix4f, (Vector3f)vector3f, (int)minecraftClient.getWindow().getScaledWidth(), (int)minecraftClient.getWindow().getScaledHeight(), (boolean)false);
        if (label != null) {
            this.K = System.nanoTime();
        }
        double d9 = this.x < 1.0 ? (1.0 - Math.pow(1.0 - this.x, 3.0)) * Math.PI * 2.0 : 0.0;
        Quaternionf quaternionf = bl3 ? new Quaternionf().rotationY(-this.l) : new Quaternionf().rotationY((float)((double)(-this.l) + d9)).rotateX(this.Y);
        this.g = new u(string, look.finish(), bl2, vec3d6, cameraRenderState.pos.subtract(vec3d6).normalize(), quaternionf, d3, this.Z, d4, d7, this.q, this.d, Math.max(this.X, this.h), look.body(), look.glow(), look.glowStrength(), vec3d8, d8, List.copyOf(this.T), label);
        return bl4;
    }

    private static float l(float f2) {
        return (float)Math.atan2(Math.sin(f2), Math.cos(f2));
    }

    public boolean glowing() {
        return this.g != null && this.g.s > 0.0;
    }

    public void render(Render3D render3D, boolean bl) {
        u u2 = this.g;
        if (u2 == null || bl && u2.s <= 0.0) {
            return;
        }
        if (!bl && u2.v != null) {
            render3D.softRing(u2.v, 0.18 * u2.g, 0.16 * u2.g, ColorUtil.alpha((int)-16777216, (double)u2.F));
        }
        r1.g(render3D, u2, bl);
        for (i i2 : u2.b) {
            double d2 = Math.clamp(1.0 - (u2.x - i2.a) / i2.c, 0.0, 1.0);
            render3D.sprite(i2.j.x, i2.j.y + 0.08 * (1.0 - d2), i2.j.z, 0.035 * u2.g * d2 * i2.b, u2.x, ColorUtil.alpha((int)u2.O, (double)(d2 * d2 * u2.s)));
        }
    }

    public static final class u {
        private final String I;
        private final String V;
        private final boolean J;
        private final Vec3d L;
        private final Vec3d r;
        private final Quaternionf S;
        private final double g;
        private final double x;
        private final double t;
        private final double Q;
        private final double G;
        private final double f;
        private final double K;
        private final int N;
        private final int O;
        private final double s;
        private final Vec3d v;
        private final double F;
        private final List<i> b;
        private final ProjectedBox.Label h;

        public u(String string, String string2, boolean bl, Vec3d vec3d, Vec3d vec3d2, Quaternionf quaternionf, double d2, double d3, double d4, double d5, double d6, double d7, double d8, int n2, int n3, double d9, Vec3d vec3d3, double d10, List<i> list, ProjectedBox.Label label) {
            this.I = string;
            this.V = string2;
            this.J = bl;
            this.L = vec3d;
            this.r = vec3d2;
            this.S = quaternionf;
            this.g = d2;
            this.x = d3;
            this.t = d4;
            this.Q = d5;
            this.G = d6;
            this.f = d7;
            this.K = d8;
            this.N = n2;
            this.O = n3;
            this.s = d9;
            this.v = vec3d3;
            this.F = d10;
            this.b = list;
            this.h = label;
        }




        public String B() {
            return this.I;
        }

        public String T() {
            return this.V;
        }

        public boolean h() {
            return this.J;
        }

        public Vec3d W() {
            return this.L;
        }

        public Vec3d K() {
            return this.r;
        }

        public Quaternionf j() {
            return this.S;
        }

        public double c() {
            return this.g;
        }

        public double d() {
            return this.x;
        }

        public double v() {
            return this.t;
        }

        public double f() {
            return this.Q;
        }

        public double b() {
            return this.G;
        }

        public double Z() {
            return this.f;
        }

        public double O() {
            return this.K;
        }

        public int s() {
            return this.N;
        }

        public int L() {
            return this.O;
        }

        public double X() {
            return this.s;
        }

        public Vec3d g() {
            return this.v;
        }

        public double N() {
            return this.F;
        }

        public List<i> P() {
            return this.b;
        }

        public ProjectedBox.Label label() {
            return this.h;
        }
    }

    private static final class i {
        private final Vec3d j;
        private final double a;
        private final double c;
        private final double b;

        private i(Vec3d vec3d, double d2, double d3, double d4) {
            this.j = vec3d;
            this.a = d2;
            this.c = d3;
            this.b = d4;
        }




        public Vec3d x() {
            return this.j;
        }

        public double w() {
            return this.a;
        }

        public double A() {
            return this.c;
        }

        public double r() {
            return this.b;
        }
    }
}

