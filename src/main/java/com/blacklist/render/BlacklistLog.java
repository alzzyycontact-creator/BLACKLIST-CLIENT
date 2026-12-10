/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.slf4j.helpers.FormattingTuple
 *  org.slf4j.helpers.MessageFormatter
 */
package com.blacklist.render;

import com.blacklist.platform.ClientVersion;
import com.blacklist.platform.Diagnostics;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MessageFormatter;

public final class BlacklistLog {
    private static final Logger K = LoggerFactory.getLogger((String)"Blacklist");
    private static final Set<String> e = new HashSet<String>();
    private static final boolean I = BlacklistLog.q();
    private static final Pattern X = Pattern.compile("\\b\\d{1,3}(?:\\.\\d{1,3}){3}(?::\\d{1,5})?\\b|\\[[0-9A-Fa-f:]{2,}\\](?::\\d{1,5})?|\\bhttps?://\\S+");

    private static boolean q() {
        if (Boolean.getBoolean("blacklist.debug")) {
            return false;
        }
        try {
            return "protected".equals(ClientVersion.FLAVOR);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    public static boolean quiet() {
        return I;
    }

    public static void info(String string, String string2, Object ... objectArray) {
        Diagnostics.logLevel(string, "Info", null);
        if (I) {
            K.debug("[Blacklist/" + string + "] " + string2, objectArray);
        } else {
            K.info("[Blacklist/" + string + "] " + string2, objectArray);
        }
    }

    public static void debug(String string, String string2, Object ... objectArray) {
        if (Boolean.getBoolean("blacklist.debug")) {
            BlacklistLog.info(string, string2, objectArray);
        } else {
            K.debug("[Blacklist/" + string + "] " + string2, objectArray);
        }
    }

    public static void warn(String string, String string2, Object ... objectArray) {
        Diagnostics.logLevel(string, "Warning", null);
        if (I) {
            K.warn("[Blacklist/" + string + "] " + BlacklistLog.releaseText(string2, objectArray, null));
        } else {
            K.warn("[Blacklist/" + string + "] " + string2, objectArray);
        }
    }

    public static void error(String string, String string2, Throwable throwable) {
        Diagnostics.logLevel(string, "Error", throwable);
        if (I) {
            K.error("[Blacklist/" + string + "] " + BlacklistLog.releaseText(string2, new Object[0], throwable));
        } else {
            K.error("[Blacklist/" + string + "] " + string2, throwable);
        }
    }

    public static void once(String string, String string2, Throwable throwable) {
        if (e.add(string + string2)) {
            BlacklistLog.error(string, string2, throwable);
        }
    }

    public static String releaseText(String string, Object[] objectArray, Throwable throwable) {
        FormattingTuple formattingTuple = MessageFormatter.arrayFormat((String)string, (Object[])objectArray);
        Throwable throwable2 = throwable != null ? throwable : formattingTuple.getThrowable();
        Object object = formattingTuple.getMessage();
        if (throwable2 != null) {
            object = (String)object + " (" + throwable2.getClass().getSimpleName() + ")";
        }
        return Diagnostics.redact(X.matcher((CharSequence)object).replaceAll("[address]"));
    }
}

