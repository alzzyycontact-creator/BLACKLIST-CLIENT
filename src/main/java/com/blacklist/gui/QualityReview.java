package com.blacklist.gui;

import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.mixin.CreateWorldSmokeAccessor;
import com.blacklist.module.modules.player.FakePlayer;
import com.blacklist.module.modules.player.Performance;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.TargetHUD;
import com.blacklist.render.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.entity.LivingEntity;

/** Explicit opt-in regression run in a disposable local world; never contacts a server. */
public final class QualityReview {
    private static int stage, ticks;
    private static long start;
    private static String screenshot;
    private static FakePlayer dummy;
    private static Performance performance;
    private QualityReview() {}
    public static boolean enabled() { return Boolean.getBoolean("blacklist.smoke.qualityReview"); }
    public static String takeScreenshot() { String result = screenshot; screenshot = null; return result; }
    private static void require(boolean condition, String message) { if (!condition) throw new IllegalStateException(message); }
    private static void inspector(MinecraftClient mc, String name) {
        mc.setScreen(ClickGui.reviewScene("Eclipse Menu", ModuleCategory.PLAYER, "", name, false, false));
    }
    public static void tick(MinecraftClient mc) {
        if (!enabled() || stage == 99) return;
        if (start == 0) start = System.nanoTime();
        if (System.nanoTime() - start > 240_000_000_000L) throw new IllegalStateException("Quality review timeout: " + stage);
        ++ticks;
        switch (stage) {
            case 0 -> { if (ticks > 22) { CreateWorldScreen.showTestWorld(mc, () -> {}); stage = 1; ticks = 0; } }
            case 1 -> { if (mc.currentScreen instanceof CreateWorldScreen screen) { ((CreateWorldSmokeAccessor)screen).blacklist$createSmokeWorld(); stage = 2; ticks = 0; } }
            case 2 -> {
                if (mc.player == null || mc.world == null) return;
                mc.setScreen(null);
                if (ticks < 60) return;
                for (var module : MenuServices.getModules()) if (module.isEnabled()) module.disable();
                mc.options.hudHidden = false;
                mc.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
                mc.getToastManager().clear();
                dummy = LoaderWorkspace.get().getModule(FakePlayer.class);
                performance = LoaderWorkspace.get().getModule(Performance.class);
                mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.ATTACK_DAMAGE).setBaseValue(100);
                dummy.trainingPreset(true);
                mc.interactionManager.attackEntity(mc.player, dummy.trainingEntity());
                require(!dummy.dead() && ((LivingEntity)dummy.trainingEntity()).getAbsorptionAmount() > 0, "Totem preset failed: hp=" + ((LivingEntity)dummy.trainingEntity()).getHealth() + " absorption=" + ((LivingEntity)dummy.trainingEntity()).getAbsorptionAmount() + " dead=" + dummy.dead() + " status=" + dummy.getStatus());
                require(dummy.getStatus().contains("Alive"), "Missing live status");
                inspector(mc, "Fake Player"); stage = 3; ticks = 0;
            }
            case 3 -> {
                if (ticks == 20) screenshot = "review-quality-fake-alive.png";
                if (ticks < 40) return;
                dummy.trainingPreset(false);
                mc.interactionManager.attackEntity(mc.player, dummy.trainingEntity());
                require(dummy.dead() && dummy.getStatus().contains("respawn in"), "Kill preset / countdown failed");
                stage = 4; ticks = 0;
            }
            case 4 -> {
                if (ticks == 20) screenshot = "review-quality-fake-dead.png";
                if (ticks < 190) return;
                require(!dummy.dead(), "Preset auto respawn failed");
                var old = dummy.trainingEntity(); dummy.respawn();
                require(old != dummy.trainingEntity() && !dummy.dead(), "Respawn action failed");
                BlacklistLog.info("QualityReview", "PASS: totem preset, mortal preset, live/dead status, countdown and respawn");
                performance.enable();
                var bloom = PostEffects.bloom; var blur = PostEffects.blur;
                performance.visualProfile.setValue("Light"); require(Performance.effectsCap() == PostEffects.Quality.Low, "Light ceiling");
                performance.visualProfile.setValue("Balanced"); require(Performance.effectsCap() == PostEffects.Quality.Medium, "Balanced ceiling");
                performance.visualProfile.setValue("Cinematic"); require(Performance.effectsCap() == null, "Cinematic ceiling");
                performance.disable(); require(Performance.effectsCap() == null, "Disabled profile still caps");
                require(PostEffects.bloom == bloom && PostEffects.blur == blur, "Profile overwrote preferences");
                performance.visualProfile.setValue("Light"); performance.enable();
                RenderProfiler.frames.reset(); inspector(mc, "Performance"); stage = 5; ticks = 0;
            }
            case 5 -> {
                if (ticks == 30) screenshot = "review-quality-performance.png";
                if (ticks < 50) return;
                require(RenderProfiler.frames.snapshot().frames() > 0, "No real frame intervals");
                BlacklistLog.info("QualityReview", "PASS: profile ceilings, preference restoration and real frame intervals: {}", performance.measurementStatus());
                mc.setScreen(null);
                LoaderWorkspace.get().getModule(HudModule.class).enable();
                LoaderWorkspace.get().getModule(TargetHUD.class).enable();
                ((LivingEntity)dummy.trainingEntity()).setHealth(14);
                ((LivingEntity)dummy.trainingEntity()).setAbsorptionAmount(6);
                stage = 6; ticks = 0;
            }
            case 6 -> {
                VisualRuntime.attack((LivingEntity)dummy.trainingEntity());
                if (ticks == 20) screenshot = "review-quality-target.png";
                if (ticks < 40) return;
                ((LivingEntity)dummy.trainingEntity()).setHealth(2);
                ((LivingEntity)dummy.trainingEntity()).setAbsorptionAmount(0);
                stage = 7; ticks = 0;
            }
            case 7 -> {
                VisualRuntime.attack((LivingEntity)dummy.trainingEntity());
                if (ticks == 20) screenshot = "review-quality-target-low.png";
                if (ticks < 40) return;
                java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
                VisualRuntime.stage("QualityReview intentional failure", () -> { calls.incrementAndGet(); throw new IllegalStateException("Intentional isolated regression probe"); });
                VisualRuntime.stage("QualityReview intentional failure", calls::incrementAndGet);
                require(calls.get() == 1 && VisualRuntime.quarantined("QualityReview intentional failure"), "Failure was not isolated");
                stage = 8; ticks = 0;
            }
            case 8 -> {
                if (ticks == 15) screenshot = "review-quality-warning.png";
                if (ticks < 40) return;
                BlacklistLog.info("QualityReview", "PASS: failure quarantined once; HUD and warning screenshots captured. Crowd/server behavior not verified.");
                stage = 99; mc.scheduleStop();
            }
        }
    }
}
