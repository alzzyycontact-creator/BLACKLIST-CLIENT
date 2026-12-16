/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui;

import com.blacklist.bot.BotPanel;
import com.blacklist.gui.ClickGuiModulePages;
import com.blacklist.gui.HatCatalog;
import com.blacklist.gui.MapartPanel;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.ModuleToggle;
import com.blacklist.gui.SettingPresentation;
import com.blacklist.gui.SkyControls;
import com.blacklist.gui.WaypointPanel;
import com.blacklist.gui.WorkspaceLayout;
import com.blacklist.gui.WorkspaceView;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.SectionHeading;
import com.blacklist.gui.component.SettingControl;
import com.blacklist.mapart.BlacklistMaparts;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.AimAssist;
import com.blacklist.module.modules.combat.AutoTrap;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.CustomCrosshair;
import com.blacklist.module.modules.render.HitFX;
import com.blacklist.module.modules.render.HitSounds;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.KillFX;
import com.blacklist.module.modules.render.MenuWallpaper;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.CrosshairDrawing;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import com.blacklist.waypoint.Waypoints;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

final class ModuleInspector
extends WorkspaceView {
    private Module r;
    private String N = "";
    private final Map<Module, ClickGuiModulePages.Page> l = new IdentityHashMap<Module, ClickGuiModulePages.Page>();
    private ClickGuiModulePages.Page M;
    private final ClickGuiModulePages.Inspector L = new ClickGuiModulePages.Inspector(){

        @Override
        public Screen screen() {
            return ModuleInspector.this.host.screen();
        }

        @Override
        public void text(String string) {
            ModuleInspector.this.text(string);
        }

        @Override
        public void text(Supplier<String> supplier) {
            ModuleInspector.this.text(supplier);
        }

        @Override
        public Button command(String string, Runnable runnable) {
            return ModuleInspector.this.command(string, runnable);
        }

        @Override
        public void add(Component component) {
            ModuleInspector.this.add(component);
        }

        @Override
        public void rebuild() {
            ModuleInspector.this.build();
            ModuleInspector.this.layout();
        }
    };
    private final Map<Button, BotPanel.Action> Y = new IdentityHashMap<Button, BotPanel.Action>();
    private BotPanel.Status y;
    private Object b;
    private WaypointPanel f;
    private MapartPanel P;
    private int w;
    private int S;
    private final Set<String> g = new HashSet<String>();
    private final Map<String, Button> C = new HashMap<String, Button>();
    private final Map<Component, BooleanSupplier> v = new IdentityHashMap<Component, BooleanSupplier>();
    private String D;
    private ModuleToggle V;
    private HatCatalog O;
    private int G;
    private Component e;

    ModuleInspector() {
        super("Module");
    }

    void smokeKnifePreviewInteraction() {
        KnifePreview preview = this.content.stream().filter(KnifePreview.class::isInstance)
                .map(KnifePreview.class::cast).findFirst().orElseThrow();
        preview.smokeInteraction();
    }

    static boolean catalog(Module module) {
        if (MenuServices.modulePages().widePage(module)) {
            return true;
        }
        return module instanceof ChinaHat;
    }

    void select(Module module) {
        Module module2;
        Module module3 = this.r;
        if (module3 instanceof HitSounds hitSounds) {
            hitSounds.stopPreview();
        }
        this.r = module;
        this.g.clear();
        this.scroll = 0;
        if (!(module instanceof ChinaHat)) {
            this.O = null;
        } else {
            module2 = (ChinaHat)module;
            if (this.O == null || this.O.module != module2) {
                this.O = new HatCatalog((ChinaHat)module2, this::H);
            }
        }
        ClickGuiModulePages.Page page = this.M = module == null ? null : this.l.computeIfAbsent(module, MenuServices.modulePages()::page);
        if (this.M != null) {
            this.M.select();
        }
        this.N = "";
        this.build();
    }

    void revealBounds(WorkspaceLayout workspaceLayout, int n, int n2) {
        this.w = n;
        this.S = n2;
        this.resize(workspaceLayout);
    }

    @Override
    protected double revealAmount() {
        return 1.0;
    }

    @Override
    protected boolean renderPopupInline() {
        return false;
    }

    @Override
    protected boolean horizontalInput(double d) {
        return d >= (double)this.w && d < (double)this.S;
    }

    void refreshSettings() {
        int n = this.scroll;
        this.build();
        this.layout();
        this.scroll = n;
        this.layout();
    }

    @Override
    protected void build() {
        Object object;
        Object object2;
        Object object3;
        Object object4;
        String string;
        ClickGuiModulePages.Page page = this.M;
        this.clear();
        this.C.clear();
        this.v.clear();
        this.V = null;
        this.Y.clear();
        this.y = null;
        this.e = null;
        if (this.r == null) {
            return;
        }
        Module module = this.r;
        if (module instanceof SkyControls skyControls) {
            string = (String)skyControls.style().getValue();
        } else {
            string = null;
        }
        this.D = string;
        this.title = module.getDisplayName();
        this.V = new ModuleToggle("", module);
        this.controls.add(this.V);
        if (this.O == null && !module.getDescription().isBlank()) {
            this.text(module.getDescription());
        }
        if (this.O != null) {
            this.C(this.O);
        }
        if (module instanceof com.blacklist.module.modules.player.FakePlayer dummy) {
            this.text(dummy::getStatus);
            this.command("Respawn now", dummy::respawn);
            this.command("Totem training preset", () -> { dummy.trainingPreset(true); this.refreshSettings(); });
            this.command("KillFX test preset", () -> { dummy.trainingPreset(false); this.refreshSettings(); });
            this.text("Local dummy only. KillFX preset does not enable or alter KillFX itself.");
        }
        if (module instanceof com.blacklist.module.modules.player.Performance performance) {
            this.text(performance::measurementStatus);
            this.text(performance::budgetStatus);
            this.command("Reset frame measurement", com.blacklist.render.RenderProfiler.frames::reset);
            this.text("Frame intervals include FPS limits and CPU/GPU waits. Compare the same scene; this is not a GPU benchmark.");
        }
        if (module instanceof AutoTrap trap) this.text(trap::getStatus);
        if (module instanceof Aura aura) this.text(() -> ModuleInspector.z(aura));
        if (module instanceof AimAssist aim) this.text(() -> ModuleInspector.r(aim));
        if (module instanceof com.blacklist.module.modules.render.SwordModels knives) this.add(new KnifePreview(knives));
        if (module instanceof CustomCrosshair crosshair) {
            this.add(new CrosshairPreview(crosshair));
            object4 = this.command("Clear drawing", crosshair::clearDrawing);
            ((Button)object4).outlined = true;
            this.v.put((Component)object4, crosshair::drawsOwn);
        }
        if (page != null) {
            page.beforeSettings(this.L);
        }
        object4 = new HashMap();
        if (module instanceof BotPanel bot) {
            BotPanel.Status record = bot.status();
            if (record != null) {
                java.util.Iterator<BotPanel.Group> groupIt = bot.settingGroups().iterator();
                while (groupIt.hasNext()) {
                    object = groupIt.next();
                    ((HashMap)object4).put(((BotPanel.Group)object).title(), object);
                }
                this.y = record;
                Component preview = ModuleInspector.catalog(module) ? bot.preview() : null;
                if (preview != null && MenuServices.modulePages().standingPicture(preview)) {
                    this.e = preview;
                    this.controls.add(preview);
                }
                this.text(() -> this.y.text(), () -> this.y.problem() ? -996986 : Theme.TEXT);
            } else {
                this.text(bot::summary);
                this.text(() -> bot.detail());
                object2 = bot.preview();
                if (object2 != null) {
                    this.add((Component)object2);
                }
                object = null;
                for (BotPanel.Command command : bot.commands()) {
                    if (!command.section().equals(object)) {
                        object = command.section();
                        this.add(new SectionHeading((String)object));
                    }
                    this.command(command.label(), () -> {
                        this.N = command.run().get();
                    });
                }
                this.text(() -> this.N);
            }
        }
        if (module instanceof Waypoints) {
            object3 = (Waypoints)module;
            if (this.f == null || this.f.module != object3) {
                this.f = new WaypointPanel((Waypoints)object3, this);
            }
            this.f.build();
        } else {
            this.f = null;
        }
        if (module instanceof BlacklistMaparts) {
            object3 = (BlacklistMaparts)module;
            if (this.P == null || this.P.module != object3) {
                this.P = new MapartPanel((BlacklistMaparts)object3, this);
            }
            this.P.build();
        } else {
            this.P = null;
        }
        for (SettingPresentation.Group group : this.O != null ? List.<SettingPresentation.Group>of() : SettingPresentation.groups(module)) {
            if (group.collapsed()) {
                object2 = (this.g.contains(group.title()) ? "Hide " : "Show ") + group.title().toLowerCase(Locale.ROOT);
                object = this.command((String)object2, () -> {
                    boolean bl = this.C.get((Object)group.title()).keyboardFocus;
                    if (module instanceof BotPanel) {
                        this.b = null;
                    }
                    if (!this.g.remove(group.title())) {
                        this.g.add(group.title());
                    }
                    this.build();
                    this.layout();
                    if (bl) {
                        this.focusControl(this.C.get(group.title()));
                    }
                });
                this.C.put(group.title(), (Button)object);
                if (!((HashMap)object4).isEmpty()) {
                    ((Button)object).outlined = true;
                }
                this.v.put((Component)object, () -> group.settings().stream().anyMatch(Setting::isVisible));
                if (!this.g.contains(group.title())) continue;
            }
            object = (object2 = (BotPanel.Group)((HashMap)object4).get(group.title())) == null ? null : ((BotPanel.Group)object2).setup();
            this.add(new SectionHeading(group.title(), () -> group.settings().stream().anyMatch(Setting::isVisible), group.chips()));
            if (object != null) {
                this.text(((BotPanel.Setup)object).value());
                Supplier<String> supplier = ((BotPanel.Setup)object).value();
                this.v.put((Component)this.content.getLast(), () -> ModuleInspector.B((Supplier)supplier));
                if (!((BotPanel.Setup)object).settingsFirst()) {
                    this.T((BotPanel.Setup)object);
                }
            }
            for (Setting setting : group.settings()) {
                Object object7;
                if (page != null && page.setting(this.L, setting) || setting instanceof NumberSetting && ((NumberSetting)(object7 = (NumberSetting)setting)).isRangeUpper()) continue;
                if (group.chips()) {
                    this.add(SettingControl.chip(setting));
                } else {
                    this.add(new SettingControl(setting));
                }
                if (module instanceof HitFX && setting == ((HitFX)(object7 = (HitFX)module)).presetSetting()) {
                    this.text(((HitFX)object7)::presetDescription);
                }
                if (!(module instanceof KillFX) || setting != ((KillFX)(object7 = (KillFX)module)).styleSetting()) continue;
                this.text(((KillFX)object7)::styleDescription);
            }
            if (object == null || !((BotPanel.Setup)object).settingsFirst()) continue;
            this.T((BotPanel.Setup)object);
        }
        if (module instanceof HudModule) {
            this.command("Open HUD editor", () -> this.host.openHudEditor());
        }
        if (module instanceof SkinChanger) {
            SkinChanger skinChanger = (SkinChanger)module;
            this.command("Apply skin", skinChanger::applySelection);
            this.command("Refresh skins", () -> this.H(skinChanger));
            this.command("Open skins folder", skinChanger::openFolder);
            this.text(() -> "Add a 64x64 or 64x32 PNG to the skins folder, then refresh.");
        }
        if (module instanceof MenuWallpaper) {
            MenuWallpaper wallpaper = (MenuWallpaper)module;
            wallpaper.refreshLibraryIfStale();
            this.command("Refresh images", () -> this.j(wallpaper));
            this.command("Open backgrounds folder", wallpaper::openFolder);
            this.text(() -> ModuleInspector.C(wallpaper));
        }
        if (page != null) {
            page.afterSettings(this.L);
        }
        if (module instanceof HitSounds) {
            object3 = (HitSounds)module;
            this.command("Preview sound", ((HitSounds)object3)::preview);
        }
        if (!(module instanceof SkyControls)) {
            this.add(new SectionHeading("Keybind"));
            KeybindSetting keybind = new KeybindSetting(module instanceof HudModule ? "Toggle HUD" : "Keybind", "Press a key or mouse button. For left or right click, click this field again. Escape/Delete clears the binding", module.getKeyBind());
            keybind.onChange(module::setKeyBind);
            this.add(new SettingControl(keybind));
            if (module.keybindMode() != null) {
                this.add(new SettingControl(module.keybindMode()));
            }
        }
        object3 = this.command("Reset module settings", () -> this.U(module, page));
        ((Button)object3).outlined = true;
    }

    private void C(HatCatalog hatCatalog) {
        ChinaHat chinaHat = hatCatalog.module;
        this.controls.add(hatCatalog.preview);
        this.text("Click a hat to wear it. You can wear several at once.");
        this.text(() -> "Hats is off. Turn it on to wear your hats in game.");
        this.v.put((Component)this.content.getLast(), () -> !chinaHat.isEnabled());
        for (HatCatalog.Card iterator : hatCatalog.cards()) {
            this.add(iterator);
        }
        Setting<?> setting = hatCatalog.focus();
        this.add(new SectionHeading(setting.getDisplayName()));
        this.text(() -> "Not worn. Click its card to put it on.");
        this.v.put((Component)this.content.getLast(), () -> !HatCatalog.worn(setting));
        for (Setting<?> setting2 : chinaHat.settingsOf(setting)) {
            SettingControl settingControl = new SettingControl(setting2);
            this.add(settingControl);
            this.v.put(settingControl, () -> HatCatalog.worn(setting));
        }
        this.add(new SectionHeading("Wearers", () -> true, true));
        for (Setting<?> setting2 : chinaHat.wearerSettings()) {
            this.add(SettingControl.chip(setting2));
        }
    }

    private void H() {
        Component component = this.focused;
        boolean bl = component != null && component.keyboardFocus;
        this.refreshSettings();
        if (bl && this.controls.contains(component)) {
            this.focusControl(component);
        }
    }

    @Override
    String helpText(int n, int n2) {
        if (this.e != null && this.e.visible && !this.dialog && this.e.contains(n, n2)) {
            return "Click to turn the picture a quarter and see another side of the schematic.";
        }
        if (this.O != null && !this.dialog) {
            if (this.O.preview.contains(n, n2) || this.O.preview.focused && this.O.preview.keyboardFocus) {
                return "Drag sideways or use the arrow keys to turn the preview.";
            }
            for (HatCatalog.Card card : this.O.cards()) {
                if (!card.visible || (!card.contains(n, n2) || n2 < this.contentTop || n2 >= this.contentBottom) && (!card.focused || !card.keyboardFocus)) continue;
                return card.style.getDescription() + ". Click to wear it and edit it; the switch or Space takes it on and off.";
            }
        }
        return super.helpText(n, n2);
    }

    @Override
    protected boolean componentShown(Component component) {
        BooleanSupplier booleanSupplier = this.v.get(component);
        return super.componentShown(component) && (booleanSupplier == null || booleanSupplier.getAsBoolean());
    }

    private void T(BotPanel.Setup setup) {
        Iterator<List<BotPanel.Action>> iterator = setup.rows().iterator();
        while (iterator.hasNext()) {
            List<BotPanel.Action> list = iterator.next();
            this.Y(list);
        }
        Component picture = this.e == null ? setup.picture().get() : null;
        if (picture != null) {
            this.add(picture);
        }
    }

    private void Y(List<BotPanel.Action> list) {
        if (list.isEmpty()) {
            return;
        }
        Object object = new Object();
        for (BotPanel.Action action : list) {
            Button button = new Button(action.label(), () -> {
                this.b = object;
                this.N = action.run().get();
            });
            button.configAction = true;
            button.rowKey = object;
            button.height = 24;
            button.enabled = action.available().getAsBoolean();
            this.Y.put(button, action);
            this.add(button);
        }
        this.text(() -> this.b == object ? this.N : "");
        this.v.put((Component)this.content.getLast(), () -> this.b == object && !this.N.isBlank());
    }

    private void S(BotPanel botPanel) {
        botPanel.panelTick();
        BotPanel.Status status = botPanel.status();
        if (status != null) {
            this.y = status;
        }
        this.Y.forEach((button, action) -> {
            button.enabled = action.available().getAsBoolean();
        });
    }

    @Override
    protected int titleX() {
        return this.G + 12;
    }

    @Override
    protected int titleY() {
        return this.frame.bodyTop() + 6;
    }

    @Override
    protected int bodyTop() {
        return this.frame.bodyTop() + 44;
    }

    @Override
    protected void renderExtra(DrawContext drawContext, int n, int n2) {
        if (this.V != null) {
            this.V.render(drawContext, n, n2);
        }
        Render2D.hairline(drawContext, this.G + 12, this.contentTop - 5, this.contentRight - this.G - 24, false, Theme.EDGE);
        if (this.O != null) {
            this.O.preview.render(drawContext, n, n2);
        }
        if (this.e != null && this.e.visible) {
            this.e.render(drawContext, n, n2);
        }
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2, float f) {
        super.render(drawContext, n, n2, f);
        if (this.O != null && !this.dialog) {
            this.O.renderPicture(drawContext, this.O.preview.visible ? this.O.preview.x : this.contentLeft, this.contentTop, this.contentRight, this.contentBottom);
        }
    }

    @Override
    protected void layout() {
        int n;
        if (this.frame == null) {
            return;
        }
        this.G = this.frame.columns() ? this.frame.inspectorX() : this.frame.contentX();
        this.contentLeft = this.G;
        this.contentRight = this.frame.right();
        this.contentTop = this.bodyTop();
        this.contentBottom = this.frame.bottom();
        if (this.V != null) {
            this.V.bounds(this.contentLeft + 8, this.frame.bodyTop() + 21, Math.max(1, this.contentRight - this.contentLeft - 20));
            this.V.height = 16;
        }
        if (this.O != null) {
            n = HatCatalog.paneWidth(this.contentRight - this.G);
            this.O.preview.place(this.G + 8, this.contentTop + 2, n, Math.max(0, this.contentBottom - this.contentTop - 10));
            if (n > 0) {
                this.contentLeft = this.G + 8 + n + 2;
            }
        }
        if (this.e != null) {
            n = HatCatalog.paneWidth(this.contentRight - this.G);
            MenuServices.modulePages().placePicture(this.e, this.G + 8, this.contentTop + 2, n, Math.max(0, this.contentBottom - this.contentTop - 10));
            if (n > 0) {
                this.contentLeft = this.G + 8 + n + 2;
            }
        }
        this.layoutContent();
    }

    @Override
    void suspend() {
        Module module = this.r;
        if (module instanceof HitSounds) {
            HitSounds hitSounds = (HitSounds)module;
            hitSounds.stopPreview();
        }
        super.suspend();
    }

    @Override
    public void close() {
        Module module = this.r;
        if (module instanceof HitSounds) {
            HitSounds hitSounds = (HitSounds)module;
            hitSounds.stopPreview();
        }
        this.host.closeSelection();
    }

    public void tick() {
        Object object;
        Module module = this.r;
        if (module instanceof SkyControls && !Objects.equals(this.D, ((SkyControls)(object = (SkyControls)module)).style().getValue())) {
            boolean bl = this.focused != null && this.focused.keyboardFocus;
            this.refreshSettings();
            if (bl) {
                this.content.stream().filter(component -> component instanceof SettingControl).findFirst().ifPresent(this::focusControl);
            }
        }
        if (this.M != null) {
            this.M.tick();
        }
        if ((module = this.r) instanceof BotPanel) {
            object = (BotPanel)((Object)module);
            this.S((BotPanel)object);
        }
        if (this.f != null) {
            this.f.tick();
        }
        if (this.P != null) {
            this.P.tick();
        }
    }

    private /* synthetic */ void U(Module module, ClickGuiModulePages.Page page) {
        for (Setting<?> setting : module.getSettings()) {
            setting.reset();
        }
        if (page != null) {
            page.reset();
        }
        this.build();
    }

    private static /* synthetic */ String C(MenuWallpaper menuWallpaper) {
        return "Put a PNG or JPG in config/blacklist-client/backgrounds, refresh, then pick it under Image.\n" + menuWallpaper.getStatus();
    }

    private /* synthetic */ void j(MenuWallpaper menuWallpaper) {
        menuWallpaper.refreshLibrary();
        this.build();
        this.layout();
    }

    private /* synthetic */ void H(SkinChanger skinChanger) {
        skinChanger.refreshLibrary();
        this.build();
        this.layout();
    }

    private static /* synthetic */ boolean B(Supplier supplier) {
        return !((String)supplier.get()).isBlank();
    }

    private static /* synthetic */ String r(AimAssist aimAssist) {
        return "Status: " + (aimAssist.isRuntimeActive() ? aimAssist.getStatus() : "Off");
    }

    private static /* synthetic */ String z(Aura aura) {
        return "Status: " + (aura.isRuntimeActive() ? aura.getStatus() : "Off");
    }

    private static final class CrosshairPreview
    extends Component {
        private static final int B = 88;
        private static final int K = 6;
        private static final int m = 14;
        private static final int T = 15;
        private static final int H = -14999514;
        private static final int o = -14275533;
        private static final int A = -13880517;
        private static final int D = -12958899;
        private final CustomCrosshair X;
        private boolean Z;
        private boolean Q;
        private int w;
        private int p;

        CrosshairPreview(CustomCrosshair customCrosshair) {
            this.X = customCrosshair;
            this.height = 88;
        }

        @Override
        public void bounds(int n, int n2, int n3) {
            super.bounds(n, n2, n3);
            int n4 = this.height = this.X.drawsOwn() ? 12 + 15 * this.T() + 14 : 88;
            if (!this.X.drawsOwn()) {
                this.release();
            }
        }

        private int b() {
            return Math.clamp((long)(this.width / 3), 56, 96);
        }

        private int O() {
            return this.width - this.b() - 4;
        }

        private int T() {
            return Math.clamp((long)((this.O() - 12) / 15), 3, 10);
        }

        private int G() {
            return this.x + (this.O() - 15 * this.T()) / 2;
        }

        private int u() {
            return this.y + 6;
        }

        private int R(double d) {
            return (int)Math.floor((d - (double)this.G()) / (double)this.T());
        }

        private int k(double d) {
            return (int)Math.floor((d - (double)this.u()) / (double)this.T());
        }

        private static boolean R(int n, int n2) {
            return n >= 0 && n2 >= 0 && n < 15 && n2 < 15;
        }

        @Override
        public void render(DrawContext drawContext, int n, int n2) {
            int n3;
            int n4;
            int n5;
            if (!this.X.drawsOwn()) {
                int n6 = this.width / 2;
                this.v(drawContext, this.x, this.y, n6 - 4, this.height, true);
                this.v(drawContext, this.x + n6, this.y, n6 - 4, this.height, false);
                return;
            }
            int n7 = this.O();
            int n8 = this.T();
            int n9 = this.G();
            int n10 = this.u();
            int n11 = n8 >= 5 ? 1 : 0;
            GlassUi.round(drawContext, this.x, this.y, n7, this.height, 5, -14999514);
            CrosshairDrawing crosshairDrawing = this.X.drawing();
            int n12 = this.X.canvasColor();
            int n13 = 7;
            for (n5 = 0; n5 < 15; ++n5) {
                for (n4 = 0; n4 < 15; ++n4) {
                    int n14 = n9 + n4 * n8;
                    n3 = n10 + n5 * n8;
                    if (crosshairDrawing.filled(n4, n5)) {
                        Render2D.rect(drawContext, n14, n3, n8, n8, n12);
                        continue;
                    }
                    Render2D.rect(drawContext, n14, n3, n8 - n11, n8 - n11, n4 == n13 && n5 == n13 ? -12958899 : (n4 == n13 || n5 == n13 ? -13880517 : -14275533));
                }
            }
            n5 = this.R(n);
            n4 = this.k(n2);
            if (n >= 0 && CrosshairPreview.R(n5, n4)) {
                Render2D.outline(drawContext, n9 + n5 * n8 - 1, n10 + n4 * n8 - 1, n8 + 1, n8 + 1, -1056964609);
            }
            String string = FontManager.uiEllipsis("Left click draws, right click erases", Math.max(1, n7 - 12), FontManager.Role.HELP);
            FontManager.uiDraw(drawContext, string, this.x + 6, n10 + 15 * n8 + 4, -6643287, FontManager.Role.HELP);
            n3 = this.x + n7 + 4;
            int n15 = this.b() - 4;
            int n16 = (this.height - 4) / 2;
            this.v(drawContext, n3, this.y, n15, n16, true);
            this.v(drawContext, n3, this.y + n16 + 4, n15, this.height - n16 - 4, false);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        private void v(DrawContext drawContext, int n, int n2, int n3, int n4, boolean bl) {
            double d = Math.min((double)(n3 - 8) / 2.0, (double)n4 / 2.0 - 15.0);
            double d2 = Math.min(1.0, Math.max(1.0, d) / (double)CustomCrosshair.previewRadius());
            GlassUi.round(drawContext, n, n2, n3, n4, 5, bl ? -14999514 : -2762790);
            FontManager.uiDraw(drawContext, bl ? "Dark" : "Light", n + 7, n2 + 6, bl ? -4472376 : -12433328);
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate((float)n + (float)n3 / 2.0f, (float)n2 + (float)n4 / 2.0f + 7.0f);
                drawContext.getMatrices().scale((float)d2, (float)d2);
                CustomCrosshair.preview(drawContext, 0, 0);
            }
            finally {
                drawContext.getMatrices().popMatrix();
            }
        }

        @Override
        public boolean click(double d, double d2, int n) {
            int n2;
            if (!this.X.drawsOwn() || n > 1) {
                return false;
            }
            int n3 = this.R(d);
            if (!CrosshairPreview.R(n3, n2 = this.k(d2))) {
                return false;
            }
            this.Q = n == 0 && !this.X.drawing().filled(n3, n2);
            this.Z = true;
            this.w = n3;
            this.p = n2;
            this.X.paint(n3, n2, this.Q);
            return true;
        }

        @Override
        public void drag(double d, double d2) {
            if (!this.Z || !this.X.drawsOwn()) {
                return;
            }
            int n = this.R(d);
            int n2 = this.k(d2);
            int n3 = n - this.w;
            int n4 = n2 - this.p;
            int n5 = Math.max(Math.abs(n3), Math.abs(n4));
            for (int i = 1; i <= n5; ++i) {
                int n6;
                int n7 = this.w + (int)Math.round((double)n3 * (double)i / (double)n5);
                if (!CrosshairPreview.R(n7, n6 = this.p + (int)Math.round((double)n4 * (double)i / (double)n5))) continue;
                this.X.paint(n7, n6, this.Q);
            }
            this.w = n;
            this.p = n2;
        }

        @Override
        public void release() {
            if (!this.Z) {
                return;
            }
            this.Z = false;
            BlacklistLog.info("Crosshair", "Drawing edited: {} cells filled", this.X.drawing().count());
        }
    }
}

