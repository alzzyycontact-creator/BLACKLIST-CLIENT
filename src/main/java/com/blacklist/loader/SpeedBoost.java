/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

public interface SpeedBoost
extends AutoCloseable {
    public void enable(String var1);

    public void disable();

    public void tick(Host var1);

    public void corrected();

    public boolean recovering();

    public int collisionEntities();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public String mode();

        public double multiplier();

        public boolean autoJump();

        public boolean onlyOnGround();

        public boolean damageBoost();

        public double strafeStrength();

        public boolean smoothAccel();

        public double collisionBoost();

        public int collisionLimit();

        public boolean moving();
    }
}

