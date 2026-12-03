/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.command;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.function.Consumer;

public final class PayCommand {
    private static final BigDecimal k = new BigDecimal("9000000000000000");
    private static final String a = "Usage: /pay <player> <amount>, e.g. /pay Alex 1.5m";
    public static final BigDecimal MAX_BALANCE = new BigDecimal("10000000000000");

    private PayCommand() {
    }

    public static boolean isPayment(String string) {
        int n;
        if (string == null) {
            return false;
        }
        String string2 = string.strip();
        if (string2.startsWith("/")) {
            string2 = string2.substring(1);
        }
        for (n = 0; n < string2.length() && !Character.isWhitespace(string2.charAt(n)); ++n) {
        }
        String string3 = string2.substring(0, n).toLowerCase(Locale.ROOT);
        return string3.equals("pay") || string3.matches("[a-z0-9_.-]+:pay");
    }

    public static Attempt parse(String string) {
        BigDecimal bigDecimal;
        int n = 0;
        String[] stringArray;
        if (string == null) {
            return new Attempt(null, null, a);
        }
        String string2 = string.strip();
        if (string2.startsWith("/")) {
            string2 = string2.substring(1);
        }
        if ((stringArray = string2.split("(?U)\\s+")).length != 3 || !PayCommand.isPayment(string2)) {
            return new Attempt(null, null, a);
        }
        if (!stringArray[1].matches("[A-Za-z0-9_]{1,16}")) {
            return new Attempt(null, null, "Use a Minecraft player name (1 to 16 letters, digits or underscores).");
        }
        String string3 = stringArray[2];
        if (string3.length() > 40 || !string3.matches("\\$?(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+)(?:\\.[0-9]{1,6})?[kKmMbBtT]?")) {
            return new Attempt(null, null, "Use a positive amount with optional commas and k, m, b or t.");
        }
        String string4 = string3.replace("$", "").replace(",", "").toLowerCase(Locale.ROOT);
        switch (string4.charAt(string4.length() - 1)) {
            case 'k': {
                int n2 = 3;
                break;
            }
            case 'm': {
                int n2 = 6;
                break;
            }
            case 'b': {
                int n2 = 9;
                break;
            }
            case 't': {
                int n2 = 12;
                break;
            }
            default: {
                int n2 = n = 0;
            }
        }
        if (n != 0) {
            string4 = string4.substring(0, string4.length() - 1);
        }
        if ((bigDecimal = new BigDecimal(string4).scaleByPowerOfTen(n).stripTrailingZeros()).signum() <= 0 || bigDecimal.compareTo(k) > 0 || bigDecimal.scale() > 2) {
            return new Attempt(null, null, "Amount must be positive, at most 9 quadrillion, with at most two decimal places after expansion.");
        }
        return new Attempt(stringArray[1], bigDecimal, null);
    }

    public static boolean intercept(boolean bl, String string, Consumer<Attempt> consumer, Consumer<RuntimeException> consumer2) {
        if (!bl || !PayCommand.isPayment(string)) {
            return false;
        }
        try {
            consumer.accept(PayCommand.parse(string));
        }
        catch (RuntimeException runtimeException) {
            try {
                consumer2.accept(runtimeException);
            }
            catch (RuntimeException runtimeException2) {
                // empty catch block
            }
        }
        return true;
    }

    public static BigDecimal parseBalance(String string) {
        String string2;
        String string3 = string2 = string == null ? "" : string.strip();
        if (string2.matches("\\$?0+(?:\\.0+)?[kKmMbBtT]?")) {
            return BigDecimal.ZERO;
        }
        Attempt attempt = PayCommand.parse("pay Local " + string2);
        if (!attempt.valid()) {
            throw new IllegalArgumentException("Enter an amount from 0 to 10T, e.g. 10T, 1B or 61.4.");
        }
        if (attempt.amount().compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException("Fake balance must be between 0 and 10T.");
        }
        return attempt.amount();
    }

    public static String format(BigDecimal bigDecimal) {
        String string = "";
        int n = 0;
        if (bigDecimal.compareTo(BigDecimal.valueOf(1000000000000L)) >= 0) {
            n = 12;
            string = "T";
        } else if (bigDecimal.compareTo(BigDecimal.valueOf(1000000000L)) >= 0) {
            n = 9;
            string = "B";
        } else if (bigDecimal.compareTo(BigDecimal.valueOf(1000000L)) >= 0) {
            n = 6;
            string = "M";
        } else if (bigDecimal.compareTo(BigDecimal.valueOf(1000L)) >= 0) {
            n = 3;
            string = "k";
        }
        return bigDecimal.scaleByPowerOfTen(-n).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + string;
    }

    public record Attempt(String player, BigDecimal amount, String error) {
        public boolean valid() {
            return this.error == null;
        }
    }
}

