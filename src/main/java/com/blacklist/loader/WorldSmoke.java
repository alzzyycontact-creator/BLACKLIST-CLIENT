package com.blacklist.loader;

import com.blacklist.control.CameraState;
import com.blacklist.mixin.CreateWorldSmokeAccessor;
import com.blacklist.module.modules.player.Freecam;
import com.blacklist.module.modules.render.CustomFOV;
import com.blacklist.module.modules.render.Freelook;
import com.blacklist.render.BlacklistLog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;

/** Opt-in CI-only integration exercise in an isolated new flat world. */
public final class WorldSmoke {
    private static int stage;
    private static long started;
    private static int travelTicks;
    private static int botSmokeIndex;
    private static final String[] CHARACTER_SMOKE = java.util.Arrays.stream(com.blacklist.render.CillopsCharacter.values())
            .map(character -> character.label).toArray(String[]::new);
    private static int characterSmokeIndex;
    private static boolean characterDrawn;
    private static net.minecraft.util.math.BlockPos smokeHivePos;
    private static net.minecraft.block.BlockState smokeHiveOriginal;
    private static boolean smokeHiveFound;
    public static void characterRendered(String name) {
        if (Boolean.getBoolean("blacklist.smoke.world") && stage == 60
                && name.equals(CHARACTER_SMOKE[characterSmokeIndex])) characterDrawn = true;
    }

    private static final java.util.Set<String> characterSeen = new java.util.HashSet<>();

    /** Records which of the 16 Cillops models actually submitted geometry. */
    public static void characterSubmitted(String name) {
        if (Boolean.getBoolean("blacklist.smoke.world") && stage == 60 && name != null) {
            characterSeen.add(name);
        }
    }

    private static com.blacklist.module.modules.bot.NobleBotModule[] botSmokeModules;
    private static boolean fogComposed;
    private static boolean containerBrandRendered;
    public static void containerBrandRendered() {
        if (Boolean.getBoolean("blacklist.smoke.world")) containerBrandRendered = true;
    }
    public static void fogComposed() { fogComposed = true; }
    private static net.minecraft.util.math.Vec3d cameraStart;
    private static net.minecraft.util.math.Vec3d playerStart;
    private static final String[] SMOKE_EMOTES = {"Maybach Bounce", "Money Spread", "Crypto Mining", "AK Spray", "Vape Hit", "Yart Hit", "BL Flying", "BL Boogie", "BL Idle"};
    private static final String[] SMOKE_PROPS = {"maybach", "cash_fans", "crypto_rock", "ak47", "vape", "yart", "cillops_flying", "cillops_boogie", "cillops_idle"};
    private static final java.util.Set<String> renderedProps = new java.util.HashSet<>();
    private static int emoteIndex;
    private static final String[] FINISHERS = {"Execution", "Singularity", "Soul Pyre", "BL", "Tung Tung", "Tung Tung Floss", "Sakura", "Shatter", "Rug Pull", "Soul Extraction", "Portal Hand", "Soul Burst", "Random"};
    private static final String[] HIT_PRESETS = {"Clean", "Energy", "Spark", "Petal", "Heavy", "BL", "Bloom"};
    private static int effectIndex;
    private static boolean finisherDrawn;
    private static boolean paperDrawn;
    private static boolean emeraldDrawn;
    private static boolean knifePreviewDrawn;
    private static boolean m9EquipDrawn;
    private static boolean m9IdleDrawn;
    private static boolean m9InspectDrawn;
    public static void m9Rendered(int animation) {
        if (!Boolean.getBoolean("blacklist.smoke.world")) return;
        if (stage == 52 && animation == 1) m9EquipDrawn = true;
        if (stage == 52 && animation == 0) m9IdleDrawn = true;
        if (stage == 53 && animation == 2) m9InspectDrawn = true;
    }
    public static void knifePreviewRendered() { if (Boolean.getBoolean("blacklist.smoke.world") && (stage == 51 || stage == 54)) knifePreviewDrawn = true; }
    public static void emeraldRendered() {
        if (Boolean.getBoolean("blacklist.smoke.world") && stage == 50) emeraldDrawn = true;
    }
    private static String screenshotPending;
    private static final java.util.Set<String> smokeEmitted = new java.util.HashSet<>();
    public static void emoteSmoke(String prop) { if (Boolean.getBoolean("blacklist.smoke.world")) smokeEmitted.add(prop); }
    public static String takeScreenshotRequest() { String result = screenshotPending; screenshotPending = null; return result; }
    private static net.minecraft.client.network.OtherClientPlayerEntity victim;
    public static void paperRendered() {
        if (Boolean.getBoolean("blacklist.smoke.world") && stage == 40 && effectIndex == 5 && !paperDrawn) {
            paperDrawn = true;
        }
    }
    public static void finisherRendered() {
        if (Boolean.getBoolean("blacklist.smoke.world")) finisherDrawn = true;
    }
    public static void propRendered(String prop) {
        if (Boolean.getBoolean("blacklist.smoke.world")) renderedProps.add(prop);
    }
    private WorldSmoke() {}

    public static void begin(MinecraftClient client) {
        if (!Boolean.getBoolean("blacklist.smoke.world") || stage != 0) return;
        stage = 1;
        started = System.nanoTime();
        CreateWorldScreen.showTestWorld(client, () -> {});
    }

    public static void tick(MinecraftClient client) {
        if (stage == 0 || stage == 99) return;
        if (System.nanoTime() - started > 180_000_000_000L) throw new IllegalStateException("World smoke stage timed out: " + stage);
        if (stage == 1 && client.currentScreen instanceof CreateWorldScreen screen) {
            stage = 2;
            ((CreateWorldSmokeAccessor)screen).blacklist$createSmokeWorld();
        } else if (stage == 2 && client.player != null && client.world != null && client.currentScreen == null) {
            client.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
            client.getToastManager().clear();
            stage = 20;
            var gui = com.blacklist.gui.ClickGui.settings(null, "Interface");
            client.setScreen(gui);
            if (!gui.settingsWorkspaceVisible()) throw new IllegalStateException("Settings workspace not attached");
        } else if (stage == 20) {
            if (++travelTicks < 10) return;
            travelTicks = 0;
            if (!(client.currentScreen instanceof com.blacklist.gui.ClickGui gui) || !gui.settingsWorkspaceVisible())
                throw new IllegalStateException("Settings workspace disappeared");
            gui.smokeSettingsInteraction();
            BlacklistLog.info("Smoke", "Settings workspace attached, rendered and clickable");
            client.setScreen(null);
            stage = 22;
            containerBrandRendered = false;
            var handler = net.minecraft.screen.GenericContainerScreenHandler.createGeneric9x3(1, client.player.getInventory());
            client.setScreen(new net.minecraft.client.gui.screen.ingame.GenericContainerScreen(handler, client.player.getInventory(), net.minecraft.text.Text.literal("Smoke Chest")));
        } else if (stage == 22) {
            if (++travelTicks >= 10 && containerBrandRendered) {
                BlacklistLog.info("Smoke", "Chest container brand submitted");
                client.setScreen(null);
                travelTicks = 0;
                stage = 21;
                fogComposed = false;
                LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.DistanceFog.class).setEnabled(true);
            } else if (travelTicks > 100) throw new IllegalStateException("Chest container brand did not render");
        } else if (stage == 21) {
            if (fogComposed && ++travelTicks >= 10) {
                LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.DistanceFog.class).setEnabled(false);
                BlacklistLog.info("Smoke", "Fog composed both passes without crashing");
                travelTicks = 0;
                stage = 3;
                LoaderWorkspace.get().getModule(CustomFOV.class).setEnabled(true);
            } else if (!fogComposed && ++travelTicks > 100) {
                throw new IllegalStateException("Fog did not compose both passes");
            }
        } else if (stage == 3 && CustomFOV.fieldOfView(70f) == 110f) {
            stage = 4;
            LoaderWorkspace.get().getModule(Freecam.class).setEnabled(true);
        } else if (stage == 4 && CameraState.free()) {
            if (cameraStart == null) {
                cameraStart = CameraState.position(1.0f);
                playerStart = client.player.getEntityPos();
                client.options.forwardKey.setPressed(true);
            } else if (++travelTicks >= 10) {
                client.options.forwardKey.setPressed(false);
                if (cameraStart.distanceTo(CameraState.position(1.0f)) < 0.05)
                    throw new IllegalStateException("Freecam failed to move");
                var playerPos = client.player.getEntityPos();
                if (Math.hypot(playerPos.x - playerStart.x, playerPos.z - playerStart.z) > 0.4)
                    throw new IllegalStateException("Freecam unexpectedly moved the player");
                LoaderWorkspace.get().getModule(Freecam.class).setEnabled(false);
                stage = 5;
                LoaderWorkspace.get().getModule(Freelook.class).setEnabled(true);
            }
        } else if (stage == 5 && Freelook.isActiveCamera()) {
            float playerYaw = client.player.getYaw();
            float oldCameraYaw = CameraState.yaw();
            CameraState.mouse(20.0, 0.0);
            if (CameraState.yaw() == oldCameraYaw || client.player.getYaw() != playerYaw)
                throw new IllegalStateException("Freelook did not keep player rotation independent");
            LoaderWorkspace.get().getModule(Freelook.class).setEnabled(false);
            LoaderWorkspace.get().getModule(CustomFOV.class).setEnabled(false);
            BlacklistLog.info("Smoke", "World FOV, Freecam movement and Freelook rotation passed");
            stage = 30;
            travelTicks = 0;
            LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.Emotes.class).setEnabled(true);
        } else if (stage == 30) {
            var emotes = LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.Emotes.class);
            if (travelTicks == 0) {
                var slot = (com.blacklist.module.setting.ModeSetting) emotes.getSettings().stream()
                        .filter(s -> s.getName().equals("Slot 1")).findFirst().orElseThrow();
                slot.setValue(SMOKE_EMOTES[emoteIndex]);
                emotes.play(0);
                if (!emotes.isPlaying()) throw new IllegalStateException("Emote failed to start: " + SMOKE_EMOTES[emoteIndex]);
            }
            travelTicks++;
            boolean smokeProp = SMOKE_PROPS[emoteIndex].equals("vape") || SMOKE_PROPS[emoteIndex].equals("yart");
            // Converted Cillops clips are pure bone animation; nothing is submitted to
            // the prop renderer, so they finish as soon as the emote has started.
            boolean clipEmote = SMOKE_PROPS[emoteIndex].startsWith("cillops_");
            if (clipEmote && travelTicks == 20) screenshotPending = "world-clip-" + SMOKE_PROPS[emoteIndex] + ".png";
            // Clip emotes only animate bones, so there is no prop submission to wait for.
            boolean frameReady = clipEmote || (renderedProps.contains(SMOKE_PROPS[emoteIndex])
                    && travelTicks >= (smokeProp ? 45 : 10)
                    && (!smokeProp || smokeEmitted.contains(SMOKE_PROPS[emoteIndex])));
            if (clipEmote ? travelTicks >= 24 : frameReady) {
                BlacklistLog.info("Smoke", clipEmote ? "Rendered emote clip {}" : "Rendered emote prop {}",
                        SMOKE_PROPS[emoteIndex]);
                emotes.stop("smoke");
                travelTicks = 0;
                if (++emoteIndex == SMOKE_EMOTES.length) {
                    emotes.setEnabled(false);
                    stage = 40;
                    BlacklistLog.info("Smoke", "World emote prop submissions passed");
                    victim = new net.minecraft.client.network.OtherClientPlayerEntity(client.world,
                            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "SmokeVictim"));
                    victim.setId(27634);
                    client.player.setYaw(0); client.player.setPitch(-12);
                    victim.refreshPositionAndAngles(client.player.getX(), client.player.getY(), client.player.getZ() + 5, 0, 0);
                    client.world.addEntity(victim);
                    LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.KillFX.class).setEnabled(true);
                    LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.HitFX.class).setEnabled(true);
                }
            } else if (travelTicks > 100) throw new IllegalStateException("Emote prop never submitted: " + SMOKE_PROPS[emoteIndex]);
        } else if (stage == 40) {
            var kill = LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.KillFX.class);
            var hit = LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.HitFX.class);
            if (!kill.isRuntimeActive() || !hit.isRuntimeActive()) return;
            if (travelTicks == 0) {
                kill.clear();
                victim.setHealth(20);
                ((com.blacklist.module.setting.ModeSetting) kill.styleSetting()).setValue(FINISHERS[effectIndex]);
                finisherDrawn = false;
                paperDrawn = false;
                var damage = new net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket(victim,
                        client.world.getDamageSources().playerAttack(client.player));
                if (damage.createDamageSource(client.world).getAttacker() != client.player)
                    throw new IllegalStateException("Damage packet did not resolve local attacker");
                kill.onDamage(damage);
                kill.onEntityEvent(new net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket(victim, (byte)3));
                if (!kill.hasFinishers()) throw new IllegalStateException("No finisher created: " + FINISHERS[effectIndex]);
                victim.setHealth(0);
                if (effectIndex < HIT_PRESETS.length) {
                    ((com.blacklist.module.setting.ModeSetting) hit.presetSetting()).setValue(HIT_PRESETS[effectIndex]);
                    com.blacklist.render.VisualRuntime.PARTICLES.clear(1);
                    hit.emit(victim);
                    if (com.blacklist.render.VisualRuntime.PARTICLES.count(1) == 0)
                        throw new IllegalStateException("HitFX emitted no particles: " + HIT_PRESETS[effectIndex]);
                    BlacklistLog.info("Smoke", "HitFX preset {} emitted", HIT_PRESETS[effectIndex]);
                }
            }
            ++travelTicks;
            if (FINISHERS[effectIndex].equals("BL") && travelTicks == 37) screenshotPending = "world-kill-bl.png";
            // Photograph paper after it has had time to spread, without an unrelated
            // finisher obscuring it. Submission is still asserted independently.
            if (effectIndex == 5 && finisherDrawn && travelTicks >= 4) kill.clear();
            if (effectIndex == 5 && paperDrawn && travelTicks == 10) screenshotPending = "world-hit-bl.png";
            if (FINISHERS[effectIndex].equals("Soul Extraction") && travelTicks == 35) screenshotPending = "world-kill-soul.png";
            if (FINISHERS[effectIndex].equals("Portal Hand") && travelTicks == 35) screenshotPending = "world-kill-portal.png";
            int minimumTicks = FINISHERS[effectIndex].equals("BL") || FINISHERS[effectIndex].equals("Soul Extraction") || FINISHERS[effectIndex].equals("Portal Hand") ? 45 : (effectIndex == 5 ? 16 : 8);
            if (travelTicks >= minimumTicks && finisherDrawn && (effectIndex != 5 || paperDrawn)) {
                BlacklistLog.info("Smoke", "KillFX style {} submitted", FINISHERS[effectIndex]);
                travelTicks = 0;
                if (++effectIndex == FINISHERS.length) {
                    kill.clear(); hit.setEnabled(false); victim.discard();
                    BlacklistLog.info("Smoke", "KillFX and HitFX styles passed");
                    ((com.blacklist.module.setting.ModeSetting) kill.styleSetting()).setValue("BL");
                    var fake = LoaderWorkspace.get().getModule(com.blacklist.module.modules.player.FakePlayer.class);
                    ((com.blacklist.module.setting.ModeSetting)fake.getSettings().stream().filter(s -> s.getName().equals("Off Hand")).findFirst().orElseThrow()).setValue("minecraft:air");
                    fake.setEnabled(true);
                    stage = 41; travelTicks = 0;
                }
            } else if (travelTicks > 100) throw new IllegalStateException("Finisher or paper never rendered: " + FINISHERS[effectIndex]);
        } else if (stage == 41) {
            var fake = LoaderWorkspace.get().getModule(com.blacklist.module.modules.player.FakePlayer.class);
            var kill = LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.KillFX.class);
            var target = client.world.getEntityById(-2000000000);
            if (fake.isRuntimeActive() && target instanceof net.minecraft.entity.LivingEntity living) {
                for (int i = 0; i < 100 && !kill.hasFinishers(); i++) fake.onAttack(living);
                if (!kill.hasFinishers()) throw new IllegalStateException("Fake Player defeat did not create KillFX");
                BlacklistLog.info("Smoke", "Fake Player defeat triggered KillFX");
                fake.setEnabled(false); kill.setEnabled(false);
                var knives = LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.SwordModels.class);
                knives.model.setValue("Butterfly");
                knives.finish.setValue("Emerald");
                knives.setEnabled(true);
                client.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
                client.player.getInventory().setSelectedStack(new net.minecraft.item.ItemStack(net.minecraft.item.Items.DIAMOND_SWORD));
                stage = 50; travelTicks = 0; emeraldDrawn = false;
            } else if (++travelTicks > 100) throw new IllegalStateException("Fake Player failed to spawn");
        } else if (stage == 50) {
            if (++travelTicks == 35 && emeraldDrawn) screenshotPending = "world-knife-emerald.png";
            if (travelTicks >= 45 && emeraldDrawn) {
                BlacklistLog.info("Smoke", "Textured emerald knife geometry submitted");
                stage = 51; travelTicks = 0; knifePreviewDrawn = false;
                client.setScreen(com.blacklist.gui.ClickGui.smokeSwordModels(LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.SwordModels.class)));
            } else if (travelTicks > 120) throw new IllegalStateException("Emerald knife not rendered");
        } else if (stage == 51) {
            if (travelTicks == 15 && client.currentScreen instanceof com.blacklist.gui.ClickGui gui) gui.smokeKnifePreviewInteraction();
            if (++travelTicks == 30) screenshotPending = "world-knife-preview.png";
            if (travelTicks >= 40 && knifePreviewDrawn) {
                BlacklistLog.info("Smoke", "Knife preview geometry submitted");
                client.setScreen(null);
                var knives = LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.SwordModels.class);
                knives.model.setValue("M9 Bayonet");
                knives.finish.setValue("Original");
                stage = 52; travelTicks = 0;
            } else if (travelTicks > 120) throw new IllegalStateException("Knife preview did not render");
        } else if (stage == 52) {
            ++travelTicks;
            if (travelTicks == 45 && m9IdleDrawn) screenshotPending = "world-knife-m9.png";
            if (travelTicks >= 55 && m9EquipDrawn && m9IdleDrawn &&
                    LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.SwordModels.class).startInspect(net.minecraft.util.Hand.MAIN_HAND)) {
                BlacklistLog.info("Smoke", "M9 equip and idle submitted; inspect started");
                stage = 53; travelTicks = 0;
            } else if (travelTicks > 150) throw new IllegalStateException("M9 equip/idle/inspect failed to start");
        } else if (stage == 53) {
            if (++travelTicks == 15 && m9InspectDrawn) screenshotPending = "world-knife-m9-inspect.png";
            if (travelTicks >= 25 && m9InspectDrawn) {
                BlacklistLog.info("Smoke", "M9 inspect animation submitted");
                stage = 54; travelTicks = 0; knifePreviewDrawn = false;
                client.setScreen(com.blacklist.gui.ClickGui.smokeSwordModels(LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.SwordModels.class)));
            } else if (travelTicks > 100) throw new IllegalStateException("M9 inspect did not render");
        } else if (stage == 54) {
            if (++travelTicks == 30) screenshotPending = "world-knife-m9-preview.png";
            if (travelTicks >= 40 && knifePreviewDrawn) {
                BlacklistLog.info("Smoke", "M9 preview geometry submitted");
                var maceBot = LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.MacePvPBot.class);
                if (maceBot == null) throw new IllegalStateException("Mace PvP Bot was not registered");
                var maceStyle = (com.blacklist.module.setting.ModeSetting) maceBot.getSettings().stream()
                        .filter(s -> s.getName().equals("Style")).findFirst().orElseThrow();
                if (!maceStyle.getVisibleModes().equals(java.util.List.of("Wind Burst", "Firework"))) {
                    throw new IllegalStateException("Mace PvP Bot styles are incomplete");
                }
                BlacklistLog.info("Smoke", "Mace PvP Bot registered with Wind Burst and Firework styles");
                var smpBot = LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.SmpBot.class);
                if (smpBot == null) throw new IllegalStateException("SMP Bot was not registered");
                var smpMode = (com.blacklist.module.setting.ModeSetting) smpBot.getSettings().stream()
                        .filter(s -> s.getName().equals("Mode")).findFirst().orElseThrow();
                if (!smpMode.getVisibleModes().equals(java.util.List.of("Unbeatable", "Aggressive", "Passive", "Combo"))) {
                    throw new IllegalStateException("SMP Bot modes are incomplete");
                }
                long smpOptions = smpBot.getSettings().stream()
                        .filter(s -> s instanceof com.blacklist.module.setting.BooleanSetting).count();
                if (smpOptions != 15) throw new IllegalStateException("SMP Bot options are incomplete");
                BlacklistLog.info("Smoke", "SMP Bot registered with Noble modes and 15 combat options");
                com.blacklist.gui.MenuServices.preferences().clickGuiLayout = "Liquid Glass";
                var glassGui = new com.blacklist.gui.ClickGui();
                client.setScreen(glassGui);
                stage = 55; travelTicks = 0;
            } else if (travelTicks > 120) throw new IllegalStateException("M9 preview did not render");
        } else if (stage == 55) {
            if (travelTicks == 10 && client.currentScreen instanceof com.blacklist.gui.ClickGui gui) {
                gui.smokeModernModuleInput();
                gui.smokeMaceBotSettings();
                gui.smokeModernShowcase();
            }
            if (++travelTicks == 20) screenshotPending = "world-gui-glass.png";
            if (travelTicks >= 28) {
                BlacklistLog.info("Smoke", "Liquid Glass GUI layout rendered and showcase rotated");
                com.blacklist.gui.MenuServices.preferences().clickGuiLayout = "Category Panels";
                var panelsGui = new com.blacklist.gui.ClickGui();
                client.setScreen(panelsGui);
                panelsGui.smokeExpandInline(LoaderWorkspace.get().getModule(com.blacklist.module.modules.combat.AimAssist.class));
                stage = 56; travelTicks = 0;
            }
        } else if (stage == 56) {
            if (++travelTicks == 20) screenshotPending = "world-gui-panels.png";
            if (travelTicks >= 28) {
                BlacklistLog.info("Smoke", "Category Panels GUI layout rendered with inline module settings");
                com.blacklist.gui.MenuServices.preferences().clickGuiLayout = "Panel Menu";
                var cillopsGui = new com.blacklist.gui.ClickGui();
                client.setScreen(cillopsGui);
                cillopsGui.smokeExpandInline(LoaderWorkspace.get().getModule(com.blacklist.module.modules.combat.AimAssist.class));
                stage = 58; travelTicks = 0;
            }
        } else if (stage == 58) {
            if (++travelTicks == 20) screenshotPending = "world-gui-cillops.png";
            if (travelTicks >= 28) {
                if (!(client.currentScreen instanceof com.blacklist.gui.ClickGui gui))
                    throw new IllegalStateException("Panel Menu disappeared");
                gui.smokePanelSettingsButton();
                gui.smokePanelColumnsPersist();
                BlacklistLog.info("Smoke", "Panel Menu rendered with inline module settings");
                com.blacklist.gui.MenuServices.preferences().clickGuiLayout = "Classic Menu";
                client.setScreen(null);
                stage = 57; travelTicks = 0;
            }
        } else if (stage == 57) {
            var maceBot = LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.MacePvPBot.class);
            var swordBot = LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.SwordPvPBot.class);
            if (travelTicks == 0) {
                swordBot.setEnabled(true);
                maceBot.setEnabled(true);
                if (!maceBot.isRuntimeActive() || swordBot.isEnabled()) {
                    throw new IllegalStateException("Mace PvP Bot did not claim the one-bot engine");
                }
                BlacklistLog.info("Smoke", "Mace PvP Bot enabled and excluded the Sword PvP Bot");
            }
            if (++travelTicks >= 10) {
                maceBot.setEnabled(false);
                if (maceBot.isEnabled() || maceBot.isRuntimeActive()) {
                    throw new IllegalStateException("Mace PvP Bot did not release its engine");
                }
                BlacklistLog.info("Smoke", "Mace PvP Bot lifecycle passed");
                botSmokeModules = new com.blacklist.module.modules.bot.NobleBotModule[]{
                    LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.SmpBot.class),
                    LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.UhcBot.class),
                    LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.SwordPvPBot.class),
                    LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.CrystalPvPBot.class)
                };
                botSmokeIndex = 0;
                travelTicks = 0;
                stage = 59;
            }
        } else if (stage == 59) {
            var bot = botSmokeModules[botSmokeIndex];
            if (bot == null) throw new IllegalStateException("A requested bot was not registered");
            if (travelTicks == 0) {
                bot.setEnabled(true);
                if (!bot.isRuntimeActive()) throw new IllegalStateException(bot.getName() + " failed to enable");
            }
            if (++travelTicks >= 10) {
                if (!bot.isRuntimeActive()) throw new IllegalStateException(bot.getName() + " failed during idle ticks");
                bot.setEnabled(false);
                if (bot.isEnabled() || bot.isRuntimeActive()) throw new IllegalStateException(bot.getName() + " failed to disable");
                BlacklistLog.info("Smoke", "Bot idle lifecycle passed: {}", bot.getName());
                travelTicks = 0;
                if (++botSmokeIndex == botSmokeModules.length) {
                    stage = 60;
                    characterSmokeIndex = 0;
                    client.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT);
                }
            }
        } else if (stage == 60) {
            var character = LoaderWorkspace.get().getModule(com.blacklist.module.modules.render.PlayerModel.class);
            var setting = (com.blacklist.module.setting.ModeSetting) character.getSettings().stream()
                    .filter(s -> s.getName().equals("Character")).findFirst().orElseThrow();
            String label = CHARACTER_SMOKE[characterSmokeIndex];
            if (travelTicks == 0) {
                characterDrawn = false;
                setting.setValue(label);
                if (!character.isEnabled()) character.setEnabled(true);
            }
            ++travelTicks;
            // Models finish loading at different speeds (SpongeBob parses ~30k triangles),
            // so capture as soon as the current model has actually drawn. Capturing on a
            // fixed tick silently skipped the screenshot whenever loading ran late.
            boolean wantedShot = characterSmokeIndex == 0 || label.equals("SpongeBob");
            if (wantedShot && characterDrawn && travelTicks >= 8 && travelTicks < 12) {
                screenshotPending = characterSmokeIndex == 0 ? "world-character-batman.png"
                        : "world-character-spongebob.png";
            }
            if (travelTicks >= 12 && characterDrawn) {
                BlacklistLog.info("Smoke", "Character model rendered: {}", label);
                travelTicks = 0;
                if (++characterSmokeIndex == CHARACTER_SMOKE.length) {
                    character.setEnabled(false);
                    client.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
                    stage = 61;
                    travelTicks = 0;
                }
            } else if (travelTicks > 100) throw new IllegalStateException("Character model did not render: " + label);
        } else if (stage == 61) {
            var fake = LoaderWorkspace.get().getModule(com.blacklist.module.modules.player.FakePlayer.class);
            var bot = LoaderWorkspace.get().getModule(com.blacklist.module.modules.bot.SwordPvPBot.class);
            if (travelTicks == 0) fake.setEnabled(true);
            var entity = client.world.getEntityById(-2000000000);
            if (travelTicks == 1 && entity instanceof net.minecraft.entity.player.PlayerEntity target) {
                target.setPosition(client.player.getX() + 3.0, client.player.getY(), client.player.getZ());
                bot.setEnabled(true);
            }
            ++travelTicks;
            if (travelTicks >= 10 && entity instanceof net.minecraft.entity.player.PlayerEntity target
                    && bot.isRuntimeActive() && bot.targets(target)) {
                if (!client.options.leftKey.isPressed() && !client.options.rightKey.isPressed())
                    throw new IllegalStateException("Sword bot acquired target but did not strafe");
                bot.setEnabled(false);
                if (client.options.leftKey.isPressed() || client.options.rightKey.isPressed())
                    throw new IllegalStateException("Sword bot left strafe pressed after disable");
                fake.setEnabled(false);
                BlacklistLog.info("Smoke", "Sword bot acquired training dummy, strafed and released inputs");
                stage = 62;
                travelTicks = 0;
            } else if (travelTicks > 100) throw new IllegalStateException("Sword bot did not acquire training dummy");
        } else if (stage == 62) {
            var scanner = LoaderWorkspace.get().getModule(com.blacklist.module.modules.finding.ChunkFinderV2.class);
            if (travelTicks == 0) {
                smokeHivePos = client.player.getBlockPos().add(2, 1, 2);
                smokeHiveOriginal = client.world.getBlockState(smokeHivePos);
                var fullHive = net.minecraft.block.Blocks.BEEHIVE.getDefaultState()
                        .with(net.minecraft.state.property.Properties.HONEY_LEVEL, 5);
                client.world.setBlockState(smokeHivePos, fullHive, 3);
                smokeHiveFound = false;
                scanner.setEnabled(true);
            }
            ++travelTicks;
            if (travelTicks % 100 == 0) {
                BlacklistLog.info("Smoke", "hive probe tick {} status={} found={}", travelTicks, scanner.getStatus(), smokeHiveFound);
            }
            if (!smokeHiveFound && !scanner.getStatus().equals("0 zones")) {
                smokeHiveFound = true;
                client.world.setBlockState(smokeHivePos, smokeHiveOriginal, 3);
            } else if (smokeHiveFound && scanner.getStatus().equals("0 zones")) {
                scanner.setEnabled(false);
                BlacklistLog.info("Smoke", "Chunk Finder V2 detected and removed a full-hive marker");
                stage = 99;
                client.scheduleStop();
            } else if (travelTicks > 800) throw new IllegalStateException("Chunk Finder V2 failed full-hive smoke: " + scanner.getStatus());
        }
    }
}
