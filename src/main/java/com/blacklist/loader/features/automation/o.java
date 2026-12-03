/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.ElytraPilot
 */
package com.blacklist.loader.features.automation;

import com.blacklist.bot.ElytraPilot;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class o {
    public static final int x = 45;
    public static final List<String> Q = ElytraPilot.PRICE_LIMITS;
    public static final List<String> w = ElytraPilot.TRIP_BUDGETS;
    private static final Pattern y = Pattern.compile("^auction \\(page (\\d+)\\)$");
    private static final Pattern a = Pattern.compile("^\\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kmbt]?)$");
    private static final Pattern p = Pattern.compile("\\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kmbt]?)(?![a-z0-9])");

    private o() {
    }

    public static String M(String string) {
        return "ah " + o.u(string);
    }

    public static String u(a a2) {
        return a2 == com.blacklist.loader.features.automation.o.a.P ? "ah firework rocket" : "ah bottle o' enchanting";
    }

    public static int h(String string) {
        Matcher matcher = y.matcher(o.u(string));
        if (!matcher.matches()) {
            return -1;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        }
        catch (NumberFormatException numberFormatException) {
            return -1;
        }
    }

    public static long a(List<String> list) {
        if (list == null) {
            return -1L;
        }
        long l5 = -1L;
        for (String string : list) {
            Matcher matcher = a.matcher(o.u(string));
            if (!matcher.matches()) continue;
            if (l5 >= 0L) {
                return -1L;
            }
            l5 = o.G(matcher.group(1), matcher.group(2));
            if (l5 >= 0L) continue;
            return -1L;
        }
        return l5;
    }

    public static long B(String string) {
        Matcher matcher = p.matcher(o.u(string));
        return matcher.find() ? o.G(matcher.group(1), matcher.group(2)) : -1L;
    }

    public static long G(String string, String string2) {
        try {
            BigDecimal bigDecimal = new BigDecimal(string.replace(",", ""));
            int n2 = switch (string2) {
                case "k" -> 3;
                case "m" -> 6;
                case "b" -> 9;
                case "t" -> 12;
                default -> 0;
            };
            bigDecimal = bigDecimal.scaleByPowerOfTen(n2);
            if (bigDecimal.signum() < 0 || bigDecimal.compareTo(BigDecimal.valueOf(0x3FFFFFFFFFFFFFFFL)) > 0) {
                return -1L;
            }
            return bigDecimal.setScale(0, RoundingMode.HALF_UP).longValueExact();
        }
        catch (ArithmeticException | NumberFormatException runtimeException) {
            return -1L;
        }
    }

    public static String w(long l5) {
        int n2;
        if (l5 < 0L) {
            return "no limit";
        }
        String[] stringArray = new String[]{"", "K", "M", "B", "T"};
        double d2 = l5;
        for (n2 = 0; d2 >= 1000.0 && n2 < stringArray.length - 1; d2 /= 1000.0, ++n2) {
        }
        String string = n2 == 0 ? Long.toString(l5) : String.format(Locale.ROOT, d2 >= 100.0 ? "%.0f" : "%.1f", d2).replaceAll("\\.0$", "");
        return "$" + string + stringArray[n2];
    }

    public static b D(String string, String string2) {
        if (!"minecraft:arrow".equals(string)) {
            return b.n;
        }
        String string3 = o.u(string2);
        if (string3.equals("next page")) {
            return b.S;
        }
        if (string3.equals("previous page")) {
            return b.G;
        }
        return b.n;
    }

    public static i m(String string, String string2) {
        boolean bl;
        String string3 = o.u(string2);
        if (string3.contains("sell")) {
            return i.A;
        }
        boolean bl2 = bl = string3.contains("cancel") || string3.contains("deny") || string3.contains("decline") || string3.contains("back") || string3.equals("no") || string3.startsWith("no ");
        if (bl) {
            return i.y;
        }
        if (string3.contains("confirm") || string3.equals("yes") || string3.startsWith("yes ") || string3.contains("accept") || string3.contains("buy") || string3.contains("purchase")) {
            return i.r;
        }
        if (string == null) {
            return i.A;
        }
        if (string.equals("minecraft:lime_stained_glass_pane") || string.equals("minecraft:green_stained_glass_pane") || string.equals("minecraft:lime_wool") || string.equals("minecraft:green_wool") || string.equals("minecraft:lime_concrete") || string.equals("minecraft:green_concrete") || string.equals("minecraft:lime_dye") || string.equals("minecraft:emerald_block")) {
            return i.r;
        }
        if (string.equals("minecraft:red_stained_glass_pane") || string.equals("minecraft:red_wool") || string.equals("minecraft:red_concrete") || string.equals("minecraft:barrier") || string.equals("minecraft:red_dye")) {
            return i.y;
        }
        return i.A;
    }

    public static boolean f(String string) {
        String string2 = o.u(string);
        return string2.contains("sure") && string2.contains("buy") && !string2.contains("sell");
    }

    public static boolean e(String string) {
        String string2 = o.u(string);
        return string2.equals("yes") || string2.equals("confirm") || string2.equals("buy");
    }

    public static boolean D(String string) {
        String string2 = o.u(string);
        return string2.equals("no") || string2.equals("cancel");
    }

    public static t q(String string) {
        String string2 = o.u(string);
        if (string2.isEmpty() || string2.contains("whispers") || string2.startsWith("<") || string2.contains(" -> ")) {
            return t.x;
        }
        if (string2.contains("already bought") || string2.contains("already been bought") || string2.contains("no longer available") || string2.contains("no longer exists") || string2.contains("already sold")) {
            return t.U;
        }
        if (string2.contains("not enough money") || string2.contains("don't have enough money") || string2.contains("don\u2019t have enough money") || string2.contains("cannot afford") || string2.contains("can't afford") || string2.contains("insufficient")) {
            return t.y;
        }
        if (string2.contains("inventory is full") || string2.contains("inventory full") || string2.contains("no space")) {
            return t.K;
        }
        if ((string2.contains("bought") || string2.contains("purchased")) && string2.contains("$")) {
            return t.F;
        }
        return t.x;
    }

    public static long O(String string, a a2) {
        boolean bl = a2 == com.blacklist.loader.features.automation.o.a.P;
        return switch (string) {
            case "Cheap" -> {
                if (bl) {
                    yield 35000L;
                }
                yield 320000L;
            }
            case "High" -> {
                if (bl) {
                    yield 150000L;
                }
                yield 700000L;
            }
            default -> bl ? 60000L : 450000L;
        };
    }

    public static long C(String string) {
        return switch (string) {
            case "$500K" -> 500000L;
            case "$1M" -> 1000000L;
            case "$5M" -> 5000000L;
            case "$10M" -> 10000000L;
            case "No Limit" -> -1L;
            default -> 2000000L;
        };
    }

    public static boolean C(long l5, int n2, long l9) {
        if (l5 < 0L || n2 <= 0 || n2 > 64) {
            return false;
        }
        return BigDecimal.valueOf(l5).multiply(BigDecimal.valueOf(64L)).compareTo(BigDecimal.valueOf(l9).multiply(BigDecimal.valueOf(n2))) <= 0;
    }

    public static String u(String string) {
        if (string == null) {
            return "";
        }
        return string.replaceAll("\u00a7.", "").replace('\u00a0', ' ').trim().toLowerCase(Locale.ROOT);
    }

    public static enum a {

        P,
        i;

    }

    public static enum b {

        S,
        G,
        n;

    }

    public static enum i {

        r,
        y,
        A;

    }

    public static enum t {

        x,
        U,
        y,
        K,
        F;

    }
}

