/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Formatting
 *  net.minecraft.text.Text
 *  net.minecraft.text.Style
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.text.TextVisitFactory
 *  net.minecraft.text.MutableText
 *  net.minecraft.text.TextColor
 *  net.minecraft.text.StringVisitable
 */
package com.blacklist.appearance;

import com.blacklist.appearance.RankTag;
import com.blacklist.appearance.SkinOverrides;
import com.blacklist.render.BlacklistLog;
import java.io.Serializable;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.TextVisitFactory;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;
import net.minecraft.text.StringVisitable;

public final class DisplayNames {
    private static Map<String, String> t = Map.of();
    private static RankTag P;
    private static Object X;
    private static long o;
    private static final ReferenceQueue<StringVisitable> J;
    private static final Set<IdentityRef> V;
    private static final TextColor O;
    private static final TextColor r;

    public static long generation() {
        return o;
    }

    public static void refresh() {
        Reference<? extends StringVisitable> reference;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        HashMap<String, String> hashMap = new HashMap<String, String>();
        RankTag rankTag = null;
        if (minecraftClient.world != null && SkinOverrides.namesActive()) {
            String alias = SkinOverrides.alias(minecraftClient.getSession().getUuidOrNull(), minecraftClient.getSession().getUsername());
            rankTag = SkinOverrides.rank(minecraftClient.getSession().getUuidOrNull());
            DisplayNames.S(hashMap, minecraftClient.getSession().getUsername(), alias, rankTag != null);
            if (minecraftClient.player != null) {
                DisplayNames.S(hashMap, minecraftClient.player.getGameProfile().name(), alias, rankTag != null);
            }
            if (minecraftClient.getNetworkHandler() != null) {
                for (var entry : minecraftClient.getNetworkHandler().getPlayerList()) {
                    UUID pid = entry.getProfile().id();
                    String pname = entry.getProfile().name();
                    if (pid == null || pname == null || pname.isEmpty()) continue;
                    String otherAlias = SkinOverrides.alias(pid, pname);
                    if (!otherAlias.isEmpty()) {
                        DisplayNames.S(hashMap, pname, otherAlias, false);
                    }
                }
            }
        }
        DisplayNames.update(minecraftClient.world, hashMap, rankTag);
        reference = J.poll();
        while (reference != null) {
            V.remove(reference);
            reference = J.poll();
        }
    }

    static void update(Object object, Map<String, String> map) {
        DisplayNames.update(object, map, null);
    }

    static void update(Object object, Map<String, String> map, RankTag rankTag) {
        if (X != object || !map.equals(t) || !Objects.equals(rankTag, P)) {
            X = object;
            t = Map.copyOf(map);
            P = rankTag;
            ++o;
            V.clear();
            BlacklistLog.debug("Appearance", "Display aliases refreshed: {} participants, rank {}; chat will reflow", t.size(), P == null ? "none" : "'" + P.plain() + "'");
        }
    }

    private static void S(Map<String, String> map, String string, String string2, boolean bl) {
        if (!string2.isEmpty() && !string.equals(string2)) {
            map.put(string.toLowerCase(Locale.ROOT), string2);
        } else if (bl) {
            map.put(string.toLowerCase(Locale.ROOT), string);
        }
    }

    public static Text display(Text text2) {
        return (Text)DisplayNames.display((StringVisitable)text2);
    }

    public static StringVisitable display(StringVisitable stringVisitable) {
        if (t.isEmpty() || !SkinOverrides.namesActive() || MinecraftClient.getInstance().world == null) {
            return stringVisitable;
        }
        return DisplayNames.apply(stringVisitable);
    }

    static StringVisitable apply(StringVisitable stringVisitable) {
        if (V.contains(new IdentityRef(stringVisitable, null))) {
            return stringVisitable;
        }
        Text text2 = DisplayNames.rewrite(stringVisitable, t, P);
        if (text2 != stringVisitable) {
            V.add(new IdentityRef((StringVisitable)text2, J));
        }
        return text2;
    }

    public static Text player(UUID uUID, String string, Text text2) {
        String string2 = SkinOverrides.alias(uUID, string);
        RankTag rankTag = SkinOverrides.rank(uUID);
        if (string2.isEmpty() && rankTag == null) {
            return text2;
        }
        Text text3 = DisplayNames.rewrite((StringVisitable)text2, Map.of(string.toLowerCase(Locale.ROOT), string2.isEmpty() ? string : string2), rankTag);
        if (text3 != text2) {
            V.add(new IdentityRef((StringVisitable)text3, J));
        }
        return text3;
    }

    public static Text rewrite(StringVisitable stringVisitable, Map<String, String> map) {
        return DisplayNames.rewrite(stringVisitable, map, null);
    }

    static Text rewrite(StringVisitable stringVisitable, Map<String, String> map, RankTag rankTag) {
        if (map.isEmpty()) {
            return DisplayNames.L(stringVisitable);
        }
        String string = stringVisitable.getString();
        List<Run> list = null;
        if (string.indexOf(167) >= 0) {
            list = DisplayNames.r(stringVisitable);
            StringBuilder sb = new StringBuilder();
            for (Run run : list) {
                sb.append(run.text());
            }
            string = sb.toString();
        }
        ArrayList<Replacement> serializable = new ArrayList<Replacement>();
        int n = 0;
        while (n < string.length()) {
            if (!DisplayNames.K(string.charAt(n))) {
                ++n;
                continue;
            }
            int n2 = n;
            while (n < string.length() && DisplayNames.K(string.charAt(n))) {
                ++n;
            }
            String string2 = map.get(string.substring(n2, n).toLowerCase(Locale.ROOT));
            if (string2 == null || rankTag == null && string2.equals(string.substring(n2, n))) continue;
            serializable.add(new Replacement(n2, n, string2));
        }
        if (serializable.isEmpty()) {
            return DisplayNames.L(stringVisitable);
        }
        if (list == null) {
            list = DisplayNames.r(stringVisitable);
        }
        MutableText mutableText = Text.empty();
        int n3 = 0;
        boolean bl = false;
        Iterator<Replacement> iterator = serializable.iterator();
        while (iterator.hasNext()) {
            Replacement replacement = iterator.next();
            int n4 = replacement.start();
            if (rankTag != null) {
                n4 = rankTag.rankStart(string, replacement.start(), n3);
            }
            DisplayNames.a(mutableText, list, n3, n4, bl);
            Style style2 = Style.EMPTY;
            for (Run run : list) {
                if (run.start() > replacement.start() || run.end() <= replacement.start()) continue;
                style2 = run.style();
                break;
            }
            if (rankTag != null) {
                mutableText.append((Text)rankTag.text().copy()).append((Text)Text.literal((String)" "));
                if (rankTag.nameColor() != null) {
                    style2 = style2.withColor(rankTag.nameColor());
                }
                bl = rankTag.brightMessage() && n4 == replacement.start() && string.startsWith(":", replacement.end());
            }
            mutableText.append((Text)Text.literal((String)replacement.name()).setStyle(style2));
            n3 = replacement.end();
        }
        DisplayNames.a(mutableText, list, n3, string.length(), bl);
        return mutableText;
    }

    private static List<Run> r(StringVisitable stringVisitable) {
        ArrayList<Run> arrayList = new ArrayList<Run>();
        int[] nArray = new int[]{0};
        stringVisitable.visit((value, string) -> {
            if (string.indexOf(167) < 0) {
                arrayList.add(new Run(nArray[0], nArray[0] + string.length(), value, string));
                nArray[0] = nArray[0] + string.length();
            } else {
                StringBuilder stringBuilder = new StringBuilder();
                Style[] StyleArray = new Style[]{value};
                TextVisitFactory.visitFormatted((String)string, (Style)value, (n, style2, n2) -> {
                    if (!style2.equals((Object)StyleArray[0])) {
                        DisplayNames.p(arrayList, nArray, StyleArray[0], stringBuilder);
                        StyleArray[0] = style2;
                    }
                    stringBuilder.appendCodePoint(n2);
                    return true;
                });
                DisplayNames.p(arrayList, nArray, StyleArray[0], stringBuilder);
            }
            return Optional.empty();
        }, Style.EMPTY);
        return arrayList;
    }

    private static void p(List<Run> list, int[] nArray, Style style2, StringBuilder stringBuilder) {
        if (stringBuilder.isEmpty()) {
            return;
        }
        String string = stringBuilder.toString();
        list.add(new Run(nArray[0], nArray[0] + string.length(), style2, string));
        nArray[0] = nArray[0] + string.length();
        stringBuilder.setLength(0);
    }

    private static Text L(StringVisitable stringVisitable) {
        if (stringVisitable instanceof Text) {
            Text text2 = (Text)stringVisitable;
            return text2;
        }
        MutableText mutableText = Text.empty();
        stringVisitable.visit((style2, string) -> {
            mutableText.append((Text)Text.literal((String)string).setStyle(style2));
            return Optional.empty();
        }, Style.EMPTY);
        return mutableText;
    }

    private static void a(MutableText mutableText, List<Run> list, int n, int n2, boolean bl) {
        for (Run run : list) {
            int n3;
            int n4 = Math.max(n, run.start());
            if (n4 >= (n3 = Math.min(n2, run.end()))) continue;
            Style style2 = bl && O.equals((Object)run.style().getColor()) ? run.style().withColor(r) : run.style();
            mutableText.append((Text)Text.literal((String)run.text().substring(n4 - run.start(), n3 - run.start())).setStyle(style2));
        }
    }

    private static boolean K(char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_';
    }

    static {
        J = new ReferenceQueue();
        V = new HashSet<IdentityRef>();
        O = TextColor.fromFormatting((Formatting)Formatting.GRAY);
        r = TextColor.fromFormatting((Formatting)Formatting.WHITE);
    }

    private static final class IdentityRef
    extends WeakReference<StringVisitable> {
        private final int S;

        IdentityRef(StringVisitable stringVisitable, ReferenceQueue<StringVisitable> referenceQueue) {
            super(stringVisitable, referenceQueue);
            this.S = System.identityHashCode(stringVisitable);
        }

        public int hashCode() {
            return this.S;
        }

        /*
         * Enabled force condition propagation
         * Lifted jumps to return sites
         */
        public boolean equals(Object object) {
            if (this == object) return true;
            if (!(object instanceof IdentityRef)) return false;
            IdentityRef identityRef = (IdentityRef)object;
            if (this.get() == null) return false;
            if (this.get() != identityRef.get()) return false;
            return true;
        }
    }

    private record Run(int start, int end, Style style, String text) {
    }

    private record Replacement(int start, int end, String name) {
    }
}

