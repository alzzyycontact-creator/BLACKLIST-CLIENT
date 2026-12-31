package com.blacklist.render;

import com.blacklist.gui.menu.LogoBalloonMotion;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.cursor.StandardCursors;
import net.minecraft.util.Identifier;

/** Foil normal-lighting sprite, tether, contact shadow and short-lived burst fragments. */
public final class LogoBalloonRenderer {
    private static final Identifier[] FOIL = {asset("b", false), asset("l", false)};
    private static final Identifier[] REFLECTION = {asset("b", true), asset("l", true)};
    private static Identifier asset(String letter, boolean reflection) {
        return Identifier.of("blacklist-client", "textures/gui/logo-balloon-" + letter + (reflection ? "-reflection" : "") + ".png");
    }
    private LogoBalloonRenderer() { }

    public static void draw(DrawContext ctx, LogoBalloonMotion balloon, int mouseX, int mouseY, boolean motion) {
        int tint = Theme.accent | 0xFF000000;
        int highlight = ColorUtil.mix(tint, 0xFFFFFFFF, .65);
        var letter = balloon.letter();
        int textureWidth = letter.textureWidth(), textureHeight = letter.textureHeight();
        Identifier foil = FOIL[letter.ordinal()], reflection = REFLECTION[letter.ordinal()];
        if (balloon.state() == LogoBalloonMotion.State.POPPED) {
            double progress = Math.min(1, balloon.age() / .55);
            int alpha = (int)(225 * (1-progress));
            for (int i=0; i<22; i++) {
                double direction = i * 2.399963;
                double radius = motion ? (12 + progress * (48 + i%4*9)) : 12;
                int x = (int)(balloon.x() + Math.cos(direction)*radius);
                int y = (int)(balloon.y() + Math.sin(direction)*radius*.6 + progress*progress*18);
                ctx.getMatrices().pushMatrix();
                try {
                    ctx.getMatrices().translate((float)x,(float)y);
                    ctx.getMatrices().rotate((float)(direction + progress*5));
                    ctx.fill(-2,-1,3,2,(alpha<<24) | ((i%3==0 ? highlight : tint) & 0xFFFFFF));
                } finally { ctx.getMatrices().popMatrix(); }
            }
            return;
        }
        float width=(float)balloon.width(), height=(float)balloon.height();
        ctx.getMatrices().pushMatrix();
        try {
            ctx.getMatrices().translate((float)balloon.x(),(float)balloon.y());
            ctx.getMatrices().rotate((float)balloon.angle());
            ctx.getMatrices().scale((float)balloon.stretchX(),(float)balloon.stretchY());
            // A curved string is a depth cue, not part of the clickable silhouette.
            float stringX=width*(float)(letter.knotU()-.5), stringY=height*.46f;
            float previousX=stringX, previousY=stringY;
            for (int i=1;i<=24;i++) {
                float t=i/24f;
                float x=stringX+(float)Math.sin(t*5+(motion?balloon.phase()*1.3:0))*4*t;
                float y=stringY+t*45;
                Render2D.line(ctx,previousX,previousY,x,y,.65f,ColorUtil.alpha(highlight,.55));
                previousX=x; previousY=y;
            }
            ctx.fill((int)stringX-2,(int)stringY-1,(int)stringX+2,(int)stringY+3,highlight);
            int left=Math.round(-width/2), top=Math.round(-height/2);
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED,foil,left+3,top+5,0,0,
                    Math.round(width),Math.round(height),textureWidth,textureHeight,textureWidth,textureHeight,0x66000000);
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED,foil,left,top,0,0,
                    Math.round(width),Math.round(height),textureWidth,textureHeight,textureWidth,textureHeight,tint);
            // Neutral white studio highlights stay luminous rather than inheriting baked violet.
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED,reflection,left,top,0,0,
                    Math.round(width),Math.round(height),textureWidth,textureHeight,textureWidth,textureHeight,0xFFFFFFFF);
        } finally { ctx.getMatrices().popMatrix(); }
        if (balloon.contains(mouseX,mouseY)) ctx.setCursor(balloon.held()?StandardCursors.RESIZE_ALL:StandardCursors.POINTING_HAND);
    }
}
