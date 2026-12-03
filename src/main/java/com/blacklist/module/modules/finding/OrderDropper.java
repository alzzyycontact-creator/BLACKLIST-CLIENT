/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.donut.OrderDropperFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.render.DrawStyle
 *  net.minecraft.world.debug.gizmo.GizmoDrawing
 *  net.minecraft.world.debug.gizmo.TextGizmo$Style
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Direction$Axis
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.block.ShulkerBoxBlock
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.util.math.MatrixStack$Entry
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.registry.Registries
 */
package com.blacklist.module.modules.finding;

import com.blacklist.control.CameraState;
import com.blacklist.control.ControlServices;
import com.blacklist.control.InputBinding;
import com.blacklist.control.MovementControl;
import com.blacklist.control.RotationController;
import com.blacklist.finding.OrderMenus;
import com.blacklist.loader.OrderRun;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.VisualClock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.debug.gizmo.TextGizmo;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.registry.Registries;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class OrderDropper
extends Module {
    public static final String DROP_ONLY = "Drop Only";
    public static final String FILL = "Fill Shulkers";
    private static final int D = -13180806;
    private static final int L = -11702;
    private static final int Py = -2061766;
    private static final int PX = -1876386;
    private static final int P = -854792;
    private static final int t = -1017711;
    private static final double l = 24.0;
    private static final double PG = 10.0;
    private static final int S = 32;
    private static final long PP = 450000000L;
    private static final long r = 2000000000L;
    private static final long z = 400000000L;
    private static final double w = 0.012;
    private static OrderDropper c;
    private final ModeSetting v = this.addSetting(new ModeSetting("Mode", "Drop Only drops every page where you stand. Fill Shulkers drops a page at your feet, picks it up, stores it in the selected shulkers and walks back, until the orders are empty", "Fill Shulkers", "Drop Only", "Fill Shulkers"));
    private final StringSetting H = this.addSetting(new StringSetting("Order Item", "Item whose orders are emptied, such as totem_of_undying. Use the held-item button to fill it in", "")).placeholder("totem_of_undying");
    private final KeybindSetting T = this.addSetting(new KeybindSetting("Select Shulker Key", "Hold and sweep your crosshair over shulker boxes to select them; a sweep that starts on a selected box removes instead. Away from shulker boxes a press does nothing, so the key can share a button; it only finishes click selection started with Select shulkers", -1));
    private final NumberSetting PA = this.addSetting(new NumberSetting("Click Delay", "Ticks between menu clicks and item moves", 4.0, 2.0, 20.0, 1.0));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Stop When Hurt", "Stop at once when you take damage. Menus block Auto Totem, so this protects you while it works", true));
    private final BooleanSetting U = this.addSetting(new BooleanSetting("Show Messages", "Report orders, pages, trips and the final summary in chat", true));
    private final NumberSetting PZ = this.addSetting(new NumberSetting("Fill Delay", "Ticks between shulker transfers. Lower is faster. Reopens the box to verify the result before leaving", 2.0, 1.0, 20.0, 1.0));
    private final BooleanSetting b = this.addSetting(new BooleanSetting("AFK Mode", "Release the mouse and keep running when you switch windows. Your pause-on-focus-loss preference is restored when stopped", false));
    private final ModeSetting O = this.addSetting(new ModeSetting("Highlight Style", "Material worn by selected shulkers, shared with Self Visuals. Colors follow each box's state", "Camo", "Camo", "Glow", "Metallic", "Marble", "Glitter", "Solid", "Ghost"));
    private final NumberSetting PJ = this.addSetting(new NumberSetting("Highlight Opacity", "How strongly the material covers selected shulkers", 0.85, 0.2, 1.0, 0.05));
    private final List<BlockPos> Pk = new ArrayList<BlockPos>();
    private final Set<BlockPos> R = new HashSet<BlockPos>();
    private final Map<BlockPos, Integer> G = new HashMap<BlockPos, Integer>();
    private final Set<BlockPos> Pa = new HashSet<BlockPos>();
    private final Map<BlockPos, Object> B = new HashMap<BlockPos, Object>();
    private World n;
    private boolean Pw;
    private boolean s;
    private Boolean m;
    private BlockPos M;
    private int PV;
    private long PD;
    private final Map<BlockPos, Flash> J = new HashMap<BlockPos, Flash>();
    private boolean K;
    private boolean A;
    private boolean d;
    private boolean g;
    private boolean j;
    private boolean PL;
    private BlockPos u;
    private BlockPos W;
    private BlockPos Q;
    private long x;
    private final List<double[]> i = new ArrayList<double[]>();
    private final List<Integer> Pm = new ArrayList<Integer>();
    private long P5 = Long.MIN_VALUE;
    private static final boolean o;
    private static Supplier<OrderRun> Y;
    private static Supplier<OrderRun> k;
    private OrderRun N;
    private OrderRun Pt;
    private boolean h;
    private boolean f;
    private String F = "Idle";
    private final OrderRun.Host C = new OrderRun.Host(){

        @Override
        public Module module() {
            return OrderDropper.this;
        }

        @Override
        public boolean inGame() {
            return OrderDropper.this.isInGame();
        }

        @Override
        public boolean fill() {
            return OrderDropper.this.H();
        }

        @Override
        public String mode() {
            return (String)OrderDropper.this.v.getValue();
        }

        @Override
        public String item() {
            return (String)OrderDropper.this.H.getValue();
        }

        @Override
        public int clickDelay() {
            return ((Double)OrderDropper.this.PA.getValue()).intValue();
        }

        @Override
        public int fillDelay() {
            return ((Double)OrderDropper.this.PZ.getValue()).intValue();
        }

        @Override
        public boolean stopWhenHurt() {
            return (Boolean)OrderDropper.this.p.getValue();
        }

        @Override
        public boolean afk() {
            return (Boolean)OrderDropper.this.b.getValue();
        }

        @Override
        public List<BlockPos> shulkers() {
            return OrderDropper.this.u();
        }

        @Override
        public Set<BlockPos> full() {
            return OrderDropper.this.R;
        }

        @Override
        public Map<BlockPos, Integer> room() {
            return OrderDropper.this.G;
        }

        @Override
        public Set<BlockPos> unavailable() {
            return OrderDropper.this.Pa;
        }

        @Override
        public Map<BlockPos, Object> scannedBoxes() {
            return OrderDropper.this.B;
        }

        @Override
        public boolean resumable() {
            return OrderDropper.this.f;
        }

        @Override
        public void resumable(boolean bl) {
            OrderDropper.this.f = bl;
        }

        @Override
        public void status(String string) {
            OrderDropper.this.F = string;
        }

        @Override
        public void say(String string) {
            OrderDropper.this.n(string);
        }

        @Override
        public void sayAlways(String string) {
            OrderDropper.this.U(string);
        }
    };
    private static final Direction[][] Pl;

    public OrderDropper() {
        super("Order Dropper", "Empties your DonutSMP orders for one item by dropping the pages, or fills the shulkers you pick with them", Category.PLAYER, -1);
        c = this;
        this.PZ.visibleWhen(this::H);
        ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> this.g());
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> this.a());
    }

    public List<Setting<?>> orderSettings() {
        return List.of(this.v, this.H);
    }

    public List<Setting<?>> shulkerSettings() {
        return List.of(this.T, this.PZ, this.O, this.PJ);
    }

    public List<Setting<?>> safetySettings() {
        return List.of(this.PA, this.b, this.p, this.U);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() ? this.F : (this.f ? "Paused" : "Idle");
    }

    private boolean H() {
        return this.v.is(FILL);
    }

    public String selectionSummary() {
        String string = OrderMenus.itemId((String)this.H.getValue());
        Object object = string.isEmpty() ? "No order item chosen" : "Item: " + string;
        int n = this.u().size();
        return (String)object + ". " + n + (n == 1 ? " shulker" : " shulkers") + " selected" + (String)(n == 0 ? "" : ", " + this.G.size() + " scanned, " + this.R.size() + " full, " + this.Pa.size() + " unavailable") + (this.f ? ". Progress saved for this world session." : ".");
    }

    public void startSelecting() {
        if (!this.isInGame()) {
            throw new IllegalArgumentException("Join a world first.");
        }
        if (this.isRuntimeActive()) {
            throw new IllegalArgumentException("Turn Order Dropper off before changing shulkers.");
        }
        mc.setScreen(null);
        this.j();
    }

    public void useHeldItem() {
        if (!this.isInGame() || OrderDropper.mc.player.getMainHandStack().isEmpty()) {
            throw new IllegalArgumentException("Hold the order's item first.");
        }
        this.H.setValue(OrderDropper.j(OrderDropper.mc.player.getMainHandStack()));
        ControlServices.saveProfileLater();
    }

    public void clearShulkers() {
        if (this.isRuntimeActive()) {
            throw new IllegalArgumentException("Turn Order Dropper off before changing shulkers.");
        }
        this.resetProgress();
        this.Pk.clear();
        this.W = null;
    }

    public void resetProgress() {
        if (this.isRuntimeActive()) {
            throw new IllegalArgumentException("Turn Order Dropper off before resetting progress.");
        }
        OrderRun orderRun = this.k();
        if (orderRun != null) {
            orderRun.reset();
        } else if (o) {
            this.Pt = null;
        }
        this.F = "Idle";
        this.G.clear();
        this.R.clear();
        this.Pa.clear();
        this.B.clear();
        this.f = false;
    }

    public void rescanShulkers() {
        if (this.isRuntimeActive()) {
            throw new IllegalArgumentException("Turn Order Dropper off before rescanning shulkers.");
        }
        this.G.clear();
        this.R.clear();
        this.Pa.clear();
        this.B.clear();
    }

    private List<BlockPos> u() {
        MinecraftClient minecraftClient = OrderDropper.getMc();
        if (minecraftClient == null || minecraftClient.world != this.n) {
            return List.of();
        }
        return this.Pk;
    }

    @Override
    public void onEnable() {
        boolean bl;
        boolean bl2 = bl = this.isInGame() && OrderDropper.mc.player.networkHandler != null;
        if (bl && this.K) {
            this.O();
        }
        if (this.E() == null && bl) {
            this.F = "Waiting for the feature to load";
            BlacklistLog.info("OrderDropper", "Enabled; waiting for the delivered run to attach", new Object[0]);
        }
    }

    @Override
    public void onDisable() {
        OrderRun orderRun = this.k();
        if (orderRun != null) {
            orderRun.disable();
        }
        this.h = false;
    }

    @Override
    public void onTick() {
        OrderRun orderRun = this.E();
        if (orderRun == null) {
            if (this.isInGame()) {
                this.F = "Waiting for the feature to load";
            }
            return;
        }
        if (this.isRuntimeActive()) {
            orderRun.tick();
        }
    }

    private OrderRun E() {
        OrderRun orderRun;
        if (o) {
            OrderRun orderRun2 = orderRun = Y == null ? null : Y.get();
            if (orderRun != null && orderRun != this.Pt) {
                OrderRun orderRun3 = this.Pt;
                this.Pt = orderRun;
                this.h = false;
                orderRun.attach(this.C, orderRun3 == null ? null : orderRun3.progress());
            }
        } else {
            orderRun = this.M();
        }
        if (orderRun != null && !this.h && this.isRuntimeActive()) {
            this.h = true;
            orderRun.enable();
        }
        return orderRun;
    }

    private OrderRun M() {
        if (this.N == null) {
            this.Pt = this.N = null;
            this.h = false;
            this.N.attach(this.C, null);
        }
        return this.N;
    }

    private OrderRun k() {
        OrderRun orderRun = o ? (k == null ? null : k.get()) : this.N;
        return orderRun != null && orderRun == this.Pt ? orderRun : null;
    }

    public static void useStreamedRun(Supplier<OrderRun> supplier, Supplier<OrderRun> supplier2) {
        if (!o) {
            throw new IllegalStateException("The streamed Order Dropper host requires its bootstrap marker");
        }
        Y = Objects.requireNonNull(supplier);
        k = Objects.requireNonNull(supplier2);
    }

    public static void onOrdersMenuContent(int n) {
        OrderDropper orderDropper = c;
        if (orderDropper == null) {
            return;
        }
        OrderRun orderRun = orderDropper.k();
        if (orderRun != null) {
            orderRun.ordersMenuContent(n);
        }
    }

    public static PlayerInput steeringKeys() {
        PlayerInput playerInput;
        OrderDropper orderDropper = c;
        if (orderDropper == null || !orderDropper.isRuntimeActive() || OrderDropper.getMc().currentScreen != null || CameraState.free() || RotationController.hasOwner() && !RotationController.owns(RotationController.Owner.ORDERS)) {
            return null;
        }
        OrderRun orderRun = orderDropper.k();
        PlayerInput playerInput2 = playerInput = orderRun == null ? null : orderRun.walkKeys();
        if (playerInput == null) {
            return OrderDropper.releasesMouse() ? new PlayerInput(false, false, false, false, false, false, false) : null;
        }
        return playerInput;
    }

    public static boolean releasesMouse() {
        OrderDropper orderDropper = c;
        if (orderDropper == null || !orderDropper.isRuntimeActive()) {
            return false;
        }
        OrderRun orderRun = orderDropper.k();
        return orderRun != null && orderRun.running() && (Boolean)orderDropper.b.getValue() != false;
    }

    private void g() {
        MinecraftClient minecraftClient = OrderDropper.getMc();
        if (minecraftClient == null || minecraftClient.getWindow() == null) {
            return;
        }
        if (this.n != null && minecraftClient.world != this.n && !this.isRuntimeActive()) {
            this.K = false;
            this.u = null;
            this.resetProgress();
            this.Pk.clear();
            this.J.clear();
            this.W = null;
            this.n = null;
        }
        if (!this.K) {
            return;
        }
        if (!this.isInGame() || minecraftClient.world != this.n) {
            this.K = false;
            this.u = null;
            return;
        }
        if (this.isRuntimeActive() || minecraftClient.currentScreen != null) {
            this.O();
            return;
        }
        if (System.nanoTime() - this.x > 2000000000L) {
            this.q2();
        }
    }

    private void I() {
        if (this.n != OrderDropper.mc.world) {
            this.resetProgress();
            this.Pk.clear();
            this.J.clear();
            this.W = null;
            this.n = OrderDropper.mc.world;
        }
    }

    private void j() {
        this.I();
        this.K = true;
        this.u = null;
        this.Q = null;
        this.W = null;
        this.PL = false;
        this.j = false;
        this.g = false;
        this.d = false;
        this.A = false;
        if (OrderDropper.mc.interactionManager != null) {
            OrderDropper.mc.interactionManager.cancelBlockBreaking();
        }
        this.q2();
        BlacklistLog.debug("OrderDropper", "Selection started with {} shulkers", this.Pk.size());
    }

    private void O() {
        this.K = false;
        this.Q = null;
        this.u = null;
        this.PL = false;
        this.j = false;
        this.g = false;
        this.K("Shulker selection saved. " + this.Pk.size() + " selected.");
        BlacklistLog.info("OrderDropper", "Selection finished with {} shulkers", this.Pk.size());
    }

    private void q2() {
        int n = (Integer)this.T.getValue();
        this.K(this.Pk.size() + " selected. Right-click adds, left-click removes, hold to sweep, sneak-click for an area. " + (String)(InputBinding.bound(n) ? InputBinding.name(n) + " or Esc" : "Esc") + " to finish.");
    }

    public static boolean consumesClicks() {
        OrderDropper orderDropper = c;
        return orderDropper != null && orderDropper.K;
    }

    private void v2() {
        boolean bl;
        boolean bl2;
        if (!this.isInGame()) {
            this.u = null;
            this.Pw = false;
            return;
        }
        this.w();
        boolean bl3 = bl2 = this.Pw && !this.s;
        if (!this.K && !bl2 || OrderDropper.mc.currentScreen != null) {
            this.u = null;
            return;
        }
        this.u = this.v();
        if (bl2) {
            this.M(this.u);
            return;
        }
        boolean bl4 = MovementControl.physicalKeyDown(OrderDropper.mc.options.useKey);
        boolean bl5 = MovementControl.physicalKeyDown(OrderDropper.mc.options.attackKey);
        if (!bl4) {
            this.A = true;
        }
        if (!bl5) {
            this.d = true;
        }
        boolean bl6 = bl4 && this.A;
        boolean bl7 = bl = bl5 && this.d && !bl6;
        if (bl6 && !this.g || bl && !this.j) {
            this.a(bl6);
        } else if ((bl6 || bl) && !this.PL && this.u != null && !this.u.equals((Object)this.Q)) {
            if (this.g(this.u, bl6)) {
                this.p(bl6, 1);
            }
            this.Q = this.W = this.u;
        }
        this.g = bl6;
        this.j = bl;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private BlockPos v() {
        HitResult hitResult = OrderDropper.mc.player.raycast(24.0, mc.getRenderTickCounter().getTickProgress(false), false);
        if (!(hitResult instanceof BlockHitResult)) return null;
        BlockHitResult blockHitResult = (BlockHitResult)hitResult;
        if (hitResult.getType() != HitResult.Type.field_1332) return null;
        if (!this.D(blockHitResult.getBlockPos())) return null;
        BlockPos blockPos = blockHitResult.getBlockPos().toImmutable();
        return blockPos;
    }

    private void w() {
        boolean bl;
        int n = (Integer)this.T.getValue();
        boolean bl2 = bl = InputBinding.bound(n) && OrderDropper.mc.currentScreen == null && mc.isWindowFocused() && InputBinding.down(mc.getWindow().getHandle(), n);
        if (bl && !this.Pw) {
            this.s = this.isRuntimeActive();
            if (this.s) {
                if (this.v() != null) {
                    this.K("Turn Order Dropper off before changing shulkers.");
                }
            } else {
                this.I();
                this.m = null;
                this.M = null;
                this.PV = 0;
                this.PD = System.nanoTime();
            }
        } else if (!bl && this.Pw && !this.s) {
            this.q(System.nanoTime());
        }
        this.Pw = bl;
    }

    private void q(long l) {
        if (this.m != null) {
            BlacklistLog.info("OrderDropper", "Key sweep {} {} shulkers; total {}", this.m != false ? "added" : "removed", this.PV, this.Pk.size());
        } else if (this.K && l - this.PD < 400000000L) {
            this.O();
        }
    }

    private void M(BlockPos blockPos) {
        if (blockPos == null || blockPos.equals((Object)this.M)) {
            return;
        }
        this.M = blockPos;
        if (this.m == null) {
            this.m = !this.Pk.contains(blockPos);
        }
        if (!this.g(blockPos, this.m)) {
            return;
        }
        this.W = blockPos;
        this.p(this.m, ++this.PV);
    }

    private void a(boolean bl) {
        this.Q = null;
        this.PL = false;
        if (this.u == null) {
            this.K("Look at a placed shulker box.");
            return;
        }
        if (MovementControl.physicalKeyDown(OrderDropper.mc.options.sneakKey) && this.W != null && !this.W.equals((Object)this.u)) {
            this.PL = true;
            List<OrderMenus.Pos> list = OrderMenus.area(OrderDropper.Z(this.W), OrderDropper.Z(this.u));
            if (list.isEmpty()) {
                this.K("That area is too large. Keep each side within 32 blocks.");
                return;
            }
            int n = 0;
            for (OrderMenus.Pos pos : list) {
                if (!this.g(new BlockPos(pos.x(), pos.y(), pos.z()), bl)) continue;
                ++n;
            }
            this.p(bl, n);
        } else {
            if (this.g(this.u, bl)) {
                this.p(bl, 1);
            } else {
                this.K((bl ? "Already selected; left-click removes it. " : "Not selected. ") + this.Pk.size() + " selected.");
            }
            this.Q = this.u;
        }
        this.W = this.u;
    }

    private boolean g(BlockPos blockPos, boolean bl) {
        if (bl ? this.Pk.contains(blockPos) || !this.D(blockPos) : !this.Pk.remove(blockPos)) {
            return false;
        }
        if (bl) {
            this.Pk.add(blockPos.toImmutable());
        } else {
            this.R.remove(blockPos);
            this.G.remove(blockPos);
            this.Pa.remove(blockPos);
            this.B.remove(blockPos);
        }
        this.J.put(blockPos.toImmutable(), new Flash(System.nanoTime(), bl));
        return true;
    }

    private void p(boolean bl, int n) {
        this.K((bl ? "Added " : "Removed ") + n + (n == 1 ? " shulker. " : " shulkers. ") + this.Pk.size() + " selected.");
        BlacklistLog.debug("OrderDropper", "{} {} shulkers; total {}", bl ? "Added" : "Removed", n, this.Pk.size());
    }

    private static OrderMenus.Pos Z(BlockPos blockPos) {
        return new OrderMenus.Pos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    private int Z(BlockPos blockPos, boolean bl) {
        return this.Pa.contains(blockPos) ? -1876386 : (this.R.contains(blockPos) ? -2061766 : (this.m(blockPos, bl) ? -11702 : -13180806));
    }

    private static int z(int n) {
        return n == -11702 ? -10733056 : (n == -2061766 ? -11918843 : (n == -1876386 ? -11923692 : -16040668));
    }

    private boolean m(BlockPos blockPos, boolean bl) {
        return this.C(blockPos, bl) != null;
    }

    private String C(BlockPos blockPos, boolean bl) {
        if (!bl) {
            return null;
        }
        OrderRun orderRun = this.k();
        return orderRun == null ? null : orderRun.visitLabel(blockPos);
    }

    private String y(BlockPos blockPos, boolean bl) {
        if (this.Pa.contains(blockPos)) {
            return "Skipped";
        }
        String string = this.C(blockPos, bl);
        if (string != null) {
            return string;
        }
        if (this.R.contains(blockPos)) {
            return "Full";
        }
        Integer n = this.G.get(blockPos);
        return n == null ? null : n + " free";
    }

    private void a() {
        MinecraftClient minecraftClient = OrderDropper.getMc();
        if (minecraftClient == null || minecraftClient.world == null) {
            return;
        }
        try {
            this.v2();
            if (minecraftClient.world != this.n) {
                return;
            }
            long l = System.nanoTime();
            if (!this.Pk.isEmpty()) {
                this.V(minecraftClient.gameRenderer.getCamera().getCameraPos());
            }
            this.o(l);
            if (this.u != null) {
                this.Q();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once("OrderDropper", "Shulker highlight failed", runtimeException);
        }
    }

    private void V(Vec3d vec3d) {
        boolean bl = this.isRuntimeActive();
        for (BlockPos blockPos : this.Pk) {
            String string = this.y(blockPos, bl);
            Vec3d vec3d2 = Vec3d.ofCenter((Vec3i)blockPos);
            if (string == null || !(vec3d.squaredDistanceTo(vec3d2) < 100.0)) continue;
            GizmoDrawing.text((String)string, (Vec3d)vec3d2, (TextGizmo.Style)TextGizmo.Style.left((int)-854792).scaled(0.4f)).ignoreOcclusion();
        }
    }

    private void o(long l) {
        Iterator<Map.Entry<BlockPos, Flash>> iterator = this.J.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<BlockPos, Flash> entry = iterator.next();
            double d = 1.0 - (double)(l - entry.getValue().at()) / 4.5E8;
            if (d <= 0.0) {
                iterator.remove();
                continue;
            }
            int n = entry.getValue().added() ? -13180806 : -1017711;
            GizmoDrawing.box((Box)new Box(entry.getKey()).expand(0.02 + 0.06 * (1.0 - d)), (DrawStyle)DrawStyle.filled((int)ColorUtil.alpha(n, 0.4 * d))).ignoreOcclusion();
        }
    }

    private void Q() {
        boolean bl = this.Pk.contains(this.u);
        GizmoDrawing.box((Box)new Box(this.u).expand(0.012), (DrawStyle)DrawStyle.filledAndStroked((int)-854792, (float)2.5f, (int)ColorUtil.alpha(bl ? -1017711 : -13180806, 0.2))).ignoreOcclusion();
        if (this.W == null || this.W.equals((Object)this.u) || this.Pw || !MovementControl.physicalKeyDown(OrderDropper.mc.options.sneakKey)) {
            return;
        }
        boolean bl2 = !OrderMenus.area(OrderDropper.Z(this.W), OrderDropper.Z(this.u)).isEmpty();
        Box box2 = new Box(this.W).union(new Box(this.u)).expand(0.03);
        GizmoDrawing.box((Box)box2, (DrawStyle)DrawStyle.filledAndStroked((int)(bl2 ? -854792 : -1017711), (float)1.5f, (int)ColorUtil.alpha(bl2 ? -854792 : -1017711, 0.06))).ignoreOcclusion();
    }

    public static OrderDropper getInstance() {
        return c;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderSelection(MatrixStack matrixStack, RenderBatch renderBatch, Vec3d vec3d) {
        MinecraftClient minecraftClient = OrderDropper.getMc();
        if (minecraftClient == null || minecraftClient.world == null || minecraftClient.world != this.n || this.Pk.isEmpty()) {
            return;
        }
        long l = RenderProfiler.begin();
        try {
            this.H(this.isRuntimeActive());
            VertexConsumer vertexConsumer = ModelVisualRenderer.surface(renderBatch, this.q());
            MatrixStack.Entry entry2 = matrixStack.peek();
            double d = VisualClock.time();
            double d2 = d * 0.08 % 1.0;
            double d3 = 0.5 + 0.5 * Math.sin(d * 6.0);
            double d4 = (Double)this.PJ.getValue();
            for (int i = 0; i < this.i.size(); ++i) {
                double[] dArray = this.i.get(i);
                int n = this.Pm.get(i);
                double d5 = n == -11702 ? d4 * (0.7 + 0.3 * d3) : d4;
                for (int j = 0; j < 4; ++j) {
                    int n2 = j * 5;
                    ModelVisualRenderer.surfaceVertex(vertexConsumer, entry2, (float)(dArray[n2] - vec3d.x), (float)(dArray[n2 + 1] - vec3d.y), (float)(dArray[n2 + 2] - vec3d.z), (float)dArray[n2 + 3], (float)dArray[n2 + 4], (float)dArray[20], (float)dArray[21], (float)dArray[22], n, OrderDropper.z(n), d5, 0.6, 1.0, d2);
                }
            }
        }
        finally {
            RenderProfiler.end("Order Dropper selection", l);
        }
    }

    private ModelVisualRenderer.Material q() {
        return switch ((String)this.O.getValue()) {
            case "Glow" -> ModelVisualRenderer.Material.CHAMS_GLOW;
            case "Metallic" -> ModelVisualRenderer.Material.CHAMS_METALLIC;
            case "Marble" -> ModelVisualRenderer.Material.CHAMS_MARBLE;
            case "Glitter" -> ModelVisualRenderer.Material.CHAMS_GLITTER;
            case "Solid" -> ModelVisualRenderer.Material.CHAMS_SOLID;
            case "Ghost" -> ModelVisualRenderer.Material.CHAMS_GHOST;
            default -> ModelVisualRenderer.Material.CHAMS_CAMO;
        };
    }

    private void H(boolean bl) {
        long l = this.Pk.size();
        for (BlockPos object : this.Pk) {
            l = l * 31L + object.asLong() * 17L + (long)this.Z(object, bl);
        }
        if (l == this.P5) {
            return;
        }
        this.P5 = l;
        this.i.clear();
        this.Pm.clear();
        HashSet<BlockPos> hashSet = new HashSet<BlockPos>(this.Pk);
        for (BlockPos blockPos : this.Pk) {
            int n = this.Z(blockPos, bl);
            for (Direction direction : Direction.values()) {
                if (hashSet.contains(blockPos.method_10093(direction))) continue;
                Direction[] DirectionArray = Pl[direction.ordinal()];
                Direction direction2 = DirectionArray[0];
                Direction direction3 = DirectionArray[1];
                double d = hashSet.contains(blockPos.method_10093(direction2.getOpposite())) ? 0.0 : -0.012;
                double d2 = hashSet.contains(blockPos.method_10093(direction2)) ? 1.0 : 1.012;
                double d3 = hashSet.contains(blockPos.method_10093(direction3.getOpposite())) ? 0.0 : -0.012;
                double d4 = hashSet.contains(blockPos.method_10093(direction3)) ? 1.0 : 1.012;
                double[] dArray = new double[23];
                double[][] dArrayArray = new double[][]{{d, d3}, {d2, d3}, {d2, d4}, {d, d4}};
                for (int i = 0; i < 4; ++i) {
                    double d5 = dArrayArray[i][0];
                    double d6 = dArrayArray[i][1];
                    double d7 = OrderDropper.u(blockPos.getX(), direction.getOffsetX(), direction2.getOffsetX(), direction3.getOffsetX(), d5, d6);
                    double d8 = OrderDropper.u(blockPos.getY(), direction.getOffsetY(), direction2.getOffsetY(), direction3.getOffsetY(), d5, d6);
                    double d9 = OrderDropper.u(blockPos.getZ(), direction.getOffsetZ(), direction2.getOffsetZ(), direction3.getOffsetZ(), d5, d6);
                    dArray[i * 5] = d7;
                    dArray[i * 5 + 1] = d8;
                    dArray[i * 5 + 2] = d9;
                    dArray[i * 5 + 3] = (double)Math.floorMod(direction2.getAxis() == Direction.Axis.field_11048 ? blockPos.getX() : (direction2.getAxis() == Direction.Axis.field_11052 ? blockPos.getY() : blockPos.getZ()), 256) + d5;
                    dArray[i * 5 + 4] = (double)Math.floorMod(direction3.getAxis() == Direction.Axis.field_11048 ? blockPos.getX() : (direction3.getAxis() == Direction.Axis.field_11052 ? blockPos.getY() : blockPos.getZ()), 256) + d6;
                }
                dArray[20] = direction.getOffsetX();
                dArray[21] = direction.getOffsetY();
                dArray[22] = direction.getOffsetZ();
                this.i.add(dArray);
                this.Pm.add(n);
            }
        }
    }

    private static double u(int n, int n2, int n3, int n4, double d, double d2) {
        double d3 = n2 > 0 ? (double)(n + 1) + 0.012 : (n2 < 0 ? (double)n - 0.012 : (double)n);
        return d3 + (n3 != 0 ? d : 0.0) + (n4 != 0 ? d2 : 0.0);
    }

    private boolean D(BlockPos blockPos) {
        return blockPos != null && OrderDropper.mc.world.isChunkLoaded(blockPos) && OrderDropper.mc.world.getBlockState(blockPos).getBlock() instanceof ShulkerBoxBlock;
    }

    private static String j(ItemStack itemStack) {
        return Registries.ITEM.getId((Object)itemStack.getItem()).toString();
    }

    private void K(String string) {
        this.x = System.nanoTime();
        if (OrderDropper.mc.player != null) {
            OrderDropper.mc.player.sendMessage((Text)Text.literal((String)string), true);
        }
    }

    private void n(String string) {
        if (((Boolean)this.U.getValue()).booleanValue()) {
            this.U(string);
        }
    }

    private void U(String string) {
        if (this.isInGame()) {
            mc.getMessageHandler().onGameMessage((Text)Text.literal((String)("[Order Dropper] " + string)), false);
        }
    }

    static {
        o = OrderDropper.class.getResource("/blacklist-visuals-streamed.marker") != null;
        Pl = new Direction[6][];
        OrderDropper.Pl[Direction.field_11033.ordinal()] = new Direction[]{Direction.field_11034, Direction.field_11035};
        OrderDropper.Pl[Direction.field_11036.ordinal()] = new Direction[]{Direction.field_11035, Direction.field_11034};
        OrderDropper.Pl[Direction.field_11043.ordinal()] = new Direction[]{Direction.field_11036, Direction.field_11034};
        OrderDropper.Pl[Direction.field_11035.ordinal()] = new Direction[]{Direction.field_11034, Direction.field_11036};
        OrderDropper.Pl[Direction.field_11039.ordinal()] = new Direction[]{Direction.field_11035, Direction.field_11036};
        OrderDropper.Pl[Direction.field_11034.ordinal()] = new Direction[]{Direction.field_11036, Direction.field_11035};
    }

    private record Flash(long at, boolean added) {
    }
}

