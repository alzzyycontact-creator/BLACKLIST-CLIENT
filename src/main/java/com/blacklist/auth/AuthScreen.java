/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.text.Text
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.widget.TextFieldWidget
 *  net.minecraft.client.gui.Element
 *  net.minecraft.client.gui.widget.ButtonWidget
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.TitleScreen
 *  net.minecraft.text.MutableText
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.auth;

import com.blacklist.auth.AuthManager;
import com.blacklist.control.KeyCodes;
import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.AccountDropdown;
import com.blacklist.gui.menu.MainMenuButton;
import com.blacklist.platform.ClientVersion;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import com.blacklist.render.UiOpacity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.MutableText;
import net.minecraft.client.world.ClientWorld;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public class AuthScreen
extends Screen {
    private static final Identifier M = Identifier.of((String)"blacklist-client", (String)"textures/gui/logo.png");
    private static final Identifier g = UiIcons.named("triangle-alert");
    private static final long k = Long.MIN_VALUE;
    static final int ENTER_MS = 520;
    static final int VIEW_MS = 340;
    static final int MIN_CHECK_MS = 1100;
    static final int FILL_MS = 420;
    static final int REFUSED_HOLD_MS = 380;
    static final int SHAKE_MS = 460;
    static final int TEXT_MS = 240;
    static final int HOLD_MS = 900;
    static final int EXIT_MS = 320;
    private static final double C = 0.88;
    private static final double e = 1600.0;
    private static final double Y = 1500.0;
    private static final int F = 20;
    private static final int y = 30;
    private static final int L = 28;
    private static final int m = 4;
    private static final int d = 11;
    private static final FontManager.Weight Z = FontManager.Weight.CLICK_REGULAR;
    private static final FontManager.Weight I = FontManager.Weight.CLICK_SEMIBOLD;
    private static final FontManager.Weight z = FontManager.Weight.CLICK_MEDIUM;
    private static final float D = 1.12f;
    private final Screen u;
    private final ClientWorld a;
    private String o = "";
    private String Q = "";
    private String P = "";
    private boolean sC;
    private boolean h;
    private Boolean j;
    private String f = "";
    private TextFieldWidget n;
    private ButtonWidget R;
    private ButtonWidget E;
    private TextAction s1;
    private TextAction ss;
    private final AccountDropdown s_ = new AccountDropdown(this);
    private final long H = AuthScreen.H();
    private long q = Long.MIN_VALUE;
    private long s = Long.MIN_VALUE;
    private long W = Long.MIN_VALUE;
    private long p = Long.MIN_VALUE;
    private Outcome b;
    private String r = "";
    private double l;
    private int S = -4934470;
    private boolean sT;
    private String t = "Contacting authentication service";
    private boolean c;
    private final Animation i = new Animation(0.0, AuthScreen::H);
    private final Animation T = new Animation(0.0, AuthScreen::H);
    private final Animation w = new Animation(0.0, AuthScreen::H);
    private boolean sW;
    private int K;
    private int G;
    private int V;
    private int N;
    private int B;
    private int O;
    private int J;
    private double x = 1.0;
    private double A = 1.0;
    private double X;
    private double v;
    private String U = "";

    public AuthScreen() {
        this(null);
    }

    public AuthScreen(Screen screen2) {
        super((Text)Text.literal((String)"Activate Blacklist Client"));
        this.u = screen2;
        this.a = MinecraftClient.getInstance().world;
        this.P = String.valueOf(AuthManager.getStatusMessage());
        this.Q = AuthScreen.z(this.P);
        String string = AuthManager.getSavedKey();
        if (string != null) {
            this.o = string;
        }
    }

    private static long H() {
        return System.nanoTime();
    }

    private static double y(long l) {
        return l == Long.MIN_VALUE ? 0.0 : (double)(AuthScreen.H() - l) / 1000000.0;
    }

    protected void init() {
        this.V = Math.min(308, this.width - 24);
        this.n = new TextFieldWidget(this.client.textRenderer, 0, 0, 10, 12, (Text)Text.literal((String)"License key"));
        this.n.setMaxLength(64);
        this.n.setDrawsBackground(false);
        this.n.setTextShadow(false);
        this.n.setEditableColor(Theme.TEXT);
        this.n.setUneditableColor(Theme.MUTED);
        this.n.addFormatter((string, n) -> FontManager.text(string, FontManager.Weight.REGULAR).asOrderedText());
        this.n.setText(this.o);
        this.n.setChangedListener(this::d);
        this.addDrawableChild((Element)this.n);
        this.R = (ButtonWidget)this.addDrawableChild((Element)new ButtonWidget(0, 0, 10, 28, (Text)Text.literal((String)"Activate"), buttonWidget -> this.v(), supplier -> (MutableText)supplier.get()){
            private final Animation n;
            {
                this.n = new Animation(0.0, AuthScreen::H);
            }

            protected void drawIcon(DrawContext drawContext, int n, int n2, float f) {
                double d = this.n.to(this.active && this.isSelected() ? 1.0 : 0.0, 160);
                try (UiOpacity uiOpacity = UiOpacity.push(AuthScreen.this.A);){
                    int n3 = this.active ? ColorUtil.mix(Theme.accent | 0xFF000000, -1, 0.16 * d) : Theme.HOVER;
                    int n4 = this.getX();
                    int n5 = this.getY();
                    int n6 = this.getWidth();
                    int n7 = this.getHeight();
                    RoundedUi.glow(drawContext, n4, n5 + 1, n6, n7, Theme.RADIUS_CONTROL + 1, 6.0f, 0, 0x50000000);
                    GlassUi.material(drawContext, n4, n5, n6, n7, Theme.RADIUS_CONTROL + 1, n3, 1.0);
                    String string = this.getMessage().getString();
                    float f2 = 1.1f;
                    AuthScreen.m(drawContext, string, (float)n4 + ((float)n6 - AuthScreen.E(string, z, f2)) / 2.0f, (float)n5 + ((float)n7 - 9.0f * f2) / 2.0f + 0.5f, this.active ? AuthScreen.M(n3) : Theme.MUTED, z, f2);
                    if (this.isFocused() && AuthScreen.m()) {
                        GlassUi.focus(drawContext, n4, n5, n6, n7, Theme.RADIUS_CONTROL + 1);
                    }
                }
            }
        });
        this.s1 = (TextAction)this.addDrawableChild((Element)new TextAction(this, "Paste", this::Z));
        this.ss = (TextAction)this.addDrawableChild((Element)new TextAction(this, "Client updates", () -> MenuServices.openUpdates(this)));
        this.E = (ButtonWidget)this.addDrawableChild((Element)new MainMenuButton((Text)Text.literal((String)"Microsoft accounts"), MainMenuButton.Kind.SECONDARY, this.s_::toggle, new MainMenuLayout.Box(Math.max(4, this.width - 170), 8, Math.min(162, this.width - 8), 22)));
        this.s_.anchor(new MainMenuLayout.Box(this.E.getX(), this.E.getY(), this.E.getWidth(), this.E.getHeight()));
        this.sW = false;
        this.U();
        this.u();
        if (this.q == Long.MIN_VALUE) {
            this.setInitialFocus((Element)this.n);
        }
    }

    private boolean w() {
        return this.height < 270;
    }

    private int i() {
        return 50;
    }

    private int K() {
        return this.w() ? 76 : 94;
    }

    private int J() {
        return this.K() + 14;
    }

    private int u(int n) {
        return this.J() + 30 + 14 + n;
    }

    private int J(int n) {
        return this.u(n) + 28 + 18;
    }

    private List<String> A() {
        return this.Q.isBlank() ? List.of() : AuthScreen.H(this.Q, this.V - 40 - 14, 2);
    }

    private void u() {
        boolean bl;
        double d = Animation.Ease.EXPO_OUT.apply(AuthScreen.y(this.H) / 520.0);
        int n = this.A().size() * 11 + (this.A().isEmpty() ? 0 : 4);
        if (!this.sW) {
            this.w.reset(n);
            this.sW = true;
        }
        this.J = (int)Math.round(this.w.to(n, 220, Animation.Ease.CUBIC_OUT));
        this.N = this.J(this.J) + 30;
        this.K = (this.width - this.V) / 2;
        this.G = (this.height - this.N) / 2 + (int)Math.round((1.0 - d) * 12.0);
        double d2 = this.i.to(this.q != Long.MIN_VALUE ? 1.0 : 0.0, 340, Animation.Ease.CUBIC_IN_OUT);
        double d3 = this.p == Long.MIN_VALUE ? 0.0 : Math.clamp((AuthScreen.y(this.p) - 900.0) / 320.0, 0.0, 1.0);
        this.v = Animation.Ease.CUBIC_IN.apply(d3);
        this.x = Animation.Ease.CUBIC_OUT.apply(AuthScreen.y(this.H) / 416.0) * (1.0 - this.v);
        this.A = Math.clamp(1.0 - d2 / 0.45, 0.0, 1.0);
        this.X = Math.clamp((d2 - 0.55) / 0.45, 0.0, 1.0);
        this.B = (int)Math.round(-d2 * 8.0);
        this.O = (int)Math.round((1.0 - d2) * 8.0);
        int n2 = (int)Math.round(this.B());
        int n3 = this.K + 20;
        int n4 = this.V - 40;
        int n5 = this.G + this.J() + this.B + (int)Math.round(AuthScreen.S(this.m(90)));
        this.n.setX(n3 + 11 + n2);
        this.n.setY(n5 + 9 + 2);
        this.n.setWidth(n4 - 22);
        this.s1.setX(n3 + n4 - this.s1.getWidth() + 4);
        this.s1.setY(this.G + this.K() - 4 + this.B + (int)Math.round(AuthScreen.S(this.m(90))));
        this.R.setX(n3);
        this.R.setY(this.G + this.u(this.J) + this.B + (int)Math.round(AuthScreen.S(this.m(140))));
        this.R.setWidth(n4);
        this.ss.setX(this.K + 20 - 4);
        this.ss.setY(this.G + this.N - 22);
        this.R.visible = this.s1.visible = (bl = this.A > 0.02 && this.p == Long.MIN_VALUE);
        this.n.visible = this.s1.visible;
        this.s1.V = this.A;
    }

    private double m(int n) {
        return Animation.Ease.EXPO_OUT.apply((AuthScreen.y(this.H) - (double)n) / 520.0);
    }

    private static double S(double d) {
        return (1.0 - d) * 6.0;
    }

    private double B() {
        if (this.W == Long.MIN_VALUE) {
            return 0.0;
        }
        double d = AuthScreen.y(this.W) / 460.0;
        if (d <= 0.0 || d >= 1.0) {
            return 0.0;
        }
        return Math.sin(d * Math.PI * 7.0) * 5.0 * (1.0 - d) * (1.0 - d);
    }

    private void U() {
        boolean bl = this.q != Long.MIN_VALUE || this.p != Long.MIN_VALUE || AuthManager.isChecking();
        this.n.setEditable(!bl);
        this.R.active = !bl;
        this.s1.active = !bl;
        this.ss.active = this.p == Long.MIN_VALUE;
        this.E.active = !bl && this.client.world == null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext drawContext, int n, int n2, float f) {
        this.Y2();
        this.u();
        this.n.setEditableColor(ColorUtil.fade(Theme.TEXT, this.x * this.A));
        this.n.setUneditableColor(ColorUtil.fade(Theme.MUTED, this.x * this.A));
        boolean bl = this.s_.opened() || this.p != Long.MIN_VALUE;
        drawContext.getMatrices().pushMatrix();
        try (UiOpacity uiOpacity = UiOpacity.push(this.x);){
            if (this.v > 0.0) {
                float f2 = (float)(1.0 - 0.025 * this.v);
                drawContext.getMatrices().translate((float)this.width / 2.0f, (float)this.height / 2.0f).scale(f2, f2).translate((float)(-this.width) / 2.0f, (float)(-this.height) / 2.0f);
            }
            GlassUi.window(drawContext, this.K, this.G, this.V, this.N);
            this.G(drawContext);
            if (this.A > 0.001) {
                try (UiOpacity uiOpacity2 = UiOpacity.push(this.A);){
                    this.w(drawContext);
                }
            }
            if (this.X > 0.001) {
                try (UiOpacity uiOpacity3 = UiOpacity.push(this.X);){
                    this.O(drawContext);
                }
            }
            this.i(drawContext);
            super.render(drawContext, bl ? -1 : n, bl ? -1 : n2, f);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
        this.s_.render(drawContext, n, n2);
    }

    private void G(DrawContext drawContext) {
        int n = this.G + 18 + (int)Math.round(AuthScreen.S(this.m(0)));
        AuthScreen.d(drawContext, M, this.K + 20, n, 16.0f, 64, Theme.TEXT);
        AuthScreen.m(drawContext, "BlacklistClient", this.K + 20 + 23, n + 3, Theme.TEXT, I, 1.12f);
        String string = "v" + ClientVersion.VERSION;
        AuthScreen.m(drawContext, string, (float)(this.K + this.V - 20) - AuthScreen.E(string, Z, 1.0f), n + 4, Theme.QUIET, Z, 1.0f);
    }

    private void w(DrawContext drawContext) {
        List<String> list;
        int n = this.K + 20;
        int n2 = this.V - 40;
        int n3 = this.B + (int)Math.round(AuthScreen.S(this.m(45)));
        AuthScreen.m(drawContext, "Enter your license key", n, this.G + this.i() + n3, Theme.TEXT, FontManager.Weight.CLICK_TITLE, 1.0f);
        if (!this.w()) {
            AuthScreen.m(drawContext, "You can find it on your profile.", n, this.G + this.i() + 20 + n3, Theme.MUTED, Z, 1.12f);
        }
        int n4 = this.B + (int)Math.round(AuthScreen.S(this.m(90)));
        AuthScreen.m(drawContext, "LICENSE KEY", n, this.G + this.K() + n4, Theme.QUIET, FontManager.Weight.CLICK_EYEBROW, 1.1f);
        int n5 = (int)Math.round(this.B());
        int n6 = this.G + this.J() + n4;
        double d = this.T.to(this.n.isFocused() && this.q == Long.MIN_VALUE ? 1.0 : 0.0, 160);
        GlassUi.input(drawContext, n + n5, n6, n2, 30, Theme.RADIUS_CONTROL + 1, this.sC ? 0.0 : d);
        if (this.sC) {
            RoundedUi.rim(drawContext, n + n5, n6, n2, 30.0f, Theme.RADIUS_CONTROL + 1, ColorUtil.alpha(-24915, 0.8), ColorUtil.alpha(-24915, 0.55));
        }
        if (this.o.isEmpty()) {
            AuthScreen.m(drawContext, "Paste or type your key", n + 11 + n5, (float)n6 + 9.96f + 0.5f, Theme.QUIET, Z, 1.12f);
        }
        if ((list = this.A()).isEmpty()) {
            return;
        }
        double d2 = Math.clamp(this.w.value() / ((double)(list.size() * 11) + 4.0), 0.0, 1.0);
        try (UiOpacity uiOpacity = UiOpacity.push(d2);){
            int n7;
            int n8 = this.sC ? -24915 : Theme.MUTED;
            int n9 = n6 + 30 + 8;
            int n10 = n7 = this.sC ? 14 : 1;
            if (this.sC) {
                AuthScreen.d(drawContext, g, n + 1, n9, 9.0f, 96, n8);
            }
            for (int i = 0; i < list.size(); ++i) {
                AuthScreen.m(drawContext, list.get(i), n + n7, n9 + i * 11, n8, Z, 1.064f);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void O(DrawContext drawContext) {
        boolean bl;
        UiOpacity uiOpacity;
        double d;
        int n = this.K + 20;
        int n2 = this.V - 40;
        int n3 = this.G + this.i() + this.O;
        double d2 = d = this.p == Long.MIN_VALUE ? 0.0 : Animation.Ease.CUBIC_OUT.apply(AuthScreen.y(this.p) / 240.0);
        if (d < 1.0) {
            uiOpacity = UiOpacity.push(1.0 - d);
            try {
                AuthScreen.m(drawContext, "Checking license", n, n3, Theme.TEXT, FontManager.Weight.CLICK_TITLE, 1.0f);
                AuthScreen.m(drawContext, this.c ? this.q() : "Checking your saved session", n, n3 + 20, Theme.MUTED, Z, 1.12f);
            }
            finally {
                if (uiOpacity != null) {
                    uiOpacity.close();
                }
            }
        }
        if (d > 0.0) {
            uiOpacity = UiOpacity.push(d);
            try {
                float f = (float)(2.0 * (1.0 - d));
                AuthScreen.m(drawContext, "License activated", n, (float)n3 + f, Theme.TEXT, FontManager.Weight.CLICK_TITLE, 1.0f);
                AuthScreen.m(drawContext, (String)(this.U.isEmpty() ? "Your license is active on this install." : "Signed in as " + this.U), n, (float)(n3 + 20) + f, Theme.MUTED, Z, 1.12f);
            }
            finally {
                if (uiOpacity != null) {
                    uiOpacity.close();
                }
            }
        }
        int n4 = this.G + this.i() + 32;
        int n5 = this.G + this.N - 30;
        int n6 = n4 + (n5 - n4 - 22) / 2 + this.O;
        boolean bl2 = bl = this.q != Long.MIN_VALUE || this.p != Long.MIN_VALUE;
        if (bl) {
            double d3 = this.s == Long.MIN_VALUE ? 0.0 : Math.clamp(AuthScreen.y(this.s) / 420.0, 0.0, 1.0);
            boolean bl3 = this.b == Outcome.REFUSED && this.s != Long.MIN_VALUE;
            int n7 = ColorUtil.mix(-4934470, Theme.TEXT, d3);
            this.l = this.Y();
            this.S = bl3 ? ColorUtil.mix(n7, -24915, d3) : n7;
            boolean bl4 = this.sT = bl3 && d3 > 0.5;
            this.t = this.sT ? "Key not accepted" : (this.p != Long.MIN_VALUE ? "Opening Blacklist Client" : "Contacting authentication service");
        }
        int n8 = (int)Math.round((double)n2 * this.l);
        RoundedUi.round(drawContext, n, n6, n2, 4.0f, 2.0f, 0x14FFFFFF);
        if (n8 > 0) {
            RoundedUi.round(drawContext, n, n6, Math.max(4, n8), 4.0f, 2.0f, this.S);
        }
        if (bl && this.s == Long.MIN_VALUE && n8 > 4) {
            double d4 = AuthScreen.y(this.q) % 1500.0 / 1500.0;
            float f = 18.0f;
            float f2 = (float)((double)((float)n - 2.0f * f) + (double)((float)n8 + 2.0f * f) * d4);
            drawContext.enableScissor(n, n6, n + n8, n6 + 4);
            try {
                RoundedUi.horizontalGradient(drawContext, f2, n6, f, 4.0f, 0.0f, 0xFFFFFF, -1711276033);
                RoundedUi.horizontalGradient(drawContext, f2 + f, n6, f, 4.0f, 0.0f, -1711276033, 0xFFFFFF);
            }
            finally {
                drawContext.disableScissor();
            }
        }
        AuthScreen.m(drawContext, this.t, n, n6 + 4 + 9, this.sT ? -24915 : Theme.QUIET, Z, 1.0f);
    }

    private double Y() {
        if (this.q == Long.MIN_VALUE) {
            return 0.0;
        }
        if (this.s == Long.MIN_VALUE) {
            return AuthScreen.r(AuthScreen.y(this.q));
        }
        double d = AuthScreen.r((double)(this.s - this.q) / 1000000.0);
        return d + (1.0 - d) * Animation.Ease.CUBIC_OUT.apply(AuthScreen.y(this.s) / 420.0);
    }

    private static double r(double d) {
        return 0.88 * (1.0 - Math.exp(-Math.max(0.0, d) / 1600.0));
    }

    private void i(DrawContext drawContext) {
        int n = this.G + this.N - 30;
        Render2D.hairline(drawContext, this.K + 1, n, this.V - 2, false, Theme.EDGE);
        if (this.V >= 230) {
            String string = "Esc to quit";
            AuthScreen.m(drawContext, string, (float)(this.K + this.V - 20) - AuthScreen.E(string, Z, 1.0f), n + 11, Theme.QUIET, Z, 1.0f);
        }
    }

    private String q() {
        String string = this.o.trim();
        if (string.length() < 8) {
            return "Talking to authentication service";
        }
        return "Key ending in " + string.substring(string.length() - 4).toUpperCase(Locale.ROOT);
    }

    private static String z(String string) {
        return string == null || string.startsWith("Checking") ? "" : string;
    }

    private static boolean m() {
        return MinecraftClient.getInstance().getNavigationType().isKeyboard();
    }

    private static int M(int n) {
        int n2 = n >>> 16 & 0xFF;
        int n3 = n >>> 8 & 0xFF;
        int n4 = n & 0xFF;
        return (n2 * 299 + n3 * 587 + n4 * 114) / 1000 > 150 ? -15658732 : -657931;
    }

    private void d(String string) {
        this.o = string;
        if (this.sC) {
            this.sC = false;
            this.Q = "";
        }
    }

    private void Z() {
        String string;
        String string2 = this.client.keyboard.getClipboard();
        String string3 = string = string2 == null ? "" : string2.strip().replaceAll("\\s+", "");
        if (string.isEmpty()) {
            this.Q = "The clipboard has no text to paste.";
            this.sC = false;
            return;
        }
        this.n.setText(string.length() > 64 ? string.substring(0, 64) : string);
        this.setFocused((Element)this.n);
        this.n.setCursorToEnd(false);
        BlacklistLog.info("Auth", "License key pasted on the license screen ({} characters)", this.n.getText().length());
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (this.s_.key(keyInput)) {
            return true;
        }
        if (KeyCodes.key(keyInput) == 256) {
            this.client.scheduleStop();
            return true;
        }
        if (KeyCodes.key(keyInput) == 257 || KeyCodes.key(keyInput) == 335) {
            ButtonWidget buttonWidget;
            Element element = this.getFocused();
            if (element instanceof ButtonWidget && (buttonWidget = (ButtonWidget)element) != this.R) {
                return super.keyPressed(keyInput);
            }
            this.v();
            return true;
        }
        return super.keyPressed(keyInput);
    }

    private void v() {
        if (this.h || this.q != Long.MIN_VALUE || this.p != Long.MIN_VALUE || AuthManager.isChecking()) {
            return;
        }
        String string = this.o.trim();
        if (string.isEmpty()) {
            this.Q = "Enter your license key to continue.";
            this.sC = true;
            this.W = AuthScreen.H();
            this.setFocused((Element)this.n);
            return;
        }
        this.h = true;
        this.c = true;
        this.j = null;
        this.sC = false;
        this.Q = "";
        this.q = AuthScreen.H();
        this.s = Long.MIN_VALUE;
        this.setFocused(null);
        this.U();
        BlacklistLog.info("Auth", "License submitted from the license screen; checking", new Object[0]);
        AuthManager.validateAsync(string).whenComplete((bl, throwable) -> MinecraftClient.getInstance().execute(() -> {
            this.f = AuthManager.getStatusMessage();
            this.j = Boolean.TRUE.equals(bl);
            if (Boolean.TRUE.equals(bl)) {
                BlacklistLog.info("Auth", "License accepted on the license screen", new Object[0]);
            } else {
                BlacklistLog.warn("Auth", "License refused on the license screen: {}", this.f);
            }
        }));
    }

    private void Y2() {
        boolean bl;
        boolean bl2 = bl = this.h || AuthManager.isChecking();
        if (bl && this.q == Long.MIN_VALUE && this.p == Long.MIN_VALUE) {
            this.q = AuthScreen.H();
            this.s = Long.MIN_VALUE;
            this.c = this.h;
            this.setFocused(null);
            this.U();
            BlacklistLog.info("Auth", "License screen shows the session check", new Object[0]);
        }
        if (this.q == Long.MIN_VALUE || this.p != Long.MIN_VALUE) {
            return;
        }
        if (this.s == Long.MIN_VALUE) {
            if (AuthScreen.y(this.q) < 1100.0) {
                return;
            }
            if (this.h) {
                if (this.j == null) {
                    return;
                }
                boolean bl3 = this.j;
                this.h = false;
                this.j = null;
                this.b = Boolean.TRUE.equals(bl3) && AuthManager.isAuthenticated() ? Outcome.ACTIVE : (Boolean.TRUE.equals(bl3) ? Outcome.SIGNED_OUT : Outcome.REFUSED);
                this.r = this.f;
            } else if (!AuthManager.isChecking()) {
                this.b = AuthManager.isAuthenticated() ? Outcome.ACTIVE : Outcome.SIGNED_OUT;
                this.r = AuthManager.getStatusMessage();
            } else {
                return;
            }
            this.s = AuthScreen.H();
            return;
        }
        double d = AuthScreen.y(this.s);
        int n = this.b == Outcome.REFUSED ? 380 : 0;
        if (d < (double)(420 + n)) {
            return;
        }
        if (this.b == Outcome.ACTIVE && AuthManager.isAuthenticated()) {
            this.N();
        } else {
            this.a(this.r, this.b == Outcome.REFUSED);
        }
    }

    private void N() {
        this.p = AuthScreen.H();
        String string = AuthManager.getStatusMessage();
        this.U = string != null && string.startsWith("Authenticated as ") ? string.substring(17).trim() : "";
        this.U();
        BlacklistLog.info("Auth", "License screen shows activation; closing in {} ms", 1220);
    }

    private void a(String string, boolean bl) {
        this.q = Long.MIN_VALUE;
        this.s = Long.MIN_VALUE;
        this.P = String.valueOf(string);
        this.Q = AuthScreen.z(this.P);
        boolean bl2 = this.sC = bl && !this.Q.isBlank();
        if (this.sC) {
            this.W = AuthScreen.H() + 255000000L;
        }
        this.U();
        this.setFocused((Element)this.n);
        BlacklistLog.info("Auth", "License screen back to the form ({})", this.sC ? "refused" : "no session");
    }

    public void tick() {
        boolean bl;
        this.Y2();
        boolean bl2 = bl = this.client.currentScreen == this;
        if (this.p != Long.MIN_VALUE) {
            if (!AuthManager.isAuthenticated()) {
                this.p = Long.MIN_VALUE;
                this.a(AuthManager.getStatusMessage(), false);
                BlacklistLog.warn("Auth", "Authorization ended during the activation view; license screen kept", new Object[0]);
            } else if (AuthScreen.y(this.p) >= 1220.0) {
                this.y();
                return;
            }
        } else if (AuthManager.isAuthenticated() && this.q == Long.MIN_VALUE && bl) {
            this.y();
            return;
        }
        this.U();
        String string = String.valueOf(AuthManager.getStatusMessage());
        if (this.q == Long.MIN_VALUE && !string.equals(this.P)) {
            this.P = string;
            this.Q = AuthScreen.z(string);
            this.sC = false;
        }
    }

    static Destination destination(Object object, Object object2, boolean bl) {
        if (bl && object == object2) {
            return Destination.WORKSPACE;
        }
        return object2 != null ? Destination.GAMEPLAY : Destination.TITLE;
    }

    private void y() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!AuthManager.isAuthenticated() || minecraftClient.currentScreen != this) {
            return;
        }
        Destination destination = AuthScreen.destination(this.a, minecraftClient.world, this.u != null);
        BlacklistLog.info("Auth", "Authentication complete; returning to {}", new Object[]{destination});
        minecraftClient.setScreen(switch (destination.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.u;
            case 1 -> null;
            case 2 -> new TitleScreen();
        });
    }

    public boolean shouldPause() {
        return false;
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public boolean mouseClicked(Click click2, boolean bl) {
        if (this.p != Long.MIN_VALUE) {
            return true;
        }
        return this.s_.click(click2) || super.mouseClicked(click2, bl);
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        return this.s_.scroll(d, d2, d4) || super.mouseScrolled(d, d2, d3, d4);
    }

    public boolean mouseDragged(Click click2, double d, double d2) {
        return this.s_.opened() || super.mouseDragged(click2, d, d2);
    }

    public boolean mouseReleased(Click click2) {
        return this.s_.opened() || super.mouseReleased(click2);
    }

    public boolean charTyped(CharInput charInput) {
        return this.s_.character(charInput) || super.charTyped(charInput);
    }

    public void onDisplayed() {
        super.onDisplayed();
        BlacklistLog.info("Auth", "License screen shown (checking={}, returns to the {})", AuthManager.isChecking(), this.u != null ? "previous screen" : (this.a != null ? "world" : "title screen"));
    }

    public void removed() {
        this.s_.close();
        super.removed();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void m(DrawContext drawContext, String string, float f, float f2, int n, FontManager.Weight weight, float f3) {
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2).scale(f3, f3);
            FontManager.draw(drawContext, string, 0, 0, n, weight);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private static float E(String string, FontManager.Weight weight, float f) {
        return FontManager.exactWidth(string, weight) * f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void d(DrawContext drawContext, Identifier identifier, float f, float f2, float f3, int n, int n2) {
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2).scale(f3 / 16.0f, f3 / 16.0f);
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 0.0f, 0.0f, 16, 16, n, n, n, n, UiOpacity.color(n2));
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private static List<String> H(String string, float f, int n) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : string.trim().split("\\s+")) {
            String string3;
            String string4 = string3 = stringBuilder.isEmpty() ? string2 : String.valueOf(stringBuilder) + " " + string2;
            if (AuthScreen.E(string3, Z, 1.064f) <= f || stringBuilder.isEmpty()) {
                stringBuilder.setLength(0);
                stringBuilder.append(string3);
                continue;
            }
            arrayList.add(stringBuilder.toString());
            stringBuilder.setLength(0);
            stringBuilder.append(string2);
            if (arrayList.size() == n) break;
        }
        if (arrayList.size() < n && !stringBuilder.isEmpty()) {
            arrayList.add(stringBuilder.toString());
        } else if (arrayList.size() == n && !stringBuilder.isEmpty()) {
            Object object = arrayList.get(n - 1);
            while (!((String)object).isEmpty() && AuthScreen.E((String)object + "...", Z, 1.064f) > f) {
                object = ((String)object).substring(0, ((String)object).length() - 1);
            }
            arrayList.set(n - 1, ((String)object).strip() + "...");
        }
        return arrayList;
    }

    private final class TextAction
    extends ButtonWidget {
        private final Animation j = new Animation(0.0, AuthScreen::H);
        private double V = 1.0;

        TextAction(AuthScreen authScreen, String string, Runnable runnable) {
            super(0, 0, (int)Math.ceil(AuthScreen.E(string, z, 1.0f)) + 8, 14, (Text)Text.literal((String)string), buttonWidget -> runnable.run(), DEFAULT_NARRATION_SUPPLIER);
        }

        protected void drawIcon(DrawContext drawContext, int n, int n2, float f) {
            double d = this.j.to(this.active && this.isSelected() ? 1.0 : 0.0, 160);
            try (UiOpacity uiOpacity = UiOpacity.push(this.V);){
                String string = this.getMessage().getString();
                int n3 = this.active ? ColorUtil.mix(Theme.MUTED, Theme.TEXT, d) : Theme.QUIET;
                AuthScreen.m(drawContext, string, this.getX() + 4, this.getY() + 3, n3, z, 1.0f);
                if (d > 0.01) {
                    Render2D.hairline(drawContext, this.getX() + 4, this.getY() + 12, this.getWidth() - 8, false, ColorUtil.fade(Theme.TEXT, 0.45 * d));
                }
                if (this.isFocused() && AuthScreen.m()) {
                    GlassUi.focus(drawContext, this.getX(), this.getY(), this.getWidth(), this.getHeight(), Theme.RADIUS_SMALL);
                }
            }
        }
    }

    private static enum Outcome {

        ACTIVE,
        REFUSED,
        SIGNED_OUT;

    }

    public static enum Destination {

        WORKSPACE,
        GAMEPLAY,
        TITLE;

    }
}

