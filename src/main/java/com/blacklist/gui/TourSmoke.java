package com.blacklist.gui;

import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.mixin.CreateWorldSmokeAccessor;
import com.blacklist.module.modules.render.AuroraSky;
import com.blacklist.module.modules.render.HitRing;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.PartyHat;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.modules.render.StarfallSky;
import com.blacklist.module.modules.render.TargetHUD;
import com.blacklist.module.modules.player.FakePlayer;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.CillopsCharacter;
import com.blacklist.render.vamp.ExpandedVisuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.option.Perspective;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

/**
 * Opt-in 5-minute guided tour for the review video recorder
 * (-Dblacklist.smoke.tour=true, always paired with smoke.review for frame
 * capture). Drives the REAL menu, screens, GUI and a disposable flat world
 * on wall-clock phases, then stops the client. Never runs normally.
 */
public final class TourSmoke {
    private static int phase = -1;
    private static long tourStart;
    private static long phaseStart;
    private static int ticks;
    private static MainMenu menu;
    private static boolean enteredMenu;
    private static boolean wardrobeDone;
    private static boolean acted;
    private static boolean worldRequested;
    private static boolean worldCreated;
    private static boolean settingsReplaced;
    private static Vec3d showcaseAnchor;
    private static int showcaseHatIndex = -1;
    private static int showcaseStage = -1;
    private static double showcaseLastAttack;

    private TourSmoke() {
    }

    public static boolean enabled() {
        return Boolean.getBoolean("blacklist.smoke.tour");
    }

    public static void tick(MinecraftClient client) {
        if (!enabled() || phase == -2) {
            return;
        }
        long now = System.nanoTime();
        if (phase < 0) {
            phase = 0;
            tourStart = now;
            phaseStart = now;
            ticks = 0;
            BlacklistLog.info("Tour", "Guided tour recording started (menu, wallpaper, accounts, settings, world)");
        }
        ticks++;
        double phaseT = (now - phaseStart) / 1_000_000_000.0;
        double totalT = (now - tourStart) / 1_000_000_000.0;
        try {
            switch (phase) {
                case 0 -> tickMenu(client, phaseT, totalT);
                case 1 -> tickWallpaper(client, phaseT, totalT);
                case 2 -> tickAccounts(client, phaseT, totalT);
                case 3 -> tickSettings(client, phaseT, totalT);
                case 4 -> tickCreateWorld(client);
                case 5 -> tickWalk(client, phaseT, totalT);
                case 6 -> tickWorldGui(client, phaseT, totalT);
                case 7 -> tickThirdPerson(client, phaseT, totalT);
                case 8 -> tickSky(client, phaseT, totalT);
                case 9 -> tickChat(client, phaseT, totalT);
                case 10 -> tickShowcase(client, phaseT, totalT);
                default -> {
                    releaseKeys(client);
                    BlacklistLog.info("Tour", "PASS: guided tour completed in {}s", (long)totalT);
                    phase = -2;
                    client.scheduleStop();
                }
            }
        } catch (Throwable error) {
            throw new IllegalStateException("Tour failed at phase " + phase, error);
        }
    }

    private static void advance(MinecraftClient client, int next, String what) {
        BlacklistLog.info("Tour", "Phase {} ({}) -> {} at {}s", phase, what, next,
                (System.nanoTime() - tourStart) / 1_000_000_000L);
        phase = next;
        phaseStart = System.nanoTime();
        ticks = 0;
        acted = false;
        settingsReplaced = false;
        if (client.player != null) {
            client.options.forwardKey.setPressed(false);
            client.options.jumpKey.setPressed(false);
        }
    }

    private static void tickMenu(MinecraftClient client, double phaseT, double totalT) {
        if (client.getOverlay() != null) {
            return;
        }
        if (menu == null) {
            menu = new MainMenu();
        }
        if (client.currentScreen instanceof CharacterSelectScreen wardrobe) {
            wander(client, totalT);
            if (phaseT > 30.0) {
                wardrobeDone = true;
                wardrobe.close();
                BlacklistLog.info("Tour", "Wardrobe preview dwelled; returning home");
            }
            return;
        }
        if (client.currentScreen != menu) {
            client.setScreen(menu);
            return;
        }
        wander(client, totalT);
        if (!enteredMenu) {
            com.blacklist.gui.menu.MainMenuButton pill = findMenuButton(menu, "Wallpaper");
            if (pill != null && pill.active) {
                enteredMenu = true;
                phaseStart = System.nanoTime();
                BlacklistLog.info("Tour", "Launch sequence entered; dwelling on the landscape home");
            } else if (ticks % 12 == 0) {
                clickAt(menu, client.getWindow().getScaledWidth() / 2.0, client.getWindow().getScaledHeight() / 2.0);
            }
            return;
        }
        if (phaseT > 22.0 && phaseT <= 34.0 && !wardrobeDone) {
            clickMenuButton(client, menu, "Wardrobe");
        }
        if (phaseT > 34.0) {
            clickMenuButton(client, menu, "Wallpaper");
            if (client.currentScreen instanceof MenuWallpaperScreen) {
                advance(client, 1, "wallpaper");
            } else if (phaseT > 40.0) {
                throw new IllegalStateException("Wallpaper pill did not open MenuWallpaperScreen");
            }
        }
    }

    private static void tickWallpaper(MinecraftClient client, double phaseT, double totalT) {
        if (!(client.currentScreen instanceof MenuWallpaperScreen)) {
            if (phaseT > 3.0) {
                client.setScreen(menu);
                advance(client, 2, "accounts-next");
            }
            return;
        }
        wander(client, totalT);
        goBack(client, phaseT, 22.0);
        if (client.currentScreen == menu) {
            advance(client, 2, "accounts");
        }
    }

    private static void tickAccounts(MinecraftClient client, double phaseT, double totalT) {
        if (!acted) {
            acted = true;
            clickMenuButton(client, menu, "Accounts");
        }
        if (!(client.currentScreen instanceof OfflineAccountScreen)) {
            if (phaseT > 4.0) {
                throw new IllegalStateException("Accounts pill did not open OfflineAccountScreen");
            }
            return;
        }
        wander(client, totalT);
        goBack(client, phaseT, 18.0);
        if (client.currentScreen == menu) {
            advance(client, 3, "settings");
        }
    }

    private static void goBack(MinecraftClient client, double phaseT, double dwellSeconds) {
        if (phaseT <= dwellSeconds || client.currentScreen == null || client.currentScreen == menu) {
            return;
        }
        Screen screen = client.currentScreen;
        for (Element element : screen.children()) {
            if (element instanceof ButtonWidget button
                    && button.getMessage().getString().toLowerCase(java.util.Locale.ROOT).contains("back")) {
                button.onPress(null);
                break;
            }
        }
        if (client.currentScreen == screen) {
            screen.keyPressed(new KeyInput(256, 0, 0));
        }
        if (client.currentScreen == screen) {
            client.setScreen(menu);
        }
    }

    private static void tickSettings(MinecraftClient client, double phaseT, double totalT) {
        if (!acted) {
            acted = true;
            clickMenuButton(client, menu, "Client Settings");
        }
        if (!(client.currentScreen instanceof ClickGui)) {
            if (phaseT > 5.0) {
                throw new IllegalStateException("Client Settings did not open the ClickGUI");
            }
            return;
        }
        if (!settingsReplaced) {
            settingsReplaced = true;
            client.setScreen(ClickGui.reviewScene("Eclipse Menu", ModuleCategory.VISUALS, "", "", false, false));
            LoaderWorkspace.get().getModule(HitRing.class).setEnabled(true);
            BlacklistLog.info("Tour", "Eclipse GUI in menu; Hit Ring enabled for the world segment");
        }
        wander(client, totalT);
        if (phaseT > 26.0) {
            client.setScreen(menu);
            advance(client, 4, "create-world");
        }
    }

    private static void tickCreateWorld(MinecraftClient client) {
        if (!worldRequested) {
            worldRequested = true;
            CreateWorldScreen.showTestWorld(client, () -> { });
            return;
        }
        if (!worldCreated && client.currentScreen instanceof CreateWorldScreen screen) {
            ((CreateWorldSmokeAccessor)screen).blacklist$createSmokeWorld();
            worldCreated = true;
            BlacklistLog.info("Tour", "Flat test world creation requested; entering game");
            return;
        }
        if (client.player != null && client.world != null && client.currentScreen == null) {
            client.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
            client.getToastManager().clear();
            advance(client, 5, "world-walk");
        }
    }

    private static void tickWalk(MinecraftClient client, double phaseT, double totalT) {
        if (ticks == 1) {
            var hud = HudModule.getInstance();
            hud.setEnabled(true);
            hud.style.setValue("Wyvern Modern");
            LoaderWorkspace.get().getModule(AuroraSky.class).setEnabled(true);
            client.player.getInventory().setStack(0, new ItemStack(Items.DIAMOND_SWORD));
            client.player.getInventory().selectedSlot = 0;
            BlacklistLog.info("Tour", "In world: HUD on, Aurora sky on, diamond sword in hand");
        }
        client.options.setPerspective(Perspective.FIRST_PERSON);
        client.options.forwardKey.setPressed(true);
        client.options.jumpKey.setPressed(ticks % 45 < 6);
        client.player.setYaw(client.player.getYaw() + 0.35f);
        client.player.setPitch((float)(10.0 + 6.0 * Math.sin(totalT * 0.5)));
        if (ticks % 40 == 0) {
            client.player.swingHand(Hand.MAIN_HAND);
        }
        if (phaseT > 58.0) {
            advance(client, 6, "world-gui");
        }
    }

    private static void tickWorldGui(MinecraftClient client, double phaseT, double totalT) {
        if (ticks == 1) {
            LoaderWorkspace.get().getModule(PartyHat.class).setEnabled(true);
            client.setScreen(ClickGui.reviewScene("Eclipse Menu", ModuleCategory.VISUALS, "", "", false, false));
            BlacklistLog.info("Tour", "Eclipse GUI in world; Party Hat enabled for third person");
        }
        wander(client, totalT);
        if (phaseT > 28.0) {
            client.setScreen(null);
            advance(client, 7, "third-person");
        }
    }

    private static void tickThirdPerson(MinecraftClient client, double phaseT, double totalT) {
        if (ticks == 1) {
            client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            var models = LoaderWorkspace.get().getModule(PlayerModel.class);
            models.setEnabled(true);
            String label = null;
            for (CillopsCharacter character : CillopsCharacter.values()) {
                if (character.label.toLowerCase(java.util.Locale.ROOT).contains("batman")) {
                    label = character.label;
                    break;
                }
            }
            if (label == null && CillopsCharacter.values().length > 0) {
                label = CillopsCharacter.values()[0].label;
            }
            if (label != null) {
                ((ModeSetting)com.blacklist.render.vamp.ExpandedVisuals.find(models, "Character")).setValue(label);
            }
            client.player.setPitch(16.0f);
            BlacklistLog.info("Tour", "Third person showcase: character={}", label);
        }
        client.player.setYaw(client.player.getYaw() + 1.1f);
        client.options.forwardKey.setPressed(phaseT % 18.0 < 10.0);
        client.options.jumpKey.setPressed(ticks % 50 < 6);
        if (ticks % 55 == 0) {
            client.player.swingHand(Hand.MAIN_HAND);
        }
        if (phaseT > 50.0) {
            advance(client, 8, "sky");
        }
    }

    private static void tickSky(MinecraftClient client, double phaseT, double totalT) {
        if (ticks == 1) {
            client.options.setPerspective(Perspective.FIRST_PERSON);
            LoaderWorkspace.get().getModule(AuroraSky.class).setEnabled(false);
            LoaderWorkspace.get().getModule(StarfallSky.class).setEnabled(true);
            BlacklistLog.info("Tour", "Sky handover Aurora -> Starfall");
        }
        client.options.forwardKey.setPressed(true);
        client.options.jumpKey.setPressed(ticks % 40 < 6);
        client.player.setYaw(client.player.getYaw() + 0.3f);
        client.player.setPitch((float)(8.0 + 10.0 * Math.sin(totalT * 0.4)));
        if (ticks % 90 < 12 && ticks % 6 == 0) {
            client.player.swingHand(Hand.MAIN_HAND);
        }
        if (phaseT > 36.0) {
            advance(client, 9, "chat");
        }
    }

    private static void tickChat(MinecraftClient client, double phaseT, double totalT) {
        if (ticks == 1) {
            client.setScreen(new ChatScreen("", false));
        }
        wander(client, totalT);
        if (phaseT > 14.0) {
            advance(client, 10, "showcase");
        }
    }


    private static void tickShowcase(MinecraftClient client, double phaseT, double totalT) {
        if (client.player == null || client.world == null) {
            return;
        }
        if (ticks == 1) {
            client.setScreen(null);
            releaseKeys(client);
            var hud = HudModule.getInstance();
            hud.setEnabled(true);
            hud.style.setValue("Obsidian Island");
            LoaderWorkspace.get().getModule(TargetHUD.class).setEnabled(true);
            var fake = LoaderWorkspace.get().getModule(FakePlayer.class);
            fake.health.setValue(40.0);
            fake.immortal.setValue(false);
            fake.autoRespawn.setValue(true);
            fake.respawnDelay.setValue(1.0);
            if (ExpandedVisuals.find(fake, "Skin") instanceof ModeSetting skin) skin.setValue("Yours");
            if (ExpandedVisuals.find(fake, "Off Hand") instanceof ModeSetting offHand) offHand.setValue("minecraft:air");
            fake.enable();
            client.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.ATTACK_DAMAGE).setBaseValue(7.0);
            if (!client.player.getInventory().getStack(0).isOf(Items.DIAMOND_SWORD)) {
                client.player.getInventory().setStack(0, new ItemStack(Items.DIAMOND_SWORD));
            }
            client.player.getInventory().selectedSlot = 0;
            PartyHat hat = LoaderWorkspace.get().getModule(PartyHat.class);
            hat.setEnabled(true);
            setShowcaseCharacter(client, "batman");
            showcaseAnchor = client.player.getEntityPos();
            showcaseHatIndex = -1;
            showcaseStage = 0;
            showcaseLastAttack = -10.0;
            client.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
            BlacklistLog.info("Tour", "Showcase: Obsidian Island HUD on, hat runway + character morphs + target glow");
        }
        if (showcaseAnchor == null) {
            return;
        }
        // Fake dummy waits far away during the runway, steps in for the target segment.
        FakePlayer fake = LoaderWorkspace.get().getModule(FakePlayer.class);
        if (showcaseStage < 3 && fake != null && fake.trainingEntity() != null && ticks % 40 == 0) {
            fake.trainingEntity().refreshPositionAndAngles(showcaseAnchor.x, showcaseAnchor.y, showcaseAnchor.z + 30.0, 180.0f, 0.0f);
        }
        if (phaseT < 35.0) {
            String[] hats = {"Party", "Crown", "Top Hat", "Halo", "Cap"};
            int idx = Math.min(hats.length - 1, (int)(phaseT / 7.0));
            if (idx != showcaseHatIndex) {
                showcaseHatIndex = idx;
                PartyHat hat = LoaderWorkspace.get().getModule(PartyHat.class);
                if (ExpandedVisuals.find(hat, "Style") instanceof ModeSetting style) style.setValue(hats[idx]);
                hat.setEnabled(true);
                BlacklistLog.info("Tour", "Showcase hat -> {}", hats[idx]);
            }
        } else if (phaseT < 42.0 && showcaseStage == 0) {
            showcaseStage = 1;
            setShowcaseCharacter(client, "sponge");
            setShowcaseHat(client, "Crown");
            BlacklistLog.info("Tour", "Showcase morph -> SpongeBob + Crown");
        } else if (phaseT >= 42.0 && phaseT < 49.0 && showcaseStage == 1) {
            showcaseStage = 2;
            setShowcaseCharacter(client, "charizard");
            setShowcaseHat(client, "Top Hat");
            BlacklistLog.info("Tour", "Showcase morph -> Charizard + Top Hat");
        } else if (phaseT >= 49.0 && showcaseStage <= 2) {
            showcaseStage = 3;
            client.options.setPerspective(Perspective.FIRST_PERSON);
            BlacklistLog.info("Tour", "Showcase target segment: dummy in, glow + island chip");
        }
        if (showcaseStage < 3) {
            client.player.refreshPositionAndAngles(showcaseAnchor.x, showcaseAnchor.y, showcaseAnchor.z,
                    client.player.getYaw() + 0.7f, 8.0f);
            return;
        }
        client.player.refreshPositionAndAngles(showcaseAnchor.x, showcaseAnchor.y, showcaseAnchor.z, 0.0f, 5.0f);
        if (fake != null) {
            if (fake.dead()) {
                fake.respawn();
            }
            var dummy = fake.trainingEntity();
            if (dummy != null) {
                dummy.refreshPositionAndAngles(showcaseAnchor.x, showcaseAnchor.y, showcaseAnchor.z + 3.0, 180.0f, 0.0f);
                if (phaseT - showcaseLastAttack > 1.15) {
                    showcaseLastAttack = phaseT;
                    client.interactionManager.attackEntity(client.player, dummy);
                    client.player.swingHand(Hand.MAIN_HAND);
                    if (dummy instanceof net.minecraft.entity.LivingEntity living) {
                        com.blacklist.render.VisualRuntime.attack(living);
                    }
                }
            }
        }
        if (phaseT > 76.0) {
            advance(client, 11, "end");
        }
    }

    private static void setShowcaseHat(MinecraftClient client, String label) {
        PartyHat hat = LoaderWorkspace.get().getModule(PartyHat.class);
        if (ExpandedVisuals.find(hat, "Style") instanceof ModeSetting style) style.setValue(label);
        hat.setEnabled(true);
    }

    private static void setShowcaseCharacter(MinecraftClient client, String needle) {
        var models = LoaderWorkspace.get().getModule(PlayerModel.class);
        models.setEnabled(true);
        String label = null;
        for (CillopsCharacter character : CillopsCharacter.values()) {
            if (character.label.toLowerCase(java.util.Locale.ROOT).contains(needle)) {
                label = character.label;
                break;
            }
        }
        if (label != null && ExpandedVisuals.find(models, "Character") instanceof ModeSetting setting) {
            setting.setValue(label);
        }
    }

    private static void releaseKeys(MinecraftClient client) {
        client.options.forwardKey.setPressed(false);
        client.options.jumpKey.setPressed(false);
        client.options.leftKey.setPressed(false);
        client.options.rightKey.setPressed(false);
        client.options.backKey.setPressed(false);
    }

    private static void wander(MinecraftClient client, double t) {
        double w = client.getWindow().getWidth();
        double h = client.getWindow().getHeight();
        double x = w / 2.0 + Math.sin(t * 0.6) * w * 0.30;
        double y = h / 2.0 + Math.sin(t * 0.9 + 1.7) * h * 0.28;
        GLFW.glfwSetCursorPos(client.getWindow().getHandle(), x, y);
    }

    private static com.blacklist.gui.menu.MainMenuButton findMenuButton(Screen screen, String label) {
        for (Element element : screen.children()) {
            if (element instanceof com.blacklist.gui.menu.MainMenuButton button
                    && button.getMessage().getString().contains(label)) {
                return button;
            }
        }
        return null;
    }

    private static void clickMenuButton(MinecraftClient client, Screen screen, String label) {
        com.blacklist.gui.menu.MainMenuButton button = findMenuButton(screen, label);
        if (button == null) {
            throw new IllegalStateException("Menu button not found: " + label);
        }
        clickAt(screen, button.getX() + button.getWidth() / 2.0, button.getY() + button.getHeight() / 2.0);
    }

    private static void clickAt(Screen screen, double x, double y) {
        Click click = new Click(x, y, new MouseInput(0, 0));
        screen.mouseClicked(click, false);
        screen.mouseReleased(click);
    }
}
