/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.BufferBuilder
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package com.blacklist.mixin.material;

import com.blacklist.material.TerrainVertexTags;
import net.minecraft.client.render.BufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={BufferBuilder.class})
public abstract class FoliageVertexMixin {
    @ModifyVariable(method={"vertex(FFFIFFIIFFF)V"}, at={@At(value="HEAD")}, argsOnly=true, ordinal=0)
    private int blacklist$foliageWeight(int n, float f, float f2, float f3) {
        return TerrainVertexTags.foliageColor(n, f, f2, f3);
    }
}

