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

import com.blacklist.module.modules.render.HudModule;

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
        this.P = List.of("Interface", "Eclipse", "Home", "HUD", "Account", "Updates").contains(string) ? string : "Interface";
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
        this.title = this.P.equals("Interface") ? "GUI Settings" : this.P;
        for (String string : new String[]{"Interface", "Eclipse", "Home", "HUD", "Account", "Updates"}) {
            this.tab(string.equals("Interface") ? "GUI Settings" : string, this.P.equals(string), () -> {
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
            case "Eclipse": { this.eclipseSettings(); break; }
            case "Home": { this.homeSettings(); break; }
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
        this.add(new SectionHeading("Fake Player — KillFX testing"));
        this.text(() -> "Fake Player now has Immortal, starting Health, optional Auto Respawn with delay and a separate Respawn Key. Disable Immortal and remove the offhand totem to test deaths. Dummy attacks stay local and trigger both Classic and Expanded KillFX.");
        this.add(new SectionHeading("Glass, unified Sky & home character"));
        this.text(() -> "Glass: one module with independent Hands and Body controls, frosted blur, tint and edge glow. Sky: Classic, Blacklist and Vamp shader skies share one selector. Existing sky profiles remain supported.");
        this.text(() -> "Home: throw physics and the resting character now share one fitted scale and floor, preventing the character from shifting down after returning or reopening the menu.");
        this.add(new SectionHeading("Visuals & Eclipse"));
        this.text(() -> "Added: expanded visual renderers; Angel, Demon and Energy in Wings; ground ripples in JumpFX; original hit and kill effect choices in their existing modules.");
        this.text(() -> "New visuals: Mist, Fireflies, Firefly Swarm, Cyber, Halo, Shield, Constellation, Aurora, Petals, Lanterns, Stardust, Grid, Energy and Footsteps.");
        this.text(() -> "Integrated: cone headwear, target reticle and patterned Player Trail use their existing modules; select Visual Source / Expanded. Opening choices include Fade, Tilt, Slide, Pop, Zoom and CRT.");
        this.text(() -> "Fixed: cosmetic-aware Eclipse preview sizing, player model and companion previews. Removed the duplicate Cillops Tung Tung Sahur character; old profiles migrate to the original character.");
        this.text(() -> "Settings: Classic and Eclipse transitions are separate, including closing effects. Expanded visuals use normal profile settings; Classic remains the default for existing profiles.");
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

    private boolean appearanceSection() { return List.of("Interface", "Eclipse", "Home").contains(this.P); }
    private void eclipseSettings() {
        var prefs = MenuServices.preferences();
        BooleanSetting preview = new BooleanSetting("Character preview", "Show your real skin and equipped cosmetics beside the category pane", prefs.eclipsePlayerPreview);
        preview.onChange(v -> r(() -> prefs.eclipsePlayerPreview = v));
        BooleanSetting follow = new BooleanSetting("Follow mouse", "Turn the head toward the pointer; dragging still rotates the body", prefs.eclipseFollowMouse);
        follow.onChange(v -> r(() -> prefs.eclipseFollowMouse = v));
        G("Character", "Eclipse-only preview controls.", new SettingControl(preview), new SettingControl(follow));
        ModeSetting motion = new ModeSetting("Transition", "How Eclipse enters; independent of the Classic layout", prefs.eclipseAnimation, MenuPreferences.ECLIPSE_OPEN_ANIMATIONS.toArray(String[]::new));
        motion.onChange(v -> r(() -> prefs.eclipseAnimation = v));
        NumberSetting speed = new NumberSetting("Duration", "Eclipse opening and closing duration in milliseconds", prefs.eclipseDuration, 100, 1000, 10);
        speed.onChange(v -> r(() -> prefs.eclipseDuration = v.intValue()));
        ModeSetting close = new ModeSetting("Close", "How Eclipse leaves; independent of Classic", prefs.eclipseCloseAnimation, MenuPreferences.CLICK_GUI_CLOSE_ANIMATIONS.toArray(String[]::new));
        close.onChange(v -> r(() -> prefs.eclipseCloseAnimation = v));
        G("Eclipse close", "Only used by the Eclipse layout.",new SettingControl(close));
        G("Eclipse transition", "Separate from the Classic animation. Global reduced motion is respected.", new SettingControl(motion), new SettingControl(speed));
        Button open = new Button("Use Eclipse Menu", () -> r(() -> prefs.clickGuiLayout = "Eclipse Menu"));
        G("Layout", "Compact categories, two-column modules and native module settings.", open);
    }
    private void homeSettings() {
        var prefs = MenuServices.preferences();
        BooleanSetting follow = new BooleanSetting("Follow mouse", "Let the home character look toward the pointer", prefs.homeFollowMouse);
        follow.onChange(v -> r(() -> prefs.homeFollowMouse = v));
        BooleanSetting platform = new BooleanSetting("Character platform", "Draw the purple-rimmed stage below the home character", prefs.homePlatform);
        platform.onChange(v -> r(() -> prefs.homePlatform = v));
        G("Home character", "Only affects the title screen, not in-game models.", new SettingControl(follow), new SettingControl(platform));
        BooleanSetting cinematic = new BooleanSetting("Cinematic entrance", "Play the logo and character entrance", prefs.cinematicMenu);
        cinematic.onChange(v -> r(() -> prefs.cinematicMenu = v));
        BooleanSetting motion = new BooleanSetting("Interface motion", "Disable for reduced motion across all menus", prefs.motion);
        motion.onChange(v -> r(() -> prefs.motion = v));
        G("Entrance", "Shared backdrop, logo impact and staggered home buttons.", new SettingControl(cinematic), new SettingControl(motion));
    }

    private void I() {
        MenuPreferences menuPreferences = MenuServices.preferences();
        ModeSetting menu = new ModeSetting("Menu", "Classic rail or the compact Eclipse category menu",
                menuPreferences.clickGuiLayout, MenuPreferences.CLICK_GUI_LAYOUTS.toArray(String[]::new));
        menu.onChange(value -> { this.r(() -> menuPreferences.clickGuiLayout = value);this.build(); });
        this.G("ClickGUI Layout", "Separate layouts; all share the same modules, settings and profiles.", new SettingControl(menu));
        this.G("Main color", "Choose the main GUI theme.", new ThemeChoice(() -> menuPreferences.clickGuiLight, bl -> this.r(() -> {
            menuPreferences.clickGuiLight = bl;
        })));
        ColorSetting colorSetting = new ColorSetting("Primary", "Primary theme color", Theme.accent);
        colorSetting.onChange(n -> {
            Theme.accent = n;
        });
        ColorSetting colorSetting2 = new ColorSetting("Secondary", "Secondary theme color", Theme.secondary);
        colorSetting2.onChange(n -> {
            Theme.secondary = n;
        });
        Button button = new Button("Reset palette", () -> {
            Theme.accent = -1381654;
            Theme.secondary = -6250336;
            this.build();
        });
        button.outlined = true;
        BooleanSetting booleanSetting = new BooleanSetting("Animation gradient", "Animate the GUI accent between primary and secondary", menuPreferences.clickGuiGradient);
        booleanSetting.onChange(bl -> this.r(() -> {
            menuPreferences.clickGuiGradient = bl;
        }));
        this.G("Accent color", "Accent colors of the GUI.", new PaletteSwatches(n -> {
            Theme.accent = n;
            colorSetting.setValue(n);
        }), new SettingControl(colorSetting), new SettingControl(colorSetting2), new SettingControl(booleanSetting), button);
        boolean eclipse=menuPreferences.eclipse();
        ModeSetting modeSetting = new ModeSetting("Open", "How the selected menu appears", menuPreferences.openingAnimation(), (eclipse?MenuPreferences.ECLIPSE_OPEN_ANIMATIONS:ClickGuiMotion.OPEN).toArray(String[]::new));
        modeSetting.onChange(string -> this.r(() -> {
            if(eclipse) menuPreferences.eclipseAnimation=string;else menuPreferences.clickGuiAnimation = string;
        }));
        ModeSetting modeSetting2 = new ModeSetting("Close", "How the GUI leaves. Reverse plays the opening backwards; the others break the window apart. Reduced motion always uses Reverse", eclipse?menuPreferences.eclipseCloseAnimation:menuPreferences.clickGuiCloseAnimation, (String[])MenuPreferences.CLICK_GUI_CLOSE_ANIMATIONS.toArray(String[]::new));
        modeSetting2.onChange(string -> this.r(() -> {
            if(eclipse) menuPreferences.eclipseCloseAnimation=string;else menuPreferences.clickGuiCloseAnimation = string;
        }));
        NumberSetting numberSetting = new NumberSetting("Speed", "Opening and closing duration in milliseconds. Breaking effects take about twice as long", menuPreferences.animationDuration(), 100.0, 1000.0, 10.0);
        numberSetting.onChange(d -> this.r(() -> {
            if(eclipse) menuPreferences.eclipseDuration=d.intValue();else menuPreferences.clickGuiDuration = d.intValue();
        }));
        this.G(eclipse?"Eclipse animation":"Classic animation", "Only changes the selected menu; the other layout keeps its own values.", new SettingControl(modeSetting), new SettingControl(modeSetting2), new SettingControl(numberSetting));
        NumberSetting numberSetting2 = new NumberSetting("Opacity", "Window and navigation opacity", menuPreferences.clickGuiOpacity * 100.0, 0.0, 100.0, 1.0);
        numberSetting2.onChange(d -> this.r(() -> {
            menuPreferences.clickGuiOpacity = d / 100.0;
        }));
        this.G("Transparent", "Make your GUI transparent.", new SettingControl(numberSetting2));
        ModeSetting modeSetting3 = new ModeSetting("Style", "What the GUI draws behind its window. Dim darkens the world without light", menuPreferences.clickGuiBackdrop, (String[])MenuPreferences.CLICK_GUI_BACKDROPS.toArray(String[]::new));
        modeSetting3.onChange(string -> this.r(() -> {
            menuPreferences.clickGuiBackdrop = string;
        }));
        NumberSetting numberSetting3 = new NumberSetting("Dim", "How much the backdrop darkens the world, in percent. Not used with None", menuPreferences.clickGuiDim * 100.0, 0.0, 90.0, 1.0);
        numberSetting3.onChange(d -> this.r(() -> {
            menuPreferences.clickGuiDim = d / 100.0;
        }));
        NumberSetting numberSetting4 = new NumberSetting("Blur", "Blur behind the glass while in a world: 0 is none, 2 the usual strength, 4 the heaviest. Needs Blur quality on in the Performance module", menuPreferences.clickGuiBlur, 0.0, 4.0, 1.0);
        numberSetting4.onChange(d -> this.r(() -> {
            menuPreferences.clickGuiBlur = d.intValue();
        }));
        ModeSetting modeSetting4 = new ModeSetting("Blur area", "Blur only behind the window, or the whole world while the GUI is open", menuPreferences.clickGuiBlurArea, (String[])MenuPreferences.CLICK_GUI_BLUR_AREAS.toArray(String[]::new));
        modeSetting4.onChange(string -> this.r(() -> {
            menuPreferences.clickGuiBlurArea = string;
        }));
        this.G("Backdrop", "Shown behind the GUI.", new SettingControl(modeSetting3), new SettingControl(numberSetting3), new SettingControl(numberSetting4), new SegmentedChoice(modeSetting4));
        ModeSetting modeSetting5 = new ModeSetting("Cards", "Module cards: Filled, an Outline only, or Flat without a contour", menuPreferences.clickGuiCardStyle, (String[])MenuPreferences.CLICK_GUI_CARD_STYLES.toArray(String[]::new));
        modeSetting5.onChange(string -> this.r(() -> {
            menuPreferences.clickGuiCardStyle = string;
        }));
        ModeSetting modeSetting6 = new ModeSetting("Enabled cards", "How an enabled module stands out: a Glow with an accent wash, only the Tint, an accent Text title, or None", menuPreferences.clickGuiEnabledStyle, (String[])MenuPreferences.CLICK_GUI_ENABLED_STYLES.toArray(String[]::new));
        modeSetting6.onChange(string -> this.r(() -> {
            menuPreferences.clickGuiEnabledStyle = string;
        }));
        ModeSetting modeSetting7 = new ModeSetting("Switches", "Pill, Square or Minimal switches", menuPreferences.clickGuiSwitchStyle, (String[])MenuPreferences.CLICK_GUI_SWITCH_STYLES.toArray(String[]::new));
        modeSetting7.onChange(string -> this.r(() -> {
            menuPreferences.clickGuiSwitchStyle = string;
        }));
        ModeSetting modeSetting8 = new ModeSetting("Sliders", "Pill, Minimal or Classic sliders", menuPreferences.clickGuiSliderStyle, (String[])MenuPreferences.CLICK_GUI_SLIDER_STYLES.toArray(String[]::new));
        modeSetting8.onChange(string -> this.r(() -> {
            menuPreferences.clickGuiSliderStyle = string;
        }));
        NumberSetting numberSetting5 = new NumberSetting("Rounding", "Corner rounding of the window, cards and controls, in percent. 0 gives square corners", menuPreferences.clickGuiRounding * 100.0, 0.0, 200.0, 5.0);
        numberSetting5.onChange(d -> this.r(() -> {
            menuPreferences.clickGuiRounding = d / 100.0;
        }));
        BooleanSetting booleanSetting2 = new BooleanSetting("Accent glow", "A soft accent glow breathing around the window", menuPreferences.clickGuiAccentGlow);
        booleanSetting2.onChange(bl -> this.r(() -> {
            menuPreferences.clickGuiAccentGlow = bl;
        }));
        BooleanSetting booleanSetting3 = new BooleanSetting("Ripple", "A ripple spreads from the pointer when you click a module card", menuPreferences.clickGuiRipple);
        booleanSetting3.onChange(bl -> this.r(() -> {
            menuPreferences.clickGuiRipple = bl;
        }));
        BooleanSetting booleanSetting4 = new BooleanSetting("Hover lift", "Module cards rise a little under the pointer", menuPreferences.clickGuiHoverLift);
        booleanSetting4.onChange(bl -> this.r(() -> {
            menuPreferences.clickGuiHoverLift = bl;
        }));
        this.G("Style", "Look of cards, controls and effects.", new SettingControl(modeSetting5), new SettingControl(modeSetting6), new SettingControl(modeSetting7), new SettingControl(modeSetting8), new SettingControl(numberSetting5), new SettingControl(booleanSetting2), new SettingControl(booleanSetting3), new SettingControl(booleanSetting4));
        NumberSetting numberSetting6 = new NumberSetting("Intensity", "Glow strength", PostEffects.intensity, 0.0, 2.0, 0.05);
        numberSetting6.onChange(d -> {
            PostEffects.intensity = d.floatValue();
        });
        NumberSetting numberSetting7 = new NumberSetting("Radius", "Halo spread", PostEffects.radius, 0.5, 3.0, 0.1);
        numberSetting7.onChange(d -> {
            PostEffects.radius = d.floatValue();
        });
        this.G("Bloom", "Shared world glow.", new SettingControl(numberSetting6), new SettingControl(numberSetting7));
        KeybindSetting keybindSetting = new KeybindSetting("ClickUI keybind", "Open or close ClickUI with a key or a middle or side mouse button. Escape/Delete clears the binding; right click restores Right Shift.", 344).withoutPrimaryButtons();
        keybindSetting.setValue(MenuServices.getClickUiKey());
        keybindSetting.onChange(MenuServices::setClickUiKey);
        NumberSetting numberSetting8 = new NumberSetting("Scale", "ClickUI size in percent. Larger sizes are limited by the window size.", menuPreferences.clickGuiScale * 100.0, 50.0, 200.0, 5.0);
        numberSetting8.onChange(d -> this.r(() -> {
            menuPreferences.clickGuiScale = d / 100.0;
        }));
        Button button2 = new Button("Reset scale", () -> numberSetting8.setValue(80.0));
        button2.outlined = true;
        this.G("ClickGUI", "Shortcut and size of the client interface.", new SettingControl(keybindSetting), new SettingControl(numberSetting8), button2);
        BooleanSetting booleanSetting5 = new BooleanSetting("Custom main menu", "Use the client title screen and menu backgrounds instead of vanilla", menuPreferences.customMenu);
        booleanSetting5.onChange(bl -> {
            this.r(() -> {
                menuPreferences.customMenu = bl;
            });
            BlacklistLog.info("GUI", "Custom main menu {}", bl != false ? "enabled" : "disabled");
        });
        this.G("Main menu", "Client title screen outside worlds.", new SettingControl(booleanSetting5));
        if (MenuServices.legitModeAvailable()) {
            KeybindSetting keybindSetting2 = new KeybindSetting("Switch key", "Press this key three times quickly to switch Legit mode on or off. Keyboard keys only; clearing it restores /", menuPreferences.legitModeKey).withoutPrimaryButtons();
            keybindSetting2.onChange(n -> {
                if (InputBinding.isKey(n)) {
                    this.r(() -> {
                        menuPreferences.legitModeKey = n;
                    });
                    BlacklistLog.info("Legit mode", "Switch key set to {}", n);
                } else {
                    keybindSetting2.setValue(47);
                }
            });
            BooleanSetting legit = new BooleanSetting("Legit mode", "Stop and hide modules outside the Legit edition; switching off restores their enabled preferences", MenuServices.legitModeActive());
            legit.onChange(MenuServices::setLegitMode);
            this.G("Legit mode", "Switch on or off here, or press the switch key three times quickly.", new SettingControl(legit), new SettingControl(keybindSetting2));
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
        if (!appearanceSection() || this.L.isEmpty()) {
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
            HudModule hud = HudModule.getInstance();
            if (hud != null) this.add(new SettingControl(hud.style));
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
        this.contentRight = appearanceSection() ? this.frame.right() : Math.min(this.frame.right(), this.contentLeft + 440);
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

