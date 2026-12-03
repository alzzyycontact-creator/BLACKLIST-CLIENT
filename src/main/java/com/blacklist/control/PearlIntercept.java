/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.control;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class PearlIntercept {
    public static final double SPEED = 1.5;
    public static final double GRAVITY = 0.03;
    public static final double DRAG = 0.99;
    public static final double WATER_DRAG = 0.8;
    public static final double SPREAD = 0.0172275;
    public static final double PEARL_DROP = (double)0.1f;
    public static final int HORIZON = 60;
    static final int SCORED = 8;
    static final double CHARGE_HALF = 0.15625;
    static final double CHARGE_LOW = (double)0.15f;
    static final double CHARGE_HEIGHT = 0.3125;
    static final double PLAYER_HALF = (double)0.3f;
    static final double PLAYER_HEIGHT = (double)1.8f;
    private static final double i = 0.0103365;
    private static final Vec3d[] q = new Vec3d[]{Vec3d.ZERO, new Vec3d(0.0103365, 0.0, 0.0), new Vec3d(-0.0103365, 0.0, 0.0), new Vec3d(0.0, 0.0103365, 0.0), new Vec3d(0.0, -0.0103365, 0.0), new Vec3d(0.0, 0.0, 0.0103365), new Vec3d(0.0, 0.0, -0.0103365)};
    public static final World OPEN = new Open();

    public static Track track(Pearl pearl, World world) {
        Track track = new Track();
        Vec3d vec3d = pearl.position();
        Vec3d vec3d2 = pearl.velocity();
        for (int i = 0; i < 60; ++i) {
            double d = world.water(vec3d) ? 0.8 : 0.99;
            vec3d2 = new Vec3d(vec3d2.x, vec3d2.y - 0.03, vec3d2.z).multiply(d);
            Vec3d vec3d3 = vec3d.add(vec3d2);
            double d2 = world.clip(vec3d, vec3d3);
            track.from[i] = vec3d;
            track.to[i] = d2 < 1.0 ? vec3d.add(vec3d2.multiply(d2)) : vec3d3;
            track.margin[i] = PearlIntercept.margin(pearl.age() + i + 1);
            track.length = i + 1;
            if (d2 < 1.0) {
                track.landing = track.to[i];
                break;
            }
            vec3d = vec3d3;
        }
        return track;
    }

    public static List<Track> timings(Pearl pearl, World world) {
        ArrayList<Track> arrayList = new ArrayList<Track>(3);
        arrayList.add(PearlIntercept.track(pearl, world));
        arrayList.add(PearlIntercept.track(pearl.step(world), world));
        if (pearl.age() > 0) {
            arrayList.add(PearlIntercept.track(pearl.back(), world));
        }
        return arrayList;
    }

    public static List<Track> forecast(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, int n, World world) {
        List<Track> list = PearlIntercept.timings(Pearl.thrown(vec3d, vec3d2, vec3d3).after(n, world), world);
        for (int i = 1; i < q.length; ++i) {
            list.add(PearlIntercept.track(Pearl.thrown(vec3d, vec3d2.add(q[i]), vec3d3).after(n, world), world));
        }
        return list;
    }

    public static List<Track> together(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, World world) {
        ArrayList<Track> arrayList = new ArrayList<Track>(q.length);
        for (Vec3d vec3d4 : q) {
            arrayList.add(PearlIntercept.track(Pearl.thrown(vec3d, vec3d2.add(vec3d4), vec3d3), world));
        }
        return arrayList;
    }

    public static Instant instant(Vec3d vec3d, float f, float f2, Vec3d vec3d2, World world, double d) {
        float f3 = Math.max(-90.0f, Math.min(f2, 0.0f));
        int n = 0;
        Plan plan;
        float f4;
        Vec3d vec3d3;
        while (PearlIntercept.fly(PearlIntercept.track(Pearl.thrown(vec3d, vec3d3 = PearlIntercept.look(f, f4 = Math.max(-90.0f, f3 - (float)n)), vec3d2), world), vec3d, vec3d3.multiply(1.5).add(vec3d2), world) == null || (plan = PearlIntercept.assess(PearlIntercept.together(vec3d, vec3d3, vec3d2, world), vec3d, vec3d2, vec3d3, world)) == null || !(plan.reliability() >= d)) {
            if (f4 <= -90.0f) {
                return null;
            }
            ++n;
        }
        return new Instant(f4, plan);
    }

    public static double margin(int n) {
        return Math.max(0.0f, Math.min(0.3f, (float)(n - 2) / 20.0f));
    }

    static Box chargeBox(Vec3d vec3d) {
        return new Box(vec3d.x - 0.15625, vec3d.y - (double)0.15f, vec3d.z - 0.15625, vec3d.x + 0.15625, vec3d.y - (double)0.15f + 0.3125, vec3d.z + 0.15625);
    }

    static Box playerBox(Vec3d vec3d) {
        return new Box(vec3d.x - (double)0.3f, vec3d.y, vec3d.z - (double)0.3f, vec3d.x + (double)0.3f, vec3d.y + (double)1.8f, vec3d.z + (double)0.3f);
    }

    public static Vec3d look(float f, float f2) {
        float f3 = (float)Math.PI / 180;
        return new Vec3d((double)(-MathHelper.sin((double)(f * f3)) * MathHelper.cos((double)(f2 * f3))), (double)(-MathHelper.sin((double)(f2 * f3))), (double)(MathHelper.cos((double)(f * f3)) * MathHelper.cos((double)(f2 * f3)))).normalize();
    }

    public static Catch fly(Track track, Vec3d vec3d, Vec3d vec3d2, World world) {
        for (int i = 0; i < track.length; ++i) {
            Vec3d vec3d3 = vec3d.add(vec3d2.multiply((double)i));
            if (PearlIntercept.chargeBox(vec3d3).expand(track.margin[i]).raycast(track.from[i], track.to[i]).isEmpty()) continue;
            if (i > 0 && world.clip(vec3d, vec3d3) < 1.0) {
                return null;
            }
            Vec3d vec3d4 = track.from[i];
            boolean bl = PearlIntercept.playerBox(vec3d4).expand(PearlIntercept.margin(i + 1)).raycast(vec3d3, vec3d3.add(vec3d2)).isPresent();
            return new Catch(i + 1, vec3d4, bl);
        }
        return null;
    }

    public static Plan assess(List<Track> list, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, World world) {
        Vec3d vec3d4 = vec3d3.normalize();
        Catch catch_ = PearlIntercept.fly(list.get(0), vec3d, vec3d4.multiply(1.5).add(vec3d2), world);
        return catch_ == null ? null : PearlIntercept.D(list, vec3d, vec3d2, vec3d4, catch_);
    }

    private static Plan D(List<Track> list, Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, Catch catch_) {
        int n = 0;
        int n2 = 0;
        for (Track track : list) {
            for (Vec3d vec3d4 : q) {
                ++n2;
                if (PearlIntercept.fly(track, vec3d, vec3d3.add(vec3d4).multiply(1.5).add(vec3d2), OPEN) == null) continue;
                ++n;
            }
        }
        return new Plan(vec3d3, catch_, n, n2);
    }

    public static Plan solve(List<Track> list, Vec3d vec3d, Vec3d vec3d2, World world) {
        Object object;
        Object object2;
        Track track = list.get(0);
        Vec3d vec3d3 = vec3d.add(0.0, (double)0.006249994f, 0.0);
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>();
        for (int i = 1; i < track.length; ++i) {
            double d;
            object2 = vec3d3.add(vec3d2.multiply((double)i));
            Vec3d vec3d4 = track.from[i];
            object = track.to[i].subtract(vec3d4);
            double d2 = object.lengthSquared();
            if (d2 < 1.0E-9) continue;
            Vec3d vec3d5 = vec3d4.subtract((Vec3d)object2);
            double d3 = 1.5 * (double)i;
            double d4 = 2.0 * object.dotProduct(vec3d5);
            double d5 = d4 * d4 - 4.0 * d2 * (d = vec3d5.lengthSquared() - d3 * d3);
            if (d5 < 0.0) continue;
            double d6 = (0.15625 + track.margin[i]) / Math.sqrt(d2);
            double d7 = Math.sqrt(d5);
            for (double d8 : new double[]{(-d4 - d7) / (2.0 * d2), (-d4 + d7) / (2.0 * d2)}) {
                if (!(d8 >= -d6) || !(d8 <= 1.0 + d6)) continue;
                arrayList.add(vec3d4.add(object.multiply(d8)).subtract((Vec3d)object2));
            }
        }
        ArrayList<Plan> arrayList2 = new ArrayList<Plan>();
        for (Vec3d vec3d4 : arrayList) {
            Catch catch_;
            if (vec3d4.lengthSquared() < 1.0E-12 || (catch_ = PearlIntercept.fly(track, vec3d, (object = vec3d4.normalize()).multiply(1.5).add(vec3d2), world)) == null) continue;
            arrayList2.add(new Plan((Vec3d)object, catch_, 0, 0));
        }
        arrayList2.sort(Comparator.comparingInt(plan -> plan.nominal().tick()));
        object2 = null;
        for (int i = 0; i < Math.min(8, arrayList2.size()); ++i) {
            object = PearlIntercept.D(list, vec3d, vec3d2, ((Plan)arrayList2.get(i)).direction(), ((Plan)arrayList2.get(i)).nominal());
            if (object2 != null && ((Plan)object).score() <= ((Plan)object2).score()) continue;
            object2 = object;
        }
        return object2;
    }

    private PearlIntercept() {
    }

    public static final class Track {
        final Vec3d[] from = new Vec3d[60];
        final Vec3d[] to = new Vec3d[60];
        final double[] margin = new double[60];
        int length;
        Vec3d landing;

        public int length() {
            return this.length;
        }

        public Vec3d landing() {
            return this.landing;
        }
    }

    public record Pearl(Vec3d position, Vec3d velocity, int age) {
        public static Pearl thrown(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3) {
            return new Pearl(vec3d.subtract(0.0, (double)0.1f, 0.0), vec3d2.multiply(1.5).add(vec3d3), 0);
        }

        public Pearl step(World world) {
            double d = world.water(this.position) ? 0.8 : 0.99;
            Vec3d vec3d = new Vec3d(this.velocity.x, this.velocity.y - 0.03, this.velocity.z).multiply(d);
            return new Pearl(this.position.add(vec3d), vec3d, this.age + 1);
        }

        public Pearl back() {
            return new Pearl(this.position.subtract(this.velocity), this.velocity.multiply(1.0101010101010102).add(0.0, 0.03, 0.0), this.age - 1);
        }

        public Pearl after(int n, World world) {
            Pearl pearl = this;
            for (int i = 0; i < n; ++i) {
                pearl = pearl.step(world);
            }
            return pearl;
        }
    }

    public static interface World {
        public double clip(Vec3d var1, Vec3d var2);

        public boolean water(Vec3d var1);
    }

    public record Catch(int tick, Vec3d point, boolean burst) {
    }

    public record Plan(Vec3d direction, Catch nominal, int score, int samples) {
        public double reliability() {
            return this.samples == 0 ? 0.0 : (double)this.score / (double)this.samples;
        }
    }

    public record Instant(float pitch, Plan plan) {
    }

    private static final class Open
    implements World {
        private Open() {
        }

        @Override
        public double clip(Vec3d vec3d, Vec3d vec3d2) {
            return 1.0;
        }

        @Override
        public boolean water(Vec3d vec3d) {
            return false;
        }
    }
}

