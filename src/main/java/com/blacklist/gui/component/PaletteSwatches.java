/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.component;

import com.blacklist.gui.component.Component;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GlassUi;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.DrawContext;

public final class PaletteSwatches
extends Component {
    private static final int[] P = new int[]{-15198181, -1096636, -429290, -1395960, -14498466, -16337196, -12877066, -5745161, -1292135};
    private final IntConsumer n;
    private int O;

    public PaletteSwatches(IntConsumer intConsumer) {
        this.n = intConsumer;
        this.height = 18;
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        int n3 = Math.max(1, this.width / P.length);
        int n4 = Math.min(12, n3 - 1);
        for (int i = 0; i < P.length; ++i) {
            int n5 = this.x + i * n3;
            GlassUi.round(drawContext, n5, this.y + 2, n4, n4, 4, P[i]);
            RoundedUi.rim(drawContext, n5, this.y + 2, n4, n4, 4.0f, ColorUtil.fade(Theme.EDGE, 1.6), ColorUtil.fade(Theme.EDGE_LOW, 2.0));
            if (Theme.accent == P[i]) {
                RoundedUi.ring(drawContext, n5 - 2, this.y, n4 + 4, n4 + 4, 6.0f, ColorUtil.alpha(Theme.TEXT, 0.8));
            }
            if (!this.focused || !this.keyboardFocus || this.O != i) continue;
            GlassUi.focus(drawContext, n5 - 2, this.y, n4 + 4, n4 + 4, 6);
        }
    }

    @Override
    public boolean click(double d, double d2, int n) {
        if (n != 0 || !this.contains(d, d2)) {
            return false;
        }
        this.O = Math.clamp((long)((int)(d - (double)this.x) / Math.max(1, this.width / P.length)), 0, P.length - 1);
        this.n.accept(P[this.O]);
        return true;
    }

    @Override
    public boolean key(int n) {
        if (n != 263 && n != 262 && n != 32 && n != 257) {
            return false;
        }
        this.O = Math.floorMod(this.O + (n == 263 ? -1 : (n == 262 ? 1 : 0)), P.length);
        this.n.accept(P[this.O]);
        return true;
    }
}

