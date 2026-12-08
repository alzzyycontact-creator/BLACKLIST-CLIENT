/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.StyleSpriteSource
 *  net.minecraft.text.StyleSpriteSource$Font
 *  net.minecraft.text.Text
 *  net.minecraft.text.Style
 *  net.minecraft.util.Identifier
 *  net.minecraft.text.TextVisitFactory
 *  net.minecraft.text.MutableText
 *  net.minecraft.text.TextColor
 */
package com.blacklist.appearance;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.text.TextVisitFactory;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;

public final class RankTag {
    private static final Set<String> U = Set.of("VIP", "VIP+", "MVP", "MVP+", "MVP++", "YOUTUBE", "YT", "PIG+++", "HELPER", "JRHELPER", "MOD", "MODERATOR", "GM", "GAMEMASTER", "ADMIN", "OWNER", "MOJANG", "EVENTS", "MCP", "STAFF", "MEDIA", "BUILDTEAM", "DEV", "DEVELOPER", "MANAGER", "SRMOD", "SRADMIN", "TRIALMOD", "BUILDER", "PARTNER", "CREATOR", "STREAMER", "VIP++", "ELITE", "LEGEND");
    private static final String A = "\u2605\u2606\u2726\u2727\u272a\u272b\u272c\u272d\u272e\u272f\u2b50\u2730+";
    private static final int E = 128249;
    private static final String J = "\u1d00\u0299\u1d04\u1d05\u1d07\ua730\u0262\u029c\u026a\u1d0a\u1d0b\u029f\u1d0d\u0274\u1d0f\u1d18\u01eb\u0280\ua731\u1d1b\u1d1c\u1d20\u1d21\u028f\u1d22";
    private static final String x = "abcdefghijklmnopqrstuvwyz";
    private final String s;
    private final Identifier e;
    private final TextColor o;
    private final boolean W;
    private final Text r;
    private final String c;

    public RankTag(String string, TextColor textColor, boolean bl) {
        this(string, null, textColor, bl);
    }

    public RankTag(String string, Identifier identifier, TextColor textColor, boolean bl) {
        this.s = string;
        this.e = identifier;
        this.o = textColor;
        this.W = bl;
        this.r = RankTag.parse(string, identifier);
        this.c = this.r.getString();
    }

    public String prefix() {
        return this.s;
    }

    public Identifier font() {
        return this.e;
    }

    public TextColor nameColor() {
        return this.o;
    }

    public boolean brightMessage() {
        return this.W;
    }

    public Text text() {
        return this.r;
    }

    public String plain() {
        return this.c;
    }

    public static String fromAmpersand(String string) {
        StringBuilder stringBuilder = new StringBuilder(string.length());
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c == '&' && i + 1 < string.length() && "0123456789abcdefklmnorABCDEFKLMNOR".indexOf(string.charAt(i + 1)) >= 0) {
                stringBuilder.append('\u00a7');
                continue;
            }
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    static MutableText parse(String string2, Identifier identifier) {
        MutableText mutableText = Text.empty();
        StringBuilder stringBuilder = new StringBuilder();
        Style[] StyleArray = new Style[]{Style.EMPTY};
        StyleSpriteSource.Font font2 = identifier == null ? null : new StyleSpriteSource.Font(identifier);
        Consumer<String> consumer = string -> mutableText.append((Text)Text.literal((String)string).setStyle(font2 == null ? StyleArray[0] : StyleArray[0].withFont((StyleSpriteSource)font2)));
        TextVisitFactory.visitFormatted((String)string2, (Style)Style.EMPTY, (n, style, n2) -> {
            if (!style.equals((Object)StyleArray[0])) {
                if (!stringBuilder.isEmpty()) {
                    consumer.accept(stringBuilder.toString());
                }
                stringBuilder.setLength(0);
                StyleArray[0] = style;
            }
            stringBuilder.appendCodePoint(n2);
            return true;
        });
        if (!stringBuilder.isEmpty()) {
            consumer.accept(stringBuilder.toString());
        }
        return mutableText;
    }

    int rankStart(String string, int n, int n2) {
        boolean bl;
        int n3;
        for (n3 = n; n3 > n2 && string.charAt(n3 - 1) == ' '; --n3) {
        }
        if (n3 == n2) {
            return n;
        }
        String string2 = this.c.strip();
        if (!string2.isEmpty() && n3 - string2.length() >= n2 && string.startsWith(string2, n3 - string2.length())) {
            return n3 - string2.length();
        }
        char c = string.charAt(n3 - 1);
        if (c == ']') {
            int n4 = string.lastIndexOf(91, n3 - 2);
            if (n4 >= n2 && n3 - n4 <= 24 && RankTag.rankWord(string.substring(n4 + 1, n3 - 1))) {
                return n4;
            }
            return n;
        }
        int n5 = string.codePointBefore(n3);
        int n6 = Character.charCount(n5);
        if (n3 - n6 < n2) {
            return n;
        }
        boolean bl2 = bl = n3 - n6 == n2 || string.charAt(n3 - n6 - 1) == ' ';
        if (bl && (n5 == 128249 || n5 <= 65535 && A.indexOf(n5) >= 0 || n5 >= 57344 && n5 <= 63743)) {
            return n3 - n6;
        }
        return n;
    }

    static boolean rankWord(String string) {
        StringBuilder stringBuilder = new StringBuilder(string.length());
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            int n = J.indexOf(c);
            if (n >= 0) {
                c = x.charAt(n);
            }
            if (c == ' ' || c == '_' || c == '-' || c == '.') continue;
            stringBuilder.append(c);
        }
        return U.contains(stringBuilder.toString().toUpperCase(Locale.ROOT));
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object object) {
        if (!(object instanceof RankTag)) return false;
        RankTag rankTag = (RankTag)object;
        if (!rankTag.s.equals(this.s)) return false;
        if (!Objects.equals(rankTag.e, this.e)) return false;
        if (!Objects.equals(rankTag.o, this.o)) return false;
        if (rankTag.W != this.W) return false;
        return true;
    }

    public int hashCode() {
        return Objects.hash(this.s, this.e, this.o, this.W);
    }

    public String toString() {
        return this.c;
    }
}

