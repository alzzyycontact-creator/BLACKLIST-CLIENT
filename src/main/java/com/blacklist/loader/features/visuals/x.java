/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.PulseRings
 *  com.blacklist.render.RoundedUi
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.PulseRings;
import com.blacklist.render.RoundedUi;
import java.util.ArrayDeque;
import net.minecraft.client.gui.DrawContext;

public final class x
implements PulseRings {
    private final ArrayDeque<Long> n = new ArrayDeque();

    public void queue(long l5, int n2) {
        while (this.n.size() >= n2 && !this.n.isEmpty()) {
            this.n.removeFirst();
        }
        this.n.addLast(l5);
    }

    public void clear() {
        this.n.clear();
    }

    public boolean idle() {
        return this.n.isEmpty();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void draw(DrawContext drawContext, double d2, double d3, long l5, double d4, int n2, double d5, int n3, double d6) {
        this.a(l5, d4);
        int n4 = n2 >>> 24;
        if (this.n.isEmpty() || n4 == 0) {
            return;
        }
        double d7 = Math.hypot(drawContext.getMatrices().m00(), drawContext.getMatrices().m01()) * d6;
        int n5 = Math.max(1, n3 / 2);
        double d8 = 3.0 * d7;
        double d9 = d5 * d7;
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate((float)d2, (float)d3);
            drawContext.getMatrices().scale((float)(1.0 / d7));
            for (long l9 : this.n) {
                int n6;
                double d10 = Math.clamp((double)(l5 - l9) / d4, 0.0, 1.0);
                double d11 = 1.0 - Math.pow(1.0 - d10, 3.0);
                int n7 = (int)Math.round((double)n4 * (1.0 - d10) * (1.0 - d10));
                if (n7 <= 0) continue;
                int n8 = n7 << 24 | n2 & 0xFFFFFF;
                int n9 = (int)Math.round(d8 + (d9 - d8) * d11);
                for (int i2 = 0; i2 < n5 && (n6 = n9 - i2 * 2) >= 2; ++i2) {
                    RoundedUi.ring((DrawContext)drawContext, (float)(-n6), (float)(-n6), (float)(2 * n6), (float)(2 * n6), (float)n6, (int)n8);
                }
            }
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private void a(long l5, double d2) {
        while (!this.n.isEmpty() && (double)(l5 - this.n.peekFirst()) >= d2) {
            this.n.removeFirst();
        }
    }
}

