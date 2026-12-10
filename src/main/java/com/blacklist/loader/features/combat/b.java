/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.BotPanel
 *  com.blacklist.bot.GlideModel
 *  com.blacklist.bot.GlideModel$Body
 *  com.blacklist.control.CameraReturn
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.control.CombatServices
 *  com.blacklist.control.ControlServices
 *  com.blacklist.control.ElytraControl
 *  com.blacklist.control.ElytraControl$Choice
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.InteractionGeometry
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.SilentAim
 *  com.blacklist.loader.ElytraMaceRun
 *  com.blacklist.loader.ElytraMaceRun$Host
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.ElytraMace$State
 *  com.blacklist.module.modules.combat.Mace
 *  com.blacklist.module.modules.combat.aura.AuraRotation
 *  com.blacklist.module.modules.combat.aura.RotationMath
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.bot.BotPanel;
import com.blacklist.bot.GlideModel;
import com.blacklist.control.CameraReturn;
import com.blacklist.control.CameraState;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.CombatServices;
import com.blacklist.control.ControlServices;
import com.blacklist.control.ElytraControl;
import com.blacklist.control.InteractionController;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.control.RotationController;
import com.blacklist.control.SilentAim;
import com.blacklist.loader.ElytraMaceRun;
import com.blacklist.loader.features.combat.e;
import com.blacklist.loader.features.combat.sl;
import com.blacklist.loader.features.combat.sy;
import com.blacklist.loader.features.combat.y;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.ElytraMace;
import com.blacklist.module.modules.combat.Mace;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.RotationMath;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.EntityPose;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class b
implements ElytraMaceRun {
    public static final String U = "Elytra Mace";
    public static final int da = 20;
    public static final int dT = 10;
    public static final int d6 = 1;
    public static final double D = 30.0;
    public static final double E = 45.0;
    public static final float p = -85.0f;
    public static final float c = -50.0f;
    public static final double X = -0.5;
    public static final double w = 15.0;
    public static final double z = 0.7;
    public static final double d = 60.0;
    public static final double r = 2.0;
    static final float[] T = new float[]{0.0f, -20.0f, 20.0f, -45.0f, 45.0f, -90.0f, 90.0f, -135.0f, 135.0f, 180.0f};
    static final float[] k = new float[]{25.0f, 35.0f, 45.0f, 55.0f, 65.0f, 75.0f, 85.0f};
    static final float[][] F = new float[][]{{10.0f, 5.0f}, {5.0f, 2.5f}};
    public static final int o = 80;
    public static final double dj = 6.0;
    public static final double x = 0.0;
    public static final double dQ = 0.0;
    public static final double d2 = 0.3;
    public static final double Z = 0.5;
    public static final int i = 160;
    public static final int L = 4;
    public static final int j = 30;
    public static final int I = 16;
    public static final double A = 3.0;
    public static final double d8 = 8.0;
    public static final int R = 6;
    public static final int V = 14;
    public static final double dC = 0.4;
    public static final int W = 3;
    public static final double dJ = 2.0;
    private ElytraMaceRun.Host M;
    private Module dY;
    private MinecraftClient dz;
    private NumberSetting t;
    private NumberSetting d7;
    private ElytraControl dK;
    private CombatHotbarReturn J;
    private final sl.q O = new sl.q();
    private e dO;
    private final GlideModel.Body l = new GlideModel.Body();
    private SilentAim d1;
    private boolean s;
    private ClientPlayerEntity C;
    private ClientWorld Q;
    private PlayerEntity d9;
    private ElytraMace.State u = ElytraMace.State.TAKEOFF;
    private int f;
    private int dp;
    private int h;
    private int b;
    private int Y;
    private int G;
    private int B;
    private int du;
    private int de;
    private int N;
    private int dW;
    private int S;
    private int P;
    private int e;
    private double dh;
    private Vec3d y;
    private Vec3d m = Vec3d.ZERO;
    private boolean dA;
    private float g;
    private float dB;
    private int d4;
    private boolean q;
    private boolean n;
    private double v = 30.0;
    private String H = "";
    private String K;
    private long a;

    public void attach(final ElytraMaceRun.Host host) {
        if (this.M != null) {
            return;
        }
        this.M = host;
        this.dY = host.module();
        this.dz = MinecraftClient.getInstance();
        this.t = host.dropHeight();
        this.d7 = host.minRockets();
        this.dK = new ElytraControl(this.dY);
        this.J = new CombatHotbarReturn(this.dY);
        this.d1 = new SilentAim();
        this.dO = new e(this.dY, U, this.J, new e.r(){
            final /* synthetic */ b this$0;
            {
                this.this$0 = b.this;
            }

            @Override
            public double V(ClientPlayerEntity clientPlayerEntity) {
                return this.this$0.O.X();
            }

            @Override
            public boolean P(ClientPlayerEntity clientPlayerEntity) {
                return !clientPlayerEntity.isOnGround() && this.this$0.O.p(1.5);
            }

            @Override
            public int D(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
                return this.this$0.g(clientPlayerEntity, livingEntity);
            }

            @Override
            public boolean J() {
                return false;
            }

            @Override
            public void o(String string) {
                host.status(string);
            }
        });
    }

    public boolean running() {
        return this.s;
    }

    public ElytraMace.State state() {
        return this.u;
    }

    public int cycles() {
        return this.de;
    }

    public int smashes() {
        return this.N;
    }

    public int plainHits() {
        return this.dW;
    }

    public void enable() {
        if (this.M == null) {
            return;
        }
        this.U();
        String string = this.M.takeInterruption();
        if (string != null) {
            this.u("it stopped earlier because " + string + ". Turn it on again for a new run");
            return;
        }
        String string2 = this.n();
        if (string2 != null) {
            this.u(string2);
            return;
        }
        this.A();
    }

    public void disable() {
        if (this.M == null) {
            return;
        }
        if (this.dY.isEnabled() && this.s) {
            String string = "the world, the player or the connection changed, or you died";
            this.M.interrupted(string);
            BlacklistLog.info((String)U, (String)"Interrupted in {}: {}", (Object[])new Object[]{this.u, string});
        } else if (this.s) {
            BlacklistLog.info((String)U, (String)"Turned off in {} after {} cycles, {} confirmed smashes, {} plain hits and {} undone swaps; equipment left as worn", (Object[])new Object[]{this.u, this.de, this.N, this.dW, this.S});
        }
        this.d();
    }

    public void close() {
        if (this.M == null) {
            return;
        }
        if (this.s) {
            String string = "the feature was unloaded";
            this.M.interrupted(string);
            BlacklistLog.info((String)U, (String)"Interrupted in {}: {}", (Object[])new Object[]{this.u, string});
        }
        this.d();
    }

    private String n() {
        int n2;
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        if (clientPlayerEntity == null || this.dz.world == null) {
            return "join a world first";
        }
        String string = BotPanel.running((Module)this.dY);
        if (string != null) {
            return "turn off " + string + " first; one bot runs at a time";
        }
        Module module = ElytraControl.flightClaimant();
        if (module != null && module != this.dY) {
            return "turn off " + module.getName() + " first; it is flying the elytra";
        }
        if (clientPlayerEntity.hasVehicle() || clientPlayerEntity.isTouchingWater() || clientPlayerEntity.isInLava()) {
            return "get out of the water or off your mount first";
        }
        String string2 = this.E(clientPlayerEntity);
        if (string2 != null) {
            BlacklistLog.info((String)U, (String)"Armor check: chest {}, hotbar {}, offhand {}", (Object[])new Object[]{com.blacklist.loader.features.combat.b.S(clientPlayerEntity.getEquippedStack(EquipmentSlot.CHEST)), com.blacklist.loader.features.combat.b.k(clientPlayerEntity), com.blacklist.loader.features.combat.b.S(clientPlayerEntity.getOffHandStack())});
            return string2;
        }
        int n3 = this.J();
        if (n3 < 20) {
            return "your elytra is almost broken (" + n3 + " uses left)";
        }
        this.d9 = com.blacklist.loader.features.combat.b.x(clientPlayerEntity);
        if (this.d9 == null) {
            return "no enemy player is in sight (friends are skipped)";
        }
        if (this.g(clientPlayerEntity, this.d9) < 0) {
            return "put a mace in your hotbar";
        }
        int n4 = com.blacklist.loader.features.combat.b.F(clientPlayerEntity);
        if (n4 < (n2 = ((Double)this.d7.getValue()).intValue())) {
            boolean bl = false;
            for (int i2 = 0; i2 < 9; ++i2) {
                ItemStack itemStack = clientPlayerEntity.getInventory().getStack(i2);
                if (!itemStack.isOf(Items.FIREWORK_ROCKET) || ElytraControl.plainRocket((ItemStack)itemStack)) continue;
                bl = true;
            }
            return n4 == 0 && bl ? "your hotbar rockets have firework stars, which hurt when boosting; use plain rockets" : "you need at least " + n2 + " plain rockets in your hotbar (you have " + n4 + "); your offhand keeps its totem";
        }
        if (!this.N() && !CombatServices.clearAbove((PlayerEntity)clientPlayerEntity, (int)16)) {
            return "you need open sky above you to take off";
        }
        return null;
    }

    private void A() {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        this.s = true;
        this.C = clientPlayerEntity;
        this.Q = this.dz.world;
        this.dh = clientPlayerEntity.getY();
        this.a = System.currentTimeMillis();
        ElytraControl.claimFlight((Module)this.dY);
        ElytraControl.holdChest((Module)this.dY);
        ElytraControl.holdArmor((Module)this.dY);
        com.blacklist.loader.features.combat.e.P(this.dY);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string : List.of("Mace", "ElytraHelper", "Auto Elytra Swap", "AutoArmor", "ElytraFly", "ElytraMotion")) {
            Module module = ControlServices.module((String)string);
            if (module == null || !module.isEnabled()) continue;
            arrayList.add(module.getDisplayName());
        }
        BlacklistLog.info((String)U, (String)"Started on {} at {} blocks: drop height {}, {} hotbar rockets, elytra {} uses, ping {} ticks, worn {}{}", (Object[])new Object[]{com.blacklist.loader.features.combat.b.h(this.d9), com.blacklist.loader.features.combat.b.z(clientPlayerEntity.distanceTo(this.d9)), ((Double)this.t.getValue()).intValue(), com.blacklist.loader.features.combat.b.F(clientPlayerEntity), this.J(), CombatPortSupport.roundTripTicks((ClientPlayerEntity)clientPlayerEntity), ElytraControl.wearingElytra((ClientPlayerEntity)clientPlayerEntity) ? "elytra" : "chestplate", arrayList.isEmpty() ? "" : "; paused for the run: " + String.join((CharSequence)", ", arrayList)});
        CombatServices.notifyInfo((String)U, (String)("Hunting " + com.blacklist.loader.features.combat.b.h(this.d9)));
        this.Z(this.N() ? ElytraMace.State.CLIMB : ElytraMace.State.TAKEOFF);
    }

    private void d() {
        boolean bl = this.s;
        this.s = false;
        InteractionController.cancel((Module)this.dY);
        this.dK.reset();
        if (bl && this.dz != null && this.dz.player != null) {
            this.J.drop(this.dz, true);
        }
        ElytraControl.releaseFlight((Module)this.dY);
        ElytraControl.releaseChest((Module)this.dY);
        ElytraControl.releaseArmor((Module)this.dY);
        com.blacklist.loader.features.combat.e.x(this.dY);
        CameraState.releaseSmoothly((CameraState.Owner)CameraState.Owner.ELYTRAMACE, (CameraReturn)this.M.returnTurn(), (double)35.0, (boolean)true);
        this.U();
    }

    private void U() {
        this.C = null;
        this.Q = null;
        this.d9 = null;
        this.u = ElytraMace.State.TAKEOFF;
        this.dp = 0;
        this.f = 0;
        this.du = -1000;
        this.G = -1000;
        this.Y = -1000;
        this.b = -1000;
        this.h = -1000;
        this.d4 = 0;
        this.e = 0;
        this.P = 0;
        this.S = 0;
        this.dW = 0;
        this.N = 0;
        this.de = 0;
        this.B = 0;
        this.y = null;
        this.m = Vec3d.ZERO;
        this.dA = false;
        this.K = null;
        this.H = "";
        this.M.status("");
        this.O.reset();
        this.dO.reset();
        this.d1.reset();
    }

    private void u(String string) {
        BlacklistLog.info((String)U, (String)"Not started: {}", (Object[])new Object[]{string});
        CombatServices.notifyWarning((String)U, (String)com.blacklist.loader.features.combat.b.m(string));
        this.M.finalStatus("Not started: " + string);
        this.dY.disable();
    }

    private void S(String string) {
        BlacklistLog.info((String)U, (String)"Stopped in {}: {}; {} cycles, {} confirmed smashes, {} plain hits, {} undone swaps, {} rockets, {} miss aborts in {}s", (Object[])new Object[]{this.u, string, this.de, this.N, this.dW, this.S, this.P, this.e, (System.currentTimeMillis() - this.a) / 1000L});
        CombatServices.notifyInfo((String)U, (String)com.blacklist.loader.features.combat.b.m(string));
        this.M.finalStatus("Stopped: " + string);
        this.dY.disable();
    }

    private void k(String string) {
        if (this.P()) {
            this.S(string);
            return;
        }
        if (this.K == null) {
            BlacklistLog.info((String)U, (String)"Stopping once the glide is open again: {}", (Object[])new Object[]{string});
        }
        this.K = string;
        if (this.u == ElytraMace.State.FALL || this.u == ElytraMace.State.DROP) {
            this.Z(ElytraMace.State.RECOVER);
        }
    }

    private boolean P() {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        if (clientPlayerEntity.isOnGround() || this.N() && ElytraControl.wearingElytra((ClientPlayerEntity)clientPlayerEntity)) {
            return true;
        }
        return !this.Q(clientPlayerEntity, 3.0) && clientPlayerEntity.getVelocity().y <= 0.1;
    }

    public void tick() {
        if (this.M == null) {
            return;
        }
        this.dK.tick();
        this.dA = false;
        if (!this.s) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        if (clientPlayerEntity == null || clientPlayerEntity != this.C || this.dz.world != this.Q) {
            this.S("the world or the player changed");
            return;
        }
        if (!clientPlayerEntity.isAlive()) {
            this.S("you died");
            return;
        }
        ++this.f;
        double d2 = clientPlayerEntity.getY();
        this.O.T(d2 - this.dh, clientPlayerEntity.isOnGround(), clientPlayerEntity.isGliding());
        this.dh = d2;
        this.dO.Y(clientPlayerEntity);
        this.B(clientPlayerEntity);
        e.s s10 = this.dO.h(clientPlayerEntity, "the next smash comes on the next cycle");
        if (s10 == com.blacklist.loader.features.combat.e.s.y) {
            this.O.g();
            ++this.N;
        } else if (s10 == com.blacklist.loader.features.combat.e.s.k) {
            ++this.dW;
        }
        if (!this.q()) {
            return;
        }
        if (this.K != null && this.P()) {
            this.S(this.K);
            return;
        }
        if (this.u == ElytraMace.State.TAKEOFF || this.u == ElytraMace.State.CLIMB || this.u == ElytraMace.State.DIVE) {
            int n2;
            int n3;
            int n4 = com.blacklist.loader.features.combat.b.F(clientPlayerEntity);
            if (n4 < (n3 = ((Double)this.d7.getValue()).intValue())) {
                this.k("fewer than " + n3 + " plain rockets are left in your hotbar");
                if (!this.s) {
                    return;
                }
            }
            if ((n2 = this.J()) < 20) {
                this.k("the elytra is worn down to " + n2 + " uses");
                if (!this.s) {
                    return;
                }
            }
        }
        if (CameraState.free()) {
            this.M.status("Paused while Freecam is on");
            return;
        }
        if (!this.o()) {
            this.M.status("Paused: " + String.valueOf(CameraState.owner()) + " has the view");
            return;
        }
        switch (this.u) {
            case TAKEOFF: {
                this.S();
                break;
            }
            case CLIMB: {
                this.W();
                break;
            }
            case DIVE: {
                this.k();
                break;
            }
            case DROP: {
                this.Q();
                break;
            }
            case FALL: {
                this.m();
                break;
            }
            case RECOVER: {
                this.M();
            }
        }
        if (this.s) {
            this.E();
        }
    }

    private boolean q() {
        PlayerEntity playerEntity = this.d9;
        if (playerEntity.isDead()) {
            this.S(com.blacklist.loader.features.combat.b.h(playerEntity) + " died");
            return false;
        }
        if (playerEntity.isRemoved() || playerEntity.getEntityWorld() != this.dz.world || this.dz.world.getEntityById(playerEntity.getId()) != playerEntity) {
            this.k(com.blacklist.loader.features.combat.b.h(playerEntity) + " is gone (left, logged out or out of range)");
            return this.s;
        }
        return true;
    }

    private boolean o() {
        if (CameraState.owner() == CameraState.Owner.ELYTRAMACE) {
            return true;
        }
        if (!CameraState.canAcquire((CameraState.Owner)CameraState.Owner.ELYTRAMACE)) {
            return false;
        }
        CameraState.acquire((CameraState.Owner)CameraState.Owner.ELYTRAMACE);
        return CameraState.owner() == CameraState.Owner.ELYTRAMACE;
    }

    private void Z(ElytraMace.State state) {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        if (state != this.u || this.f == 0) {
            double d2 = clientPlayerEntity.getY() - this.d9.getY();
            BlacklistLog.info((String)U, (String)"{} -> {} at {}: {} above {}, {} across, {} rockets, server fall {}{}", (Object[])new Object[]{this.u, state, clientPlayerEntity.getBlockPos().toShortString(), com.blacklist.loader.features.combat.b.z(d2), com.blacklist.loader.features.combat.b.h(this.d9), com.blacklist.loader.features.combat.b.z(this.N(clientPlayerEntity)), com.blacklist.loader.features.combat.b.F(clientPlayerEntity), com.blacklist.loader.features.combat.b.z(this.O.X()), this.K == null ? "" : ", stopping: " + this.K});
        }
        if (state == ElytraMace.State.TAKEOFF && this.u != ElytraMace.State.TAKEOFF) {
            this.B = 0;
        }
        if (state == ElytraMace.State.FALL) {
            this.H = "";
            this.q = false;
        }
        if (this.u == ElytraMace.State.FALL && state != ElytraMace.State.FALL) {
            ++this.de;
        }
        this.u = state;
        this.dp = this.f;
    }

    private int B() {
        return this.f - this.dp;
    }

    private void S() {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        if (this.N()) {
            this.Z(ElytraMace.State.CLIMB);
            return;
        }
        if (!ElytraControl.wearingElytra((ClientPlayerEntity)clientPlayerEntity)) {
            this.M.status("Putting the elytra on");
            this.S(this.v(), "elytra for the takeoff");
            return;
        }
        this.M.status("Taking off");
        float f2 = this.o(clientPlayerEntity);
        this.n(f2, -88.0f, 30.0);
        if (clientPlayerEntity.isOnGround()) {
            if (this.f - this.G < 14) {
                return;
            }
            if (this.B >= 5) {
                this.S("it could not take off here; it needs open sky above you");
                return;
            }
            if (Math.abs(clientPlayerEntity.getPitch() + 88.0f) <= 12.0f) {
                this.dK.pressJump();
                this.Y = this.G = this.f;
                ++this.B;
                BlacklistLog.debug((String)U, (String)"Takeoff jump {}", (Object[])new Object[]{this.B});
            }
            return;
        }
        if (this.f - this.G <= 14 && clientPlayerEntity.getVelocity().y < 0.12 && this.Q(clientPlayerEntity, 0.4)) {
            this.a();
        }
    }

    private void W() {
        boolean bl;
        boolean bl2;
        if (!this.w()) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        double d2 = this.q(clientPlayerEntity);
        this.D(clientPlayerEntity);
        int n2 = this.l();
        double d3 = com.blacklist.loader.features.combat.b.g(this.l, -85.0f, n2, com.blacklist.loader.features.combat.b.d(clientPlayerEntity));
        this.M.status("Climbing to " + (int)d2);
        boolean bl3 = bl2 = n2 <= 0 && clientPlayerEntity.getVelocity().y < 0.25 && clientPlayerEntity.getY() >= this.r() + 6.0 + 3.0;
        if (clientPlayerEntity.getY() >= d2 || bl2) {
            this.Z(ElytraMace.State.DIVE);
            return;
        }
        this.n(clientPlayerEntity.getYaw(), -85.0f, 30.0);
        boolean bl4 = bl = clientPlayerEntity.getVelocity().y < -0.5 && clientPlayerEntity.getPitch() <= -30.0f;
        if (this.V() && (bl || Math.abs(clientPlayerEntity.getPitch() - -85.0f) < 15.0f && d3 < d2)) {
            this.T();
        }
    }

    private double q(ClientPlayerEntity clientPlayerEntity) {
        return this.d9.getY() + (Double)this.t.getValue() + Math.min(60.0, Math.max(15.0, this.N(clientPlayerEntity) * 0.7));
    }

    private double r() {
        return this.d9.getY() + (Double)this.t.getValue() - 6.0;
    }

    public static double g(GlideModel.Body body, float f2, int n2, double d2) {
        GlideModel.Body body2 = new GlideModel.Body().copy(body);
        double d3 = body2.y;
        for (int i2 = 0; i2 < 200; ++i2) {
            body2.pitch = MathHelper.clamp(GlideModel.approach((float)body2.pitch, (float)f2, (float)30.0f), -90.0f, 90.0f);
            sl.z(body2, d2);
            if (n2-- > 0) {
                GlideModel.boost((GlideModel.Body)body2);
            }
            d3 = Math.max(d3, body2.y);
            if (n2 <= 0 && body2.vy < 0.0) break;
        }
        return d3;
    }

    private void k() {
        Object object;
        if (!this.w()) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        double d2 = clientPlayerEntity.getY() - this.d9.getY();
        double d3 = (Double)this.t.getValue();
        this.D(clientPlayerEntity);
        sl.l l5 = this.x();
        int n2 = this.n(clientPlayerEntity);
        sl.c c2 = this.z(sl.d(this.l, com.blacklist.loader.features.combat.b.d(clientPlayerEntity), n2, l5, com.blacklist.loader.features.combat.b.T(clientPlayerEntity), clientPlayerEntity.getEntityInteractionRange(), 160), this.l, n2, l5, clientPlayerEntity, 0.0);
        if (d2 <= d3 + 2.0 && this.l() <= 0) {
            boolean bl;
            GlideModel.Body simulated = new GlideModel.Body().copy(this.l);
            sl.z(simulated, com.blacklist.loader.features.combat.b.d(clientPlayerEntity));
            sl.c c3 = this.z(sl.d(simulated, com.blacklist.loader.features.combat.b.d(clientPlayerEntity), n2, l5, com.blacklist.loader.features.combat.b.T(clientPlayerEntity), clientPlayerEntity.getEntityInteractionRange(), 160), simulated, n2, l5, clientPlayerEntity, 0.0);
            double d4 = d2 <= d3 ? 0.5 : 0.3;
            boolean bl2 = c2.W() && c2.X() >= 0.0 && c2.X() <= d4;
            boolean bl3 = bl = c3.W() && Math.abs(c3.X() - 0.0) < Math.abs(c2.X() - 0.0);
            if (bl2 && (d2 <= d3 || !bl)) {
                BlacklistLog.info((String)U, (String)"Drop point: {} above the target, forecast strike in {} ticks, {} from center, fall {}, lag {} ticks", (Object[])new Object[]{com.blacklist.loader.features.combat.b.z(d2), c2.N(), com.blacklist.loader.features.combat.b.z(c2.X()), com.blacklist.loader.features.combat.b.z(c2.e()), n2});
                this.Z(ElytraMace.State.DROP);
                this.Q();
                return;
            }
        }
        if (clientPlayerEntity.getY() < this.r()) {
            BlacklistLog.info((String)U, (String)"The dive passed Drop Height without a drop point, {} across; climbing again", (Object[])new Object[]{com.blacklist.loader.features.combat.b.z(this.N(clientPlayerEntity))});
            this.Z(ElytraMace.State.CLIMB);
            return;
        }
        float[] targetAngles = com.blacklist.loader.features.combat.b.O(this.l, com.blacklist.loader.features.combat.b.d(clientPlayerEntity), n2, l5, com.blacklist.loader.features.combat.b.T(clientPlayerEntity), clientPlayerEntity.getEntityInteractionRange(), this.d9.getY() + d3, this.o(clientPlayerEntity));
        this.n(targetAngles[0], targetAngles[1], 30.0);
        this.M.status("Diving at " + com.blacklist.loader.features.combat.b.h(this.d9) + ", " + (int)d2 + " above, " + (int)this.N(clientPlayerEntity) + " across");
    }

    public static float[] O(GlideModel.Body body, double d2, int n2, sl.l l5, double d3, double d4, double d5, float f2) {
        float f3 = f2;
        float f4 = k[k.length - 1];
        double d6 = Double.MAX_VALUE;
        GlideModel.Body body2 = new GlideModel.Body();
        for (float f7 : T) {
            for (float f5 : k) {
                double d7 = com.blacklist.loader.features.combat.b.D(body2, body, d2, n2, l5, d3, d4, d5, f2 + f7, f5) + (double)Math.abs(f7) * 5.0E-4;
                if (!(d7 < d6)) continue;
                d6 = d7;
                f3 = f2 + f7;
                f4 = f5;
            }
        }
        for (float[] fArray : F) {
            float f6 = f3;
            float f7 = f4;
            for (float f8 : new float[]{0.0f, -fArray[0], fArray[0]}) {
                for (float f9 : new float[]{0.0f, -fArray[1], fArray[1]}) {
                    float f10;
                    double d8;
                    if (f8 == 0.0f && f9 == 0.0f || !((d8 = com.blacklist.loader.features.combat.b.D(body2, body, d2, n2, l5, d3, d4, d5, f6 + f8, f10 = MathHelper.clamp(f7 + f9, k[0], 90.0f)) + (double)Math.abs(MathHelper.wrapDegrees(f6 + f8 - f2)) * 5.0E-4) < d6)) continue;
                    d6 = d8;
                    f3 = f6 + f8;
                    f4 = f10;
                }
            }
        }
        return new float[]{f3, f4};
    }

    private static double D(GlideModel.Body body, GlideModel.Body body2, double d2, int n2, sl.l l5, double d3, double d4, double d5, float f2, float f3) {
        int n3;
        body.copy(body2);
        for (n3 = 0; (body.y > d5 || n3 == 0) && n3 < 80; ++n3) {
            body.yaw = GlideModel.approach((float)body.yaw, (float)f2, (float)30.0f);
            body.pitch = MathHelper.clamp(GlideModel.approach((float)body.pitch, (float)f3, (float)30.0f), -90.0f, 90.0f);
            sl.z(body, d2);
        }
        if (body.y > d5) {
            return 100.0 + (body.y - d5);
        }
        sl.c c2 = sl.d(body, d2, n2, com.blacklist.loader.features.combat.b.B(l5, n3), d3, d4, 160);
        return (c2.W() ? c2.X() : 10.0 + c2.C()) + (double)n3 * 0.002;
    }

    private static sl.l B(sl.l l5, int n2) {
        return new sl.l(l5.k(n2), l5.t(), l5.Z(n2), l5.w(), l5.V(), l5.i(), l5.E());
    }

    private void Q() {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        if (!ElytraControl.wearingElytra((ClientPlayerEntity)clientPlayerEntity)) {
            this.Z(ElytraMace.State.FALL);
            return;
        }
        if (this.du >= this.dp && this.du < this.f) {
            if (!this.a("the drop")) {
                this.Z(ElytraMace.State.DIVE);
            }
            return;
        }
        if (this.B() > 4) {
            BlacklistLog.info((String)U, (String)"The swap did not go out in {} ticks; diving on", (Object[])new Object[]{4});
            this.Z(ElytraMace.State.DIVE);
            return;
        }
        this.M.status("Ending the glide");
        this.n(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), 30.0);
        int n2 = this.Y();
        int n3 = this.g(clientPlayerEntity, this.d9);
        if (n2 < 0) {
            BlacklistLog.info((String)U, (String)"No chestplate in the hotbar at the drop {} ticks in; chest {}, hotbar {}", (Object[])new Object[]{this.B(), clientPlayerEntity.getEquippedStack(EquipmentSlot.CHEST).getItem(), com.blacklist.loader.features.combat.b.k(clientPlayerEntity)});
            this.S("no chestplate is left in your hotbar");
            return;
        }
        if (n3 < 0) {
            this.S("no usable mace is left in your hotbar");
            return;
        }
        InteractionController.requestUse((Module)this.dY, () -> {
            if (ElytraControl.wearFromHotbar((MinecraftClient)this.dz, (ClientPlayerEntity)this.dz.player, (CombatHotbarReturn)this.J, (int)n2, (int)n3) && !ElytraControl.wearingElytra((ClientPlayerEntity)this.dz.player)) {
                this.du = this.f;
                BlacklistLog.info((String)U, (String)"Glide ended: chestplate from hotbar slot {}, mace in slot {}, holding {}, {} above the target", (Object[])new Object[]{n2 + 1, n3 + 1, this.dz.player.getMainHandStack().getItem(), com.blacklist.loader.features.combat.b.z(this.dz.player.getY() - this.d9.getY())});
            }
        }, () -> this.s && this.u == ElytraMace.State.DROP && this.dz.player == this.C);
    }

    private void m() {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        e.s s10 = this.dO.G();
        if (s10 == com.blacklist.loader.features.combat.e.s.y || s10 == com.blacklist.loader.features.combat.e.s.k || s10 == com.blacklist.loader.features.combat.e.s.g) {
            this.Z(ElytraMace.State.RECOVER);
            return;
        }
        if (clientPlayerEntity.isOnGround()) {
            BlacklistLog.info((String)U, (String)"Landed {} {} above the target and {} across, holding {}; server fall was {}, last gate: {}", (Object[])new Object[]{this.dO.Z() ? "with the smash unanswered" : "without a smash", com.blacklist.loader.features.combat.b.z(clientPlayerEntity.getY() - this.d9.getY()), com.blacklist.loader.features.combat.b.z(this.N(clientPlayerEntity)), clientPlayerEntity.getMainHandStack().getItem(), com.blacklist.loader.features.combat.b.z(this.O.X()), this.H.isEmpty() ? "none" : this.H});
            this.dO.n();
            this.Z(ElytraMace.State.TAKEOFF);
            return;
        }
        if (ElytraControl.wearingElytra((ClientPlayerEntity)clientPlayerEntity)) {
            if (this.f - this.du <= 30 && this.a("the fall")) {
                return;
            }
            this.Z(ElytraMace.State.RECOVER);
            return;
        }
        if (this.dO.h()) {
            this.dO.Q(this.dz);
            return;
        }
        if (clientPlayerEntity.isGliding()) {
            this.M.status("Waiting for the glide to end");
            this.n(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), 30.0);
            if (this.B() > 30) {
                BlacklistLog.info((String)U, (String)"Still gliding {} ticks after the swap; recovering", (Object[])new Object[]{this.B()});
                this.B("the glide did not end");
            }
            return;
        }
        if (!this.q) {
            this.q = true;
            int n2 = this.f - this.du;
            if (n2 > 0 && n2 <= 30) {
                if (n2 != this.d4) {
                    BlacklistLog.info((String)U, (String)"The glide ended {} ticks after the swap; drop forecasts use that lag", (Object[])new Object[]{n2});
                }
                this.d4 = n2;
            }
        }
        Vec3d vec3d = clientPlayerEntity.getEyePos().add(clientPlayerEntity.getVelocity());
        Box box = this.d9.getBoundingBox();
        Vec3d vec3d2 = new Vec3d(box.getCenter().x, MathHelper.clamp(vec3d.y - 0.5, box.minY + 0.2, box.maxY - 0.05), box.getCenter().z);
        float[] fArray = RotationController.toward((Vec3d)vec3d, (Vec3d)vec3d2);
        this.n(fArray[0], fArray[1], 45.0);
        boolean bl = this.n = this.L(clientPlayerEntity) < 8.0;
        if (this.r(clientPlayerEntity)) {
            return;
        }
        if (this.dO.Z()) {
            return;
        }
        this.D(clientPlayerEntity);
        sl.l l5 = this.x();
        sl.c c2 = this.z(sl.N(this.l, com.blacklist.loader.features.combat.b.d(clientPlayerEntity), 0, l5, com.blacklist.loader.features.combat.b.T(clientPlayerEntity), clientPlayerEntity.getEntityInteractionRange(), 160, this.O.X()), this.l, 0, l5, clientPlayerEntity, this.O.X());
        if (!c2.W() && this.L(clientPlayerEntity) > clientPlayerEntity.getEntityInteractionRange()) {
            this.B("the target left reach, closest " + com.blacklist.loader.features.combat.b.z(c2.C()));
            return;
        }
        if (!c2.W() && c2.x() <= 6) {
            this.B("the ground comes before a smash");
        }
    }

    private boolean r(ClientPlayerEntity clientPlayerEntity) {
        EntityHitResult entityHitResult = CombatPortSupport.crosshairHit((MinecraftClient)this.dz);
        boolean bl = entityHitResult != null && entityHitResult.getEntity() == this.d9;
        int n2 = this.g(clientPlayerEntity, this.d9);
        String string = sy.J(CombatPortSupport.actedThisTick((ClientPlayerEntity)clientPlayerEntity), CombatPortSupport.clickPending((MinecraftClient)this.dz), CombatPortSupport.rightClickComing((MinecraftClient)this.dz), RotationController.hasOwner() && !RotationController.owns((RotationController.Owner)RotationController.Owner.ELYTRAMACE), CombatPortSupport.handsFree((MinecraftClient)this.dz, (ClientPlayerEntity)clientPlayerEntity), clientPlayerEntity.getVelocity().y < 0.0, this.O.p(1.5), this.O.X(), 1.5, this.dO.U() && !this.dO.Z(), this.dO.Z(), n2 >= 0, bl);
        if (string != null) {
            this.h(string, clientPlayerEntity);
            return false;
        }
        this.H = "";
        boolean bl2 = CombatPortSupport.shieldBlocks((LivingEntity)this.d9, (ClientPlayerEntity)clientPlayerEntity);
        boolean bl3 = CombatPortSupport.shieldBroken((LivingEntity)this.d9);
        sy.n n3 = sy.B(com.blacklist.loader.features.combat.b.i(), bl2, bl3, CombatPortSupport.shieldBreakerSlot((ClientPlayerEntity)clientPlayerEntity) >= 0, true);
        if (n3 == sy.n.I && com.blacklist.loader.features.combat.y.d(clientPlayerEntity, this.d9) || n3 == sy.n.A) {
            this.dO.z(this.dz, clientPlayerEntity, this.d9, n3);
            return true;
        }
        if (n3 == sy.n.b && bl2 && !bl3) {
            this.h("raised shield and no axe in the hotbar", clientPlayerEntity);
            return false;
        }
        if (n3 != sy.n.b) {
            this.dO.z(this.dz, clientPlayerEntity, this.d9, n3);
            return true;
        }
        return this.dO.v(this.dz, clientPlayerEntity, entityHitResult, this.d9, ", server fall " + com.blacklist.loader.features.combat.b.z(this.O.X()) + ", cycle " + (this.de + 1));
    }

    private void h(String string, ClientPlayerEntity clientPlayerEntity) {
        this.M.status("Smash held: " + string);
        if (string.equals(this.H)) {
            return;
        }
        this.H = string;
        BlacklistLog.info((String)U, (String)"Smash held: {}; server fall {}, speed {}, {} blocks to {}", (Object[])new Object[]{string, com.blacklist.loader.features.combat.b.z(this.O.X()), com.blacklist.loader.features.combat.b.z(clientPlayerEntity.getVelocity().y), com.blacklist.loader.features.combat.b.z(this.L(clientPlayerEntity)), com.blacklist.loader.features.combat.b.h(this.d9)});
    }

    private boolean a(String string) {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        ++this.S;
        BlacklistLog.info((String)U, (String)"The chestplate swap was undone during {} {} ticks after it went out ({} of {} this run): chest {}, hotbar {}, gliding {}, {} above the target. The server or a plugin put the elytra back", (Object[])new Object[]{string, this.f - this.du, this.S, 3, com.blacklist.loader.features.combat.b.S(clientPlayerEntity.getEquippedStack(EquipmentSlot.CHEST)), com.blacklist.loader.features.combat.b.k(clientPlayerEntity), clientPlayerEntity.isGliding(), com.blacklist.loader.features.combat.b.z(clientPlayerEntity.getY() - this.d9.getY())});
        this.du = -1000;
        if (this.S < 3) {
            return false;
        }
        this.k("the server keeps undoing the chestplate swap in flight, so the glide cannot end for the smash");
        return !this.s;
    }

    private void B(ClientPlayerEntity clientPlayerEntity) {
        Vec3d vec3d = clientPlayerEntity.getEntityPos();
        if (this.y != null && (this.u == ElytraMace.State.DROP || this.u == ElytraMace.State.FALL) && com.blacklist.loader.features.combat.b.s(vec3d.subtract(this.y), this.m)) {
            BlacklistLog.info((String)U, (String)"The server moved you {} blocks in {} (a setback or teleport): server fall mirror {}, {} above the target", (Object[])new Object[]{com.blacklist.loader.features.combat.b.z(vec3d.distanceTo(this.y)), this.u, com.blacklist.loader.features.combat.b.z(this.O.X()), com.blacklist.loader.features.combat.b.z(clientPlayerEntity.getY() - this.d9.getY())});
        }
        this.y = vec3d;
        this.m = clientPlayerEntity.getVelocity();
    }

    public static boolean s(Vec3d vec3d, Vec3d vec3d2) {
        return vec3d.length() > 2.0 && vec3d.subtract(vec3d2).length() > 2.0;
    }

    private void B(String string) {
        ++this.e;
        BlacklistLog.info((String)U, (String)"Miss abort: {}; server fall {}, {} above the target", (Object[])new Object[]{string, com.blacklist.loader.features.combat.b.z(this.O.X()), com.blacklist.loader.features.combat.b.z(this.dz.player.getY() - this.d9.getY())});
        this.dO.n();
        this.Z(ElytraMace.State.RECOVER);
    }

    private void M() {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        if (clientPlayerEntity.isOnGround()) {
            if (this.K != null) {
                this.S(this.K);
                return;
            }
            this.Z(ElytraMace.State.TAKEOFF);
            return;
        }
        if (!ElytraControl.wearingElytra((ClientPlayerEntity)clientPlayerEntity)) {
            this.M.status("Putting the elytra back on");
            this.n(clientPlayerEntity.getYaw(), -50.0f, 30.0);
            this.dK.holdJumpReleased();
            if (this.f - this.du >= 2) {
                this.S(this.v(), "elytra back on");
            }
            return;
        }
        if (this.N()) {
            if (this.K != null) {
                this.S(this.K);
                return;
            }
            this.Z(ElytraMace.State.CLIMB);
            this.W();
            return;
        }
        this.M.status("Reopening the glide");
        this.n(clientPlayerEntity.getYaw(), -50.0f, 30.0);
        if (!clientPlayerEntity.hasStatusEffect(StatusEffects.LEVITATION) && this.f - this.du >= 1) {
            this.a();
        }
    }

    private boolean w() {
        if (this.N()) {
            return true;
        }
        this.Z(this.dz.player.isOnGround() ? ElytraMace.State.TAKEOFF : ElytraMace.State.RECOVER);
        return false;
    }

    private void S(int n2, String string) {
        if (n2 < 0) {
            this.k("no " + (string.startsWith("elytra") ? "usable elytra" : "chestplate") + " is left in your hotbar");
            return;
        }
        InteractionController.requestUse((Module)this.dY, () -> {
            int n3 = this.dz.player.getInventory().getSelectedSlot();
            if (ElytraControl.wearFromHotbar((MinecraftClient)this.dz, (ClientPlayerEntity)this.dz.player, (CombatHotbarReturn)this.J, (int)n2, (int)n3)) {
                this.du = this.f;
                BlacklistLog.info((String)U, (String)"Wore the {} from hotbar slot {}", (Object[])new Object[]{string, n2 + 1});
            }
        }, () -> this.s && this.dz.player == this.C && !ElytraControl.wearingElytra((ClientPlayerEntity)this.dz.player));
    }

    private void a() {
        if (this.f - this.Y >= 2) {
            this.dK.pressJump();
            this.Y = this.f;
        } else {
            this.dK.holdJumpReleased();
        }
    }

    private void T() {
        ElytraControl.Choice choice = ElytraControl.choose((ClientPlayerEntity)this.dz.player, (int)1);
        int n2 = choice.rocket() == null ? 1 : Math.max(0, choice.rocket().duration());
        this.dK.requestRocket(() -> this.s && this.N() && this.dz.player == this.C, 4.0, 1, () -> {
            this.h = this.f;
            this.b = this.f + GlideModel.boostTicks((int)n2);
            ++this.P;
        });
    }

    private boolean V() {
        return this.N() && this.dK.hasUsableRocket() && this.f - this.h >= 10 && !this.Z() && !this.dz.player.isUsingItem();
    }

    private boolean Z() {
        if (this.f < this.b - 12 && this.f - this.h < 4) {
            return true;
        }
        if (this.f - this.h > 80) {
            return false;
        }
        return ElytraControl.boosting((ClientPlayerEntity)this.dz.player);
    }

    private int l() {
        return this.Z() ? Math.max(0, this.b - this.f) : 0;
    }

    private void n(float f2, float f3, double d2) {
        this.n = false;
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        this.g = clientPlayerEntity.getYaw() + MathHelper.wrapDegrees(f2 - clientPlayerEntity.getYaw());
        this.dB = MathHelper.clamp(f3, -90.0f, 90.0f);
        this.v = d2;
        this.dA = true;
    }

    private void E() {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        if (!this.dA || !InteractionController.canAim((Module)this.dY) || CameraState.owner() != CameraState.Owner.ELYTRAMACE) {
            return;
        }
        float[] fArray = this.d1.step(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), this.g, this.dB, this.v, !this.n);
        if (this.n) {
            AuraRotation auraRotation = RotationMath.gcdStep((AuraRotation)new AuraRotation(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch()), (AuraRotation)new AuraRotation(fArray[0], fArray[1]));
            fArray = new float[]{auraRotation.yaw, auraRotation.pitch};
        }
        RotationController.request((Module)this.dY, (RotationController.Owner)RotationController.Owner.ELYTRAMACE, (float)fArray[0], (float)fArray[1], (double)1.0);
    }

    private boolean N() {
        return this.dz.player.isGliding() && !this.dz.player.isOnGround() && !this.dz.player.isTouchingWater();
    }

    private boolean Q(ClientPlayerEntity clientPlayerEntity, double d2) {
        return this.dz.world.isSpaceEmpty(clientPlayerEntity, clientPlayerEntity.getBoundingBox().stretch(0.0, -d2, 0.0));
    }

    private double C(double d2, double d3, double d4, double d5) {
        double d6 = Double.NEGATIVE_INFINITY;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (double d7 : new double[]{-0.3, 0.3}) {
            block1: for (double d8 : new double[]{-0.3, 0.3}) {
                for (int i2 = MathHelper.floor(d4); i2 >= MathHelper.floor(d5); --i2) {
                    mutable.set(MathHelper.floor(d2 + d7), i2, MathHelper.floor(d3 + d8));
                    VoxelShape voxelShape = this.dz.world.getBlockState(mutable).getCollisionShape(this.dz.world, mutable);
                    if (voxelShape.isEmpty()) continue;
                    d6 = Math.max(d6, (double)i2 + voxelShape.getMax(Direction.Axis.Y));
                    continue block1;
                }
            }
        }
        return d6;
    }

    private sl.c z(sl.c c2, GlideModel.Body body, int n2, sl.l l5, ClientPlayerEntity clientPlayerEntity, double d2) {
        double d3 = this.C(c2.v(), c2.P(), body.y, this.d9.getY() - 1.0);
        if (d3 <= this.d9.getY() + 0.5) {
            return c2;
        }
        return sl.K(body, com.blacklist.loader.features.combat.b.d(clientPlayerEntity), n2, l5, com.blacklist.loader.features.combat.b.T(clientPlayerEntity), clientPlayerEntity.getEntityInteractionRange(), 160, d2, d3);
    }

    private double F() {
        return this.d9.getY() + (Double)this.t.getValue();
    }

    private double N(ClientPlayerEntity clientPlayerEntity) {
        return Math.hypot(this.d9.getX() - clientPlayerEntity.getX(), this.d9.getZ() - clientPlayerEntity.getZ());
    }

    private double L(ClientPlayerEntity clientPlayerEntity) {
        return InteractionGeometry.distance((Vec3d)clientPlayerEntity.getEyePos(), (Box)this.d9.getBoundingBox());
    }

    private float o(ClientPlayerEntity clientPlayerEntity) {
        return this.N(clientPlayerEntity) < 1.0 ? clientPlayerEntity.getYaw() : GlideModel.yawToward((double)clientPlayerEntity.getX(), (double)clientPlayerEntity.getZ(), (double)this.d9.getX(), (double)this.d9.getZ());
    }

    private sl.l x() {
        return sl.l.R(this.d9.getX(), this.d9.getY(), this.d9.getZ(), this.d9.getX() - this.d9.lastX, this.d9.getZ() - this.d9.lastZ);
    }

    private static double T(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.getEyeHeight(EntityPose.STANDING);
    }

    private int n(ClientPlayerEntity clientPlayerEntity) {
        return this.d4 > 0 ? this.d4 : CombatPortSupport.roundTripTicks((ClientPlayerEntity)clientPlayerEntity) + 1;
    }

    private void D(ClientPlayerEntity clientPlayerEntity) {
        Vec3d vec3d = clientPlayerEntity.getVelocity();
        this.l.set(clientPlayerEntity.getX(), clientPlayerEntity.getY(), clientPlayerEntity.getZ(), vec3d.x, vec3d.y, vec3d.z, clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
    }

    private static double d(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.hasStatusEffect(StatusEffects.SLOW_FALLING) && clientPlayerEntity.getVelocity().y <= 0.0 ? 0.01 : 0.08;
    }

    private static PlayerEntity x(ClientPlayerEntity clientPlayerEntity) {
        PlayerEntity playerEntity = null;
        double d2 = Double.MAX_VALUE;
        for (PlayerEntity playerEntity2 : clientPlayerEntity.getEntityWorld().getPlayers()) {
            double d3;
            if (playerEntity2 == clientPlayerEntity || !CombatPortSupport.enemy((ClientPlayerEntity)clientPlayerEntity, (Entity)playerEntity2) || !((d3 = clientPlayerEntity.squaredDistanceTo(playerEntity2)) < d2)) continue;
            d2 = d3;
            playerEntity = playerEntity2;
        }
        return playerEntity;
    }

    private String E(ClientPlayerEntity clientPlayerEntity) {
        boolean bl;
        ItemStack itemStack = clientPlayerEntity.getEquippedStack(EquipmentSlot.CHEST);
        boolean bl2 = itemStack.isOf(Items.ELYTRA);
        boolean bl3 = bl = ElytraControl.chestRank((ItemStack)itemStack) > 0;
        if (!bl2 && !bl) {
            return itemStack.isEmpty() ? "wear your elytra or a chestplate first; nothing is on your chest" : "wear your elytra or a chestplate; " + com.blacklist.loader.features.combat.b.S(itemStack) + " on your chest is neither";
        }
        if (bl2) {
            if (this.Y() >= 0) {
                return null;
            }
            return ElytraControl.bestSlot((ClientPlayerEntity)clientPlayerEntity, ElytraControl::chestRank, (boolean)false) >= 0 ? "move your chestplate into the hotbar; it is in your inventory and the bot never clicks inventory slots" : "put a chestplate in your hotbar to swap to for the fall";
        }
        if (this.v() >= 0) {
            return null;
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!clientPlayerEntity.getInventory().getStack(i2).isOf(Items.ELYTRA)) continue;
            return "the elytra in your hotbar is about to break; repair it or use another";
        }
        return ElytraControl.bestSlot((ClientPlayerEntity)clientPlayerEntity, ElytraControl::elytraScore, (boolean)false) >= 0 ? "move your elytra into the hotbar; it is in your inventory and the bot never clicks inventory slots" : "put an elytra in your hotbar to fly with";
    }

    private static String S(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return "nothing";
        }
        String string = itemStack.getItem().toString();
        return itemStack.isDamageable() ? string + " (" + (itemStack.getMaxDamage() - itemStack.getDamage()) + " uses)" : string;
    }

    private int Y() {
        return ElytraControl.bestSlot((ClientPlayerEntity)this.dz.player, ElytraControl::chestRank, (boolean)true);
    }

    private int v() {
        return ElytraControl.bestSlot((ClientPlayerEntity)this.dz.player, ElytraControl::elytraScore, (boolean)true);
    }

    private int J() {
        ClientPlayerEntity clientPlayerEntity = this.dz.player;
        ItemStack itemStack = clientPlayerEntity.getEquippedStack(EquipmentSlot.CHEST);
        if (itemStack.isOf(Items.ELYTRA)) {
            return ElytraControl.elytraScore((ItemStack)itemStack);
        }
        int n2 = this.v();
        return n2 < 0 ? 0 : ElytraControl.elytraScore((ItemStack)clientPlayerEntity.getInventory().getStack(n2));
    }

    private static String k(ClientPlayerEntity clientPlayerEntity) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = clientPlayerEntity.getInventory().getStack(i2);
            if (itemStack.isEmpty()) continue;
            stringBuilder.append(i2 + 1).append('=').append(itemStack.getItem()).append(' ');
        }
        return stringBuilder.toString().trim();
    }

    private static int F(ClientPlayerEntity clientPlayerEntity) {
        int n2 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = clientPlayerEntity.getInventory().getStack(i2);
            if (!ElytraControl.plainRocket((ItemStack)itemStack)) continue;
            n2 += itemStack.getCount();
        }
        return n2;
    }

    private int g(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        ItemStack itemStack = clientPlayerEntity.getMainHandStack();
        if (itemStack.isOf(Items.MACE) && !itemStack.willBreakNextUse()) {
            return clientPlayerEntity.getInventory().getSelectedSlot();
        }
        Mace mace = Mace.getInstance();
        return com.blacklist.loader.features.combat.e.Z(clientPlayerEntity, livingEntity, true, mace != null && mace.prefersWindBurst());
    }

    private static String i() {
        Mace mace = Mace.getInstance();
        return mace == null ? "Same Tick" : mace.stunSlamMode();
    }

    public PlayerInput steeringKeys(MinecraftClient minecraftClient) {
        if (this.M == null || !this.s || minecraftClient.player == null || minecraftClient.player != this.C) {
            return null;
        }
        return new PlayerInput(false, false, false, false, this.dK.jumpPressedNow(), false, false);
    }

    private static String h(Entity entity) {
        return com.blacklist.loader.features.combat.e.W(entity);
    }

    private static String z(double d2) {
        return com.blacklist.loader.features.combat.e.E(d2);
    }

    private static String m(String string) {
        return string.isEmpty() ? string : Character.toUpperCase(string.charAt(0)) + string.substring(1);
    }
}

