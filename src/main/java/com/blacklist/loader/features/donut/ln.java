/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ln {
    private static final Pattern b = Pattern.compile("(?i)(?:\\$\\s*|(?:worth|price|cost)\\s*[:~\u2248]?\\s*\\$?\\s*)([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*+([kmbt]?)(?![a-z0-9.,])");
    private static final Pattern y = Pattern.compile("^[^\\p{L}\\p{N}]*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kmbt])(?:\\s*/\\s*[0-9]+)?\\s*$");

    public static int d(int n2) {
        return n2 <= 0 ? 0 : 1 + (n2 - 1) / 64;
    }

    public static boolean z(Iterable<String> iterable) {
        return ln.g(iterable) == e.a;
    }

    public static e g(Iterable<String> iterable) {
        boolean bl = false;
        boolean bl2 = false;
        for (String string : iterable) {
            String string2 = Normalizer.normalize(string, Normalizer.Form.NFKC).replaceAll("\u00a7.", "").replaceAll("[\\p{Z}\\u200B\\uFEFF]", " ").toLowerCase(Locale.ROOT);
            Matcher matcher = b.matcher(string2);
            if (!matcher.find()) {
                matcher = y.matcher(string2);
            }
            matcher.reset();
            while (matcher.find()) {
                Object object;
                int n2 = 0;
                bl = true;
                switch (matcher.group(2)) {
                    case "k": {
                        int n3 = 3;
                        break;
                    }
                    case "m": {
                        int n3 = 6;
                        break;
                    }
                    case "b": {
                        int n3 = 9;
                        break;
                    }
                    case "t": {
                        int n3 = 12;
                        break;
                    }
                    default: {
                        int n3 = n2 = 0;
                    }
                }
                if (((BigDecimal)(object = new BigDecimal(matcher.group(1).replace(",", "")).scaleByPowerOfTen(n2))).compareTo(BigDecimal.valueOf(3000000L)) <= 0) continue;
                return e.q;
            }
            if (!string2.contains("worth") && !string2.contains("price") && !string2.contains("cost") && !string2.contains("$") || b.matcher(string2).find() || y.matcher(string2).matches()) continue;
            bl2 = true;
        }
        return bl && !bl2 ? e.a : e.X;
    }

    public static enum e {

        a,
        q,
        X;

    }
}

