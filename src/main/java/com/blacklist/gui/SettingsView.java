/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.Window
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.util.InputUtil
 */
package com.blacklist.gui;

import com.blacklist.config.MenuPreferences;
import com.blacklist.config.UiState;
import com.blacklist.control.InputBinding;
import com.blacklist.gui.ClickGuiMotion;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.WorkspaceView;
import com.blacklist.gui.component.AppearancePanel;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.PaletteSwatches;
import com.blacklist.gui.component.SectionHeading;
import com.blacklist.gui.component.SegmentedChoice;
import com.blacklist.gui.component.SettingControl;
import com.blacklist.gui.component.ThemeChoice;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.platform.ClientVersion;
import com.blacklist.render.Animation;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Theme;
import com.blacklist.update.UpdateConsentKeys;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.util.Window;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;

final class SettingsView
extends WorkspaceView {
    private String P = "Interface";
    private boolean B;
    private final Map<Component, BooleanSupplier> r = new IdentityHashMap<Component, BooleanSupplier>();
    private Button O;
    private Button J;
    private Button T;
    private final UpdateConsentKeys d = new UpdateConsentKeys();
    private final List<AppearanceGroup> L = new ArrayList<AppearanceGroup>();
    private final Animation Y = new Animation(0.0);
    private HudOverlay.Element Q;
    private final Map<Button, HudOverlay.Element> a = new LinkedHashMap<Button, HudOverlay.Element>();
    private NumberSetting g;
    private NumberSetting e;
    private NumberSetting E;
    private BooleanSetting b;
    private ModeSetting M;

    void overlay(HudOverlay.Element element) {
        this.Q = element;
    }

    SettingsView() {
        super("Interface");
    }

    void smokeReveal(Component component) {
        this.layout();
        this.focusChanged(component);
        this.Y.reset(this.scroll);
        this.layout();
    }

    boolean hudSection() {
        return this.P.equals("HUD");
    }

    void section(String string) {
        this.P = List.of("Interface", "HUD", "Account", "Updates").contains(string) ? string : "Interface";
    }

    @Override
    protected void build() {
        this.clear();
        this.L.clear();
        this.a.clear();
        this.r.clear();
        this.E = null;
        this.e = null;
        this.g = null;
        this.b = null;
        this.M = null;
        this.T = null;
        this.J = null;
        this.O = null;
        this.title = this.P.equals("Interface") ? "Your GUI" : this.P;
        for (String string : new String[]{"Interface", "HUD", "Account", "Updates"}) {
            this.tab(string.equals("Interface") ? "Photo" : string, this.P.equals(string), () -> {
                if (this.P.equals(string)) {
                    return;
                }
                this.P = string;
                this.scroll = 0;
                this.reveal();
                BlacklistLog.info("GUI", "Settings switched to {}", string);
                this.build();
            });
        }
        switch (this.P) {
            case "Interface": {
                this.I();
                break;
            }
            case "HUD": {
                this.O();
                break;
            }
            case "Account": {
                this.D();
                break;
            }
            case "Updates": {
                this.V();
                break;
            }
            default: {
                throw new IllegalStateException("Unknown settings section");
            }
        }
    }

    private void D() {
        this.value("Minecraft", () -> this.host.client().getSession().getUsername());
        Button offline = new Button("Offline accounts", () -> this.host.client().setScreen(new OfflineAccountScreen(this.host.screen(), null)));
        offline.configAction = true;
        offline.height = 24;
        this.add(offline);
        this.text(() -> "Offline names work only on servers that allow them. Disconnect before switching.");
        if (!MenuServices.discordActivityAvailable()) return;
        this.add(new SectionHeading("Discord"));
        BooleanSetting activity = new BooleanSetting("Discord activity", "Show Blacklist Client, your version and server on Discord. Needs the Discord desktop app", MenuServices.preferences().discordPresence);
        activity.onChange(value -> SettingsView.Y(activity, value));
        this.add(new SettingControl(activity));
    }

    private void V() {
        this.d.begin(this::S);
        this.value("Version", () -> ClientVersion.VERSION);
        this.value("New version", MenuServices::updateOfferedVersion);
        this.r.put((Component)this.content.getLast(), () -> !MenuServices.updateOfferedVersion().isEmpty());
        this.value("Status", MenuServices::updateStatus);
        MenuPreferences menuPreferences = MenuServices.preferences();
        BooleanSetting booleanSetting = new BooleanSetting("Automatic checks", "Check for a new version after startup", menuPreferences.updateAutoCheck);
        booleanSetting.onChange(bl -> {
            if (!MenuServices.updateAutomatic(bl)) {
                booleanSetting.setValue(menuPreferences.updateAutoCheck);
            }
        });
        this.add(new SettingControl(booleanSetting));
        Object object = new Object();
        this.O = this.w(object, MenuServices::updatePrimary);
        this.J = this.w(object, MenuServices::updateSecondary);
        this.T = this.w(object, MenuServices::updateSkip);
        this.T.label = "Skip this release";
        this.r.put(this.T, MenuServices::updateSkippable);
        this.A();
        this.text(MenuServices::updateStatusDetail);
        this.r.put((Component)this.content.getLast(), () -> !MenuServices.updateStatusDetail().isEmpty());
        this.add(new SectionHeading("What's new", () -> !MenuServices.updateReleaseNotes().isEmpty()));
        this.text(MenuServices::updateReleaseNotes);
        this.r.put((Component)this.content.getLast(), () -> !MenuServices.updateReleaseNotes().isEmpty());
    }

    private Button w(Object object, Runnable runnable) {
        Button button = new Button("", runnable);
        button.configAction = true;
        button.rowKey = object;
        button.height = 24;
        this.add(button);
        return button;
    }

    private void A() {
        if (this.O == null) {
            return;
        }
        this.O.label = MenuServices.updatePrimaryLabel();
        this.O.enabled = MenuServices.updatePrimaryEnabled();
        this.J.label = MenuServices.updateSecondaryLabel();
        this.J.enabled = MenuServices.updateSecondaryEnabled();
    }

    private boolean S(int n) {
        return InputUtil.isKeyPressed((Window)this.host.client().getWindow(), (int)n);
    }

    @Override
    protected boolean componentShown(Component component) {
        BooleanSupplier booleanSupplier = this.r.get(component);
        return (booleanSupplier == null || booleanSupplier.getAsBoolean()) && super.componentShown(component);
    }

    private void r(Runnable runnable) {
        runnable.run();
        MenuServices.savePreferencesLater();
    }

    private void G(String string, String string2, Component ... componentArray) {
        AppearancePanel appearancePanel = new AppearancePanel(string, string2);
        this.add(appearancePanel);
        for (Component component : componentArray) {
            Component component2;
            if (component instanceof SettingControl) {
                SettingControl settingControl = (SettingControl)component;
                component2 = settingControl.stacked();
            } else {
                component2 = component;
            }
            this.add(component2);
        }
        this.L.add(new AppearanceGroup(appearancePanel, List.of(componentArray)));
    }

    private void I() {
        MenuPreferences prefs = MenuServices.preferences();
        this.title = "Your GUI";
        var photo = com.blacklist.module.modules.render.MenuWallpaper.getInstance();
        this.text("One photo. Inside this GUI only.");
        if (photo != null) {
            photo.refreshLibraryIfStale();
            this.add(new GuiPhotoPreview(photo));
            this.command("Choose photo…", () -> { photo.enable(); photo.pickImage(); });
            this.command("Open photo folder", photo::openFolder);
            this.command("Refresh photo list", () -> { photo.refreshLibrary(); this.build(); });
            ModeSetting image = new ModeSetting("Photo", "Choose one image from the GUI photo folder", photo.selectedImage(), photo.imageNames().toArray(String[]::new));
            image.onChange(name -> { photo.selectImage(name); photo.enable(); MenuServices.saveCurrentProfileLater(); });
            this.add(new SettingControl(image));
            NumberSetting dim = new NumberSetting("Darken photo", "Keep the GUI text readable", photo.dimPercent(), 0, 80, 1);
            dim.onChange(photo::dimPercent);
            this.add(new SettingControl(dim));
            ModeSetting fit = new ModeSetting("Image fit", "Crop, letterbox or stretch inside the GUI", photo.fitMode(), "Fill", "Fit", "Stretch");
            fit.onChange(photo::fitMode);
            this.add(new SettingControl(fit));
            this.command("Remove photo", () -> { photo.selectImage(com.blacklist.module.modules.render.MenuWallpaper.NONE); MenuServices.saveCurrentProfileLater(); this.build(); });
            this.text(photo::getStatus);
        }
        NumberSetting scale = new NumberSetting("GUI scale", "Size of this workspace", prefs.clickGuiScale, .5, 2, .05);
        scale.onChange(value -> this.r(() -> prefs.clickGuiScale = value));
        this.add(new SettingControl(scale));
        BooleanSetting motion = new BooleanSetting("Motion", "Turn off animated panel transitions", prefs.motion);
        motion.onChange(value -> this.r(() -> prefs.motion = value));
        this.add(new SettingControl(motion));
    }

    private static final class GuiPhotoPreview extends Component {
        private final com.blacklist.module.modules.render.MenuWallpaper photo;
        GuiPhotoPreview(com.blacklist.module.modules.render.MenuWallpaper photo) { this.photo = photo; this.height = 88; }
        @Override public void render(DrawContext ctx, int mx, int my) {
            com.blacklist.render.GlassUi.round(ctx, x, y, width, height, 6, 0xFF292034);
            var thumbnail = photo.thumbnail(photo.selectedImage());
            if (thumbnail != null) ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED,
                    thumbnail, x + 3, y + 3, 0, 0, width - 6, height - 6, 192, 192, 192, 192, 0xFFFFFFFF);
            else {
                com.blacklist.render.BrandMark.draw(ctx, x + 12, y + 16, Math.min(84, width - 24), 0xFFB994E7);
                com.blacklist.render.FontManager.uiDraw(ctx, "Your photo goes here", x + 12, y + 62, 0xFFBAAACA, com.blacklist.render.FontManager.Role.HELP);
            }
        }
    }

    private static int Z(int n, int n2) {
        if (n2 != 3) {
            return n % n2;
        }
        return switch (n) {
            case 0, 5, 8 -> 0;
            case 1, 4, 6, 9 -> 1;
            default -> 2;
        };
    }

    private static int V(int[] nArray) {
        int n = 0;
        for (int i = 1; i < nArray.length; ++i) {
            if (nArray[i] >= nArray[n]) continue;
            n = i;
        }
        return n;
    }

    @Override
    protected boolean layoutCustomContent() {
        int n;
        if (!this.P.equals("Interface") || this.L.isEmpty()) {
            return false;
        }
        int n2 = this.contentRight - this.contentLeft - 16;
        int n3 = n2 >= 470 ? 3 : (n2 >= 320 ? 2 : 1);
        int[] nArray = new int[n3];
        int[] nArray2 = new int[n3];
        if (n3 == 3) {
            nArray2[0] = (n2 - 16) * 31 / 100;
            nArray2[1] = (n2 - 16) * 38 / 100;
            nArray2[2] = n2 - 16 - nArray2[0] - nArray2[1];
        } else {
            Arrays.fill(nArray2, Math.max(1, (n2 - 8 * (n3 - 1)) / n3));
        }
        this.contentHeight = 0;
        int[] nArray3 = new int[this.L.size()];
        for (n = 0; n < this.L.size(); ++n) {
            int n4;
            AppearanceGroup appearanceGroup = this.L.get(n);
            nArray3[n] = n4 = n3 == 3 ? SettingsView.Z(n, n3) : SettingsView.V(nArray);
            appearanceGroup.panel.height = 40 + appearanceGroup.controls.stream().mapToInt(component -> component.height + 4).sum();
            int n5 = n4;
            nArray[n5] = nArray[n5] + (appearanceGroup.panel.height + 8);
            this.contentHeight = Math.max(this.contentHeight, nArray[n4] - 8);
        }
        this.scroll = Math.clamp((long)this.scroll, 0, Math.max(0, this.contentHeight - (this.contentBottom - this.contentTop)));
        n = (int)Math.round(this.Y.to(this.scroll, 150));
        Arrays.fill(nArray, 0);
        for (int i = 0; i < this.L.size(); ++i) {
            int n6;
            AppearanceGroup appearanceGroup = this.L.get(i);
            int n7 = nArray3[i];
            int n8 = this.contentLeft + 8;
            for (n6 = 0; n6 < n7; ++n6) {
                n8 += nArray2[n6] + 8;
            }
            n6 = this.contentTop + nArray[n7] - n;
            appearanceGroup.panel.bounds(n8, n6, nArray2[n7]);
            int n9 = n6 + 36;
            for (Component component2 : appearanceGroup.controls) {
                component2.bounds(n8 + 6, n9, Math.max(1, nArray2[n7] - 12));
                if (component2 instanceof SettingControl) {
                    SettingControl settingControl = (SettingControl)component2;
                    settingControl.popupBounds(this.frame.top() + 12, this.contentBottom);
                }
                n9 += component2.height + 4;
            }
            int n10 = n7;
            nArray[n10] = nArray[n10] + (appearanceGroup.panel.height + 8);
        }
        return true;
    }

    private void O() {
        String string2 = this.title = this.Q == null ? "HUD overlays" : "HUD / " + HudOverlay.label(this.Q.id);
        if (this.Q == null) {
            this.command("Open HUD editor", () -> this.host.openHudEditor());
            this.text("Use Editor for placement and previews. Chat dragging remains available.");
            for (HudOverlay.Element object2 : HudOverlay.editable()) {
                Button button = this.command(HudOverlay.label(object2.id), () -> {
                    this.Q = object2;
                    this.scroll = 0;
                    this.reveal();
                    this.build();
                });
                button.subtitle = HudOverlay.status(object2);
                button.moduleRow = true;
                button.height = 34;
                button.moduleActive = HudOverlay.gameplayVisible(object2);
                button.toggleAction = () -> {
                    HudOverlay.setVisible(object2, !HudOverlay.gameplayVisible(object2));
                    BlacklistLog.debug("HUD editor", "{} visibility={}", object2.id, HudOverlay.gameplayVisible(object2));
                };
                this.a.put(button, object2);
            }
            this.add(new SectionHeading("Placement guides"));
            BooleanSetting booleanSetting = new BooleanSetting("Snap", "Snap to viewport edges and center while dragging", UiState.hudEditor.snapping());
            booleanSetting.onChange(bl -> {
                UiState.hudEditor = new UiState.HudEditorView(UiState.hudEditor.panel(), UiState.hudEditor.collapsed(), (boolean)bl, UiState.hudEditor.grid());
            });
            this.add(new SettingControl(booleanSetting));
            BooleanSetting list = new BooleanSetting("8px Grid", "Optional grid; Alt bypasses grid and snapping", UiState.hudEditor.grid());
            list.onChange(bl -> {
                UiState.hudEditor = new UiState.HudEditorView(UiState.hudEditor.panel(), UiState.hudEditor.collapsed(), UiState.hudEditor.snapping(), (boolean)bl);
            });
            this.add(new SettingControl(list));
            return;
        }
        HudOverlay.Element element = this.Q;
        element.fit(this.width, this.height);
        this.command("All HUD overlays", () -> {
            this.Q = null;
            this.scroll = 0;
            this.reveal();
            this.build();
        });
        this.text(HudOverlay.status(element) + ". Visibility restores the required module and content toggle.");
        this.b = new BooleanSetting("Visible", "Hide only this overlay; restoring enables its content", HudOverlay.gameplayVisible(element));
        this.b.onChange(bl -> {
            if (!this.B) {
                HudOverlay.setVisible(element, bl);
            }
        });
        this.g = new NumberSetting("X", "Layout origin in GUI pixels", element.x(this.width), 0.0, this.width, 1.0);
        this.e = new NumberSetting("Y", "Layout origin in GUI pixels", element.y(this.height), 0.0, this.height, 1.0);
        this.g.onChange(d -> {
            if (!this.B) {
                element.move(d.intValue(), element.y(this.height), this.width, this.height);
            }
        });
        this.e.onChange(d -> {
            if (!this.B) {
                element.move(element.x(this.width), d.intValue(), this.width, this.height);
            }
        });
        this.E = new NumberSetting("Scale", "Uniform content scale", element.requestedScale(), 0.5, 2.5, 0.05);
        this.E.onChange(d -> {
            if (!this.B) {
                element.resize((double)d);
            }
        });
        this.M = new ModeSetting("Alignment", "Normalized screen anchor", SettingsView.x(element), "Free", "Top left", "Top center", "Top right", "Center left", "Center", "Center right", "Bottom left", "Bottom center", "Bottom right");
        this.M.onChange(string -> {
            if (this.B || string.equals("Free")) {
                return;
            }
            int n = this.M.getModes().indexOf(string) - 1;
            UiState.positions.put(element.id, new UiState.Position((double)(n % 3) * 0.5, (double)(n / 3) * 0.5));
        });
        this.add(new SectionHeading("Placement"));
        for (Setting setting : List.of(this.b, this.g, this.e, this.E, this.M)) {
            this.add(new SettingControl(setting));
        }
        List<Setting<?>> list = HudOverlay.appearance(element);
        if (!list.isEmpty()) {
            this.add(new SectionHeading("Appearance"));
        }
        for (Setting<?> setting : list) {
            this.add(new SettingControl(setting, true));
        }
        if (element.id.equals("crosshair")) {
            this.command("Center crosshair", () -> {
                element.center();
                this.build();
            });
        }
        this.command("Reset placement", () -> {
            element.resetPlacement();
            this.build();
        });
    }

    private static String x(HudOverlay.Element element) {
        UiState.Position position = UiState.positions.get(element.id);
        if (position == null) {
            return element.id.equals("crosshair") ? "Center" : "Free";
        }
        int n = (int)Math.round(position.x() * 2.0);
        int n2 = (int)Math.round(position.y() * 2.0);
        return Math.abs(position.x() - (double)n * 0.5) < 0.001 && Math.abs(position.y() - (double)n2 * 0.5) < 0.001 ? List.of("Top left", "Top center", "Top right", "Center left", "Center", "Center right", "Bottom left", "Bottom center", "Bottom right").get(n2 * 3 + n) : "Free";
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    protected void renderExtra(DrawContext drawContext, int n, int n2) {
        if (this.P.equals("Updates")) {
            this.d.reconcile(this::S);
        }
        for (Map.Entry<Button, HudOverlay.Element> entry : this.a.entrySet()) {
            entry.getKey().moduleActive = HudOverlay.gameplayVisible(entry.getValue());
            entry.getKey().subtitle = HudOverlay.status(entry.getValue());
        }
        if (this.Q == null || this.g == null) {
            return;
        }
        this.B = true;
        try {
            this.g.setValue(Double.valueOf(this.Q.x(this.width)));
            this.e.setValue(Double.valueOf(this.Q.y(this.height)));
            this.E.setValue(this.Q.requestedScale());
            this.b.setValue(HudOverlay.gameplayVisible(this.Q));
            this.M.setValue(SettingsView.x(this.Q));
        }
        finally {
            this.B = false;
        }
    }

    @Override
    protected void layout() {
        this.A();
        super.layout();
        this.contentRight = this.P.equals("Interface") ? this.frame.right() : Math.min(this.frame.right(), this.contentLeft + 440);
        this.layoutContent();
    }

    @Override
    public boolean mouseClicked(Click click2, boolean bl) {
        if (bl && this.O != null && (this.O.contains(click2.x(), click2.y()) || this.J.contains(click2.x(), click2.y()) || this.T.contains(click2.x(), click2.y()))) {
            return true;
        }
        return super.mouseClicked(click2, bl);
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (this.P.equals("Updates") && !this.d.press(keyInput.key())) {
            return true;
        }
        return super.keyPressed(keyInput);
    }

    private static /* synthetic */ void Y(BooleanSetting booleanSetting, Boolean bl) {
        if (!MenuServices.setDiscordPresence(bl)) {
            booleanSetting.setValue(MenuServices.preferences().discordPresence);
        }
    }

    private record AppearanceGroup(AppearancePanel panel, List<Component> controls) {
    }
}

