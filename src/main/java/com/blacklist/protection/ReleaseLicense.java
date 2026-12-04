/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.protection;

public final class ReleaseLicense {
    private ReleaseLicense() {
    }

    public static boolean verify(String string, String string2, String string3, String string4, String string5, String string6, String string7, byte[] byArray) {
        return true;
    }

    public static boolean active() {
        return true;
    }

    public static String releaseId() {
        return "";
    }

    public static int protocolVersion() {
        return 1;
    }

    public static String prepare() {
        return "";
    }

    public static void clear() {
    }

    public static boolean activation(int n) {
        return n == 31;
    }

    public static final class ActivationDeferred
    extends RuntimeException {
        public ActivationDeferred() {
            super("Authorization changed before module activation", null, false, false);
        }
    }
}

