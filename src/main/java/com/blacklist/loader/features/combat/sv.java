/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.loader.TrapPlan
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.PlacementControl;
import com.blacklist.loader.TrapPlan;
import com.blacklist.loader.features.combat.c;
import com.blacklist.loader.features.combat.sj;
import com.blacklist.loader.features.combat.sz;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Vec3d;

public final class sv
implements TrapPlan {
    private final c r = new c();
    private final sz c = new sz();

    public List<BlockPos> positions(PlayerEntity playerEntity, Vec3d vec3d, String string, double d2, boolean bl) {
        Vec3d vec3d2 = sj.E(playerEntity, d2);
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(sj.K(sj.I(playerEntity, vec3d2), string));
        arrayList.sort(Comparator.comparingInt((BlockPos pos) -> pos.getY()).thenComparing(Comparator.comparingDouble((BlockPos blockPos) -> Vec3d.ofCenter(blockPos).squaredDistanceTo(vec3d)).reversed()));
        if (bl) {
            arrayList.sort(Comparator.comparingInt((BlockPos pos) -> pos.getY()).thenComparingDouble(blockPos -> Vec3d.ofCenter(blockPos).squaredDistanceTo(vec3d2)));
        }
        return arrayList;
    }

    public boolean openRoof(List<BlockPos> list, String string) {
        int n2 = list.stream().mapToInt(Vec3i::getY).max().orElse(0);
        return !string.equals("Legs") && list.stream().anyMatch(blockPos -> blockPos.getY() == n2 && PlacementControl.replaceable((BlockPos)blockPos));
    }

    public List<BlockPos> roofSupports(List<BlockPos> list, Vec3d vec3d) {
        return sj.roofSupports(list, vec3d);
    }

    public BlockPos selection() {
        return this.r.selection();
    }

    public void select(BlockPos blockPos, Object object, Object object2, int n2) {
        this.r.select(blockPos, object, object2, n2);
    }

    public boolean ready(int n2, int n3, boolean bl) {
        return this.r.ready(n2, n3, bl);
    }

    public float[] turn(int n2, float f2, float f3, float f4, float f5, double d2) {
        return this.c.S(n2, f2, f3, f4, f5, d2);
    }

    public void clearPreview() {
        this.r.clear();
    }

    public void clear() {
        this.r.clear();
        this.c.clear();
    }
}

