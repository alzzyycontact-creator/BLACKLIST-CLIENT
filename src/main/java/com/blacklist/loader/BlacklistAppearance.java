/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.appearance.AppearanceState;

public interface BlacklistAppearance
extends AutoCloseable {
    public void activate();

    public void deactivate();

    public void importUser(String var1);

    public boolean importing();

    public void reset(String var1);

    public void slim(boolean var1);

    public void select(String var1, boolean var2);

    public AppearanceState local();

    public String status();

    public void report(String var1);

    @Override
    default public void close() {
        this.deactivate();
    }
}

