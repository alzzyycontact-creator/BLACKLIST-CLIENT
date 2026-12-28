/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui;

import com.blacklist.config.UiState;
import com.blacklist.control.KeyCodes;
import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.HudEditor;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.HudServices;
import com.blacklist.gui.HudWorkspace;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.ComponentScreen;
import com.blacklist.gui.component.SettingControl;
import com.blacklist.gui.component.TextField;
import com.blacklist.module.Module;
import com.blacklist.module.ModuleRegistry;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import com.blacklist.render.UiOpacity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public final class HudEditorScreen
extends ComponentScreen {
    private static final List<String> K = List.of("Free", "Top left", "Top center", "Top right", "Center left", "Center", "Center right", "Bottom left", "Bottom center", "Bottom right");
    private final Screen v;
    private HudWorkspace J;
    private HudWorkspace.Layout C;
    private HudWorkspace.Panel T = HudWorkspace.Panel.NONE;
    private final List<Tool> U = new ArrayList<Tool>();
    private final List<Tool> f = new ArrayList<Tool>();
    private final List<Component> X = new ArrayList<Component>();
    private final Set<Component> P = Collections.newSetFromMap(new IdentityHashMap());
    private final Animation N = new Animation(1.0);
    private final Map<Setting<?>, Object> O = new IdentityHashMap();
    private TextField w;
    private Tool c;
    private Tool n;
    private Tool m;
    private Tool l;
    private NumberSetting x;
    private NumberSetting p;
    private NumberSetting D;
    private ModeSetting Z;
    private BooleanSetting q;
    private BooleanSetting M;
    private boolean s = true;
    private boolean z;
    private boolean h;
    private boolean i;
    private boolean L = true;
    private boolean e;
    private boolean S;
    private boolean A = true;
    private double R;
    private double I;
    private int a;
    private int t;
    private int o = -1;
    private int y = -1;
    private static boolean u;
    private String G = "";
    private Object H;

    public HudEditorScreen(Screen screen2) {
        super("HUD Editor");
        this.v = screen2;
    }

    public void edit(HudOverlay.Element element) {
        this.S(element);
    }

    public boolean livePreview() {
        return this.h;
    }

    private boolean K(HudOverlay.Element element) {
        return HudServices.locked(element.id);
    }

    protected void init() {
        if (this.J == null) {
            ModuleRegistry moduleRegistry = HudServices.registry();
            List<Module> list = Stream.of(moduleRegistry.getModule("HUD"), moduleRegistry.getModule("TargetHUD"), moduleRegistry.getModule("Staff List"), moduleRegistry.getModule("CustomCrosshair")).filter(Objects::nonNull).toList();
            this.J = new HudWorkspace(HudServices::saveProfile, this::K, list);
            this.H = this.client.world;
            this.e = u;
            BlacklistLog.info("HUD editor", "Opened canvas with floating dock, {}x{}; profile {}", this.width, this.height, HudServices.activeProfile());
        } else {
            this.J.suspend();
        }
        HudOverlay.clearWorkspacePreview();
        this.E();
    }

    private Tool d(String string, String string2, Runnable runnable, BooleanSupplier booleanSupplier) {
        Tool tool = new Tool(string, string2, runnable, booleanSupplier);
        this.controls.add(tool);
        return tool;
    }

    private void q(Setting<?> setting, boolean bl) {
        SettingControl settingControl = new SettingControl(setting, true);
        this.X.add(settingControl);
        this.controls.add(settingControl);
        if (bl) {
            this.P.add(settingControl);
        }
    }

    private void R(String string, Runnable runnable, boolean bl, boolean bl2) {
        Button button = new Button(string, runnable);
        button.quiet = true;
        button.danger = bl2;
        button.height = 28;
        this.X.add(button);
        this.controls.add(button);
        if (bl) {
            this.P.add(button);
        }
    }

    private void z(String string, String string2, boolean bl, Consumer<Boolean> consumer) {
        BooleanSetting booleanSetting = new BooleanSetting(string, string2, bl);
        booleanSetting.onChange(consumer);
        this.q(booleanSetting, false);
    }

    private void E() {
        this.resetControls();
        this.U.clear();
        this.f.clear();
        this.X.clear();
        this.P.clear();
        this.w = null;
        this.D = null;
        this.p = null;
        this.x = null;
        this.Z = null;
        this.M = null;
        this.q = null;
        this.U.add(this.d("Widgets", "panels-top-left", () -> this.t(HudWorkspace.Panel.WIDGETS), () -> this.T == HudWorkspace.Panel.WIDGETS));
        this.c = this.d("Undo (Ctrl+Z)", "rotate-ccw", () -> {
            this.Q();
            this.J.undo();
        }, () -> false);
        this.c.iconOnly = true;
        this.U.add(this.c);
        this.n = this.d("Redo (Ctrl+Shift+Z)", "rotate-ccw", () -> {
            this.Q();
            this.J.redo();
        }, () -> false);
        this.n.mirrored = true;
        this.n.iconOnly = true;
        this.U.add(this.n);
        Tool tool = this.d("Editor options", "settings", () -> this.t(HudWorkspace.Panel.OPTIONS), () -> this.T == HudWorkspace.Panel.OPTIONS);
        tool.iconOnly = true;
        this.U.add(tool);
        this.m = this.d("Edit", "paintbrush", () -> {
            if (this.J.selected() != null) {
                if (this.T == HudWorkspace.Panel.STYLE || this.T == HudWorkspace.Panel.POSITION) {
                    this.r(HudWorkspace.Panel.NONE);
                } else {
                    this.S(this.J.selected());
                }
            }
        }, () -> this.T == HudWorkspace.Panel.STYLE || this.T == HudWorkspace.Panel.POSITION);
        this.U.add(this.m);
        Tool tool2 = this.d("Done", "", this::close, () -> false);
        tool2.primary = true;
        this.U.add(tool2);
        this.l = this.d("Save failed. Retry", "rotate-ccw", () -> {
            this.J.retrySave();
            this.o();
        }, () -> false);
        if (this.T != HudWorkspace.Panel.NONE) {
            Tool tool3 = this.d("Close panel", "x", () -> this.r(HudWorkspace.Panel.NONE), () -> false);
            tool3.iconOnly = true;
            this.f.add(tool3);
            if (this.T == HudWorkspace.Panel.WIDGETS) {
                this.w = new TextField("Search widgets", string -> {
                    this.G = string;
                    this.a = 0;
                    this.M();
                }, 80);
                this.w.value = this.G;
                this.controls.add(this.w);
                for (HudOverlay.Element element : HudOverlay.editable()) {
                    WidgetRow widgetRow = new WidgetRow(element);
                    this.X.add(widgetRow);
                    this.controls.add(widgetRow);
                }
            } else if (this.T == HudWorkspace.Panel.OPTIONS) {
                this.z("Snap to guides", "Align with screen edges and center", UiState.hudEditor.snapping(), bl -> this.J.guides((boolean)bl, UiState.hudEditor.grid()));
                this.z("Show grid", "Show an eight-pixel placement grid", UiState.hudEditor.grid(), bl -> this.J.guides(UiState.hudEditor.snapping(), (boolean)bl));
                BooleanSetting booleanSetting = new BooleanSetting("Preview hidden widgets", "Preview without enabling widgets", this.z);
                booleanSetting.visibleWhen(() -> !this.h);
                booleanSetting.onChange(bl -> {
                    this.z = bl;
                });
                SettingControl settingControl = new SettingControl(booleanSetting);
                this.X.add(settingControl);
                this.controls.add(settingControl);
                this.z("Use live content", "Show current gameplay content instead of samples", this.h, bl -> {
                    this.J.suspend();
                    this.h = bl;
                    HudOverlay.clearWorkspacePreview();
                });
                for (int scene = 1; scene <= com.blacklist.config.HudScenes.COUNT; scene++) {
                    final int slot = scene;
                    this.R("Save layout scene " + slot, () -> this.J.edit(() -> {
                        com.blacklist.config.HudScenes.capture(slot);
                        this.J.settingsChanged();
                    }), false, false);
                    this.R("Load layout scene " + slot, () -> this.J.edit(() -> {
                        if (!com.blacklist.config.HudScenes.exists(slot)) {
                            com.blacklist.render.BlacklistLog.info("HUD editor", "Layout scene {} is empty; save it first", slot);
                            return;
                        }
                        com.blacklist.config.HudScenes.apply(slot);
                    }), false, false);
                }
                this.R("Reset layout", () -> {
                    this.Q();
                    this.J.resetLayout();
                }, false, true);
            } else if (this.J.selected() != null) {
                this.f.add(this.d("Appearance", "", () -> this.r(HudWorkspace.Panel.STYLE), () -> this.T == HudWorkspace.Panel.STYLE));
                this.f.add(this.d("Position", "", () -> this.r(HudWorkspace.Panel.POSITION), () -> this.T == HudWorkspace.Panel.POSITION));
                HudOverlay.Element element = this.J.selected();
                if (this.T == HudWorkspace.Panel.STYLE) {
                    this.q = new BooleanSetting("Show widget", "Keep this widget visible in gameplay", HudOverlay.gameplayVisible(element));
                    this.q.onChange(bl -> {
                        if (!this.i) {
                            HudOverlay.setVisible(element, bl);
                            this.J.settingsChanged();
                        }
                    });
                    this.q(this.q, false);
                    this.E(element);
                    for (Setting<?> setting : HudOverlay.appearance(element)) {
                        this.q(setting, false);
                    }
                } else {
                    this.M = new BooleanSetting("Lock position", "Prevent moving and resizing this widget", this.K(element));
                    this.M.onChange(bl -> {
                        if (!this.i) {
                            this.G(element, (boolean)bl);
                        }
                    });
                    this.q(this.M, false);
                    this.x = new NumberSetting("X", "Horizontal position in GUI pixels", element.x(this.width), 0.0, this.width, 1.0);
                    this.p = new NumberSetting("Y", "Vertical position in GUI pixels", element.y(this.height), 0.0, this.height, 1.0);
                    this.x.onChange(d -> {
                        if (!this.i && !this.K(element)) {
                            element.move(d.intValue(), element.y(this.height), this.width, this.height);
                        }
                    });
                    this.p.onChange(d -> {
                        if (!this.i && !this.K(element)) {
                            element.move(element.x(this.width), d.intValue(), this.width, this.height);
                        }
                    });
                    this.q(this.x, true);
                    this.q(this.p, true);
                    this.E(element);
                    this.Z = new ModeSetting("Align", "Align within the full game viewport", HudEditorScreen.s(element), (String[])K.toArray(String[]::new));
                    this.Z.onChange(string -> {
                        if (this.i || this.K(element) || string.equals("Free")) {
                            return;
                        }
                        int n = K.indexOf(string) - 1;
                        UiState.positions.put(element.id, new UiState.Position((double)(n % 3) * 0.5, (double)(n / 3) * 0.5));
                    });
                    this.q(this.Z, true);
                    this.R("Reset placement", () -> {
                        this.Q();
                        if (!this.K(element)) {
                            this.J.edit(element::resetPlacement);
                        }
                    }, true, false);
                }
            }
        }
        this.M();
    }

    private void E(HudOverlay.Element element) {
        this.D = new NumberSetting("Size", "Uniform widget scale", element.requestedScale(), 0.2, 4.0, 0.01);
        this.D.onChange(d -> {
            if (!this.i && !this.K(element)) {
                element.resize((double)d);
            }
        });
        this.q(this.D, true);
    }

    private void t(HudWorkspace.Panel panel) {
        this.r(this.T == panel ? HudWorkspace.Panel.NONE : panel);
    }

    private void r(HudWorkspace.Panel panel) {
        this.Q();
        this.J.suspend();
        this.S = false;
        this.s = true;
        if (this.T == HudWorkspace.Panel.NONE || panel == HudWorkspace.Panel.WIDGETS || panel == HudWorkspace.Panel.OPTIONS) {
            this.y = -1;
            this.o = -1;
        }
        this.T = panel;
        this.a = 0;
        this.N.reset(this.A ? 0.0 : 1.0);
        this.N.to(1.0, 160);
        this.E();
    }

    private void S(HudOverlay.Element element) {
        this.Q();
        this.J.select(element);
        this.U(element);
        HudPlacement.Bounds bounds = HudOverlay.selectionBounds(HudOverlay.previewRendered(), element).orElse(element.bounds(this.width, this.height));
        this.o = bounds.x() + bounds.width() + 14;
        this.y = bounds.y();
        if (this.o + 260 > this.width - 12) {
            this.o = Math.max(12, bounds.x() - 274);
        }
        this.T = HudWorkspace.Panel.STYLE;
        this.s = true;
        this.a = 0;
        this.N.reset(this.A ? 0.0 : 1.0);
        this.N.to(1.0, 160);
        this.E();
    }

    private void c(HudOverlay.Element element) {
        this.Q();
        this.J.select(element);
        this.U(element);
        this.T = HudWorkspace.Panel.NONE;
        this.a = 0;
        this.E();
    }

    private void U(HudOverlay.Element element) {
        if (this.h && HudOverlay.selectionBounds(HudOverlay.previewRendered(), element).isEmpty()) {
            this.h = false;
        }
    }

    private void G(HudOverlay.Element element, boolean bl) {
        this.J.suspend();
        HudServices.locked(element.id, bl);
        this.o();
    }

    private void o() {
        u = !HudServices.saveLocal();
        this.e = u;
    }

    private boolean h(HudOverlay.Element element) {
        return this.G.isBlank() || (HudOverlay.label(element.id) + " " + element.id).toLowerCase(Locale.ROOT).contains(this.G.toLowerCase(Locale.ROOT));
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private boolean Q(Component component) {
        if (!(component instanceof WidgetRow)) return true;
        WidgetRow widgetRow = (WidgetRow)component;
        if (!this.h(widgetRow.element)) return false;
        return true;
    }

    private boolean U(Component component) {
        SettingControl settingControl;
        return !(component instanceof SettingControl) || (settingControl = (SettingControl)component).settingVisible();
    }

    private void M() {
        Object object;
        this.A = HudServices.motion();
        this.t = this.X.stream().filter(this::Q).filter(this::U).mapToInt(component -> component.height + 4).sum();
        this.C = HudWorkspace.Layout.calculate(this.width, this.height, this.T, this.t, this.o, this.y, this.s, this.J.dirty() || this.e);
        for (int i = 0; i < this.U.size(); ++i) {
            object = this.U.get(i);
            boolean bl = ((Tool)object).visible = this.C.dock() != null;
            if (!((Tool)object).visible) continue;
            HudEditorScreen.z((Component)object, this.C.tools().get(i));
        }
        this.c.enabled = this.J.canUndo();
        this.n.enabled = this.J.canRedo();
        this.m.enabled = this.J.selected() != null;
        boolean bl = this.l.visible = this.C.retry() != null;
        if (this.l.visible) {
            HudEditorScreen.z(this.l, this.C.retry());
        }
        HudPlacement.Bounds bounds = this.C.panel();
        object = this.C.body();
        for (Tool tool : this.f) {
            tool.visible = bounds != null;
        }
        if (bounds != null && !this.f.isEmpty()) {
            this.f.getFirst().bounds(bounds.x() + bounds.width() - 36, bounds.y() + 9, 26);
            this.f.getFirst().height = 26;
            if (this.f.size() == 3) {
                int n = (bounds.width() - 24) / 2;
                for (int i = 1; i < 3; ++i) {
                    this.f.get(i).bounds(bounds.x() + 10 + (i - 1) * (n + 4), bounds.y() + 43, n);
                    this.f.get((int)i).height = 26;
                }
            }
        }
        if (this.w != null) {
            boolean bl2 = this.w.visible = bounds != null;
            if (bounds != null) {
                this.w.bounds(bounds.x() + 10, bounds.y() + 43, bounds.width() - 20);
                this.w.height = 25;
            }
        }
        int n = object == null ? 0 : ((HudPlacement.Bounds)object).height();
        this.a = Math.clamp((long)this.a, 0, Math.max(0, this.t - n));
        int n2 = object == null ? 0 : ((HudPlacement.Bounds)object).y() - this.a;
        for (Component component2 : this.X) {
            boolean bl3 = this.Q(component2) && this.U(component2);
            component2.visible = object != null && bl3 && n2 + component2.height > ((HudPlacement.Bounds)object).y() && n2 < ((HudPlacement.Bounds)object).y() + ((HudPlacement.Bounds)object).height();
            boolean bl4 = component2.enabled = !this.P.contains(component2) || this.J.selected() == null || !this.K(this.J.selected());
            if (object == null || !bl3) continue;
            component2.bounds(((HudPlacement.Bounds)object).x(), n2, ((HudPlacement.Bounds)object).width());
            if (component2 instanceof SettingControl) {
                SettingControl settingControl = (SettingControl)component2;
                settingControl.popupBounds(((HudPlacement.Bounds)object).y(), ((HudPlacement.Bounds)object).y() + ((HudPlacement.Bounds)object).height());
            }
            n2 += component2.height + 4;
        }
        if (!(this.focused == null || this.focused.visible && this.focused.enabled)) {
            this.focused.blur();
            this.dragged = null;
            this.focused = null;
            this.N();
        }
    }

    private static void z(Component component, HudPlacement.Bounds bounds) {
        component.bounds(bounds.x(), bounds.y(), bounds.width());
        component.height = bounds.height();
    }

    @Override
    protected boolean accepts(Component component, double d, double d2) {
        return this.X.contains(component) ? component.contains(d, d2) && this.C.controlContains(new HudPlacement.Bounds(component.x, component.y, component.width, component.height), d, d2) : component.contains(d, d2);
    }

    @Override
    protected void focusChanged(Component component) {
        if (this.X.contains(component) && this.C.body() != null) {
            HudPlacement.Bounds bounds = this.C.body();
            if (component.y < bounds.y()) {
                this.a -= bounds.y() - component.y;
            }
            if (component.y + component.height > bounds.y() + bounds.height()) {
                this.a += component.y + component.height - bounds.y() - bounds.height();
            }
            this.M();
        }
    }

    private static String s(HudOverlay.Element element) {
        UiState.Position position = UiState.positions.get(element.id);
        if (position == null) {
            return element.id.equals("crosshair") ? "Center" : "Free";
        }
        int n = (int)Math.round(position.x() * 2.0);
        int n2 = (int)Math.round(position.y() * 2.0);
        return n >= 0 && n <= 2 && n2 >= 0 && n2 <= 2 && Math.abs(position.x() - (double)n * 0.5) < 0.001 && Math.abs(position.y() - (double)n2 * 0.5) < 0.001 ? K.get(n2 * 3 + n + 1) : "Free";
    }

    private void x() {
        HudOverlay.Element element = this.J.selected();
        if (element == null) {
            return;
        }
        this.i = true;
        try {
            if (this.x != null) {
                this.x.setValue(Double.valueOf(element.x(this.width)));
            }
            if (this.p != null) {
                this.p.setValue(Double.valueOf(element.y(this.height)));
            }
            if (this.D != null) {
                this.D.setValue(element.requestedScale());
            }
            if (this.Z != null) {
                this.Z.setValue(HudEditorScreen.s(element));
            }
            if (this.q != null) {
                this.q.setValue(HudOverlay.gameplayVisible(element));
            }
            if (this.M != null) {
                this.M.setValue(this.K(element));
            }
        }
        finally {
            this.i = false;
        }
    }

    private void S() {
        this.J.beginEdit();
        if (this.O.isEmpty() && this.J.selected() != null) {
            for (Setting<?> setting : HudOverlay.appearance(this.J.selected())) {
                this.O.put(setting, setting.getValue());
            }
        }
    }

    private void N() {
        if (this.O.entrySet().stream().anyMatch(entry -> !Objects.equals(entry.getValue(), ((Setting)entry.getKey()).getValue()))) {
            this.J.settingsChanged();
        }
        this.O.clear();
        this.J.completeEdit();
    }

    private void a() {
        this.dragged = null;
        this.focused = null;
        this.controls.clear();
        this.O.clear();
        HudOverlay.clearWorkspacePreview();
        this.T = HudWorkspace.Panel.NONE;
        this.S = false;
        this.a = 0;
    }

    private void Q() {
        if (this.J.synchronizeProfile()) {
            this.a();
            return;
        }
        if (this.focused != null) {
            this.focused.blur();
        }
        this.dragged = null;
        this.focused = null;
        this.N();
    }

    private boolean O() {
        SettingControl settingControl;
        Component component;
        return this.focused instanceof TextField || (component = this.focused) instanceof SettingControl && (settingControl = (SettingControl)component).textFocus();
    }

    @Override
    public boolean mouseClicked(Click click2, boolean bl) {
        if (this.client.player == null || this.client.world == null) {
            return true;
        }
        if (this.J.synchronizeProfile()) {
            this.a();
            this.E();
        }
        if (this.J.editor().gesturing()) {
            return true;
        }
        this.M();
        for (Object object : this.controls) {
            SettingControl settingControl;
            if (!(object instanceof SettingControl) || !(settingControl = (SettingControl)object).popupOpen()) continue;
            if (settingControl.popupContains(click2.x(), click2.y())) {
                this.S();
                settingControl.popupClick(click2.x(), click2.y(), KeyCodes.button(click2));
                this.dragged = settingControl;
                return true;
            }
            settingControl.closePopup();
        }
        Component component2 = this.controls.stream().filter(component -> this.accepts((Component)component, click2.x(), click2.y())).findFirst().orElse(null);
        if (component2 != this.focused) {
            this.Q();
        }
        if (component2 != null) {
            this.S();
            this.focused = component2;
            component2.focused = true;
            component2.keyboardFocus = false;
            if (component2.click(click2.x(), click2.y(), KeyCodes.button(click2))) {
                if (this.controls.contains(component2)) {
                    this.dragged = component2;
                } else {
                    this.dragged = null;
                    this.focused = null;
                }
            }
            if (!(this.dragged instanceof SettingControl) && !this.O()) {
                this.N();
            }
            return true;
        }
        if (this.C.panelContains(click2.x(), click2.y())) {
            if (KeyCodes.button(click2) == 0 && click2.y() < (double)(this.C.panel().y() + 39)) {
                this.S = true;
                this.R = click2.x() - (double)this.C.panel().x();
                this.I = click2.y() - (double)this.C.panel().y();
            }
            return true;
        }
        if (this.C.dock() != null && this.C.dock().contains(click2.x(), click2.y(), 0)) {
            return true;
        }
        if (this.T != HudWorkspace.Panel.NONE) {
            this.r(HudWorkspace.Panel.NONE);
        }
        if (this.C.canvasContains(click2.x(), click2.y())) {
            Object object;
            object = HudPlacement.topmost(HudOverlay.previewRendered(), rendered -> true, HudOverlay.Rendered::bounds, click2.x(), click2.y());
            if (KeyCodes.button(click2) == 1) {
                if (object == null) {
                    this.r(HudWorkspace.Panel.WIDGETS);
                } else {
                    this.S(((HudOverlay.Rendered)object).element());
                }
            } else if (KeyCodes.button(click2) == 0) {
                this.S();
                this.J.editor().click(click2.x(), click2.y(), 0, this.width, this.height, HudOverlay.previewRendered(), false);
            }
        }
        if (!this.J.editor().gesturing()) {
            this.N();
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click2, double d, double d2) {
        if (this.J.synchronizeProfile()) {
            this.a();
            this.E();
            return true;
        }
        if (!this.client.isWindowFocused()) {
            this.Z();
            return true;
        }
        if (this.S && this.C.panel() != null) {
            this.o = Math.max(0, (int)Math.round(click2.x() - this.R));
            this.y = Math.max(0, (int)Math.round(click2.y() - this.I));
            this.M();
            return true;
        }
        if (this.J.editor().gesturing()) {
            return this.J.editor().drag(click2.x(), click2.y(), KeyCodes.button(click2), this.width, this.height, this.client.isAltPressed(), this.client.isShiftPressed());
        }
        return super.mouseDragged(click2, d, d2);
    }

    @Override
    public boolean mouseReleased(Click click2) {
        if (this.J.synchronizeProfile()) {
            this.a();
            this.E();
            return true;
        }
        this.S = false;
        this.J.editor().release(KeyCodes.button(click2));
        super.mouseReleased(click2);
        if (!this.O()) {
            this.N();
        }
        return true;
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        if (this.J.synchronizeProfile()) {
            this.a();
            this.E();
            return true;
        }
        for (Component component : this.controls) {
            SettingControl settingControl;
            if (!(component instanceof SettingControl) || !(settingControl = (SettingControl)component).popupContains(d, d2)) continue;
            settingControl.popupScroll(d4);
            return true;
        }
        if (this.C.panelContains(d, d2)) {
            this.Q();
            this.a -= (int)Math.round(d4 * 28.0);
            this.M();
        }
        return true;
    }

    @Override
    public boolean charTyped(CharInput charInput) {
        if (this.J.synchronizeProfile()) {
            this.a();
            this.E();
            return true;
        }
        return super.charTyped(charInput);
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        boolean bl;
        if (this.J.synchronizeProfile()) {
            this.a();
            this.E();
        }
        int n = KeyCodes.key(keyInput);
        boolean bl2 = (keyInput.modifiers() & 2) != 0;
        boolean bl3 = bl = (keyInput.modifiers() & 1) != 0;
        if (this.O()) {
            if (n == 258) {
                this.Q();
                return super.keyPressed(keyInput);
            }
            this.S();
            boolean bl4 = super.keyPressed(keyInput);
            if (!this.O()) {
                this.N();
            }
            return bl4;
        }
        if (n == 256) {
            for (Component component : this.X) {
                SettingControl settingControl;
                if (!(component instanceof SettingControl) || !(settingControl = (SettingControl)component).popupOpen()) continue;
                settingControl.closePopup();
                return true;
            }
            if (this.T != HudWorkspace.Panel.NONE) {
                this.r(HudWorkspace.Panel.NONE);
            } else {
                this.close();
            }
            return true;
        }
        if (n == 290) {
            this.Q();
            this.J.suspend();
            this.T = HudWorkspace.Panel.NONE;
            this.S = false;
            this.s = !this.s;
            this.E();
            return true;
        }
        if (bl2 && (n == 90 || n == 89)) {
            this.Q();
            if (n == 89 || bl) {
                this.J.redo();
            } else {
                this.J.undo();
            }
            return true;
        }
        if (n == 87 && !bl2) {
            this.t(HudWorkspace.Panel.WIDGETS);
            return true;
        }
        HudOverlay.Element element = this.J.selected();
        if (n == 69 && !bl2 && element != null) {
            this.S(element);
            return true;
        }
        if (this.focused == null && element != null && !this.K(element) && n >= 262 && n <= 265) {
            int n2;
            int n3 = n2 = bl ? 10 : 1;
            this.J.nudge(n == 262 ? n2 : (n == 263 ? -n2 : 0), n == 264 ? n2 : (n == 265 ? -n2 : 0), this.width, this.height);
            return true;
        }
        if (this.focused == null && (n == 261 || n == 259) && element != null) {
            this.Q();
            this.J.edit(() -> element.hide(true));
            return true;
        }
        this.S();
        boolean bl5 = super.keyPressed(keyInput);
        if (!this.O()) {
            this.N();
        }
        return bl5;
    }

    private void Z() {
        this.S = false;
        this.Q();
        this.J.suspend();
    }

    public void tick() {
        if (this.J.synchronizeProfile()) {
            this.a();
            this.E();
        }
        if (this.client.world != this.H || this.client.player == null) {
            this.close();
            return;
        }
        boolean bl = this.client.isWindowFocused();
        if (!bl && this.L) {
            this.Z();
        }
        this.L = bl;
    }

    public void resize(int n, int n2) {
        if (this.J != null) {
            this.Z();
        }
        super.resize(n, n2);
    }

    public void close() {
        if (this.J != null) {
            this.Q();
            this.J.close();
        }
        if (this.e) {
            this.o();
        }
        if (this.J != null && this.J.dirty() || this.e) {
            HudServices.saveFailure();
        }
        this.client.setScreen(this.client.world == this.H ? this.v : null);
    }

    public void removed() {
        if (this.J != null) {
            this.Q();
            this.J.close();
        }
        BlacklistLog.debug("HUD editor", "Released canvas input", new Object[0]);
    }

    public void renderBackground(DrawContext drawContext, int n, int n2, float f) {
    }

    public void render(DrawContext drawContext, int n, int n2, float f) {
        if (this.J == null || this.client.player == null || this.client.world == null) {
            return;
        }
        if (this.J.synchronizeProfile()) {
            this.a();
            this.E();
        }
        this.M();
        if (UiState.hudEditor.grid() && !this.h) {
            HudEditor.grid(drawContext, this.width, this.height, this.height, 8, 5, 0x6FFFFFF, 0x12FFFFFF);
        }
        HudOverlay.renderWorkspace(drawContext, this.J.selected(), this.z, this.h);
        this.B(drawContext, n, n2);
        this.x();
        try (Theme.Scope scope = Theme.workspace(HudServices.light(), HudServices.opacity(), HudServices.gradient(), HudServices.look());){
            drawContext.createNewRootLayer();
            if (this.C.dock() != null) {
                HudEditorScreen.C(drawContext, this.C.dock());
                for (Tool object : this.U) {
                    object.render(drawContext, n, n2);
                }
                if (this.l.visible) {
                    this.l.render(drawContext, n, n2);
                }
                if (this.C.panel() == null && !this.J.editor().gesturing() && !this.l.visible) {
                    String string = this.J.selected() == null ? "HUD editor" : HudOverlay.label(this.J.selected().id);
                    String string2 = this.J.selected() == null ? "Drag to move  /  Right-click to edit" : "Right-click to edit  /  Arrows to nudge";
                    int n3 = FontManager.uiWidth(string, FontManager.Role.MODULE);
                    int n4 = FontManager.uiWidth(string2, FontManager.Role.HELP);
                    int n5 = Math.min(this.width - 24, n3 + n4 + 28);
                    int n6 = (this.width - n5) / 2;
                    int n7 = this.C.dock().y() - 28;
                    GlassUi.round(drawContext, n6, n7, n5, 21, 8, Theme.windowFill());
                    FontManager.uiDraw(drawContext, string, n6 + 9, n7 + 6, Theme.TEXT, FontManager.Role.MODULE);
                    if (n3 + n4 + 28 <= n5) {
                        FontManager.uiDraw(drawContext, string2, n6 + n3 + 19, n7 + 7, Theme.MUTED, FontManager.Role.HELP);
                    }
                }
            }
            this.h(drawContext, n, n2);
            for (Component component2 : this.X) {
                SettingControl settingControl;
                if (!(component2 instanceof SettingControl) || !(settingControl = (SettingControl)component2).popupOpen() || !component2.visible) continue;
                settingControl.renderPopup(drawContext, n, n2);
            }
            if (this.controls.stream().noneMatch(component -> {
                SettingControl settingControl;
                return component instanceof SettingControl && (settingControl = (SettingControl)component).popupOpen();
            })) {
                for (Tool tool : this.U) {
                    if (!tool.visible || !tool.contains(n, n2) && (!tool.focused || !tool.keyboardFocus)) continue;
                    tool.tooltip(drawContext);
                }
            }
        }
    }

    private static void C(DrawContext drawContext, HudPlacement.Bounds bounds) {
        GlassUi.shadow(drawContext, bounds.x(), bounds.y(), bounds.width(), bounds.height(), 10);
        GlassUi.material(drawContext, bounds.x(), bounds.y(), bounds.width(), bounds.height(), 10, Theme.windowFill(), 0.75);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void h(DrawContext drawContext, int n, int n2) {
        HudPlacement.Bounds bounds = this.C.panel();
        HudPlacement.Bounds bounds2 = this.C.body();
        if (bounds == null) {
            return;
        }
        if (!this.A) {
            this.N.reset(1.0);
        }
        try (UiOpacity uiOpacity = UiOpacity.push(this.N.value());){
            String string = null;
            HudEditorScreen.C(drawContext, bounds);
            String string2 = this.T == HudWorkspace.Panel.WIDGETS ? "Widgets" : (string = this.T == HudWorkspace.Panel.OPTIONS ? "Editor options" : HudOverlay.label(this.J.selected().id));
            if (this.T == HudWorkspace.Panel.STYLE || this.T == HudWorkspace.Panel.POSITION) {
                UiIcons.draw(drawContext, UiIcons.named(UiIcons.overlay(this.J.selected().id)), bounds.x() + 13, bounds.y() + 15, 13, Theme.MUTED);
            }
            int n3 = bounds.x() + (this.T == HudWorkspace.Panel.STYLE || this.T == HudWorkspace.Panel.POSITION ? 34 : 14);
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string, bounds.x() + bounds.width() - n3 - 42), n3, bounds.y() + 16, Theme.TEXT, FontManager.Role.MODULE);
            for (Tool component : this.f) {
                component.render(drawContext, n, n2);
            }
            if (this.w != null) {
                this.w.render(drawContext, n, n2);
            }
            drawContext.enableScissor(bounds2.x(), bounds2.y(), bounds2.x() + bounds2.width(), bounds2.y() + bounds2.height());
            try {
                for (Component component : this.X) {
                    if (!component.visible) continue;
                    component.render(drawContext, bounds2.contains(n, n2, 0) ? n : -100, n2);
                }
                if (this.T == HudWorkspace.Panel.WIDGETS && this.X.stream().noneMatch(this::Q)) {
                    FontManager.uiDraw(drawContext, "No matching widgets", bounds2.x() + 6, bounds2.y() + 10, Theme.MUTED, FontManager.Role.BODY);
                }
            }
            finally {
                drawContext.disableScissor();
            }
            GlassUi.scrollbar(drawContext, bounds.x() + bounds.width() - 5, bounds2.y(), bounds2.height(), this.t, this.a);
        }
    }

    /**
     * Outlines whatever the held card would merge into.
     *
     * <p>Drawn before the selection outline so the two never fight for the same pixels, and
     * only while a drag is in progress. The colour is the success green rather than the
     * accent, because the accent is already used for the selection and a player needs the
     * drop target to read as a different kind of thing.
     */
    private void dockHighlight(DrawContext drawContext) {
        HudOverlay.Element index = this.J.editor().dockMarker();
        if (index == null) {
            return;
        }
        HudPlacement.Bounds bounds = index.layoutBounds(this.width, this.height);
        HudEditorScreen.y(drawContext, bounds, 0xFF55D98B);
        HudEditorScreen.y(drawContext, new HudPlacement.Bounds(
                bounds.x() - 2, bounds.y() - 2, bounds.width() + 4, bounds.height() + 4), 0x8855D98B);
    }

    private void B(DrawContext drawContext, int n, int n2) {
        HudOverlay.Rendered rendered2;
        List<HudOverlay.Rendered> list = HudOverlay.previewRendered();
        this.dockHighlight(drawContext);
        HudOverlay.Rendered rendered3 = rendered2 = this.C.canvasContains(n, n2) ? HudPlacement.topmost(list, rendered -> true, HudOverlay.Rendered::bounds, n, n2) : null;
        if (rendered2 != null && rendered2.element() != this.J.selected()) {
            HudEditorScreen.y(drawContext, rendered2.bounds(), -2137614688);
        }
        HudOverlay.Element element = this.J.selected();
        HudOverlay.selectionBounds(list, element).ifPresent(bounds -> {
            Object object;
            HudEditorScreen.y(drawContext, bounds, ColorUtil.alpha(Theme.accent, 0.85));
            if (!this.K(element) && !HudOverlay.docked(element)) {
                object = HudPlacement.handle(bounds, this.width, this.height);
                GlassUi.round(drawContext, ((HudPlacement.Bounds)object).x() - 1, ((HudPlacement.Bounds)object).y() - 1, ((HudPlacement.Bounds)object).width() + 2, ((HudPlacement.Bounds)object).height() + 2, 3, -1072096999);
                GlassUi.round(drawContext, ((HudPlacement.Bounds)object).x() + 1, ((HudPlacement.Bounds)object).y() + 1, ((HudPlacement.Bounds)object).width() - 2, ((HudPlacement.Bounds)object).height() - 2, 2, Theme.accent);
            }
            if (this.J.editor().gesturing()) {
                object = element.x(this.width) + ", " + element.y(this.height);
                int n2d = FontManager.uiWidth((String)object, FontManager.Role.HELP) + 12;
                int n22d = HudPlacement.clamp(bounds.x(), n2d, this.width);
                int n3 = Math.max(2, bounds.y() - 20);
                GlassUi.round(drawContext, n22d, n3, n2d, 16, 5, -552003303);
                FontManager.uiDraw(drawContext, (String)object, n22d + 6, n3 + 4, -1381654, FontManager.Role.HELP);
            }
        });
        if (this.J.editor().gesturing()) {
            HudEditor.guides(drawContext, this.width, this.height, this.J.editor().guideX(), this.J.editor().guideY());
        }
    }

    private static void y(DrawContext drawContext, HudPlacement.Bounds bounds, int n) {
        Render2D.outline(drawContext, bounds.x() - 1, bounds.y() - 1, bounds.width() + 2, bounds.height() + 2, n);
    }

    private final class Tool
    extends Component {
        final String label;
        final String icon;
        final Runnable action;
        final BooleanSupplier selected;
        final Animation hover = new Animation(0.0);
        boolean iconOnly;
        boolean mirrored;
        boolean primary;

        Tool(String string, String string2, Runnable runnable, BooleanSupplier booleanSupplier) {
            this.label = string;
            this.icon = string2;
            this.action = runnable;
            this.selected = booleanSupplier;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void render(DrawContext drawContext, int n, int n2) {
            int n3;
            int n4 = 0;
            boolean bl;
            if (!this.visible) {
                return;
            }
            boolean bl2 = this.selected.getAsBoolean();
            boolean bl3 = bl = this.contains(n, n2) || this.focused && this.keyboardFocus;
            if (!HudEditorScreen.this.A) {
                this.hover.reset(bl ? 1.0 : 0.0);
            }
            double d = this.hover.to(bl ? 1.0 : 0.0, 160);
            int n5 = this.primary ? Theme.SOLID : (n4 = this.enabled ? Theme.TEXT : Theme.QUIET);
            if (this.primary || bl2 || d > 0.001) {
                GlassUi.round(drawContext, this.x, this.y, this.width, this.height, 7, this.primary ? ColorUtil.mix(Theme.TEXT, Theme.MUTED, d * 0.12) : GlassUi.wash(ColorUtil.mix(Theme.SOLID, Theme.SELECTED, bl2 ? 1.0 : d), 0.075 * (bl2 ? 1.0 : d)));
            }
            int n6 = 13;
            int n7 = n3 = this.iconOnly ? 0 : FontManager.uiWidth(this.label);
            int n8 = n3 + (this.icon.isEmpty() ? 0 : n6 + (n3 == 0 ? 0 : 6));
            int n9 = this.x + Math.max(5, (this.width - n8) / 2);
            if (!this.icon.isEmpty()) {
                drawContext.getMatrices().pushMatrix();
                try {
                    if (this.mirrored) {
                        drawContext.getMatrices().translate((float)(n9 * 2 + n6), 0.0f);
                        drawContext.getMatrices().scale(-1.0f, 1.0f);
                    }
                    UiIcons.draw(drawContext, UiIcons.named(this.icon), this.iconOnly ? this.x + (this.width - n6) / 2 : n9, this.y + (this.height - n6) / 2, n6, n4);
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
            }
            if (!this.iconOnly) {
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.label, this.width - (this.icon.isEmpty() ? 12 : 27)), n9 + (this.icon.isEmpty() ? 0 : n6 + 6), this.y + (this.height - 9) / 2, n4);
            }
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, 7);
            }
        }

        void tooltip(DrawContext drawContext) {
            if (!this.iconOnly) {
                return;
            }
            int n = FontManager.uiWidth(this.label, FontManager.Role.HELP) + 16;
            int n2 = HudPlacement.clamp(this.x + (this.width - n) / 2, n, HudEditorScreen.this.width);
            int n3 = Math.max(0, this.y - 27);
            GlassUi.round(drawContext, n2, n3, n, 20, 6, Theme.ELEVATED);
            FontManager.uiDraw(drawContext, this.label, n2 + 8, n3 + 6, Theme.TEXT, FontManager.Role.HELP);
        }

        @Override
        public boolean click(double d, double d2, int n) {
            if (n != 0 || !this.contains(d, d2)) {
                return false;
            }
            GuiSounds.play(GuiSounds.Cue.CLICK);
            this.action.run();
            return true;
        }

        @Override
        public boolean key(int n) {
            if (!this.enabled || n != 257 && n != 32) {
                return false;
            }
            GuiSounds.play(GuiSounds.Cue.CLICK);
            this.action.run();
            return true;
        }
    }

    private final class WidgetRow
    extends Component {
        final HudOverlay.Element element;
        private final Animation D = new Animation(0.0);
        private final Animation n = new Animation(0.0);

        WidgetRow(HudOverlay.Element element) {
            this.element = element;
            this.height = 36;
            this.n.reset(HudOverlay.gameplayVisible(element) ? 1.0 : 0.0);
        }

        @Override
        public void render(DrawContext drawContext, int n, int n2) {
            boolean bl;
            boolean bl2 = HudOverlay.gameplayVisible(this.element);
            boolean bl3 = bl = HudEditorScreen.this.J.selected() == this.element;
            if (!HudEditorScreen.this.A) {
                this.D.reset(this.contains(n, n2) ? 1.0 : 0.0);
                this.n.reset(bl2 ? 1.0 : 0.0);
            }
            double d = this.D.to(this.contains(n, n2) || this.focused ? 1.0 : 0.0, 160);
            if (bl || d > 0.001) {
                GlassUi.round(drawContext, this.x, this.y, this.width, this.height, 7, GlassUi.wash(ColorUtil.mix(Theme.SOLID, Theme.SELECTED, bl ? 0.8 : d * 0.65), 0.075 * (bl ? 1.0 : d * 0.7)));
            }
            GlassUi.round(drawContext, this.x + 4, this.y + 6, 24, 24, 6, GlassUi.wash(Theme.INPUT, 0.055));
            UiIcons.draw(drawContext, UiIcons.named(UiIcons.overlay(this.element.id)), this.x + 10, this.y + 12, 12, bl2 ? Theme.TEXT : Theme.MUTED);
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(HudOverlay.label(this.element.id), this.width - 74), this.x + 36, this.y + 7, Theme.TEXT, FontManager.Role.MODULE);
            FontManager.uiDraw(drawContext, bl2 ? "Visible" : "Hidden", this.x + 36, this.y + 21, Theme.MUTED, FontManager.Role.HELP);
            GlassUi.toggle(drawContext, this.x + this.width - 30, this.y + 12, this.n.to(bl2 ? 1.0 : 0.0, 180));
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, 7);
            }
        }

        private void J() {
            HudEditorScreen.this.J.edit(() -> {
                HudOverlay.setVisible(this.element, !HudOverlay.gameplayVisible(this.element));
                HudEditorScreen.this.J.settingsChanged();
            });
            GuiSounds.play(HudOverlay.gameplayVisible(this.element) ? GuiSounds.Cue.ON : GuiSounds.Cue.OFF);
        }

        @Override
        public boolean click(double d, double d2, int n) {
            if (n == 1) {
                HudEditorScreen.this.S(this.element);
                return true;
            }
            if (n != 0) {
                return false;
            }
            if (d >= (double)(this.x + this.width - 38)) {
                this.J();
            } else {
                HudEditorScreen.this.c(this.element);
            }
            return true;
        }

        @Override
        public boolean key(int n) {
            if (n == 32) {
                this.J();
                return true;
            }
            if (n == 257) {
                HudEditorScreen.this.c(this.element);
                return true;
            }
            return false;
        }
    }
}

