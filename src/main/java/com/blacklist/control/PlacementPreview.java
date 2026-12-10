/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.control;

import net.minecraft.util.math.BlockPos;

public interface PlacementPreview {
    public static final PlacementPreview HIDDEN = new PlacementPreview(){

        @Override
        public boolean enabled() {
            return false;
        }

        @Override
        public void select(BlockPos blockPos) {
        }

        @Override
        public void select(BlockPos blockPos, BlockPos blockPos2) {
        }

        @Override
        public void clear() {
        }

        @Override
        public void onEnable() {
        }
    };

    public boolean enabled();

    public void select(BlockPos var1);

    public void select(BlockPos var1, BlockPos var2);

    public void clear();

    public void onEnable();

    public static interface Source {
        public PlacementPreview placementPreview();
    }
}

