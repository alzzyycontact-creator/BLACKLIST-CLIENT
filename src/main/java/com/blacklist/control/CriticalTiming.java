/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.control;

public final class CriticalTiming {
    public static Phase evaluate(int n, boolean bl, boolean bl2) {
        if (!bl || n < 0 || n > 20) {
            return Phase.CANCEL;
        }
        return bl2 ? Phase.READY : Phase.WAIT;
    }

    private CriticalTiming() {
    }

    public static enum Phase {

        CANCEL,
        WAIT,
        READY;

    }
}

