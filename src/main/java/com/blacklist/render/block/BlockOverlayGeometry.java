/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.shape.VoxelShape
 */
package com.blacklist.render.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;

public record BlockOverlayGeometry(Box bounds, List<Edge> edges, List<Box> boxes) {
    public static final int MAX_EDGES = 128;
    public static final int MAX_BOXES = 32;

    public static BlockOverlayGeometry build(VoxelShape voxelShape) {
        if (voxelShape == null || voxelShape.isEmpty()) {
            return null;
        }
        Box box = voxelShape.getBoundingBox();
        ArrayList arrayList = new ArrayList();
        boolean[] blArray = new boolean[]{false};
        voxelShape.forEachEdge((d, d2, d3, d4, d5, d6) -> {
            if (arrayList.size() >= 128) {
                blArray[0] = true;
                return;
            }
            arrayList.add(new Edge(BlockOverlayGeometry.normal(d, box.minX, box.maxX), BlockOverlayGeometry.normal(d2, box.minY, box.maxY), BlockOverlayGeometry.normal(d3, box.minZ, box.maxZ), BlockOverlayGeometry.normal(d4, box.minX, box.maxX), BlockOverlayGeometry.normal(d5, box.minY, box.maxY), BlockOverlayGeometry.normal(d6, box.minZ, box.maxZ)));
        });
        ArrayList arrayList2 = new ArrayList();
        voxelShape.forEachBox((d, d2, d3, d4, d5, d6) -> {
            if (arrayList2.size() >= 32) {
                blArray[0] = true;
                return;
            }
            arrayList2.add(new Box(BlockOverlayGeometry.normal(d, box.minX, box.maxX), BlockOverlayGeometry.normal(d2, box.minY, box.maxY), BlockOverlayGeometry.normal(d3, box.minZ, box.maxZ), BlockOverlayGeometry.normal(d4, box.minX, box.maxX), BlockOverlayGeometry.normal(d5, box.minY, box.maxY), BlockOverlayGeometry.normal(d6, box.minZ, box.maxZ)));
        });
        return blArray[0] || arrayList.isEmpty() ? null : new BlockOverlayGeometry(box, List.copyOf(arrayList), List.copyOf(arrayList2));
    }

    private static double normal(double d, double d2, double d3) {
        return d3 - d2 < 1.0E-8 ? 0.5 : (d - d2) / (d3 - d2);
    }

    public static double map(double d, double d2, double d3) {
        return d2 + d * (d3 - d2);
    }

    public record Edge(double ax, double ay, double az, double bx, double by, double bz) {
    }
}

