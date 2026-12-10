/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.BipedEntityRenderState
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.util.math.MatrixStack
 *  org.joml.Matrix4f
 */
package com.blacklist.loader;

import com.blacklist.loader.MenuPicture;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import java.util.function.Predicate;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public interface WingPair
extends AutoCloseable {
    public void clear();

    public void prepare(Look var1, float var2);

    public boolean covers(BipedEntityRenderState var1);

    public boolean renderDragon(MatrixStack var1, RenderBatch var2);

    public void render(Render3D var1, RenderBatch var2);

    public boolean glowing();

    public void renderGlow(Render3D var1, RenderBatch var2);

    default public MenuWearer menuWearer(MenuWearer menuWearer) {
        return null;
    }

    @Override
    default public void close() {
        this.clear();
    }

    public static interface MenuFrame {
        public float walking();

        public void luminous(MenuPicture var1, Matrix4f var2, float var3, float var4, int var5, int var6);

        public MenuPicture.Native dragon(float var1, int var2, int var3);
    }

    public static interface MenuWearer {
        public MenuFrame advance(float var1, float var2, boolean var3);
    }

    public record Look(boolean self, Predicate<PlayerEntity> others, float size, int first, int second, boolean dragon, int dragonColor, boolean replaceElytra, String style) {
    }
}

