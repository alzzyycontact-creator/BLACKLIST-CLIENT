/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.module.Module;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

public final class ModuleLabelCache {
    private Module[] d = new Module[0];
    private boolean[] Y = new boolean[0];
    private Object u;
    private int z;
    private int V;
    private List<Label> f = List.of();

    public List<Label> prepare(List<Module> list, Object object, int n, int n2, ToIntFunction<String> toIntFunction) {
        Object object2;
        boolean bl;
        boolean bl2 = bl = this.u != object || this.z != n || this.V != n2 || this.d.length != list.size();
        if (!bl) {
            for (int i = 0; i < this.d.length; ++i) {
                object2 = list.get(i);
                if (this.d[i] == object2 && this.Y[i] == ((Module)object2).isEnabled()) continue;
                bl = true;
                break;
            }
        }
        if (!bl) {
            return this.f;
        }
        Module[] moduleArray = (Module[])list.toArray(Module[]::new);
        boolean[] enabled = new boolean[moduleArray.length];
        ArrayList<Label> arrayList = new ArrayList<Label>();
        for (int i = 0; i < moduleArray.length; ++i) {
            Module module = moduleArray[i];
            enabled[i] = module.isEnabled();
            if (enabled[i] == false) continue;
            arrayList.add(new Label(module.getDisplayName(), toIntFunction.applyAsInt(module.getDisplayName())));
        }
        arrayList.sort(Comparator.comparingInt(Label::width).reversed().thenComparing(Label::name));
        this.f = List.copyOf(arrayList);
        this.d = moduleArray;
        this.Y = enabled;
        this.u = object;
        this.z = n;
        this.V = n2;
        return this.f;
    }

    public record Label(String name, int width) {
    }
}

