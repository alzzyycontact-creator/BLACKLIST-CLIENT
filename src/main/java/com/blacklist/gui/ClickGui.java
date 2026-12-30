/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.TitleScreen
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 *  org.joml.Vector2f
 */
package com.blacklist.gui;

import com.blacklist.config.SignatureMode;
import com.blacklist.config.MenuPreferences;
import com.blacklist.config.UiState;
import com.blacklist.control.InputBinding;
import com.blacklist.control.KeyCodes;
import com.blacklist.gui.ClickGuiAccount;
import com.blacklist.gui.ClickGuiExit;
import com.blacklist.gui.ClickGuiMotion;
import com.blacklist.gui.ClickGuiViewport;
import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.HudEditorScreen;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.ModuleCategory;
import com.blacklist.gui.ModuleInspector;
import com.blacklist.gui.ModuleSearch;
import com.blacklist.gui.PlatformScreen;
import com.blacklist.gui.SettingsView;
import com.blacklist.gui.SkyControls;
import com.blacklist.gui.WorkspaceHost;
import com.blacklist.gui.WorkspaceLayout;
import com.blacklist.gui.WorkspaceView;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.ComponentScreen;
import com.blacklist.gui.component.FavoriteControl;
import com.blacklist.gui.component.SectionHeading;
import com.blacklist.gui.component.SettingControl;
import com.blacklist.gui.component.TextField;
import com.blacklist.gui.menu.MenuMotion;
import com.blacklist.gui.menu.MenuPopupMotion;
import com.blacklist.gui.menu.PlayerAvatar;
import com.blacklist.module.Module;
import com.blacklist.platform.ClientVersion;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.GuiAurora;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModuleRowStyle;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiOpacity;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class ClickGui
extends ComponentScreen
implements WorkspaceHost {
    private final Screen s;
    private final List<Button> Q = new ArrayList<Button>();
    private final List<Button> G = new ArrayList<Button>();
    private final Map<Button, Module> E = new IdentityHashMap<Button, Module>();
    private final Map<Button, FavoriteControl> y = new IdentityHashMap<Button, FavoriteControl>();
    private final Map<Button, SectionHeading> Z = new IdentityHashMap<Button, SectionHeading>();
    private int W;
    private boolean g;
    private boolean U;
    private long I;
    private final ModuleInspector X = new ModuleInspector();
    private final SettingsView J = new SettingsView();
    private PlatformScreen r;
    private WorkspaceView O;
    private WorkspaceLayout h;
    private ClickGuiViewport w;
    private ModuleCategory R;
    private int C;
    private Module i;
    private String e = "Modules";
    private String F = "";
    private String p = "";
    private boolean S;
    private boolean l;
    private boolean d;
    private static ClickGui x;
    private Object j;
    private ClickGuiExit k;
    private int c;
    private int b;
    private double K;
    private double L = 1.0;
    private boolean n;
    private boolean u;
    private boolean D;
    private final Animation v = new Animation(0.0);
    private final Animation t = new Animation(1.0);
    private TextField Y;
    private Button m;
    private Button z;
    private Button B;
    private final PlayerAvatar A = new PlayerAvatar();
    private final Animation T = new Animation(0.0);
    private final Animation o = new Animation(0.0);
    private final Animation q = new Animation(0.0);
    private final Animation f = new Animation(0.0);
    private boolean P;
    private boolean N;
    private boolean V;
    private MenuPopupMotion M;
    private final Matrix3x2f H = new Matrix3x2f();
    private final ModernGuiController modern = new ModernGuiController(new ModernGuiController.Bridge(){

        @Override
        public int viewportWidth() {
            return ClickGui.this.w == null ? ClickGui.this.width : ClickGui.this.w.width();
        }

        @Override
        public int viewportHeight() {
            return ClickGui.this.w == null ? ClickGui.this.height : ClickGui.this.w.height();
        }

        @Override
        public ModuleCategory category() {
            return ClickGui.this.R;
        }

        @Override
        public void setCategory(ModuleCategory category) {
            ClickGui.this.g(category);
        }

        @Override
        public List<ModuleCategory> visibleCategories() {
            return ModuleCategory.shown();
        }

        @Override
        public List<Module> modulesFor(ModuleCategory category, String query) {
            return category.modules(MenuServices.getInterfaceModules(), query, MenuServices.preferences());
        }

        @Override
        public int totalEnabledCount() {
            int count = 0;
            for (Module mod : MenuServices.getInterfaceModules()) {
                if (mod.isEnabled()) {
                    count++;
                }
            }
            return count;
        }

        @Override
        public String page() {
            return ClickGui.this.e;
        }

        @Override
        public void openPage(String page) {
            if ("HUD Editor".equals(page)) {
                ClickGui.this.openHudEditor();
            } else {
                ClickGui.this.r(page);
            }
        }

        @Override
        public Module selectedModule() {
            return ClickGui.this.i;
        }

        @Override
        public void selectModule(Module module) {
            if (module == null) {
                ClickGui.this.closeSelection();
                return;
            }
            boolean firstOpen = ClickGui.this.i == null;
            boolean changed = ClickGui.this.i != module;
            ClickGui.this.D = false;
            ClickGui.this.i = module;
            if (firstOpen || ClickGui.this.X.frame == null) {
                ClickGui.this.X.embed(ClickGui.this, ClickGui.this.h);
            }
            if (changed) {
                ClickGui.this.X.select(module);
            }
            ClickGui.this.o.reset(1.0);
        }

        @Override
        public TextField searchField() {
            return ClickGui.this.Y;
        }

        @Override
        public String searchQuery() {
            return ClickGui.this.F;
        }

        @Override
        public ModuleInspector inspector() {
            return ClickGui.this.X;
        }

        @Override
        public WorkspaceView activePageView() {
            return ClickGui.this.O;
        }

        @Override
        public void toggleTheme() {
            MenuPreferences prefs = MenuServices.preferences();
            prefs.clickGuiLight = !prefs.clickGuiLight;
            ClickGui.this.U = true;
            ClickGui.this.d2();
        }

        @Override
        public void toggleSignatureMode() {
            ClickGui.this.U();
        }

        @Override
        public void closeGui() {
            ClickGui.this.close();
        }
    });

    private boolean isModern() {
        return ModernGuiController.isModernLayout(MenuServices.preferences());
    }

    void appearanceHome() {
        if (!ClientAppearanceReview.enabled()) throw new IllegalStateException("Review only");
        this.n = true;
        this.F = "";
        this.Y.value = "";
        this.r("Modules");
        this.modern.reviewHome(true);
    }

    void appearanceSearch(String query) {
        if (!ClientAppearanceReview.enabled()) throw new IllegalStateException("Review only");
        this.Y.value = "";
        this.Y.focused = true;
        this.Y.paste(query);
    }

    void appearanceClick(String target, int button) {
        if (!ClientAppearanceReview.enabled()) throw new IllegalStateException("Review only");
        double[] xy = this.modern.appearancePoint(target);
        Vector2f point = this.H.transformPosition((float)xy[0], (float)xy[1], new Vector2f());
        Click click = new Click(point.x, point.y, new net.minecraft.client.input.MouseInput(button, 0));
        this.mouseClicked(click, false);
        this.mouseReleased(click);
    }

    void appearanceDragPlayer() {
        if (!ClientAppearanceReview.enabled()) throw new IllegalStateException("Review only");
        double[] xy = this.modern.appearancePoint("player");
        float before = this.modern.appearancePlayerYaw();
        Vector2f from = this.H.transformPosition((float)xy[0], (float)xy[1], new Vector2f());
        Vector2f to = this.H.transformPosition((float)xy[0] + 45, (float)xy[1], new Vector2f());
        Click down = new Click(from.x, from.y, new net.minecraft.client.input.MouseInput(0,0));
        Click drag = new Click(to.x, to.y, new net.minecraft.client.input.MouseInput(0,0));
        this.mouseClicked(down,false); this.mouseDragged(drag,to.x-from.x,to.y-from.y); this.mouseReleased(drag);
        if (Math.abs(this.modern.appearancePlayerYaw()-before)<10) throw new IllegalStateException("Player drag did not rotate the real preview");
        BlacklistLog.info("AppearanceReview", "PASS: player rotated through actual transformed screen drag");
    }

    void appearanceDragNumber(String name) {
        if (!ClientAppearanceReview.enabled()) throw new IllegalStateException("Review only");
        var control = (SettingControl)this.X.content.stream().filter(c -> c instanceof SettingControl sc && sc.appearanceNumberNamed(name)).findFirst().orElseThrow();
        this.X.focusChanged(control);
        double before = control.appearanceNumberValue();
        var from = this.H.transformPosition(control.appearanceSliderX(.2),control.appearanceSliderY(),new Vector2f());
        var to = this.H.transformPosition(control.appearanceSliderX(.8),control.appearanceSliderY(),new Vector2f());
        var down = new Click(from.x,from.y,new net.minecraft.client.input.MouseInput(0,0));
        var drag = new Click(to.x,to.y,new net.minecraft.client.input.MouseInput(0,0));
        this.mouseClicked(down,false);this.mouseDragged(drag,to.x-from.x,to.y-from.y);this.mouseReleased(drag);
        if (Math.abs(control.appearanceNumberValue()-before)<1) throw new IllegalStateException("Real drawer slider input did not change "+name);
        BlacklistLog.info("AppearanceReview","PASS: real transformed module slider drag {}: {} -> {}",name,before,control.appearanceNumberValue());
    }

    void appearanceChoosePhoto(String name) {
        if (!ClientAppearanceReview.enabled()) throw new IllegalStateException("Review only");
        var photo = com.blacklist.module.modules.render.MenuWallpaper.getInstance();
        var control = (SettingControl)this.J.content.stream().filter(c -> c instanceof SettingControl sc && sc.appearanceModeNamed("Photo")).findFirst().orElseThrow();
        this.J.smokeReveal(control);
        var point=this.H.transformPosition(control.x+control.width*.75f,control.y+control.height/2f,new Vector2f());
        var open=new Click(point.x,point.y,new net.minecraft.client.input.MouseInput(0,0));
        this.mouseClicked(open,false);this.mouseReleased(open);this.J.layout();
        if (!control.popupOpen()) throw new IllegalStateException("Photo popup did not open via real input");
        int index=photo.imageNames().indexOf(name);
        if (index<0) throw new IllegalStateException("Missing test photo "+name);
        var option=this.H.transformPosition(control.smokeOptionX(),control.smokeOptionY(index),new Vector2f());
        var select=new Click(option.x,option.y,new net.minecraft.client.input.MouseInput(0,0));
        this.mouseClicked(select,false);this.mouseReleased(select);
        if (!name.equals(photo.selectedImage())) throw new IllegalStateException("Real photo popup selection failed");
        BlacklistLog.info("AppearanceReview","PASS: photo chosen through actual GUI-only popup");
    }

    void appearanceEscape() {
        if (!ClientAppearanceReview.enabled()) throw new IllegalStateException("Review only");
        this.keyPressed(new KeyInput(256, 0, 0));
    }

    double[] appearanceWindow() {
        var a = this.H.transformPosition((float)this.modern.windowX(), (float)this.modern.windowY(), new Vector2f());
        var b = this.H.transformPosition((float)(this.modern.windowX() + this.modern.windowWidth()), (float)(this.modern.windowY() + this.modern.windowHeight()), new Vector2f());
        return new double[]{a.x, a.y, b.x, b.y};
    }

    boolean appearanceInspectorVisible() { return this.modern.appearanceInspectorVisible(); }

    public void smokeModernShowcase() {
        this.modern.smokeShowcaseInteraction();
    }

    public void smokeExpandInline(Module module) {
        this.modern.expandForSmoke(module);
    }

    /** Verify that Panel Menu provides a path back to the shared settings workspace. */
    public void smokePanelSettingsButton() {
        if (!Boolean.getBoolean("blacklist.smoke.world") || !ModernGuiController.isCillopsLayout(MenuServices.preferences()))
            throw new IllegalStateException("Panel settings smoke unavailable");
        var point = this.H.transformPosition(this.modern.windowX() + this.modern.windowWidth() - 38f,
                this.modern.windowY() + 15f, new Vector2f());
        var click = new Click(point.x, point.y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(click, false);
        this.mouseReleased(click);
        if (!settingsWorkspaceVisible()) throw new IllegalStateException("Panel Menu settings button did not open Settings");
        BlacklistLog.info("Smoke", "Panel Menu settings button opened Settings");
    }

    /** Open the new bot's inspector for the world screenshot coverage. */
    public void smokeMaceBotSettings() {
        if (!Boolean.getBoolean("blacklist.smoke.world") || !this.isModern()) throw new IllegalStateException("Mace settings smoke unavailable");
        this.modern.smokeOpenMaceBotSettings();
    }

    /** Verify that Panel Menu columns dragged in the UI survive a profile save/load. */
    public void smokePanelColumnsPersist() {
        if (!Boolean.getBoolean("blacklist.smoke.world") || this.modern == null) throw new IllegalStateException("Panel columns smoke unavailable");
        this.modern.smokeDragFirstColumn();
        var prefs = MenuServices.preferences();
        com.google.gson.JsonObject saved = prefs.save();
        var loaded = com.blacklist.config.MenuPreferences.load(saved);
        // int[] values are compared by content: Map.equals would compare identities.
        if (!prefs.panelColumns.keySet().equals(loaded.panelColumns.keySet())) {
            throw new IllegalStateException("Panel Menu column categories did not survive save/load");
        }
        for (var entry : prefs.panelColumns.entrySet()) {
            if (!java.util.Arrays.equals(entry.getValue(), loaded.panelColumns.get(entry.getKey()))) {
                throw new IllegalStateException("Panel Menu column positions did not survive save/load: " + entry.getKey());
            }
        }
        if (prefs.panelColumns.isEmpty()) {
            throw new IllegalStateException("Panel Menu columns were never persisted after a drag");
        }
        BlacklistLog.info("Smoke", "Panel Menu column positions survived profile save/load");
    }

    /** Exercise the rendered switch hit zone through the real GUI transform. */
    public void smokeModernModuleInput() {
        if (!Boolean.getBoolean("blacklist.smoke.world") || !this.isModern()) throw new IllegalStateException("Modern input smoke unavailable");
        Module module = this.modern.smokeModuleToggleTarget();
        boolean before = module.isEnabled();
        double[] point = this.modern.smokeModuleTogglePoint();
        var transformed = this.H.transformPosition((float) point[0], (float) point[1], new Vector2f());
        var click = new Click(transformed.x, transformed.y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(click, false);
        this.mouseReleased(click);
        if (module.isEnabled() == before) throw new IllegalStateException("Modern ClickGUI module switch did not receive input");
        this.mouseClicked(click, false);
        this.mouseReleased(click);
        if (module.isEnabled() != before) throw new IllegalStateException("Modern ClickGUI module switch did not restore state");
        BlacklistLog.info("Smoke", "Modern ClickGUI module switch hit zone passed");
    }

    public ClickGui() {
        this((Screen)null);
    }

    public ClickGui(Screen screen2) {
        super("Blacklist client");
        this.s = screen2;
        this.R = MenuServices.preferences().moduleFavoritesOpen ? ModuleCategory.FAVORITES : ModuleCategory.restore(UiState.category);
    }

    public void mainMenuPopup() {
        this.M = new MenuPopupMotion();
    }

    public static ClickGui configs(Screen screen2, String string, boolean bl) {
        ClickGui clickGui = new ClickGui(screen2);
        clickGui.n = true;
        clickGui.e = "Configs";
        clickGui.r = new PlatformScreen(clickGui);
        if (string != null) {
            clickGui.r.profiles.selectedLocal = string;
        }
        clickGui.r.importing = bl;
        return clickGui;
    }

    public static ClickGui marketplace(Screen screen2) {
        ClickGui clickGui = ClickGui.configs(screen2, null, false);
        clickGui.S = true;
        return clickGui;
    }

    public static ClickGui settings(Screen screen2, String string) {
        ClickGui clickGui = new ClickGui(screen2);
        clickGui.n = true;
        clickGui.e = "Settings";
        clickGui.J.section(string);
        return clickGui;
    }

    public static ClickGui smokeSwordModels(com.blacklist.module.modules.render.SwordModels module) {
        if (!Boolean.getBoolean("blacklist.smoke.world")) throw new IllegalStateException("Smoke only");
        ClickGui gui = new ClickGui();
        gui.n = true; // Do not restore the previous workspace over the smoke selection.
        gui.i = module;
        return gui;
    }

    public void smokeKnifePreviewInteraction() {
        if (!Boolean.getBoolean("blacklist.smoke.world")) throw new IllegalStateException("Smoke only");
        this.X.smokeKnifePreviewInteraction();
    }

    public boolean settingsWorkspaceVisible() { return this.e.equals("Settings") && this.O == this.J; }

    /** Exercise real transformed mouse input, not merely the attached view, in the opt-in smoke run. */
    public void smokeSettingsInteraction() {
        if (!Boolean.getBoolean("blacklist.smoke.world") || !settingsWorkspaceVisible()) throw new IllegalStateException("Settings smoke unavailable");
        this.J.layout();
        var choice = this.J.content.stream().filter(c -> c instanceof com.blacklist.gui.component.ThemeChoice).findFirst().orElseThrow();
        boolean before = MenuServices.preferences().clickGuiLight;
        float targetX = choice.x + choice.width * (before ? .75f : .25f);
        var point = this.H.transformPosition(targetX, choice.y + 15f, new Vector2f());
        var click = new Click(point.x, point.y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(click, false);
        this.mouseReleased(click);
        if (MenuServices.preferences().clickGuiLight == before) throw new IllegalStateException("Settings mouse click did not change the theme");
        var restorePoint = this.H.transformPosition(choice.x + choice.width * (before ? .25f : .75f), choice.y + 15f, new Vector2f());
        var restore = new Click(restorePoint.x, restorePoint.y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(restore, false);
        this.mouseReleased(restore);
        if (MenuServices.preferences().clickGuiLight != before) throw new IllegalStateException("Settings theme could not be restored");
        var color = (com.blacklist.gui.component.SettingControl)this.J.content.stream()
                .filter(c -> c instanceof com.blacklist.gui.component.SettingControl sc && sc.smokeColorPrimary()).findFirst().orElseThrow();
        int original = color.smokeColor();
        var openPoint = this.H.transformPosition(color.x + color.width / 2f, color.y + color.height / 2f, new Vector2f());
        var open = new Click(openPoint.x, openPoint.y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(open, false); this.mouseReleased(open);
        this.J.layout();
        if (!color.popupOpen()) throw new IllegalStateException("Color popup did not open");
        var start = this.H.transformPosition(color.smokePopupX(.15), color.smokePopupY(2), new Vector2f());
        var end = this.H.transformPosition(color.smokePopupX(.85), color.smokePopupY(2), new Vector2f());
        var down = new Click(start.x, start.y, new net.minecraft.client.input.MouseInput(0, 0));
        var drag = new Click(end.x, end.y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(down, false); int atStart = color.smokeColor();
        this.mouseDragged(drag, end.x - start.x, end.y - start.y);
        this.mouseReleased(drag);
        if (color.smokeColor() == atStart) throw new IllegalStateException("Color slider did not respond to dragging");
        color.closePopup(); color.smokeRestoreColor(original);

        // Change the menu through the actual visible Settings control and popup.
        var menu = (com.blacklist.gui.component.SettingControl)this.J.content.stream()
                .filter(c -> c instanceof com.blacklist.gui.component.SettingControl sc && sc.smokeMenuSelector())
                .findFirst().orElseThrow();
        this.J.smokeReveal(menu);
        var menuPoint = this.H.transformPosition(menu.x + menu.width / 2f, menu.y + menu.height / 2f, new Vector2f());
        var menuClick = new Click(menuPoint.x, menuPoint.y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(menuClick, false); this.mouseReleased(menuClick);
        this.J.layout();
        if (!menu.popupOpen()) throw new IllegalStateException("ClickGUI menu selector did not open");
        var panelPoint = this.H.transformPosition(menu.smokeOptionX(), menu.smokeOptionY(1), new Vector2f());
        var panelClick = new Click(panelPoint.x, panelPoint.y, new net.minecraft.client.input.MouseInput(0, 0));
        this.mouseClicked(panelClick, false); this.mouseReleased(panelClick);
        if (!"Panel Menu".equals(MenuServices.preferences().clickGuiLayout))
            throw new IllegalStateException("ClickGUI menu selector did not select Panel Menu");
        MenuServices.preferences().clickGuiLayout = "Classic Menu";
        BlacklistLog.info("Smoke", "ClickGUI settings selector switched to Panel Menu");
    }

    public static ClickGui hud(Screen screen2, HudOverlay.Element element) {
        ClickGui clickGui = ClickGui.settings(screen2, "HUD");
        clickGui.J.overlay(element);
        return clickGui;
    }

    @Override
    public MinecraftClient client() {
        return this.client;
    }

    @Override
    public Screen screen() {
        return this;
    }

    @Override
    public int viewportWidth() {
        return this.width;
    }

    @Override
    public int viewportHeight() {
        return this.height;
    }

    @Override
    public boolean embeds(WorkspaceView workspaceView) {
        return this.O == workspaceView;
    }

    @Override
    public void close() {
        if (this.u) {
            return;
        }
        if (this.O != null) {
            this.O.suspend();
        }
        this.X.blurFocus();
        GuiSounds.play(GuiSounds.Cue.CLOSE);
        this.u = true;
        this.T.to(0.0, this.C());
        if (MenuServices.worldMenuCloses(this)) {
            return;
        }
        this.j = this.client.world;
        x = this;
        this.k = this.d();
        if (MenuServices.isMainMenu(this.s) && !MenuServices.preferences().customMenu) {
            BlacklistLog.info("GUI", "Custom main menu disabled; returning to the vanilla title screen", new Object[0]);
            this.client.setScreen((Screen)new TitleScreen());
        } else {
            this.client.setScreen(this.s);
        }
    }

    private int C() {
        return MenuServices.preferences().clickGuiDuration;
    }

    private ClickGuiExit d() {
        Object object;
        MenuPreferences menuPreferences = MenuServices.preferences();
        String string = menuPreferences.clickGuiCloseAnimation;
        if (string.equals("Reverse") || !menuPreferences.motion) {
            return null;
        }
        ArrayList<ClickGuiExit.Window> arrayList = new ArrayList<ClickGuiExit.Window>();
        float f = this.H.m00();
        Vector2f vector2f = this.H.transformPosition((float)this.h.left(), (float)this.h.top(), new Vector2f());
        arrayList.add(new ClickGuiExit.Window(vector2f.x, vector2f.y, (float)this.h.width() * f, (float)this.h.height() * f, (float)Theme.RADIUS_WINDOW * f));
        if (this.i != null && this.O == null && this.h.detachedInspector() && this.t() > 0.5) {
            object = this.h.moduleInspector(this.K);
            Vector2f vector2f2 = this.H.transformPosition((float)((WorkspaceLayout)object).inspectorX(), (float)((WorkspaceLayout)object).top(), new Vector2f());
            arrayList.add(new ClickGuiExit.Window(vector2f2.x, vector2f2.y, (float)(((WorkspaceLayout)object).right() - ((WorkspaceLayout)object).inspectorX()) * f, (float)((WorkspaceLayout)object).height() * f, (float)Theme.RADIUS_WINDOW * f));
        }
        object = this.H.transformPosition((float)this.h.sidebarX(), (float)this.h.top(), new Vector2f());
        arrayList.add(new ClickGuiExit.Window(((Vector2f)object).x, ((Vector2f)object).y, 124.0f * f, (float)this.h.height() * f, (float)Theme.RADIUS_WINDOW * f));
        return ClickGuiExit.begin(string, arrayList, this.C());
    }

    public static boolean hasExit() {
        return x != null;
    }

    public static void extractClosing(DrawContext drawContext, float f) {
        block13: {
            ClickGui clickGui = x;
            if (clickGui == null) {
                return;
            }
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            ClickGuiExit clickGuiExit = clickGui.k;
            if (minecraftClient.currentScreen != clickGui.s || minecraftClient.world != clickGui.j || minecraftClient.getOverlay() != null || clickGui.width != drawContext.getScaledWindowWidth() || clickGui.height != drawContext.getScaledWindowHeight() || !clickGui.w.equals(ClickGui.Y(minecraftClient)) || (clickGuiExit == null ? clickGui.T.value() <= 0.0 : clickGuiExit.done())) {
                if (clickGuiExit != null) {
                    BlacklistLog.debug("GUI", "Close effect {}", clickGuiExit.done() ? "finished" : "stopped by a screen, world or window size change");
                }
                ClickGui.N();
                return;
            }
            try {
                drawContext.createNewRootLayer();
                if (clickGuiExit != null) {
                    MenuPreferences menuPreferences = MenuServices.preferences();
                    try (Theme.Scope scope = Theme.workspace(menuPreferences.clickGuiLight, menuPreferences.clickGuiOpacity, menuPreferences.clickGuiGradient);){
                        ClickGui.S(drawContext, drawContext.getScaledWindowWidth(), drawContext.getScaledWindowHeight(), 1.0 - clickGuiExit.progress(), menuPreferences);
                    }
                    clickGuiExit.draw(drawContext);
                    break block13;
                }
                clickGui.render(drawContext, -10000, -10000, f);
            }
            catch (RuntimeException runtimeException) {
                ClickGui.N();
                BlacklistLog.error("GUI", "Window exit rendering failed; input remains released", runtimeException);
            }
        }
    }

    private static void N() {
        if (x != null && ClickGui.x.k != null) {
            ClickGui.x.k = null;
            ClickGuiExit.close();
        }
        x = null;
    }

    private static ClickGuiViewport Y(MinecraftClient minecraftClient) {
        return ClickGuiViewport.paired(minecraftClient.getWindow(), MenuServices.preferences().clickGuiScale);
    }

    protected void init() {
        this.w = ClickGui.Y(this.client);
        this.H.set((Matrix3x2fc)this.w.transform());
        ClickGui.N();
        if (!this.n) {
            UiState.ClickGuiView clickGuiView = UiState.clickGui;
            this.e = clickGuiView.page();
            this.F = clickGuiView.query();
            this.c = clickGuiView.moduleScroll();
            this.i = MenuServices.getModule(clickGuiView.module());
            this.i = SkyControls.restore(this.i, MenuServices.getModules(), MenuServices.preferences());
            if (this.i == null && !clickGuiView.module().isEmpty()) {
                BlacklistLog.info("GUI", "Restored unavailable module {} with no selection", clickGuiView.module());
            }
            if (this.i != null && this.F.isBlank() && this.R != ModuleCategory.FAVORITES) {
                this.R = ModuleCategory.of(this.i);
            }
            this.n = true;
        }
        if (!ModuleCategory.shown().contains((Object)this.R)) {
            this.R = ModuleCategory.VISUALS;
        }
        if (this.i != null && !(this.i instanceof SkyControls) && MenuServices.legitModePauses(this.i)) {
            this.i = null;
        }
        this.h = this.e.equals("Modules") ? this.H(this.i == null ? 0.0 : 1.0) : WorkspaceLayout.calculate(this.w.width(), this.w.height());
        this.N = this.h.catalog();
        this.u = false;
        this.T.reset(this.M == null ? 0.0 : 1.0);
        this.T.to(1.0, this.C());
        if (!this.l) {
            this.l = true;
            GuiSounds.play(GuiSounds.Cue.OPEN);
        }
        this.D = false;
        this.o.reset(this.i == null || !this.e.equals("Modules") ? 0.0 : 1.0);
        this.v.reset(this.c);
        this.D();
        this.v.reset(this.c);
        if (this.i != null) {
            int n = this.X.frame == null ? UiState.clickGui.settingScroll() : this.X.scroll;
            this.X.embed(this, this.h);
            this.X.select(this.i);
            this.X.scroll = n;
            this.o.reset(this.e.equals("Modules") ? 1.0 : 0.0);
        }
        this.l();
        BlacklistLog.debug("GUI", "ClickGUI opened, native {}x{} at GUI scale {}, workspace {}x{} / factor {} / {}", this.width, this.height, this.client.getWindow().getScaleFactor(), this.w.width(), this.w.height(), Float.valueOf(this.w.scale()), this.e);
    }

    private void l() {
        this.O = switch (this.e) {
            case "Configs" -> {
                if (this.r == null) this.r = new PlatformScreen(this);
                yield this.r;
            }
            case "Settings" -> this.J;
            default -> null;
        };
        if (this.O != null) {
            this.O.embed(this, this.h);
        }
        if (this.S && this.O == this.r) {
            this.S = false;
            this.r.switchPage("My Configs");
        }
    }

    private void r(String string) {
        if (!this.e.equals(string)) {
            GuiSounds.play(GuiSounds.Cue.CATEGORY);
        }
        if (this.D) {
            this.i = null;
            this.D = false;
            this.o.reset(0.0);
        }
        if (this.O != null) {
            this.O.suspend();
        }
        this.X.suspend();
        this.e = string;
        this.D();
        this.l();
        if (this.O == null && this.i != null) {
            this.X.embed(this, this.h);
            this.X.select(this.i);
        }
        this.rememberView();
        BlacklistLog.debug("GUI", "Destination switched to {}", string);
    }

    void openHudSettings() {
        this.J.section("HUD");
        this.J.overlay(null);
        this.J.scroll = 0;
        this.r("Settings");
    }

    @Override
    public void openHudEditor() {
        if (this.client.player == null || this.client.world == null) {
            this.p = "Join a world to edit the HUD.";
            return;
        }
        this.rememberView();
        this.client.setScreen((Screen)new HudEditorScreen(this));
    }

    @Override
    public void closeSelection() {
        if (this.i == null || this.D) {
            return;
        }
        GuiSounds.play(GuiSounds.Cue.SETTINGS_CLOSE);
        this.D = true;
        this.X.blurFocus();
        this.o.to(0.0, 270);
    }

    private WorkspaceLayout H(double d) {
        return this.i != null && ModuleInspector.catalog(this.i) ? WorkspaceLayout.calculateCatalog(this.w.width(), this.w.height(), d) : WorkspaceLayout.calculateModules(this.w.width(), this.w.height(), d);
    }

    private void c() {
        if (this.D && this.o.value() == 0.0) {
            this.i = null;
            this.D = false;
            this.X.suspend();
        }
    }

    private void g(ModuleCategory moduleCategory) {
        boolean bl = moduleCategory.selectFrom(this.R, () -> {
            if (this.e.equals("Modules")) {
                GuiSounds.play(GuiSounds.Cue.CATEGORY);
            }
            this.t.enter(220);
            MenuPreferences menuPreferences = MenuServices.preferences();
            if (menuPreferences.moduleFavoritesOpen != (moduleCategory == ModuleCategory.FAVORITES)) {
                menuPreferences.moduleFavoritesOpen = moduleCategory == ModuleCategory.FAVORITES;
                this.U = true;
                this.d2();
            }
            this.R = moduleCategory;
            this.c = 0;
            this.v.reset(0.0);
            this.i = null;
            this.D = false;
            this.F = "";
            this.r("Modules");
        });
        if (!bl && !this.e.equals("Modules")) {
            this.r("Modules");
        }
    }

    /**
     * Keep the active-module discs on the rail honest.
     *
     * <p>The rail is built once per open, so a counter baked in at that moment would
     * freeze the first number the player sees. Cheap enough to re-run each frame:
     * it only touches the buttons already in the rail and reads a boolean per module.
     */
    private void refreshSidebarBadges() {
        if (this.Q.isEmpty()) {
            return;
        }
        java.util.List<com.blacklist.module.Module> modules = MenuServices.getInterfaceModules();
        MenuPreferences menuPreferences = MenuServices.preferences();
        java.util.List<ModuleCategory> shown = ModuleCategory.shown();
        for (int i = 0; i < this.Q.size() && i < this.C && i < shown.size(); ++i) {
            this.Q.get(i).badgeCount = shown.get(i).activeCount(modules, menuPreferences);
        }
    }

    private void D() {
        this.resetControls();
        this.Q.clear();
        this.G.clear();
        this.E.clear();
        this.y.clear();
        List<ModuleCategory> list = ModuleCategory.shown();
        this.C = list.size();
        for (ModuleCategory moduleCategory : list) {
            Button button = new Button(moduleCategory.label, () -> this.g(moduleCategory));
            button.sound = null;
            button.icon = moduleCategory.icon;
            button.quiet = true;
            button.sidebarStyle = true;
            button.badgeCount = moduleCategory.activeCount(MenuServices.getInterfaceModules(), MenuServices.preferences());
            this.Q.add(button);
            this.controls.add(button);
        }
        for (String string2 : new String[]{"Editor", "Configs", "Settings"}) {
            Button button = new Button(string2, () -> {
                if (string2.equals("Editor")) {
                    this.openHudEditor();
                } else {
                    this.r(string2);
                }
            });
            button.sound = null;
            button.icon = string2.equals("Editor") ? "panels-top-left" : (string2.equals("Configs") ? "folder" : "settings");
            button.quiet = true;
            button.sidebarStyle = true;
            this.Q.add(button);
            this.controls.add(button);
        }
        this.B = new Button("Account", () -> {
            this.J.section("Account");
            this.r("Settings");
        });
        this.controls.add(this.B);
        int n = Button.sidebarLabelRoom(108);
        for (Button button : this.Q) {
            if (FontManager.uiWidth(button.label, FontManager.Role.NAVIGATION) <= n) continue;
            BlacklistLog.debug("GUI", "Sidebar name '{}' is shortened to fit {} units", button.label, n);
        }
        this.z = new Button("Signature Mode", this::U);
        this.z.quiet = true;
        this.controls.add(this.z);
        this.Y = new TextField("Search modules...", string -> {
            this.F = string;
            this.c = 0;
            this.v.reset(0.0);
            this.n();
        }, 256);
        this.Y.onAutocomplete(string -> ModuleSearch.suggestions(SkyControls.present(MenuServices.getInterfaceModules(), MenuServices.preferences()), string));
        this.Y.value = this.F;
        this.Y.icon = "search";
        this.controls.add(this.Y);
        this.m = new Button("", this::closeSelection);
        this.m.icon = "x";
        this.m.quiet = true;
        this.controls.add(this.m);
        this.m.sound = null;
        this.n();
    }

    private void n() {
        this.g = false;
        int n = -1;
        boolean bl = this.focused != null && this.focused.keyboardFocus;
        boolean bl2 = false;
        Module module = null;
        for (int i = 0; i < this.G.size(); ++i) {
            if (this.focused != this.G.get(i) && this.focused != this.y.get(this.G.get(i))) continue;
            n = i;
            module = this.E.get(this.G.get(i));
            bl2 = this.focused == this.y.get(this.G.get(i));
        }
        if (this.G.contains(this.focused) || this.y.containsValue(this.focused)) {
            this.focused.blur();
            this.focused = null;
        }
        this.controls.removeAll(this.G);
        this.controls.removeAll(this.y.values());
        this.G.clear();
        this.E.clear();
        this.y.clear();
        this.Z.clear();
        MenuPreferences menuPreferences = MenuServices.preferences();
        String string = "";
        for (Module object : this.R.modules(MenuServices.getInterfaceModules(), this.F, menuPreferences)) {
            String string2 = this.R.sectioned(this.F) ? ModuleCategory.section(object) : "";
            boolean bl32d = !string2.equals(string);
            string = string2;
            Button button = new Button(object.getDisplayName(), () -> {
                boolean bl2d;
                boolean bl22d = this.i == null;
                bl2d = this.i != object;
                if (bl2d) {
                    GuiSounds.play(GuiSounds.Cue.SETTINGS_OPEN);
                }
                if (!bl22d && bl2d && !this.D && ModuleInspector.catalog(object) != ModuleInspector.catalog(this.i)) {
                    this.o.reset(0.0);
                }
                this.D = false;
                this.i = object;
                if (bl22d) {
                    this.X.embed(this, this.h.moduleInspector(this.K));
                }
                if (bl2d) {
                    this.X.select(object);
                }
                this.o.to(1.0, 270);
                this.m();
            });
            button.sound = null;
            button.lineRow = true;
            button.favoriteSpace = true;
            button.moduleRow = true;
            // Bots carry the item they fight with, the way the Cillops bot page does.
            // Every other page keeps its glyph so the list does not become a wall of items.
            if (object instanceof com.blacklist.module.modules.bot.NobleBotModule bot) {
                net.minecraft.item.ItemStack botItem = bot.botIcon();
                if (!botItem.isEmpty()) {
                    button.itemIcon = botItem;
                }
                String code = bot.botCode();
                if (!code.isEmpty()) {
                    button.subtitle = code;
                }
            }
            button.toggleAction = () -> {
                object.toggle();
                GuiSounds.play(object.isEnabled() ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
            };
            button.moduleActive = object.isEnabled();
            this.G.add(button);
            this.E.put(button, object);
            if (bl32d && !string.isEmpty()) {
                this.Z.put(button, SectionHeading.divider(string));
            }
            FavoriteControl favoriteControl = new FavoriteControl(() -> menuPreferences.moduleFavorite(object.getName()), () -> {
                menuPreferences.moduleFavorite(object.getName(), !menuPreferences.moduleFavorite(object.getName()));
                this.U = true;
                this.d2();
                this.g = true;
                this.I = System.nanoTime() + 160000000L;
            });
            this.y.put(button, favoriteControl);
            this.controls.add(favoriteControl);
            this.controls.add(button);
        }
        this.m();
        if (n >= 0 && bl && !this.G.isEmpty()) {
            Object object = this.G.get(Math.min(n, this.G.size() - 1));
            for (Button button : this.G) {
                if (this.E.get(button) != module) continue;
                object = button;
                break;
            }
            this.focused = bl2 ? (Component)this.y.get(object) : (Component)object;
            this.focused.keyboardFocus = true;
            this.focused.focused = true;
            this.focusChanged(this.focused);
        } else if (n >= 0 && bl) {
            this.focused = this.Y;
            this.focused.keyboardFocus = true;
            this.focused.focused = true;
        }
    }

    private boolean d2() {
        MenuServices.savePreferencesLater();
        this.U = false;
        return true;
    }

    private void U() {
        SignatureMode signatureMode = MenuServices.preferences().signatureMode;
        boolean bl = MenuServices.setSignatureMode(!signatureMode.enabled());
        if (!bl) {
            this.p = "Signature Mode could not be changed. Click to retry; see the client log.";
            BlacklistLog.warn("GUI", "Signature Mode toggle failed; local restore state retained for recovery", new Object[0]);
        } else if (this.p.startsWith("Signature Mode")) {
            this.p = "";
        }
        if (this.i != null && this.O == null) {
            this.X.refreshSettings();
        }
    }



    private Vector2f K(double d, double d2) {
        return new Matrix3x2f((Matrix3x2fc)this.H).invert().transformPosition((float)d, (float)d2, new Vector2f());
    }

    private Click n(Click click2) {
        Vector2f vector2f = this.K(click2.x(), click2.y());
        return new Click((double)vector2f.x, (double)vector2f.y, click2.buttonInfo());
    }

    private WorkspaceView p() {
        return this.O != null ? this.O : (this.i != null ? this.X : null);
    }

    private boolean V() {
        return this.O == null && this.i != null && !this.D && !this.h.columns();
    }

    private int p2() {
        return this.h.moduleListRight(this.K);
    }

    private double t() {
        return this.h.detachedInspector() ? Math.clamp(this.K * 2.0 - 1.0, 0.0, 1.0) : this.K;
    }

    private int w() {
        return this.h.detachedInspector() ? this.h.top() : (this.h.catalog() ? this.h.top() + 12 : this.h.bodyTop());
    }

    private int g() {
        int n = this.h.moduleInspector(this.K).right();
        return this.h.catalog() ? Math.min(n, this.h.left() + this.h.width() - 1) : n;
    }

    private int H() {
        return this.h.detachedInspector() ? this.h.top() + this.h.height() : this.h.bottom();
    }

    private void m() {
        SectionHeading sectionHeading;
        int n;
        ClickGuiViewport clickGuiViewport;
        MenuPreferences menuPreferences = MenuServices.preferences();
        if (!this.d && !(clickGuiViewport = ClickGui.Y(this.client)).equals(this.w)) {
            this.w = clickGuiViewport;
            BlacklistLog.debug("GUI", "ClickGUI size {}%: workspace {}x{} / factor {}", Math.round(menuPreferences.clickGuiScale * 100.0), this.w.width(), this.w.height(), Float.valueOf(this.w.scale()));
        }
        double d = this.T.to(this.u ? 0.0 : 1.0, menuPreferences.clickGuiDuration);
        if (this.isModern()) {
            int slideY = menuPreferences.clickGuiAnimation.equals("Slide") ? (int)Math.round((1.0 - d) * 8.0) : 0;
            this.h = this.modern.computeHostFrame().offset(0, slideY);
            this.modern.layout();
            return;
        }
        this.K = this.o.to(this.e.equals("Modules") && this.i != null && !this.D ? 1.0 : 0.0, 270);
        this.h = (this.e.equals("Modules") ? this.H(this.K) : WorkspaceLayout.calculate(this.w.width(), this.w.height(), this.K)).offset(0, menuPreferences.clickGuiAnimation.equals("Slide") ? (int)Math.round((1.0 - d) * 8.0) : 0);
        if (this.h.catalog() != this.N) {
            this.N = this.h.catalog();
            this.V = true;
            this.t.enter(220);
            BlacklistLog.debug("GUI", "Module list {} for {}", this.N ? "folded to one column" : "back to its grid", this.i == null ? "no selection" : this.i.getName());
        }
        int n2 = this.h.navigationPitch(this.Q.size());
        this.b = Math.clamp((long)this.b, 0, this.h.navigationScrollLimit(this.Q.size()));
        int n3 = this.h.navigationTop() - this.b;
        int n4 = Math.min(24, n2 - 2);
        int n5 = this.h.sidebarX() + 8;
        int n6 = 108;
        for (n = 0; n < this.Q.size(); ++n) {
            if (n == this.C) {
                n3 += this.h.navigationGap();
            }
            Button button = this.Q.get(n);
            button.bounds(n5, n3 + (n2 - n4) / 2, n6);
            button.height = n4;
            n3 += n2;
            button.selected = this.e.equals("Modules") ? button.label.equals(this.R.label) : button.label.equals(this.e);
        }
        n = this.h.accountSize();
        this.B.bounds(n5, this.h.accountY() - 4, n6);
        this.B.height = n + 8;
        this.z.bounds(this.h.presetLeft(), this.h.themeSwitchY(), this.h.presetWidth());
        this.z.height = this.h.themeSwitchHeight();
        this.z.moduleActive = MenuServices.preferences().signatureMode.enabled();
        this.Y.visible = this.e.equals("Modules");
        this.Y.bounds(this.h.contentX(), this.h.top() + 12, (this.h.catalog() ? this.h.moduleListRight(this.K) : this.h.right()) - this.h.contentX());
        this.Y.height = 26;
        this.L = this.t.value();
        int n7 = Math.max(1, this.h.bottom() - this.h.bodyTop());
        int n8 = this.h.moduleGridColumns();
        int n9 = 0;
        int n10 = 3;
        int n11 = n8 * this.h.moduleCardWidth() + (n8 - 1) * 8;
        for (Button object : this.G) {
            sectionHeading = this.Z.get(object);
            if (sectionHeading != null) {
                if (n9 > 0) {
                    n9 = 0;
                    n10 += 34;
                }
                sectionHeading.bounds(this.h.moduleCardX(0, this.L), n10, n11);
                n10 += sectionHeading.height;
            }
            object.bounds(this.h.moduleCardX(n9, this.L), n10, this.h.moduleCardWidth());
            if (++n9 != n8) continue;
            n9 = 0;
            n10 += 34;
        }
        this.W = n10 + (n9 > 0 ? 34 : 0);
        this.c = Math.clamp((long)this.c, 0, Math.max(0, this.W - n7));
        n3 = this.h.bodyTop() - (int)Math.round(this.v.to(this.c, 150));
        for (Button button : this.G) {
            button.visible = this.e.equals("Modules") && !this.V();
            button.y += n3;
            button.height = 28;
            this.y.get(button).placeLeading(button);
            sectionHeading = this.Z.get(button);
            if (sectionHeading == null) continue;
            sectionHeading.visible = button.visible;
            sectionHeading.y += n3;
        }
        if (this.V) {
            this.V = false;
            for (Button button : this.G) {
                if (this.E.get(button) != this.i || !button.visible) continue;
                if (button.y < this.h.bodyTop()) {
                    this.c -= this.h.bodyTop() - button.y;
                } else if (button.y + button.height > this.h.bottom()) {
                    this.c += button.y + button.height - this.h.bottom();
                }
                this.c = Math.clamp((long)this.c, 0, Math.max(0, this.W - n7));
                this.v.reset(this.c);
            }
        }
        this.m.visible = this.e.equals("Modules") && this.i != null;
        WorkspaceLayout workspaceLayout = this.h.moduleInspector(this.K);
        this.m.bounds(workspaceLayout.right() - 30, workspaceLayout.bodyTop() + 1, 22);
        this.m.height = 22;
        if (this.O != null) {
            this.O.resize(this.h);
        } else if (this.i != null) {
            WorkspaceLayout workspaceLayout2 = this.h.moduleInspector(this.K);
            this.X.revealBounds(workspaceLayout2, this.h.moduleInspectorClipLeft(this.K), workspaceLayout2.right());
        }
    }

    public void renderBackground(DrawContext drawContext, int n, int n2, float f) {
        if (this.client.world == null) {
            super.renderBackground(drawContext, n, n2, f);
            return;
        }
        this.client.inGameHud.renderDeferredSubtitles();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - void declaration
     */
    public void render(DrawContext drawContext, int n, int n2, float f) {
        Object object;
        long l = RenderProfiler.begin();
        this.c();
        this.m();
        this.refreshSidebarBadges();
        double d = this.T.value();
        MenuPreferences menuPreferences = MenuServices.preferences();
        boolean bl = MenuServices.worldMenuPresents(this);
        PostEffects.blurStrength(menuPreferences.clickGuiBlur);
        if (!bl && this.client.world != null && menuPreferences.clickGuiBlurArea.equals("Everywhere")) {
            PostEffects.blurScene();
        }
        if (!bl) {
            ClickGui.S(drawContext, this.width, this.height, d, menuPreferences);
        }
        this.H.set((Matrix3x2fc)this.w.transform()).mul((Matrix3x2fc)ClickGuiMotion.transform(menuPreferences.clickGuiAnimation, d, (double)this.h.left() + (double)this.h.width() / 2.0, (double)this.h.top() + (double)this.h.height() / 2.0));
        if (this.M != null) {
            object = this.u ? this.M.drawn() : this.M.update(System.nanoTime(), this.client.getOverlay() == null && this.client.isWindowFocused(), MenuServices.menuPopupAllowed());
            this.H.set((Matrix3x2fc)this.w.transform()).mul((Matrix3x2fc)((MenuMotion.Pose)object).matrix((double)this.w.width() / 2.0, (double)this.w.height() / 2.0)).mul((Matrix3x2fc)ClickGuiMotion.transform(menuPreferences.clickGuiAnimation, d, (double)this.h.left() + (double)this.h.width() / 2.0, (double)this.h.top() + (double)this.h.height() / 2.0));
        }
        object = this.K(n, n2);
        n = Math.round(((Vector2f)object).x);
        n2 = Math.round(((Vector2f)object).y);
        boolean bl2 = this.p() != null && this.p().modal();
        int n3 = bl2 ? -1 : n;
        drawContext.getMatrices().pushMatrix();
        drawContext.getMatrices().mul((Matrix3x2fc)this.H);
        try (Theme.Scope scope = Theme.workspace(false, bl ? 1.0 : menuPreferences.clickGuiOpacity, false, menuPreferences.clickGuiLook());
             FontManager.ClickScope clickScope = FontManager.clickScope();
             UiOpacity uiOpacity = UiOpacity.push(ClickGuiMotion.opacity(menuPreferences.clickGuiAnimation, d));){
            if (this.isModern()) {
                this.modern.render(drawContext, n, n2, f, d);
                double d3 = ClickGuiMotion.flash(menuPreferences.clickGuiAnimation, d);
                if (d3 > 0.01) {
                    RoundedUi.round(drawContext, this.modern.windowX(), this.modern.windowY(), this.modern.windowWidth(), this.modern.windowHeight(), Theme.RADIUS_WINDOW + 2, ColorUtil.alpha(-1, d3));
                }
                if (bl) {
                    MenuServices.worldMenuBar(drawContext, this, this.h, n, n2);
                }
            } else {
            Object object4;
            if (!bl && Theme.look().accentGlow()) {
                GlassUi.windowGlow(drawContext, this.h.left(), this.h.top(), this.h.width(), this.h.height());
            }
            GlassUi.backdrop(drawContext, this.h.left(), this.h.top(), this.h.width(), this.h.height());
            GlassUi.edge(drawContext, this.h.left(), this.h.top(), this.h.width(), this.h.height());
            this.z.render(drawContext, this.p() != null && this.p().modal() ? -1 : n, n2);
            if (this.O != null) {
                this.O.render(drawContext, n, n2, f);
            } else {
                this.Y.render(drawContext, n, n2);
                drawContext.enableScissor(this.h.moduleClipLeft(), this.h.bodyTop() - 4, this.p2(), this.h.bottom());
                try {
                    object4 = UiOpacity.push(0.35 + 0.65 * this.L);
                    try {
                        for (SectionHeading sectionHeading : this.Z.values()) {
                            if (sectionHeading.y + sectionHeading.height <= this.h.bodyTop() || sectionHeading.y >= this.h.bottom()) continue;
                            sectionHeading.render(drawContext, -1, n2);
                        }
                        for (Button button : this.G) {
                            Module module = this.E.get(button);
                            button.selected = module == this.i;
                            button.moduleActive = module.isEnabled();
                            String string = button.subtitle = this.F.isBlank() ? "" : ModuleCategory.of((Module)module).label;
                            if (button.y + button.height <= this.h.bodyTop() - 4 || button.y >= this.h.bottom()) continue;
                            int n4 = n2 >= this.h.bodyTop() && n2 < this.h.bottom() && n >= this.h.contentX() && n < this.p2() ? n : -1;
                            button.render(drawContext, n4, n2);
                            this.y.get(button).render(drawContext, n4, n2);
                        }
                        if (this.G.isEmpty() && !this.V()) {
                            String n5 = this.R == ModuleCategory.FAVORITES && this.F.isBlank() ? "Star a module to add it here." : "No matches";
                            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(n5, this.p2() - this.h.contentX() - 16), this.h.moduleListLeft(this.L) + 8, this.h.bodyTop() + 12, Theme.MUTED);
                        }
                    }
                    finally {
                        if (object4 != null) {
                            ((UiOpacity)object4).close();
                        }
                    }
                }
                finally {
                    drawContext.disableScissor();
                }
                if (!this.V()) {
                    GlassUi.scrollbar(drawContext, this.h.moduleScrollbarX(this.K), this.h.bodyTop(), Math.max(1, this.h.bottom() - this.h.bodyTop()), this.W, (int)Math.round(this.v.value()));
                }
                if (this.i != null) {
                    UiOpacity uiOpacity2;
                    object4 = this.h.moduleInspector(this.K);
                    int n5 = this.h.columns() ? ((WorkspaceLayout)object4).inspectorX() : ((WorkspaceLayout)object4).contentX();
                    double d2 = this.t();
                    if (this.h.detachedInspector()) {
                        try (UiOpacity uiOpacity3 = UiOpacity.push(d2);){
                            GlassUi.window(drawContext, n5, ((WorkspaceLayout)object4).top(), ((WorkspaceLayout)object4).right() - n5, ((WorkspaceLayout)object4).height());
                        }
                    }
                    drawContext.enableScissor(this.h.moduleInspectorClipLeft(this.K), this.w(), this.g(), this.H());
                    try {
                        uiOpacity2 = UiOpacity.push(d2);
                        try {
                            if (!this.h.detachedInspector() && !this.h.catalog()) {
                                GlassUi.inspector(drawContext, n5, this.h.bodyTop(), ((WorkspaceLayout)object4).right() - n5, this.h.bottom() - this.h.bodyTop());
                            }
                            this.X.render(drawContext, n, n2, f);
                            this.m.render(drawContext, n, n2);
                        }
                        finally {
                            if (uiOpacity2 != null) {
                                uiOpacity2.close();
                            }
                        }
                    }
                    finally {
                        drawContext.disableScissor();
                    }
                    drawContext.enableScissor(this.h.moduleInspectorClipLeft(this.K), ((WorkspaceLayout)object4).top() + 12, this.g(), this.H());
                    try {
                        uiOpacity2 = UiOpacity.push(d2);
                        try {
                            this.X.renderPopup(drawContext, n, n2);
                        }
                        finally {
                            if (uiOpacity2 != null) {
                                uiOpacity2.close();
                            }
                        }
                    }
                    finally {
                        drawContext.disableScissor();
                    }
                }
                for (Button button : this.G) {
                    FavoriteControl favoriteControl = this.y.get(button);
                    boolean bl3 = this.accepts(favoriteControl, n, n2);
                    if (this.p() != null && this.p().modal() || !favoriteControl.visible || !bl3 && (!favoriteControl.focused || !favoriteControl.keyboardFocus) || favoriteControl.y < this.h.bodyTop() || favoriteControl.y + favoriteControl.height > this.h.bottom()) continue;
                    favoriteControl.tooltip(drawContext, this.w.width(), this.w.height());
                    break;
                }
            }
            object4 = this.p();
            String string = ClickGui.footerHint((WorkspaceView)object4, object4 == null ? "" : ((WorkspaceView)object4).helpText(n, n2));
            String string2 = MenuServices.pendingSaveError();
            String var18_33 = "";
            String var18_35 = "";
            String var18_37 = string;
            if (!string2.isBlank()) {
                var18_37 = string2;
            }
            if (!this.p.isBlank()) {
                var18_37 = this.p;
            }
            if (var18_33.isBlank() && (this.z.contains(n, n2) || this.z.focused && this.z.keyboardFocus)) {
                var18_37 = "Temporary cosmetic preset. Off restores your previous choices.";
            }
            int n6 = this.h.profileLeft();
            String string7 = "Profile: " + MenuServices.getActiveProfile();
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string7, this.h.profileWidth(), FontManager.Role.HELP), n6, this.h.profileY(), Theme.MUTED, FontManager.Role.HELP);
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis((String)var18_37, this.h.helpWidth(), FontManager.Role.HELP), this.h.helpLeft(), this.h.helpY(), this.p.isBlank() ? Theme.MUTED : -24915, FontManager.Role.HELP);
            this.L(drawContext, n3, n2);
            double d3 = ClickGuiMotion.flash(menuPreferences.clickGuiAnimation, d);
            if (d3 > 0.01) {
                RoundedUi.round(drawContext, this.h.left(), this.h.top(), this.h.width(), this.h.height(), Theme.RADIUS_WINDOW, ColorUtil.alpha(-1, d3));
                RoundedUi.round(drawContext, this.h.sidebarX(), this.h.top(), 124.0f, this.h.height(), Theme.RADIUS_WINDOW, ColorUtil.alpha(-1, d3));
            }
            if (bl) {
                MenuServices.worldMenuBar(drawContext, this, this.h, n, n2);
            }
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
        RenderProfiler.end("ClickGUI", l);
    }

    public double[] window() {
        float f = this.w.scale();
        if (this.isModern()) {
            return new double[]{(float)this.modern.windowX() * f, (float)this.modern.windowY() * f, (float)(this.modern.windowX() + this.modern.windowWidth()) * f, (float)(this.modern.windowY() + this.modern.windowHeight()) * f};
        }
        return new double[]{(float)this.h.sidebarX() * f, (float)this.h.top() * f, (float)(this.h.left() + this.h.width()) * f, (float)(this.h.top() + this.h.height()) * f};
    }

    public Screen parent() {
        return this.s;
    }

    public boolean closed() {
        return this.u && this.T.value() <= 0.0;
    }

    public boolean covers(double d, double d2) {
        WorkspaceLayout workspaceLayout;
        Vector2f vector2f = this.K(d, d2);
        if (this.isModern()) {
            if (vector2f.x >= (float)this.modern.windowX() && vector2f.x < (float)(this.modern.windowX() + this.modern.windowWidth()) && vector2f.y >= (float)this.modern.windowY() && vector2f.y < (float)(this.modern.windowY() + this.modern.windowHeight())) {
                return true;
            }
            return MenuServices.worldMenuControls(this.h, vector2f.x, vector2f.y);
        }
        if (this.h.containsSidebar(vector2f.x, vector2f.y)) {
            return true;
        }
        if (vector2f.x >= (float)this.h.left() && vector2f.x < (float)(this.h.left() + this.h.width()) && vector2f.y >= (float)this.h.top() && vector2f.y < (float)(this.h.top() + this.h.height())) {
            return true;
        }
        if (this.i != null && this.h.detachedInspector() && this.t() > 0.2 && vector2f.x >= (float)(workspaceLayout = this.h.moduleInspector(this.K)).inspectorX() && vector2f.x < (float)workspaceLayout.right() && vector2f.y >= (float)workspaceLayout.top() && vector2f.y < (float)(workspaceLayout.top() + workspaceLayout.height())) {
            return true;
        }
        return MenuServices.worldMenuControls(this.h, vector2f.x, vector2f.y);
    }

    public boolean typing() {
        WorkspaceView workspaceView = this.p();
        return (this.Y != null && this.Y.focused) || ClickGui.types(this.focused) || workspaceView != null && ClickGui.types(workspaceView.currentFocus());
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean types(Component component) {
        if (component instanceof TextField) {
            TextField textField = (TextField)component;
            if (textField.focused) return true;
        }
        if (!(component instanceof SettingControl)) return false;
        SettingControl settingControl = (SettingControl)component;
        if (!settingControl.textFocus()) return false;
        return true;
    }

    public void endTyping() {
        Component component;
        WorkspaceView workspaceView = this.p();
        Component component2 = component = workspaceView == null ? null : workspaceView.currentFocus();
        if (component != null) {
            component.key(256);
        }
        if (this.focused != null && this.focused != component) {
            this.focused.key(256);
        }
        this.blurTyping();
    }

    public void blurTyping() {
        WorkspaceView workspaceView = this.p();
        if (workspaceView != null) {
            workspaceView.blurFocus();
        }
        if (this.Y != null && this.Y.focused) {
            this.Y.blur();
        }
        if (this.focused != null) {
            this.focused.blur();
        }
        this.dragged = null;
        this.focused = null;
    }

    private static void S(DrawContext drawContext, int n, int n2, double d, MenuPreferences menuPreferences) {
        int n3 = ColorUtil.alpha(-16777216, menuPreferences.clickGuiDim);
        switch (menuPreferences.clickGuiBackdrop) {
            case "None": {
                break;
            }
            case "Gradient": {
                int n4 = ColorUtil.fade(n3, d);
                int n5 = ColorUtil.fade(ColorUtil.mix(n3, ColorUtil.alpha(Theme.accent, 0.5), 0.35), d);
                Render2D.gradient(drawContext, 0, 0, n, n2, n4, n5);
                break;
            }
            case "Aurora": 
            case "Nebula": 
            case "Waves": {
                GuiAurora.Style style = GuiAurora.Style.valueOf(menuPreferences.clickGuiBackdrop.toUpperCase(Locale.ROOT));
                if (GuiAurora.draw(drawContext, n, n2, d, Theme.accent, Theme.secondary, menuPreferences.clickGuiLight, menuPreferences.motion, style, menuPreferences.clickGuiDim)) break;
                Render2D.rect(drawContext, 0, 0, n, n2, ColorUtil.fade(n3, d));
                break;
            }
            default: {
                Render2D.rect(drawContext, 0, 0, n, n2, ColorUtil.fade(n3, d));
            }
        }
    }

    /*
     * Enabled aggressive block sorting
     */
    static String footerHint(WorkspaceView workspaceView, String string) {
        String string2;
        if (workspaceView instanceof PlatformScreen) {
            PlatformScreen platformScreen = (PlatformScreen)workspaceView;
            if (!platformScreen.status.isBlank()) {
                string2 = platformScreen.status;
                return string2;
            }
        }
        string2 = string;
        return string2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void L(DrawContext drawContext, int n, int n2) {
        int n3 = 124;
        int n4 = this.h.sidebarX();
        int n5 = 20;
        int n6 = 14;
        GlassUi.window(drawContext, n4, this.h.top(), n3, this.h.height());
        boolean bl = ModuleRowStyle.controlInk(Theme.SOLID | 0xFF000000) == -15132391;
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, MenuServices.logo(), n4 + n6, this.h.logoY(), 0.0f, 0.0f, n5, n5, 64, 64, 64, 64, UiOpacity.color(bl ? -14013904 : -1));
        int n7 = n4 + n6 + n5 + 8;
        int n8 = Math.max(1, n4 + n3 - 10 - n7);
        String string = FontManager.uiEllipsis("Blacklist Client", n8, FontManager.Role.BRAND);
        String string2 = FontManager.uiEllipsis("Version " + ClientVersion.VERSION, n8, FontManager.Role.HELP);
        FontManager.uiDraw(drawContext, string, n7, this.h.logoY() - 2, Theme.TEXT, FontManager.Role.BRAND);
        FontManager.uiDraw(drawContext, string2, n7, this.h.logoY() + 12, Theme.QUIET, FontManager.Role.HELP);
        Render2D.hairline(drawContext, n4 + 10, this.h.navigationTop() - 9, n3 - 20, false, Theme.EDGE_LOW);
        drawContext.enableScissor(n4, this.h.navigationTop() - 2, n4 + n3, this.h.navigationBottom() + 2);
        try {
            this.x(drawContext);
            if (this.C < this.Q.size()) {
                int n9 = this.Q.get((int)this.C).y - (this.h.navigationPitch(this.Q.size()) - this.Q.get((int)this.C).height) / 2 - this.h.navigationGap() / 2;
                Render2D.hairline(drawContext, n4 + 10, n9, n3 - 20, false, Theme.EDGE_LOW);
            }
            for (Button button : this.Q) {
                button.render(drawContext, n2 >= this.h.navigationTop() && n2 < this.h.navigationBottom() ? n : -1, n2);
            }
        }
        finally {
            drawContext.disableScissor();
        }
        if (this.h.navigationScrollLimit(this.Q.size()) > 0) {
            GlassUi.scrollbar(drawContext, n4 + n3 - 4, this.h.navigationTop(), this.h.navigationBottom() - this.h.navigationTop(), this.Q.size() * this.h.navigationPitch(this.Q.size()) + this.h.navigationGap(), this.b);
        }
        Render2D.hairline(drawContext, n4 + 10, this.h.navigationBottom() + 6, n3 - 20, false, Theme.EDGE_LOW);
        double d = this.B.hoverAmount(n, n2);
        if (d > 0.001) {
            RoundedUi.round(drawContext, this.B.x, this.B.y, this.B.width, this.B.height, Theme.RADIUS_PANEL, ColorUtil.alpha(Theme.TEXT, d * 0.05));
        }
        int n10 = this.h.accountSize();
        int n11 = this.B.x + 6;
        int n12 = this.h.accountY();
        ClickGuiAccount clickGuiAccount = MenuServices.linkedAccount();
        if (!MenuServices.drawLinkedAvatar(drawContext, n11, n12, n10)) {
            this.A.draw(drawContext, n11, n12, n10);
        }
        Render2D.circle(drawContext, n11 + n10 - 3, n12 + n10 - 3, 4, Theme.SOLID | 0xFF000000);
        Render2D.circle(drawContext, n11 + n10 - 3, n12 + n10 - 3, 3, clickGuiAccount.dot());
        int n13 = n11 + n10 + 8;
        int n14 = Math.max(1, this.B.x + this.B.width - 6 - n13);
        String string3 = FontManager.uiEllipsis(clickGuiAccount.name() != null ? clickGuiAccount.name() : this.client.getSession().getUsername(), n14, FontManager.Weight.MEDIUM);
        String string4 = FontManager.uiEllipsis(clickGuiAccount.status(), n14, FontManager.Role.HELP);
        FontManager.uiDraw(drawContext, string3, n13, n12 + 1, Theme.TEXT, FontManager.Weight.MEDIUM);
        FontManager.uiDraw(drawContext, string4, n13, n12 + 13, Theme.MUTED, FontManager.Role.HELP);
        if (this.B.focused && this.B.keyboardFocus) {
            GlassUi.focus(drawContext, this.B.x, this.B.y, this.B.width, this.B.height, Theme.RADIUS_PANEL);
        }
    }

    private void x(DrawContext drawContext) {
        Button button = null;
        for (Button button2 : this.Q) {
            if (!button2.selected) continue;
            button = button2;
            break;
        }
        double d = this.f.to(button != null ? 1.0 : 0.0, 180);
        if (button != null) {
            int n = button.y - this.h.navigationTop() + this.b;
            if (!this.P) {
                this.q.reset(n);
                this.P = true;
            }
            this.q.to(n, 200);
        }
        if (!this.P || d < 0.01) {
            return;
        }
        Button button3 = this.Q.getFirst();
        float f = (float)(this.h.navigationTop() - this.b) + (float)this.q.value();
        RoundedUi.round(drawContext, button3.x, f, button3.width, button3.height, Theme.RADIUS_PANEL, ColorUtil.alpha(Theme.TEXT, 0.075 * d));
    }

    @Override
    protected boolean accepts(Component component, double d, double d2) {
        if (!super.accepts(component, d, d2)) {
            return false;
        }
        boolean bl = this.h.containsSidebar(d, d2);
        if (this.Q.contains(component)) {
            return bl && d2 >= (double)this.h.navigationTop() && d2 < (double)this.h.navigationBottom();
        }
        if (component == this.B) {
            return bl;
        }
        if (bl) {
            return false;
        }
        if (this.G.contains(component) || this.y.containsValue(component)) {
            return !this.V() && d2 >= (double)this.h.bodyTop() && d2 < (double)this.h.bottom() && d >= (double)this.h.contentX() && d < (double)this.p2();
        }
        return true;
    }

    @Override
    public boolean mouseClicked(Click click2, boolean bl) {
        boolean bl2 = false;
        Component component;
        if (this.u) {
            return true;
        }
        this.d = true;
        click2 = this.n(click2);
        this.m();
        WorkspaceView workspaceView = this.p();
        Component component2 = component = workspaceView == null ? null : workspaceView.currentFocus();
        if (component != null && component.captureMouse(KeyCodes.button(click2))) {
            return true;
        }
        if (KeyCodes.button(click2) > 1 && MenuServices.getClickUiKey() == InputBinding.mouse(KeyCodes.button(click2))) {
            this.close();
            return true;
        }
        if (this.isModern()) {
            if (MenuServices.worldMenuGrab(this, click2.x(), click2.y(), KeyCodes.button(click2), this.h)) {
                if (workspaceView != null) {
                    workspaceView.blurFocus();
                }
                return true;
            }
            return this.modern.mouseClicked(click2, click2.x(), click2.y(), KeyCodes.button(click2));
        }
        if (workspaceView != null && workspaceView.modal()) {
            return workspaceView.mouseClicked(click2, bl);
        }
        if (MenuServices.worldMenuGrab(this, click2.x(), click2.y(), KeyCodes.button(click2), this.h)) {
            if (workspaceView != null) {
                workspaceView.blurFocus();
            }
            return true;
        }
        for (Button button : this.Q) {
            if (!this.accepts(button, click2.x(), click2.y())) continue;
            if (button.selected && this.e.equals("Modules")) {
                return button.click(click2.x(), click2.y(), KeyCodes.button(click2));
            }
            return super.mouseClicked(click2, bl);
        }
        if (this.h.containsSidebar(click2.x(), click2.y())) {
            if (workspaceView != null) {
                workspaceView.blurFocus();
            }
            return super.mouseClicked(click2, bl);
        }
        if (this.t() > 0.2 && this.m.contains(click2.x(), click2.y()) && click2.x() < (double)this.g()) {
            return super.mouseClicked(click2, bl);
        }
        bl2 = this.O != null ? this.h.containsWorkspace(click2.x(), click2.y()) : this.t() > 0.2 && (!this.D || this.h.columns()) && click2.x() >= (double)this.h.moduleInspectorClipLeft(this.K) && click2.x() < (double)this.g() && click2.y() >= (double)this.w() && click2.y() < (double)this.H();
        if (workspaceView != null && bl2) {
            if (this.focused != null) {
                this.focused.blur();
            }
            this.dragged = null;
            this.focused = null;
            if (this.D && this.O == null) {
                return true;
            }
            return workspaceView.mouseClicked(click2, bl);
        }
        if (workspaceView != null) {
            workspaceView.blurFocus();
        }
        return super.mouseClicked(click2, bl);
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        if (this.u) {
            return true;
        }
        Vector2f vector2f = this.K(d, d2);
        d = vector2f.x;
        d2 = vector2f.y;
        this.m();
        if (this.isModern()) {
            return this.modern.mouseScrolled(d, d2, d3, d4);
        }
        WorkspaceView workspaceView = this.p();
        if ((workspaceView == null || !workspaceView.modal()) && this.h.containsSidebar(d, d2)) {
            if (d2 >= (double)this.h.navigationTop() && d2 < (double)this.h.navigationBottom()) {
                this.b -= (int)(d4 * 28.0);
                this.m();
            }
            return true;
        }
        if (workspaceView != null && !this.D && (!this.h.detachedInspector() || this.t() > 0.2) && workspaceView.mouseScrolled(d, d2, d3, d4)) {
            return true;
        }
        if (this.e.equals("Modules") && !this.V() && d >= (double)this.h.contentX() && d < (double)this.p2() && d2 >= (double)this.h.bodyTop() && d2 < (double)this.h.bottom()) {
            this.c -= (int)(d4 * 27.0);
            this.m();
            return true;
        }
        return false;
    }

    @Override
    protected void focusChanged(Component component) {
        if (this.Q.contains(component)) {
            if (component.y < this.h.navigationTop()) {
                this.b -= this.h.navigationTop() - component.y;
            } else if (component.y + component.height > this.h.navigationBottom()) {
                this.b += component.y + component.height - this.h.navigationBottom();
            }
            this.m();
        }
        if (this.G.contains(component) || this.y.containsValue(component)) {
            int n = 0;
            for (Map.Entry<Button, FavoriteControl> entry : this.y.entrySet()) {
                if (entry.getValue() != component) continue;
                component = entry.getKey();
                break;
            }
            int n2 = n = this.Z.containsKey(component) ? this.Z.get((Object)component).y : component.y;
            if (n < this.h.bodyTop()) {
                this.c -= this.h.bodyTop() - n;
            } else if (component.y + component.height > this.h.bottom()) {
                this.c += component.y + component.height - this.h.bottom();
            }
            this.v.reset(this.c);
            this.m();
        }
    }

    static boolean closeOnEscape(int n, Component component, Component component2, Runnable runnable) {
        if (n != 256) {
            return false;
        }
        if (component != null) {
            component.key(n);
        }
        if (component2 != null && component2 != component) {
            component2.key(n);
        }
        runnable.run();
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (this.u) {
            return true;
        }
        WorkspaceView workspaceView = this.p();
        if (this.isModern()) {
            if (this.modern.keyPressed(keyInput, KeyCodes.key(keyInput))) {
                return true;
            }
            return ClickGui.closeOnEscape(KeyCodes.key(keyInput), workspaceView == null ? null : workspaceView.currentFocus(), this.Y != null && this.Y.focused ? this.Y : this.focused, this::close);
        }
        if (ClickGui.closeOnEscape(KeyCodes.key(keyInput), workspaceView == null ? null : workspaceView.currentFocus(), this.focused, this::close)) {
            return true;
        }
        if (this.Y != null && this.e.equals("Modules") && this.focused == this.Y && (workspaceView == null || !workspaceView.modal()) && KeyCodes.key(keyInput) == 258 && (keyInput.modifiers() & 1) == 0 && this.Y.acceptCompletion()) {
            return true;
        }
        if (!(KeyCodes.key(keyInput) != 258 || workspaceView != null && workspaceView.modal())) {
            int n = 0;
            int n2;
            ArrayList<Component> arrayList = new ArrayList<Component>();
            this.controls.stream().filter(component -> component.visible && component.enabled).forEach(arrayList::add);
            if (!(workspaceView == null || this.D || this.h.detachedInspector() && !(this.t() > 0.2))) {
                arrayList.addAll(workspaceView.keyboardControls());
            }
            Component component2 = workspaceView != null && workspaceView.currentFocus() != null ? workspaceView.currentFocus() : this.focused;
            int n3 = n2 = (keyInput.modifiers() & 1) != 0 ? -1 : 1;
            int n4 = component2 == null ? (n2 > 0 ? -1 : 0) : (n = arrayList.indexOf(component2));
            if (this.focused != null) {
                this.focused.blur();
            }
            this.focused = null;
            if (workspaceView != null) {
                workspaceView.blurFocus();
            }
            if (!arrayList.isEmpty()) {
                Component component3 = (Component)arrayList.get(Math.floorMod(n + n2, arrayList.size()));
                if (this.controls.contains(component3)) {
                    this.focused = component3;
                    component3.keyboardFocus = true;
                    component3.focused = true;
                    this.focusChanged(component3);
                } else {
                    workspaceView.focusControl(component3);
                }
            }
            return true;
        }
        if (workspaceView != null && (workspaceView.currentFocus() != null || workspaceView.modal())) {
            return workspaceView.keyPressed(keyInput);
        }
        return super.keyPressed(keyInput);
    }

    @Override
    public boolean charTyped(CharInput charInput) {
        if (this.u) {
            return true;
        }
        if (this.isModern()) {
            return this.modern.charTyped(charInput);
        }
        WorkspaceView workspaceView = this.p();
        return workspaceView != null && workspaceView.currentFocus() != null ? workspaceView.charTyped(charInput) : super.charTyped(charInput);
    }

    @Override
    public boolean mouseDragged(Click click2, double d, double d2) {
        if (this.u || (this.D && this.O == null && !this.isModern())) {
            return true;
        }
        Vector2f vector2f = this.K(click2.x(), click2.y());
        Vector2f vector2f2 = this.K(click2.x() - d, click2.y() - d2);
        click2 = this.n(click2);
        d = vector2f.x - vector2f2.x;
        d2 = vector2f.y - vector2f2.y;
        if (this.isModern()) {
            return this.modern.mouseDragged(click2, click2.x(), click2.y(), d, d2);
        }
        WorkspaceView workspaceView = this.p();
        return workspaceView != null && workspaceView.mouseDragged(click2, d, d2) || super.mouseDragged(click2, d, d2);
    }

    @Override
    public boolean mouseReleased(Click click2) {
        this.d = false;
        click2 = this.n(click2);
        if (this.isModern()) {
            this.modern.mouseReleased(click2);
            return super.mouseReleased(click2);
        }
        if (this.p() != null) {
            this.p().mouseReleased(click2);
        }
        return super.mouseReleased(click2);
    }

    public void tick() {
        this.c();
        if (this.g && System.nanoTime() >= this.I) {
            this.g = false;
            this.n();
        }
        if (!this.u && this.p() != null) {
            this.p().tick();
        }
    }

    @Override
    public void rememberView() {
        if (this.R != ModuleCategory.FAVORITES) {
            UiState.category = this.R.name();
        }
        UiState.clickGui = new UiState.ClickGuiView(this.e, this.i == null ? "" : this.i.getName(), this.F, this.c, this.X.scroll);
    }

    public void removed() {
        if (this.M != null && !this.u) {
            this.M.finish();
        }
        if (this.O != null) {
            this.O.suspend();
        }
        this.X.suspend();
        this.rememberView();
        if (this.U) {
            this.d2();
        }
        MenuServices.saveCurrentProfileLater();
        BlacklistLog.debug("GUI", "ClickGUI closed; atomic preference save queued without blocking input", new Object[0]);
    }
}

