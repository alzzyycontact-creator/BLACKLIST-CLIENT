/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.AreaMiner
 *  com.blacklist.bot.BotPanel
 *  com.blacklist.bot.BotPanel$Command
 *  com.blacklist.bot.BotPanel$Group
 *  com.blacklist.bot.BotPanel$HudCard
 *  com.blacklist.bot.BotPanel$Setup
 *  com.blacklist.bot.BotPanel$Status
 *  com.blacklist.control.CameraMovement
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.ControlServices
 *  com.blacklist.control.InputBinding
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.MovementControl
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.gui.NotificationManager
 *  com.blacklist.gui.NotificationManager$NotifType
 *  com.blacklist.world.NativeMining
 *  com.blacklist.world.TunnelMotion
 *  com.blacklist.world.TunnelMotion$Pace
 *  com.blacklist.world.WorldAutomation
 *  com.blacklist.loader.AreaDig
 *  com.blacklist.loader.AreaDig$Settings
 *  com.blacklist.mixin.CombatLocalPlayerAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.player.Freecam
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.KeybindSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.module.setting.StringSetting
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.Theme
 */
package com.blacklist.loader.features.automation;

import com.blacklist.bot.AreaMiner;
import com.blacklist.bot.BotPanel;
import com.blacklist.control.CameraMovement;
import com.blacklist.control.CameraState;
import com.blacklist.control.ControlServices;
import com.blacklist.control.InputBinding;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.gui.NotificationManager;
import com.blacklist.world.NativeMining;
import com.blacklist.world.TunnelMotion;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.AreaDig;
import com.blacklist.loader.features.automation.c;
import com.blacklist.loader.features.automation.f;
import com.blacklist.loader.features.automation.g;
import com.blacklist.loader.features.automation.m;
import com.blacklist.loader.features.automation.n;
import com.blacklist.loader.features.automation.r;
import com.blacklist.loader.features.automation.w;
import com.blacklist.loader.features.automation.y;
import com.blacklist.loader.features.automation.z;
import com.blacklist.loader.features.automation.z6;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.player.Freecam;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import java.lang.invoke.CallSite;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FallingBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.block.AbstractBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;

public final class a
implements AreaDig {
    public static final int a4 = 400;
    public static final int go = 3;
    public static final int RC = 2400;
    public static final int ah = 600;
    public static final int a1 = 3;
    public static final int u = 40;
    private static final int gd = 8;
    private static final int LL = 20000;
    private static final int Lw = 2;
    public static final int RA = -1000000000;
    public static final int gU = 200;
    public static final int LN = 60;
    private StringSetting g8;
    private StringSetting gD;
    private StringSetting g0;
    private NumberSetting LX;
    private NumberSetting LG;
    private NumberSetting R1;
    private BooleanSetting gP;
    private BooleanSetting a5;
    private BooleanSetting Lq;
    private BooleanSetting ac;
    private NumberSetting Lf;
    private BooleanSetting w;
    private NumberSetting L4;
    private BooleanSetting R6;
    private BooleanSetting gM;
    private BooleanSetting mV;
    private BooleanSetting aP;
    private BooleanSetting h;
    private BooleanSetting R3;
    private KeybindSetting LC;
    private BooleanSetting i;
    private ModeSetting aE;
    private BooleanSetting LJ;
    private NumberSetting g7;
    private z H;
    private Object LK;
    private Object Re;
    private int gK;
    private boolean gq;
    private boolean g9;
    private r LT = com.blacklist.loader.features.automation.a.r.k;
    private final List<BlockPos> j = new ArrayList<BlockPos>();
    private final List<BlockPos> at = new ArrayList<BlockPos>();
    private int ab = -1000000000;
    private int ao;
    private final Map<BlockPos, Integer> aL = new HashMap<BlockPos, Integer>();
    private final Map<BlockPos, Integer> b = new HashMap<BlockPos, Integer>();
    private final Map<BlockPos, Integer> z = new HashMap<BlockPos, Integer>();
    private final Map<BlockPos, Integer> Rn = new HashMap<BlockPos, Integer>();
    private final Map<BlockPos, BlockState> RN = new HashMap<BlockPos, BlockState>();
    private final Map<BlockPos, String> Li = new HashMap<BlockPos, String>();
    private int L2;
    private int X;
    private final Map<BlockPos, Integer> gp = new HashMap<BlockPos, Integer>();
    private static final int RZ = 200;
    private final int[] as = new int[5];
    private final int[] gN = new int[5];
    private final Map<BlockPos, Integer> Lj = new HashMap<BlockPos, Integer>();
    private int Rf;
    private final Set<BlockPos> gg = new HashSet<BlockPos>();
    private final Set<Long> gG = new HashSet<Long>();
    private int O;
    private int gn;
    private BlockPos gi;
    private BlockPos Lg;
    private BlockState gf;
    private final Map<BlockPos, BlockState> g2 = new HashMap<BlockPos, BlockState>();
    private boolean L1;
    private BlockPos LW;
    private int aG;
    private Boolean Rl;
    private BlockPos R5;
    private final Map<BlockPos, BlockState> a_ = new HashMap<BlockPos, BlockState>();
    private int RW;
    private final Set<BlockPos> LE = new HashSet<BlockPos>();
    public static final int LM = 10;
    private List<com.blacklist.loader.features.automation.r.f> gz = List.of();
    private int gt;
    private int am;
    private int g4;
    private int Rg;
    private Vec3d ar;
    private List<com.blacklist.loader.features.automation.r.f> Rk = List.of();
    private BlockPos gJ;
    private double aT;
    private double Rx;
    private double Rr = 0.245;
    private double gA = 0.6;
    private final SplittableRandom an = new SplittableRandom();
    private BlockPos L3;
    private int Rc;
    private BlockPos az;
    public static final double Rj = 0.015;
    public static final int gV = 20;
    public static final int Ri = 50;
    private List<f.r> af = List.of();
    private List<f.r> F = List.of();
    private List<f.r> LS = List.of();
    private List<f.r> aa;
    private final Set<f.r> Rm = new HashSet<f.r>();
    private List<f.r> aV = List.of();
    private int o = -1;
    private int Y = -1000000000;
    private int G = -1;
    private int gb = -1000000000;
    private int a6;
    private final Map<Long, Integer> Lm = new HashMap<Long, Integer>();
    private int a = -1;
    private int Lk;
    private int L;
    private int gk = -1;
    private int Rv = -1000000000;
    private int LQ = -1000000000;
    private int gS;
    private int RT = -1;
    private int gE = -1000000000;
    private boolean RM;
    private boolean aZ;
    private boolean gs;
    private final Set<BlockPos> aR = new HashSet<BlockPos>();
    private int a9 = -1;
    private BlockPos R2;
    private Direction c;
    private boolean gT;
    private long N = Long.MIN_VALUE;
    private float LF;
    private float d;
    public static final float gX = 2.5f;
    public static final float ay = -2.0f;
    public static final float gR = 6.0f;
    public static final float ai = 25.0f;
    public static final double RG = 0.12;
    public static final int aJ = 3;
    public static final int a3 = 5;
    private final n Rh = new n();
    private final Set<BlockPos> e = new HashSet<BlockPos>();
    public static final int Lb = 60;
    private boolean gj;
    private int a7;
    private int Z;
    private float gQ;
    private float gW;
    private BlockPos gu;
    private int Lh = -1000000000;
    private int Rp;
    private double L9;
    public static final double M = 0.035;
    public static final int gC = 80;
    public static final double Rq = 6.0;
    private final Set<BlockPos> L7 = new HashSet<BlockPos>();
    private BlockPos aA;
    private int L5 = -1;
    private boolean k;
    private int RF;
    private Vec3d L0;
    private double Lu;
    public static final int R7 = 30;
    private Vec3d LZ = Vec3d.ZERO;
    private boolean RO;
    private boolean C;
    private boolean RE;
    private int W = Integer.MIN_VALUE;
    private int R = -1;
    private final Set<Item> p = new HashSet<Item>();
    private BlockPos LY;
    private BlockPos Ln;
    private boolean LA;
    private int LP = -1;
    private int V;
    public static final int A = 3;
    private final Set<BlockPos> Ll = new HashSet<BlockPos>();
    private boolean Ra;
    private boolean rV;
    private boolean al;
    private boolean gB;
    private BlockPos LR;
    private final boolean[] ga = new boolean[2];
    private Screen LB;
    public static final double LD = 128.0;
    private boolean g3;
    private int gZ;
    private int v;
    private final Set<Integer> R9 = new HashSet<Integer>();
    public static final int Lz = 1200;
    private int aB;
    private int t;
    private boolean L_;
    private final TunnelMotion J = new TunnelMotion(TunnelMotion.Pace.QUICK);
    private g Ld;
    private String T;
    private String LH;
    private String gc;
    private int aM = -1;
    private boolean S;
    private boolean aU;
    private final Set<BlockPos> a8 = new HashSet<BlockPos>();
    private int RB = -1;
    private boolean aD;
    private z gl;
    private int gx;
    public static final int a2 = 20000;
    private int gL;
    private final Set<BlockPos> K = new HashSet<BlockPos>();
    public static final int Lt = 3;
    private int B = -1;
    private int LU = -1;
    private int RQ = -1000000000;
    private long aQ;
    private long aW;
    private final c aK = new c();
    private long LO;
    private long Lv;
    private boolean Rb;
    private int RX;
    private int Q = -1000000000;
    private int E = -1;
    private int g6 = -1000000000;
    public static final long Rz = 250L;
    public static final int RU = 256;
    public static final int au = 200000;
    public static final long D = 15000L;
    private Set<BlockPos> aH;
    private Set<BlockPos> Rd;
    private String gy = "";
    private String fV = "";
    private y Lx;
    private int gr = -1000000000;
    private int aN;
    private final List<BlockPos> RY = new ArrayList<BlockPos>();
    public static final int n = 8;
    public static final int Lp = 12000;
    private AreaMiner P;
    private MinecraftClient gw = MinecraftClient.getInstance();
    private int RI;
    private int Ro;
    private long gH;
    private String RV = "";
    public static final long Ly = 5000000L;
    public static final int La = 6;
    private f.r Le;
    private int Lo = -1;
    private int aC = -1;
    private int gI;
    private int LV;
    private long Ls = Long.MIN_VALUE;
    private final Set<Long> aO = new HashSet<Long>();
    public static final int aj = 32;
    public static final int Rt = 3;
    private BlockPos l;
    private int aS = -1;
    public static final int L6 = 2;
    private int gO;
    private int aw;
    private String ap;
    private String ge;
    private int Rw;
    private String LI;
    private String Rs;
    private int ag;
    public static final int gm = 16;
    private Set<Long> ad = Set.of();
    private long y = Long.MIN_VALUE;
    private int R8 = Integer.MIN_VALUE;
    private int av = -1;
    private int aq = -1000000000;
    private int aY;
    private int aI = -1;
    public static final int RS = 6;
    public static final int s = 8;
    public static final int Lc = 16;
    public static final int ax = 2;
    public static final int aX = 6;
    public static final float a0 = 1.5f;
    public static final int gh = 5;
    public static final int ae = 3;
    private BlockPos R4;
    private BlockPos g5;
    private int ak;
    private int Lr;
    private int gv = -1000000000;
    private int x;
    private int L8;
    private final Map<BlockPos, Integer> g_ = new HashMap<BlockPos, Integer>();
    private float g = 88.0f;
    private String q;
    public static final double I = 0.18;
    public static final double gY = Math.cos(Math.toRadians(70.0));
    public static final double U = 0.75;
    private final Set<BlockPos> g1 = new HashSet<BlockPos>();
    private int aF;
    public static final int gF = 10;

    private static int o(double d2) {
        return d2 < 2.0 ? 0 : (d2 < 3.0 ? 1 : (d2 < 3.5 ? 2 : (d2 < 4.0 ? 3 : 4)));
    }

    private MinecraftClient Z() {
        this.gw = MinecraftClient.getInstance();
        return this.gw;
    }

    private boolean Y() {
        return this.gw != null && this.gw.player != null && this.gw.world != null;
    }

    private boolean m() {
        return this.P.ready();
    }

    private String XR() {
        return this.P.waitReason();
    }

    private void S(String string) {
        this.P.status(string);
    }

    private String XT() {
        return this.P.getStatus();
    }

    private String o() {
        return this.P.getName();
    }

    private boolean c() {
        return this.P.isRuntimeActive();
    }

    private boolean s() {
        return this.P.isEnabled();
    }

    private void X1() {
        this.P.disable();
    }

    private void Xh() {
        this.P.enable();
    }

    private boolean O() {
        return this.P.allowsScreenInteractions();
    }

    public void attach(AreaMiner areaMiner, AreaDig.Settings settings) {
        this.P = areaMiner;
        this.gw = MinecraftClient.getInstance();
        this.g8 = settings.corner1();
        this.gD = settings.corner2();
        this.g0 = settings.drillName();
        this.LX = settings.layerHeight();
        this.LG = settings.passWidth();
        this.R1 = settings.reach();
        this.gP = settings.sweepLeftovers();
        this.a5 = settings.sprint();
        this.Lq = settings.placeBlocks();
        this.ac = settings.autoEat();
        this.Lf = settings.gappleAfterLosing();
        this.w = settings.xpRepair();
        this.L4 = settings.repairAt();
        this.R6 = settings.showArea();
        this.gM = settings.showPath();
        this.mV = settings.pauseInGui();
        this.aP = settings.notifyWhenDone();
        this.h = settings.showProgress();
        this.R3 = settings.collectDrops();
        this.LC = settings.selectKey();
        this.i = settings.autoTool();
        this.aE = settings.drillCut();
        this.LJ = settings.crouch();
        this.g7 = settings.cameraSpeed();
        this.Ld = new g((Module)areaMiner);
        this.Lx = new y((WorldAutomation)areaMiner, this.J, vec3d -> this.aimAt(vec3d, 12.0f));
    }

    public void close() {
        if (this.P == null) {
            return;
        }
        if (this.H != null || this.aH != null) {
            BlacklistLog.info((String)this.o(), (String)"Miner closed after {} blocks; walking, mining, placing and eating released", (Object[])new Object[]{this.O});
        }
        this.c("the feature was closed");
        this.gB = false;
        if (this.aU || this.H != null || this.aH != null) {
            this.XI();
            this.Ld.reset();
        }
        NativeMining.release((Module)this.P);
        PlacementControl.cancel((Module)this.P);
        InteractionController.cancel((Module)this.P);
    }

    public String startBlockSet(Collection<BlockPos> collection, String string) {
        a a2 = this;
        if (a2.s()) {
            return "Auto Area Miner is already on; turn it off first.";
        }
        String string2 = BotPanel.running((Module)this.P);
        if (string2 != null) {
            return "Turn off " + string2 + " first; one bot runs at a time.";
        }
        if (collection == null || collection.isEmpty()) {
            return "There is nothing to mine.";
        }
        HashSet<BlockPos> hashSet = new HashSet<BlockPos>(collection.size() * 2);
        for (BlockPos blockPos : collection) {
            hashSet.add(blockPos.toImmutable());
        }
        a2.T = null;
        a2.Rd = hashSet;
        a2.f = string == null ? "" : string;
        a2.Xh();
        return null;
    }

    public boolean stopBlockSet(String string) {
        a a2 = this;
        if (!a2.c() || a2.aH == null || a2.aD) {
            return false;
        }
        BlacklistLog.info((String)a2.o(), (String)"Mine Out stopped: {}", (Object[])new Object[]{string});
        a2.P("stopped mining out " + a2.gy + ": " + string + ".");
        a2.X1();
        return true;
    }

    public boolean miningBlockSet() {
        a a2 = this;
        return a2.c() && a2.aH != null && !a2.aD;
    }

    public int blockSetLeft() {
        a a2 = this;
        return a2.aH == null || a2.aD ? -1 : Math.max(0, a2.LU);
    }

    public void turnOff(Runnable runnable) {
        this.T = null;
        runnable.run();
    }

    public List<BotPanel.Command> commands() {
        return List.of(new BotPanel.Command("Area", "Select the area with a free camera", this::XN), new BotPanel.Command("Area", "Show the area", this::B), new BotPanel.Command("Area", "Clear corners", this::l), new BotPanel.Command("Drill", "Use the item in your hand", this::XP), new BotPanel.Command("Drill", "Pick it from your inventory", this::Xw), new BotPanel.Command("Drill", "No drill, pickaxe only", this::q));
    }

    public String detail() {
        String string = ((String)this.g0.getValue()).trim();
        if (string.isEmpty()) {
            return "Drill: none, your best pickaxe mines everything.";
        }
        if (!this.Y()) {
            return "Drill: any item named like \"" + string + "\".";
        }
        int n2 = this.b();
        if (n2 >= 0) {
            return "Drill: " + this.gw.player.getInventory().getStack(n2).getName().getString() + " (hotbar slot " + (n2 + 1) + ").";
        }
        return "Drill: \"" + string + "\" is not in your hotbar, so the pickaxe mines everything.";
    }

    private String B() {
        z.l l5 = this.z();
        if (l5 == null) {
            return "Set both corners first.";
        }
        if (!this.Y()) {
            return "Join a world first.";
        }
        this.aW = System.currentTimeMillis() + 15000L;
        return "Showing " + l5.u() + " for 15 seconds.";
    }

    private String XN() {
        if (!this.Y()) {
            return "Join a world first.";
        }
        String string = this.X8();
        return string != null ? string : "Fly around and aim: left click sets corner 1, right click sets corner 2, Esc finishes.";
    }

    private String XP() {
        if (!this.Y()) {
            return "Join a world first.";
        }
        ItemStack itemStack = this.gw.player.getMainHandStack();
        if (itemStack.isEmpty()) {
            return "Hold your drill first.";
        }
        return this.G(itemStack);
    }

    private String Xw() {
        if (!this.Y()) {
            return "Join a world first.";
        }
        if (this.c()) {
            return "Turn the miner off before changing the drill.";
        }
        this.gB = true;
        this.LB = this.gw.currentScreen;
        this.gw.setScreen(new InventoryScreen(this.gw.player));
        BlacklistLog.debug((String)this.o(), (String)"Picking the drill from the inventory", (Object[])new Object[0]);
        this.P("click your drill in your inventory. Nothing moves; Esc cancels.");
        return "Click your drill in your inventory. Nothing moves; Esc cancels.";
    }

    private String q() {
        this.g0.setValue("");
        this.L();
        return "No drill: your best pickaxe mines everything.";
    }

    private String G(ItemStack itemStack) {
        String string = itemStack.getName().getString().trim();
        if (string.length() > 128) {
            string = string.substring(0, 128);
        }
        this.g0.setValue(string);
        this.L();
        BlacklistLog.info((String)this.o(), (String)"Drill set to {}", (Object[])new Object[]{string});
        return "Drill set to " + string + ".";
    }

    public boolean pickDrill(ItemStack itemStack) {
        a a2 = this;
        if (!a2.gB || itemStack == null || itemStack.isEmpty()) {
            return false;
        }
        a2.gB = false;
        String string = a2.G(itemStack);
        a2.P(string.substring(0, 1).toLowerCase(Locale.ROOT) + string.substring(1));
        Screen screen = a2.LB;
        a2.LB = null;
        this.Z().setScreen(screen);
        return true;
    }

    public boolean pickingDrill() {
        a a2 = this;
        return a2.gB;
    }

    private String l() {
        if (this.c()) {
            return "Turn the miner off before clearing the corners.";
        }
        this.g8.setValue("");
        this.gD.setValue("");
        this.aW = 0L;
        this.L();
        return "Corners cleared.";
    }

    private void L() {
        ControlServices.saveProfileLater();
    }

    public String summary() {
        if (this.aH != null && this.H != null && this.c()) {
            return "Mining out " + this.gy + ": " + this.H.z().u() + ". " + this.d() + ".";
        }
        z.l l5 = this.z();
        if (l5 == null) {
            return "Set both corners to choose the area.";
        }
        String string = "Area: " + l5.u();
        if (!this.c() || this.H == null) {
            return string + ". Stand on top of it and turn the miner on.";
        }
        return string + ". " + this.d() + ".";
    }

    public List<BotPanel.Group> settingGroups() {
        return List.of(new BotPanel.Group("Area", List.of(this.g7, this.LC)).with(new BotPanel.Setup(this::Xx, List.of(List.of(this.P.action("Pick with camera", "Select the area with a free camera"), this.P.action("Show", "Show the area").availableWhen(() -> this.z() != null), this.P.action("Clear", "Clear corners").availableWhen(() -> this.z() != null))))), new BotPanel.Group("Drill", List.of(this.g0, this.aE)).with(new BotPanel.Setup(this::X7, List.of(List.of(this.P.action("Held item", "Use the item in your hand"), this.P.action("From inventory", "Pick it from your inventory"), this.P.action("No drill", "No drill, pickaxe only"))))), new BotPanel.Group("While mining", List.of(this.i, this.Lq, this.R3, this.a5, this.LJ)), new BotPanel.Group("Food and repair", List.of(this.ac, this.Lf, this.w, this.L4)), new BotPanel.Group("Display", List.of(this.R6, this.gM, this.h, this.aP)), BotPanel.Group.advanced((String)"Advanced", List.of(this.g8, this.gD, this.LX, this.LG, this.R1, this.gP, this.mV)));
    }

    private String Xx() {
        z.l l5 = this.z();
        if (l5 == null) {
            return "Not set. Pick two opposite corners.";
        }
        return l5.u() + (com.blacklist.loader.features.automation.a.J(l5) != null ? ", too wide to mine" : "");
    }

    private String X7() {
        if (!this.Y()) {
            return this.detail();
        }
        int n2 = this.t();
        return this.detail() + (String)(n2 >= 0 ? " Pickaxe: " + this.gw.player.getInventory().getStack(n2).getName().getString() + "." : " No pickaxe in your hotbar.");
    }

    public BotPanel.Status status() {
        if (this.c()) {
            return new BotPanel.Status((String)(this.H == null ? "Starting." : (String)(this.aH != null ? "Mining out " + this.gy + ". " : "") + this.d() + "."), false);
        }
        z.l l5 = this.z();
        if (l5 == null) {
            return new BotPanel.Status("Set the area, then turn the module on.", false);
        }
        if (com.blacklist.loader.features.automation.a.J(l5) != null) {
            return new BotPanel.Status("Each side across can be at most 256 blocks. Pick the corners again.", true);
        }
        if (!this.Y()) {
            return new BotPanel.Status("Area set. Join the world it is in.", false);
        }
        String string = BotPanel.running((Module)this.P);
        if (string != null) {
            return new BotPanel.Status(string + " is running. One bot runs at a time.", true);
        }
        BlockPos blockPos = this.R();
        int n2 = Math.max(Math.max(l5.v() - blockPos.getX(), blockPos.getX() - l5.Q()), Math.max(l5.T() - blockPos.getZ(), blockPos.getZ() - l5.H()));
        if (n2 > 16) {
            return new BotPanel.Status("You are " + n2 + " blocks from the area. Stand on it or next to it.", true);
        }
        if (blockPos.getY() < l5.N()) {
            return new BotPanel.Status("You are below the area. Stand on top of it or inside it.", true);
        }
        int n3 = this.t();
        int n4 = this.b();
        if (n3 < 0 && n4 < 0) {
            return new BotPanel.Status("Put a pickaxe or your drill in your hotbar.", true);
        }
        int n5 = (int)Math.ceil((double)l5.B() / (Double)this.LX.getValue());
        ArrayList<String> arrayList = new ArrayList<String>();
        for (int n6 : new int[]{n4, n3}) {
            if (n6 < 0) continue;
            arrayList.add(this.gw.player.getInventory().getStack(n6).getName().getString());
        }
        Object object = new StringBuilder("Will clear " + l5.u() + " in " + n5 + (n5 == 1 ? " layer" : " layers") + " with " + String.join((CharSequence)" and ", arrayList) + ".");
        if (((Boolean)this.Lq.getValue()).booleanValue() && this.j() < 0) {
            ((StringBuilder)object).append(" No blocks in your hotbar for bridging or plugging lava.");
        }
        if (((Boolean)this.ac.getValue()).booleanValue() && com.blacklist.loader.features.automation.g.E(itemStack -> itemStack.get(DataComponentTypes.FOOD) != null) < 0) {
            ((StringBuilder)object).append(" No food in your hotbar.");
        }
        return new BotPanel.Status(((StringBuilder)object).toString(), false);
    }

    private z.l z() {
        int[] nArray = com.blacklist.loader.features.automation.z.K((String)this.g8.getValue());
        int[] nArray2 = com.blacklist.loader.features.automation.z.K((String)this.gD.getValue());
        return nArray == null || nArray2 == null ? null : z.l.T(nArray, nArray2);
    }

    private String X8() {
        if (this.c()) {
            return "Turn the miner off before choosing a new area.";
        }
        if (this.Ra) {
            return null;
        }
        this.Ra = true;
        this.ga[1] = false;
        this.ga[0] = false;
        this.LR = null;
        this.gw.setScreen(null);
        Freecam freecam = this.C();
        if (freecam != null && (freecam.isEnabled() || !freecam.isHoldMode())) {
            freecam.guide(((Double)this.g7.getValue()).doubleValue());
            if (!freecam.isEnabled()) {
                freecam.setEnabled(true);
                this.rV = freecam.isEnabled();
            }
            if (!freecam.isEnabled()) {
                freecam.endGuide();
            }
        }
        boolean bl = freecam != null && freecam.isEnabled();
        BlacklistLog.info((String)this.o(), (String)"Picking corners{}", (Object[])new Object[]{bl ? " with Freecam at " + freecam.guidedSpeed() + " blocks/s" : " from your own view"});
        if (bl) {
            this.P("fly with the movement keys at " + ((Double)this.g7.getValue()).intValue() + " blocks a second; the mouse wheel changes it. Esc finishes.");
        }
        return null;
    }

    private Freecam C() {
        return (Freecam)ControlServices.module(Freecam.class);
    }

    public static String J(z.l l5) {
        if (l5.e() <= 256 && l5.f() <= 256) {
            return null;
        }
        return String.format(Locale.ROOT, "the area is %,d x %,d x %,d blocks; each side across can be at most %d. One corner is probably left from another world or server, so pick both corners again", l5.e(), l5.B(), l5.f(), 256);
    }

    private void c(String string) {
        if (!this.Ra) {
            return;
        }
        this.Ra = false;
        this.LR = null;
        Freecam freecam = this.C();
        if (freecam != null) {
            freecam.endGuide();
            if (this.rV && freecam.isEnabled()) {
                freecam.setEnabled(false);
            }
        }
        this.rV = false;
        this.L();
        z.l l5 = this.z();
        if (l5 != null) {
            this.aW = System.currentTimeMillis() + 15000L;
        }
        BlacklistLog.info((String)this.o(), (String)"Corner picking ended ({}); area {}, picked corners {}{}", (Object[])new Object[]{string, l5 == null ? "incomplete" : l5.u(), this.ga[0] ? "1" : "", this.ga[1] ? "2" : ""});
        if (!this.Y()) {
            return;
        }
        if (l5 == null) {
            this.P("corner picking ended; set both corners to choose the area.");
        } else if (com.blacklist.loader.features.automation.a.J(l5) != null) {
            int n2;
            int n3 = this.ga[0] && !this.ga[1] ? 2 : (n2 = this.ga[1] && !this.ga[0] ? 1 : 0);
            this.P(n2 > 0 ? "corner " + n2 + " is still " + (String)(n2 == 1 ? this.g8 : this.gD).getValue() + " from before, so the area is " + l5.u() + ". Pick corner " + n2 + " too (" + (n2 == 1 ? "left" : "right") + " click)." : "the area is " + l5.u() + "; each side across can be at most 256 blocks. Pick the corners again.");
        } else {
            this.P("area set: " + l5.u() + ". Stand on top of it and turn the miner on.");
        }
    }

    public boolean selectingArea() {
        a a2 = this;
        return a2.Ra;
    }

    public void selectClick(int n2) {
        a a2 = this;
        if (!a2.Ra || !a2.Y()) {
            return;
        }
        BlockPos blockPos = a2.Xe();
        if (blockPos == null) {
            a2.P("aim at a block to set a corner.");
            return;
        }
        StringSetting stringSetting = n2 == 0 ? a2.g8 : a2.gD;
        stringSetting.setValue(com.blacklist.loader.features.automation.z.y(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
        a2.ga[n2 == 0 ? 0 : 1] = true;
        BlacklistLog.debug((String)a2.o(), (String)"Corner {} picked at {}", (Object[])new Object[]{n2 + 1, blockPos.toShortString()});
    }

    private BlockPos Xe() {
        boolean bl = CameraState.free();
        Vec3d vec3d = bl ? CameraState.position((float)1.0f) : this.gw.player.getEyePos();
        float f2 = bl ? CameraState.yaw() : this.gw.player.getYaw();
        float f3 = bl ? CameraState.pitch() : this.gw.player.getPitch();
        Vec3d vec3d2 = vec3d.add(Vec3d.fromPolar(f3, f2).multiply(128.0));
        BlockHitResult blockHitResult = this.gw.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.gw.player));
        return blockHitResult.getType() == HitResult.Type.BLOCK ? blockHitResult.getBlockPos().toImmutable() : null;
    }

    public void clientTick() {
        this.x();
    }

    public void cornerChanged() {
        this.aW = System.currentTimeMillis() + 15000L;
    }

    private void x() {
        boolean bl;
        if (!this.Y()) {
            if (this.Ra) {
                this.Ra = false;
                this.rV = false;
                Freecam freecam = this.C();
                if (freecam != null) {
                    freecam.endGuide();
                }
            }
            this.gB = false;
            return;
        }
        if (this.gB && !(this.gw.currentScreen instanceof InventoryScreen)) {
            this.gB = false;
            this.LB = null;
        }
        boolean bl2 = bl = (Integer)this.LC.getValue() != -1 && this.gw.currentScreen == null && this.gw.isWindowFocused() && InputBinding.down((long)this.gw.getWindow().getHandle(), (int)((Integer)this.LC.getValue()));
        if (bl && !this.al) {
            if (this.Ra) {
                this.c("key pressed");
            } else {
                String string = this.X8();
                if (string != null) {
                    this.P(string.substring(0, 1).toLowerCase(Locale.ROOT) + string.substring(1));
                }
            }
        }
        this.al = bl;
        if (!this.Ra) {
            return;
        }
        if (this.gw.currentScreen != null) {
            this.c("menu opened");
            return;
        }
        this.LR = this.Xe();
    }

    public void enable(Runnable runnable) {
        int n2;
        int n3;
        boolean bl;
        runnable.run();
        this.XI();
        if (this.Ra) {
            this.c("miner turned on");
        }
        if (this.T != null) {
            String string = this.T;
            this.T = null;
            this.s("it stopped earlier because " + string + ". Turn it on again to carry on");
            return;
        }
        if (this.Rd != null) {
            Set<BlockPos> set = this.Rd;
            this.Rd = null;
            this.J(set, this.fV);
            return;
        }
        z.l l5 = this.z();
        if (l5 == null) {
            this.s("set both corners first");
            return;
        }
        String string = com.blacklist.loader.features.automation.a.J(l5);
        if (string != null) {
            this.s(string);
            return;
        }
        String string2 = BotPanel.running((Module)this.P);
        if (string2 != null) {
            this.s("turn off " + string2 + " first; one bot runs at a time");
            return;
        }
        BlockPos blockPos = this.R();
        double d2 = Math.max(Math.max(l5.v() - blockPos.getX(), blockPos.getX() - l5.Q()), Math.max(l5.T() - blockPos.getZ(), blockPos.getZ() - l5.H()));
        if (d2 > 16.0) {
            this.s("stand inside or next to the area to start (you are " + (int)d2 + " blocks away)");
            return;
        }
        if (blockPos.getY() < l5.N()) {
            this.s("you are below the area; stand on top of it or inside it");
            return;
        }
        int n4 = this.t();
        boolean bl2 = bl = n4 < 0 && this.b() >= 0;
        if (n4 < 0 && !bl) {
            this.s("put a pickaxe or your drill in your hotbar");
            return;
        }
        ItemStack itemStack2 = this.gw.player.getInventory().getStack(bl ? this.b() : n4);
        this.H = new z(l5, ((Double)this.LX.getValue()).intValue(), ((Double)this.LG.getValue()).intValue(), blockPos.getX(), blockPos.getZ());
        this.LK = this.gw.world;
        this.Re = this.gw.player;
        this.Ld.J();
        this.gq = this.b() < 0;
        int n5 = blockPos.getY() > l5.Y() ? 0 : Math.max(0, this.H.Z(blockPos.getY()));
        boolean bl3 = n5 > 0 && (this.J().equals(this.gc) && n5 >= this.aM || this.I(blockPos));
        int n6 = n3 = bl3 ? n5 : this.Xf();
        if (n3 == -1) {
            BlacklistLog.info((String)this.o(), (String)"Nothing to mine in {}", (Object[])new Object[]{l5.u()});
            this.P("there is nothing to mine in " + l5.u() + ": every block in it is gone already.");
            this.S = true;
            this.X1();
            return;
        }
        boolean bl4 = n3 >= 0 && n3 < n5;
        int n7 = n2 = bl4 ? this.b(this.H.V(n5).N()) : 0;
        if (bl4 && (!((Boolean)this.Lq.getValue()).booleanValue() || this.j() < 0)) {
            this.s("the layers above you still have " + n2 + " blocks to mine. Stand on top of the area to start, or put blocks in your hotbar with Place Blocks on so the miner can pillar up to them");
            return;
        }
        if (bl4 && d2 > 2.0) {
            this.s("the layers above you still have " + n2 + " blocks to mine. Stand on top of the area, or right next to it (you are " + (int)d2 + " blocks away) so the miner can pillar up beside it");
            return;
        }
        this.gn = this.gK = bl4 ? n3 : n5;
        this.aQ = System.currentTimeMillis();
        this.B = this.LU = this.Xk();
        this.RQ = this.gw.player.age;
        this.RX = this.gK > 0 ? this.b(this.H.V(this.gK).N()) : 0;
        this.aW = 0L;
        StringBuilder stringBuilder = new StringBuilder(itemStack2.getName().getString());
        int n8 = this.b();
        if (n8 >= 0 && !bl) {
            stringBuilder.insert(0, this.gw.player.getInventory().getStack(n8).getName().getString() + " and ");
        }
        String string3 = bl4 ? ", pillaring up to layer " + (this.gK + 1) + " first: the layers above you still have " + n2 + " blocks" : (this.gK > 0 ? ", starting at layer " + (this.gK + 1) + " where you stand (the " + this.b(this.H.V(this.gK).N()) + " blocks in the layers above you are mined at the end)" : "");
        this.P("mining " + l5.u() + " in " + this.H.s() + " layers with " + String.valueOf(stringBuilder) + string3 + ".");
        ArrayList<Object> arrayList = new ArrayList<Object>();
        if (n8 < 0) {
            arrayList.add("no hotbar item matches Drill Name \"" + (String)this.g0.getValue() + "\", so the pickaxe mines everything");
        }
        if (bl) {
            arrayList.add("your drill is your only pickaxe, so it only cuts where its 3x3 stays inside the area; add a plain pickaxe to the hotbar to clear the edges too");
        }
        if (((Boolean)this.Lq.getValue()).booleanValue() && this.j() < 0) {
            arrayList.add("no solid blocks in the hotbar to pillar, bridge or plug lava with");
        }
        if (((Boolean)this.ac.getValue()).booleanValue() && com.blacklist.loader.features.automation.g.E(itemStack -> itemStack.get(DataComponentTypes.FOOD) != null) < 0) {
            arrayList.add("no food in the hotbar");
        }
        if (((Boolean)this.w.getValue()).booleanValue() && (com.blacklist.loader.features.automation.g.Y(itemStack2) || n8 >= 0 && com.blacklist.loader.features.automation.g.Y(this.gw.player.getInventory().getStack(n8))) && com.blacklist.loader.features.automation.g.E(itemStack -> itemStack.isOf(Items.EXPERIENCE_BOTTLE)) < 0) {
            arrayList.add("no XP bottles in the hotbar to mend with");
        }
        if (!arrayList.isEmpty()) {
            this.P("heads up: " + String.join((CharSequence)"; ", arrayList) + ".");
        }
        BlacklistLog.info((String)this.o(), (String)"Started: {} from {}, {} layers from layer {}, rows along {}, pass width {}, drill slot {}, {} solid blocks{}", (Object[])new Object[]{l5.u(), blockPos.toShortString(), this.H.s(), this.gK + 1, this.H.X() ? "X" : "Z", this.H.T(), n8, this.B, bl4 ? ", pillaring up from layer " + (n5 + 1) : (bl3 ? ", carrying on where you stand" : "")});
        this.aU = true;
    }

    public void disable(Runnable runnable) {
        if (this.s() && this.H != null) {
            this.T = "the world, the player or the connection changed";
            BlacklistLog.info((String)this.o(), (String)"Interrupted after {} blocks: {}", (Object[])new Object[]{this.O, this.T});
        }
        if (this.H != null && this.aH == null && this.aU) {
            this.gc = this.S ? null : this.J();
            this.aM = this.S ? -1 : this.gK;
        }
        runnable.run();
        PlacementControl.cancel((Module)this.P);
        this.Ld.reset();
        this.XI();
    }

    private void XI() {
        this.H = null;
        this.Re = null;
        this.LK = null;
        this.gK = 0;
        this.g9 = false;
        this.gq = false;
        this.LT = com.blacklist.loader.features.automation.a.r.k;
        this.j.clear();
        this.at.clear();
        this.ab = -1000000000;
        this.ao = 0;
        this.aL.clear();
        this.b.clear();
        this.z.clear();
        this.Rn.clear();
        this.RN.clear();
        this.Li.clear();
        this.gp.clear();
        this.gg.clear();
        this.gG.clear();
        this.Rh.c();
        this.gT = false;
        this.N = Long.MIN_VALUE;
        this.O = 0;
        this.Lg = null;
        this.gi = null;
        this.gf = null;
        this.g2.clear();
        this.L1 = false;
        this.X3();
        this.ar = null;
        this.Rk = List.of();
        this.gJ = null;
        this.RF = 0;
        this.L0 = null;
        this.aA = null;
        this.az = null;
        this.L3 = null;
        this.Rc = 0;
        this.L7.clear();
        this.L5 = -1;
        this.k = false;
        this.LZ = Vec3d.ZERO;
        this.RE = false;
        this.C = false;
        this.RO = false;
        this.W = Integer.MIN_VALUE;
        this.R = -1;
        this.p.clear();
        this.Ln = null;
        this.LY = null;
        this.t = 0;
        this.L_ = false;
        this.J.reset();
        this.g3 = false;
        this.v = 0;
        this.gZ = 0;
        this.R9.clear();
        this.LW = null;
        this.aG = 0;
        this.gn = 0;
        this.Rl = null;
        this.R5 = null;
        this.a_.clear();
        this.RW = 0;
        this.LE.clear();
        this.LA = false;
        this.Ll.clear();
        this.LP = -1;
        this.V = 0;
        this.LU = -1;
        this.B = -1;
        this.RQ = -1000000000;
        this.aQ = System.currentTimeMillis();
        this.aK.reset();
        this.Lv = 0L;
        this.LO = 0L;
        this.Rb = false;
        this.RX = 0;
        this.g6 = -1000000000;
        this.Q = -1000000000;
        this.E = -1;
        this.aU = false;
        this.S = false;
        this.a8.clear();
        this.RB = -1;
        this.aD = false;
        this.gl = null;
        this.gx = 0;
        this.gL = 0;
        this.K.clear();
        this.aH = null;
        this.gy = "";
        this.Lx.h();
        this.gr = -1000000000;
        this.aN = 0;
        this.RY.clear();
        this.aV = List.of();
        this.LS = this.aV;
        this.F = this.aV;
        this.af = this.aV;
        this.aa = null;
        this.Rm.clear();
        this.Lm.clear();
        this.a = -1;
        this.gS = 0;
        this.L = 0;
        this.Lk = 0;
        this.RT = -1;
        this.gk = -1;
        this.gE = -1000000000;
        this.LQ = -1000000000;
        this.Rv = -1000000000;
        this.gs = false;
        this.gj = false;
        this.aZ = false;
        this.RM = false;
        this.aR.clear();
        this.a9 = -1;
        this.gu = null;
        this.R2 = null;
        this.c = null;
        this.e.clear();
        this.Lh = -1000000000;
        this.Z = 0;
        this.a7 = 0;
        this.g5 = null;
        this.R4 = null;
        this.L8 = 0;
        this.x = 0;
        this.Lr = 0;
        this.ak = 0;
        this.gv = -1000000000;
        this.g_.clear();
        this.g = 88.0f;
    }

    private void X3() {
        this.gz = List.of();
        this.gt = 0;
        this.g4 = 0;
        this.Rg = 0;
    }

    public void tick() {
        long l5 = System.nanoTime();
        try {
            this.v();
            this.S();
        }
        finally {
            this.D(System.nanoTime() - l5);
        }
    }

    private void S() {
        long l5 = System.currentTimeMillis();
        if (this.H == null) {
            this.Lv = 0L;
            return;
        }
        if (this.Lv > 0L && !this.Rb) {
            this.LO += Math.clamp(l5 - this.Lv, 0L, 250L);
        }
        this.Lv = l5;
        int n2 = this.N();
        if (this.RQ == this.Q && n2 == this.E) {
            return;
        }
        this.Q = this.RQ;
        this.E = n2;
        this.aK.Q(this.LO, n2);
        if (this.gw.player == null || this.gw.player.age - this.g6 < 1200) {
            return;
        }
        long l9 = this.aK.S(this.LO);
        if (l9 <= 0L) {
            return;
        }
        this.g6 = this.gw.player.age;
        BlacklistLog.info((String)this.o(), (String)"Estimate: {} blocks left at {} a minute, {} left (worked {} of {})", (Object[])new Object[]{n2, String.format(Locale.ROOT, "%.0f", this.aK.F()), com.blacklist.loader.features.automation.a.M(l9), com.blacklist.loader.features.automation.a.M(this.LO), com.blacklist.loader.features.automation.a.M(l5 - this.aQ)});
    }

    private int N() {
        if (this.LU < 0) {
            return -1;
        }
        return this.LU + (this.aH == null ? this.RX : 0);
    }

    private String Q() {
        if (this.g3 || this.N() <= 0) {
            return "";
        }
        long l5 = this.aK.S(this.LO);
        return l5 <= 0L ? "" : com.blacklist.loader.features.automation.c.P(l5) + " left";
    }

    private void D(long l5) {
        int n2;
        if (this.gw.player == null) {
            return;
        }
        if (l5 > 5000000L) {
            ++this.RI;
            if (l5 > this.gH) {
                this.gH = l5;
                this.RV = this.XT();
            }
        }
        if ((n2 = this.gw.player.age) - this.Ro < 200) {
            return;
        }
        this.Ro = n2;
        this.W();
        if (this.RI == 0) {
            return;
        }
        BlacklistLog.info((String)this.o(), (String)"Miner ticks over 5 ms in the last 10 s: {}, longest {} ms while: {}", (Object[])new Object[]{this.RI, String.format(Locale.ROOT, "%.1f", (double)this.gH / 1000000.0), this.RV});
        this.RI = 0;
        this.gH = 0L;
    }

    private void v() {
        this.LZ = Vec3d.ZERO;
        this.gj = false;
        this.RE = false;
        this.C = false;
        this.RO = false;
        this.ag = 0;
        this.Rb = false;
        if (this.H == null) {
            return;
        }
        if (this.gw.world != this.LK || this.gw.player != this.Re) {
            this.s("the world or player changed");
            return;
        }
        this.W = this.gw.player.age;
        String string = com.blacklist.loader.features.automation.g.G();
        if (string != null) {
            NativeMining.release((Module)this.P);
            PlacementControl.cancel((Module)this.P);
            this.Ld.a();
            this.RO = true;
            this.S(string + ": swimming up");
            return;
        }
        if (((Boolean)this.ac.getValue()).booleanValue() && this.Ld.e(((Double)this.Lf.getValue()).intValue())) {
            NativeMining.release((Module)this.P);
            PlacementControl.cancel((Module)this.P);
            this.S("Eating");
            return;
        }
        if (this.LY != null) {
            this.X();
            return;
        }
        String string2 = this.XR();
        if (string2 != null) {
            this.Rb = true;
            this.F();
            this.S(string2);
            if (!string2.equals(this.LH)) {
                this.LH = string2;
                BlacklistLog.info((String)this.o(), (String)"Held: {}", (Object[])new Object[]{string2});
            }
            return;
        }
        this.LH = null;
        if (this.XZ()) {
            this.Rb = true;
            this.F();
            this.J.reset();
            this.S("Paused for manual movement");
            return;
        }
        if (this.gw.currentScreen instanceof HandledScreen) {
            this.Rb = true;
            this.F();
            this.S("Holding still while an inventory menu is open");
            return;
        }
        if (((Boolean)this.w.getValue()).booleanValue() && this.e()) {
            return;
        }
        if (!this.M()) {
            this.Rb = true;
            NativeMining.release((Module)this.P);
            this.LZ = Vec3d.ZERO;
            this.S("Waiting for the area to load");
            return;
        }
        if (this.I()) {
            return;
        }
        if (this.aH != null) {
            this.D();
            return;
        }
        if (!this.gw.player.isOnGround()) {
            NativeMining.release((Module)this.P);
            this.S("Waiting to land");
            return;
        }
        this.y();
        this.X0();
        this.p();
        if (this.B >= 0 && this.gw.player.age - this.RQ >= 100) {
            this.RQ = this.gw.player.age;
            this.LU = this.Xk();
        }
        if (this.g3) {
            this.G();
            return;
        }
        z.u u2 = this.H.V(this.gK);
        int n2 = this.Xu();
        if (n2 >= u2.a()) {
            this.I(u2);
        }
        if (n2 > u2.a()) {
            this.LT = com.blacklist.loader.features.automation.a.r.y;
            this.h(u2);
        } else if (n2 < u2.a()) {
            this.LT = com.blacklist.loader.features.automation.a.r.v;
            this.v(u2);
        } else {
            this.LT = com.blacklist.loader.features.automation.a.r.k;
            this.J(u2);
        }
    }

    private void F() {
        NativeMining.release((Module)this.P);
        PlacementControl.cancel((Module)this.P);
        this.LZ = Vec3d.ZERO;
    }

    private boolean XZ() {
        return this.gw.isWindowFocused() && this.gw.currentScreen == null && (MovementControl.physicalKeyDown((KeyBinding)this.gw.options.forwardKey) || MovementControl.physicalKeyDown((KeyBinding)this.gw.options.backKey) || MovementControl.physicalKeyDown((KeyBinding)this.gw.options.leftKey) || MovementControl.physicalKeyDown((KeyBinding)this.gw.options.rightKey) || MovementControl.physicalKeyDown((KeyBinding)this.gw.options.jumpKey) || MovementControl.physicalKeyDown((KeyBinding)this.gw.options.sneakKey));
    }

    private boolean e() {
        int n2 = ((Double)this.L4.getValue()).intValue();
        for (int n3 : new int[]{this.R, this.b()}) {
            ItemStack itemStack;
            if (n3 < 0 || this.B(n3) || com.blacklist.loader.features.automation.g.n(itemStack = this.gw.player.getInventory().getStack(n3)) > n2 && !this.Ld.i()) continue;
            NativeMining.release((Module)this.P);
            g.v v2 = this.Ld.a(n3, n2);
            if (v2 == com.blacklist.loader.features.automation.g.v.I) {
                this.S("Mending the tool with XP bottles");
                return true;
            }
            if (v2 != com.blacklist.loader.features.automation.g.v.l) continue;
            this.s("your " + itemStack.getName().getString() + " has " + com.blacklist.loader.features.automation.g.n(itemStack) + " uses left and cannot be mended (it needs Mending and XP bottles in the hotbar)");
            return true;
        }
        return false;
    }

    private void J(z.u u2) {
        BlockPos blockPos;
        BlockPos blockPos3;
        if (!this.g9) {
            this.g9 = true;
            blockPos3 = this.R();
            if (this.H.z().Y(blockPos3.getX(), blockPos3.getZ())) {
                this.gG.add(this.D(blockPos3.getX(), blockPos3.getZ()));
            }
            BlacklistLog.info((String)this.o(), (String)"Layer {} of {}: Y {} to {}", (Object[])new Object[]{this.gK + 1, this.H.s(), u2.a(), u2.N()});
        }
        if (this.gw.player.age - this.ab >= 40) {
            this.n(u2);
        }
        if (((Boolean)this.Lq.getValue()).booleanValue() && this.s(u2)) {
            return;
        }
        if (this.c(u2)) {
            return;
        }
        blockPos3 = this.o(u2);
        if (blockPos3 != null) {
            this.X3();
            if (this.L1) {
                this.c(blockPos3, true);
            } else {
                this.P(blockPos3, null);
            }
            return;
        }
        NativeMining.release((Module)this.P);
        BlockPos blockPos4 = blockPos = this.RM ? this.b(u2) : this.i(u2);
        if (blockPos == null) {
            if (this.gw.player.age - this.ab > 2) {
                this.n(u2);
                return;
            }
            boolean bl = false;
            if (this.O != this.RB) {
                for (BlockPos blockPos5 : this.j) {
                    if (!this.aL.containsKey(blockPos5) || this.gg.contains(blockPos5) || !NativeMining.breakable((BlockPos)blockPos5)) continue;
                    this.aL.remove(blockPos5);
                    bl = true;
                }
            }
            if (bl) {
                this.RB = this.O;
                BlacklistLog.debug((String)this.o(), (String)"Retrying blocks set aside in layer {}", (Object[])new Object[]{this.gK + 1});
                this.X3();
                return;
            }
            this.Z(u2);
            return;
        }
        this.D(blockPos, u2);
    }

    private void I(z.u u2) {
        if (this.a == this.gK) {
            return;
        }
        this.a = this.gK;
        this.gS = 0;
        this.L = 0;
        this.Lk = 0;
        this.RT = -1;
        this.gk = -1;
        this.gE = -1000000000;
        this.LQ = -1000000000;
        this.Rv = -1000000000;
        this.gs = false;
        this.aZ = false;
        this.RM = false;
        this.aR.clear();
        this.a9 = -1;
        this.Lm.clear();
        this.Le = null;
        this.aC = -1;
        this.Lo = -1;
        this.Ls = Long.MIN_VALUE;
        this.aO.clear();
        this.gI = 0;
        this.LV = 0;
        this.l = null;
        this.aS = -1;
        this.Rm.clear();
        this.aV = List.of();
        this.o = -1;
        this.Y = -1000000000;
        this.aa = null;
        this.G = -1;
        this.gb = -1000000000;
        this.a6 = 0;
        if (this.aH != null) {
            this.LS = List.of();
            this.F = this.LS;
            this.af = this.LS;
            this.RM = true;
            return;
        }
        int n2 = this.Xu();
        this.F = com.blacklist.loader.features.automation.f.a(this.H, this.gK, n2);
        this.af = this.F;
        this.LS = com.blacklist.loader.features.automation.f.b(this.H, this.gK, u2.a(), true);
        this.w();
        long l5 = this.af.stream().filter(r10 -> r10.J() == f.i.R).count();
        String string = l5 > 0L ? "a " + l5 + " block stair down from the corner" : (n2 > u2.a() ? "the first lane is too short for a stair, so it digs down at the corner" : "standing on the layer's floor");
        BlacklistLog.info((String)this.o(), (String)"Layer {} dig order: {} stands, {} lanes {} wide along {}, {}", (Object[])new Object[]{this.gK + 1, this.af.size(), this.H.W(), this.H.T(), this.H.X() ? "X" : "Z", string});
    }

    private void w() {
        this.Lm.clear();
        int n2 = 0;
        for (f.r r10 : this.af) {
            for (f.y y2 : r10.U()) {
                this.Lm.putIfAbsent(y2.p(), n2++);
            }
        }
    }

    private boolean k() {
        return this.H != null && this.aH == null && !this.RM && this.a == this.gK;
    }

    private boolean c(z.u u2) {
        if (!this.k()) {
            return false;
        }
        int n2 = this.gw.player.age;
        if (this.O != this.a9) {
            this.aR.clear();
            this.a9 = this.O;
        }
        if (n2 < this.a7 && !this.g()) {
            NativeMining.release((Module)this.P);
            this.S("Waiting for the drill's cut to land");
            return true;
        }
        if (this.E()) {
            return true;
        }
        if (n2 < this.Z) {
            this.V();
            return true;
        }
        while (this.Lk < this.af.size() && this.j(this.af.get(this.Lk), u2)) {
            this.B(false);
        }
        if (this.Lk >= this.af.size() && !this.p(u2, false)) {
            this.RM = true;
            this.aR.clear();
            int n3 = 0;
            for (BlockPos blockPos : this.j) {
                if (!this.V(blockPos, u2)) continue;
                ++n3;
            }
            BlacklistLog.info((String)this.o(), (String)"Layer {}: dig order done after {} of {} stands{}{}{}", (Object[])new Object[]{this.gK + 1, this.L, this.af.size(), this.a6 > 0 ? ", moved to the nearest face " + this.a6 + " times" : "", n3 > 0 ? ", " + n3 + " blocks left for the clean-up" : "", this.LV > 0 ? ", " + this.LV + " passed over with no way to dig to them" : ""});
            return false;
        }
        BlockPos blockPos3 = this.R();
        if (blockPos3.getX() != this.af.get(this.Lk).r() || blockPos3.getZ() != this.af.get(this.Lk).x()) {
            this.H(u2);
        }
        f.r r10 = this.af.get(this.Lk);
        if (blockPos3.getX() != r10.r() || blockPos3.getZ() != r10.x()) {
            if (this.v(r10, blockPos3, u2)) {
                return true;
            }
            if (this.m(r10, u2)) {
                return true;
            }
            BlockPos blockPos4 = this.W(r10, u2, false);
            if (blockPos4 != null) {
                this.X3();
                this.k(blockPos4, null);
                return true;
            }
            this.J(r10, u2);
            if (this.a(r10, u2)) {
                return true;
            }
            this.X(r10, u2);
            this.B(false);
            return ++this.ag % 16 != 0 ? this.c(u2) : true;
        }
        this.X3();
        this.gj = com.blacklist.loader.features.automation.y.p(r10.r(), u2.a(), r10.x());
        if (this.h() && this.d(r10, u2)) {
            this.gs = true;
            if (this.T(r10) && NativeMining.breakable((BlockPos)new BlockPos(r10.r() + r10.h(), u2.a(), r10.x() + r10.E()))) {
                this.LZ = new Vec3d(r10.h(), 0.0, r10.E());
            }
            return true;
        }
        BlockPos blockPos5 = this.W(r10, u2, true);
        if (blockPos5 != null) {
            this.gs = true;
            this.k(blockPos5, null);
            return true;
        }
        BlockPos blockPos6 = this.R(r10, u2);
        if (blockPos6 != null) {
            this.gs = true;
            this.k(blockPos6, null);
            return true;
        }
        this.B(true);
        return true;
    }

    private boolean v(f.r r10, BlockPos blockPos, z.u u2) {
        BlockPos blockPos3;
        boolean bl;
        if (!(r10.J() == f.i.Q && r10.K() && this.h() && this.T(r10) && blockPos.getY() == u2.a())) {
            return false;
        }
        int n2 = (r10.r() - blockPos.getX()) * r10.h() + (r10.x() - blockPos.getZ()) * r10.E();
        boolean bl2 = r10.h() != 0 ? blockPos.getZ() == r10.x() : (bl = blockPos.getX() == r10.r());
        if (!bl || n2 < 1 || n2 > 3) {
            return false;
        }
        for (int i2 = 1; i2 <= n2; ++i2) {
            blockPos3 = blockPos.add(r10.h() * i2, 0, r10.E() * i2);
            if (this.i(blockPos3) && this.i(blockPos3.up()) && this.h(blockPos3.down()) && !com.blacklist.loader.features.automation.y.p(blockPos3.getX(), blockPos3.getY(), blockPos3.getZ())) continue;
            return false;
        }
        f.y y2 = r10.D();
        blockPos3 = new BlockPos(y2.C(), y2.d(), y2.b());
        if (!NativeMining.breakable((BlockPos)blockPos3.down())) {
            return false;
        }
        if (this.q(blockPos3) && this.d(r10, u2)) {
            this.gs = true;
        }
        this.X3();
        this.LZ = new Vec3d(r10.h(), 0.0, r10.E());
        return true;
    }

    private boolean T(f.r r10) {
        return Math.abs(MathHelper.wrapDegrees(this.gw.player.getYaw() - com.blacklist.loader.features.automation.a.I(r10).getPositiveHorizontalDegrees())) <= 25.0f;
    }

    private void X(f.r r10) {
        long l5 = (long)r10.h() + 2L << 40 ^ (long)r10.E() + 2L << 36 ^ (long)(r10.h() != 0 ? r10.x() : r10.r()) & 0xFFFFFFFFL;
        if (l5 == this.N) {
            return;
        }
        this.N = l5;
        this.LF = (float)((this.an.nextDouble() * 2.0 - 1.0) * 2.5);
        this.d = -2.0f + (float)this.an.nextDouble() * 8.0f;
    }

    public static Vec3d T(Vec3d vec3d, BlockPos blockPos, Direction direction, float f2, float f3) {
        boolean bl;
        boolean bl2 = bl = direction.getAxis() == Direction.Axis.X;
        double d2 = bl ? (double)(blockPos.getX() + (direction == Direction.EAST ? 1 : 0)) : (double)(blockPos.getZ() + (direction == Direction.SOUTH ? 1 : 0));
        double d3 = Math.abs(d2 - (bl ? vec3d.x : vec3d.z));
        int n2 = bl ? blockPos.getZ() : blockPos.getX();
        double d4 = MathHelper.clamp((bl ? vec3d.z : vec3d.x) + Math.tan(Math.toRadians(f2)) * d3, (double)n2 + 0.12, (double)(n2 + 1) - 0.12);
        double d5 = MathHelper.clamp(vec3d.y - Math.tan(Math.toRadians(f3)) * d3, (double)blockPos.getY() + 0.12, (double)(blockPos.getY() + 1) - 0.12);
        return bl ? new Vec3d(d2, d5, d4) : new Vec3d(d4, d5, d2);
    }

    private boolean j(f.r r10, z.u u2) {
        return this.Rm.contains(r10) || this.n(r10, u2);
    }

    private void H(z.u u2) {
        f.r r10 = this.af.get(this.Lk);
        BlockPos blockPos = this.R();
        int n2 = this.gw.player.age;
        boolean bl = this.Lk != this.G || this.af != this.aa;
        boolean bl2 = this.c(u2.a()).contains(com.blacklist.loader.features.automation.r.P(r10.r(), r10.x()));
        if (!bl && (bl2 || n2 - this.gb < 40)) {
            return;
        }
        this.gb = n2;
        if (!bl2 || Math.abs(r10.r() - blockPos.getX()) + Math.abs(r10.x() - blockPos.getZ()) > 6) {
            this.p(u2, !bl);
        }
        this.G = this.Lk;
        this.aa = this.af;
    }

    private List<f.r> R(z.u u2) {
        int n2 = this.gw.player.age;
        if (this.o != this.O || n2 - this.Y >= 40) {
            this.o = this.O;
            this.Y = n2;
            ArrayList<f.r> arrayList = new ArrayList<f.r>();
            for (f.r r10 : this.F) {
                if (this.j(r10, u2)) continue;
                arrayList.add(r10);
            }
            for (f.r r10 : this.LS) {
                if (this.j(r10, u2)) continue;
                arrayList.add(r10);
            }
            this.aV = arrayList;
        } else {
            this.aV.removeIf(this.Rm::contains);
        }
        return this.aV;
    }

    private boolean p(z.u u2, boolean bl) {
        BlockPos blockPos = this.R();
        Set<Long> set = this.c(u2.a());
        f.r r10 = com.blacklist.loader.features.automation.f.R(this.R(u2), set, blockPos.getX(), blockPos.getZ());
        if (r10 == null) {
            return false;
        }
        boolean bl2 = set.contains(com.blacklist.loader.features.automation.r.P(r10.r(), r10.x()));
        if (bl && !bl2) {
            return false;
        }
        if (this.Lk < this.af.size() && this.af.get(this.Lk).equals(r10)) {
            return true;
        }
        int n2 = this.af.indexOf(r10);
        if (n2 < 0) {
            this.af = this.af == this.LS ? this.F : this.LS;
            n2 = this.af.indexOf(r10);
            this.w();
        }
        this.Lk = n2;
        this.gk = -1;
        this.Lo = -1;
        this.aR.clear();
        if (this.a6++ < 6) {
            BlacklistLog.info((String)this.o(), (String)"Layer {}: going to the nearest face instead, stand {} of {} ({}) at {}, {}, {}, lanes {}", (Object[])new Object[]{this.gK + 1, this.Lk + 1, this.af.size(), r10.J(), r10.r(), r10.x(), bl2 ? "on the floor" : "off the floor", this.af == this.LS ? "reversed" : "as planned"});
        }
        return true;
    }

    private f.r G(f.r r10, z.u u2) {
        if (this.Lo != this.Lk) {
            this.aO.clear();
        }
        if (this.Lo == this.Lk && this.aC == this.O) {
            return this.Le;
        }
        this.Lo = this.Lk;
        this.aC = this.O;
        this.Le = null;
        int n2 = u2.a();
        for (f.x x2 : com.blacklist.loader.features.automation.f.o(this.c(n2), r10.r(), r10.x(), 32)) {
            int n3;
            int n4 = x2.c() + x2.B();
            if (this.aO.contains(com.blacklist.loader.features.automation.r.P(n4, n3 = x2.b() + x2.n())) || !this.h(new BlockPos(n4, n2 - 1, n3))) continue;
            BlockPos blockPos = new BlockPos(n4, n2 + 1, n3);
            BlockPos blockPos3 = new BlockPos(n4, n2, n3);
            boolean bl = this.i(blockPos);
            boolean bl2 = this.i(blockPos3);
            if (bl && bl2 || !bl && !this.V(blockPos, u2) || !bl2 && !this.V(blockPos3, u2)) continue;
            ArrayList<f.y> arrayList = new ArrayList<f.y>(2);
            if (!bl) {
                arrayList.add(new f.y(n4, n2 + 1, n3));
            }
            if (!bl2) {
                arrayList.add(new f.y(n4, n2, n3));
            }
            this.Le = new f.r(f.i.h, x2.c(), n2, x2.b(), x2.B(), x2.n(), arrayList, false);
            break;
        }
        return this.Le;
    }

    private boolean a(f.r r10, z.u u2) {
        f.r r11 = this.G(r10, u2);
        if (r11 == null) {
            return false;
        }
        BlockPos blockPos = this.R();
        f.y y2 = r11.U().getFirst();
        long l5 = com.blacklist.loader.features.automation.r.P(y2.C(), y2.b());
        if (blockPos.getX() != r11.r() || blockPos.getZ() != r11.x()) {
            long l9 = com.blacklist.loader.features.automation.r.P(r11.r(), r11.x());
            if (this.Ls != l9 || this.gz.isEmpty() && this.gt == 0 || this.gw.player.age - this.am > 40) {
                this.Ls = l9;
                this.am = this.gw.player.age;
                this.gk = -1;
                int n2 = r11.r();
                int n3 = r11.x();
                List<com.blacklist.loader.features.automation.r.f> list = this.S(u2.a(), (n4, n5) -> n4 == n2 && n5 == n3);
                if (list == null) {
                    this.X3();
                    this.aO.add(l5);
                    this.aC = -1;
                    return true;
                }
                if (list.isEmpty()) {
                    return true;
                }
                this.gz = list;
                this.gt = 0;
                this.Rc = 0;
                this.f(u2, r11);
            }
            NativeMining.release((Module)this.P);
            this.Lg = new BlockPos(y2.C(), y2.d(), y2.b());
            this.P(u2);
            return true;
        }
        this.X3();
        if (this.h() && this.e(r11, u2)) {
            this.gs = true;
            return true;
        }
        BlockPos blockPos3 = this.W(r11, u2, true);
        if (blockPos3 == null) {
            this.aR.clear();
            this.aO.add(l5);
            this.aC = -1;
            return true;
        }
        this.gs = true;
        this.k(blockPos3, "Digging a way to the next stand");
        return true;
    }

    private boolean e(f.r r10, z.u u2) {
        f.y y2 = r10.D();
        BlockPos blockPos = new BlockPos(y2.C(), y2.d(), y2.b());
        if (this.aR.contains(blockPos) || !this.V(blockPos, u2)) {
            return false;
        }
        Direction direction = com.blacklist.loader.features.automation.a.I(r10).getOpposite();
        int n2 = this.i(blockPos, direction, u2.a());
        return n2 >= 2 && this.G(blockPos, n2) && this.i(blockPos, direction, "Drilling a way to the next stand (" + n2 + " blocks)");
    }

    private String R(BlockPos blockPos) {
        return Registries.BLOCK.getId(this.gw.world.getBlockState(blockPos).getBlock()).getPath();
    }

    private String U(f.r r10, z.u u2) {
        BlockPos blockPos = new BlockPos(r10.r(), u2.a(), r10.x());
        return String.format(Locale.ROOT, "stand %d of %d (%s) at %d, %d; player at %s, reachable floor %d cells; feet block %s%s, head %s%s, floor %s", new Object[]{this.Lk + 1, this.af.size(), r10.J(), r10.r(), r10.x(), this.R().toShortString(), this.c(u2.a()).size(), this.R(blockPos), this.t(blockPos) ? " (set aside)" : "", this.R(blockPos.up()), this.t(blockPos.up()) ? " (set aside)" : "", this.R(blockPos.down())});
    }

    private void J(f.r r10, z.u u2) {
        if (this.Lo == this.Lk || this.gI >= 3) {
            return;
        }
        ++this.gI;
        BlacklistLog.info((String)this.o(), (String)"Layer {}: {}; digging a way to it", (Object[])new Object[]{this.gK + 1, this.U(r10, u2)});
    }

    private void X(f.r r10, z.u u2) {
        if (this.LV++ < 3) {
            BlacklistLog.info((String)this.o(), (String)"Layer {}: no way to dig to {}; passed over", (Object[])new Object[]{this.gK + 1, this.U(r10, u2)});
        }
    }

    private BlockPos b(z.u u2) {
        if (this.l != null && this.aS == this.O && this.V(this.l, u2)) {
            return this.l;
        }
        this.aS = this.O;
        this.l = null;
        double d2 = this.gw.player.getX();
        double d3 = this.gw.player.getZ();
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        for (BlockPos object : this.j) {
            if (!this.V(object, u2) || !this.H(object)) continue;
            arrayList.add(object);
        }
        arrayList.sort(Comparator.comparingDouble(blockPos -> Math.pow((double)blockPos.getX() + 0.5 - d2, 2.0) + Math.pow((double)blockPos.getZ() + 0.5 - d3, 2.0)));
        int n2 = 0;
        for (BlockPos blockPos3 : arrayList) {
            if (n2++ >= 32) break;
            if (!this.l(blockPos3, u2)) continue;
            this.l = blockPos3;
            break;
        }
        return this.l;
    }

    public static Direction I(f.r r10) {
        return r10.h() > 0 ? Direction.EAST : (r10.h() < 0 ? Direction.WEST : (r10.E() > 0 ? Direction.SOUTH : Direction.NORTH));
    }

    private boolean d(f.r r10, z.u u2) {
        if (r10.J() != f.i.Q && r10.J() != f.i.W) {
            return false;
        }
        f.y y2 = r10.D();
        BlockPos blockPos = new BlockPos(y2.C(), y2.d(), y2.b());
        if (this.aR.contains(blockPos) || !this.V(blockPos, u2)) {
            return false;
        }
        Direction direction = com.blacklist.loader.features.automation.a.I(r10).getOpposite();
        int n2 = this.i(blockPos, direction, u2.a());
        this.X(r10);
        return n2 >= 2 && this.G(blockPos, n2) && this.S(blockPos, direction, "Cutting a 3x3 face at " + blockPos.toShortString() + " (" + n2 + " blocks)", true);
    }

    private boolean h() {
        return this.b() >= 0 && this.XG();
    }

    public static List<BlockPos> s(BlockPos blockPos, Direction direction) {
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(9);
        Direction.Axis axis = direction.getAxis();
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                arrayList.add(axis == Direction.Axis.X ? blockPos.add(0, i2, i3) : (axis == Direction.Axis.Y ? blockPos.add(i2, 0, i3) : blockPos.add(i2, i3, 0)));
            }
        }
        return arrayList;
    }

    private int i(BlockPos blockPos, Direction direction, int n2) {
        int n3 = 0;
        for (BlockPos blockPos3 : com.blacklist.loader.features.automation.a.s(blockPos, direction)) {
            if (!NativeMining.breakable((BlockPos)blockPos3)) continue;
            if (!this.E(blockPos3) || blockPos3.getY() < n2 || this.O(blockPos3) || this.F(blockPos3)) {
                return -1;
            }
            ++n3;
        }
        return n3;
    }

    private boolean G(BlockPos blockPos, int n2) {
        BlockState blockState = this.gw.world.getBlockState(blockPos);
        PlayerInventory playerInventory = this.gw.player.getInventory();
        ItemStack itemStack = playerInventory.getStack(this.b());
        ItemStack itemStack2 = playerInventory.getStack(Math.max(0, this.U(blockState, this.b())));
        return itemStack.getMiningSpeedMultiplier(blockState) * (float)n2 >= itemStack2.getMiningSpeedMultiplier(blockState) && (!blockState.isToolRequired() || itemStack.isSuitableFor(blockState));
    }

    private boolean i(BlockPos blockPos, Direction direction, String string) {
        return this.S(blockPos, direction, string, false);
    }

    private boolean S(BlockPos blockPos, Direction direction, String string, boolean bl) {
        if (this.e.contains(blockPos)) {
            return false;
        }
        this.R2 = blockPos.toImmutable();
        this.c = direction;
        this.gT = bl;
        BlockHitResult blockHitResult = NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)blockPos, (double)this.a());
        if (blockHitResult == null || blockHitResult.getSide() != direction) {
            this.R2 = null;
            return false;
        }
        this.L1 = true;
        this.g2.clear();
        for (BlockPos blockPos3 : com.blacklist.loader.features.automation.a.s(blockPos, direction)) {
            if (!NativeMining.breakable((BlockPos)blockPos3)) continue;
            this.g2.put(blockPos3.toImmutable(), this.gw.world.getBlockState(blockPos3));
        }
        this.n(blockPos);
        this.u(blockPos, true, string);
        return true;
    }

    private void P(BlockPos blockPos, String string) {
        int n2;
        BlockHitResult blockHitResult;
        if (this.h() && (blockHitResult = NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)blockPos, (double)this.a())) != null && (n2 = this.i(blockPos, blockHitResult.getSide(), this.Xu())) >= 2 && this.G(blockPos, n2) && this.i(blockPos, blockHitResult.getSide(), "Cutting a 3x3 at " + blockPos.toShortString() + " (" + n2 + " blocks)")) {
            return;
        }
        this.k(blockPos, string);
    }

    private boolean n(f.r r10, z.u u2) {
        if (r10.J() == f.i.R) {
            return true;
        }
        for (f.y y2 : r10.U()) {
            BlockPos blockPos = new BlockPos(y2.C(), y2.d(), y2.b());
            if (this.aR.contains(blockPos) || !this.V(blockPos, u2) || this.p(r10, blockPos)) continue;
            return false;
        }
        return true;
    }

    private boolean p(f.r r10, BlockPos blockPos) {
        if (((Boolean)this.gP.getValue()).booleanValue() || !r10.K() || this.gq || this.b() < 0) {
            return false;
        }
        f.y y2 = r10.D();
        return blockPos.getX() != y2.C() || blockPos.getZ() != y2.b() || blockPos.getY() > y2.d();
    }

    private void B(boolean bl) {
        boolean bl2;
        boolean bl3 = bl2 = bl || this.gs;
        if (bl2) {
            this.aq = -1000000000;
        }
        this.gs = false;
        if (this.Lk < this.af.size()) {
            this.Rm.add(this.af.get(this.Lk));
        }
        ++this.Lk;
        this.gk = -1;
        this.aR.clear();
        if (!bl2) {
            return;
        }
        ++this.L;
        if (this.an.nextDouble() < 0.035 && (this.gq || this.b() < 0)) {
            this.Z = this.gw.player.age + this.an.nextInt(8, 22);
            this.gQ = this.gw.player.getYaw() + (float)((double)(this.an.nextBoolean() ? 1 : -1) * (20.0 + this.an.nextDouble() * 45.0));
            this.gW = MathHelper.clamp(this.gw.player.getPitch() - 12.0f + (float)this.an.nextDouble() * 24.0f, -30.0f, 60.0f);
        }
    }

    private void V() {
        NativeMining.release((Module)this.P);
        this.LZ = Vec3d.ZERO;
        this.aimAt(this.gw.player.getEyePos().add(Vec3d.fromPolar(this.gW, this.gQ).multiply(6.0)), 12.0f);
        this.S("Looking around");
    }

    private boolean E() {
        Box box = this.gw.player.getBoundingBox().expand(4.0, 6.0, 4.0);
        if (this.gw.world.getNonSpectatingEntities(FallingBlockEntity.class, box).isEmpty()) {
            return false;
        }
        NativeMining.release((Module)this.P);
        this.LZ = Vec3d.ZERO;
        this.S("Waiting for falling blocks to land");
        return true;
    }

    private BlockPos W(f.r r10, z.u u2, boolean bl) {
        double d2 = this.a();
        int n2 = 0;
        for (f.y y2 : r10.U()) {
            BlockPos blockPos = new BlockPos(y2.C(), y2.d(), y2.b());
            if (this.aR.contains(blockPos) || !this.V(blockPos, u2) || this.p(r10, blockPos)) continue;
            if (!this.q(blockPos)) {
                if (!bl) continue;
                this.aR.add(blockPos);
                continue;
            }
            if (!bl && n2++ >= 8) {
                return null;
            }
            BlockHitResult blockHitResult = NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)blockPos, (double)d2);
            if (blockHitResult != null && this.o(blockPos, blockHitResult)) {
                return blockPos;
            }
            if (!bl) continue;
            this.aR.add(blockPos);
            BlacklistLog.debug((String)this.o(), (String)"No open face of {} from the stand at {}, {}; later", (Object[])new Object[]{blockPos.toShortString(), r10.r(), r10.x()});
        }
        return null;
    }

    private BlockPos R(f.r r10, z.u u2) {
        int n2;
        Comparable<Vec3i> comparable;
        if (r10.U().isEmpty()) {
            return null;
        }
        Integer n3 = this.Lm.get(r10.U().getFirst().p());
        if (n3 == null || n3 == 0) {
            return null;
        }
        double d2 = this.a();
        Vec3d vec3d = this.gw.player.getEyePos();
        int n4 = r10.r();
        int n5 = r10.x();
        int n6 = n4 + r10.h();
        int n7 = n5 + r10.E();
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        for (BlockPos blockPos : this.j) {
            comparable = this.Lm.get(com.blacklist.loader.features.automation.f.d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
            if (comparable == null || (Integer)comparable >= n3 || this.aR.contains(blockPos) || (n2 = Math.abs(blockPos.getX() - n4) <= 1 && Math.abs(blockPos.getZ() - n5) <= 1 || Math.abs(blockPos.getX() - n6) <= 1 && Math.abs(blockPos.getZ() - n7) <= 1 ? 1 : 0) == 0 || vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos)) > d2 * d2 || !this.V(blockPos, u2)) continue;
            arrayList.add(blockPos);
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        float f2 = this.gw.player.getYaw();
        float f3 = this.gw.player.getPitch();
        comparable = this.L3;
        arrayList.sort(Comparator.comparingDouble(blockPos3 -> com.blacklist.loader.features.automation.a.t(vec3d, blockPos3, f2, f3, d2, comparable)));
        n2 = 0;
        for (BlockPos blockPos4 : arrayList) {
            if (n2++ >= 8) break;
            BlockHitResult blockHitResult = NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)blockPos4, (double)d2);
            if (blockHitResult != null && this.o(blockPos4, blockHitResult)) {
                return blockPos4;
            }
            this.aR.add(blockPos4);
        }
        return null;
    }

    private void k(BlockPos blockPos, String string) {
        this.R2 = null;
        this.L1 = false;
        this.g2.clear();
        this.n(blockPos);
        this.u(blockPos, false, string);
    }

    private boolean m(f.r r10, z.u u2) {
        List<com.blacklist.loader.features.automation.r.f> list;
        BlockPos blockPos = null;
        for (f.y y2 : r10.U()) {
            list = new BlockPos(y2.C(), y2.d(), y2.b());
            if (!this.V((BlockPos)((Object)list), u2)) continue;
            blockPos = list;
            break;
        }
        if (this.RT == this.Lk && this.gw.player.age - this.gE < 40) {
            return false;
        }
        if (!this.c(u2.a()).contains(com.blacklist.loader.features.automation.r.P(r10.r(), r10.x()))) {
            return false;
        }
        if (this.gk != this.Lk || this.gz.isEmpty() && this.gt == 0 || this.gw.player.age - this.am > 40) {
            this.gk = this.Lk;
            this.am = this.gw.player.age;
            int n2 = r10.r();
            int n3 = r10.x();
            list = this.S(u2.a(), (n4, n5) -> n4 == n2 && n5 == n3);
            if (list == null) {
                this.X3();
                this.gk = -1;
                this.RT = this.Lk;
                this.gE = this.gw.player.age;
                return false;
            }
            if (list.isEmpty()) {
                return true;
            }
            this.gz = list;
            this.gt = 0;
            this.Rc = 0;
            this.f(u2, r10);
            BlacklistLog.debug((String)this.o(), (String)"{} {} of {}: walking {} steps to {}, {}", (Object[])new Object[]{r10.J(), this.Lk + 1, this.af.size(), this.gz.size(), n2, n3});
        }
        NativeMining.release((Module)this.P);
        this.Lg = blockPos;
        this.P(u2);
        return true;
    }

    private void f(z.u u2, f.r r10) {
        this.Rk = this.gz;
        this.gJ = null;
        com.blacklist.loader.features.automation.r.f f2 = this.gz.getLast();
        boolean bl = com.blacklist.loader.features.automation.y.p(f2.h(), u2.a(), f2.p());
        double d2 = bl ? 0.0 : -0.18 + this.an.nextDouble() * 0.19999999999999998;
        double d3 = bl ? 0.0 : (this.an.nextDouble() * 2.0 - 1.0) * 0.12;
        this.aT = (double)r10.h() * d2 - (double)r10.E() * d3;
        this.Rx = (double)r10.E() * d2 + (double)r10.h() * d3;
        this.Rr = bl ? 0.245 : 0.15 + this.an.nextDouble() * 0.15;
        this.gA = 0.35 + this.an.nextDouble() * 0.65;
        this.L9 = this.an.nextDouble() * Math.PI * 2.0;
    }

    private boolean F(z.u u2) {
        BlockPos blockPos;
        int n2 = this.Xu();
        f.r r10 = null;
        for (f.r r11 : this.af) {
            if (r11.J() != f.i.R || r11.p() != n2) continue;
            r10 = r11;
            break;
        }
        if (r10 == null) {
            return this.i("no step planned from Y " + n2);
        }
        if (n2 != this.LQ) {
            this.LQ = n2;
            this.gS = 0;
        }
        if (this.E()) {
            return true;
        }
        BlockPos blockPos3 = this.R();
        int n3 = r10.r() + r10.h();
        int n4 = r10.x() + r10.E();
        BlockPos blockPos4 = blockPos = r10.U().isEmpty() ? new BlockPos(n3, n2 - 1, n4) : new BlockPos(r10.U().getFirst().C(), r10.U().getFirst().d(), r10.U().getFirst().b());
        if (blockPos3.getX() == n3 && blockPos3.getZ() == n4 && this.i(new BlockPos(n3, n2 - 1, n4))) {
            this.z(r10, n2);
            if (++this.gS > 80) {
                return this.i("could not step down to " + new BlockPos(n3, n2 - 1, n4).toShortString());
            }
            return true;
        }
        if (blockPos3.getX() != r10.r() || blockPos3.getZ() != r10.x()) {
            if (this.Rv != n2 || this.gz.isEmpty() && this.gt == 0) {
                int n5;
                this.Rv = n2;
                int n6 = r10.r();
                List<com.blacklist.loader.features.automation.r.f> list = this.S(n2, (arg_0, arg_1) -> a.s(n6, n5 = r10.x(), arg_0, arg_1));
                if (list == null) {
                    return this.i("no way to the step at " + n6 + ", " + n2 + ", " + n5);
                }
                this.gz = list;
                this.gt = 0;
                this.Rk = List.of();
                this.Rc = 0;
            }
            NativeMining.release((Module)this.P);
            this.Lg = blockPos;
            this.E(n2);
            this.S("Walking to the step down to layer " + (this.gK + 1));
            return true;
        }
        this.X3();
        for (int i2 = n2 - 1; i2 <= n2 + 1; ++i2) {
            if (u2.Y(i2) || this.i(new BlockPos(n3, i2, n4))) continue;
            return this.i(new BlockPos(n3, i2, n4).toShortString() + (this.H.z().R(n3, i2, n4) ? " was left by the layer above" : " above the area") + " and is in the way");
        }
        BlockPos blockPos5 = new BlockPos(n3, n2 - 1, n4);
        for (f.y y2 : r10.U()) {
            BlockPos blockPos6 = new BlockPos(y2.C(), y2.d(), y2.b());
            if (this.i(blockPos6)) continue;
            Box box = this.gw.player.getBoundingBox();
            if (blockPos6.getY() == n2 - 1 && box.maxX > (double)n3 && box.minX < (double)(n3 + 1) && box.maxZ > (double)n4 && box.minZ < (double)(n4 + 1)) {
                NativeMining.release((Module)this.P);
                this.Q(new Vec3d((double)r10.r() + 0.5 - (double)r10.h() * 0.1, this.gw.player.getY(), (double)r10.x() + 0.5 - (double)r10.E() * 0.1));
                this.S("Stepping back from the edge");
                if (++this.gS > 80) {
                    return this.i("could not get clear of " + blockPos5.toShortString());
                }
                return true;
            }
            if (!this.V(blockPos6, u2)) {
                return this.i(blockPos6.toShortString() + " cannot be mined (set aside, beside a fluid or unbreakable)");
            }
            if (blockPos6.equals(blockPos5) && !this.w(blockPos5, u2)) {
                return this.i("the drop at " + blockPos5.toShortString() + " is not safe");
            }
            this.gj = true;
            this.k(blockPos6, "Cutting a step down to layer " + (this.gK + 1));
            return true;
        }
        if (!this.w(blockPos5, u2)) {
            return this.i("the drop at " + blockPos5.toShortString() + " is not safe");
        }
        this.z(r10, n2);
        if (++this.gS > 80) {
            return this.i("could not step down to " + blockPos5.toShortString());
        }
        return true;
    }

    private void z(f.r r10, int n2) {
        NativeMining.release((Module)this.P);
        this.Rc = 0;
        int n3 = r10.r() + r10.h();
        int n4 = r10.x() + r10.E();
        Vec3d vec3d = this.gw.player.getEntityPos();
        Vec3d vec3d2 = new Vec3d((double)n3 + 0.5 - vec3d.x, 0.0, (double)n4 + 0.5 - vec3d.z);
        double d2 = vec3d2.length();
        double d3 = d2 < 1.0E-6 ? 0.0 : this.gw.player.getVelocity().multiply(1.0, 0.0, 1.0).dotProduct(vec3d2.normalize());
        boolean bl = this.J.walk(d2 + 0.2, d3, InteractionController.canAim((Module)this.P));
        this.LZ = bl ? vec3d2 : Vec3d.ZERO;
        this.aimAt(new Vec3d((double)n3 + 0.5 + (double)r10.h() * 0.7, n2 - 1, (double)n4 + 0.5 + (double)r10.E() * 0.7), 12.0f);
        this.S("Stepping down to layer " + (this.gK + 1));
    }

    private boolean i(String string) {
        this.aZ = true;
        this.X3();
        this.gj = false;
        BlacklistLog.info((String)this.o(), (String)"Layer {}: the stair down is not used ({}); digging down at the corner instead", (Object[])new Object[]{this.gK + 1, string});
        return false;
    }

    private void J(Set<BlockPos> set, String string) {
        boolean bl;
        BlockPos blockPos22d;
        int[] nArray = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
        int[] nArray2 = new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        for (BlockPos blockPos22d : set) {
            nArray[0] = Math.min(nArray[0], blockPos22d.getX());
            nArray[1] = Math.min(nArray[1], blockPos22d.getY());
            nArray[2] = Math.min(nArray[2], blockPos22d.getZ());
            nArray2[0] = Math.max(nArray2[0], blockPos22d.getX());
            nArray2[1] = Math.max(nArray2[1], blockPos22d.getY());
            nArray2[2] = Math.max(nArray2[2], blockPos22d.getZ());
        }
        z.l l5 = z.l.T(nArray, nArray2);
        this.gy = string.isBlank() ? "the block set" : string;
        blockPos22d = this.R();
        double d2 = Math.max(Math.max(l5.v() - blockPos22d.getX(), blockPos22d.getX() - l5.Q()), Math.max(l5.T() - blockPos22d.getZ(), blockPos22d.getZ() - l5.H()));
        if (d2 > 24.0) {
            this.s("stand next to " + this.gy + " to mine it out (you are " + (int)d2 + " blocks away)");
            return;
        }
        int n2 = this.t();
        boolean bl2 = bl = n2 < 0 && this.b() >= 0;
        if (n2 < 0 && !bl) {
            this.s("put a pickaxe in your hotbar");
            return;
        }
        this.aH = set;
        this.H = new z(l5, ((Double)this.LX.getValue()).intValue(), ((Double)this.LG.getValue()).intValue(), blockPos22d.getX(), blockPos22d.getZ());
        this.LK = this.gw.world;
        this.Re = this.gw.player;
        this.Ld.J();
        this.gq = true;
        this.gn = 0;
        this.gK = 0;
        this.aQ = System.currentTimeMillis();
        this.B = this.LU = this.n();
        this.RQ = this.gw.player.age;
        this.aW = 0L;
        String string2 = this.gw.player.getInventory().getStack(bl ? this.b() : n2).getName().getString();
        this.P("mining out " + this.gy + ": " + this.B + " blocks in " + l5.u() + " with " + string2 + (bl ? ", only where its cut stays inside the schematic" : "") + ", from the top down.");
        if (((Boolean)this.ac.getValue()).booleanValue() && com.blacklist.loader.features.automation.g.E(itemStack -> itemStack.get(DataComponentTypes.FOOD) != null) < 0) {
            this.P("heads up: no food in the hotbar.");
        }
        BlacklistLog.info((String)this.o(), (String)"Block set started: {} cells of {} in {}, {} still standing, tool {}", (Object[])new Object[]{set.size(), this.gy, l5.u(), this.B, string2});
    }

    private int n() {
        int n2 = 0;
        for (BlockPos blockPos : this.aH) {
            if (!NativeMining.breakable((BlockPos)blockPos)) continue;
            ++n2;
        }
        return n2;
    }

    private void D() {
        BlockPos blockPos;
        int n2;
        if (!(this.gw.player.isOnGround() || this.gw.player.isTouchingWater() || this.Lx.W())) {
            NativeMining.release((Module)this.P);
            this.S("Waiting to land");
            return;
        }
        this.y();
        this.X0();
        this.p();
        if (this.gw.player.age - this.RQ >= 100) {
            this.RQ = this.gw.player.age;
            this.LU = this.n();
        }
        if (this.g3) {
            this.G();
            return;
        }
        if (this.gw.player.age - this.ab >= 40) {
            this.Xg();
        }
        if ((n2 = this.Xd()) < 0) {
            if (this.gw.player.age - this.ab > 2) {
                this.Xg();
                return;
            }
            boolean bl = false;
            for (BlockPos blockPos3 : this.j) {
                if (!this.aL.containsKey(blockPos3) || this.gg.contains(blockPos3) || !NativeMining.breakable((BlockPos)blockPos3)) continue;
                this.aL.remove(blockPos3);
                bl = true;
            }
            if (bl) {
                BlacklistLog.debug((String)this.o(), (String)"Retrying block-set cells set aside", (Object[])new Object[0]);
                this.Lx.h();
                return;
            }
            this.Lx.h();
            this.LU = this.n();
            if (((Boolean)this.R3.getValue()).booleanValue()) {
                this.g3 = true;
                this.S("Picking up drops");
                BlacklistLog.info((String)this.o(), (String)"Picking up drops around {}", (Object[])new Object[]{this.gy});
            } else {
                this.u();
            }
            return;
        }
        this.gK = n2;
        z.u u2 = this.H.V(n2);
        BlockPos blockPos4 = blockPos = this.Lx.W() && this.Lx.y() != null ? null : this.o(u2);
        if (blockPos != null) {
            this.Lx.h();
            this.P(blockPos, null);
            return;
        }
        NativeMining.release((Module)this.P);
        this.l(u2);
    }

    private void Xg() {
        this.ab = this.gw.player.age;
        this.j.clear();
        this.at.clear();
        int n2 = this.gw.player.age;
        this.aL.values().removeIf(n3 -> n3 <= n2);
        for (BlockPos blockPos3 : this.aH) {
            if (!this.gw.world.isChunkLoaded(blockPos3) || !NativeMining.breakable((BlockPos)blockPos3)) continue;
            this.j.add(blockPos3);
        }
        this.j.sort(Comparator.comparingInt((BlockPos blockPos) -> this.H.Z(blockPos.getY())).thenComparingLong(blockPos -> this.H.c(blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.H.Z(blockPos.getY()))));
    }

    private int Xd() {
        for (BlockPos blockPos : this.j) {
            int n2 = this.H.Z(blockPos.getY());
            if (n2 < 0 || !this.V(blockPos, this.H.V(n2))) continue;
            return n2;
        }
        return -1;
    }

    private void l(z.u u2) {
        Object object;
        BlockPos blockPos3 = BlockPos.ofFloored(this.gw.player.getX(), this.gw.player.getY() + 0.2, this.gw.player.getZ());
        if (!this.Lx.W() || this.gw.player.age - this.gr > 100) {
            this.gr = this.gw.player.age;
            object = this.gw.player.getEyePos();
            this.RY.clear();
            this.j.stream().filter(blockPos -> this.V((BlockPos)blockPos, u2)).sorted(Comparator.comparingDouble(arg_0 -> a.T((Vec3d)object, arg_0))).limit(8L).forEach(this.RY::add);
            if (this.RY.isEmpty()) {
                this.Lx.h();
                return;
            }
            final double d2 = Math.pow(this.a() - 0.4, 2.0);
            final double d3 = this.gw.player.getStandingEyeHeight();
            final ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(this.RY);
            m.s s10 = new m.s(){

                @Override
                public boolean H(int n2, int n3, int n4) {
                    for (BlockPos blockPos : arrayList) {
                        double d22;
                        double d32;
                        double d4;
                        if (blockPos.getX() == n2 && blockPos.getZ() == n4 && blockPos.getY() <= n3 && blockPos.getY() >= n3 - 1 || !((d4 = (double)n2 + 0.5 - ((double)blockPos.getX() + 0.5)) * d4 + (d32 = (double)n3 + d3 - ((double)blockPos.getY() + 0.5)) * d32 + (d22 = (double)n4 + 0.5 - ((double)blockPos.getZ() + 0.5)) * d22 <= d2)) continue;
                        return true;
                    }
                    return false;
                }

                @Override
                public double T(int n2, int n3, int n4) {
                    double d22 = Double.MAX_VALUE;
                    for (BlockPos blockPos : arrayList) {
                        d22 = Math.min(d22, Math.sqrt(Math.pow((double)n2 + 0.5 - (double)blockPos.getX() - 0.5, 2.0) + Math.pow((double)n3 + d3 - (double)blockPos.getY() - 0.5, 2.0) + Math.pow((double)n4 + 0.5 - (double)blockPos.getZ() - 0.5, 2.0)));
                    }
                    return Math.max(0.0, d22 - Math.sqrt(d2));
                }
            };
            z.l l5 = this.H.z();
            m.x x2 = new m.x(Math.min(l5.v(), blockPos3.getX()) - 8, Math.min(l5.N(), blockPos3.getY()) - 4, Math.min(l5.T(), blockPos3.getZ()) - 8, Math.max(l5.Q(), blockPos3.getX()) + 8, Math.max(l5.Y(), blockPos3.getY()) + 4, Math.max(l5.H(), blockPos3.getZ()) + 8);
            z6 z62 = new z6(blockState -> this.U((BlockState)blockState, this.b()), false);
            if (this.aD) {
                z62.C(this.gl.z().v(), this.gl.z().N(), this.gl.z().T(), this.gl.z().Q(), this.gl.z().Y(), this.gl.z().H());
            } else {
                z62.M(this.aH);
            }
            m.q q2 = com.blacklist.loader.features.automation.m.z(z62, blockPos3.getX(), blockPos3.getY(), blockPos3.getZ(), s10, x2, m.a.K(12000));
            if (!q2.N() || q2.A().isEmpty()) {
                this.Lx.h();
                String string = q2.N() ? "not visible from any standing spot nearby" : "no way to stand within reach";
                for (BlockPos blockPos4 : this.RY) {
                    this.v(blockPos4, string);
                }
                BlacklistLog.debug((String)this.o(), (String)"Block set: {} for {} cells near {}", (Object[])new Object[]{string, this.RY.size(), this.RY.getFirst().toShortString()});
                if (this.i() >= 3) {
                    this.G(u2, string);
                }
                ++this.aY;
                return;
            }
            this.Lx.Y(q2.A());
            BlacklistLog.debug((String)this.o(), (String)"Block set route of {} steps toward {}", (Object[])new Object[]{q2.A().size(), this.RY.getFirst().toShortString()});
        }
        object = this.Lx.d(this.a(), blockState -> this.U((BlockState)blockState, this.b()), (Boolean)this.a5.getValue());
        this.LZ = this.Lx.q();
        this.RO = this.Lx.Z();
        this.C = this.Lx.s();
        this.RE = this.Lx.v();
        this.S("Walking to " + (this.RY.isEmpty() ? "the next block" : this.RY.getFirst().toShortString()));
        if (object == com.blacklist.loader.features.automation.y.j.q) {
            this.Lx.h();
            this.aN = 0;
        } else if (object == com.blacklist.loader.features.automation.y.j.S) {
            BlacklistLog.debug((String)this.o(), (String)"Block set route stuck: {}", (Object[])new Object[]{this.Lx.K()});
            this.Lx.h();
            if (++this.aN >= 3) {
                this.aN = 0;
                for (BlockPos blockPos5 : this.RY) {
                    this.v(blockPos5, "stuck on the way");
                }
            }
        }
    }

    private void W() {
        if (this.Rw > 0) {
            BlacklistLog.info((String)this.o(), (String)"Gave up on {} blocks in the last 10 s (first {}): {}", (Object[])new Object[]{this.Rw, this.LI, this.Rs});
            this.Rw = 0;
            this.Rs = null;
            this.LI = null;
        }
        if (this.aw == 0) {
            return;
        }
        BlacklistLog.info((String)this.o(), (String)"Set aside {} blocks in {} places in the last 10 s (first around {}): {}", (Object[])new Object[]{this.gO, this.aw, this.ap, this.ge});
        this.aw = 0;
        this.gO = 0;
        this.ge = null;
        this.ap = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Set<Long> c(int n2) {
        BlockPos blockPos = this.R();
        long l5 = com.blacklist.loader.features.automation.r.P(blockPos.getX(), blockPos.getZ());
        int n3 = this.gw.player.age;
        if (n2 == this.R8 && this.O == this.av && n3 - this.aq < 40 && (l5 == this.y || this.ad.contains(l5))) {
            return this.ad;
        }
        this.y = l5;
        this.R8 = n2;
        this.av = this.O;
        this.aq = n3;
        z.l l9 = this.H.z();
        com.blacklist.loader.features.automation.r.p p2 = new com.blacklist.loader.features.automation.r.p(Math.min(l9.v(), blockPos.getX()) - 2, Math.min(l9.T(), blockPos.getZ()) - 2, Math.max(l9.Q(), blockPos.getX()) + 2, Math.max(l9.H(), blockPos.getZ()) + 2);
        HashSet<Long> hashSet = new HashSet<Long>();
        ArrayDeque<long[]> arrayDeque = new ArrayDeque<long[]>();
        hashSet.add(l5);
        arrayDeque.add(new long[]{blockPos.getX(), blockPos.getZ()});
        this.LA = (Boolean)this.Lq.getValue() != false && this.aH == null;
        try {
            while (!arrayDeque.isEmpty() && hashSet.size() < 20000) {
                long[] lArray = (long[])arrayDeque.poll();
                for (int[] nArray : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int n4 = (int)lArray[0] + nArray[0];
                    int n5 = (int)lArray[1] + nArray[1];
                    long l10 = com.blacklist.loader.features.automation.r.P(n4, n5);
                    if (hashSet.contains(l10) || !p2.q(n4, n5) || !this.X(n4, n2, n5)) continue;
                    hashSet.add(l10);
                    arrayDeque.add(new long[]{n4, n5});
                }
            }
        }
        finally {
            this.LA = false;
        }
        this.ad = hashSet;
        return this.ad;
    }

    private boolean l(BlockPos blockPos, z.u u2) {
        Set<Long> set = this.c(u2.a());
        if (set.size() > 4000) {
            return true;
        }
        double d2 = this.a() - 0.4;
        double d3 = (float)u2.a() + this.gw.player.getStandingEyeHeight();
        Vec3d vec3d = Vec3d.ofCenter(blockPos);
        for (long l5 : set) {
            double d4;
            double d5;
            double d6 = (double)com.blacklist.loader.features.automation.r.m(l5) + 0.5 - vec3d.x;
            if (!(d6 * d6 + (d5 = d3 - vec3d.y) * d5 + (d4 = (double)com.blacklist.loader.features.automation.r.H(l5) + 0.5 - vec3d.z) * d4 <= d2 * d2)) continue;
            return true;
        }
        return false;
    }

    private int i() {
        if (this.O != this.aI) {
            this.aI = this.O;
            this.aY = 0;
        }
        return this.aY;
    }

    private void Y(BlockPos blockPos, z.u u2, String string) {
        int n2 = this.gw.player.age;
        int n3 = 0;
        for (BlockPos blockPos3 : this.j) {
            if (blockPos3.equals(blockPos) || blockPos3.getChebyshevDistance(blockPos) > 2 || !this.V(blockPos3, u2)) continue;
            this.aL.put(blockPos3, n2 + 400);
            ++n3;
        }
        if (n3 == 0) {
            return;
        }
        this.gO += n3;
        ++this.aw;
        if (this.ap == null) {
            this.ap = blockPos.toShortString();
            this.ge = string;
        }
    }

    private void G(z.u u2, String string) {
        int n2 = 0;
        for (BlockPos object2 : this.j) {
            if (!this.V(object2, u2)) continue;
            this.gg.add(object2.toImmutable());
            ++n2;
        }
        if (n2 == 0) {
            return;
        }
        boolean bl = (Boolean)this.Lq.getValue() != false && this.j() >= 0;
        String string2 = string + (bl ? "" : ", and there are no blocks in the hotbar to pillar up with");
        BlacklistLog.info((String)this.o(), (String)"Leaving {} blocks of {} at Y {} to {}: {}", (Object[])new Object[]{n2, this.gy, u2.a(), u2.N(), string2});
        this.P("left " + n2 + " blocks at Y " + u2.a() + " to " + u2.N() + ": " + string2 + ".");
        this.S("Left " + n2 + " blocks out of reach");
    }

    private void p() {
        if (this.gi == null || NativeMining.breakable((BlockPos)this.gi)) {
            return;
        }
        if (this.gw.world.getBlockState(this.gi).isAir()) {
            ++this.O;
            if (this.gf != null) {
                this.RN.put(this.gi, this.gf);
                int n2 = this.gw.player.age;
                if (this.gp.size() < 256) {
                    this.gp.put(this.gi, n2);
                    int n3 = com.blacklist.loader.features.automation.a.o(Math.sqrt(this.gw.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(this.gi))));
                    this.Lj.put(this.gi, n3);
                    int n4 = n3;
                    this.as[n4] = this.as[n4] + 1;
                }
                this.Li.put(this.gi, String.format(Locale.ROOT, "broken with %s%s after %d ticks on it, %d ticks after the break before, %s", this.gw.player.getMainHandStack().getName().getString(), this.L1 ? " as a drill face" : "", n2 - this.L2, n2 - this.X, this.gw.player.isOnGround() ? "on the ground" : "in the air"));
                this.X = n2;
                if (this.L1 && this.g2.size() > 1 && this.XG()) {
                    this.a7 = n2 + 2 + this.an.nextInt(3);
                    this.g1.clear();
                    this.g1.addAll(this.g2.keySet());
                    this.aF = n2 + 10;
                }
            }
        }
        for (Map.Entry<BlockPos, BlockState> entry : this.g2.entrySet()) {
            if (entry.getKey().equals(this.gi) || !this.gw.world.getBlockState(entry.getKey()).isAir()) continue;
            ++this.O;
            this.RN.put(entry.getKey(), entry.getValue());
        }
        this.g2.clear();
        this.gi = null;
        this.gf = null;
    }

    private BlockPos n(BlockPos blockPos) {
        if (this.R5 != null && !blockPos.equals(this.R5)) {
            this.K.add(blockPos.toImmutable());
        }
        BlockState blockState = this.gw.world.getBlockState(blockPos);
        BlockState blockState2 = this.RN.remove(blockPos);
        String string = this.Li.remove(blockPos);
        if (blockState2 != null && blockState2.getBlock() == blockState.getBlock() && !(blockState.getBlock() instanceof FallingBlock)) {
            BlacklistLog.info((String)this.o(), (String)"Server put back {} ({}): {}", (Object[])new Object[]{blockPos.toShortString(), blockState.getBlock().getName().getString(), string});
            this.f(blockPos);
        }
        if (!blockPos.equals(this.gi)) {
            this.L2 = this.gw.player.age;
        }
        this.gi = blockPos;
        this.gf = blockState;
        this.L3 = blockPos.toImmutable();
        return blockPos;
    }

    private void n(z.u u2) {
        int n2;
        this.ab = this.gw.player.age;
        this.j.clear();
        this.at.clear();
        z.l l5 = this.H.z();
        int n4 = this.gw.player.age;
        this.aL.values().removeIf(n3 -> n3 <= n4);
        for (n2 = u2.N(); n2 >= u2.a(); --n2) {
            for (int i2 = l5.v(); i2 <= l5.Q(); ++i2) {
                for (int i3 = l5.T(); i3 <= l5.H(); ++i3) {
                    BlockPos blockPos3 = new BlockPos(i2, n2, i3);
                    if (!this.gw.world.isChunkLoaded(blockPos3)) continue;
                    if (!this.gw.world.getFluidState(blockPos3).isEmpty()) {
                        this.at.add(blockPos3);
                        continue;
                    }
                    if (!NativeMining.breakable((BlockPos)blockPos3)) continue;
                    this.j.add(blockPos3);
                }
            }
        }
        n2 = this.gK;
        this.j.sort(Comparator.comparingLong(blockPos -> {
            Integer n3 = this.a == n2 ? this.Lm.get(com.blacklist.loader.features.automation.f.d(blockPos.getX(), blockPos.getY(), blockPos.getZ())) : null;
            return n3 != null ? (long)n3.intValue() : 0x4000000000000L + this.H.c(blockPos.getX(), blockPos.getY(), blockPos.getZ(), n2);
        }));
    }

    private void f(BlockPos blockPos) {
        int n2 = this.z.merge(blockPos, 1, Integer::sum);
        if (n2 < 3) {
            return;
        }
        this.z.remove(blockPos);
        this.a8.add(blockPos.toImmutable());
        this.aL.put(blockPos, this.gw.player.age + 2400);
        this.P(blockPos.toShortString() + ": the server keeps putting it back, skipping it for now.");
        BlacklistLog.info((String)this.o(), (String)"Server restored {} {} times; skipping for {} ticks", (Object[])new Object[]{blockPos.toShortString(), 3, 2400});
    }

    private boolean I() {
        int n2 = this.gw.player.age;
        if (n2 - this.Rf >= 600) {
            this.Rf = n2;
            int n3 = 0;
            for (int n4 : this.as) {
                n3 += n4;
            }
            if (n3 > 0) {
                BlacklistLog.info((String)this.o(), (String)"Breaks put back by eye distance: under 2 {}/{}, 2-3 {}/{}, 3-3.5 {}/{}, 3.5-4 {}/{}, 4+ {}/{}", (Object[])new Object[]{this.gN[0], this.as[0], this.gN[1], this.as[1], this.gN[2], this.as[2], this.gN[3], this.as[3], this.gN[4], this.as[4]});
            }
        }
        Vec3d vec3d = this.gw.player.getEyePos();
        this.gp.entrySet().removeIf(entry -> {
            int n3 = n2 - (Integer)entry.getValue();
            if (n3 > 200 || n3 < 0) {
                this.Lj.remove(entry.getKey());
                return true;
            }
            BlockState blockState = this.gw.world.getBlockState((BlockPos)entry.getKey());
            if (blockState.isAir()) {
                return false;
            }
            Integer n4 = this.Lj.remove(entry.getKey());
            if (n4 != null) {
                int n5 = n4;
                this.gN[n5] = this.gN[n5] + 1;
            }
            NativeMining.dumpTrace((String)this.o(), (BlockPos)((BlockPos)entry.getKey()));
            BlacklistLog.info((String)this.o(), (String)"{} came back as {} {} ticks after the break, {} blocks from the eye", (Object[])new Object[]{((BlockPos)entry.getKey()).toShortString(), blockState.getBlock().getName().getString(), n3, String.format(Locale.ROOT, "%.1f", Math.sqrt(vec3d.squaredDistanceTo(Vec3d.ofCenter((Vec3i)entry.getKey()))))});
            if (n3 <= 5 && !(blockState.getBlock() instanceof FallingBlock)) {
                this.Rh.X(((BlockPos)entry.getKey()).asLong());
            }
            return true;
        });
        if (!this.Rh.h()) {
            return false;
        }
        BlacklistLog.info((String)this.o(), (String)"Stopping: the server took back {} of the last {} breaks", (Object[])new Object[]{this.Rh.T(), 10});
        NativeMining.release((Module)this.P);
        this.s("the server put back " + this.Rh.T() + " of your last 10 breaks, so it is refusing them and digging on only draws attention");
        return true;
    }

    private void y() {
        if (this.gw.player.age - this.ao < 600) {
            return;
        }
        this.ao = this.gw.player.age;
        this.z.clear();
    }

    private boolean t(BlockPos blockPos) {
        Integer n2 = this.aL.get(blockPos);
        return n2 != null && n2 > this.gw.player.age || this.gg.contains(blockPos);
    }

    private void v(BlockPos blockPos, String string) {
        int n2 = this.b.merge(blockPos, 1, Integer::sum);
        if (n2 >= 3) {
            this.gg.add(blockPos);
            if (this.Rw++ == 0) {
                this.LI = blockPos.toShortString();
                this.Rs = string;
            }
        } else {
            this.aL.put(blockPos, this.gw.player.age + 400);
            BlacklistLog.debug((String)this.o(), (String)"Skipping {} for now: {}", (Object[])new Object[]{blockPos.toShortString(), string});
        }
        this.S("Set aside " + blockPos.toShortString() + ": " + string);
        if (blockPos.equals(this.gi)) {
            this.gi = null;
        }
        if (blockPos.equals(this.Lg)) {
            this.Lg = null;
        }
    }

    private boolean F(BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN || this.gw.world.getFluidState(blockPos.offset(direction)).isEmpty()) continue;
            return true;
        }
        return false;
    }

    private boolean r(BlockPos blockPos) {
        if (this.gq) {
            return true;
        }
        int n2 = this.H.J(blockPos.getX(), blockPos.getZ(), this.gK);
        if (!this.H.Q(n2, this.gK)) {
            return true;
        }
        return this.gG.contains(this.D(blockPos.getX(), blockPos.getZ()));
    }

    private BlockPos o(z.u u2) {
        Object object;
        double d2 = this.a();
        Vec3d vec3d = this.gw.player.getEyePos();
        if (this.gi != null && this.V(this.gi, u2) && vec3d.squaredDistanceTo(Vec3d.ofCenter(this.gi)) <= d2 * d2 && (this.L1 ? this.N(this.gi) : this.o(this.gi, NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)this.gi, (double)d2)))) {
            return this.gi;
        }
        this.gi = null;
        this.gf = null;
        this.L1 = false;
        this.g2.clear();
        if (!this.gq && this.b() >= 0 && (object = this.C(u2, d2, vec3d)) != null) {
            this.L1 = true;
            this.g2.clear();
            int n2 = this.H.J(((Vec3i)object).getX(), ((Vec3i)object).getZ(), this.gK);
            boolean bl = this.H.X();
            for (int i2 = -1; i2 <= 1; ++i2) {
                for (int i3 = -1; i3 <= 1; ++i3) {
                    BlockPos blockPos4;
                    BlockPos blockPos5 = blockPos4 = bl ? ((BlockPos)object).add(0, i2, i3) : ((BlockPos)object).add(i3, i2, 0);
                    if (!NativeMining.breakable((BlockPos)blockPos4)) continue;
                    this.g2.put(blockPos4, this.gw.world.getBlockState(blockPos4));
                }
            }
            BlacklistLog.debug((String)this.o(), (String)"Drill face at {} in row {} ({} blocks)", (Object[])new Object[]{((Vec3i)object).toShortString(), n2 + 1, this.g2.size()});
            return this.n((BlockPos)object);
        }
        object = new ArrayList();
        for (BlockPos blockPos6 : this.j) {
            if (!this.V(blockPos6, u2) || !this.r(blockPos6) || vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos6)) > d2 * d2) continue;
            ((ArrayList)object).add(blockPos6);
        }
        float f2 = this.gw.player.getYaw();
        float f3 = this.gw.player.getPitch();
        BlockPos blockPos7 = this.L3;
        ((ArrayList)object).sort(Comparator.comparingDouble(blockPos3 -> com.blacklist.loader.features.automation.a.t(vec3d, blockPos3, f2, f3, d2, blockPos7)));
        int n3 = 0;
        Iterator<Object> iterator = ((ArrayList)object).iterator();
        while (iterator.hasNext()) {
            BlockPos blockPos8 = (BlockPos)iterator.next();
            if (n3++ >= 16) break;
            if (!this.o(blockPos8, NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)blockPos8, (double)d2))) continue;
            return this.n(blockPos8);
        }
        for (BlockPos blockPos8 : object.stream().sorted(Comparator.comparingLong(blockPos -> this.H.c(blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.gK))).limit(4L).toList()) {
            BlockPos blockPos9 = this.Z(vec3d, blockPos8, d2);
            if (blockPos9 == null || !this.V(blockPos9, u2) || !this.q(blockPos9) || !this.o(blockPos9, NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)blockPos9, (double)d2))) continue;
            BlacklistLog.debug((String)this.o(), (String)"Digging through {} toward {}", (Object[])new Object[]{blockPos9.toShortString(), blockPos8.toShortString()});
            return this.n(blockPos9);
        }
        return null;
    }

    public static double t(Vec3d vec3d, BlockPos blockPos, float f2, float f3, double d2, BlockPos blockPos3) {
        double d3 = Math.sqrt(vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos)));
        double d4 = com.blacklist.loader.features.automation.a.x(vec3d, blockPos, f2, f3) + 10.0 * d3;
        if (d3 > d2 - 0.6) {
            d4 += 40.0;
        }
        if (blockPos3 != null && blockPos.getManhattanDistance(blockPos3) == 1) {
            d4 -= 15.0;
        }
        return d4;
    }

    public static double x(Vec3d vec3d, BlockPos blockPos, float f2, float f3) {
        float[] fArray = RotationController.toward((Vec3d)vec3d, (Vec3d)Vec3d.ofCenter(blockPos));
        return Math.hypot(MathHelper.wrapDegrees(fArray[0] - f2), fArray[1] - f3);
    }

    private BlockPos Z(Vec3d vec3d, BlockPos blockPos, double d2) {
        Vec3d vec3d2 = Vec3d.ofCenter(blockPos);
        if (vec3d.squaredDistanceTo(vec3d2) > d2 * d2) {
            return null;
        }
        BlockHitResult blockHitResult = this.gw.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.gw.player));
        return blockHitResult.getType() == HitResult.Type.BLOCK && !blockHitResult.getBlockPos().equals(blockPos) ? blockHitResult.getBlockPos() : null;
    }

    private boolean V(BlockPos blockPos, z.u u2) {
        return u2.Y(blockPos.getY()) && this.E(blockPos) && NativeMining.breakable((BlockPos)blockPos) && !this.t(blockPos) && !this.F(blockPos) && !this.O(blockPos);
    }

    private boolean O(BlockPos blockPos) {
        Box box = this.gw.player.getBoundingBox();
        return blockPos.getY() == this.Xu() - 1 && box.maxX > (double)blockPos.getX() && box.minX < (double)(blockPos.getX() + 1) && box.maxZ > (double)blockPos.getZ() && box.minZ < (double)(blockPos.getZ() + 1);
    }

    private int b() {
        String string = ((String)this.g0.getValue()).trim().toLowerCase(Locale.ROOT);
        if (string.isEmpty() || !this.Y()) {
            return -1;
        }
        PlayerInventory playerInventory = this.gw.player.getInventory();
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (itemStack.isEmpty() || !itemStack.getName().getString().toLowerCase(Locale.ROOT).contains(string)) continue;
            return i2;
        }
        return -1;
    }

    private long D(int n2, int n3) {
        int n4 = this.H.J(n2, n3, this.gK);
        int n5 = this.H.X() ? n2 : n3;
        return (long)n4 << 32 ^ (long)n5 & 0xFFFFFFFFL;
    }

    private BlockPos S(int n2, int n3, z.u u2) {
        int n4 = this.H.k(n2, this.gK);
        return this.H.X() ? new BlockPos(n3, u2.a() + 1, n4) : new BlockPos(n4, u2.a() + 1, n3);
    }

    private Direction L(int n2) {
        int n3 = this.H.J(n2, this.gK);
        return this.H.X() ? (n3 > 0 ? Direction.WEST : Direction.EAST) : (n3 > 0 ? Direction.NORTH : Direction.SOUTH);
    }

    private boolean N(BlockPos blockPos) {
        if (!blockPos.equals(this.R2)) {
            return this.a(blockPos);
        }
        BlockHitResult blockHitResult = NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)blockPos, (double)this.a());
        return blockHitResult != null && blockHitResult.getSide() == this.c;
    }

    private boolean a(BlockPos blockPos) {
        BlockHitResult blockHitResult = NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)blockPos, (double)this.a());
        int n2 = this.H.J(blockPos.getX(), blockPos.getZ(), this.gK);
        return blockHitResult != null && blockHitResult.getSide() == this.L(n2);
    }

    private BlockPos C(z.u u2, double d2, Vec3d vec3d) {
        HashSet<Long> hashSet = new HashSet<Long>();
        for (BlockPos blockPos : this.j) {
            BlockPos blockPos3;
            long l5;
            int n2;
            if (!this.V(blockPos, u2) || !this.H.Q(n2 = this.H.J(blockPos.getX(), blockPos.getZ(), this.gK), this.gK) || this.gG.contains(this.D(blockPos.getX(), blockPos.getZ())) || !hashSet.add(l5 = this.D(blockPos.getX(), blockPos.getZ())) || !this.gg.contains(blockPos3 = this.S(n2, this.H.X() ? blockPos.getX() : blockPos.getZ(), u2)) && this.t(blockPos3) && NativeMining.breakable((BlockPos)blockPos3)) continue;
            if (!this.V(blockPos3, u2)) {
                this.gG.add(l5);
                continue;
            }
            if (vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos3)) > d2 * d2 || !this.a(blockPos3)) {
                return null;
            }
            return blockPos3;
        }
        return null;
    }

    private double a() {
        return Math.min((Double)this.R1.getValue(), this.gw.player.getBlockInteractionRange());
    }

    private void c(BlockPos blockPos, boolean bl) {
        this.u(blockPos, bl, null);
    }

    private void u(BlockPos blockPos, boolean bl, String string) {
        int n2 = this.b();
        BlockPos blockPos3 = blockPos.toImmutable();
        if (!this.q(blockPos3)) {
            NativeMining.release((Module)this.P);
            this.LW = null;
            this.v(blockPos3, "out of reach from here");
            return;
        }
        if (blockPos3.equals(this.LW)) {
            if (blockPos3.equals(this.R2) && this.aG >= 60 && !this.L(blockPos3)) {
                BlacklistLog.info((String)this.o(), (String)"Drill hit on {} dropped: the crosshair stayed off its {} face for {} ticks", (Object[])new Object[]{blockPos3.toShortString(), this.c, 60});
                this.e.add(blockPos3);
                this.R2 = null;
                this.L1 = false;
                this.g2.clear();
                this.u(blockPos3, false, string);
                return;
            }
            if (++this.aG > 200) {
                BlockHitResult blockHitResult = NativeMining.currentHit((BlockPos)blockPos3, (double)this.a());
                BlacklistLog.info((String)this.o(), (String)"Could not break {} ({}) in {} ticks; crosshair {}, distance {}, phase {}", (Object[])new Object[]{blockPos3.toShortString(), Registries.BLOCK.getId(this.gw.world.getBlockState(blockPos3).getBlock()).getPath(), 200, blockHitResult == null ? "off the block" : "on " + String.valueOf(blockHitResult.getSide()), String.format(Locale.ROOT, "%.2f", Math.sqrt(this.gw.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockPos3)))), this.LT});
                this.LW = null;
                this.aG = 0;
                NativeMining.release((Module)this.P);
                this.Ln = null;
                this.v(blockPos3, "could not break it");
                return;
            }
        } else {
            this.LW = blockPos3;
            this.aG = 0;
        }
        if (n2 >= 0 && (this.gw.player.isSneaking() || this.gw.player.isInSneakingPose()) && (bl || this.U(this.gw.world.getBlockState(blockPos3), n2) == n2)) {
            this.Rc = 0;
            NativeMining.release((Module)this.P);
            this.S("Standing up before the drill hit");
            return;
        }
        this.x(blockPos3, bl || n2 >= 0 && this.U(this.gw.world.getBlockState(blockPos3), n2) == n2);
        boolean bl2 = NativeMining.request((WorldAutomation)this.P, (BlockPos)blockPos3, (double)this.a(), (boolean)true, (float)12.0f, blockState -> {
            int n3;
            this.R = n3 = bl && n2 >= 0 ? n2 : this.U((BlockState)blockState, n2);
            if (n3 >= 0 && this.B(n3) && this.p.add(this.gw.player.getInventory().getStack(n3).getItem())) {
                BlacklistLog.info((String)this.o(), (String)"Auto Tool: {} for {}", (Object[])new Object[]{this.gw.player.getInventory().getStack(n3).getName().getString(), Registries.BLOCK.getId(blockState.getBlock()).getPath()});
            }
            if (n3 == n2 && this.aE.is("Auto") && this.Rl == null && this.R5 == null) {
                this.d(blockPos3);
            }
            return n3;
        }, () -> !this.XZ() && !this.F(blockPos3) && this.l(blockPos3) && this.L(blockPos3));
        this.S((String)(!bl2 ? "Waiting for a reachable face" : (string != null ? string : (bl ? "Cutting a 3x3 face at " : "Mining ") + blockPos3.toShortString())));
        if (!bl2) {
            this.v(blockPos3, "no reachable face");
        }
    }

    private void x(BlockPos blockPos, boolean bl) {
        if (bl || !((Boolean)this.LJ.getValue()).booleanValue()) {
            this.Rc = 0;
            return;
        }
        if (this.gj) {
            this.C = true;
            return;
        }
        int n2 = this.gw.player.age;
        if (!blockPos.equals(this.az)) {
            this.az = blockPos;
            if (n2 >= this.Rc && this.an.nextDouble() < 0.015) {
                this.Rc = n2 + this.an.nextInt(20, 51);
            }
        }
        if (n2 < this.Rc) {
            this.C = true;
        }
    }

    private boolean l(BlockPos blockPos) {
        int n2 = this.gw.player.age;
        if (!blockPos.equals(this.gu)) {
            this.gu = blockPos.toImmutable();
            this.Lh = -1000000000;
            this.Rp = com.blacklist.loader.features.automation.a.Z(this.an.nextDouble());
        }
        if (this.Lh == -1000000000) {
            if (NativeMining.currentHit((BlockPos)blockPos, (double)this.a()) == null) {
                return false;
            }
            this.Lh = n2;
        }
        return n2 - this.Lh >= this.Rp;
    }

    public static int Z(double d2) {
        return (int)Math.min(6.0, Math.floor(-Math.log(1.0 - Math.min(d2, 0.999999)) * 1.3));
    }

    private boolean L(BlockPos blockPos) {
        if (this.R2 == null || !blockPos.equals(this.R2)) {
            return true;
        }
        BlockHitResult blockHitResult = NativeMining.currentHit((BlockPos)blockPos, (double)this.a());
        return blockHitResult != null && blockHitResult.getSide() == this.c;
    }

    private int t() {
        BlockState blockState = Blocks.STONE.getDefaultState();
        int n2 = this.K(blockState, this.b());
        return n2 >= 0 && this.gw.player.getInventory().getStack(n2).isSuitableFor(blockState) ? n2 : -1;
    }

    private int U(BlockState blockState, int n2) {
        int n3;
        int n4;
        int n5 = this.t();
        PlayerInventory playerInventory = this.gw.player.getInventory();
        int n6 = n5 >= 0 ? n5 : (n4 = n2 >= 0 ? n2 : playerInventory.getSelectedSlot());
        if (!((Boolean)this.i.getValue()).booleanValue()) {
            return n4;
        }
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>(9);
        for (n3 = 0; n3 < 9; ++n3) {
            arrayList.add(playerInventory.getStack(n3));
        }
        n3 = com.blacklist.loader.features.automation.a.j(arrayList, blockState, n2, n4, n5 < 0, this.A());
        int n7 = playerInventory.getSelectedSlot();
        if (n7 != n3 && n7 >= 0 && n7 < 9 && this.k(arrayList.get(n7), arrayList.get(n3), blockState, n7 == n2 && n5 >= 0)) {
            return n7;
        }
        return n3;
    }

    private boolean k(ItemStack itemStack, ItemStack itemStack2, BlockState blockState, boolean bl) {
        if (itemStack.isEmpty() || !itemStack.isDamageable() || bl || itemStack.isIn(ItemTags.SWORDS) || com.blacklist.loader.features.automation.g.n(itemStack) <= this.A()) {
            return false;
        }
        w.z z2 = com.blacklist.loader.features.automation.w.u(itemStack, blockState, true);
        w.z z3 = com.blacklist.loader.features.automation.w.u(itemStack2, blockState, true);
        return z2.C() && z2.A() == z3.A() && z2.p() >= z3.p();
    }

    public static int j(List<ItemStack> list, BlockState blockState, int n2, int n3, boolean bl, int n4) {
        ArrayList<w.z> arrayList = new ArrayList<w.z>(list.size());
        for (int i2 = 0; i2 < list.size(); ++i2) {
            ItemStack itemStack = list.get(i2);
            w.z z2 = com.blacklist.loader.features.automation.w.u(itemStack, blockState, true);
            boolean bl2 = i2 == n3 || !itemStack.isEmpty() && !itemStack.isIn(ItemTags.SWORDS) && (i2 != n2 || bl) && com.blacklist.loader.features.automation.g.n(itemStack) > n4;
            arrayList.add(bl2 ? z2 : new w.z(z2.p(), z2.A(), false));
        }
        return com.blacklist.loader.features.automation.w.Q(arrayList, n3);
    }

    private int A() {
        return (Boolean)this.w.getValue() != false ? ((Double)this.L4.getValue()).intValue() : 1;
    }

    private boolean B(int n2) {
        return n2 != this.b() && n2 != this.t();
    }

    private boolean r() {
        return this.b() >= 0 && this.t() < 0;
    }

    private boolean XG() {
        if (this.aE.is("3x3")) {
            return true;
        }
        if (this.aE.is("One Block")) {
            return false;
        }
        return !Boolean.FALSE.equals(this.Rl);
    }

    private void f() {
        if (this.k || !this.aE.is("Auto") || this.Rl != null) {
            return;
        }
        this.k = true;
        this.P("blocks are left because a 3x3 drill cut would reach outside the area, and no drill hit has shown yet how your drill cuts. If it is a normal pickaxe, set Drill Cut to One Block, or add a plain pickaxe to the hotbar.");
        BlacklistLog.info((String)this.o(), (String)"Drill Cut hint sent: drill-only, cut unknown, blocks left for cutting outside the area", (Object[])new Object[0]);
    }

    private void d(BlockPos blockPos) {
        BlockHitResult blockHitResult = NativeMining.currentHit((BlockPos)blockPos, (double)this.a());
        Direction direction = blockHitResult != null ? blockHitResult.getSide() : Direction.UP;
        this.R5 = blockPos;
        this.a_.clear();
        Direction.Axis axis = direction.getAxis();
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                BlockPos blockPos3;
                if (i2 == 0 && i3 == 0) continue;
                BlockPos blockPos4 = axis == Direction.Axis.X ? blockPos.add(0, i2, i3) : (blockPos3 = axis == Direction.Axis.Y ? blockPos.add(i2, 0, i3) : blockPos.add(i2, i3, 0));
                if (!NativeMining.breakable((BlockPos)blockPos3)) continue;
                this.a_.put(blockPos3.toImmutable(), this.gw.world.getBlockState(blockPos3));
            }
        }
        this.RW = 0;
        this.K.clear();
        BlacklistLog.debug((String)this.o(), (String)"Watching the first drill hit at {} on {} ({} blocks around it)", (Object[])new Object[]{blockPos.toShortString(), direction, this.a_.size()});
    }

    private void X0() {
        boolean bl;
        if (this.R5 == null) {
            return;
        }
        if (this.a_.isEmpty()) {
            this.R5 = null;
            return;
        }
        if (this.RW == 0) {
            if (NativeMining.breakable((BlockPos)this.R5)) {
                return;
            }
            this.RW = this.gw.player.age + 10;
        }
        int n2 = 0;
        int n3 = 0;
        for (BlockPos blockPos : this.a_.keySet()) {
            if (this.K.contains(blockPos)) continue;
            ++n3;
            if (!this.gw.world.getBlockState(blockPos).isAir()) continue;
            ++n2;
        }
        boolean bl2 = bl = n3 > 0 && n2 * 2 >= n3;
        if (bl || n3 == 0 || this.gw.player.age >= this.RW) {
            if (bl) {
                this.Rl = true;
                this.gL = 0;
                BlacklistLog.info((String)this.o(), (String)"Drill check: {} of {} blocks around the hit broke, so the drill cuts 3x3", (Object[])new Object[]{n2, n3});
                this.P("your drill cuts 3x3 here, so it mines full 3x3 faces.");
            } else if (n3 > 0 && ++this.gL >= 3) {
                this.Rl = false;
                BlacklistLog.info((String)this.o(), (String)"Drill check: {} hits in a row broke one block ({} of {} around the last), so the drill breaks one block at a time", (Object[])new Object[]{3, n2, n3});
                this.P("your drill broke one block on 3 hits in a row here, so it is used like a normal pickaxe. Set Drill Cut to 3x3 if it really cuts 3x3.");
                this.gq = true;
                this.gg.removeAll(this.LE);
                this.b.keySet().removeAll(this.LE);
                this.LE.clear();
                this.aL.clear();
            } else {
                BlacklistLog.info((String)this.o(), (String)"Drill check: {} of {} blocks around the hit broke; checking the next drill hit too", (Object[])new Object[]{n2, n3});
            }
            this.R5 = null;
            this.a_.clear();
            this.K.clear();
        }
    }

    private boolean o(BlockPos blockPos, Direction direction) {
        Direction.Axis axis = direction.getAxis();
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                BlockPos blockPos3;
                BlockPos blockPos4 = axis == Direction.Axis.X ? blockPos.add(0, i2, i3) : (blockPos3 = axis == Direction.Axis.Y ? blockPos.add(i2, 0, i3) : blockPos.add(i2, i3, 0));
                if (this.E(blockPos3) || !NativeMining.breakable((BlockPos)blockPos3)) continue;
                return false;
            }
        }
        return true;
    }

    private boolean E(BlockPos blockPos) {
        return this.H.z().R(blockPos.getX(), blockPos.getY(), blockPos.getZ()) && (this.aH == null || this.aH.contains(blockPos));
    }

    private boolean o(BlockPos blockPos, BlockHitResult blockHitResult) {
        if (blockHitResult == null) {
            return false;
        }
        if (!this.r() || !this.XG() || this.o(blockPos, blockHitResult.getSide())) {
            return true;
        }
        if (this.U(this.gw.world.getBlockState(blockPos), this.b()) != this.b()) {
            return true;
        }
        this.LE.add(blockPos.toImmutable());
        return false;
    }

    private int K(BlockState blockState, int n2) {
        PlayerInventory playerInventory = this.gw.player.getInventory();
        int n3 = -1;
        float f2 = -1.0f;
        for (int i2 = 0; i2 < 9; ++i2) {
            if (i2 == n2) continue;
            ItemStack itemStack = playerInventory.getStack(i2);
            float f3 = itemStack.getMiningSpeedMultiplier(blockState) + (float)(itemStack.isSuitableFor(blockState) ? 1000 : 0);
            if (!(f3 > f2)) continue;
            f2 = f3;
            n3 = i2;
        }
        return n3;
    }

    private boolean s(z.u u2) {
        if (this.at.isEmpty()) {
            return false;
        }
        double d2 = this.a();
        Vec3d vec3d = this.gw.player.getEyePos();
        int n2 = this.j();
        for (BlockPos blockPos : this.at) {
            if (this.gw.world.getFluidState(blockPos).isEmpty() || this.Rn.getOrDefault(blockPos, 0) >= 60 || vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos)) > d2 * d2) continue;
            if (n2 < 0) {
                this.m("no solid block in your hotbar to plug lava or water with");
                return false;
            }
            Item item2 = this.gw.player.getInventory().getStack(n2).getItem();
            BlockPos blockPos3 = blockPos.toImmutable();
            if (PlacementControl.placementHit((Module)this.P, (BlockPos)blockPos3, (Item)item2, (double)d2, (boolean)true, (boolean)true) == null) continue;
            if (this.v("plug " + (this.gw.world.getFluidState(blockPos3).isIn(FluidTags.LAVA) ? "lava" : "water"))) {
                return true;
            }
            if (!this.J(n2)) {
                this.S("Taking out " + this.gw.player.getInventory().getStack(n2).getName().getString() + " to plug a fluid");
                return true;
            }
            if (this.gw.player.age < this.x) {
                NativeMining.release((Module)this.P);
                this.S("Steadying before the next block");
                return true;
            }
            boolean bl2 = PlacementControl.requestPlace((Module)this.P, (BlockPos)blockPos3, (Item)item2, (double)d2, (boolean)true, (boolean)true, () -> !this.gw.world.getFluidState(blockPos3).isEmpty() && !this.XZ(), () -> this.a(blockPos3, item2, true), bl -> {
                this.U(blockPos3);
                BlacklistLog.debug((String)this.o(), (String)"Plug at {} {}", (Object[])new Object[]{blockPos3.toShortString(), bl != false ? "placed" : "rejected"});
            });
            if (!bl2) continue;
            if (this.Rn.merge(blockPos3, 1, Integer::sum) == 1) {
                BlacklistLog.info((String)this.o(), (String)"Plugging {} at {}", (Object[])new Object[]{this.gw.world.getFluidState(blockPos3).isIn(FluidTags.LAVA) ? "lava" : "water", blockPos3.toShortString()});
            }
            NativeMining.release((Module)this.P);
            this.S("Plugging " + (this.gw.world.getFluidState(blockPos3).isIn(FluidTags.LAVA) ? "lava" : "water") + " at " + blockPos3.toShortString());
            return true;
        }
        return false;
    }

    private boolean J(int n2) {
        PlayerInventory playerInventory = this.gw.player.getInventory();
        if (playerInventory.getSelectedSlot() != n2) {
            NativeMining.release((Module)this.P);
            playerInventory.setSelectedSlot(n2);
            this.LP = n2;
            this.V = this.gw.player.age;
            return false;
        }
        if (this.LP != n2) {
            this.LP = n2;
            this.V = this.gw.player.age;
        }
        return this.gw.player.age - this.V >= 3;
    }

    private float P() {
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)this.gw.player;
        return (float)Math.hypot(MathHelper.wrapDegrees(this.gw.player.getYaw() - combatLocalPlayerAccessor.blacklistYRotLast()), this.gw.player.getPitch() - combatLocalPlayerAccessor.blacklistXRotLast());
    }

    private boolean a(BlockPos blockPos, Item item2, boolean bl) {
        int n2 = this.gw.player.age;
        if (!blockPos.equals(this.R4)) {
            this.R4 = blockPos.toImmutable();
            this.ak = 0;
            this.Lr = com.blacklist.loader.features.automation.a.W(this.an.nextDouble());
            this.gv = -1000000000;
        }
        if (this.gv != n2) {
            this.gv = n2;
            boolean bl2 = !bl || this.gw.player.getVelocity().horizontalLengthSquared() < 4.0E-4;
            boolean bl3 = bl2 && this.P() <= 1.5f && PlacementControl.placementHit((Module)this.P, (BlockPos)blockPos, (Item)item2, (double)this.a(), (boolean)false, (boolean)true) != null;
            this.ak = bl3 ? this.ak + 1 : 0;
        }
        return this.ak >= this.Lr && n2 >= this.x;
    }

    public static int W(double d2) {
        return 2 + (int)Math.round(4.0 * d2 * d2);
    }

    public static int e(double d2) {
        return 8 + (int)Math.round(8.0 * d2 * d2);
    }

    private void U(BlockPos blockPos) {
        int n2 = this.gw.player.age;
        this.x = n2 + com.blacklist.loader.features.automation.a.e(this.an.nextDouble());
        this.g5 = blockPos.toImmutable();
        this.L8 = n2 + 5;
        this.g_.merge(blockPos.toImmutable(), 1, Integer::sum);
        this.R4 = null;
    }

    private boolean v(String string) {
        Screen screen = this.gw.currentScreen;
        if (screen == null || this.O() && !(screen instanceof HandledScreen)) {
            return false;
        }
        this.S("Waiting for the menu to close to " + string);
        return true;
    }

    private int j() {
        PlayerInventory playerInventory = this.gw.player.getInventory();
        int n2 = this.b();
        for (int i2 = 0; i2 < 9; ++i2) {
            BlockItem blockItem;
            ItemStack itemStack;
            Item item2;
            if (i2 == n2 || !((item2 = (itemStack = playerInventory.getStack(i2)).getItem()) instanceof BlockItem) || !com.blacklist.loader.features.automation.a.X(blockItem = (BlockItem)item2)) continue;
            return i2;
        }
        return -1;
    }

    public static boolean X(BlockItem blockItem) {
        Block block2 = blockItem.getBlock();
        BlockState blockState = block2.getDefaultState();
        return !(block2 instanceof FallingBlock) && !blockState.hasBlockEntity() && !blockState.isBurnable() && blockState.isFullCube(EmptyBlockView.INSTANCE, BlockPos.ORIGIN) && block2 != Blocks.ICE && block2 != Blocks.TNT && block2 != Blocks.MAGMA_BLOCK;
    }

    private void m(String string) {
        if (string.equals(this.q)) {
            return;
        }
        this.q = string;
        this.P(string + ".");
    }

    private BlockPos i(z.u u2) {
        if (this.O != this.L5) {
            this.L7.clear();
            this.L5 = this.O;
        }
        BlockPos blockPos = null;
        Vec3i vec3i = null;
        double d2 = 36.0;
        double d3 = this.gw.player.getX();
        double d4 = this.gw.player.getZ();
        boolean bl = !this.gq && this.b() >= 0;
        for (BlockPos blockPos3 : this.j) {
            boolean bl2;
            double d5 = (double)blockPos3.getX() + 0.5 - d3;
            double d6 = (double)blockPos3.getZ() + 0.5 - d4;
            double d7 = d5 * d5 + d6 * d6;
            if (blockPos != null && d7 >= d2 || !this.V(blockPos3, u2) || !(bl2 = this.r(blockPos3)) && !bl) continue;
            if (blockPos == null) {
                blockPos = blockPos3;
            }
            if (!bl2 || !(d7 < d2) || this.L7.contains(blockPos3) || !this.H(blockPos3)) continue;
            d2 = d7;
            vec3i = blockPos3;
        }
        this.aA = vec3i != null && !vec3i.equals(blockPos) ? vec3i : null;
        return vec3i != null ? vec3i : blockPos;
    }

    private boolean H(BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            BlockPos blockPos3 = blockPos.offset(direction);
            if (!this.gw.world.getBlockState(blockPos3).getCollisionShape(this.gw.world, blockPos3).isEmpty()) continue;
            return true;
        }
        return false;
    }

    private void D(BlockPos blockPos, z.u u2) {
        BlockPos blockPos3;
        boolean bl;
        if (!this.l(blockPos, u2)) {
            this.v(blockPos, "no way to walk within reach");
            this.Y(blockPos, u2, "no way to walk within reach");
            this.X3();
            return;
        }
        boolean bl2 = bl = !this.gq && this.b() >= 0 && !this.r(blockPos);
        BlockPos blockPos4 = bl ? this.S(this.H.J(blockPos.getX(), blockPos.getZ(), this.gK), this.H.X() ? blockPos.getX() : blockPos.getZ(), u2) : (blockPos3 = blockPos);
        if (!blockPos3.equals(this.Lg) || this.gw.player.age - this.am > 40 || this.gz.isEmpty() && this.gt == 0) {
            this.Lg = blockPos3;
            this.am = this.gw.player.age;
            List<com.blacklist.loader.features.automation.r.f> list = this.S(u2.a(), bl ? this.M(blockPos3) : this.R(blockPos3, u2));
            if ((list == null || list.isEmpty()) && blockPos.equals(this.aA)) {
                this.L7.add(blockPos.toImmutable());
                this.aA = null;
                this.X3();
                return;
            }
            if (list == null || list.isEmpty()) {
                if (bl) {
                    this.gG.add(this.D(blockPos.getX(), blockPos.getZ()));
                    BlacklistLog.debug((String)this.o(), (String)"Opening slice at {} with the pickaxe: {}", (Object[])new Object[]{blockPos3.toShortString(), list == null ? "no route to the row line" : "not in line"});
                } else {
                    Object object;
                    Object object2;
                    if (list != null && (object2 = this.Z(this.gw.player.getEyePos(), blockPos, this.a())) instanceof BlockPos && this.V((BlockPos)(object = object2), u2) && this.o((BlockPos)object, NativeMining.visibleHit((WorldAutomation)this.P, (BlockPos)object, (double)this.a()))) {
                        this.X3();
                        this.n((BlockPos)object);
                        this.L1 = false;
                        this.c((BlockPos)object, false);
                        return;
                    }
                    if (list != null && this.LE.contains(blockPos)) {
                        this.f();
                    }
                    object2 = list == null ? "no way to walk within reach" : (this.LE.contains(blockPos) ? "the drill would cut outside the area" : "not visible from any standing spot nearby");
                    this.v(blockPos, (String)object2);
                    if (this.i() >= 2) {
                        this.Y(blockPos, u2, (String)object2);
                    }
                    ++this.aY;
                }
                this.X3();
                return;
            }
            this.gz = list;
            this.gt = 0;
            this.Rc = 0;
            this.O(u2, blockPos3);
            BlacklistLog.debug((String)this.o(), (String)"Route of {} steps toward {}", (Object[])new Object[]{this.gz.size(), blockPos3.toShortString()});
        }
        this.P(u2);
    }

    private void O(z.u u2, BlockPos blockPos) {
        com.blacklist.loader.features.automation.r.f f2 = this.gz.getLast();
        com.blacklist.loader.features.automation.r.f f3 = this.Rk.isEmpty() ? null : this.Rk.getLast();
        boolean bl = blockPos.equals(this.gJ) && f2.equals(f3);
        this.Rk = this.gz;
        this.gJ = blockPos;
        if (bl) {
            return;
        }
        boolean bl2 = com.blacklist.loader.features.automation.y.p(f2.h(), u2.a(), f2.p());
        this.aT = bl2 ? 0.0 : (this.an.nextDouble() * 2.0 - 1.0) * 0.18;
        this.Rx = bl2 ? 0.0 : (this.an.nextDouble() * 2.0 - 1.0) * 0.18;
        this.Rr = bl2 ? 0.245 : 0.15 + this.an.nextDouble() * 0.15;
        this.gA = 0.35 + this.an.nextDouble() * 0.65;
        this.L9 = this.an.nextDouble() * Math.PI * 2.0;
    }

    private Vec3d k(int n2, double d2) {
        com.blacklist.loader.features.automation.r.f f2 = this.gz.get(n2);
        boolean bl = this.gz == this.Rk && n2 == this.gz.size() - 1;
        return new Vec3d((double)f2.h() + 0.5 + (bl ? this.aT : 0.0), d2, (double)f2.p() + 0.5 + (bl ? this.Rx : 0.0));
    }

    public static boolean c(Vec3d vec3d, Vec3d vec3d2) {
        double d2 = Math.hypot(vec3d.x, vec3d.z);
        double d3 = Math.hypot(vec3d2.x, vec3d2.z);
        if (d2 < 1.0E-6 || d3 < 1.0E-6) {
            return true;
        }
        return (vec3d.x * vec3d2.x + vec3d.z * vec3d2.z) / (d2 * d3) >= gY;
    }

    public void beforePositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        a a2 = this;
        if (a2.H == null || clientPlayerEntity != a2.Re) {
            return;
        }
        a2.L0 = clientPlayerEntity.getEntityPos();
        a2.Lu = clientPlayerEntity.getVelocity().horizontalLength();
    }

    public void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        int n2;
        double d2;
        a a2 = this;
        if (a2.H == null || clientPlayerEntity != a2.Re || !a2.c()) {
            return;
        }
        Vec3d vec3d = a2.L0;
        a2.L0 = null;
        double d3 = d2 = vec3d == null ? -1.0 : vec3d.distanceTo(clientPlayerEntity.getEntityPos());
        if (d2 >= 0.0 && d2 < 0.001) {
            return;
        }
        if ((n2 = ++a2.RF) > 30 && n2 % 10 != 0) {
            return;
        }
        BlacklistLog.info((String)a2.o(), (String)"Server {} you {} blocks (correction {} this run) while: {}; walking {}, sprint {}, sneak {}, on ground {}, speed {}", (Object[])new Object[]{d2 > 16.0 ? "teleported" : "moved", d2 < 0.0 ? "?" : String.format(Locale.ROOT, "%.2f", d2), n2, a2.XT(), a2.LZ.lengthSquared() > 1.0E-6, clientPlayerEntity.isSprinting(), clientPlayerEntity.isSneaking(), clientPlayerEntity.isOnGround(), String.format(Locale.ROOT, "%.3f", a2.Lu)});
    }

    private com.blacklist.loader.features.automation.r.t R(BlockPos blockPos, z.u u2) {
        double d2 = this.a() - 0.4;
        Vec3d vec3d = Vec3d.ofCenter(blockPos);
        double d3 = (float)u2.a() + this.gw.player.getStandingEyeHeight();
        return (n2, n3) -> {
            double d4 = (double)n2 + 0.5 - vec3d.x;
            double d5 = d3 - vec3d.y;
            double d6 = (double)n3 + 0.5 - vec3d.z;
            return d4 * d4 + d5 * d5 + d6 * d6 <= d2 * d2 && (n2 != blockPos.getX() || n3 != blockPos.getZ()) && NativeMining.openFrom((Vec3d)new Vec3d((double)n2 + 0.5, d3, (double)n3 + 0.5), (BlockPos)blockPos, (double)d2);
        };
    }

    private com.blacklist.loader.features.automation.r.t M(BlockPos blockPos) {
        int n2 = this.H.J(blockPos.getX(), blockPos.getZ(), this.gK);
        int n3 = this.H.J(n2, this.gK);
        int n4 = this.H.k(n2, this.gK);
        int n5 = this.H.X() ? blockPos.getX() : blockPos.getZ();
        int n8 = Math.max(1, (int)Math.floor(this.a() - 0.5));
        Direction direction = this.L(n2);
        double d2 = (float)(blockPos.getY() - 1) + this.gw.player.getStandingEyeHeight();
        double d3 = this.a() - 0.4;
        Vec3d vec3d = Vec3d.ofCenter(blockPos);
        return (n6, n7) -> {
            int n82d = this.H.X() ? n7 : n6;
            int n9 = this.H.X() ? n6 : n7;
            int n10 = (n5 - n9) * n3;
            if (n10 < 1 || n10 > n82d) {
                return false;
            }
            if (n82d == n4) {
                return true;
            }
            if (Math.abs(n82d - n4) != 1 || n10 < 2) {
                return false;
            }
            Vec3d vec3d2 = new Vec3d((double)n6 + 0.5, d2, (double)n7 + 0.5);
            if (vec3d2.squaredDistanceTo(vec3d) > d3 * d3) {
                return false;
            }
            BlockHitResult blockHitResult = this.gw.world.raycast(new RaycastContext(vec3d2, vec3d, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.gw.player));
            return blockHitResult.getType() == HitResult.Type.BLOCK && blockHitResult.getBlockPos().equals(blockPos) && blockHitResult.getSide() == direction;
        };
    }

    private boolean M() {
        z.l l5 = this.H.z();
        BlockPos blockPos = this.R();
        int n2 = 3;
        int n3 = blockPos.getX() >> 4;
        int n4 = blockPos.getZ() >> 4;
        int n5 = Math.max(l5.v() - 2 >> 4, n3 - n2);
        int n6 = Math.min(l5.Q() + 2 >> 4, n3 + n2);
        int n7 = Math.max(l5.T() - 2 >> 4, n4 - n2);
        int n8 = Math.min(l5.H() + 2 >> 4, n4 + n2);
        for (int i2 = n5; i2 <= n6; ++i2) {
            for (int i3 = n7; i3 <= n8; ++i3) {
                if (this.gw.world.getChunkManager().isChunkLoaded(i2, i3)) continue;
                return false;
            }
        }
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private List<com.blacklist.loader.features.automation.r.f> S(int n2, com.blacklist.loader.features.automation.r.t t2) {
        z.l l5 = this.H.z();
        BlockPos blockPos = this.R();
        com.blacklist.loader.features.automation.r.p p2 = new com.blacklist.loader.features.automation.r.p(Math.min(l5.v(), blockPos.getX()) - 2, Math.min(l5.T(), blockPos.getZ()) - 2, Math.max(l5.Q(), blockPos.getX()) + 2, Math.max(l5.H(), blockPos.getZ()) + 2);
        this.LA = false;
        List<com.blacklist.loader.features.automation.r.f> list = com.blacklist.loader.features.automation.r.e((n3, n4) -> this.X(n3, n2, n4) || n3 == blockPos.getX() && n4 == blockPos.getZ(), blockPos.getX(), blockPos.getZ(), t2, p2, 20000);
        if (list != null || !((Boolean)this.Lq.getValue()).booleanValue()) {
            return list;
        }
        this.LA = true;
        try {
            List<com.blacklist.loader.features.automation.r.f> list2 = com.blacklist.loader.features.automation.r.e((n3, n4) -> this.X(n3, n2, n4) || n3 == blockPos.getX() && n4 == blockPos.getZ(), blockPos.getX(), blockPos.getZ(), t2, p2, 20000);
            return list2;
        }
        finally {
            this.LA = false;
        }
    }

    private boolean i(BlockPos blockPos) {
        BlockState blockState = this.gw.world.getBlockState(blockPos);
        return blockState.getCollisionShape(this.gw.world, blockPos).isEmpty() && this.gw.world.getFluidState(blockPos).isEmpty() && !blockState.isOf(Blocks.COBWEB) && !blockState.isOf(Blocks.FIRE) && !blockState.isOf(Blocks.SOUL_FIRE) && !blockState.isOf(Blocks.SWEET_BERRY_BUSH) && !blockState.isOf(Blocks.POWDER_SNOW);
    }

    private boolean h(BlockPos blockPos) {
        BlockState blockState = this.gw.world.getBlockState(blockPos);
        return (blockState.isSideSolidFullSquare(this.gw.world, blockPos, Direction.UP) || this.r(blockState, blockPos)) && !blockState.isOf(Blocks.MAGMA_BLOCK) && this.gw.world.getFluidState(blockPos).isEmpty();
    }

    private boolean r(BlockState blockState, BlockPos blockPos) {
        VoxelShape voxelShape = blockState.getCollisionShape(this.gw.world, blockPos);
        return com.blacklist.loader.features.automation.a.o(voxelShape);
    }

    public static boolean o(VoxelShape voxelShape) {
        if (voxelShape.isEmpty()) {
            return false;
        }
        Box box = voxelShape.getBoundingBox();
        return box.maxY >= 0.75 && box.maxY <= 1.0 && box.minX <= 0.0 && box.maxX >= 1.0 && box.minZ <= 0.0 && box.maxZ >= 1.0;
    }

    public static int c(double d2) {
        return MathHelper.floor(d2 + 0.25);
    }

    private int Xu() {
        return com.blacklist.loader.features.automation.a.c(this.gw.player.getY());
    }

    private BlockPos R() {
        return new BlockPos(this.gw.player.getBlockX(), this.Xu(), this.gw.player.getBlockZ());
    }

    private boolean J(BlockPos blockPos) {
        if (!(this.aH == null && this.LA && !this.Ll.contains(blockPos) && ((Boolean)this.Lq.getValue()).booleanValue() && PlacementControl.replaceable((BlockPos)blockPos) && this.gw.world.getFluidState(blockPos).isEmpty())) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            if (direction == Direction.UP || !PlacementControl.usableSupport((BlockPos)blockPos.offset(direction))) continue;
            return true;
        }
        return false;
    }

    public boolean X(int n2, int n3, int n4) {
        BlockPos blockPos = new BlockPos(n2, n3, n4);
        if (!this.gw.world.isChunkLoaded(blockPos)) {
            return false;
        }
        BlockPos blockPos3 = blockPos.down();
        return this.i(blockPos) && this.i(blockPos.up()) && (this.h(blockPos3) || this.J(blockPos3) && this.j() >= 0);
    }

    private void P(z.u u2) {
        Object object;
        BlockPos blockPos;
        if (this.gt >= this.gz.size()) {
            this.X3();
            return;
        }
        Vec3d vec3d = this.gw.player.getEntityPos();
        int n2 = this.E(vec3d, u2.a());
        while (this.gt < n2 && this.W(vec3d, this.gt, n2)) {
            ++this.gt;
        }
        boolean bl = n2 > this.gt;
        com.blacklist.loader.features.automation.r.f f2 = this.gz.get(this.gt);
        Vec3d vec3d2 = this.k(this.gt, vec3d.y);
        boolean bl2 = this.gt == this.gz.size() - 1;
        double d2 = this.gz == this.Rk ? this.Rr : 0.245;
        double d3 = vec3d.squaredDistanceTo(vec3d2);
        double d4 = bl2 ? d2 * d2 : (bl ? 0.49 : 0.12);
        if (d3 < d4) {
            ++this.gt;
            if (this.gt >= this.gz.size()) {
                this.X3();
                this.S("Arrived; looking for the next block");
                return;
            }
            f2 = this.gz.get(this.gt);
            vec3d2 = this.k(this.gt, vec3d.y);
            boolean bl3 = bl2 = this.gt == this.gz.size() - 1;
        }
        if ((blockPos = new BlockPos(f2.h(), u2.a() - 1, f2.p())).equals(this.g5) && this.gw.player.age < this.L8) {
            this.S("Waiting for the placed block to land");
            return;
        }
        if (!this.h(blockPos)) {
            if (!this.g(blockPos)) {
                this.Ll.add(blockPos.toImmutable());
                this.d("could not bridge the gap at " + blockPos.toShortString());
            }
            return;
        }
        double d5 = Math.sqrt(vec3d.squaredDistanceTo(vec3d2));
        for (int i2 = this.gt + 1; i2 < this.gz.size(); ++i2) {
            object = this.gz.get(i2 - 1);
            com.blacklist.loader.features.automation.r.f f3 = this.gz.get(i2);
            d5 += Math.hypot(f3.h() - ((com.blacklist.loader.features.automation.r.f)object).h(), f3.p() - ((com.blacklist.loader.features.automation.r.f)object).p());
        }
        Vec3d vec3d3 = (bl && n2 < this.gz.size() ? this.k(n2, vec3d.y) : vec3d2).subtract(vec3d).multiply(1.0, 0.0, 1.0);
        object = this.gw.player.getVelocity();
        double d6 = vec3d3.lengthSquared() < 1.0E-6 ? 0.0 : ((Vec3d)object).multiply(1.0, 0.0, 1.0).dotProduct(vec3d3.normalize());
        com.blacklist.loader.features.automation.r.f f4 = this.gz.get(this.gz.size() - 1);
        this.C = d5 < 0.9 && com.blacklist.loader.features.automation.y.p(f4.h(), u2.a(), f4.p());
        boolean bl4 = this.J.walk(this.C ? d5 : d5 - 0.1, d6, InteractionController.canAim((Module)this.P));
        this.LZ = bl4 ? vec3d3 : Vec3d.ZERO;
        boolean bl5 = this.RE = bl4 && (Boolean)this.a5.getValue() != false && !this.C && d5 > 4.0 && this.gw.player.getHungerManager().getFoodLevel() > 6;
        if (this.Lg != null && !this.g3 && this.gw.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(this.Lg)) <= 64.0 && (d5 < 1.5 || com.blacklist.loader.features.automation.a.c(vec3d3, Vec3d.ofCenter(this.Lg).subtract(vec3d)))) {
            this.aimAt(Vec3d.ofCenter(this.Lg), 12.0f);
        } else {
            double d7 = this.gw.player.getEyeY() - (this.gz == this.Rk ? this.gA : 0.6) + 0.12 * Math.sin((double)this.gw.player.age * 0.09 + this.L9);
            ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(this.gz.size() - this.gt);
            for (int i3 = this.gt; i3 < this.gz.size(); ++i3) {
                arrayList.add(new Vec3d((double)this.gz.get(i3).h() + 0.5, d7, (double)this.gz.get(i3).p() + 0.5));
            }
            this.aimAt(com.blacklist.loader.features.automation.y.Z(new Vec3d(vec3d.x, d7, vec3d.z), arrayList, 3.0), 12.0f);
        }
        this.p(bl4);
        this.S("Walking to " + (this.Lg == null ? "the next block" : this.Lg.toShortString()));
    }

    private int E(Vec3d vec3d, int n2) {
        com.blacklist.loader.features.automation.r.f f2;
        if (Math.abs(vec3d.y - (double)n2) > 0.6 && this.Xu() != n2) {
            return this.gt;
        }
        int n3 = this.gt;
        int n4 = this.gt + 1;
        while (n4 < Math.min(this.gz.size(), this.gt + 1 + 8) && com.blacklist.loader.features.automation.y.s(this.gw.world, vec3d, (double)(f2 = this.gz.get(n4)).h() + 0.5, (double)f2.p() + 0.5, n2)) {
            n3 = n4++;
        }
        return n3;
    }

    private boolean W(Vec3d vec3d, int n2, int n3) {
        com.blacklist.loader.features.automation.r.f f2 = this.gz.get(n2);
        com.blacklist.loader.features.automation.r.f f3 = this.gz.get(n3);
        return Math.hypot((double)f3.h() + 0.5 - vec3d.x, (double)f3.p() + 0.5 - vec3d.z) <= Math.hypot(f3.h() - f2.h(), f3.p() - f2.p()) + 0.05;
    }

    private void p(boolean bl) {
        Vec3d vec3d = this.gw.player.getEntityPos();
        this.Rg = bl && this.ar != null && vec3d.squaredDistanceTo(this.ar) < 1.0E-4 ? ++this.Rg : 0;
        this.ar = vec3d;
        if (this.Rg > 40) {
            this.d("movement blocked");
        }
    }

    private void d(String string) {
        if (++this.g4 >= 3 && this.Lg != null) {
            this.v(this.Lg, string);
        }
        BlacklistLog.debug((String)this.o(), (String)"Replanning route: {}", (Object[])new Object[]{string});
        this.gz = List.of();
        this.gt = 0;
        this.Rg = 0;
        this.am = -1000000000;
    }

    private boolean g(BlockPos blockPos) {
        int n2 = this.j();
        if (n2 < 0 || !((Boolean)this.Lq.getValue()).booleanValue()) {
            return false;
        }
        this.C = true;
        if (this.v("bridge a gap")) {
            return true;
        }
        if (!this.J(n2)) {
            this.S("Taking out " + this.gw.player.getInventory().getStack(n2).getName().getString() + " to bridge a gap");
            return true;
        }
        Item item2 = this.gw.player.getInventory().getStack(n2).getItem();
        BlockPos blockPos3 = blockPos.toImmutable();
        if (this.g_.getOrDefault(blockPos3, 0) >= 3) {
            return false;
        }
        if (this.gw.player.age < this.x) {
            this.S("Steadying before the next block");
            return true;
        }
        boolean bl2 = PlacementControl.requestPlace((Module)this.P, (BlockPos)blockPos3, (Item)item2, (double)this.a(), (boolean)true, (boolean)true, () -> PlacementControl.replaceable((BlockPos)blockPos3) && !this.XZ(), () -> this.a(blockPos3, item2, true), bl -> {
            this.U(blockPos3);
            BlacklistLog.debug((String)this.o(), (String)"Bridge block at {} {}", (Object[])new Object[]{blockPos3.toShortString(), bl != false ? "placed" : "rejected"});
        });
        this.S(bl2 ? "Bridging a gap at " + blockPos3.toShortString() : "Cannot reach the gap at " + blockPos3.toShortString());
        return bl2;
    }

    private void Z(z.u u2) {
        if (!this.gq && this.b() >= 0) {
            this.gq = true;
            if (((Boolean)this.gP.getValue()).booleanValue()) {
                BlacklistLog.info((String)this.o(), (String)"Layer {}: drill faces done, sweeping leftovers", (Object[])new Object[]{this.gK + 1});
                this.ab = -1000000000;
                return;
            }
        }
        int n2 = 0;
        for (BlockPos blockPos : this.j) {
            if (!NativeMining.breakable((BlockPos)blockPos)) continue;
            ++n2;
        }
        BlacklistLog.info((String)this.o(), (String)"Layer {} of {} done; {} blocks left (held back fluid, unreachable, set aside or not swept)", (Object[])new Object[]{this.gK + 1, this.H.s(), n2});
        ++this.gK;
        this.gq = this.b() < 0;
        this.g9 = false;
        this.RB = -1;
        this.Ln = null;
        this.j.clear();
        this.at.clear();
        this.ab = -1000000000;
        this.Lg = null;
        this.gi = null;
        this.X3();
        if (this.gK >= this.H.s()) {
            this.gK = this.H.s() - 1;
            if (((Boolean)this.R3.getValue()).booleanValue()) {
                this.g3 = true;
                this.S("Picking up drops");
                BlacklistLog.info((String)this.o(), (String)"Picking up drops in the area", (Object[])new Object[0]);
            } else {
                this.u();
            }
        } else {
            this.S("Moving down to layer " + (this.gK + 1));
        }
    }

    private void u() {
        String string;
        Object object;
        int n2;
        int n3;
        int n4;
        int n5;
        if (this.aD) {
            this.aH = null;
            this.H = this.gl;
            this.gn = 0;
            this.B = this.gx;
        } else if (this.aH == null && this.H()) {
            return;
        }
        z.l l5 = this.H.z();
        int n6 = 0;
        if (this.aH != null) {
            n6 = this.n();
        } else {
            for (int i2 = l5.N(); i2 <= this.H.V(this.gn).N(); ++i2) {
                for (n5 = l5.v(); n5 <= l5.Q(); ++n5) {
                    for (n4 = l5.T(); n4 <= l5.H(); ++n4) {
                        if (!NativeMining.breakable((BlockPos)new BlockPos(n5, i2, n4))) continue;
                        ++n6;
                    }
                }
            }
        }
        String string2 = com.blacklist.loader.features.automation.a.M(System.currentTimeMillis() - this.aQ);
        if (this.aH != null) {
            String string3 = this.gy + " mined out in " + string2 + ", " + Math.max(0, this.B - n6) + " blocks mined" + (String)(n6 > 0 ? ", " + n6 + " left standing (next to lava or water, unreachable or put back by the server)" : "");
            this.P(string3 + ".");
            BlacklistLog.info((String)this.o(), (String)"Block set done: {}", (Object[])new Object[]{string3});
            if (((Boolean)this.aP.getValue()).booleanValue()) {
                NotificationManager.getInstance().push("Auto Area Miner", this.gy + " mined out in " + string2 + (String)(n6 > 0 ? ", " + n6 + " left" : ""), NotificationManager.NotifType.SUCCESS, 8000L);
            }
            this.X1();
            return;
        }
        n5 = 0;
        n4 = 0;
        int n7 = 0;
        int n8 = 0;
        Object object2 = null;
        ArrayList<CallSite> arrayList = new ArrayList<CallSite>();
        for (n3 = this.H.V(this.gn).N(); n3 >= l5.N(); --n3) {
            for (n2 = l5.v(); n2 <= l5.Q(); ++n2) {
                for (int i3 = l5.T(); i3 <= l5.H(); ++i3) {
                    String string4;
                    object = new BlockPos(n2, n3, i3);
                    if (!NativeMining.breakable((BlockPos)object)) continue;
                    if (this.F((BlockPos)object)) {
                        ++n5;
                        string4 = "holds back a fluid";
                    } else if (this.a8.contains(object)) {
                        ++n4;
                        string4 = "put back by the server";
                    } else if (this.LE.contains(object)) {
                        ++n7;
                        string4 = "drill would cut outside";
                    } else {
                        ++n8;
                        string4 = "not reached";
                        if (object2 == null) {
                            object2 = object;
                        }
                    }
                    if (arrayList.size() >= 24) continue;
                    arrayList.add((CallSite)((Object)(((Vec3i)object).toShortString() + " " + Registries.BLOCK.getId(this.gw.world.getBlockState((BlockPos)object).getBlock()).getPath() + " (" + string4 + ")")));
                }
            }
        }
        n3 = Math.max(0, this.B - n6);
        int n9 = n2 = this.gn > 0 ? this.b(this.H.V(this.gn).N()) : 0;
        if (n6 == 0) {
            string = "area cleared in " + string2 + (String)(this.B >= 0 ? ", " + n3 + " blocks mined" : "");
        } else {
            object = new ArrayList();
            if (n5 > 0) {
                ((ArrayList)object).add(n5 + " next to lava or water, left so the area does not flood");
            }
            if (n4 > 0) {
                ((ArrayList)object).add(n4 + " the server keeps putting back");
            }
            if (n7 > 0) {
                ((ArrayList)object).add(n7 + " at the edges, where your drill would cut outside the area (add a plain pickaxe to clear them)");
            }
            if (n8 > 0) {
                ((ArrayList)object).add(n8 + " it could not reach or see, the first at " + ((Vec3i)object2).toShortString());
            }
            string = "finished in " + string2 + (String)(this.B >= 0 ? ", " + n3 + " blocks mined" : "") + ", but " + n6 + " blocks are still standing: " + String.join((CharSequence)"; ", (Iterable<? extends CharSequence>)object);
        }
        if (n2 > 0) {
            string = string + ". The " + n2 + " blocks in the layers above where you started were left as they are";
        }
        this.P(string + ".");
        BlacklistLog.info((String)this.o(), (String)"Done: {} (work time {}, the clock the time left estimate runs on)", (Object[])new Object[]{string, com.blacklist.loader.features.automation.a.M(this.LO)});
        if (!arrayList.isEmpty()) {
            BlacklistLog.info((String)this.o(), (String)"Still standing: {}{}", (Object[])new Object[]{String.join((CharSequence)", ", arrayList), n6 > arrayList.size() ? " and more" : ""});
        }
        if (((Boolean)this.aP.getValue()).booleanValue()) {
            NotificationManager.getInstance().push("Auto Area Miner", n6 == 0 ? "Area cleared in " + string2 : "Finished with " + n6 + " blocks still standing", n6 == 0 ? NotificationManager.NotifType.SUCCESS : NotificationManager.NotifType.WARNING, 8000L);
        }
        this.S = true;
        this.X1();
    }

    private boolean H() {
        Object object;
        z.l l5 = this.H.z();
        if (l5.l() > 2000000L) {
            return false;
        }
        HashSet<BlockPos> hashSet = new HashSet<BlockPos>();
        int n2 = 0;
        int n3 = this.H.V(this.gn).N();
        for (int i2 = l5.Y(); i2 >= l5.N(); --i2) {
            for (int i3 = l5.v(); i3 <= l5.Q(); ++i3) {
                for (int i4 = l5.T(); i4 <= l5.H(); ++i4) {
                    object = new BlockPos(i3, i2, i4);
                    if (!NativeMining.breakable((BlockPos)object) || this.F((BlockPos)object) || this.a8.contains(object)) continue;
                    hashSet.add((BlockPos)object);
                    if (i2 <= n3) continue;
                    ++n2;
                }
            }
        }
        if (hashSet.isEmpty() || hashSet.size() > 20000) {
            return false;
        }
        String string = n2 == hashSet.size() ? hashSet.size() + " blocks in the layers above where you started" : (n2 > 0 ? hashSet.size() + " blocks (" + n2 + " of them above where you started)" : hashSet.size() + " blocks");
        this.P("checking the whole area: " + string + " are still standing, so the miner goes back for them.");
        BlacklistLog.info((String)this.o(), (String)"Final check: {} blocks still standing ({} above layer {}); mining them as a block set", (Object[])new Object[]{hashSet.size(), n2, this.gn + 1});
        this.gl = this.H;
        this.gx = this.B < 0 ? -1 : this.B + n2;
        this.aD = true;
        this.aH = hashSet;
        this.gy = "the area's leftovers";
        BlockPos blockPos = this.R();
        int[] nArray = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
        object = new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        for (BlockPos blockPos3 : hashSet) {
            nArray[0] = Math.min(nArray[0], blockPos3.getX());
            nArray[1] = Math.min(nArray[1], blockPos3.getY());
            nArray[2] = Math.min(nArray[2], blockPos3.getZ());
            object[0] = Math.max((int)object[0], blockPos3.getX());
            object[1] = Math.max((int)object[1], blockPos3.getY());
            object[2] = Math.max((int)object[2], blockPos3.getZ());
        }
        this.H = new z(z.l.T(nArray, (int[])object), ((Double)this.LX.getValue()).intValue(), ((Double)this.LG.getValue()).intValue(), blockPos.getX(), blockPos.getZ());
        this.gq = true;
        this.gn = 0;
        this.gK = 0;
        this.j.clear();
        this.at.clear();
        this.ab = -1000000000;
        this.Lg = null;
        this.gi = null;
        this.gf = null;
        this.X3();
        this.g3 = false;
        this.v = 0;
        this.gZ = 0;
        this.R9.clear();
        this.aL.clear();
        this.b.clear();
        this.gg.clear();
        this.g2.clear();
        this.L1 = false;
        this.Lx.h();
        this.gr = -1000000000;
        this.aN = 0;
        this.RY.clear();
        this.LU = this.n();
        this.RQ = this.gw.player.age;
        this.S("Going back for " + hashSet.size() + " blocks");
        return true;
    }

    private String J() {
        return ((String)this.g8.getValue()).trim() + "|" + ((String)this.gD.getValue()).trim() + "|" + ((Double)this.LX.getValue()).intValue();
    }

    private int Xf() {
        z.l l5 = this.H.z();
        if (l5.l() > 200000L) {
            return -2;
        }
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int i2 = l5.Y(); i2 >= l5.N(); --i2) {
            for (int i3 = l5.v(); i3 <= l5.Q(); ++i3) {
                for (int i4 = l5.T(); i4 <= l5.H(); ++i4) {
                    if (!NativeMining.breakable((BlockPos)mutable.set(i3, i2, i4)) || this.F(mutable)) continue;
                    return this.H.Z(i2);
                }
            }
        }
        return -1;
    }

    private int b(int n2) {
        z.l l5 = this.H.z();
        if (l5.l() > 200000L) {
            return 0;
        }
        int n3 = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int i2 = n2 + 1; i2 <= l5.Y(); ++i2) {
            for (int i3 = l5.v(); i3 <= l5.Q(); ++i3) {
                for (int i4 = l5.T(); i4 <= l5.H(); ++i4) {
                    if (!NativeMining.breakable((BlockPos)mutable.set(i3, i2, i4))) continue;
                    ++n3;
                }
            }
        }
        return n3;
    }

    private boolean I(BlockPos blockPos) {
        z.l l5 = this.H.z();
        if (!l5.Y(blockPos.getX(), blockPos.getZ())) {
            return false;
        }
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int i2 = blockPos.getY() + 1; i2 <= l5.Y(); ++i2) {
            if (this.gw.world.getBlockState(mutable.set(blockPos.getX(), i2, blockPos.getZ())).getCollisionShape(this.gw.world, mutable).isEmpty()) continue;
            return false;
        }
        return true;
    }

    private void G() {
        NativeMining.release((Module)this.P);
        z.l l5 = this.H.z();
        int n4 = this.Xu();
        Box box = new Box(l5.v() - 1, n4 - 1, l5.T() - 1, l5.Q() + 2, n4 + 2, l5.H() + 2);
        List<ItemEntity> list = this.gw.world.getEntitiesByClass(ItemEntity.class, box, itemEntity -> itemEntity.isAlive() && !this.R9.contains(itemEntity.getId()));
        if (list.isEmpty() || ++this.gZ > 1200) {
            if (!list.isEmpty()) {
                BlacklistLog.info((String)this.o(), (String)"Left {} drops after {} ticks of picking up", (Object[])new Object[]{list.size(), 1200});
            }
            this.u();
            return;
        }
        Vec3d vec3d = this.gw.player.getEntityPos();
        ItemEntity itemEntity2 = list.stream().min(Comparator.comparingDouble(itemEntity -> itemEntity.getEntityPos().squaredDistanceTo(vec3d))).orElseThrow();
        BlockPos blockPos = BlockPos.ofFloored(itemEntity2.getEntityPos());
        if (blockPos.getX() == this.gw.player.getBlockX() && blockPos.getZ() == this.gw.player.getBlockZ()) {
            this.Q(Vec3d.ofBottomCenter(blockPos));
            if (++this.v > 30) {
                this.R9.add(itemEntity2.getId());
                this.v = 0;
            }
            this.S("Picking up drops (" + list.size() + " left)");
            return;
        }
        this.v = 0;
        if (this.gz.isEmpty() || this.Lg == null || !this.Lg.equals(blockPos)) {
            List<com.blacklist.loader.features.automation.r.f> list2 = this.S(n4, (n2, n3) -> n2 == blockPos.getX() && n3 == blockPos.getZ());
            if (list2 == null || list2.isEmpty()) {
                this.R9.add(itemEntity2.getId());
                this.X3();
                return;
            }
            this.gz = list2;
            this.gt = 0;
            this.Lg = blockPos;
        }
        this.E(n4);
        this.S("Picking up drops (" + list.size() + " left)");
    }

    private BlockPos y(int n2) {
        int[] nArray = this.H.A(0, n2);
        int n3 = (nArray[0] + nArray[1]) / 2;
        z.l l5 = this.H.z();
        int n4 = this.H.J(0, n2) > 0 ? (this.H.X() ? l5.v() : l5.T()) : (this.H.X() ? l5.Q() : l5.H());
        return this.H.X() ? new BlockPos(n4, 0, n3) : new BlockPos(n3, 0, n4);
    }

    private void h(z.u u2) {
        Object object;
        if (this.k() && !this.aZ && this.af.stream().anyMatch(r10 -> r10.J() == f.i.R) && this.F(u2)) {
            return;
        }
        BlockPos blockPos = this.R();
        BlockPos blockPos3 = blockPos.down();
        if (this.Ln == null) {
            object = this.y(this.gK);
            int n2 = blockPos.getY();
            List<com.blacklist.loader.features.automation.r.f> list = this.S(n2, (arg_0, arg_1) -> this.U((BlockPos)object, n2, u2, arg_0, arg_1));
            if (list == null) {
                list = this.S(n2, (n3, n4) -> this.H.z().Y(n3, n4) && this.w(new BlockPos(n3, n2 - 1, n4), u2));
            }
            if (list == null) {
                this.s("there is no safe place to dig down into layer " + (this.gK + 1) + "; stand on top of the area");
                return;
            }
            com.blacklist.loader.features.automation.r.f f2 = list.isEmpty() ? new com.blacklist.loader.features.automation.r.f(blockPos.getX(), blockPos.getZ()) : list.getLast();
            this.Ln = new BlockPos(f2.h(), n2, f2.p());
            this.gz = list;
            this.gt = 0;
            this.Lg = null;
            BlacklistLog.debug((String)this.o(), (String)"Digging down to layer {} at {}", (Object[])new Object[]{this.gK + 1, this.Ln.toShortString()});
        }
        if (blockPos.getX() != this.Ln.getX() || blockPos.getZ() != this.Ln.getZ()) {
            if (this.gz.isEmpty()) {
                this.Ln = null;
                this.X3();
                return;
            }
            this.E(blockPos.getY());
            return;
        }
        this.X3();
        if (!this.w(blockPos3, u2)) {
            this.Ln = null;
            this.S("Looking for a safe place to dig down");
            return;
        }
        object = Vec3d.ofBottomCenter(blockPos);
        if (this.gw.player.getEntityPos().multiply(1.0, 0.0, 1.0).squaredDistanceTo(((Vec3d)object).multiply(1.0, 0.0, 1.0)) > 0.03) {
            this.Q((Vec3d)object);
            this.S("Lining up to dig down");
            return;
        }
        if (!NativeMining.breakable((BlockPos)blockPos3)) {
            this.S("Waiting to drop into layer " + (this.gK + 1));
            return;
        }
        this.n(blockPos3);
        this.L1 = false;
        this.u(blockPos3, false, "Digging down to layer " + (this.gK + 1));
        this.Ln = blockPos.down();
    }

    private void E(int n2) {
        z.u u2 = new z.u(this.gK, n2, n2);
        this.P(u2);
    }

    private boolean w(BlockPos blockPos, z.u u2) {
        Object object;
        if (!this.H.z().R(blockPos.getX(), blockPos.getY(), blockPos.getZ()) || !this.gw.world.isChunkLoaded(blockPos) || this.t(blockPos)) {
            return false;
        }
        if (this.r() && this.XG() && NativeMining.breakable((BlockPos)blockPos) && !this.o(blockPos, Direction.UP)) {
            return false;
        }
        if (!NativeMining.breakable((BlockPos)blockPos) && !this.gw.world.getBlockState(blockPos).getCollisionShape(this.gw.world, blockPos).isEmpty()) {
            return false;
        }
        Direction[] DirectionArray = Direction.values();
        int n2 = DirectionArray.length;
        for (int i2 = 0; i2 < n2; ++i2) {
            object = DirectionArray[i2];
            if (object == Direction.UP || this.gw.world.getFluidState(blockPos.offset((Direction)object)).isEmpty()) continue;
            return false;
        }
        int n3 = blockPos.getY() + 1;
        for (n2 = blockPos.getY() - 1; n2 >= blockPos.getY() - 3 - 1; --n2) {
            BlockPos blockPos3 = new BlockPos(blockPos.getX(), n2, blockPos.getZ());
            if (!this.gw.world.getFluidState(blockPos3).isEmpty()) {
                return false;
            }
            object = this.gw.world.getBlockState(blockPos3);
            if (((AbstractBlock.AbstractBlockState)object).getCollisionShape(this.gw.world, blockPos3).isEmpty()) continue;
            return n2 + 1 >= u2.a() && com.blacklist.loader.features.automation.z.M(n3, n2, 3) && !((AbstractBlock.AbstractBlockState)object).isOf(Blocks.MAGMA_BLOCK);
        }
        return false;
    }

    private void Q(Vec3d vec3d) {
        Vec3d vec3d2 = this.gw.player.getEntityPos();
        Vec3d vec3d3 = vec3d.subtract(vec3d2).multiply(1.0, 0.0, 1.0);
        double d2 = vec3d3.length();
        double d3 = d2 < 1.0E-6 ? 0.0 : this.gw.player.getVelocity().multiply(1.0, 0.0, 1.0).dotProduct(vec3d3.normalize());
        this.C = true;
        boolean bl = this.J.walk(d2, d3, InteractionController.canAim((Module)this.P));
        this.LZ = bl ? vec3d3 : Vec3d.ZERO;
    }

    private void v(z.u u2) {
        BlockPos blockPos = this.R();
        if (!((Boolean)this.Lq.getValue()).booleanValue()) {
            this.s("you are below layer " + (this.gK + 1) + "; turn on Place Blocks to pillar up, or climb back up");
            return;
        }
        if (this.j() < 0) {
            this.s("you are below layer " + (this.gK + 1) + " and there is no solid block in your hotbar to pillar up with");
            return;
        }
        BlockPos blockPos3 = blockPos.up(2);
        if (!this.i(blockPos3)) {
            if (this.H.z().R(blockPos3.getX(), blockPos3.getY(), blockPos3.getZ()) && NativeMining.breakable((BlockPos)blockPos3) && !this.F(blockPos3)) {
                this.n(blockPos3);
                this.L1 = false;
                this.u(blockPos3, false, "Clearing headroom to pillar up");
            } else {
                this.s("there is no room to pillar up back to layer " + (this.gK + 1));
            }
            return;
        }
        Vec3d vec3d = Vec3d.ofBottomCenter(blockPos);
        if (this.gw.player.getEntityPos().multiply(1.0, 0.0, 1.0).squaredDistanceTo(vec3d.multiply(1.0, 0.0, 1.0)) > 0.03) {
            this.Q(vec3d);
            this.S("Lining up to pillar up");
            return;
        }
        NativeMining.release((Module)this.P);
        if (this.v("pillar up")) {
            return;
        }
        if (!this.J(this.j())) {
            this.S("Taking out a block to pillar up");
            return;
        }
        if (this.gw.player.getPitch() < 84.0f || this.P() > 1.5f) {
            this.U();
            this.S("Looking down to pillar up");
            return;
        }
        if (this.gw.player.age < this.x) {
            this.U();
            this.S("Steadying before the next block");
            return;
        }
        this.g = 86.0f + (float)this.an.nextDouble() * 3.0f;
        this.LY = blockPos.toImmutable();
        this.aB = this.gw.player.age;
        this.L_ = false;
        this.RO = true;
        this.S("Pillaring up to layer " + (this.gK + 1));
    }

    private void X() {
        this.U();
        this.C = false;
        int n2 = this.j();
        if (!this.L_ && n2 >= 0 && !this.gw.player.isOnGround() && this.gw.player.getY() >= (double)this.LY.getY() + 1.05 && this.gw.player.age >= this.x && PlacementControl.replaceable((BlockPos)this.LY)) {
            Item item2 = this.gw.player.getInventory().getStack(n2).getItem();
            BlockPos blockPos = this.LY;
            PlacementControl.requestPlace((Module)this.P, (BlockPos)blockPos, (Item)item2, (double)this.a(), (boolean)true, (boolean)true, () -> PlacementControl.replaceable((BlockPos)blockPos) && this.gw.player.getY() >= (double)(blockPos.getY() + 1), () -> ((CombatLocalPlayerAccessor)this.gw.player).blacklistYLast() >= (double)blockPos.getY() + 1.02 && this.P() <= 1.5f, bl -> {
                this.U(blockPos);
                if (bl.booleanValue()) {
                    this.L_ = true;
                }
            });
        }
        if (this.gw.player.isOnGround() && this.gw.player.age - this.aB > 2) {
            boolean bl2;
            boolean bl3 = bl2 = this.Xu() > this.LY.getY();
            if (!bl2 && ++this.t >= 5) {
                this.LY = null;
                this.s("pillaring up failed five times");
                return;
            }
            if (bl2) {
                this.t = 0;
            }
            this.LY = null;
            return;
        }
        if (this.gw.player.age - this.aB > 30) {
            this.LY = null;
            ++this.t;
        }
    }

    private void U() {
        if (!InteractionController.canAim((Module)this.P)) {
            return;
        }
        float[] fArray = this.J.turn(this.gw.player.getYaw(), this.gw.player.getPitch(), this.gw.player.getYaw(), this.g, this.gw.player.getPitch() >= this.g - 1.5f, true);
        RotationController.request((Module)this.P, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray[0], (float)fArray[1], (double)1.0);
    }

    public boolean aimsAtOpenFaces(BlockPos blockPos) {
        if (this.k()) {
            return true;
        }
        if (this.H == null || this.gK >= this.H.s() || this.gq || this.b() < 0 || this.r(blockPos)) {
            return true;
        }
        int n2 = this.H.J(blockPos.getX(), blockPos.getZ(), this.gK);
        return !blockPos.equals(this.S(n2, this.H.X() ? blockPos.getX() : blockPos.getZ(), this.H.V(this.gK)));
    }

    public boolean aimsAtFaceCentre(BlockPos blockPos) {
        return blockPos.equals(this.R2);
    }

    public void digFinished(BlockPos blockPos) {
        if (this.H == null || this.gw.player == null) {
            return;
        }
        this.Rh.k(blockPos.asLong());
        if (this.gp.size() < 256) {
            this.gp.put(blockPos.toImmutable(), this.gw.player.age);
        }
    }

    public boolean aimFaceAllowed(BlockPos blockPos, Direction direction) {
        if (this.R2 != null && blockPos.equals(this.R2)) {
            return direction == this.c;
        }
        if (this.H == null || !this.r() || !this.XG()) {
            return true;
        }
        if (this.U(this.gw.world.getBlockState(blockPos), this.b()) != this.b() || this.o(blockPos, direction)) {
            return true;
        }
        this.LE.add(blockPos.toImmutable());
        return false;
    }

    private boolean q(BlockPos blockPos) {
        double d2 = this.a();
        return this.gw.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockPos)) <= d2 * d2;
    }

    private boolean g() {
        for (BlockPos blockPos : this.g1) {
            if (!NativeMining.breakable((BlockPos)blockPos)) continue;
            return false;
        }
        return true;
    }

    public boolean trustsSupport(BlockPos blockPos) {
        if (this.gw.player == null) {
            return true;
        }
        if (blockPos.equals(this.gi) || this.g2.containsKey(blockPos)) {
            return false;
        }
        return this.gw.player.age >= this.aF || !this.g1.contains(blockPos);
    }

    public void aimAt(Vec3d vec3d, float f2) {
        if (!InteractionController.canAim((Module)this.P)) {
            return;
        }
        if (this.gT && this.gi != null && this.gi.equals(this.R2)) {
            vec3d = com.blacklist.loader.features.automation.a.T(this.gw.player.getEyePos(), this.R2, this.c, this.LF, this.d);
        }
        float[] fArray = RotationController.toward((Vec3d)this.gw.player.getEyePos(), (Vec3d)vec3d);
        BlockHitResult blockHitResult = this.gi == null ? null : NativeMining.currentHit((BlockPos)this.gi, (double)this.a());
        boolean bl = blockHitResult != null && (this.R2 == null || !this.gi.equals(this.R2) || blockHitResult.getSide() == this.c);
        float[] fArray2 = this.J.turn(this.gw.player.getYaw(), this.gw.player.getPitch(), fArray[0], fArray[1], bl);
        RotationController.request((Module)this.P, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray2[0], (float)fArray2[1], (double)1.0);
    }

    public void aimPlacement(float f2, float f3) {
        float[] fArray = this.J.turn(this.gw.player.getYaw(), this.gw.player.getPitch(), f2, f3, false, true);
        RotationController.request((Module)this.P, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray[0], (float)fArray[1], (double)1.0);
    }

    public PlayerInput steeringKeys() {
        boolean bl;
        a a2 = this;
        if (!a2.c() || a2.H == null || this.gw.player == null || this.gw.player != a2.Re || this.gw.player.age != a2.W || CameraState.free() || CameraMovement.usesView() || this.gw.currentScreen instanceof HandledScreen || RotationController.hasOwner() && !RotationController.owns((RotationController.Owner)RotationController.Owner.BOT)) {
            return null;
        }
        boolean bl2 = bl = a2.LZ.lengthSquared() > 1.0E-6;
        if (!(bl || a2.RO || a2.C)) {
            return null;
        }
        PlayerInput playerInput = bl ? a2.J.keys(this.gw.player.getYaw(), a2.LZ) : new PlayerInput(false, false, false, false, false, false, false);
        return new PlayerInput(playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), a2.RO, a2.C, a2.RE);
    }

    private void P(String string) {
        if (this.gw != null && this.gw.player != null) {
            this.gw.player.sendMessage(Text.literal("Blacklist Auto Area Miner: " + string), false);
        }
    }

    private void s(String string) {
        BlacklistLog.info((String)this.o(), (String)"Stopped: {}", (Object[])new Object[]{string});
        this.P("stopped, " + string + ".");
        NotificationManager.getInstance().push("Auto Area Miner stopped", string.substring(0, 1).toUpperCase(Locale.ROOT) + string.substring(1), NotificationManager.NotifType.WARNING);
        this.S("Stopped: " + string);
        this.X1();
    }

    public void draw() {
        if (!this.Y()) {
            return;
        }
        if (!this.c() || this.H == null || this.gw.world != this.LK) {
            this.X6();
            return;
        }
        try {
            int n2 = Theme.gradient((double)0.25);
            if (((Boolean)this.R6.getValue()).booleanValue()) {
                z.l l5 = this.H.z();
                GizmoDrawing.box(new Box(l5.v(), l5.N(), l5.T(), l5.Q() + 1, l5.Y() + 1, l5.H() + 1), DrawStyle.filledAndStroked(ColorUtil.alpha((int)n2, (double)0.9), 1.5f, 0)).ignoreOcclusion();
                if (this.gK < this.H.s()) {
                    z.u u2 = this.H.V(this.gK);
                    GizmoDrawing.box(new Box(l5.v(), u2.a(), l5.T(), l5.Q() + 1, u2.N() + 1, l5.H() + 1), DrawStyle.filledAndStroked(ColorUtil.alpha((int)n2, (double)0.5), 1.0f, ColorUtil.alpha((int)n2, (double)0.06)));
                }
                if (this.gi != null) {
                    GizmoDrawing.box(new Box(this.gi).expand(0.01), DrawStyle.filledAndStroked(ColorUtil.alpha((int)(this.L1 ? -14249 : n2), (double)1.0), 2.0f, ColorUtil.alpha((int)(this.L1 ? -14249 : n2), (double)0.18))).ignoreOcclusion();
                }
            }
            if (((Boolean)this.gM.getValue()).booleanValue() && this.gt < this.gz.size()) {
                double d2 = this.gw.player.getY() + 0.05;
                Vec3d vec3d = new Vec3d(this.gw.player.getX(), d2, this.gw.player.getZ());
                for (int i2 = this.gt; i2 < this.gz.size(); ++i2) {
                    com.blacklist.loader.features.automation.r.f f2 = this.gz.get(i2);
                    Vec3d vec3d2 = new Vec3d((double)f2.h() + 0.5, d2, (double)f2.p() + 0.5);
                    GizmoDrawing.line(vec3d, vec3d2, ColorUtil.alpha((int)n2, (double)0.85), 2.0f).ignoreOcclusion();
                    vec3d = vec3d2;
                }
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)this.o(), (String)"Area overlay failed", (Throwable)runtimeException);
        }
    }

    private void X6() {
        if (this.Ra) {
            this.T();
            return;
        }
        if (System.currentTimeMillis() > this.aW) {
            return;
        }
        z.l l5 = this.z();
        if (l5 == null) {
            return;
        }
        try {
            int n2 = Theme.gradient((double)0.25);
            GizmoDrawing.box(new Box(l5.v(), l5.N(), l5.T(), l5.Q() + 1, l5.Y() + 1, l5.H() + 1), DrawStyle.filledAndStroked(ColorUtil.alpha((int)n2, (double)0.95), 2.0f, ColorUtil.alpha((int)n2, (double)0.08))).ignoreOcclusion();
            for (String string : new String[]{(String)this.g8.getValue(), (String)this.gD.getValue()}) {
                int[] nArray = com.blacklist.loader.features.automation.z.K(string);
                if (nArray == null) continue;
                GizmoDrawing.box(new Box(nArray[0], nArray[1], nArray[2], nArray[0] + 1, nArray[1] + 1, nArray[2] + 1).expand(0.02), DrawStyle.filledAndStroked(-1, 2.0f, ColorUtil.alpha((int)n2, (double)0.35))).ignoreOcclusion();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)this.o(), (String)"Area preview failed", (Throwable)runtimeException);
        }
    }

    private void T() {
        try {
            int[] nArray;
            int[] nArray2;
            int n2 = Theme.gradient((double)0.25);
            int[] nArray3 = com.blacklist.loader.features.automation.z.K((String)this.g8.getValue());
            int[] nArray4 = com.blacklist.loader.features.automation.z.K((String)this.gD.getValue());
            if (this.LR == null) {
                nArray2 = null;
            } else {
                int[] nArray5 = new int[3];
                nArray5[0] = this.LR.getX();
                nArray5[1] = this.LR.getY();
                nArray2 = nArray5;
                nArray5[2] = this.LR.getZ();
            }
            int[] nArray6 = nArray2;
            int[] nArray7 = nArray3 != null ? nArray3 : nArray6;
            int[] nArray8 = nArray = nArray4 != null ? nArray4 : nArray6;
            if (nArray7 != null && nArray != null) {
                z.l l5 = z.l.T(nArray7, nArray);
                GizmoDrawing.box(new Box(l5.v(), l5.N(), l5.T(), l5.Q() + 1, l5.Y() + 1, l5.H() + 1), DrawStyle.filledAndStroked(ColorUtil.alpha((int)n2, (double)0.95), 2.0f, ColorUtil.alpha((int)n2, (double)0.08))).ignoreOcclusion();
            }
            for (Object object : (z.l)new int[][]{nArray3, nArray4}) {
                if (object == null) continue;
                GizmoDrawing.box(new Box((double)object[0], (double)object[1], (double)object[2], (double)(object[0] + true), (double)(object[1] + true), (double)(object[2] + true)).expand(0.02), DrawStyle.filledAndStroked(-1, 2.0f, ColorUtil.alpha((int)n2, (double)0.35))).ignoreOcclusion();
            }
            if (this.LR != null) {
                GizmoDrawing.box(new Box(this.LR).expand(0.03), DrawStyle.filledAndStroked(-14249, 2.0f, 872400983)).ignoreOcclusion();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)this.o(), (String)"Corner picking overlay failed", (Throwable)runtimeException);
        }
    }

    private int Xk() {
        z.l l5;
        if (this.aH != null) {
            return this.n();
        }
        z.l l9 = l5 = this.H == null ? this.z() : this.H.z();
        if (l5 == null || l5.l() > 200000L) {
            return -1;
        }
        int n2 = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int n3 = this.H == null ? l5.Y() : this.H.V(this.gn).N();
        for (int i2 = l5.N(); i2 <= n3; ++i2) {
            for (int i3 = l5.v(); i3 <= l5.Q(); ++i3) {
                for (int i4 = l5.T(); i4 <= l5.H(); ++i4) {
                    if (!NativeMining.breakable((BlockPos)mutable.set(i3, i2, i4))) continue;
                    ++n2;
                }
            }
        }
        return n2;
    }

    private String d() {
        StringBuilder stringBuilder = new StringBuilder("Layer ").append(Math.min(this.gK + 1, this.H.s())).append(" of ").append(this.H.s());
        if (this.B > 0 && this.LU >= 0) {
            stringBuilder.append(", ").append(this.K()).append("% done");
        }
        stringBuilder.append(", ").append(com.blacklist.loader.features.automation.a.M(System.currentTimeMillis() - this.aQ));
        String string = this.Q();
        if (!string.isEmpty()) {
            stringBuilder.append(", ").append(string);
        }
        return stringBuilder.toString();
    }

    private int K() {
        if (this.B <= 0 || this.LU < 0) {
            return 0;
        }
        return Math.clamp(Math.round(100.0 * (double)(this.B - this.LU) / (double)this.B), 0, 100);
    }

    public static String M(long l5) {
        return BotPanel.duration((long)l5);
    }

    public BotPanel.HudCard hudCard() {
        if (!this.Y()) {
            return null;
        }
        if (((Boolean)this.h.getValue()).booleanValue() && this.c() && this.H != null && this.gw.world == this.LK) {
            boolean bl = this.B > 0 && this.LU >= 0;
            String string = this.XT();
            String string2 = this.Q();
            return new BotPanel.HudCard("Layer " + Math.min(this.gK + 1, this.H.s()) + " of " + this.H.s() + (String)(string2.isEmpty() ? "" : ", " + string2), (String)(bl ? this.K() + "%" : ""), string == null || string.isBlank() ? "Starting" : string, com.blacklist.loader.features.automation.a.M(System.currentTimeMillis() - this.aQ), bl ? Math.clamp((double)(this.B - this.LU) / (double)this.B, 0.0, 1.0) : -1.0);
        }
        if (!this.Ra) {
            return null;
        }
        z.l l5 = this.z();
        int n2 = (this.ga[0] ? 1 : 0) + (this.ga[1] ? 1 : 0);
        Freecam freecam = this.C();
        double d2 = freecam == null ? 0.0 : freecam.guidedSpeed();
        return new BotPanel.HudCard(l5 == null ? "Choose the area" : l5.u(), n2 + " of 2", n2 == 2 ? "Esc to finish, scroll changes camera speed" : "Left click corner 1, right click corner 2", (String)(d2 > 0.0 ? Math.round(d2) + " b/s" : ""), (double)n2 / 2.0);
    }

    public int layerIndex() {
        return this.gK;
    }

    public String phaseName() {
        return this.LT.name();
    }

    private /* synthetic */ boolean U(BlockPos blockPos, int n2, z.u u2, int n3, int n4) {
        return n3 == blockPos.getX() && n4 == blockPos.getZ() && this.w(new BlockPos(n3, n2 - 1, n4), u2);
    }

    private static /* synthetic */ double T(Vec3d vec3d, BlockPos blockPos) {
        return vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos));
    }

    private static /* synthetic */ boolean s(int n2, int n3, int n4, int n5) {
        return n4 == n2 && n5 == n3;
    }

    private static enum r {

        k,
        y,
        v;

    }
}

