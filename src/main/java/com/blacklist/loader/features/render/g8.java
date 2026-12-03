/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.Headwear$Model
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.ShaderManager
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.Headwear;
import com.blacklist.loader.features.render.wq;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public enum g8 {

        F(Headwear.Model.BLACK_VALKYRIE),
        v(Headwear.Model.BLUE_VALKYRIE),
        i(Headwear.Model.EMERALD_VALKYRIE),
        y(Headwear.Model.BLACK_SPARKLE_FEDORA),
        n(Headwear.Model.PURPLE_SPARKLE_FEDORA),
        K(Headwear.Model.VOID_STAR),
        s(Headwear.Model.SHAKESPEARE),
        R(Headwear.Model.DOMINUS_EMPYREUS),
        N(Headwear.Model.DOMINUS_FRIGIDUS),
        L(Headwear.Model.DOMINUS_INFERNUS),
        T(Headwear.Model.DOMINUS_MESSOR),
        u(Headwear.Model.DOMINUS_VESPERTILIO),
        B(Headwear.Model.DOMINUS_AUREUS),
        S(Headwear.Model.DOMINUS_ASTRA),
        M(Headwear.Model.DOMINUS_REX),
        J(Headwear.Model.DOMINUS_PITTACIUM),
        d(Headwear.Model.DOMINUS_PRAEFECTUS),
        c(Headwear.Model.DOMINUS_FORMIDULOSUS),
        U(Headwear.Model.DOMINUS_DESPERATIONIS),
        Q(Headwear.Model.DEADLY_DARK_DOMINUS),
        W(Headwear.Model.DIY_DOMINUS_EMPYREUS),
        l(Headwear.Model.DIY_DEADLY_DARK_DOMINUS);
    private static final Map<String, wq.r> V;
    public final Headwear.Model C;
    public final String z;
    public final String h;
    private wq.r O;
    private boolean a;
    private RenderLayer k;
    private long f = -1L;

    private g8(Headwear.Model model) {
        if (model.ordinal() != this.ordinal()) {
            throw new IllegalStateException("Hat models out of order: " + String.valueOf(model));
        }
        this.C = model;
        this.z = model.id;
        this.h = model.label;
    }

    public static g8 W(Headwear.Model model) {
        return g8.values()[model.ordinal()];
    }

    public wq.r C() {
        if (this.O != null || this.a) {
            return this.O;
        }
        wq.r r10 = V.get(this.C.mesh);
        if (r10 != null) {
            BlacklistLog.debug((String)"ChinaHat", (String)"{} shares the {} mesh", (Object[])new Object[]{this.h, this.C.mesh});
            this.O = r10;
            return this.O;
        }
        try (InputStream inputStream = g8.class.getResourceAsStream("/assets/blacklist-client/models/hats/" + this.C.mesh + ".bin");){
            if (inputStream == null) {
                throw new IOException("missing resource " + this.C.mesh + ".bin");
            }
            this.O = wq.J(inputStream.readAllBytes(), false);
            V.put(this.C.mesh, this.O);
            BlacklistLog.info((String)"ChinaHat", (String)"{} mesh loaded; {} triangles, {} vertices, {} blocks above the head", (Object[])new Object[]{this.h, this.O.B(), this.O.v(), String.format(Locale.ROOT, "%.3f", Float.valueOf(this.O.l()))});
        }
        catch (IOException | RuntimeException exception) {
            this.a = true;
            BlacklistLog.error((String)"ChinaHat", (String)(this.h + " mesh unavailable; hidden until restart"), (Throwable)exception);
        }
        return this.O;
    }

    public double l(double d2) {
        wq.r r10 = this.C();
        return r10 == null ? 0.0 : (double)r10.l() * d2;
    }

    public RenderLayer y() {
        if (this.k == null) {
            this.k = RenderLayer.of("blacklist_china_hat_" + this.z, RenderSetup.builder(wq.U()).texture("Sampler0", Identifier.of("blacklist-client", "models/hats/" + this.z + ".png")).build());
        }
        if (this.f != (long)PostEffects.resourceGeneration) {
            ShaderManager.check((RenderPipeline)wq.U());
            this.f = PostEffects.resourceGeneration;
        }
        return this.k;
    }

    public void w(VertexConsumer vertexConsumer, Matrix4f matrix4f, wq.r r10, double d2) {
        float f2 = (float)d2;
        float[] fArray = r10.V();
        float[] fArray2 = r10.Y();
        int[] nArray = r10.T();
        for (int n2 : r10.U()) {
            vertexConsumer.vertex((Matrix4fc)matrix4f, fArray[n2 * 3] * f2, -0.5f - fArray[n2 * 3 + 1] * f2, fArray[n2 * 3 + 2] * f2).texture(fArray2[n2 * 2], fArray2[n2 * 2 + 1]).color(nArray[n2]);
        }
        RenderProfiler.add((String)"China Hat model triangles", (long)r10.B());
    }

    static {
        V = new HashMap<String, wq.r>();
    }
    }

