/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import java.util.function.Predicate;

public interface RemovalPolicy
extends AutoCloseable {
    public boolean removesStatusFog(Predicate<String> var1);

    public boolean removesNauseaWarp(Predicate<String> var1);

    public boolean blocksSound(String var1, Predicate<String> var2);

    @Override
    default public void close() {
    }
}

