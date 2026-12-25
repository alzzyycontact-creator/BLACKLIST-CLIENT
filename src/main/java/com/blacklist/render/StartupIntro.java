package com.blacklist.render;

import com.blacklist.gui.MainMenuLayout;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;

/**
 * Opening screen ("BL Monogram Reveal"), redesigned from scratch:
 * violet-black gradient backdrop, the split BL mark slams together with a
 * small overshoot bounce inside a breathing glow pulse and a light burst,
 * the wordmark types in with a rise, then an accent line draws under it
 * while a slim load bar fills. Falls away through StartupTransition's
 * existing brand/world fades so input release timing is unchanged.
 */
public final class StartupIntro {
    private static boolean introMarked;
    private static final int GRAD_TOP = 0xFF150C2B;
    private static final int GRAD_BOTTOM = 0xFF040208;
    private static final int ACCENT = 0xFF8B5CF6;

    private StartupIntro() {
    }

    public static void draw(DrawContext drawContext, long l, boolean bl) {
        StartupTransition st = StartupTransition.INSTANCE;
        int w = drawContext.getScaledWindowWidth();
        int h = drawContext.getScaledWindowHeight();
        double world = st.world(l, bl);
        drawContext.fill(0, 0, w, h, ColorUtil.alpha(0xFF000000, 1.0 - world));
        double brand = st.brandAlpha(l, bl);
        if (brand <= 0.0) {
            return;
        }
        if (!introMarked && com.blacklist.gui.KillFxReview.enabled()) {
            introMarked = true;
            com.blacklist.gui.ReviewFrameRecorder.mark("intro", "BL", "STARTUP");
        }
        double elapsed = st.elapsed(l);
        // Backdrop gradient, blended out as the destination reveals.
        double gradAlpha = brand * (1.0 - world);
        if (gradAlpha > 0.01) {
            for (int y = 0; y < h; y += 3) {
                double p = (double)y / Math.max(1, h);
                drawContext.fill(0, y, w, Math.min(h, y + 3), ColorUtil.alpha(lerpColor(GRAD_TOP, GRAD_BOTTOM, p), gradAlpha));
            }
        }
        StartupPresentation.Layout layout = StartupPresentation.layout(w, h);
        MainMenuLayout.Box logo = layout.logo();
        MainMenuLayout.Box title = layout.title();
        float cx = logo.x() + logo.width() / 2.0f;
        float cy = logo.y() + logo.height() / 2.0f;
        double logoAlpha = brand * st.logoAlpha(l, bl);

        // Breathing glow pulse behind the mark.
        double pulse = StartupTransition.smooth(elapsed / 1400.0);
        double gs = 1.0 + 0.55 * pulse;
        int gw = (int)Math.round(logo.width() * 2.4 * gs);
        int gh = (int)Math.round(logo.width() * 2.4 * gs);
        drawContext.createNewRootLayer();
        drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.TITLE_ID,
                (int)cx - gw / 2, (int)cy - gh / 2, 0.0f, (float)StartupPresentation.GLOW_Y,
                gw, gh, 256, 256, 512, StartupPresentation.ATLAS_HEIGHT,
                ColorUtil.alpha(0xFF7C4DFF, logoAlpha * 0.20 * (1.0 - pulse * 0.65)));

        // Light burst timed to the letter slam.
        if (bl) {
            StartupBurst.draw(drawContext, cx, cy, (elapsed - 300.0) / 700.0, Math.min(w, h) * 0.55f);
        }

        // Split mark: scale-in with travel + overshoot settle.
        double scale = st.logoScale(l, bl);
        int travel = (int)Math.round(logo.width() * 1.35 * st.letterOffset(l, bl));
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(cx, cy);
            drawContext.getMatrices().scale((float)scale, (float)scale);
            drawContext.getMatrices().translate(-cx, -cy);
            drawContext.createNewRootLayer();
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.LEFT_ID,
                    logo.x() - travel, logo.y(), 0.0f, 0.0f, logo.width(), logo.height(), 512, 512, 512, 512,
                    ColorUtil.alpha(-1, logoAlpha));
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.RIGHT_ID,
                    logo.x() + travel, logo.y(), 0.0f, 0.0f, logo.width(), logo.height(), 512, 512, 512, 512,
                    ColorUtil.alpha(-1, logoAlpha));
        } finally {
            drawContext.getMatrices().popMatrix();
        }

        // Shine sweep across the assembled mark.
        double shine = st.shineProgress(l, bl);
        if (shine >= 0.0) {
            int sx = logo.x() + (int)(shine * logo.width());
            int sw = Math.max(2, logo.width() / 18);
            drawContext.enableScissor(logo.x(), logo.y(), logo.x() + logo.width(), logo.y() + logo.height());
            drawContext.fill(sx - sw, logo.y() + logo.height() * 31 / 100, sx + sw, logo.y() + logo.height() * 69 / 100,
                    ColorUtil.alpha(0xFFFFFFFF, logoAlpha * 0.24));
            drawContext.disableScissor();
        }

        // Wordmark types in, rising a few pixels as it settles.
        int chars = st.characters(l, bl);
        if (chars > 0) {
            double rise = StartupTransition.smooth((elapsed - StartupTransition.TYPE_START_MS) / 450.0);
            int ty = title.y() + (int)Math.round((1.0 - rise) * 7.0);
            drawContext.createNewRootLayer();
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.TITLE_ID,
                    title.x(), ty, 0.0f, (float)(chars * 96), title.width(), title.height(), 512, 96, 512,
                    StartupPresentation.ATLAS_HEIGHT, ColorUtil.alpha(-723722, brand));
        }

        if (chars >= StartupPresentation.TITLE.length()) {
            double typeDoneAt = StartupTransition.TYPE_START_MS + (double)StartupPresentation.TITLE.length() * StartupTransition.CHARACTER_MS;
            // Accent line draws itself under the finished wordmark.
            double lineP = StartupTransition.smooth((elapsed - typeDoneAt) / 500.0);
            int lineW = (int)(title.width() * 0.72 * lineP);
            int lineX = (w - lineW) / 2;
            int lineY = ty(title) + 6;
            if (lineW > 0) {
                drawContext.fill(lineX, lineY, lineX + lineW, lineY + 2, ColorUtil.alpha(ACCENT, brand * 0.85 * lineP));
            }
            // Slim load bar with a travelling shine head.
            int barW = Math.max(60, title.width() * 2 / 5);
            int barX = (w - barW) / 2;
            int barY = lineY + 9;
            drawContext.fill(barX, barY, barX + barW, barY + 3, ColorUtil.alpha(0xFF3A2B58, brand * 0.9));
            double fillP = Math.clamp(elapsed / (double)StartupTransition.HOLD_UNTIL_MS, 0.0, 1.0);
            int filled = (int)(barW * fillP);
            if (filled > 0) {
                drawContext.fill(barX, barY, barX + filled, barY + 3, ColorUtil.alpha(ACCENT, brand));
            }
            double headCycle = (elapsed / 900.0) % 1.0;
            int headX = barX + (int)(headCycle * (barW + 24)) - 12;
            int hx1 = Math.max(barX, headX);
            int hx2 = Math.min(barX + barW, headX + 12);
            if (hx2 > hx1) {
                drawContext.fill(hx1, barY, hx2, barY + 3, ColorUtil.alpha(0xFFCDBEFF, brand * 0.55));
            }
            // Waiting pose under the bar.
            int waitWidth = Math.max(1, barW * 3 / 4);
            int waitHeight = Math.max(1, waitWidth * 96 / 512);
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, StartupBrandTexture.WAIT_ID,
                    (w - waitWidth) / 2, barY + 8, 0.0f, 0.0f, waitWidth, waitHeight, 512, 96, 512, 96,
                    ColorUtil.alpha(-1, brand * 0.75 * lineP));
        }
    }

    private static int ty(MainMenuLayout.Box title) {
        return title.y() + title.height();
    }

    private static int lerpColor(int a, int b, double p) {
        int r = (int)Math.round(((a >> 16) & 0xFF) * (1.0 - p) + ((b >> 16) & 0xFF) * p);
        int g = (int)Math.round(((a >> 8) & 0xFF) * (1.0 - p) + ((b >> 8) & 0xFF) * p);
        int bl2 = (int)Math.round((a & 0xFF) * (1.0 - p) + (b & 0xFF) * p);
        return 0xFF000000 | (r << 16) | (g << 8) | bl2;
    }
}
