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
        StartupPresentation.Layout layout = StartupPresentation.layout(n, n2);
        MainMenuLayout.Box box = layout.glow();
        double d2 = d * startupTransition.logoAlpha(l, bl);
        drawContext.createNewRootLayer();
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.TITLE_ID, box.x(), box.y(), 0.0f, (float)StartupPresentation.GLOW_Y, box.width(), box.height(), 256, 256, 512, StartupPresentation.ATLAS_HEIGHT, ColorUtil.alpha(-1379585, d2 * 0.2));
        MainMenuLayout.Box box2 = layout.logo();
        drawContext.createNewRootLayer();
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)box2.x() + (float)box2.width() / 2.0f, (float)box2.y() + (float)box2.height() / 2.0f);
            drawContext.getMatrices().rotate((float)startupTransition.rotation(l, bl));
            float f = (float)startupTransition.logoScale(l, bl);
            drawContext.getMatrices().scale(f, f);
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.ID, -box2.width() / 2, -box2.height() / 2, 0.0f, 0.0f, box2.width(), box2.height(), 64, 64, 64, 64, ColorUtil.alpha(-1, d2));
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
        MainMenuLayout.Box box3 = layout.title();
        int n3 = startupTransition.characters(l, bl);
        if (n3 > 0) {
            drawContext.createNewRootLayer();
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.TITLE_ID, box3.x(), box3.y(), 0.0f, (float)(n3 * 96), box3.width(), box3.height(), 512, 96, 512, StartupPresentation.ATLAS_HEIGHT, ColorUtil.alpha(-723722, d));
        }
    }
}

