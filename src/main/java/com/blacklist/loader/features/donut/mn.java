/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.ml;
import com.blacklist.loader.features.donut.mt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.MapIdComponent;

@Environment(value=EnvType.CLIENT)
public class mn
extends mt {
    private static final mn eV = new mn();

    private mn() {
    }

    public static mn g() {
        return eV;
    }

    @Override
    public void W(int n2) {
        if (n2 >= 1 && n2 <= 9) {
            super.W(n2);
        }
    }

    @Override
    public void F(int ... nArray) {
        if (nArray == null || nArray.length == 0) {
            this.U();
            return;
        }
        int[] nArray2 = new int[nArray.length];
        int n2 = 0;
        for (int n3 : nArray) {
            if (n3 < 1 || n3 > 9) continue;
            nArray2[n2++] = n3;
        }
        if (n2 == 0) {
            this.U();
            return;
        }
        if (n2 == nArray2.length) {
            super.F(nArray2);
            return;
        }
        int[] nArray3 = new int[n2];
        System.arraycopy(nArray2, 0, nArray3, 0, n2);
        super.F(nArray3);
    }

    @Override
    public int t() {
        int n2 = super.t();
        return n2 >= 1 && n2 <= 9 ? n2 : -1;
    }

    @Override
    public String pendingLabel() {
        int n2 = this.t();
        return n2 == -1 ? "none" : String.valueOf(n2);
    }

    @Override
    public void X(int n2, MapIdComponent mapIdComponent) {
        if (n2 >= 1 && n2 <= 9) {
            super.X(n2, mapIdComponent);
        }
    }

    @Override
    public MapIdComponent d(int n2) {
        return n2 >= 1 && n2 <= 9 ? super.d(n2) : null;
    }

    @Override
    public int w(int n2) {
        return n2 >= 1 && n2 <= 9 ? super.w(n2) : -1;
    }

    @Override
    public void X(int n2, int n3) {
        if (n2 >= 1 && n2 <= 9) {
            super.X(n2, n3);
        }
    }

    @Override
    protected boolean r() {
        return true;
    }

    @Override
    protected boolean G(int n2, int n3) {
        return ml.W().E(this, n2, n3);
    }

    @Override
    protected int M() {
        return 1;
    }

    @Override
    public int J(int n2) {
        return n2 >= 1 && n2 <= 9 ? n2 - 1 : -1;
    }
}

