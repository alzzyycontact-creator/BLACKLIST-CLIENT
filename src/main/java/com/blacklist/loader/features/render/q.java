/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.a;
import com.blacklist.loader.features.render.ge;
import java.nio.ByteBuffer;

public final class q
extends a {
    public q() {
        super("caustics", new String[0]);
    }

    @Override
    protected void D(ge ge2, ByteBuffer byteBuffer) {
        this.l(ge2, byteBuffer);
        q.d(byteBuffer, ge2.B.causticScale(), ge2.B.causticIntensity(), ge2.B.causticDistortion(), 0.0f);
    }
}

