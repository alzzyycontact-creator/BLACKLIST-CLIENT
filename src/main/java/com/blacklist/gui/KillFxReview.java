package com.blacklist.gui;

import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.mixin.CreateWorldSmokeAccessor;
import com.blacklist.module.modules.player.FakePlayer;
import com.blacklist.module.modules.render.KillFX;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.vamp.ExpandedVisuals;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Opt-in, disposable local-world showcase. Never enabled in normal gameplay.
 * Every clip is triggered through the real Fake Player attack/death path, not a preview spawn API.
 */
public final class KillFxReview {
    private static int stage, ticks, index, frames;
    private static long start, killedAt;
    private static long segStart;
    private static boolean segScrolledA, segScrolledB;
    private static Vec3d anchor;
    private static FakePlayer dummy;
    private static KillFX kill;
    private static ModeSetting source, classic, expanded;
    private static String screenshot;
    private static boolean struck, shot;
    private static final List<String> modes=new ArrayList<>();
    private static final List<com.google.gson.JsonObject> results=new ArrayList<>();
    private KillFxReview() {}
    public static boolean enabled() { return Boolean.getBoolean("blacklist.smoke.killfxTour"); }

    public static void rendered(String backend, String style) {
        if(!enabled() || stage!=4 || !struck || index>=modes.size())return;
        boolean nativeMode=index<classicCount();
        if(!backend.equals(nativeMode?"Classic":"Expanded"))return;
        if(style!=null && !style.equals(modes.get(index)))return;
        frames++;
    }
    private static int classicCount(){return (int)classic.getModes().stream().filter(s->!s.equals("Random")).count();}
    public static String takeScreenshot(){String s=screenshot;screenshot=null;return s;}

    public static void tick(MinecraftClient mc) {
        if(!enabled() || stage==99)return;
        if(start==0)start=System.nanoTime();
        if(System.nanoTime()-start>470_000_000_000L)throw new IllegalStateException("KillFX review timeout at "+stage+" / "+index);
        if(stage==0) {
            if(++ticks<22)return;
            CreateWorldScreen.showTestWorld(mc,()->{});stage=1;ticks=0;
        } else if(stage==1 && mc.currentScreen instanceof CreateWorldScreen screen) {
            ((CreateWorldSmokeAccessor)screen).blacklist$createSmokeWorld();stage=2;
        } else if(stage==2 && mc.player!=null && mc.world!=null) {
            mc.setScreen(null);
            if(++ticks<45)return;
            for(var module:MenuServices.getModules())if(module.isEnabled())module.disable();
            mc.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);mc.getToastManager().clear();
            mc.options.setPerspective(Perspective.FIRST_PERSON);mc.options.hudHidden=true;
            mc.options.getFov().setValue(80);
            anchor=mc.player.getEntityPos();
            mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.ATTACK_DAMAGE).setBaseValue(20);
            dummy=LoaderWorkspace.get().getModule(FakePlayer.class);kill=KillFX.getInstance();
            source=(ModeSetting)ExpandedVisuals.find(kill,"Visual Source");
            classic=(ModeSetting)kill.styleSetting();expanded=(ModeSetting)ExpandedVisuals.find(kill,"Expanded Effect");
            modes.addAll(classic.getModes().stream().filter(s->!s.equals("Random")).toList());
            modes.addAll(expanded.getModes().stream().filter(s->!s.equals("Random")).toList());
            ((ModeSetting)ExpandedVisuals.find(dummy,"Off Hand")).setValue("minecraft:air");
            ((ModeSetting)ExpandedVisuals.find(dummy,"Skin")).setValue("Yours");
            dummy.health.setValue(1.0);dummy.immortal.setValue(true);dummy.enable();
            place(mc);attack(mc);
            if(((LivingEntity)dummy.trainingEntity()).getHealth()>=1)throw new IllegalStateException("Local dummy attack was intercepted before damage");
            if(dummy.dead() || ((LivingEntity)dummy.trainingEntity()).getHealth()<=0)throw new IllegalStateException("Immortal dummy died");
            dummy.immortal.setValue(false);dummy.respawn();place(mc);attack(mc);
            if(!dummy.dead())throw new IllegalStateException("Mortal dummy did not die");
            dummy.autoRespawn.setValue(true);dummy.respawnDelay.setValue(1.0);
            ticks=0;stage=3;
        } else if(stage==3) {
            if(++ticks<26)return;
            if(dummy.dead() || dummy.trainingEntity()==null || !dummy.trainingEntity().isAlive())throw new IllegalStateException("Auto respawn failed");
            dummy.autoRespawn.setValue(false);
            var old=dummy.trainingEntity();dummy.respawn();
            if(dummy.trainingEntity()==old || dummy.dead())throw new IllegalStateException("Manual respawn failed");
            BlacklistLog.info("KillFxReview","PASS: immortal, mortal death, automatic respawn and manual respawn paths");
            kill.enable();stage=35;ticks=0;segStart=0;
        } else if(stage==35) {
            // Settings segment: Finisher module page in the Eclipse GUI, recorded before the clips.
            if(segStart==0) {
                segStart=System.nanoTime();
                try {
                    var finisherGui = ClickGui.reviewScene("Eclipse Menu", ModuleCategory.VISUALS, "", "", false, false);
                    mc.setScreen(finisherGui);
                    finisherGui.reviewOpenInspector("Finisher");
                    ReviewFrameRecorder.mark("settings","Finisher","Finisher settings");
                } catch(Throwable t) {
                    BlacklistLog.error("KillFxReview","Finisher settings segment failed, continuing",t);
                }
                BlacklistLog.info("KillFxReview","Settings segment: Finisher module page");
            }
            wander(mc,(System.nanoTime()-segStart)/1e9);
            if((System.nanoTime()-segStart)>7_000_000_000L) {
                mc.setScreen(null);segStart=0;stage=4;ticks=0;beginClip(mc);
            }
        } else if(stage==36) {
            // Settings segment: Player Model page in detail (character, hats, accessories).
            if(segStart==0) {
                segStart=System.nanoTime();segScrolledA=false;segScrolledB=false;
                try {
                    LoaderWorkspace.get().getModule(PlayerModel.class).enable();
                    LoaderWorkspace.get().getModule(ChinaHat.class).enable();
                    var playerGui = ClickGui.reviewScene("Eclipse Menu", ModuleCategory.VISUALS, "", "", false, false);
                    mc.setScreen(playerGui);
                    playerGui.reviewOpenInspector("Player Model");
                    ReviewFrameRecorder.mark("settings","Player Model","Player Model settings");
                } catch(Throwable t) {
                    BlacklistLog.error("KillFxReview","Player Model settings segment failed, continuing",t);
                }
                BlacklistLog.info("KillFxReview","Settings segment: Player Model module page in detail");
            }
            wander(mc,(System.nanoTime()-segStart)/1e9);
            double segT=(System.nanoTime()-segStart)/1e9;
            if(segT>4.0 && !segScrolledA && mc.currentScreen!=null) { segScrolledA=true; try { mc.currentScreen.mouseScrolled(mc.getWindow().getScaledWidth()/2.0, mc.getWindow().getScaledHeight()/2.0, 0, -3.0); } catch(Throwable t) { BlacklistLog.warn("KillFxReview","Inspector scroll failed: {}",t.getMessage()); } }
            if(segT>9.0 && !segScrolledB && mc.currentScreen!=null) { segScrolledB=true; try { mc.currentScreen.mouseScrolled(mc.getWindow().getScaledWidth()/2.0, mc.getWindow().getScaledHeight()/2.0, 0, -3.0); } catch(Throwable t) { BlacklistLog.warn("KillFxReview","Inspector scroll failed: {}",t.getMessage()); } }
            if((System.nanoTime()-segStart)>14_000_000_000L) {
                mc.setScreen(null);
                try {Files.writeString(mc.runDirectory.toPath().resolve("killfx-results.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(results));}
                catch(java.io.IOException e){throw new IllegalStateException(e);}
                ReviewFrameRecorder.mark("end","","ALL EFFECTS TESTED");
                BlacklistLog.info("KillFxReview","PASS: all {} KillFX effects triggered by mortal Fake Player and submitted in real Minecraft",modes.size());
                stage=99;mc.scheduleStop();
            }
        } else if(stage==4) {
            if(modes.get(index).equals("Nova Beam")) {
                // Third-person side shot: player stands 2.6m north of the dummy facing east,
                // so attacker, orb and the horizontal beam read left-to-right like the reference.
                mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
                mc.player.refreshPositionAndAngles(anchor.x,anchor.y,anchor.z+1.8,290,14);
            } else {
                mc.options.setPerspective(Perspective.FIRST_PERSON);
                mc.player.refreshPositionAndAngles(anchor.x,anchor.y,anchor.z+2.4,0,4);
            }
            if(!struck) {
                // Two live ticks register the respawn for Expanded's death-edge detector.
                if(++ticks<5)return;
                attack(mc);
                if(!dummy.dead())throw new IllegalStateException("Attack did not kill dummy: "+modes.get(index));
                struck=true;killedAt=System.nanoTime();
                ReviewFrameRecorder.mark("kill",index<classicCount()?"Classic":"Expanded",modes.get(index));
                return;
            }
            double age=(System.nanoTime()-killedAt)/1e9;
            if(!shot && age>.9){screenshot="review-killfx-"+index+".png";shot=true;}
            // Record the complete native animation, including long Sakura/Floss/Rug Pull endings.
            double duration=index<classicCount()?8.7:4.4;
            if(age<duration)return;
            if(frames<3)throw new IllegalStateException("Effect never submitted enough rendered frames: "+modes.get(index)+" / "+frames);
            var result=new com.google.gson.JsonObject();result.addProperty("source",index<classicCount()?"Classic":"Expanded");
            result.addProperty("style",modes.get(index));result.addProperty("renderedFrames",frames);result.addProperty("seconds",age);result.addProperty("status","PASS");results.add(result);
            BlacklistLog.info("KillFxReview","PASS: {} / {} — {} rendered frames",index<classicCount()?"Classic":"Expanded",modes.get(index),frames);
            if(++index>=modes.size()) {
                stage=36;ticks=0;segStart=0;
            }else beginClip(mc);
        }
    }
    private static void wander(MinecraftClient mc, double t) {
        double w=mc.getWindow().getWidth(),h=mc.getWindow().getHeight();
        double x=w/2.0+Math.sin(t*0.6)*w*0.30,y=h/2.0+Math.sin(t*0.9+1.7)*h*0.28;
        org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getWindow().getHandle(),x,y);
    }
    private static void beginClip(MinecraftClient mc) {
        try { if(mc.player!=null && mc.player.networkHandler!=null) mc.player.networkHandler.sendChatCommand("time set night"); } catch(Throwable ignored) { }
        boolean nativeMode=index<classicCount();
        source.setValue(nativeMode?"Classic":"Expanded");
        (nativeMode?classic:expanded).setValue(modes.get(index));
        kill.clear();dummy.respawn();place(mc);ticks=0;frames=0;struck=false;shot=false;
    }
    private static void place(MinecraftClient mc) {
        mc.player.refreshPositionAndAngles(anchor.x,anchor.y,anchor.z,0,-9);
        dummy.trainingEntity().refreshPositionAndAngles(anchor.x,anchor.y,anchor.z+5.2,180,0);
    }
    private static void attack(MinecraftClient mc) {
        mc.interactionManager.attackEntity(mc.player,dummy.trainingEntity());
        mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
    }
}
