/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.control;

public final class WorldSession {
    private Object W;
    private Object y;
    private boolean c;

    public boolean changed(Object object, Object object2, boolean bl) {
        boolean bl2 = this.W != object || this.y != object2 || this.c != bl;
        this.W = object;
        this.y = object2;
        this.c = bl;
        return bl2;
    }
}

