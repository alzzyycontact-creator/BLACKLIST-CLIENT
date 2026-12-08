/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import net.minecraft.entity.attribute.EntityAttributeInstance;

public final class sn {
    private EntityAttributeInstance V;
    private double q;
    private double s;

    public void j(EntityAttributeInstance entityAttributeInstance, double d2) {
        if (entityAttributeInstance != this.V) {
            this.release();
            this.V = entityAttributeInstance;
            if (entityAttributeInstance != null) {
                this.q = entityAttributeInstance.getBaseValue();
            }
        }
        if (this.V == null) {
            return;
        }
        if (this.V.getBaseValue() != this.s) {
            this.q = this.V.getBaseValue();
        }
        this.V.setBaseValue(d2);
        this.s = d2;
    }

    public void release() {
        if (this.V != null && this.V.getBaseValue() == this.s) {
            this.V.setBaseValue(this.q);
        }
        this.V = null;
    }

    public void Z(EntityAttributeInstance entityAttributeInstance) {
        if (this.V == entityAttributeInstance) {
            this.V = null;
        }
    }
}

