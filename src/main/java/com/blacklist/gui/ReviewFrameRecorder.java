package com.blacklist.gui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;

/** Opt-in review evidence only. Samples the real post-GuiRenderer framebuffer,
 * including startup, rather than X11's blank software-GL front buffer. The
 * timestamp ledger preserves wall-clock durations when the CI renderer is slow.
 */
public final class ReviewFrameRecorder {
    private static long last;
    private static int frame;
    private static Path directory;
    private ReviewFrameRecorder() { }

    public static void capture() {
        if (!Boolean.getBoolean("blacklist.smoke.review")) return;
        long now = System.nanoTime();
        if (last != 0 && now - last < 100_000_000L) return;
        var client = MinecraftClient.getInstance();
        try {
            if (directory == null) {
                directory = client.runDirectory.toPath().resolve("screenshots/review-frames");
                Files.createDirectories(directory);
            }
            String name = String.format(java.util.Locale.ROOT, "frame-%06d.png", frame++);
            ScreenshotRecorder.saveScreenshot(client.runDirectory, "review-frames/" + name,
                    client.getFramebuffer(), 1, text -> {});
            Files.writeString(directory.resolve("timestamps.tsv"), now + "\t" + name + "\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            last = now;
        } catch (IOException error) {
            throw new IllegalStateException("Could not record actual review framebuffer", error);
        }
    }
}
