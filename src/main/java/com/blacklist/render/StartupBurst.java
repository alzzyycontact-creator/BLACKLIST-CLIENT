package com.blacklist.render;

import net.minecraft.client.gui.DrawContext;

/** Bounded, non-rotating sonic rings and radial light streaks for the logo impact. */
public final class StartupBurst {
    private StartupBurst() { }
    public static void draw(DrawContext ctx, float cx, float cy, double progress, float reach) {
        if (progress <= 0 || progress >= 1) return;
        double ease = 1 - Math.pow(1 - progress, 3), fade = Math.pow(1 - progress, 2);
        float radius = (float)(12 + reach * ease);
        for (int ring = 0; ring < 3; ring++) {
            float r = radius * (1 - ring * .085f);
            ctx.getMatrices().pushMatrix();
            try {
                ctx.getMatrices().translate(cx, cy).scale(1f, .48f);
                RoundedUi.ring(ctx, -r, -r, r * 2, r * 2, r,
                        ColorUtil.alpha(ring == 0 ? 0xFFE4F4FF : 0xFF9AB8E8, fade * (ring == 0 ? .72 : .16)));
            } finally { ctx.getMatrices().popMatrix(); }
        }
        for (int i = 0; i < 28; i++) {
            double angle = i * Math.PI * 2 / 28;
            float inner = radius * (.7f + (i % 3) * .055f), outer = radius * (1.02f + (i % 4) * .05f);
            Render2D.line(ctx, cx + (float)Math.cos(angle) * inner, cy + (float)Math.sin(angle) * inner * .55f,
                    cx + (float)Math.cos(angle) * outer, cy + (float)Math.sin(angle) * outer * .55f,
                    i % 4 == 0 ? 1.5f : .6f, ColorUtil.alpha(0xFFD3E6FF, fade * .65));
        }
    }
}
