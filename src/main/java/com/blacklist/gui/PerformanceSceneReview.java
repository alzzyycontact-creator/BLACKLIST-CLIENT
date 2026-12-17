package com.blacklist.gui;

import com.blacklist.module.modules.player.Performance;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.vamp.ExpandedVisuals;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

/** Opt-in fixed-scene observations, not a before/after hardware benchmark. */
public final class PerformanceSceneReview {
    private static final String[] PROFILES = {"Baseline", "Light", "Balanced", "Cinematic"};
    private static final List<String> results = new ArrayList<>();
    private static int phase;
    private static long phaseStart;
    private static boolean measuring;
    private static String screenshot;
    private PerformanceSceneReview() {}
    public static boolean measuring() { return measuring; }
    static String takeScreenshot() { String s = screenshot; screenshot = null; return s; }

    static boolean tick(MinecraftClient mc, Performance performance) {
        if (!QualityReview.enabled()) throw new IllegalStateException("Review only");
        if (phaseStart == 0) {
            mc.setScreen(null);
            mc.options.hudHidden = true;
            mc.player.setYaw(0); mc.player.setPitch(0);
            ExpandedVisuals.reviewPerformanceScene(phase != 0);
            if (phase == 0) performance.disable();
            else { performance.enable(); performance.visualProfile.setValue(PROFILES[phase]); }
            phaseStart = System.nanoTime();
        }
        double age = (System.nanoTime() - phaseStart) / 1e9;
        if (age < 3) return false; // warm pipelines/chunks, allow pending screenshots to finish
        if (!measuring) { RenderProfiler.frames.reset(); measuring = true; }
        if (age < 9) return false;
        var snapshot = RenderProfiler.frames.snapshot();
        if (snapshot.frames() < 1) throw new IllegalStateException("No frame samples for " + PROFILES[phase]);
        String result = PROFILES[phase] + ": " + snapshot.label();
        results.add(result);
        BlacklistLog.info("PerformanceReview", "OBSERVATION {} (llvmpipe, fixed camera, no continuous capture)", result);
        measuring = false;
        screenshot = "review-perf-" + PROFILES[phase].toLowerCase(java.util.Locale.ROOT) + ".png";
        if (++phase < PROFILES.length) { phaseStart = 0; return false; }
        ExpandedVisuals.reviewPerformanceScene(false);
        mc.options.hudHidden = false;
        try {
            Files.writeString(mc.runDirectory.toPath().resolve("performance-scenes.txt"),
                    "Linux software rendering; same scene/camera, three procedural effects (Grid radius 24, Constellation radius 40/amount 20, Mist).\n"
                    + "Baseline = effects disabled; profiles = effects enabled. NOT old-build/new-build comparison.\n"
                    + "Frame intervals include CPU/GPU waits and FPS cap; 3s warmup + 6s sampling per scene.\n"
                    + "Continuous review recording disabled during sampling, one screenshot afterwards.\n"
                    + String.join("\n", results) + "\n");
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
        BlacklistLog.info("PerformanceReview", "PASS: four real render scenes sampled without continuous screenshot recording");
        return true;
    }
}
