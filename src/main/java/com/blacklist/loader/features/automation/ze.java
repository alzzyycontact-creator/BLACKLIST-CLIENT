/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.AreaMiner
 *  com.blacklist.bot.AutoBuilder
 *  com.blacklist.bot.BotPanel
 *  com.blacklist.bot.BotPanel$Command
 *  com.blacklist.bot.BotPanel$Group
 *  com.blacklist.bot.BotPanel$HudCard
 *  com.blacklist.bot.BotPanel$Setup
 *  com.blacklist.bot.BotPanel$Status
 *  com.blacklist.bot.Schematic
 *  com.blacklist.bot.Schematic$Mirror
 *  com.blacklist.bot.Schematic$Placement
 *  com.blacklist.control.CameraMovement
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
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
 *  com.blacklist.loader.BuildRun
 *  com.blacklist.loader.BuildRun$Settings
 *  com.blacklist.mixin.CombatLocalPlayerAccessor
 *  com.blacklist.mixin.bot.BotPredictionAccessor
 *  com.blacklist.mixin.rig.ClientWorldAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.render.StaffList
 *  com.blacklist.module.modules.render.StaffList$Staff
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
import com.blacklist.bot.AutoBuilder;
import com.blacklist.bot.BotPanel;
import com.blacklist.bot.Schematic;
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
import com.blacklist.loader.BuildRun;
import com.blacklist.loader.features.automation.b;
import com.blacklist.loader.features.automation.g;
import com.blacklist.loader.features.automation.k;
import com.blacklist.loader.features.automation.m;
import com.blacklist.loader.features.automation.q;
import com.blacklist.loader.features.automation.t;
import com.blacklist.loader.features.automation.y;
import com.blacklist.loader.features.automation.z;
import com.blacklist.loader.features.automation.z6;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.mixin.bot.BotPredictionAccessor;
import com.blacklist.mixin.rig.ClientWorldAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.StaffList;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import java.io.IOException;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.Util;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.state.property.Properties;
import net.minecraft.block.enums.ChestType;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.block.BarrelBlock;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.EntityPose;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.registry.Registries;
import net.minecraft.screen.CrafterScreenHandler;
import net.minecraft.block.CrafterBlock;
import net.minecraft.client.gui.screen.ingame.CrafterScreen;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.DataComponentTypes;

public final class ze
implements BuildRun {
    public static final int jx = 4096;
    public static final int rs = 2048;
    public static final int Uh = 24;
    public static final int jB = 12;
    public static final double XX = 0.3;
    private static final int rG = 600;
    public static final int rD = 3;
    public static final int XD = 40;
    public static final int zD = 40;
    public static final int jc = 400;
    public static final int Ux = 3;
    public static final int rQ = 2400;
    public static final int zp = 20;
    public static final int zP = 8;
    public static final int zM = 1200;
    public static final long jQ = 300000L;
    public static final int XU = 3;
    public static final long U7 = 5000L;
    public static final long XI = 10000L;
    public static final long Xv = 120000L;
    public static final int K = 3;
    public static final long rm = 3000L;
    private static final int jv = 0;
    private static final int R = 1;
    private static final int Xi = 2;
    private static final int XE = 3;
    public static final int j = 16000;
    public static final int ze = 4;
    public static final double zV = 32.0;
    public static final int Z = -1000000000;
    public static final int jn = 10;
    public static final int jp = 200000;
    public static final float j5 = 2.0f;
    public static final int j3 = 100;
    public static final int jq = 6;
    public static final int jT = 900;
    public static final int c = 60;
    public static final int iV = 400;
    public static final int Xf = 32;
    public static final int je = 80;
    public static final int rX = 60;
    public static final int rM = 300;
    public static final int zS = 120;
    public static final int z = 200;
    public static final int jK = 27;
    public static final int ji = 4;
    public static final int jk = 16;
    public static final int z5 = 2;
    public static final int j6 = 40;
    public static final int zI = 10;
    public static final double j2 = 35.0;
    public static final int n = 8;
    public static final int r0 = 600;
    public static final int Ub = 3;
    public static final float Xm = 1.6f;
    public static final float XH = 6.0f;
    public static final float rJ = 26.0f;
    public static final int Xc = 600;
    public static final int bV = 80;
    public static final int Xe = 200;
    public static final int rb = 24;
    public static final int zA = 3;
    public static final int rL = 80;
    public static final int rE = 160;
    public static final int ry = 3;
    public static final int jP = 120;
    public static final double U0 = 0.66;
    public static final double X2 = 0.54;
    public static final double zy = 0.08;
    public static final double ri = 0.25;
    public static final int rW = 64;
    public static final int Xh = 3;
    public static final int j0 = 3;
    public static final int rk = 120;
    public static final int XY = 2;
    public static final int X_ = 1200;
    public static final int A = 200;
    public static final int zR = 400;
    public static final int Y = 400;
    public static final int rn = 2;
    public static final int Us = 2;
    public static final int Ut = 400;
    public static final int X4 = 3;
    public static final double g = 0.6;
    private StringSetting jU;
    private StringSetting rC;
    private ModeSetting rf;
    private ModeSetting qV;
    private BooleanSetting r6;
    private BooleanSetting wV;
    private BooleanSetting Uw;
    private BooleanSetting jH;
    private NumberSetting XQ;
    private NumberSetting ra;
    private BooleanSetting e;
    private BooleanSetting j8;
    private BooleanSetting D;
    private NumberSetting Xn;
    private BooleanSetting jo;
    private BooleanSetting Uo;
    private BooleanSetting jX;
    private BooleanSetting jS;
    private BooleanSetting rt;
    private NumberSetting G;
    private ModeSetting r1;
    private StringSetting N;
    private BooleanSetting V;
    private BooleanSetting Ue;
    private BooleanSetting Up;
    private KeybindSetting UF;
    private StringSetting z0;
    private NumberSetting Xr;
    private BooleanSetting j1;
    private BooleanSetting ja;
    private NumberSetting y;
    private NumberSetting jd;
    private StringSetting j9;
    private BooleanSetting zZ;
    private NumberSetting P;
    private NumberSetting UL;
    private NumberSetting jM;
    private ModeSetting j_;
    private BooleanSetting rZ;
    private BooleanSetting UH;
    private List<StringSetting> jE;
    private static final String I = "No schematic";
    private int zt;
    private final ModeSetting zH = new y();
    private volatile m js;
    private volatile boolean UA;
    private int XF;
    private String aV = "";
    private Schematic U9;
    private String UG;
    private p Un;
    private boolean zg = true;
    private boolean zs;
    private boolean rV;
    private Object C;
    private Object zk;
    private String za;
    private String XP;
    private final TunnelMotion z9 = new TunnelMotion(TunnelMotion.Pace.QUICK);
    private g zL;
    private com.blacklist.loader.features.automation.y jr;
    private final Map<Integer, Integer> Ua = new HashMap<Integer, Integer>();
    private final Map<Integer, Integer> Xq = new HashMap<Integer, Integer>();
    private final Map<Integer, Integer> jb = new HashMap<Integer, Integer>();
    private final Set<Integer> rT = new HashSet<Integer>();
    private final Set<Integer> zY = new HashSet<Integer>();
    private final Map<Integer, String> jY = new HashMap<Integer, String>();
    private final Map<Item, Integer> UJ = new LinkedHashMap<Item, Integer>();
    private b.j XA;
    private b.j Xl;
    private int XG = -1000000000;
    private i f = com.blacklist.loader.features.automation.ze.i.x;
    private BlockState Xj;
    private final Map<Integer, i> XT = new HashMap<Integer, i>();
    private final Set<Integer> zQ = new HashSet<Integer>();
    private Integer zo;
    private int r5;
    private int B = -1000000000;
    private int W = -1000000000;
    private int rl;
    private int Xu;
    private final Map<Integer, BlockState> Xo = new HashMap<Integer, BlockState>();
    private b.l jZ;
    private s rU;
    private final List<BlockPos> Uc = new ArrayList<BlockPos>();
    private final Set<Long> rP = new HashSet<Long>();
    private int jh;
    private int UD;
    private int X0;
    private int z1;
    private b.p rj;
    private t rF;
    private final List<BlockPos> X9 = new ArrayList<BlockPos>();
    private final Set<Long> rg = new HashSet<Long>();
    private final Map<Integer, Integer> v = new HashMap<Integer, Integer>();
    private int zX;
    private int zz;
    private int UX = -1000000000;
    private int UN;
    private int Uq;
    private int US;
    private final Set<Long> Xy = new HashSet<Long>();
    private BlockPos O;
    private int jF;
    private int H;
    private final Map<Integer, Integer> U5 = new HashMap<Integer, Integer>();
    private final Set<Integer> r4 = new HashSet<Integer>();
    private int sV;
    private long XV = Long.MIN_VALUE;
    private long X = Long.MIN_VALUE;
    private boolean Um;
    private int rH;
    private int rc;
    private final List<BlockPos> XC = new ArrayList<BlockPos>();
    private final Set<Long> jJ = new HashSet<Long>();
    private boolean r_;
    private int UU;
    private int Ug = -1000000000;
    private final SplittableRandom rp = new SplittableRandom();
    private int UT;
    private int zv = -1000000000;
    private int X8 = -1000000000;
    private double jA = 0.6;
    private double jN;
    private boolean r8;
    private boolean Uu;
    private float z6 = Float.NaN;
    private float jO;
    private float U;
    private int zi;
    private int X5;
    private int UP;
    private final List<BlockPos> zb = new ArrayList<BlockPos>();
    private boolean UV;
    private final Set<BlockPos> Xg = new HashSet<BlockPos>();
    private final Set<Integer> jf = new HashSet<Integer>();
    private List<b.g> z3;
    private final Set<Integer> XW = new HashSet<Integer>();
    private final Set<Integer> m = new HashSet<Integer>();
    private b.g UC;
    private b.g zh;
    private b.l zB;
    private final List<BlockPos> rN = new ArrayList<BlockPos>();
    private int zK;
    private int F;
    private int Xs = -1;
    private BlockPos S;
    private int Uf;
    private int ru = -1000000000;
    private int ju;
    private int zG;
    private int jG;
    private int zU;
    private Direction rO;
    private BlockPos Uj;
    private int XL;
    private final List<List<b.j>> L = new ArrayList<List<b.j>>();
    private int Uy;
    private int Ud;
    private w jV;
    private f zx;
    private final Map<f, Map<Item, Integer>> U6 = new HashMap<f, Map<Item, Integer>>();
    private final Map<f, j> Ui = new HashMap<f, j>();
    private final Map<Item, Integer> UB = new HashMap<Item, Integer>();
    private final Map<Item, Integer> XO = new LinkedHashMap<Item, Integer>();
    private final Set<Item> jg = new HashSet<Item>();
    private Item M;
    private final Set<Integer> re = new HashSet<Integer>();
    private int zl;
    private int zc;
    private int zN;
    private int p;
    private int u = -1000000000;
    private int j7 = Integer.MAX_VALUE;
    private int E;
    private int zO = -1;
    private int zf;
    private int jC = Integer.MIN_VALUE;
    private int XB = -1;
    private int UE;
    private boolean rr;
    private boolean rR;
    private boolean XZ;
    private String zn;
    private final com.blacklist.loader.features.automation.t zj = new com.blacklist.loader.features.automation.t("Auto Builder");
    private Item X6;
    private long Xp;
    private int UK;
    private int zE;
    private boolean rA;
    private final Set<Item> Ur = new HashSet<Item>();
    public static final long jL = 10000L;
    public static final long oV = 2000L;
    private boolean rx;
    private boolean zJ;
    private boolean r;
    private long lV;
    private long rz;
    private l UM;
    private final List<f> d = new ArrayList<f>();
    private final Map<f, Map<Item, Integer>> XN = new HashMap<f, Map<Item, Integer>>();
    private final Map<f, Integer> UO = new HashMap<f, Integer>();
    private final Set<f> zF = new HashSet<f>();
    private final Set<f> jy = new HashSet<f>();
    private final Set<f> XR = new HashSet<f>();
    private final Map<Item, Integer> rq = new LinkedHashMap<Item, Integer>();
    private final Map<Item, Integer> U4 = new LinkedHashMap<Item, Integer>();
    private final Map<Item, Integer> j4 = new LinkedHashMap<Item, Integer>();
    private final Map<Item, Integer> jI = new LinkedHashMap<Item, Integer>();
    private final Map<Item, Long> r2 = new LinkedHashMap<Item, Long>();
    private int Ul;
    private boolean k;
    private final List<Integer> Xw = new ArrayList<Integer>();
    private final Set<Integer> zw = new HashSet<Integer>();
    private BitSet jw;
    private int[] zm;
    private p jj;
    private String X3;
    private int U8 = -1000000000;
    private final ArrayDeque<Integer> r9 = new ArrayDeque();
    private int zq = 0;
    private int zT;
    private int jl;
    private ServerInfo Xx;
    private long U_;
    private long rh;
    private long Uv;
    private long X7;
    private boolean UW;
    private boolean rw;
    private BlockHitResult Xt;
    private int UY;
    private int zd = -1000000000;
    private int x = -1;
    private int Uk;
    private int zC = -1000000000;
    private int T = -1000000000;
    private int UQ;
    private int zr;
    private int XK = -1000000000;
    private int jR;
    private int z7;
    private final b.c ro = new b.c();
    private BlockPos jW;
    private final Map<Integer, Integer> UI = new HashMap<Integer, Integer>();
    private List<b.j> jD = List.of();
    private BlockPos Xa;
    private long zu;
    private int Xz;
    private String rI = "";
    private Vec3d XS = Vec3d.ZERO;
    private boolean z2;
    private boolean Uz;
    private boolean r3;
    private int U2 = Integer.MIN_VALUE;
    private AutoBuilder tV;
    private MinecraftClient rB = MinecraftClient.getInstance();
    private String U3 = "";
    private String X1;
    private Item UZ;
    private String rK = "";
    private boolean rd;
    private final Map<Item, String> z_ = new LinkedHashMap<Item, String>();
    private a Xb;
    private BlockPos z8;
    private Item jm;
    private int rS;
    private int J;
    private boolean Xd;
    private boolean h;
    private int zW;
    private Item Xk;
    private final Map<Item, Integer> jz = new LinkedHashMap<Item, Integer>();
    private final Set<Integer> jt = new HashSet<Integer>();
    private Map<Item, Integer> XM;
    private int XJ;
    private int rv;
    private int U1;
    private int r7;
    private String z4;
    private int rY = -1;
    private static final Pattern Q = Pattern.compile("(?i)\\.(litematic|schematic|schem)$");

    public static List<f> P(String string) {
        ArrayList<f> arrayList = new ArrayList<f>();
        if (string == null) {
            return arrayList;
        }
        for (String string2 : string.split(",")) {
            String[] stringArray = string2.trim().split(" +");
            if (stringArray.length != 4 || stringArray[0].isEmpty()) continue;
            try {
                f f2 = new f(stringArray[0], Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2]), Integer.parseInt(stringArray[3]));
                if (arrayList.contains(f2)) continue;
                arrayList.add(f2);
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        }
        return arrayList;
    }

    public static String R(List<f> list) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (f f2 : list) {
            arrayList.add(f2.toString());
        }
        return String.join((CharSequence)", ", arrayList);
    }

    public static List<String> f(List<f> list, int n2) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        for (f f2 : list) {
            String string = f2.toString();
            if (string.length() > 128) {
                return null;
            }
            if (stringBuilder.length() > 0 && stringBuilder.length() + 2 + string.length() > 128) {
                arrayList.add(stringBuilder.toString());
                stringBuilder.setLength(0);
            }
            if (stringBuilder.length() > 0) {
                stringBuilder.append(", ");
            }
            stringBuilder.append(string);
        }
        if (stringBuilder.length() > 0) {
            arrayList.add(stringBuilder.toString());
        }
        if (arrayList.size() > n2) {
            return null;
        }
        while (arrayList.size() < n2) {
            arrayList.add("");
        }
        return arrayList;
    }

    public static boolean j(int n2, int n3, int n4) {
        boolean bl;
        boolean bl2 = n2 >= n4;
        boolean bl3 = bl = n3 >= n4;
        if (bl2 != bl) {
            return bl2;
        }
        return bl2 ? n2 < n3 : n2 > n3;
    }

    private MinecraftClient S6() {
        this.rB = MinecraftClient.getInstance();
        return this.rB;
    }

    private boolean Sx() {
        return this.rB != null && this.rB.player != null && this.rB.world != null;
    }

    private boolean S1() {
        return this.tV.ready();
    }

    private String Sd() {
        return this.tV.waitReason();
    }

    private void L(String string) {
        this.tV.status(string);
    }

    private String Sq() {
        return this.tV.getStatus();
    }

    private String SU() {
        return this.tV.getName();
    }

    private boolean SV() {
        return this.tV.isRuntimeActive();
    }

    private boolean Q() {
        return this.tV.isEnabled();
    }

    private void ST() {
        this.tV.disable();
    }

    private boolean Sw() {
        return this.tV.allowsScreenInteractions();
    }

    private void p() {
        this.tV.enable();
    }

    public void attach(AutoBuilder autoBuilder, BuildRun.Settings settings) {
        this.tV = autoBuilder;
        this.rB = MinecraftClient.getInstance();
        this.jU = settings.schematicName();
        this.rC = settings.origin();
        this.rf = settings.rotation();
        this.qV = settings.mirror();
        this.r6 = settings.autoMove();
        this.wV = settings.sprint();
        this.Uw = settings.safeSneak();
        this.jH = settings.refillHotbar();
        this.XQ = settings.reach();
        this.ra = settings.placeDelay();
        this.e = settings.autoEat();
        this.j8 = settings.showPreview();
        this.D = settings.showCorrect();
        this.Xn = settings.previewRange();
        this.jo = settings.showPath();
        this.Uo = settings.statusCard();
        this.jX = settings.notifyWhenDone();
        this.jS = settings.pauseInGui();
        this.rt = settings.pillars();
        this.G = settings.pillarHeight();
        this.r1 = settings.pillarBlock();
        this.Ue = settings.restock();
        this.Up = settings.putBack();
        this.UF = settings.markKey();
        this.z0 = settings.restockMarks();
        this.Xr = settings.restockDistance();
        this.j1 = settings.showRestock();
        this.ja = settings.staffStop();
        this.y = settings.staffRange();
        this.jd = settings.logOffDelay();
        this.j9 = settings.logOffMessage();
        this.zZ = settings.buy();
        this.P = settings.maxPerItem();
        this.UL = settings.maxPerBuy();
        this.jM = settings.maxSpend();
        this.j_ = settings.placementMode();
        this.rZ = settings.followRecording();
        this.UH = settings.relogOnGhosts();
        this.jE = settings.moreMarks();
        this.N = settings.customPillar();
        this.V = settings.stashShulkers();
        this.zL = new g((Module)autoBuilder);
        this.jr = new com.blacklist.loader.features.automation.y((WorldAutomation)autoBuilder, this.z9, this::L);
    }

    public void close() {
        if (this.tV == null) {
            return;
        }
        if (this.rV) {
            BlacklistLog.info((String)this.SU(), (String)"Builder closed after {} blocks; placing, walking, mining, eating and buying released", (Object[])new Object[]{this.UQ});
        }
        PlacementControl.cancel((Module)this.tV);
        NativeMining.release((Module)this.tV);
        InteractionController.cancel((Module)this.tV);
        this.zL.reset();
        this.SA();
    }

    public void turnOff(Runnable runnable) {
        this.za = null;
        runnable.run();
    }

    public List<BotPanel.Command> commands() {
        return List.of(new BotPanel.Command("Schematic", "Next schematic", () -> this.q(1)), new BotPanel.Command("Schematic", "Previous schematic", () -> this.q(-1)), new BotPanel.Command("Schematic", "Reload it", this::H), new BotPanel.Command("Schematic", "Unload schematic", this::t), new BotPanel.Command("Schematic", "Open the schematics folder", this::M), new BotPanel.Command("Where it goes", "Origin at my feet", this::SI), new BotPanel.Command("Where it goes", "Origin on the block I look at", this::T), new BotPanel.Command("Where it goes", "Turn it 90 degrees", this::F), new BotPanel.Command("Move it", "East (+X)", () -> this.n(1, 0, 0)), new BotPanel.Command("Move it", "West (-X)", () -> this.n(-1, 0, 0)), new BotPanel.Command("Move it", "Up", () -> this.n(0, 1, 0)), new BotPanel.Command("Move it", "Down", () -> this.n(0, -1, 0)), new BotPanel.Command("Move it", "South (+Z)", () -> this.n(0, 0, 1)), new BotPanel.Command("Move it", "North (-Z)", () -> this.n(0, 0, -1)), new BotPanel.Command("Restock", "Mark the container I look at", this::SM), new BotPanel.Command("Restock", "Clear the restock marks", this::S4), new BotPanel.Command("Restock", "Stock the materials", this::Nk), new BotPanel.Command("Build Recorder", "Start recording", this::Y), new BotPanel.Command("Build Recorder", "Stop and save the recording", this::q), new BotPanel.Command("Build Recorder", "Delete the recording", this::R), new BotPanel.Command("Build", "Use held block for pillars", this::SG), new BotPanel.Command("Build", "List the materials", this::SX), new BotPanel.Command("Build", "Mine it out instead", this::Sb));
    }

    public String summary() {
        String string = ((String)this.jU.getValue()).trim();
        if (string.isEmpty()) {
            return "Put .litematic or .schem files in the schematics folder and press Next schematic.";
        }
        if (this.zs) {
            return "No schematic loaded. Next schematic or Reload it loads " + string + " or another one again.";
        }
        if (this.UA) {
            return "Loading " + string + "...";
        }
        if (this.UG != null) {
            return string + ": " + this.UG + ".";
        }
        if (this.U9 == null) {
            return "Loading " + string + "...";
        }
        String string2 = this.U9.name() + ": " + this.U9.sizeX() + " x " + this.U9.sizeY() + " x " + this.U9.sizeZ() + ", " + this.U9.size() + " blocks";
        Schematic.Placement placement = this.SS();
        if (placement == null) {
            return string2 + ". Set the origin to place it.";
        }
        String string3 = " at " + placement.origin() + this.G();
        if (this.rV && this.SV()) {
            return string2 + string3 + ". " + this.k() + "." + this.h();
        }
        p p2 = this.Un;
        if (p2 == null || !p2.F || !this.Sx()) {
            return string2 + string3 + "." + this.h();
        }
        return string2 + string3 + ". " + p2.r(q.r.y) + " missing, " + (p2.r(q.r.s) + p2.r(q.r.N)) + " wrong, " + p2.r(q.r.c) + " done" + (String)(this.XP != null ? ". " + this.XP : "") + "." + this.h();
    }

    private String G() {
        String string = ((String)this.rf.getValue()).equals("0") ? "" : ", turned " + (String)this.rf.getValue();
        return ((String)this.qV.getValue()).equals("None") ? string : string + ", mirrored " + (String)this.qV.getValue();
    }

    public String detail() {
        p p2 = this.Un;
        if (p2 == null || !p2.F || !this.Sx()) {
            return "";
        }
        Map<Item, Integer> map = this.d(p2);
        if (map.isEmpty()) {
            return p2.r(q.r.y) > 0 ? "Missing blocks cannot be placed yet; List the materials says why." : "";
        }
        StringBuilder stringBuilder = new StringBuilder("Needs: ");
        int n2 = 0;
        for (Map.Entry<Item, Integer> entry : map.entrySet()) {
            if (n2 == 3) {
                stringBuilder.append(", ").append(map.size() - 3).append(" more");
                break;
            }
            if (n2++ > 0) {
                stringBuilder.append(", ");
            }
            int n3 = this.s(entry.getKey());
            stringBuilder.append(entry.getValue()).append(' ').append(com.blacklist.loader.features.automation.ze.t(entry.getKey())).append((String)(n3 >= entry.getValue() ? "" : " (" + String.valueOf(n3 == 0 ? "none" : Integer.valueOf(n3)) + " on you)"));
        }
        return stringBuilder.append('.').toString();
    }

    public List<BotPanel.Group> settingGroups() {
        BooleanSupplier booleanSupplier = () -> this.SS() != null;
        return List.of(new BotPanel.Group("Schematic", List.of(this.zH)).with(new BotPanel.Setup(this::s, List.of(List.of(this.tV.action("Reload", "Reload it").availableWhen(() -> !((String)this.jU.getValue()).isBlank()), this.tV.action("Unload", "Unload schematic"), this.tV.action("Open folder", "Open the schematics folder"))), () -> ((AutoBuilder)this.tV).preview(), true)), new BotPanel.Group("Placement", List.of(this.rf, this.qV)).with(new BotPanel.Setup(this::z, List.of(List.of(this.tV.action("At my feet", "Origin at my feet"), this.tV.action("Block I look at", "Origin on the block I look at")), List.of(this.tV.action("West", "West (-X)").availableWhen(booleanSupplier), this.tV.action("East", "East (+X)").availableWhen(booleanSupplier), this.tV.action("North", "North (-Z)").availableWhen(booleanSupplier), this.tV.action("South", "South (+Z)").availableWhen(booleanSupplier)), List.of(this.tV.action("Up", "Up").availableWhen(booleanSupplier), this.tV.action("Down", "Down").availableWhen(booleanSupplier))))), new BotPanel.Group("Blocks", List.of(this.jH, this.V)).with(new BotPanel.Setup(this::So, List.of(List.of(this.tV.action("List in chat", "List the materials"))))), new BotPanel.Group("Material chests", List.of(this.Ue, this.Up, this.UF)).with(new BotPanel.Setup(this::Sp, List.of(List.of(this.tV.action("Select chest", "Mark the container I look at"), this.tV.action("Clear chests", "Clear the restock marks")), List.of(this.tV.action("Stock materials", "Stock the materials"))))), new BotPanel.Group("Buying on DonutSMP", List.of(this.zZ, this.P, this.UL, this.jM)).with(new BotPanel.Setup(() -> "Buys blocks that you and the selected chests do not have. Spends your in-game money.", List.of())), new BotPanel.Group("While building", List.of(this.j_, this.rZ, this.r6, this.wV, this.Uw, this.e, this.rt, this.r1, this.N)).with(new BotPanel.Setup(this::SH, List.of(List.of(this.tV.action("Use held block", "Use held block for pillars").availableWhen(() -> ((BooleanSetting)this.rt).getValue()))))), new BotPanel.Group("Safety", List.of(this.ja, this.y, this.UH)), new BotPanel.Group("Display", List.of(this.j8, this.D, this.jo, this.Uo, this.jX, this.j1)), BotPanel.Group.advanced((String)"Advanced", List.of(this.jU, this.rC, this.XQ, this.ra, this.Xn, this.jS, this.G, this.z0, this.Xr, this.jd, this.j9)).with(new BotPanel.Setup(() -> "", List.of(List.of(this.tV.action("Record build", "Start recording"), this.tV.action("Save recording", "Stop and save the recording"), this.tV.action("Delete recording", "Delete the recording"), this.tV.action("Mine it out", "Mine it out instead"))))));
    }

    private String s() {
        String string = ((String)this.jU.getValue()).trim();
        if (this.zH.getModes().size() <= 1 && string.isEmpty()) {
            return "The schematics folder is empty.";
        }
        if (string.isEmpty() || this.zs) {
            return "";
        }
        if (this.UA || this.U9 == null && this.UG == null) {
            return "Loading.";
        }
        if (this.UG != null) {
            return "Could not load " + string + ": " + this.UG + ".";
        }
        return this.U9.sizeX() + " x " + this.U9.sizeY() + " x " + this.U9.sizeZ() + ", " + String.format(Locale.ROOT, "%,d", this.U9.size()) + " blocks";
    }

    private String z() {
        Schematic.Placement placement = this.SS();
        return placement == null ? "Not set. Press At my feet, or look at a block and press Block I look at." : "Origin at " + placement.origin() + this.G() + ". The direction buttons move it one block.";
    }

    private int y(p p2) {
        int n2 = 0;
        for (Map.Entry<Item, Integer> entry : this.d(p2).entrySet()) {
            n2 += Math.max(0, entry.getValue() - this.s(entry.getKey()));
        }
        return n2;
    }

    private String So() {
        p p2 = this.Un;
        if (p2 == null || !this.Sx() || !p2.F) {
            return "";
        }
        String string = this.detail();
        return string.isEmpty() ? "Nothing more is needed." : string;
    }

    public void panelTick() {
        if (this.zt-- > 0) {
            return;
        }
        this.zt = 40;
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add(I);
        arrayList.addAll(Schematic.files((Path)AutoBuilder.folder()));
        this.zH.replaceModes(arrayList);
    }

    public BotPanel.Status status() {
        if (this.rV && this.SV()) {
            return new BotPanel.Status(this.k() + ".", false);
        }
        String string = ((String)this.jU.getValue()).trim();
        if (string.isEmpty() || this.zs) {
            return new BotPanel.Status("Choose a schematic, then set where it goes.", false);
        }
        if (this.UG != null) {
            return new BotPanel.Status("Could not load " + string + ": " + this.UG + ".", true);
        }
        if (this.UA || this.U9 == null) {
            return new BotPanel.Status("Loading " + string + ".", false);
        }
        if (this.SS() == null) {
            return new BotPanel.Status("Set where it goes, then turn the module on.", false);
        }
        if (!this.Sx()) {
            return new BotPanel.Status("Schematic set. Join the world it goes in.", false);
        }
        p p2 = this.Un;
        if (p2 == null || !p2.F) {
            return new BotPanel.Status("Checking the world.", false);
        }
        String string2 = BotPanel.running((Module)this.tV);
        if (string2 != null) {
            return new BotPanel.Status(string2 + " is running. One bot runs at a time.", true);
        }
        if (this.k) {
            return new BotPanel.Status("Build Recorder is recording. Stop and save it first.", true);
        }
        BlockPos blockPos = this.rB.player.getBlockPos();
        int n2 = Math.max(Math.max(p2.K - blockPos.getX(), blockPos.getX() - p2.L), Math.max(p2.r - blockPos.getZ(), blockPos.getZ() - p2.S));
        if ((double)n2 > 32.0) {
            return new BotPanel.Status("You are " + n2 + " blocks from the build. Walk next to it.", true);
        }
        int n3 = p2.r(q.r.y);
        int n4 = p2.r(q.r.s) + p2.r(q.r.N);
        if (n3 == 0 && n4 == 0) {
            return new BotPanel.Status("Every block already matches the schematic.", false);
        }
        String string3 = String.format(Locale.ROOT, "Will place %,d blocks", n3) + (String)(n4 > 0 ? ", " + n4 + " wrong ones are left alone" : "") + ".";
        int n5 = this.y(p2);
        if (n5 == 0) {
            return new BotPanel.Status(string3, false);
        }
        int n6 = 0;
        for (f f2 : this.x()) {
            if (!f2.u().equals(this.A())) continue;
            ++n6;
        }
        boolean bl = (Boolean)this.Ue.getValue() != false && n6 > 0 || (Boolean)this.zZ.getValue() != false;
        return new BotPanel.Status(string3 + String.format(Locale.ROOT, " You are short of %,d.", n5), !bl);
    }

    private String q(int n2) {
        int n3;
        List list = Schematic.files((Path)AutoBuilder.folder());
        if (list.isEmpty()) {
            return "No schematics in " + String.valueOf(AutoBuilder.folder()) + ". Put .litematic or .schem files there.";
        }
        int n4 = list.indexOf(((String)this.jU.getValue()).trim());
        int n5 = n4 < 0 ? (n2 > 0 ? 0 : list.size() - 1) : (n3 = Math.floorMod(n4 + n2, list.size()));
        if (this.rV) {
            return "Turn the builder off before picking another schematic.";
        }
        this.m((String)list.get(n3));
        return "Picked " + (String)list.get(n3) + " (" + (n3 + 1) + " of " + list.size() + ").";
    }

    private void m(String string) {
        boolean bl = string.equals(((String)this.jU.getValue()).trim());
        this.jU.setValue(string);
        if (bl && this.zs) {
            this.SD();
        }
        this.SO();
    }

    private void E(String string) {
        if (I.equals(string)) {
            this.t();
            return;
        }
        if (this.rV) {
            this.N("turn the builder off before picking another schematic.");
            return;
        }
        this.m(string);
    }

    private String H() {
        if (((String)this.jU.getValue()).isBlank()) {
            return "Pick a schematic first.";
        }
        if (this.rV) {
            return "Turn the builder off before reloading.";
        }
        this.SD();
        return "Reloading " + ((String)this.jU.getValue()).trim() + ".";
    }

    private String t() {
        String string;
        if (this.rV) {
            this.N("turn the builder off before unloading the schematic.");
            return "Turn the builder off before unloading the schematic.";
        }
        boolean bl = AreaMiner.stopBlockSet((String)"the schematic was unloaded");
        if (this.zs || this.U9 == null && !this.UA && this.UG == null) {
            if (!bl) {
                this.N("no schematic is loaded.");
            }
            return bl ? "Stopped Mine Out; no schematic was loaded." : "No schematic is loaded.";
        }
        String string2 = string = this.U9 != null ? this.U9.name() : ((String)this.jU.getValue()).trim();
        if (this.k) {
            this.h("the schematic was unloaded");
        }
        ++this.XF;
        this.js = null;
        this.UA = false;
        this.U9 = null;
        this.UG = null;
        this.Un = null;
        this.zg = false;
        this.zm = null;
        this.jj = null;
        this.XP = null;
        this.zs = true;
        BlacklistLog.info((String)this.SU(), (String)"Unloaded {}{}; settings kept", (Object[])new Object[]{string, bl ? " after stopping its Mine Out" : ""});
        this.N("unloaded " + string + (bl ? " and stopped mining it out" : "") + ". Your settings are kept; pick one in the list or press Reload to load one again.");
        return "Unloaded " + string + (bl ? ", Mine Out stopped." : ".");
    }

    private String M() {
        Path path = AutoBuilder.folder();
        try {
            Files.createDirectories(path, new FileAttribute[0]);
        }
        catch (IOException iOException) {
            return "Could not create " + String.valueOf(path) + ": " + iOException.getMessage();
        }
        Util.getOperatingSystem().open(path);
        return "Opened " + String.valueOf(path) + ". Put .litematic or .schem files there, then choose one in the list.";
    }

    private String SI() {
        if (!this.Sx()) {
            return "Join a world first.";
        }
        if (this.rV) {
            return "Turn the builder off before moving the schematic.";
        }
        BlockPos blockPos = this.rB.player.getBlockPos();
        return this.Q(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    private String T() {
        BlockHitResult blockHitResult;
        if (!this.Sx()) {
            return "Join a world first.";
        }
        if (this.rV) {
            return "Turn the builder off before moving the schematic.";
        }
        Object object = this.rB.crosshairTarget;
        if (!(object instanceof BlockHitResult) || (blockHitResult = (BlockHitResult)object).getType() != HitResult.Type.BLOCK) {
            return "Look at a block first.";
        }
        object = blockHitResult.getBlockPos().offset(blockHitResult.getSide());
        return this.Q(((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ());
    }

    private String Q(int n2, int n3, int n4) {
        this.rC.setValue(com.blacklist.loader.features.automation.z.y(n2, n3, n4));
        this.SO();
        return "Origin set to " + n2 + " " + n3 + " " + n4 + ".";
    }

    private String F() {
        if (this.rV) {
            return "Turn the builder off before turning the schematic.";
        }
        this.rf.cycle();
        this.SO();
        return "Turned to " + (String)this.rf.getValue() + " degrees.";
    }

    private String n(int n2, int n3, int n4) {
        if (this.rV) {
            return "Turn the builder off before moving the schematic.";
        }
        int[] nArray = com.blacklist.loader.features.automation.z.K((String)this.rC.getValue());
        if (nArray == null) {
            return "Set the origin first.";
        }
        return this.Q(nArray[0] + n2, nArray[1] + n3, nArray[2] + n4);
    }

    private String SX() {
        if (!this.Sx()) {
            return "Join a world first.";
        }
        p p2 = this.Un;
        if (p2 == null) {
            return this.U9 == null ? "Load a schematic and set its origin first." : "Set the origin first.";
        }
        if (!p2.F) {
            return "Still checking the world; try again in a moment.";
        }
        Map<Item, Integer> map = this.d(p2);
        this.N("materials for " + this.U9.name() + " (" + p2.r(q.r.y) + " missing, " + p2.r(q.r.s) + " wrong blocks, " + p2.r(q.r.N) + " turned wrong):");
        for (Map.Entry<Item, Integer> entry : map.entrySet()) {
            int n2 = this.s(entry.getKey());
            this.N("  " + String.valueOf(entry.getValue()) + " " + com.blacklist.loader.features.automation.ze.t(entry.getKey()) + ", you carry " + n2 + (String)(n2 >= entry.getValue() ? "" : ", short by " + (entry.getValue() - n2)));
        }
        TreeMap<String, Integer> treeMap = new TreeMap<>();
        for (int i2 = 0; i2 < p2.D; ++i2) {
            String string = p2.a[p2.N[i2]];
            if (string == null || p2.y(i2) == q.r.c) continue;
            treeMap.merge(Schematic.blockName((String)((String)this.U9.palette().get(p2.N[i2]))).replace("minecraft:", "") + " (" + string + ")", 1, Integer::sum);
        }
        for (Map.Entry entry : treeMap.entrySet()) {
            this.N("  left out: " + String.valueOf(entry.getValue()) + " " + (String)entry.getKey());
        }
        return map.isEmpty() && treeMap.isEmpty() ? "Nothing is missing." : "Listed " + (map.size() + treeMap.size()) + " materials in chat.";
    }

    private String Sb() {
        if (!this.Sx()) {
            return "Join a world first.";
        }
        if (this.rV || this.SV()) {
            return "Turn the builder off first; one bot runs at a time.";
        }
        p p2 = this.Un;
        if (p2 == null) {
            return "Load a schematic and set its origin first.";
        }
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(p2.D);
        for (int i2 = 0; i2 < p2.D; ++i2) {
            arrayList.add(p2.P(i2));
        }
        String string = AreaMiner.startBlockSet(arrayList, (String)("the " + this.U9.name() + " schematic"));
        if (string != null) {
            return string;
        }
        BlacklistLog.info((String)this.SU(), (String)"Mine Out: handed {} cells of {} at {} to Auto Area Miner", (Object[])new Object[]{arrayList.size(), this.U9.name(), p2.B.origin()});
        return "Auto Area Miner is mining out " + this.U9.name() + ".";
    }

    private Map<Item, Integer> d(p p2) {
        Object object;
        HashMap<Object, Integer> hashMap = new HashMap<Object, Integer>();
        for (int i2 = 0; i2 < p2.D; ++i2) {
            int n2;
            if (p2.y(i2) != q.r.y || p2.a[p2.N[i2]] != null || p2.W(i2)) continue;
            object = p2.g(i2);
            BlockItem blockItem = com.blacklist.loader.features.automation.q.d((BlockState)object);
            int n3 = n2 = com.blacklist.loader.features.automation.q.v((BlockState)object) && this.Sx() ? com.blacklist.loader.features.automation.q.L((BlockState)object, this.rB.world.getBlockState(p2.P(i2))) : 1;
            if (blockItem == null || n2 <= 0) continue;
            hashMap.merge(blockItem, n2, Integer::sum);
        }
        ArrayList<Map.Entry<Item, Integer>> arrayList = new ArrayList<Map.Entry<Item, Integer>>(hashMap.entrySet());
        arrayList.sort((entry, entry2) -> entry2.getValue() - entry.getValue());
        object = new LinkedHashMap<Item, Integer>();
        for (Map.Entry entry3 : arrayList) {
            ((HashMap)object).put((Item)entry3.getKey(), (Integer)entry3.getValue());
        }
        return object;
    }

    private static String t(Item item2) {
        return new ItemStack(item2).getName().getString();
    }

    private int s(Item item2) {
        if (!this.Sx()) {
            return 0;
        }
        PlayerInventory playerInventory = this.rB.player.getInventory();
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!playerInventory.getStack(i2).isOf(item2)) continue;
            n2 += playerInventory.getStack(i2).getCount();
        }
        if (this.rB.player.getOffHandStack().isOf(item2)) {
            n2 += this.rB.player.getOffHandStack().getCount();
        }
        return n2;
    }

    private void SO() {
        ControlServices.saveProfileLater();
    }

    public void schematicChanged() {
        this.SD();
    }

    public void placementChanged() {
        this.zg = true;
    }

    public void clientTick() {
        this.e();
        this.i();
    }

    public void chat(Text text) {
        if (this.zj.running()) {
            com.blacklist.loader.features.automation.t.A(text);
        }
    }

    private void SD() {
        this.zs = false;
        int n2 = ++this.XF;
        String string = ((String)this.jU.getValue()).trim();
        this.U9 = null;
        this.UG = null;
        this.Un = null;
        this.zg = true;
        this.aV = string;
        if (string.isEmpty()) {
            this.UA = false;
            return;
        }
        if (string.contains("/") || string.contains("\\") || string.contains("..")) {
            this.UG = "only a file name inside the schematics folder works";
            return;
        }
        this.UA = true;
        Path path = AutoBuilder.folder().resolve(string);
        Thread thread = new Thread(() -> {
            m m10;
            try {
                m10 = !Files.isRegularFile(path, new LinkOption[0]) ? new m(string, null, "no such file in the schematics folder") : new m(string, Schematic.read((Path)path), null);
            }
            catch (IOException | RuntimeException exception) {
                m10 = new m(string, null, exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage());
            }
            if (n2 == this.XF) {
                this.js = m10;
            }
        }, "Blacklist-SchematicLoad");
        thread.setDaemon(true);
        thread.start();
    }

    private void e() {
        p p2;
        this.S3();
        if (this.zs) {
            if (this.k) {
                this.h("the schematic was unloaded");
            }
            return;
        }
        m m10 = this.js;
        if (m10 != null) {
            this.js = null;
            this.UA = false;
            if (m10.L().equals(this.aV)) {
                this.U9 = m10.schematic();
                this.UG = m10.D();
                this.zg = true;
                if (this.U9 != null) {
                    BlacklistLog.info((String)this.SU(), (String)"Loaded {} ({}): {}, {} regions, {} palette entries", (Object[])new Object[]{m10.L(), this.U9.format(), this.U9.describe(), this.U9.regions().size(), this.U9.palette().size()});
                } else {
                    BlacklistLog.info((String)this.SU(), (String)"Could not load {}: {}", (Object[])new Object[]{m10.L(), this.UG});
                }
            }
        }
        if (this.U9 == null && !this.UA && this.UG == null && !((String)this.jU.getValue()).isBlank()) {
            this.SD();
            return;
        }
        if (this.zg) {
            this.zg = false;
            p2 = this.SS();
            p p3 = this.Un = this.U9 == null || p2 == null ? null : new p(this.U9, (Schematic.Placement)p2);
            if (this.Un != null) {
                BlacklistLog.debug((String)this.SU(), (String)"Layout at {}{}: box {} to {}", (Object[])new Object[]{p2.origin(), this.G(), this.Un.K + " " + this.Un.h + " " + this.Un.r, this.Un.L + " " + this.Un.G + " " + this.Un.S});
            }
        }
        if ((p2 = this.Un) != this.jj) {
            if (this.k) {
                this.h("the schematic or its origin changed");
            }
            this.k(p2);
        }
        if (p2 == null || !this.Sx()) {
            if (this.k) {
                this.h("the schematic or the world changed");
            }
            return;
        }
        this.J(p2);
        if (p2.w != this.rB.world) {
            p2.w = this.rB.world;
            p2.U = 0;
            p2.F = false;
            Arrays.fill(p2.f, 0);
            p2.p.clear();
        }
        this.J(p2, 4096);
    }

    private Schematic.Placement SS() {
        int n2;
        int[] nArray = com.blacklist.loader.features.automation.z.K((String)this.rC.getValue());
        if (nArray == null) {
            return null;
        }
        try {
            n2 = Integer.parseInt((String)this.rf.getValue());
        }
        catch (NumberFormatException numberFormatException) {
            n2 = 0;
        }
        Schematic.Mirror mirror = switch ((String)this.qV.getValue()) {
            case "X" -> Schematic.Mirror.X;
            case "Z" -> Schematic.Mirror.Z;
            default -> Schematic.Mirror.NONE;
        };
        return new Schematic.Placement(nArray[0], nArray[1], nArray[2], n2, mirror);
    }

    private void J(p p2, int n2) {
        if (p2.D == 0) {
            return;
        }
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        double d2 = (Double)this.Xn.getValue();
        double d3 = this.rB.player.getX();
        double d4 = this.rB.player.getY();
        double d5 = this.rB.player.getZ();
        for (int i2 = 0; i2 < n2; ++i2) {
            double d6;
            double d7;
            double d8;
            double d9;
            int n3 = p2.U;
            q.r r10 = this.h(p2, n3, mutable);
            int n4 = r10.ordinal();
            p2.f[n4] = p2.f[n4] + 1;
            if (r10 != q.r.p && p2.g(n3) != null && (d9 = (d8 = (double)mutable.getX() + 0.5 - d3) * d8 + (d7 = (double)mutable.getY() + 0.5 - d4) * d7 + (d6 = (double)mutable.getZ() + 0.5 - d5) * d6) <= d2 * d2 && (r10 != q.r.c || ((Boolean)this.D.getValue()).booleanValue())) {
                p2.p.add(new long[]{(long)d9, n3});
                if (p2.p.size() > 2048) {
                    p2.p.poll();
                }
            }
            if (++p2.U < p2.D) continue;
            p2.U = 0;
            System.arraycopy(p2.f, 0, p2.M, 0, p2.M.length);
            Arrays.fill(p2.f, 0);
            p2.F = true;
            int[] nArray = new int[p2.p.size()];
            int n5 = 0;
            for (long[] lArray : p2.p) {
                nArray[n5++] = (int)lArray[1];
            }
            p2.i = nArray;
            p2.p.clear();
            if (p2.D < n2) break;
        }
    }

    private q.r h(p p2, int n2, BlockPos.Mutable mutable) {
        mutable.set(p2.A[n2]);
        BlockState blockState = p2.g(n2);
        q.r r10 = !this.rB.world.isChunkLoaded(mutable) ? q.r.p : (blockState == null ? q.r.c : com.blacklist.loader.features.automation.q.V(blockState, this.rB.world.getBlockState(mutable)));
        p2.n[n2] = (byte)r10.ordinal();
        return r10;
    }

    public void enable(Runnable runnable) {
        runnable.run();
        this.SA();
        this.UQ = 0;
        this.XP = null;
        if (this.za != null) {
            String string = this.za;
            this.za = null;
            if (this.r) {
                this.r = false;
                this.rz = 0L;
                this.l("stocking stopped earlier because " + string + ". Press Stock materials to go on");
                return;
            }
            this.l("it stopped earlier because " + string + ". Turn it on again to carry on");
            return;
        }
        if (this.zq == 3 || this.zq == 2) {
            ServerInfo serverInfo = this.rB.getCurrentServerEntry();
            boolean bl = serverInfo != null && this.Xx != null && serverInfo.address.equalsIgnoreCase(this.Xx.address);
            this.zq = 0;
            this.Xx = null;
            if (!bl) {
                this.l("it logged off to resync blocks and you joined another server. Turn it on again to carry on");
                return;
            }
            this.X7 = System.currentTimeMillis() + 3000L;
            BlacklistLog.info((String)this.SU(), (String)"Rejoined after the relog; carrying on in {} ms", (Object[])new Object[]{3000L});
            this.L("Rejoined; waiting for the world to load");
            return;
        }
        this.jl = 0;
        this.UW = false;
        boolean bl = System.currentTimeMillis() - this.rz < 2000L;
        this.rz = 0L;
        String string = BotPanel.running((Module)this.tV);
        if (string != null) {
            this.l("turn off " + string + " first; one bot runs at a time");
            return;
        }
        if (bl) {
            this.Nn();
            return;
        }
        this.Sg();
    }

    private void Sg() {
        p p2;
        if (this.k) {
            this.l("the Build Recorder is recording; stop and save it first");
            return;
        }
        if (AreaMiner.miningBlockSet()) {
            this.l("Auto Area Miner is mining a schematic out; turn it off first");
            return;
        }
        if (this.zs) {
            this.l("the schematic is unloaded; pick it in the list or press Reload first");
            return;
        }
        if (this.U9 == null) {
            this.l((String)(this.UG != null ? "the schematic did not load: " + this.UG : "pick a schematic first"));
            return;
        }
        if (this.zg) {
            this.e();
        }
        if ((p2 = this.Un) == null) {
            this.l("set the origin first");
            return;
        }
        BlockPos blockPos = this.rB.player.getBlockPos();
        double d2 = Math.max(Math.max(p2.K - blockPos.getX(), blockPos.getX() - p2.L), Math.max(p2.r - blockPos.getZ(), blockPos.getZ() - p2.S));
        if (d2 > 32.0) {
            this.l("stand next to the build to start (you are " + (int)d2 + " blocks away)");
            return;
        }
        if (!p2.F || p2.D <= 200000) {
            this.J(p2, p2.D);
        }
        this.rV = true;
        this.C = this.rB.world;
        this.zk = this.rB.player;
        this.zL.J();
        this.zu = System.currentTimeMillis();
        this.Xz = p2.r(q.r.y);
        this.jR = p2.r(q.r.c);
        this.N("building " + this.U9.name() + " at " + p2.B.origin() + this.G() + ": " + this.Xz + " blocks to place, " + p2.r(q.r.c) + " already done.");
        ArrayList<Object> arrayList = new ArrayList<Object>();
        Map<Item, Integer> map = this.d(p2);
        ArrayList<String> arrayList2 = new ArrayList<String>();
        for (Map.Entry<Item, Integer> entry : map.entrySet()) {
            int n2 = this.s(entry.getKey());
            if (n2 >= (Integer)entry.getValue()) continue;
            arrayList2.add((Integer)entry.getValue() - n2 + " " + com.blacklist.loader.features.automation.ze.t((Item)entry.getKey()));
        }
        int n3 = 0;
        for (f f2 : this.x()) {
            if (!f2.u().equals(this.A())) continue;
            ++n3;
        }
        if (!arrayList2.isEmpty()) {
            arrayList.add("you are short of " + String.join((CharSequence)", ", arrayList2.subList(0, Math.min(4, arrayList2.size()))) + (String)(arrayList2.size() > 4 ? " and " + (arrayList2.size() - 4) + " more" : "") + (String)((Boolean)this.Ue.getValue() != false && n3 > 0 ? " (it restocks from " + n3 + " marked " + (n3 == 1 ? "container)" : "containers)") : ""));
        }
        int n4 = p2.r(q.r.s) + p2.r(q.r.N);
        int n5 = 0;
        for (int i2 = 0; i2 < p2.D; ++i2) {
            if (p2.y(i2) != q.r.N || com.blacklist.loader.features.automation.q.o(p2.g(i2), this.rB.world.getBlockState(p2.P(i2))) <= 0) continue;
            ++n5;
        }
        if (n4 > n5) {
            arrayList.add(n4 - n5 + " cells hold another block or face the wrong way; they are left as they are");
        }
        if (n5 > 0) {
            this.N(n5 + " blocks are set by right clicks (repeater delays, comparator modes, notes, open doors or levers).");
        }
        if (((Boolean)this.e.getValue()).booleanValue() && com.blacklist.loader.features.automation.g.E(itemStack -> itemStack.get(DataComponentTypes.FOOD) != null) < 0) {
            arrayList.add("no food in the hotbar");
        }
        if (!arrayList.isEmpty()) {
            this.N("heads up: " + String.join((CharSequence)"; ", arrayList) + ".");
        }
        BlacklistLog.info((String)this.SU(), (String)"Started: {} at {}{}, {} to place, {} done, {} wrong, box {} {} {} to {} {} {}", (Object[])new Object[]{this.U9.name(), p2.B.origin(), this.G(), this.Xz, p2.r(q.r.c), n4, p2.K, p2.h, p2.r, p2.L, p2.G, p2.S});
        BlacklistLog.info((String)this.SU(), (String)"Player at {} when the run started", (Object[])new Object[]{this.Sj().toShortString()});
        if (this.Xz == 0) {
            this.b();
        }
    }

    public void disable(Runnable runnable) {
        if (this.Q() && this.rV && this.zq != 0) {
            BlacklistLog.info((String)this.SU(), (String)"Logged off for the relog after {} blocks", (Object[])new Object[]{this.UQ});
        } else if (this.Q() && this.rV) {
            this.za = "the world, the player or the connection changed";
            this.r = this.rx;
            BlacklistLog.info((String)this.SU(), (String)"Interrupted after {} blocks: {}", (Object[])new Object[]{this.UQ, this.za});
        }
        runnable.run();
        PlacementControl.cancel((Module)this.tV);
        NativeMining.release((Module)this.tV);
        if (!this.Uc.isEmpty()) {
            BlockPos blockPos = this.Uc.getFirst();
            this.N("left " + this.Uc.size() + " temporary " + (this.Uc.size() == 1 ? "block" : "blocks") + " in the pillar at " + blockPos.toShortString() + ".");
            BlacklistLog.info((String)this.SU(), (String)"Stopped with {} temporary blocks standing from {}", (Object[])new Object[]{this.Uc.size(), blockPos.toShortString()});
        }
        if (!this.rN.isEmpty()) {
            this.N("left " + this.rN.size() + " temporary " + (this.rN.size() == 1 ? "block" : "blocks") + " in the tower at " + this.rN.getFirst().toShortString() + ".");
            BlacklistLog.info((String)this.SU(), (String)"Stopped with {} tower blocks standing beside a doorway from {}", (Object[])new Object[]{this.rN.size(), this.rN.getFirst().toShortString()});
        }
        if (!this.zb.isEmpty()) {
            this.N("left " + this.zb.size() + " temporary " + (this.zb.size() == 1 ? "block" : "blocks") + " starting at " + this.zb.getFirst().toShortString() + ".");
            BlacklistLog.info((String)this.SU(), (String)"Stopped with {} temporary blocks not swept up, from {}", (Object[])new Object[]{this.zb.size(), this.zb.getFirst().toShortString()});
        }
        if (!this.XC.isEmpty()) {
            this.N("left " + this.XC.size() + " temporary walkway " + (this.XC.size() == 1 ? "block" : "blocks") + " at " + this.XC.getFirst().toShortString() + ".");
            BlacklistLog.info((String)this.SU(), (String)"Stopped with {} walkway blocks from {}", (Object[])new Object[]{this.XC.size(), this.XC.getFirst().toShortString()});
        }
        if (!this.X9.isEmpty()) {
            this.N("left " + this.X9.size() + " temporary " + (this.X9.size() == 1 ? "block" : "blocks") + " at " + this.X9.getFirst().toShortString() + ".");
            BlacklistLog.info((String)this.SU(), (String)"Stopped with {} temporary support blocks at {}", (Object[])new Object[]{this.X9.size(), this.X9.getFirst().toShortString()});
        }
        this.zL.reset();
        this.SA();
    }

    private void SA() {
        this.Sl();
        this.Xb = null;
        this.z8 = null;
        this.jm = null;
        this.XM = null;
        this.Xd = false;
        this.Xk = null;
        this.z4 = null;
        this.jz.clear();
        this.jt.clear();
        this.rY = -1;
        this.J = 0;
        this.rS = 0;
        this.r7 = 0;
        this.U1 = 0;
        this.rv = 0;
        this.XJ = 0;
        this.rV = false;
        this.zk = null;
        this.C = null;
        this.Ua.clear();
        this.Xq.clear();
        this.jb.clear();
        this.rT.clear();
        this.jY.clear();
        this.zY.clear();
        this.r4.clear();
        this.U5.clear();
        this.O = null;
        this.Xy.clear();
        this.UX = -1000000000;
        this.UJ.clear();
        this.UI.clear();
        this.XT.clear();
        this.zQ.clear();
        this.zo = null;
        this.W = -1000000000;
        this.B = -1000000000;
        this.Xu = 0;
        this.rl = 0;
        this.Xo.clear();
        this.f = com.blacklist.loader.features.automation.ze.i.x;
        this.Xj = null;
        this.jZ = null;
        this.rU = null;
        this.Uc.clear();
        this.rP.clear();
        this.z1 = 0;
        this.X0 = 0;
        this.UD = 0;
        this.jh = 0;
        this.XC.clear();
        this.rO = null;
        this.Uj = null;
        this.XL = 0;
        this.z6 = Float.NaN;
        this.U = 0.0f;
        this.jO = 0.0f;
        this.UP = 0;
        this.UT = 0;
        this.X5 = 0;
        this.zi = 0;
        this.X8 = -1000000000;
        this.zv = -1000000000;
        this.Uu = false;
        this.r8 = false;
        this.z3 = null;
        this.XW.clear();
        this.m.clear();
        this.jf.clear();
        this.UV = false;
        this.Xg.clear();
        this.F = 0;
        this.Xs = -1;
        this.zh = null;
        this.UC = null;
        this.zB = null;
        this.rN.clear();
        this.zK = 0;
        this.jJ.clear();
        this.zU = 0;
        this.r_ = false;
        this.zG = 0;
        this.ju = 0;
        this.zb.clear();
        this.S = null;
        this.Uf = 0;
        this.jG = 0;
        this.rj = null;
        this.rF = null;
        this.X9.clear();
        this.rg.clear();
        this.sV = 0;
        this.zX = 0;
        this.Ud = 0;
        this.Uy = 0;
        this.rc = 0;
        this.rH = 0;
        this.v.clear();
        this.XV = Long.MIN_VALUE;
        this.X = Long.MIN_VALUE;
        this.Um = false;
        this.L.clear();
        this.jV = null;
        this.zx = null;
        this.U6.clear();
        this.Ui.clear();
        this.UB.clear();
        this.XO.clear();
        this.jg.clear();
        this.re.clear();
        this.zf = 0;
        this.p = 0;
        this.zN = 0;
        this.zc = 0;
        this.zl = 0;
        this.u = -1000000000;
        this.j7 = Integer.MAX_VALUE;
        this.E = 0;
        this.zO = -1;
        this.jC = Integer.MIN_VALUE;
        this.XB = -1;
        this.UE = 0;
        this.rR = false;
        this.rr = false;
        this.M = null;
        this.zn = null;
        this.U8 = -1000000000;
        if (this.zj.running()) {
            this.zj.l("the builder stopped");
        }
        this.X6 = null;
        this.Xp = 0L;
        this.zE = 0;
        this.UK = 0;
        this.rA = false;
        this.Ur.clear();
        this.zJ = false;
        this.rx = false;
        this.UM = null;
        this.d.clear();
        this.XN.clear();
        this.UO.clear();
        this.zF.clear();
        this.jy.clear();
        this.XR.clear();
        this.rq.clear();
        this.U4.clear();
        this.j4.clear();
        this.jI.clear();
        this.r2.clear();
        this.z_.clear();
        this.Ul = 0;
        this.Xl = null;
        this.XG = -1000000000;
        this.r9.clear();
        this.X7 = 0L;
        this.XA = null;
        this.Xt = null;
        this.UY = 0;
        this.zd = -1000000000;
        this.x = -1;
        this.Uk = 0;
        this.zC = -1000000000;
        this.T = -1000000000;
        this.z7 = 0;
        this.jR = 0;
        this.zr = 0;
        this.ro.F();
        this.jW = null;
        this.XK = -1000000000;
        this.jD = List.of();
        this.Xa = null;
        this.jr.h();
        this.z9.reset();
        this.XS = Vec3d.ZERO;
        this.r3 = false;
        this.Uz = false;
        this.z2 = false;
        this.U2 = Integer.MIN_VALUE;
        this.rI = "";
        this.Xz = 0;
    }

    public void tick() {
        ++this.UU;
        this.XS = Vec3d.ZERO;
        this.r3 = false;
        this.Uz = false;
        this.z2 = false;
        if (!this.rV) {
            if (this.X7 != 0L) {
                this.Sh();
            }
            return;
        }
        if (this.rB.world != this.C || this.rB.player != this.zk) {
            this.l("the world or player changed");
            return;
        }
        p p2 = this.Un;
        if (p2 == null) {
            this.l("the schematic or its origin changed");
            return;
        }
        this.U2 = this.rB.player.age;
        this.ru = !this.rB.player.isSneaking() ? -1000000000 : (this.ru == -1000000000 ? this.rB.player.age : this.ru);
        this.SZ();
        if (this.zn != null || ((Boolean)this.ja.getValue()).booleanValue() && this.Nt()) {
            this.Sc();
            return;
        }
        String string = com.blacklist.loader.features.automation.g.G();
        if (string != null) {
            this.Sn();
            this.zL.a();
            this.jr.h();
            this.z2 = true;
            this.L(string + ": swimming up");
            return;
        }
        if (((Boolean)this.e.getValue()).booleanValue() && this.zL.e(10)) {
            this.Sn();
            this.L("Eating");
            return;
        }
        Screen screen2 = this.rB.currentScreen;
        if (screen2 instanceof AbstractSignEditScreen) {
            AbstractSignEditScreen abstractSignEditScreen = (AbstractSignEditScreen)screen2;
            if (this.rB.player.age - this.zd < 40) {
                abstractSignEditScreen.close();
                return;
            }
        }
        if (this.zo != null && this.c(p2)) {
            return;
        }
        if (this.jV == com.blacklist.loader.features.automation.ze.w.G && (this.rx ? this.O() : this.E(p2))) {
            return;
        }
        if (this.Xb == com.blacklist.loader.features.automation.ze.a.T && this.SN()) {
            return;
        }
        if (this.X6 != null) {
            this.J();
            return;
        }
        if (!this.S1()) {
            this.S2();
            this.L(this.rB.currentScreen != null ? "Paused while a screen is open" : "Waiting for world or interaction control");
            return;
        }
        if (this.Su()) {
            this.S2();
            this.jr.h();
            this.z9.reset();
            this.L("Paused for manual movement");
            return;
        }
        if (this.rB.currentScreen instanceof HandledScreen) {
            this.S2();
            this.L("Holding still while an inventory menu is open");
            return;
        }
        this.i(p2);
        if (this.w()) {
            this.SR();
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.M) {
            this.C(p2);
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.n) {
            this.SL();
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.q) {
            this.Sf();
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.A) {
            this.v();
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.N) {
            this.SK();
            return;
        }
        if (!this.rB.player.isOnGround() && !this.rB.player.isTouchingWater()) {
            if (this.jr.W()) {
                this.Nx();
                return;
            }
            this.Sn();
            this.L("Waiting to land");
            return;
        }
        if (this.rx) {
            this.l(p2);
            return;
        }
        if (this.XA != null) {
            if (this.wantsView()) {
                CameraState.acquire((CameraState.Owner)CameraState.Owner.BUILDER);
            }
            if (this.f == com.blacklist.loader.features.automation.ze.i.x) {
                this.M(p2);
            } else {
                this.f(p2);
            }
            return;
        }
        if (this.a() && CameraState.owner() == CameraState.Owner.RETURN) {
            this.S2();
            this.L("Turning back to your look");
            return;
        }
        if (this.z7 > 0) {
            this.SQ();
            return;
        }
        if (this.rB.player.age - this.zd < ((Double)this.ra.getValue()).intValue()) {
            this.SC();
            return;
        }
        if (this.rB.player.age - this.zd < ((Double)this.ra.getValue()).intValue() + this.UT) {
            this.SC();
            return;
        }
        if (this.SF()) {
            if (this.jr.W()) {
                this.Nx();
            } else {
                this.SC();
            }
            return;
        }
        this.w(p2);
    }

    private boolean SF() {
        PendingUpdateManager pendingUpdateManager = ((ClientWorldAccessor)this.rB.world).BlacklistRig$getPendingUpdateManager();
        if (((BotPredictionAccessor)pendingUpdateManager).blacklist$unconfirmed().isEmpty()) {
            this.XG = -1000000000;
            return false;
        }
        int n2 = this.rB.player.age;
        if (this.XG == -1000000000) {
            this.XG = n2;
        }
        if (n2 - this.XG == 40) {
            BlacklistLog.info((String)this.SU(), (String)"The server has not confirmed a block change for {} ticks; going on", (Object[])new Object[]{40});
        }
        if (n2 - this.XG >= 40) {
            return false;
        }
        this.L("Waiting for the server to confirm the last block");
        return true;
    }

    private void S2() {
        this.Sn();
        this.XS = Vec3d.ZERO;
    }

    private void Sn() {
        PlacementControl.cancel((Module)this.tV);
        this.XA = null;
        this.Xt = null;
    }

    private boolean Su() {
        return this.rB.isWindowFocused() && this.rB.currentScreen == null && (MovementControl.physicalKeyDown((KeyBinding)this.rB.options.forwardKey) || MovementControl.physicalKeyDown((KeyBinding)this.rB.options.backKey) || MovementControl.physicalKeyDown((KeyBinding)this.rB.options.leftKey) || MovementControl.physicalKeyDown((KeyBinding)this.rB.options.rightKey) || MovementControl.physicalKeyDown((KeyBinding)this.rB.options.jumpKey) || MovementControl.physicalKeyDown((KeyBinding)this.rB.options.sneakKey));
    }

    private double g() {
        return Math.min((Double)this.XQ.getValue(), this.rB.player.getBlockInteractionRange());
    }

    private BlockPos Sj() {
        return BlockPos.ofFloored(this.rB.player.getX(), this.rB.player.getY() + 0.2, this.rB.player.getZ());
    }

    private void i(p p2) {
        if (this.UI.isEmpty()) {
            return;
        }
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        Iterator<Map.Entry<Integer, Integer>> iterator = this.UI.entrySet().iterator();
        while (iterator.hasNext()) {
            boolean bl;
            Map.Entry<Integer, Integer> entry = iterator.next();
            int n2 = entry.getKey();
            q.r r10 = this.h(p2, n2, mutable);
            BlockState blockState = this.Xo.get(n2);
            boolean bl2 = bl = r10 == q.r.y && (blockState == null || this.rB.world.getBlockState(mutable).equals(blockState));
            if (r10 == q.r.y && !bl) {
                if (this.rB.player.age - entry.getValue() <= 20) continue;
                iterator.remove();
                this.Xo.remove(n2);
                continue;
            }
            if (bl) {
                iterator.remove();
                this.Xo.remove(n2);
                int n3 = this.jb.merge(n2, 1, Integer::sum);
                this.r9.addLast(this.rB.player.age);
                BlacklistLog.debug((String)this.SU(), (String)"The server took back {} ({} times)", (Object[])new Object[]{mutable.toShortString(), n3});
                if (n3 < 3) continue;
                this.jb.remove(n2);
                this.Ua.put(n2, this.rB.player.age + 2400);
                this.N(mutable.toShortString() + ": the server keeps removing it, skipping it for now.");
                BlacklistLog.info((String)this.SU(), (String)"Server removed {} {} times; skipping for {} ticks", (Object[])new Object[]{mutable.toShortString(), 3, 2400});
                continue;
            }
            if (r10 == q.r.N) {
                iterator.remove();
                this.Xo.remove(n2);
                if (com.blacklist.loader.features.automation.q.o(p2.g(n2), this.rB.world.getBlockState(mutable)) >= 0) continue;
                BlacklistLog.info((String)this.SU(), (String)"Placed {} facing the wrong way: {} instead of {}", (Object[])new Object[]{mutable.toShortString(), this.rB.world.getBlockState(mutable), p2.g(n2)});
                if (this.U5.merge(n2, 1, Integer::sum) > 2) continue;
                this.jF = n2;
                this.O = mutable.toImmutable();
                this.H = this.rB.player.age;
                continue;
            }
            if (this.rB.player.age - entry.getValue() <= 20) continue;
            iterator.remove();
            this.Xo.remove(n2);
        }
    }

    private void w(p p2) {
        BlockPos blockPos = this.Sj();
        if (!this.r_) {
            this.r_ = true;
            if (this.P(p2)) {
                return;
            }
        }
        if (this.Xb != null) {
            this.O(p2);
            return;
        }
        if (this.O != null && this.S(p2)) {
            return;
        }
        if (this.rU == null && this.rF == null && this.zb.contains(blockPos.down())) {
            if (this.UX == -1000000000) {
                this.UX = this.rB.player.age;
            }
            if (this.rB.player.age - this.UX <= 200) {
                this.L("Coming off a temporary block");
                if (!this.a(blockPos.down())) {
                    this.U(blockPos.down());
                }
                return;
            }
            BlacklistLog.info((String)this.SU(), (String)"Could not dig {} from on top of it; going on without it", (Object[])new Object[]{blockPos.down().toShortString()});
            NativeMining.dumpTrace((String)this.SU(), (BlockPos)blockPos.down());
            this.zb.remove(blockPos.down());
        }
        this.UX = -1000000000;
        if (this.rF != null && this.Z(p2)) {
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u && this.UV) {
            this.S8();
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.C) {
            this.G(p2);
            return;
        }
        if (this.jV == com.blacklist.loader.features.automation.ze.w.U) {
            this.v(p2);
            return;
        }
        if (this.jV == com.blacklist.loader.features.automation.ze.w.L) {
            this.B();
            return;
        }
        List<b.j> list = this.n(p2);
        if (this.K(list)) {
            return;
        }
        if (this.zh != null) {
            this.I(p2);
            return;
        }
        if (list == null && this.Ss()) {
            this.L();
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u && this.UC != null && this.rN.isEmpty() && this.jZ != null) {
            this.SW();
        }
        if (this.Uy > 0 && this.rU == null && this.rF == null && this.Q(p2, list)) {
            return;
        }
        if (!this.UJ.isEmpty() && (list == null || this.j7 <= this.E) && this.K() && this.o(p2)) {
            return;
        }
        if (((Boolean)this.Ue.getValue()).booleanValue() && this.rU == null && this.rF == null && !this.Ss() && this.H(p2, list)) {
            return;
        }
        if (!this.UJ.isEmpty() && (list == null || this.j7 < this.E) && ((Boolean)this.zZ.getValue()).booleanValue() && this.rU == null && this.L(p2)) {
            return;
        }
        long l5 = (long)this.UQ * 1000003L + (long)this.L.size() * 1009L + (long)this.rT.size() * 31L + (long)this.Ua.size();
        long l9 = blockPos.asLong() * 31L + l5;
        if (((Boolean)this.rt.getValue()).booleanValue() && ((Boolean)this.r6.getValue()).booleanValue() && this.rF == null && (this.rU == null || this.rU == com.blacklist.loader.features.automation.ze.s.u) && !this.Ss() && l9 != this.X) {
            for (List<b.j> list2 : this.L) {
                if (!this.t(p2, list2)) continue;
                return;
            }
            this.X = l9;
        }
        if (((Boolean)this.rt.getValue()).booleanValue() && ((Boolean)this.r6.getValue()).booleanValue() && this.rU == null && this.rF == null && !this.Ss() && l5 != this.XV) {
            for (List<b.j> list2 : this.L) {
                if (!this.z(p2, list2)) continue;
                return;
            }
            this.XV = l5;
        }
        if (list == null) {
            if (this.rU == com.blacklist.loader.features.automation.ze.s.u) {
                this.H("the build is done");
                return;
            }
            this.N(p2);
            return;
        }
        Iterator<List<b.j>> iterator = new z6(blockState -> -1, false);
        double d2 = this.g();
        boolean bl = !this.jr.W() || this.rB.player.age - this.XK > 100;
        b.f f2 = com.blacklist.loader.features.automation.b.g(iterator, list, this.zY, blockPos.getX(), blockPos.getY(), blockPos.getZ(), d2, p2.G(), j2 -> this.S(p2, (b.j)j2), (j2, n2, n3, n4) -> this.r(p2, j2) != null, (j2, n2, n3, n4) -> this.q(p2, j2, n2, n3, n4), this.rU == com.blacklist.loader.features.automation.ze.s.u ? 120 : 24, bl, this.ro.z(), this.Xl, (Boolean)this.r6.getValue() != false && this.rU != com.blacklist.loader.features.automation.ze.s.u);
        if ("keep walking".equals(f2.t())) {
            this.Nx();
            return;
        }
        if (f2.k() != null) {
            this.jr.h();
            this.jD = List.of();
            this.ro.a();
            this.a(p2, f2.k());
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u && this.Q(p2, (z6)((Object)iterator), blockPos, d2)) {
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u && f2.s() && this.L(p2, f2)) {
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u && this.XC.isEmpty() && this.a(p2, f2.c())) {
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u && this.W(p2, f2.c())) {
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u) {
            this.H("nothing more to place from the top");
            return;
        }
        if (f2.s() && this.r8) {
            this.r8 = false;
            this.Uu = true;
            this.z7 = 12;
            return;
        }
        if (f2.s() && this.ro.V()) {
            BlacklistLog.debug((String)this.SU(), (String)"Nothing placeable from {}; leaving that spot out until a block goes down ({} left out)", (Object[])new Object[]{blockPos.toShortString(), this.ro.z().size()});
        }
        if (f2.s()) {
            if (!((Boolean)this.r6.getValue()).booleanValue()) {
                this.SC();
                this.L("Nothing in reach; walk closer (Auto Move is off)");
                this.y("nothing is in reach; walk closer or turn on Auto Move");
                return;
            }
            this.T(p2, f2);
            return;
        }
        this.jr.h();
        if (f2.t() == null) {
            this.N(p2);
            return;
        }
        if ("no standing spot within reach".equals(f2.t()) && this.Se()) {
            this.m(this.UC);
            return;
        }
        if ("no standing spot within reach".equals(f2.t()) && ((Boolean)this.rt.getValue()).booleanValue() && this.x(p2, f2.c())) {
            return;
        }
        for (b.j j3 : f2.c()) {
            this.T(j3.e(), f2.t());
        }
        this.L("Setting aside " + f2.c().size() + " blocks: " + f2.t());
    }

    private List<b.j> n(p p2) {
        Object object;
        Object object2;
        Object object3;
        int n2;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int n4 = this.rB.player.age;
        this.Ua.values().removeIf(n3 -> n3 <= n4);
        this.UJ.clear();
        this.XT.clear();
        this.Xu = 0;
        this.j7 = Integer.MAX_VALUE;
        this.L.clear();
        this.T(p2);
        if (((Boolean)this.rZ.getValue()).booleanValue() && this.zm != null && this.jj == p2) {
            for (int n5 : this.zm) {
                if (p2.g(n5) == null || p2.a[p2.N[n5]] != null || p2.W(n5) || this.rT.contains(n5) || this.Ua.containsKey(n5) || this.m.contains(n5) || this.h(p2, n5, mutable) != q.r.y) continue;
                BlockState blockState = p2.g(n5);
                n2 = mutable.getY() - p2.h;
                object3 = com.blacklist.loader.features.automation.q.d(blockState);
                if (object3 == null || this.s((Item)object3) == 0) {
                    this.UJ.merge((Item)object3, 1, Integer::sum);
                    if (object3 == null) continue;
                    this.j7 = Math.min(this.j7, n2);
                    continue;
                }
                if (com.blacklist.loader.features.automation.q.e(blockState) && this.rB.world.getBlockState(mutable.down()).isReplaceable()) {
                    ++this.Xu;
                    continue;
                }
                object2 = new b.j(mutable.getX(), mutable.getY(), mutable.getZ(), n5);
                this.XT.put(n5, com.blacklist.loader.features.automation.ze.i.x);
                if (!this.S(p2, (b.j)object2)) continue;
                this.E = n2;
                return List.of(object2);
            }
            this.XT.clear();
        }
        if (this.Ss() && !this.UC.e().isEmpty()) {
            HashSet<Integer> hashSet;
            object = hashSet;
            hashSet = new HashSet<Integer>(this.UC.e().stream().map(com.blacklist.loader.features.automation.b.j::e).toList());
        } else {
            object = null;
        }
        int[] nArray = object;
        int n6 = 0;
        while (n6 + 1 < p2.V.length) {
            int n5;
            ArrayList<Object> arrayList = null;
            n5 = 0;
            for (int i2 = p2.V[n6]; i2 < p2.V[n6 + 1]; ++i2) {
                Object object4;
                i i3;
                n2 = p2.Z[i2];
                if (p2.g(n2) == null || p2.a[p2.N[n2]] != null || p2.W(n2) || this.rT.contains(n2) || this.Ua.containsKey(n2) || this.XW.contains(n2) || this.m.contains(n2) || nArray != null && !nArray.contains(n2)) continue;
                object3 = this.h(p2, n2, mutable);
                object2 = p2.g(n2);
                if (object3 == q.r.y) {
                    i3 = com.blacklist.loader.features.automation.ze.i.x;
                } else if (object3 == q.r.N && com.blacklist.loader.features.automation.q.o((BlockState)object2, this.rB.world.getBlockState(mutable)) > 0) {
                    i3 = com.blacklist.loader.features.automation.ze.i.E;
                } else {
                    if (object3 != q.r.c || !p2.C.containsKey(n2) || this.zQ.contains(n2)) continue;
                    i3 = com.blacklist.loader.features.automation.ze.i.R;
                }
                if (i3 == com.blacklist.loader.features.automation.ze.i.x) {
                    object4 = com.blacklist.loader.features.automation.q.d((BlockState)object2);
                    if (object4 == null || this.s((Item)object4) == 0) {
                        this.UJ.merge((Item)object4, 1, Integer::sum);
                        if (object4 == null) continue;
                        this.j7 = Math.min(this.j7, n6);
                        continue;
                    }
                    if (com.blacklist.loader.features.automation.q.e((BlockState)object2) && this.rB.world.getBlockState(mutable.down()).isReplaceable()) {
                        ++this.Xu;
                        continue;
                    }
                }
                this.XT.put(n2, i3);
                if (arrayList == null) {
                    arrayList = new ArrayList<Object>();
                }
                object4 = new b.j(mutable.getX(), mutable.getY(), mutable.getZ(), n2);
                arrayList.add(object4);
                if (n5 != 0 || !this.S(p2, (b.j)object4)) continue;
                n5 = 1;
            }
            if (arrayList != null && n5 != 0) {
                this.E = n6;
                return this.U(p2, arrayList);
            }
            if (arrayList != null) {
                this.L.add(arrayList);
            }
            ++n6;
        }
        return null;
    }

    private void T(p p2) {
        if (this.z3 == null) {
            this.U(p2);
            this.K(p2);
        }
        if (this.z3.isEmpty() || this.zh != null) {
            return;
        }
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (b.g g10 : List.copyOf(this.z3)) {
            boolean bl = false;
            if (g10.e().isEmpty()) continue;
            for (b.j j2 : g10.e()) {
                if (this.h(p2, j2.e(), mutable) != q.r.y) continue;
                bl = true;
                break;
            }
            if (bl) continue;
            this.m(g10);
        }
    }

    private void U(p p2) {
        this.m.clear();
        for (int i2 = 0; i2 < p2.D; ++i2) {
            if (p2.g(i2) == null || !this.rB.world.isOutOfHeightLimit(BlockPos.unpackLongY(p2.A[i2]))) continue;
            this.m.add(i2);
        }
        if (this.m.isEmpty()) {
            return;
        }
        String string = "Y " + this.rB.world.getBottomY() + " to " + this.rB.world.getTopYInclusive();
        this.N(this.m.size() + " blocks of the schematic are outside this world's height limits (" + string + ") and are left out; move the origin to build them.");
        BlacklistLog.info((String)this.SU(), (String)"{} cells are outside the height limits ({}) and are left out", (Object[])new Object[]{this.m.size(), string});
    }

    private void K(p p2) {
        Object object;
        this.z3 = new ArrayList<b.g>();
        this.XW.clear();
        if (!((Boolean)this.rt.getValue()).booleanValue() || !((Boolean)this.r6.getValue()).booleanValue() || ((Boolean)this.rZ.getValue()).booleanValue() && this.zm != null) {
            return;
        }
        ArrayList<b.j> arrayList = new ArrayList<b.j>();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int i2 = 0; i2 < p2.D; ++i2) {
            object = p2.g(i2);
            if (object == null || p2.a[p2.N[i2]] != null || p2.W(i2) || !com.blacklist.loader.features.automation.q.Z((BlockState)object) || this.h(p2, i2, mutable) != q.r.y) continue;
            arrayList.add(new b.j(mutable.getX(), mutable.getY(), mutable.getZ(), i2));
        }
        if (arrayList.isEmpty()) {
            return;
        }
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (b.j object2 : arrayList) {
            hashSet.add(object2.e());
        }
        object = (n2, n3, n4) -> {
            int n5 = p2.x(n2, n3, n4);
            return n5 >= 0 && !hashSet.contains(n5) && p2.g(n5) != null && p2.a[p2.N[n5]] == null && !p2.W(n5) && this.h(p2, n5, new BlockPos.Mutable()) == q.r.y;
        };
        this.z3.addAll(com.blacklist.loader.features.automation.b.F((n2, n3, n4) -> this.e(p2, n2, n3, n4), (b.h)object, arrayList, p2.G(), this.g() - 0.3));
        for (b.g g10 : this.z3) {
            for (int[] nArray : g10.z()) {
                this.XW.add(p2.x(nArray[0], nArray[1], nArray[2]));
            }
            BlacklistLog.info((String)this.SU(), (String)"Keeping {} blocks open beside {} {} {} until the {} blocks that need a look up from inside stand", (Object[])new Object[]{g10.z().size(), g10.T(), g10.a(), g10.j(), g10.e().size()});
        }
    }

    private boolean e(p p2, int n2, int n3, int n4) {
        BlockPos blockPos = new BlockPos(n2, n3, n4);
        int n5 = p2.x(n2, n3, n4);
        boolean bl = n5 >= 0 && p2.g(n5) != null && p2.a[p2.N[n5]] == null;
        return (bl ? p2.g(n5) : this.rB.world.getBlockState(blockPos)).getCollisionShape(this.rB.world, blockPos).isEmpty();
    }

    private boolean C(p p2, b.f f2) {
        if (this.rF != null || this.z3 == null) {
            return false;
        }
        for (b.g g10 : this.z3) {
            if (g10 == this.UC || !this.z(p2, g10, f2.c())) continue;
            Item item2 = this.S0();
            if (item2 == null) {
                return false;
            }
            b.l l5 = com.blacklist.loader.features.automation.b.S(new z6(blockState -> -1, false), g10, ((Double)this.G.getValue()).intValue(), p2::J, f2.c());
            if (l5 == null) {
                return false;
            }
            if (this.s(item2) < l5.s()) {
                this.Uy = l5.s();
                return true;
            }
            this.jZ = l5;
            this.rU = com.blacklist.loader.features.automation.ze.s.C;
            this.jh = this.UD = this.rB.player.age;
            this.jr.h();
            this.jD = List.of();
            this.UC = g10;
            BlacklistLog.info((String)this.SU(), (String)"Tower of {} at {} {} {} leads to the doorway for {} blocks that need a look up", (Object[])new Object[]{l5.s(), l5.o(), l5.B(), l5.J(), g10.e().size()});
            return true;
        }
        return false;
    }

    private boolean L(p p2, b.f f2) {
        if (this.UC != null || this.jZ == null || f2.b().isEmpty() || !this.XC.isEmpty() || this.UQ == this.Xs) {
            return false;
        }
        BlockPos blockPos = this.Sj();
        HashSet<Long> hashSet = new HashSet<Long>();
        for (long l5 : f2.b()) {
            if (com.blacklist.loader.features.automation.m.b(l5) < blockPos.getY() - 1) continue;
            hashSet.add(l5);
        }
        if (hashSet.isEmpty() || !this.x(p2, hashSet, new BlockPos(f2.q().b(), f2.q().k(), f2.q().i()))) {
            return false;
        }
        this.F = this.UQ;
        this.UC = new b.g(List.of(), blockPos.getX(), blockPos.getY(), blockPos.getZ(), List.of(), Set.of());
        this.z3.add(this.UC);
        this.jD = f2.c();
        this.SW();
        this.Nx();
        return true;
    }

    private boolean z(p p2, b.g g10, List<b.j> list) {
        for (b.j j2 : list) {
            if (g10.e().stream().noneMatch(j3 -> j3.e() == j2.e())) continue;
            for (long l5 : g10.l()) {
                if (!this.q(p2, j2, com.blacklist.loader.features.automation.m.T(l5), com.blacklist.loader.features.automation.m.b(l5), com.blacklist.loader.features.automation.m.d(l5))) continue;
                return true;
            }
        }
        return false;
    }

    private boolean Se() {
        return this.Ss() && this.UC.e().isEmpty();
    }

    private boolean Ss() {
        return this.UC != null && !this.rN.isEmpty() && this.zh == null;
    }

    private void SW() {
        this.zB = this.jZ;
        this.rN.addAll(this.Uc);
        this.Uc.clear();
        this.jZ = null;
        this.rU = null;
        this.ro.F();
        if (this.UC.e().isEmpty()) {
            BlacklistLog.info((String)this.SU(), (String)"Walking off the tower at {} {} {} along the build", (Object[])new Object[]{this.UC.T(), this.UC.a(), this.UC.j()});
        } else {
            BlacklistLog.info((String)this.SU(), (String)"Walking off the tower at {} {} {} for {} blocks", (Object[])new Object[]{this.UC.T(), this.UC.a(), this.UC.j(), this.UC.e().size()});
        }
    }

    private void L() {
        boolean bl = false;
        for (b.j j2 : this.UC.e()) {
            if (this.Ua.remove(j2.e()) == null) continue;
            bl = true;
        }
        if (!bl) {
            this.m(this.UC);
        }
    }

    private void m(b.g g10) {
        if (g10 == this.UC && !this.rN.isEmpty()) {
            this.zh = g10;
            this.zK = this.rB.player.age;
            this.jr.h();
            BlacklistLog.info((String)this.SU(), (String)"Going back to the tower at {} {} {}", (Object[])new Object[]{g10.T(), g10.a(), g10.j()});
            return;
        }
        this.r(g10);
    }

    private void r(b.g g10) {
        this.z3.remove(g10);
        if (this.Un != null) {
            for (int[] nArray : g10.z()) {
                int n2 = this.Un.x(nArray[0], nArray[1], nArray[2]);
                this.XW.remove(n2);
                this.zY.remove(n2);
            }
        }
        this.ro.F();
    }

    private void I(p p2) {
        boolean bl;
        BlockPos blockPos;
        b.g g10 = this.zh;
        BlockPos blockPos2 = this.Sj();
        if (blockPos2.equals(blockPos = new BlockPos(g10.T(), g10.a(), g10.j()))) {
            Vec3d vec3d;
            this.jr.h();
            if (g10.e().isEmpty() && this.UQ == this.F) {
                this.Xs = this.UQ;
            }
            if ((vec3d = Vec3d.ofBottomCenter(blockPos).subtract(this.rB.player.getEntityPos()).multiply(1.0, 0.0, 1.0)).length() >= 0.25 && this.rB.player.age - this.zK <= 600) {
                this.Uz = true;
                this.XS = vec3d;
                this.L("Stepping to the middle of the tower");
                return;
            }
            this.Uc.addAll(this.rN);
            this.rN.clear();
            this.jZ = this.zB;
            this.zB = null;
            this.rU = com.blacklist.loader.features.automation.ze.s.u;
            this.X0 = this.UQ;
            this.zh = null;
            this.UC = null;
            this.r(g10);
            return;
        }
        this.L("Going back to the tower");
        boolean bl2 = bl = this.rB.player.age - this.zK > 600;
        if (bl || !this.jr.W() && !this.x(p2, Set.of(Long.valueOf(com.blacklist.loader.features.automation.m.L(blockPos.getX(), blockPos.getY(), blockPos.getZ()))), blockPos)) {
            BlacklistLog.info((String)this.SU(), (String)"No way back to the tower from {} ({}); it is swept up at the end", (Object[])new Object[]{blockPos2.toShortString(), bl ? "took too long" : "no route"});
            if (g10.e().isEmpty() && this.UQ == this.F) {
                this.Xs = this.UQ;
            }
            this.jr.h();
            this.zb.addAll(this.rN);
            this.rN.clear();
            this.zB = null;
            this.zh = null;
            this.UC = null;
            this.r(g10);
            return;
        }
        this.Nx();
    }

    private List<b.j> U(p p2, List<b.j> list) {
        HashSet<Long> hashSet = new HashSet<Long>();
        for (b.j j3 : list) {
            Direction direction2;
            BlockState blockState = p2.g(j3.e());
            if (!com.blacklist.loader.features.automation.q.n(blockState) || this.XT.getOrDefault(j3.e(), com.blacklist.loader.features.automation.ze.i.x) != com.blacklist.loader.features.automation.ze.i.x || (direction2 = blockState.get(Properties.FACING)).getAxis().isVertical()) continue;
            for (int i2 = 1; i2 <= 3; ++i2) {
                hashSet.add(com.blacklist.loader.features.automation.m.L(j3.b() + direction2.getOffsetX() * i2, j3.k(), j3.i() + direction2.getOffsetZ() * i2));
            }
        }
        if (hashSet.isEmpty()) {
            return list;
        }
        List<b.j> list2 = list.stream().filter(j2 -> com.blacklist.loader.features.automation.q.n(p2.g(j2.e())) || !hashSet.contains(com.blacklist.loader.features.automation.m.L(j2.b(), j2.k(), j2.i()))).toList();
        return list2.stream().anyMatch(j2 -> this.S(p2, (b.j)j2)) ? list2 : list;
    }

    private boolean S(p p2, b.j j2) {
        BlockPos blockPos = new BlockPos(j2.b(), j2.k(), j2.i());
        if (this.XT.getOrDefault(j2.e(), com.blacklist.loader.features.automation.ze.i.x) != com.blacklist.loader.features.automation.ze.i.x) {
            return true;
        }
        return com.blacklist.loader.features.automation.q.U(blockPos) || this.rB.world.getBlockState(blockPos).isOf(p2.g(j2.e()).getBlock());
    }

    private BlockHitResult r(p p2, b.j j2) {
        BlockState blockState = p2.g(j2.e());
        BlockPos blockPos = new BlockPos(j2.b(), j2.k(), j2.i());
        if (this.XT.getOrDefault(j2.e(), com.blacklist.loader.features.automation.ze.i.x) != com.blacklist.loader.features.automation.ze.i.x) {
            return com.blacklist.loader.features.automation.q.o((Module)this.tV, blockPos, this.rB.player.getEyePos(), this.g(), blockState);
        }
        ItemStack itemStack = this.N(com.blacklist.loader.features.automation.q.d(blockState));
        if (itemStack.isEmpty()) {
            return null;
        }
        if (this.rB.player.getBoundingBox().intersects(new Box(blockPos))) {
            return null;
        }
        BlockPos blockPos2 = com.blacklist.loader.features.automation.q.t(blockState, blockPos);
        if (blockPos2 != null && this.rB.player.getBoundingBox().intersects(new Box(blockPos2))) {
            return null;
        }
        return com.blacklist.loader.features.automation.q.H((Module)this.tV, this.rB.player, itemStack, blockPos, blockState, this.rB.player.getEyePos(), this.g(), true);
    }

    private boolean q(p p2, b.j j2, int n2, int n3, int n4) {
        BlockState blockState = p2.g(j2.e());
        BlockPos blockPos = new BlockPos(j2.b(), j2.k(), j2.i());
        double d2 = this.g() - 0.3;
        if (this.XT.getOrDefault(j2.e(), com.blacklist.loader.features.automation.ze.i.x) != com.blacklist.loader.features.automation.ze.i.x) {
            return com.blacklist.loader.features.automation.q.o((Module)this.tV, blockPos, new Vec3d((double)n2 + 0.5, (double)n3 + 1.62, (double)n4 + 0.5), d2, blockState) != null;
        }
        ItemStack itemStack = this.N(com.blacklist.loader.features.automation.q.d(blockState));
        if (itemStack.isEmpty()) {
            return false;
        }
        BlockPos blockPos2 = com.blacklist.loader.features.automation.q.t(blockState, blockPos);
        if (blockPos2 != null && blockPos2.getX() == n2 && blockPos2.getZ() == n4 && (blockPos2.getY() == n3 || blockPos2.getY() == n3 + 1)) {
            return false;
        }
        for (double d3 : new double[]{1.62, this.rB.player.getEyeHeight(EntityPose.CROUCHING)}) {
            if (com.blacklist.loader.features.automation.q.w((Module)this.tV, this.rB.player, itemStack, blockPos, blockState, new Vec3d((double)n2 + 0.5, (double)n3 + d3, (double)n4 + 0.5), d2, true, true) == null) {
                return false;
            }
            if (!((Boolean)this.Uw.getValue()).booleanValue()) break;
        }
        return true;
    }

    private ItemStack N(Item item2) {
        if (item2 == null) {
            return ItemStack.EMPTY;
        }
        PlayerInventory playerInventory = this.rB.player.getInventory();
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!playerInventory.getStack(i2).isOf(item2)) continue;
            return playerInventory.getStack(i2);
        }
        return ItemStack.EMPTY;
    }

    private void T(int n2, String string) {
        String string2;
        int n3 = this.Xq.merge(n2, 1, Integer::sum);
        String string3 = string2 = this.Un == null ? "?" : this.Un.P(n2).toShortString();
        if (n3 >= 3) {
            this.rT.add(n2);
            this.jY.put(n2, string);
            BlacklistLog.info((String)this.SU(), (String)"Giving up on {}: {}", (Object[])new Object[]{string2, string});
        } else {
            this.Ua.put(n2, this.rB.player.age + 400);
            BlacklistLog.debug((String)this.SU(), (String)"Setting {} aside for now: {}", (Object[])new Object[]{string2, string});
        }
    }

    private void N(p p2) {
        this.jr.h();
        this.ro.F();
        if (!this.Ua.isEmpty()) {
            boolean bl = false;
            for (Integer object : new ArrayList<Integer>(this.Ua.keySet())) {
                if (this.rT.contains(object)) continue;
                this.Ua.remove(object);
                bl = true;
            }
            if (bl) {
                BlacklistLog.debug((String)this.SU(), (String)"Retrying blocks set aside", (Object[])new Object[0]);
                this.L("Trying the blocks set aside again");
                return;
            }
        }
        if (!this.zb.isEmpty()) {
            this.j(p2);
            return;
        }
        if (!this.rT.isEmpty() && this.rU == null && this.rN.isEmpty() && this.W()) {
            BlockPos blockPos = this.Sj();
            this.l("no way to walk from where you stand at " + blockPos.toShortString() + "; stand on the floor beside the build and start again");
            return;
        }
        if (!this.rT.isEmpty() && this.UQ > this.Ud) {
            this.Ud = this.UQ;
            BlacklistLog.info((String)this.SU(), (String)"Trying the {} blocks given up on again, now that more of the build stands", (Object[])new Object[]{this.rT.size()});
            this.jf.clear();
            this.rT.clear();
            this.jY.clear();
            this.Xq.clear();
            this.L("Trying the blocks given up on again");
            return;
        }
        if (this.v.values().stream().anyMatch(n2 -> n2 >= 2) && this.UQ > this.sV) {
            this.sV = this.UQ;
            this.v.clear();
            this.zX = this.UQ;
            this.XV = Long.MIN_VALUE;
            this.X = Long.MIN_VALUE;
            BlacklistLog.info((String)this.SU(), (String)"Trying temporary supports and towers once more, {} blocks placed so far", (Object[])new Object[]{this.UQ});
            this.L("Trying towers again");
            return;
        }
        if (this.z3 != null && !this.z3.isEmpty()) {
            this.m(this.z3.getFirst());
            return;
        }
        if (!this.UJ.isEmpty()) {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Map.Entry entry : this.UJ.entrySet()) {
                arrayList.add(String.valueOf(entry.getValue()) + " " + (entry.getKey() == null ? "unplaceable" : com.blacklist.loader.features.automation.ze.t((Item)entry.getKey())));
            }
            String string = this.d();
            BlacklistLog.info((String)this.SU(), (String)"Out of blocks with {} placed: {}{}; containers opened {}, failed {}", (Object[])new Object[]{this.UQ, arrayList, string, this.U6.size(), this.Ui.size()});
            this.l("out of blocks: " + String.join((CharSequence)", ", arrayList.subList(0, Math.min(5, arrayList.size()))) + (arrayList.size() > 5 ? " and more" : "") + (String)string);
            return;
        }
        this.b();
    }

    private void a(p p2, b.j j2) {
        this.XA = j2;
        this.f = this.XT.getOrDefault(j2.e(), com.blacklist.loader.features.automation.ze.i.x);
        this.UY = this.rB.player.age;
        this.Xt = null;
        if (this.wantsView()) {
            CameraState.acquire((CameraState.Owner)CameraState.Owner.BUILDER);
        }
        if (this.f == com.blacklist.loader.features.automation.ze.i.x) {
            this.M(p2);
        } else {
            this.f(p2);
        }
    }

    private void M(p p2) {
        b.j j2 = this.XA;
        BlockPos blockPos = new BlockPos(j2.b(), j2.k(), j2.i());
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        if (this.h(p2, j2.e(), mutable) != q.r.y) {
            this.Sn();
            return;
        }
        if (this.rB.player.age - this.UY > 40) {
            BlacklistLog.debug((String)this.SU(), (String)"Placing {} took too long: {}", (Object[])new Object[]{blockPos.toShortString(), PlacementControl.rejection((Module)this.tV)});
            this.Sn();
            this.T(j2.e(), "could not place it");
            return;
        }
        BlockState blockState = p2.g(j2.e());
        BlockItem blockItem = com.blacklist.loader.features.automation.q.d(blockState);
        int n2 = this.r(blockItem);
        if (n2 < 0) {
            this.U(blockItem);
            return;
        }
        this.SC();
        if (!this.f(n2)) {
            this.L("Taking out " + this.rB.player.getInventory().getStack(n2).getName().getString());
            return;
        }
        BlockHitResult blockHitResult = this.r(p2, j2);
        if (blockHitResult == null) {
            this.Sn();
            return;
        }
        this.Xt = blockHitResult;
        this.Xj = this.rB.world.getBlockState(blockPos);
        BlockPos blockPos2 = blockHitResult.getBlockPos();
        this.s(blockPos2);
        double d2 = this.g();
        boolean bl2 = PlacementControl.requestPlaceAt((Module)this.tV, (BlockPos)blockPos, (BlockHitResult)blockHitResult, (Item)blockItem, (double)d2, (boolean)true, () -> PlacementControl.placeableInto((BlockPos)blockPos, (Item)blockItem) && !this.Su(), () -> PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos2, (double)d2) && com.blacklist.loader.features.automation.q.l(this.rB.player, blockHitResult) && com.blacklist.loader.features.automation.q.i(this.rB.player, blockPos2) && this.y(blockPos, blockPos2, blockHitResult.getSide(), blockState), bl -> this.K(p2, j2, (boolean)bl));
        this.L(bl2 ? "Placing " + blockState.getBlock().getName().getString() + " at " + blockPos.toShortString() : "Cannot place at " + blockPos.toShortString() + ": " + PlacementControl.rejection((Module)this.tV));
    }

    private void s(BlockPos blockPos) {
        if (com.blacklist.loader.features.automation.q.V(this.rB.world.getBlockState(blockPos))) {
            this.Uz = true;
        }
    }

    private boolean M(BlockPos blockPos) {
        return !com.blacklist.loader.features.automation.q.V(this.rB.world.getBlockState(blockPos)) || this.ru != -1000000000 && this.rB.player.age - this.ru >= 3;
    }

    private boolean y(BlockPos blockPos, BlockPos blockPos2, Direction direction2, BlockState blockState) {
        if (!this.M(blockPos2)) {
            return false;
        }
        if (!com.blacklist.loader.features.automation.q.f(blockState)) {
            return true;
        }
        Vec3d vec3d = this.rB.player.getRotationVector();
        Vec3d vec3d2 = this.rB.player.getEyePos();
        BlockHitResult blockHitResult = PlacementControl.supportHitFrom((Module)this.tV, (Vec3d)vec3d2, (BlockPos)blockPos2, (Vec3d)vec3d, (double)this.g());
        if (blockHitResult == null || blockHitResult.getSide() != direction2) {
            return false;
        }
        ItemStack itemStack = this.N(com.blacklist.loader.features.automation.q.d(blockState));
        BlockState blockState2 = this.rB.world.getBlockState(blockPos);
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)this.rB.player;
        if (Math.abs(MathHelper.wrapDegrees(this.rB.player.getYaw() - combatLocalPlayerAccessor.blacklistYRotLast())) > 2.0f || Math.abs(this.rB.player.getPitch() - combatLocalPlayerAccessor.blacklistXRotLast()) > 2.0f) {
            return false;
        }
        for (float[] fArray : new float[][]{{this.rB.player.getYaw(), this.rB.player.getPitch()}, {combatLocalPlayerAccessor.blacklistYRotLast(), combatLocalPlayerAccessor.blacklistXRotLast()}}) {
            BlockState blockState3 = com.blacklist.loader.features.automation.q.O(this.rB.player, itemStack, blockHitResult, fArray[0], fArray[1]);
            if (com.blacklist.loader.features.automation.q.l(blockState, blockState2, blockState3)) continue;
            return false;
        }
        return true;
    }

    private void K(p p2, b.j j2, boolean bl) {
        if (bl && this.Xt != null) {
            BlacklistLog.debug((String)this.SU(), (String)"Click for {} {} {}: {} face of {}, held {}, player at {}", (Object[])new Object[]{j2.b(), j2.k(), j2.i(), this.Xt.getSide().asString(), this.Xt.getBlockPos().toShortString(), this.rB.player.getMainHandStack().getName().getString(), this.rB.player.getBlockPos().toShortString()});
        }
        this.zd = this.rB.player.age;
        this.XA = null;
        this.Xt = null;
        if (!bl) {
            BlacklistLog.debug((String)this.SU(), (String)"Placement at {} {} {} was not accepted", (Object[])new Object[]{j2.b(), j2.k(), j2.i()});
            return;
        }
        this.Xl = j2;
        ++this.UQ;
        this.r8 = false;
        this.UT = this.rp.nextInt(5) + (this.rp.nextInt(100) < 6 ? 8 + this.rp.nextInt(16) : 0);
        this.UI.put(j2.e(), this.rB.player.age);
        if (this.Xj != null) {
            this.Xo.put(j2.e(), this.Xj);
        }
    }

    private void f(p p2) {
        boolean bl2;
        b.j j2 = this.XA;
        BlockPos blockPos = new BlockPos(j2.b(), j2.k(), j2.i());
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        q.r r10 = this.h(p2, j2.e(), mutable);
        BlockState blockState = p2.g(j2.e());
        boolean bl3 = this.f == com.blacklist.loader.features.automation.ze.i.E ? r10 == q.r.N && com.blacklist.loader.features.automation.q.o(blockState, this.rB.world.getBlockState(blockPos)) > 0 : (bl2 = r10 == q.r.c && !this.zQ.contains(j2.e()) && this.zo == null);
        if (!bl2) {
            this.Sn();
            return;
        }
        if (this.rB.player.age - this.UY > 40) {
            BlacklistLog.debug((String)this.SU(), (String)"Clicking {} took too long: {}", (Object[])new Object[]{blockPos.toShortString(), PlacementControl.rejection((Module)this.tV)});
            this.Sn();
            this.T(j2.e(), this.f == com.blacklist.loader.features.automation.ze.i.E ? "could not adjust it" : "could not open the crafter");
            return;
        }
        this.XS = Vec3d.ZERO;
        this.Uz = false;
        int n2 = this.Sz();
        if (n2 >= 0 && !this.f(n2)) {
            this.L("Putting the block away");
            return;
        }
        BlockHitResult blockHitResult = this.r(p2, j2);
        if (blockHitResult == null) {
            this.Sn();
            return;
        }
        this.Xt = blockHitResult;
        ItemStack itemStack = this.rB.player.getMainHandStack();
        Item item2 = itemStack.isEmpty() ? Items.AIR : itemStack.getItem();
        double d2 = this.g();
        boolean bl4 = PlacementControl.requestUse((Module)this.tV, (BlockPos)blockPos, (Item)item2, (double)d2, (boolean)true, (boolean)false, () -> !this.Su(), () -> !this.rB.player.isSneaking() && this.rB.player.getVelocity().horizontalLengthSquared() < 1.0E-4 && PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos, (double)d2) && com.blacklist.loader.features.automation.q.e(blockState, this.rB.player.getYaw()) && com.blacklist.loader.features.automation.q.e(blockState, ((CombatLocalPlayerAccessor)this.rB.player).blacklistYRotLast()), bl -> this.f(j2, (boolean)bl));
        String string = this.f == com.blacklist.loader.features.automation.ze.i.R ? "Opening the crafter at " : "Adjusting " + blockState.getBlock().getName().getString() + " at ";
        this.L(bl4 ? string + blockPos.toShortString() : "Cannot click " + blockPos.toShortString() + ": " + PlacementControl.rejection((Module)this.tV));
    }

    private int Sz() {
        int n2;
        PlayerInventory playerInventory = this.rB.player.getInventory();
        if (!(playerInventory.getSelectedStack().getItem() instanceof BlockItem)) {
            return playerInventory.getSelectedSlot();
        }
        for (n2 = 0; n2 < 9; ++n2) {
            if (!playerInventory.getStack(n2).isEmpty()) continue;
            return n2;
        }
        for (n2 = 0; n2 < 9; ++n2) {
            if (playerInventory.getStack(n2).getItem() instanceof BlockItem) continue;
            return n2;
        }
        return -1;
    }

    private void f(b.j j2, boolean bl) {
        this.zd = this.rB.player.age;
        i i2 = this.f;
        this.XA = null;
        this.Xt = null;
        this.f = com.blacklist.loader.features.automation.ze.i.x;
        if (!bl) {
            BlacklistLog.debug((String)this.SU(), (String)"Click on {} {} {} was not accepted", (Object[])new Object[]{j2.b(), j2.k(), j2.i()});
            return;
        }
        this.Xl = j2;
        if (i2 == com.blacklist.loader.features.automation.ze.i.R) {
            this.zo = j2.e();
            this.r5 = this.rB.player.age;
            this.B = -1000000000;
        } else {
            ++this.rl;
        }
    }

    private boolean c(p p2) {
        int n2 = this.rB.player.age;
        int n3 = this.zo;
        BlockPos blockPos = p2.P(n3);
        this.S2();
        Object object = this.rB.currentScreen;
        if (!(object instanceof CrafterScreen)) {
            if (n2 - this.r5 <= 50) {
                this.L("Waiting for the crafter at " + blockPos.toShortString() + " to open");
                return true;
            }
            this.zo = null;
            this.T(n3, "the crafter did not open");
            return false;
        }
        CrafterScreen crafterScreen = (CrafterScreen)object;
        if (this.B == -1000000000) {
            this.B = n2;
        }
        if (n2 - this.r5 > 100) {
            this.zo = null;
            this.rB.player.closeHandledScreen();
            this.T(n3, "could not set the crafter's slots");
            return true;
        }
        this.L("Setting the crafter's slots at " + blockPos.toShortString());
        if (n2 - this.B < 6 || n2 - this.W < 4) {
            return true;
        }
        object = (CrafterScreenHandler)crafterScreen.getScreenHandler();
        int[] nArray = p2.C.get(n3);
        for (int i2 = 0; i2 < 9; ++i2) {
            boolean bl;
            boolean bl2 = bl = Arrays.binarySearch(nArray, i2) >= 0;
            if (((CrafterScreenHandler)object).isSlotDisabled(i2) == bl) continue;
            if (bl && !((ScreenHandler)object).getSlot(i2).getStack().isEmpty()) {
                this.zo = null;
                this.rB.player.closeHandledScreen();
                this.T(n3, "a crafter slot to disable holds an item");
                return true;
            }
            ((CrafterScreenHandler)object).setSlotEnabled(i2, !bl);
            this.rB.interactionManager.slotChangedState(i2, ((CrafterScreenHandler)object).syncId, !bl);
            this.W = n2;
            return true;
        }
        this.zQ.add(n3);
        this.zo = null;
        this.rB.player.closeHandledScreen();
        this.zd = n2;
        BlacklistLog.info((String)this.SU(), (String)"Crafter at {}: disabled slots {}", (Object[])new Object[]{blockPos.toShortString(), Arrays.toString(nArray)});
        return true;
    }

    private int r(Item item2) {
        PlayerInventory playerInventory = this.rB.player.getInventory();
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!playerInventory.getStack(i2).isOf(item2)) continue;
            return i2;
        }
        return -1;
    }

    private boolean f(int n2) {
        PlayerInventory playerInventory = this.rB.player.getInventory();
        if (playerInventory.getSelectedSlot() != n2) {
            playerInventory.setSelectedSlot(n2);
            this.x = n2;
            this.Uk = this.rB.player.age;
            return false;
        }
        if (this.x != n2) {
            this.x = n2;
            this.Uk = this.rB.player.age;
        }
        return this.rB.player.age - this.Uk >= 3;
    }

    private void U(Item item2) {
        b.j j2 = this.XA;
        if (!((Boolean)this.jH.getValue()).booleanValue()) {
            this.Sn();
            this.y("put " + com.blacklist.loader.features.automation.ze.t(item2) + " in your hotbar (Refill Hotbar is off)");
            this.T(j2.e(), "not in the hotbar");
            return;
        }
        if (this.u(item2) != -2) {
            return;
        }
        this.Sn();
        if (this.U3.startsWith("make room")) {
            this.y(this.U3);
        }
        this.T(j2.e(), this.U3.startsWith("make room") ? "no hotbar room" : this.U3);
    }

    private int u(Item item2) {
        int n2;
        int n3;
        int n4 = this.r(item2);
        if (n4 >= 0) {
            return n4;
        }
        PlayerInventory playerInventory = this.rB.player.getInventory();
        int n5 = -1;
        for (n3 = 9; n3 < 36; ++n3) {
            if (!playerInventory.getStack(n3).isOf(item2)) continue;
            n5 = n3;
            break;
        }
        if (n5 < 0) {
            this.U3 = "no " + com.blacklist.loader.features.automation.ze.t(item2) + " left";
            return -2;
        }
        n3 = -1;
        for (int i2 = 0; i2 < 9 && n3 < 0; ++i2) {
            if (!playerInventory.getStack(i2).isEmpty()) continue;
            n3 = i2;
        }
        Map<Item, Integer> map = this.St();
        for (n2 = 0; n2 < 9 && n3 < 0; ++n2) {
            ItemStack itemStack = playerInventory.getStack(n2);
            if (!(itemStack.getItem() instanceof BlockItem) || map.containsKey(itemStack.getItem()) || n2 == playerInventory.getSelectedSlot()) continue;
            n3 = n2;
        }
        n2 = Integer.MAX_VALUE;
        if (n3 < 0) {
            for (int i3 = 0; i3 < 9; ++i3) {
                int n6;
                ItemStack itemStack2 = playerInventory.getStack(i3);
                if (!(itemStack2.getItem() instanceof BlockItem) || itemStack2.isOf(item2) || i3 == playerInventory.getSelectedSlot() || (n6 = map.getOrDefault(itemStack2.getItem(), 0).intValue()) >= n2) continue;
                n2 = n6;
                n3 = i3;
            }
        }
        if (n3 < 0) {
            this.U3 = "make room in your hotbar for " + com.blacklist.loader.features.automation.ze.t(item2) + " (an empty slot, or a block)";
            return -2;
        }
        this.XS = Vec3d.ZERO;
        this.Uz = false;
        if (this.rB.player.getVelocity().horizontalLengthSquared() > 1.0E-4) {
            this.T = -1000000000;
            this.L("Stopping to move a block into the hotbar");
            return -1;
        }
        if (this.T == -1000000000) {
            this.T = this.rB.player.age;
        }
        if (this.rB.player.age - this.T < 4 || this.rB.player.age - this.zC < 4) {
            this.L("Moving " + com.blacklist.loader.features.automation.ze.t(item2) + " into the hotbar");
            return -1;
        }
        this.P(n5, n3);
        BlacklistLog.debug((String)this.SU(), (String)"Moved {} from inventory slot {} to hotbar slot {}", (Object[])new Object[]{com.blacklist.loader.features.automation.ze.t(item2), n5, n3 + 1});
        this.L("Moved " + com.blacklist.loader.features.automation.ze.t(item2) + " into hotbar slot " + (n3 + 1));
        return -1;
    }

    private void P(int n2, int n3) {
        PlayerScreenHandler playerScreenHandler = this.rB.player.playerScreenHandler;
        this.rB.interactionManager.clickSlot(playerScreenHandler.syncId, n2, n3, SlotActionType.SWAP, this.rB.player);
        this.zC = this.rB.player.age;
        this.T = -1000000000;
    }

    private Map<Item, Integer> St() {
        p p2 = this.Un;
        HashMap<Item, Integer> hashMap = new HashMap<Item, Integer>();
        if (p2 == null) {
            return hashMap;
        }
        for (int i2 = 0; i2 < p2.D; ++i2) {
            BlockItem blockItem;
            if (p2.y(i2) != q.r.y || p2.g(i2) == null || p2.W(i2) || (blockItem = com.blacklist.loader.features.automation.q.d(p2.g(i2))) == null) continue;
            hashMap.merge(blockItem, 1, Integer::sum);
        }
        return hashMap;
    }

    private void T(p p2, b.f f2) {
        BlockPos blockPos = this.Sj();
        b.j j2 = f2.q();
        BlockPos blockPos2 = new BlockPos(j2.b(), j2.k(), j2.i());
        if (!this.jr.W() || !blockPos2.equals(this.Xa) && this.rB.player.age - this.XK > 20 || this.rB.player.age - this.XK > 100) {
            int n2;
            Object object;
            this.XK = this.rB.player.age;
            this.Xa = blockPos2;
            this.jD = f2.c();
            com.blacklist.loader.features.automation.m.x x2 = new com.blacklist.loader.features.automation.m.x(Math.min(p2.K, blockPos.getX()) - 10, Math.min(p2.h, blockPos.getY()) - 6, Math.min(p2.r, blockPos.getZ()) - 10, Math.max(p2.L, blockPos.getX()) + 10, Math.max(p2.G, blockPos.getY()) + 6, Math.max(p2.S, blockPos.getZ()) + 10);
            com.blacklist.loader.features.automation.m.q q2 = com.blacklist.loader.features.automation.m.z(new z6(blockState -> -1, false), blockPos.getX(), blockPos.getY(), blockPos.getZ(), com.blacklist.loader.features.automation.m.s.q(f2.b(), j2.b(), j2.k() - 1, j2.i(), this.g()), x2, com.blacklist.loader.features.automation.m.a.f(16000));
            if (!q2.N() || q2.A().isEmpty()) {
                this.jr.h();
                if (this.Se()) {
                    this.m(this.UC);
                    return;
                }
                BlacklistLog.debug((String)this.SU(), (String)"No route to stand within reach of {} ({} cells searched)", (Object[])new Object[]{blockPos2.toShortString(), q2.r()});
                if (((Boolean)this.rt.getValue()).booleanValue() && this.rU == null && this.C(p2, f2)) {
                    return;
                }
                if (((Boolean)this.rt.getValue()).booleanValue() && this.rU == null && this.x(p2, f2.c())) {
                    return;
                }
                if (((Boolean)this.rt.getValue()).booleanValue() && this.rU == null && this.f(p2, f2)) {
                    return;
                }
                for (b.j j3 : f2.c()) {
                    this.T(j3.e(), "no way to walk within reach");
                }
                return;
            }
            if (this.Ss() && this.UC.z().isEmpty() && this.zB != null && q2.A().stream().anyMatch(r10 -> r10.t() < this.UC.a() - 1) && ((com.blacklist.loader.features.automation.m.q)(object = com.blacklist.loader.features.automation.m.z(new z6(blockState -> -1, false), this.zB.o(), this.zB.B(), this.zB.J(), com.blacklist.loader.features.automation.m.s.q(f2.b(), j2.b(), j2.k() - 1, j2.i(), this.g()), x2, com.blacklist.loader.features.automation.m.a.f(16000)))).N()) {
                this.jr.h();
                BlacklistLog.debug((String)this.SU(), (String)"The spot for {} needs a drop off the build; the tower comes down first", (Object[])new Object[]{blockPos2.toShortString()});
                this.m(this.UC);
                return;
            }
            this.jr.Y(q2.A());
            this.jr.A();
            this.jA = 0.3 + this.rp.nextDouble() * 0.7;
            this.jN = this.rp.nextDouble() * Math.PI * 2.0;
            object = this.XT.getOrDefault(j2.e(), com.blacklist.loader.features.automation.ze.i.x) == com.blacklist.loader.features.automation.ze.i.x ? com.blacklist.loader.features.automation.q.d(p2.g(j2.e())) : null;
            int n3 = n2 = object == null ? -1 : this.r((Item)object);
            if (n2 >= 0) {
                this.rB.player.getInventory().setSelectedSlot(n2);
            }
            com.blacklist.loader.features.automation.m.r r11 = q2.A().getLast();
            this.jW = new BlockPos(r11.s(), r11.t(), r11.J());
            BlacklistLog.debug((String)this.SU(), (String)"Route of {} steps to {} for {}", (Object[])new Object[]{q2.A().size(), this.jW.toShortString(), blockPos2.toShortString()});
        }
        this.Nx();
    }

    private void Nx() {
        com.blacklist.loader.features.automation.y.j j2 = this.jr.d(this.g(), blockState -> -1, (Boolean)this.wV.getValue());
        this.XS = this.jr.q();
        this.z2 = this.jr.Z() || this.m();
        this.Uz = this.jr.s() || (Boolean)this.Uw.getValue() != false && this.u() && !this.jr.L().isEmpty() && this.jr.L().getFirst().l() == m.i.t;
        this.r3 = this.jr.v() && !this.Uz;
        this.L("Walking to " + (this.Xa == null ? "the next block" : this.Xa.toShortString()));
        if (j2 == y.j.q) {
            this.jr.h();
            this.zr = 0;
            this.z7 = 12;
            this.r8 = true;
            BlockPos blockPos = this.Sj();
            this.ro.U(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        } else if (j2 == y.j.S) {
            BlacklistLog.debug((String)this.SU(), (String)"Route stuck: {}", (Object[])new Object[]{this.jr.K()});
            this.jr.h();
            if (this.rU == com.blacklist.loader.features.automation.ze.s.C) {
                this.t("stuck on the way to it");
                return;
            }
            if (this.rF == com.blacklist.loader.features.automation.ze.t.e) {
                this.V("stuck on the way to it");
                return;
            }
            if (this.rF == com.blacklist.loader.features.automation.ze.t.D) {
                return;
            }
            if (this.jW != null) {
                this.ro.K(this.jW.getX(), this.jW.getY(), this.jW.getZ());
            }
            if (++this.zr >= 3) {
                this.zr = 0;
                for (b.j j3 : this.jD) {
                    this.T(j3.e(), "stuck on the way");
                }
            }
        }
    }

    private void SQ() {
        --this.z7;
        if (!this.Uu) {
            if (this.rB.player.getVelocity().horizontalLength() < 0.03) {
                this.z7 = 0;
            }
            this.L("Stopping");
            return;
        }
        if (this.z7 <= 0) {
            this.Uu = false;
        }
        BlockPos blockPos = this.Sj();
        Vec3d vec3d = Vec3d.ofBottomCenter(blockPos);
        Vec3d vec3d2 = vec3d.subtract(this.rB.player.getEntityPos()).multiply(1.0, 0.0, 1.0);
        double d2 = this.rB.player.getVelocity().horizontalLength();
        if (vec3d2.length() < 0.12 && d2 < 0.01) {
            this.z7 = 0;
            this.Uu = false;
            return;
        }
        double d3 = vec3d2.lengthSquared() < 1.0E-6 ? 0.0 : this.rB.player.getVelocity().multiply(1.0, 0.0, 1.0).dotProduct(vec3d2.normalize());
        this.Uz = true;
        this.XS = this.z9.walk(vec3d2.length(), d3, InteractionController.canAim((Module)this.tV)) ? vec3d2 : Vec3d.ZERO;
        this.L("Stopping on the spot");
    }

    private boolean m() {
        int n2 = this.rB.player.age;
        if (!(this.jr.F() && this.jr.v() && this.rB.player.isSprinting() && this.rB.player.isOnGround())) {
            return false;
        }
        if (!this.rB.world.isSpaceEmpty(this.rB.player, this.rB.player.getBoundingBox().offset(0.0, 1.3, 0.0))) {
            return false;
        }
        if (this.zv != -1000000000 && n2 < this.zv) {
            ++this.X5;
            return true;
        }
        if (this.X8 != -1000000000 && n2 < this.X8) {
            return false;
        }
        this.X8 = n2 + 30 + this.rp.nextInt(110);
        if (this.rp.nextInt(100) >= 60) {
            return false;
        }
        this.zv = n2 + 12 + this.rp.nextInt(45);
        ++this.X5;
        return true;
    }

    private void SZ() {
        float f2 = this.rB.player.getYaw();
        float f3 = Float.isNaN(this.z6) ? 0.0f : MathHelper.wrapDegrees(f2 - this.z6);
        this.z6 = f2;
        this.U = Math.max(this.U, Math.abs(f3));
        if (Math.abs(f3) > 26.0f && this.UP < 12) {
            ++this.UP;
            BlacklistLog.info((String)this.SU(), (String)"Sharp turn of {} degrees in one tick while: {} (rotation owner {})", (Object[])new Object[]{String.format(Locale.ROOT, "%.1f", Float.valueOf(f3)), this.Sq(), RotationController.hasOwner() && RotationController.owns((RotationController.Owner)RotationController.Owner.BOT) ? "bot" : "other"});
        }
        if (Math.abs(f3) > 6.0f && Math.abs(this.jO) > 6.0f && Math.signum(f3) != Math.signum(this.jO)) {
            ++this.zi;
        }
        this.jO = f3;
    }

    private void SC() {
        if (((Boolean)this.Uw.getValue()).booleanValue() && this.rB.player.isOnGround() && this.u()) {
            this.Uz = true;
        }
    }

    private boolean u() {
        BlockPos blockPos = this.Sj();
        for (Direction direction2 : Direction.Type.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction2);
            if (!this.R(blockPos2) || !this.R(blockPos2.down()) || !this.R(blockPos2.down(2))) continue;
            return true;
        }
        for (int[] object : new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
            BlockPos blockPos3 = blockPos.add((int)object[0], 0, (int)object[1]);
            if (!this.R(blockPos3) || !this.R(blockPos3.down()) || !this.R(blockPos3.down(2))) continue;
            return true;
        }
        return false;
    }

    private boolean R(BlockPos blockPos) {
        BlockState blockState = this.rB.world.getBlockState(blockPos);
        return blockState.getCollisionShape(this.rB.world, blockPos).isEmpty();
    }

    private Item S0() {
        Item item2 = this.Sv();
        return item2 == null || this.Un != null && com.blacklist.loader.features.automation.ze.C(this.Un, item2) ? null : item2;
    }

    private Item Sv() {
        return switch ((String)this.r1.getValue()) {
            case "Cobblestone" -> Items.COBBLESTONE;
            case "Netherrack" -> Items.NETHERRACK;
            case "Cobbled Deepslate" -> Items.COBBLED_DEEPSLATE;
            case "Custom" -> this.Nd();
            default -> Items.DIRT;
        };
    }

    private Item Nd() {
        String string = ((String)this.N.getValue()).trim().toLowerCase(Locale.ROOT);
        if (!string.equals(this.X1)) {
            Identifier identifier;
            this.X1 = string;
            this.UZ = null;
            this.rK = "";
            Identifier identifier2 = string.isEmpty() ? null : (identifier = Identifier.tryParse((String)(string.contains(":") ? string : "minecraft:" + string)));
            if (string.isEmpty()) {
                this.rK = "Custom Pillar Block is empty; type a block such as oak_planks or press Use held block";
            } else if (identifier == null || !Registries.ITEM.containsId(identifier)) {
                this.rK = "no block is called " + string + " (Custom Pillar Block)";
            } else {
                Item item2 = Registries.ITEM.get(identifier);
                String string2 = com.blacklist.loader.features.automation.ze.Y(item2);
                if (string2 == null) {
                    this.UZ = item2;
                } else {
                    this.rK = com.blacklist.loader.features.automation.ze.t(item2) + " " + string2 + " (Custom Pillar Block)";
                }
            }
            if (!this.rK.isEmpty()) {
                BlacklistLog.info((String)this.SU(), (String)"Custom Pillar Block '{}' cannot be used: {}", (Object[])new Object[]{string, this.rK});
            } else {
                BlacklistLog.debug((String)this.SU(), (String)"Custom Pillar Block is {}", (Object[])new Object[]{com.blacklist.loader.features.automation.ze.t(this.UZ)});
            }
        }
        return this.UZ;
    }

    public static String Y(Item item2) {
        if (!(item2 instanceof BlockItem)) {
            return "is not a block";
        }
        BlockItem blockItem = (BlockItem)item2;
        BlockState blockState = blockItem.getBlock().getDefaultState();
        EmptyBlockView emptyBlockView = EmptyBlockView.INSTANCE;
        if (com.blacklist.loader.features.automation.q.e(blockState)) {
            return "falls when nothing is under it";
        }
        if (blockState.hasBlockEntity()) {
            return "is a container or another block that holds data";
        }
        if (blockState.getHardness(emptyBlockView, BlockPos.ORIGIN) < 0.0f) {
            return "cannot be broken";
        }
        if (!Block.isShapeFullCube(blockState.getCollisionShape(emptyBlockView, BlockPos.ORIGIN))) {
            return "is not a full solid block";
        }
        return null;
    }

    private String S7() {
        Item item2 = this.Sv();
        if (item2 == null) {
            return this.rK;
        }
        return "the build uses " + com.blacklist.loader.features.automation.ze.t(item2).toLowerCase(Locale.ROOT) + "; pick another Pillar Block for temporary pillars";
    }

    private String SH() {
        if (!((Boolean)this.rt.getValue()).booleanValue()) {
            return "Temporary Pillars are off.";
        }
        Item item2 = this.Sv();
        if (item2 == null) {
            return this.rK + ".";
        }
        return this.S0() == null ? "The schematic uses " + com.blacklist.loader.features.automation.ze.t(item2) + "; pick another pillar block." : "Pillars, supports and walkways use " + com.blacklist.loader.features.automation.ze.t(item2) + ".";
    }

    private String SG() {
        if (!this.Sx()) {
            return "Join a world first.";
        }
        ItemStack itemStack = this.rB.player.getMainHandStack();
        if (itemStack.isEmpty()) {
            return "Hold the block you want for pillars first.";
        }
        Item item2 = itemStack.getItem();
        String string = com.blacklist.loader.features.automation.ze.Y(item2);
        if (string != null) {
            return com.blacklist.loader.features.automation.ze.t(item2) + " " + string + ".";
        }
        if (this.Un != null && com.blacklist.loader.features.automation.ze.C(this.Un, item2)) {
            return "The schematic uses " + com.blacklist.loader.features.automation.ze.t(item2) + "; hold a block it does not use.";
        }
        if (!(!this.rV || this.Uc.isEmpty() && this.zb.isEmpty() && this.X9.isEmpty() && this.XC.isEmpty())) {
            return "Wait until the temporary blocks standing now are gone, then change the pillar block.";
        }
        Identifier identifier = Registries.ITEM.getId(item2);
        this.N.setValue(identifier.getNamespace().equals("minecraft") ? identifier.getPath() : identifier.toString());
        this.r1.setValue("Custom");
        this.SO();
        BlacklistLog.info((String)this.SU(), (String)"Pillar Block set to Custom: {}", (Object[])new Object[]{identifier});
        return "Pillars, supports and walkways now use " + com.blacklist.loader.features.automation.ze.t(item2) + ".";
    }

    private static boolean C(p p2, Item item2) {
        for (BlockState blockState : p2.b) {
            if (blockState == null || com.blacklist.loader.features.automation.q.d(blockState) != item2) continue;
            return true;
        }
        return false;
    }

    private boolean x(p p2, List<b.j> list) {
        if (this.rF != null) {
            return false;
        }
        Item item2 = this.S0();
        if (item2 == null) {
            this.y(this.S7());
            return false;
        }
        BlockPos blockPos = this.Sj();
        if (this.UQ > this.zU) {
            this.jJ.clear();
        }
        HashSet<Long> hashSet = new HashSet<Long>(this.rP);
        hashSet.addAll(this.jJ);
        list = list.stream().filter(j2 -> !this.jf.contains(j2.e())).toList();
        if (list.isEmpty()) {
            return false;
        }
        b.l l5 = com.blacklist.loader.features.automation.b.K(new z6(blockState -> -1, false), list, this.I(p2, 2), blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.g(), ((Double)this.G.getValue()).intValue(), p2::J, (j2, n2, n3, n4) -> this.B(p2, j2, n2, n3, n4), hashSet, 600);
        if (l5 == null) {
            BlacklistLog.debug((String)this.SU(), (String)"No pillar reaches {} blocks", (Object[])new Object[]{list.size()});
            this.n(p2, list.getFirst());
            return false;
        }
        if (this.s(item2) < l5.s()) {
            this.Uy = l5.s();
            return true;
        }
        this.jZ = l5;
        this.rU = com.blacklist.loader.features.automation.ze.s.C;
        this.jh = this.UD = this.rB.player.age;
        this.jr.h();
        this.jD = List.of();
        BlacklistLog.debug((String)this.SU(), (String)"Planned a pillar of {} at {} {} {}", (Object[])new Object[]{l5.s(), l5.o(), l5.B(), l5.J()});
        return true;
    }

    private void n(p p2, b.j j2) {
        int n2;
        int n3;
        int n4;
        int n5;
        int n6;
        if (!this.r4.add(j2.e())) {
            return;
        }
        BlockState blockState2 = p2.g(j2.e());
        ItemStack itemStack = this.N(com.blacklist.loader.features.automation.q.d(blockState2));
        if (itemStack.isEmpty()) {
            return;
        }
        z6 z62 = new z6(blockState -> -1, false);
        BlockPos blockPos = new BlockPos(j2.b(), j2.k(), j2.i());
        int n7 = (int)Math.floor(this.g());
        int n8 = ((Double)this.G.getValue()).intValue();
        TreeMap<String, Integer> treeMap = new TreeMap<String, Integer>();
        String string = null;
        for (int i2 = -n7; i2 <= n7; ++i2) {
            block1: for (int i3 = -n7; i3 <= n7; ++i3) {
                if (i2 == 0 && i3 == 0 || (double)(i2 * i2 + i3 * i3) > this.g() * this.g()) continue;
                n6 = j2.b() + i2;
                n5 = j2.i() + i3;
                n4 = Integer.MIN_VALUE;
                for (n3 = j2.k(); n3 >= j2.k() - n8 - 3; --n3) {
                    if (!z62.B(n6, n3, n5) || !z62.k(n6, n3 - 1, n5) || !z62.p(n6, n3, n5) || !z62.p(n6, n3 + 1, n5)) continue;
                    n4 = n3;
                    break;
                }
                if (n4 == Integer.MIN_VALUE) {
                    treeMap.merge("no ground", 1, Integer::sum);
                    continue;
                }
                for (n3 = 1; n3 <= Math.min(n8, j2.k() - n4 + 1); ++n3) {
                    if (!com.blacklist.loader.features.automation.b.j(z62, n6, n4, n5, n3, p2::J, j2.k())) {
                        treeMap.merge("column taken", 1, Integer::sum);
                        if (string != null) continue block1;
                        for (n2 = n4; n2 <= n4 + n3 + 1 && string == null; ++n2) {
                            if (z62.p(n6, n2, n5) && !p2.J(n6, n2, n5)) continue;
                            string = n6 + " " + n2 + " " + n5 + (z62.p(n6, n2, n5) ? " (a cell of the build)" : " (solid)") + " from ground " + n4;
                        }
                        continue block1;
                    }
                    String string2 = com.blacklist.loader.features.automation.q.O((Module)this.tV, this.rB.player, itemStack, blockPos, blockState2, new Vec3d((double)n6 + 0.5, (double)(n4 + n3) + 1.62, (double)n5 + 0.5), this.g() - 0.3);
                    treeMap.merge(string2 == null ? "would work" : string2, 1, Integer::sum);
                }
            }
        }
        StringBuilder stringBuilder = new StringBuilder();
        if (com.blacklist.loader.features.automation.q.n(blockState2)) {
            Direction direction2 = blockState2.get(Properties.FACING);
            stringBuilder.append("; below ").append(this.rB.world.getBlockState(blockPos.down()).getBlock().getName().getString());
            block5: for (n6 = 1; n6 <= 4; ++n6) {
                n5 = j2.b() + direction2.getOffsetX() * n6;
                n4 = j2.i() + direction2.getOffsetZ() * n6;
                stringBuilder.append("; ").append(n6).append(" out: ").append(this.rB.world.getBlockState(new BlockPos(n5, j2.k(), n4)).getBlock().getName().getString());
                for (n3 = j2.k(); n3 >= j2.k() - n8 - 3; --n3) {
                    if (!z62.B(n5, n3, n4) || !z62.k(n5, n3 - 1, n4) || !z62.p(n5, n3, n4) || !z62.p(n5, n3 + 1, n4)) continue;
                    for (n2 = 0; n2 <= Math.min(n8, j2.k() - n3 + 1); ++n2) {
                        String string3 = com.blacklist.loader.features.automation.q.O((Module)this.tV, this.rB.player, itemStack, blockPos, blockState2, new Vec3d((double)n5 + 0.5, (double)(n3 + n2) + 1.62, (double)n4 + 0.5), this.g() - 0.3);
                        stringBuilder.append(" h").append(n2).append('=').append(string3 == null ? "ok" : string3).append(com.blacklist.loader.features.automation.b.j(z62, n5, n3, n4, Math.max(1, n2), p2::J, j2.k()) ? "" : "(taken)");
                    }
                    continue block5;
                }
            }
        }
        if (string != null) {
            stringBuilder.append("; first column taken at ").append(string);
        }
        BlacklistLog.debug((String)this.SU(), (String)"Why no tower for {} at {}: {}{}", (Object[])new Object[]{blockState2.getBlock().getName().getString(), blockPos.toShortString(), treeMap, stringBuilder});
    }

    private boolean B(p p2, b.j j2, int n2, int n3, int n4) {
        return (!this.zY.contains(j2.e()) || !p2.G().Y(n2, n4)) && this.q(p2, j2, n2, n3, n4);
    }

    private boolean f(p p2, b.f f2) {
        if (this.rF != null || this.UC != null) {
            return false;
        }
        Item item2 = this.S0();
        if (item2 == null) {
            return false;
        }
        if (this.UQ > this.zU) {
            this.jJ.clear();
        }
        HashSet<Long> hashSet = new HashSet<Long>(this.rP);
        hashSet.addAll(this.jJ);
        b.l l5 = com.blacklist.loader.features.automation.b.c(new z6(blockState -> -1, false), f2.b(), f2.c(), ((Double)this.G.getValue()).intValue(), p2::J, hashSet);
        if (l5 == null) {
            return false;
        }
        if (this.s(item2) < l5.s()) {
            this.Uy = l5.s();
            return true;
        }
        this.jZ = l5;
        this.rU = com.blacklist.loader.features.automation.ze.s.C;
        this.jh = this.UD = this.rB.player.age;
        this.jr.h();
        this.jD = List.of();
        this.UC = new b.g(List.of(), l5.o(), l5.d(), l5.J(), List.copyOf(f2.c()), Set.of());
        this.z3.add(this.UC);
        BlacklistLog.info((String)this.SU(), (String)"Tower of {} at {} {} {} leads across the build to spots the ground cannot reach", (Object[])new Object[]{l5.s(), l5.o(), l5.B(), l5.J()});
        return true;
    }

    private List<b.j> I(p p2, int n2) {
        ArrayList<b.j> arrayList = new ArrayList<b.j>();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int n3 = Math.min(this.E + n2, p2.V.length - 1);
        for (int i2 = p2.V[this.E]; i2 < p2.V[n3]; ++i2) {
            int n4 = p2.Z[i2];
            if (p2.g(n4) == null || p2.a[p2.N[n4]] != null || p2.W(n4) || this.rT.contains(n4) || this.XW.contains(n4) || this.h(p2, n4, mutable) != q.r.y) continue;
            arrayList.add(new b.j(mutable.getX(), mutable.getY(), mutable.getZ(), n4));
        }
        return arrayList;
    }

    private boolean Q(p p2, z6 z62, BlockPos blockPos, double d2) {
        ArrayList<b.j> arrayList = new ArrayList<b.j>();
        int n5 = p2.h + this.E;
        for (b.j j3 : this.I(p2, 65)) {
            if (j3.k() <= n5) continue;
            arrayList.add(j3);
        }
        for (int i2 = n5 + 1; i2 <= n5 + 64; ++i2) {
            b.f f2;
            int n6 = i2;
            List<b.j> list = this.U(p2, arrayList.stream().filter(j2 -> j2.k() == n6).toList());
            if (list.isEmpty() || (f2 = com.blacklist.loader.features.automation.b.g(z62, list, this.zY, blockPos.getX(), blockPos.getY(), blockPos.getZ(), d2, p2.G(), j2 -> this.S(p2, (b.j)j2), (j2, n2, n3, n4) -> this.r(p2, j2) != null, (j2, n2, n3, n4) -> this.q(p2, j2, n2, n3, n4), 120, false, this.ro.z(), this.Xl, false)).k() == null) continue;
            this.XT.put(f2.k().e(), com.blacklist.loader.features.automation.ze.i.x);
            this.a(p2, f2.k());
            return true;
        }
        return false;
    }

    private boolean P(p p2) {
        Item item2 = this.S0();
        if (item2 == null || !((Boolean)this.rt.getValue()).booleanValue()) {
            return false;
        }
        Block block2 = com.blacklist.loader.features.automation.ze.f(item2);
        BlockPos blockPos = this.Sj();
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        BlockPos blockPos2 = blockPos.down();
        while (arrayList.size() < 16 && this.rB.world.getBlockState(blockPos2).isOf(block2) && !p2.J(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()) && this.l(blockPos2) >= 2) {
            arrayList.add(blockPos2);
            blockPos2 = blockPos2.down();
        }
        if (arrayList.size() < 3 || this.R(blockPos2)) {
            return false;
        }
        Collections.reverse(arrayList);
        this.Uc.clear();
        this.Uc.addAll(arrayList);
        this.jZ = new b.l(blockPos.getX(), blockPos2.getY() + 1, blockPos.getZ(), arrayList.size(), List.of());
        this.rU = com.blacklist.loader.features.automation.ze.s.u;
        this.X0 = this.UQ;
        this.jG = this.UQ;
        this.N("you are standing on a tower left from an earlier run; it is used and then dug away.");
        BlacklistLog.info((String)this.SU(), (String)"Took over the leftover tower of {} at {}", (Object[])new Object[]{arrayList.size(), ((BlockPos)arrayList.getFirst()).toShortString()});
        return true;
    }

    private int l(BlockPos blockPos) {
        int n2 = 0;
        for (Direction direction2 : Direction.Type.HORIZONTAL) {
            if (!this.R(blockPos.offset(direction2))) continue;
            ++n2;
        }
        return n2;
    }

    private boolean W() {
        BlockPos blockPos = this.Sj();
        return !com.blacklist.loader.features.automation.b.q(new z6(blockState -> -1, false), blockPos.getX(), blockPos.getY(), blockPos.getZ(), new z.l(blockPos.getX() - 3, blockPos.getY() - 3, blockPos.getZ() - 3, blockPos.getX() + 3, blockPos.getY() + 3, blockPos.getZ() + 3));
    }

    private boolean a(p p2, List<b.j> list) {
        Item item2 = this.S0();
        if (item2 == null || this.jZ == null || list.isEmpty()) {
            return false;
        }
        int n5 = com.blacklist.loader.features.automation.b.q(new z6(blockState -> -1, false), list, this.jZ, ((Double)this.G.getValue()).intValue(), this.s(item2), p2::J, (j2, n2, n3, n4) -> this.B(p2, j2, n2, n3, n4));
        if (n5 == 0) {
            return false;
        }
        BlacklistLog.info((String)this.SU(), (String)"Raising the pillar at {} {} from {} to {} for the next blocks", (Object[])new Object[]{this.jZ.o(), this.jZ.J(), this.jZ.s(), n5});
        this.jZ = new b.l(this.jZ.o(), this.jZ.B(), this.jZ.J(), n5, this.jZ.V());
        this.rU = com.blacklist.loader.features.automation.ze.s.M;
        this.UD = this.rB.player.age;
        return true;
    }

    private boolean W(p p2, List<b.j> list) {
        int[] nArray;
        Item item2 = this.S0();
        if (item2 == null || this.XC.size() >= 24 || this.s(item2) == 0) {
            return false;
        }
        if (this.UQ != this.ju) {
            this.ju = this.UQ;
            this.zG = 0;
        }
        if (this.zG >= 3) {
            return false;
        }
        ++this.zG;
        BlockPos blockPos = this.Sj();
        ArrayList<b.j> arrayList = new ArrayList<b.j>();
        for (b.j object2 : this.I(p2, 2)) {
            if (!this.S(p2, object2)) continue;
            arrayList.add(object2);
        }
        HashSet hashSet = new HashSet();
        for (Object object : this.XC) {
            hashSet.add(com.blacklist.loader.features.automation.m.L(((Vec3i)object).getX(), 0, ((Vec3i)object).getZ()));
        }
        if (this.jZ != null) {
            hashSet.add(com.blacklist.loader.features.automation.m.L(this.jZ.o(), 0, this.jZ.J()));
        }
        if ((nArray = com.blacklist.loader.features.automation.b.t(new z6(blockState -> -1, false), arrayList, blockPos.getX(), blockPos.getY(), blockPos.getZ(), 3, this.g(), p2::J, (j2, n2, n3, n4) -> this.B(p2, j2, n2, n3, n4), hashSet)) == null) {
            return false;
        }
        for (Direction direction2 : Direction.Type.HORIZONTAL) {
            if (direction2.getOffsetX() != nArray[0] || direction2.getOffsetZ() != nArray[1]) continue;
            this.rO = direction2;
        }
        this.Uj = blockPos.down().offset(this.rO);
        this.rU = com.blacklist.loader.features.automation.ze.s.q;
        this.XL = this.rB.player.age;
        BlacklistLog.info((String)this.SU(), (String)"Stepping {} along the top instead of digging down, {} blocks still to place up here ({} walkway blocks so far)", (Object[])new Object[]{this.rO.getId(), arrayList.size(), this.XC.size()});
        return true;
    }

    private void s(String string) {
        BlacklistLog.info((String)this.SU(), (String)"Walkway stopped: {}", (Object[])new Object[]{string});
        PlacementControl.cancel((Module)this.tV);
        this.Uj = null;
        this.rU = com.blacklist.loader.features.automation.ze.s.u;
        this.H(string);
    }

    private void Sf() {
        Item item2 = this.S0();
        if (item2 == null || this.rB.player.age - this.XL > 120) {
            this.s("a walkway block did not go down");
            return;
        }
        if (!PlacementControl.replaceable((BlockPos)this.Uj)) {
            this.XC.add(this.Uj);
            this.rU = com.blacklist.loader.features.automation.ze.s.A;
            this.XL = this.rB.player.age;
            return;
        }
        this.Uz = true;
        if (!this.rB.player.isOnGround()) {
            return;
        }
        int n2 = this.u(item2);
        if (n2 == -2) {
            this.s("no " + com.blacklist.loader.features.automation.ze.t(item2) + " left");
            return;
        }
        if (n2 < 0 || !this.f(n2)) {
            this.L("Taking out " + com.blacklist.loader.features.automation.ze.t(item2) + " for the walkway");
            return;
        }
        BlockPos blockPos = this.Uj.offset(this.rO.getOpposite());
        Vec3d vec3d = Vec3d.ofCenter(blockPos);
        double d2 = this.rO.getOffsetX();
        double d3 = this.rO.getOffsetZ();
        double d4 = (this.rB.player.getX() - vec3d.x) * d2 + (this.rB.player.getZ() - vec3d.z) * d3;
        double d5 = d3 != 0.0 ? vec3d.x - this.rB.player.getX() : 0.0;
        double d6 = d2 != 0.0 ? vec3d.z - this.rB.player.getZ() : 0.0;
        this.XS = d4 < 0.66 ? new Vec3d(d2 + d5, 0.0, d3 + d6) : new Vec3d(d5, 0.0, d6);
        Vec3d vec3d2 = this.rB.player.getEyePos();
        Vec3d vec3d3 = vec3d.add(d2 * 0.5, 0.3, d3 * 0.5);
        float f2 = this.rO.getOpposite().getPositiveHorizontalDegrees();
        float f3 = (float)Math.toDegrees(Math.atan2(vec3d2.y - vec3d3.y, Math.max(d4 - 0.5, 0.08)));
        this.aimPlacement(f2, f3);
        this.L("Laying a walkway block");
        if (d4 < 0.54) {
            return;
        }
        double d7 = this.g();
        BlockHitResult blockHitResult = PlacementControl.supportHitFrom((Module)this.tV, (Vec3d)vec3d2, (BlockPos)blockPos, (Vec3d)Vec3d.fromPolar(f3, f2), (double)d7);
        if (blockHitResult == null || blockHitResult.getSide() != this.rO) {
            return;
        }
        BlockPos blockPos2 = this.Uj;
        PlacementControl.requestPlaceAt((Module)this.tV, (BlockPos)blockPos2, (BlockHitResult)blockHitResult, (Item)item2, (double)d7, (boolean)true, () -> PlacementControl.replaceable((BlockPos)blockPos2) && !this.Su(), () -> PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos, (double)d7) && com.blacklist.loader.features.automation.q.l(this.rB.player, blockHitResult) && com.blacklist.loader.features.automation.q.i(this.rB.player, blockPos), bl -> {
            this.zd = this.rB.player.age;
        });
    }

    private void v() {
        if (this.rB.player.age - this.XL > 120) {
            this.s("could not step onto the walkway");
            return;
        }
        this.Uz = true;
        this.L("Stepping along the walkway");
        Vec3d vec3d = Vec3d.ofBottomCenter(this.Uj.up()).subtract(this.rB.player.getEntityPos()).multiply(1.0, 0.0, 1.0);
        if (vec3d.length() < 0.25) {
            this.Uj = null;
            this.rU = com.blacklist.loader.features.automation.ze.s.u;
            this.X0 = this.UQ;
            this.ro.F();
            return;
        }
        this.XS = vec3d;
    }

    private void SK() {
        BlockPos blockPos;
        p p2 = this.Un;
        if (p2 == null) {
            this.XC.clear();
            this.rU = com.blacklist.loader.features.automation.ze.s.n;
            return;
        }
        if (this.XC.isEmpty()) {
            NativeMining.release((Module)this.tV);
            this.rU = com.blacklist.loader.features.automation.ze.s.n;
            this.UD = this.rB.player.age;
            return;
        }
        if (this.rB.player.age - this.UD > 80) {
            NativeMining.release((Module)this.tV);
            BlacklistLog.info((String)this.SU(), (String)"Walkway could not be taken up from the top with {} blocks left at {}; sweeping them and the tower up instead", (Object[])new Object[]{this.XC.size(), this.XC.getFirst().toShortString()});
            BlacklistLog.info((String)this.SU(), (String)"Walkway stall: player {}, next block {}, on ground {}, speed {}, rotation owner other than the bot {}, keys tick {}, screen {}", (Object[])new Object[]{this.rB.player.getEntityPos(), this.XC.getLast().toShortString(), this.rB.player.isOnGround(), this.rB.player.getVelocity().horizontalLength(), RotationController.hasOwner() && !RotationController.owns((RotationController.Owner)RotationController.Owner.BOT), this.U2 == this.rB.player.age, this.rB.currentScreen != null});
            this.W(this.XC);
            this.W(this.Uc);
            this.jZ = null;
            this.rU = null;
            return;
        }
        this.Uz = true;
        Item item2 = this.S0();
        Block block2 = com.blacklist.loader.features.automation.ze.f(item2 == null ? Items.DIRT : item2);
        BlockPos blockPos2 = this.XC.getLast();
        BlockPos blockPos3 = this.XC.size() >= 2 ? this.XC.get(this.XC.size() - 2) : (blockPos = this.Uc.isEmpty() ? null : this.Uc.getLast());
        if (blockPos == null) {
            this.XC.clear();
            return;
        }
        Vec3d vec3d = Vec3d.ofBottomCenter(blockPos.up()).subtract(this.rB.player.getEntityPos()).multiply(1.0, 0.0, 1.0);
        if (this.rB.player.isOnGround() && this.rB.player.getY() < (double)blockPos.getY() + 0.5) {
            NativeMining.release((Module)this.tV);
            BlacklistLog.info((String)this.SU(), (String)"Fell off the walkway at {} with {} blocks left; sweeping them and the tower up instead", (Object[])new Object[]{this.Sj().toShortString(), this.XC.size()});
            this.W(this.XC);
            this.W(this.Uc);
            this.jZ = null;
            this.rU = null;
            return;
        }
        if (vec3d.length() > 0.25) {
            NativeMining.release((Module)this.tV);
            this.L("Walking back along the walkway");
            this.XS = vec3d;
            return;
        }
        if (!this.rB.world.getBlockState(blockPos2).isOf(block2) || p2.J(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ())) {
            this.XC.removeLast();
            this.UD = this.rB.player.age;
            return;
        }
        if (!this.a(blockPos2)) {
            this.L("Cannot see the walkway block at " + blockPos2.toShortString());
        }
    }

    private boolean Q(p p2, List<b.j> list) {
        Item item2 = this.S0();
        if (item2 == null || this.s(item2) >= this.Uy) {
            this.Uy = 0;
            return false;
        }
        if (this.K() && this.P(item2) > 0 && this.b(Map.of(item2, Math.max(32, this.Uy) - this.s(item2)))) {
            return true;
        }
        if (((Boolean)this.Ue.getValue()).booleanValue() && this.H(p2, list)) {
            return true;
        }
        if (((Boolean)this.zZ.getValue()).booleanValue() && !this.rA && !this.Ur.contains(item2) && this.L(p2)) {
            return true;
        }
        String string = (Boolean)this.zZ.getValue() != false && !this.rA && !this.Ur.contains(item2) && this.q(item2) == 0 ? "; your inventory is full, so make room" + ((Boolean)this.V.getValue() != false ? " or carry a shulker box with free slots" : " or turn on Use Carried Shulkers") : "";
        this.l("out of " + com.blacklist.loader.features.automation.ze.t(item2) + " for temporary blocks; carry at least " + this.Uy + ((Boolean)this.zZ.getValue() != false ? "" : " or turn on Buy Missing Blocks") + string + this.d());
        return true;
    }

    private boolean Q(p p2, b.j j2) {
        BlockState blockState = p2.g(j2.e());
        BlockPos blockPos = new BlockPos(j2.b(), j2.k(), j2.i());
        if (blockState.getBlock() instanceof FenceGateBlock) {
            return true;
        }
        return !blockState.hasBlockEntity() && !com.blacklist.loader.features.automation.q.L(blockState) && !com.blacklist.loader.features.automation.q.f(blockState) && !com.blacklist.loader.features.automation.q.e(blockState) && blockState.isFullCube(this.rB.world, blockPos);
    }

    private boolean t(p p2, List<b.j> list) {
        Item item2 = this.S0();
        if (item2 == null || this.e(list.getFirst().k())) {
            return false;
        }
        BlockPos blockPos = this.Sj();
        b.p p4 = com.blacklist.loader.features.automation.b.u(new z6(blockState -> -1, false), list, p2::J, (n2, n3, n4) -> com.blacklist.loader.features.automation.q.U(new BlockPos(n2, n3, n4)), j2 -> this.Q(p2, (b.j)j2), this.rg, blockPos.getX(), blockPos.getY(), blockPos.getZ(), p3 -> this.L(p2, (b.p)p3));
        if (p4 == null) {
            return false;
        }
        if (this.s(item2) < p4.g()) {
            this.Uy = p4.g();
            return true;
        }
        this.rj = p4;
        this.rF = com.blacklist.loader.features.automation.ze.t.e;
        this.rH = this.rc = this.rB.player.age;
        this.X9.clear();
        this.jr.h();
        this.jD = List.of();
        BlacklistLog.info((String)this.SU(), (String)"Nothing holds layer Y {} up: {} temporary {} at {} {} {} to start it", (Object[])new Object[]{p4.U().k(), p4.g(), p4.g() == 1 ? "block" : "blocks", p4.b(), p4.l(), p4.f()});
        return true;
    }

    private boolean K(List<b.j> list) {
        int n2 = this.rB.player.age;
        if (this.UQ != this.UN || n2 - this.US > 5) {
            this.UN = this.UQ;
            this.Uq = n2;
        }
        this.US = n2;
        if (n2 - this.Uq <= 1200) {
            return false;
        }
        this.Uq = n2;
        BlacklistLog.info((String)this.SU(), (String)"No block went down for {} ticks ({}); setting aside what it was trying", (Object[])new Object[]{1200, this.rU});
        if (list != null) {
            for (b.j j2 : list) {
                this.T(j2.e(), "no progress");
            }
        }
        this.Sn();
        this.jr.h();
        if (this.jZ != null && this.rU != null && this.rU != com.blacklist.loader.features.automation.ze.s.n && this.rU != com.blacklist.loader.features.automation.ze.s.N && this.rU != com.blacklist.loader.features.automation.ze.s.C) {
            this.H("no block went down for a minute");
        }
        return true;
    }

    private boolean S(p p2) {
        if (this.h(p2, this.jF, new BlockPos.Mutable()) != q.r.N || this.rB.player.age - this.H > 400) {
            NativeMining.release((Module)this.tV);
            this.O = null;
            return false;
        }
        this.L("Breaking a block that faces the wrong way");
        return this.a(this.O);
    }

    private boolean e(int n2) {
        if (this.UQ > this.zX) {
            this.v.clear();
        }
        return this.v.getOrDefault(n2, 0) >= 2;
    }

    private void v(int n2) {
        if (this.UQ > this.zX) {
            this.v.clear();
        }
        this.zX = this.UQ;
        if (this.v.merge(n2, 1, Integer::sum) == 2) {
            BlacklistLog.info((String)this.SU(), (String)"Two temporary supports in a row gave nothing at Y {}; no more there until a block of the build goes down", (Object[])new Object[]{n2});
        }
    }

    private boolean L(p p2, b.p p3) {
        BlockPos blockPos = this.Sj();
        b.j j3 = p3.U();
        if (this.U(p3, blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.rU == com.blacklist.loader.features.automation.ze.s.u)) {
            return true;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u) {
            return false;
        }
        z6 z62 = new z6(blockState -> -1, false);
        Set<Long> set = com.blacklist.loader.features.automation.b.L(z62, j3, this.g(), p2.G(), false, (j2, n2, n3, n4) -> this.U(p3, n2, n3, n4, false), Set.of());
        if (set.isEmpty()) {
            return false;
        }
        com.blacklist.loader.features.automation.m.x x2 = new com.blacklist.loader.features.automation.m.x(Math.min(p2.K, blockPos.getX()) - 10, Math.min(p2.h, blockPos.getY()) - 6, Math.min(p2.r, blockPos.getZ()) - 10, Math.max(p2.L, blockPos.getX()) + 10, Math.max(p2.G, blockPos.getY()) + 6, Math.max(p2.S, blockPos.getZ()) + 10);
        return com.blacklist.loader.features.automation.m.z(z62, blockPos.getX(), blockPos.getY(), blockPos.getZ(), com.blacklist.loader.features.automation.m.s.q(set, j3.b(), j3.k() - 1, j3.i(), this.g()), x2, com.blacklist.loader.features.automation.m.a.f(16000)).N();
    }

    private boolean U(b.p p2, int n2, int n3, int n4, boolean bl) {
        double d2;
        double d3;
        BlockState blockState;
        Item item2 = this.S0();
        if (item2 == null || !com.blacklist.loader.features.automation.b.e(p2, n2, n3, n4)) {
            return false;
        }
        BlockState blockState2 = blockState = this.Un == null ? null : this.Un.g(p2.U().e());
        if (blockState != null && blockState.getBlock() instanceof FenceGateBlock) {
            Direction direction2 = blockState.get(Properties.HORIZONTAL_FACING);
            if (p2.b() - p2.U().b() != direction2.getOffsetX() || p2.f() - p2.U().i() != direction2.getOffsetZ()) {
                return false;
            }
        }
        double d4 = this.g() - 0.3;
        if (com.blacklist.loader.features.automation.b.F(n2, n3, n4, p2.U()) > d4 * d4) {
            return false;
        }
        if (bl && Math.abs(p2.b() - n2) + Math.abs(p2.f() - n4) == 1) {
            return false;
        }
        if (bl && p2.l() < n3 && (d3 = Math.hypot(p2.b() - n2, p2.f() - n4)) * 1.62 / (d2 = (double)n3 + 1.62 - (double)p2.l()) < 0.6) {
            return false;
        }
        return this.k(item2, new BlockPos(p2.b(), p2.l(), p2.f()), new Vec3d((double)n2 + 0.5, (double)n3 + 1.62, (double)n4 + 0.5), d4, true) != null;
    }

    private boolean z(p p3, List<b.j> list) {
        Item item2 = this.S0();
        if (item2 == null || this.e(list.getFirst().k())) {
            return false;
        }
        BlockPos blockPos = this.Sj();
        if (this.UQ > this.zU) {
            this.jJ.clear();
        }
        HashSet<Long> hashSet = new HashSet<Long>(this.rP);
        hashSet.addAll(this.jJ);
        b.l l5 = com.blacklist.loader.features.automation.b.h(new z6(blockState -> -1, false), list, blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.g(), ((Double)this.G.getValue()).intValue(), p3::J, (n2, n3, n4) -> com.blacklist.loader.features.automation.q.U(new BlockPos(n2, n3, n4)), j2 -> this.Q(p3, (b.j)j2), (p2, n2, n3, n4) -> this.U(p2, n2, n3, n4, true), this.rg, hashSet, 600);
        if (l5 == null) {
            return false;
        }
        if (this.s(item2) < l5.s() + 3) {
            this.Uy = l5.s() + 3;
            return true;
        }
        this.jZ = l5;
        this.Um = true;
        this.zz = list.getFirst().k();
        this.rU = com.blacklist.loader.features.automation.ze.s.C;
        this.jh = this.UD = this.rB.player.age;
        this.jr.h();
        this.jD = List.of();
        BlacklistLog.info((String)this.SU(), (String)"Layer Y {} is too high to start from the floor: tower of {} at {} {} {} to stand on", (Object[])new Object[]{list.getFirst().k(), l5.s(), l5.o(), l5.B(), l5.J()});
        return true;
    }

    private boolean Z(p p2) {
        switch (this.rF.ordinal()) {
            case 0: {
                this.t(p2);
                break;
            }
            case 1: {
                this.r(p2);
                break;
            }
            case 3: {
                this.z(p2);
                break;
            }
            case 2: {
                boolean bl;
                b.j j2 = this.rj.U();
                boolean bl2 = bl = this.h(p2, j2.e(), new BlockPos.Mutable()) != q.r.y;
                if (!(bl || this.Ua.containsKey(j2.e()) || this.rT.contains(j2.e()) || this.rB.player.age - this.rH > 400)) {
                    return false;
                }
                if (!bl) {
                    this.rg.add(com.blacklist.loader.features.automation.m.L(j2.b(), j2.k(), j2.i()));
                    this.v(j2.k());
                }
                this.rF = com.blacklist.loader.features.automation.ze.t.D;
                this.rc = this.rB.player.age;
                this.z(p2);
            }
        }
        return true;
    }

    private void V(String string) {
        b.j j2 = this.rj.U();
        BlacklistLog.info((String)this.SU(), (String)"Temporary support at {} {} {} left out: {}", (Object[])new Object[]{this.rj.b(), this.rj.l(), this.rj.f(), string});
        this.rg.add(com.blacklist.loader.features.automation.m.L(j2.b(), j2.k(), j2.i()));
        this.v(j2.k());
        this.jr.h();
        PlacementControl.cancel((Module)this.tV);
        if (this.X9.isEmpty()) {
            this.rj = null;
            this.rF = null;
            return;
        }
        this.rF = com.blacklist.loader.features.automation.ze.t.D;
        this.rc = this.rB.player.age;
    }

    private BlockPos SY() {
        return new BlockPos(this.rj.b(), this.rj.l() + this.X9.size(), this.rj.f());
    }

    private BlockHitResult k(Item item2, BlockPos blockPos, Vec3d vec3d, double d2, boolean bl) {
        ItemStack itemStack = this.N(item2);
        if (itemStack.isEmpty()) {
            return null;
        }
        return com.blacklist.loader.features.automation.q.w((Module)this.tV, this.rB.player, itemStack, blockPos, com.blacklist.loader.features.automation.ze.f(item2).getDefaultState(), vec3d, d2, true, bl);
    }

    private boolean N() {
        return this.rB.player.getBoundingBox().intersects(new Box(this.rj.b(), this.rj.l(), this.rj.f(), this.rj.b() + 1, this.rj.h() + 1, this.rj.f() + 1));
    }

    private void t(p p2) {
        if (this.rB.player.age - this.rH > 400) {
            this.V("the walk took too long");
            return;
        }
        Item item2 = this.S0();
        if (item2 == null) {
            this.V("the block is used by the build");
            return;
        }
        BlockPos blockPos = this.SY();
        if (this.jr.W()) {
            this.Nx();
            return;
        }
        if (!this.N() && this.k(item2, blockPos, this.rB.player.getEyePos(), this.g(), false) != null) {
            this.rF = com.blacklist.loader.features.automation.ze.t.h;
            this.rc = this.rB.player.age;
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u) {
            this.V("no click from the tower's top");
            return;
        }
        BlockPos blockPos2 = this.Sj();
        b.j j2 = this.rj.U();
        double d2 = this.g() - 0.3;
        Set<Long> set = com.blacklist.loader.features.automation.b.L(new z6(blockState -> -1, false), new b.j(blockPos.getX(), blockPos.getY(), blockPos.getZ(), -1), this.g(), p2.G(), false, (j3, n2, n3, n4) -> (n2 != this.rj.b() || n4 != this.rj.f()) && com.blacklist.loader.features.automation.b.F(n2, n3, n4, j2) <= d2 * d2 && this.k(item2, blockPos, new Vec3d((double)n2 + 0.5, (double)n3 + 1.62, (double)n4 + 0.5), d2, true) != null, Set.of());
        set.remove(com.blacklist.loader.features.automation.m.L(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()));
        if (set.isEmpty()) {
            this.V("no spot to place it from");
            return;
        }
        if (!this.x(p2, set, blockPos)) {
            this.V("no way to walk to it");
            return;
        }
        this.Nx();
    }

    private boolean x(p p2, Set<Long> set, BlockPos blockPos) {
        BlockPos blockPos2 = this.Sj();
        com.blacklist.loader.features.automation.m.x x2 = new com.blacklist.loader.features.automation.m.x(Math.min(p2.K, blockPos2.getX()) - 10, Math.min(p2.h, blockPos2.getY()) - 6, Math.min(p2.r, blockPos2.getZ()) - 10, Math.max(p2.L, blockPos2.getX()) + 10, Math.max(p2.G, blockPos2.getY()) + 6, Math.max(p2.S, blockPos2.getZ()) + 10);
        com.blacklist.loader.features.automation.m.q q2 = com.blacklist.loader.features.automation.m.z(new z6(blockState -> -1, false), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), com.blacklist.loader.features.automation.m.s.q(set, blockPos.getX(), blockPos.getY() - 1, blockPos.getZ(), this.g()), x2, com.blacklist.loader.features.automation.m.a.f(16000));
        if (!q2.N() || q2.A().isEmpty()) {
            return false;
        }
        this.jr.Y(q2.A());
        this.Xa = blockPos;
        com.blacklist.loader.features.automation.m.r r10 = q2.A().getLast();
        this.jW = new BlockPos(r10.s(), r10.t(), r10.J());
        return true;
    }

    private void r(p p2) {
        BlockHitResult blockHitResult;
        Item item2 = this.S0();
        if (item2 == null) {
            this.V("the block is used by the build");
            return;
        }
        Block block2 = com.blacklist.loader.features.automation.ze.f(item2);
        while (!this.X9.isEmpty() && !this.rB.world.getBlockState(this.X9.getLast()).isOf(block2)) {
            this.X9.removeLast();
        }
        if (this.X9.size() >= this.rj.g()) {
            this.rF = com.blacklist.loader.features.automation.ze.t.W;
            this.rH = this.rB.player.age;
            this.ro.F();
            return;
        }
        if (this.rB.player.age - this.rc > 40) {
            this.V("it did not go down");
            return;
        }
        int n2 = this.u(item2);
        if (n2 == -2) {
            this.V("no " + com.blacklist.loader.features.automation.ze.t(item2) + " left");
            return;
        }
        if (n2 < 0 || !this.f(n2)) {
            this.L("Taking out " + com.blacklist.loader.features.automation.ze.t(item2) + " for a temporary block");
            return;
        }
        this.SC();
        BlockPos blockPos = this.SY();
        BlockHitResult blockHitResult2 = blockHitResult = this.N() ? null : this.k(item2, blockPos, this.rB.player.getEyePos(), this.g(), false);
        if (blockHitResult == null) {
            this.rF = com.blacklist.loader.features.automation.ze.t.e;
            return;
        }
        BlockPos blockPos2 = blockHitResult.getBlockPos();
        this.s(blockPos2);
        double d2 = this.g();
        PlacementControl.requestPlaceAt((Module)this.tV, (BlockPos)blockPos, (BlockHitResult)blockHitResult, (Item)item2, (double)d2, (boolean)true, () -> PlacementControl.replaceable((BlockPos)blockPos) && !this.Su(), () -> PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos2, (double)d2) && com.blacklist.loader.features.automation.q.l(this.rB.player, blockHitResult) && com.blacklist.loader.features.automation.q.i(this.rB.player, blockPos2) && this.M(blockPos2), bl -> {
            this.zd = this.rB.player.age;
            if (!bl.booleanValue() || this.X9.contains(blockPos)) {
                return;
            }
            this.X9.add(blockPos);
            this.rc = this.rB.player.age;
        });
        this.L("Placing a temporary block at " + blockPos.toShortString());
    }

    private void z(p p2) {
        Item item2 = this.S0();
        Block block2 = com.blacklist.loader.features.automation.ze.f(item2 == null ? Items.DIRT : item2);
        while (!this.X9.isEmpty() && !this.rB.world.getBlockState(this.X9.getLast()).isOf(block2)) {
            this.X9.removeLast();
            this.rc = this.rB.player.age;
        }
        if (this.X9.isEmpty()) {
            NativeMining.release((Module)this.tV);
            this.rj = null;
            this.rF = null;
            this.ro.F();
            this.L("Temporary block removed");
            return;
        }
        if (this.jr.W()) {
            this.Nx();
            return;
        }
        if (this.rB.player.age - this.rc > 200) {
            NativeMining.release((Module)this.tV);
            BlacklistLog.info((String)this.SU(), (String)"Could not dig the temporary block at {} right away; sweeping it up instead", (Object[])new Object[]{this.X9.getFirst().toShortString()});
            this.W(this.X9);
            this.rj = null;
            this.rF = null;
            return;
        }
        this.SC();
        BlockPos blockPos = this.X9.getLast();
        if (this.a(blockPos)) {
            return;
        }
        if (this.rU == com.blacklist.loader.features.automation.ze.s.u) {
            return;
        }
        BlockPos blockPos2 = this.Sj();
        Set<Long> set = com.blacklist.loader.features.automation.b.L(new z6(blockState -> -1, false), new b.j(blockPos.getX(), blockPos.getY(), blockPos.getZ(), -1), this.g(), p2.G(), false, (j2, n2, n3, n4) -> n2 != blockPos.getX() || n4 != blockPos.getZ(), Set.of());
        set.remove(com.blacklist.loader.features.automation.m.L(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()));
        if (!set.isEmpty() && this.x(p2, set, blockPos)) {
            this.Nx();
        }
    }

    private String A(p p2, b.j j2) {
        BlockState blockState = p2.g(j2.e());
        ItemStack itemStack = this.N(com.blacklist.loader.features.automation.q.d(blockState));
        if (itemStack.isEmpty()) {
            return "none carried";
        }
        BlockPos blockPos = new BlockPos(j2.b(), j2.k(), j2.i());
        if (this.rB.player.getBoundingBox().intersects(new Box(blockPos))) {
            return "the body is in the cell";
        }
        String string = com.blacklist.loader.features.automation.q.O((Module)this.tV, this.rB.player, itemStack, blockPos, blockState, this.rB.player.getEyePos(), this.g());
        return string == null ? "steady look missed" : string;
    }

    private String j() {
        p p2 = this.Un;
        if (p2 == null || this.jZ == null) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (b.j j2 : this.jZ.V()) {
            if (this.h(p2, j2.e(), mutable) != q.r.y) continue;
            String string = this.Ua.containsKey(j2.e()) || this.rT.contains(j2.e()) ? "set aside" : (this.r(p2, j2) == null ? "no click from here: " + this.A(p2, j2) : "click was possible");
            stringBuilder.append(stringBuilder.isEmpty() ? "; planned but not placed: " : ", ").append(p2.g(j2.e()).getBlock().getName().getString()).append(" at ").append(j2.b()).append(' ').append(j2.k()).append(' ').append(j2.i()).append(" (").append(string).append(')');
        }
        return stringBuilder.toString();
    }

    private void W(List<BlockPos> list) {
        Item item2 = this.S0();
        Block block2 = com.blacklist.loader.features.automation.ze.f(item2 == null ? Items.DIRT : item2);
        for (BlockPos blockPos : list) {
            if (!this.rB.world.getBlockState(blockPos).isOf(block2) || this.Un != null && this.Un.J(blockPos.getX(), blockPos.getY(), blockPos.getZ()) || this.zb.contains(blockPos)) continue;
            this.zb.add(blockPos);
        }
        list.clear();
    }

    private void j(p p2) {
        Item item2 = this.S0();
        Block block2 = com.blacklist.loader.features.automation.ze.f(item2 == null ? Items.DIRT : item2);
        this.zb.removeIf(blockPos -> !this.rB.world.getBlockState((BlockPos)blockPos).isOf(block2));
        if (this.zb.isEmpty()) {
            NativeMining.release((Module)this.tV);
            this.S = null;
            return;
        }
        if (this.jr.W()) {
            this.Nx();
            return;
        }
        if (this.S == null || !this.zb.contains(this.S)) {
            this.S = this.zb.stream().max(Comparator.comparingInt(Vec3i::getY)).orElseThrow();
            this.Uf = this.rB.player.age;
        }
        if (this.rB.player.age - this.Uf > 160) {
            NativeMining.release((Module)this.tV);
            this.N("could not reach the temporary block at " + this.S.toShortString() + "; break it by hand.");
            BlacklistLog.info((String)this.SU(), (String)"Sweep gave up on the temporary block at {}", (Object[])new Object[]{this.S.toShortString()});
            NativeMining.dumpTrace((String)this.SU(), (BlockPos)this.S);
            this.zb.remove(this.S);
            this.S = null;
            return;
        }
        this.L("Removing the temporary blocks left standing");
        if (this.a(this.S)) {
            return;
        }
        BlockPos blockPos2 = this.Sj();
        BlockPos blockPos3 = this.S;
        Set<Long> set = com.blacklist.loader.features.automation.b.L(new z6(blockState -> -1, false), new b.j(blockPos3.getX(), blockPos3.getY(), blockPos3.getZ(), -1), this.g(), p2.G(), false, (j2, n2, n3, n4) -> (n2 != blockPos3.getX() || n4 != blockPos3.getZ()) && this.d(n2, n3, n4, blockPos3), Set.of());
        set.remove(com.blacklist.loader.features.automation.m.L(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()));
        if ((set.isEmpty() || !this.x(p2, set, blockPos3)) && this.q(p2, blockPos3)) {
            return;
        }
        if (set.isEmpty() || this.jr.L().isEmpty() && !this.x(p2, set, blockPos3)) {
            this.Uf = this.rB.player.age - 160 - 1;
            return;
        }
        this.Nx();
    }

    private boolean q(p p2, BlockPos blockPos) {
        Item item2 = this.S0();
        if (item2 == null || !((Boolean)this.rt.getValue()).booleanValue() || this.s(item2) == 0 || this.Xg.contains(blockPos)) {
            return false;
        }
        this.Xg.add(blockPos);
        BlockPos blockPos2 = this.Sj();
        b.j j3 = new b.j(blockPos.getX(), blockPos.getY(), blockPos.getZ(), -1);
        b.l l5 = com.blacklist.loader.features.automation.b.O(new z6(blockState -> -1, false), List.of(j3), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), this.g(), ((Double)this.G.getValue()).intValue(), p2::J, (j2, n2, n3, n4) -> (n2 != blockPos.getX() || n4 != blockPos.getZ()) && this.d(n2, n3, n4, blockPos), this.rP, 600);
        if (l5 == null || this.s(item2) < l5.s()) {
            return false;
        }
        this.jr.h();
        this.jZ = new b.l(l5.o(), l5.B(), l5.J(), l5.s(), List.of());
        this.rU = com.blacklist.loader.features.automation.ze.s.C;
        this.jh = this.UD = this.rB.player.age;
        this.UV = true;
        BlacklistLog.info((String)this.SU(), (String)"Tower of {} at {} {} {} to dig the temporary block at {} left out of reach", (Object[])new Object[]{l5.s(), l5.o(), l5.B(), l5.J(), blockPos.toShortString()});
        return true;
    }

    private void S8() {
        Item item2 = this.S0();
        Block block2 = com.blacklist.loader.features.automation.ze.f(item2 == null ? Items.DIRT : item2);
        this.zb.removeIf(blockPos -> !this.rB.world.getBlockState((BlockPos)blockPos).isOf(block2));
        BlockPos blockPos2 = this.Sj();
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(this.zb);
        arrayList.sort(Comparator.comparingInt(blockPos -> blockPos.getY()).reversed());
        for (BlockPos blockPos3 : arrayList) {
            if (blockPos3.getX() == blockPos2.getX() && blockPos3.getZ() == blockPos2.getZ() || !this.d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), blockPos3)) continue;
            if (!blockPos3.equals(this.S)) {
                this.S = blockPos3;
                this.Uf = this.rB.player.age;
            }
            if (this.rB.player.age - this.Uf > 160) {
                NativeMining.release((Module)this.tV);
                BlacklistLog.info((String)this.SU(), (String)"Sweep gave up on the temporary block at {} from a tower", (Object[])new Object[]{blockPos3.toShortString()});
                NativeMining.dumpTrace((String)this.SU(), (BlockPos)blockPos3);
                this.N("could not break the temporary block at " + blockPos3.toShortString() + "; break it by hand.");
                this.zb.remove(blockPos3);
                this.S = null;
                return;
            }
            this.L("Removing the temporary blocks left standing");
            if (!this.a(blockPos3)) continue;
            return;
        }
        this.UV = false;
        this.H("the temporary blocks in reach are gone");
    }

    private boolean d(int n2, int n3, int n4, BlockPos blockPos) {
        Vec3d vec3d = new Vec3d((double)n2 + 0.5, (double)n3 + 1.62, (double)n4 + 0.5);
        double d2 = this.g() - 0.3;
        for (Direction direction2 : Direction.values()) {
            Vec3d vec3d2 = Vec3d.ofCenter(blockPos).add((double)direction2.getOffsetX() * 0.5, (double)direction2.getOffsetY() * 0.5, (double)direction2.getOffsetZ() * 0.5);
            Vec3d vec3d3 = new Vec3d(direction2.getOffsetX(), direction2.getOffsetY(), direction2.getOffsetZ());
            if (vec3d.subtract(vec3d2).dotProduct(vec3d3) <= 0.02 || vec3d.squaredDistanceTo(vec3d2) > d2 * d2 || PlacementControl.supportHitFrom((Module)this.tV, (Vec3d)vec3d, (BlockPos)blockPos, (Vec3d)vec3d2.subtract(vec3d), (double)d2) == null) continue;
            return true;
        }
        return false;
    }

    private boolean a(BlockPos blockPos) {
        return NativeMining.request((WorldAutomation)this.tV, (BlockPos)blockPos, (double)this.g(), (boolean)true, (float)12.0f, NativeMining::bestTool, () -> !this.Su());
    }

    private void t(String string) {
        BlacklistLog.debug((String)this.SU(), (String)"Pillar at {} {}: {}", (Object[])new Object[]{this.jZ.o(), this.jZ.J(), string});
        this.UV = false;
        if (this.UC != null && this.rN.isEmpty()) {
            if (this.UC.z().isEmpty()) {
                this.z3.remove(this.UC);
            }
            this.UC = null;
        }
        this.rP.add(com.blacklist.loader.features.automation.m.L(this.jZ.o(), 0, this.jZ.J()));
        this.jr.h();
        PlacementControl.cancel((Module)this.tV);
        if (this.Uc.isEmpty()) {
            if (this.Um) {
                this.v(this.zz);
                this.Um = false;
            }
            this.jZ = null;
            this.rU = null;
            return;
        }
        this.H(string);
    }

    private void G(p p2) {
        BlockPos blockPos = this.Sj();
        BlockPos blockPos2 = new BlockPos(this.jZ.o(), this.jZ.B(), this.jZ.J());
        if (this.rB.player.age - this.jh > 600) {
            this.t("the walk took too long");
            return;
        }
        if (blockPos.equals(blockPos2) && !this.jr.W()) {
            this.rU = com.blacklist.loader.features.automation.ze.s.M;
            this.UD = this.rB.player.age;
            ++this.z1;
            this.jG = this.UQ;
            BlacklistLog.info((String)this.SU(), (String)"Pillar of {} at {} {} {} for {} blocks now, in reach of more above", (Object[])new Object[]{this.jZ.s(), this.jZ.o(), this.jZ.B(), this.jZ.J(), this.jZ.V().size()});
            this.L("Building a pillar of " + this.jZ.s());
            return;
        }
        if (!this.jr.W()) {
            com.blacklist.loader.features.automation.m.x x2 = new com.blacklist.loader.features.automation.m.x(Math.min(p2.K, blockPos.getX()) - 10, Math.min(p2.h, blockPos.getY()) - 6, Math.min(p2.r, blockPos.getZ()) - 10, Math.max(p2.L, blockPos.getX()) + 10, Math.max(p2.G, blockPos.getY()) + 6, Math.max(p2.S, blockPos.getZ()) + 10);
            com.blacklist.loader.features.automation.m.q q2 = com.blacklist.loader.features.automation.m.z(new z6(blockState -> -1, false), blockPos.getX(), blockPos.getY(), blockPos.getZ(), com.blacklist.loader.features.automation.m.s.q(Set.of(Long.valueOf(com.blacklist.loader.features.automation.m.L(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()))), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), 0.0), x2, com.blacklist.loader.features.automation.m.a.f(16000));
            if (!q2.N() || q2.A().isEmpty()) {
                this.t("no way to walk to it");
                return;
            }
            this.jr.Y(q2.A());
            this.Xa = blockPos2;
            this.jW = blockPos2;
        }
        this.Nx();
    }

    private void C(p p2) {
        Item item2 = this.S0();
        int n2 = this.Sr();
        if (item2 == null) {
            this.t("the pillar block is used by the build");
            return;
        }
        if (n2 >= this.jZ.s()) {
            if (!this.rB.player.isOnGround()) {
                this.L("Landing on the pillar");
                return;
            }
            this.rU = com.blacklist.loader.features.automation.ze.s.u;
            this.X0 = this.UQ;
            this.ro.F();
            BlacklistLog.debug((String)this.SU(), (String)"On a pillar of {} at {} {}", (Object[])new Object[]{n2, this.jZ.o(), this.jZ.J()});
            return;
        }
        if (this.rB.player.age - this.UD > 80) {
            this.t("a pillar block did not go down");
            return;
        }
        BlockPos blockPos = new BlockPos(this.jZ.o(), this.jZ.B() + n2, this.jZ.J());
        BlockPos blockPos2 = blockPos.down();
        int n3 = this.u(item2);
        if (n3 == -2) {
            this.t("no " + com.blacklist.loader.features.automation.ze.t(item2) + " left");
            return;
        }
        if (n3 < 0 || !this.f(n3)) {
            this.L("Taking out " + com.blacklist.loader.features.automation.ze.t(item2) + " for a pillar");
            return;
        }
        this.Uz = n2 > 0;
        Vec3d vec3d = new Vec3d((double)blockPos.getX() + 0.5, blockPos.getY(), (double)blockPos.getZ() + 0.5);
        float[] fArray = RotationController.toward((Vec3d)this.rB.player.getEyePos(), (Vec3d)vec3d);
        this.aimPlacement(fArray[0], fArray[1]);
        double d2 = this.g();
        if (this.rB.player.isOnGround()) {
            if (PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos2, (double)d2) && (n2 == 0 || this.rB.world.getBlockState(blockPos2).isOf(com.blacklist.loader.features.automation.ze.f(item2)))) {
                this.z2 = true;
            }
            this.L("Building a pillar: " + n2 + " of " + this.jZ.s());
            return;
        }
        if (this.rB.player.getY() < (double)blockPos.getY() + 1.02) {
            return;
        }
        BlockHitResult blockHitResult = new BlockHitResult(vec3d, Direction.UP, blockPos2, false);
        PlacementControl.requestPlaceAt((Module)this.tV, (BlockPos)blockPos, (BlockHitResult)blockHitResult, (Item)item2, (double)d2, (boolean)true, () -> PlacementControl.replaceable((BlockPos)blockPos) && !this.Su(), () -> PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos2, (double)d2) && this.rB.player.getY() >= (double)blockPos.getY() + 1.02, bl -> {
            this.zd = this.rB.player.age;
            if (!bl.booleanValue()) {
                return;
            }
            this.Uc.add(blockPos);
            this.UD = this.rB.player.age;
        });
    }

    private static Block f(Item item2) {
        Block block2;
        if (item2 instanceof BlockItem) {
            BlockItem blockItem = (BlockItem)item2;
            block2 = blockItem.getBlock();
        } else {
            block2 = null;
        }
        return block2;
    }

    private int Sr() {
        Block block2 = com.blacklist.loader.features.automation.ze.f(this.S0() == null ? Items.DIRT : this.S0());
        while (!this.Uc.isEmpty() && !this.rB.world.getBlockState(this.Uc.getLast()).isOf(block2)) {
            this.Uc.removeLast();
        }
        return this.Uc.size();
    }

    private void H(String string) {
        PlacementControl.cancel((Module)this.tV);
        this.jr.h();
        this.rU = this.XC.isEmpty() ? com.blacklist.loader.features.automation.ze.s.n : com.blacklist.loader.features.automation.ze.s.N;
        this.UD = this.rB.player.age;
        if (this.jZ != null) {
            this.jJ.add(com.blacklist.loader.features.automation.m.L(this.jZ.o(), 0, this.jZ.J()));
            this.zU = this.UQ;
        }
        if (this.UQ == this.X0 && this.jZ != null) {
            this.rP.add(com.blacklist.loader.features.automation.m.L(this.jZ.o(), 0, this.jZ.J()));
        }
        if (this.jZ != null && this.Un != null && this.UQ == this.X0) {
            BlockPos.Mutable mutable = new BlockPos.Mutable();
            for (b.j j2 : this.jZ.V()) {
                if (j2.e() < 0 || this.h(this.Un, j2.e(), mutable) != q.r.y) continue;
                this.jf.add(j2.e());
            }
        }
        if (this.Um && this.UQ == this.jG) {
            this.v(this.zz);
        }
        this.Um = false;
        if (this.jZ != null) {
            BlacklistLog.info((String)this.SU(), (String)"Tower at {} {} comes down after {} blocks, {} walkway blocks: {}{}", (Object[])new Object[]{this.jZ.o(), this.jZ.J(), this.UQ - this.jG, this.XC.size(), string, this.j()});
        }
    }

    private void SL() {
        Item item2 = this.S0();
        Block block2 = com.blacklist.loader.features.automation.ze.f(item2 == null ? Items.DIRT : item2);
        while (!this.Uc.isEmpty() && !this.rB.world.getBlockState(this.Uc.getLast()).isOf(block2)) {
            this.Uc.removeLast();
            this.UD = this.rB.player.age;
        }
        if (this.Uc.isEmpty()) {
            NativeMining.release((Module)this.tV);
            this.jZ = null;
            this.rU = null;
            this.ro.F();
            this.z7 = 12;
            this.L("Pillar removed");
            return;
        }
        if (!this.rB.player.isOnGround() && !this.rB.player.isTouchingWater()) {
            this.L("Coming down");
            return;
        }
        if (this.rB.player.age - this.UD > 200) {
            NativeMining.release((Module)this.tV);
            BlockPos blockPos = this.Uc.getFirst();
            BlacklistLog.info((String)this.SU(), (String)"Could not dig the pillar at {} from its top with {} blocks left; sweeping them up instead", (Object[])new Object[]{blockPos.toShortString(), this.Uc.size()});
            this.W(this.Uc);
            this.jZ = null;
            this.rU = null;
            return;
        }
        this.Uz = true;
        BlockPos blockPos2 = this.Uc.getLast();
        if (!this.a(blockPos2)) {
            this.U(blockPos2);
        }
    }

    private void U(BlockPos blockPos) {
        if (!this.Xy.add(blockPos.asLong())) {
            return;
        }
        BlacklistLog.info((String)this.SU(), (String)"Miner refused {}: wait {}, allowed {}, breakable {}, seen {}, state {}, player {} eye {}, block above feet {}, at head {}", (Object[])new Object[]{blockPos.toShortString(), this.Sd(), InteractionController.allowed((Module)this.tV), NativeMining.breakable((BlockPos)blockPos), NativeMining.visibleHit((WorldAutomation)this.tV, (BlockPos)blockPos, (double)this.g()) != null, this.rB.world.getBlockState(blockPos).getBlock().getName().getString(), this.rB.player.getEntityPos(), this.rB.player.getEyePos(), this.rB.world.getBlockState(this.rB.player.getBlockPos()).getBlock().getName().getString(), this.rB.world.getBlockState(this.rB.player.getBlockPos().up()).getBlock().getName().getString()});
    }

    private static boolean b(BlockState blockState) {
        Block block2 = blockState.getBlock();
        return block2 instanceof ChestBlock || block2 instanceof BarrelBlock || block2 instanceof ShulkerBoxBlock;
    }

    private String A() {
        return this.rB.world.getRegistryKey().getValue().toString();
    }

    private String SM() {
        BlockHitResult blockHitResult;
        if (!this.Sx()) {
            return "Join a world first.";
        }
        Object object = this.rB.crosshairTarget;
        if (!(object instanceof BlockHitResult) || (blockHitResult = (BlockHitResult)object).getType() != HitResult.Type.BLOCK || !com.blacklist.loader.features.automation.ze.b(this.rB.world.getBlockState(blockHitResult.getBlockPos()))) {
            return "Look at a chest, barrel or shulker box first.";
        }
        object = blockHitResult.getBlockPos();
        f f2 = new f(this.A(), ((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ());
        List<f> list = this.x();
        boolean bl = list.remove(f2);
        if (!bl) {
            list.add(f2);
        }
        String string = this.rB.world.getBlockState((BlockPos)object).getBlock().getName().getString();
        if (!this.O(list)) {
            BlacklistLog.info((String)this.SU(), (String)"Could not mark {} at {}: the {} stored marks fill every field", (Object[])new Object[]{string, ((Vec3i)object).toShortString(), list.size() - 1});
            return "The list of material chests is full (" + (list.size() - 1) + " selected). Unselect one first.";
        }
        this.SO();
        BlacklistLog.info((String)this.SU(), (String)"{} restock container {} at {} ({} marked)", (Object[])new Object[]{bl ? "Unmarked" : "Marked", string, ((Vec3i)object).toShortString(), list.size()});
        return (bl ? "Unmarked the " : "Marked the ") + string.toLowerCase(Locale.ROOT) + " at " + ((Vec3i)object).toShortString() + " as a restock container (" + list.size() + " marked).";
    }

    private String S4() {
        int n2 = this.x().size();
        this.O(List.of());
        this.SO();
        return n2 == 0 ? "No containers were marked." : "Cleared " + n2 + " restock " + (n2 == 1 ? "mark." : "marks.");
    }

    private List<f> x() {
        StringBuilder stringBuilder = new StringBuilder((String)this.z0.getValue());
        for (StringSetting stringSetting : this.jE) {
            if (((String)stringSetting.getValue()).isBlank()) continue;
            stringBuilder.append(", ").append((String)stringSetting.getValue());
        }
        return com.blacklist.loader.features.automation.ze.P(stringBuilder.toString());
    }

    private boolean O(List<f> list) {
        List<String> list2 = com.blacklist.loader.features.automation.ze.f(list, 16);
        if (list2 == null) {
            return false;
        }
        this.z0.setValue(list2.getFirst());
        for (int i2 = 0; i2 < this.jE.size(); ++i2) {
            this.jE.get(i2).setValue(list2.get(i2 + 1));
        }
        return true;
    }

    private void S3() {
        boolean bl;
        boolean bl2 = bl = (Integer)this.UF.getValue() != -1 && this.Sx() && this.rB.currentScreen == null && this.rB.isWindowFocused() && InputBinding.down((long)this.rB.getWindow().getHandle(), (int)((Integer)this.UF.getValue()));
        if (bl && !this.XZ) {
            this.N(this.SM());
        }
        this.XZ = bl;
    }

    private boolean H(p p2, List<b.j> list) {
        boolean bl;
        if (this.rx || this.jV != null) {
            return false;
        }
        List<f> list2 = this.SP();
        if (list2.isEmpty()) {
            return false;
        }
        e e2 = this.v(p2, list2, list == null ? Integer.MAX_VALUE : this.E);
        int n2 = e2 == null ? -1 : e2.Y();
        Item item2 = (Boolean)this.rt.getValue() != false ? this.S0() : null;
        int n3 = Math.max(32, this.Uy);
        boolean bl2 = bl = item2 != null && this.s(item2) < n3 && this.y(item2, list2, n2);
        if (!(e2 != null || this.Uy > 0 && bl)) {
            return false;
        }
        if (n2 == this.jC) {
            boolean bl3;
            boolean bl4 = bl3 = e2 == null;
            if (e2 != null) {
                for (Item item3 : e2.r().keySet()) {
                    if (this.s(item3) != 0) continue;
                    bl3 = true;
                    break;
                }
            }
            if (!bl3 || this.UQ == this.XB || this.rR && this.Sa() <= this.UE) {
                return false;
            }
        }
        this.UB.clear();
        this.XO.clear();
        this.jg.clear();
        if (e2 != null) {
            this.UB.putAll(e2.r());
            this.jg.addAll(e2.f());
        }
        if (bl) {
            this.UB.put(item2, n3 - this.s(item2));
        }
        if (item2 != null) {
            this.jg.add(item2);
        }
        this.M = bl && this.Uy <= 0 ? item2 : null;
        this.zO = n2;
        f f2 = this.Y(list2);
        if (f2 == null) {
            this.UB.clear();
            this.jg.clear();
            this.M = null;
            this.zO = -1;
            return false;
        }
        this.zf = 0;
        this.zN = 0;
        this.zc = 0;
        this.rR = false;
        BlacklistLog.info((String)this.SU(), (String)"Restock trip for {}: wants {}", (Object[])new Object[]{this.X(p2), com.blacklist.loader.features.automation.ze.k(this.UB)});
        this.m(f2);
        return true;
    }

    private e v(p p2, List<f> list, int n2) {
        LinkedHashMap<Object, Integer> linkedHashMap = new LinkedHashMap<Object, Integer>();
        HashMap<Item, Integer> hashMap = new HashMap<Item, Integer>();
        HashMap<Item, Boolean> hashMap2 = new HashMap<Item, Boolean>();
        for (int i2 = 0; i2 + 1 < p2.V.length && i2 <= n2; ++i2) {
            int n3;
            BlockState object = null;
            Map.Entry entry;
            int n4;
            boolean bl = false;
            for (n4 = p2.V[i2]; n4 < p2.V[i2 + 1]; ++n4) {
                int n5 = p2.Z[n4];
                if (p2.y(n5) != q.r.y || p2.g(n5) == null || p2.a[p2.N[n5]] != null || p2.W(n5) || this.rT.contains(n5) || this.Ua.containsKey(n5) || this.XW.contains(n5) || this.m.contains(n5) || (entry = com.blacklist.loader.features.automation.q.d((BlockState)(object = p2.g(n5)))) == null) continue;
                int n6 = n3 = com.blacklist.loader.features.automation.q.v((BlockState)object) ? com.blacklist.loader.features.automation.q.L((BlockState)object, this.rB.world.getBlockState(p2.P(n5))) : 1;
                if (n3 <= 0) continue;
                linkedHashMap.merge(entry, n3, Integer::sum);
                bl = true;
            }
            if (!bl) continue;
            n4 = i2;
            hashMap2.clear();
            LinkedHashMap<Item, Integer> linkedHashMap2 = new LinkedHashMap<Item, Integer>();
            Iterator<Map.Entry<Object, Integer>> objectIt = linkedHashMap.entrySet().iterator();
            while (objectIt.hasNext()) {
                entry = objectIt.next();
                n3 = (Integer)entry.getValue() - hashMap.computeIfAbsent((Item)entry.getKey(), this::s);
                if (n3 <= 0 || !hashMap2.computeIfAbsent((Item)entry.getKey(), item2 -> this.y((Item)item2, list, n4)).booleanValue()) continue;
                linkedHashMap2.put((Item)entry.getKey(), n3);
            }
            if (linkedHashMap2.isEmpty()) continue;
            return new e(i2, linkedHashMap2, Set.copyOf(linkedHashMap.keySet()));
        }
        return null;
    }

    private List<f> SP() {
        ArrayList<f> arrayList = new ArrayList<f>();
        for (f f2 : this.S9()) {
            if (this.rB.world.isChunkLoaded(f2.o()) && !com.blacklist.loader.features.automation.ze.b(this.rB.world.getBlockState(f2.o()))) continue;
            arrayList.add(f2);
        }
        return arrayList;
    }

    private boolean y(Item item2, List<f> list, int n2) {
        for (f f2 : list) {
            Map<Item, Integer> map;
            if (!this.U(f2, n2) || (map = this.U6.get(f2)) != null && map.getOrDefault(item2, 0) <= 0) continue;
            return true;
        }
        return false;
    }

    private boolean U(f f2, int n2) {
        j j2 = this.Ui.get(f2);
        return j2 == null || j2.t() < 2 && j2.n() != n2;
    }

    private f Y(List<f> list) {
        f f2 = null;
        boolean bl = false;
        double d2 = Double.MAX_VALUE;
        for (f f3 : list) {
            boolean bl2;
            if (!this.U(f3, this.zO)) continue;
            Map<Item, Integer> map = this.U6.get(f3);
            boolean bl3 = bl2 = map != null;
            if (bl2 && this.UB.entrySet().stream().noneMatch(entry -> (Integer)entry.getValue() > 0 && entry.getKey() != this.M && map.getOrDefault(entry.getKey(), 0) > 0)) continue;
            double d3 = this.rB.player.squaredDistanceTo(Vec3d.ofCenter(f3.o()));
            if (f2 != null && (!bl2 || bl) && (bl2 != bl || !(d3 < d2))) continue;
            f2 = f3;
            bl = bl2;
            d2 = d3;
        }
        return f2;
    }

    private void m(f f2) {
        this.zx = f2;
        this.jV = com.blacklist.loader.features.automation.ze.w.U;
        this.zl = this.rB.player.age;
        this.rr = false;
        this.re.clear();
        this.jr.h();
        this.jD = List.of();
        PlacementControl.cancel((Module)this.tV);
        BlacklistLog.info((String)this.SU(), (String)"Restock: going to {} ({})", (Object[])new Object[]{f2.o().toShortString(), this.U6.containsKey(f2) ? "seen holding some of it" : "not opened yet"});
        this.L("Going to the restock container at " + f2.o().toShortString());
    }

    private void G(String string) {
        Record record;
        if (this.rx) {
            this.K(string);
            return;
        }
        f f2 = this.zx;
        if (f2 != null && !this.rr) {
            record = this.Ui.get(f2);
            int n3 = record == null ? 1 : record.t() + 1;
            this.Ui.put(f2, new j(this.zO, n3, string));
            this.N("could not use the chest at " + f2.o().toShortString() + ": " + string + (n3 >= 2 ? "; leaving it out for this run." : "; trying it again on the next layer."));
        }
        BlacklistLog.info((String)this.SU(), (String)"Restock at {}: {} (this trip took {}, put back {}, still wants {})", (Object[])new Object[]{f2 == null ? "?" : f2.o().toShortString(), string, this.zc, this.zN, com.blacklist.loader.features.automation.ze.k(this.UB)});
        this.jV = null;
        this.zx = null;
        this.rr = false;
        this.jr.h();
        PlacementControl.cancel((Module)this.tV);
        this.z7 = 12;
        this.UB.values().removeIf(n2 -> n2 <= 0);
        if (!this.rR && this.UB.keySet().stream().anyMatch(item2 -> item2 != this.M) && (record = this.Y(this.SP())) != null) {
            this.m((f)record);
            return;
        }
        this.Z();
    }

    private void Z() {
        p p2 = this.Un;
        String string = this.X(p2);
        this.jC = this.zO;
        this.XB = this.UQ;
        this.UE = this.Sa();
        if (this.zc > 0 || this.zN > 0) {
            ++this.p;
            this.N("restocked for " + string + " from " + this.zf + (this.zf == 1 ? " chest" : " chests") + ": " + (String)(this.XO.isEmpty() ? "took nothing" : "took " + com.blacklist.loader.features.automation.ze.k(this.XO)) + (String)(this.zN > 0 ? ", put back " + this.zN : "") + ".");
        }
        if (this.M != null) {
            this.UB.remove(this.M);
        }
        if (!this.UB.isEmpty()) {
            boolean bl = this.Ui.values().stream().anyMatch(j2 -> j2.n() == this.zO);
            String string2 = this.rR ? (((Boolean)this.Up.getValue()).booleanValue() ? "no room left in your inventory; make room" : "no room left in your inventory; make room or turn on Put Back Spares") : (bl ? "the chests that could be used have no more" : "the selected chests have no more");
            this.N("still short for " + string + ": " + com.blacklist.loader.features.automation.ze.k(this.UB) + " (" + string2 + ").");
        }
        BlacklistLog.info((String)this.SU(), (String)"Restock trip for {} done: opened {} containers, took {}, put back {}, short {}{}", (Object[])new Object[]{string, this.zf, com.blacklist.loader.features.automation.ze.k(this.XO), this.zN, com.blacklist.loader.features.automation.ze.k(this.UB), this.rR ? ", inventory full" : ""});
        this.UB.clear();
        this.XO.clear();
        this.jg.clear();
        this.M = null;
        this.zO = -1;
    }

    private String X(p p2) {
        return this.zO < 0 || p2 == null ? "temporary blocks" : "the layer at Y " + (p2.h + this.zO);
    }

    private static String k(Map<Item, Integer> map) {
        ArrayList<Map.Entry<Item, Integer>> arrayList = new ArrayList<Map.Entry<Item, Integer>>(map.entrySet());
        arrayList.removeIf(entry -> (Integer)entry.getValue() <= 0);
        if (arrayList.isEmpty()) {
            return "nothing";
        }
        arrayList.sort((entry, entry2) -> (Integer)entry2.getValue() - (Integer)entry.getValue());
        ArrayList<String> arrayList2 = new ArrayList<String>();
        for (Map.Entry<Item, Integer> entry3 : arrayList.subList(0, Math.min(5, arrayList.size()))) {
            arrayList2.add(String.valueOf(entry3.getValue()) + " " + com.blacklist.loader.features.automation.ze.t(entry3.getKey()));
        }
        return String.join((CharSequence)", ", arrayList2) + (String)(arrayList.size() > 5 ? " and " + (arrayList.size() - 5) + " more" : "");
    }

    private int Sa() {
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!this.rB.player.getInventory().getStack(i2).isEmpty()) continue;
            ++n2;
        }
        return n2;
    }

    private String d() {
        if (!((Boolean)this.Ue.getValue()).booleanValue()) {
            return "";
        }
        int n2 = 0;
        for (f f2 : this.x()) {
            if (!f2.u().equals(this.A())) continue;
            ++n2;
        }
        if (n2 == 0) {
            return " (no material chests are selected)";
        }
        if (this.rR) {
            return " (no room left in your inventory for more from the chests)";
        }
        List<f> list = this.SP();
        int n3 = 0;
        int n4 = 0;
        Iterator object = list.iterator();
        while (object.hasNext()) {
            f f3 = (f)object.next();
            if (this.Ui.containsKey(f3)) {
                ++n4;
                continue;
            }
            if (!this.U6.containsKey(f3)) continue;
            ++n3;
        }
        object = new ArrayList();
        if (n3 > 0) {
            ((ArrayList)object).add("the " + n3 + (n3 == 1 ? " chest it opened has" : " chests it opened have") + " none");
        }
        if (n4 > 0) {
            ((ArrayList)object).add(n4 + (n4 == 1 ? " chest" : " chests") + " could not be used");
        }
        if (n2 > list.size()) {
            ((ArrayList)object).add(n2 - list.size() + " farther than Restock Distance");
        }
        return ((ArrayList)object).isEmpty() ? "" : " (" + String.join((CharSequence)"; ", (Iterable<? extends CharSequence>)object) + ")";
    }

    private Set<Long> x(BlockPos blockPos) {
        z6 z62 = new z6(blockState -> -1, false);
        HashSet<Long> hashSet = new HashSet<Long>();
        double d2 = (this.g() - 0.3) * (this.g() - 0.3);
        for (int i2 = -4; i2 <= 4; ++i2) {
            for (int i3 = -4; i3 <= 4; ++i3) {
                for (int i4 = -3; i4 <= 1; ++i4) {
                    double d3;
                    double d4;
                    double d5;
                    int n2 = blockPos.getX() + i2;
                    int n3 = blockPos.getY() + i4;
                    int n4 = blockPos.getZ() + i3;
                    if (i2 == 0 && i3 == 0 || (d5 = (double)n2 + 0.5 - ((double)blockPos.getX() + 0.5)) * d5 + (d4 = (double)n3 + 1.62 - ((double)blockPos.getY() + 0.5)) * d4 + (d3 = (double)n4 + 0.5 - ((double)blockPos.getZ() + 0.5)) * d3 > d2 || !z62.B(n2, n3, n4) || !z62.k(n2, n3 - 1, n4) || !z62.p(n2, n3, n4) || !z62.p(n2, n3 + 1, n4) || com.blacklist.loader.features.automation.q.o((Module)this.tV, blockPos, new Vec3d((double)n2 + 0.5, (double)n3 + 1.62, (double)n4 + 0.5), this.g() - 0.3, null) == null) continue;
                    hashSet.add(com.blacklist.loader.features.automation.m.L(n2, n3, n4));
                }
            }
        }
        return hashSet;
    }

    private void v(p p2) {
        BlockPos blockPos = this.zx.o();
        if (this.rB.player.age - this.zl > 900) {
            this.G("the walk took too long");
            return;
        }
        if (!this.rB.world.isChunkLoaded(blockPos) || !com.blacklist.loader.features.automation.ze.b(this.rB.world.getBlockState(blockPos))) {
            this.G("the container is gone");
            return;
        }
        if (!this.jr.W() && com.blacklist.loader.features.automation.q.o((Module)this.tV, blockPos, this.rB.player.getEyePos(), this.g(), null) != null) {
            this.jV = com.blacklist.loader.features.automation.ze.w.L;
            this.zl = this.rB.player.age;
            return;
        }
        if (!this.jr.W()) {
            BlockPos blockPos2 = this.Sj();
            Set<Long> set = this.x(blockPos);
            if (set.isEmpty()) {
                this.G("no spot to stand at it");
                return;
            }
            com.blacklist.loader.features.automation.m.x x2 = new com.blacklist.loader.features.automation.m.x(Math.min(blockPos.getX(), blockPos2.getX()) - 12, Math.min(blockPos.getY(), blockPos2.getY()) - 6, Math.min(blockPos.getZ(), blockPos2.getZ()) - 12, Math.max(blockPos.getX(), blockPos2.getX()) + 12, Math.max(blockPos.getY(), blockPos2.getY()) + 6, Math.max(blockPos.getZ(), blockPos2.getZ()) + 12);
            m.q q2 = com.blacklist.loader.features.automation.m.z(new z6(blockState -> -1, false), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), com.blacklist.loader.features.automation.m.s.q(set, blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.g()), x2, com.blacklist.loader.features.automation.m.a.f(32000));
            if (!q2.N()) {
                this.G("no way to walk to it");
                return;
            }
            if (q2.A().isEmpty()) {
                this.jV = com.blacklist.loader.features.automation.ze.w.L;
                this.zl = this.rB.player.age;
                return;
            }
            this.jr.Y(q2.A());
            this.Xa = blockPos;
            m.r r10 = q2.A().getLast();
            this.jW = new BlockPos(r10.s(), r10.t(), r10.J());
        }
        this.Nx();
    }

    private void B() {
        BlockPos blockPos = this.zx.o();
        if (this.rB.player.age - this.zl > 60) {
            this.G("it did not open");
            return;
        }
        this.XS = Vec3d.ZERO;
        this.Uz = false;
        int n2 = this.Sz();
        if (n2 >= 0 && !this.f(n2)) {
            this.L("Putting the block away");
            return;
        }
        ItemStack itemStack = this.rB.player.getMainHandStack();
        Item item2 = itemStack.isEmpty() ? Items.AIR : itemStack.getItem();
        double d2 = this.g();
        PlacementControl.requestUse((Module)this.tV, (BlockPos)blockPos, (Item)item2, (double)d2, (boolean)true, (boolean)false, () -> !this.Su(), () -> !this.rB.player.isSneaking() && this.rB.player.getVelocity().horizontalLengthSquared() < 1.0E-4 && PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos, (double)d2), bl -> {
            this.zd = this.rB.player.age;
            if (!bl.booleanValue()) {
                return;
            }
            this.jV = com.blacklist.loader.features.automation.ze.w.G;
            this.zl = this.rB.player.age;
            this.B = -1000000000;
        });
        this.L("Opening the restock container at " + blockPos.toShortString());
    }

    private boolean E(p p2) {
        ItemStack itemStack;
        int n3;
        int n4;
        Object object;
        Item item2;
        int n5 = this.rB.player.age;
        this.S2();
        Screen screen2 = this.rB.currentScreen;
        ScreenHandler screenHandler = this.rB.player.currentScreenHandler;
        if (!(screen2 instanceof HandledScreen) || screenHandler == this.rB.player.playerScreenHandler) {
            if (n5 - this.zl <= 60) {
                this.L("Waiting for the container to open");
                return true;
            }
            this.G("it did not open");
            return false;
        }
        if (this.B == -1000000000) {
            this.B = n5;
        }
        int n6 = screenHandler.slots.size() - 36;
        if (n5 - this.zl > 400) {
            if (this.rr && n6 > 0) {
                this.g(screenHandler, n6);
            }
            this.rB.player.closeHandledScreen();
            this.G("the clicks took too long");
            return true;
        }
        this.L("Restocking at " + this.zx.o().toShortString());
        if (!this.P(screenHandler, n5) || n5 - this.u < 4 || !screenHandler.getCursorStack().isEmpty()) {
            return true;
        }
        if (n6 <= 0) {
            this.rB.player.closeHandledScreen();
            this.G("not a container menu");
            return true;
        }
        if (!this.rr) {
            this.rr = true;
            ++this.zf;
            if (screenHandler.getRevision() == 0) {
                BlacklistLog.info((String)this.SU(), (String)"Restock: the container at {} sent no contents in {} ticks; reading it as it is", (Object[])new Object[]{this.zx.o().toShortString(), 40});
            }
        }
        Item item3 = item2 = (Boolean)this.rt.getValue() != false ? this.S0() : null;
        if (((Boolean)this.Up.getValue()).booleanValue()) {
            object = this.St();
            for (n4 = n6; n4 < screenHandler.slots.size(); ++n4) {
                ItemStack itemStack2 = screenHandler.slots.get(n4).getStack();
                if (!com.blacklist.loader.features.automation.ze.G(itemStack2, item2) || object.containsKey(itemStack2.getItem()) || this.re.contains(n4) || !com.blacklist.loader.features.automation.ze.q(screenHandler, 0, n6, itemStack2)) continue;
                this.X(screenHandler, n4);
                return true;
            }
        }
        object = null;
        n4 = -1;
        boolean bl = false;
        for (n3 = 0; n3 < n6; ++n3) {
            itemStack = screenHandler.slots.get(n3).getStack();
            if (itemStack.isEmpty() || this.re.contains(n3) || this.UB.getOrDefault(itemStack.getItem(), 0) <= 0) continue;
            if (!com.blacklist.loader.features.automation.ze.q(screenHandler, n6, screenHandler.slots.size(), itemStack)) {
                bl = true;
                continue;
            }
            if (object == null) {
                object = itemStack.getItem();
            }
            if (itemStack.getItem() != object || n4 >= 0 && !com.blacklist.loader.features.automation.ze.j(itemStack.getCount(), screenHandler.slots.get(n4).getStack().getCount(), this.UB.get(object))) continue;
            n4 = n3;
        }
        if (n4 >= 0) {
            n3 = this.s((Item)object);
            this.C(screenHandler, n4);
            int n7 = this.s((Item)object) - n3;
            if (n7 <= 0) {
                this.re.add(n4);
                return true;
            }
            this.zc += n7;
            this.UB.merge((Item)object, -n7, Integer::sum);
            this.XO.merge((Item)object, n7, Integer::sum);
            return true;
        }
        if (bl && ((Boolean)this.Up.getValue()).booleanValue()) {
            for (n3 = n6; n3 < screenHandler.slots.size(); ++n3) {
                itemStack = screenHandler.slots.get(n3).getStack();
                if (!com.blacklist.loader.features.automation.ze.G(itemStack, item2) || this.jg.contains(itemStack.getItem()) || this.UB.getOrDefault(itemStack.getItem(), 0) > 0 || this.re.contains(n3) || !com.blacklist.loader.features.automation.ze.q(screenHandler, 0, n6, itemStack)) continue;
                this.X(screenHandler, n3);
                return true;
            }
        }
        if (bl) {
            this.rR = true;
        }
        this.g(screenHandler, n6);
        this.rB.player.closeHandledScreen();
        this.G(bl ? "no room left in the inventory" : (this.UB.values().stream().anyMatch(n2 -> n2 > 0) ? "took what it had" : "took everything needed"));
        return true;
    }

    private boolean P(ScreenHandler screenHandler, int n2) {
        return n2 - this.B >= 6 && (screenHandler.getRevision() != 0 || n2 - this.B >= 40);
    }

    private static boolean G(ItemStack itemStack, Item item2) {
        return !itemStack.isEmpty() && itemStack.getItem() instanceof BlockItem && !com.blacklist.loader.features.automation.ze.j(itemStack) && itemStack.getComponentChanges().isEmpty() && !itemStack.isOf(item2);
    }

    private void X(ScreenHandler screenHandler, int n2) {
        Item item2 = screenHandler.slots.get(n2).getStack().getItem();
        int n3 = this.s(item2);
        this.C(screenHandler, n2);
        this.zN += Math.max(0, n3 - this.s(item2));
        this.re.add(n2);
    }

    private void g(ScreenHandler screenHandler, int n2) {
        HashMap<Item, Integer> hashMap = new HashMap<Item, Integer>();
        for (int i2 = 0; i2 < n2; ++i2) {
            ItemStack itemStack = screenHandler.slots.get(i2).getStack();
            if (itemStack.isEmpty() || this.re.contains(i2)) continue;
            hashMap.merge(itemStack.getItem(), itemStack.getCount(), Integer::sum);
        }
        this.U6.put(this.zx, hashMap);
        f f2 = this.R(this.zx);
        if (f2 != null) {
            this.U6.put(f2, hashMap);
        }
    }

    private void C(ScreenHandler screenHandler, int n2) {
        this.rB.interactionManager.clickSlot(screenHandler.syncId, n2, 0, SlotActionType.QUICK_MOVE, this.rB.player);
        this.u = this.rB.player.age;
    }

    private static boolean q(ScreenHandler screenHandler, int n2, int n3, ItemStack itemStack) {
        for (int i2 = n2; i2 < n3; ++i2) {
            ItemStack itemStack2 = screenHandler.slots.get(i2).getStack();
            if (!itemStack2.isEmpty() && (!ItemStack.areItemsAndComponentsEqual(itemStack2, itemStack) || itemStack2.getCount() >= itemStack2.getMaxCount())) continue;
            return true;
        }
        return false;
    }

    private String Sp() {
        if (!this.Sx()) {
            return "";
        }
        int n2 = 0;
        for (f f2 : this.x()) {
            if (!f2.u().equals(this.A())) continue;
            ++n2;
        }
        String object = n2 == 0 ? "No chests selected. Look at a chest that holds the build's blocks and press Select chest." : n2 + (n2 == 1 ? " chest selected." : " chests selected.") + ((Boolean)this.Ue.getValue() != false ? " Before each layer it takes that layer's blocks from them." : " Turn on Take Blocks From Chests to use them.");
        return this.rx && this.rV ? (String)object + " " + this.Sm() + "." : object;
    }

    private String Nk() {
        if (!this.Sx()) {
            return "Join a world first.";
        }
        if (this.rV) {
            return this.rx ? "Already stocking." : "Turn the builder off first; it stocks between builds.";
        }
        String string = BotPanel.running((Module)this.tV);
        if (string != null) {
            return "Turn off " + string + " first; one bot runs at a time.";
        }
        if (this.k) {
            return "Stop and save the Build Recorder first.";
        }
        p p2 = this.Un;
        if (p2 == null) {
            return this.U9 == null ? "Load a schematic and set its origin first." : "Set the origin first.";
        }
        if (!p2.F) {
            return "Still checking the world; try again in a moment.";
        }
        if (this.d(p2).isEmpty()) {
            return "The build needs no more blocks.";
        }
        int n2 = this.S9().size();
        if (n2 == 0) {
            return "Select the material chests first: look at a chest, barrel or shulker box within " + ((Double)this.Xr.getValue()).intValue() + " blocks and press Select chest.";
        }
        long l5 = System.currentTimeMillis();
        if (l5 - this.lV > 10000L) {
            this.lV = l5;
            return "Press Stock materials again within 10 seconds to start. It checks the " + n2 + (n2 == 1 ? " chest" : " chests") + " for what they already hold, buys only what is still short from /ah, cheapest first, at most " + com.blacklist.loader.features.automation.o.w(((Double)this.P.getValue()).longValue()) + " a block and " + com.blacklist.loader.features.automation.o.w(((Double)this.jM.getValue()).longValue()) + " in all, and puts it into them.";
        }
        this.lV = 0L;
        this.rz = l5;
        this.p();
        if (this.rx && this.rV) {
            return "Stocking: checking " + n2 + (n2 == 1 ? " chest" : " chests") + " first.";
        }
        this.rz = 0L;
        return this.XP != null ? this.XP + "." : "Stocking did not start.";
    }

    private List<f> S9() {
        ArrayList<f> arrayList = new ArrayList<f>();
        double d2 = (Double)this.Xr.getValue() * (Double)this.Xr.getValue();
        String string = this.A();
        for (f f2 : this.x()) {
            if (!f2.u().equals(string) || !(this.rB.player.squaredDistanceTo(Vec3d.ofCenter(f2.o())) <= d2)) continue;
            arrayList.add(f2);
        }
        return arrayList;
    }

    private void Nn() {
        p p2;
        if (this.zg) {
            this.e();
        }
        if ((p2 = this.Un) == null || !p2.F) {
            this.l("set the schematic and its origin first");
            return;
        }
        List<f> list = this.S9();
        if (list.isEmpty()) {
            this.l("no material chests are selected within Restock Distance");
            return;
        }
        if (p2.D <= 200000) {
            this.J(p2, p2.D);
        }
        this.rV = true;
        this.rx = true;
        this.rd = false;
        this.C = this.rB.world;
        this.zk = this.rB.player;
        this.zL.J();
        this.zu = System.currentTimeMillis();
        this.UM = com.blacklist.loader.features.automation.ze.l.N;
        this.d.addAll(list);
        BlacklistLog.info((String)this.SU(), (String)"Stocking started for {}: reading {} containers within {} blocks", (Object[])new Object[]{this.U9.name(), list.size(), this.Xr.getValue()});
        this.N("stocking " + this.U9.name() + ": checking " + list.size() + (list.size() == 1 ? " chest" : " chests") + " for what they hold first.");
    }

    private void l(p p2) {
        Object object;
        if (this.jV == com.blacklist.loader.features.automation.ze.w.U) {
            this.v(p2);
            return;
        }
        if (this.jV == com.blacklist.loader.features.automation.ze.w.L) {
            this.B();
            return;
        }
        if (this.UM == com.blacklist.loader.features.automation.ze.l.N) {
            f f2 = this.Q(this.d);
            if (f2 != null) {
                this.S(f2);
                return;
            }
            this.W(p2);
            return;
        }
        if (this.UM == com.blacklist.loader.features.automation.ze.l.Y) {
            object = this.Sy();
            if (object == com.blacklist.loader.features.automation.ze.o.l) {
                return;
            }
            if (object == com.blacklist.loader.features.automation.ze.o.V) {
                this.rd = true;
            }
            this.UM = com.blacklist.loader.features.automation.ze.l.b;
        }
        if (this.U4.isEmpty()) {
            if (!this.rd) {
                this.UM = com.blacklist.loader.features.automation.ze.l.Y;
                return;
            }
            this.b((String)null);
            return;
        }
        object = new ArrayList();
        for (f f3 : this.XN.keySet()) {
            if (this.zF.contains(f3) || this.UO.getOrDefault(f3, 0) <= 0 && Collections.disjoint(this.XN.get(f3).keySet(), this.U4.keySet())) continue;
            ((ArrayList)object).add(f3);
        }
        f f4 = this.Q((Collection<f>)object);
        if (f4 == null) {
            this.b("the selected chests are full");
            return;
        }
        this.S(f4);
    }

    private f Q(Collection<f> collection) {
        f f2 = null;
        double d2 = Double.MAX_VALUE;
        for (f f3 : collection) {
            double d3;
            if (this.jy.contains(f3) || this.XR.contains(f3) || !((d3 = this.rB.player.squaredDistanceTo(Vec3d.ofCenter(f3.o()))) < d2)) continue;
            f2 = f3;
            d2 = d3;
        }
        return f2;
    }

    private void S(f f2) {
        this.zx = f2;
        this.jV = com.blacklist.loader.features.automation.ze.w.U;
        this.zl = this.rB.player.age;
        this.zN = 0;
        this.zc = 0;
        this.re.clear();
        this.zJ = false;
        this.jr.h();
        this.jD = List.of();
        PlacementControl.cancel((Module)this.tV);
        BlacklistLog.info((String)this.SU(), (String)"Stocking: going to {} to {}", (Object[])new Object[]{f2.o().toShortString(), this.UM == com.blacklist.loader.features.automation.ze.l.N ? "read it" : "put " + com.blacklist.loader.features.automation.ze.H(this.U4) + " blocks in"});
        this.L((this.UM == com.blacklist.loader.features.automation.ze.l.N ? "Checking the chest at " : "Taking the materials to the chest at ") + f2.o().toShortString());
    }

    private void K(String string) {
        f f2 = this.zx;
        BlacklistLog.info((String)this.SU(), (String)"Stocking at {}: {}", (Object[])new Object[]{f2 == null ? "?" : f2.o().toShortString(), string});
        if (f2 != null) {
            if (this.UM == com.blacklist.loader.features.automation.ze.l.N) {
                this.d.remove(f2);
            }
            if (!this.zJ && this.jy.add(f2)) {
                this.N("could not use the chest at " + f2.o().toShortString() + ": " + string + "; going on without it.");
            }
        }
        this.jV = null;
        this.zx = null;
        this.jr.h();
        PlacementControl.cancel((Module)this.tV);
    }

    private boolean O() {
        int n2 = this.rB.player.age;
        this.S2();
        Screen screen2 = this.rB.currentScreen;
        ScreenHandler screenHandler = this.rB.player.currentScreenHandler;
        if (!(screen2 instanceof HandledScreen) || screenHandler == this.rB.player.playerScreenHandler) {
            if (n2 - this.zl <= 60) {
                this.L("Waiting for the chest to open");
                return true;
            }
            this.G("it did not open");
            return false;
        }
        if (this.B == -1000000000) {
            this.B = n2;
        }
        if (n2 - this.zl > 400) {
            this.rB.player.closeHandledScreen();
            this.G("the clicks took too long");
            return true;
        }
        if (!this.P(screenHandler, n2) || n2 - this.u < 4 || !screenHandler.getCursorStack().isEmpty()) {
            return true;
        }
        int n3 = screenHandler.slots.size() - 36;
        if (n3 <= 0) {
            this.rB.player.closeHandledScreen();
            this.G("not a container menu");
            return true;
        }
        f f2 = this.zx;
        if (this.UM == com.blacklist.loader.features.automation.ze.l.b) {
            this.L("Putting materials into the chest at " + f2.o().toShortString());
            for (int i2 = n3; i2 < screenHandler.slots.size(); ++i2) {
                ItemStack itemStack = screenHandler.slots.get(i2).getStack();
                if (itemStack.isEmpty() || this.U4.getOrDefault(itemStack.getItem(), 0) <= 0 || !itemStack.getComponentChanges().isEmpty() || !com.blacklist.loader.features.automation.ze.q(screenHandler, 0, n3, itemStack)) continue;
                Item item2 = itemStack.getItem();
                int n4 = itemStack.getCount();
                this.C(screenHandler, i2);
                int n5 = this.U4.get(item2) - n4;
                if (n5 > 0) {
                    this.U4.put(item2, n5);
                } else {
                    this.U4.remove(item2);
                }
                this.jI.merge(item2, n4, Integer::sum);
                this.zJ = true;
                return true;
            }
            if (!this.U4.isEmpty()) {
                this.zF.add(f2);
            }
        }
        HashMap<Item, Integer> hashMap = new HashMap<Item, Integer>();
        int n6 = 0;
        for (int i3 = 0; i3 < n3; ++i3) {
            ItemStack itemStack2 = screenHandler.slots.get(i3).getStack();
            if (itemStack2.isEmpty()) {
                ++n6;
                continue;
            }
            if (!itemStack2.getComponentChanges().isEmpty()) continue;
            hashMap.merge(itemStack2.getItem(), itemStack2.getCount(), Integer::sum);
        }
        if (!this.XN.containsKey(f2)) {
            BlacklistLog.info((String)this.SU(), (String)"Stocking: the container at {} holds {} kinds of plain items, {} of {} slots free", (Object[])new Object[]{f2.o().toShortString(), hashMap.size(), n6, n3});
        }
        this.XN.put(f2, hashMap);
        this.UO.put(f2, n6);
        f f3 = this.R(f2);
        if (f3 != null) {
            this.XR.add(f3);
            this.d.remove(f3);
            this.XN.remove(f3);
            this.UO.remove(f3);
        }
        this.zJ = true;
        this.rB.player.closeHandledScreen();
        this.G(this.UM == com.blacklist.loader.features.automation.ze.l.N ? "read it" : (this.U4.isEmpty() ? "put everything in" : "it is full"));
        return true;
    }

    private f R(f f2) {
        BlockState blockState = this.rB.world.getBlockState(f2.o());
        if (!(blockState.getBlock() instanceof ChestBlock) || blockState.get(ChestBlock.CHEST_TYPE) == ChestType.SINGLE) {
            return null;
        }
        BlockPos blockPos = f2.o().offset(ChestBlock.getFacing(blockState));
        return new f(f2.u(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    private void W(p p2) {
        Item item3;
        int n3 = 0;
        for (f object2 : this.XN.keySet()) {
            if (this.XR.contains(object2)) continue;
            ++n3;
        }
        if (n3 == 0) {
            this.l("none of the selected chests could be opened");
            return;
        }
        LinkedHashMap<Item, Integer> linkedHashMap = new LinkedHashMap<Item, Integer>(this.d(p2));
        Item item4 = item3 = (Boolean)this.rt.getValue() != false ? this.S0() : null;
        if (item3 != null) {
            linkedHashMap.merge(item3, 32, Integer::sum);
        }
        HashMap<Item, Integer> hashMap = new HashMap<Item, Integer>();
        for (Map<Item, Integer> n4 : this.XN.values()) {
            n4.forEach((item2, n2) -> hashMap.merge((Item)item2, (Integer)n2, Integer::sum));
        }
        for (Item item5 : linkedHashMap.keySet()) {
            hashMap.merge(item5, this.s(item5), Integer::sum);
        }
        this.rq.putAll(com.blacklist.loader.features.automation.ze.c((Map<Item, Integer>)linkedHashMap, hashMap));
        this.Ul = 0;
        Iterator<Object> n5 = this.UO.values().iterator();
        while (n5.hasNext()) {
            int n4 = (Integer)n5.next();
            this.Ul += n4;
        }
        int n6 = com.blacklist.loader.features.automation.ze.H((Map<Item, Integer>)linkedHashMap);
        int n7 = n6 - com.blacklist.loader.features.automation.ze.H(this.rq);
        BlacklistLog.info((String)this.SU(), (String)"Stocking plan: {} chests read, {} of {} blocks at hand, {} free chest slots; to buy {}", (Object[])new Object[]{n3, n7, n6, this.Ul, this.rq});
        this.N("checked " + n3 + (n3 == 1 ? " chest" : " chests") + ": with your inventory they hold " + n7 + " of the " + n6 + " blocks the build still needs.");
        if (this.rq.isEmpty()) {
            this.b("nothing needs buying");
            return;
        }
        for (Map.Entry<Item, Integer> entry : this.rq.entrySet()) {
            this.N("  to buy: " + String.valueOf(entry.getValue()) + " " + com.blacklist.loader.features.automation.ze.t(entry.getKey()));
        }
        this.UM = com.blacklist.loader.features.automation.ze.l.Y;
    }

    public static Map<Item, Integer> c(Map<Item, Integer> map, Map<Item, Integer> map2) {
        LinkedHashMap<Item, Integer> linkedHashMap = new LinkedHashMap<Item, Integer>();
        for (Map.Entry<Item, Integer> entry : map.entrySet()) {
            int n2 = entry.getValue() - map2.getOrDefault(entry.getKey(), 0);
            if (n2 <= 0) continue;
            linkedHashMap.put(entry.getKey(), n2);
        }
        return linkedHashMap;
    }

    public static int H(Map<Item, Integer> map) {
        int n2 = 0;
        for (int n3 : map.values()) {
            n2 += n3;
        }
        return n2;
    }

    private o Sy() {
        if (this.rA) {
            return com.blacklist.loader.features.automation.ze.o.V;
        }
        long l5 = ((Double)this.jM.getValue()).longValue() - this.Xp;
        if (l5 <= 0L) {
            this.y("Max Total Spend is used up; nothing more is bought");
            return com.blacklist.loader.features.automation.ze.o.V;
        }
        for (Map.Entry<Item, Integer> entry : this.rq.entrySet()) {
            Item item2 = entry.getKey();
            if (entry.getValue() <= 0 || this.Ur.contains(item2)) continue;
            if (this.Ul <= 0) {
                this.y("the selected chests have no free slots left; select more chests");
                return com.blacklist.loader.features.automation.ze.o.V;
            }
            int n2 = new ItemStack(item2).getMaxCount();
            int n3 = Math.min(entry.getValue(), this.Ul * n2);
            int n4 = this.q(item2);
            if (n4 < Math.min(n3, n2)) {
                if (!this.U4.isEmpty()) {
                    return com.blacklist.loader.features.automation.ze.o.g;
                }
                this.y("no free inventory room to buy " + com.blacklist.loader.features.automation.ze.t(item2) + " into; empty a few slots");
                return com.blacklist.loader.features.automation.ze.o.V;
            }
            n3 = Math.min(n3, n4);
            this.X6 = item2;
            this.zE = 0;
            this.jr.h();
            this.jD = List.of();
            PlacementControl.cancel((Module)this.tV);
            this.zj.i(item2, n3, ((Double)this.P.getValue()).longValue(), ((Double)this.UL.getValue()).longValue(), l5);
            this.N("buying " + n3 + " " + com.blacklist.loader.features.automation.ze.t(item2) + " from /ah, cheapest first: at most " + com.blacklist.loader.features.automation.o.w(((Double)this.P.getValue()).longValue()) + " a block, " + com.blacklist.loader.features.automation.o.w(((Double)this.UL.getValue()).longValue()) + " a listing, " + com.blacklist.loader.features.automation.o.w(l5) + " left to spend.");
            return com.blacklist.loader.features.automation.ze.o.l;
        }
        return com.blacklist.loader.features.automation.ze.o.V;
    }

    private int q(Item item2) {
        int n2 = new ItemStack(item2).getMaxCount();
        int n3 = 0;
        PlayerInventory playerInventory = this.rB.player.getInventory();
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (itemStack.isEmpty()) {
                n3 += n2;
                continue;
            }
            if (!itemStack.isOf(item2) || !itemStack.getComponentChanges().isEmpty()) continue;
            n3 += Math.max(0, n2 - itemStack.getCount());
        }
        return n3;
    }

    private void z(Item item2, int n2, long l5, String string) {
        if (item2 == null) {
            return;
        }
        if (n2 > 0) {
            int n3 = new ItemStack(item2).getMaxCount();
            int n4 = this.rq.getOrDefault(item2, 0) - n2;
            if (n4 > 0) {
                this.rq.put(item2, n4);
            } else {
                this.rq.remove(item2);
            }
            this.U4.merge(item2, n2, Integer::sum);
            this.j4.merge(item2, n2, Integer::sum);
            this.Ul -= (n2 + n3 - 1) / n3;
        } else {
            this.r2.put(item2, l5);
            this.z_.put(item2, string == null || string.isEmpty() ? "nothing bought" : string);
        }
    }

    private void b(String string) {
        String string2 = BotPanel.duration((long)(System.currentTimeMillis() - this.zu));
        StringBuilder stringBuilder = new StringBuilder("stocking done in ").append(string2);
        if (string != null) {
            stringBuilder.append(" (").append(string).append(')');
        }
        stringBuilder.append(": bought ").append(com.blacklist.loader.features.automation.ze.H(this.j4)).append(" blocks for ").append(com.blacklist.loader.features.automation.o.w(this.Xp)).append(", put ").append(com.blacklist.loader.features.automation.ze.H(this.jI)).append(" into the chests");
        this.N(String.valueOf(stringBuilder) + ".");
        for (Map.Entry<Item, Integer> entry : this.j4.entrySet()) {
            this.N("  bought " + String.valueOf(entry.getValue()) + " " + com.blacklist.loader.features.automation.ze.t(entry.getKey()) + ", put away " + String.valueOf(this.jI.getOrDefault(entry.getKey(), 0)));
        }
        if (!this.U4.isEmpty()) {
            Iterator<Map.Entry<Item, Integer>> iterator = new ArrayList();
            for (Map.Entry object : this.U4.entrySet()) {
                ((ArrayList)((Object)iterator)).add((Map.Entry<Item, Integer>)((Object)((CallSite)((Object)(String.valueOf(object.getValue()) + " " + com.blacklist.loader.features.automation.ze.t((Item)object.getKey()))))));
            }
            this.N("  still in your inventory, no chest had room: " + String.join((CharSequence)", ", iterator));
        }
        for (Map.Entry<Item, Integer> entry : this.rq.entrySet()) {
            String string3 = this.z_.containsKey(entry.getKey()) ? this.z_.get(entry.getKey()) : (this.rA ? "out of money" : (this.Xp >= ((Double)this.jM.getValue()).longValue() ? "Max Total Spend reached" : (this.Ul <= 0 ? "no chest room left" : "not bought")));
            this.N("  still short: " + String.valueOf(entry.getValue()) + " " + com.blacklist.loader.features.automation.ze.t(entry.getKey()) + " (" + string3 + ")");
        }
        BlacklistLog.info((String)this.SU(), (String)"Stocking done: {}; still short {}; reasons {}", (Object[])new Object[]{stringBuilder, this.rq, this.z_});
        this.XP = "Last stocking: bought " + com.blacklist.loader.features.automation.ze.H(this.j4) + ", put away " + com.blacklist.loader.features.automation.ze.H(this.jI) + (String)(this.rq.isEmpty() ? "" : ", " + com.blacklist.loader.features.automation.ze.H(this.rq) + " still short");
        NotificationManager.getInstance().push("Auto Builder", "Stocking done: " + com.blacklist.loader.features.automation.ze.H(this.jI) + " blocks put away" + (String)(this.rq.isEmpty() ? "" : ", " + com.blacklist.loader.features.automation.ze.H(this.rq) + " still short"), this.rq.isEmpty() ? NotificationManager.NotifType.SUCCESS : NotificationManager.NotifType.WARNING, 8000L);
        this.rV = false;
        this.ST();
    }

    private String Sm() {
        String string = this.UM == com.blacklist.loader.features.automation.ze.l.N ? "checking the chests" : (this.UM == com.blacklist.loader.features.automation.ze.l.Y ? "buying" : "putting materials away");
        return "Stocking, " + string + ": bought " + com.blacklist.loader.features.automation.ze.H(this.j4) + " for " + com.blacklist.loader.features.automation.o.w(this.Xp) + ", " + com.blacklist.loader.features.automation.ze.H(this.jI) + " put away, " + BotPanel.duration((long)(System.currentTimeMillis() - this.zu));
    }

    private Path o() {
        return AutoBuilder.folder().resolve(com.blacklist.loader.features.automation.k.Q(((String)this.jU.getValue()).trim()));
    }

    private void k(p p2) {
        this.jj = p2;
        this.zm = null;
        this.X3 = null;
        if (p2 == null || ((String)this.jU.getValue()).isBlank()) {
            return;
        }
        try {
            List<int[]> list = com.blacklist.loader.features.automation.k.H(this.o());
            if (list.isEmpty()) {
                return;
            }
            ArrayList<Integer> arrayList = new ArrayList<Integer>();
            for (int[] nArray : list) {
                int n2 = p2.B(nArray[0], nArray[1], nArray[2]);
                if (n2 < 0) continue;
                arrayList.add(n2);
            }
            this.zm = arrayList.stream().mapToInt(Integer::intValue).toArray();
            BlacklistLog.info((String)this.SU(), (String)"Recorded order of {}: {} cells ({} not in the schematic)", (Object[])new Object[]{((String)this.jU.getValue()).trim(), this.zm.length, list.size() - this.zm.length});
        }
        catch (IOException iOException) {
            this.X3 = iOException.getMessage();
            BlacklistLog.info((String)this.SU(), (String)"Could not read the recorded order: {}", (Object[])new Object[]{iOException.toString()});
        }
    }

    private String Y() {
        if (!this.Sx()) {
            return "Join a world first.";
        }
        if (this.rV) {
            return "Turn the builder off before recording.";
        }
        p p2 = this.Un;
        if (p2 == null) {
            return this.U9 == null ? "Load a schematic and set its origin first." : "Set the origin first.";
        }
        if (this.k) {
            return "Already recording: " + this.Xw.size() + " blocks so far.";
        }
        if (p2.D > 200000) {
            return "This schematic is too big to record (" + p2.D + " blocks).";
        }
        this.jw = new BitSet(p2.D);
        for (int i2 = 0; i2 < p2.D; ++i2) {
            BlockState blockState = p2.g(i2);
            if (blockState == null || !this.rB.world.getBlockState(p2.P(i2)).isOf(blockState.getBlock())) continue;
            this.jw.set(i2);
        }
        this.Xw.clear();
        this.zw.clear();
        this.k = true;
        BlacklistLog.info((String)this.SU(), (String)"Build Recorder started on {} ({} of {} blocks already stand)", (Object[])new Object[]{this.U9.name(), this.jw.cardinality(), p2.D});
        return "Recording: place the blocks of " + this.U9.name() + " in the order you want them built, then press Stop and save the recording.";
    }

    private void J(p p2) {
        if (!this.k) {
            return;
        }
        BlockPos blockPos = this.rB.player.getBlockPos();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int i2 = Math.max(p2.K, blockPos.getX() - 8); i2 <= Math.min(p2.L, blockPos.getX() + 8); ++i2) {
            for (int i3 = Math.max(p2.h, blockPos.getY() - 8); i3 <= Math.min(p2.G, blockPos.getY() + 8); ++i3) {
                for (int i4 = Math.max(p2.r, blockPos.getZ() - 8); i4 <= Math.min(p2.S, blockPos.getZ() + 8); ++i4) {
                    int n2 = p2.x(i2, i3, i4);
                    if (n2 < 0 || this.zw.contains(n2) || this.jw.get(n2) || p2.g(n2) == null || !this.rB.world.getBlockState(mutable.set(i2, i3, i4)).isOf(p2.g(n2).getBlock())) continue;
                    this.Xw.add(n2);
                    this.zw.add(n2);
                }
            }
        }
    }

    private void h(String string) {
        this.k = false;
        BlacklistLog.info((String)this.SU(), (String)"Build Recorder stopped without saving: {} ({} blocks recorded)", (Object[])new Object[]{string, this.Xw.size()});
        this.N("the Build Recorder stopped without saving: " + string + ".");
        this.Xw.clear();
        this.zw.clear();
    }

    private String q() {
        int n2;
        if (!this.k) {
            return "The Build Recorder is not recording.";
        }
        p p2 = this.Un;
        this.k = false;
        if (p2 == null || this.Xw.isEmpty()) {
            this.Xw.clear();
            this.zw.clear();
            return "Nothing was placed, so nothing was saved.";
        }
        ArrayList<int[]> arrayList = new ArrayList<int[]>();
        for (int recordedBlock : this.Xw) {
            arrayList.add(new int[]{p2.R.x(recordedBlock), p2.R.y(recordedBlock), p2.R.z(recordedBlock)});
        }
        Path object = this.o();
        try {
            com.blacklist.loader.features.automation.k.B((Path)object, p2.R.name(), arrayList);
        }
        catch (IOException iOException) {
            return "Could not save the recording: " + iOException.getMessage();
        }
        n2 = arrayList.size();
        this.Xw.clear();
        this.zw.clear();
        this.k(p2);
        BlacklistLog.info((String)this.SU(), (String)"Saved the build order of {} blocks to {}", (Object[])new Object[]{n2, object.getFileName()});
        return "Saved the order of " + n2 + " blocks to " + String.valueOf(object.getFileName()) + ". Follow Recording builds in this order.";
    }

    private String R() {
        if (this.k) {
            this.h("you deleted the recording");
        }
        if (((String)this.jU.getValue()).isBlank()) {
            return "Pick a schematic first.";
        }
        try {
            boolean bl = Files.deleteIfExists(this.o());
            this.k(this.Un);
            return bl ? "Deleted the recorded order of " + ((String)this.jU.getValue()).trim() + "." : "This schematic has no recording.";
        }
        catch (IOException iOException) {
            return "Could not delete the recording: " + iOException.getMessage();
        }
    }

    private String h() {
        if (this.k) {
            return " Recording the build order: " + this.Xw.size() + " blocks so far.";
        }
        if (this.X3 != null) {
            return " Its recording could not be read: " + this.X3 + ".";
        }
        if (this.zm != null && this.zm.length > 0) {
            return " Recorded order: " + this.zm.length + " blocks" + ((Boolean)this.rZ.getValue() != false ? ", followed." : ", not followed.");
        }
        return "";
    }

    private boolean L(p p2) {
        int n2;
        int n3;
        List<f> list;
        if (this.rA) {
            return false;
        }
        long l5 = ((Double)this.jM.getValue()).longValue() - this.Xp;
        if (l5 <= 0L) {
            this.y("Max Total Spend is used up; buying stops for this run");
            return false;
        }
        Item item2 = null;
        int n4 = 0;
        Item item3 = this.Uy > 0 ? this.S0() : null;
        List<f> list2 = list = (Boolean)this.Ue.getValue() != false ? this.SP() : List.of();
        if (item3 != null && !this.Ur.contains(item3) && this.s(item3) + this.I(item3) < 32 && !this.y(item3, list, this.jC)) {
            item2 = item3;
            n4 = 32 - this.s(item3) - this.I(item3);
        } else {
            for (Map.Entry<Item, Integer> entry : this.d(p2).entrySet()) {
                int n5;
                Item item4 = entry.getKey();
                if (this.Ur.contains(item4) || !this.UJ.containsKey(item4) || this.y(item4, list, this.jC) || (n5 = entry.getValue() - this.s(item4) - this.I(item4)) <= 0) continue;
                item2 = item4;
                n4 = n5;
                break;
            }
        }
        if (item2 == null) {
            return false;
        }
        int n6 = this.q(item2);
        if (n6 < Math.min(n4, n3 = new ItemStack(item2).getMaxCount()) && this.c(p2, item2, n2 = Math.max(1, (Math.min(n4, n3 * 4) - n6 + n3 - 1) / n3))) {
            return true;
        }
        if ((n4 = Math.min(n4, n6)) <= 0) {
            this.y("no free inventory slot to buy " + com.blacklist.loader.features.automation.ze.t(item2) + " into; make room" + ((Boolean)this.V.getValue() != false ? " or carry a shulker box with free slots" : " or turn on Use Carried Shulkers"));
            return false;
        }
        this.X6 = item2;
        this.zE = 0;
        this.jr.h();
        this.jD = List.of();
        PlacementControl.cancel((Module)this.tV);
        this.zj.i(item2, n4, ((Double)this.P.getValue()).longValue(), ((Double)this.UL.getValue()).longValue(), l5);
        this.N("buying " + n4 + " " + com.blacklist.loader.features.automation.ze.t(item2) + " from /ah: at most " + com.blacklist.loader.features.automation.o.w(((Double)this.P.getValue()).longValue()) + " a block, " + com.blacklist.loader.features.automation.o.w(((Double)this.UL.getValue()).longValue()) + " a listing, " + com.blacklist.loader.features.automation.o.w(l5) + " left to spend.");
        return true;
    }

    private void J() {
        this.S2();
        this.Uz = false;
        if (this.Su() && this.zj.running()) {
            this.zj.l("you moved");
        }
        if (this.zj.running() && this.zE < 4) {
            this.zE = this.rB.player.isOnGround() && this.rB.player.getVelocity().horizontalLengthSquared() < 1.0E-4 ? this.zE + 1 : 0;
            this.L("Stopping to buy " + com.blacklist.loader.features.automation.ze.t(this.X6));
            return;
        }
        if (this.zj.running() && this.zj.tick() == t.i.S) {
            this.L("Buying " + com.blacklist.loader.features.automation.ze.t(this.X6) + " from /ah");
            return;
        }
        this.Xp += this.zj.T();
        this.UK += this.zj.r();
        String string = com.blacklist.loader.features.automation.ze.t(this.X6);
        if (this.zj.r() > 0) {
            this.N("bought " + this.zj.r() + " " + string + " for " + com.blacklist.loader.features.automation.o.w(this.zj.T()) + (String)(this.zj.D().isEmpty() ? "" : " (" + this.zj.D() + ")") + ".");
            NotificationManager.getInstance().push("Auto Builder", "Bought " + this.zj.r() + " " + string + " for " + com.blacklist.loader.features.automation.o.w(this.zj.T()), NotificationManager.NotifType.SUCCESS);
        }
        if (this.zj.r() == 0) {
            this.Ur.add(this.X6);
            this.N("could not buy " + string + ": " + (this.zj.D().isEmpty() ? "nothing bought" : this.zj.D()) + ".");
        }
        if (this.zj.k()) {
            this.rA = true;
        }
        if (this.rx) {
            this.z(this.X6, this.zj.r(), this.zj.j(), this.zj.D());
        }
        BlacklistLog.info((String)this.SU(), (String)"Buying {} ended {}: bought {} for {}; this run {} for {}", (Object[])new Object[]{string, this.zj.state(), this.zj.r(), com.blacklist.loader.features.automation.o.w(this.zj.T()), this.UK, com.blacklist.loader.features.automation.o.w(this.Xp)});
        this.X6 = null;
        this.zd = this.rB.player.age;
    }

    private static boolean j(ItemStack itemStack) {
        BlockItem blockItem;
        Item item2 = itemStack.getItem();
        return item2 instanceof BlockItem && (blockItem = (BlockItem)item2).getBlock() instanceof ShulkerBoxBlock;
    }

    private boolean B(BlockPos blockPos) {
        return this.rB.world.isChunkLoaded(blockPos) && this.rB.world.getBlockState(blockPos).getBlock() instanceof ShulkerBoxBlock;
    }

    private static List<ItemStack> N(ItemStack itemStack) {
        ContainerComponent containerComponent = itemStack.get(DataComponentTypes.CONTAINER);
        if (containerComponent == null) {
            return List.of();
        }
        return containerComponent.streamNonEmpty().toList();
    }

    private int P(Item item2) {
        if (!this.Sx() || item2 == null) {
            return 0;
        }
        int n2 = 0;
        PlayerInventory playerInventory = this.rB.player.getInventory();
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (!com.blacklist.loader.features.automation.ze.j(itemStack)) continue;
            for (ItemStack itemStack2 : com.blacklist.loader.features.automation.ze.N(itemStack)) {
                if (!itemStack2.isOf(item2)) continue;
                n2 += itemStack2.getCount();
            }
        }
        return n2;
    }

    private int I(Item item2) {
        return (Boolean)this.V.getValue() != false && this.rY != this.UQ ? this.P(item2) : 0;
    }

    private boolean K() {
        return (Boolean)this.V.getValue() != false && this.rY != this.UQ && this.rU == null && this.rF == null && !this.Ss() && this.rB.player.isOnGround() && !this.rB.player.isTouchingWater();
    }

    private Map<Item, Integer> F(p p2) {
        HashMap<Item, Integer> hashMap = new HashMap<Item, Integer>();
        for (int i2 = 0; i2 < p2.D; ++i2) {
            BlockItem blockItem;
            if (p2.y(i2) != q.r.y || p2.g(i2) == null || p2.a[p2.N[i2]] != null || p2.W(i2) || (blockItem = com.blacklist.loader.features.automation.q.d(p2.g(i2))) == null) continue;
            hashMap.merge(blockItem, p2.P(i2).getY() - p2.h, Math::min);
        }
        return hashMap;
    }

    private List<Integer> h(p p2, Set<Item> set) {
        Map<Item, Integer> map = this.Xb != null && this.XM != null ? this.XM : this.F(p2);
        Item item2 = (Boolean)this.rt.getValue() != false ? this.S0() : null;
        PlayerInventory playerInventory = this.rB.player.getInventory();
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (!com.blacklist.loader.features.automation.ze.G(itemStack, item2) || set.contains(itemStack.getItem()) || map.getOrDefault(itemStack.getItem(), Integer.MAX_VALUE) <= this.E) continue;
            arrayList.add(i2);
        }
        arrayList.sort(Comparator.comparingInt(n2 -> -map.getOrDefault(playerInventory.getStack((int)n2).getItem(), Integer.MAX_VALUE).intValue()));
        return arrayList;
    }

    private boolean c(p p2, Item item2, int n2) {
        if (!this.K()) {
            return false;
        }
        PlayerInventory playerInventory = this.rB.player.getInventory();
        int n3 = -1;
        int n4 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            int n5;
            ItemStack itemStack = playerInventory.getStack(i2);
            if (!com.blacklist.loader.features.automation.ze.j(itemStack) || itemStack.getCount() != 1 || (n5 = 27 - com.blacklist.loader.features.automation.ze.N(itemStack).size()) <= n4) continue;
            n4 = n5;
            n3 = i2;
        }
        if (n3 < 0) {
            return false;
        }
        List<Integer> list = this.h(p2, Set.of(item2));
        if (list.isEmpty()) {
            this.a("your inventory is full of blocks the current layer needs, so nothing can go into a shulker box to make room for " + com.blacklist.loader.features.automation.ze.t(item2));
            return false;
        }
        return this.l(p2, n3, true, Math.min(n2, Math.min(n4, list.size())), item2, Map.of());
    }

    private boolean o(p p2) {
        Map<Item, Integer> map = null;
        LinkedHashMap<Item, Integer> linkedHashMap = new LinkedHashMap<Item, Integer>();
        for (Item item2 : this.UJ.keySet()) {
            int n2;
            if (item2 == null || this.P(item2) == 0) continue;
            if (map == null) {
                map = this.d(p2);
            }
            if ((n2 = map.getOrDefault(item2, 0) - this.s(item2)) <= 0) continue;
            linkedHashMap.put(item2, n2);
        }
        return this.b(linkedHashMap);
    }

    private boolean b(Map<Item, Integer> map) {
        if (map.isEmpty() || !this.K() || this.Un == null) {
            return false;
        }
        PlayerInventory playerInventory = this.rB.player.getInventory();
        int n2 = -1;
        int n3 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (!com.blacklist.loader.features.automation.ze.j(itemStack) || itemStack.getCount() != 1) continue;
            int n4 = 0;
            for (ItemStack itemStack2 : com.blacklist.loader.features.automation.ze.N(itemStack)) {
                if (!map.containsKey(itemStack2.getItem())) continue;
                n4 += itemStack2.getCount();
            }
            if (n4 <= n3) continue;
            n3 = n4;
            n2 = i2;
        }
        if (n2 < 0) {
            return false;
        }
        return this.l(this.Un, n2, false, 0, null, map);
    }

    private boolean l(p p2, int n2, boolean bl, int n3, Item item2, Map<Item, Integer> map) {
        BlockPos blockPos = this.B(p2);
        if (blockPos == null) {
            this.a("there is no free floor right beside you to set a shulker box down on");
            return false;
        }
        PlayerInventory playerInventory = this.rB.player.getInventory();
        this.z8 = blockPos;
        this.rS = n2;
        this.jm = playerInventory.getStack(n2).getItem();
        this.J = this.s(this.jm);
        this.h = bl;
        this.zW = n3;
        this.Xk = item2;
        this.jz.clear();
        this.jz.putAll(map);
        this.jt.clear();
        this.Xd = false;
        this.z4 = null;
        this.U1 = 0;
        this.rv = 0;
        this.XM = this.F(p2);
        this.Xb = com.blacklist.loader.features.automation.ze.a.d;
        this.XJ = this.rB.player.age;
        this.jr.h();
        this.jD = List.of();
        PlacementControl.cancel((Module)this.tV);
        BlacklistLog.info((String)this.SU(), (String)"Shulker box: setting {} from slot {} down at {} to {}", (Object[])new Object[]{com.blacklist.loader.features.automation.ze.t(this.jm), n2, blockPos.toShortString(), bl ? "store up to " + n3 + " stacks and make room for " + com.blacklist.loader.features.automation.ze.t(item2) : "take out " + com.blacklist.loader.features.automation.ze.k(map)});
        this.L(bl ? "Making room in a shulker box" : "Taking blocks out of a shulker box");
        return true;
    }

    private BlockPos B(p p2) {
        BlockPos blockPos = this.Sj();
        Vec3d vec3d = this.rB.player.getEyePos();
        double d2 = this.g() - 0.2;
        BlockPos blockPos2 = null;
        int n2 = Integer.MAX_VALUE;
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                Vec3d vec3d2;
                BlockHitResult blockHitResult;
                Vec3d vec3d3;
                BlockPos blockPos3;
                if (i2 == 0 && i3 == 0 || i2 * i2 + i3 * i3 >= n2 || !this.u(p2, blockPos3 = blockPos.add(i2, 0, i3)) || vec3d.squaredDistanceTo(vec3d3 = new Vec3d((double)blockPos3.getX() + 0.5, blockPos3.getY(), (double)blockPos3.getZ() + 0.5)) > d2 * d2 || (blockHitResult = this.rB.world.raycast(new RaycastContext(vec3d, vec3d2 = vec3d3.add(vec3d3.subtract(vec3d).normalize().multiply(0.1)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.rB.player))).getType() != HitResult.Type.BLOCK || !blockHitResult.getBlockPos().equals(blockPos3.down()) || blockHitResult.getSide() != Direction.UP) continue;
                blockPos2 = blockPos3;
                n2 = i2 * i2 + i3 * i3;
            }
        }
        return blockPos2;
    }

    private boolean u(p p2, BlockPos blockPos) {
        if (!this.rB.world.isChunkLoaded(blockPos) || p2.J(blockPos.getX(), blockPos.getY(), blockPos.getZ())) {
            return false;
        }
        BlockState blockState = this.rB.world.getBlockState(blockPos);
        if (!(blockState.isReplaceable() && blockState.getFluidState().isEmpty() && this.R(blockPos.up()))) {
            return false;
        }
        BlockPos blockPos2 = blockPos.down();
        if (!this.rB.world.getBlockState(blockPos2).isSideSolidFullSquare(this.rB.world, blockPos2, Direction.UP) || !PlacementControl.usableSupport((BlockPos)blockPos2)) {
            return false;
        }
        Box box2 = new Box(blockPos);
        return !this.rB.player.getBoundingBox().intersects(box2) && this.rB.world.getNonSpectatingEntities(LivingEntity.class, box2).isEmpty();
    }

    private void O(p p2) {
        switch (this.Xb.ordinal()) {
            case 0: {
                this.b(p2);
                break;
            }
            case 1: {
                this.C();
                break;
            }
            case 2: {
                this.SN();
                break;
            }
            case 3: {
                this.P();
                break;
            }
            case 4: {
                this.x(p2);
            }
        }
    }

    private void b(p p2) {
        int n2 = this.rB.player.age;
        if (n2 - this.XJ > 80) {
            this.u(false, "a shulker box did not go down beside you: " + PlacementControl.rejection((Module)this.tV));
            return;
        }
        PlayerInventory playerInventory = this.rB.player.getInventory();
        if (!playerInventory.getStack(this.rS).isOf(this.jm)) {
            this.u(false, "the shulker box left its inventory slot");
            return;
        }
        this.XS = Vec3d.ZERO;
        this.Uz = false;
        if (this.rS >= 9) {
            this.SJ();
            return;
        }
        if (!this.f(this.rS)) {
            this.L("Taking out a shulker box");
            return;
        }
        BlockPos blockPos = this.z8;
        BlockPos blockPos2 = blockPos.down();
        if (this.B(blockPos)) {
            this.Xd = true;
            this.Xb = com.blacklist.loader.features.automation.ze.a.O;
            this.XJ = n2;
            return;
        }
        if (!this.u(p2, blockPos)) {
            this.u(false, "the spot for the shulker box is no longer free");
            return;
        }
        Vec3d vec3d = new Vec3d((double)blockPos.getX() + 0.5, blockPos.getY(), (double)blockPos.getZ() + 0.5);
        float[] fArray = RotationController.toward((Vec3d)this.rB.player.getEyePos(), (Vec3d)vec3d);
        this.aimPlacement(fArray[0], fArray[1]);
        BlockHitResult blockHitResult = new BlockHitResult(vec3d, Direction.UP, blockPos2, false);
        double d2 = this.g();
        Item item2 = this.jm;
        boolean bl2 = PlacementControl.requestPlaceAt((Module)this.tV, (BlockPos)blockPos, (BlockHitResult)blockHitResult, (Item)item2, (double)d2, (boolean)false, () -> PlacementControl.replaceable((BlockPos)blockPos) && !this.Su(), () -> PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos2, (double)d2) && this.rB.player.getVelocity().horizontalLengthSquared() < 1.0E-4, bl -> {
            this.zd = this.rB.player.age;
            if (!bl.booleanValue() || this.Xb != com.blacklist.loader.features.automation.ze.a.d) {
                return;
            }
            this.Xd = true;
            this.Xb = com.blacklist.loader.features.automation.ze.a.O;
            this.XJ = this.rB.player.age;
        });
        this.L(bl2 ? "Setting a shulker box down at " + blockPos.toShortString() : "Cannot set the shulker box down: " + PlacementControl.rejection((Module)this.tV));
    }

    private void SJ() {
        int n2;
        PlayerInventory playerInventory = this.rB.player.getInventory();
        int n3 = -1;
        for (n2 = 0; n2 < 9 && n3 < 0; ++n2) {
            if (!playerInventory.getStack(n2).isEmpty()) continue;
            n3 = n2;
        }
        for (n2 = 0; n2 < 9 && n3 < 0; ++n2) {
            if (n2 == playerInventory.getSelectedSlot() || !(playerInventory.getStack(n2).getItem() instanceof BlockItem) || com.blacklist.loader.features.automation.ze.j(playerInventory.getStack(n2))) continue;
            n3 = n2;
        }
        for (n2 = 0; n2 < 9 && n3 < 0; ++n2) {
            if (n2 == playerInventory.getSelectedSlot()) continue;
            n3 = n2;
        }
        if (this.rB.player.getVelocity().horizontalLengthSquared() > 1.0E-4) {
            this.T = -1000000000;
            this.L("Stopping to take out a shulker box");
            return;
        }
        if (this.T == -1000000000) {
            this.T = this.rB.player.age;
        }
        if (this.rB.player.age - this.T < 4 || this.rB.player.age - this.zC < 4) {
            this.L("Moving a shulker box into the hotbar");
            return;
        }
        this.P(this.rS, n3);
        BlacklistLog.debug((String)this.SU(), (String)"Moved {} from inventory slot {} to hotbar slot {}", (Object[])new Object[]{com.blacklist.loader.features.automation.ze.t(this.jm), this.rS, n3 + 1});
        this.rS = n3;
    }

    private void C() {
        int n2 = this.rB.player.age;
        BlockPos blockPos = this.z8;
        if (!this.B(blockPos)) {
            if (n2 - this.XJ > 40) {
                this.u(false, "the shulker box was not there after it was set down");
            } else {
                this.L("Waiting for the shulker box");
            }
            return;
        }
        if (n2 - this.XJ > 60) {
            this.c("the shulker box did not open");
            return;
        }
        this.XS = Vec3d.ZERO;
        this.Uz = false;
        int n3 = this.Sz();
        if (n3 >= 0 && !this.f(n3)) {
            this.L("Putting the block away");
            return;
        }
        ItemStack itemStack = this.rB.player.getMainHandStack();
        Item item2 = itemStack.isEmpty() ? Items.AIR : itemStack.getItem();
        double d2 = this.g();
        PlacementControl.requestUse((Module)this.tV, (BlockPos)blockPos, (Item)item2, (double)d2, (boolean)true, (boolean)false, () -> !this.Su(), () -> !this.rB.player.isSneaking() && this.rB.player.getVelocity().horizontalLengthSquared() < 1.0E-4 && PlacementControl.sentLookReaches((Module)this.tV, (BlockPos)blockPos, (double)d2), bl -> {
            this.zd = this.rB.player.age;
            if (!bl.booleanValue() || this.Xb != com.blacklist.loader.features.automation.ze.a.O) {
                return;
            }
            this.Xb = com.blacklist.loader.features.automation.ze.a.T;
            this.XJ = this.rB.player.age;
            this.B = -1000000000;
        });
        this.L("Opening the shulker box");
    }

    private boolean SN() {
        int n3;
        int n4 = this.rB.player.age;
        this.S2();
        ScreenHandler screenHandler = this.rB.player.currentScreenHandler;
        if (!(screenHandler instanceof ShulkerBoxScreenHandler)) {
            if (n4 - this.XJ <= 60) {
                this.L("Waiting for the shulker box to open");
                return true;
            }
            this.c("the shulker box did not open");
            return true;
        }
        if (this.B == -1000000000) {
            this.B = n4;
        }
        int n5 = screenHandler.slots.size() - 36;
        if (n4 - this.XJ > 300) {
            this.rB.player.closeHandledScreen();
            this.c("the clicks in the shulker box took too long");
            return true;
        }
        this.L(this.h ? "Storing blocks in the shulker box" : "Taking blocks out of the shulker box");
        if (!this.P(screenHandler, n4) || n4 - this.u < 4 || !screenHandler.getCursorStack().isEmpty()) {
            return true;
        }
        p p2 = this.Un;
        if (p2 != null && this.h && this.zW > 0 && (n3 = this.Q(p2, screenHandler, n5, Set.of(this.Xk))) >= 0) {
            this.q(screenHandler, n3);
            return true;
        }
        if (p2 != null && !this.h) {
            int n6;
            n3 = 0;
            for (n6 = 0; n6 < n5; ++n6) {
                ItemStack itemStack = screenHandler.slots.get(n6).getStack();
                if (itemStack.isEmpty() || this.jt.contains(n6) || this.jz.getOrDefault(itemStack.getItem(), 0) <= 0) continue;
                if (!com.blacklist.loader.features.automation.ze.q(screenHandler, n5, screenHandler.slots.size(), itemStack)) {
                    n3 = 1;
                    continue;
                }
                Item item2 = itemStack.getItem();
                int n7 = this.s(item2);
                this.C(screenHandler, n6);
                int n8 = this.s(item2) - n7;
                if (n8 <= 0) {
                    this.jt.add(n6);
                    return true;
                }
                this.U1 += n8;
                this.jz.merge(item2, -n8, Integer::sum);
                return true;
            }
            if (n3 != 0 && (n6 = this.Q(p2, screenHandler, n5, this.jz.keySet())) >= 0) {
                this.q(screenHandler, n6);
                return true;
            }
        }
        BlacklistLog.info((String)this.SU(), (String)"Shulker box at {}: stored {}, took {}{}", (Object[])new Object[]{this.z8.toShortString(), this.rv, this.U1, this.h || this.jz.values().stream().noneMatch(n2 -> n2 > 0) ? "" : ", still wanted " + com.blacklist.loader.features.automation.ze.k(this.jz)});
        this.rB.player.closeHandledScreen();
        this.Xb = com.blacklist.loader.features.automation.ze.a.f;
        this.XJ = n4;
        return true;
    }

    private int Q(p p2, ScreenHandler screenHandler, int n2, Set<Item> set) {
        for (int n3 : this.h(p2, set)) {
            ItemStack itemStack;
            int n4 = n3 < 9 ? n2 + 27 + n3 : n2 + n3 - 9;
            if (n4 >= screenHandler.slots.size() || this.jt.contains(n4) || (itemStack = screenHandler.slots.get(n4).getStack()).isEmpty() || !com.blacklist.loader.features.automation.ze.q(screenHandler, 0, n2, itemStack)) continue;
            return n4;
        }
        return -1;
    }

    private void q(ScreenHandler screenHandler, int n2) {
        Item item2 = screenHandler.slots.get(n2).getStack().getItem();
        int n3 = this.s(item2);
        this.C(screenHandler, n2);
        int n4 = Math.max(0, n3 - this.s(item2));
        this.jt.add(n2);
        this.rv += n4;
        if (n4 > 0 && screenHandler.slots.get(n2).getStack().isEmpty()) {
            --this.zW;
        }
    }

    private void P() {
        int n2 = this.rB.player.age;
        BlockPos blockPos = this.z8;
        if (!this.Xd || !this.B(blockPos)) {
            NativeMining.release((Module)this.tV);
            this.Xb = com.blacklist.loader.features.automation.ze.a.F;
            this.XJ = n2;
            return;
        }
        if (n2 - this.XJ > 120) {
            NativeMining.release((Module)this.tV);
            this.u(false, "could not break the shulker box at " + blockPos.toShortString() + "; pick it up yourself");
            return;
        }
        this.XS = Vec3d.ZERO;
        this.Uz = false;
        if (!this.a(blockPos)) {
            this.U(blockPos);
        }
    }

    private void x(p p2) {
        int n2 = this.rB.player.age;
        if (this.s(this.jm) >= this.J) {
            this.u(this.z4 == null, this.z4);
            return;
        }
        Box box2 = new Box(this.z8).expand(5.0);
        ItemEntity itemEntity2 = null;
        for (ItemEntity object : this.rB.world.getEntitiesByClass(ItemEntity.class, box2, itemEntity -> itemEntity.getStack().isOf(this.jm))) {
            if (itemEntity2 != null && !(object.squaredDistanceTo(this.rB.player) < itemEntity2.squaredDistanceTo(this.rB.player))) continue;
            itemEntity2 = object;
        }
        if (n2 - this.XJ > 200) {
            this.u(false, "the shulker box was not picked up" + (String)(itemEntity2 == null ? "" : "; it lies at " + itemEntity2.getBlockPos().toShortString()));
            return;
        }
        if (itemEntity2 == null) {
            if (n2 - this.XJ > 40) {
                this.u(false, "the shulker box did not drop where it was broken; it may have been taken");
            } else {
                this.S2();
                this.L("Waiting for the shulker box to drop");
            }
            return;
        }
        if (n2 - this.XJ < 15 || itemEntity2.squaredDistanceTo(this.rB.player) < 1.0) {
            this.S2();
            this.L("Picking the shulker box up");
            return;
        }
        if (!this.jr.W()) {
            BlockPos blockPos = this.Sj();
            BlockPos blockPos2 = itemEntity2.getBlockPos();
            com.blacklist.loader.features.automation.m.x x2 = new com.blacklist.loader.features.automation.m.x(Math.min(blockPos2.getX(), blockPos.getX()) - 6, Math.min(blockPos2.getY(), blockPos.getY()) - 4, Math.min(blockPos2.getZ(), blockPos.getZ()) - 6, Math.max(blockPos2.getX(), blockPos.getX()) + 6, Math.max(blockPos2.getY(), blockPos.getY()) + 4, Math.max(blockPos2.getZ(), blockPos.getZ()) + 6);
            m.q q2 = com.blacklist.loader.features.automation.m.z(new z6(blockState -> -1, false), blockPos.getX(), blockPos.getY(), blockPos.getZ(), com.blacklist.loader.features.automation.m.s.q(Set.of(Long.valueOf(com.blacklist.loader.features.automation.m.L(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()))), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), 0.0), x2, com.blacklist.loader.features.automation.m.a.f(16000));
            if (!q2.N() || q2.A().isEmpty()) {
                this.S2();
                this.L("Picking the shulker box up");
                return;
            }
            this.jr.Y(q2.A());
            this.Xa = blockPos2;
            this.jW = blockPos2;
        }
        this.Nx();
    }

    private void c(String string) {
        this.z4 = string;
        if (this.Xd && this.B(this.z8)) {
            this.Xb = com.blacklist.loader.features.automation.ze.a.f;
            this.XJ = this.rB.player.age;
            return;
        }
        this.u(false, string);
    }

    private void a(String string) {
        this.rY = this.UQ;
        BlacklistLog.info((String)this.SU(), (String)"Shulker box not used: {}", (Object[])new Object[]{string});
        this.y(string);
    }

    private void u(boolean bl, String string) {
        NativeMining.release((Module)this.tV);
        PlacementControl.cancel((Module)this.tV);
        this.jr.h();
        if (bl && (this.h ? this.rv == 0 : this.U1 == 0)) {
            bl = false;
            String string2 = string = this.h ? "nothing could go into the shulker box" : "nothing came out of the shulker box";
        }
        if (bl) {
            ++this.r7;
            this.N(this.h ? "moved " + this.rv + " blocks into a shulker box to make room for " + com.blacklist.loader.features.automation.ze.t(this.Xk) + "." : "took " + this.U1 + " blocks out of a shulker box.");
        } else {
            this.a(string);
        }
        BlacklistLog.info((String)this.SU(), (String)"Shulker box use ended {}: stored {}, took {}{}", (Object[])new Object[]{bl ? "well" : "badly", this.rv, this.U1, bl ? "" : " (" + string + ")"});
        this.Xb = null;
        this.z8 = null;
        this.XM = null;
        this.Xd = false;
        this.z4 = null;
        this.Xk = null;
        this.jz.clear();
        this.jt.clear();
        this.zd = this.rB.player.age;
    }

    private void Sl() {
        if (!(this.Xd && this.z8 != null && this.Sx() && this.B(this.z8))) {
            return;
        }
        BlacklistLog.info((String)this.SU(), (String)"Run ended with the shulker box standing at {}", (Object[])new Object[]{this.z8.toShortString()});
        this.N("your shulker box is still standing at " + this.z8.toShortString() + "; pick it up.");
        this.Xd = false;
    }

    private boolean Nt() {
        double d2 = (Double)this.y.getValue();
        double d3 = d2 * d2;
        String string = null;
        for (StaffList.Staff staff : StaffList.snapshot()) {
            double d4;
            PlayerEntity playerEntity;
            if (staff.info() == null || (playerEntity = this.rB.world.getPlayerByUuid(staff.info().getProfile().id())) == null || playerEntity == this.rB.player || !((d4 = playerEntity.squaredDistanceTo(this.rB.player)) <= d3)) continue;
            d3 = d4;
            string = staff.name() + " (" + (int)Math.sqrt(d4) + " blocks away)";
        }
        if (string == null) {
            return false;
        }
        this.zn = string;
        return true;
    }

    private void Sc() {
        int n2 = this.rB.player.age;
        if (this.U8 == -1000000000) {
            this.S2();
            this.jr.h();
            this.zL.a();
            NativeMining.release((Module)this.tV);
            if (this.rB.currentScreen instanceof HandledScreen) {
                this.rB.player.closeHandledScreen();
            }
            this.zo = null;
            this.jV = null;
            if (this.zj.running()) {
                this.zj.l("staff nearby");
            }
            this.X6 = null;
            this.U8 = n2 + (int)Math.round((Double)this.jd.getValue() * 20.0);
            BlacklistLog.info((String)this.SU(), (String)"Staff nearby: {}; logging off in {} s", (Object[])new Object[]{this.zn, this.jd.getValue()});
            this.N("staff nearby: " + this.zn + ". Stopping and logging off.");
        }
        this.S2();
        this.L("Staff nearby: " + this.zn);
        if (n2 < this.U8) {
            return;
        }
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.rB.getNetworkHandler();
        String string = "staff came near: " + this.zn;
        if (!this.Uc.isEmpty()) {
            string = string + ", " + this.Uc.size() + " temporary blocks left standing";
        }
        if (clientPlayNetworkHandler != null && !this.rB.isInSingleplayer()) {
            BlacklistLog.info((String)this.SU(), (String)"Logging off: {}", (Object[])new Object[]{string});
            this.l("logged off, " + string);
            clientPlayNetworkHandler.getConnection().disconnect(Text.literal(((String)this.j9.getValue()).isBlank() ? "Auto Builder stopped: staff nearby" : (String)this.j9.getValue()));
        } else {
            BlacklistLog.info((String)this.SU(), (String)"Staff stop in singleplayer: stopped without logging off ({})", (Object[])new Object[]{string});
            this.l(string + " (singleplayer: not logged off)");
        }
    }

    private boolean w() {
        long l5;
        int n2 = this.rB.player.age;
        while (!this.r9.isEmpty() && n2 - this.r9.peekFirst() > 1200) {
            this.r9.removeFirst();
        }
        if (!((Boolean)this.UH.getValue()).booleanValue() || this.r9.size() < 8) {
            return false;
        }
        long l9 = l5 = this.Uv == 0L ? Long.MAX_VALUE : System.currentTimeMillis() - this.Uv;
        if (!com.blacklist.loader.features.automation.ze.W(this.r9.size(), l5, this.jl)) {
            if (this.jl >= 3 && !this.UW) {
                this.UW = true;
                BlacklistLog.info((String)this.SU(), (String)"Relog On Ghost Blocks: {} relogs this build already; not relogging again", (Object[])new Object[]{3});
                this.N("the server keeps taking placed blocks back, but it already relogged 3 times this build, so it builds on without relogging.");
            }
            return false;
        }
        if (this.rB.isInSingleplayer() || this.rB.getCurrentServerEntry() == null || this.rB.getNetworkHandler() == null) {
            return false;
        }
        return this.Uc.isEmpty() && this.rN.isEmpty() && this.zb.isEmpty() && this.XC.isEmpty() && this.X9.isEmpty() && this.rU == null && this.rj == null && this.jV == null && this.X6 == null && !this.zj.running() && this.zo == null && !this.rx && !(this.rB.currentScreen instanceof HandledScreen) && this.rB.player.isOnGround();
    }

    public static boolean W(int n2, long l5, int n3) {
        return n2 >= 8 && l5 >= 300000L && n3 < 3;
    }

    private void SR() {
        int n2 = this.r9.size();
        this.Xx = this.rB.getCurrentServerEntry();
        this.zq = 1;
        ++this.jl;
        this.Uv = System.currentTimeMillis();
        this.zT = 0;
        this.rw = false;
        this.S2();
        this.jr.h();
        this.z9.reset();
        this.zL.a();
        BlacklistLog.info((String)this.SU(), (String)"Relog On Ghost Blocks: the server took back {} placed blocks in {} ticks; logging off and rejoining {} (relog {} of {}, {} blocks placed)", (Object[])new Object[]{n2, 1200, this.Xx.address, this.jl, 3, this.UQ});
        this.N("the server took back " + n2 + " placed blocks in the last minute. Logging off and rejoining to sync up, then building on.");
        this.L("Logging off to resync blocks");
    }

    private void i() {
        if (this.zq == 0) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.Q()) {
            this.E("the builder was turned off", false);
            return;
        }
        long l5 = System.currentTimeMillis();
        if (this.zq == 1) {
            this.U_ = l5;
            this.rh = l5 + 5000L;
            this.zq = 2;
            if (minecraftClient.world == null || minecraftClient.getNetworkHandler() == null) {
                return;
            }
            BlacklistLog.info((String)this.SU(), (String)"Logging off {} to resync blocks", (Object[])new Object[]{this.Xx.address});
            minecraftClient.disconnect(Text.literal("Blacklist Auto Builder: rejoining to resync blocks"));
            return;
        }
        if (minecraftClient.world == null) {
            this.rw = true;
        }
        if (this.zq == 3 || this.rw && minecraftClient.world != null) {
            this.zq = 3;
            if (l5 - this.U_ > 120000L) {
                this.E("it rejoined but the build did not start again", true);
            }
            return;
        }
        if (minecraftClient.world != null) {
            if (l5 - this.U_ > 120000L) {
                this.E("the log off did not go through", true);
            }
            return;
        }
        if (l5 - this.U_ > 120000L) {
            this.E("it could not rejoin within 120 seconds", true);
            return;
        }
        Screen screen2 = minecraftClient.currentScreen;
        if (screen2 instanceof ConnectScreen || l5 < this.rh) {
            return;
        }
        if (this.zT >= 3) {
            this.E("the server did not take 3 joins", true);
            return;
        }
        ++this.zT;
        this.rh = l5 + 10000L;
        BlacklistLog.info((String)this.SU(), (String)"Rejoining {} to resync blocks (try {} of {})", (Object[])new Object[]{this.Xx.address, this.zT, 3});
        Screen screen3 = screen2 != null ? screen2 : new MultiplayerScreen(new TitleScreen());
        ConnectScreen.connect(screen3, minecraftClient, ServerAddress.parse(this.Xx.address), this.Xx, false, null);
    }

    private void E(String string, boolean bl) {
        BlacklistLog.info((String)this.SU(), (String)"Relog On Ghost Blocks gave up: {}", (Object[])new Object[]{string});
        this.zq = 0;
        this.Xx = null;
        if (this.Q()) {
            this.za = "it logged off to resync blocks and " + string;
        }
        if (bl) {
            NotificationManager.getInstance().push("Auto Builder relog", string.substring(0, 1).toUpperCase(Locale.ROOT) + string.substring(1), NotificationManager.NotifType.WARNING);
        }
    }

    private void Sh() {
        if (System.currentTimeMillis() < this.X7 || !this.rB.world.isChunkLoaded(this.rB.player.getBlockPos())) {
            this.L("Rejoined; waiting for the world to load");
            return;
        }
        this.X7 = 0L;
        String string = BotPanel.running((Module)this.tV);
        if (string != null) {
            this.l("turn off " + string + " first; one bot runs at a time");
            return;
        }
        BlacklistLog.info((String)this.SU(), (String)"Carrying on after the relog ({} of {} this build)", (Object[])new Object[]{this.jl, 3});
        this.N("rejoined; building on (relog " + this.jl + " of 3 this build).");
        this.Sg();
    }

    private void g(p p2) {
        int n2;
        TreeMap<Integer, Integer> treeMap = new TreeMap<Integer, Integer>();
        TreeMap<String, Integer> treeMap2 = new TreeMap<String, Integer>();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int n3 = 0;
        int n4 = 0;
        for (n2 = 0; n2 < p2.D; ++n2) {
            if (p2.g(n2) == null || p2.y(n2) != q.r.y) continue;
            if (p2.a[p2.N[n2]] != null) {
                ++n3;
                continue;
            }
            if (this.m.contains(n2)) {
                ++n4;
                continue;
            }
            this.h(p2, n2, mutable);
            treeMap.merge(mutable.getY(), 1, Integer::sum);
            treeMap2.merge(p2.g(n2).getBlock().getName().getString(), 1, Integer::sum);
        }
        BlacklistLog.info((String)this.SU(), (String)"Left over: {} that are never placed (fluids and the like), {} outside the height limits; placeable, by Y: {}; by block: {}", (Object[])new Object[]{n3, n4, treeMap, treeMap2});
        n2 = 0;
        for (int i2 = 0; i2 < p2.D && n2 < 12; ++i2) {
            if (p2.g(i2) == null || p2.y(i2) != q.r.N && p2.y(i2) != q.r.s) continue;
            this.h(p2, i2, mutable);
            BlacklistLog.info((String)this.SU(), (String)"Wrong at {}: {} instead of {}", (Object[])new Object[]{mutable.toShortString(), this.rB.world.getBlockState(mutable), p2.g(i2)});
            ++n2;
        }
    }

    private void b() {
        int n2;
        p p2 = this.Un;
        if (p2 != null && p2.D <= 200000) {
            this.J(p2, p2.D);
        }
        int n3 = p2 == null ? 0 : p2.r(q.r.y);
        int n4 = n2 = p2 == null ? 0 : p2.r(q.r.s) + p2.r(q.r.N);
        if (p2 != null) {
            this.g(p2);
        }
        BlacklistLog.info((String)this.SU(), (String)"Movement: sharpest one-tick turn {} degrees, {} sudden reversals, {} sprint-jumps", (Object[])new Object[]{String.format(Locale.ROOT, "%.1f", Float.valueOf(this.U)), this.zi, this.X5});
        String string = BotPanel.duration((long)(System.currentTimeMillis() - this.zu));
        TreeMap<String, Integer> treeMap = new TreeMap<String, Integer>();
        for (String object : this.jY.values()) {
            treeMap.merge(object, 1, Integer::sum);
        }
        StringBuilder stringBuilder = new StringBuilder(this.U9 == null ? "build" : this.U9.name()).append(" done in ").append(string).append(", ").append(this.UQ).append(" blocks placed");
        if (this.rl > 0) {
            stringBuilder.append(", ").append(this.rl).append(" right clicks to set blocks");
        }
        if (!this.zQ.isEmpty()) {
            stringBuilder.append(", ").append(this.zQ.size()).append(this.zQ.size() == 1 ? " crafter" : " crafters").append(" set");
        }
        if (this.z1 > 0) {
            stringBuilder.append(", ").append(this.z1).append(this.z1 == 1 ? " pillar" : " pillars");
        }
        if (this.UK > 0) {
            stringBuilder.append(", bought ").append(this.UK).append(" blocks for ").append(com.blacklist.loader.features.automation.o.w(this.Xp));
        }
        if (this.p > 0) {
            stringBuilder.append(", ").append(this.p).append(this.p == 1 ? " restock trip" : " restock trips");
        }
        if (n3 > 0) {
            stringBuilder.append(", ").append(n3).append(" still missing");
        }
        if (this.Xu > 0) {
            stringBuilder.append(", ").append(this.Xu).append(" would fall with nothing below them");
        }
        if (!treeMap.isEmpty()) {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Map.Entry entry : treeMap.entrySet()) {
                arrayList.add(String.valueOf(entry.getValue()) + " " + (String)entry.getKey());
            }
            stringBuilder.append(" (").append(String.join((CharSequence)", ", arrayList)).append(')');
        }
        if (n2 > 0) {
            stringBuilder.append(", ").append(n2).append(" wrong blocks left as they were");
        }
        this.XP = "Last run: " + this.UQ + " placed" + (String)(n3 > 0 ? ", " + n3 + " missing" : "");
        this.N(String.valueOf(stringBuilder) + ".");
        BlacklistLog.info((String)this.SU(), (String)"Done: {}", (Object[])new Object[]{stringBuilder});
        if (((Boolean)this.jX.getValue()).booleanValue()) {
            NotificationManager.getInstance().push("Auto Builder", (this.U9 == null ? "Build" : this.U9.name()) + " done in " + string + (String)(n3 > 0 ? ", " + n3 + " missing" : ""), n3 > 0 ? NotificationManager.NotifType.WARNING : NotificationManager.NotifType.SUCCESS, 8000L);
        }
        this.rV = false;
        this.ST();
    }

    private boolean E() {
        if (this.Ug == this.UU) {
            return true;
        }
        this.Ug = this.UU;
        return false;
    }

    public void aimAt(Vec3d vec3d, float f2) {
        if (!InteractionController.canAim((Module)this.tV) || this.r()) {
            return;
        }
        if (this.E()) {
            return;
        }
        float[] fArray = RotationController.toward((Vec3d)this.rB.player.getEyePos(), (Vec3d)vec3d);
        float[] fArray2 = this.z9.turn(this.rB.player.getYaw(), this.rB.player.getPitch(), fArray[0], fArray[1], false);
        RotationController.request((Module)this.tV, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray2[0], (float)fArray2[1], (double)1.0);
    }

    public void aimPlacement(float f2, float f3) {
        if (this.r()) {
            return;
        }
        if (this.E()) {
            return;
        }
        boolean bl = Math.hypot(MathHelper.wrapDegrees(f2 - this.rB.player.getYaw()), f3 - this.rB.player.getPitch()) < (double)1.6f;
        float[] fArray = this.z9.turn(this.rB.player.getYaw(), this.rB.player.getPitch(), f2, f3, bl, true);
        RotationController.request((Module)this.tV, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray[0], (float)fArray[1], (double)1.0);
    }

    private void L(Vec3d vec3d) {
        if (!InteractionController.canAim((Module)this.tV) || this.r()) {
            return;
        }
        if (this.E()) {
            return;
        }
        Vec3d vec3d2 = this.rB.player.getEyePos();
        Vec3d vec3d3 = vec3d.add(0.0, 0.6 - this.jA + 0.12 * Math.sin((double)this.rB.player.age * 0.09 + this.jN), 0.0);
        if (this.Xa != null && this.jr.L().size() <= 2 && vec3d2.squaredDistanceTo(Vec3d.ofCenter(this.Xa)) <= 64.0 && com.blacklist.loader.features.automation.a.c(this.jr.q(), Vec3d.ofCenter(this.Xa).subtract(vec3d2))) {
            vec3d3 = Vec3d.ofCenter(this.Xa);
        }
        float[] fArray = RotationController.toward((Vec3d)vec3d2, (Vec3d)vec3d3);
        float[] fArray2 = this.z9.turn(this.rB.player.getYaw(), this.rB.player.getPitch(), fArray[0], fArray[1], false);
        RotationController.request((Module)this.tV, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray2[0], (float)fArray2[1], (double)1.0);
    }

    private boolean a() {
        return ((String)this.j_.getValue()).equals("Aggressive");
    }

    public boolean wantsView() {
        return this.a() && this.rV && this.SV() && this.rB.player != null && this.rB.player == this.zk && !this.jr.W() && this.rU == null && this.jV == null && this.X6 == null && this.zo == null && this.zn == null && (this.XA != null || this.rB.player.age - this.zd < 10) && !this.Su();
    }

    private boolean r() {
        if (!this.a()) {
            return false;
        }
        CameraState.Owner owner = CameraState.owner();
        return owner == CameraState.Owner.RETURN || owner == CameraState.Owner.BUILDER && !this.wantsView();
    }

    public PlayerInput steeringKeys() {
        boolean bl;
        boolean bl2;
        ze ze2 = this;
        boolean bl3 = bl2 = CameraState.owner() == CameraState.Owner.BUILDER;
        if (!ze2.SV() || !ze2.rV || this.rB.player == null || this.rB.player != ze2.zk || this.rB.player.age != ze2.U2 || CameraState.free() || CameraMovement.usesView() && !bl2 || this.rB.currentScreen instanceof HandledScreen || RotationController.hasOwner() && !RotationController.owns((RotationController.Owner)RotationController.Owner.BOT)) {
            return null;
        }
        boolean bl4 = bl = ze2.XS.lengthSquared() > 1.0E-6;
        if (bl2 && bl) {
            return null;
        }
        if (!(bl || ze2.z2 || ze2.Uz)) {
            return null;
        }
        PlayerInput playerInput = bl ? ze2.z9.keys(this.rB.player.getYaw(), ze2.XS) : new PlayerInput(false, false, false, false, false, false, false);
        return new PlayerInput(playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), ze2.z2, ze2.Uz, ze2.r3);
    }

    private void N(String string) {
        if (this.rB != null && this.rB.player != null) {
            this.rB.player.sendMessage(Text.literal("Blacklist Auto Builder: " + string), false);
        }
    }

    private void y(String string) {
        if (string.equals(this.rI)) {
            return;
        }
        this.rI = string;
        this.N(string + ".");
    }

    private void l(String string) {
        BlacklistLog.info((String)this.SU(), (String)"Stopped: {}", (Object[])new Object[]{string});
        this.Sl();
        if (this.Un != null && this.rB.world != null && this.Un.D <= 200000) {
            this.J(this.Un, this.Un.D);
            this.g(this.Un);
        }
        this.N("stopped, " + string + ".");
        NotificationManager.getInstance().push("Auto Builder stopped", string.substring(0, 1).toUpperCase(Locale.ROOT) + string.substring(1), NotificationManager.NotifType.WARNING);
        this.L("Stopped: " + string);
        this.XP = "Stopped: " + string;
        this.rV = false;
        this.ST();
    }

    private int Si() {
        p p2 = this.Un;
        if (p2 == null || this.Xz <= 0) {
            return this.rV ? 0 : 100;
        }
        int n2 = p2.r(q.r.y);
        return Math.clamp(Math.round(100.0 * (double)(this.Xz - Math.min(this.Xz, n2)) / (double)this.Xz), 0, 100);
    }

    private String k() {
        if (this.rx) {
            return this.Sm();
        }
        return this.Si() + "% done, " + this.UQ + " placed, " + BotPanel.duration((long)(System.currentTimeMillis() - this.zu));
    }

    public void draw() {
        if (!this.Sx()) {
            return;
        }
        if (((Boolean)this.j1.getValue()).booleanValue()) {
            this.S5();
        }
        if (!((Boolean)this.j8.getValue()).booleanValue()) {
            return;
        }
        p p2 = this.Un;
        if (p2 == null || p2.w != this.rB.world) {
            return;
        }
        try {
            Object object;
            int n2 = Theme.gradient((double)0.25);
            GizmoDrawing.box(new Box(p2.K, p2.h, p2.r, p2.L + 1, p2.G + 1, p2.S + 1), DrawStyle.stroked(ColorUtil.alpha((int)n2, (double)0.8), 1.5f));
            Schematic.Placement placement = p2.B;
            GizmoDrawing.box(new Box(placement.originX(), placement.originY(), placement.originZ(), placement.originX() + 1, placement.originY() + 1, placement.originZ() + 1).expand(0.04), DrawStyle.filledAndStroked(-14249, 2.0f, 1090504791)).ignoreOcclusion();
            boolean bl = (Boolean)this.D.getValue();
            for (int n3 : p2.i) {
                int n4;
                if (n3 >= p2.D) continue;
                object = p2.y(n3);
                switch (object) {
                    default: {
                        throw new MatchException(null, null);
                    }
                    case y: {
                        int n5 = n2;
                        break;
                    }
                    case s: {
                        int n5 = -45747;
                        break;
                    }
                    case N: {
                        int n5 = -24765;
                        break;
                    }
                    case c: {
                        int n5;
                        if (bl) {
                            n5 = -11870592;
                            break;
                        }
                        n5 = 0;
                        break;
                    }
                    case p: {
                        int n5 = n4 = 0;
                    }
                }
                if (n4 == 0) continue;
                BlockPos blockPos = p2.P(n3);
                float f2 = object == q.r.y ? 0.12f : (object == q.r.c ? 0.08f : 0.3f);
                GizmoDrawing.box(new Box(blockPos).contract(0.03), DrawStyle.filledAndStroked(ColorUtil.alpha((int)n4, (double)0.55), 1.0f, ColorUtil.alpha((int)n4, (double)f2)));
            }
            if (this.rV && ((Boolean)this.jo.getValue()).booleanValue()) {
                Object object2 = this.XA;
                if (object2 != null) {
                    GizmoDrawing.box(new Box(new BlockPos(((b.j)object2).b(), ((b.j)object2).k(), ((b.j)object2).i())).expand(0.01), DrawStyle.filledAndStroked(ColorUtil.alpha((int)n2, (double)1.0), 2.0f, ColorUtil.alpha((int)n2, (double)0.25))).ignoreOcclusion();
                }
                if (this.jr.W()) {
                    Object object3 = this.rB.player.getEntityPos().add(0.0, 0.05, 0.0);
                    for (m.r r10 : this.jr.L()) {
                        object = new Vec3d((double)r10.s() + 0.5, (double)r10.t() + 0.05, (double)r10.J() + 0.5);
                        GizmoDrawing.line(object3, (Vec3d)object, ColorUtil.alpha((int)n2, (double)0.85), 2.0f).ignoreOcclusion();
                        object3 = object;
                    }
                }
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)this.SU(), (String)"Preview failed", (Throwable)runtimeException);
        }
    }

    private void S5() {
        List<f> list = this.x();
        if (list.isEmpty()) {
            return;
        }
        try {
            String string = this.A();
            double d2 = Math.max(32.0, (Double)this.Xr.getValue());
            for (f f2 : list) {
                if (!f2.u().equals(string) || this.rB.player.squaredDistanceTo(Vec3d.ofCenter(f2.o())) > d2 * d2) continue;
                boolean bl = this.zx != null && this.zx.equals(f2);
                int n2 = bl ? -11870592 : -10443270;
                GizmoDrawing.box(new Box(f2.o()).expand(0.02), DrawStyle.filledAndStroked(ColorUtil.alpha((int)n2, (double)0.9), 2.0f, ColorUtil.alpha((int)n2, (double)0.12))).ignoreOcclusion();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)this.SU(), (String)"Restock outlines failed", (Throwable)runtimeException);
        }
    }

    public BotPanel.HudCard hudCard() {
        if (!(this.Sx() && ((Boolean)this.Uo.getValue()).booleanValue() && this.rV && this.SV() && this.rB.world == this.C)) {
            return null;
        }
        p p2 = this.Un;
        boolean bl = p2 != null && p2.F;
        String string = Q.matcher(((String)this.jU.getValue()).trim()).replaceFirst("");
        String string2 = this.Sq();
        if (this.rx) {
            return new BotPanel.HudCard("Stocking " + (string.isEmpty() ? "materials" : string), "", string2 == null || string2.isBlank() ? "Starting" : string2, com.blacklist.loader.features.automation.ze.H(this.jI) + " put away", -1.0);
        }
        return new BotPanel.HudCard(string.isEmpty() ? "Schematic" : string, (String)(bl ? this.Si() + "%" : ""), string2 == null || string2.isBlank() ? "Starting" : string2, this.UQ + " placed" + (String)(bl ? ", " + p2.r(q.r.y) + " missing" : ""), bl ? (double)this.Si() / 100.0 : -1.0);
    }

    public Schematic previewSchematic() {
        return this.zs ? null : this.U9;
    }

    public String previewEmpty() {
        String string = ((String)this.jU.getValue()).trim();
        if (this.UA) {
            return "Loading " + string;
        }
        if (this.UG != null) {
            return "Could not load " + (string.isEmpty() ? "the schematic" : string) + ": " + this.UG;
        }
        return "No schematic loaded";
    }

    public boolean running() {
        return this.rV;
    }

    public int placedCount() {
        return this.UQ;
    }

    public Schematic schematic() {
        return this.U9;
    }

    public String loadError() {
        return this.UG;
    }

    public boolean loading() {
        return this.UA;
    }

    public int[] counts() {
        p p2 = this.Un;
        return p2 == null || !p2.F ? null : (int[])p2.M.clone();
    }

    private final class y
    extends ModeSetting {
        y() {
            super("File", "A .litematic or .schem file from the schematics folder. New files appear here by themselves", com.blacklist.loader.features.automation.ze.I, new String[]{com.blacklist.loader.features.automation.ze.I});
        }

        public String p() {
            String string = ((String)ze.this.jU.getValue()).trim();
            return string.isEmpty() || ze.this.zs ? com.blacklist.loader.features.automation.ze.I : string;
        }

        public boolean acceptsValue(String string) {
            return true;
        }

        public void setValue(String string) {
            ze.this.E(string);
        }

        public boolean isSearchable() {
            return this.getModes().size() > 8;
        }

        public String getModeLabel(String string) {
            return string.replaceFirst("(?i)\\.(litematic|schem|schematic)$", "");
        }
    }

    public static enum i {

        x,
        E,
        R;

    }

    public static final class f {
        private final String N;
        private final int g;
        private final int v;
        private final int u;

        public f(String string, int n2, int n3, int n4) {
            this.N = string;
            this.g = n2;
            this.v = n3;
            this.u = n4;
        }

        public BlockPos o() {
            return new BlockPos(this.g, this.v, this.u);
        }

        @Override
        public String toString() {
            return this.N + " " + this.g + " " + this.v + " " + this.u;
        }



        public String u() {
            return this.N;
        }

        public int s() {
            return this.g;
        }

        public int b() {
            return this.v;
        }

        public int i() {
            return this.u;
        }
    }

    public static final class p {
        public final Schematic R;
        public final Schematic.Placement B;
        public final int D;
        public final long[] A;
        public final int[] N;
        public final int[] Z;
        public final int[] V;
        public final BlockState[] b;
        public final String[] a;
        public final boolean[] H;
        public final Map<Integer, int[]> C = new HashMap<Integer, int[]>();
        public final byte[] n;
        public final int K;
        public final int h;
        public final int r;
        public final int L;
        public final int G;
        public final int S;
        public int U;
        public final int[] M = new int[q.r.values().length];
        public final int[] f = new int[q.r.values().length];
        public boolean F;
        public int[] i = new int[0];
        public final PriorityQueue<long[]> p = new PriorityQueue((lArray, lArray2) -> Long.compare(lArray2[0], lArray[0]));
        public Object w;
        private Map<Long, Integer> J;
        private Map<Long, Integer> y;

        public p(Schematic schematic, Schematic.Placement placement) {
            int n2;
            this.R = schematic;
            this.B = placement;
            this.D = schematic.size();
            this.A = new long[this.D];
            this.N = new int[this.D];
            this.n = new byte[this.D];
            BlockState[] BlockStateArray = new BlockState[schematic.palette().size()];
            this.aV = new String[BlockStateArray.length];
            this.H = new boolean[BlockStateArray.length];
            for (int i2 = 0; i2 < BlockStateArray.length; ++i2) {
                BlockState blockState = com.blacklist.loader.features.automation.q.b((String)schematic.palette().get(i2));
                BlockStateArray[i2] = blockState == null ? null : com.blacklist.loader.features.automation.q.w(blockState, placement);
                this.aV[i2] = blockState == null ? "unknown block" : com.blacklist.loader.features.automation.q.y(BlockStateArray[i2]);
                this.H[i2] = blockState != null && com.blacklist.loader.features.automation.q.I(BlockStateArray[i2]);
            }
            this.b = BlockStateArray;
            int[] nArray = placement.bounds(schematic);
            this.K = nArray[0];
            this.h = nArray[1];
            this.r = nArray[2];
            this.L = nArray[3];
            this.G = nArray[4];
            this.S = nArray[5];
            int n3 = this.G - this.h + 1;
            this.V = new int[n3 + 1];
            for (n2 = 0; n2 < this.D; ++n2) {
                int[] nArray2;
                int[] nArray3 = placement.world(schematic.x(n2), schematic.y(n2), schematic.z(n2));
                this.A[n2] = BlockPos.asLong(nArray3[0], nArray3[1], nArray3[2]);
                this.N[n2] = schematic.state(n2);
                this.n[n2] = (byte)q.r.p.ordinal();
                int n4 = nArray3[1] - this.h + 1;
                this.V[n4] = this.V[n4] + 1;
                BlockState blockState2 = BlockStateArray[this.N[n2]];
                if (blockState2 == null || !(blockState2.getBlock() instanceof CrafterBlock) || (nArray2 = schematic.disabledSlots(n2)).length <= 0) continue;
                this.C.put(n2, nArray2);
            }
            for (n2 = 1; n2 <= n3; ++n2) {
                int n5 = n2;
                this.V[n5] = this.V[n5] + this.V[n2 - 1];
            }
            this.Z = new int[this.D];
            int[] nArray4 = Arrays.copyOf(this.V, n3);
            int n6 = 0;
            while (n6 < this.D) {
                int n7 = BlockPos.unpackLongY(this.A[n6]) - this.h;
                int n8 = nArray4[n7];
                nArray4[n7] = n8 + 1;
                this.Z[n8] = n6++;
            }
        }

        public boolean J(int n2, int n3, int n4) {
            if (n2 < this.K || n2 > this.L || n3 < this.h || n3 > this.G || n4 < this.r || n4 > this.S) {
                return false;
            }
            if (this.J == null) {
                HashMap<Long, Integer> hashMap = new HashMap<Long, Integer>(Math.max(16, this.D * 2));
                for (int i2 = 0; i2 < this.D; ++i2) {
                    hashMap.put(this.A[i2], i2);
                }
                this.J = hashMap;
            }
            return this.J.containsKey(BlockPos.asLong(n2, n3, n4));
        }

        public boolean w(int n2, int n3, int n4) {
            int n5 = this.x(n2, n3, n4);
            return n5 >= 0 && this.g(n5) != null && this.aV[this.N[n5]] == null;
        }

        public int x(int n2, int n3, int n4) {
            if (!this.J(n2, n3, n4)) {
                return -1;
            }
            return this.J.get(BlockPos.asLong(n2, n3, n4));
        }

        public int B(int n2, int n3, int n4) {
            if (this.y == null) {
                HashMap<Long, Integer> hashMap = new HashMap<Long, Integer>(Math.max(16, this.D * 2));
                for (int i2 = 0; i2 < this.D; ++i2) {
                    hashMap.put(com.blacklist.loader.features.automation.m.L(this.R.x(i2), this.R.y(i2), this.R.z(i2)), i2);
                }
                this.y = hashMap;
            }
            return this.y.getOrDefault(com.blacklist.loader.features.automation.m.L(n2, n3, n4), -1);
        }

        public BlockState g(int n2) {
            return this.b[this.N[n2]];
        }

        public boolean W(int n2) {
            return this.H[this.N[n2]];
        }

        public BlockPos P(int n2) {
            return BlockPos.fromLong(this.A[n2]);
        }

        public q.r y(int n2) {
            return q.r.values()[this.n[n2]];
        }

        public int r(q.r r10) {
            return this.M[r10.ordinal()];
        }

        public z.l G() {
            return new z.l(this.K, this.h, this.r, this.L, this.G, this.S);
        }
    }

    private static final class m {
        private final String r;
        private final Schematic t;
        private final String d;

        private m(String string, Schematic schematic, String string2) {
            this.r = string;
            this.tV = schematic;
            this.d = string2;
        }




        public String L() {
            return this.r;
        }

        public Schematic schematic() {
            return this.tV;
        }

        public String D() {
            return this.d;
        }
    }

    private static enum a {

        d,
        O,
        T,
        f,
        F;

    }

    public static enum s {

        C,
        M,
        u,
        n,
        q,
        A,
        N;

    }

    public static enum t {

        e,
        h,
        W,
        D;

    }

    public static enum w {

        U,
        L,
        G;

    }

    public static enum l {

        N,
        Y,
        b;

    }

    public static final class e {
        private final int j;
        private final Map<Item, Integer> V;
        private final Set<Item> v;

        public e(int n2, Map<Item, Integer> map, Set<Item> set) {
            this.j = n2;
            this.V = map;
            this.v = set;
        }




        public int Y() {
            return this.j;
        }

        public Map<Item, Integer> r() {
            return this.V;
        }

        public Set<Item> f() {
            return this.v;
        }
    }

    public static final class j {
        private final int n;
        private final int L;
        private final String Y;

        public j(int n2, int n3, String string) {
            this.n = n2;
            this.L = n3;
            this.Y = string;
        }




        public int n() {
            return this.n;
        }

        public int t() {
            return this.L;
        }

        public String o() {
            return this.Y;
        }
    }

    private static enum o {

        l,
        g,
        V;

    }
}

