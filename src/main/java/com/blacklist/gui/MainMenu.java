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
import com.blacklist.render.GlassUi;
import com.blacklist.render.Render2D;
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
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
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
    private ServerList quickServers;
    private ServerInfo quickServer;
    private boolean w;
    private boolean Q;
    private boolean S;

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
    private final com.blacklist.gui.menu.MenuLogoParticles logoParticles = new com.blacklist.gui.menu.MenuLogoParticles();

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
        this.addDrawableChild(new MainMenuButton((Text)Text.literal((String)"Client Settings"), MainMenuButton.Kind.SECONDARY, () -> this.V(ClickGui.settings(this, "Interface")), this.n.navigation(4)));
        MainMenuButton quit = this.addDrawableChild(new MainMenuButton(Text.literal("Quit Game"), MainMenuButton.Kind.QUIET, this::confirmQuit, this.n.navigation(5)));
        quit.content = ctx -> QuitConfirmationScreen.drawAction(ctx, quit.getX(), quit.getY(), quit.getWidth(), quit.getHeight(), "Quit Game", "power", quit.isHovered(), false, quit.opacity());
        String[] navIcons = {"box", "servers", "crown", "settings", "settings", "power"};
        int navIndex = 0;
        for (var element : children()) if (element instanceof MainMenuButton button) {
            final int index = navIndex++;
            if (index < navIcons.length) button.content = ctx -> com.blacklist.gui.menu.HomeMenuStyle.action(ctx,
                    button.getX(), button.getY(), button.getWidth(), button.getHeight(), button.getMessage().getString(),
                    navIcons[index], button.highlight(), index == 4 || index == 5, button.opacity());
        }
        String[] chipLabels = {"Mods", "Wardrobe", "Changelog"};
        Runnable[] chipActions = {
                () -> this.V(new ClickGui()),
                () -> this.V(new com.blacklist.gui.CharacterSelectScreen(this)),
                () -> this.V(ClickGui.settings(this, "Updates"))
        };
        for (int chipIndex = 0; chipIndex < chipLabels.length; chipIndex++) {
            final String label = chipLabels[chipIndex];
            MainMenuButton chip = new MainMenuButton(Text.literal(label), MainMenuButton.Kind.QUIET, chipActions[chipIndex], this.n.chip(chipIndex));
            this.addDrawableChild(chip);
            chip.content = ctx -> this.drawChip(ctx, chip, label);
        }
        MenuPlayerPresentation.Layout layout = MenuPlayerPreview.layout(this.n);
        this.h = (MainMenuButton)this.addDrawableChild(new MainMenuButton((Text)Text.literal((String)("Switch account: " + this.client.getSession().getUsername())), MainMenuButton.Kind.SESSION, () -> this.client.setScreen(new OfflineAccountScreen(this, null)), this.n.playerRow()));
        this.h.content = drawContext -> {
            int x = this.h.getX(), y = this.h.getY(), w = this.h.getWidth(), hgt = this.h.getHeight();
            String name = this.client.getSession().getUsername();
            double op = this.h.opacity();
            FontManager.uiDraw(drawContext, "Player:", x + 2, y + 4, ColorUtil.alpha(0xFF9A97A5, op), FontManager.Role.HELP);
            int pw = FontManager.uiWidth("Player: ", FontManager.Role.HELP);
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(name, Math.max(10, w - pw - 26), FontManager.Role.BODY), x + 2 + pw, y + 3, ColorUtil.alpha(0xFFF0EDF5, op), FontManager.Role.BODY);
            UiIcons.draw(drawContext, UiIcons.named("chevron-down"), x + w - 13, y + (hgt - 9) / 2, 9, ColorUtil.alpha(0xFFC3BBCE, op));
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
        // Bottom quick bar: Resource Packs / Shaders / Screenshots / Music / Support.
        String[] barLabels = {"Resource Packs", "Shaders", "Screenshots", "Wallpaper", "Accounts", "Support"};
        String[] barIcons = {"folder", "sparkles", "eye", "paintbrush", "user", "shield"};
        Runnable[] barActions = {
                () -> this.client.setScreen(new MenuResourcePacksScreen((Screen)this)),
                () -> this.client.setScreen(new MenuShadersScreen((Screen)this)),
                () -> this.client.setScreen(new MenuScreenshotsScreen((Screen)this)),
                () -> this.client.setScreen(new MenuWallpaperScreen((Screen)this)),
                () -> this.client.setScreen(new OfflineAccountScreen((Screen)this, null)),
                () -> this.V(ClickGui.settings(this, "Home"))
        };
        FontManager.Role barRole = FontManager.Role.MODULE;
        int barPad = 44, barGap = 8;
        int[] barWidths = new int[barLabels.length];
        int barTotal = 0;
        for (int i = 0; i < barLabels.length; i++) {
            barWidths[i] = (int) Math.ceil(FontManager.uiWidth(barLabels[i], barRole) * 1.3) + barPad;
            barTotal += barWidths[i] + barGap;
        }
        if (barTotal - barGap > this.width - 16) {
            barRole = FontManager.Role.HELP;
            barPad = 30;
            barGap = 6;
            barTotal = 0;
            for (int i = 0; i < barLabels.length; i++) {
                barWidths[i] = (int) Math.ceil(FontManager.uiWidth(barLabels[i], barRole) * 1.3) + barPad;
                barTotal += barWidths[i] + barGap;
            }
        }
        int pillTextX = 30;
        if (barTotal - barGap > this.width - 16) {
            barLabels = new String[]{"Packs", "Shaders", "Shots", "Wallpaper", "Accounts", "Support"};
            barPad = 20;
            barGap = 4;
            pillTextX = 24;
            barTotal = 0;
            for (int i = 0; i < barLabels.length; i++) {
                barWidths[i] = (int) Math.ceil(FontManager.uiWidth(barLabels[i], barRole) * 1.3) + barPad;
                barTotal += barWidths[i] + barGap;
            }
        }
        if (barTotal - barGap > this.width - 16) {
            int avail = this.width - 16 - barGap * (barLabels.length - 1);
            int sum = 0;
            for (int w : barWidths) sum += w;
            if (sum > avail && avail > 0) {
                barTotal = 0;
                for (int i = 0; i < barLabels.length; i++) {
                    barWidths[i] = Math.max(52, barWidths[i] * avail / sum);
                    barTotal += barWidths[i] + barGap;
                }
            }
        }
        final FontManager.Role pillRole = barRole;
        final int pillTextXFinal = pillTextX;
        int barX = Math.max(4, (this.width - (barTotal - barGap)) / 2);
        int barY = this.height - 38;
        for (int i = 0; i < barLabels.length; i++) {
            final String label = barLabels[i];
            final String icon = barIcons[i];
            MainMenuButton pill = new MainMenuButton(Text.literal(label), MainMenuButton.Kind.QUIET, barActions[i], new MainMenuLayout.Box(barX, barY, barWidths[i], 26));
            this.addDrawableChild(pill);
            pill.content = ctx -> this.drawBottomPill(ctx, pill, label, icon, pillRole, pillTextXFinal);
            barX += barWidths[i] + barGap;
        }
        // QUICK CONNECT panel (top-right): first saved server + connect/add/remove.
        // Compresses next to the home panel on narrow windows; hidden only
        // on very small ones where there is no room for both.
        this.quickServers = new ServerList(this.client);
        try {
            this.quickServers.loadFile();
        } catch (RuntimeException ignored) {
        }
        this.refreshQuickServer();
        if (this.width >= 400) {
            int qw = this.quickWidth();
            int qx = this.width - 16 - qw, qy = 16;
            int connectW = qw - 110;
            MainMenuButton connectBtn = new MainMenuButton(Text.literal("CONNECT"), MainMenuButton.Kind.PRIMARY, this::quickConnect, new MainMenuLayout.Box(qx + 8, qy + 54, connectW, 24));
            this.addDrawableChild(connectBtn);
            connectBtn.content = ctx -> this.drawQuickButton(ctx, connectBtn, "CONNECT", true);
            MainMenuButton addBtn = new MainMenuButton(Text.literal("+ Add"), MainMenuButton.Kind.QUIET, this::quickAdd, new MainMenuLayout.Box(qx + 14 + connectW, qy + 54, 54, 24));
            this.addDrawableChild(addBtn);
            addBtn.content = ctx -> this.drawQuickButton(ctx, addBtn, "+ Add", false);
            MainMenuButton trashBtn = new MainMenuButton(Text.literal("Remove server"), MainMenuButton.Kind.QUIET, this::quickRemove, new MainMenuLayout.Box(qx + 74 + connectW, qy + 54, 26, 24));
            this.addDrawableChild(trashBtn);
            trashBtn.content = ctx -> this.drawTrashGlyph(ctx, trashBtn);
        }
        MenuWallpaperScreen.ensureBundledWallpaper(this.client);
        this.H();
        BlacklistLog.debug("Menu", "Text navigation initialized at {}x{}; bordered labels, Realms under Multiplayer, direct Minecraft options", this.width, this.height);
    }

    /** Exercise production pointer paths without executing the destructive quit action. */
    public void reviewHomeInput() {
        if (!Boolean.getBoolean("blacklist.smoke.review")) throw new IllegalStateException("Review only");
        // The floating Donut launcher was removed; only native navigation remains.
        if (children().stream().filter(c -> c instanceof MainMenuButton).count() < 6)
            throw new IllegalStateException("Home navigation missing");
        var click = new Click(0, 0, new net.minecraft.client.input.MouseInput(0, 0));
        var quit = this.j.stream().filter(b -> b.getMessage().getString().equals("Quit Game")).findFirst().orElseThrow();
        click = new Click(quit.getX() + quit.getWidth() / 2.0, quit.getY() + quit.getHeight() / 2.0,
                new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(click, false); this.mouseReleased(click);
        for (int count = 0; count < 12 && !(this.client.currentScreen instanceof net.minecraft.client.gui.screen.ConfirmScreen); count++) this.tick();
        if (!(this.client.currentScreen instanceof net.minecraft.client.gui.screen.ConfirmScreen))
            throw new IllegalStateException("Quit confirmation did not open");
        BlacklistLog.info("Review", "Home navigation and custom Quit confirmation input passed; no Donut launcher");
    }

    private void confirmQuit() {
        this.client.setScreen(new QuitConfirmationScreen(this));
    }

    private void drawMenuIdentity(DrawContext ctx, int mx, int my) {
        // Retired: the panel layout carries the engine footer and the
        // top-right corner now hosts QUICK CONNECT.
    }

    private void drawPhotoPanel(DrawContext ctx) {
        MainMenuLayout.Box p = this.n.panel();
        GlassUi.round(ctx, p.x(), p.y(), p.width(), p.height(), 10, 0xE6191922);
        RoundedUi.rim(ctx, p.x(), p.y(), p.width(), p.height(), 10, 0xFF55516A, 0xFF26242F);
        MainMenuLayout.Box logo = this.n.logo();
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, MenuScene.logo(), logo.x(), logo.y(), 0.0f, 0.0f, logo.width(), logo.height(), 64, 64, 64, 64, -1);
        MainMenuLayout.Box title = this.n.title();
        FontManager.uiDraw(ctx, "BlackList Client", title.x(), title.y() + 8, 0xFFF2F0F7, FontManager.Role.TITLE);
        FontManager.uiDraw(ctx, "Minecraft 1.21.11 | BlackList Engine", p.x() + 12, p.y() + p.height() - 22, 0xFF8E8A9C, FontManager.Role.HELP);
    }

    private int quickWidth() {
        int panelRight = this.n.panel().x() + this.n.panel().width();
        return Math.max(180, Math.min(232, this.width - 16 - panelRight - 12));
    }

    private void drawQuickConnect(DrawContext ctx) {
        if (this.width < 400) return;
        int qw = this.quickWidth();
        int qx = this.width - 16 - qw, qy = 16;
        GlassUi.round(ctx, qx, qy, qw, 88, 10, 0xE61B1B21);
        RoundedUi.rim(ctx, qx, qy, qw, 88, 10, 0xFF4E4A5C, 0xFF23222B);
        FontManager.uiDraw(ctx, "QUICK CONNECT", qx + 12, qy + 10, 0xFF8E8A9C, FontManager.Role.HELP);
        String name = this.quickServer == null ? "No servers saved" : this.quickServer.name;
        FontManager.uiDraw(ctx, FontManager.uiEllipsis(name, qw - 24, FontManager.Role.BODY), qx + 12, qy + 24, 0xFFF2F0F7, FontManager.Role.BODY);
        String sub;
        if (this.quickServer == null) {
            sub = "Press + Add to add a server";
        } else {
            String ping = this.quickServer.ping > 0 ? this.quickServer.ping + " ms" : "Not pinged yet";
            String players = this.quickServer.playerCountLabel == null ? "" : this.quickServer.playerCountLabel.getString();
            sub = players.isEmpty() ? ping : ping + " \u2022 " + players;
        }
        FontManager.uiDraw(ctx, FontManager.uiEllipsis(sub, qw - 24, FontManager.Role.HELP), qx + 12, qy + 38, 0xFF9A97A5, FontManager.Role.HELP);
    }

    private void drawChip(DrawContext ctx, MainMenuButton button, String label) {
        int x = button.getX(), y = button.getY(), w = button.getWidth(), h = button.getHeight();
        double hov = button.highlight(), op = button.opacity();
        GlassUi.round(ctx, x, y, w, h, 6, ColorUtil.alpha(0xB3222229, op));
        RoundedUi.rim(ctx, x, y, w, h, 6, ColorUtil.alpha(0xFF55525F, op * (.5 + .5 * hov)), ColorUtil.alpha(0xFF2A2933, op));
        int tw = FontManager.uiWidth(label, FontManager.Role.HELP);
        FontManager.uiDraw(ctx, label, x + (w - tw) / 2, y + (h - 10) / 2, ColorUtil.alpha(0xFFE8E5F0, op), FontManager.Role.HELP);
    }

    private void drawBottomPill(DrawContext ctx, MainMenuButton button, String label, String icon, FontManager.Role role, int textX) {
        int x = button.getX(), y = button.getY(), w = button.getWidth(), h = button.getHeight();
        double hov = button.highlight(), op = button.opacity();
        GlassUi.round(ctx, x, y, w, h, 13, ColorUtil.alpha(0xCC1D1D24, op));
        RoundedUi.rim(ctx, x, y, w, h, 13, ColorUtil.alpha(0xFF55525F, op * (.5 + .5 * hov)), ColorUtil.alpha(0xFF2A2933, op));
        int ink = ColorUtil.alpha(0xFFD8D4E2, op);
        UiIcons.draw(ctx, UiIcons.named(icon), x + Math.max(4, textX - 18), y + (h - 12) / 2, 12, ink);
        FontManager.uiDraw(ctx, label, x + textX, y + (role == FontManager.Role.MODULE ? (h - 10) / 2 : (h - 9) / 2), ColorUtil.alpha(0xFFF0EDF5, op), role);
    }

    private void drawQuickButton(DrawContext ctx, MainMenuButton button, String label, boolean accent) {
        int x = button.getX(), y = button.getY(), w = button.getWidth(), h = button.getHeight();
        double hov = button.highlight(), op = button.opacity();
        GlassUi.round(ctx, x, y, w, h, 6, ColorUtil.alpha(accent ? 0xE633323E : 0xB3222229, op));
        RoundedUi.rim(ctx, x, y, w, h, 6, ColorUtil.alpha(accent ? 0xFF6E6890 : 0xFF55525F, op * (.55 + .45 * hov)), ColorUtil.alpha(0xFF26242F, op));
        int tw = FontManager.uiWidth(label, FontManager.Role.HELP);
        FontManager.uiDraw(ctx, label, x + (w - tw) / 2, y + (h - 10) / 2, ColorUtil.alpha(0xFFF2F0F7, op), FontManager.Role.HELP);
    }

    private void drawTrashGlyph(DrawContext ctx, MainMenuButton button) {
        int x = button.getX(), y = button.getY(), w = button.getWidth(), h = button.getHeight();
        double hov = button.highlight(), op = button.opacity();
        GlassUi.round(ctx, x, y, w, h, 6, ColorUtil.alpha(0xB3222229, op));
        RoundedUi.rim(ctx, x, y, w, h, 6, ColorUtil.alpha(0xFF55525F, op * (.5 + .5 * hov)), ColorUtil.alpha(0xFF2A2933, op));
        int ink = ColorUtil.alpha(0xFFF0B8C8, op);
        float cx = x + w / 2.0f;
        Render2D.line(ctx, cx - 5, y + 7, cx + 5, y + 7, 1.1f, ink);
        Render2D.line(ctx, cx - 2, y + 5, cx + 2, y + 5, 1.1f, ink);
        Render2D.line(ctx, cx - 4, y + 7, cx - 3, y + h - 7, 1.1f, ink);
        Render2D.line(ctx, cx + 4, y + 7, cx + 3, y + h - 7, 1.1f, ink);
        Render2D.line(ctx, cx - 3, y + h - 7, cx + 3, y + h - 7, 1.1f, ink);
    }

    private void refreshQuickServer() {
        this.quickServer = this.quickServers != null && this.quickServers.size() > 0 ? this.quickServers.get(0) : null;
    }

    private void quickConnect() {
        if (this.quickServer == null) return;
        ConnectScreen.connect((Screen)this, this.client, ServerAddress.parse(this.quickServer.address), this.quickServer, false, null);
    }

    private void quickAdd() {
        if (this.quickServers == null) return;
        this.client.setScreen(new QuickAddServerScreen((Screen)this, this.quickServers, servers -> {
            this.quickServers.saveFile();
            this.refreshQuickServer();
        }));
    }

    private void quickRemove() {
        if (this.quickServer == null || this.quickServers == null) return;
        this.quickServers.remove(this.quickServer);
        this.quickServers.saveFile();
        this.refreshQuickServer();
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
            // Living BL particle mark above the wordmark (FixVisual-style, BlackList-made).
            MainMenuLayout.Box titleBox = this.n.title();
            if (titleBox != null && this.logoParticles != null) {
                int pcx = titleBox.x() + titleBox.width() / 2;
                int pcy = titleBox.y() - 34;
                try {
                    this.logoParticles.draw(drawContext, pcx, pcy, 1.5f, n, n2, wordmark.alpha());
                } catch (RuntimeException ignored) {
                }
            }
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
        // No character preview on the home screen: the photo-style layout
        // keeps only the landscape backdrop behind the panel.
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
        if (this.n != null) {
            this.drawPhotoPanel(drawContext);
            this.drawQuickConnect(drawContext);
        }
        super.render(drawContext, bl ? n : -1, bl ? n2 : -1, f);
        // (carried character layer removed with the preview)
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
                        .filter(button -> button.getMessage().getString().equals("Client Settings"))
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
        float scale = this.n.height() < 260 ? .85f : 1.65f;
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)wordmark.x(), (float)(box.y() + wordmark.lift()));
            drawContext.getMatrices().scale(scale, scale);
            FontManager.draw(drawContext, "BLACKLIST", 0, 0, ColorUtil.alpha(0xFFF2F0F8, wordmark.alpha()), FontManager.Weight.SEMIBOLD);
            drawContext.getMatrices().scale(2f / 3, 2f / 3);
            FontManager.draw(drawContext, "C L I E N T", 0, 20, ColorUtil.alpha(0xFFB885F5, wordmark.alpha()), FontManager.Weight.MEDIUM);
        } finally { drawContext.getMatrices().popMatrix(); }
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
        this.h.visible = this.h.active = (bl = this.C.active());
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

