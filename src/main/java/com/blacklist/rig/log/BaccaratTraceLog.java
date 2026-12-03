/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.rig.log;

import com.blacklist.render.BlacklistLog;

public final class BaccaratTraceLog {
    private BaccaratTraceLog() {
    }

    public static void log(String string) {
        if (string == null || string.isBlank()) {
            return;
        }
        BlacklistLog.debug("Rig/Baccarat", "{}", string.replace('\r', ' ').replace('\n', ' '));
    }
}

