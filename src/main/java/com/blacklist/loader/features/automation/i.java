/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.BotPanel
 *  com.blacklist.bot.BotPanel$Command
 *  com.blacklist.bot.BotPanel$HudCard
 *  com.blacklist.bot.ElytraPilot
 *  com.blacklist.bot.ElytraPilot$State
 *  com.blacklist.bot.GlideModel
 *  com.blacklist.bot.GlideModel$Body
 *  com.blacklist.control.CameraMovement
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.ControlServices
 *  com.blacklist.control.ElytraControl
 *  com.blacklist.control.ElytraControl$Choice
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.MovementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.gui.NotificationManager
 *  com.blacklist.gui.NotificationManager$NotifType
 *  com.blacklist.world.TunnelMotion
 *  com.blacklist.loader.PilotFlight
 *  com.blacklist.loader.PilotFlight$Settings
 *  com.blacklist.module.Module
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.module.setting.StringSetting
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.Theme
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 */
package com.blacklist.loader.features.automation;

import com.blacklist.bot.BotPanel;
import com.blacklist.bot.ElytraPilot;
import com.blacklist.bot.GlideModel;
import com.blacklist.control.CameraMovement;
import com.blacklist.control.CameraState;
import com.blacklist.control.ControlServices;
import com.blacklist.control.ElytraControl;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.gui.NotificationManager;
import com.blacklist.world.TunnelMotion;
import com.blacklist.loader.PilotFlight;
import com.blacklist.loader.features.automation.g;
import com.blacklist.loader.features.automation.o;
import com.blacklist.loader.features.automation.p;
import com.blacklist.loader.features.automation.t;
import com.blacklist.loader.features.automation.x;
import com.blacklist.loader.features.automation.z6;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.fluid.FluidState;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.registry.RegistryKey;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;

public final class i
implements PilotFlight {
    public static final int v = 2;
    public static final int qq = 10;
    public static final double q5 = 10.0;
    public static final double M = 110.0;
    public static final double qz = 72.0;
    public static final double qn = 30.0;
    public static final int c = 6;
    public static final int Q = 4;
    public static final int qI = 400;
    public static final int qE = 3600;
    public static final double qR = 1500.0;
    public static final int qk = 200;
    private StringSetting eV;
    private NumberSetting Z;
    private BooleanSetting A;
    private BooleanSetting qZ;
    private BooleanSetting f;
    private BooleanSetting q_;
    private ModeSetting D;
    private BooleanSetting qf;
    private NumberSetting H;
    private BooleanSetting J;
    private NumberSetting qp;
    private ModeSetting qr;
    private ModeSetting qv;
    private final t y = new t("Auto Elytra Pilot");
    private ElytraControl m;
    private final x qb = new x();
    private final x.l qJ = new x.l();
    private final GlideModel.Body W = new GlideModel.Body();
    private final TunnelMotion qV = new TunnelMotion();
    private g q7;
    private final Map<Long, Integer> n = new HashMap<Long, Integer>();
    private final List<Vec3d> qA = new ArrayList<Vec3d>();
    private final List<Vec3d> qW = new ArrayList<Vec3d>();
    private ElytraPilot.State q2 = ElytraPilot.State.PREPARE;
    private e qQ = com.blacklist.loader.features.automation.i.e.e;
    private h qS = com.blacklist.loader.features.automation.i.h.Y;
    private double qP;
    private double qu;
    private boolean k;
    private Object qY;
    private Object g;
    private Object pV;
    private RegistryKey<World> qw;
    private int U;
    private int qy;
    private int x;
    private int qg = -1000;
    private int q4 = -1000;
    private int qO;
    private x.j qh;
    private x.v X;
    private int u = -1000;
    private int qD;
    private int q9;
    private Vec3d qx;
    private boolean i;
    private boolean q6;
    private double qK = Double.MAX_VALUE;
    private int qT;
    private int C = -1000;
    private int E = -1000;
    private int qN = 3;
    private int S = -1000;
    private int qj = -1000;
    private int qm;
    private int qM;
    private Float qc;
    private boolean I;
    private float V;
    private float b;
    private boolean P;
    private boolean L;
    private boolean o;
    private int t = Integer.MIN_VALUE;
    private int s = -1;
    private Vec3d r;
    private int Y;
    private int qF;
    private int B;
    private int d;
    private int qG = -1000;
    private float j = 20.0f;
    private int qi = -1000;
    private Vec3d q;
    private Vec3d qa;
    private int qs;
    private int z;
    private double q1;
    private double F;
    private double K;
    private long qC;
    private String ql = "";
    private String qU;
    private String qo;
    private long T;
    private int q8;
    private int R;
    private final EnumSet<o.a> G = EnumSet.noneOf(o.a.class);
    private String qe = "";
    private int l = -10000;
    private int q0;
    private int qH;
    private ElytraPilot qL;
    private MinecraftClient O = MinecraftClient.getInstance();
    private final List<o.a> q3 = new ArrayList<o.a>();
    private long w;
    private int a;
    private boolean qB;
    public static final double N = 48.0;
    private int hV = Integer.MIN_VALUE;
    private int qd = -1000;

    private MinecraftClient vp() {
        this.O = MinecraftClient.getInstance();
        return this.O;
    }

    private boolean V() {
        return this.O != null && this.O.player != null && this.O.world != null;
    }

    private boolean P() {
        return this.qL.ready();
    }

    private String v5() {
        return this.qL.waitReason();
    }

    private void Y(String string) {
        this.qL.status(string);
    }

    private String vJ() {
        return this.qL.getStatus();
    }

    private String U() {
        return this.qL.getName();
    }

    private boolean u() {
        return this.qL.isRuntimeActive();
    }

    private boolean s() {
        return this.qL.isEnabled();
    }

    private void I() {
        this.qL.disable();
    }

    private boolean b() {
        return this.qL.allowsScreenInteractions();
    }

    public void attach(ElytraPilot elytraPilot, PilotFlight.Settings settings) {
        this.qL = elytraPilot;
        this.O = MinecraftClient.getInstance();
        this.eV = settings.destination();
        this.Z = settings.flightHeight();
        this.A = settings.autoMending();
        this.qZ = settings.logOff();
        this.f = settings.waypointLine();
        this.q_ = settings.statusCard();
        this.D = settings.notifications();
        this.qf = settings.autoBuyRockets();
        this.H = settings.rocketStacks();
        this.J = settings.autoBuyXp();
        this.qp = settings.xpStacks();
        this.qr = settings.priceLimit();
        this.qv = settings.tripBudget();
        this.m = new ElytraControl((Module)elytraPilot).holdRockets(true);
        this.q7 = new g((Module)elytraPilot);
    }

    public void close() {
        if (this.qL == null) {
            return;
        }
        if (this.k) {
            BlacklistLog.info((String)this.U(), (String)"Pilot closed mid-trip in {}; flight, rockets, eating and buying released", (Object[])new Object[]{this.q2});
        }
        this.q7.reset();
        this.m.reset();
        this.z();
        InteractionController.cancel((Module)this.qL);
    }

    public void turnOff(Runnable runnable) {
        this.qU = null;
        runnable.run();
    }

    public List<BotPanel.Command> commands() {
        return List.of(new BotPanel.Command("Set the destination", "Fly to where you look", this::vt), new BotPanel.Command("Set the destination", "Remember where you stand", this::E), new BotPanel.Command("Set the destination", "Clear destination", this::i), new BotPanel.Command("Buying on DonutSMP", "Buy rockets and XP now", this::vE));
    }

    private String vt() {
        String string;
        Vec3d vec3d;
        double d2;
        Vec3d vec3d2;
        if (!this.V()) {
            return "Join a world first.";
        }
        if (this.u()) {
            return "Turn the pilot off before changing the destination.";
        }
        Vec3d vec3d3 = this.O.player.getEyePos();
        BlockHitResult blockHitResult = this.O.world.raycast(new RaycastContext(vec3d3, vec3d3.add((vec3d2 = this.O.player.getRotationVector()).multiply(d2 = Math.max(64.0, (double)this.O.options.getClampedViewDistance() * 16.0))), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.ANY, this.O.player));
        if (blockHitResult.getType() == HitResult.Type.BLOCK) {
            vec3d = blockHitResult.getPos();
            string = "the block you look at";
        } else {
            Vec3d vec3d4 = new Vec3d(vec3d2.x, 0.0, vec3d2.z);
            if (vec3d4.lengthSquared() < 1.0E-6) {
                return "Look toward the horizon, not straight up or down.";
            }
            vec3d = this.O.player.getEntityPos().add(vec3d4.normalize().multiply(1000.0));
            string = "1,000 blocks along your view (nothing loaded is in sight there)";
        }
        this.eV.setValue(ElytraPilot.formatDestination((double)vec3d.x, (double)vec3d.z));
        this.K();
        double d3 = Math.hypot(vec3d.x - this.O.player.getX(), vec3d.z - this.O.player.getZ());
        BlacklistLog.info((String)this.U(), (String)"Destination set from the view to {} ({} blocks)", (Object[])new Object[]{this.eV.getValue(), ElytraPilot.blocks((double)d3)});
        return "Destination " + ((String)this.eV.getValue()).replace(' ', ',').replace(",", ", ") + ", " + string + ", " + ElytraPilot.blocks((double)d3) + " blocks away.";
    }

    private String E() {
        if (!this.V()) {
            return "Join a world first.";
        }
        if (this.u()) {
            return "Turn the pilot off before changing the destination.";
        }
        this.eV.setValue(ElytraPilot.formatDestination((double)this.O.player.getX(), (double)this.O.player.getZ()));
        this.K();
        return "Destination set to where you stand: " + ((String)this.eV.getValue()).replace(" ", ", ") + ". Fly away and turn the pilot on to come back.";
    }

    private String vE() {
        if (!this.V()) {
            return "Join a world first.";
        }
        if (this.u()) {
            return "The pilot buys on its own during a trip.";
        }
        if (!this.q3.isEmpty()) {
            return "Already buying; move to stop it.";
        }
        if (!((Boolean)this.qf.getValue()).booleanValue() && !((Boolean)this.J.getValue()).booleanValue()) {
            return "Turn on Auto Buy Rockets or Auto Buy XP Bottles first.";
        }
        if (!this.O.player.isOnGround() || this.O.player.getVelocity().horizontalLength() > 0.01) {
            return "Stand still on the ground first.";
        }
        if (((Boolean)this.qf.getValue()).booleanValue()) {
            this.q3.add(com.blacklist.loader.features.automation.o.a.P);
        }
        if (((Boolean)this.J.getValue()).booleanValue()) {
            this.q3.add(com.blacklist.loader.features.automation.o.a.i);
        }
        this.w = 0L;
        this.a = 0;
        BlacklistLog.info((String)this.U(), (String)"Buying now: {}", (Object[])new Object[]{this.q3});
        return "Buying " + ((Boolean)this.qf.getValue() != false ? "rockets" : "") + (this.q3.size() == 2 ? " and " : "") + ((Boolean)this.J.getValue() != false ? "XP bottles" : "") + " on /ah, at most " + ((String)this.qr.getValue()).toLowerCase(Locale.ROOT) + " prices and " + com.blacklist.loader.features.automation.o.w(com.blacklist.loader.features.automation.o.C((String)this.qv.getValue())) + ". Moving stops it.";
    }

    public void clientTick() {
        this.S();
    }

    public void chat(Text text) {
        if (this.y.running()) {
            com.blacklist.loader.features.automation.t.A(text);
        }
    }

    private void S() {
        String string;
        boolean bl;
        if (this.q3.isEmpty()) {
            return;
        }
        if (!this.V() || this.u()) {
            this.y.l("the restock was interrupted");
            this.q3.clear();
            return;
        }
        if (this.G()) {
            this.y.l("you moved");
            this.X("Stopped buying: you moved.");
            return;
        }
        o.a a2 = this.q3.getFirst();
        boolean bl2 = bl = a2 == com.blacklist.loader.features.automation.o.a.P;
        if (!this.y.running()) {
            long l5;
            int n2 = bl ? ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) : this.T();
            int n3 = (bl ? this.v2() : this.g()) - n2;
            long l9 = com.blacklist.loader.features.automation.o.C((String)this.qv.getValue());
            long l10 = l5 = l9 < 0L ? -1L : Math.max(0L, l9 - this.w);
            if (n3 <= 0 || l5 == 0L) {
                this.q3.removeFirst();
                if (this.q3.isEmpty()) {
                    this.X((String)null);
                }
                return;
            }
            this.y.X(a2, n3, com.blacklist.loader.features.automation.o.O((String)this.qr.getValue(), a2), l5);
            return;
        }
        if (this.y.tick() == com.blacklist.loader.features.automation.t.i.S) {
            return;
        }
        this.w += this.y.T();
        this.a += this.y.r();
        String string2 = string = bl ? "rockets" : "XP bottles";
        if (this.y.r() > 0) {
            this.f(NotificationManager.NotifType.SUCCESS, "Bought " + this.y.r() + " " + string + " for " + com.blacklist.loader.features.automation.o.w(this.y.T()));
        }
        if (this.y.state() == com.blacklist.loader.features.automation.t.i.w) {
            this.f(NotificationManager.NotifType.WARNING, "Could not buy " + string + ": " + this.y.D());
        }
        this.q3.removeFirst();
        if (this.q3.isEmpty() || this.y.k()) {
            this.X((String)null);
        }
    }

    private void X(String string) {
        this.q3.clear();
        String string2 = string != null ? string : (this.a == 0 ? "Bought nothing." : "Done buying: " + this.a + " items for " + com.blacklist.loader.features.automation.o.w(this.w) + ".");
        BlacklistLog.info((String)this.U(), (String)"Buying now ended: {}", (Object[])new Object[]{string2});
        this.m(string2.substring(0, 1).toLowerCase(Locale.ROOT) + string2.substring(1));
    }

    private String i() {
        if (this.u()) {
            return "Turn the pilot off before clearing the destination.";
        }
        this.eV.setValue("");
        this.K();
        return "Destination cleared.";
    }

    private void K() {
        ControlServices.saveProfileLater();
    }

    public String summary() {
        double[] dArray = ElytraPilot.parseDestination((String)((String)this.eV.getValue()));
        if (dArray == null) {
            return ((String)this.eV.getValue()).isBlank() ? "Type a destination as X Z, or press Fly to where you look." : "\"" + (String)this.eV.getValue() + "\" is not a destination; type it as X Z, for example 1200 -3400.";
        }
        String string = "Destination: " + ElytraPilot.formatDestination((double)dArray[0], (double)dArray[1]).replace(" ", ", ");
        if (!this.V()) {
            return string + ".";
        }
        double d2 = Math.hypot(dArray[0] - this.O.player.getX(), dArray[1] - this.O.player.getZ());
        if (!this.u() || !this.k) {
            return string + ", " + ElytraPilot.blocks((double)d2) + " blocks away. Turn the pilot on to fly there.";
        }
        return string + ". " + this.n() + ".";
    }

    public String detail() {
        if (!this.V()) {
            return "Needs an elytra and firework rockets in your offhand or hotbar.";
        }
        ItemStack itemStack = this.O.player.getEquippedStack(EquipmentSlot.CHEST);
        String string = itemStack.isOf(Items.ELYTRA) ? "elytra " + com.blacklist.loader.features.automation.g.n(itemStack) + " of " + itemStack.getMaxDamage() + " uses" + (com.blacklist.loader.features.automation.g.Y(itemStack) ? " (Mending)" : "") : (this.v() >= 0 ? "elytra in your hotbar, not worn yet" : "no elytra worn");
        return "Rockets " + ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) + ", XP bottles " + this.T() + ", " + string + ".";
    }

    public void enable(Runnable runnable) {
        runnable.run();
        this.z();
        if (this.qU != null) {
            String string = this.qU;
            this.qU = null;
            this.M("it stopped earlier because " + string + ". Turn it on again to fly from here");
            return;
        }
        double[] dArray = ElytraPilot.parseDestination((String)((String)this.eV.getValue()));
        if (dArray == null) {
            this.M(((String)this.eV.getValue()).isBlank() ? "type a destination as X Z first" : "type the destination as X Z, for example 1200 -3400");
            return;
        }
        String string = BotPanel.running((Module)this.qL);
        if (string != null) {
            this.M("turn off " + string + " first; one bot runs at a time");
            return;
        }
        Module module = ElytraControl.flightClaimant();
        if (module != null && module != this.qL) {
            this.M("turn off " + module.getName() + " first; it is flying the elytra");
            return;
        }
        if (this.O.world.getRegistryKey() == World.NETHER) {
            this.M("it flies in the Overworld and the End, not the Nether");
            return;
        }
        if (!this.X() && this.v() < 0) {
            this.M("wear an elytra, or put one in your hotbar");
            return;
        }
        int n2 = ElytraControl.usableRockets((ClientPlayerEntity)this.O.player);
        if (n2 == 0 && !((Boolean)this.qf.getValue()).booleanValue()) {
            ElytraControl.Choice choice = ElytraControl.choose((ClientPlayerEntity)this.O.player, (int)0);
            this.M(choice.starsOnly() ? "your rockets have firework stars, which hurt when boosting; use plain rockets" : (this.B() ? "put firework rockets in your offhand or hotbar; the pilot never clicks inventory slots" : "you need firework rockets in your offhand or hotbar"));
            return;
        }
        this.qP = Math.floor(dArray[0]) + 0.5;
        this.qu = Math.floor(dArray[1]) + 0.5;
        double d2 = this.o();
        if (d2 <= 30.0) {
            this.M("you are already at the destination");
            return;
        }
        this.k = true;
        ElytraControl.claimFlight((Module)this.qL);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string2 : List.of("ElytraFly", "ElytraHelper", "ElytraMotion")) {
            Module module2 = ControlServices.module((String)string2);
            if (module2 == null || !module2.isEnabled()) continue;
            arrayList.add(string2);
        }
        if (!arrayList.isEmpty()) {
            BlacklistLog.info((String)this.U(), (String)"{} paused while the pilot flies", (Object[])new Object[]{String.join((CharSequence)", ", arrayList)});
        }
        this.qY = this.O.world;
        this.g = this.O.player;
        this.pV = this.O.getNetworkHandler() == null ? null : this.O.getNetworkHandler().getConnection();
        this.qw = this.O.world.getRegistryKey();
        this.qC = System.currentTimeMillis();
        this.F = d2;
        this.q0 = n2;
        this.j = this.O.player.getHealth();
        this.q = this.O.player.getEntityPos();
        this.q7.J();
        this.X(ElytraPilot.State.PREPARE);
        this.f(NotificationManager.NotifType.INFO, "Flying to " + ElytraPilot.formatDestination((double)this.qP, (double)this.qu).replace(" ", ", ") + " (" + ElytraPilot.blocks((double)d2) + " blocks)");
        this.m("flying to " + ElytraPilot.formatDestination((double)this.qP, (double)this.qu).replace(" ", ", ") + ", " + ElytraPilot.blocks((double)d2) + " blocks, at height " + ((Double)this.Z.getValue()).intValue() + " with " + n2 + " rockets.");
        ArrayList arrayList2 = new ArrayList();
        double d3 = d2 / 1000.0 * 2.6 + 5.0;
        if ((double)n2 < d3 && !((Boolean)this.qf.getValue()).booleanValue()) {
            arrayList2.add("about " + (int)Math.ceil(d3) + " rockets are needed and you have " + n2 + "; it lands safely when they run out");
        }
        if (this.B()) {
            arrayList2.add("rockets in your main inventory are not used, only the offhand and hotbar");
        }
        if (!arrayList.isEmpty()) {
            arrayList2.add(String.join((CharSequence)" and ", arrayList) + (arrayList.size() == 1 ? " pauses" : " pause") + " while the pilot flies and resumes after it lands");
        }
        ItemStack itemStack2 = this.O.player.getEquippedStack(EquipmentSlot.CHEST);
        if (((Boolean)this.A.getValue()).booleanValue() && itemStack2.isOf(Items.ELYTRA) && com.blacklist.loader.features.automation.g.Y(itemStack2) && this.T() == 0 && !((Boolean)this.J.getValue()).booleanValue() && (double)com.blacklist.loader.features.automation.g.n(itemStack2) < ElytraPilot.neededUses((double)d2) / (double)(1 + this.vS()) + (double)this.vP()) {
            arrayList2.add("no XP bottles in the hotbar to mend the elytra with on the way");
        }
        if (itemStack2.isOf(Items.ELYTRA) && !com.blacklist.loader.features.automation.g.Y(itemStack2) && this.v() < 0 && (double)com.blacklist.loader.features.automation.g.n(itemStack2) < ElytraPilot.neededUses((double)d2)) {
            arrayList2.add("the elytra has " + com.blacklist.loader.features.automation.g.n(itemStack2) + " uses left, no Mending and no spare, so it may land early");
        }
        if (com.blacklist.loader.features.automation.g.E(itemStack -> itemStack.get(DataComponentTypes.FOOD) != null) < 0) {
            arrayList2.add("no food in the hotbar");
        }
        if (((Boolean)this.qf.getValue()).booleanValue() || ((Boolean)this.J.getValue()).booleanValue()) {
            arrayList2.add("it may buy " + ((Boolean)this.qf.getValue() != false ? "rockets" : "") + ((Boolean)this.qf.getValue() != false && (Boolean)this.J.getValue() != false ? " and " : "") + ((Boolean)this.J.getValue() != false ? "XP bottles" : "") + " from /ah on the ground, at most " + ((String)this.qr.getValue()).toLowerCase(Locale.ROOT) + " prices and " + com.blacklist.loader.features.automation.o.w(com.blacklist.loader.features.automation.o.C((String)this.qv.getValue())) + " this trip");
        }
        if (!arrayList2.isEmpty()) {
            this.m("heads up: " + String.join((CharSequence)"; ", arrayList2) + ".");
        }
        BlacklistLog.info((String)this.U(), (String)"Started: to {} from {}, {} blocks, height {}, {} rockets, elytra {} uses, {}", (Object[])new Object[]{ElytraPilot.formatDestination((double)this.qP, (double)this.qu), this.O.player.getBlockPos().toShortString(), ElytraPilot.blocks((double)d2), ((Double)this.Z.getValue()).intValue(), n2, this.vg(), this.qw});
    }

    public void disable(Runnable runnable) {
        if (this.s() && this.k) {
            this.qU = "the world, the player or the connection changed mid-flight";
            BlacklistLog.info((String)this.U(), (String)"Interrupted in {} after {} blocks: {}", (Object[])new Object[]{this.q2, ElytraPilot.blocks((double)this.q1), this.qU});
        }
        runnable.run();
        this.q7.reset();
        this.m.reset();
        this.z();
        if (this.qo != null) {
            this.Y(this.qo);
            this.qo = null;
        }
    }

    private void z() {
        ElytraControl.releaseFlight((Module)this.qL);
        this.y.l("the trip ended");
        this.T = 0L;
        this.R = 0;
        this.q8 = 0;
        this.G.clear();
        this.k = false;
        this.pV = null;
        this.g = null;
        this.qY = null;
        this.qw = null;
        this.q2 = ElytraPilot.State.PREPARE;
        this.qQ = com.blacklist.loader.features.automation.i.e.e;
        this.qS = com.blacklist.loader.features.automation.i.h.Y;
        this.x = 0;
        this.qy = 0;
        this.U = 0;
        this.u = -1000;
        this.q4 = -1000;
        this.qg = -1000;
        this.qO = 0;
        this.qh = null;
        this.X = null;
        this.q9 = 0;
        this.qD = 0;
        this.qx = null;
        this.q6 = false;
        this.i = false;
        this.qK = Double.MAX_VALUE;
        this.qT = 0;
        this.S = -1000;
        this.E = -1000;
        this.C = -1000;
        this.qN = 3;
        this.qj = -1000;
        this.qM = 0;
        this.qm = 0;
        this.qc = null;
        this.I = true;
        this.P = false;
        this.o = false;
        this.L = false;
        this.t = Integer.MIN_VALUE;
        this.s = -1;
        this.r = null;
        this.d = 0;
        this.B = 0;
        this.qF = 0;
        this.Y = 0;
        this.qG = -1000;
        this.qi = -1000;
        this.qa = null;
        this.q = null;
        this.qs = 0;
        this.z = 0;
        this.K = 0.0;
        this.F = 0.0;
        this.q1 = 0.0;
        this.ql = "";
        this.qA.clear();
        this.qW.clear();
        this.n.clear();
        this.qV.reset();
        this.qH = 0;
        this.q0 = 0;
        this.hV = Integer.MIN_VALUE;
        this.qd = -1000;
    }

    private void M(String string) {
        BlacklistLog.info((String)this.U(), (String)"Not started: {}", (Object[])new Object[]{string});
        this.m("not started, " + string + ".");
        NotificationManager.getInstance().push("Auto Elytra Pilot", com.blacklist.loader.features.automation.i.f(string), NotificationManager.NotifType.WARNING);
        this.Y("Not started: " + string);
        this.qo = this.vJ();
        this.I();
    }

    public void tick() {
        this.m.tick();
        this.o = false;
        this.L = false;
        this.P = false;
        if (!this.k) {
            return;
        }
        if (this.O.world != this.qY || this.O.player != this.g) {
            this.x(false, "the world or the player changed");
            return;
        }
        if (this.O.world.getRegistryKey() != this.qw) {
            this.x(false, "you changed dimension");
            return;
        }
        if (!this.O.player.isAlive()) {
            this.x(false, "you died");
            return;
        }
        ++this.U;
        this.t = this.O.player.age;
        this.vu();
        if (CameraState.free()) {
            this.Y("Paused while Freecam is on");
            return;
        }
        if (this.G()) {
            this.qV.reset();
            this.Y("Paused while you steer");
            return;
        }
        if (!this.vw() && !this.v7()) {
            switch (this.q2) {
                case PREPARE: {
                    this.m();
                    break;
                }
                case TAKEOFF: {
                    this.vU();
                    break;
                }
                case CLIMB: {
                    this.c();
                    break;
                }
                case CRUISE: {
                    this.vh();
                    break;
                }
                case DESCEND: {
                    this.j();
                    break;
                }
                case LAND: {
                    this.vc();
                    break;
                }
                case SERVICE: {
                    this.w();
                    break;
                }
                case ARRIVED: {
                    this.t();
                    break;
                }
                case STOPPED: {
                    this.Y();
                }
            }
        }
        if (this.s() && this.k) {
            this.y();
        }
    }

    private boolean G() {
        return this.O.isWindowFocused() && z6.O() == null && (MovementControl.physicalKeyDown((KeyBinding)this.O.options.forwardKey) || MovementControl.physicalKeyDown((KeyBinding)this.O.options.backKey) || MovementControl.physicalKeyDown((KeyBinding)this.O.options.leftKey) || MovementControl.physicalKeyDown((KeyBinding)this.O.options.rightKey) || MovementControl.physicalKeyDown((KeyBinding)this.O.options.jumpKey));
    }

    private void X(ElytraPilot.State state) {
        if (state == ElytraPilot.State.LAND && this.q2 != ElytraPilot.State.LAND) {
            this.u = -1000;
            this.qD = 0;
        }
        if (state == ElytraPilot.State.SERVICE && this.q2 != ElytraPilot.State.SERVICE) {
            this.qS = com.blacklist.loader.features.automation.i.h.Y;
            this.G.clear();
        }
        if (state == ElytraPilot.State.TAKEOFF) {
            this.qm = 0;
            ++this.qM;
            this.qc = null;
            this.qx = null;
            this.q9 = 0;
            this.q4 = -1000;
            this.qO = 0;
            if (this.qQ != com.blacklist.loader.features.automation.i.e.D) {
                this.qQ = com.blacklist.loader.features.automation.i.e.e;
            }
        }
        if (state == ElytraPilot.State.CRUISE) {
            this.qM = 0;
        }
        if (state == ElytraPilot.State.DESCEND && this.q2 != ElytraPilot.State.DESCEND) {
            this.qK = Double.MAX_VALUE;
            this.qT = this.U;
        }
        if (state != ElytraPilot.State.DESCEND) {
            this.q6 = false;
        }
        if (state != this.q2) {
            BlacklistLog.info((String)this.U(), (String)"{} -> {} at {} ({} blocks to go, job {})", (Object[])new Object[]{this.q2, state, this.O.player.getBlockPos().toShortString(), ElytraPilot.blocks((double)this.o()), this.qQ});
        }
        this.q2 = state;
        this.qy = this.U;
    }

    private int vz() {
        return this.U - this.qy;
    }

    private void m() {
        if (this.O.player.isTouchingWater()) {
            this.vN();
            return;
        }
        if (this.F()) {
            this.X(ElytraPilot.State.CLIMB);
            return;
        }
        if (!this.O.player.isOnGround()) {
            this.Y("Waiting to land");
            return;
        }
        this.Y("Getting ready");
        if (!this.X()) {
            if (this.M()) {
                return;
            }
            this.x(false, "there is no usable elytra left");
            return;
        }
        if (this.o() <= 30.0) {
            this.qQ = com.blacklist.loader.features.automation.i.e.e;
            this.X(ElytraPilot.State.ARRIVED);
            return;
        }
        if (this.vz() < 4) {
            return;
        }
        h h2 = this.S(true);
        if (h2 != com.blacklist.loader.features.automation.i.h.Y) {
            this.qQ = com.blacklist.loader.features.automation.i.e.K;
            this.X(ElytraPilot.State.SERVICE);
            return;
        }
        if (ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) == 0) {
            this.x(false, this.v1());
            return;
        }
        int n2 = this.vg();
        if (n2 >= 0 && n2 < 30) {
            this.x(false, "the elytra is almost broken and cannot be mended here");
            return;
        }
        if (this.qM >= 6) {
            this.x(false, "it could not take off here; it needs open sky above you");
            return;
        }
        this.qQ = com.blacklist.loader.features.automation.i.e.e;
        this.X(ElytraPilot.State.TAKEOFF);
    }

    private void vU() {
        if (this.O.player.isTouchingWater()) {
            this.vN();
            return;
        }
        if (this.F()) {
            this.X(ElytraPilot.State.CLIMB);
            return;
        }
        if (!this.X()) {
            this.X(ElytraPilot.State.PREPARE);
            return;
        }
        if (!this.m.hasUsableRocket()) {
            this.X(ElytraPilot.State.PREPARE);
            return;
        }
        this.Y("Taking off");
        if (this.O.player.isOnGround()) {
            if (this.U - this.qj < 14) {
                return;
            }
            if (this.qm >= 5) {
                this.x(false, "it could not take off here; it needs open sky above you");
                return;
            }
            this.I = this.Q(16);
            if (!this.I) {
                this.qc = this.vG();
                if (this.qc == null) {
                    this.x(false, "there is no open sky to take off from; stand somewhere open");
                    return;
                }
            }
            float f2 = this.I ? this.O.player.getYaw() : this.qc.floatValue();
            float f3 = this.I ? -88.0f : -35.0f;
            this.X(f2, f3);
            this.m.takeRocket(3);
            if (Math.abs(MathHelper.wrapDegrees(f2 - this.O.player.getYaw())) <= 10.0f && Math.abs(f3 - this.O.player.getPitch()) <= 10.0f) {
                this.m.pressJump();
                this.qj = this.U;
                ++this.qm;
                BlacklistLog.debug((String)this.U(), (String)"Takeoff jump {} ({})", (Object[])new Object[]{this.qm, this.I ? "straight up" : "toward open sky at yaw " + (int)f2});
            }
            return;
        }
        this.X(this.I ? this.O.player.getYaw() : this.qc.floatValue(), this.I ? -88.0f : -35.0f);
        if (this.O.player.getVelocity().y < 0.12 && this.U - this.qj >= 2) {
            this.D();
        }
    }

    private void D() {
        if (this.U - this.qj >= 2) {
            this.m.pressJump();
            this.qj = this.U;
        } else {
            this.m.holdJumpReleased();
        }
    }

    private void c() {
        if (!this.O()) {
            return;
        }
        double d2 = this.o();
        this.qJ.b = this.M(d2);
        if (this.p()) {
            return;
        }
        double d3 = this.O.player.getY();
        boolean bl = this.a();
        this.Y("Climbing to " + (int)(Math.round(this.qJ.b / 10.0) * 10L));
        if (d3 >= this.qJ.b - 15.0 || !bl && this.vz() > 600) {
            this.X(d2 <= this.vj() ? ElytraPilot.State.DESCEND : ElytraPilot.State.CRUISE);
            return;
        }
        if (bl) {
            this.X(this.O.player.getYaw(), -80.0f);
            if (this.vs() && this.O.player.getPitch() < -60.0f) {
                this.H();
            }
            return;
        }
        this.U(this.qP, this.qu, Double.NaN, true);
    }

    private void vh() {
        if (!this.O()) {
            return;
        }
        double d2 = this.o();
        this.qJ.b = this.M(d2);
        if (this.p()) {
            return;
        }
        if (d2 <= this.vj()) {
            this.qQ = com.blacklist.loader.features.automation.i.e.e;
            this.qx = null;
            this.q9 = 0;
            this.X(ElytraPilot.State.DESCEND);
            return;
        }
        this.Y("Flying to " + ElytraPilot.formatDestination((double)this.qP, (double)this.qu).replace(" ", ", "));
        this.Q();
        this.U(this.qP, this.qu, Double.NaN, true);
    }

    private void j() {
        boolean bl;
        if (!this.O()) {
            return;
        }
        if (this.qQ == com.blacklist.loader.features.automation.i.e.e && this.p()) {
            return;
        }
        boolean bl2 = bl = this.qQ != com.blacklist.loader.features.automation.i.e.e;
        if (this.qx == null && this.U - this.q4 >= (bl ? 10 : 20)) {
            this.B(bl);
        }
        double d2 = this.qx != null ? this.qx.x : this.qP;
        double d3 = this.qx != null ? this.qx.z : this.qu;
        double d4 = this.qx != null ? this.qx.y : this.f(d2, d3);
        double d5 = Math.hypot(d2 - this.O.player.getX(), d3 - this.O.player.getZ());
        double d6 = this.O.player.getY() - d4;
        this.qJ.b = this.M(this.o());
        this.Y(this.qQ == com.blacklist.loader.features.automation.i.e.e ? (this.qx == null ? "Descending, looking for a landing spot" : "Descending to land") : (this.qQ == com.blacklist.loader.features.automation.i.e.K ? "Landing for a stop" : "Landing to stop safely"));
        if (this.qx == null && this.qQ != com.blacklist.loader.features.automation.i.e.e) {
            this.U(this.qP, this.qu, Double.NaN, !bl || ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) > 3);
            return;
        }
        if (this.qx != null) {
            if (d6 < this.qK - 3.0) {
                this.qK = d6;
                this.qT = this.U;
            } else if (this.U - this.qT > 700) {
                this.f(NotificationManager.NotifType.INFO, "Cannot get down to this landing spot, picking another");
                this.vI();
                this.qT = this.U;
                return;
            }
            if (d5 <= 50.0 && d6 <= 28.0 && d6 >= -1.0) {
                this.X(ElytraPilot.State.LAND);
                return;
            }
        }
        double d7 = d4 + 14.0 + Math.max(0.0, d5 - 45.0) * 0.095;
        double d8 = this.O.player.getY() - d7;
        if (!this.q6 && d5 < 170.0 && d6 > 32.0 && (d8 > 22.0 || d5 < 60.0)) {
            this.q6 = true;
            BlacklistLog.debug((String)this.U(), (String)"Circling down: {} blocks above the slope, {} across", (Object[])new Object[]{(int)d8, (int)d5});
        }
        if (this.q6 && (d6 <= 26.0 || d8 < 8.0 && d5 >= 60.0 || d5 > 260.0)) {
            this.q6 = false;
        }
        if (this.q6) {
            double d9 = Math.atan2(this.O.player.getZ() - d3, this.O.player.getX() - d2) + Math.toRadians(55.0);
            this.qJ.j = d8 > 40.0 ? 3.0 : 1.9;
            this.U(d2 + Math.cos(d9) * 42.0, d3 + Math.sin(d9) * 42.0, d4, true);
        } else {
            this.qJ.j = 1.45;
            this.U(d2, d3, d4, true);
        }
    }

    private void vc() {
        if (this.O.player.isTouchingWater()) {
            if (this.O.player.isSubmergedInWater()) {
                this.o = true;
            } else {
                this.e();
            }
            return;
        }
        if (this.O.player.isOnGround() && !this.F()) {
            this.e();
            return;
        }
        if (!this.F()) {
            this.Y("Landing");
            if (this.O.player.getVelocity().y < -0.3 && !this.O.player.hasStatusEffect(StatusEffects.LEVITATION)) {
                this.D();
            }
            return;
        }
        if (this.qx == null) {
            this.X(ElytraPilot.State.DESCEND);
            return;
        }
        double d2 = Math.hypot(this.qx.x - this.O.player.getX(), this.qx.z - this.O.player.getZ());
        double d3 = this.O.player.getY() - this.qx.y;
        if (d3 < -4.0 || this.vz() > 700 || this.qD > 24 || d2 > 90.0) {
            this.r(d3 < -4.0 ? "below the spot" : (d2 > 90.0 ? "too far from the spot" : "the approach did not work out"));
            return;
        }
        this.Y("Landing (" + (int)d2 + " blocks out, " + (int)Math.max(0.0, d3) + " up)");
        if (this.U - this.u >= 2 || this.X == null) {
            this.u = this.U;
            this.h();
            this.X = this.qb.q(this::V, this::U, this.W, this.qx.x, this.qx.y, this.qx.z, this.R(), this.f());
            this.qD = this.X.l() >= 900.0 ? this.qD + 1 : 0;
        }
        this.X(this.X.t(), this.X.X());
    }

    private void e() {
        if (this.qQ == com.blacklist.loader.features.automation.i.e.e) {
            double d2;
            double d3 = this.qx == null ? Double.MAX_VALUE : Math.hypot(this.qx.x - this.qP, this.qx.z - this.qu);
            double d4 = d2 = this.qx == null ? Double.MAX_VALUE : Math.hypot(this.qx.x - this.O.player.getX(), this.qx.z - this.O.player.getZ());
            if (this.o() <= 72.0 || d2 <= 25.0 || this.o() <= d3 + 20.0) {
                this.X(ElytraPilot.State.ARRIVED);
                return;
            }
            BlacklistLog.info((String)this.U(), (String)"Touched down {} blocks short of the spot; taking off again", (Object[])new Object[]{ElytraPilot.blocks((double)d2)});
            if (this.qx != null) {
                this.vI();
            }
            this.X(ElytraPilot.State.PREPARE);
        } else if (this.qQ == com.blacklist.loader.features.automation.i.e.D) {
            if (this.o() <= 72.0) {
                BlacklistLog.info((String)this.U(), (String)"Stopped at the destination; counting it as arrived ({})", (Object[])new Object[]{this.ql});
                this.X(ElytraPilot.State.ARRIVED);
            } else {
                this.X(ElytraPilot.State.STOPPED);
            }
        } else {
            this.X(ElytraPilot.State.SERVICE);
        }
    }

    private void r(String string) {
        ++this.q9;
        this.f(NotificationManager.NotifType.INFO, "Go-around (" + string + ")");
        if (this.q9 >= 4) {
            this.vI();
            this.q9 = 0;
        }
        this.X(ElytraPilot.State.DESCEND);
    }

    private void w() {
        boolean bl;
        if (this.O.player.isTouchingWater()) {
            this.vN();
            return;
        }
        if (this.F()) {
            this.X(ElytraPilot.State.LAND);
            return;
        }
        if (!this.O.player.isOnGround()) {
            this.Y("Waiting to land");
            return;
        }
        if (this.W()) {
            boolean bl2;
            this.q7.a();
            this.y.l("a threat at the stop");
            boolean bl3 = bl2 = ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) >= 2 && this.X() && (this.vg() < 0 || this.vg() >= 30);
            if (bl2) {
                this.f(NotificationManager.NotifType.WARNING, "Danger at the landing spot, taking off");
                this.qA.add(this.O.player.getEntityPos());
                this.X(ElytraPilot.State.TAKEOFF);
            } else {
                this.x(false, "a mob reached the stop and there was no way to take off");
            }
            return;
        }
        if (this.qS == com.blacklist.loader.features.automation.i.h.Y) {
            this.qS = this.S(false);
            this.x = this.U;
            if (this.qS == com.blacklist.loader.features.automation.i.h.Y) {
                if (!this.X()) {
                    if (this.M()) {
                        return;
                    }
                    this.x(false, "there is no usable elytra left");
                    return;
                }
                if (ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) == 0) {
                    this.x(false, this.v1());
                    return;
                }
                int n2 = this.vg();
                if (n2 >= 0 && n2 < 40) {
                    this.x(false, "the elytra is too worn to fly on and cannot be mended");
                    return;
                }
                if (this.o() <= 30.0) {
                    this.qQ = com.blacklist.loader.features.automation.i.e.e;
                    this.X(ElytraPilot.State.ARRIVED);
                    return;
                }
                this.qQ = com.blacklist.loader.features.automation.i.e.e;
                this.f(NotificationManager.NotifType.SUCCESS, "Stop done: " + ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) + " rockets, " + this.T() + " XP bottles");
                this.X(ElytraPilot.State.TAKEOFF);
                return;
            }
            BlacklistLog.info((String)this.U(), (String)"Stop task: {}", (Object[])new Object[]{this.qS});
        }
        if (this.U - this.x > ((bl = this.qS == com.blacklist.loader.features.automation.i.h.T || this.qS == com.blacklist.loader.features.automation.i.h.u) ? 3600 : 400)) {
            BlacklistLog.info((String)this.U(), (String)"Stop task {} timed out", (Object[])new Object[]{this.qS});
            if (bl) {
                this.y.l("it took too long");
                this.G.add(this.qS == com.blacklist.loader.features.automation.i.h.T ? com.blacklist.loader.features.automation.o.a.P : com.blacklist.loader.features.automation.o.a.i);
            }
            this.J();
            return;
        }
        switch (this.qS.ordinal()) {
            case 1: {
                this.Y("Eating");
                if (this.q7.e(4)) break;
                this.J();
                break;
            }
            case 2: {
                this.x();
                break;
            }
            case 3: {
                this.Y("Putting on the spare elytra");
                if (this.M()) break;
                this.J();
                break;
            }
            case 4: {
                this.K(com.blacklist.loader.features.automation.o.a.P);
                break;
            }
            case 5: {
                this.K(com.blacklist.loader.features.automation.o.a.i);
                break;
            }
            default: {
                this.qS = com.blacklist.loader.features.automation.i.h.Y;
            }
        }
    }

    private void J() {
        this.q7.a();
        this.qS = com.blacklist.loader.features.automation.i.h.Y;
    }

    private boolean r(o.a a2) {
        boolean bl = a2 == com.blacklist.loader.features.automation.o.a.P ? (Boolean)this.qf.getValue() : (Boolean)this.J.getValue();
        return bl && !this.G.contains((Object)a2) && !this.qB && this.q() > 0L;
    }

    private long q() {
        long l5 = com.blacklist.loader.features.automation.o.C((String)this.qv.getValue());
        return l5 < 0L ? Long.MAX_VALUE : Math.max(0L, l5 - this.T);
    }

    private int v2() {
        return ((Double)this.H.getValue()).intValue() * 64;
    }

    private int g() {
        return ((Double)this.qp.getValue()).intValue() * 64;
    }

    private void K(o.a a2) {
        String string;
        boolean bl;
        boolean bl2 = bl = a2 == com.blacklist.loader.features.automation.o.a.P;
        if (!this.y.running()) {
            int n2;
            int n3 = (bl ? this.v2() : this.g()) - (n2 = bl ? ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) : this.T());
            if (n3 <= 0) {
                this.J();
                return;
            }
            long l5 = this.q();
            this.y.X(a2, n3, com.blacklist.loader.features.automation.o.O((String)this.qr.getValue(), a2), l5 == Long.MAX_VALUE ? -1L : l5);
            this.Y("Buying " + (bl ? "rockets" : "XP bottles") + " on /ah");
            return;
        }
        t.i i2 = this.y.tick();
        this.Y("Buying " + (bl ? "rockets" : "XP bottles") + " on /ah: " + this.y.r() + " so far");
        if (i2 == com.blacklist.loader.features.automation.t.i.S) {
            return;
        }
        this.T += this.y.T();
        if (bl) {
            this.q8 += this.y.r();
        } else {
            this.R += this.y.r();
        }
        if (this.y.k()) {
            this.qB = true;
        }
        String string2 = string = bl ? "rockets" : "XP bottles";
        if (this.y.r() > 0) {
            this.f(NotificationManager.NotifType.SUCCESS, "Bought " + this.y.r() + " " + string + " for " + com.blacklist.loader.features.automation.o.w(this.y.T()) + (String)(this.y.D().isEmpty() ? "" : " (" + this.y.D() + ")"));
        }
        if (i2 == com.blacklist.loader.features.automation.t.i.w || !this.y.D().isEmpty()) {
            this.G.add(a2);
        }
        if (i2 == com.blacklist.loader.features.automation.t.i.w) {
            this.f(NotificationManager.NotifType.WARNING, "Could not buy " + string + ": " + this.y.D());
        }
        this.J();
    }

    /*
     * Unable to fully structure code
     */
    private h S(boolean var1_1) {
        ClientPlayerEntity var2_2 = this.O.player;
        if ((var2_2.getHungerManager().getFoodLevel() <= 10 || var2_2.getHealth() < 15.0f && var2_2.getHungerManager().getFoodLevel() < 20) && com.blacklist.loader.features.automation.g.E((Predicate<ItemStack>)com.blacklist.loader.features.automation.i::W) >= 0 && this.l()) {
            return com.blacklist.loader.features.automation.i.h.X;
        }
        int var3_3 = this.vg();
        int var4_4 = this.ve();
        boolean var5_5 = this.A();
        boolean var6_6 = var5_5 && this.r(com.blacklist.loader.features.automation.o.a.i);
        if (var3_3 >= 0 && var3_3 <= this.vP() && (!var5_5 || this.T() <= 0 && !var6_6) && this.v() >= 0) {
            return com.blacklist.loader.features.automation.i.h.D;
        }
        boolean var7_7;
        if (var5_5 && var3_3 >= 0 && var3_3 < var4_4 * (var1_1 ? 0.9 : 0.97)) {
            var7_7 = true;
        } else {
            var7_7 = false;
        }
        int var8_8 = ElytraControl.usableRockets((ClientPlayerEntity)this.O.player);
        if (var7_7 && this.T() == 0 && var6_6) {
            return com.blacklist.loader.features.automation.i.h.u;
        }
        if (var7_7 && this.T() > 0) {
            return com.blacklist.loader.features.automation.i.h.S;
        }
        if (this.o() < 1500.0 && var8_8 >= 4) {
            return com.blacklist.loader.features.automation.i.h.Y;
        }
        if (var8_8 < this.v2() / 2 && this.r(com.blacklist.loader.features.automation.o.a.P)) {
            return com.blacklist.loader.features.automation.i.h.T;
        }
        if (var6_6 && this.T() < this.g() / 2) {
            return com.blacklist.loader.features.automation.i.h.u;
        }
        return com.blacklist.loader.features.automation.i.h.Y;
    }

    private boolean l() {
        return !this.O.player.isUsingItem() || this.O.player.getActiveItem().get(DataComponentTypes.FOOD) != null;
    }

    private void x() {
        int n2 = this.vg();
        int n3 = this.ve();
        ItemStack itemStack = this.O.player.getEquippedStack(EquipmentSlot.CHEST);
        if (n2 < 0 || !itemStack.isDamaged() || n2 >= n3) {
            if (n2 >= 0) {
                this.B = 0;
                this.f(NotificationManager.NotifType.SUCCESS, "Elytra repaired");
            }
            this.J();
            return;
        }
        if (this.U - this.x < 2) {
            this.Y = n2;
            this.qF = this.U;
        }
        if (n2 > this.Y) {
            this.Y = n2;
            this.qF = this.U;
        }
        if (this.U - this.qF > 200) {
            ++this.B;
            this.f(NotificationManager.NotifType.WARNING, "Mending stopped working here (other Mending gear may be taking the XP)");
            this.J();
            return;
        }
        this.Y("Mending the elytra: " + n2 * 10 / Math.max(1, n3) * 10 + "%");
        if (!this.q7.H(() -> ++this.d)) {
            BlacklistLog.info((String)this.U(), (String)"Mending ended at {} of {} uses: no XP bottles left in the hotbar", (Object[])new Object[]{n2, n3});
            this.J();
        }
    }

    private void t() {
        this.Y("Arrived");
        if (this.O.player.isTouchingWater()) {
            if (this.O.player.isSubmergedInWater()) {
                this.o = true;
            } else if (this.vz() > 20) {
                this.x(true, null);
            }
            return;
        }
        if (this.O.player.isOnGround()) {
            Vec3d vec3d = this.O.player.getVelocity();
            if (this.vz() >= 10 || Math.hypot(vec3d.x, vec3d.z) <= 0.03) {
                this.x(true, null);
            }
            return;
        }
        if (this.F()) {
            this.qQ = com.blacklist.loader.features.automation.i.e.e;
            this.X(ElytraPilot.State.LAND);
        }
    }

    private void Y() {
        this.Y("Stopping: " + this.ql);
        if (this.O.player.isOnGround() || this.O.player.isTouchingWater()) {
            this.x(false, this.ql.isEmpty() ? "the trip could not go on" : this.ql);
            return;
        }
        if (this.F()) {
            this.X(ElytraPilot.State.LAND);
        }
    }

    private void U(double d2, double d3, double d4, boolean bl) {
        if (this.U - this.qg >= 2 || this.qh == null) {
            this.qg = this.U;
            this.n.clear();
            this.h();
            this.qJ.e = d2;
            this.qJ.F = d3;
            this.qJ.z = d4;
            this.qJ.c = 14.0;
            boolean bl2 = this.qw == World.END;
            double d5 = this.qJ.W = bl2 ? 185.0 : 262.0;
            if (!Double.isNaN(d4)) {
                this.qJ.W = Math.min(this.qJ.W, Math.max((double)this.vR(), d4) + 48.0);
            }
            this.qJ.U = bl2 ? 35.0 : Double.NEGATIVE_INFINITY;
            this.qJ.C = this.qN;
            this.qJ.u = this.f();
            this.qJ.H = bl && this.U >= this.S && (this.r() || this.O.player.getY() < this.qJ.b - 50.0);
            int n2 = ElytraControl.usableRockets((ClientPlayerEntity)this.O.player);
            this.qJ.O = n2 < 12 ? 140.0 : (n2 < 32 ? 95.0 : 70.0);
            this.qh = this.qb.h(this::V, this.W, this.R(), this.vs(), this.qJ);
            this.L();
        }
        this.X(this.qh.Z(), this.qh.J());
        if (this.qh.T() && this.vs() && Math.abs(this.O.player.getPitch() - this.qh.J()) < 20.0f && Math.abs(MathHelper.wrapDegrees(this.qh.Z() - this.O.player.getYaw())) < 30.0f) {
            this.H();
        }
    }

    private void L() {
        this.qW.clear();
        GlideModel.Body body = new GlideModel.Body().copy(this.W);
        int n2 = this.qh.T() ? GlideModel.boostTicks((int)this.qJ.C) : this.R();
        for (int i2 = 0; i2 < 60; ++i2) {
            body.yaw = GlideModel.approach((float)body.yaw, (float)this.qh.Z(), (float)12.0f);
            body.pitch = GlideModel.approach((float)body.pitch, (float)this.qh.J(), (float)9.0f);
            GlideModel.glide((GlideModel.Body)body, (double)this.qJ.u);
            GlideModel.move((GlideModel.Body)body);
            if (n2-- > 0) {
                GlideModel.boost((GlideModel.Body)body);
            }
            if (i2 % 3 != 0) continue;
            this.qW.add(new Vec3d(body.x, body.y, body.z));
        }
    }

    private void h() {
        Vec3d vec3d = this.O.player.getVelocity();
        this.W.set(this.O.player.getX(), this.O.player.getY(), this.O.player.getZ(), vec3d.x, vec3d.y, vec3d.z, this.O.player.getYaw(), this.O.player.getPitch());
    }

    private double f() {
        return this.O.player.hasStatusEffect(StatusEffects.SLOW_FALLING) && this.O.player.getVelocity().y <= 0.0 ? 0.01 : 0.08;
    }

    private boolean d() {
        if (this.U < this.E - 12 && this.U - this.C < 4) {
            return true;
        }
        if (this.U - this.C > 80) {
            return false;
        }
        return ElytraControl.boosting((ClientPlayerEntity)this.O.player);
    }

    private int R() {
        return this.d() ? Math.max(0, this.E - this.U) : 0;
    }

    private boolean vs() {
        return this.F() && this.m.hasUsableRocket() && this.U - this.C >= 10 && !this.d() && !this.O.player.isUsingItem() && this.b();
    }

    private void H() {
        this.m.takeRocket(3);
        ElytraControl.Choice choice = ElytraControl.choose((ClientPlayerEntity)this.O.player, (int)3);
        int n2 = choice.rocket() == null ? 3 : Math.max(1, choice.rocket().duration());
        this.m.requestRocket(() -> this.u() && this.k && this.F() && this.O.player == this.g, 10.0, 3, () -> {
            this.C = this.U;
            this.qN = n2;
            this.E = this.U + GlideModel.boostTicks((int)n2);
            ++this.qH;
        });
    }

    private void X(float f2, float f3) {
        this.V = f2;
        this.b = MathHelper.clamp(f3, -90.0f, 90.0f);
        this.P = true;
    }

    private void y() {
        if (!this.P || !InteractionController.canAim((Module)this.qL)) {
            return;
        }
        float f2 = Math.abs(MathHelper.wrapDegrees(this.V - this.O.player.getYaw())) + Math.abs(this.b - this.O.player.getPitch());
        float[] fArray = this.qV.turn(this.O.player.getYaw(), this.O.player.getPitch(), this.V, this.b, f2 < 1.5f);
        RotationController.request((Module)this.qL, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray[0], (float)fArray[1], (double)1.0);
    }

    private boolean F() {
        return this.O.player.isGliding() && !this.O.player.isTouchingWater();
    }

    private boolean O() {
        if (this.F()) {
            return true;
        }
        if (this.O.player.isOnGround()) {
            if (this.q2 == ElytraPilot.State.LAND || this.q2 == ElytraPilot.State.DESCEND) {
                this.e();
            } else {
                this.X(ElytraPilot.State.PREPARE);
            }
            return false;
        }
        if (this.O.player.isTouchingWater()) {
            this.X(ElytraPilot.State.PREPARE);
            return false;
        }
        this.Y("Opening the elytra");
        if (this.O.player.getVelocity().y < 0.0 && !this.O.player.hasStatusEffect(StatusEffects.LEVITATION)) {
            this.D();
        }
        return false;
    }

    private boolean v7() {
        if (this.q2 == ElytraPilot.State.TAKEOFF || this.F() || this.O.player.isOnGround() || this.O.player.hasStatusEffect(StatusEffects.LEVITATION)) {
            return false;
        }
        if (!this.X() || this.O.player.isClimbing() || this.O.player.isTouchingWater()) {
            return false;
        }
        if (this.O.player.getVelocity().y > -0.5) {
            return false;
        }
        if (this.O.player.fallDistance < 3.0 && !this.E(10)) {
            return false;
        }
        this.Y("Falling: opening the elytra");
        this.D();
        this.X(this.O.player.getYaw(), 8.0f);
        return true;
    }

    private boolean E(int n2) {
        BlockPos blockPos = this.O.player.getBlockPos();
        for (int i2 = 1; i2 <= n2; ++i2) {
            if (this.O.world.getBlockState(blockPos.down(i2)).getCollisionShape(this.O.world, blockPos.down(i2)).isEmpty()) continue;
            return false;
        }
        return true;
    }

    private boolean vw() {
        int n2 = this.vg();
        if (!this.F() || n2 < 0 || n2 > 6 || this.U - this.qG < 6) {
            return false;
        }
        this.qG = this.U;
        if (this.v() < 0) {
            return false;
        }
        BlacklistLog.info((String)this.U(), (String)"Elytra at {} uses mid-air; swapping in the spare", (Object[])new Object[]{n2});
        return this.M();
    }

    private void Q() {
        int n2 = this.O.player.getHungerManager().getFoodLevel();
        if (n2 > 10 && !this.O.player.isUsingItem()) {
            this.q7.a();
            return;
        }
        if (this.d() || this.O.player.getY() < 70.0 || this.qh != null && this.qh.p()) {
            return;
        }
        if (this.q7.e(4)) {
            this.Y("Eating while cruising");
        }
    }

    private boolean p() {
        boolean bl;
        boolean bl2;
        if (this.q2 == ElytraPilot.State.DESCEND && this.qQ != com.blacklist.loader.features.automation.i.e.e) {
            return false;
        }
        int n2 = this.vg();
        int n3 = ElytraControl.usableRockets((ClientPlayerEntity)this.O.player);
        double d2 = this.o();
        int n4 = this.vS();
        boolean bl3 = bl2 = (n2 < 0 || (double)n2 > ElytraPilot.neededUses((double)d2) / (double)(1 + n4) * 1.35 + 25.0) && (double)n3 > d2 / 1000.0 * 2.6 + 5.0;
        boolean bl4 = n2 >= 0 && n2 <= (n4 >= 1 ? 40 : 60);
        boolean bl5 = bl = n3 <= 3;
        if (bl2 && !bl4 && !bl) {
            return false;
        }
        boolean bl6 = n2 >= 0 && n2 <= this.vP();
        boolean bl7 = this.A() && (this.T() > 0 || this.r(com.blacklist.loader.features.automation.o.a.i));
        boolean bl8 = this.r(com.blacklist.loader.features.automation.o.a.P);
        e e2 = null;
        if (bl6 && (bl7 || this.v() >= 0)) {
            e2 = com.blacklist.loader.features.automation.i.e.K;
        } else if (bl6 && n2 <= 40) {
            e2 = com.blacklist.loader.features.automation.i.e.D;
        }
        if (e2 == null && n3 <= 20 && bl8) {
            e2 = com.blacklist.loader.features.automation.i.e.K;
        }
        if (e2 == null && n3 <= 6) {
            e2 = com.blacklist.loader.features.automation.i.e.D;
        }
        if (e2 == null && bl4) {
            e e3 = e2 = bl7 || this.v() >= 0 ? com.blacklist.loader.features.automation.i.e.K : com.blacklist.loader.features.automation.i.e.D;
        }
        if (e2 == null && bl) {
            e e4 = e2 = bl8 ? com.blacklist.loader.features.automation.i.e.K : com.blacklist.loader.features.automation.i.e.D;
        }
        if (e2 == null) {
            return false;
        }
        if (e2 == com.blacklist.loader.features.automation.i.e.D && this.ql.isEmpty()) {
            this.ql = n3 <= 6 ? this.v1() : "the elytra is worn out and cannot be mended";
        }
        this.qQ = e2;
        this.qx = null;
        this.q9 = 0;
        this.q4 = -1000;
        this.f(NotificationManager.NotifType.INFO, e2 == com.blacklist.loader.features.automation.i.e.K ? "Landing for a stop (" + (bl6 ? "mend or swap the elytra" : "elytra low") + ")" : "Landing to stop safely: " + this.ql);
        this.X(ElytraPilot.State.DESCEND);
        return true;
    }

    private int vP() {
        int n2 = this.vS();
        int n3 = this.ve();
        return Math.max(n2 >= 3 ? 50 : (n2 >= 1 ? 80 : 110), (int)((double)n3 * (n2 >= 3 ? 0.15 : (n2 >= 1 ? 0.2 : 0.27))));
    }

    private boolean A() {
        return (Boolean)this.A.getValue() != false && com.blacklist.loader.features.automation.g.Y(this.O.player.getEquippedStack(EquipmentSlot.CHEST)) && this.B < 3;
    }

    private String v1() {
        int n2 = ElytraControl.usableRockets((ClientPlayerEntity)this.O.player);
        return n2 == 0 ? "it ran out of rockets" : "only " + n2 + " rockets are left";
    }

    private boolean W() {
        if (this.U - this.qi < 30 && this.O.player.getHealth() < 14.0f) {
            return true;
        }
        Box box = this.O.player.getBoundingBox().expand(9.0, 4.0, 9.0);
        for (Entity entity2 : this.O.world.getOtherEntities(this.O.player, box, entity -> entity.isAlive() && entity instanceof Monster)) {
            Object object;
            if (entity2 instanceof Angerable angerable && !angerable.hasAngerTime() || !(entity2 instanceof LivingEntity) || !this.O.player.canSee(entity2)) continue;
            return true;
        }
        return false;
    }

    private void B(boolean bl) {
        double d2;
        p.i i2;
        this.q4 = this.U;
        double d3 = this.O.player.getX();
        double d4 = this.O.player.getZ();
        p.f f2 = new p.f(){

            @Override
            public int z(int n2, int n3) {
                return i.this.V(n2, n3);
            }

            @Override
            public p.h q(int n2, int n3, int n4) {
                return i.this.M(n2, n3, n4);
            }
        };
        if (this.qQ == com.blacklist.loader.features.automation.i.e.e) {
            if (this.V(MathHelper.floor(this.qP), MathHelper.floor(this.qu)) == Integer.MIN_VALUE) {
                return;
            }
            ++this.qO;
            i2 = com.blacklist.loader.features.automation.p.T(f2, this.qP, this.qu, d3, d4, 96, false, false);
            if (i2 == null) {
                i2 = com.blacklist.loader.features.automation.p.T(f2, this.qP, this.qu, d3, d4, 96, false, true);
            }
            if (i2 == null) {
                i2 = com.blacklist.loader.features.automation.p.T(f2, this.qP, this.qu, d3, d4, 160, false, true);
            }
            if (i2 == null) {
                i2 = com.blacklist.loader.features.automation.p.T(f2, this.qP, this.qu, d3, d4, 160, true, false);
            }
            if (i2 == null && this.qO >= 12) {
                i2 = com.blacklist.loader.features.automation.p.T(f2, this.qP, this.qu, d3, d4, 300, true, true);
            }
            if (i2 == null && this.qO >= 24) {
                i2 = com.blacklist.loader.features.automation.p.T(f2, d3, d4, d3, d4, 220, true, true);
            }
            if (i2 == null && this.qO >= 40) {
                this.ql = "there is no safe place to land near the destination";
                this.qQ = com.blacklist.loader.features.automation.i.e.D;
                return;
            }
        } else {
            double d5;
            Vec3d vec3d = Vec3d.fromPolar(0.0f, this.O.player.getYaw());
            d2 = bl ? 30.0 : 110.0;
            double d6 = d3 + vec3d.x * d2;
            i2 = com.blacklist.loader.features.automation.p.T(f2, d6, d5 = d4 + vec3d.z * d2, d3, d4, bl ? 120 : 150, false, false);
            if (i2 == null) {
                i2 = com.blacklist.loader.features.automation.p.T(f2, d6, d5, d3, d4, bl ? 120 : 150, false, true);
            }
            if (i2 == null && bl) {
                i2 = com.blacklist.loader.features.automation.p.T(f2, d3, d4, d3, d4, 200, true, true);
            }
        }
        for (int i3 = 0; i2 != null && i3 < 4 && this.h(i2); ++i3) {
            d2 = Math.toRadians(90 * i3 + 45);
            i2 = com.blacklist.loader.features.automation.p.T(f2, (double)i2.Z() + Math.cos(d2) * 60.0, (double)i2.A() + Math.sin(d2) * 60.0, d3, d4, 90, this.qQ != com.blacklist.loader.features.automation.i.e.e && bl, true);
        }
        if (i2 != null && !this.h(i2)) {
            this.qx = new Vec3d((double)i2.Z() + 0.5, i2.X(), (double)i2.A() + 0.5);
            this.i = i2.w();
            BlacklistLog.info((String)this.U(), (String)"Landing spot {} {} {}{} ({} blocks from the destination, score {})", (Object[])new Object[]{i2.Z(), i2.X(), i2.A(), i2.w() ? " in water" : "", ElytraPilot.blocks((double)Math.hypot(this.qx.x - this.qP, this.qx.z - this.qu)), String.format(Locale.ROOT, "%.1f", i2.u())});
        }
    }

    private boolean h(p.i i2) {
        for (Vec3d vec3d : this.qA) {
            if (!(Math.hypot(vec3d.x - (double)i2.Z() - 0.5, vec3d.z - (double)i2.A() - 0.5) < 12.0)) continue;
            return true;
        }
        return false;
    }

    private void vI() {
        if (this.qx != null) {
            this.qA.add(this.qx);
            BlacklistLog.info((String)this.U(), (String)"Landing spot {} set aside", (Object[])new Object[]{BlockPos.ofFloored(this.qx).toShortString()});
        }
        this.qx = null;
        this.q6 = false;
        this.qK = Double.MAX_VALUE;
    }

    private boolean U(int n2, int n3, int n4) {
        p.h h2 = this.M(n2, n3, n4);
        return h2 == p.h.i ? this.i || this.qQ == com.blacklist.loader.features.automation.i.e.D : h2 != p.h.C && h2 != p.h.w;
    }

    public int V(int n2, int n3) {
        long l5 = (long)n2 << 32 ^ (long)n3 & 0xFFFFFFFFL;
        Integer n4 = this.n.get(l5);
        if (n4 != null) {
            return n4;
        }
        int n5 = z6.r(this.O.world, n2, n3);
        this.n.put(l5, n5);
        return n5;
    }

    private double f(double d2, double d3) {
        int n2 = this.V(MathHelper.floor(d2), MathHelper.floor(d3));
        return n2 != Integer.MIN_VALUE && n2 > this.O.world.getBottomY() + 1 ? (double)n2 : (this.qw == World.END ? 60.0 : 68.0);
    }

    public p.h M(int n2, int n3, int n4) {
        if (n3 - 1 < this.O.world.getBottomY()) {
            return p.h.S;
        }
        BlockPos blockPos = new BlockPos(n2, n3 - 1, n4);
        BlockState blockState = this.O.world.getBlockState(blockPos);
        FluidState fluidState = blockState.getFluidState();
        if (fluidState.isIn(FluidTags.LAVA)) {
            return p.h.C;
        }
        if (fluidState.isIn(FluidTags.WATER)) {
            return p.h.i;
        }
        if (blockState.isIn(BlockTags.LEAVES)) {
            return p.h.B;
        }
        if (blockState.isOf(Blocks.MAGMA_BLOCK) || blockState.isIn(BlockTags.CAMPFIRES) || blockState.isOf(Blocks.CACTUS) || blockState.isOf(Blocks.SWEET_BERRY_BUSH) || blockState.isIn(BlockTags.FIRE) || blockState.isOf(Blocks.POWDER_SNOW) || blockState.isOf(Blocks.POINTED_DRIPSTONE) || blockState.isOf(Blocks.WITHER_ROSE) || blockState.isOf(Blocks.COBWEB)) {
            return p.h.w;
        }
        if (blockState.isOf(Blocks.SLIME_BLOCK) || blockState.isOf(Blocks.HONEY_BLOCK)) {
            return p.h.S;
        }
        VoxelShape voxelShape = blockState.getCollisionShape(this.O.world, blockPos);
        if (voxelShape.isEmpty()) {
            return p.h.S;
        }
        Box box = voxelShape.getBoundingBox();
        if (box.maxY > 1.01 || box.maxY < 0.45 || box.maxX - box.minX < 0.9 || box.maxZ - box.minZ < 0.9) {
            return p.h.S;
        }
        BlockState blockState2 = this.O.world.getBlockState(blockPos.up());
        return blockState2.getFluidState().isEmpty() && blockState2.getCollisionShape(this.O.world, blockPos.up()).isEmpty() ? p.h.L : p.h.S;
    }

    private boolean r() {
        Vec3d vec3d = this.O.player.getVelocity();
        double d2 = Math.hypot(vec3d.x, vec3d.z);
        Vec3d vec3d2 = d2 > 0.2 ? new Vec3d(vec3d.x / d2, 0.0, vec3d.z / d2) : Vec3d.fromPolar(0.0f, this.O.player.getYaw());
        int n2 = MathHelper.floor(this.O.player.getX() + vec3d2.x * 110.0);
        int n3 = MathHelper.floor(this.O.player.getZ() + vec3d2.z * 110.0);
        return this.O.world.getChunkManager().getChunk(n2 >> 4, n3 >> 4, ChunkStatus.FULL, false) != null;
    }

    private int vR() {
        if (this.U - this.qd >= 20 || this.hV == Integer.MIN_VALUE) {
            this.qd = this.U;
            int n2 = this.O.player.getBlockX();
            int n3 = this.O.player.getBlockZ();
            int n4 = Integer.MIN_VALUE;
            for (int i2 = -160; i2 <= 160; i2 += 16) {
                for (int i3 = -160; i3 <= 160; i3 += 16) {
                    int n5 = this.V(n2 + i2, n3 + i3);
                    if (n5 == Integer.MIN_VALUE) continue;
                    n4 = Math.max(n4, n5);
                }
            }
            this.hV = n4 == Integer.MIN_VALUE ? (int)this.f(this.qP, this.qu) : n4;
        }
        return this.hV;
    }

    private boolean a() {
        int n2 = this.O.player.getBlockX();
        int n3 = this.O.player.getBlockZ();
        int n4 = Integer.MIN_VALUE;
        for (int i2 = -24; i2 <= 24; i2 += 6) {
            for (int i3 = -24; i3 <= 24; i3 += 6) {
                n4 = Math.max(n4, this.V(n2 + i2, n3 + i3));
            }
        }
        return n4 != Integer.MIN_VALUE && this.O.player.getY() < (double)(n4 + 20) && this.vz() < 200;
    }

    private boolean Q(int n2) {
        return z6.I(this.O.player, n2);
    }

    private Float vG() {
        Vec3d vec3d = this.O.player.getEyePos();
        if (this.Q(vec3d, new Vec3d(0.0, 1.0, 0.0), 2.2)) {
            return null;
        }
        Vec3d vec3d2 = this.O.player.getEntityPos();
        float f2 = this.O.player.getYaw();
        for (float f3 : new float[]{0.0f, 45.0f, -45.0f, 90.0f, -90.0f, 135.0f, -135.0f, 180.0f}) {
            Vec3d vec3d3 = Vec3d.fromPolar(-32.0f, f2 + f3);
            Vec3d vec3d4 = new Vec3d(-vec3d3.z, 0.0, vec3d3.x).normalize().multiply(0.35);
            boolean bl = false;
            for (Vec3d vec3d5 : new Vec3d[]{vec3d2.add(0.0, 1.2, 0.0), vec3d2.add(0.0, 1.8, 0.0), vec3d2.add(0.0, 1.2, 0.0).add(vec3d4), vec3d2.add(0.0, 1.2, 0.0).subtract(vec3d4)}) {
                if (!this.Q(vec3d5, vec3d3, 22.0)) continue;
                bl = true;
                break;
            }
            if (bl) continue;
            return Float.valueOf(f2 + f3);
        }
        return null;
    }

    private boolean Q(Vec3d vec3d, Vec3d vec3d2, double d2) {
        BlockHitResult blockHitResult = this.O.world.raycast(new RaycastContext(vec3d, vec3d.add(vec3d2.normalize().multiply(d2)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this.O.player));
        return blockHitResult.getType() == HitResult.Type.BLOCK;
    }

    private boolean X() {
        ItemStack itemStack = this.O.player.getEquippedStack(EquipmentSlot.CHEST);
        return itemStack.isOf(Items.ELYTRA) && LivingEntity.canGlideWith(itemStack, EquipmentSlot.CHEST);
    }

    private int vg() {
        ItemStack itemStack = this.O.player.getEquippedStack(EquipmentSlot.CHEST);
        if (!itemStack.isOf(Items.ELYTRA) || !itemStack.isDamageable()) {
            return -1;
        }
        return itemStack.getMaxDamage() - itemStack.getDamage();
    }

    private int ve() {
        ItemStack itemStack = this.O.player.getEquippedStack(EquipmentSlot.CHEST);
        return itemStack.isOf(Items.ELYTRA) ? itemStack.getMaxDamage() : 432;
    }

    private int vS() {
        ItemStack itemStack = this.O.player.getEquippedStack(EquipmentSlot.CHEST);
        for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : itemStack.getEnchantments().getEnchantmentEntries()) {
            if (!((RegistryEntry)entry.getKey()).matchesKey(Enchantments.UNBREAKING)) continue;
            return entry.getIntValue();
        }
        return 0;
    }

    private int v() {
        int n2 = Math.max(0, this.vg());
        int n3 = -1;
        int n4 = n2;
        for (int i2 = 0; i2 < 9; ++i2) {
            int n5;
            ItemStack itemStack = this.O.player.getInventory().getStack(i2);
            if (!itemStack.isOf(Items.ELYTRA) || !LivingEntity.canGlideWith(itemStack, EquipmentSlot.CHEST) || (n5 = itemStack.getMaxDamage() - itemStack.getDamage()) < 60 || n5 <= n4 + 20) continue;
            n3 = i2;
            n4 = n5;
        }
        return n3;
    }

    private boolean M() {
        int n2 = this.v();
        if (n2 < 0) {
            return false;
        }
        InteractionController.requestUse((Module)this.qL, () -> {
            int n22d = this.v();
            if (n22d < 0) {
                return;
            }
            PlayerInventory playerInventory = this.O.player.getInventory();
            playerInventory.setSelectedSlot(n22d);
            if (this.O.interactionManager.interactItem(this.O.player, Hand.MAIN_HAND).isAccepted()) {
                Swings.use((LivingEntity)this.O.player, (Hand)Hand.MAIN_HAND);
                BlacklistLog.info((String)this.U(), (String)"Put on the spare elytra from hotbar slot {}", (Object[])new Object[]{n22d + 1});
                this.f(NotificationManager.NotifType.INFO, "Put on the spare elytra");
            }
        }, () -> this.u() && this.k && this.O.player == this.g);
        return true;
    }

    private int T() {
        int n2 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = this.O.player.getInventory().getStack(i2);
            if (!itemStack.isOf(Items.EXPERIENCE_BOTTLE)) continue;
            n2 += itemStack.getCount();
        }
        return n2;
    }

    private boolean B() {
        for (int i2 = 9; i2 < 36; ++i2) {
            if (!ElytraControl.plainRocket((ItemStack)this.O.player.getInventory().getStack(i2))) continue;
            return true;
        }
        return false;
    }

    private void vN() {
        if (this.s < 0) {
            this.s = this.U;
        }
        if (this.U - this.s > 1200) {
            this.x(false, "it was stuck in water and could not reach the shore");
            return;
        }
        this.Y("Swimming to shore");
        this.o = true;
        if (this.U % 20 == 0 || this.r == null) {
            this.r = this.n(32);
        }
        if (this.r == null) {
            this.X(this.O.player.getYaw(), 0.0f);
            return;
        }
        float[] fArray = RotationController.toward((Vec3d)this.O.player.getEyePos(), (Vec3d)this.r);
        this.X(fArray[0], 0.0f);
        if (Math.abs(MathHelper.wrapDegrees(fArray[0] - this.O.player.getYaw())) < 30.0f) {
            this.L = true;
        }
    }

    private Vec3d n(int n2) {
        int n3 = this.O.player.getBlockX();
        int n4 = this.O.player.getBlockZ();
        Vec3d vec3d = null;
        double d2 = Double.MAX_VALUE;
        for (int i2 = -n2; i2 <= n2; i2 += 2) {
            for (int i3 = -n2; i3 <= n2; i3 += 2) {
                double d3;
                int n5 = this.V(n3 + i2, n4 + i3);
                if (n5 == Integer.MIN_VALUE || this.M(n3 + i2, n5, n4 + i3) != p.h.L || !((d3 = (double)(i2 * i2 + i3 * i3)) < d2)) continue;
                d2 = d3;
                vec3d = new Vec3d((double)(n3 + i2) + 0.5, n5, (double)(n4 + i3) + 0.5);
            }
        }
        return vec3d;
    }

    public PlayerInput steeringKeys() {
        i i2 = this;
        if (!i2.u() || !i2.k || this.O.player == null || this.O.player != i2.g || this.O.player.age != i2.t || !i2.L && !i2.o || CameraState.free() || CameraMovement.usesView() || z6.O() instanceof HandledScreen) {
            return null;
        }
        return new PlayerInput(i2.L, false, false, false, i2.o, false, false);
    }

    private double o() {
        return Math.hypot(this.qP - this.O.player.getX(), this.qu - this.O.player.getZ());
    }

    private double M(double d2) {
        double d3 = this.f(this.qP, this.qu);
        double d4 = d3 + 14.0 + Math.max(0.0, d2 - 45.0) * 0.095 + 30.0;
        return Math.max(this.qw == World.END ? 150.0 : 140.0, Math.min((Double)this.Z.getValue(), d4));
    }

    private double vj() {
        double d2 = this.f(this.qP, this.qu);
        double d3 = Math.max(0.0, this.O.player.getY() - d2 - 14.0);
        return 45.0 + d3 / 0.095 + 60.0;
    }

    private void vu() {
        Vec3d vec3d = this.O.player.getEntityPos();
        if (this.q != null) {
            double d2 = Math.hypot(vec3d.x - this.q.x, vec3d.z - this.q.z);
            if (this.qa != null && vec3d.distanceTo(this.q.add(this.qa)) > 4.0 && this.F()) {
                if (this.U - this.z > 200) {
                    this.z = this.U;
                    this.qs = 0;
                }
                ++this.qs;
                if (this.qs >= 3 && this.U >= this.S) {
                    this.S = this.U + 60;
                    BlacklistLog.info((String)this.U(), (String)"The server pulled the player back {} times in 10 seconds; holding rockets for 3 seconds", (Object[])new Object[]{this.qs});
                }
            } else if (d2 < 10.0) {
                this.q1 += d2;
            }
            double d3 = (Math.hypot(this.qP - this.q.x, this.qu - this.q.z) - this.o()) * 20.0;
            this.K = this.K == 0.0 ? d3 : this.K * 0.97 + d3 * 0.03;
        }
        this.q = vec3d;
        this.qa = this.O.player.getVelocity();
        float f2 = this.O.player.getHealth();
        if (f2 < this.j) {
            this.qi = this.U;
        }
        this.j = f2;
    }

    private String n() {
        double d2 = this.o();
        StringBuilder stringBuilder = new StringBuilder(ElytraPilot.blocks((double)d2)).append(" blocks left");
        if (this.K > 2.0 && this.q2 != ElytraPilot.State.ARRIVED) {
            stringBuilder.append(", about ").append(BotPanel.duration((long)((long)(d2 / this.K * 1000.0))));
        }
        return stringBuilder.toString();
    }

    private void x(boolean bl, String string) {
        if (!this.k) {
            this.I();
            return;
        }
        String string2 = BotPanel.duration((long)(System.currentTimeMillis() - this.qC));
        String string3 = BlockPos.ofFloored(this.O.player.getEntityPos()).toShortString();
        String string4 = ElytraPilot.blocks((double)this.q1) + " blocks in " + string2 + ", " + this.qH + " rockets" + (String)(this.d > 0 ? ", " + this.d + " XP bottles" : "") + (String)(this.T > 0L ? ", bought " + (String)(this.q8 > 0 ? this.q8 + " rockets" : "") + (this.q8 > 0 && this.R > 0 ? " and " : "") + (String)(this.R > 0 ? this.R + " XP bottles" : "") + " for " + com.blacklist.loader.features.automation.o.w(this.T) : "");
        String string5 = bl ? "arrived at " + ElytraPilot.formatDestination((double)this.qP, (double)this.qu).replace(" ", ", ") + ": " + string4 + "." : "stopped at " + string3 + ", " + string + ". " + com.blacklist.loader.features.automation.i.f(string4) + ".";
        BlacklistLog.info((String)this.U(), (String)(bl ? "Arrived: {}" : "Stopped: {}"), (Object[])new Object[]{string5});
        this.m(string5);
        this.f(bl ? NotificationManager.NotifType.SUCCESS : NotificationManager.NotifType.WARNING, com.blacklist.loader.features.automation.i.f(string5));
        this.Y((String)(bl ? "Arrived" : "Stopped: " + string));
        this.qo = this.vJ();
        boolean bl2 = (Boolean)this.qZ.getValue() != false && this.O.getNetworkHandler() != null && !this.O.isInSingleplayer() && (bl || this.O.player.isOnGround() || this.O.player.isTouchingWater());
        this.k = false;
        this.I();
        if (bl2) {
            BlacklistLog.info((String)this.U(), (String)"Logging off after the trip", (Object[])new Object[0]);
            this.O.getNetworkHandler().getConnection().disconnect(Text.literal("Blacklist Auto Elytra Pilot: " + string5));
        } else if (((Boolean)this.qZ.getValue()).booleanValue() && this.O.isInSingleplayer()) {
            BlacklistLog.info((String)this.U(), (String)"Log Off On Arrival skipped in singleplayer", (Object[])new Object[0]);
        }
    }

    private void m(String string) {
        if (this.O != null && this.O.player != null) {
            this.O.player.sendMessage(Text.literal("Blacklist Auto Elytra Pilot: " + string), false);
        }
    }

    private void f(NotificationManager.NotifType notifType, String string) {
        BlacklistLog.info((String)this.U(), (String)"Notice: {}", (Object[])new Object[]{string});
        if (string.equals(this.qe) && this.U - this.l < 100) {
            return;
        }
        this.qe = string;
        this.l = this.U;
        switch ((String)this.D.getValue()) {
            case "Toast": {
                NotificationManager.getInstance().push("Auto Elytra Pilot", string, notifType, 5000L);
                break;
            }
            case "Chat": {
                this.m(string.substring(0, 1).toLowerCase(Locale.ROOT) + string.substring(1));
                break;
            }
        }
    }

    private static String f(String string) {
        return string.isEmpty() ? string : string.substring(0, 1).toUpperCase(Locale.ROOT) + string.substring(1);
    }

    public void draw() {
        if (!(this.V() && ((Boolean)this.f.getValue()).booleanValue() && this.u() && this.k && this.O.world == this.qY)) {
            return;
        }
        try {
            int n2 = Theme.gradient((double)0.25);
            double d2 = this.f(this.qP, this.qu);
            GizmoDrawing.line(new Vec3d(this.qP, d2, this.qu), new Vec3d(this.qP, d2 + 256.0, this.qu), ColorUtil.alpha((int)n2, (double)0.9), 3.0f).ignoreOcclusion();
            Vec3d vec3d = this.O.player.getEntityPos();
            if (!this.qW.isEmpty() && this.q2 != ElytraPilot.State.LAND && this.O.player.isGliding()) {
                for (Vec3d vec3d2 : this.qW) {
                    GizmoDrawing.line(vec3d, vec3d2, ColorUtil.alpha((int)n2, (double)0.8), 2.0f).ignoreOcclusion();
                    vec3d = vec3d2;
                }
            }
            GizmoDrawing.line(vec3d, new Vec3d(this.qP, Math.max(d2, vec3d.y - 40.0), this.qu), ColorUtil.alpha((int)n2, (double)0.35), 1.5f).ignoreOcclusion();
            if (this.qx != null) {
                GizmoDrawing.box(new Box(this.qx.x - 1.5, this.qx.y, this.qx.z - 1.5, this.qx.x + 1.5, this.qx.y + 0.1, this.qx.z + 1.5), DrawStyle.filledAndStroked(-14249, 2.0f, 872400983)).ignoreOcclusion();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)this.U(), (String)"Waypoint line failed", (Throwable)runtimeException);
        }
    }

    public BotPanel.HudCard hudCard() {
        if (!(this.V() && ((Boolean)this.q_.getValue()).booleanValue() && this.u() && this.k && this.O.world == this.qY)) {
            return null;
        }
        double d2 = this.F <= 0.0 ? -1.0 : Math.clamp(1.0 - this.o() / this.F, 0.0, 1.0);
        int n2 = this.vg();
        String string = this.vJ();
        return new BotPanel.HudCard(this.n(), (String)(d2 < 0.0 ? "" : Math.round(d2 * 100.0) + "%"), string == null || string.isBlank() ? "Starting" : string, ElytraControl.usableRockets((ClientPlayerEntity)this.O.player) + " rockets" + (String)(n2 >= 0 ? ", elytra " + n2 + "/" + this.ve() : ""), d2);
    }

    public ElytraPilot.State state() {
        return this.q2;
    }

    public boolean flying() {
        return this.k;
    }

    public double distanceLeft() {
        return this.k && this.O != null && this.O.player != null ? this.o() : -1.0;
    }

    public int rocketsUsed() {
        return this.qH;
    }

    public Vec3d landingSpot() {
        return this.qx;
    }

    private static /* synthetic */ boolean W(ItemStack itemStack) {
        return itemStack.get(DataComponentTypes.FOOD) != null;
    }

    public static enum e {

        e,
        K,
        D;

    }

    public static enum h {

        Y,
        X,
        S,
        D,
        T,
        u;

    }
}

