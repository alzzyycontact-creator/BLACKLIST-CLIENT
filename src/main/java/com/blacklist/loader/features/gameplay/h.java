/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraReturn
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.PearlIntercept
 *  com.blacklist.control.PearlIntercept$Pearl
 *  com.blacklist.control.PearlIntercept$Plan
 *  com.blacklist.control.PearlIntercept$Track
 *  com.blacklist.control.PearlIntercept$World
 *  com.blacklist.control.PearlObstacles
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.SilentAim
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.PearlThrows
 *  com.blacklist.loader.PearlThrows$Host
 *  com.blacklist.mixin.CombatMinecraftAccessor
 *  com.blacklist.mixin.LungeGameModeAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.module.modules.combat.aura.RotationMath
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.KeybindSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.CameraReturn;
import com.blacklist.control.CameraState;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PearlIntercept;
import com.blacklist.control.PearlObstacles;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.SilentAim;
import com.blacklist.control.Swings;
import com.blacklist.loader.PearlThrows;
import com.blacklist.loader.features.gameplay.mm;
import com.blacklist.mixin.CombatMinecraftAccessor;
import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.combat.aura.RotationMath;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.component.type.UseCooldownComponent;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;

public final class h
implements PearlThrows {
    private static final int i = 20;
    private static final int C = 20;
    private static final int E = 20;
    private static final int K = 3;
    private static final int m = 4;
    private static final double T = 0.6;
    private static final double u = 5.0;
    private static final float d = 0.05f;
    public static final float V = 2.5f;
    private Module w;
    private MinecraftClient q;
    private KeybindSetting X;
    private ModeSetting p;
    private ModeSetting t;
    private NumberSetting D;
    private NumberSetting J;
    private NumberSetting Q;
    private BooleanSetting l;
    private BooleanSetting Z;
    private SilentAim n;
    private CombatHotbarReturn g;
    private boolean c;
    private final mm P = new mm();
    private final Set<Integer> M = new HashSet<Integer>();
    private final List<d> I = new ArrayList<d>();
    private ClientPlayerEntity L;
    private ClientWorld G;
    private long e;
    private long f = Long.MIN_VALUE;
    private long A = -1L;
    private float[] j;
    private float U;
    private float S;
    private List<PearlIntercept.Track> h;
    private Vec3d x;
    private Vec3d F = Vec3d.ZERO;
    private Vec3d s;
    private Vec3d N = Vec3d.ZERO;
    private Vec3d H = Vec3d.ZERO;
    private Vec3d a = Vec3d.ZERO;
    private Vec3d O = Vec3d.ZERO;
    private float Y;
    private float W;
    private EnderPearlEntity o;
    private PearlIntercept.Plan z;
    private PearlIntercept.Plan B;
    private String b = "Set a Catch Bind";

    public void attach(PearlThrows.Host host) {
        if (this.w != null) {
            return;
        }
        this.w = host.module();
        this.q = MinecraftClient.getInstance();
        this.X = host.bind();
        this.p = host.direction();
        this.t = host.timing();
        this.D = host.delay();
        this.J = host.turnSpeed();
        this.l = host.swapBack();
        this.Q = host.returnSpeed();
        this.Z = host.humanize();
        this.n = host.aim();
        this.g = new CombatHotbarReturn(this.w);
    }

    public String status() {
        return this.b;
    }

    public boolean wantsView() {
        return this.L != null && this.L == this.q.player && this.G == this.q.world && (this.P.Q() || this.e == this.f);
    }

    public void press() {
        if (!this.P.press()) {
            this.cancel("Cancelled with Catch Bind");
        }
    }

    private boolean j() {
        return this.q != null && this.q.player != null && this.q.world != null;
    }

    public void tick() {
        Object object;
        if (!this.j()) {
            this.cancel("Waiting for a world");
            this.I.clear();
            return;
        }
        if (this.L != this.q.player || this.G != this.q.world) {
            float[] saved = (float[])(this.P.Q() || this.e == this.f ? this.j : null);
            this.cancel("World changed");
            this.I.clear();
            this.L = this.q.player;
            this.G = this.q.world;
            this.x = null;
            if (saved != null) {
                this.L.setYaw(saved[0]);
                this.L.setPitch(saved[1]);
                this.L.lastYaw = saved[0];
                this.L.lastPitch = saved[1];
                BlacklistLog.info((String)"PearlCatch", (String)"World changed during a catch; your look (yaw {} pitch {}) restored", (Object[])new Object[]{com.blacklist.loader.features.gameplay.h.c((double)saved[0]), com.blacklist.loader.features.gameplay.h.c((double)saved[1])});
            }
        }
        ++this.e;
        if (CameraState.owner() == CameraState.Owner.PEARLCATCH) {
            this.j = CameraState.releaseLook((float)CameraState.yaw(), (float)CameraState.pitch(), (boolean)this.q.options.getPerspective().isFrontView());
        }
        object = this.L.getEntityPos();
        this.F = this.x == null || ((Vec3d)object).squaredDistanceTo(this.x) > 16.0 ? Vec3d.ZERO : ((Vec3d)object).subtract(this.x);
        this.x = object;
        this.W();
        boolean bl = this.P.H();
        mm.l l5 = this.P.S();
        if (l5 == mm.l.B) {
            if (bl && !this.P.a()) {
                this.S = 0.0f;
                this.U = 0.0f;
                this.P.D(this.e);
            }
            if (this.P.a()) {
                this.d();
            }
            return;
        }
        String string = this.U();
        if (string != null) {
            this.cancel(string);
            return;
        }
        if (this.P.m(this.e)) {
            this.cancel(l5 == mm.l.R ? "The view did not reach the throw angle in time" : (this.Y() ? "The wind charge could not be thrown on its tick" : "No reliable catch before the pearl came down"));
            return;
        }
        if (l5 == mm.l.R) {
            this.c();
        } else {
            this.g();
        }
    }

    private void d() {
        String string = this.U();
        if (string == null) {
            string = this.f();
        }
        if (string != null) {
            this.P.I();
            this.n(string);
            return;
        }
        int n2 = this.h();
        if (n2 > 0) {
            if (n2 > 30 || this.P.s(this.e)) {
                this.P.I();
                this.n(String.format(Locale.ROOT, "Ender pearl or wind charge is cooling down (%.1f s left)", (double)n2 / 20.0));
                return;
            }
            this.b = String.format(Locale.ROOT, "Catch in %.2f s (cooldown)", (double)n2 / 20.0);
            return;
        }
        this.P.I();
        this.Q();
    }

    private int h() {
        float f2 = this.l(Items.ENDER_PEARL);
        float f3 = this.l(Items.WIND_CHARGE);
        int n2 = Math.max(com.blacklist.loader.features.gameplay.h.J(f2, this.U, Items.ENDER_PEARL), com.blacklist.loader.features.gameplay.h.J(f3, this.S, Items.WIND_CHARGE));
        this.U = f2;
        this.S = f3;
        return n2;
    }

    private float l(Item item2) {
        int n2 = PlacementControl.slot((Item)item2, (boolean)true);
        if (n2 == -1) {
            return 0.0f;
        }
        ItemStack itemStack = n2 == -2 ? this.L.getOffHandStack() : this.L.getInventory().getStack(n2);
        return this.L.getItemCooldownManager().getCooldownProgress(itemStack, 0.0f);
    }

    private static int J(float f2, float f3, Item item2) {
        if (f2 <= 0.0f) {
            return 0;
        }
        float f4 = f3 - f2;
        if (f4 > 0.0f) {
            return (int)Math.ceil(f2 / f4);
        }
        UseCooldownComponent useCooldownComponent = new ItemStack(item2).get(DataComponentTypes.USE_COOLDOWN);
        return (int)Math.ceil(f2 * (float)(useCooldownComponent == null ? 20 : useCooldownComponent.getCooldownTicks()));
    }

    private void Q() {
        PearlIntercept.Plan plan;
        String string = this.U();
        if (string == null) {
            string = this.f();
        }
        if (string != null) {
            this.n(string);
            return;
        }
        float[] fArray = this.b();
        float f2 = fArray[0];
        float f3 = fArray[1];
        float f4 = this.v() ? -90.0f : f3;
        Vec3d vec3d = this.L.getEyePos();
        if (this.L()) {
            PearlIntercept.Instant instant = PearlIntercept.instant((Vec3d)vec3d, (float)f2, (float)f4, (Vec3d)this.G(), (PearlIntercept.World)this.R(), (double)0.6);
            if (instant == null) {
                this.n(this.v() ? "No instant catch: clear the space above you" : "No instant catch along this look; clear the space ahead");
                return;
            }
            f4 = instant.pitch();
            plan = instant.plan();
        } else {
            Vec3d var8_7 = PearlIntercept.look((float)f2, (float)f4);
            PearlIntercept.Plan plan2 = plan = this.Y() ? PearlIntercept.assess(this.d(vec3d, (Vec3d)var8_7, this.G(), ((Double)this.D.getValue()).intValue()), (Vec3d)vec3d, (Vec3d)this.G(), (Vec3d)var8_7, (PearlIntercept.World)this.R()) : this.p(vec3d, (Vec3d)var8_7, this.G());
            if (plan == null || plan.reliability() < 0.6) {
                this.n(this.T(plan));
                return;
            }
        }
        this.Y = f2;
        this.W = f4;
        this.z = plan;
        this.M.clear();
        for (Entity entity : this.q.world.getEntities()) {
            EnderPearlEntity enderPearlEntity;
            if (!(entity instanceof EnderPearlEntity) || (enderPearlEntity = (EnderPearlEntity)entity).getOwner() != this.L) continue;
            this.M.add(enderPearlEntity.getId());
        }
        this.P.j(this.e, 20);
        this.n.mark();
        this.b = this.z(f2, f4) ? "Throwing" : "Turning to throw";
        BlacklistLog.info((String)"PearlCatch", (String)"Catch started; direction={}, timing={}, pitch {}{}, forecast catch on step {} at {} ({}/{} samples)", (Object[])new Object[]{this.p.getValue(), this.t.getValue(), com.blacklist.loader.features.gameplay.h.c(f4), !this.v() && f4 < f3 - 0.5f ? " raised from " + com.blacklist.loader.features.gameplay.h.c(f3) : "", plan.nominal().tick(), com.blacklist.loader.features.gameplay.h.g(plan.nominal().point()), plan.score(), plan.samples()});
        this.c();
    }

    private PearlIntercept.Plan p(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3) {
        PearlIntercept.Plan plan = null;
        for (int i2 = 1; i2 <= 20; ++i2) {
            PearlIntercept.Plan plan2 = PearlIntercept.solve(this.d(vec3d, vec3d2, vec3d3, i2), (Vec3d)vec3d, (Vec3d)vec3d3, (PearlIntercept.World)this.R());
            if (plan2 != null && plan2.reliability() >= 0.6) {
                return plan2;
            }
            if (plan2 == null || plan != null && plan2.score() <= plan.score()) continue;
            plan = plan2;
        }
        return plan;
    }

    private List<PearlIntercept.Track> d(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, int n2) {
        return PearlIntercept.forecast((Vec3d)vec3d, (Vec3d)vec3d2, (Vec3d)vec3d3, (int)n2, (PearlIntercept.World)this.R());
    }

    private String T(PearlIntercept.Plan plan) {
        if (this.Y() && !this.v()) {
            return "Fixed Delay only catches near straight up; use Instant or Solved for Look";
        }
        if (plan == null) {
            return this.v() ? "No catch: the pearl would come down first, so clear the space above you" : "No catch at this angle; aim higher or use Instant";
        }
        return String.format(Locale.ROOT, "Only %d of %d samples catch here; %s", plan.score(), plan.samples(), this.Y() ? "try another Delay or Instant" : (this.v() ? "clear the space above you" : "aim higher or use Instant"));
    }

    private void c() {
        if (InteractionController.canAim((Module)this.w)) {
            this.W(this.Y, this.W);
        }
        InteractionController.requestUse((Module)this.w, (Runnable)(this.L() ? this::A : this::X), this::H);
    }

    private boolean H() {
        Vec3d vec3d;
        if (!(this.w.isRuntimeActive() && this.P.S() == mm.l.R && this.U() == null && (this.L() ? this.W(this.Y, this.W, 2.5f) : this.z(this.Y, this.W)) && this.O(Items.ENDER_PEARL) && this.O(Items.WIND_CHARGE) && this.Y(Items.ENDER_PEARL) && !Aura.blocksUse())) {
            return false;
        }
        if (!this.L()) {
            return true;
        }
        if (!this.Y(Items.WIND_CHARGE)) {
            return false;
        }
        Vec3d vec3d2 = this.L.getEyePos();
        PearlIntercept.Plan plan = PearlIntercept.assess((List)PearlIntercept.together((Vec3d)vec3d2, (Vec3d)(vec3d = PearlIntercept.look((float)this.L.getYaw(), (float)this.L.getPitch())), (Vec3d)this.G(), (PearlIntercept.World)this.R()), (Vec3d)vec3d2, (Vec3d)this.G(), (Vec3d)vec3d, (PearlIntercept.World)this.R());
        if (plan == null || plan.reliability() < 0.6) {
            return false;
        }
        this.B = plan;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void A() {
        PearlIntercept.Plan plan = this.B;
        this.N = this.L.getEntityPos();
        boolean bl = false;
        boolean bl2 = false;
        try {
            bl = this.k(Items.ENDER_PEARL);
            if (bl) {
                bl2 = this.k(Items.WIND_CHARGE);
            }
        }
        finally {
            this.F();
        }
        if (!bl) {
            this.cancel("The pearl throw was rejected");
            return;
        }
        if (!bl2) {
            this.cancel("The wind charge was rejected after the pearl, so the pearl flies on");
            return;
        }
        this.z = plan;
        this.f = this.e;
        this.P.K(this.e, 1);
        this.P.P();
        this.g(plan);
        this.b = "Pearl and wind charge thrown together";
        BlacklistLog.info((String)"PearlCatch", (String)"Instant pair thrown at yaw {} pitch {} from {} after a turn of {}; expected catch on step {} at {} ({}/{} samples)", (Object[])new Object[]{com.blacklist.loader.features.gameplay.h.c(this.L.getYaw()), com.blacklist.loader.features.gameplay.h.c(this.L.getPitch()), com.blacklist.loader.features.gameplay.h.g(this.L.getEyePos()), this.n.summary(), plan == null ? "?" : Integer.valueOf(plan.nominal().tick()), plan == null ? "?" : com.blacklist.loader.features.gameplay.h.g(plan.nominal().point()), plan == null ? 0 : plan.score(), plan == null ? 0 : plan.samples()});
    }

    private void X() {
        this.N = this.L.getEntityPos();
        Vec3d vec3d = this.L.getEyePos();
        Vec3d vec3d2 = this.G();
        if (!this.i(Items.ENDER_PEARL)) {
            this.cancel("The pearl throw was rejected");
            return;
        }
        this.Y = this.L.getYaw();
        this.W = this.L.getPitch();
        this.H = vec3d;
        this.a = PearlIntercept.look((float)this.Y, (float)this.W);
        this.O = vec3d2;
        this.P.K(this.e, this.Y() ? ((Double)this.D.getValue()).intValue() + 1 : 21);
        this.b = this.Y() ? "Pearl thrown; wind charge in " + ((Double)this.D.getValue()).intValue() + " ticks" : "Pearl thrown; aiming the wind charge";
        BlacklistLog.info((String)"PearlCatch", (String)"Pearl thrown at yaw {} pitch {} from {} after a turn of {}", (Object[])new Object[]{com.blacklist.loader.features.gameplay.h.c(this.Y), com.blacklist.loader.features.gameplay.h.c(this.W), com.blacklist.loader.features.gameplay.h.g(vec3d), this.n.summary()});
        this.n.mark();
    }

    private void g() {
        PearlIntercept.Plan plan;
        this.S();
        if (this.o != null && this.o.isRemoved()) {
            this.cancel("The pearl came down before the wind charge");
            return;
        }
        if (this.Y()) {
            if (InteractionController.canAim((Module)this.w)) {
                this.W(this.Y, this.W);
            }
            if (this.P.h(this.e) >= (long)((Double)this.D.getValue()).intValue()) {
                InteractionController.requestUse((Module)this.w, this::u, this::z);
            }
            return;
        }
        List<PearlIntercept.Track> list = this.B();
        if (this.s == null) {
            this.s = list.get(0).landing();
        }
        if ((plan = PearlIntercept.solve(list, (Vec3d)this.L.getEyePos(), (Vec3d)this.G(), (PearlIntercept.World)this.R())) == null || plan.reliability() < 0.6) {
            this.b = "Waiting for a reliable catch line";
            return;
        }
        this.z = plan;
        float[] fArray = RotationController.toward((Vec3d)Vec3d.ZERO, (Vec3d)plan.direction());
        this.Y = fArray[0];
        this.W = MathHelper.clamp(fArray[1], -90.0f, 90.0f);
        if (InteractionController.canAim((Module)this.w)) {
            this.W(this.Y, this.W);
        }
        InteractionController.requestUse((Module)this.w, this::u, this::z);
        this.b = "Aiming wind charge";
    }

    private boolean z() {
        if (!this.w.isRuntimeActive() || this.P.S() != mm.l.c || this.U() != null || !this.O(Items.WIND_CHARGE) || !this.Y(Items.WIND_CHARGE) || Aura.blocksUse()) {
            return false;
        }
        Vec3d vec3d = PearlIntercept.look((float)this.L.getYaw(), (float)this.L.getPitch());
        PearlIntercept.Plan plan = PearlIntercept.assess(this.B(), (Vec3d)this.L.getEyePos(), (Vec3d)this.G(), (Vec3d)vec3d, (PearlIntercept.World)this.R());
        if (this.Y()) {
            this.B = plan;
            return this.P.h(this.e) == (long)((Double)this.D.getValue()).intValue() && this.z(this.Y, this.W);
        }
        if (plan == null || plan.reliability() < 0.6) {
            return false;
        }
        this.B = plan;
        return true;
    }

    private void u() {
        PearlIntercept.Plan plan = this.B;
        long l5 = this.P.h(this.e);
        if (!this.i(Items.WIND_CHARGE)) {
            this.cancel("The wind charge throw was rejected");
            return;
        }
        this.z = plan;
        this.f = this.e;
        this.P.P();
        this.g(plan);
        this.b = "Wind charge thrown";
        if (plan == null) {
            BlacklistLog.info((String)"PearlCatch", (String)"Wind charge thrown {} ticks after the pearl; no catch expected along this look", (Object[])new Object[]{l5});
        } else {
            BlacklistLog.info((String)"PearlCatch", (String)"Wind charge thrown {} ticks after the pearl at yaw {} pitch {}; expected catch on step {} at {} ({}/{} samples){}", (Object[])new Object[]{l5, com.blacklist.loader.features.gameplay.h.c(this.L.getYaw()), com.blacklist.loader.features.gameplay.h.c(this.L.getPitch()), plan.nominal().tick(), com.blacklist.loader.features.gameplay.h.g(plan.nominal().point()), plan.score(), plan.samples(), plan.nominal().burst() ? ", charge bursts on you" : ""});
        }
    }

    private void g(PearlIntercept.Plan plan) {
        if (this.I.size() >= 4) {
            this.I.remove(0);
        }
        int n2 = (plan == null ? 60 : plan.nominal().tick()) + this.l() + 20;
        d d2 = new d(new HashSet<Integer>(this.M), this.N, plan, this.s, this.e, this.e + (long)n2);
        d2.F = this.o;
        this.I.add(d2);
        this.o = null;
        this.M.clear();
        this.s = null;
    }

    private void W() {
        Iterator<d> iterator = this.I.iterator();
        while (iterator.hasNext()) {
            d d2 = iterator.next();
            if (d2.F == null) {
                d2.F = this.V(d2.Z);
            }
            EnderPearlEntity enderPearlEntity = d2.F;
            if (d2.k < 0L && enderPearlEntity != null && (enderPearlEntity.isRemoved() || this.q.world.getEntityById(enderPearlEntity.getId()) != enderPearlEntity)) {
                d2.k = this.e;
            }
            if (d2.m == null && !d2.v && d2.k < 0L && enderPearlEntity != null) {
                d2.m = PearlIntercept.track((PearlIntercept.Pearl)new PearlIntercept.Pearl(enderPearlEntity.getEntityPos(), enderPearlEntity.getVelocity(), 1 + enderPearlEntity.age), (PearlIntercept.World)this.R()).landing();
                d2.v = true;
            }
            if (d2.k >= 0L && this.e > d2.k) {
                this.U(d2);
                iterator.remove();
                continue;
            }
            if (this.e - d2.Q < 0L) continue;
            String string = enderPearlEntity == null ? "Pearl not seen; the outcome is unknown" : "No catch observed in time";
            BlacklistLog.info((String)"PearlCatch", (String)"{}, {} ticks after the wind charge", (Object[])new Object[]{string, this.e - d2.i});
            if (!this.P.Q()) {
                this.b = string;
            }
            iterator.remove();
        }
    }

    private EnderPearlEntity V(Set<Integer> set) {
        for (Entity entity : this.q.world.getEntities()) {
            EnderPearlEntity enderPearlEntity;
            if (!(entity instanceof EnderPearlEntity) || (enderPearlEntity = (EnderPearlEntity)entity).isRemoved() || enderPearlEntity.getOwner() != this.L || set.contains(enderPearlEntity.getId()) || !this.I.stream().noneMatch(d2 -> d2.F == enderPearlEntity)) continue;
            return enderPearlEntity;
        }
        return null;
    }

    private void U(d d2) {
        boolean bl;
        Vec3d vec3d = this.L.getEntityPos();
        Vec3d vec3d2 = d2.R == null ? null : d2.R.nominal().point();
        double d3 = vec3d2 == null ? Double.NaN : vec3d.distanceTo(vec3d2);
        boolean bl2 = bl = vec3d.distanceTo(d2.U) > 1.0;
        String string = d2.m != null && vec3d.distanceTo(d2.m) <= 1.0 ? "Missed: the pearl landed" : (bl && (vec3d2 == null || d3 <= 3.0) ? String.format(Locale.ROOT, "Caught %.1f blocks out, %.1f up", vec3d.distanceTo(d2.U), vec3d.y - d2.U.y) : (bl ? String.format(Locale.ROOT, "Caught %.1f blocks out, %.1f up, %.1f blocks from the predicted point (a tick of server timing)", vec3d.distanceTo(d2.U), vec3d.y - d2.U.y, d3) : "No teleport: the pearl ended near where you threw it"));
        BlacklistLog.info((String)"PearlCatch", (String)"{}; now at {}, expected {} ({} blocks off), {} ticks after the wind charge", (Object[])new Object[]{string, com.blacklist.loader.features.gameplay.h.g(vec3d), vec3d2 == null ? "unknown" : com.blacklist.loader.features.gameplay.h.g(vec3d2), Double.isNaN(d3) ? "?" : com.blacklist.loader.features.gameplay.h.c(d3), this.e - d2.i});
        if (!this.P.Q()) {
            this.b = string;
        }
    }

    private List<PearlIntercept.Track> B() {
        if (this.A != this.e || this.h == null) {
            this.h = this.d(this.H, this.a, this.O, (int)Math.max(1L, this.P.h(this.e)));
            this.A = this.e;
        }
        return this.h;
    }

    private void S() {
        if (this.o != null) {
            return;
        }
        for (Entity entity : this.q.world.getEntities()) {
            EnderPearlEntity enderPearlEntity;
            if (!(entity instanceof EnderPearlEntity) || (enderPearlEntity = (EnderPearlEntity)entity).isRemoved() || enderPearlEntity.getOwner() != this.L || this.M.contains(enderPearlEntity.getId())) continue;
            this.o = enderPearlEntity;
            BlacklistLog.debug((String)"PearlCatch", (String)"Own pearl seen {} ticks after the throw, {} client ticks old", (Object[])new Object[]{this.P.h(this.e), enderPearlEntity.age});
            return;
        }
    }

    private String U() {
        if (!InteractionController.allowed() || this.q.currentScreen != null) {
            return "Paused: a screen is open";
        }
        if (!this.q.isWindowFocused()) {
            return "Paused: the window lost focus";
        }
        if (CameraState.owner() != CameraState.Owner.PEARLCATCH && !CameraState.canAcquire((CameraState.Owner)CameraState.Owner.PEARLCATCH)) {
            return "Paused: Freecam or Freelook holds the view";
        }
        if (this.L.hasVehicle()) {
            return "Not while riding";
        }
        if (this.L.isSubmergedIn(FluidTags.WATER) || this.L.isInLava()) {
            return "Not with your head in water or lava";
        }
        return null;
    }

    private String f() {
        if (this.L.isUsingItem()) {
            return "Stop using your item first";
        }
        if (Aura.blocksUse()) {
            return "Paused while Kill Aura lowers your shield";
        }
        if (PlacementControl.slot((Item)Items.ENDER_PEARL, (boolean)true) == -1) {
            return "No ender pearls in your hotbar or hands";
        }
        if (PlacementControl.slot((Item)Items.WIND_CHARGE, (boolean)true) == -1) {
            return "No wind charges in your hotbar or hands";
        }
        if (!this.L.getAbilities().invulnerable && (double)(this.L.getHealth() + this.L.getAbsorptionAmount()) <= 5.0) {
            return "The 5 HP pearl hit would be lethal";
        }
        return null;
    }

    private boolean O(Item item2) {
        int n2 = PlacementControl.slot((Item)item2, (boolean)true);
        if (n2 == -1) {
            return false;
        }
        ItemStack itemStack = n2 == -2 ? this.L.getOffHandStack() : this.L.getInventory().getStack(n2);
        return itemStack.isItemEnabled(this.G.getEnabledFeatures()) && !this.L.getItemCooldownManager().isCoolingDown(itemStack);
    }

    private boolean Y(Item item2) {
        int n2 = PlacementControl.slot((Item)item2, (boolean)true);
        return n2 == -2 || n2 == this.L.getInventory().getSelectedSlot() || n2 >= 0 && CombatHotbarReturn.available((Module)this.w);
    }

    private boolean i(Item item2) {
        try {
            boolean bl = this.k(item2);
            return bl;
        }
        finally {
            this.F();
        }
    }

    private boolean k(Item item2) {
        Hand hand;
        int n2 = PlacementControl.slot((Item)item2, (boolean)true);
        if (n2 == -1) {
            return false;
        }
        Hand hand2 = hand = n2 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
        if (n2 >= 0 && n2 != this.L.getInventory().getSelectedSlot() && !this.g.take(this.L, n2)) {
            return false;
        }
        boolean bl = this.q.interactionManager.interactItem(this.L, hand).isAccepted();
        if (bl) {
            Swings.use((LivingEntity)this.L, (Hand)hand);
            ((CombatMinecraftAccessor)this.q).blacklistUseDelay(4);
        }
        return bl;
    }

    private void F() {
        if (!this.g.owned()) {
            return;
        }
        int n2 = this.L == null ? -1 : this.L.getInventory().getSelectedSlot();
        this.g.drop(this.q, ((Boolean)this.l.getValue()).booleanValue());
        if (this.L != null && this.L == this.q.player && this.q.interactionManager != null && n2 != this.L.getInventory().getSelectedSlot()) {
            ((LungeGameModeAccessor)this.q.interactionManager).blacklistSyncCarriedItem();
        }
    }

    private float[] b() {
        if (!CameraState.independentView()) {
            return new float[]{this.L.getYaw(), this.L.getPitch()};
        }
        return CameraState.releaseLook((float)CameraState.yaw(), (float)CameraState.pitch(), (boolean)this.q.options.getPerspective().isFrontView());
    }

    private void W(float f2, float f3) {
        CameraState.acquire((CameraState.Owner)CameraState.Owner.PEARLCATCH);
        if (CameraState.owner() != CameraState.Owner.PEARLCATCH) {
            return;
        }
        float[] fArray = this.n.step(this.L.getYaw(), this.L.getPitch(), f2, f3, ((Double)this.J.getValue()).doubleValue(), ((Boolean)this.Z.getValue()).booleanValue());
        RotationController.request((Module)this.w, (RotationController.Owner)RotationController.Owner.PEARLCATCH, (float)fArray[0], (float)fArray[1], (double)1.0);
    }

    private boolean z(float f2, float f3) {
        return this.W(f2, f3, SilentAim.tolerance((boolean)((Boolean)this.Z.getValue()), (float)0.05f, (float)RotationMath.gcd()));
    }

    private boolean W(float f2, float f3, float f4) {
        return Math.abs(MathHelper.wrapDegrees(this.L.getYaw() - f2)) <= f4 && Math.abs(this.L.getPitch() - f3) <= f4;
    }

    private Vec3d G() {
        return this.L.isOnGround() ? new Vec3d(this.F.x, 0.0, this.F.z) : this.F;
    }

    private int l() {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.q.getNetworkHandler();
        PlayerListEntry playerListEntry = clientPlayNetworkHandler == null || this.L == null ? null : clientPlayNetworkHandler.getPlayerListEntry(this.L.getUuid());
        return playerListEntry == null ? 0 : Math.max(0, Math.round((float)playerListEntry.getLatency() / 50.0f));
    }

    private PearlIntercept.World R() {
        return new PearlObstacles((World)this.G, (Entity)this.L);
    }

    private boolean v() {
        return this.p.is("Up");
    }

    private boolean Y() {
        return this.t.is("Fixed Delay");
    }

    private boolean L() {
        return this.t.is("Instant");
    }

    private static String c(double d2) {
        return String.format(Locale.ROOT, "%.2f", d2);
    }

    private static String g(Vec3d vec3d) {
        return String.format(Locale.ROOT, "(%.1f, %.1f, %.1f)", vec3d.x, vec3d.y, vec3d.z);
    }

    private void n(String string) {
        this.b = string;
        BlacklistLog.info((String)"PearlCatch", (String)"Catch refused: {}", (Object[])new Object[]{string});
    }

    public void cancel(String string) {
        boolean bl = this.P.Q();
        InteractionController.cancel((Module)this.w);
        this.F();
        this.I();
        if (bl) {
            this.b = string;
            BlacklistLog.info((String)"PearlCatch", (String)"Catch cancelled: {}", (Object[])new Object[]{string});
        }
    }

    private void I() {
        this.P.clear();
        CameraState.releaseSmoothly((CameraState.Owner)CameraState.Owner.PEARLCATCH, (CameraReturn)this.n, (double)((Double)this.Q.getValue()), (boolean)((Boolean)this.Z.getValue()));
        this.M.clear();
        this.o = null;
        this.B = null;
        this.z = null;
        this.h = null;
        this.A = -1L;
        this.s = null;
    }

    public void enable() {
        this.c = true;
        this.L = null;
        this.G = null;
        this.x = null;
        this.I.clear();
        this.f = Long.MIN_VALUE;
        this.I();
        this.b = (Integer)this.X.getValue() < 0 ? "Set a Catch Bind" : "Ready";
        BlacklistLog.info((String)"PearlCatch", (String)"Enabled; direction={}, timing={}, delay={}, turn speed={}, return speed={}, humanize={}", (Object[])new Object[]{this.p.getValue(), this.t.getValue(), ((Double)this.D.getValue()).intValue(), ((Double)this.J.getValue()).intValue(), ((Double)this.Q.getValue()).intValue(), this.Z.getValue()});
    }

    public void disable() {
        if (!this.c) {
            return;
        }
        this.c = false;
        this.cancel("Disabled");
        this.I.clear();
        this.L = null;
        this.G = null;
        BlacklistLog.info((String)"PearlCatch", (String)"Disabled; pending throws and aim released", (Object[])new Object[0]);
    }

    private static final class d {
        final Set<Integer> Z;
        final Vec3d U;
        final PearlIntercept.Plan R;
        final long i;
        final long Q;
        EnderPearlEntity F;
        Vec3d m;
        boolean v;
        long k = -1L;

        d(Set<Integer> set, Vec3d vec3d, PearlIntercept.Plan plan, Vec3d vec3d2, long l5, long l9) {
            this.Z = set;
            this.U = vec3d;
            this.R = plan;
            this.m = vec3d2;
            this.i = l5;
            this.Q = l9;
        }
    }
}

