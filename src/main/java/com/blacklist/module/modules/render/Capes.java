/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.util.AssetInfo$TextureAsset
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.module.modules.render;

import com.blacklist.appearance.CapeCatalog;
import com.blacklist.appearance.CapeTextures;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.AssetInfo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.SkinTextures;

public final class Capes
extends Module {
    private static Capes Q;
    private final ModeSetting J = this.addSetting(new ModeSetting(this, "Cape", "Official cape to wear. Only your client shows it", "MineCon 2011", CapeCatalog.names()){

        @Override
        public boolean isSearchable() {
            return true;
        }

        @Override
        public String getModeLabel(String string) {
            return CapeCatalog.label(string);
        }

        @Override
        public int drawModeIcon(DrawContext drawContext, String string, int n, int n2) {
            CapeCatalog.Cape cape = CapeCatalog.find(string);
            if (cape == null) {
                return 0;
            }
            AssetInfo$TextureAsset textureAsset = CapeTextures.ready(cape);
            if (textureAsset != null) {
                drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, textureAsset.comp_3627(), n + 4, n2, 1.0f, 1.0f, 10, 16, 10, 16, 64, 32);
            } else {
                drawContext.fill(n + 4, n2, n + 14, n2 + 16, 0x30FFFFFF);
            }
            return 18;
        }
    });
    private volatile AssetInfo$TextureAsset M;
    private long z;
    private long A;
    private volatile String n = "Choose a cape";

    public Capes() {
        super("Capes", "Wear any official cape, like the MineCon ones. Only you can see it", Category.VISUALS, -1);
        Q = this;
        this.J.onChange(string -> {
            if (this.isRuntimeActive()) {
                this.G();
            }
        });
    }

    public static Capes getInstance() {
        return Q;
    }

    @Override
    public String getStatus() {
        return this.n;
    }

    @Override
    public void onEnable() {
        this.G();
    }

    @Override
    public void onTick() {
        if (this.A != 0L && System.nanoTime() >= this.A) {
            this.G();
        }
    }

    @Override
    public void onDisable() {
        ++this.z;
        this.M = null;
        this.A = 0L;
        this.n = "Original cape restored";
        BlacklistLog.info("Capes", "Disabled; original cape restored", new Object[0]);
    }

    private void G() {
        this.A = 0L;
        long l = ++this.z;
        CapeCatalog.Cape cape = CapeCatalog.find((String)this.J.getValue());
        if (cape == null) {
            this.M = null;
            this.n = "Choose a cape";
            return;
        }
        CompletableFuture<AssetInfo$TextureAsset> completableFuture = CapeTextures.request(cape);
        if (completableFuture.isDone() && !completableFuture.isCompletedExceptionally()) {
            this.M = completableFuture.join();
            this.n = cape.label();
            return;
        }
        this.n = "Loading " + cape.label() + "...";
        completableFuture.whenCompleteAsync((textureAsset, throwable) -> {
            if (l != this.z || !this.isRuntimeActive()) {
                return;
            }
            if (throwable != null) {
                this.n = "Could not load " + cape.label() + ". Retrying in 30 seconds";
                this.A = System.nanoTime() + 30000000000L;
                return;
            }
            this.M = textureAsset;
            this.n = cape.label();
            BlacklistLog.info("Capes", "Wearing {}", cape.label());
        }, (Executor)Capes.getMc());
    }

    public SkinTextures preview(SkinTextures skinTextures) {
        if (skinTextures == null || !this.isOperational()) {
            return skinTextures;
        }
        CapeCatalog.Cape cape = CapeCatalog.find((String)this.J.getValue());
        AssetInfo$TextureAsset textureAsset = cape == null ? null : CapeTextures.ready(cape);
        return textureAsset == null ? skinTextures : new SkinTextures(skinTextures.comp_1626(), textureAsset, null, skinTextures.comp_1629(), skinTextures.comp_1630());
    }

    public SkinTextures apply(UUID uUID, SkinTextures skinTextures) {
        AssetInfo$TextureAsset textureAsset = this.M;
        if (textureAsset == null || skinTextures == null || !this.isRuntimeActive() || Capes.mc.player == null || !uUID.equals(Capes.mc.player.getUuid())) {
            return skinTextures;
        }
        return new SkinTextures(skinTextures.comp_1626(), textureAsset, null, skinTextures.comp_1629(), skinTextures.comp_1630());
    }
}

