package com.blacklist.gui;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.Diagnostics;
import com.blacklist.basefinding.WorldGfx;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.finding.BaseFinder;
import com.blacklist.module.modules.finding.BlockEsp;
import com.blacklist.module.modules.finding.SusChunkFinder;
import com.blacklist.module.modules.finding.CaveAnalyzer;
import com.blacklist.module.modules.player.StreamProof;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.nio.file.Files;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

/** Disposable local-world regression. Pixel checks run outside Minecraft in CI.
 * This verifies the GL routing and X11 overlay, NOT OBS or Windows exclusion. */
final class FindingStreamProofReview {
    private static int stage;
    private static long began;
    private static String screenshot;
    private static List<Module> scanners;
    private static StreamProof proof;
    private static Probe probe;
    private static Process compositor;
    private FindingStreamProofReview() {}
    static String takeScreenshot() { String value = screenshot; screenshot = null; return value; }
    static boolean measuring() { return began != 0 && stage <= 1; }
    private static void next() { stage++; began = System.nanoTime(); }
    private static void require(boolean value, String message) { if (!value) throw new IllegalStateException(message); }
    private static void number(Module module, String name, double value) {
        for (var setting : module.getSettings()) if (setting.getName().equals(name) && setting instanceof NumberSetting n) n.setValue(value);
    }
    private static void report(MinecraftClient mc, String name) {
        try { Files.writeString(mc.runDirectory.toPath().resolve(name), Diagnostics.snapshot(true)); }
        catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }
    static boolean tick(MinecraftClient mc) {
        if (!QualityReview.enabled()) throw new IllegalStateException("Review only");
        if (began == 0) {
            for (var module : MenuServices.getModules()) if (module.isEnabled()) module.disable();
            mc.setScreen(null);
            mc.options.getViewDistance().setValue(2);
            mc.player.setYaw(0); mc.player.setPitch(0);
            var loader = LoaderWorkspace.get();
            scanners = List.of(loader.getModule(BaseFinder.class), loader.getModule(BlockEsp.class),
                    loader.getModule(SusChunkFinder.class), loader.getModule(CaveAnalyzer.class));
            proof = loader.getModule(StreamProof.class);
            // The game launcher may provision a second display. Start the review
            // compositor in the game's environment, not the outer shell's display.
            try {
                var process = new ProcessBuilder("picom", "--backend", "xrender", "--log-level=info");
                process.environment().put("DISPLAY", System.getenv("DISPLAY"));
                compositor = process.redirectErrorStream(true)
                        .redirectOutput(mc.runDirectory.toPath().toAbsolutePath().getParent().resolve("package-compositor.log").toFile()).start();
                BlacklistLog.info("FindingReview", "Started review compositor on game display {}", System.getenv("DISPLAY"));
            } catch (java.io.IOException error) { throw new IllegalStateException("Cannot start review compositor", error); }
            number(scanners.get(0), "Rescan", 1);
            number(scanners.get(0), "Max Y", 320);
            number(scanners.get(1), "Radius", 1);
            // Client-only synthetic fixtures in an already loaded chunk. No server packets.
            int x = (mc.player.getChunkPos().x - 1) * 16 + 8;
            int z = (mc.player.getChunkPos().z - 1) * 16 + 8;
            for (int i = 0; i < 6; i++) {
                mc.world.setBlockState(new BlockPos(x + i, 80, z), Blocks.OAK_PLANKS.getDefaultState(), 3);
                mc.world.setBlockState(new BlockPos(x + i, 81, z), Blocks.CHEST.getDefaultState(), 3);
            }
            mc.world.setBlockState(new BlockPos(x, 30, z + 2), Blocks.LAVA.getDefaultState(), 3);
            mc.world.setBlockState(new BlockPos(x + 2, 30, z + 2), Blocks.GRAVEL.getDefaultState(), 3);
            Diagnostics.start("finding-disabled-baseline");
            began = System.nanoTime();
        }
        double age = (System.nanoTime() - began) / 1e9;
        switch (stage) {
            case 0 -> {
                if (age < 6) return false;
                report(mc, "finding-baseline.json");
                scanners.forEach(Module::enable);
                Diagnostics.start("four-finding-scanners-client-fixtures");
                next();
            }
            case 1 -> {
                if (age < 20) return false;
                for (var module : scanners) require(module.isRuntimeActive(), "Scanner disabled unexpectedly: " + module.getName());
                require(Integer.parseInt(scanners.get(1).getStatus().split(" ")[0]) > 0, "BlockESP did not discover fixture");
                require(!scanners.get(0).getStatus().startsWith("0 "), "Base Finder did not discover storage fixture");
                require(((CaveAnalyzer) scanners.get(3)).surfaceMarkers() >= 2, "Cave surface scan did not find lava/gravel fixtures");
                BlacklistLog.info("FindingReview", "Cave surface fixture markers: {}", ((CaveAnalyzer) scanners.get(3)).surfaceMarkers());
                BlacklistLog.info("FindingReview", "PASS: four scanners remain active; fixtures found: {} / {}", scanners.get(0).getStatus(), scanners.get(1).getStatus());
                report(mc, "finding-enabled.json");
                scanners.forEach(Module::disable);
                probe = new Probe(); probe.enable();
                next();
            }
            case 2 -> {
                if (age < 2) return false;
                screenshot = "review-streamproof-visible.png";
                next();
            }
            case 3 -> {
                if (age < 2) return false;
                proof.enable(); next();
            }
            case 4 -> {
                if (age < 5) return false;
                require(StreamProofRuntime.active() && StreamProofRuntime.hidingWorldEffects(), "StreamProof X11 overlay did not activate: " + proof.getStatus());
                require(StreamProofRuntime.presentedSequence() > 0, "Native overlay never presented a frame");
                BlacklistLog.info("FindingReview", "Native overlay presented frame {}", StreamProofRuntime.presentedSequence());
                StreamProofRuntime.requestDump("finding-hidden");
                screenshot = "review-streamproof-hidden.png";
                next();
            }
            case 5 -> {
                if (age < 3) return false;
                proof.mode.setValue("Keep Visuals"); next();
            }
            case 6 -> {
                if (age < 3) return false;
                require(StreamProofRuntime.active() && !StreamProofRuntime.hidingWorldEffects(), "Keep Visuals routing failed");
                StreamProofRuntime.requestDump("finding-keep");
                screenshot = "review-streamproof-keep.png";
                next();
            }
            case 7 -> {
                if (age < 3) return false;
                proof.disable(); next();
            }
            case 8 -> {
                if (age < 2) return false;
                require(!StreamProofRuntime.active() && !StreamProofRuntime.hidingWorldEffects(), "StreamProof did not shut down");
                screenshot = "review-streamproof-restored.png";
                next();
            }
            case 9 -> {
                if (age < 2) return false;
                probe.disable();
                if (compositor != null) compositor.destroy();
                BlacklistLog.info("FindingReview", "PASS: X11 overlay Hide Everything, Keep Visuals, and disable lifecycle; external pixel validation required");
                return true;
            }
        }
        return false;
    }
    private static final class Probe extends BaseModule {
        Probe() { super("Review privacy probe", "Opt-in regression marker", Category.RENDER); }
        @Override public void onWorld() {
            var camera = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
            WorldGfx.box(camera.x - .5, camera.y - .5, camera.z + 3,
                    camera.x + .5, camera.y + .5, camera.z + 4,
                    0xFFFF00FF, 0xFFFF00FF, 2, false);
        }
    }
}
