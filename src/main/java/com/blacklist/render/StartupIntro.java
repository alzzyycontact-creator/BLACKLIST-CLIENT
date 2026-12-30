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
        MainMenuLayout.Box box2 = layout.logo();
        double d2 = d * Math.max(0.35, startupTransition.logoAlpha(l, bl));
        int width = Math.round(box2.width() * 1.8f);
        int height = Math.max(1, Math.round(width * 196f / 506f));
        int x = (n - width) / 2;
        int y = box2.y() + (box2.height() - height) / 2;
        int lift = (int)Math.round(startupTransition.letterOffset(l, bl) * 12);
        drawContext.createNewRootLayer();
        // Exact alpha-bounds of the supplied 512px BL asset. One complete mark
        // stays visible throughout loading, including reduced-motion startup.
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.ID,
                x, y + lift, 3f, 158f, width, height, 506, 196, 512, 512,
                ColorUtil.alpha(0xFFFFFFFF, d2));
        int trackY = layout.title().y() + layout.title().height() + 14;
        drawContext.fill(n / 2 - 58, trackY, n / 2 + 58, trackY + 1, ColorUtil.alpha(0xFF49375F, d));
        int progress = (int)Math.round(116 * Math.min(1, startupTransition.elapsed(l) / StartupTransition.HOLD_UNTIL_MS));
        drawContext.fill(n / 2 - 58, trackY, n / 2 - 58 + progress, trackY + 1, ColorUtil.alpha(0xFFAA7AFF, d));
        MainMenuLayout.Box box3 = layout.title();
        int n3 = startupTransition.characters(l, bl);
        if (n3 > 0) {
            drawContext.createNewRootLayer();
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.TITLE_ID, box3.x(), box3.y(), 0.0f, (float)(n3 * 96), box3.width(), box3.height(), 512, 96, 512, StartupPresentation.ATLAS_HEIGHT, ColorUtil.alpha(-723722, d));
        }
    }
}
