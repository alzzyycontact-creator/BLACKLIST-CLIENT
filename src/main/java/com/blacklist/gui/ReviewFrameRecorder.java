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
    private static long last, first;
    private static int frame;
    private static Path directory;
    private ReviewFrameRecorder() { }

    public static void mark(String kind,String source,String style) {
        if(!KillFxReview.enabled())return;
        var event=new com.google.gson.JsonObject();event.addProperty("kind",kind);event.addProperty("source",source);event.addProperty("style",style);
        event.addProperty("seconds",first==0?0:(System.nanoTime()-first)/1e9);
        try {
            Path path=MinecraftClient.getInstance().runDirectory.toPath().resolve("killfx-chapters.jsonl");Files.createDirectories(path.getParent());
            Files.writeString(path,event+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        }catch(IOException e){throw new IllegalStateException(e);}
    }
    public static void capture() {
        if (!Boolean.getBoolean("blacklist.smoke.review") || PerformanceSceneReview.measuring() || FindingStreamProofReview.measuring()) return;
        long now = System.nanoTime();
        long interval = KillFxReview.enabled() || Boolean.getBoolean("blacklist.smoke.tour") ? 50_000_000L : 100_000_000L;
        if (last != 0 && now - last < interval) return;
        if(first==0)first=now;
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
