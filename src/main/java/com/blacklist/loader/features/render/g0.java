/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.BodyCurves
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.BodyCurves;
import com.blacklist.loader.features.render.ru;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;

public final class g0
implements BodyCurves {
    private final Set<ru> P = Collections.newSetFromMap(new WeakHashMap());

    public void motion(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f2, float f3, float f4, float[] fArray) {
        ru.motion(playerLikeEntity, playerEntityRenderState, f2, f3, f4, fArray);
    }

    public Object apply(PlayerEntityModel playerEntityModel, Object object, int n2, float f2, float f3, float[] fArray) {
        ru ru2;
        return this.O(ru.a(playerEntityModel, object instanceof ru ? (ru2 = (ru)object) : null, n2, f2, f3, fArray));
    }

    public Object preview(ModelPart modelPart, ModelPart modelPart2, ModelPart modelPart3, PlayerEntityRenderState playerEntityRenderState, Object object, float f2, float f3, float f4) {
        ru ru2;
        return this.O(ru.D(modelPart, modelPart2, modelPart3, playerEntityRenderState, object instanceof ru ? (ru2 = (ru)object) : null, f2, f3, f4));
    }

    public void close() {
        for (ru ru2 : this.P) {
            ru2.f();
        }
        this.P.clear();
    }

    private ru O(ru ru2) {
        if (ru2 != null && ru2.Md != this) {
            ru2.Md = this;
            this.P.add(ru2);
        }
        return ru2;
    }
}

