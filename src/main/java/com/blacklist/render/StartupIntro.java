/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.render;

import com.blacklist.gui.MainMenuLayout;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.StartupBrandTexture;
import com.blacklist.render.StartupPresentation;
import com.blacklist.render.StartupTransition;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;

public final class StartupIntro {
    private static boolean introMarked;
    private StartupIntro() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void draw(DrawContext drawContext, long l, boolean bl) {
        StartupTransition startupTransition = StartupTransition.INSTANCE;
        int n = drawContext.getScaledWindowWidth();
        int n2 = drawContext.getScaledWindowHeight();
        drawContext.fill(0, 0, n, n2, ColorUtil.alpha(-16777216, 1.0 - startupTransition.world(l, bl)));
        double d = startupTransition.brandAlpha(l, bl);
        if (d <= 0.0) {
            return;
        }
        if(!introMarked && com.blacklist.gui.KillFxReview.enabled()) {
            introMarked=true;com.blacklist.gui.ReviewFrameRecorder.mark("intro","BL","STARTUP");
        }
        StartupPresentation.Layout layout = StartupPresentation.layout(n, n2);
        MainMenuLayout.Box box = layout.glow();
        double d2 = d * startupTransition.logoAlpha(l, bl);
        drawContext.createNewRootLayer();
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.TITLE_ID, box.x(), box.y(), 0.0f, (float)StartupPresentation.GLOW_Y, box.width(), box.height(), 256, 256, 512, StartupPresentation.ATLAS_HEIGHT, ColorUtil.alpha(-1379585, d2 * 0.2));
        MainMenuLayout.Box box2 = layout.logo();
        if (bl) StartupBurst.draw(drawContext, n / 2f, box2.y() + box2.height() / 2f,
                (startupTransition.elapsed(l) - 860) / 780.0, Math.min(n, n2) * .55f);
        drawContext.createNewRootLayer();
        int travel = (int)Math.round(box2.width() * 1.35 * startupTransition.letterOffset(l, bl));
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.LEFT_ID, box2.x() - travel, box2.y(), 0.0f, 0.0f, box2.width(), box2.height(), 512, 512, 512, 512, ColorUtil.alpha(-1, d2));
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.RIGHT_ID, box2.x() + travel, box2.y(), 0.0f, 0.0f, box2.width(), box2.height(), 512, 512, 512, 512, ColorUtil.alpha(-1, d2));
        double shine = startupTransition.shineProgress(l, bl);
        if (shine >= 0.0) {
            int x = box2.x() + (int)(shine * box2.width());
            int width = Math.max(2, box2.width() / 18);
            drawContext.enableScissor(box2.x(), box2.y(), box2.x() + box2.width(), box2.y() + box2.height());
            drawContext.fill(x - width, box2.y() + box2.height() * 31 / 100, x + width, box2.y() + box2.height() * 69 / 100, ColorUtil.alpha(0xffffffff, d2 * 0.24));
            drawContext.disableScissor();
        }
        MainMenuLayout.Box box3 = layout.title();
        int n3 = startupTransition.characters(l, bl);
        if (n3 > 0) {
            drawContext.createNewRootLayer();
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.TITLE_ID, box3.x(), box3.y(), 0.0f, (float)(n3 * 96), box3.width(), box3.height(), 512, 96, 512, StartupPresentation.ATLAS_HEIGHT, ColorUtil.alpha(-723722, d));
        }
        if (n3 >= StartupPresentation.TITLE.length()) {
            int waitWidth = Math.max(1, box3.width() * 3 / 4);
            int waitHeight = Math.max(1, waitWidth * 96 / 512);
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.WAIT_ID,
                    (n - waitWidth) / 2, box3.y() + box3.height() + 4, 0.0f, 0.0f,
                    waitWidth, waitHeight, 512, 96, 512, 96, ColorUtil.alpha(-1, d * 0.75));
        }
    }
}

