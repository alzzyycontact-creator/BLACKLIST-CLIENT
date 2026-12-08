/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

@FunctionalInterface
public interface ArmourVisibility
extends AutoCloseable {
    public boolean hides(boolean var1, boolean var2);

    @Override
    default public void close() {
    }
}

