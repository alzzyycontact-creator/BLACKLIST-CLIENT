/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.FeatureGroup;
import java.io.IOException;
import java.util.Objects;

public final class RetainedGroup
implements AutoCloseable {
    private final FeatureGroup I;

    public RetainedGroup(FeatureGroup featureGroup) {
        this.I = Objects.requireNonNull(featureGroup);
    }

    public <T> T create(Class<T> clazz) throws IOException, ReflectiveOperationException {
        return this.I.createFactory(clazz);
    }

    @Override
    public void close() {
    }
}

