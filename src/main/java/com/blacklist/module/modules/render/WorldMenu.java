/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.Window
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.input.MouseInput
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.Util
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.render.Camera
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.KeyCodes;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.HudEditorScreen;
import com.blacklist.gui.WorkspaceLayout;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GuiWarp;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import com.blacklist.render.UiOpacity;
import com.blacklist.render.WorldPanel;
import java.util.Locale;
import net.minecraft.client.util.Window;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.MouseInput;
import net.minecraft.entity.Entity;
import net.minecraft.util.Util;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.Camera;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class WorldMenu
extends Module {
    private static WorldMenu S;
    private final ModeSetting r = this.addSetting(new ModeSetting("Placement", "Pinned stays where you leave it and closes once you walk away; Follow moves along with you", "Pinned", "Pinned", "Follow"));
    private final NumberSetting N = this.addSetting(new NumberSetting("Close Distance", "A pinned menu closes once you are this many blocks from it", 15.0, 4.0, 48.0, 1.0));
    private final NumberSetting w = this.addSetting(new NumberSetting("Menu Height", "Share of your view the menu fills when it opens in front of you, in percent", 50.0, 30.0, 90.0, 1.0));
    private final NumberSetting g = this.addSetting(new NumberSetting("Panel Size", "Height of the menu panel in blocks", 1.5, 0.5, 4.0, 0.1));
    private static final double x = 0.5;
    private static final double F = 16.0;
    private static final long b = 50000000L;
    private static final long i = 250L;
    private static final int K = 76;
    private static final int O = 6;
    private static final int z = 9;
    private static final int P = 16;
    private static final int n = 9;
    private static final int Q = 16;
    private static final int Y = 22;
    private WorldPanel.Pose D;
    private Object t;
    private ClickGui v;
    private ClickGui p;
    private Vec3d f;
    private boolean C;
    private double R;
    private double H;
    private int j;
    private double J;
    private double G;
    private long T;
    private int l = -1;
    private Drag M;
    private final Animation k = new Animation(0.0);
    private final Animation h = new Animation(0.0);
    private double L = 1.0;
    private long A;

    public WorldMenu() {
        super("World Menu", "Opens the ClickGUI on a panel in the world so you can keep playing", Category.RENDER, -1);
        S = this;
    }

    public static WorldMenu getInstance() {
        return S;
    }

    @Override
    public String getDisplayName() {
        return "3D Click UI";
    }

    private boolean J() {
        MinecraftClient minecraftClient = WorldMenu.getMc();
        return this.isRuntimeActive() && minecraftClient.player != null && minecraftClient.world != null && minecraftClient.gameRenderer.getCamera().isReady();
    }

    private boolean u() {
        MinecraftClient minecraftClient = WorldMenu.getMc();
        return minecraftClient.currentScreen == null && minecraftClient.getOverlay() == null && minecraftClient.mouse.isCursorLocked();
    }

    private double A(ClickGui clickGui) {
        double[] dArray = clickGui.window();
        return (Double)this.g.getValue() / Math.max(1.0, dArray[3] - dArray[1]);
    }

    private GuiWarp.Plane c(ClickGui clickGui, WorldPanel.Pose pose) {
        Camera camera = WorldMenu.getMc().gameRenderer.getCamera();
        Vec3d vec3d = camera.getCameraPos();
        return WorldPanel.plane(pose, this.A(clickGui), (double)clickGui.width / 2.0, (double)clickGui.height / 2.0, vec3d.x, vec3d.y, vec3d.z, (Matrix4fc)RenderFrameContext.viewProjection(new Matrix4f()), clickGui.width, clickGui.height);
    }

    private static double X(ClickGui clickGui, GuiWarp.Plane plane) {
        double[] dArray = clickGui.window();
        double[] dArray2 = plane.bounds(dArray[0], dArray[1], dArray[2], dArray[3]);
        if (dArray2[0] == -10000.0) {
            return 0.0;
        }
        double d = RenderFrameContext.fov();
        double d2 = ((Integer)WorldMenu.getMc().options.getFov().getValue()).intValue();
        double d3 = d > 1.0 && d < 179.0 && d2 > 1.0 && d2 < 179.0 ? Math.tan(Math.toRadians(d) / 2.0) / Math.tan(Math.toRadians(d2) / 2.0) : 1.0;
        return (dArray2[3] - dArray2[1]) / (double)Math.max(1, clickGui.height) * d3;
    }

    private double X() {
        return this.r.is("Pinned") ? Math.clamp((Double)this.N.getValue() - 1.0, 0.5, 16.0) : 16.0;
    }

    public static boolean show(ClickGui clickGui) {
        WorldMenu worldMenu = S;
        return worldMenu != null && worldMenu.G(clickGui);
    }

    private boolean G(ClickGui clickGui) {
        if (!this.J()) {
            return false;
        }
        if (clickGui == this.v) {
            return true;
        }
        if (clickGui.parent() != null) {
            return false;
        }
        if (this.v != null) {
            this.V("a new window replaced it");
        }
        this.p = null;
        this.v = clickGui;
        this.G();
        Window window2 = WorldMenu.getMc().getWindow();
        clickGui.init(window2.getScaledWidth(), window2.getScaledHeight());
        this.A2(clickGui);
        return true;
    }

    private void A2(ClickGui clickGui) {
        Camera camera = WorldMenu.getMc().gameRenderer.getCamera();
        Vec3d vec3d = camera.getCameraPos();
        WorldPanel.Pose pose = WorldPanel.ahead(vec3d.x, vec3d.y, vec3d.z, camera.getYaw(), camera.getPitch(), 1.0);
        double d = WorldMenu.X(clickGui, this.c(clickGui, pose));
        double d2 = d > 0.0 ? Math.clamp(d / ((Double)this.w.getValue() / 100.0), 0.5, 16.0) : 2.0;
        this.D = WorldPanel.ahead(vec3d.x, vec3d.y, vec3d.z, camera.getYaw(), camera.getPitch(), d2);
        this.t = WorldMenu.getMc().world;
        this.f = vec3d;
        this.k.reset(1.0);
        this.L = 1.0;
        this.A = 0L;
        BlacklistLog.debug("GUI", "World Menu opened in the world, {} blocks ahead, yaw {}, pitch {}, {}", WorldMenu.H(d2), Math.round(this.D.yaw()), Math.round(this.D.pitch()), this.r.is("Pinned") ? "closes beyond " + ((Double)this.N.getValue()).intValue() + " blocks" : "following");
    }

    private double j() {
        if (this.D == null) {
            return 0.0;
        }
        Vec3d vec3d = WorldMenu.getMc().gameRenderer.getCamera().getCameraPos();
        return this.D.distance(vec3d.x, vec3d.y, vec3d.z);
    }

    private static String H(double d) {
        return String.format(Locale.ROOT, "%.2f", d);
    }

    public static boolean showing() {
        WorldMenu worldMenu = S;
        return worldMenu != null && worldMenu.v != null && worldMenu.J();
    }

    public static boolean closeOpen() {
        WorldMenu worldMenu = S;
        if (worldMenu == null || worldMenu.v == null || !worldMenu.J()) {
            return false;
        }
        BlacklistLog.debug("GUI", "World Menu closed with the menu key", new Object[0]);
        worldMenu.v.close();
        return true;
    }

    public static boolean closes(ClickGui clickGui) {
        WorldMenu worldMenu = S;
        return worldMenu != null && worldMenu.X(clickGui);
    }

    private boolean X(ClickGui clickGui) {
        if (clickGui == null || clickGui != this.v) {
            return false;
        }
        this.v = null;
        this.p = clickGui;
        this.G();
        clickGui.removed();
        BlacklistLog.debug("GUI", "World Menu closing {} blocks away", WorldMenu.H(this.j()));
        return true;
    }

    private void V(String string) {
        ClickGui clickGui = this.v;
        this.p = null;
        this.v = null;
        this.G();
        this.D = null;
        this.t = null;
        this.f = null;
        if (clickGui == null) {
            return;
        }
        BlacklistLog.debug("GUI", "World Menu removed its panel ({})", string);
        try {
            clickGui.removed();
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("GUI", "World Menu window cleanup failed after {}: {}", string, runtimeException.toString());
        }
    }

    private void G() {
        this.j = 0;
        this.M = null;
        this.C = false;
    }

    @Override
    public void onTick() {
        ClickGui clickGui = this.v;
        if (clickGui == null) {
            return;
        }
        if (!this.J() || this.t != WorldMenu.getMc().world) {
            this.V("left the level");
            return;
        }
        clickGui.tick();
        if (this.v != clickGui || !this.r.is("Pinned") || this.M != null) {
            return;
        }
        double d = this.j();
        if (d <= (Double)this.N.getValue()) {
            return;
        }
        BlacklistLog.debug("GUI", "World Menu closed: you are {} blocks from it, past Close Distance {}", WorldMenu.H(d), ((Double)this.N.getValue()).intValue());
        clickGui.close();
    }

    public static void extractPanel(DrawContext drawContext, float f) {
        WorldMenu worldMenu = S;
        if (worldMenu != null) {
            worldMenu.A(drawContext, f);
        }
    }

    private void A(DrawContext drawContext, float f) {
        double d;
        double[] dArray;
        ClickGui clickGui;
        this.C = false;
        ClickGui clickGui2 = clickGui = this.v != null ? this.v : this.p;
        if (clickGui == null) {
            return;
        }
        MinecraftClient minecraftClient = WorldMenu.getMc();
        if (!this.J() || this.D == null || this.t != minecraftClient.world) {
            this.V(this.J() ? "left the level" : "unavailable");
            return;
        }
        if (clickGui == this.p && clickGui.closed()) {
            this.p = null;
            return;
        }
        if (clickGui.width != drawContext.getScaledWindowWidth() || clickGui.height != drawContext.getScaledWindowHeight()) {
            if (clickGui != this.v) {
                this.p = null;
                return;
            }
            clickGui.init(drawContext.getScaledWindowWidth(), drawContext.getScaledWindowHeight());
            BlacklistLog.debug("GUI", "World Menu window laid out again at {}x{}", clickGui.width, clickGui.height);
        }
        if (minecraftClient.options.hudHidden || minecraftClient.currentScreen instanceof HudEditorScreen) {
            return;
        }
        Vec3d vec3d = minecraftClient.gameRenderer.getCamera().getCameraPos();
        if (this.r.is("Follow") && this.f != null && this.M == null) {
            this.D = new WorldPanel.Pose(this.D.x() + vec3d.x - this.f.x, this.D.y() + vec3d.y - this.f.y, this.D.z() + vec3d.z - this.f.z, this.D.yaw(), this.D.pitch());
        }
        this.f = vec3d;
        if (this.M != null) {
            this.N(clickGui);
        }
        if (!this.D.faces(vec3d.x, vec3d.y, vec3d.z)) {
            this.k.reset(0.0);
            return;
        }
        GuiWarp.Plane plane = this.c(clickGui, this.D);
        double[] dArray2 = plane.bounds(0.0, 0.0, clickGui.width, Math.max((double)clickGui.height, (dArray = clickGui.window())[3] + 24.0));
        if (dArray2[2] < 0.0 || dArray2[3] < 0.0 || dArray2[0] > (double)clickGui.width || dArray2[1] > (double)clickGui.height) {
            this.k.reset(0.0);
            return;
        }
        long l = System.nanoTime();
        if (l - this.A >= 50000000L) {
            this.A = l;
            this.L = this.F(clickGui, vec3d);
        }
        if ((d = this.k.to(this.L, 160)) < 0.01) {
            return;
        }
        double[] dArray3 = plane.inverse((double)clickGui.width / 2.0, (double)clickGui.height / 2.0);
        boolean bl = clickGui == this.v && dArray3[0] != -10000.0;
        boolean bl2 = this.C = bl && d > 0.5 && this.u() && clickGui.covers(dArray3[0], dArray3[1]) && !this.F(clickGui, dArray3, vec3d);
        if (this.C) {
            this.R = dArray3[0];
            this.H = dArray3[1];
        }
        if (bl && this.j != 0 && this.M == null && (dArray3[0] != this.J || dArray3[1] != this.G)) {
            MouseInput mouseInput = new MouseInput(Integer.numberOfTrailingZeros(this.j), 0);
            clickGui.mouseDragged(new Click(dArray3[0], dArray3[1], mouseInput), dArray3[0] - this.J, dArray3[1] - this.G);
            this.J = dArray3[0];
            this.G = dArray3[1];
        }
        boolean bl3 = this.C || bl && this.j != 0;
        int n = bl3 ? (int)Math.floor(dArray3[0]) : -10000;
        int n2 = bl3 ? (int)Math.floor(dArray3[1]) : -10000;
        drawContext.createNewRootLayer();
        GuiWarp.extract(drawContext, plane, false, () -> {
            drawContext.createNewRootLayer();
            try (UiOpacity uiOpacity = UiOpacity.push(d);){
                clickGui.render(drawContext, n, n2, f);
            }
        });
        drawContext.createNewRootLayer();
    }

    private boolean F(ClickGui clickGui, double[] dArray, Vec3d vec3d) {
        HitResult hitResult = WorldMenu.getMc().crosshairTarget;
        if (hitResult == null || hitResult.getType() == HitResult.Type.field_1333) {
            return false;
        }
        double d = this.A(clickGui);
        double[] dArray2 = this.D.point((dArray[0] - (double)clickGui.width / 2.0) * d, ((double)clickGui.height / 2.0 - dArray[1]) * d);
        return hitResult.getPos().distanceTo(vec3d) < new Vec3d(dArray2[0], dArray2[1], dArray2[2]).distanceTo(vec3d);
    }

    private void N(ClickGui clickGui) {
        Camera camera = WorldMenu.getMc().gameRenderer.getCamera();
        double[] dArray = WorldPanel.ray((Matrix4fc)RenderFrameContext.viewProjection(new Matrix4f()), (double)clickGui.width / 2.0, (double)clickGui.height / 2.0, clickGui.width, clickGui.height);
        if (dArray == null) {
            return;
        }
        Vec3d vec3d = camera.getCameraPos();
        this.D = WorldPanel.dragged(vec3d.x, vec3d.y, vec3d.z, dArray, this.M.distance(), this.M.right(), this.M.up());
    }

    private double F(ClickGui clickGui, Vec3d vec3d) {
        MinecraftClient minecraftClient = WorldMenu.getMc();
        double[] dArray = clickGui.window();
        double d = this.A(clickGui);
        double d2 = (double)clickGui.width / 2.0;
        double d3 = (double)clickGui.height / 2.0;
        double d4 = (dArray[0] + dArray[2]) / 2.0;
        double d5 = (dArray[1] + dArray[3]) / 2.0;
        double d6 = (dArray[2] - dArray[0]) * 0.4;
        double d7 = (dArray[3] - dArray[1]) * 0.4;
        double[][] dArrayArray = new double[][]{{d4, d5}, {d4 - d6, d5 - d7}, {d4 + d6, d5 - d7}, {d4 - d6, d5 + d7}, {d4 + d6, d5 + d7}};
        int n = 0;
        for (double[] dArray2 : dArrayArray) {
            double[] dArray3 = this.D.point((dArray2[0] - d2) * d, (d3 - dArray2[1]) * d);
            Vec3d vec3d2 = new Vec3d(dArray3[0], dArray3[1], dArray3[2]);
            BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.field_23142, RaycastContext.FluidHandling.field_1348, (Entity)minecraftClient.player));
            if (blockHitResult.getType() != HitResult.Type.field_1333 && !(blockHitResult.getPos().distanceTo(vec3d) >= vec3d2.distanceTo(vec3d) - 0.05)) continue;
            ++n;
        }
        return (double)n / (double)dArrayArray.length;
    }

    public static boolean button(MouseInput mouseInput, int n) {
        WorldMenu worldMenu = S;
        return worldMenu != null && worldMenu.P(mouseInput, n);
    }

    private boolean P(MouseInput mouseInput, int n) {
        ClickGui clickGui = this.v;
        int n2 = 1 << Math.clamp((long)KeyCodes.button(mouseInput), 0, 30);
        if (n == 0) {
            if ((this.j & n2) == 0) {
                return false;
            }
            this.j &= ~n2;
            if (KeyCodes.button(mouseInput) == 0) {
                this.g();
            }
            if (clickGui != null) {
                clickGui.mouseReleased(new Click(this.J, this.G, mouseInput));
            }
            return WorldMenu.getMc().currentScreen == null;
        }
        if (n != 1 || clickGui == null || !this.J() || !this.u()) {
            return false;
        }
        if (!this.C) {
            if (clickGui.typing()) {
                clickGui.blurTyping();
                BlacklistLog.debug("GUI", "World Menu typing ended by a click in the world", new Object[0]);
            }
            return false;
        }
        long l = Util.getMeasuringTimeMs();
        boolean bl = KeyCodes.button(mouseInput) == this.l && l - this.T < 250L;
        this.T = l;
        this.l = KeyCodes.button(mouseInput);
        this.j |= n2;
        this.J = this.R;
        this.G = this.H;
        clickGui.mouseClicked(new Click(this.R, this.H, mouseInput), bl);
        return true;
    }

    public static boolean pointed() {
        WorldMenu worldMenu = S;
        return worldMenu != null && worldMenu.v != null && (worldMenu.C || worldMenu.j != 0) && worldMenu.u();
    }

    public static boolean scroll(double d) {
        WorldMenu worldMenu = S;
        return worldMenu != null && worldMenu.S(d);
    }

    private boolean S(double d) {
        ClickGui clickGui = this.v;
        if (clickGui == null || !this.J() || !this.u()) {
            return false;
        }
        if (this.M != null) {
            this.M = new Drag(Math.clamp(this.M.distance() * Math.pow(1.12, d), 0.5, this.X()), this.M.right(), this.M.up());
            return true;
        }
        if (!this.C) {
            return false;
        }
        clickGui.mouseScrolled(this.R, this.H, 0.0, d);
        return true;
    }

    private boolean W(ClickGui clickGui) {
        return clickGui != null && clickGui == this.v && this.J() && this.u() && clickGui.typing();
    }

    public static boolean typing() {
        WorldMenu worldMenu = S;
        return worldMenu != null && worldMenu.W(worldMenu.v);
    }

    public static boolean key(int n, KeyInput keyInput) {
        WorldMenu worldMenu = S;
        if (worldMenu == null || n == 0 || !worldMenu.W(worldMenu.v)) {
            return false;
        }
        if (KeyCodes.key(keyInput) == 256) {
            worldMenu.v.endTyping();
            BlacklistLog.debug("GUI", "World Menu typing ended with Escape", new Object[0]);
        } else {
            worldMenu.v.keyPressed(keyInput);
        }
        return true;
    }

    public static boolean character(CharInput charInput) {
        WorldMenu worldMenu = S;
        if (worldMenu == null || !worldMenu.W(worldMenu.v)) {
            return false;
        }
        worldMenu.v.charTyped(charInput);
        return true;
    }

    public static boolean presents(ClickGui clickGui) {
        WorldMenu worldMenu = S;
        return worldMenu != null && clickGui != null && (clickGui == worldMenu.v || clickGui == worldMenu.p) && worldMenu.J();
    }

    private static int[] w(WorkspaceLayout workspaceLayout) {
        return new int[]{workspaceLayout.left() + (workspaceLayout.width() - 76) / 2, workspaceLayout.top() + workspaceLayout.height() + 9, 76, 6};
    }

    private static boolean r(WorkspaceLayout workspaceLayout, double d, double d2) {
        int[] nArray = WorldMenu.w(workspaceLayout);
        return d >= (double)(nArray[0] - 16) && d < (double)(nArray[0] + nArray[2] + 16) && d2 >= (double)(nArray[1] - 9) && d2 < (double)(nArray[1] + nArray[3] + 9);
    }

    private static int[] O(WorkspaceLayout workspaceLayout) {
        int[] nArray = WorldMenu.w(workspaceLayout);
        return new int[]{nArray[0] + nArray[2] + 22, nArray[1] + nArray[3] / 2 - 8, 16, 16};
    }

    private static boolean l(WorkspaceLayout workspaceLayout, double d, double d2) {
        int[] nArray = WorldMenu.O(workspaceLayout);
        return d >= (double)(nArray[0] - 4) && d < (double)(nArray[0] + nArray[2] + 4) && d2 >= (double)(nArray[1] - 4) && d2 < (double)(nArray[1] + nArray[3] + 4);
    }

    public static boolean controls(WorkspaceLayout workspaceLayout, double d, double d2) {
        return WorldMenu.r(workspaceLayout, d, d2) || WorldMenu.l(workspaceLayout, d, d2);
    }

    public static void extractBar(DrawContext drawContext, ClickGui clickGui, WorkspaceLayout workspaceLayout, int n, int n2) {
        WorldMenu worldMenu = S;
        if (worldMenu != null && WorldMenu.presents(clickGui)) {
            worldMenu.V(drawContext, clickGui, workspaceLayout, n, n2);
        }
    }

    private void V(DrawContext drawContext, ClickGui clickGui, WorkspaceLayout workspaceLayout, int n, int n2) {
        boolean bl = clickGui == this.v;
        boolean bl2 = bl && this.M != null;
        boolean bl3 = bl2 || bl && WorldMenu.r(workspaceLayout, n, n2);
        double d = this.h.to(bl3 ? 1.0 : 0.0, 180);
        int[] nArray = WorldMenu.w(workspaceLayout);
        int n3 = nArray[2] + (int)Math.round(18.0 * d);
        int n4 = nArray[0] - (n3 - nArray[2]) / 2;
        int n5 = bl2 ? Theme.focusAccent(n4, Theme.SOLID) : ColorUtil.alpha(Theme.TEXT, 0.34 + 0.42 * d);
        Render2D.rounded(drawContext, n4, nArray[1], n3, nArray[3], nArray[3] / 2, n5);
        int[] nArray2 = WorldMenu.O(workspaceLayout);
        boolean bl4 = bl && this.M == null && WorldMenu.l(workspaceLayout, n, n2);
        Render2D.rounded(drawContext, nArray2[0], nArray2[1], nArray2[2], nArray2[3], nArray2[2] / 2, bl4 ? -1750963 : ColorUtil.alpha(Theme.TEXT, 0.16));
        UiIcons.draw(drawContext, UiIcons.named("x"), nArray2[0] + 3, nArray2[1] + 3, nArray2[2] - 6, bl4 ? -1 : ColorUtil.alpha(Theme.TEXT, 0.8));
    }

    public static boolean grab(ClickGui clickGui, double d, double d2, int n, WorkspaceLayout workspaceLayout) {
        WorldMenu worldMenu = S;
        return worldMenu != null && worldMenu.l(clickGui, d, d2, n, workspaceLayout);
    }

    private boolean l(ClickGui clickGui, double d, double d2, int n, WorkspaceLayout workspaceLayout) {
        if (n != 0 || clickGui != this.v || !this.J()) {
            return false;
        }
        if (WorldMenu.l(workspaceLayout, d, d2)) {
            BlacklistLog.debug("GUI", "World Menu closed with its X", new Object[0]);
            clickGui.close();
            return true;
        }
        if (!WorldMenu.r(workspaceLayout, d, d2) || !this.C) {
            return false;
        }
        double d3 = this.A(clickGui);
        double d4 = (this.R - (double)clickGui.width / 2.0) * d3;
        double d5 = ((double)clickGui.height / 2.0 - this.H) * d3;
        double[] dArray = this.D.point(d4, d5);
        Vec3d vec3d = WorldMenu.getMc().gameRenderer.getCamera().getCameraPos();
        double d6 = new Vec3d(dArray[0], dArray[1], dArray[2]).distanceTo(vec3d);
        this.M = new Drag(Math.clamp(d6, 0.5, this.X()), d4, d5);
        BlacklistLog.debug("GUI", "World Menu grabbed {} blocks away", WorldMenu.H(d6));
        return true;
    }

    private void g() {
        if (this.M == null) {
            return;
        }
        this.M = null;
        BlacklistLog.debug("GUI", "World Menu set down {} blocks away, yaw {}, pitch {}", WorldMenu.H(this.j()), this.D == null ? 0L : Math.round(this.D.yaw()), this.D == null ? 0L : Math.round(this.D.pitch()));
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("GUI", "World Menu active: placement={}, close distance={}, height={}%, size={}", this.r.getValue(), ((Double)this.N.getValue()).intValue(), ((Double)this.w.getValue()).intValue(), this.g.getValue());
    }

    @Override
    public void onDisable() {
        this.V("turned off");
        this.k.reset(0.0);
    }

    private record Drag(double distance, double right, double up) {
    }
}

