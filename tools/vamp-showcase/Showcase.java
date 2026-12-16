package vamp.showcase;
import vamp.showcase.mixin.CreateWorldInvoker;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.hit.EntityHitResult;
import vamp.VampClient;
import vamp.module.Module;
import vamp.module.setting.BooleanSetting;
import vamp.module.setting.ModeSetting;

/** Capture harness only. The supplied Vamp renderer/effects are NOT replaced. */
public final class Showcase {
    private record Scene(String module, String setting, String value) {
        String title() { return module + (value.isEmpty() ? "" : " / " + value); }
    }
    private static Scene s(String name) { return new Scene(name,"",""); }
    private static final List<Scene> SCENES = List.of(
        s("OFF / baseline"), new Scene("Wings","Style","Angel"),
        new Scene("Wings","Style","Demon"), new Scene("Wings","Style","Energy"),
        s("China Hat"), s("Halo"), s("Shield"), s("Energy"), s("Trails"), s("Footsteps"),
        s("Shockwave"), s("Grid"), s("Fireflies"), s("Firefly Swarm"), s("Cyber"),
        s("Constellation"), s("Aurora"), s("Petals"), s("Lanterns"), s("Stardust"),
        s("Mist"), s("Block Overlay"), s("World Cubes"), s("Shader Skies"), s("Fog Blur"),
        s("Glass Hands"), s("Chams"), s("Swing Speed"), s("Time Changer"),
        s("Target Reticle"), s("Hit Particles"), new Scene("Kill Effects","Effect","Cards"),
        new Scene("Kill Effects","Effect","Frost"), new Scene("Kill Effects","Effect","Soul"),
        s("Puddles")
    );
    private static final boolean CLEAN = Boolean.getBoolean("vamp.showcase.clean");
    private static final long FRAME_INTERVAL = 1_000_000_000L / Integer.getInteger("vamp.showcase.fps",8);
    private static int state, scene = -1, tick, frame;
    private static long started = System.nanoTime(), lastFrame;
    private static final Path BASE = Path.of("showcase-evidence");
    public static boolean active() { return Boolean.getBoolean("vamp.showcase") && scene >= 0 && scene < SCENES.size(); }
    public static float orbit() {
        if (!active() || SCENES.get(scene).module.equals("Target Reticle") || SCENES.get(scene).module.equals("Hit Particles")) return 0;
        return tick < 80 ? tick * 4.5f : tick < 120 ? 35 : tick < 160 ? 0 : 150;
    }
    private static List<Module> modules() { return VampClient.INSTANCE.getModuleManager().getAllModules(); }
    private static void command(MinecraftClient mc, String text) {
        if (mc.getServer() == null) throw new IllegalStateException("Only disposable integrated worlds are allowed");
        mc.player.networkHandler.sendChatCommand(text);
    }
    public static void tick(MinecraftClient mc) {
        if (!Boolean.getBoolean("vamp.showcase")) return;
        if (System.nanoTime()-started > 2_400_000_000_000L) throw new IllegalStateException("Vamp showcase timed out");
        try {
            if (state == 0 && mc.currentScreen instanceof TitleScreen && VampClient.INSTANCE != null) {
                Files.createDirectories(BASE.resolve("screenshots/frames"));
                Files.writeString(BASE.resolve("scenes.tsv"), "frame\tscene\ttitle\n");
                CreateWorldScreen.showTestWorld(mc, () -> {}); state=1;
            } else if (state == 1 && mc.currentScreen instanceof CreateWorldScreen screen) {
                state=2; ((CreateWorldInvoker)screen).showcase$createLevel();
            } else if (state == 2 && mc.player != null && mc.world != null) {
                mc.setScreen(null); mc.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
                mc.getToastManager().clear();
                if (CLEAN) mc.options.hudHidden=true;
                mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
                mc.player.setPitch(12); mc.player.setYaw(0);
                command(mc,"gamerule doDaylightCycle false"); command(mc,"time set 1000");
                command(mc,"weather clear"); state=3; next(mc);
            } else if (state == 3 && active()) {
                ++tick;
                if (CLEAN) { mc.options.hudHidden=true; mc.getToastManager().clear(); }
                Scene current=SCENES.get(scene);
                boolean target = current.module.equals("Target Reticle") || current.module.equals("Hit Particles") || current.module.equals("Kill Effects");
                boolean walking = tick >= 80 && tick < 120 && !target;
                boolean running = tick >= 120 && tick < 160 && !target;
                mc.options.forwardKey.setPressed(walking || running);
                mc.options.sprintKey.setPressed(running);
                mc.options.jumpKey.setPressed(tick >= 160 && tick % 30 < 5 && !target);
                mc.options.attackKey.setPressed(false);
                if (current.module.equals("Swing Speed") && tick % 12 == 0) mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                if (target) {
                    PigEntity pig=null;
                    for (var e: mc.world.getEntities()) if (e instanceof PigEntity p && p.isAlive()) { pig=p; break; }
                    if (pig != null) {
                        double dx=pig.getX()-mc.player.getX(), dz=pig.getZ()-mc.player.getZ();
                        mc.player.setYaw((float)Math.toDegrees(-Math.atan2(dx,dz)));
                        mc.player.setPitch(12);
                        if (current.module.equals("Hit Particles")) mc.options.attackKey.setPressed(tick%24<3);
                        if (current.module.equals("Kill Effects") && tick==90) {
                            mc.interactionManager.attackEntity(mc.player,pig);
                            mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                            command(mc,"kill @e[type=minecraft:pig,distance=..10]");
                        }
                    }
                }
                if (!CLEAN && (tick == 45 || tick == 110 || tick == 175)) {
                    ScreenshotRecorder.saveScreenshot(mc.runDirectory,"showcase-"+scene+"-"+tick+".png",mc.getFramebuffer(),1,t->{});
                }
                if (tick >= 210) next(mc);
            }
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }
    private static void next(MinecraftClient mc) throws java.io.IOException {
        mc.options.forwardKey.setPressed(false); mc.options.sprintKey.setPressed(false);
        mc.options.jumpKey.setPressed(false); mc.options.attackKey.setPressed(false);
        for (Module m:modules()) if(m.isEnabled()) m.toggle(false);
        ++scene; tick=0;
        if (scene >= SCENES.size()) {
            Files.writeString(BASE.resolve("PASS"),"PASS: "+SCENES.size()+" original Vamp scenes completed\n");
            System.out.println("VAMP_SHOWCASE_PASS scenes="+SCENES.size());state=4;mc.scheduleStop();return;
        }
        Scene current=SCENES.get(scene);
        command(mc,"kill @e[type=minecraft:pig]");
        command(mc,"time set "+(Set.of("Fireflies","Firefly Swarm","Aurora","Lanterns","Constellation","Stardust").contains(current.module)?"14000":"1000"));
        if (!current.module.startsWith("OFF")) {
            Module m=modules().stream().filter(x->x.getName().toString().equals(current.module)).findFirst().orElseThrow();
            if (!current.setting.isEmpty()) {
                var mode=m.getSettings().stream().filter(x->x.getName().toString().equals(current.setting)).findFirst().orElseThrow();
                if (!(mode instanceof ModeSetting value) || !value.setMode(current.value)) throw new IllegalStateException("Missing mode "+current.title());
            }
            for (var setting:m.getSettings()) {
                String name=setting.getName().toString();
                if (current.module.equals("Target Reticle") && name.equals("Mobs")) ((BooleanSetting)setting).setValue(true);
            }
            m.toggle(true);
        }
        mc.options.setPerspective(current.module.equals("Hit Particles") || current.module.equals("Target Reticle") ? Perspective.FIRST_PERSON : Perspective.THIRD_PERSON_BACK);
        mc.player.setPitch(current.module.equals("Block Overlay") ? 55 : current.module.equals("Shader Skies") || current.module.equals("Aurora") ? -20 : 12);
        if (Set.of("Target Reticle","Hit Particles","Kill Effects").contains(current.module)) command(mc,"summon minecraft:pig ~ ~ ~2 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
        Files.writeString(BASE.resolve("scenes.tsv"),frame+"\t"+scene+"\t"+current.title()+"\n",StandardOpenOption.APPEND);
        System.out.println("VAMP_SHOWCASE_SCENE "+scene+" "+current.title());
    }
    public static void caption(DrawContext ctx) {
        if (!active() || CLEAN) return;
        MinecraftClient mc=MinecraftClient.getInstance();
        int w=mc.getWindow().getScaledWidth();
        ctx.fill(0,0,w,43,0xD5151024);
        ctx.drawText(mc.textRenderer,"ORIGINAL VAMP | "+SCENES.get(scene).title()+" | "+(scene+1)+"/"+SCENES.size(),8,5,0xFFE2CAFF,false);
        ctx.drawText(mc.textRenderer,"Not added to BlackList | isolated module | local scripted demo",8,18,0xFFFFFFFF,false);
        String phase=tick<80?"Standing / orbit camera":tick<120?"Walking":tick<160?"Running":"Jumping / front view";
        if (Set.of("Target Reticle","Hit Particles","Kill Effects").contains(SCENES.get(scene).module)) phase="Local test pig / target-dependent effect";
        ctx.drawText(mc.textRenderer,phase,8,31,0xFFB8DBC5,false);
    }
    public static void frame() {
        if (!active()) return;
        long now=System.nanoTime();
        if (lastFrame != 0 && now-lastFrame < FRAME_INTERVAL) return;
        var mc=MinecraftClient.getInstance();
        try {
            String name=String.format(Locale.ROOT,"frame-%06d.png",frame++);
            ScreenshotRecorder.saveScreenshot(BASE.toFile(),"frames/"+name,mc.getFramebuffer(),1,t->{});
            Files.writeString(BASE.resolve("frames.tsv"),now+"\t"+name+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
            lastFrame=now;
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }
}
