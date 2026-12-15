/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.BlacklistHudLoadout;
import com.blacklist.gui.ModuleLabelCache;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.HudText;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class ModuleListCard {
    public static final int HEADER = 39;
    public static final int ROW = 19;
    public static final int BOTTOM = 9;
    public static final int PAD = 12;
    public static final int COLUMN_GAP = 14;
    public static final int MIN_WIDTH = 132;
    public static final String TITLE = "Modules";
    public static final String ICON = "list";
    private static final Map<String, Float> u = new HashMap<String, Float>();
    private static final Map<String, Integer> i = new HashMap<String, Integer>();
    private static Object P;
    private static long H;
    private static Layout n;
    private static List<ModuleLabelCache.Label> y;
    private static int U;

    private ModuleListCard() {
    }

    public static void clear() {
        u.clear();
        i.clear();
        P = null;
        H = 0L;
        n = null;
        y = null;
    }

    public static Layout layout(List<ModuleLabelCache.Label> list, boolean bl, int n) {
        Object object;
        ArrayList<Row> arrayList = new ArrayList<Row>();
        boolean bl2 = false;
        if (bl) {
            for (ModuleLabelCache.Label label : list) {
                arrayList.add(new Row(label.name(), label.width(), 1.0f));
            }
        } else {
            object = MinecraftClient.getInstance().world;
            if (P != object) {
                ModuleListCard.clear();
                P = object;
            }
            long l = System.nanoTime();
            double d = H == 0L ? 0.016666666666666666 : (double)Math.max(0L, l - H) / 1.0E9;
            H = l;
            if (ModuleListCard.n != null && list == y && n == U) {
                return ModuleListCard.n;
            }
            HashSet<String> hashSet = new HashSet<String>();
            for (ModuleLabelCache.Label object2 : list) {
                hashSet.add(object2.name());
                i.put(object2.name(), object2.width());
            }
            Iterator<Map.Entry<String, Float>> iterator = u.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry entry = (Map.Entry)iterator.next();
                if (hashSet.contains(entry.getKey())) continue;
                bl2 = true;
                float f = BlacklistHud.approach(((Float)entry.getValue()).floatValue(), false, d);
                if (f <= 0.05f) {
                    iterator.remove();
                    i.remove(entry.getKey());
                    continue;
                }
                entry.setValue(Float.valueOf(f));
            }
            for (String string : hashSet) {
                float f;
                float f2 = u.getOrDefault(string, Float.valueOf(0.0f)).floatValue();
                bl2 |= f2 != (f = BlacklistHud.approach(f2, true, d));
                u.put(string, Float.valueOf(f));
            }
            for (Map.Entry<String, Float> entry : u.entrySet()) {
                arrayList.add(new Row(entry.getKey(), i.getOrDefault(entry.getKey(), 0), entry.getValue().floatValue()));
            }
        }
        arrayList.sort(Comparator.comparing(Row::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Row::name));
        Layout layout = ModuleListCard.arrange(arrayList, list.size(), n, ModuleListCard.headerWidth(list.size()));
        if (!bl) {
            ModuleListCard.n = bl2 ? null : layout;
            y = list;
            U = n;
        }
        return layout;
    }

    public static int headerWidth(int n) {
        if (WyvernHud.active()) return 39 + BlacklistHud.textWidth(TITLE, 13) + 12 + BlacklistHud.textWidth(Integer.toString(n), 13) + 12;
        return 12 + BlacklistHud.textWidth(TITLE) + 12 + BlacklistHud.textWidth(Integer.toString(n)) + 6 + 14 + 12;
    }

    public static Layout arrange(List<Row> list, int n, int n2, int n3) {
        int n4;
        int n5 = Math.max(1, n2);
        ArrayList<List<Row>> arrayList = new ArrayList<List<Row>>();
        for (n4 = 0; n4 < list.size(); n4 += n5) {
            arrayList.add(List.copyOf(list.subList(n4, Math.min(list.size(), n4 + n5))));
        }
        n4 = list.stream().mapToInt(Row::width).max().orElse(0);
        int n6 = Math.max(132, Math.max(n3, 24 + arrayList.size() * n4 + Math.max(0, arrayList.size() - 1) * 14));
        double d = 0.0;
        for (List<Row> list2 : arrayList) {
            d = Math.max(d, list2.stream().mapToDouble(row -> 19.0f * row.alpha()).sum());
        }
        return new Layout(List.copyOf(arrayList), n, n4, n6, (int)Math.ceil(39.0 + d + 9.0));
    }

    public static int maxRows(int n, double d) {
        return Math.max(1, (int)((double)(n - 24) / Math.max(0.1, d) - 39.0 - 9.0) / 19);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void draw(DrawContext drawContext, Layout layout, int n, int n2) {
        BlacklistHudLoadout.background(drawContext, n, n2, layout.width(), layout.height(), TITLE, ICON, true);
        String string = Integer.toString(layout.count());
        BlacklistHud.text(drawContext, string, n + layout.width() - (WyvernHud.active() ? 12 : 32) - BlacklistHud.textWidth(string), HudText.centered(n2, 32.0, 13.0), -7697772);
        int n3 = layout.columns().size() == 1 ? layout.width() - 24 : layout.columnWidth();
        for (int i = 0; i < layout.columns().size(); ++i) {
            int n4 = n + 12 + i * (layout.columnWidth() + 14);
            double d = n2 + 39;
            for (Row row : layout.columns().get(i)) {
                double d2 = 19.0f * row.alpha();
                int n5 = (int)Math.floor(d);
                int n6 = (int)Math.ceil(d + d2);
                drawContext.enableScissor(n4, n5, n4 + n3, n6);
                try {
                    BlacklistHud.text(drawContext, BlacklistHud.ellipsis(row.name(), n3, 13.0), n4, HudText.centered(d, d2, 13.0), ColorUtil.fade(-1250068, row.alpha()));
                }
                finally {
                    drawContext.disableScissor();
                }
                d += d2;
            }
        }
    }

    public record Layout(List<List<Row>> columns, int count, int columnWidth, int width, int height) {
        public boolean empty() {
            return this.columns.isEmpty();
        }
    }

    public record Row(String name, int width, float alpha) {
    }
}

