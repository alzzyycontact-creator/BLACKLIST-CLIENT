/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.resource.v1.ResourceLoader
 *  net.fabricmc.fabric.api.resource.v1.reloader.SimpleResourceReloader
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.option.KeyBinding$Category
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.resource.ResourceType
 *  net.minecraft.resource.ResourceReloader
 *  net.minecraft.resource.ResourceReloader$Store
 *  net.minecraft.client.util.InputUtil$Key
 *  net.minecraft.client.util.InputUtil$Type
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.loader;

import com.blacklist.auth.AuthManager;
import com.blacklist.config.LoaderProfiles;
import com.blacklist.config.SettingBinds;
import com.blacklist.control.CameraState;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.EatingControl;
import com.blacklist.control.InputBinding;
import com.blacklist.control.InteractionController;
import com.blacklist.control.KeyCodes;
import com.blacklist.control.KeybindDispatch;
import com.blacklist.control.RotationController;
import com.blacklist.control.WorldSession;
import com.blacklist.discord.DiscordPresence;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.KeystrokesHud;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.ModuleCategory;
import com.blacklist.gui.NotificationManager;
import com.blacklist.material.TerrainMaterials;
import com.blacklist.loader.HudLoader;
import com.blacklist.loader.LoaderHooks;
import com.blacklist.loader.PrismPilot;
import com.blacklist.loader.StreamedVisuals;
import com.blacklist.module.Category;
import com.blacklist.module.ClientModules;
import com.blacklist.module.LegitMode;
import com.blacklist.module.Module;
import com.blacklist.module.ModuleRegistry;
import com.blacklist.module.modules.combat.AimAssist;
import com.blacklist.module.modules.combat.LungeSwap;
import com.blacklist.module.modules.combat.MaceIndicator;
import com.blacklist.module.modules.combat.WTap;
import com.blacklist.module.modules.combat.aura.AuraIndicator;
import com.blacklist.module.modules.render.ClickPulse;
import com.blacklist.module.modules.render.CustomCrosshair;
import com.blacklist.module.modules.render.Freelook;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.TimeChanger;
import com.blacklist.module.modules.render.WorldMenu;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.UiFont;
import com.blacklist.render.VisualRuntime;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleResourceReloader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.ResourceReloader;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;

public final class LoaderWorkspace
extends ModuleRegistry {
    private static LoaderWorkspace P;
    private static int N;
    private final TimeChanger i;
    private final HudModule Q;
    private final Module U = new PrismModule();
    private final WorldSession c = new WorldSession();
    private final KeybindDispatch<Module> C = new KeybindDispatch(349);
    private final KeybindDispatch<SettingBinds.Binding> Z = new KeybindDispatch(349);
    private final LoaderProfiles t;
    private final DiscordPresence I;
    private final StreamedVisuals M;
    private boolean h;
    private boolean S;
    private static final KeyBinding v;
    private final LegitMode.TriplePress m = new LegitMode.TriplePress();
    private List<Module> O;

    private LoaderWorkspace() {
        this.register(this.U);
        ClientModules.register(this::register, () -> {});
        this.i = this.getModule(TimeChanger.class);
        this.Q = this.getModule(HudModule.class);
        // A workspace without its HUD module used to throw here, which took the whole
        // client down before any window appeared and left nothing in the log. Missing
        // the HUD is worth a complaint, not a crash.
        if (this.Q == null) {
            BlacklistLog.error("Loader", "HUD module is missing; the interface will be limited this session",
                    new IllegalStateException("HudModule was not registered"));
        } else {
            this.Q.setEnabled(true);
        }
        LoaderHooks.afterRegistration(this);
        Object object = "blacklist-loader";
        String string = "blacklist-client";
        if (LoaderWorkspace.class.getResource("/blacklist-loader-staging.marker") != null) {
            object = (String)object + "-staging";
        }
        Path path = FabricLoader.getInstance().getConfigDir();
        LoaderProfiles.importClientSettings(path.resolve((String)object), path.resolve(string));
        this.t = new LoaderProfiles(path.resolve((String)object), this.getModules());
        this.t.load();
        LegitMode.set(this.t.menuPreferences().legitMode);
        this.I = new DiscordPresence(this.t.menuPreferences().discordPresence);
        HudLoader.start(this.Q);
        NotificationManager.getInstance().init();
        AuraIndicator.init();
        MaceIndicator.init();
        ResourceLoader.get((ResourceType)ResourceType.CLIENT_RESOURCES).registerReloader(Identifier.of((String)"blacklist-client", (String)"loader-ui"), (ResourceReloader)new SimpleResourceReloader<Boolean>(){

            protected Boolean prepare(ResourceReloader.Store store) {
                return Boolean.TRUE;
            }

            protected void apply(Boolean bl, ResourceReloader.Store store) {
                LoaderWorkspace.resourcesReloaded();
            }
        });
        PrismPilot.useControls(new PrismPilot.Controls(){

            @Override
            public boolean enabled() {
                return LoaderWorkspace.this.U.isRuntimeActive();
            }

            @Override
            public void toggle() {
                LoaderWorkspace.this.U.toggle();
                LoaderWorkspace.this.save();
            }
        });
        this.M = new StreamedVisuals(this);
        P = this;
        VisualRuntime.init();
        TerrainMaterials.initialize();
        ClientTickEvents.END_CLIENT_TICK.register(this::N);
        ScreenEvents.AFTER_INIT.register((minecraftClient, screen3, n, n2) -> {
            if (screen3 instanceof ClickGui) {
                ScreenEvents.remove((Screen)screen3).register(screen2 -> BlacklistLog.info("GUI", "ClickGUI closed", new Object[0]));
            }
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> {
            this.I.close();
            this.save();
            MenuServices.flushPreferences();
            this.getModules().forEach(Module::suspendForDisconnect);
            UiFont.close();
        });
    }

    @Override
    protected void register(Module module) {
        if (ModuleCategory.of(module) == ModuleCategory.COMBAT) {
            module.offerHoldKeybind();
        }
        super.register(module);
    }

    public static void start() {
        if (P == null) {
            P = new LoaderWorkspace();
        }
    }

    public static LoaderWorkspace get() {
        return P;
    }

    public TimeChanger time() {
        return this.i;
    }

    public HudModule hud() {
        return this.Q;
    }

    public LoaderProfiles profiles() {
        return this.t;
    }

    public DiscordPresence discordPresence() {
        return this.I;
    }

    public String featureStatus(Module module) {
        return module == this.Q ? HudLoader.status() : this.M.status(module);
    }

    public boolean hatCatalogDrawing() {
        return this.M.hatCatalogDrawing();
    }

    public List<Module> interfaceModules() {
        if (!LegitMode.active()) {
            return this.getModules();
        }
        if (this.O == null) {
            this.O = this.getModules().stream().filter(LegitMode::keeps).toList();
        }
        return this.O;
    }

    public static boolean legitKeyPress(int n) {
        boolean bl;
        LoaderWorkspace loaderWorkspace = P;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Screen screen2 = minecraftClient.currentScreen;
        boolean bl2 = bl = minecraftClient.getOverlay() != null;
        if (loaderWorkspace == null) {
            return false;
        }
        if (bl || LoaderHooks.typing() || !LegitMode.acceptsKey(screen2)) {
            loaderWorkspace.m.reset();
            return false;
        }
        if (!loaderWorkspace.m.press(n, loaderWorkspace.t.menuPreferences().legitModeKey, System.nanoTime() / 1000000L)) {
            return false;
        }
        loaderWorkspace.setLegitMode(!LegitMode.active());
        while (minecraftClient.options.commandKey.wasPressed()) {
        }
        return true;
    }

    public void setLegitMode(boolean bl) {
        MinecraftClient minecraftClient;
        if (bl == LegitMode.active()) {
            return;
        }
        LegitMode.set(bl);
        if (bl) {
            ArrayList<String> suspended = new ArrayList<>();
            for (Module module : this.getModules()) {
                if (!LegitMode.pauses(module) || !module.isEnabled()) continue;
                module.suspendForDisconnect();
                suspended.add(module.getName());
            }
            EatingControl.clear();
            CameraState.clear();
            RotationController.clear();
            InteractionController.clear();
            CombatPortSupport.clear();
            BlacklistLog.info("Legit mode", "On; suspended {} and kept their preferences", suspended);
        } else {
            BlacklistLog.info("Legit mode", "Off; enabled modules resume on the next tick", new Object[0]);
        }
        this.t.menuPreferences().legitMode = bl;
        try {
            this.t.saveMenuPreferences();
        }
        catch (IOException iOException) {
            BlacklistLog.error("Legit mode", "The Legit mode choice could not be saved; it applies until restart", iOException);
        }
        this.C.discardPresses();
        this.Z.discardPresses();
        minecraftClient = MinecraftClient.getInstance();
        Screen screen2 = minecraftClient.currentScreen;
        if (screen2 instanceof ChatScreen || screen2 instanceof ClickGui) {
            minecraftClient.setScreen(null);
        } else {
            WorldMenu.closeOpen();
        }
        if (bl) {
            NotificationManager.getInstance().clear();
        } else {
            NotificationManager.getInstance().toggle("Legit mode", false);
        }
    }

    public static int resourceGeneration() {
        return N;
    }

    public static void resourcesReloaded() {
        ++N;
        RoundedUi.reload();
        FontManager.invalidateLayout();
    }

    public void open(Screen screen2) {
        BlacklistLog.info("GUI", "ClickGUI opened {} with {} Loader modules", screen2 == null ? "in game" : "over " + screen2.getClass().getSimpleName(), this.getModules().size());
        ClickGui clickGui = new ClickGui(screen2);
        MinecraftClient.getInstance().setScreen((Screen)clickGui);
    }

    public static int clickUiKey() {
        InputUtil.Key key2 = KeyBindingHelper.getBoundKeyOf((KeyBinding)v);
        return switch (key2.getCategory()) {
            case KEYSYM -> KeyCodes.toGlfw(key2.getCode());
            case MOUSE -> InputBinding.mouse(KeyCodes.buttonToGlfw(key2.getCode()));
            default -> -1;
        };
    }

    public static void setClickUiKey(int n) {
        if (n < -1 || n > 348) {
            return;
        }
        v.setBoundKey(InputBinding.isMouse(n) ? InputUtil.Type.MOUSE.createFromCode(KeyCodes.buttonToNative(InputBinding.button(n))) : InputUtil.Type.KEYSYM.createFromCode(KeyCodes.toNative(n)));
        v.setPressed(false);
        KeyBinding.updateKeysByCode();
        while (v.wasPressed()) {
        }
        MinecraftClient.getInstance().options.write();
        BlacklistLog.info("Input", "ClickUI shortcut changed to {}", v.getBoundKeyLocalizedText().getString());
    }

    public void save() {
        try {
            this.t.save();
        }
        catch (IOException iOException) {
            BlacklistLog.error("Loader", "Could not save module preferences", iOException);
        }
    }

    public static void keyPressed(int n) {
        if (P != null) {
            if (LoaderHooks.typing()) {
                LoaderWorkspace.P.C.suppress(n);
                LoaderWorkspace.P.Z.suppress(n);
                return;
            }
            LoaderWorkspace.P.C.press(n);
            LoaderWorkspace.P.Z.press(n);
            if (n != -1 && n == LoaderWorkspace.clickUiKey() && MinecraftClient.getInstance().currentScreen == null) {
                LoaderWorkspace.P.S = true;
            }
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            if (AuthManager.isAuthenticated() && minecraftClient.player != null && minecraftClient.currentScreen == null && minecraftClient.getOverlay() == null && minecraftClient.isWindowFocused()) {
                LungeSwap.pressed(n);
                LoaderHooks.keyPressed(n);
                SwordModels swordModels = SwordModels.getInstance();
                if (swordModels != null) {
                    swordModels.inspectPressed(n);
                }
            }
        }
    }

    public static void mousePressed(int n) {
        KeystrokesHud.click(n);
        CustomCrosshair.click(n);
        ClickPulse.click(n);
        int n2 = InputBinding.mouse(n);
        if (n2 == -1 || P == null) {
            return;
        }
        if (LoaderHooks.pointed()) {
            LoaderWorkspace.P.C.suppress(n2);
            LoaderWorkspace.P.Z.suppress(n2);
        } else {
            LoaderWorkspace.keyPressed(n2);
        }
    }

    private void Z(MinecraftClient minecraftClient) {
        boolean bl = AuthManager.isAuthenticated();
        boolean bl2 = this.c.changed(minecraftClient.player, minecraftClient.world, minecraftClient.player != null && minecraftClient.player.isAlive());
        if (bl2 || this.h && !bl) {
            this.getModules().forEach(Module::suspendForDisconnect);
            if (bl2) {
                LoaderHooks.contextChanged();
            }
            EatingControl.clear();
            CameraState.clear();
            RotationController.clear();
            InteractionController.clear();
            CombatPortSupport.clear();
        }
        this.h = bl;
    }

    public static boolean checkContext() {
        if (P == null) {
            return false;
        }
        P.Z(MinecraftClient.getInstance());
        return true;
    }

    public static void tickModules() {
        if (P != null) {
            P.J(MinecraftClient.getInstance());
        }
    }

    private void J(MinecraftClient minecraftClient) {
        boolean recordScans = com.blacklist.basefinding.Diagnostics.active();
        long scanTickStart = recordScans ? System.nanoTime() : 0;
        this.Z(minecraftClient);
        RotationController.clear();
        InteractionController.begin();
        CameraState.stepReturn();
        if (this.h) {
            for (Module module : this.getModules()) {
                module.activatePending();
            }
        }
        com.blacklist.basefinding.ScanBudget.beginTick();
        int findingScanners = 0;
        for (Module module : this.getModules()) {
            if (module.isRuntimeActive() && module.getClass().getPackageName().endsWith(".finding")) findingScanners++;
        }
        LoaderHooks.beforeModulePhases();
        for (Module.TickPhase tickPhase : Module.TickPhase.values()) {
            for (Module module : this.getModules()) {
                if (!module.isRuntimeActive() || module.getTickPhase() != tickPhase || LoaderHooks.inventoryClicker(module) && LoaderHooks.inventoryOwned()) continue;
                long scanStart = recordScans ? System.nanoTime() : 0;
                try {
                    if (module.getClass().getPackageName().endsWith(".finding")) {
                        com.blacklist.basefinding.ScanBudget.beginModule(findingScanners);
                    }
                    module.onTick();
                }
                catch (RuntimeException runtimeException) {
                    BlacklistLog.error("Module", "Tick failed. Disabling " + module.getName(), runtimeException);
                    module.disable();
                } finally {
                    if (recordScans) com.blacklist.basefinding.Diagnostics.timing(module.getName(), System.nanoTime() - scanStart);
                }
            }
            if (tickPhase != Module.TickPhase.INTENT) continue;
            CameraState.beforeCommit();
            RotationController.commit();
        }
        if (recordScans) com.blacklist.basefinding.Diagnostics.tick(System.nanoTime() - scanTickStart);
    }

    private void N(MinecraftClient minecraftClient) {
        LoaderHooks.validateHoldInput();
        Freelook.validateHoldInput();
        this.Z(minecraftClient);
        boolean bl = this.h;
        LoaderHooks.afterContextCheck(minecraftClient);
        AimAssist.validateInputContext();
        WTap.validateInputContext();
        LoaderHooks.refreshDisplayNames();
        this.I.follow(minecraftClient);
        LoaderHooks.traceMenus(minecraftClient);
        for (Module list22 : this.getModules()) {
            list22.validateHeldBind();
            if (!bl) continue;
            list22.activatePending();
        }
        this.M.tick(minecraftClient);
        MenuServices.flushPreferences();
        while (v.wasPressed()) {
        }
        boolean bl2 = this.S;
        this.S = false;
        if (bl2 && bl && minecraftClient.player != null && minecraftClient.getOverlay() == null && minecraftClient.currentScreen == null && !LoaderHooks.closeWorldMenu()) {
            this.open(null);
        }
        this.C.begin();
        for (Module module : this.getModules()) {
            this.C.sample(module, module.getKeyBind(), InputBinding.down(minecraftClient.getWindow().getHandle(), module.getKeyBind()));
        }
        List<Module> list = this.C.finish();
        this.Z.begin();
        for (SettingBinds.Binding binding : this.t.settingBinds().resolve(this.getModules())) {
            this.Z.sample(binding, binding.code(), InputBinding.down(minecraftClient.getWindow().getHandle(), binding.code()));
        }
        List<SettingBinds.Binding> list2 = this.Z.finish();
        if (!bl || minecraftClient.player == null || !minecraftClient.player.isAlive() || minecraftClient.currentScreen != null || minecraftClient.getOverlay() != null || !minecraftClient.isWindowFocused() || LoaderHooks.typing()) {
            return;
        }
        for (Module module : list) {
            Freelook freelook;
            if (LoaderHooks.ownsHoldGesture(module)) {
                if (!LoaderHooks.activateHoldGesture(module)) {
                    continue;
                }
            } else if (module instanceof Freelook && (freelook = (Freelook)module).isHoldMode()) {
                if (!freelook.activateHeldKey()) {
                    continue;
                }
            } else if (module.holdsKeybind()) {
                if (!module.activateHeldBind()) {
                    continue;
                }
            } else {
                module.toggle();
            }
            NotificationManager.getInstance().toggle(module.getDisplayName(), module.isEnabled());
        }
        for (SettingBinds.Binding binding : list2) {
            LoaderWorkspace.G(binding);
        }
        if (!list.isEmpty() || !list2.isEmpty()) {
            this.save();
        }
    }

    private static void G(SettingBinds.Binding binding) {
        Setting<?> setting = binding.setting();
        String string = binding.module().getDisplayName() + " " + setting.getDisplayName();
        if (!setting.isVisible()) {
            BlacklistLog.debug("Input", "Setting shortcut {} skipped while the setting is hidden", string);
            return;
        }
        try {
            if (setting instanceof BooleanSetting) {
                BooleanSetting booleanSetting = (BooleanSetting)setting;
                booleanSetting.toggle();
                NotificationManager.getInstance().toggle(string, (Boolean)booleanSetting.getValue());
            } else if (setting instanceof ModeSetting) {
                ModeSetting modeSetting = (ModeSetting)setting;
                modeSetting.cycle();
                NotificationManager.getInstance().pushStandard(modeSetting.getModeLabel((String)modeSetting.getValue()), string, NotificationManager.NotifType.INFO, 2000L);
            }
            BlacklistLog.debug("Input", "Setting shortcut changed {} to {}", string, setting.getValueAsString());
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("Input", "Setting shortcut for {} was rejected: {}", string, runtimeException.toString());
        }
    }

    static {
        v = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.blacklist-client.open_gui", InputUtil.Type.KEYSYM, KeyCodes.toNative(344), KeyBinding.Category.create((Identifier)Identifier.of((String)"blacklist-client", (String)"main"))));
    }

    private static final class PrismModule
    extends Module {
        PrismModule() {
            super("Prism", "Draws the signed Prism artwork on your HUD", Category.RENDER, -1);
        }
    }
}

