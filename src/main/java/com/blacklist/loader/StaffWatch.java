/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.modules.render.StaffList;
import java.util.List;
import java.util.Set;

public interface StaffWatch
extends AutoCloseable {
    public List<StaffList.Staff> snapshot(Set<String> var1);

    public Alerts tick(List<StaffList.Staff> var1, Set<String> var2);

    public void reset();

    @Override
    default public void close() {
        this.reset();
    }

    public record Alerts(List<String> online, List<String> joined, List<String> left, List<String> vanished) {
    }
}

