/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.command.PayCommand
 */
package com.blacklist.loader.features.donut;

import com.blacklist.command.PayCommand;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TextVisitFactory;
import net.minecraft.text.MutableText;

public final class v {
    public static final BigDecimal I = PayCommand.MAX_BALANCE;
    private static final Pattern E = Pattern.compile("(?iu)^[^\\p{L}\\p{N}$]*?(?:money\\s*[:\u00bb|]?\\s*[$\uff04]?\\s*|[$\uff04]\\s*)([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kmbt]?)\\s*$");
    private static final Pattern y = Pattern.compile("(?iu)^\\s*(?:money|balance|cash|[$\uff04])\\s*[:\u00bb|]?\\s*[$\uff04]?\\s*$");
    private static final Pattern V = Pattern.compile("(?iu)^\\s*([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kmbt]?)\\s*$");
    private static final Pattern P = Pattern.compile("(?i)(?:^|[^a-z])(money|balance|cash)(?:$|[^a-z])");
    private static final Pattern x = Pattern.compile("^[\\p{Co} ]+([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kKmMbBtT]?) *$");
    private static final Pattern M = Pattern.compile("^[\\p{Co} ]+$");
    private static final Pattern Z = Pattern.compile("(?imu)^\\h*[$\uff04]\\h*([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kmbt]?)\\h*(?=$|[\u00b7\u2022\u25aa|\u22c5\u25cf])");
    private static final Pattern S = Pattern.compile("(?iu)^\\s*You\\h+have\\h+[$\uff04]\\h*([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kmbt]?)\\s*$");
    private BigDecimal g = BigDecimal.ZERO;

    public void t(BigDecimal bigDecimal) {
        if (bigDecimal.signum() < 0) {
            throw new IllegalArgumentException("Negative fake balance");
        }
        this.g = bigDecimal;
    }

    public BigDecimal E() {
        return this.g;
    }

    public boolean O(BigDecimal bigDecimal) {
        if (bigDecimal.signum() <= 0) {
            throw new IllegalArgumentException("Non-positive payment");
        }
        if (bigDecimal.compareTo(this.g) > 0) {
            return false;
        }
        this.g = this.g.subtract(bigDecimal);
        return true;
    }

    public static boolean n(Text text) {
        return y.matcher(v.z(text).q()).matches();
    }

    public static boolean g(Text text, String string, String string2) {
        String string3 = v.z(text).q();
        return v.n(text) || M.matcher(string3).matches() && (v.x(string, string2) || v.m(text));
    }

    private static boolean x(String string, String string2) {
        return P.matcher(string + " " + string2).find();
    }

    private static String J(Text text) {
        StringBuilder stringBuilder = new StringBuilder();
        text.visit((value, string) -> {
            TextVisitFactory.visitFormatted(string, value, (n2, style, n3) -> {
                stringBuilder.appendCodePoint(n3);
                return true;
            });
            return Optional.empty();
        }, Style.EMPTY);
        return stringBuilder.toString();
    }

    public static Text H(Text text, BigDecimal bigDecimal) {
        if (text == null) {
            return null;
        }
        o o2 = v.z(text);
        Matcher matcher = Z.matcher(o2.q());
        if (!matcher.find()) {
            return text;
        }
        return v.a(text, o2.P().get(matcher.start(1)), o2.P().get(matcher.end(1) - 1) + 1, PayCommand.format((BigDecimal)bigDecimal));
    }

    public static Text Q(Text text, BigDecimal bigDecimal) {
        if (text == null) {
            return null;
        }
        o o2 = v.z(text);
        Matcher matcher = S.matcher(o2.q());
        if (!matcher.matches()) {
            return text;
        }
        return v.a(text, o2.P().get(matcher.start(1)), o2.P().get(matcher.end(1) - 1) + 1, PayCommand.format((BigDecimal)bigDecimal));
    }

    public static MutableText P(MutableText mutableText, BigDecimal bigDecimal) {
        o o2 = v.z(mutableText);
        Matcher matcher = E.matcher(o2.q());
        if (!matcher.matches()) {
            return mutableText;
        }
        return v.a(mutableText, o2.P().get(matcher.start(1)), o2.P().get(matcher.end(1) - 1) + 1, PayCommand.format((BigDecimal)bigDecimal));
    }

    public static MutableText g(MutableText mutableText, BigDecimal bigDecimal, String string, String string2) {
        MutableText mutableText2 = v.P(mutableText, bigDecimal);
        if (mutableText2 != mutableText) {
            return mutableText2;
        }
        o o2 = v.z(mutableText);
        boolean bl = v.x(string, string2);
        if (bl && V.matcher(o2.q()).matches()) {
            return v.E(mutableText, bigDecimal);
        }
        Matcher matcher = x.matcher(o2.q());
        if (!matcher.matches()) {
            return mutableText;
        }
        if (!bl && !v.m(mutableText)) {
            return mutableText;
        }
        return v.a(mutableText, o2.P().get(matcher.start(1)), o2.P().get(matcher.end(1) - 1) + 1, PayCommand.format((BigDecimal)bigDecimal));
    }

    private static boolean m(Text text) {
        boolean[] blArray = new boolean[]{false};
        text.visit((value, string) -> {
            TextVisitFactory.visitFormatted(string, value, (n2, style, n3) -> {
                if (Character.getType(n3) == 18 && style.getColor() != null) {
                    int n4 = style.getColor().getRgb();
                    int n5 = n4 >> 16 & 0xFF;
                    int n6 = n4 >> 8 & 0xFF;
                    int n7 = n4 & 0xFF;
                    if (n6 >= 120 && (double)n6 > (double)n5 * 1.3 && (double)n6 > (double)n7 * 1.3) {
                        blArray[0] = true;
                    }
                }
                return true;
            });
            return Optional.empty();
        }, Style.EMPTY);
        return blArray[0];
    }

    private static o z(Text text) {
        String string = v.J(text);
        StringBuilder stringBuilder = new StringBuilder();
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i2 = 0; i2 < string.length(); ++i2) {
            char c2 = string.charAt(i2);
            if (Character.getType(c2) == 16) continue;
            if (Character.isSpaceChar(c2)) {
                c2 = ' ';
            }
            c2 = switch (c2) {
                case '\u1d0d' -> 'm';
                case '\u1d0f' -> 'o';
                case '\u0274' -> 'n';
                case '\u1d07' -> 'e';
                case '\u028f' -> 'y';
                default -> c2;
            };
            stringBuilder.append(c2);
            arrayList.add(i2);
        }
        return new o(stringBuilder.toString(), arrayList);
    }

    public static MutableText E(MutableText mutableText, BigDecimal bigDecimal) {
        if (v.J(mutableText).isBlank()) {
            return mutableText;
        }
        MutableText mutableText2 = v.P(mutableText, bigDecimal);
        if (mutableText2 != mutableText) {
            return mutableText2;
        }
        return v.a(mutableText, 0, v.J(mutableText).length(), PayCommand.format((BigDecimal)bigDecimal));
    }

    private static MutableText a(Text text, int n2, int n3, String string2) {
        ArrayList<n> arrayList = new ArrayList<>();
        int[] nArray = new int[]{0};
        text.visit((value, string) -> {
            StringBuilder stringBuilder = new StringBuilder();
            Style[] StyleArray = new Style[]{value};
            TextVisitFactory.visitFormatted(string, value, (index, style, codePoint) -> {
                if (!StyleArray[0].equals(style)) {
                    v.s(arrayList, nArray, stringBuilder, StyleArray[0]);
                    StyleArray[0] = style;
                }
                stringBuilder.appendCodePoint(codePoint);
                return true;
            });
            v.s(arrayList, nArray, stringBuilder, StyleArray[0]);
            return Optional.empty();
        }, Style.EMPTY);
        MutableText mutableText = Text.empty();
        boolean bl = false;
        for (n n4 : arrayList) {
            if (n4.P() < n2) {
                v.C(mutableText, n4, n4.P(), Math.min(n2, n4.Q()));
            }
            if (!bl && n4.Q() > n2) {
                mutableText.append(Text.literal(string2).setStyle(n4.Z()));
                bl = true;
            }
            if (n4.Q() <= n3) continue;
            v.C(mutableText, n4, Math.max(n3, n4.P()), n4.Q());
        }
        return mutableText;
    }

    private static void C(MutableText mutableText, n n2, int n3, int n4) {
        if (n4 > n3) {
            mutableText.append(Text.literal(n2.s().substring(n3 - n2.P(), n4 - n2.P())).setStyle(n2.Z()));
        }
    }

    private static void s(List<n> list, int[] nArray, StringBuilder stringBuilder, Style style) {
        if (stringBuilder.isEmpty()) {
            return;
        }
        list.add(new n(nArray[0], nArray[0] + stringBuilder.length(), stringBuilder.toString(), style));
        nArray[0] = nArray[0] + stringBuilder.length();
        stringBuilder.setLength(0);
    }

    private static final class o {
        private final String t;
        private final List<Integer> x;

        private o(String string, List<Integer> list) {
            this.t = string;
            this.x = list;
        }




        public String q() {
            return this.t;
        }

        public List<Integer> P() {
            return this.x;
        }
    }

    private static final class n {
        private final int h;
        private final int u;
        private final String U;
        private final Style c;

        private n(int n2, int n3, String string, Style style) {
            this.h = n2;
            this.u = n3;
            this.U = string;
            this.c = style;
        }




        public int P() {
            return this.h;
        }

        public int Q() {
            return this.u;
        }

        public String s() {
            return this.U;
        }

        public Style Z() {
            return this.c;
        }
    }
}

