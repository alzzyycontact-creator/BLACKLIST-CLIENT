/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.component;

import java.util.ArrayList;
import java.util.List;

public final class SettingChipLayout {
    public static final int HEIGHT = 24;
    public static final int GAP = 6;

    public static Layout pack(int n, List<Integer> list) {
        int n2 = Math.max(1, n);
        int n3 = 0;
        int n4 = 0;
        ArrayList<Cell> arrayList = new ArrayList<Cell>();
        for (int n5 : list) {
            int n6 = Math.clamp((long)n5, 1, n2);
            if (n3 > 0 && n3 + n6 > n2) {
                n3 = 0;
                n4 += 30;
            }
            arrayList.add(new Cell(n3, n4, n6));
            n3 += n6 + 6;
        }
        return new Layout(List.copyOf(arrayList), arrayList.isEmpty() ? 0 : n4 + 24);
    }

    public static Layout packFilled(int n, List<Integer> list) {
        int n2 = Math.max(1, n);
        Layout layout = SettingChipLayout.pack(n2, list);
        ArrayList<Cell> arrayList = new ArrayList<Cell>();
        int n3 = 0;
        while (n3 < layout.cells().size()) {
            int n4;
            int n5 = layout.cells().get(n3).y();
            for (n4 = n3; n4 < layout.cells().size() && layout.cells().get(n4).y() == n5; ++n4) {
            }
            Cell cell = layout.cells().get(n4 - 1);
            int n6 = Math.max(0, n2 - (cell.x() + cell.width()));
            int n7 = n4 - n3;
            for (int i = 0; i < n7; ++i) {
                Cell cell2 = layout.cells().get(n3 + i);
                int n8 = n6 * i / n7;
                int n9 = n6 * (i + 1) / n7 - n8;
                arrayList.add(new Cell(cell2.x() + n8, n5, cell2.width() + n9));
            }
            n3 = n4;
        }
        return new Layout(List.copyOf(arrayList), layout.height());
    }

    private SettingChipLayout() {
    }

    public record Cell(int x, int y, int width) {
    }

    public record Layout(List<Cell> cells, int height) {
    }
}

