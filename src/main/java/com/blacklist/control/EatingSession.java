/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.control;

public final class EatingSession {
    private Owner S;
    private Access N;
    private int z;
    private int i;
    private int J;
    private boolean D;
    private boolean H;

    public boolean owns(Owner owner) {
        return this.S == owner;
    }

    public void tick(Owner owner, Access access, int n) {
        if (!(this.S == null || this.N.current() && this.N.player() == access.player())) {
            this.clear();
        }
        if (!access.allowed() || n < 0) {
            this.release(owner);
            return;
        }
        if (this.S != null && this.S != owner) {
            if (owner != Owner.GOLDEN_APPLE) {
                return;
            }
            this.clear();
        }
        if (this.S == owner) {
            if (this.N.manualUse() || this.N.selected() != this.i || !this.N.usable(this.i)) {
                this.clear();
                return;
            }
            if (this.N.usingItem()) {
                this.D = true;
            } else {
                if (this.D || this.N.tick() - this.J >= 8) {
                    this.clear();
                    return;
                }
                if (!this.H) {
                    this.H = this.N.startUnderScreen();
                }
            }
            this.N.holdUse(true);
            return;
        }
        if (access.usingItem() || access.manualUse() || !access.usable(n)) {
            return;
        }
        this.S = owner;
        this.N = access;
        this.z = access.selected();
        this.i = n;
        this.J = access.tick();
        this.H = false;
        this.D = false;
        access.select(this.i);
        access.holdUse(true);
    }

    public void release(Owner owner) {
        if (this.S == owner) {
            this.clear();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void clear() {
        Access access = this.N;
        int n = this.z;
        int n2 = this.i;
        this.S = null;
        this.N = null;
        this.D = false;
        if (access == null) {
            return;
        }
        try {
            access.releaseUse();
        }
        finally {
            if (access.current() && !access.manualUse() && access.selected() == n2) {
                access.select(n);
            }
        }
    }

    public static enum Owner {

        FOOD,
        GOLDEN_APPLE;

    }

    public static interface Access {
        public Object player();

        public int tick();

        public boolean current();

        public boolean allowed();

        public int selected();

        public void select(int var1);

        public boolean usable(int var1);

        public boolean usingItem();

        public boolean manualUse();

        public void holdUse(boolean var1);

        public void releaseUse();

        public boolean startUnderScreen();
    }
}

