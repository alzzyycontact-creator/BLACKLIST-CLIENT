/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.Swings
 *  com.blacklist.cosmetic.CryptoPets
 *  com.blacklist.loader.CoinRing
 *  com.blacklist.loader.CoinRing$Ring
 *  com.blacklist.render.BitcoinRenderer
 *  com.blacklist.render.BitcoinRenderer$Coin
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.VisualClock
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 */
package com.blacklist.loader.features.render;

import com.blacklist.control.Swings;
import com.blacklist.cosmetic.CryptoPets;
import com.blacklist.loader.CoinRing;
import com.blacklist.render.BitcoinRenderer;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import com.blacklist.render.VisualClock;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class wh
implements CoinRing {
    private static final int e = 12;
    private Object Y;
    private Object G;
    private final double[] a = new double[12];
    private final double[] N = new double[12];
    private double y;
    private double V = 1.0;
    private double S;
    private double v;
    private double P;
    private boolean s;
    private boolean E;
    private int o;
    private final ArrayDeque<q> J = new ArrayDeque();
    private final Random t = new Random(1129470288L);
    private m w;

    public void clear() {
        this.w = null;
        this.G = null;
        this.Y = null;
        this.J.clear();
        this.P = 0.0;
        this.y = 0.0;
        this.S = 0.0;
        this.V = 1.0;
        this.E = false;
        this.s = false;
        this.o = 0;
        Arrays.fill(this.a, 0.0);
        Arrays.fill(this.N, 0.0);
        this.v = VisualClock.time();
        this.t.setSeed(1129470288L);
    }

    public void prepare(CoinRing.Ring ring, float f2) {
        boolean bl;
        int n2;
        this.w = null;
        if (ring == null) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.Y != minecraftClient.world || this.G != minecraftClient.player) {
            this.clear();
            this.Y = minecraftClient.world;
            this.G = minecraftClient.player;
        }
        double d2 = Math.clamp(VisualClock.time() - this.v, 0.0, 0.1);
        this.v = VisualClock.time();
        this.S += d2;
        List list = ring.chosen();
        int n3 = list.isEmpty() ? 0 : ring.count();
        double d3 = this.E ? 1.0 - Math.exp(-6.0 * d2) : 1.0;
        for (n2 = 0; n2 < 12; ++n2) {
            if (n2 < n3) {
                int n4 = n2;
                this.a[n4] = this.a[n4] + (Math.PI * 2 * (double)n2 / (double)n3 - this.a[n2]) * d3;
            }
            int n5 = n2;
            this.N[n5] = this.N[n5] + ((double)(n2 < n3 ? 1 : 0) - this.N[n2]) * d3;
        }
        this.E = true;
        this.y = (this.y + d2 * ring.orbit() * 0.9) % (Math.PI * 2);
        n2 = Swings.swinging((LivingEntity)minecraftClient.player) ? 1 : 0;
        int n6 = Swings.time((LivingEntity)minecraftClient.player);
        if (!(n2 == 0 || this.s && n6 >= this.o)) {
            this.V = 0.0;
            BlacklistLog.debug((String)"Pets", (String)"Crypto Pets swing turn", (Object[])new Object[0]);
        }
        this.s = n2;
        this.o = n6;
        this.V = Math.min(1.0, this.V + d2 / 0.65);
        this.J.removeIf(q2 -> this.S - q2.c > q2.h);
        if (!ring.trail()) {
            this.J.clear();
            this.P = 0.0;
        }
        boolean bl2 = bl = !minecraftClient.options.getPerspective().isFirstPerson() || ring.firstPerson();
        if (!bl || list.isEmpty()) {
            return;
        }
        BitcoinRenderer.prepare();
        Vec3d vec3d = minecraftClient.player.getCameraPosVec(f2);
        double d4 = this.V < 1.0 ? (1.0 - Math.pow(1.0 - this.V, 3.0)) * Math.PI * 2.0 : 0.0;
        ArrayList<j> arrayList = new ArrayList<j>();
        for (int i2 = 0; i2 < 12; ++i2) {
            BlockHitResult blockHitResult;
            if (this.N[i2] < 0.01) continue;
            BitcoinRenderer.Coin coin = (BitcoinRenderer.Coin)list.get(i2 % list.size());
            double d5 = CryptoPets.visualScale((BitcoinRenderer.Coin)coin, (double)ring.size()) * this.N[i2];
            double d6 = this.y + this.a[i2];
            Vec3d vec3d2 = vec3d.add(Math.cos(d6) * ring.radius(), -0.35 + Math.sin(this.S * 2.1 + (double)i2 * 1.7) * 0.06, Math.sin(d6) * ring.radius());
            BlockHitResult blockHitResult2 = minecraftClient.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext$ShapeType.field_17558, RaycastContext$FluidHandling.field_1348, minecraftClient.player));
            if (blockHitResult2.getType() == HitResult$Type.field_1332) {
                vec3d2 = blockHitResult2.getPos().subtract(vec3d2.subtract(vec3d).normalize().multiply(0.3 * d5));
            }
            Vec3d vec3d3 = (blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d2.add(0.0, -4.5, 0.0), RaycastContext$ShapeType.field_17558, RaycastContext$FluidHandling.field_1347, minecraftClient.player))).getType() == HitResult$Type.field_1332 ? blockHitResult.getPos().add(0.0, 0.012, 0.0) : null;
            double d7 = vec3d3 == null ? 0.0 : Math.pow(Math.max(0.0, 1.0 - (vec3d2.y - vec3d3.y) / 4.5), 2.0) * 0.4 * this.N[i2];
            Quaternionf quaternionf = new Quaternionf().rotationY((float)((this.S * 1.6 + (double)i2 * 0.9 + d4) % (Math.PI * 2)));
            arrayList.add(new j(coin, vec3d2, quaternionf, d5, vec3d3, d7));
            if (!ring.trail() || !(d2 > 0.0) || !(this.t.nextDouble() < d2 * 15.0)) continue;
            Vec3d vec3d4 = vec3d2.add(this.t.nextGaussian() * 0.06 * d5, this.t.nextGaussian() * 0.06 * d5, this.t.nextGaussian() * 0.06 * d5);
            this.J.addLast(new q(vec3d4, this.S, 0.8 + this.t.nextDouble() * 0.8, 0.8 + this.t.nextDouble() * 0.8, coin.spark()));
            while (this.J.size() > 96) {
                this.J.removeFirst();
            }
        }
        this.w = new m(List.copyOf(arrayList), this.S, ring.trail() ? 0.5 : 0.0, List.copyOf(this.J));
    }

    public boolean glowing() {
        return this.w != null && this.w.D > 0.0 && !this.w.l.isEmpty();
    }

    public void render(Render3D render3D, boolean bl, double d2) {
        m m10 = this.w;
        if (m10 == null || bl && m10.D <= 0.0) {
            return;
        }
        for (j record : m10.l) {
            if (bl) continue;
            if (record.A != null) {
                render3D.softRing(record.A, 0.18 * record.W, 0.16 * record.W, ColorUtil.alpha((int)-16777216, (double)record.F));
            }
            BitcoinRenderer.render((Render3D)render3D, (BitcoinRenderer.Coin)record.v, (Vec3d)record.U, (Quaternionfc)record.V, (float)((float)record.W));
        }
        for (q q2 : m10.W) {
            double d3 = Math.clamp(1.0 - (m10.u - q2.c) / q2.h, 0.0, 1.0);
            render3D.sprite(q2.Z.x, q2.Z.y + 0.08 * (1.0 - d3), q2.Z.z, 0.035 * d2 * d3 * q2.F, m10.u, ColorUtil.alpha((int)q2.R, (double)(d3 * d3 * m10.D)));
        }
    }

    public static final class m {
        private final List<j> l;
        private final double u;
        private final double D;
        private final List<q> W;

        public m(List<j> list, double d2, double d3, List<q> list2) {
            this.l = list;
            this.u = d2;
            this.D = d3;
            this.W = list2;
        }




        public List<j> j() {
            return this.l;
        }

        public double T() {
            return this.u;
        }

        public double i() {
            return this.D;
        }

        public List<q> n() {
            return this.W;
        }
    }

    public static final class j {
        private final BitcoinRenderer.Coin v;
        private final Vec3d U;
        private final Quaternionf V;
        private final double W;
        private final Vec3d A;
        private final double F;

        public j(BitcoinRenderer.Coin coin, Vec3d vec3d, Quaternionf quaternionf, double d2, Vec3d vec3d2, double d3) {
            this.v = coin;
            this.U = vec3d;
            this.V = quaternionf;
            this.W = d2;
            this.A = vec3d2;
            this.F = d3;
        }




        public BitcoinRenderer.Coin h() {
            return this.v;
        }

        public Vec3d u() {
            return this.U;
        }

        public Quaternionf W() {
            return this.V;
        }

        public double x() {
            return this.W;
        }

        public Vec3d T() {
            return this.A;
        }

        public double Y() {
            return this.F;
        }
    }

    public static final class q {
        private final Vec3d Z;
        private final double c;
        private final double h;
        private final double F;
        private final int R;

        public q(Vec3d vec3d, double d2, double d3, double d4, int n2) {
            this.Z = vec3d;
            this.c = d2;
            this.h = d3;
            this.F = d4;
            this.R = n2;
        }




        public Vec3d P() {
            return this.Z;
        }

        public double r() {
            return this.c;
        }

        public double J() {
            return this.h;
        }

        public double e() {
            return this.F;
        }

        public int i() {
            return this.R;
        }
    }
}

