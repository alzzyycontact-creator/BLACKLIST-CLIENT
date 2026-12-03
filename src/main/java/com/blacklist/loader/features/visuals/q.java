/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.SidebarLines
 *  com.blacklist.loader.SidebarLines$Rows
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.SidebarLines;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;

public final class q
implements SidebarLines {
    public static final SidebarLines O = new q();

    public List<Text> lines(SidebarLines.Rows rows) {
        ArrayList<Text> arrayList = new ArrayList<Text>();
        if (rows.money()) {
            arrayList.add(q.m("$ ", 65280).append(q.j(q.x(rows.moneyAmount()))));
        }
        if (rows.shards()) {
            arrayList.add(q.m("\u2605 ", 10814716).append(q.j(rows.shardsAmount())));
        }
        if (rows.kills()) {
            arrayList.add(q.m("\ud83d\udde1 ", 0xFF0000).append(q.j(rows.killsAmount())));
        }
        if (rows.deaths()) {
            arrayList.add(q.m("\u2620 ", 16545539).append(q.j(rows.deathsAmount())));
        }
        if (rows.playtime()) {
            arrayList.add(q.m("\u231a ", 16771072).append(q.j(rows.playtimeAmount())));
        }
        if (arrayList.isEmpty()) {
            arrayList.add(Text.literal(" "));
        }
        return arrayList;
    }

    private static MutableText j(String string) {
        return q.m(string == null ? "" : string, 0xFFFFFF);
    }

    private static MutableText m(String string, int n2) {
        return Text.literal(string).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(n2)));
    }

    public static String x(String string) {
        Double d2 = q.X(string);
        return d2 == null ? string : q.q(Math.max(0.0, d2));
    }

    private static Double X(String string) {
        double d2 = 0.0d;
        if (string == null) {
            return null;
        }
        String string2 = string.trim().replace("$", "").replace(",", "").replace(" ", "");
        if (string2.isEmpty()) {
            return null;
        }
        switch (Character.toLowerCase(string2.charAt(string2.length() - 1))) {
            case 'k': {
                double d3 = 1000.0;
                break;
            }
            case 'm': {
                double d3 = 1000000.0;
                break;
            }
            case 'b': {
                double d3 = 1.0E9;
                break;
            }
            default: {
                double d3 = d2 = 1.0;
            }
        }
        if (d2 != 1.0) {
            string2 = string2.substring(0, string2.length() - 1);
        }
        try {
            return Double.parseDouble(string2) * d2;
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
    }

    private static String q(double d2) {
        if (d2 >= 1.0E9) {
            return q.A(d2 / 1.0E9) + "B";
        }
        if (d2 >= 1000000.0) {
            return q.A(d2 / 1000000.0) + "M";
        }
        if (d2 >= 1000.0) {
            return q.A(d2 / 1000.0) + "k";
        }
        return q.A(d2);
    }

    private static String A(double d2) {
        if (d2 == Math.floor(d2) && !Double.isInfinite(d2)) {
            return Long.toString((long)d2);
        }
        return String.format(Locale.ROOT, "%.2f", d2).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
}

