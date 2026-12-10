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
    private final ModeSetting J = this.addSetting(new ModeSetting(this, "Cape", "Cape to wear, including the bundled Blacklist cape. Only your client shows it", CapeCatalog.defaultName(), CapeCatalog.names()){

        @Override
        public boolean isSearchable() {
            return true;
        }

        @Override
        public String getModeLabel(String string) {
            return CapeCatalog.label(string);
        }

        @Override
        public int previewSize() {
            return 16;
        }

        /**
         * The collapsed row and every open entry show the cape swatch itself.
         *
         * <p>Before this the picker was a plain text list of forty-odd Mojang cape
         * names with a 10x16 stamp beside them, which is why it read as unfinished
         * next to the Cillops library. The bundled BL capes now lead the list and
         * every row draws its texture at a size you can actually judge.
         */
        @Override
        public void drawPreview(DrawContext drawContext, String string, int n, int n2, int n3) {
            this.paintCape(drawContext, string, n, n2, Math.min(n3, 18));
        }

        @Override
        public int drawModeIcon(DrawContext drawContext, String string, int n, int n2) {
            this.paintCape(drawContext, string, n, n2, 18);
            return 22;
        }

        /**
         * Reload the worn texture whenever the picker changes. Without this the
         * module kept whatever it resolved on enable, so picking a different cape
         * looked like the picker was simply broken until the module was toggled.
         */
        @Override
        public void setValue(String string) {
            String previous = this.getValue();
            super.setValue(string);
            if (!java.util.Objects.equals(previous, string)) {
                Capes.this.G();
                BlacklistLog.info("Capes", "Switched cape to {}", CapeCatalog.label(string));
            }
        }

        private void paintCape(DrawContext drawContext, String string, int n, int n2, int n3) {
            CapeCatalog.Cape cape = CapeCatalog.find(string);
            if (cape == null) {
                return;
            }
            int height = n3;
            int width = Math.max(8, height * 5 / 8);
            AssetInfo.TextureAsset textureAsset = CapeTextures.ready(cape);
            if (textureAsset != null) {
                drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, textureAsset.texturePath(),
                        n, n2, 1.0f, 1.0f, width, height, 10, 16, 64, 32);
            } else {
                drawContext.fill(n, n2, n + width, n2 + height, 0x30FFFFFF);
            }
        }
    });
    private volatile AssetInfo.TextureAsset M;
    private long z;
    private long A;
    private volatile String n = "Choose a cape";

    public Capes() {
        super("Capes", "Wear a Blacklist or official cape. Only you can see it", Category.VISUALS, -1);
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
        CompletableFuture<AssetInfo.TextureAsset> completableFuture = CapeTextures.request(cape);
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
        AssetInfo.TextureAsset textureAsset = cape == null ? null : CapeTextures.ready(cape);
        return textureAsset == null ? skinTextures : new SkinTextures(skinTextures.body(), textureAsset, null, skinTextures.model(), skinTextures.secure());
    }

    public SkinTextures apply(UUID uUID, SkinTextures skinTextures) {
        AssetInfo.TextureAsset textureAsset = this.M;
        if (textureAsset == null || skinTextures == null || !this.isRuntimeActive() || Capes.mc.player == null || !uUID.equals(Capes.mc.player.getUuid())) {
            return skinTextures;
        }
        return new SkinTextures(skinTextures.body(), textureAsset, null, skinTextures.model(), skinTextures.secure());
    }
}

