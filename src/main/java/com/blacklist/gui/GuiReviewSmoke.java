package com.blacklist.gui;

import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.mixin.CreateWorldSmokeAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.VisualFusion;
import com.blacklist.render.BlacklistLog;
import java.util.HashSet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;

/** Explicit opt-in integration coverage of the actual Minecraft GUI and a disposable world.
 * Never runs in a normal client. Screenshots are taken after GuiRenderer, not reconstructed.
 */
public final class GuiReviewSmoke {
    private static int scene = -1, ticks;
    private static long start;
    private static String screenshot;
    private static final String[] NAMES = {"home", "eclipse-modules", "eclipse-search", "eclipse-settings",
            "eclipse-home", "eclipse-visuals", "eclipse-appearance", "classic", "classic-settings", "hats"};
    private GuiReviewSmoke() { }

    public static void begin(MinecraftClient client) {
        if (!Boolean.getBoolean("blacklist.smoke.review") || scene >= 0) return;
        start = System.nanoTime(); scene = 0; ticks = 0;
        // Make test frames reproducible without changing any production defaults.
        MenuServices.preferences().clickGuiScale = 1.0;
        verifyCategories();
    }

    private static void verifyCategories() {
        var prefs = MenuServices.preferences();
        var seen = new HashSet<Module>();
        for (ModuleCategory category : ModuleCategory.shown()) {
            if (category == ModuleCategory.FAVORITES) continue;
            for (Module module : category.modules(MenuServices.getInterfaceModules(), "sword", prefs)) {
                if (ModuleCategory.of(module) != category || !seen.add(module))
                    throw new IllegalStateException("Search duplicated a module across categories: " + module.getName());
            }
        }
        if (seen.isEmpty()) throw new IllegalStateException("Search unexpectedly lost Sword Models");
        long storage = MenuServices.getModules().stream().filter(m -> m.getName().replace(" ", "").toLowerCase(java.util.Locale.ROOT).startsWith("storageesp")).count();
        if (storage != 1) throw new IllegalStateException("Expected exactly one Storage ESP, got " + storage);
        if (com.blacklist.config.MenuPreferences.CLICK_GUI_LAYOUTS.stream().anyMatch(n -> n.contains("Panel"))) throw new IllegalStateException("Retired Panel layout still selectable");
        for (Module module : MenuServices.getModules()) {
            if (module instanceof com.blacklist.module.modules.casino.CasinoGameModule && ModuleCategory.of(module) != ModuleCategory.DONUTSMP)
                throw new IllegalStateException("Casino module outside DonutSMP: " + module.getName());
            if (module.getName().equals("Sword Inspect") || module.getName().equals("Emotes") || module.getName().equals("Idle Emote"))
                throw new IllegalStateException("Retired module is registered: " + module.getName());
            if ((module instanceof com.blacklist.basefinding.BaseModule
                    || module instanceof com.blacklist.module.modules.finding.BaseFinder
                    || module instanceof com.blacklist.module.modules.finding.NewChunks)
                    && ModuleCategory.of(module) != ModuleCategory.BASE_FINDING)
                throw new IllegalStateException("Finder outside Base Finding: " + module.getName());
        }
        BlacklistLog.info("Review", "Category search uniqueness, retired modules and Base Finding grouping passed");
    }

    public static void tick(MinecraftClient client) {
        if(QualityReview.enabled() && scene>=0){QualityReview.tick(client);return;}
        if(KillFxReview.enabled() && scene>=0){KillFxReview.tick(client);return;}
        if (!Boolean.getBoolean("blacklist.smoke.review") || scene < 0 || scene == 99) return;
        if (System.nanoTime() - start > 420_000_000_000L) throw new IllegalStateException("GUI review timed out at scene " + scene);
        if (scene < NAMES.length) {
            if (++ticks == 16) {
                if (client.currentScreen instanceof ClickGui gui) gui.reviewVerifyBounds();
                screenshot = "review-" + NAMES[scene] + ".png";
                BlacklistLog.info("Review", "Rendered actual GUI scene {} at {}x{}", NAMES[scene], client.getWindow().getFramebufferWidth(), client.getWindow().getFramebufferHeight());
            }
            if (scene == 0 && ticks == 19 && client.currentScreen instanceof MainMenu menu) menu.reviewHomeInput();
            if (scene == 0 && ticks == 30) screenshot = "review-quit-confirmation.png";
            if (scene == 0 && ticks == 35) {
                var cancel = client.currentScreen.children().stream()
                        .filter(c -> c instanceof net.minecraft.client.gui.widget.ButtonWidget b && b.getMessage().getString().equals("Cancel"))
                        .map(c -> (net.minecraft.client.gui.widget.ButtonWidget)c).findFirst().orElseThrow();
                cancel.onPress(null);
                if (!(client.currentScreen instanceof MainMenu)) throw new IllegalStateException("Quit Cancel did not return home");
                BlacklistLog.info("Review", "Quit Cancel returned to home without closing the client");
            }
            if (ticks == 19 && client.currentScreen instanceof ClickGui gui) {
                if (scene == 1) gui.reviewVampInput();
                if (scene == 5) gui.reviewVampInput();
                if (scene == 8) gui.reviewSettingsInput();
                if (scene == 3 || scene == 6) gui.reviewDedicatedSettingsInput(scene == 6);
            }
            if (ticks >= (scene == 0 ? 38 : 24)) {
                ticks = 0;
                if (++scene == NAMES.length) {
                    CreateWorldScreen.showTestWorld(client, () -> {});
                } else openScene(client);
            }
        } else if (scene == 10 && client.currentScreen instanceof CreateWorldScreen screen) {
            scene = 11;
            ((CreateWorldSmokeAccessor)screen).blacklist$createSmokeWorld();
        } else if (scene == 11 && client.player != null && client.world != null) {
            client.setScreen(null);
            client.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
            client.getToastManager().clear();
            var hud = HudModule.getInstance();
            if (hud == null) throw new IllegalStateException("HUD module missing");
            hud.setEnabled(true); hud.style.setValue("Wyvern Modern");
            LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.TargetHUD.class).setEnabled(true);
            LoaderWorkspace.get().getModule(VisualFusion.class).setEnabled(true);
            scene = 12; ticks = 0;
        } else if (scene >= 12 && scene <= 17) {
            ++ticks;
            if (ticks == 1 && (scene == 16 || scene == 17)) {
                double pointerX = scene == 16 ? client.getWindow().getWidth() * .20 : client.getWindow().getWidth() * .95;
                org.lwjgl.glfw.GLFW.glfwSetCursorPos(client.getWindow().getHandle(), pointerX, client.getWindow().getHeight() * .4);
            }
            if (ticks == 20) {
                screenshot = scene == 17 ? "review-eclipse-look-right.png" : scene == 16 ? "review-vamp-world-visuals.png" : "review-world-" + (scene == 15 ? "chat" : HudModule.getInstance().style.getValue().replace(' ', '-')) + ".png";
                BlacklistLog.info("Review", "Rendered world HUD scene {}", scene);
            }
            if (ticks >= 30) {
                ticks = 0; ++scene;
                if (scene == 13) HudModule.getInstance().style.setValue("Wyvern Nurik");
                if (scene == 14) HudModule.getInstance().style.setValue("Wyvern Velka");
                if (scene == 15) client.setScreen(new ChatScreen("", false));
                if (scene == 16) client.setScreen(ClickGui.reviewScene("Eclipse Menu", ModuleCategory.VISUALS, "", "", false, false));
                if (scene == 18 && Boolean.getBoolean("blacklist.smoke.vampTour")) {
                    beginVampTour(client);
                } else if (scene == 18) {
                    scene = 99;
                    BlacklistLog.info("Review", "PASS: GUI scenes, settings bounds, search, world HUD styles and chat lifecycle");
                    client.scheduleStop();
                }
            }
        } else if (scene >= 23 && scene <= 46 && Boolean.getBoolean("blacklist.smoke.vampTour")) {
            tickExpandedReview(client);
        } else if (scene >= 18 && scene <= 22 && Boolean.getBoolean("blacklist.smoke.vampTour")) {
            tickVampTour(client);
        }
    }

    // Explicit opt-in recording only; never changes a normal user's world or preferences.
    private static void beginVampTour(MinecraftClient client) {
        client.setScreen(null);
        client.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
        var fusion = LoaderWorkspace.get().getModule(VisualFusion.class);
        fusion.setEnabled(true);
        fusion.lattice.setValue(true); fusion.cubes.setValue(false); fusion.rings.setValue(false);
        fusion.opacity.setValue(.8); fusion.cellSize.setValue(6.0);
        client.player.setPitch(22);
        BlacklistLog.info("VampTour", "18: World Cubes idea / BlackList Visual Fusion lattice only; automated local-world demo");
    }

    private static void tickVampTour(MinecraftClient client) {
        ++ticks;
        var fusion = LoaderWorkspace.get().getModule(VisualFusion.class);
        if (scene <= 20) {
            client.player.setYaw(client.player.getYaw() + .7f);
            client.options.forwardKey.setPressed(scene == 19);
            client.options.jumpKey.setPressed(scene == 20 && ticks % 35 < 5);
        }
        if (ticks == 55) screenshot = "review-vamp-tour-" + scene + ".png";
        if (ticks < (scene <= 20 ? 120 : 55)) return;
        ticks = 0; ++scene;
        client.options.forwardKey.setPressed(false); client.options.jumpKey.setPressed(false);
        if (scene == 19) {
            fusion.lattice.setValue(false); fusion.cubes.setValue(true); fusion.life.setValue(3.0);
            BlacklistLog.info("VampTour", "19: Cube echoes / Wyvern-inspired, NOT a Vamp module port; automated movement");
        } else if (scene == 20) {
            fusion.cubes.setValue(false); fusion.rings.setValue(true);
            BlacklistLog.info("VampTour", "20: Double jump rings / Wyvern-inspired, NOT Vamp Shockwave; automated jumping");
        } else if (scene == 21) {
            client.setScreen(ClickGui.reviewScene("Eclipse Menu", ModuleCategory.VISUALS, "Visual Fusion", "Visual Fusion", false, false));
            BlacklistLog.info("VampTour", "21: Native Visual Fusion settings; separate switches, no original Vamp shader import");
        } else if (scene == 22) {
            client.setScreen(ClickGui.reviewScene("Eclipse Menu", ModuleCategory.VISUALS, "", "", true, false));
            ((ClickGui)client.currentScreen).reviewSettingsSection("Eclipse");
            BlacklistLog.info("VampTour", "22: Eclipse native recode controls and transition duration");
        } else {
            fusion.setEnabled(false);client.setScreen(null);
            com.blacklist.render.vamp.ExpandedVisuals.reviewSelect(0);
        }
    }

    private static void tickExpandedReview(MinecraftClient client) {
        ++ticks;
        if(scene<=33) {
            client.player.setYaw(client.player.getYaw()+.8f);
            client.options.forwardKey.setPressed(true);
            client.options.jumpKey.setPressed(ticks%25<5);
        }
        if(ticks==30)screenshot="review-expanded-"+scene+".png";
        if(ticks<45)return;
        ticks=0;++scene;
        client.options.forwardKey.setPressed(false);client.options.jumpKey.setPressed(false);
        if(scene<=33)com.blacklist.render.vamp.ExpandedVisuals.reviewSelect(scene-23);
        else if(scene<=37) {
            if(scene==34)com.blacklist.render.vamp.ExpandedVisuals.reviewVerify();
            com.blacklist.render.vamp.ExpandedVisuals.reviewSelect(-1);
            var wings=LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.Wings.class);
            var models=LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.PlayerModel.class);
            var pets=LoaderWorkspace.get().getModule(com.blacklist.cosmetic.Pets.class);
            wings.setEnabled(true);models.setEnabled(scene!=37);pets.setEnabled(true);
            ((com.blacklist.module.setting.ModeSetting)com.blacklist.render.vamp.ExpandedVisuals.find(wings,"Style")).setValue(scene==34?"Angel":scene==35?"Demon":"Energy");
            ((com.blacklist.module.setting.NumberSetting)com.blacklist.render.vamp.ExpandedVisuals.find(wings,"Size")).setValue(scene==35?2.0:1.0);
            ((com.blacklist.module.setting.ModeSetting)com.blacklist.render.vamp.ExpandedVisuals.find(models,"Character")).setValue(scene==36?"Tung Tung Tung Sahur":com.blacklist.render.CillopsCharacter.values()[0].label);
            client.setScreen(ClickGui.reviewScene("Eclipse Menu",ModuleCategory.COSMETICS,"Wings","Wings",false,false));
        } else if(scene==38) {
            MenuServices.preferences().eclipseCloseAnimation="Slice";
            if(!(client.currentScreen instanceof ClickGui gui))throw new IllegalStateException("Eclipse missing before close review");
            gui.close();
        } else if(scene>=39 && scene<=46) {
            client.setScreen(null);
            var glass=LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.Glass.class);
            var shader=LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.ShaderSkies.class);
            LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.PlayerModel.class).disable();
            LoaderWorkspace.get().getModule(com.blacklist.cosmetic.Pets.class).disable();
            LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.Wings.class).disable();
            var skies=SkyControls.present(MenuServices.getModules(),MenuServices.preferences());
            if(skies.stream().filter(m->m instanceof SkyControls).count()!=1 || skies.stream().anyMatch(m->m instanceof com.blacklist.module.modules.render.ShaderSkies))
                throw new IllegalStateException("Sky must have exactly one visible module");
            var sky=(SkyControls)skies.stream().filter(m->m instanceof SkyControls).findFirst().orElseThrow();
            sky.style().setValue("Vamp: "+shader.styleSelector().getModes().get(Math.min(6,scene-39)));
            sky.enable();glass.enable();
            client.options.setPerspective(scene==39?net.minecraft.client.option.Perspective.FIRST_PERSON:net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
            BlacklistLog.info("GlassSkyReview","Scene {}: {} / {}",scene,sky.style().getValue(),client.options.getPerspective());
        } else {
            LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.Glass.class).reviewVerify();
            LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.ShaderSkies.class).reviewVerify();
            scene=99;
            BlacklistLog.info("Review","PASS: GUI scenes, expanded renderers and cosmetic preview review completed");
            client.scheduleStop();
        }
    }

    private static void openScene(MinecraftClient client) {
        String layout = scene >= 4 && scene <= 6 ? "Eclipse Menu" : scene >= 7 && scene <= 9 ? "Classic Menu" : "Eclipse Menu";
        boolean settings = scene == 3 || scene == 6 || scene == 8;
        ModuleCategory cat = scene == 5 ? ModuleCategory.VISUALS : ModuleCategory.COSMETICS;
        String query = scene == 2 ? "sword" : "";
        String module = scene == 9 ? "China Hat" : scene == 2 ? "Sword Models" : "";
        client.setScreen(ClickGui.reviewScene(layout, cat, query, module, settings, scene == 4));
        if (scene == 3) ((ClickGui)client.currentScreen).reviewSettingsSection("Home");
        if (scene == 6) ((ClickGui)client.currentScreen).reviewSettingsSection("Eclipse");
    }

    public static String takeScreenshotRequest() {
        if(QualityReview.enabled())return QualityReview.takeScreenshot();
        if(KillFxReview.enabled())return KillFxReview.takeScreenshot();
        String result = screenshot; screenshot = null; return result;
    }
}
