/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.rig.log;

import com.blacklist.render.BlacklistLog;

public final class SwapOpenLog {
    private SwapOpenLog() {
    }

    public static void log(String string) {
        if (string == null || string.isBlank()) {
            return;
        }
        BlacklistLog.debug("Rig/Swap", "{}", string.replace('\r', ' ').replace('\n', ' '));
    }
}

