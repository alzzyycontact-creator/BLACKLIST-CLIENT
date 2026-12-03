/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.modules.render.WorldColor;

public interface WorldGrade
extends AutoCloseable {
    public void impact(int var1);

    public void render(WorldColor var1, boolean var2);

    public void reset();

    @Override
    public void close();
}

