/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.appearance.RankTag
 *  com.blacklist.loader.RankStyle
 *  com.blacklist.loader.RankStyle$Choice
 *  com.blacklist.module.modules.player.FakeRank
 */
package com.blacklist.loader.features.render;

import com.blacklist.appearance.RankTag;
import com.blacklist.loader.RankStyle;
import com.blacklist.module.modules.player.FakeRank;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.util.Formatting;
import net.minecraft.text.TextColor;

public final class ba
implements RankStyle {
    private RankTag U;
    private RankStyle.Choice s;

    public RankTag build(RankStyle.Choice choice) {
        if (this.U == null || !choice.equals((Object)this.s)) {
            this.U = switch (choice.server()) {
                case "DonutSMP" -> ba.Q(choice.donutRank(), choice.symbolColor());
                case "Custom" -> new RankTag(RankTag.fromAmpersand((String)choice.prefix().strip()), choice.nameColor() == null ? null : TextColor.fromFormatting(choice.nameColor()), false);
                default -> ba.m(choice.hypixelRank(), choice.plusColor(), choice.goldTag());
            };
            this.s = choice;
        }
        return this.U;
    }

    public void clear() {
        this.U = null;
        this.s = null;
    }

    public boolean onServer(String string, String string2) {
        return ba.k(string, string2);
    }

    public <T> List<T> placeInTab(List<T> list, int n2, RankTag rankTag, Function<T, String> function) {
        return ba.E(list, n2, ba.X(rankTag.plain()), function);
    }

    public static RankTag m(String string, Formatting formatting, boolean bl) {
        String string2 = formatting.toString();
        String string3 = bl ? "\u00a76" : "\u00a7b";
        Object object = switch (string) {
            case "VIP" -> "\u00a7a[VIP]";
            case "VIP Plus" -> "\u00a7a[VIP\u00a76+\u00a7a]";
            case "MVP" -> "\u00a7b[MVP]";
            case "MVP Plus" -> "\u00a7b[MVP" + string2 + "+\u00a7b]";
            case "MVP Plus Plus" -> string3 + "[MVP" + string2 + "++" + string3 + "]";
            case "YouTube" -> "\u00a7c[\u00a7fYOUTUBE\u00a7c]";
            case "Pig" -> "\u00a7d[PIG\u00a7b+++\u00a7d]";
            case "Helper" -> "\u00a79[HELPER]";
            case "Mod" -> "\u00a72[MOD]";
            case "GM" -> "\u00a72[GM]";
            case "Admin" -> "\u00a7c[ADMIN]";
            case "Owner" -> "\u00a7c[OWNER]";
            case "Mojang" -> "\u00a76[MOJANG]";
            case "Events" -> "\u00a76[EVENTS]";
            default -> "\u00a7c[MCP]";
        };
        Object object2 = Formatting.byCode(((String)object).charAt(1));
        return new RankTag((String)object, TextColor.fromFormatting((Formatting)object2), true);
    }

    public static RankTag Q(String string, Formatting formatting) {
        return switch (string) {
            case "Staff" -> new RankTag(String.valueOf(formatting) + "\u2605", null, false);
            case "Donut Plus" -> new RankTag(String.valueOf(formatting) + "+", null, false);
            default -> new RankTag("\u00a7f\ud83d\udcf9", FakeRank.RANK_FONT, null, false);
        };
    }

    public static boolean k(String string, String string2) {
        if (string2 == null) {
            return false;
        }
        String string3 = string.equals("DonutSMP") ? "donutsmp.net" : "hypixel.net";
        return string2.equals(string3) || string2.endsWith("." + string3);
    }

    public static int X(String string) {
        int n2 = string.indexOf(91);
        int n3 = string.indexOf(93);
        if (n2 < 0 || n3 <= n2) {
            return 0;
        }
        return switch (string.substring(n2 + 1, n3).replace(" ", "").toUpperCase(Locale.ROOT)) {
            case "OWNER" -> 200;
            case "ADMIN" -> 190;
            case "GM", "GAMEMASTER" -> 180;
            case "MOD", "MODERATOR" -> 170;
            case "HELPER" -> 160;
            case "MOJANG", "EVENTS", "MCP" -> 150;
            case "YOUTUBE", "YT" -> 100;
            case "PIG+++" -> 90;
            case "MVP++" -> 80;
            case "MVP+" -> 70;
            case "MVP" -> 60;
            case "VIP+" -> 50;
            case "VIP" -> 40;
            default -> 30;
        };
    }

    public static <T> List<T> E(List<T> list, int n2, int n3, Function<T, String> function) {
        ArrayList<T> arrayList = new ArrayList<T>(list);
        T t2 = arrayList.remove(n2);
        int n4 = 0;
        for (T t3 : arrayList) {
            if (ba.X(function.apply(t3)) <= n3) continue;
            ++n4;
        }
        arrayList.add(Math.min(n4, arrayList.size()), t2);
        return arrayList;
    }
}

