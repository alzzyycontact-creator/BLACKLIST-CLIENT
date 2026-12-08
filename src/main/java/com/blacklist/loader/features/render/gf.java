/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.b7;
import com.blacklist.loader.features.render.b_;
import java.util.random.RandomGenerator;

public final class gf {
    private final double L;

    public gf(RandomGenerator randomGenerator) {
        this.L = randomGenerator.nextDouble() * Math.PI * 2.0;
    }

    public boolean b(b_ b_2, b_[] b_Array, b7 b72, RandomGenerator randomGenerator, double d2, boolean bl) {
        double d3 = b72.x * (b72.o == b7.f.p ? 1.2 : 1.0);
        for (int i2 = 0; i2 < 96; ++i2) {
            double d4 = bl && randomGenerator.nextDouble() < 0.38 ? d2 + randomGenerator.nextGaussian() * 0.9 : (randomGenerator.nextDouble() < 0.45 ? this.L + (double)randomGenerator.nextInt(3) * 2.1 + randomGenerator.nextGaussian() * 0.48 : randomGenerator.nextDouble() * Math.PI * 2.0);
            double d5 = b72.P();
            double d6 = b72.k();
            double d7 = Math.sqrt(d5 * d5 + randomGenerator.nextDouble() * (d6 * d6 - d5 * d5));
            double d8 = Math.sin(d4) * d7;
            double d9 = Math.cos(d4) * d7;
            double d10 = b72.O() + randomGenerator.nextDouble() * (b72.V() - b72.O());
            boolean bl2 = true;
            for (b_ b_3 : b_Array) {
                double d11;
                double d12;
                double d13;
                if (b_3 == b_2 || !b_3.T || !((d13 = d8 - b_3.i) * d13 + (d12 = d10 - b_3.z) * d12 + (d11 = d9 - b_3.A) * d11 < d3 * d3)) continue;
                bl2 = false;
                break;
            }
            if (!bl2) continue;
            b_2.i = d8;
            b_2.z = d10;
            b_2.A = d9;
            return true;
        }
        return false;
    }
}

