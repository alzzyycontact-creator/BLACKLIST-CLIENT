/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.ge;
import java.io.IOException;

public interface wd
extends AutoCloseable {
    public void k(ge var1) throws IOException;

    public void reload();

    @Override
    public void close();
}

