/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.gui.cursor.StandardCursors
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.Element
 *  net.minecraft.client.gui.screen.option.OptionsScreen
 *  net.minecraft.client.realms.gui.screen.RealmsMainScreen
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen
 *  net.minecraft.client.gui.screen.world.SelectWorldScreen
 *  net.minecraft.client.gui.navigation.GuiNavigationType
 */
package com.blacklist.gui;

import com.blacklist.config.MenuPreferences;
import com.blacklist.control.KeyCodes;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.MenuEmotePreview;
import net.minecraft.client.gui.widget.ButtonWidget;
import com.blacklist.gui.menu.CinematicLayout;
import com.blacklist.gui.menu.CinematicSettings;
import com.blacklist.gui.menu.DashboardScreen;
import com.blacklist.gui.menu.MainMenuButton;
import com.blacklist.gui.menu.MenuEntrance;
import com.blacklist.gui.menu.MenuPlayerPresentation;
import com.blacklist.gui.menu.MenuPlayerPreview;
import com.blacklist.gui.menu.MenuPopupState;
import com.blacklist.gui.menu.PlayerAvatar;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.MenuScene;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.UiIcons;
import com.blacklist.update.UpdateLayout;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.cursor.StandardCursors;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.navigation.GuiNavigationType;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class MainMenu
extends Screen
implements DashboardScreen, ClientInterfaceScreen {
    private static final MenuEntrance.Session i = new MenuEntrance.Session();
    private static final MenuPlayerPresentation.Session D = new MenuPlayerPresentation.Session();
    private static final String q = "Blacklist Client";
    private static final FontManager.Weight B = FontManager.Weight.CLICK_SEMIBOLD;
    private static final float L = 0.45f;
    private static final float I = 1.1f;
    private final MenuEntrance C = i.menu();
    private final List<MainMenuButton> j = new ArrayList<MainMenuButton>();
    private final List<Glyph> l = new ArrayList<Glyph>();
    private CinematicLayout n;
    private MainMenuButton u;
    private MainMenuButton g;
    private MainMenuButton h;
    private MainMenuButton K;
    private MainMenuButton T;
    private UpdateLayout.Notice W;
    private boolean w;
    private boolean Q;
    private boolean S;

    private boolean donutDragging, donutMoved;
    private double donutPressX, donutPressY, donutGrabX, donutGrabY;
    private boolean firstFrameLogged;
    private boolean launchHold;
    private long launchHoldStarted;
    private boolean launchEntryAccepted;
    private boolean launchBackgroundShown;
    private boolean smokeEntrySent;
    private boolean smokeActiveFrameLogged;
    private int smokeSceneIndex = -1;
    private int smokeSceneFrame;
    private static String smokeScreenshotPending;
    public static String takeSmokeScreenshotRequest() {
        String pending = smokeScreenshotPending;
        smokeScreenshotPending = null;
        return pending;
    }
    private MenuEntrance.State k;
    private final PlayerAvatar r = new PlayerAvatar();
    private final MenuPlayerPreview b = new MenuPlayerPreview(D.menu());

    public MainMenu() {
        super((Text)Text.literal((String)q));
    }

    public static boolean enabled() {
        return MenuServices.customMenu();
    }

    protected void init() {
        this.n = CinematicLayout.calculate(this.width, this.height, (int)Math.ceil(FontManager.exactWidth(q, B) * 1.375f));
        this.c();
        this.j.clear();
        if (!this.l().cinematicMenu && !Boolean.getBoolean("blacklist.launch.sequence")) {
            this.C.bypass();
        }
        this.u = (MainMenuButton)this.addDrawableChild(new MainMenuButton((Text)Text.translatable((String)"menu.singleplayer"), MainMenuButton.Kind.PRIMARY, () -> this.V((Screen)new SelectWorldScreen((Screen)this)), this.n.navigation(0)));
        this.addDrawableChild(new MainMenuButton((Text)Text.translatable((String)"menu.multiplayer"), MainMenuButton.Kind.PRIMARY, () -> this.V((Screen)new MultiplayerScreen((Screen)this)), this.n.navigation(1)));
        this.addDrawableChild(new MainMenuButton((Text)Text.translatable((String)"menu.online"), MainMenuButton.Kind.PRIMARY, () -> this.V((Screen)new RealmsMainScreen((Screen)this)), this.n.navigation(2)));
        this.addDrawableChild(new MainMenuButton((Text)Text.literal((String)"Minecraft Settings"), MainMenuButton.Kind.SECONDARY, () -> this.V((Screen)new OptionsScreen((Screen)this, this.client.options)), this.n.navigation(3)));
        this.addDrawableChild(new MainMenuButton((Text)Text.literal((String)"Client"), MainMenuButton.Kind.SECONDARY, () -> this.V(new ClickGui(this)), this.n.navigation(4)));
        MainMenuButton quit = this.addDrawableChild(new MainMenuButton(Text.literal("Quit Game"), MainMenuButton.Kind.QUIET, this::confirmQuit, this.n.navigation(5)));
        quit.content = ctx -> QuitConfirmationScreen.drawAction(ctx, quit.getX(), quit.getY(), quit.getWidth(), quit.getHeight(), "Quit Game", "power", quit.isHovered(), false, quit.opacity());
        MenuPlayerPresentation.Layout layout = MenuPlayerPreview.layout(this.n);
        this.h = (MainMenuButton)this.addDrawableChild(new MainMenuButton((Text)Text.literal((String)("Switch account: " + this.client.getSession().getUsername())), MainMenuButton.Kind.SESSION, () -> this.client.setScreen(new OfflineAccountScreen(this, null)), layout.visible() ? layout.name() : this.n.account()));
        this.h.content = drawContext -> {
            String string = FontManager.ellipsis(this.client.getSession().getUsername(), this.h.getWidth() - 32, FontManager.Weight.SEMIBOLD);
            int n = FontManager.width(string, FontManager.Weight.SEMIBOLD);
            int n2 = this.h.getX() + (this.h.getWidth() - n - 14) / 2;
            FontManager.draw(drawContext, string, n2, this.h.getY() + 4, ColorUtil.fade(-1513240, this.h.opacity()), FontManager.Weight.SEMIBOLD);
            UiIcons.draw(drawContext, UiIcons.named("chevron-down"), n2 + n + 5, this.h.getY() + 4, 9, ColorUtil.fade(-5592406, this.h.opacity()));
            double d = this.h.highlight();
            MainMenuButton.rule(drawContext, (float)this.h.getX() + (float)this.h.getWidth() / 2.0f, this.h.getY() + 17, (float)(20.0 + (double)(n + 14 - 20) * d), ColorUtil.fade(ColorUtil.mix(-11447983, -4342339, d), this.h.opacity()));
        };
        for (Element element : this.children()) {
            MainMenuButton mainMenuButton;
            if (!(element instanceof MainMenuButton) || (mainMenuButton = (MainMenuButton)element) == this.h) continue;
            this.j.add(mainMenuButton);
        }
        boolean launchSequence = Boolean.getBoolean("blacklist.launch.sequence");
        this.g = (MainMenuButton)this.addDrawableChild(new MainMenuButton((Text)Text.literal((String)(launchSequence ? "Press to enter" : "Press to enter")), MainMenuButton.Kind.PRIMARY, this::b, MenuEntrance.prompt(this.width, this.height)));
        if (launchSequence) {
            this.g.setMessage(Text.literal("Press to enter"));
        }
        this.W = UpdateLayout.notice(this.width, this.height);
        this.K = (MainMenuButton)this.addDrawableChild(new MainMenuButton((Text)Text.literal((String)"View update"), MainMenuButton.Kind.SECONDARY, () -> {
            MenuServices.updateLater();
            this.V(ClickGui.settings(this, "Updates"));
        }, this.W.open()));
        this.T = (MainMenuButton)this.addDrawableChild(new MainMenuButton((Text)Text.literal((String)"Later"), MainMenuButton.Kind.QUIET, MenuServices::updateLater, this.W.later()));
        this.H();
        BlacklistLog.debug("Menu", "Text navigation initialized at {}x{}; bordered labels, Realms under Multiplayer, direct Minecraft options", this.width, this.height);
    }

    /** Exercise production pointer paths without executing the destructive quit action. */
    public void reviewHomeInput() {
        if (!Boolean.getBoolean("blacklist.smoke.review")) throw new IllegalStateException("Review only");
        double oldX = this.l().mainMenuDonutX, oldY = this.l().mainMenuDonutY;
        double x = donutX() + donutSize() / 2.0, y = donutY() + donutSize() / 2.0;
        var click = new Click(x, y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(click, false);
        var dragged = new Click(x - 40, y - 30, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseDragged(dragged, -40, -30); this.mouseReleased(dragged);
        if (this.l().mainMenuDonutX == oldX && this.l().mainMenuDonutY == oldY)
            throw new IllegalStateException("Donut drag did not update its position");
        this.l().mainMenuDonutX = oldX; this.l().mainMenuDonutY = oldY;
        this.mouseClicked(click, false); this.mouseReleased(click);
        for (int count = 0; count < 12 && !(this.client.currentScreen instanceof ClickGui); count++) this.tick();
        if (!(this.client.currentScreen instanceof ClickGui gui) || !gui.reviewCategoryIs(ModuleCategory.DONUTSMP))
            throw new IllegalStateException("Donut shortcut did not open the Donut category");
        gui.close();
        if (this.client.currentScreen != this) throw new IllegalStateException("Donut category did not return home");
        var quit = this.j.stream().filter(b -> b.getMessage().getString().equals("Quit Game")).findFirst().orElseThrow();
        click = new Click(quit.getX() + quit.getWidth() / 2.0, quit.getY() + quit.getHeight() / 2.0,
                new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(click, false); this.mouseReleased(click);
        for (int count = 0; count < 12 && !(this.client.currentScreen instanceof net.minecraft.client.gui.screen.ConfirmScreen); count++) this.tick();
        if (!(this.client.currentScreen instanceof net.minecraft.client.gui.screen.ConfirmScreen))
            throw new IllegalStateException("Quit confirmation did not open");
        BlacklistLog.info("Review", "Real home Donut drag/category and Quit confirmation input passed");
    }

    private void confirmQuit() {
        this.client.setScreen(new QuitConfirmationScreen(this));
    }

    private int donutSize() { return this.width < 480 ? 28 : 36; }
    private int donutX() { return 8 + (int)Math.round(this.l().mainMenuDonutX * Math.max(0, this.width - donutSize() - 16)); }
    private int donutY() { return 8 + (int)Math.round(this.l().mainMenuDonutY * Math.max(0, this.height - donutSize() - 32)); }
    private boolean overDonut(double x, double y) {
        return com.blacklist.render.Render2D.contains(x, y, donutX(), donutY(), donutSize(), donutSize());
    }

    private void drawMenuIdentity(DrawContext ctx, int mx, int my) {
        if (!this.C.active()) return;
        String[] credits = {"Alzzyy / Lead developer", "CatBelow / Assistant developer", "Based on Larp Client"};
        for (int i = 0; i < credits.length; i++) {
            String text = credits[i];
            FontManager.uiDraw(ctx, text, this.width - 12 - FontManager.uiWidth(text, FontManager.Role.HELP),
                    12 + i * 12, i == 0 ? 0xFFE5E7EB : 0xFF9294A0, FontManager.Role.HELP);
        }
        String version = "BlackList " + com.blacklist.platform.ClientVersion.VERSION;
        FontManager.uiDraw(ctx, version, this.width - 12 - FontManager.uiWidth(version, FontManager.Role.HELP),
                this.height - 16, 0xFF9294A0, FontManager.Role.HELP);
        int size = donutSize(), x = donutX(), y = donutY();
        boolean hovered = overDonut(mx, my);
        com.blacklist.render.GlassUi.round(ctx, x, y, size, size, size / 2, hovered ? 0xEE28232F : 0xD015151C);
        RoundedUi.rim(ctx, x, y, size, size, size / 2, hovered ? 0xFFBE90F2 : 0x604F455E, 0x30342E3F);
        UiIcons.draw(ctx, UiIcons.named("donutsmp"), x + 6, y + 6, size - 12, 0xFFFFFFFF);
        if (hovered) {
            ctx.setCursor(donutDragging ? StandardCursors.RESIZE_ALL : StandardCursors.POINTING_HAND);
            String label = "DonutSmp / drag to move";
            FontManager.uiDraw(ctx, label, Math.max(8, Math.min(this.width - FontManager.uiWidth(label, FontManager.Role.HELP) - 8, x)),
                    y - 14, 0xFFE5E7EB, FontManager.Role.HELP);
        }
    }

    protected void setInitialFocus() {
        if (!this.C.active()) {
            if (this.C.waiting()) {
                this.setInitialFocus((Element)this.g);
            } else {
                this.blur();
            }
            return;
        }
        if (this.client.getNavigationType().isKeyboard()) {
            this.setInitialFocus((Element)this.u);
        } else {
            this.blur();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext drawContext, int n, int n2, float f) {
        this.entranceFrame();
        MenuEntrance.Mark mark = this.C.mark(this.n, this.l2());
        if (this.l().softParticles && this.l2()) {
            this.P(drawContext);
        }
        drawContext.createNewRootLayer();
        MenuEntrance.Wordmark wordmark = this.C.wordmark(this.n, this.l2());
        if (wordmark.alpha() > 0.0) {
            this.B(drawContext, wordmark);
            drawContext.createNewRootLayer();
        }
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)mark.x(), (float)mark.y());
            drawContext.getMatrices().rotate((float)mark.rotation());
            float f2 = (float)(mark.size() / 64.0);
            float f3 = (float)(mark.size() / 64.0 * mark.stretch());
            drawContext.getMatrices().scale(f2, f3);
            for (int i = 0; i < 16; ++i) {
                double d = (double)i * Math.PI / 8.0;
                drawContext.getMatrices().pushMatrix();
                try {
                    drawContext.getMatrices().translate((float)(Math.cos(d) * (double)1.1f / (double)f2), (float)(Math.sin(d) * (double)1.1f / (double)f3));
                    drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, MenuScene.logo(), -32, -32, 0.0f, 0.0f, 64, 64, 64, 64, 64, 64, -16777216);
                    continue;
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
            }
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, MenuScene.logo(), -32, -32, 0.0f, 0.0f, 64, 64, 64, 64, 64, 64, -855310);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
        if (this.l2() && !this.C.waiting() && !this.C.active()) {
            com.blacklist.render.StartupBurst.draw(drawContext, this.width / 2f, this.height * .48f,
                    (this.C.elapsed() - 160) / 850.0, Math.min(this.width, this.height) * .52f);
        }
        MenuEntrance.Pose pose = this.C.welcomeTitle(this.l2());
        if (!this.C.active() && pose.alpha() > 0.0) {
            this.q(drawContext, (float)this.width / 2.0f, (float)((double)this.height * 0.48 + Math.clamp((double)this.height * 0.16, 30.0, 86.0) / 2.0 + 14.0), Math.min(1.65f, this.n.brandScale() + 0.15f), pose.alpha());
        }
        boolean launchSequence = Boolean.getBoolean("blacklist.launch.sequence");
        this.b.draw(drawContext, this.n, this.C, this.r, n, n2, this.l2(), this.l().cinematicMenu || launchSequence);
        if (launchSequence && !this.launchBackgroundShown && this.C.active()) {
            this.launchBackgroundShown = true;
            BlacklistLog.info("Menu", "Launch sequence: character background and native navigation revealed", new Object[0]);
        }
        this.d();
        drawContext.createNewRootLayer();
        this.N(drawContext);
        if (this.U() && this.l(n, n2)) {
            drawContext.setCursor(StandardCursors.POINTING_HAND);
        }
        boolean bl = !this.b.held() && (this.C.active() || this.C.waiting());
        this.d(bl ? n : -1, bl ? n2 : -1);
        super.render(drawContext, bl ? n : -1, bl ? n2 : -1, f);
        this.b.drawCarried(drawContext);
        drawMenuIdentity(drawContext, n, n2);
        if (this.b.held()) {
            drawContext.setCursor(StandardCursors.RESIZE_ALL);
        } else if (this.b.grabbable(n, n2)) {
            drawContext.setCursor(StandardCursors.POINTING_HAND);
        }
        if (!firstFrameLogged) {
            firstFrameLogged = true;
            BlacklistLog.info("Menu", "Main menu first frame rendered");
        }
        if (Boolean.getBoolean("blacklist.smoke.mainMenu")) {
            if (!smokeEntrySent && this.C.waiting()) {
                smokeEntrySent = true;
                this.b();
            } else if (!smokeActiveFrameLogged && this.C.active()) {
                smokeActiveFrameLogged = true;
                BlacklistLog.info("Menu", "Smoke: navigation frame rendered");
                // Exercise the real session accessor on the client thread, then
                // restore the original launcher identity before leaving the test.
                var original = this.client.getSession();
                try {
                    // Exercise the actual menu action and account form, not only the session helper.
                    this.h.onPress(null);
                    if (!(this.client.currentScreen instanceof OfflineAccountScreen accountScreen))
                        throw new IllegalStateException("Offline account menu did not open");
                    var nameField = (net.minecraft.client.gui.widget.TextFieldWidget) accountScreen.children().stream()
                            .filter(child -> child instanceof net.minecraft.client.gui.widget.TextFieldWidget).findFirst().orElseThrow();
                    nameField.setText("SmokePlayer");
                    var useButton = (ButtonWidget) accountScreen.children().stream()
                            .filter(child -> child instanceof ButtonWidget button && button.getMessage().getString().equals("Use offline account"))
                            .findFirst().orElseThrow();
                    useButton.onPress(null);
                    if (this.client.currentScreen != this || !this.client.getSession().getUsername().equals("SmokePlayer") ||
                            !this.client.getGameProfile().id().equals(com.blacklist.account.OfflineAccounts.uuid("SmokePlayer"))) {
                        throw new IllegalStateException("Offline form or session/profile mismatch");
                    }
                } finally {
                    com.blacklist.account.OfflineAccounts.restore();
                }
                if (this.client.getSession() != original) throw new IllegalStateException("Launcher session not restored");
                BlacklistLog.info("Menu", "Smoke: offline session switched and restored");
                MainMenuButton clientButton = this.j.stream()
                        .filter(button -> button.getMessage().getString().equals("Client"))
                        .findFirst().orElseThrow();
                var clientClick = new Click(clientButton.getX() + clientButton.getWidth() / 2.0,
                        clientButton.getY() + clientButton.getHeight() / 2.0,
                        new net.minecraft.client.input.MouseInput(0, 0));
                this.mouseClicked(clientClick, false);
                this.mouseReleased(clientClick);
                for (int smokeTicks = 0; smokeTicks < 10 && !(this.client.currentScreen instanceof ClickGui); smokeTicks++) {
                    this.tick();
                }
                if (!(this.client.currentScreen instanceof ClickGui openedGui)) {
                    throw new IllegalStateException("Native Client button was swallowed by the character");
                }
                openedGui.close();
                if (this.client.currentScreen != this) throw new IllegalStateException("Client button did not return to the menu");
                BlacklistLog.info("Menu", "Smoke: native menu button input passed");
                if (Boolean.getBoolean("blacklist.smoke.review")) {
                    com.blacklist.gui.GuiReviewSmoke.begin(this.client);
                } else if (Boolean.getBoolean("blacklist.smoke.world")) {
                    MenuEmotePreview.next();
                    com.blacklist.loader.WorldSmoke.begin(this.client);
                } else {
                    // The retired display-only scene poses (BL Throne, BL Wings, Cloud Sleep,
                    // ...) are gone from the catalog, so a null entry now means a label that
                    // no longer resolves. The "BL " prefix check that used to stand in for
                    // this is obsolete: the owner's rebrand gives every converted clip that
                    // prefix, so it would reject the whole catalog.
                    if (com.blacklist.gui.menu.MenuEmoteCatalog.ENTRIES.isEmpty() ||
                            com.blacklist.gui.menu.MenuEmoteCatalog.ENTRIES.stream().anyMatch(java.util.Objects::isNull))
                        throw new IllegalStateException("Menu emote catalog unresolved; a label no longer maps to a clip");
                    BlacklistLog.info("Menu", "Smoke: menu emotes resolve to bundled clips");
                    smokeSceneIndex = 0;
                    MenuEmotePreview.selectForSmoke(com.blacklist.gui.menu.MenuEmoteCatalog.ENTRIES.get(0), 42);
                }
            }
            if (smokeSceneIndex >= 0 && !Boolean.getBoolean("blacklist.smoke.world")) {
                var scene = com.blacklist.gui.menu.MenuEmoteCatalog.ENTRIES.get(smokeSceneIndex);
                ++smokeSceneFrame;
                if (smokeSceneFrame == 8) {
                    if (com.blacklist.render.emote.EmoteCatalog.load(scene) == null)
                        throw new IllegalStateException("Menu emote did not load: " + scene.label());
                    smokeScreenshotPending = "menu-emote-" + scene.file().replaceAll("\\.json(\\.gz)?$", "") + ".png";
                    BlacklistLog.info("Menu", "Smoke: emote {} rendered", scene.label());
                } else if (smokeSceneFrame >= 10) {
                    smokeSceneFrame = 0;
                    if (++smokeSceneIndex == com.blacklist.gui.menu.MenuEmoteCatalog.ENTRIES.size()) {
                        smokeSceneIndex = -1;
                        MenuEmotePreview.select(null);
                        this.client.scheduleStop();
                    } else MenuEmotePreview.selectForSmoke(com.blacklist.gui.menu.MenuEmoteCatalog.ENTRIES.get(smokeSceneIndex), 42);
                }
            }
        }
    }

    private void N(DrawContext drawContext) {
        if (this.K == null || !this.K.visible) {
            return;
        }
        MenuServices.updateNoticeShown();
        if (this.W.compact()) {
            return;
        }
        MainMenuLayout.Box box = this.W.surface();
        RoundedUi.round(drawContext, box.x(), box.y(), box.width(), box.height(), 5.0f, -451208421);
        FontManager.draw(drawContext, FontManager.ellipsis(MenuServices.updateNoticeTitle(), box.width() - 16), box.x() + 8, box.y() + 9, -2171170, FontManager.Weight.MEDIUM);
        String string = MenuServices.updateNoticeDetail();
        FontManager.draw(drawContext, FontManager.ellipsis(string, box.width() - 16), box.x() + 8, box.y() + 25, -6513508);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void q(DrawContext drawContext, float f, float f2, float f3, double d) {
        float f4 = f3 * 1.375f;
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f - FontManager.exactWidth(q, B) * f4 / 2.0f, f2 + 4.5f * f3 - 4.6f * f4);
            drawContext.getMatrices().scale(f4, f4);
            FontManager.drawOutlined(drawContext, q, 0, 0, ColorUtil.fade(-1644826, d), ColorUtil.fade(-16777216, d), 0.45f, B);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private void B(DrawContext drawContext, MenuEntrance.Wordmark wordmark) {
        MainMenuLayout.Box box = this.n.title();
        float f = this.n.brandScale() * 1.375f;
        float f2 = (float)((double)box.y() + (double)box.height() / 2.0 - (double)(4.6f * f) + wordmark.lift());
        if (wordmark.clip() <= wordmark.x() || this.l.isEmpty()) {
            MainMenu.b(drawContext, q, (float)wordmark.x(), f2, f, wordmark.alpha());
            return;
        }
        for (Glyph glyph : this.l) {
            double d = wordmark.x() + (double)(glyph.x() * f);
            double d2 = Math.max(1.0f, glyph.width() * f);
            double d3 = Math.clamp((d + d2 - wordmark.clip()) / d2, 0.0, 1.0);
            double d4 = wordmark.alpha() * d3 * d3 * (3.0 - 2.0 * d3);
            if (d4 < 0.016) continue;
            MainMenu.b(drawContext, glyph.text(), (float)d, f2, f, d4);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void b(DrawContext drawContext, String string, float f, float f2, float f3, double d) {
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(f, f2);
            drawContext.getMatrices().scale(f3, f3);
            FontManager.drawOutlined(drawContext, string, 0, 0, ColorUtil.fade(-1644826, d), ColorUtil.fade(-16777216, d), 0.45f, B);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private void c() {
        this.l.clear();
        float f = 0.0f;
        int n = 0;
        while (n < q.length()) {
            int n2 = q.codePointAt(n);
            String string = q.substring(n, n + Character.charCount(n2));
            n += string.length();
            float f2 = FontManager.exactWidth(string, B);
            this.l.add(new Glyph(string, f, f2));
            f += f2;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void P(DrawContext drawContext) {
        for (int i = 0; i < 12; ++i) {
            MenuEntrance.Spark spark = this.C.spark(i, this.n);
            if (spark.alpha() <= 0.0) continue;
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate((float)spark.x(), (float)spark.y());
                drawContext.getMatrices().rotate((float)spark.rotation());
                float f = (float)(spark.size() / 64.0);
                drawContext.getMatrices().scale(f, f);
                drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, MenuScene.logo(), -32, -32, 0.0f, 0.0f, 64, 64, 64, 64, 64, 64, ColorUtil.alpha(-1513240, spark.alpha()));
                continue;
            }
            finally {
                drawContext.getMatrices().popMatrix();
            }
        }
    }

    private void d(int n, int n2) {
        MainMenuButton mainMenuButton = null;
        ArrayList<MainMenuButton> arrayList = new ArrayList<MainMenuButton>();
        for (Element element : this.children()) {
            MainMenuButton mainMenuButton2;
            if (!(element instanceof MainMenuButton) || (mainMenuButton2 = (MainMenuButton)element) == this.h || !mainMenuButton2.visible || !mainMenuButton2.active) continue;
            arrayList.add(mainMenuButton2);
        }
        double d = Double.POSITIVE_INFINITY;
        if (n >= 0 && n2 >= 0) {
            double d2 = Double.POSITIVE_INFINITY;
            for (MainMenuButton mainMenuButton3 : arrayList) {
                double d3 = mainMenuButton3.isMouseOver(n, n2) ? -1.0 : mainMenuButton3.labelDistance(n, n2);
                double d4 = d3;
                if (!(d4 < d2)) continue;
                d2 = d4;
                mainMenuButton = mainMenuButton3;
            }
            for (MainMenuButton mainMenuButton3 : arrayList) {
                if (mainMenuButton3 == mainMenuButton) continue;
                d = Math.min(d, mainMenuButton3.labelDistance(n, n2));
            }
        }
        for (MainMenuButton button : arrayList) {
            button.droplet(button == mainMenuButton, d);
        }
    }

    private MenuPreferences l() {
        return MenuServices.preferences();
    }

    private void V(Screen screen) {
        if (screen instanceof ClickGui) {
            ClickGui clickGui = (ClickGui)screen;
            clickGui.mainMenuPopup();
        } else if (screen instanceof MenuPopupState) {
            MenuPopupState menuPopupState = (MenuPopupState)screen;
            menuPopupState.blacklistOpenMenuPopup();
        } else {
            BlacklistLog.warn("Menu", "Popup hook unavailable for {}; opening destination directly", screen.getClass().getSimpleName());
        }
        BlacklistLog.debug("Menu", "Opening {} with the shared {} ms popup", screen.getClass().getSimpleName(), 240);
        this.client.setScreen(screen);
    }

    private boolean l2() {
        return this.l().motion && this.l().menuQuality != CinematicSettings.Quality.STATIC && (Double)this.client.options.getPanoramaSpeed().getValue() > 0.0;
    }

    public MenuEntrance entranceFrame() {
        this.C.reconcileKeys(n -> KeyCodes.isDown(this.client.getWindow(), n));
        long l = System.nanoTime();
        boolean bl = this.client.getOverlay() == null && this.client.isWindowFocused();
        boolean launchSequence = Boolean.getBoolean("blacklist.launch.sequence");
        if (launchSequence) {
            if (!this.launchHold && this.C.waiting() && this.client.getOverlay() == null) {
                this.launchHold = true;
                this.launchHoldStarted = l;
                this.b();
            } else if (this.launchHold && l - this.launchHoldStarted >= 650000000L) {
                this.launchHold = false;
                this.C.finish();
                this.H();
            }
            if (this.C.active() && this.l().cinematicMenu && !this.launchEntryAccepted) {
                this.launchEntryAccepted = true;
                BlacklistLog.info("Menu", "Launch sequence: logo, local wait pose and enter button complete; no key or authentication step", new Object[0]);
            }
        }
        this.C.update(l, bl, this.l2());
        this.H();
        if (!this.S && this.client.getOverlay() == null) {
            this.S = true;
            BlacklistLog.info("Menu", "Launch presentation: {}; Enter, Space or click to enter; another press skips motion", new Object[]{this.C.state()});
        }
        return this.C;
    }

    private void H() {
        int n;
        if (this.g == null) {
            return;
        }
        this.g.visible = !this.C.active() && this.C.prompt(this.l2()).alpha() > 0.0;
        this.g.active = this.C.waiting();
        this.g.entrance(this.C.prompt(this.l2()));
        for (n = 0; n < this.j.size(); ++n) {
            MainMenuButton mainMenuButton = this.j.get(n);
            MenuEntrance.Pose pose = this.C.row(n);
            mainMenuButton.entrance(pose);
            mainMenuButton.visible = pose.alpha() > 0.0;
            mainMenuButton.active = this.C.active();
        }
        this.d();
        if (this.K != null) {
            n = this.C.active() && MenuServices.updateNotice() ? 1 : 0;
            this.K.visible = this.K.active = n != 0;
            this.T.active = n != 0 && !this.W.compact();
            this.T.visible = this.T.active;
            this.K.setMessage((Text)Text.literal((String)(this.W.compact() ? MenuServices.updateNoticeTitle() : MenuServices.updateNoticeAction())));
        }
        if (this.k != this.C.state()) {
            MenuEntrance.State state = this.k;
            this.k = this.C.state();
            this.setInitialFocus();
            if (this.C.active()) {
                BlacklistLog.info("Menu", "Launch reveal settled; native navigation active", new Object[0]);
            } else if (this.C.waiting() && state == MenuEntrance.State.RETURN) {
                BlacklistLog.info("Menu", "Entrance replay reached the welcome pose; waiting for entry", new Object[0]);
            }
        }
    }

    private void d() {
        boolean bl;
        if (this.h == null) {
            return;
        }
        this.h.visible = this.h.active = (bl = this.C.active() && (!MenuPlayerPresentation.layout(this.n).visible() || this.b.accountOpacity() == 1.0));
        this.h.entrance(MenuEntrance.Pose.REST);
        this.h.setMessage((Text)Text.literal((String)("Switch account: " + this.client.getSession().getUsername())));
    }

    private void b() {
        this.entranceFrame();
        if (this.C.enter(this.l2())) {
            this.blur();
            this.H();
            BlacklistLog.info("Menu", "Entry accepted; logo anticipation and side arc into the lockup, then the wordmark slides out from behind it while the menu staggers in", new Object[0]);
        }
    }

    private boolean l(double d, double d2) {
        MainMenuLayout.Box box = this.n.logo();
        MainMenuLayout.Box box2 = this.n.title();
        int n = Math.min(box.x(), box2.x());
        int n2 = Math.min(box.y(), box2.y());
        int n3 = Math.max(box.x() + box.width(), box2.x() + box2.width());
        int n4 = Math.max(box.y() + box.height(), box2.y() + box2.height());
        return d >= (double)n && d < (double)n3 && d2 >= (double)n2 && d2 < (double)n4;
    }

    private boolean U() {
        return this.C.active() && this.l().cinematicMenu;
    }

    private void p() {
        this.entranceFrame();
        if (!this.C.replay(this.l2())) {
            return;
        }
        this.blur();
        this.b.replay();
        this.H();
        BlacklistLog.info("Menu", "Logo clicked; rewinding the entrance to the welcome pose ({})", this.l2() ? "animated" : "reduced motion");
    }

    public boolean charTyped(CharInput charInput) {
        return super.charTyped(charInput);
    }

    public boolean keyPressed(KeyInput keyInput) {
        int n = KeyCodes.key(keyInput);
        if (Boolean.getBoolean("blacklist.launch.sequence")) {
            this.C.latch(n);
            this.b();
            return true;
        }
        if (this.C.held(n)) {
            return true;
        }
        if (!this.C.active()) {
            if (n == 257 || n == 335 || n == 32) {
                this.client.setNavigationType(GuiNavigationType.KEYBOARD_TAB);
                this.C.latch(n);
                if (this.C.waiting()) {
                    this.g.playDownSound(this.client.getSoundManager());
                    this.b();
                } else {
                    this.C.finish();
                    this.H();
                }
                return true;
            }
            if (!this.C.waiting()) {
                this.C.finish();
                this.H();
            }
            if (this.C.waiting()) {
                return true;
            }
        }
        return super.keyPressed(keyInput);
    }

    public boolean keyReleased(KeyInput keyInput) {
        return this.C.release(KeyCodes.key(keyInput)) || super.keyReleased(keyInput);
    }

    public boolean mouseClicked(Click click2, boolean bl) {
        if (Boolean.getBoolean("blacklist.launch.sequence") && !this.C.active()) {
            this.b();
            return this.C.active();
        }
        // Native widgets keep priority over the decorative character. In
        // particular this prevents the model or an overlaid glow layer from
        // swallowing Minecraft Settings and the other navigation buttons.
        if (super.mouseClicked(click2, bl)) {
            return true;
        }
        if (!this.C.active()) {
            if (KeyCodes.button(click2) == 0) {
                this.w = true;
                if (this.C.waiting()) {
                    this.g.playDownSound(this.client.getSoundManager());
                    this.b();
                } else {
                    this.C.finish();
                    this.H();
                }
            }
            return true;
        }
        if (KeyCodes.button(click2) == 0 && overDonut(click2.x(), click2.y())) {
            donutDragging = true; donutMoved = false;
            donutPressX = click2.x(); donutPressY = click2.y();
            donutGrabX = click2.x() - donutX(); donutGrabY = click2.y() - donutY();
            return true;
        }
        if (KeyCodes.button(click2) == 0 && this.b.grab(click2.x(), click2.y())) {
            this.Q = true;
            this.blur();
            return true;
        }
        if (KeyCodes.button(click2) == 0 && this.U() && this.l(click2.x(), click2.y())) {
            this.w = true;
            this.g.playDownSound(this.client.getSoundManager());
            this.p();
            return true;
        }
        return false;
    }

    public boolean mouseReleased(Click click2) {
        if (donutDragging && KeyCodes.button(click2) == 0) {
            donutDragging = false;
            if (donutMoved) MenuServices.savePreferencesLater();
            else if (overDonut(click2.x(), click2.y())) this.V(ClickGui.category(this, ModuleCategory.DONUTSMP));
            return true;
        }
        if (KeyCodes.button(click2) == 0 && this.Q) {
            this.Q = false;
            this.b.release();
            return true;
        }
        if (this.w && KeyCodes.button(click2) == 0) {
            this.w = false;
            return true;
        }
        return !this.C.active() || super.mouseReleased(click2);
    }

    public void mouseMoved(double d, double d2) {
        this.b.pointer(d, d2);
        // Screen's child-hover path is needed for keyboard focus and button
        // animation, but the model is a pointer-driven toy rather than a widget.
        super.mouseMoved(d, d2);
    }

    public boolean mouseDragged(Click click2, double d, double d2) {
        if (donutDragging) {
            donutMoved |= Math.hypot(click2.x() - donutPressX, click2.y() - donutPressY) > 4;
            if (donutMoved) {
                this.l().mainMenuDonutX = Math.clamp((click2.x() - donutGrabX - 8) / Math.max(1, this.width - donutSize() - 16), 0, 1);
                this.l().mainMenuDonutY = Math.clamp((click2.y() - donutGrabY - 8) / Math.max(1, this.height - donutSize() - 32), 0, 1);
            }
            return true;
        }
        this.b.pointer(click2.x(), click2.y());
        return this.b.held() || super.mouseDragged(click2, d, d2);
    }

    public void onDisplayed() {
        super.onDisplayed();
        BlacklistLog.info("Menu", "Main menu opened; atmosphere {}, cinematic entrance {}, quality {}", new Object[]{this.l().background.title, this.l().cinematicMenu ? "on" : "off", this.l().menuQuality});
        this.C.reconcileKeys(n -> KeyCodes.isDown(this.client.getWindow(), n));
        if (this.C.waiting()) {
            for (int n2 : new int[]{257, 335, 32}) {
                if (!KeyCodes.isDown(this.client.getWindow(), n2)) continue;
                this.C.latch(n2);
            }
        }
    }

    public void removed() {
        if (!this.C.waiting()) {
            this.C.finish();
        }
        this.Q = false;
        this.b.release(!this.C.waiting());
        super.removed();
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        return super.mouseScrolled(d, d2, d3, d4);
    }

    public boolean shouldPause() {
        return false;
    }

    private record Glyph(String text, float x, float width) {
    }
}

