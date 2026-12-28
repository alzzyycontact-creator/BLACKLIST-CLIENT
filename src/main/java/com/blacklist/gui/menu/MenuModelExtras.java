package com.blacklist.gui.menu;

import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.cosmetic.Pets;
import com.blacklist.cosmetic.CryptoPets;
import com.blacklist.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;

/** Isolated menu renderers: never borrow the world model's animated/posed buffers. */
public final class MenuModelExtras {
    private static final CillopsCharacterBody CHARACTER=new CillopsCharacterBody();
    private static final RenderBatch PET_BATCH=new RenderBatch();
    private static int failedGeneration=-1;
    private MenuModelExtras() { }
    public static double sideSpan() {
        boolean pets=Pets.getInstance()!=null&&Pets.getInstance().isOperational();
        boolean crypto=CryptoPets.getInstance()!=null&&CryptoPets.getInstance().isOperational();
        return pets||crypto?2.6:0;
    }
    public static boolean replacement() {
        PlayerModel p=PlayerModel.getInstance();if(p==null)return false;
        String name=p.previewCharacter();
        if(name==null||failedGeneration==PostEffects.resourceGeneration)return false;
        try {
            CillopsCharacter c=CillopsCharacter.named(name);
            if(c!=null) { CHARACTER.load(c);return CHARACTER.ready(c); }
            if(name.equals("Tung Tung Tung Sahur")) { SahurRenderer.prepare();return SahurRenderer.ready(); }
        } catch(RuntimeException failure) {
            failedGeneration=PostEffects.resourceGeneration;
            BlacklistLog.error("Menu","Model preview unavailable; retaining native skin",failure);
        }
        return false;
    }
    public static void body(MatrixStack matrices,VertexConsumerProvider.Immediate buffers) {
        if(!replacement())return;
        PlayerModel p=PlayerModel.getInstance();
        try {
            CillopsCharacter c=CillopsCharacter.named(p.previewCharacter());
            if(c!=null) CHARACTER.renderMenu(c,matrices,buffers,p.previewScale());
            else SahurRenderer.renderMenu(matrices,buffers,1.8f*p.previewScale());
        } catch(RuntimeException failure) {
            failedGeneration=PostEffects.resourceGeneration;
            BlacklistLog.error("Menu","Player model preview failed; native body restored until resource reload",failure);
        }
    }
    public static void companions(MatrixStack matrices) {
        Pets pets=Pets.getInstance();CryptoPets crypto=CryptoPets.getInstance();
        if((pets==null||!pets.isOperational())&&(crypto==null||!crypto.isOperational()))return;
        MatrixStack pose=new MatrixStack();pose.peek().copy(matrices.peek());
        // World companion geometry uses Y-up; extracted player skins use Y-down, feet at 1.5.
        pose.translate(0,1.5,0);pose.scale(-1,-1,1);
        Render3D render=Render3D.menu(pose,PET_BATCH);
        try {
            if(pets!=null) com.blacklist.loader.features.render.rb.renderMenu(render,pets.menuLook(),VisualClock.time());
            if(crypto!=null&&crypto.isOperational()) {
                var coins=crypto.menuCoins();int count=Math.min(5,coins.size());
                for(int i=0;i<count;i++) {
                    double angle=VisualClock.time()*.6+i*Math.PI*2/Math.max(1,count);
                    BitcoinRenderer.render(render,coins.get(i),new net.minecraft.util.math.Vec3d(Math.cos(angle)*1.25,.85,Math.sin(angle)*.35),new org.joml.Quaternionf().rotateY((float)angle),.32f);
                }
            }
            PET_BATCH.draw();
        } catch(RuntimeException failure) { PET_BATCH.discard();BlacklistLog.error("Menu","Companion preview failed",failure); }
    }
}
