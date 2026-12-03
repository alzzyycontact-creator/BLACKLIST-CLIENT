/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.AddressMode
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.AbstractTexture
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.text.StyleSpriteSource
 *  net.minecraft.text.StyleSpriteSource$Font
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.input.MouseInput
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.text.Style
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.font.TextRenderer
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.render.Camera
 *  net.minecraft.text.OrderedText
 *  org.joml.Matrix3x2fStack
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.lwjgl.system.MemoryUtil
 */
package com.blacklist.module.modules.player;

import com.blacklist.control.KeyCodes;
import com.blacklist.gui.HudEditorScreen;
import com.blacklist.gui.WorldInput;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.Animation;
import com.blacklist.render.FontManager;
import com.blacklist.render.GuiWarp;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.UiOpacity;
import com.blacklist.render.WorldPanel;
import com.blacklist.terminal.ConsoleGlyphs;
import com.blacklist.terminal.TerminalCanvas;
import com.blacklist.terminal.TerminalLine;
import com.blacklist.terminal.TerminalSession;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.TextureFormat;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.MouseInput;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.text.OrderedText;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryUtil;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class LinuxTerminal
extends Module
implements WorldInput.Panel {
    private static final long h = 50000000L;
    private static final long k = 530L;
    private static final int S = 312;
    private static final int O = 252;
    private static final int x = -12959925;
    private static final Identifier d = Identifier.of((String)"blacklist-client", (String)"dynamic/linux_terminal");
    private static final Identifier Y = Identifier.of((String)"minecraft", (String)"font/unifont.zip");
    private static final Style p = Style.EMPTY.withFont((StyleSpriteSource)new StyleSpriteSource.Font(Identifier.of((String)"minecraft", (String)"uniform")));
    private final NumberSetting K = this.addSetting(new NumberSetting("Distance", "How far in front of you the terminal opens, in blocks", 1.6, 1.0, 4.0, 0.1));
    private final NumberSetting P = this.addSetting(new NumberSetting("Panel Size", "Height of the terminal in blocks", 1.1, 0.5, 3.0, 0.1));
    private final StringSetting B = this.addSetting(new StringSetting("User", "Name in the prompt and in fastfetch", "blacklist").placeholder("blacklist"));
    private final StringSetting M = this.addSetting(new StringSetting("Hostname", "Machine name in the prompt and in fastfetch", "blacklist").placeholder("blacklist"));
    private final ColorSetting F = this.addSetting(new ColorSetting("Accent", "Logo, prompt and border color", -15232047));
    private final TerminalSession b = new TerminalSession();
    private final Animation C = new Animation(0.0);
    private WorldPanel.Pose c;
    private Object Q;
    private boolean A;
    private boolean f;
    private int t;
    private double r = 1.0;
    private long n;
    private ConsoleGlyphs G;
    private int l = -1;
    private TerminalCanvas i;
    private PanelTexture m;
    private Object s;
    private int j;
    private boolean U;
    private boolean w;

    public LinuxTerminal() {
        super("Blacklist Linux Terminal", "Opens a fake Arch Linux terminal floating in front of you. Type fastfetch and press Enter. Escape lets you walk around it, click it to type again", Category.PLAYER, -1);
        WorldInput.register(this);
    }

    @Override
    public String getStatus() {
        return this.c == null ? "Closed" : (this.A ? "Typing" : "Click it to type");
    }

    @Override
    public void onEnable() {
        this.b.reset();
        this.A = true;
        this.t = 0;
        this.w = false;
        this.O();
        BlacklistLog.info("Terminal", "Blacklist Linux Terminal opened {}", this.c == null ? "once the camera is ready" : "in front of you");
    }

    @Override
    public void onDisable() {
        this.c = null;
        this.Q = null;
        this.f = false;
        this.A = false;
        this.t = 0;
        this.C.reset(0.0);
        this.T2();
        BlacklistLog.info("Terminal", "Blacklist Linux Terminal closed", new Object[0]);
    }

    private void T2() {
        if (this.m != null) {
            try {
                LinuxTerminal.getMc().getTextureManager().destroyTexture(d);
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.warn("Terminal", "Terminal texture cleanup failed: {}", runtimeException.toString());
            }
            this.m = null;
        }
        this.i = null;
        this.s = null;
    }

    private boolean D() {
        MinecraftClient minecraftClient = LinuxTerminal.getMc();
        return this.isRuntimeActive() && minecraftClient.player != null && minecraftClient.world != null && minecraftClient.gameRenderer.getCamera().isReady();
    }

    private boolean T() {
        MinecraftClient minecraftClient = LinuxTerminal.getMc();
        return minecraftClient.currentScreen == null && minecraftClient.getOverlay() == null && minecraftClient.mouse.isCursorLocked();
    }

    private void O() {
        if (!this.D()) {
            this.c = null;
            return;
        }
        Camera camera2 = LinuxTerminal.getMc().gameRenderer.getCamera();
        Vec3d vec3d = camera2.getCameraPos();
        this.c = WorldPanel.ahead(vec3d.x, vec3d.y, vec3d.z, camera2.getYaw(), camera2.getPitch(), (Double)this.K.getValue());
        this.Q = LinuxTerminal.getMc().world;
        this.C.reset(0.0);
        this.r = 1.0;
        this.n = 0L;
        BlacklistLog.debug("Terminal", "Terminal placed {} blocks ahead, yaw {}, pitch {}", this.K.getValue(), Math.round(this.c.yaw()), Math.round(this.c.pitch()));
    }

    @Override
    public String inputName() {
        return "Blacklist Linux Terminal";
    }

    @Override
    public boolean typing() {
        return this.A && this.c != null && this.D() && this.Q == LinuxTerminal.getMc().world && this.T();
    }

    @Override
    public boolean key(int n, KeyInput keyInput) {
        if (n == 0 || !this.typing()) {
            return false;
        }
        int n2 = KeyCodes.key(keyInput);
        if (keyInput.hasCtrl()) {
            switch (n2) {
                case 67: {
                    this.b.cancel();
                    break;
                }
                case 76: {
                    this.b.clearScreen();
                    break;
                }
                case 85: {
                    this.b.clearLine();
                    break;
                }
                case 65: {
                    this.b.home();
                    break;
                }
                case 69: {
                    this.b.end();
                    break;
                }
                case 86: {
                    this.U();
                    break;
                }
            }
            return true;
        }
        switch (n2) {
            case 256: {
                this.A = false;
                BlacklistLog.debug("Terminal", "Terminal typing ended with Escape; the panel stays", new Object[0]);
                break;
            }
            case 257: 
            case 335: {
                this.b.enter();
                break;
            }
            case 259: {
                this.b.backspace();
                break;
            }
            case 261: {
                this.b.delete();
                break;
            }
            case 263: {
                this.b.left();
                break;
            }
            case 262: {
                this.b.right();
                break;
            }
            case 268: {
                this.b.home();
                break;
            }
            case 269: {
                this.b.end();
                break;
            }
            case 265: {
                this.b.recall();
                break;
            }
            default: {
                if (n != 1 || n2 != this.getKeyBind() || n2 < 256) break;
                BlacklistLog.debug("Terminal", "Terminal closed with its bind while typing", new Object[0]);
                this.disable();
            }
        }
        return true;
    }

    private void U() {
        String string = LinuxTerminal.getMc().keyboard.getClipboard();
        if (string == null || string.isEmpty()) {
            return;
        }
        int n = string.indexOf(10);
        this.b.type(LinuxTerminal.C(n < 0 ? string : string.substring(0, n)));
    }

    private static String C(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        string.chars().filter(n -> n >= 32 && n < 127).forEach(n -> stringBuilder.append((char)n));
        return stringBuilder.toString();
    }

    @Override
    public boolean character(CharInput charInput) {
        if (!this.typing()) {
            return false;
        }
        int n = charInput.comp_4793();
        if (n >= 32 && n < 127) {
            this.b.type(Character.toString(n));
        }
        return true;
    }

    @Override
    public boolean button(MouseInput mouseInput, int n) {
        int n2 = 1 << Math.clamp((long)KeyCodes.button(mouseInput), 0, 30);
        if (n == 0) {
            if ((this.t & n2) == 0) {
                return false;
            }
            this.t &= ~n2;
            return true;
        }
        if (n != 1 || this.c == null || !this.D() || !this.T()) {
            return false;
        }
        if (this.f) {
            if (!this.A) {
                BlacklistLog.debug("Terminal", "Terminal typing resumed with a click on the panel", new Object[0]);
            }
            this.A = true;
            this.t |= n2;
            return true;
        }
        if (this.A) {
            this.A = false;
            BlacklistLog.debug("Terminal", "Terminal typing ended by a click in the world", new Object[0]);
        }
        return false;
    }

    @Override
    public boolean pointed() {
        return this.c != null && (this.f || this.t != 0) && this.T();
    }

    @Override
    public void extract(DrawContext drawContext, float f) {
        double d;
        this.f = false;
        if (!this.isRuntimeActive()) {
            return;
        }
        MinecraftClient minecraftClient = LinuxTerminal.getMc();
        if (!this.D()) {
            return;
        }
        if (this.c == null || this.Q != minecraftClient.world) {
            this.O();
        }
        if (this.c == null) {
            return;
        }
        if (minecraftClient.options.hudHidden || minecraftClient.currentScreen instanceof HudEditorScreen) {
            return;
        }
        this.b.identity((String)this.B.getValue(), (String)this.M.getValue());
        Camera camera2 = minecraftClient.gameRenderer.getCamera();
        Vec3d vec3d = camera2.getCameraPos();
        if (!this.c.faces(vec3d.x, vec3d.y, vec3d.z)) {
            this.C.reset(0.0);
            return;
        }
        int n = drawContext.getScaledWindowWidth();
        int n2 = drawContext.getScaledWindowHeight();
        double d2 = Math.min(1.0, Math.min((double)n * 0.9 / 312.0, (double)n2 * 0.9 / 252.0));
        double d3 = (Double)this.P.getValue() / (252.0 * d2);
        double d4 = (double)n / 2.0 - 312.0 * d2 / 2.0;
        double d5 = (double)n2 / 2.0 - 252.0 * d2 / 2.0;
        GuiWarp.Plane plane = WorldPanel.plane(this.c, d3, (double)n / 2.0, (double)n2 / 2.0, vec3d.x, vec3d.y, vec3d.z, (Matrix4fc)RenderFrameContext.viewProjection(new Matrix4f()), n, n2);
        double[] dArray = plane.bounds(d4, d5, d4 + 312.0 * d2, d5 + 252.0 * d2);
        if (dArray[2] < 0.0 || dArray[3] < 0.0 || dArray[0] > (double)n || dArray[1] > (double)n2) {
            this.C.reset(0.0);
            return;
        }
        long l = System.nanoTime();
        if (l - this.n >= 50000000L) {
            this.n = l;
            this.r = this.P(vec3d, 312.0 * d2 * d3 / 2.0, 252.0 * d2 * d3 / 2.0);
        }
        if ((d = this.C.to(this.r, 160)) < 0.01) {
            return;
        }
        double[] dArray2 = plane.inverse((double)n / 2.0, (double)n2 / 2.0);
        this.f = dArray2[0] != -10000.0 && d > 0.5 && this.T() && dArray2[0] >= d4 && dArray2[0] < d4 + 312.0 * d2 && dArray2[1] >= d5 && dArray2[1] < d5 + 252.0 * d2 && !this.Y(vec3d, (dArray2[0] - (double)n / 2.0) * d3, ((double)n2 / 2.0 - dArray2[1]) * d3);
        boolean bl = this.j();
        drawContext.createNewRootLayer();
        GuiWarp.extract(drawContext, plane, false, () -> {
            drawContext.createNewRootLayer();
            try (UiOpacity uiOpacity = UiOpacity.push(d);){
                Matrix3x2fStack matrix3x2fStack = drawContext.getMatrices();
                matrix3x2fStack.pushMatrix();
                try {
                    matrix3x2fStack.translate((float)d4, (float)d5).scale((float)d2);
                    if (bl) {
                        this.v(drawContext);
                    } else {
                        this.H(drawContext, minecraftClient.textRenderer);
                    }
                }
                finally {
                    matrix3x2fStack.popMatrix();
                }
            }
        });
        drawContext.createNewRootLayer();
    }

    private double P(Vec3d vec3d, double d, double d2) {
        MinecraftClient minecraftClient = LinuxTerminal.getMc();
        double[][] dArrayArray = new double[][]{{0.0, 0.0}, {-0.8, -0.8}, {0.8, -0.8}, {-0.8, 0.8}, {0.8, 0.8}};
        int n = 0;
        for (double[] dArray : dArrayArray) {
            double[] dArray2 = this.c.point(dArray[0] * d, dArray[1] * d2);
            Vec3d vec3d2 = new Vec3d(dArray2[0], dArray2[1], dArray2[2]);
            BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.field_23142, RaycastContext.FluidHandling.field_1348, (Entity)minecraftClient.player));
            if (blockHitResult.getType() != HitResult.Type.field_1333 && !(blockHitResult.getPos().distanceTo(vec3d) >= vec3d2.distanceTo(vec3d) - 0.05)) continue;
            ++n;
        }
        return (double)n / (double)dArrayArray.length;
    }

    private boolean Y(Vec3d vec3d, double d, double d2) {
        HitResult hitResult = LinuxTerminal.getMc().crosshairTarget;
        if (hitResult == null || hitResult.getType() == HitResult.Type.field_1333) {
            return false;
        }
        double[] dArray = this.c.point(d, d2);
        return hitResult.getPos().distanceTo(vec3d) < new Vec3d(dArray[0], dArray[1], dArray[2]).distanceTo(vec3d);
    }

    private int R() {
        return (Integer)this.F.getValue() | 0xFF000000;
    }

    private String A() {
        return this.b.user() + "@" + this.b.host() + ": ~";
    }

    private ConsoleGlyphs OPlan() {
        int n = FontManager.layoutGeneration();
        if (n == this.l) {
            return this.G;
        }
        this.l = n;
        this.G = null;
        this.s = null;
        long l = System.nanoTime();
        try (InputStream inputStream = LinuxTerminal.getMc().getResourceManager().open(Y);){
            this.G = ConsoleGlyphs.fromZip(inputStream);
            BlacklistLog.debug("Terminal", "Terminal read Unifont ASCII bitmaps in {} ms", (System.nanoTime() - l) / 1000000L);
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.warn("Terminal", "Terminal could not read {} ({}); drawing with the uniform font instead, which looks rough from afar", Y, exception.toString());
        }
        return this.G;
    }

    private boolean j() {
        if (this.w) {
            return false;
        }
        ConsoleGlyphs consoleGlyphs = this.OPlan();
        if (consoleGlyphs == null) {
            return false;
        }
        TerminalSession.Frame frame = this.b.frame();
        int n = this.R();
        if (this.m != null && frame == this.s && n == this.j && this.A == this.U) {
            return true;
        }
        long l = System.nanoTime();
        try {
            if (this.i == null) {
                this.i = new TerminalCanvas();
            }
            this.i.paint(frame, this.A(), this.A ? null : "click to type", n, consoleGlyphs);
            if (this.m == null) {
                this.m = new PanelTexture(this.i);
                LinuxTerminal.getMc().getTextureManager().registerTexture(d, (AbstractTexture)this.m);
                BlacklistLog.debug("Terminal", "Terminal texture {}x{} with {} mip levels", 1248, 1008, this.i.levelCount());
            }
            this.m.upload(this.i);
        }
        catch (RuntimeException runtimeException) {
            this.w = true;
            this.T2();
            BlacklistLog.error("Terminal", "Terminal texture failed; drawing with the uniform font until it is reopened", runtimeException);
            return false;
        }
        this.s = frame;
        this.j = n;
        this.U = this.A;
        long l2 = (System.nanoTime() - l) / 1000L;
        if (l2 > 16000L) {
            BlacklistLog.debug("Terminal", "Terminal repaint took {} ms", l2 / 1000L);
        }
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void v(DrawContext drawContext) {
        boolean bl;
        Render2D.rounded(drawContext, -1.0f, -1.0f, 314.0f, 254.0f, 6.0f, this.A ? this.R() : -12959925);
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, d, 0, 0, 0.0f, 0.0f, 312, 252, 1248, 1008, 1248, 1008, UiOpacity.color(-1));
        TerminalSession.Frame frame = this.b.frame();
        int n = frame.cursorRow();
        int n2 = frame.cursorColumn();
        if (n < 0 || n >= frame.rows().size()) {
            return;
        }
        boolean bl2 = bl = System.currentTimeMillis() / 530L % 2L == 0L;
        if (this.A && !bl) {
            return;
        }
        Matrix3x2fStack matrix3x2fStack = drawContext.getMatrices();
        matrix3x2fStack.pushMatrix();
        try {
            char c;
            matrix3x2fStack.scale(0.25f);
            int n3 = 2;
            int n4 = TerminalCanvas.cellX(n2);
            int n5 = TerminalCanvas.rowTop(n);
            int n6 = 8 * n3;
            int n7 = 18 * n3;
            if (!this.A) {
                Render2D.rect(drawContext, n4, n5, n6, n3, -8616812);
                Render2D.rect(drawContext, n4, n5 + n7 - n3, n6, n3, -8616812);
                Render2D.rect(drawContext, n4, n5, n3, n7, -8616812);
                Render2D.rect(drawContext, n4 + n6 - n3, n5, n3, n7, -8616812);
                return;
            }
            Render2D.rect(drawContext, n4, n5, n6, n7, -2893858);
            TerminalLine terminalLine = frame.rows().get(n);
            char c2 = c = n2 < terminalLine.length() ? (char)terminalLine.charAt(n2) : (char)' ';
            if (c == ' ' || !this.G.has(c)) {
                return;
            }
            for (int i = 0; i < 16; ++i) {
                for (int j = 0; j < 8; ++j) {
                    if (!this.G.pixel(c, j, i)) continue;
                    Render2D.rect(drawContext, n4 + j * n3, n5 + n3 + i * n3, n3, n3, -15855338);
                }
            }
        }
        finally {
            matrix3x2fStack.popMatrix();
        }
    }

    private void H(DrawContext drawContext, TextRenderer textRenderer) {
        Render2D.rounded(drawContext, -1.0f, -1.0f, 314.0f, 254.0f, 6.0f, this.A ? this.R() : -12959925);
        Render2D.rounded(drawContext, 0.0f, 0.0f, 312.0f, 252.0f, 5.0f, -15855338);
        TerminalSession.Frame frame = this.b.frame();
        int n = 4;
        int n2 = 16 / n;
        for (int i = 0; i < frame.rows().size(); ++i) {
            TerminalLine terminalLine = frame.rows().get(i);
            int n3 = (TerminalCanvas.rowTop(i) + 2) / n;
            for (int j = 0; j < terminalLine.length(); ++j) {
                char c;
                int n4 = TerminalCanvas.cellX(j) / n;
                if (terminalLine.bg(j) >>> 24 != 0) {
                    Render2D.rect(drawContext, n4, n3, n2, 36 / n, terminalLine.bg(j));
                }
                if ((c = terminalLine.charAt(j)) == ' ') continue;
                int n5 = terminalLine.fg(j) == 1 ? this.R() : terminalLine.fg(j);
                OrderedText orderedText = OrderedText.styledForwardsVisitedString((String)String.valueOf(c), (Style)p);
                drawContext.drawText(textRenderer, orderedText, n4 + (n2 - textRenderer.getWidth(orderedText)) / 2, n3, UiOpacity.color(n5), false);
            }
        }
    }

    private static final class PanelTexture
    extends AbstractTexture {
        private final NativeImage[] n;

        PanelTexture(TerminalCanvas terminalCanvas) {
            GpuDevice gpuDevice = RenderSystem.getDevice();
            int n = terminalCanvas.levelCount();
            this.glTexture = gpuDevice.createTexture(() -> "Blacklist terminal", 5, TextureFormat.RGBA8, 1248, 1008, 1, n);
            this.glTextureView = gpuDevice.createTextureView(this.glTexture);
            this.sampler = RenderSystem.getSamplerCache().get(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, true);
            this.n = new NativeImage[n];
            try {
                for (int i = 0; i < n; ++i) {
                    this.n[i] = new NativeImage(terminalCanvas.width(i), terminalCanvas.height(i), false);
                }
            }
            catch (RuntimeException runtimeException) {
                this.close();
                throw runtimeException;
            }
        }

        void upload(TerminalCanvas terminalCanvas) {
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            for (int i = 0; i < this.n.length; ++i) {
                NativeImage nativeImage = this.n[i];
                int[] nArray = terminalCanvas.texels(i);
                long l = nativeImage.imageId();
                for (int j = 0; j < nArray.length; ++j) {
                    int n = nArray[j];
                    MemoryUtil.memPutInt((long)(l + 4L * (long)j), (int)(n & 0xFF00FF00 | n >> 16 & 0xFF | (n & 0xFF) << 16));
                }
                commandEncoder.writeToTexture(this.glTexture, nativeImage, i, 0, 0, 0, nativeImage.getWidth(), nativeImage.getHeight(), 0, 0);
            }
        }

        public void close() {
            super.close();
            for (NativeImage nativeImage : this.n) {
                if (nativeImage == null) continue;
                nativeImage.close();
            }
        }
    }
}

