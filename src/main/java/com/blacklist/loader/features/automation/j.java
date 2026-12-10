/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.AnchorHunter
 *  com.blacklist.bot.AnchorHunter$State
 *  com.blacklist.bot.BotPanel
 *  com.blacklist.bot.BotPanel$Command
 *  com.blacklist.bot.BotPanel$HudCard
 *  com.blacklist.control.CameraMovement
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.ControlServices
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.MovementControl
 *  com.blacklist.control.PearlIntercept
 *  com.blacklist.control.PearlIntercept$Pearl
 *  com.blacklist.control.PearlIntercept$Track
 *  com.blacklist.control.PearlIntercept$World
 *  com.blacklist.control.PearlObstacles
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.finding.SellCycle
 *  com.blacklist.finding.SellSelection
 *  com.blacklist.gui.NotificationManager
 *  com.blacklist.gui.NotificationManager$NotifType
 *  com.blacklist.world.NativeMining
 *  com.blacklist.world.TunnelMotion
 *  com.blacklist.world.WorldAutomation
 *  com.blacklist.loader.AnchorHunt
 *  com.blacklist.loader.AnchorHunt$Settings
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.player.MiddleClickFriend
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.Theme
 */
package com.blacklist.loader.features.automation;

import com.blacklist.bot.AnchorHunter;
import com.blacklist.bot.BotPanel;
import com.blacklist.control.CameraMovement;
import com.blacklist.control.CameraState;
import com.blacklist.control.ControlServices;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.control.PearlIntercept;
import com.blacklist.control.PearlObstacles;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.finding.SellCycle;
import com.blacklist.finding.SellSelection;
import com.blacklist.gui.NotificationManager;
import com.blacklist.world.NativeMining;
import com.blacklist.world.TunnelMotion;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.AnchorHunt;
import com.blacklist.loader.features.automation.e;
import com.blacklist.loader.features.automation.g;
import com.blacklist.loader.features.automation.m;
import com.blacklist.loader.features.automation.u;
import com.blacklist.loader.features.automation.v;
import com.blacklist.loader.features.automation.y;
import com.blacklist.loader.features.automation.z6;
import com.blacklist.module.Module;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Function;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.Heightmap;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.CrossbowUser;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;

public final class j
implements AnchorHunt {
    public static final List<String> Rn = List.of("AutoAnchor", "AnchorTap", "Anchor Macro", "AutoCrystal", "Freecam");
    public static final double RY = 28.0;
    public static final int R1 = 900;
    public static final long v = 120000L;
    public static final long l = 360000L;
    public static final long RS = 60000L;
    public static final int b = 3;
    public static final int S = 16000;
    private ModeSetting Rx;
    private NumberSetting K;
    private BooleanSetting Q;
    private BooleanSetting Rq;
    private BooleanSetting Rp;
    private BooleanSetting cu;
    private BooleanSetting N;
    private NumberSetting u;
    private ModeSetting RL;
    private BooleanSetting o;
    private BooleanSetting Ro;
    private BooleanSetting D;
    private BooleanSetting s;
    private final TunnelMotion z = new TunnelMotion();
    private g RF;
    private y Rk;
    private final v R6 = new v();
    private final v.b Ru = new v.b();
    private final ConcurrentLinkedQueue<String> Rr = new ConcurrentLinkedQueue();
    private AnchorHunter.State O = AnchorHunter.State.PREFLIGHT;
    private AnchorHunter.State Y = AnchorHunter.State.SCAN;
    private boolean d;
    private Object RV;
    private Object Rf;
    private Object p;
    private long Z = -1L;
    private String Rg;
    private String Rm;
    private final List<String> RN = new ArrayList<String>();
    private boolean Rc;
    private int RD;
    private int RB;
    private long x;
    private long Rz;
    private long T;
    private long a = -2305843009213693952L;
    private long w = -1L;
    private String tV;
    private boolean nV;
    private Vec3d g;
    private int RC;
    private int RQ;
    private int q;
    private int RT;
    private final Map<String, Integer> F = new TreeMap<String, Integer>();
    private final Map<Long, Integer> X = new HashMap<Long, Integer>();
    private final Set<Long> co = new HashSet<Long>();
    private boolean RO;
    private boolean k;
    private boolean m;
    private LivingEntity R8;
    private int I;
    private String c = "";
    private double R3 = Double.MAX_VALUE;
    private final List<double[]> c2 = new ArrayList<double[]>();
    private long RE = -1L;
    private float cB = 20.0f;
    private double[] Ri;
    private int cK;
    private BlockPos i;
    private int RU;
    private int c3;
    private int RR;
    private int R0;
    private int R_;
    private int RP;
    private int E;
    private int Ry;
    private boolean G;
    private boolean Rl;
    private long j;
    private long Rs = -2305843009213693952L;
    private int Rb;
    private int M = -1000;
    private final Set<Long> W = new HashSet<Long>();
    private final Set<Long> RJ = new HashSet<Long>();
    private Boolean f;
    private final Set<BlockPos> R4 = new HashSet<BlockPos>();
    private int R9;
    private int RG;
    private int Rd;
    private int Rh;
    private int y;
    private int RX = -1;
    private int ca;
    private int L;
    private BlockPos r;
    private String Rw;
    private int Rv;
    private int e;
    private int V;
    private int RZ = -1;
    private int Rt;
    private int RA;
    private long RW;
    public static final long Ra = 300000L;
    private t U = com.blacklist.loader.features.automation.j.t.y;
    private float R2;
    private float Re;
    private Vec3d B;
    private int RI;
    private int RM = -1000;
    private Vec3d C;
    private Vec3d A = Vec3d.ZERO;
    private boolean H;
    private boolean R5;
    private boolean RK;
    private int P = Integer.MIN_VALUE;
    private String J = "";
    private long RH;
    private final List<BlockPos> R = new ArrayList<BlockPos>();
    private long h;
    private AnchorHunter R7;
    private MinecraftClient Rj = MinecraftClient.getInstance();

    private MinecraftClient B() {
        this.Rj = MinecraftClient.getInstance();
        return this.Rj;
    }

    private boolean N() {
        return this.Rj != null && this.Rj.player != null && this.Rj.world != null;
    }

    private boolean k() {
        return this.R7.ready();
    }

    private String A8() {
        return this.R7.waitReason();
    }

    private void T(String string) {
        this.R7.status(string);
    }

    private String L() {
        return this.R7.getStatus();
    }

    private String A3() {
        return this.R7.getName();
    }

    private boolean Y() {
        return this.R7.isRuntimeActive();
    }

    private boolean e() {
        return this.R7.isEnabled();
    }

    private void F() {
        this.R7.disable();
    }

    public void attach(AnchorHunter anchorHunter, AnchorHunt.Settings settings) {
        this.R7 = anchorHunter;
        this.Rj = MinecraftClient.getInstance();
        this.Rx = settings.region();
        this.K = settings.playerRange();
        this.Q = settings.ignoreFriends();
        this.Rq = settings.logOutIfCaught();
        this.Rp = settings.digToHidden();
        this.cu = settings.pearlTravel();
        this.N = settings.enderChestStash();
        this.u = settings.stopAfter();
        this.RL = settings.notifications();
        this.o = settings.statusCard();
        this.Ro = settings.showPath();
        this.D = settings.fightMobs();
        this.s = settings.autoSell();
        this.RF = new g((Module)anchorHunter);
        this.Rk = new y((WorldAutomation)anchorHunter, this.z, this::e);
    }

    public void close() {
        if (this.R7 == null) {
            return;
        }
        this.l();
        this.RF.reset();
        PlacementControl.cancel((Module)this.R7);
        InteractionController.cancel((Module)this.R7);
        if (this.d || this.Z >= 0L) {
            this.Z = -1L;
            this.Q("the feature was closed");
        }
    }

    public void serverLine(String string) {
        j j2 = this;
        if (!j2.d || string == null || string.isBlank() || j2.Rr.size() >= 64) {
            return;
        }
        j2.Rr.add(string);
    }

    public boolean ownsScreen() {
        return this.d && (this.O == AnchorHunter.State.STASH || this.O == AnchorHunter.State.SELL) && this.Rj != null && this.Rj.player != null && this.Rj.player.currentScreenHandler instanceof GenericContainerScreenHandler;
    }

    public void turnOff(Runnable runnable) {
        this.Rg = null;
        boolean bl = this.Z >= 0L;
        this.Z = -1L;
        runnable.run();
        if (bl) {
            this.Q("turned off while teleporting");
        }
    }

    public List<BotPanel.Command> commands() {
        return List.of(new BotPanel.Command("Before you start", "Check my setup", this::h), new BotPanel.Command("Before you start", "Find anchors near me", this::r));
    }

    public String summary() {
        if (!this.Y() || !this.d) {
            return this.Rm != null ? this.Rm + "." : "Stand anywhere on DonutSMP and turn it on: it uses /rtp and mines the respawn anchors it finds.";
        }
        return AnchorHunter.plural((int)this.RC, (String)"anchor") + " in " + BotPanel.duration((long)(System.currentTimeMillis() - this.Rz)) + ", " + AnchorHunter.plural((int)this.RQ, (String)"teleport") + ". " + this.O.text + ".";
    }

    public String detail() {
        if (!this.N()) {
            return "Needs a diamond or netherite pickaxe in your hotbar.";
        }
        int n2 = this.Y(Blocks.RESPAWN_ANCHOR.getDefaultState());
        String string = n2 >= 0 ? this.Rj.player.getInventory().getStack(n2).getName().getString() : "no diamond or netherite pickaxe";
        return "Pickaxe: " + string + ". Ender chest " + (com.blacklist.loader.features.automation.g.E((ItemStack itemStack) -> itemStack.isOf(Items.ENDER_CHEST)) >= 0 ? "yes" : "no") + ", Silk Touch pickaxe " + (this.Aw() >= 0 ? "yes" : "no") + ", pearls " + this.Q() + ".";
    }

    private String h() {
        if (!this.N()) {
            return "Join a world first.";
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        if (this.Rj.world.getRegistryKey() != World.OVERWORLD) {
            arrayList.add("go to the overworld");
        }
        if (this.Y(Blocks.RESPAWN_ANCHOR.getDefaultState()) < 0) {
            arrayList.add("put a diamond or netherite pickaxe in your hotbar");
        }
        if (com.blacklist.loader.features.automation.g.E(com.blacklist.loader.features.automation.j::u) < 0) {
            arrayList2.add("no food in the hotbar");
        }
        if (!this.n()) {
            if (((Boolean)this.N.getValue()).booleanValue() && this.AH()) {
                arrayList2.add("your inventory is full, so it stashes in the ender chest first");
            } else {
                arrayList.add("make room in your inventory");
            }
        }
        if (((Boolean)this.N.getValue()).booleanValue() && !this.AH()) {
            arrayList2.add("no ender chest and Silk Touch pickaxe in the hotbar, so a full inventory stops the run");
        }
        if (((Boolean)this.cu.getValue()).booleanValue() && this.Q() == 0) {
            arrayList2.add("no ender pearls in the hotbar, so it walks everywhere");
        } else if (((Boolean)this.cu.getValue()).booleanValue() && this.Rj.player.getArmor() < 12) {
            arrayList2.add("wear armour (12 points or more) for pearl travel");
        }
        String string = arrayList.isEmpty() ? "Ready." : "Not ready: " + String.join((CharSequence)"; ", arrayList) + ".";
        return arrayList2.isEmpty() ? string : string + " Note: " + String.join((CharSequence)"; ", arrayList2) + ".";
    }

    private String r() {
        if (!this.N()) {
            return "Join a world first.";
        }
        HashMap<Long, Integer> hashMap = new HashMap<Long, Integer>();
        int n2 = this.c(hashMap);
        this.R.clear();
        Vec3d vec3d = this.Rj.player.getEyePos();
        List<BlockPos> list = hashMap.keySet().stream().map(l5 -> new BlockPos(com.blacklist.loader.features.automation.m.T(l5), com.blacklist.loader.features.automation.m.b(l5), com.blacklist.loader.features.automation.m.d(l5))).sorted(Comparator.comparingDouble(blockPos -> vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos)))).toList();
        this.R.addAll(list.subList(0, Math.min(64, list.size())));
        this.h = System.currentTimeMillis() + 15000L;
        BlacklistLog.info((String)this.A3(), (String)"Scan around the player: {} anchors in {} loaded chunks", (Object[])new Object[]{hashMap.size(), n2});
        if (list.isEmpty()) {
            return "No respawn anchors in the " + n2 + " loaded chunks around you.";
        }
        BlockPos blockPos2 = list.getFirst();
        return hashMap.size() + " anchors in the " + n2 + " loaded chunks around you, shown for 15 seconds. Nearest at " + blockPos2.toShortString() + ", " + (int)Math.round(Math.sqrt(vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos2)))) + " blocks away (" + String.valueOf(hashMap.get(com.blacklist.loader.features.automation.m.L(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()))) + " charges).";
    }

    public void enable(Runnable runnable) {
        runnable.run();
        if (this.Z >= 0L) {
            long l5 = System.currentTimeMillis() - this.Z;
            this.Z = -1L;
            if (this.C() == this.p && this.p != null && l5 <= 60000L && this.Rj.player.isAlive()) {
                this.d = true;
                this.RV = this.Rj.world;
                this.Rf = this.Rj.player;
                BlacklistLog.info((String)this.A3(), (String)"Teleport landed in a new world after {} ms; carrying on", (Object[])new Object[]{l5});
                this.A(System.currentTimeMillis(), "a new world");
                return;
            }
            this.Rg = l5 > 60000L ? "the teleport did not land within a minute" : "the connection changed during the teleport";
            this.Q(this.Rg);
        }
        if (this.Rg != null) {
            String string = this.Rg;
            this.Rg = null;
            this.t("it stopped earlier because " + string + ". Turn it on again to start a new run");
            return;
        }
        String string = BotPanel.running((Module)this.R7);
        if (string != null) {
            this.t("turn off " + string + " first; one bot runs at a time");
            return;
        }
        if (this.Rj.world.getRegistryKey() != World.OVERWORLD) {
            this.t("go to the overworld first; it only hunts there");
            return;
        }
        if (this.Y(Blocks.RESPAWN_ANCHOR.getDefaultState()) < 0) {
            this.t("put a diamond or netherite pickaxe with uses left in your hotbar");
            return;
        }
        if (this.Rj.player.getHungerManager().getFoodLevel() < 10 && com.blacklist.loader.features.automation.g.E(com.blacklist.loader.features.automation.j::u) < 0) {
            this.t("bring food in your hotbar; you are hungry");
            return;
        }
        if (!(this.n() || ((Boolean)this.N.getValue()).booleanValue() && this.AH() && this.v(Items.RESPAWN_ANCHOR) > 0)) {
            this.t("your inventory is full; make room first");
            return;
        }
        this.M();
        this.d = true;
        this.Rm = null;
        this.RV = this.Rj.world;
        this.Rf = this.Rj.player;
        this.p = this.C();
        this.Rc = this.Rj.isInSingleplayer();
        this.Rz = System.currentTimeMillis();
        this.cB = this.Rj.player.getHealth();
        this.RF.J();
        this.AN();
        ArrayList<String> arrayList = new ArrayList<>();
        if (!this.RN.isEmpty()) {
            arrayList.add(String.join((CharSequence)", ", this.RN) + (this.RN.size() == 1 ? " is" : " are") + " off while hunting and back on after");
        }
        if (com.blacklist.loader.features.automation.g.E(com.blacklist.loader.features.automation.j::u) < 0) {
            arrayList.add("no food in the hotbar");
        }
        if (((Boolean)this.N.getValue()).booleanValue() && !this.AH()) {
            arrayList.add("no ender chest and Silk Touch pickaxe in the hotbar, so a full inventory ends the run");
        }
        if (((Boolean)this.cu.getValue()).booleanValue() && this.Q() == 0) {
            arrayList.add("no pearls in the hotbar, so it walks to far anchors");
        }
        if (this.Rc) {
            arrayList.add("singleplayer has no /rtp, so it only hunts around you");
        }
        this.v((String)(this.Rc ? "hunting anchors around you." : "hunting anchors with /rtp " + ((String)this.Rx.getValue()).toLowerCase(Locale.ROOT) + "."));
        if (!arrayList.isEmpty()) {
            this.v("heads up: " + String.join((CharSequence)"; ", arrayList) + ".");
        }
        BlacklistLog.info((String)this.A3(), (String)"Started at {} ({}), region {}, range {}, dig {}, pearls {}, stash {}, stop after {}", (Object[])new Object[]{this.Rj.player.getBlockPos().toShortString(), this.Rc ? "singleplayer" : "server", this.Rx.getValue(), ((Double)this.K.getValue()).intValue(), this.Rp.getValue(), this.cu.getValue(), this.N.getValue(), ((Double)this.u.getValue()).intValue()});
        if (this.Rc) {
            this.T = this.Rz;
            this.d(AnchorHunter.State.SETTLE, "start");
        } else {
            this.d(AnchorHunter.State.RTP_SEND, "start");
        }
    }

    public void disable(Runnable runnable) {
        boolean bl = this.e() && this.d;
        this.l();
        runnable.run();
        this.RF.reset();
        PlacementControl.cancel((Module)this.R7);
        if (bl) {
            boolean bl2;
            boolean bl3 = bl2 = this.Rj != null && this.Rj.player != null && this.Rj.player.isAlive();
            if (bl2 && this.C() == this.p && this.p != null && (this.R6.d() || this.O == AnchorHunter.State.RTP_WAIT || this.O == AnchorHunter.State.HOLD_STILL)) {
                this.Z = System.currentTimeMillis();
                this.d = false;
                BlacklistLog.info((String)this.A3(), (String)"World changed while waiting for /rtp; waiting for the new world", (Object[])new Object[0]);
                return;
            }
            this.Rg = bl2 ? "the world, the player or the connection changed" : "you died";
            BlacklistLog.info((String)this.A3(), (String)"Interrupted in {} after {} anchors: {}", (Object[])new Object[]{this.O, this.RC, this.Rg});
            this.Q(this.Rg);
            return;
        }
        if (this.d) {
            this.Q(null);
        }
        if (this.Rm != null) {
            this.T(this.Rm);
        }
    }

    private void Q(String string) {
        this.P();
        if (this.d || string != null) {
            BlacklistLog.info((String)this.A3(), (String)"Run ended{}: {} anchors, {} teleports, {} spots{}", (Object[])new Object[]{string == null ? "" : " (" + string + ")", this.RC, this.RQ, this.q, this.F.isEmpty() ? "" : ", skipped " + String.valueOf(this.F)});
        }
        this.d = false;
        this.p = null;
        this.Rf = null;
        this.RV = null;
        this.Rr.clear();
    }

    private void M() {
        this.R6.reset();
        this.Ru.reset();
        this.Rr.clear();
        this.F.clear();
        this.f = null;
        this.R4.clear();
        this.RA = 0;
        this.RW = 0L;
        this.Rv = 0;
        this.RZ = -1;
        this.O = AnchorHunter.State.PREFLIGHT;
        this.Y = AnchorHunter.State.SCAN;
        this.RB = 0;
        this.RD = 0;
        this.nV = false;
        this.w = -1L;
        this.tV = null;
        this.RT = 0;
        this.q = 0;
        this.RQ = 0;
        this.RC = 0;
        this.a = -2305843009213693952L;
        this.g = null;
        this.Z = -1L;
        this.q();
        this.z.reset();
    }

    private void q() {
        this.X.clear();
        this.co.clear();
        this.m = false;
        this.k = false;
        this.RO = false;
        this.R8 = null;
        this.c = "";
        this.R3 = Double.MAX_VALUE;
        this.c2.clear();
        this.Ri = null;
        this.X();
        this.U = com.blacklist.loader.features.automation.j.t.y;
        this.R9 = 0;
        this.r = null;
    }

    private void X() {
        this.i = null;
        this.I = 0;
        this.Ry = 0;
        this.R_ = 0;
        this.R0 = 0;
        this.RR = 0;
        this.c3 = 0;
        this.RU = 0;
        this.Rl = false;
        this.G = false;
        this.W.clear();
        this.RJ.clear();
        this.Rk.h();
        this.M = -1000;
    }

    private void l() {
        this.Rk.h();
        NativeMining.release((Module)this.R7);
        this.A = Vec3d.ZERO;
        this.RK = false;
        this.R5 = false;
        this.H = false;
    }

    private Object C() {
        return this.Rj == null || this.Rj.getNetworkHandler() == null ? null : this.Rj.getNetworkHandler().getConnection();
    }

    private void t(String string) {
        BlacklistLog.info((String)this.A3(), (String)"Not started: {}", (Object[])new Object[]{string});
        this.v("not started, " + string + ".");
        NotificationManager.getInstance().push("Anchor Hunter", com.blacklist.loader.features.automation.j.K(string), NotificationManager.NotifType.WARNING);
        this.Rm = "Not started: " + string;
        this.T(this.Rm);
        this.F();
    }

    private void R(String string) {
        String string2 = this.RC + " anchors in " + BotPanel.duration((long)(System.currentTimeMillis() - this.Rz)) + ", " + this.RQ + " teleports";
        BlacklistLog.info((String)this.A3(), (String)"Stopped: {} ({})", (Object[])new Object[]{string, string2});
        this.r(com.blacklist.loader.features.automation.j.n.l, com.blacklist.loader.features.automation.j.K(string) + ". " + com.blacklist.loader.features.automation.j.K(string2) + ".");
        this.Rm = "Stopped: " + string;
        this.T(this.Rm);
        this.O = AnchorHunter.State.STOPPED;
        this.F();
    }

    private void AN() {
        this.RN.clear();
        for (String string : Rn) {
            Module module = ControlServices.module((String)string);
            if (module == null || module == this.R7 || !module.isEnabled()) continue;
            module.setEnabled(false);
            if (module.isEnabled()) continue;
            this.RN.add(string);
        }
        if (!this.RN.isEmpty()) {
            BlacklistLog.info((String)this.A3(), (String)"Turned off for the run: {}", (Object[])new Object[]{String.join((CharSequence)", ", this.RN)});
        }
    }

    private void P() {
        if (this.RN.isEmpty()) {
            return;
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string : this.RN) {
            Module module = ControlServices.module((String)string);
            if (module == null || module.isEnabled()) continue;
            module.setEnabled(true);
            arrayList.add(string);
        }
        this.RN.clear();
        if (!arrayList.isEmpty()) {
            BlacklistLog.info((String)this.A3(), (String)"Turned back on: {}", (Object[])new Object[]{String.join((CharSequence)", ", arrayList)});
        }
    }

    private String J() {
        for (String string : Rn) {
            Module module = ControlServices.module((String)string);
            if (module == null || module == this.R7 || !module.isEnabled()) continue;
            return string;
        }
        return null;
    }

    public void tick() {
        this.A = Vec3d.ZERO;
        this.RK = false;
        this.R5 = false;
        this.H = false;
        if (!this.d) {
            return;
        }
        if (this.Rj.world != this.RV || this.Rj.player != this.Rf) {
            this.R("the world or the player changed");
            return;
        }
        ++this.RD;
        this.P = this.Rj.player.age;
        long l5 = System.currentTimeMillis();
        if (!this.Rj.player.isAlive()) {
            this.R("you died");
            return;
        }
        String string = this.J();
        if (string != null) {
            this.R(string + " was turned on");
            return;
        }
        this.y(l5);
        if (!this.d || this.O == AnchorHunter.State.STOPPED) {
            return;
        }
        this.q(l5);
        this.W(l5);
        this.f();
        String string2 = com.blacklist.loader.features.automation.g.G();
        if (string2 != null) {
            this.l();
            this.RF.a();
            this.H = true;
            this.T(string2 + ": swimming up");
            return;
        }
        if (this.B(l5)) {
            return;
        }
        if (this.k) {
            this.l(l5);
            return;
        }
        String string3 = this.I();
        if (string3 instanceof String) {
            String string4 = string3;
            if (this.O == AnchorHunter.State.STASH && this.Rj.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
                this.Rj.player.closeHandledScreen();
            }
            if (this.O != AnchorHunter.State.PAUSED) {
                this.Y = this.O == AnchorHunter.State.STASH || this.O == AnchorHunter.State.MINE ? AnchorHunter.State.APPROACH : this.O;
                this.d(AnchorHunter.State.PAUSED, string4);
            }
            this.l();
            if (!this.ownsScreen() && z6.O() instanceof HandledScreen) {
                PlacementControl.cancel((Module)this.R7);
            }
            this.T("Paused: " + string4);
            return;
        }
        if (this.O == AnchorHunter.State.PAUSED) {
            this.z.reset();
            this.d(this.Y, "resumed");
        }
        if (this.v() && this.RF.e(4)) {
            this.l();
            this.T("Eating");
            return;
        }
        if (this.D() && !this.Rc && l5 - this.T > 360000L) {
            this.y("six minutes on this spot");
            return;
        }
        switch (this.O) {
            case PREFLIGHT: 
            case RTP_SEND: {
                this.d(l5);
                break;
            }
            case RTP_WAIT: 
            case HOLD_STILL: {
                this.L(l5);
                break;
            }
            case COOLDOWN: {
                if (!this.R6.O(l5)) break;
                this.d(l5);
                break;
            }
            case SETTLE: {
                this.T(l5);
                break;
            }
            case SCAN: {
                this.w();
                break;
            }
            case PICK: {
                this.x(l5);
                break;
            }
            case APPROACH: {
                this.Y(l5);
                break;
            }
            case MINE: {
                this.C(l5);
                break;
            }
            case COLLECT: {
                this.U();
                break;
            }
            case STASH: {
                this.m();
                break;
            }
            case SELL: {
                this.AI();
                break;
            }
            case PROTECTED: {
                this.RO = true;
                this.y("the area is protected");
                break;
            }
            case FLEE: {
                this.d(this.R6.d() ? AnchorHunter.State.RTP_WAIT : AnchorHunter.State.RTP_SEND, "nobody near now");
                break;
            }
        }
        if (this.d && this.O != AnchorHunter.State.STOPPED) {
            this.T(this.Q(l5));
        }
    }

    private String Q(long l5) {
        return switch (this.O) {
            case COOLDOWN -> "Waiting for /rtp (" + AnchorHunter.seconds((long)this.R6.S(l5)) + ")";
            case APPROACH -> {
                if (this.U == com.blacklist.loader.features.automation.j.t.r) {
                    yield "Aiming a pearl at the anchor";
                }
                if (this.U == com.blacklist.loader.features.automation.j.t.p) {
                    yield "Pearling to an anchor";
                }
                if (this.Rk.y() != null) {
                    yield "Digging toward the anchor at " + this.i.toShortString();
                }
                if (this.i == null) {
                    yield this.O.text;
                }
                yield "Going to the anchor at " + this.i.toShortString() + ", " + this.u(this.i) + " blocks";
            }
            case MINE -> {
                if (this.i == null) {
                    yield this.O.text;
                }
                yield "Mining the anchor at " + this.i.toShortString();
            }
            case STASH -> "Stashing anchors in the ender chest (" + (this.R9 + 1) + "/6)";
            default -> this.O.text;
        };
    }

    private int u(BlockPos blockPos) {
        return (int)Math.sqrt(this.Rj.player.squaredDistanceTo(Vec3d.ofCenter(blockPos)));
    }

    private String I() {
        if (CameraState.free()) {
            return "Freecam is on";
        }
        if (this.E()) {
            return "you are steering";
        }
        if (z6.O() instanceof HandledScreen && !this.ownsScreen()) {
            return "an inventory is open";
        }
        return null;
    }

    private boolean E() {
        return this.Rj.isWindowFocused() && z6.O() == null && (MovementControl.physicalKeyDown((KeyBinding)this.Rj.options.forwardKey) || MovementControl.physicalKeyDown((KeyBinding)this.Rj.options.backKey) || MovementControl.physicalKeyDown((KeyBinding)this.Rj.options.leftKey) || MovementControl.physicalKeyDown((KeyBinding)this.Rj.options.rightKey) || MovementControl.physicalKeyDown((KeyBinding)this.Rj.options.jumpKey) || MovementControl.physicalKeyDown((KeyBinding)this.Rj.options.sneakKey));
    }

    private boolean v() {
        return this.O == AnchorHunter.State.COOLDOWN || this.O == AnchorHunter.State.SETTLE || this.O == AnchorHunter.State.SCAN || this.O == AnchorHunter.State.PICK || this.O == AnchorHunter.State.APPROACH && !this.Rk.W() || this.O == AnchorHunter.State.MINE && this.Rj.player.getHungerManager().getFoodLevel() <= 6;
    }

    private boolean D() {
        return this.O == AnchorHunter.State.SCAN || this.O == AnchorHunter.State.PICK || this.O == AnchorHunter.State.APPROACH || this.O == AnchorHunter.State.MINE || this.O == AnchorHunter.State.COLLECT;
    }

    private void d(AnchorHunter.State state, String string) {
        if (state != this.O) {
            BlacklistLog.debug((String)this.A3(), (String)"{} -> {} ({})", (Object[])new Object[]{this.O, state, string});
            this.O = state;
            this.RB = this.RD;
            this.x = System.currentTimeMillis();
        }
    }

    private void d(long l5) {
        if (this.Rc) {
            this.l("mined every anchor it can reach around you (singleplayer has no /rtp)");
            return;
        }
        if (!this.R6.O(l5)) {
            this.d(AnchorHunter.State.COOLDOWN, "rtp not ready");
            return;
        }
        this.l();
        if (!this.Rj.player.isOnGround() && !this.Rj.player.isTouchingWater()) {
            this.T("Landing before /rtp");
            return;
        }
        this.tV = this.Ru.O((String)this.Rx.getValue());
        this.Rj.player.networkHandler.sendChatCommand("rtp " + this.tV);
        this.R6.k(l5);
        this.a = l5;
        this.nV = false;
        ++this.RQ;
        this.g = this.Rj.player.getEntityPos();
        BlacklistLog.info((String)this.A3(), (String)"Sent /rtp {} ({} so far)", (Object[])new Object[]{this.tV, this.RQ});
        this.d(AnchorHunter.State.RTP_WAIT, "rtp " + this.tV);
    }

    private void L(long l5) {
        if (this.R6.W(l5)) {
            this.Ru.i(this.tV);
            if (this.R6.F(l5)) {
                this.R("/rtp did not answer 5 times in a row");
                return;
            }
            BlacklistLog.info((String)this.A3(), (String)"/rtp {} got no answer; trying again in {}", (Object[])new Object[]{this.tV, AnchorHunter.seconds((long)this.R6.S(l5))});
            this.d(AnchorHunter.State.COOLDOWN, "rtp silent");
            return;
        }
        if (!this.R6.d()) {
            this.d(AnchorHunter.State.COOLDOWN, "rtp answered");
        }
    }

    private void y(long l5) {
        String string2;
        Set<String> set = null;
        while ((string2 = this.Rr.poll()) != null) {
            if (set == null) {
                set = this.j();
            }
            Set<String> set2 = set;
            e.d d2 = com.blacklist.loader.features.automation.e.K(string2, string -> set2.contains(string.toLowerCase(Locale.ROOT)));
            if (this.O == AnchorHunter.State.SELL && com.blacklist.loader.features.automation.e.n(string2).contains("sold")) {
                BlacklistLog.info((String)this.A3(), (String)"Sell reply: {}", (Object[])new Object[]{com.blacklist.loader.features.automation.e.n(string2)});
            }
            if (d2.u() == com.blacklist.loader.features.automation.e.l.F) continue;
            BlacklistLog.info((String)this.A3(), (String)"Server reply {} ({} ms wait): {}", (Object[])new Object[]{d2.u(), d2.K(), com.blacklist.loader.features.automation.e.n(string2)});
            this.H(d2, l5);
            if (this.d && this.O != AnchorHunter.State.STOPPED) continue;
            return;
        }
    }

    private Set<String> j() {
        HashSet<String> hashSet = new HashSet<String>();
        if (this.Rj.getNetworkHandler() != null) {
            for (PlayerListEntry playerListEntry : this.Rj.getNetworkHandler().getPlayerList()) {
                hashSet.add(playerListEntry.getProfile().name().toLowerCase(Locale.ROOT));
            }
        }
        return hashSet;
    }

    private void H(e.d d2, long l5) {
        boolean bl = this.R6.d();
        boolean bl2 = l5 - this.a < 2000L;
        switch (d2.u()) {
            case u: 
            case K: {
                this.R6.x(l5);
                break;
            }
            case Q: {
                if (!bl) break;
                this.nV = true;
                this.w = l5;
                if (this.O != AnchorHunter.State.RTP_WAIT) break;
                this.d(AnchorHunter.State.HOLD_STILL, "countdown");
                break;
            }
            case j: {
                if (!bl) {
                    return;
                }
                this.R6.Q(l5, d2.K());
                BlacklistLog.info((String)this.A3(), (String)"/rtp is cooling down; next in {}", (Object[])new Object[]{AnchorHunter.seconds((long)this.R6.S(l5))});
                this.c("rtp cooldown");
                break;
            }
            case r: {
                if (!bl) break;
                this.R6.D(l5, 10000L);
                this.c("combat tagged");
                break;
            }
            case P: {
                if (!bl || !bl2) break;
                this.R6.D(l5, 1500L);
                this.c("chat limit");
                break;
            }
            case d: {
                if (!bl || !bl2) break;
                this.R("this server has no /rtp");
                break;
            }
            case a: 
            case p: {
                if (!bl && !this.nV) break;
                this.R6.D(l5, 3000L);
                this.nV = false;
                this.c(d2.u() == com.blacklist.loader.features.automation.e.l.p ? "unsafe spot" : "teleport cancelled");
                break;
            }
            case O: {
                if (!bl) break;
                this.Ru.i(this.tV);
                this.R6.D(l5, 3000L);
                this.c("region down");
                break;
            }
            case v: {
                if (this.O == AnchorHunter.State.STASH) {
                    this.Rw = "the area is protected";
                    break;
                }
                if (this.O != AnchorHunter.State.MINE && this.O != AnchorHunter.State.APPROACH || l5 - this.Rs > 3000L) break;
                this.l();
                BlacklistLog.info((String)this.A3(), (String)"The server says {} is protected", (Object[])new Object[]{this.i == null ? "this spot" : this.i.toShortString()});
                this.d(AnchorHunter.State.PROTECTED, "protected area");
                break;
            }
        }
    }

    private void c(String string) {
        if (this.O == AnchorHunter.State.RTP_WAIT || this.O == AnchorHunter.State.HOLD_STILL || this.O == AnchorHunter.State.FLEE) {
            this.d(AnchorHunter.State.COOLDOWN, string);
        }
    }

    private void q(long l5) {
        Vec3d vec3d = this.Rj.player.getEntityPos();
        Vec3d vec3d2 = this.g;
        this.g = vec3d;
        if (vec3d2 == null || !this.R6.d() && !this.nV) {
            return;
        }
        if (vec3d.distanceTo(vec3d2) > 64.0) {
            this.A(l5, String.format(Locale.ROOT, "%.0f blocks", vec3d.distanceTo(vec3d2)));
        }
    }

    private void A(long l5, String string) {
        this.R6.b(l5);
        this.Ru.C(this.tV);
        ++this.q;
        this.nV = false;
        this.q();
        this.l();
        this.T = l5;
        this.g = this.Rj.player.getEntityPos();
        BlacklistLog.info((String)this.A3(), (String)"Teleported ({}) to {}; spot {}", (Object[])new Object[]{string, this.Rj.player.getBlockPos().toShortString(), this.q});
        this.d(AnchorHunter.State.SETTLE, "teleported");
    }

    private void y(String string) {
        this.l();
        this.X();
        BlacklistLog.info((String)this.A3(), (String)"Leaving this spot: {}", (Object[])new Object[]{string});
        if (this.Rc) {
            this.l("mined every anchor it can reach around you (singleplayer has no /rtp)");
            return;
        }
        this.d(this.R6.O(System.currentTimeMillis()) ? AnchorHunter.State.RTP_SEND : AnchorHunter.State.COOLDOWN, string);
    }

    private int b() {
        return Math.clamp((long)this.Rj.options.getClampedViewDistance(), 2, 12);
    }

    private void T(long l5) {
        double d2;
        if (this.Rj.world.getRegistryKey() != World.OVERWORLD) {
            if (l5 - this.x > 10000L) {
                this.R("the /rtp sent you out of the overworld");
            }
            return;
        }
        boolean bl = this.Rj.player.isOnGround() || this.Rj.player.isTouchingWater();
        int n2 = this.b();
        int n3 = 0;
        int n4 = 0;
        int n5 = this.Rj.player.getBlockX() >> 4;
        int n6 = this.Rj.player.getBlockZ() >> 4;
        for (int i2 = -n2; i2 <= n2; ++i2) {
            for (int i3 = -n2; i3 <= n2; ++i3) {
                ++n4;
                if (this.Rj.world.getChunkManager().getChunk(n5 + i2, n6 + i3, ChunkStatus.FULL, false) == null) continue;
                ++n3;
            }
        }
        double d3 = d2 = n4 == 0 ? 0.0 : (double)n3 / (double)n4;
        if (bl && l5 - this.x >= 1000L && d2 >= 0.9 || l5 - this.x > 8000L) {
            BlacklistLog.debug((String)this.A3(), (String)"Landed; {}% of {} chunks loaded", (Object[])new Object[]{Math.round(d2 * 100.0), n4});
            this.d(AnchorHunter.State.SCAN, "landed");
        }
    }

    private int c(Map<Long, Integer> map) {
        int n2 = this.b();
        int n3 = 0;
        int n4 = this.Rj.player.getBlockX() >> 4;
        int n5 = this.Rj.player.getBlockZ() >> 4;
        for (int i2 = -n2; i2 <= n2; ++i2) {
            for (int i3 = -n2; i3 <= n2; ++i3) {
                WorldChunk worldChunk = this.Rj.world.getChunkManager().getChunk(n4 + i2, n5 + i3, ChunkStatus.FULL, false);
                if (worldChunk == null) continue;
                ++n3;
                ChunkSection[] ChunkSectionArray = worldChunk.getSectionArray();
                for (int i4 = 0; i4 < ChunkSectionArray.length; ++i4) {
                    final ChunkSection chunkSection = ChunkSectionArray[i4];
                    if (chunkSection == null || chunkSection.isEmpty()) continue;
                    com.blacklist.loader.features.automation.u.K(new u.a(){

                        @Override
                        public boolean a() {
                            return chunkSection.hasAny(blockState -> blockState.isOf(Blocks.RESPAWN_ANCHOR));
                        }

                        @Override
                        public BlockState G(int n2, int n3, int n4) {
                            return chunkSection.getBlockState(n2, n3, n4);
                        }
                    }, n4 + i2 << 4, worldChunk.sectionIndexToCoord(i4) << 4, n5 + i3 << 4, map);
                }
            }
        }
        return n3;
    }

    private void w() {
        this.X.clear();
        int n2 = this.c(this.X);
        this.X.keySet().removeAll(this.co);
        BlacklistLog.info((String)this.A3(), (String)"{} anchors in {} loaded chunks", (Object[])new Object[]{this.X.size(), n2});
        if (this.X.isEmpty()) {
            ++this.RT;
            this.y("no anchors here");
            return;
        }
        this.r(com.blacklist.loader.features.automation.j.n.g, this.X.size() + (this.X.size() == 1 ? " anchor" : " anchors") + " in sight of the chunks here");
        this.d(AnchorHunter.State.PICK, this.X.size() + " anchors");
    }

    private void x(long l9) {
        this.c(this.X);
        this.X.keySet().removeAll(this.co);
        Vec3d vec3d = this.Rj.player.getEyePos();
        List<Long> list = this.X.keySet().stream().sorted(Comparator.comparingDouble(l5 -> vec3d.squaredDistanceTo((double)com.blacklist.loader.features.automation.m.T(l5) + 0.5, (double)com.blacklist.loader.features.automation.m.b(l5) + 0.5, (double)com.blacklist.loader.features.automation.m.d(l5) + 0.5))).limit(48L).toList();
        BlockPos blockPos = null;
        double d2 = Double.MAX_VALUE;
        int n2 = this.Rj.player.getBlockY();
        z6 z62 = this.v((BlockPos)null);
        Iterator<Long> iterator = list.iterator();
        while (iterator.hasNext()) {
            long l10 = iterator.next();
            z62.j(new BlockPos(com.blacklist.loader.features.automation.m.T(l10), com.blacklist.loader.features.automation.m.b(l10), com.blacklist.loader.features.automation.m.d(l10)));
        }
        u.p searchOptions = this.Z();
        for (long l11 : list) {
            u.j j2;
            BlockPos blockPos2 = new BlockPos(com.blacklist.loader.features.automation.m.T(l11), com.blacklist.loader.features.automation.m.b(l11), com.blacklist.loader.features.automation.m.d(l11));
            if (!this.Rj.world.getBlockState(blockPos2).isOf(Blocks.RESPAWN_ANCHOR)) {
                this.X.remove(l11);
                continue;
            }
            double d3 = Math.hypot((double)blockPos2.getX() + 0.5 - this.Rj.player.getX(), (double)blockPos2.getZ() + 0.5 - this.Rj.player.getZ());
            u.j j3 = j2 = d3 <= 48.0 ? com.blacklist.loader.features.automation.u.z(z62, blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), searchOptions) : null;
            String string = j2 == null ? (this.RO ? "protected" : null) : com.blacklist.loader.features.automation.u.T(z62, blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), n2, j2, (Boolean)this.Rp.getValue(), this.RO);
            if (string != null) {
                this.U(l11, string);
                continue;
            }
            double d4 = Math.sqrt(vec3d.squaredDistanceTo(Vec3d.ofCenter(blockPos2)));
            int n3 = j2 != null && j2.W().isEmpty() ? 6 + 3 * j2.r().getFirst().y() : 0;
            double d5 = d4 + (double)n3;
            if (!(d5 < d2)) continue;
            d2 = d5;
            blockPos = blockPos2;
        }
        if (blockPos == null) {
            this.y(this.X.isEmpty() ? "no anchors left here" : "no safe anchors left here");
            return;
        }
        this.U(blockPos, l9);
    }

    private void U(long l5, String string) {
        this.co.add(l5);
        this.X.remove(l5);
        this.F.merge(string, 1, Integer::sum);
        BlacklistLog.debug((String)this.A3(), (String)"Skipping the anchor at {} {} {}: {}", (Object[])new Object[]{com.blacklist.loader.features.automation.m.T(l5), com.blacklist.loader.features.automation.m.b(l5), com.blacklist.loader.features.automation.m.d(l5), string});
    }

    private void U(BlockPos blockPos, long l5) {
        this.X();
        this.i = blockPos.toImmutable();
        this.RU = this.X.getOrDefault(com.blacklist.loader.features.automation.m.L(blockPos.getX(), blockPos.getY(), blockPos.getZ()), 0);
        this.j = l5;
        this.Rb = this.Rk.dug();
        BlacklistLog.info((String)this.A3(), (String)"Going for the anchor at {} ({} charges, {} blocks away)", (Object[])new Object[]{this.i.toShortString(), this.RU, (int)Math.sqrt(this.Rj.player.squaredDistanceTo(Vec3d.ofCenter(this.i)))});
        this.d(AnchorHunter.State.APPROACH, "target " + this.i.toShortString());
    }

    private void z(String string) {
        if (this.i != null) {
            this.U(com.blacklist.loader.features.automation.m.L(this.i.getX(), this.i.getY(), this.i.getZ()), string);
            BlacklistLog.info((String)this.A3(), (String)"Gave up on the anchor at {}: {}", (Object[])new Object[]{this.i.toShortString(), string});
        }
        this.l();
        this.X();
        this.d(AnchorHunter.State.PICK, string);
    }

    private void Y(long l5) {
        if (this.i == null) {
            this.d(AnchorHunter.State.PICK, "no target");
            return;
        }
        if (!this.Rj.world.getBlockState(this.i).isOf(Blocks.RESPAWN_ANCHOR)) {
            this.X.remove(com.blacklist.loader.features.automation.m.L(this.i.getX(), this.i.getY(), this.i.getZ()));
            BlacklistLog.debug((String)this.A3(), (String)"The anchor at {} is gone", (Object[])new Object[]{this.i.toShortString()});
            this.X();
            this.d(AnchorHunter.State.PICK, "anchor gone");
            return;
        }
        if (!this.n()) {
            this.AO();
            return;
        }
        if (this.c3 >= 3 || this.Rk.dug() - this.Rb > 40 || l5 - this.j > 120000L) {
            this.z(this.c3 >= 3 ? "no way there" : (this.Rk.dug() - this.Rb > 40 ? "too much digging" : "took too long to reach"));
            return;
        }
        double d2 = Math.hypot((double)this.i.getX() + 0.5 - this.Rj.player.getX(), (double)this.i.getZ() + 0.5 - this.Rj.player.getZ());
        if (!this.Rl && d2 > 28.0) {
            this.Rl = true;
        } else if (this.Rl && d2 <= 22.0) {
            this.Rl = false;
            this.Rk.h();
        }
        if ((this.U != com.blacklist.loader.features.automation.j.t.y || this.Rl && ((Boolean)this.cu.getValue()).booleanValue()) && this.S()) {
            return;
        }
        if ((!this.Rk.W() || this.Rl && this.RD - this.M > 100 || this.Rk.T() && this.Rk.L().size() <= 4 && this.RD - this.M > 10) && !this.A() && !this.Rk.W()) {
            return;
        }
        y.j j2 = this.Rk.d(this.AF(), this::P, true);
        this.x();
        switch (j2) {
            case q: {
                this.Rk.h();
                if (this.Rl || !this.W.contains(this.Ai())) break;
                this.e(l5);
                break;
            }
            case S: {
                ++this.c3;
                BlacklistLog.info((String)this.A3(), (String)"Route to {} stuck ({}): {}", (Object[])new Object[]{this.i.toShortString(), this.c3, this.Rk.K()});
                this.Rk.h();
                break;
            }
        }
    }

    private boolean A() {
        m.q q2;
        this.M = this.RD;
        z6 z62 = this.v(this.i);
        BlockPos blockPos = this.o();
        if (this.Rl) {
            com.blacklist.loader.features.automation.m.x x2 = com.blacklist.loader.features.automation.m.x.a(blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.i.getX(), this.i.getY(), this.i.getZ(), 16, 24, 24);
            m.a a2 = new m.a(16000, (Boolean)this.Rp.getValue(), 3, true, 3.0);
            q2 = com.blacklist.loader.features.automation.m.z(z62, blockPos.getX(), blockPos.getY(), blockPos.getZ(), com.blacklist.loader.features.automation.m.s.W((double)this.i.getX() + 0.5, this.i.getY(), (double)this.i.getZ() + 0.5, 18.0, 24.0), x2, a2);
        } else {
            u.j j2 = com.blacklist.loader.features.automation.u.z(z62, this.i.getX(), this.i.getY(), this.i.getZ(), this.Z());
            String string = com.blacklist.loader.features.automation.u.T(z62, this.i.getX(), this.i.getY(), this.i.getZ(), blockPos.getY(), j2, (Boolean)this.Rp.getValue(), this.RO);
            if (string != null) {
                this.z(string);
                return false;
            }
            this.W.clear();
            for (u.f record22d : j2.w((Boolean)this.Rp.getValue())) {
                long l5 = com.blacklist.loader.features.automation.m.L(record22d.V(), record22d.x(), record22d.S());
                if (this.RJ.contains(l5)) continue;
                this.W.add(l5);
            }
            if (this.W.isEmpty()) {
                this.z("no clear view from any standing spot");
                return false;
            }
            if (this.W.contains(this.Ai())) {
                this.e(System.currentTimeMillis());
                return false;
            }
            com.blacklist.loader.features.automation.m.x x3 = com.blacklist.loader.features.automation.m.x.a(blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.i.getX(), this.i.getY(), this.i.getZ(), 10, 12, 12);
            m.a options = new m.a(16000, (Boolean)this.Rp.getValue(), 3, false, 1.0);
            q2 = com.blacklist.loader.features.automation.m.z(z62, blockPos.getX(), blockPos.getY(), blockPos.getZ(), com.blacklist.loader.features.automation.m.s.q(this.W, this.i.getX(), this.i.getY() - 1, this.i.getZ(), 1.0), x3, options);
        }
        if (!q2.N()) {
            ++this.c3;
            if (q2.r() <= 1) {
                this.E(blockPos);
            }
            BlacklistLog.info((String)this.A3(), (String)"No route toward {} ({} cells searched, try {})", (Object[])new Object[]{this.i.toShortString(), q2.r(), this.c3});
            return false;
        }
        if (q2.A().isEmpty()) {
            if (this.Rl) {
                this.Rl = false;
            }
            return false;
        }
        this.Rk.A(q2.A(), q2.n());
        BlacklistLog.debug((String)this.A3(), (String)"Route of {} steps ({} to dig{}) toward {}", (Object[])new Object[]{q2.A().size(), q2.V(), q2.n() ? "" : ", partial", this.i.toShortString()});
        return true;
    }

    private BlockPos o() {
        return BlockPos.ofFloored(this.Rj.player.getX(), this.Rj.player.getY() + 0.2, this.Rj.player.getZ());
    }

    private void E(BlockPos blockPos2) {
        Function<BlockPos, String> function = blockPos -> Registries.BLOCK.getId(this.Rj.world.getBlockState((BlockPos)blockPos).getBlock()).getPath() + (this.Rj.world.getFluidState((BlockPos)blockPos).isEmpty() ? "" : "+fluid");
        BlacklistLog.info((String)this.A3(), (String)"Route could not start at {} (y {}): feet {}, head {}, below {}, in water {}, on ground {}", (Object[])new Object[]{blockPos2.toShortString(), String.format(Locale.ROOT, "%.3f", this.Rj.player.getY()), function.apply(blockPos2), function.apply(blockPos2.up()), function.apply(blockPos2.down()), this.Rj.player.isTouchingWater(), this.Rj.player.isOnGround()});
    }

    private long Ai() {
        BlockPos blockPos = this.o();
        return com.blacklist.loader.features.automation.m.L(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    private z6 v(BlockPos blockPos) {
        z6 z62 = new z6(this::P, this.G());
        if (blockPos != null) {
            z62.j(blockPos);
        }
        for (LivingEntity livingEntity2 : this.Rj.world.getEntitiesByClass(LivingEntity.class, this.Rj.player.getBoundingBox().expand(24.0), livingEntity -> livingEntity instanceof Monster && livingEntity.isAlive() && this.Rj.player.canSee((Entity)livingEntity))) {
            z62.b(livingEntity2.getX(), livingEntity2.getY(), livingEntity2.getZ(), livingEntity2 instanceof CreeperEntity ? 7.0 : 3.0);
        }
        return z62;
    }

    private u.p Z() {
        return (d2, d3, d4, n2, n3, n4) -> {
            Vec3d vec3d = new Vec3d(d2, d3, d4);
            BlockPos blockPos = new BlockPos(n2, n3, n4);
            Vec3d vec3d2 = Vec3d.ofCenter(blockPos);
            for (int i2 = -1; i2 < 6; ++i2) {
                Vec3d vec3d3 = i2 < 0 ? vec3d2 : vec3d2.add(Vec3d.of(Direction.values()[i2].getVector()).multiply(0.49));
                BlockHitResult blockHitResult = this.Rj.world.raycast(new RaycastContext(vec3d, vec3d3, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.Rj.player));
                if (blockHitResult.getType() == HitResult.Type.BLOCK && !blockHitResult.getBlockPos().equals(blockPos)) continue;
                return true;
            }
            return false;
        };
    }

    private void e(long l5) {
        this.Rk.h();
        this.RR = 0;
        this.Ry = 0;
        this.G = false;
        this.RP = this.v(Items.RESPAWN_ANCHOR);
        this.Rs = l5;
        this.d(AnchorHunter.State.MINE, "at a standing spot");
    }

    private void C(long l5) {
        if (this.i == null) {
            this.d(AnchorHunter.State.PICK, "no target");
            return;
        }
        BlockState blockState = this.Rj.world.getBlockState(this.i);
        if (!blockState.isOf(Blocks.RESPAWN_ANCHOR)) {
            NativeMining.release((Module)this.R7);
            if (!this.G) {
                this.G = true;
                this.R0 = 0;
            }
            if (++this.R0 >= 3) {
                this.E = this.RD;
                this.X.remove(com.blacklist.loader.features.automation.m.L(this.i.getX(), this.i.getY(), this.i.getZ()));
                this.d(AnchorHunter.State.COLLECT, "anchor broken");
            }
            return;
        }
        if (this.G) {
            this.G = false;
            if (++this.R_ >= 2) {
                BlacklistLog.info((String)this.A3(), (String)"The anchor at {} came back twice", (Object[])new Object[]{this.i.toShortString()});
                this.d(AnchorHunter.State.PROTECTED, "anchor came back twice");
                return;
            }
        }
        if (!this.n()) {
            this.AO();
            return;
        }
        if (++this.RR > 900) {
            this.z("took too long to mine");
            return;
        }
        double d2 = this.AF();
        if (this.Rj.player.getEyePos().distanceTo(Vec3d.ofCenter(this.i)) > d2 + 0.2) {
            this.d(AnchorHunter.State.APPROACH, "out of reach");
            return;
        }
        if (this.G() && this.R(this.i)) {
            this.z("water or lava next to it and your pickaxe may cut 3x3");
            return;
        }
        BlockPos blockPos = this.i;
        this.A6();
        boolean bl = NativeMining.request((WorldAutomation)this.R7, (BlockPos)blockPos, (double)d2, (boolean)true, (float)12.0f, this::Y, () -> !this.E());
        if (bl) {
            this.Ry = 0;
            return;
        }
        if (++this.Ry > 20) {
            this.RJ.add(this.Ai());
            this.Ry = 0;
            if (this.RJ.size() >= 3) {
                this.z("no clear view");
                return;
            }
            BlacklistLog.debug((String)this.A3(), (String)"No clear view of {} from {}; trying another spot", (Object[])new Object[]{this.i.toShortString(), this.Rj.player.getBlockPos().toShortString()});
            this.Rk.h();
            this.d(AnchorHunter.State.APPROACH, "lost sight");
        }
    }

    private void U() {
        this.V();
        int n2 = this.v(Items.RESPAWN_ANCHOR);
        if (n2 > this.RP) {
            int n3 = n2 - this.RP;
            this.RC += n3;
            BlacklistLog.info((String)this.A3(), (String)"Picked up {} anchor{} ({} total){}", (Object[])new Object[]{n3, n3 == 1 ? "" : "s", this.RC, this.RU > 0 ? ", it had " + this.RU + " charges" : ""});
            this.r(com.blacklist.loader.features.automation.j.n.X, "+" + n3 + " anchor" + (n3 == 1 ? "" : "s") + " (" + this.RC + " total)");
            this.l();
            this.X();
            if (((Boolean)this.s.getValue()).booleanValue() && !this.Rc && System.currentTimeMillis() >= this.RW) {
                this.y();
                return;
            }
            int n4 = ((Double)this.u.getValue()).intValue();
            if (n4 > 0 && this.RC >= n4) {
                this.l("collected " + this.RC + " anchors");
                return;
            }
            this.d(AnchorHunter.State.PICK, "picked up");
            return;
        }
        int n5 = this.RD - this.E;
        if (n5 > 200) {
            BlacklistLog.info((String)this.A3(), (String)"Lost the drop of the anchor at {}", (Object[])new Object[]{this.i == null ? "?" : this.i.toShortString()});
            this.l();
            this.X();
            this.d(AnchorHunter.State.PICK, "drop lost");
            return;
        }
        if (n5 < 10) {
            return;
        }
        ItemEntity itemEntity = this.B(Items.RESPAWN_ANCHOR, 8.0);
        if (itemEntity == null) {
            return;
        }
        this.O(itemEntity);
    }

    private void l(String string) {
        BlacklistLog.info((String)this.A3(), (String)"Done: {}", (Object[])new Object[]{string});
        this.r(com.blacklist.loader.features.automation.j.n.X, "Done, " + string + ".");
        this.Rm = "Done: " + string;
        this.T(this.Rm);
        this.O = AnchorHunter.State.STOPPED;
        this.F();
    }

    private ItemEntity B(Item item, double d2) {
        List<ItemEntity> list = this.Rj.world.getEntitiesByClass(ItemEntity.class, this.Rj.player.getBoundingBox().expand(d2), itemEntity -> itemEntity.isAlive() && itemEntity.getStack().isOf(item));
        return list.stream().min(Comparator.comparingDouble(itemEntity -> itemEntity.squaredDistanceTo(this.Rj.player))).orElse(null);
    }

    private void O(ItemEntity itemEntity) {
        Object object;
        BlockPos blockPos = BlockPos.ofFloored(itemEntity.getEntityPos());
        BlockPos blockPos2 = this.o();
        if (Math.hypot(itemEntity.getX() - this.Rj.player.getX(), itemEntity.getZ() - this.Rj.player.getZ()) < 0.6) {
            return;
        }
        if (!this.Rk.W() || this.RD - this.M > 20) {
            this.M = this.RD;
            object = com.blacklist.loader.features.automation.m.x.a(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), blockPos.getX(), blockPos.getY(), blockPos.getZ(), 6, 6, 4);
            m.q q2 = com.blacklist.loader.features.automation.m.z(this.v((BlockPos)null), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), com.blacklist.loader.features.automation.m.s.W(itemEntity.getX(), blockPos.getY(), itemEntity.getZ(), 0.5, 1.0), (m.x)object, com.blacklist.loader.features.automation.m.a.f(4000));
            if (!q2.N() || q2.A().isEmpty()) {
                this.D(itemEntity.getEntityPos());
                return;
            }
            this.Rk.Y(q2.A());
        }
        object = this.Rk.d(this.AF(), this::P, false);
        this.x();
        if (object == com.blacklist.loader.features.automation.y.j.q || object == com.blacklist.loader.features.automation.y.j.S) {
            this.Rk.h();
            this.D(itemEntity.getEntityPos());
        }
    }

    private void D(Vec3d vec3d) {
        Vec3d vec3d2 = vec3d.subtract(this.Rj.player.getEntityPos()).multiply(1.0, 0.0, 1.0);
        double d2 = vec3d2.length();
        double d3 = d2 < 1.0E-6 ? 0.0 : this.Rj.player.getVelocity().multiply(1.0, 0.0, 1.0).dotProduct(vec3d2.normalize());
        this.R5 = true;
        boolean bl = this.z.walk(d2, d3, InteractionController.canAim((Module)this.R7));
        this.A = bl ? vec3d2 : Vec3d.ZERO;
    }

    private void x() {
        this.A = this.Rk.q();
        this.H = this.Rk.Z();
        this.R5 = this.Rk.s();
        this.RK = this.Rk.v();
    }

    private void AO() {
        this.l();
        if (((Boolean)this.N.getValue()).booleanValue() && this.AH() && this.v(Items.RESPAWN_ANCHOR) > 0) {
            this.Y = this.i != null ? AnchorHunter.State.APPROACH : AnchorHunter.State.PICK;
            this.R9 = 0;
            this.RG = this.RD;
            this.Rd = 0;
            this.Rw = null;
            if (this.r != null && !this.Rj.world.getBlockState(this.r).isOf(Blocks.ENDER_CHEST)) {
                this.r = null;
            }
            this.Rh = this.v(Items.RESPAWN_ANCHOR);
            BlacklistLog.info((String)this.A3(), (String)"Inventory full with {} anchors; stashing them in the ender chest", (Object[])new Object[]{this.Rh});
            this.d(AnchorHunter.State.STASH, "inventory full");
            return;
        }
        this.R(this.v(Items.RESPAWN_ANCHOR) > 0 ? "your inventory is full" : "your inventory is full of other things; make room for anchors");
    }

    private void m() {
        if (this.Rw != null && this.R9 <= 1) {
            this.u(this.Rw);
            return;
        }
        if (this.RD - this.RG > 300) {
            this.u("step " + this.R9 + " took too long");
            return;
        }
        if (!this.Rj.player.isOnGround()) {
            return;
        }
        switch (this.R9) {
            case 0: {
                this.t();
                break;
            }
            case 1: {
                this.W();
                break;
            }
            case 2: {
                this.i();
                break;
            }
            case 3: {
                this.T();
                break;
            }
            case 4: {
                this.R();
                break;
            }
            case 5: {
                this.d();
                break;
            }
            default: {
                this.u("unknown step");
            }
        }
    }

    private void Y(int n2) {
        this.R9 = n2;
        this.RG = this.RD;
    }

    private void t() {
        int n2;
        Object object;
        if (this.r != null && this.Rj.world.getBlockState(this.r).isOf(Blocks.ENDER_CHEST)) {
            this.Y(1);
            return;
        }
        if (this.r == null) {
            BlockPos blockPos = this.o();
            int[] position = com.blacklist.loader.features.automation.u.C(this.v(this.i), blockPos.getX(), blockPos.getY(), blockPos.getZ());
            if (position == null) {
                this.u("no room to place the ender chest");
                return;
            }
            this.r = new BlockPos(position[0], position[1], position[2]);
        }
        if ((n2 = com.blacklist.loader.features.automation.g.E((ItemStack itemStack) -> itemStack.isOf(Items.ENDER_CHEST))) < 0) {
            this.u("no ender chest in the hotbar");
            return;
        }
        if (!this.F(n2)) {
            this.T("Taking out the ender chest");
            return;
        }
        BlockPos placePos = this.r;
        boolean bl = PlacementControl.requestPlace((Module)this.R7, placePos, (Item)Items.ENDER_CHEST, (double)this.AF(), (boolean)true, (boolean)true, () -> com.blacklist.loader.features.automation.j.D(placePos), arg_0 -> this.F(placePos, arg_0));
        if (!bl && this.RD - this.RG > 60) {
            this.r = null;
            this.RG = this.RD;
            if (++this.Rd >= 3) {
                this.u("could not place the ender chest");
            }
        }
    }

    private void W() {
        if (this.Rj.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
            this.Y(2);
            return;
        }
        if (!this.Rj.world.getBlockState(this.r).isOf(Blocks.ENDER_CHEST)) {
            if (++this.Rd >= 3) {
                this.u("the ender chest disappeared");
                return;
            }
            this.r = null;
            this.Y(0);
            return;
        }
        if (z6.O() != null) {
            return;
        }
        ItemStack itemStack = this.Rj.player.getMainHandStack();
        if (this.RD % 10 == 0) {
            PlacementControl.requestUse((Module)this.R7, (BlockPos)this.r, (Item)itemStack.getItem(), (double)this.AF(), (boolean)true, (boolean)false, () -> z6.O() == null, bl -> BlacklistLog.debug((String)this.A3(), (String)"Opening the ender chest {}", (Object[])new Object[]{bl != false ? "sent" : "refused"}));
        }
    }

    private void i() {
        int n2;
        ScreenHandler screenHandler = this.Rj.player.currentScreenHandler;
        if (!(screenHandler instanceof GenericContainerScreenHandler)) {
            this.Y(1);
            return;
        }
        GenericContainerScreenHandler genericContainerScreenHandler = (GenericContainerScreenHandler)screenHandler;
        if (this.Rj.player.getVelocity().horizontalLengthSquared() > 1.0E-4) {
            return;
        }
        int n3 = genericContainerScreenHandler.getRows() * 9;
        int n4 = -1;
        boolean bl = false;
        for (n2 = 0; n2 < genericContainerScreenHandler.slots.size(); ++n2) {
            ItemStack itemStack = ((Slot)genericContainerScreenHandler.slots.get(n2)).getStack();
            if (n2 < n3) {
                if (!itemStack.isEmpty() && (!itemStack.isOf(Items.RESPAWN_ANCHOR) || itemStack.getCount() >= itemStack.getMaxCount())) continue;
                bl = true;
                continue;
            }
            if (n4 >= 0 || !itemStack.isOf(Items.RESPAWN_ANCHOR)) continue;
            n4 = n2;
        }
        if (n4 >= 0 && bl) {
            if (this.RD - this.L >= 4) {
                this.L = this.RD;
                this.Rj.interactionManager.clickSlot(genericContainerScreenHandler.syncId, n4, 0, SlotActionType.QUICK_MOVE, this.Rj.player);
            }
            return;
        }
        n2 = Math.max(0, this.Rh - this.v(Items.RESPAWN_ANCHOR));
        if (n2 == 0) {
            this.Rw = n4 < 0 ? "no anchors to store" : "the ender chest is full";
        }
        BlacklistLog.info((String)this.A3(), (String)"Stored {} anchors in the ender chest{}", (Object[])new Object[]{n2, this.Rw == null ? "" : " (" + this.Rw + ")"});
        this.Y(3);
    }

    private void T() {
        if (this.Rj.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
            this.Rj.player.closeHandledScreen();
            return;
        }
        this.y = this.v(Items.ENDER_CHEST);
        this.Y(4);
    }

    private void R() {
        if (!this.Rj.world.getBlockState(this.r).isOf(Blocks.ENDER_CHEST)) {
            this.E = this.RD;
            this.Y(5);
            return;
        }
        if (!this.k(new ItemStack(Items.ENDER_CHEST))) {
            this.u("no room to pick the ender chest back up");
            return;
        }
        if (this.Aw() < 0) {
            this.u("no Silk Touch pickaxe in the hotbar");
            return;
        }
        BlockPos blockPos = this.r;
        if (!NativeMining.request((WorldAutomation)this.R7, (BlockPos)blockPos, (double)this.AF(), (boolean)true, (float)12.0f, blockState -> this.Aw(), () -> true) && this.RD - this.RG > 60) {
            this.u("cannot reach the ender chest to take it back");
        }
    }

    private void d() {
        if (this.v(Items.ENDER_CHEST) > this.y) {
            NativeMining.release((Module)this.R7);
            int n2 = Math.max(0, this.Rh - this.v(Items.RESPAWN_ANCHOR));
            if (this.Rw != null && n2 == 0) {
                this.R("your inventory is full and " + this.Rw);
                return;
            }
            this.r(com.blacklist.loader.features.automation.j.n.X, n2 + " anchors stored in your ender chest");
            this.r = null;
            this.d(this.Y, "stashed");
            return;
        }
        ItemEntity itemEntity = this.B(Items.ENDER_CHEST, 8.0);
        if (itemEntity != null && this.RD - this.E < 200) {
            this.O(itemEntity);
            return;
        }
        if (this.RD - this.E > 60) {
            this.u("lost the ender chest");
        }
    }

    private void u(String string) {
        this.l();
        if (this.Rj.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
            this.Rj.player.closeHandledScreen();
        }
        BlacklistLog.info((String)this.A3(), (String)"Ender chest stash failed: {}", (Object[])new Object[]{string});
        this.R("your inventory is full (" + string + ")");
    }

    private boolean F(int n2) {
        PlayerInventory playerInventory = this.Rj.player.getInventory();
        if (playerInventory.getSelectedSlot() != n2) {
            NativeMining.release((Module)this.R7);
            playerInventory.setSelectedSlot(n2);
            this.RX = n2;
            this.ca = this.RD;
            return false;
        }
        if (this.RX != n2) {
            this.RX = n2;
            this.ca = this.RD;
        }
        return this.RD - this.ca >= 3;
    }

    private void y() {
        this.Rv = 0;
        this.e = this.RD;
        this.RZ = -1;
        this.V = this.v(Items.RESPAWN_ANCHOR);
        BlacklistLog.info((String)this.A3(), (String)"Selling {} anchors with /sell", (Object[])new Object[]{this.V});
        this.d(AnchorHunter.State.SELL, "selling");
    }

    private void M(int n2) {
        this.Rv = n2;
        this.e = this.RD;
    }

    private void AI() {
        if (this.RD - this.e > 200) {
            this.a("the Sell menu took too long (step " + (this.Rv + 1) + ")");
            return;
        }
        switch (this.Rv) {
            case 0: {
                if (!this.Rj.player.isOnGround() || this.Rj.player.currentScreenHandler != this.Rj.player.playerScreenHandler || z6.O() instanceof HandledScreen) {
                    return;
                }
                if (this.v(Items.RESPAWN_ANCHOR) == 0) {
                    this.u();
                    return;
                }
                this.Rj.player.networkHandler.sendChatCommand("sell");
                this.M(1);
                break;
            }
            case 1: {
                int n2;
                GenericContainerScreenHandler genericContainerScreenHandler = this.g();
                if (genericContainerScreenHandler == null) {
                    return;
                }
                int n3 = genericContainerScreenHandler.getRows() * 9;
                this.RZ = -1;
                for (n2 = n3 - 9; n2 < n3; ++n2) {
                    ItemStack itemStack = genericContainerScreenHandler.getSlot(n2).getStack();
                    if (itemStack.isEmpty() || !itemStack.contains(DataComponentTypes.CUSTOM_NAME) && !itemStack.contains(DataComponentTypes.ITEM_NAME) || itemStack.getCount() != 1) continue;
                    String string = Registries.ITEM.getId(itemStack.getItem()).toString();
                    LoreComponent loreComponent = itemStack.get(DataComponentTypes.LORE);
                    ArrayList<String> arrayList = new ArrayList<String>();
                    if (loreComponent != null) {
                        for (Text text2 : loreComponent.lines()) {
                            arrayList.add(text2.getString());
                        }
                    }
                    if (!SellSelection.confirmation((String)string, (String)itemStack.getName().getString(), arrayList, (int)n2, (int)n3)) continue;
                    if (this.RZ >= 0) {
                        this.a("the Sell menu has more than one Sell button");
                        return;
                    }
                    this.RZ = n2;
                }
                if (this.RZ < 0) {
                    this.a("the Sell menu has no Sell button in its bottom row");
                    return;
                }
                for (n2 = 0; n2 < n3 - 9; ++n2) {
                    if (genericContainerScreenHandler.getSlot(n2).getStack().isEmpty()) continue;
                    this.a("the Sell menu already holds items");
                    return;
                }
                this.M(2);
                break;
            }
            case 2: {
                int n4;
                GenericContainerScreenHandler genericContainerScreenHandler2 = this.g();
                if (genericContainerScreenHandler2 == null) {
                    this.a("the Sell menu closed");
                    return;
                }
                if (this.Rj.player.getVelocity().horizontalLengthSquared() > 1.0E-4 || !genericContainerScreenHandler2.getCursorStack().isEmpty()) {
                    return;
                }
                for (int i2 = n4 = genericContainerScreenHandler2.getRows() * 9; i2 < genericContainerScreenHandler2.slots.size(); ++i2) {
                    if (!((Slot)genericContainerScreenHandler2.slots.get(i2)).getStack().isOf(Items.RESPAWN_ANCHOR)) continue;
                    if (this.RD - this.Rt >= 4) {
                        this.Rt = this.RD;
                        this.Rj.interactionManager.clickSlot(genericContainerScreenHandler2.syncId, i2, 0, SlotActionType.QUICK_MOVE, this.Rj.player);
                    }
                    return;
                }
                if (this.B(genericContainerScreenHandler2) == 0) {
                    this.a("no anchors went into the Sell menu");
                    return;
                }
                this.M(3);
                break;
            }
            case 3: {
                GenericContainerScreenHandler genericContainerScreenHandler3 = this.g();
                if (genericContainerScreenHandler3 == null) {
                    this.a("the Sell menu closed before selling");
                    return;
                }
                if (this.RD - this.Rt < 4 || !genericContainerScreenHandler3.getCursorStack().isEmpty()) {
                    return;
                }
                this.Rt = this.RD;
                this.Rj.interactionManager.clickSlot(genericContainerScreenHandler3.syncId, this.RZ, 0, SlotActionType.PICKUP, this.Rj.player);
                this.M(4);
                break;
            }
            default: {
                GenericContainerScreenHandler genericContainerScreenHandler4 = this.g();
                if (genericContainerScreenHandler4 != null && this.B(genericContainerScreenHandler4) > 0) {
                    if (this.RD - this.e > 100) {
                        this.a("the server did not take the anchors");
                    }
                    return;
                }
                if (genericContainerScreenHandler4 != null) {
                    this.Rj.player.closeHandledScreen();
                }
                this.u();
            }
        }
    }

    private int B(GenericContainerScreenHandler genericContainerScreenHandler) {
        int n2 = 0;
        int n3 = genericContainerScreenHandler.getRows() * 9;
        for (int i2 = 0; i2 < n3 - 9; ++i2) {
            ItemStack itemStack = genericContainerScreenHandler.getSlot(i2).getStack();
            if (!itemStack.isOf(Items.RESPAWN_ANCHOR)) continue;
            n2 += itemStack.getCount();
        }
        return n2;
    }

    private GenericContainerScreenHandler g() {
        GenericContainerScreenHandler genericContainerScreenHandler;
        block3: {
            block2: {
                Object object = z6.O();
                if (!(object instanceof GenericContainerScreen)) break block2;
                GenericContainerScreen genericContainerScreen = (GenericContainerScreen)object;
                object = this.Rj.player.currentScreenHandler;
                if (!(object instanceof GenericContainerScreenHandler)) break block2;
                genericContainerScreenHandler = (GenericContainerScreenHandler)object;
                if (genericContainerScreen.getScreenHandler() == genericContainerScreenHandler && SellCycle.matchesTitle((String)genericContainerScreen.getTitle().getString(), (String)"Sell")) break block3;
            }
            return null;
        }
        return genericContainerScreenHandler;
    }

    private void u() {
        int n2;
        int n3 = Math.max(0, this.V - this.v(Items.RESPAWN_ANCHOR));
        this.RA += n3;
        BlacklistLog.info((String)this.A3(), (String)"Sold {} anchors ({} this run)", (Object[])new Object[]{n3, this.RA});
        if (n3 > 0) {
            this.r(com.blacklist.loader.features.automation.j.n.X, "Sold " + n3 + " anchor" + (n3 == 1 ? "" : "s") + " (" + this.RA + " this run)");
        }
        if ((n2 = ((Double)this.u.getValue()).intValue()) > 0 && this.RC >= n2) {
            this.l("collected " + this.RC + " anchors");
            return;
        }
        this.d(AnchorHunter.State.PICK, "sold");
    }

    private void a(String string) {
        if (this.Rj.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
            this.Rj.player.closeHandledScreen();
        }
        this.RW = System.currentTimeMillis() + 300000L;
        BlacklistLog.info((String)this.A3(), (String)"Selling stopped: {}; trying again in five minutes", (Object[])new Object[]{string});
        this.r(com.blacklist.loader.features.automation.j.n.c, "Could not sell anchors: " + string);
        int n2 = ((Double)this.u.getValue()).intValue();
        if (n2 > 0 && this.RC >= n2) {
            this.l("collected " + this.RC + " anchors");
            return;
        }
        this.d(AnchorHunter.State.PICK, "sell failed");
    }

    private boolean S() {
        ClientPlayerEntity clientPlayerEntity = this.Rj.player;
        switch (this.U.ordinal()) {
            case 2: {
                boolean bl;
                boolean bl2 = bl = clientPlayerEntity.getEntityPos().distanceTo(this.C) > 4.0 && clientPlayerEntity.isOnGround();
                if (bl || this.RD - this.RI > 100) {
                    BlacklistLog.info((String)this.A3(), (String)(bl ? "Pearl landed at {}" : "Pearl throw from {} did not arrive"), (Object[])new Object[]{clientPlayerEntity.getBlockPos().toShortString()});
                    this.U = com.blacklist.loader.features.automation.j.t.y;
                    this.RM = this.RD + 20;
                    this.Rk.h();
                }
                return true;
            }
            case 1: {
                boolean bl;
                if (this.RD - this.RI > 40 || !this.H()) {
                    this.U = com.blacklist.loader.features.automation.j.t.y;
                    this.RM = this.RD + 60;
                    return false;
                }
                if (!InteractionController.canAim((Module)this.R7)) {
                    return true;
                }
                float[] fArray = this.z.turn(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), this.R2, this.Re, false);
                RotationController.request((Module)this.R7, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray[0], (float)fArray[1], (double)1.0);
                boolean bl3 = bl = Math.abs(MathHelper.wrapDegrees(this.R2 - clientPlayerEntity.getYaw())) <= 0.75f && Math.abs(this.Re - clientPlayerEntity.getPitch()) <= 0.75f;
                if (bl && clientPlayerEntity.getVelocity().horizontalLengthSquared() < 1.0E-5) {
                    this.Aq();
                }
                return true;
            }
        }
        if (this.RD < this.RM || !this.H() || !clientPlayerEntity.isOnGround()) {
            return false;
        }
        if (!this.c()) {
            this.RM = this.RD + 100;
            return false;
        }
        this.l();
        this.U = com.blacklist.loader.features.automation.j.t.r;
        this.RI = this.RD;
        return true;
    }

    private boolean H() {
        ClientPlayerEntity clientPlayerEntity = this.Rj.player;
        int n2 = com.blacklist.loader.features.automation.g.E((ItemStack itemStack) -> itemStack.isOf(Items.ENDER_PEARL));
        return n2 >= 0 && !clientPlayerEntity.getItemCooldownManager().isCoolingDown(clientPlayerEntity.getInventory().getStack(n2)) && clientPlayerEntity.getArmor() >= 12 && clientPlayerEntity.getHealth() + clientPlayerEntity.getAbsorptionAmount() >= 12.0f;
    }

    /*
     * WARNING - void declaration
     */
    private boolean c() {
        z6 z62 = this.v(this.i);
        u.j j2 = com.blacklist.loader.features.automation.u.z(z62, this.i.getX(), this.i.getY(), this.i.getZ(), this.Z());
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>();
        for (u.f object2 : j2.W()) {
            if (arrayList.size() >= 3) break;
            arrayList.add(new Vec3d((double)object2.V() + 0.5, object2.x(), (double)object2.S() + 0.5));
        }
        if (arrayList.isEmpty()) {
            for (int i2 = -4; i2 <= 4 && arrayList.size() < 3; i2 += 4) {
                int var5_8 = -4;
                while (var5_8 <= 4 && arrayList.size() < 3) {
                    int n2;
                    int n3;
                    int n4 = this.i.getX() + i2;
                    if (z62.k(n4, (n3 = this.Rj.world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, n4, n2 = this.i.getZ() + var5_8)) - 1, n2) && z62.p(n4, n3, n2) && z62.p(n4, n3 + 1, n2)) {
                        arrayList.add(new Vec3d((double)n4 + 0.5, n3, (double)n2 + 0.5));
                    }
                    var5_8 += 4;
                }
            }
        }
        PearlObstacles pearlObstacles = new PearlObstacles((World)this.Rj.world, (Entity)this.Rj.player);
        Vec3d vec3d = this.Rj.player.getEyePos();
        for (Vec3d vec3d2 : arrayList) {
            float f2 = (float)(Math.toDegrees(Math.atan2(vec3d2.z - vec3d.z, vec3d2.x - vec3d.x)) - 90.0);
            Vec3d vec3d3 = null;
            float f3 = 0.0f;
            int n5 = Integer.MAX_VALUE;
            for (int i2 = -55; i2 <= 45; ++i2) {
                PearlIntercept.Track track = PearlIntercept.track((PearlIntercept.Pearl)PearlIntercept.Pearl.thrown((Vec3d)vec3d, (Vec3d)Vec3d.fromPolar(i2, f2), (Vec3d)Vec3d.ZERO), (PearlIntercept.World)pearlObstacles);
                Vec3d vec3d4 = track.landing();
                if (vec3d4 == null || vec3d4.distanceTo(vec3d2) > 2.0 || track.length() >= n5) continue;
                vec3d3 = vec3d4;
                f3 = i2;
                n5 = track.length();
            }
            if (vec3d3 == null) continue;
            this.R2 = f2;
            this.Re = f3;
            this.B = vec3d3;
            BlacklistLog.info((String)this.A3(), (String)"Pearl throw toward {} (pitch {}, {} ticks of flight)", (Object[])new Object[]{BlockPos.ofFloored(vec3d3).toShortString(), Float.valueOf(f3), n5});
            return true;
        }
        BlacklistLog.debug((String)this.A3(), (String)"No pearl throw lands near the anchor at {}", (Object[])new Object[]{this.i.toShortString()});
        return false;
    }

    private void Aq() {
        ClientPlayerEntity clientPlayerEntity = this.Rj.player;
        this.C = clientPlayerEntity.getEntityPos();
        InteractionController.requestUse((Module)this.R7, () -> {
            int n2 = com.blacklist.loader.features.automation.g.E((ItemStack itemStack) -> itemStack.isOf(Items.ENDER_PEARL));
            if (n2 < 0) {
                return;
            }
            PlayerInventory playerInventory = clientPlayerEntity.getInventory();
            int n3 = playerInventory.getSelectedSlot();
            playerInventory.setSelectedSlot(n2);
            try {
                if (this.Rj.interactionManager.interactItem(clientPlayerEntity, Hand.MAIN_HAND).isAccepted()) {
                    Swings.use((LivingEntity)clientPlayerEntity, (Hand)Hand.MAIN_HAND);
                    this.U = com.blacklist.loader.features.automation.j.t.p;
                    this.RI = this.RD;
                }
            }
            finally {
                if (playerInventory.getSelectedSlot() == n2) {
                    playerInventory.setSelectedSlot(n3);
                }
            }
        }, () -> this.Rj.player == clientPlayerEntity && this.Y() && this.U == com.blacklist.loader.features.automation.j.t.r);
    }

    private void f() {
        this.c2.clear();
        this.R3 = Double.MAX_VALUE;
        double d2 = (Double)this.K.getValue();
        MiddleClickFriend middleClickFriend = (MiddleClickFriend)ControlServices.module(MiddleClickFriend.class);
        String string = null;
        for (AbstractClientPlayerEntity abstractClientPlayerEntity : this.Rj.world.getPlayers()) {
            double d3;
            if (abstractClientPlayerEntity == this.Rj.player || abstractClientPlayerEntity.isSpectator()) continue;
            String string2 = abstractClientPlayerEntity.getGameProfile().name();
            if (((Boolean)this.Q.getValue()).booleanValue() && middleClickFriend != null && middleClickFriend.isFriend(string2) || (d3 = (double)abstractClientPlayerEntity.distanceTo(this.Rj.player)) > d2) continue;
            this.c2.add(new double[]{abstractClientPlayerEntity.getX(), abstractClientPlayerEntity.getZ()});
            if (!(d3 < this.R3)) continue;
            this.R3 = d3;
            string = string2;
        }
        if (string != null) {
            this.c = string;
            if (!this.k) {
                this.k = true;
                BlacklistLog.info((String)this.A3(), (String)"{} is {} blocks away; leaving by the next /rtp", (Object[])new Object[]{string, (int)this.R3});
                this.r(com.blacklist.loader.features.automation.j.n.c, "Player " + string + " is " + (int)Math.round(this.R3) + " blocks away, leaving");
            }
        }
    }

    private void W(long l5) {
        float f2 = this.Rj.player.getHealth();
        if (f2 < this.cB && this.Rj.player.hurtTime > 0) {
            for (AbstractClientPlayerEntity abstractClientPlayerEntity : this.Rj.world.getPlayers()) {
                if (abstractClientPlayerEntity == this.Rj.player || !(abstractClientPlayerEntity.distanceTo(this.Rj.player) < 6.0f)) continue;
                this.RE = l5;
                break;
            }
        }
        this.cB = f2;
    }

    private void l(long l5) {
        NativeMining.release((Module)this.R7);
        if (this.Rj.player.currentScreenHandler instanceof GenericContainerScreenHandler) {
            this.Rj.player.closeHandledScreen();
        }
        if (this.O != AnchorHunter.State.FLEE && this.O != AnchorHunter.State.RTP_WAIT && this.O != AnchorHunter.State.HOLD_STILL) {
            this.d(AnchorHunter.State.FLEE, "player " + this.c);
        }
        if (this.R6.W(l5)) {
            this.Ru.i(this.tV);
            if (this.R6.F(l5)) {
                this.R("/rtp did not answer 5 times in a row");
                return;
            }
        }
        double d2 = this.c2.isEmpty() ? 64.0 : this.R3;
        v.s s10 = com.blacklist.loader.features.automation.v.l(true, this.R6.O(l5), this.R6.d(), this.nV, d2, this.R6.S(l5), (Boolean)this.Rq.getValue(), this.RE < 0L ? -1L : l5 - this.RE);
        switch (s10) {
            case l: {
                this.d(l5);
                break;
            }
            case h: {
                this.W("a player came within " + (int)Math.round(d2) + " blocks during the /rtp cooldown");
                break;
            }
            case J: {
                this.T("Player nearby, standing still for the teleport");
                break;
            }
            case f: {
                this.K();
                this.T("Player nearby, running (/rtp " + (String)(this.R6.d() ? "pending" : "in " + AnchorHunter.seconds((long)this.R6.S(l5))) + ")");
                break;
            }
        }
    }

    private void K() {
        this.h(24.0, 40);
    }

    private void h(double d2, int n2) {
        Object object;
        if (this.c2.isEmpty() && this.Ri == null) {
            return;
        }
        if (this.Ri == null || this.RD - this.cK > n2 || !this.Rk.W()) {
            this.cK = this.RD;
            if (this.c2.isEmpty()) {
                return;
            }
            this.Ri = com.blacklist.loader.features.automation.v.w(this.Rj.player.getX(), this.Rj.player.getZ(), this.c2, d2);
            object = this.o();
            com.blacklist.loader.features.automation.m.x x2 = com.blacklist.loader.features.automation.m.x.a(((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ(), ((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ(), (int)d2 + 8, 10, 10);
            m.q q2 = com.blacklist.loader.features.automation.m.z(this.v((BlockPos)null), ((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ(), com.blacklist.loader.features.automation.m.s.q(List.copyOf(this.c2), d2), x2, com.blacklist.loader.features.automation.m.a.f(8000).I(true));
            if (q2.N() && !q2.A().isEmpty()) {
                this.Rk.A(q2.A(), q2.n());
            }
        }
        object = this.Rk.d(this.AF(), this::P, true);
        this.x();
        if (object == com.blacklist.loader.features.automation.y.j.q || object == com.blacklist.loader.features.automation.y.j.S) {
            this.Rk.h();
        }
    }

    private boolean B(long l5) {
        ClientPlayerEntity clientPlayerEntity = this.Rj.player;
        ArrayList<LivingEntity> arrayList = new ArrayList<LivingEntity>();
        boolean bl = false;
        LivingEntity livingEntity2 = null;
        double d2 = Math.min(3.0, clientPlayerEntity.getEntityInteractionRange());
        for (LivingEntity livingEntity3 : this.Rj.world.getEntitiesByClass(LivingEntity.class, clientPlayerEntity.getBoundingBox().expand(10.0), livingEntity -> livingEntity instanceof Monster && livingEntity.isAlive())) {
            boolean bl2 = livingEntity3 instanceof CreeperEntity;
            boolean bl3 = livingEntity3 instanceof RangedAttackMob || livingEntity3 instanceof CrossbowUser;
            double d3 = livingEntity3.distanceTo(clientPlayerEntity);
            if (((Boolean)this.D.getValue()).booleanValue() && com.blacklist.loader.features.automation.v.O(bl2, bl3, clientPlayerEntity.getHealth())) {
                if (!com.blacklist.loader.features.automation.v.d(bl2, bl3, InteractionController.distance((Entity)livingEntity3), d2, clientPlayerEntity.getHealth()) || !clientPlayerEntity.canSee(livingEntity3) || livingEntity2 != null && !(d3 < (double)livingEntity2.distanceTo(clientPlayerEntity))) continue;
                livingEntity2 = livingEntity3;
                continue;
            }
            if (!com.blacklist.loader.features.automation.v.Y(d3, bl2, clientPlayerEntity.canSee(livingEntity3), clientPlayerEntity.getHealth(), this.m)) continue;
            arrayList.add(livingEntity3);
            bl |= bl2;
        }
        if (arrayList.isEmpty() && livingEntity2 != null) {
            this.a(livingEntity2, d2);
            return true;
        }
        if (this.R8 != null) {
            BlacklistLog.info((String)this.A3(), (String)"Done fighting; carrying on", (Object[])new Object[0]);
            this.R8 = null;
        }
        if (arrayList.isEmpty()) {
            if (this.m) {
                this.m = false;
                this.Rk.h();
                this.Ri = null;
                BlacklistLog.info((String)this.A3(), (String)"Away from the mobs; carrying on", (Object[])new Object[0]);
            }
            return false;
        }
        if (!this.m) {
            this.m = true;
            if (this.i != null && ++this.I >= 3) {
                BlacklistLog.info((String)this.A3(), (String)"Ran from mobs three times on the way to {}; leaving it", (Object[])new Object[]{this.i.toShortString()});
                this.z("mobs keep guarding it");
            }
            this.Rk.h();
            this.Ri = null;
            LivingEntity livingEntity4 = arrayList.stream().min(Comparator.comparingDouble(livingEntity -> livingEntity.distanceTo(clientPlayerEntity))).orElseThrow();
            BlacklistLog.info((String)this.A3(), (String)"{} {} blocks away at {} health; running", (Object[])new Object[]{livingEntity4.getType().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(livingEntity4.distanceTo(clientPlayerEntity))), (int)clientPlayerEntity.getHealth()});
        }
        NativeMining.release((Module)this.R7);
        PlacementControl.cancel((Module)this.R7);
        this.RF.a();
        if (clientPlayerEntity.currentScreenHandler instanceof GenericContainerScreenHandler) {
            clientPlayerEntity.closeHandledScreen();
        }
        if (!this.Rc && this.R6.O(l5)) {
            int n2 = this.RQ;
            this.d(l5);
            if (this.RQ > n2) {
                BlacklistLog.info((String)this.A3(), (String)"{} close; left by /rtp", (Object[])new Object[]{bl ? "Creeper" : "Hostile mob"});
            }
        }
        this.c2.clear();
        for (LivingEntity livingEntity3 : arrayList) {
            this.c2.add(new double[]{livingEntity3.getX(), livingEntity3.getZ()});
        }
        this.h(bl ? 18.0 : 12.0, 20);
        if (!this.Rk.W()) {
            this.z();
        }
        this.T(bl ? "Running from a creeper" : "Running from hostile mobs");
        return true;
    }

    private void a(LivingEntity livingEntity, double d2) {
        Object object;
        ClientPlayerEntity clientPlayerEntity = this.Rj.player;
        if (this.R8 != livingEntity) {
            this.R8 = livingEntity;
            BlacklistLog.info((String)this.A3(), (String)"Fighting a {} {} blocks away at {} health", (Object[])new Object[]{livingEntity.getType().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(livingEntity.distanceTo(clientPlayerEntity))), (int)clientPlayerEntity.getHealth()});
        }
        NativeMining.release((Module)this.R7);
        PlacementControl.cancel((Module)this.R7);
        this.RF.a();
        this.Rk.h();
        int n2 = this.p();
        if (n2 >= 0 && clientPlayerEntity.getInventory().getSelectedSlot() != n2) {
            clientPlayerEntity.getInventory().setSelectedSlot(n2);
        }
        if (InteractionController.canAim((Module)this.R7)) {
            object = livingEntity.getBoundingBox().getCenter().add(0.0, (double)livingEntity.getHeight() * 0.2, 0.0);
            float[] fArray = RotationController.toward((Vec3d)clientPlayerEntity.getEyePos(), (Vec3d)object);
            float[] fArray2 = this.z.turn(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch(), fArray[0], fArray[1], false);
            RotationController.request((Module)this.R7, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray2[0], (float)fArray2[1], (double)1.0);
        }
        InteractionController.request((Module)this.R7, livingEntity, (double)d2, (boolean)true, () -> this.K(livingEntity, clientPlayerEntity));
        this.T("Fighting a " + livingEntity.getType().getName().getString());
    }

    private int p() {
        int n2 = -1;
        double d2 = -1.0;
        for (int i2 = 0; i2 < 9; ++i2) {
            double d3;
            ItemStack itemStack = this.Rj.player.getInventory().getStack(i2);
            boolean bl = itemStack.isIn(ItemTags.SWORDS);
            boolean bl2 = itemStack.isIn(ItemTags.AXES);
            if (!bl && !bl2 || !((d3 = (double)((bl ? 10000 : 0) + itemStack.getMaxDamage())) > d2)) continue;
            d2 = d3;
            n2 = i2;
        }
        return n2;
    }

    private void z() {
        double[] dArray = com.blacklist.loader.features.automation.v.w(this.Rj.player.getX(), this.Rj.player.getZ(), this.c2, 3.0);
        if (dArray == null) {
            return;
        }
        z6 z62 = this.v((BlockPos)null);
        BlockPos blockPos = this.o();
        int n2 = (int)Math.floor(dArray[0]);
        int n3 = (int)Math.floor(dArray[1]);
        boolean bl = false;
        for (int i2 = 1; i2 >= -3 && !bl; --i2) {
            int n4 = blockPos.getY() + i2;
            bl = z62.p(n2, n4, n3) && z62.p(n2, n4 + 1, n3) && z62.k(n2, n4 - 1, n3) && z62.c(n2, n4, n3) < 8.0;
        }
        if (!bl) {
            return;
        }
        this.A = new Vec3d(dArray[0] - this.Rj.player.getX(), 0.0, dArray[1] - this.Rj.player.getZ());
        this.RK = this.Rj.player.getHungerManager().getFoodLevel() > 6;
    }

    private void W(String string) {
        BlacklistLog.info((String)this.A3(), (String)"Logging out: {}", (Object[])new Object[]{string});
        String string2 = "Blacklist Anchor Hunter: " + string + ". " + this.RC + " anchors collected.";
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.Rj.getNetworkHandler();
        this.R("logged out, " + string);
        if (clientPlayNetworkHandler != null && !this.Rj.isInSingleplayer()) {
            clientPlayNetworkHandler.getConnection().disconnect(Text.literal(string2));
        }
    }

    private static boolean u(ItemStack itemStack) {
        return itemStack.get(DataComponentTypes.FOOD) != null && !itemStack.isOf(Items.GOLDEN_APPLE) && !itemStack.isOf(Items.ENCHANTED_GOLDEN_APPLE) && !itemStack.isOf(Items.ROTTEN_FLESH) && !itemStack.isOf(Items.SPIDER_EYE) && !itemStack.isOf(Items.POISONOUS_POTATO) && !itemStack.isOf(Items.PUFFERFISH) && !itemStack.isOf(Items.CHORUS_FRUIT) && !itemStack.isOf(Items.SUSPICIOUS_STEW);
    }

    private int v(Item item) {
        PlayerInventory playerInventory = this.Rj.player.getInventory();
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (!itemStack.isOf(item)) continue;
            n2 += itemStack.getCount();
        }
        return n2;
    }

    private boolean n() {
        return this.k(new ItemStack(Items.RESPAWN_ANCHOR));
    }

    private boolean k(ItemStack itemStack) {
        PlayerInventory playerInventory = this.Rj.player.getInventory();
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack2 = playerInventory.getStack(i2);
            if (!itemStack2.isEmpty() && (!ItemStack.areItemsAndComponentsEqual(itemStack2, itemStack) || itemStack2.getCount() >= itemStack2.getMaxCount())) continue;
            return true;
        }
        return false;
    }

    private int Q() {
        return this.N() ? this.U(Items.ENDER_PEARL) : 0;
    }

    private int U(Item item) {
        int n2 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = this.Rj.player.getInventory().getStack(i2);
            if (!itemStack.isOf(item)) continue;
            n2 += itemStack.getCount();
        }
        return n2;
    }

    private boolean AH() {
        return com.blacklist.loader.features.automation.g.E((ItemStack itemStack) -> itemStack.isOf(Items.ENDER_CHEST)) >= 0 && this.Aw() >= 0;
    }

    private int Aw() {
        if (!this.N()) {
            return -1;
        }
        BlockState blockState = Blocks.ENDER_CHEST.getDefaultState();
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = this.Rj.player.getInventory().getStack(i2);
            if (!AnchorHunter.silk((ItemStack)itemStack) || !itemStack.isSuitableFor(blockState) || com.blacklist.loader.features.automation.g.n(itemStack) <= 5) continue;
            return i2;
        }
        return -1;
    }

    private int Y(BlockState blockState) {
        if (!this.N()) {
            return -1;
        }
        int n2 = -1;
        float f2 = -1.0f;
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = this.Rj.player.getInventory().getStack(i2);
            if (!itemStack.isSuitableFor(blockState) || com.blacklist.loader.features.automation.g.n(itemStack) <= 20) continue;
            float f3 = itemStack.getMiningSpeedMultiplier(blockState) + (float)(itemStack.contains(DataComponentTypes.CUSTOM_NAME) ? 0 : 1000);
            if (!(f3 > f2)) continue;
            f2 = f3;
            n2 = i2;
        }
        return n2;
    }

    private int P(BlockState blockState) {
        PlayerInventory playerInventory = this.Rj.player.getInventory();
        int n2 = playerInventory.getSelectedSlot();
        float f2 = -1.0f;
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (itemStack.isDamageable() && com.blacklist.loader.features.automation.g.n(itemStack) <= 5) continue;
            float f3 = itemStack.getMiningSpeedMultiplier(blockState) + (float)(itemStack.isSuitableFor(blockState) ? 100 : 0) + (float)(itemStack.contains(DataComponentTypes.CUSTOM_NAME) ? 0 : 1000) + (i2 == playerInventory.getSelectedSlot() ? 0.5f : 0.0f);
            if (!(f3 > f2)) continue;
            f2 = f3;
            n2 = i2;
        }
        return n2;
    }

    private boolean G() {
        int n2 = this.Y(Blocks.RESPAWN_ANCHOR.getDefaultState());
        return n2 >= 0 && this.Rj.player.getInventory().getStack(n2).contains(DataComponentTypes.CUSTOM_NAME) && !Boolean.FALSE.equals(this.f);
    }

    private void A6() {
        if (this.f != null || !this.R4.isEmpty() || !this.G()) {
            return;
        }
        BlockHitResult blockHitResult = NativeMining.currentHit((BlockPos)this.i, (double)this.AF());
        if (blockHitResult == null) {
            return;
        }
        Direction.Axis axis = blockHitResult.getSide().getAxis();
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                if (i2 == 0 && i3 == 0) continue;
                BlockPos blockPos = axis == Direction.Axis.X ? this.i.add(0, i2, i3) : (axis == Direction.Axis.Y ? this.i.add(i2, 0, i3) : this.i.add(i2, i3, 0));
                if (!NativeMining.breakable((BlockPos)blockPos)) continue;
                this.R4.add(blockPos.toImmutable());
            }
        }
    }

    private void V() {
        if (this.R4.isEmpty() || this.RD - this.E < 10) {
            return;
        }
        long l5 = this.R4.stream().filter(blockPos -> this.Rj.world.getBlockState((BlockPos)blockPos).isAir()).count();
        this.f = l5 * 4L >= (long)this.R4.size() * 3L;
        BlacklistLog.info((String)this.A3(), (String)"Tool check: {} of {} blocks around the anchor broke, so the renamed pickaxe {}", (Object[])new Object[]{l5, this.R4.size(), this.f != false ? "cuts 3x3" : "breaks one block at a time"});
        this.v(this.f != false ? "your renamed pickaxe cuts 3x3, so it keeps away from lava and water." : "your renamed pickaxe breaks one block at a time here.");
        this.R4.clear();
    }

    private boolean R(BlockPos blockPos) {
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                for (int i4 = -1; i4 <= 1; ++i4) {
                    if (this.Rj.world.getFluidState(blockPos.add(i2, i3, i4)).isEmpty()) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private double AF() {
        return Math.min(4.5, this.Rj.player.getBlockInteractionRange());
    }

    public void aimAt(Vec3d vec3d, float f2) {
        if (!InteractionController.canAim((Module)this.R7)) {
            return;
        }
        float[] fArray = RotationController.toward((Vec3d)this.Rj.player.getEyePos(), (Vec3d)vec3d);
        BlockPos blockPos = this.Rk.y() != null ? this.Rk.y() : (this.O == AnchorHunter.State.MINE ? this.i : null);
        boolean bl = blockPos != null && NativeMining.currentHit((BlockPos)blockPos, (double)this.AF()) != null;
        float[] fArray2 = this.z.turn(this.Rj.player.getYaw(), this.Rj.player.getPitch(), fArray[0], fArray[1], bl);
        RotationController.request((Module)this.R7, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray2[0], (float)fArray2[1], (double)1.0);
    }

    public void aimPlacement(float f2, float f3) {
        float[] fArray = this.z.turn(this.Rj.player.getYaw(), this.Rj.player.getPitch(), f2, f3, false);
        RotationController.request((Module)this.R7, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray[0], (float)fArray[1], (double)1.0);
    }

    private void e(Vec3d vec3d) {
        if (!InteractionController.canAim((Module)this.R7)) {
            return;
        }
        float[] fArray = RotationController.toward((Vec3d)this.Rj.player.getEyePos(), (Vec3d)vec3d);
        float[] fArray2 = this.z.turn(this.Rj.player.getYaw(), this.Rj.player.getPitch(), fArray[0], fArray[1], false);
        RotationController.request((Module)this.R7, (RotationController.Owner)RotationController.Owner.BOT, (float)fArray2[0], (float)fArray2[1], (double)1.0);
    }

    public PlayerInput steeringKeys() {
        boolean bl;
        j j2 = this;
        if (!j2.Y() || !j2.d || this.Rj.player == null || this.Rj.player != j2.Rf || this.Rj.player.age != j2.P || CameraState.free() || CameraMovement.usesView() || z6.O() instanceof HandledScreen || RotationController.hasOwner() && !RotationController.owns((RotationController.Owner)RotationController.Owner.BOT)) {
            return null;
        }
        boolean bl2 = bl = j2.A.lengthSquared() > 1.0E-6;
        if (!(bl || j2.H || j2.R5)) {
            return null;
        }
        PlayerInput playerInput = bl ? j2.z.keys(this.Rj.player.getYaw(), j2.A) : new PlayerInput(false, false, false, false, false, false, false);
        return new PlayerInput(playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), j2.H, j2.R5, j2.RK);
    }

    private void v(String string) {
        if (this.Rj != null && this.Rj.player != null) {
            this.Rj.player.sendMessage(Text.literal("Blacklist Anchor Hunter: " + string), false);
        }
    }

    private void r(n n2, String string) {
        BlacklistLog.debug((String)this.A3(), (String)"Notice {}: {}", (Object[])new Object[]{n2, string});
        if (n2 == com.blacklist.loader.features.automation.j.n.g) {
            return;
        }
        long l5 = System.currentTimeMillis();
        if (n2 != com.blacklist.loader.features.automation.j.n.l && string.equals(this.J) && l5 - this.RH < 30000L) {
            return;
        }
        this.J = string;
        this.RH = l5;
        String string2 = (String)this.RL.getValue();
        if (string2.equals("Off") && n2 != com.blacklist.loader.features.automation.j.n.l) {
            return;
        }
        if (string2.equals("Chat") || string2.equals("Off")) {
            this.v(string.substring(0, 1).toLowerCase(Locale.ROOT) + string.substring(1));
            return;
        }
        NotificationManager.NotifType notifType = switch (n2.ordinal()) {
            case 1 -> NotificationManager.NotifType.SUCCESS;
            case 2, 3 -> NotificationManager.NotifType.WARNING;
            default -> NotificationManager.NotifType.INFO;
        };
        NotificationManager.getInstance().push("Anchor Hunter", string, notifType, 5000L);
        if (n2 == com.blacklist.loader.features.automation.j.n.l) {
            this.v(string.substring(0, 1).toLowerCase(Locale.ROOT) + string.substring(1));
        }
    }

    private static String K(String string) {
        return string.isEmpty() ? string : string.substring(0, 1).toUpperCase(Locale.ROOT) + string.substring(1);
    }

    public void draw() {
        if (!this.N()) {
            return;
        }
        try {
            int n2 = Theme.gradient((double)0.25);
            if (System.currentTimeMillis() < this.h) {
                for (BlockPos blockPos : this.R) {
                    GizmoDrawing.box(new Box(blockPos).expand(0.02), DrawStyle.filledAndStroked(-14249, 2.0f, 587188311)).ignoreOcclusion();
                }
            }
            if (!this.d || !((Boolean)this.Ro.getValue()).booleanValue() || this.Rj.world != this.RV) {
                return;
            }
            if (this.i != null) {
                GizmoDrawing.box(new Box(this.i).expand(0.03), DrawStyle.filledAndStroked(-14249, 2.5f, 872400983)).ignoreOcclusion();
            }
            List<m.r> list = this.Rk.L();
            double d2 = 0.05;
            Vec3d vec3d = this.Rj.player.getEntityPos().add(0.0, d2, 0.0);
            Iterator iterator = list.iterator();
            while (iterator.hasNext()) {
                m.r r10 = (m.r)iterator.next();
                Vec3d vec3d2 = new Vec3d((double)r10.s() + 0.5, (double)r10.t() + d2, (double)r10.J() + 0.5);
                GizmoDrawing.line(vec3d, vec3d2, ColorUtil.alpha((int)n2, (double)0.85), 2.0f).ignoreOcclusion();
                vec3d = vec3d2;
                for (m.b b3 : r10.b()) {
                    GizmoDrawing.box(new Box(b3.U(), b3.Y(), b3.S(), b3.U() + 1, b3.Y() + 1, b3.S() + 1).expand(0.01), DrawStyle.filledAndStroked(ColorUtil.alpha((int)-38037, (double)0.9), 1.5f, ColorUtil.alpha((int)-38037, (double)0.12)));
                }
            }
            if (this.U == com.blacklist.loader.features.automation.j.t.r && this.B != null) {
                GizmoDrawing.box(new Box(this.B.x - 0.5, this.B.y, this.B.z - 0.5, this.B.x + 0.5, this.B.y + 0.1, this.B.z + 0.5), DrawStyle.filledAndStroked(-8530948, 2.0f, 863884284)).ignoreOcclusion();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)this.A3(), (String)"Path overlay failed", (Throwable)runtimeException);
        }
    }

    public BotPanel.HudCard hudCard() {
        String string;
        if (!(this.N() && ((Boolean)this.o.getValue()).booleanValue() && this.Y() && this.d && this.Rj.world == this.RV)) {
            return null;
        }
        long l5 = System.currentTimeMillis();
        double d2 = Math.max(1.0E-6, (double)(l5 - this.Rz) / 3600000.0);
        int n2 = ((Double)this.u.getValue()).intValue();
        string = this.k ? "Player " + this.c + " nearby" : AnchorHunter.plural((int)this.RC, (String)"anchor") + (String)(l5 - this.Rz > 60000L ? ", " + Math.round((double)this.RC / d2) + "/h" : "");
        String string3 = this.Rc ? "Singleplayer" : (this.R6.d() ? "/rtp waiting" : (this.R6.O(l5) ? "/rtp ready" : "/rtp in " + AnchorHunter.seconds((long)this.R6.S(l5))));
        String string4 = this.L();
        return new BotPanel.HudCard(string, (String)(n2 > 0 ? this.RC + " of " + n2 : ""), string4 == null || string4.isBlank() ? "Starting" : string4, string3, n2 > 0 ? Math.clamp((double)this.RC / (double)n2, 0.0, 1.0) : -1.0, this.k);
    }

    public AnchorHunter.State state() {
        return this.O;
    }

    public boolean running() {
        return this.d;
    }

    public int anchorsMined() {
        return this.RC;
    }

    public BlockPos target() {
        return this.i;
    }

    public int dug() {
        return this.Rk.dug();
    }

    public double sprintShare() {
        return this.Rk.sprintShare();
    }

    private /* synthetic */ boolean K(LivingEntity livingEntity, ClientPlayerEntity clientPlayerEntity) {
        return this.d && livingEntity.isAlive() && this.Rj.player == clientPlayerEntity;
    }

    private /* synthetic */ void F(BlockPos blockPos, Boolean bl) {
        BlacklistLog.debug((String)this.A3(), (String)"Ender chest at {} {}", (Object[])new Object[]{blockPos.toShortString(), bl != false ? "placed" : "rejected"});
    }

    private static /* synthetic */ boolean D(BlockPos blockPos) {
        return PlacementControl.replaceable((BlockPos)blockPos);
    }

    private static enum t {

        y,
        r,
        p;

    }

    public static enum n {

        g,
        X,
        c,
        l;

    }
}

