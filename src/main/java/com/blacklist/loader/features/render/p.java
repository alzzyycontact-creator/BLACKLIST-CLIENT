/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.a;
import com.blacklist.loader.features.render.ge;
import java.nio.ByteBuffer;

public final class p
extends a {
    public p() {
        super("blacklist_flag", new String[0]);
    }

    @Override
    protected void D(ge ge2, ByteBuffer byteBuffer) {
        p.d(byteBuffer, (float)this.i, ge2.B.exposure(), ge2.B.horizonBlend() ? 1.0f : 0.0f, 0.0f);
    }
}

