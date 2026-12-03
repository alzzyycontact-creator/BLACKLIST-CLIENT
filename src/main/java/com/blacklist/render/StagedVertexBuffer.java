/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.systems.RenderSystem$class_5590
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5595
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.client.render.BufferBuilder
 *  net.minecraft.client.render.VertexConsumer
 *  com.mojang.blaze3d.systems.VertexSorter
 *  net.minecraft.client.util.BufferAllocator
 *  net.minecraft.client.render.BuiltBuffer
 */
package com.blacklist.render;

import com.blacklist.render.FrameBuffers;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.function.Supplier;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexConsumer;
import com.mojang.blaze3d.systems.VertexSorter;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.BuiltBuffer;

public final class StagedVertexBuffer
implements AutoCloseable {
    private final Supplier<String> V;
    private final int W;
    private final ArrayList<Draw> r = new ArrayList();
    private final ArrayList<Storage> G = new ArrayList();
    private int p;
    private int t;
    private long U = -1L;

    public StagedVertexBuffer(Supplier<String> supplier, int n) {
        this.V = supplier;
        this.W = n;
    }

    public Draw appendDraw(VertexFormat vertexFormat, VertexFormat.class_5596 vertexFormat3, VertexSorter vertexSorter) {
        if (this.p == this.r.size()) {
            this.r.add(new Draw(Math.min(this.W, 65536)));
        }
        Draw draw = this.r.get(this.p++);
        draw.builder = new BufferBuilder(draw.bytes, vertexFormat3, vertexFormat);
        draw.sorting = vertexSorter;
        draw.info = null;
        return draw;
    }

    public VertexConsumer getVertexBuilder(Draw draw) {
        return draw.builder;
    }

    public void upload() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
        if (this.U != FrameBuffers.frame()) {
            this.t = 0;
            this.U = FrameBuffers.frame();
        }
        for (int i = 0; i < this.p; ++i) {
            int n;
            Draw draw = this.r.get(i);
            BuiltBuffer builtBuffer = draw.builder.endNullable();
            draw.builder = null;
            if (builtBuffer == null) continue;
            if (FrameBuffers.DEFERRED_WRITES) {
                int n2 = this.t;
                this.t = n2 + 1;
            } else {
                n = i;
            }
            while (n >= this.G.size()) {
                this.G.add(new Storage());
            }
            Storage storage = this.G.get(n);
            try (BuiltBuffer builtBuffer2 = builtBuffer;){
                VertexFormat.class_5595 vertexFormat2;
                GpuBuffer gpuBuffer;
                if (draw.sorting != null && builtBuffer.getDrawParameters().comp_752() == VertexFormat.class_5596.field_27382) {
                    builtBuffer.sortQuads(draw.bytes, draw.sorting);
                }
                ByteBuffer byteBuffer = builtBuffer.getBuffer();
                if (storage.vertices == null || storage.vertices.size() < (long)byteBuffer.remaining()) {
                    if (storage.vertices != null) {
                        storage.vertices.close();
                    }
                    storage.vertices = gpuDevice.createBuffer(this.V, 40, (long)byteBuffer.remaining());
                }
                commandEncoder.writeToBuffer(storage.vertices.slice(0L, (long)byteBuffer.remaining()), byteBuffer);
                ByteBuffer byteBuffer2 = builtBuffer.getSortedBuffer();
                if (byteBuffer2 == null) {
                    RenderSystem.class_5590 renderSystem = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)builtBuffer.getDrawParameters().comp_752());
                    gpuBuffer = renderSystem.getIndexBuffer(builtBuffer.getDrawParameters().comp_751());
                    vertexFormat2 = renderSystem.getIndexType();
                } else {
                    if (storage.indices == null || storage.indices.size() < (long)byteBuffer2.remaining()) {
                        if (storage.indices != null) {
                            storage.indices.close();
                        }
                        storage.indices = gpuDevice.createBuffer(this.V, 72, (long)byteBuffer2.remaining());
                    }
                    commandEncoder.writeToBuffer(storage.indices.slice(0L, (long)byteBuffer2.remaining()), byteBuffer2);
                    gpuBuffer = storage.indices;
                    vertexFormat2 = builtBuffer.getDrawParameters().comp_753();
                }
                draw.info = new ExecuteInfo(storage.vertices, gpuBuffer, vertexFormat2, builtBuffer.getDrawParameters().comp_751(), 0, 0);
                continue;
            }
        }
    }

    public ExecuteInfo getExecuteInfo(Draw draw) {
        return draw.info;
    }

    public void endDraw() {
        for (int i = 0; i < this.p; ++i) {
            Draw draw = this.r.get(i);
            draw.bytes.clear();
            draw.builder = null;
            draw.info = null;
        }
        this.p = 0;
    }

    public void endFrame() {
        this.endDraw();
    }

    @Override
    public void close() {
        for (Draw object : this.r) {
            object.bytes.close();
        }
        for (Storage storage : this.G) {
            if (storage.vertices != null) {
                storage.vertices.close();
            }
            if (storage.indices == null) continue;
            storage.indices.close();
        }
        this.r.clear();
        this.G.clear();
        this.p = 0;
        this.t = 0;
        this.U = -1L;
    }

    public static final class Draw {
        final BufferAllocator bytes;
        BufferBuilder builder;
        VertexSorter sorting;
        ExecuteInfo info;

        Draw(int n) {
            this.bytes = new BufferAllocator(n);
        }
    }

    public record ExecuteInfo(GpuBuffer vertexBuffer, GpuBuffer indexBuffer, VertexFormat.class_5595 indexType, int indexCount, int firstIndex, int baseVertex) {
    }

    private static final class Storage {
        GpuBuffer vertices;
        GpuBuffer indices;

        private Storage() {
        }
    }
}

