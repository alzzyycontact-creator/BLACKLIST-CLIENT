/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.world.debug.gizmo.GizmoCollectorImpl
 *  net.minecraft.world.debug.gizmo.GizmoCollectorImpl$Entry
 *  net.minecraft.client.render.WorldRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.render.streamproof.StreamProofRuntime;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.world.debug.gizmo.GizmoCollectorImpl;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={WorldRenderer.class})
public abstract class StreamProofGizmoMixin {
    @WrapOperation(method={"collectGizmos"}, at={@At(value="INVOKE", target="Lnet/minecraft/world/debug/gizmo/GizmoCollectorImpl;extractGizmos()Ljava/util/List;")})
    private List<GizmoCollectorImpl.Entry> f(GizmoCollectorImpl gizmoCollectorImpl, Operation<List<GizmoCollectorImpl.Entry>> operation) {
        return StreamProofRuntime.routeGizmos((List)operation.call(new Object[]{gizmoCollectorImpl}));
    }
}

