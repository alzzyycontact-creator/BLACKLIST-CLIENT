/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.module.setting;

import com.blacklist.module.Module;
import com.blacklist.module.setting.Setting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.DrawContext;

public class ModeSetting
extends Setting<String> {
    public List<String> r;

    public ModeSetting(Module module, String string, String string2, String string3, String ... stringArray) {
        this(string, string2, string3, stringArray);
    }

    public ModeSetting(String string, String string2, String string3, String ... stringArray) {
        super(string, string2, string3);
        this.r = List.of(stringArray);
    }

    /** Normalize retired choices when loading old profiles and restore journals. */
    public String normalizeStoredValue(String value) { return value; }

    public boolean acceptsValue(String string) {
        return this.r.contains(string);
    }

    @Override
    public void setValue(String string) {
        if (!this.r.contains(string)) {
            throw new IllegalArgumentException("Unknown mode: " + string);
        }
        super.setValue(string);
    }

    public void replaceModes(List<String> list) {
        ArrayList<String> arrayList = new ArrayList<String>(list);
        if (!arrayList.contains(this.getValue())) {
            arrayList.add((String)this.getValue());
        }
        this.r = List.copyOf(arrayList);
    }

    public List<String> getModes() {
        return this.r;
    }

    public List<String> getVisibleModes() {
        return this.getModes();
    }

    public ItemStack getModeIcon(String string) {
        return ItemStack.EMPTY;
    }

    public int drawModeIcon(DrawContext drawContext, String string, int n, int n2) {
        return 0;
    }

    public int previewSize() {
        return 0;
    }

    public void drawPreview(DrawContext drawContext, String string, int n, int n2, int n3) {
    }

    public boolean isSearchable() {
        return false;
    }

    public String getModeLabel(String string) {
        return string;
    }

    public List<String> searchModes(String string3) {
        String string4 = string3.strip().toLowerCase(Locale.ROOT).replace('_', ' ');
        if (string4.isEmpty()) {
            return this.getVisibleModes();
        }
        String[] stringArray = string4.split("\\s+");
        return this.getVisibleModes().stream().filter(string -> {
            String string2 = (this.getModeLabel((String)string) + " " + string).toLowerCase(Locale.ROOT).replace('_', ' ');
            return Arrays.stream(stringArray).allMatch(string2::contains);
        }).sorted(Comparator.comparingInt(string2 -> this.getModeLabel((String)string2).toLowerCase(Locale.ROOT).replace('_', ' ').equals(string4) ? 0 : 1)).toList();
    }

    public void cycle() {
        List<String> list = this.getVisibleModes();
        int n = list.indexOf(this.getValue());
        int n2 = (n + 1) % list.size();
        this.setValue(list.get(n2));
    }

    public void cycleBack() {
        List<String> list = this.getVisibleModes();
        int n = list.indexOf(this.getValue());
        int n2 = (n - 1 + list.size()) % list.size();
        this.setValue(list.get(n2));
    }

    public boolean is(String string) {
        return ((String)this.getValue()).equalsIgnoreCase(string);
    }

    @Override
    public String getValueAsString() {
        return (String)this.getValue();
    }
}

