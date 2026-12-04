/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.rig.log;

import com.blacklist.render.BlacklistLog;

public final class AppLog {
    private final String E;

    private AppLog(String string) {
        this.E = string == null ? "Rig" : "Rig/" + string;
    }

    public static AppLog get(String string) {
        return new AppLog(string);
    }

    public void debug(String string, Object ... objectArray) {
        BlacklistLog.debug(this.E, string, AppLog.t(objectArray));
    }

    public void info(String string, Object ... objectArray) {
        BlacklistLog.info(this.E, string, AppLog.t(objectArray));
    }

    public void warn(String string, Object ... objectArray) {
        BlacklistLog.warn(this.E, string, AppLog.t(objectArray));
    }

    public void error(String string, Object ... objectArray) {
        BlacklistLog.warn(this.E, string, objectArray);
    }

    private static Object[] t(Object[] objectArray) {
        return objectArray == null ? new Object[]{} : objectArray;
    }
}

