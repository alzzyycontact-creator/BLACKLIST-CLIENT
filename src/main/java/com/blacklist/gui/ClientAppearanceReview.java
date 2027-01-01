package com.blacklist.gui;

import com.blacklist.module.modules.render.MenuWallpaper;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import javax.imageio.ImageIO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;

/** Opt-in real-client acceptance run for selected A, in a disposable run directory. */
public final class ClientAppearanceReview {
    private static final String[] SCENES = {"home", "balloon-held", "balloon-thrown", "balloon-returned", "balloon-popped", "balloon-rising", "balloon-replaced", "balloon-reopen", "l-held", "l-thrown", "l-returned", "l-popped", "l-rising", "l-replaced", "balloon-green", "balloon-orange", "balloon-theme-restored", "gui", "category", "png-fill", "jpeg-fit", "jpeg-stretch", "png-dim",
            "corrupt-keeps-last", "none", "reload", "disabled", "search", "toggle-off", "toggle-on", "module-settings", "slider-drag",
            "drawer-closed", "personalize", "photo-selected", "options-no-photo", "home-no-photo", "reduced-motion", "reduced-drawer"};
    private static MainMenu menu;
    private static MenuWallpaper wallpaper;
    private static int scene = -1, frame;
    private static int savedAccent;
    private static long begun, changed, lastCapture;
    private static boolean entered, captured, startupCaptured;
    private static Path frames;
    private ClientAppearanceReview() { }
    public static boolean enabled() { return Boolean.getBoolean("blacklist.review.appearance"); }

    public static void tick(MinecraftClient client) {
        if (!enabled()) return;
        try {
            if (scene < 0) {
                if (!(client.currentScreen instanceof MainMenu main) || client.getOverlay() != null) return;
                menu = main; begun = System.nanoTime();
                savedAccent = com.blacklist.render.Theme.accent;
                com.blacklist.render.Theme.accent = com.blacklist.render.Theme.DEFAULT_ACCENT;
                wallpaper = MenuWallpaper.getInstance();
                if (wallpaper == null) throw new IllegalStateException("GUI Background not registered");
                var prefs = MenuServices.preferences();
                prefs.motion = true; prefs.softParticles = false; prefs.clickGuiScale = 1.0;
                prefs.clickGuiBackdrop = "None";
                prepareImages(client.runDirectory.toPath().resolve(MenuWallpaper.FOLDER));
                wallpaper.refreshLibrary(); scene = 0; changed = System.nanoTime();
            }
            if (System.nanoTime() - begun > 240_000_000_000L) throw new IllegalStateException("Review timed out at " + scene);
            if (scene == SCENES.length) {
                if (System.nanoTime() - changed > 3_000_000_000L) {
                    BlacklistLog.info("AppearanceReview", "PASS: selected A, real logo, GUI-only photo and sliding drawer scenes completed");
                    client.scheduleStop();
                }
                return;
            }
            if (!entered) { enter(client); entered = true; changed = System.nanoTime(); }
            if (System.nanoTime() - changed > 15_000_000_000L && !ready()) throw new IllegalStateException("Scene did not settle: " + SCENES[scene]);
            if (System.nanoTime() - changed < captureDelay() || !ready()) return;
            if (!captured) {
                if (SCENES[scene].startsWith("balloon-") || SCENES[scene].startsWith("l-")) {
                    var other = SCENES[scene].startsWith("l-") ? menu.reviewBalloon() : menu.reviewBalloonL();
                    if (other.state()!=com.blacklist.gui.menu.LogoBalloonMotion.State.FLOATING || Math.abs(other.x()-other.anchorX())>2 || Math.abs(other.y()-other.anchorY())>5)
                        throw new IllegalStateException("An interaction changed the other letter");
                }
                captured = true;
                BlacklistLog.info("AppearanceReview", "PASS scene {}: {} — {}", scene, SCENES[scene], wallpaper.getStatus());
                return;
            }
            if (System.nanoTime() - changed > sceneDuration()) {
                scene++; entered = false; captured = false; changed = System.nanoTime();
            }
        } catch (Exception error) { throw new IllegalStateException("Appearance review failed at " + scene, error); }
    }

    private static long captureDelay() {
        return switch (SCENES[scene]) {
            case "balloon-popped", "l-popped" -> 80_000_000L;
            case "balloon-rising", "l-rising" -> 600_000_000L;
            case "balloon-thrown", "l-thrown" -> 100_000_000L;
            case "balloon-returned", "l-returned" -> 4_000_000_000L;
            default -> 2_000_000_000L;
        };
    }
    private static long sceneDuration() {
        return switch (SCENES[scene]) {
            case "balloon-popped", "l-popped" -> 250_000_000L;
            case "balloon-rising", "l-rising" -> 900_000_000L;
            case "balloon-thrown", "l-thrown" -> 600_000_000L;
            case "balloon-returned", "l-returned" -> 4_500_000_000L;
            default -> 3_000_000_000L;
        };
    }
    private static net.minecraft.client.gui.Click pointer(double x,double y) {
        return new net.minecraft.client.gui.Click(x,y,new net.minecraft.client.input.MouseInput(0,0));
    }
    private static com.blacklist.gui.menu.LogoBalloonMotion activeBalloon() {
        return SCENES[scene].startsWith("l-") ? menu.reviewBalloonL() : menu.reviewBalloon();
    }
    private static net.minecraft.client.gui.Click balloonPoint() {
        var b=activeBalloon();
        return pointer(b.pickX(),b.pickY());
    }
    private static void requireBalloon(com.blacklist.gui.menu.LogoBalloonMotion.State expected) {
        if(activeBalloon().state()!=expected) throw new IllegalStateException("Balloon expected "+expected+" but was "+activeBalloon().state());
    }

    private static ClickGui gui(MinecraftClient client) { return (ClickGui)client.currentScreen; }
    private static void enter(MinecraftClient client) {
        switch (SCENES[scene]) {
            case "home" -> wallpaper.disable();
            case "balloon-held", "l-held" -> {
                var p=balloonPoint();
                if(!menu.mouseClicked(p,false)) throw new IllegalStateException("Balloon press not consumed");
                menu.mouseDragged(pointer(p.x()+36,p.y()-28),36,-28);
                requireBalloon(com.blacklist.gui.menu.LogoBalloonMotion.State.HELD);
            }
            case "balloon-thrown", "l-thrown" -> {
                var p=balloonPoint();
                menu.mouseDragged(pointer(p.x()+22,p.y()-12),22,-12);
                if(!menu.mouseReleased(pointer(p.x()+22,p.y()-12))) throw new IllegalStateException("Balloon release not consumed");
                requireBalloon(com.blacklist.gui.menu.LogoBalloonMotion.State.FLOATING);
            }
            case "balloon-returned", "l-returned" -> { }
            case "balloon-popped", "l-popped" -> {
                var b=activeBalloon();
                if(Math.abs(b.x()-b.anchorX())>2 || Math.abs(b.y()-b.anchorY())>5) throw new IllegalStateException("Thrown balloon did not return");
                var p=balloonPoint();
                menu.mouseClicked(p,false);menu.mouseReleased(p);
                menu.mouseClicked(p,true);menu.mouseReleased(p);
                requireBalloon(com.blacklist.gui.menu.LogoBalloonMotion.State.POPPED);
            }
            case "balloon-rising", "balloon-replaced", "l-rising", "l-replaced" -> { }
            case "balloon-reopen" -> {
                if(menu.reviewBalloon().generation()!=1) throw new IllegalStateException("Replacement missing");
                var p=balloonPoint();menu.mouseClicked(p,false);
                menu.mouseDragged(pointer(p.x()-20,p.y()+20),-20,20);
                // Exercise actual screen lifecycle with an in-progress grab.
                client.setScreen(new net.minecraft.client.gui.screen.option.OptionsScreen(menu,client.options));
                client.setScreen(menu);
                requireBalloon(com.blacklist.gui.menu.LogoBalloonMotion.State.FLOATING);
                var b=activeBalloon();
                if(Math.abs(b.y()-b.anchorY())>1) throw new IllegalStateException("Reopen introduced balloon drift");
            }
            case "balloon-green" -> com.blacklist.render.Theme.accent = 0xFF35D995;
            case "balloon-orange" -> com.blacklist.render.Theme.accent = 0xFFFF8A35;
            case "balloon-theme-restored" -> com.blacklist.render.Theme.accent = savedAccent;
            case "gui" -> {
                // Real native home-screen widget input, not direct setScreen(new ClickGui()).
                var button = menu.children().stream().filter(c -> c instanceof net.minecraft.client.gui.widget.ButtonWidget b && b.getMessage().getString().startsWith("Open client"))
                        .map(c -> (net.minecraft.client.gui.widget.ButtonWidget)c).findFirst().orElseThrow();
                var click = new net.minecraft.client.gui.Click(button.getX()+button.getWidth()/2.0, button.getY()+button.getHeight()/2.0, new net.minecraft.client.input.MouseInput(0,0));
                menu.mouseClicked(click,false); menu.mouseReleased(click);
                if (!(client.currentScreen instanceof ClickGui)) throw new IllegalStateException("A home widget did not open client");
                gui(client).appearanceHome();
            }
            case "category" -> gui(client).appearanceClick("category",0);
            case "png-fill" -> select("review-violet.png", "Fill", 0);
            case "jpeg-fit" -> select("review-jade.jpg", "Fit", 0);
            case "jpeg-stretch" -> mode("Fit").setValue("Stretch");
            case "png-dim" -> select("review-violet.png", "Fill", 60);
            case "corrupt-keeps-last" -> wallpaper.selectImage("review-corrupt.png");
            case "none" -> wallpaper.selectImage(MenuWallpaper.NONE);
            case "reload" -> select("review-violet.png", "Fill", 0);
            case "disabled" -> wallpaper.disable();
            case "search" -> gui(client).appearanceSearch("GUI Background");
            case "toggle-off" -> {
                wallpaper.enable(); gui(client).appearanceClick("toggle",0);
                if (wallpaper.isEnabled()) throw new IllegalStateException("Real module OFF input failed");
            }
            case "toggle-on" -> {
                gui(client).appearanceClick("toggle",0);
                if (!wallpaper.isEnabled()) throw new IllegalStateException("Real module ON input failed");
            }
            case "module-settings" -> gui(client).appearanceClick("module",0);
            case "slider-drag" -> gui(client).appearanceDragNumber("Dim");
            case "drawer-closed" -> gui(client).appearanceClick("close-drawer",0);
            case "personalize" -> gui(client).appearanceClick("appearance",0);
            case "photo-selected" -> gui(client).appearanceChoosePhoto("review-jade.jpg");
            case "options-no-photo" -> client.setScreen(new net.minecraft.client.gui.screen.option.OptionsScreen(menu,client.options));
            case "home-no-photo" -> client.setScreen(menu);
            case "reduced-motion" -> {
                MenuServices.preferences().motion = false;
                var gui = new ClickGui(menu); client.setScreen(gui); gui.appearanceHome();
                gui.appearanceSearch("Glass");
            }
            case "reduced-drawer" -> gui(client).appearanceClick("module",0);
            default -> throw new IllegalStateException("Unknown scene");
        }
    }

    private static boolean ready() {
        return switch (SCENES[scene]) {
            case "png-fill", "png-dim", "reload", "toggle-on" -> wallpaper.loadedImage().equals("review-violet.png");
            case "jpeg-fit", "jpeg-stretch", "photo-selected" -> wallpaper.loadedImage().equals("review-jade.jpg");
            case "corrupt-keeps-last" -> wallpaper.getStatus().startsWith("Could not load review-corrupt.png") && wallpaper.loadedImage().equals("review-violet.png");
            case "none", "disabled" -> wallpaper.loadedImage().equals(MenuWallpaper.NONE);
            case "module-settings", "reduced-drawer" -> gui(MinecraftClient.getInstance()).appearanceInspectorVisible();
            case "drawer-closed" -> !gui(MinecraftClient.getInstance()).appearanceInspectorVisible();
            case "balloon-held", "l-held" -> activeBalloon().state()==com.blacklist.gui.menu.LogoBalloonMotion.State.HELD;
            case "balloon-popped", "l-popped" -> activeBalloon().state()==com.blacklist.gui.menu.LogoBalloonMotion.State.POPPED;
            case "balloon-rising", "l-rising" -> activeBalloon().state()==com.blacklist.gui.menu.LogoBalloonMotion.State.RISING;
            case "balloon-replaced", "l-replaced" -> activeBalloon().generation()==1 && activeBalloon().state()==com.blacklist.gui.menu.LogoBalloonMotion.State.FLOATING;
            default -> true;
        };
    }
    private static ModeSetting mode(String name) {
        return (ModeSetting)wallpaper.getSettings().stream().filter(s -> s.getName().equals(name)).findFirst().orElseThrow();
    }
    private static void select(String name, String fit, double dim) {
        mode("Fit").setValue(fit); wallpaper.dimPercent(dim); wallpaper.selectImage(name); wallpaper.enable();
    }
    private static void prepareImages(Path folder) throws Exception {
        Files.createDirectories(folder);
        for (int i=0; i<2; i++) {
            var image=new BufferedImage(960,540,BufferedImage.TYPE_INT_RGB);
            var g=image.createGraphics();
            // Exact-color test fields are deliberate, not the user's final photo.
            g.setColor(new Color(i==0?0x6828B8:0x168C78)); g.fillRect(0,0,960,540);
            g.setColor(new Color(i==0?0x9B5CFF:0x67DDB1));
            for (int radius=150;radius<430;radius+=35) g.drawOval(700-radius,260-radius,radius*2,radius*2);
            g.setColor(Color.WHITE);g.setFont(new java.awt.Font("SansSerif",java.awt.Font.BOLD,32));
            g.drawString("GUI PHOTO TEST",80,480);g.dispose();
            ImageIO.write(image,i==0?"png":"jpg",folder.resolve(i==0?"review-violet.png":"review-jade.jpg").toFile());
        }
        Files.writeString(folder.resolve("review-corrupt.png"),"not a PNG");
    }

    public static void afterGui() {
        if (!enabled()) return;
        var client=MinecraftClient.getInstance();long now=System.nanoTime();
        try {
            if (frames==null) { frames=client.runDirectory.toPath().resolve("screenshots/appearance-frames");Files.createDirectories(frames); }
            if (now-lastCapture>=150_000_000L && scene<SCENES.length) {
                String name=String.format(java.util.Locale.ROOT,"frame-%06d.png",frame++);
                ScreenshotRecorder.saveScreenshot(client.runDirectory,"appearance-frames/"+name,client.getFramebuffer(),1,t->{});
                Files.writeString(frames.resolve("timestamps.tsv"),now+"\t"+name+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);lastCapture=now;
            }
            if (!startupCaptured && client.getOverlay() instanceof net.minecraft.client.gui.screen.SplashOverlay &&
                    com.blacklist.render.StartupTransition.INSTANCE.elapsed(com.blacklist.render.StartupTransition.INSTANCE.clock.at(now))>1100) {
                ScreenshotRecorder.saveScreenshot(client.runDirectory,"appearance-startup.png",client.getFramebuffer(),1,t->{});startupCaptured=true;
            }
            if (captured && scene>=0 && scene<SCENES.length) {
                String name="appearance-"+SCENES[scene]+".png";
                Path marker=frames.resolve(name+".requested");
                if (!Files.exists(marker)) {
                    ScreenshotRecorder.saveScreenshot(client.runDirectory,name,client.getFramebuffer(),1,t->{});
                    Files.writeString(marker,"requested after GuiRenderer\n");
                    if (client.currentScreen instanceof MainMenu home) {
                        for (var b : java.util.List.of(home.reviewBalloon(),home.reviewBalloonL())) {
                            String suffix=b.letter()==com.blacklist.gui.menu.BalloonLetter.B ? "-balloon.txt" : "-balloon-l.txt";
                            Files.writeString(frames.resolve(SCENES[scene]+suffix),
                                    b.state()+","+b.x()+","+b.y()+","+b.width()+","+b.height()+","+home.width+","+home.height+","+b.generation());
                        }
                        Files.writeString(frames.resolve(SCENES[scene]+"-accent.txt"),Integer.toHexString(com.blacklist.render.Theme.accent));
                        var buttonBounds = new StringBuilder();
                        for (var button : home.reviewButtons()) {
                            buttonBounds.append(button.getX()).append(',').append(button.getY()).append(',')
                                    .append(button.getWidth()).append(',').append(button.getHeight()).append(',')
                                    .append(home.width).append(',').append(home.height).append('\n');
                        }
                        Files.writeString(frames.resolve(SCENES[scene]+"-buttons.txt"),buttonBounds);
                    }
                    if (client.currentScreen instanceof ClickGui gui) {
                        double[] b=gui.appearanceWindow();
                        Files.writeString(frames.resolve(SCENES[scene]+"-bounds.txt"),b[0]+","+b[1]+","+b[2]+","+b[3]+","+client.getWindow().getScaledWidth()+","+client.getWindow().getScaledHeight());
                    }
                }
            }
        } catch (Exception error) { throw new IllegalStateException("Appearance framebuffer capture failed",error); }
    }
}
