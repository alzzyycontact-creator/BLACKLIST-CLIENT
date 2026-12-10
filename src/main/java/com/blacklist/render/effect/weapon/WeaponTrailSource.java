/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 */
package com.blacklist.render.effect.weapon;

import com.blacklist.render.effect.weapon.WeaponBladeGeometry;
import java.util.Objects;
import net.minecraft.item.ItemStack;

public final class WeaponTrailSource {
    private ItemStack l;
    private WeaponBladeGeometry.Blade y;
    private Object N;

    public void clear() {
        this.l = null;
        this.y = null;
        this.N = null;
    }

    public Object identity(ItemStack itemStack, WeaponBladeGeometry.Blade blade) {
        if (this.l == null || !ItemStack.areItemsAndComponentsEqual((ItemStack)this.l, (ItemStack)itemStack) || !Objects.equals(this.y, blade)) {
            this.l = itemStack.copy();
            this.y = blade;
            this.N = new Object();
        }
        return this.N;
    }
}

