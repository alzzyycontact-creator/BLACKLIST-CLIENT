/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Box
 */
package com.blacklist.render.block;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.Render3D;
import com.blacklist.render.block.BlockOverlayGeometry;
import net.minecraft.util.math.Box;

public final class BlockHighlightRenderer {
    public static void draw(Render3D render3D, boolean bl, BlockOverlayGeometry blockOverlayGeometry, Box box, double d, int n, double d2, double d3, double d4, double d5) {
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        Box box2 = box;
        for (BlockOverlayGeometry.Edge edge : blockOverlayGeometry.edges()) {
            int n2;
            double d6 = BlockHighlightRenderer.A(edge.ax(), box2.minX, box2.maxX);
            double d7 = BlockHighlightRenderer.A(edge.ay(), box2.minY, box2.maxY);
            double d8 = BlockHighlightRenderer.A(edge.az(), box2.minZ, box2.maxZ);
            double d9 = BlockHighlightRenderer.A(edge.bx(), box2.minX, box2.maxX);
            double d10 = BlockHighlightRenderer.A(edge.by(), box2.minY, box2.maxY);
            double d11 = BlockHighlightRenderer.A(edge.bz(), box2.minZ, box2.maxZ);
            double d12 = d * d2;
            if (d5 > 0.0) {
                n2 = ColorUtil.fade(n, d12 * d5 * (bl ? 0.25 : 0.09));
                render3D.ribbon(d6, d7, d8, d9, d10, d11, d3 * 3.0, d3 * 3.0, n2, n2);
                if (!bl) {
                    render3D.ribbon(d6, d7, d8, d9, d10, d11, d3 * 5.0, d3 * 5.0, ColorUtil.fade(n2, 0.35), ColorUtil.fade(n2, 0.35));
                }
            }
            if (bl) continue;
            n2 = ColorUtil.fade(n, d12);
            render3D.ribbon(d6, d7, d8, d9, d10, d11, d3, d3, n2, n2);
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
        if (!bl && d4 > 0.0) {
            for (Box box3 : blockOverlayGeometry.boxes()) {
                BlockHighlightRenderer.l(render3D, new Box(BlockHighlightRenderer.A(box3.minX, box2.minX, box2.maxX), BlockHighlightRenderer.A(box3.minY, box2.minY, box2.maxY), BlockHighlightRenderer.A(box3.minZ, box2.minZ, box2.maxZ), BlockHighlightRenderer.A(box3.maxX, box2.minX, box2.maxX), BlockHighlightRenderer.A(box3.maxY, box2.minY, box2.maxY), BlockHighlightRenderer.A(box3.maxZ, box2.minZ, box2.maxZ)), ColorUtil.fade(n, d * d4));
            }
        }
    }

    private static double A(double d, double d2, double d3) {
        return BlockOverlayGeometry.map(d, d2, d3);
    }

    private static void l(Render3D render3D, Box box, int n) {
        double d = box.minX;
        double d2 = box.minY;
        double d3 = box.minZ;
        double d4 = box.maxX;
        double d5 = box.maxY;
        double d6 = box.maxZ;
        BlockHighlightRenderer.Q(render3D, n, d, d2, d3, d4, d2, d3, d4, d5, d3, d, d5, d3);
        BlockHighlightRenderer.Q(render3D, n, d, d2, d6, d, d5, d6, d4, d5, d6, d4, d2, d6);
        BlockHighlightRenderer.Q(render3D, n, d, d2, d3, d, d5, d3, d, d5, d6, d, d2, d6);
        BlockHighlightRenderer.Q(render3D, n, d4, d2, d3, d4, d2, d6, d4, d5, d6, d4, d5, d3);
        BlockHighlightRenderer.Q(render3D, n, d, d2, d3, d, d2, d6, d4, d2, d6, d4, d2, d3);
        BlockHighlightRenderer.Q(render3D, n, d, d5, d3, d4, d5, d3, d4, d5, d6, d, d5, d6);
    }

    private static void Q(Render3D render3D, int n, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11, double d12) {
        render3D.vertex(d, d2, d3, n);
        render3D.vertex(d4, d5, d6, n);
        render3D.vertex(d7, d8, d9, n);
        render3D.vertex(d10, d11, d12, n);
    }

    private BlockHighlightRenderer() {
    }
}

