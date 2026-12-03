/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.rig.log;

import com.blacklist.render.BlacklistLog;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CardEventLog {
    public static final int CAPACITY = 200;
    private static final DateTimeFormatter N = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Object H = new Object();
    private static final ArrayDeque<String> D = new ArrayDeque();
    private static long k;

    private CardEventLog() {
    }

    public static void record(int n, int n2, int n3) {
        CardEventLog.record("CARD", n, n2, n3);
    }

    public static void record(String string, int n, int n2, int n3) {
        CardEventLog.record(string, n, n2, n3, false);
    }

    public static void record(String string, int n, int n2, int n3, boolean bl) {
        if (n < 1 || n2 < 1 || n3 < 0) {
            return;
        }
        String string2 = CardEventLog.P(string);
        String string3 = CardEventLog.outcome(CardEventLog.cardName(string, n), CardEventLog.cardName(string, n2), true, bl);
        CardEventLog.g("[" + LocalDateTime.now().format(N) + "] [" + string2 + "] " + string3 + "  (map " + n3 + ")");
    }

    public static void game(String string, String string2) {
        if (string2 == null || string2.isBlank()) {
            return;
        }
        CardEventLog.g("[" + LocalDateTime.now().format(N) + "] [" + CardEventLog.P(string) + "] " + string2.replace('\r', ' ').replace('\n', ' '));
    }

    public static String cardName(String string, int n) {
        return "BLACKJACK".equals(CardEventLog.P(string)) && n == 1 ? "Ace" : Integer.toString(n);
    }

    public static String outcome(String string, String string2, boolean bl, boolean bl2) {
        if (!bl) {
            return "Unrigged - Real " + string;
        }
        if (bl2 && !string.equals(string2)) {
            return "[visual] " + (string.equals("Ace") ? "A" : string) + " -> " + (string2.equals("Ace") ? "A" : string2);
        }
        return string.equals(string2) ? "Real " + string : "Real " + string + " -> " + (bl2 ? "Spoofed " : "Rigged ") + string2;
    }

    public static void debug(String string) {
        if (string == null || string.isBlank()) {
            return;
        }
        BlacklistLog.debug("Rig", "{}", string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static List<String> snapshot() {
        Object object = H;
        synchronized (object) {
            return new ArrayList<String>(D);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static long revision() {
        Object object = H;
        synchronized (object) {
            return k;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void clear() {
        Object object = H;
        synchronized (object) {
            D.clear();
            ++k;
        }
    }

    private static String P(String string) {
        if (string == null || string.isBlank()) {
            return "GAME";
        }
        return string.trim().toUpperCase(Locale.ROOT).replace('_', ' ').replaceAll("[^A-Z0-9 /-]", "");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void g(String string) {
        Object object = H;
        synchronized (object) {
            D.addLast(string);
            while (D.size() > 200) {
                D.removeFirst();
            }
            ++k;
        }
        BlacklistLog.info("Rig", "{}", string);
    }
}

