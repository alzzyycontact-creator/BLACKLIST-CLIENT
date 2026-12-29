package com.blacklist.gui;

import com.blacklist.module.modules.render.MenuWallpaper;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistGuiTheme;
import com.blacklist.render.BlacklistLog;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;

/** Opt-in live regression, never invoked during an ordinary client session.
 * Runs only in a disposable run directory. Captures the real post-GUI framebuffer.
 */
public final class ClientAppearanceReview {
    private static final String[] SCENES = {"standard", "png-fill", "jpeg-fit", "jpeg-stretch", "png-dim",
            "corrupt-keeps-last", "none", "reload", "disabled", "blacklist-violet", "category", "search",
            "toggle-off", "toggle-on", "module-settings", "midnight", "jade", "ember", "light", "settings", "settings-theme-input", "all-menus", "main-menu-only-gate", "back-to-main"};
    private static MainMenu menu;
    private static MenuWallpaper wallpaper;
    private static int scene = -1, frame;
    private static long begun, changed, lastCapture;
    private static boolean entered, captured, playerDragged;
    private static Path frames;
    private ClientAppearanceReview() { }
    public static boolean enabled() { return Boolean.getBoolean("blacklist.review.appearance"); }

    public static void tick(MinecraftClient client) {
        if (!enabled()) return;
        try {
            if (scene < 0) {
                if (!(client.currentScreen instanceof MainMenu main)) return;
                menu = main;
                begun = System.nanoTime();
                wallpaper = MenuWallpaper.getInstance();
                if (wallpaper == null) throw new IllegalStateException("Custom Background not registered");
                var prefs = MenuServices.preferences();
                prefs.motion = false; prefs.softParticles = false; prefs.clickGuiScale = 1.0;
                prefs.clickGuiBackdrop = "None";
                prepareImages(client.runDirectory.toPath().resolve(MenuWallpaper.FOLDER));
                wallpaper.refreshLibrary();
                scene = 0; changed = System.nanoTime();
            }
            if (System.nanoTime() - begun > 240_000_000_000L) throw new IllegalStateException("Appearance review timed out at " + scene);
            if (scene == SCENES.length) {
                if (System.nanoTime() - changed > 3_000_000_000L) {
                    BlacklistLog.info("AppearanceReview", "PASS: all live wallpaper and single-GUI scenes completed");
                    client.scheduleStop();
                }
                return;
            }
            if (!entered) { enter(client); entered = true; changed = System.nanoTime(); }
            if (scene == 9 && !playerDragged && System.nanoTime() - changed > 1_500_000_000L) {
                ((ClickGui)client.currentScreen).appearanceDragPlayer(); playerDragged = true;
            }
            if (System.nanoTime() - changed < 3_000_000_000L) return;
            if (!ready()) return;
            if (!captured) {
                captured = true;
                BlacklistLog.info("AppearanceReview", "PASS scene {}: {} — {}", scene, SCENES[scene], wallpaper.getStatus());
                return; // afterGui captures this stable scene before moving on
            }
            if (System.nanoTime() - changed > 4_000_000_000L) {
                scene++; entered = false; captured = false; changed = System.nanoTime();
            }
        } catch (Exception error) { throw new IllegalStateException("Appearance review failed at " + scene, error); }
    }

    private static void enter(MinecraftClient client) {
        var prefs = MenuServices.preferences();
        switch (scene) {
            case 0 -> wallpaper.disable();
            case 1 -> { client.setScreen(menu); select("review-violet.png", "Fill", 0); }
            case 2 -> select("review-jade.jpg", "Fit", 0);
            case 3 -> mode("Fit").setValue("Stretch");
            case 4 -> select("review-violet.png", "Fill", 60);
            case 5 -> wallpaper.selectImage("review-corrupt.png");
            case 6 -> wallpaper.selectImage(MenuWallpaper.NONE);
            case 7 -> select("review-violet.png", "Fill", 0);
            case 8 -> wallpaper.disable();
            case 9 -> {
                prefs.clickGuiLight = false; BlacklistGuiTheme.VIOLET.apply(prefs);
                var gui = new ClickGui(menu); client.setScreen(gui); gui.appearanceHome();
            }
            case 10 -> ((ClickGui)client.currentScreen).appearanceClick("category", 0);
            case 11 -> ((ClickGui)client.currentScreen).appearanceSearch("Custom Background");
            case 12 -> {
                // Module was disabled at scene 8. Enable then exercise the real OFF input.
                wallpaper.enable();
                ((ClickGui)client.currentScreen).appearanceClick("module", 0);
                if (wallpaper.isEnabled()) throw new IllegalStateException("Module OFF input did not reach Custom Background");
            }
            case 13 -> {
                ((ClickGui)client.currentScreen).appearanceClick("module", 0);
                if (!wallpaper.isEnabled()) throw new IllegalStateException("Module ON input did not reach Custom Background");
            }
            case 14 -> ((ClickGui)client.currentScreen).appearanceClick("module", 1);
            case 15,16,17,18 -> {
                BlacklistGuiTheme.values()[scene == 18 ? 0 : scene - 14].apply(prefs);
                prefs.clickGuiLight = scene == 18;
                var gui = new ClickGui(menu); client.setScreen(gui); gui.appearanceHome();
            }
            case 19 -> { prefs.clickGuiLight = false; BlacklistGuiTheme.VIOLET.apply(prefs); client.setScreen(ClickGui.settings(menu,"Interface")); }
            case 20 -> ((ClickGui)client.currentScreen).appearanceChooseMidnight();
            case 21 -> {
                select("review-violet.png", "Fill", 0); mode("Show On").setValue("All menus");
                client.setScreen(new net.minecraft.client.gui.screen.option.OptionsScreen(menu, client.options));
            }
            case 22 -> mode("Show On").setValue("Main menu");
            case 23 -> client.setScreen(menu);
            default -> throw new IllegalStateException("Unknown scene");
        }
    }
    private static boolean ready() {
        if (scene == 1 || scene == 4 || scene == 7) return wallpaper.loadedImage().equals("review-violet.png");
        if (scene == 2 || scene == 3) return wallpaper.loadedImage().equals("review-jade.jpg");
        if (scene == 5) return wallpaper.getStatus().startsWith("Could not load review-corrupt.png") && wallpaper.loadedImage().equals("review-violet.png");
        if (scene == 6 || scene == 8) return wallpaper.loadedImage().equals(MenuWallpaper.NONE);
        if (scene == 14) return MinecraftClient.getInstance().currentScreen instanceof ClickGui gui && gui.appearanceInspectorVisible();
        return true;
    }
    private static ModeSetting mode(String name) {
        return (ModeSetting)wallpaper.getSettings().stream().filter(s -> s.getName().equals(name)).findFirst().orElseThrow();
    }
    private static void select(String name, String fit, double dim) {
        mode("Fit").setValue(fit);
        ((NumberSetting)wallpaper.getSettings().stream().filter(s -> s.getName().equals("Dim")).findFirst().orElseThrow()).setValue(dim);
        wallpaper.selectImage(name); wallpaper.enable();
    }
    private static void prepareImages(Path folder) throws Exception {
        Files.createDirectories(folder);
        for (int i = 0; i < 2; i++) {
            var image = new BufferedImage(960, 540, BufferedImage.TYPE_INT_RGB);
            var g = image.createGraphics();
            g.setPaint(new GradientPaint(0,0,new Color(i==0?0x32185E:0x093B39),960,540,new Color(i==0?0x111827:0x12242F)));
            g.fillRect(0,0,960,540);
            g.setColor(new Color(i==0?0x9B5CFF:0x67DDB1));
            for (int radius=160; radius<700; radius+=40) g.drawOval(650-radius,260-radius,radius*2,radius*2);
            // Wide exact-color bands prove the texture was actually presented,
            // rather than trusting an upload log or a non-null texture ID.
            g.setColor(new Color(i==0?0x6828B8:0x168C78)); g.fillRect(0,0,90,540);
            g.setColor(Color.WHITE); g.setFont(new java.awt.Font("SansSerif",java.awt.Font.BOLD,32));
            g.drawString("BLACKLIST",120,470);
            g.setFont(new java.awt.Font("SansSerif",java.awt.Font.PLAIN,16));
            g.drawString(i==0?"CUSTOM PNG / VIOLET":"CUSTOM JPEG / JADE",120,500);
            g.dispose();
            ImageIO.write(image, i==0?"png":"jpg",folder.resolve(i==0?"review-violet.png":"review-jade.jpg").toFile());
        }
        Files.writeString(folder.resolve("review-corrupt.png"),"not a PNG");
    }

    public static void afterGui() {
        if (!enabled() || scene < 0 || scene >= SCENES.length) return;
        var client = MinecraftClient.getInstance();
        long now = System.nanoTime();
        try {
            if (frames == null) {
                frames = client.runDirectory.toPath().resolve("screenshots/appearance-frames");
                Files.createDirectories(frames);
            }
            if (now - lastCapture >= 200_000_000L) {
                String name = String.format(java.util.Locale.ROOT,"frame-%06d.png",frame++);
                ScreenshotRecorder.saveScreenshot(client.runDirectory,"appearance-frames/"+name,client.getFramebuffer(),1,t -> {});
                Files.writeString(frames.resolve("timestamps.tsv"),now+"\t"+name+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
                lastCapture=now;
            }
            if (captured) {
                String name = "appearance-"+SCENES[scene]+".png";
                // Re-saving a stable scene is unnecessary; a marker tracks the request.
                Path marker=frames.resolve(name+".requested");
                if (!Files.exists(marker)) {
                    ScreenshotRecorder.saveScreenshot(client.runDirectory,name,client.getFramebuffer(),1,t -> {});
                    Files.writeString(marker,"requested after GuiRenderer\n");
                }
            }
        } catch (Exception error) { throw new IllegalStateException("Appearance framebuffer capture failed",error); }
    }
}
