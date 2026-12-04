/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.BoobsFactory
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.model.ModelPart
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.BodyCurves;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.model.ModelPart;

public final class Boobs
extends Module {
    public static final double MIN_JIGGLE = 0.25;
    public static final double MAX_JIGGLE = 2.5;
    private static final boolean R = Boobs.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<BodyCurves> Y;
    private static Supplier<BodyCurves> A;
    private static volatile Boobs S;
    public final BooleanSetting self = this.addSetting(new BooleanSetting("Self", "Show them on your own player", true));
    public final BooleanSetting others = this.addSetting(new BooleanSetting("Other Players", "Local preview on nearby players; only you see it", false));
    public final BooleanSetting chest = this.addSetting(new BooleanSetting("Boobs", "Two chest blobs made from your skin", true));
    public final NumberSetting size = this.addSetting(new NumberSetting("Size", "How big the boobs are: taller and further out as it grows", 1.0, 0.5, 2.5, 0.05));
    public final BooleanSetting butt = this.addSetting(new BooleanSetting("Butt", "Two round cheeks on your lower back, made from your pants", true));
    public final NumberSetting buttSize = this.addSetting(new NumberSetting("Butt Size", "How big the butt is", 1.0, 0.5, 2.5, 0.05));
    public final BooleanSetting jiggle = this.addSetting(new BooleanSetting("Jiggle Physics", "They bounce and sway when you walk, jump, land, crouch or get hit", true));
    public final NumberSetting jiggleStrength = this.addSetting(new NumberSetting("Jiggle Strength", "How far they bounce and sway", 1.0, 0.25, 2.5, 0.05));
    private final BodyCurves P = R ? null : new com.blacklist.loader.features.render.g0();

    public Boobs() {
        super("Boobs", "Gives player models boobs and a butt using their own skin, and they jiggle", Category.RENDER, -1);
        S = this;
        this.size.label("Boobs Size");
        this.size.visibleWhen(this.chest::getValue);
        this.buttSize.visibleWhen(this.butt::getValue);
        this.jiggleStrength.visibleWhen(this.jiggle::getValue);
        this.self.onChange(bl -> BlacklistLog.info("Boobs", "Self={}", bl));
        this.others.onChange(bl -> BlacklistLog.info("Boobs", "Other Players={}", bl));
        this.chest.onChange(bl -> BlacklistLog.info("Boobs", "Boobs={}", bl));
        this.size.onChange(d -> BlacklistLog.info("Boobs", "Boobs Size={}", d));
        this.butt.onChange(bl -> BlacklistLog.info("Boobs", "Butt={}", bl));
        this.buttSize.onChange(d -> BlacklistLog.info("Boobs", "Butt Size={}", d));
        this.jiggle.onChange(bl -> BlacklistLog.info("Boobs", "Jiggle Physics={}", bl));
        this.jiggleStrength.onChange(d -> BlacklistLog.info("Boobs", "Jiggle Strength={}", d));
    }

    public static Boobs getInstance() {
        return S;
    }

    @Override
    public String getDisplayName() {
        return "Boobs & Butt";
    }

    @Override
    public List<String> getSearchAliases() {
        return List.of("Breasts", "Chest", "Butt", "Booty", "Jiggle", "Female Model");
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("Boobs", "Enabled; self={}, others={}, boobs={} at {}, butt={} at {}, jiggle={} at {}", this.self.getValue(), this.others.getValue(), this.chest.getValue(), this.size.getValue(), this.butt.getValue(), this.buttSize.getValue(), this.jiggle.getValue(), this.jiggleStrength.getValue());
    }

    public float size(PlayerLikeEntity playerLikeEntity) {
        if (!(this.isRuntimeActive() && ((Boolean)this.chest.getValue()).booleanValue() && this.T(playerLikeEntity))) {
            return 0.0f;
        }
        return Boobs.j(this.size);
    }

    public float buttSize(PlayerLikeEntity playerLikeEntity) {
        if (!(this.isRuntimeActive() && ((Boolean)this.butt.getValue()).booleanValue() && this.T(playerLikeEntity))) {
            return 0.0f;
        }
        return Boobs.j(this.buttSize);
    }

    public float jiggle() {
        if (!this.isRuntimeActive() || !((Boolean)this.jiggle.getValue()).booleanValue()) {
            return 0.0f;
        }
        return (float)Math.clamp((Double)this.jiggleStrength.getValue(), 0.25, 2.5);
    }

    public float previewSize() {
        if (!(this.isOperational() && ((Boolean)this.self.getValue()).booleanValue() && ((Boolean)this.chest.getValue()).booleanValue())) {
            return 0.0f;
        }
        return Boobs.j(this.size);
    }

    public float previewButtSize() {
        if (!(this.isOperational() && ((Boolean)this.self.getValue()).booleanValue() && ((Boolean)this.butt.getValue()).booleanValue())) {
            return 0.0f;
        }
        return Boobs.j(this.buttSize);
    }

    public float previewJiggle() {
        if (!this.isOperational() || !((Boolean)this.jiggle.getValue()).booleanValue()) {
            return 0.0f;
        }
        return (float)Math.clamp((Double)this.jiggleStrength.getValue(), 0.25, 2.5);
    }

    private static float j(NumberSetting numberSetting) {
        return (float)Math.clamp((Double)numberSetting.getValue(), 0.5, 2.5);
    }

    private boolean T(PlayerLikeEntity playerLikeEntity) {
        PlayerEntity playerEntity;
        MinecraftClient minecraftClient = Boobs.getMc();
        if (minecraftClient != null && playerLikeEntity == minecraftClient.player) {
            return (Boolean)this.self.getValue();
        }
        return (Boolean)this.others.getValue() != false && playerLikeEntity instanceof PlayerEntity && !(playerEntity = (PlayerEntity)playerLikeEntity).isSpectator();
    }

    public static void mark(Object object, int n) {
        if (object instanceof PlayerEntityModel && object instanceof BodyCurves.Target) {
            BodyCurves.Target target = (BodyCurves.Target)object;
            target.blacklist$boobsKind(n);
        }
    }

    public static void extract(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f) {
        BodyCurves.Wearer wearer = (BodyCurves.Wearer)playerEntityRenderState;
        wearer.blacklist$boobs(0.0f);
        wearer.blacklist$butt(0.0f);
        float[] fArray = wearer.blacklist$motion();
        Arrays.fill(fArray, 0.0f);
        Boobs boobs = S;
        if (boobs == null || !boobs.isEnabled()) {
            return;
        }
        float f2 = boobs.size(playerLikeEntity);
        float f3 = boobs.buttSize(playerLikeEntity);
        if (f2 <= 0.0f && f3 <= 0.0f) {
            return;
        }
        BodyCurves bodyCurves = boobs.t();
        if (bodyCurves == null) {
            return;
        }
        wearer.blacklist$boobs(f2);
        wearer.blacklist$butt(f3);
        bodyCurves.motion(playerLikeEntity, playerEntityRenderState, f, f3, boobs.jiggle(), fArray);
    }

    public static Object apply(PlayerEntityModel playerEntityModel, Object object, int n, float f, float f2, float[] fArray) {
        if (object == null && (n == 0 || f <= 0.0f && f2 <= 0.0f)) {
            return null;
        }
        Boobs boobs = S;
        if (boobs == null) {
            return object;
        }
        BodyCurves bodyCurves = f > 0.0f || f2 > 0.0f ? boobs.t() : boobs.p();
        return bodyCurves == null ? object : bodyCurves.apply(playerEntityModel, object, n, f, f2, fArray);
    }

    public static Object preview(ModelPart modelPart, ModelPart modelPart2, ModelPart modelPart3, PlayerEntityRenderState playerEntityRenderState, Object object) {
        BodyCurves bodyCurves = null;
        float f;
        Boobs boobs = S;
        boolean bl = boobs != null && boobs.isEnabled();
        float f2 = bl ? boobs.previewSize() : 0.0f;
        float f3 = f = bl ? boobs.previewButtSize() : 0.0f;
        if (object == null && f2 <= 0.0f && f <= 0.0f) {
            return null;
        }
        BodyCurves bodyCurves2 = boobs == null ? null : (bodyCurves = f2 > 0.0f || f > 0.0f ? boobs.t() : boobs.p());
        return bodyCurves == null ? object : bodyCurves.preview(modelPart, modelPart2, modelPart3, playerEntityRenderState, object, f2, f, f > 0.0f ? boobs.previewJiggle() : 0.0f);
    }

    private BodyCurves t() {
        return R ? (Y == null ? null : Y.get()) : this.P;
    }

    private BodyCurves p() {
        return R ? (A == null ? null : A.get()) : this.P;
    }

    public static void useStreamedCurves(Supplier<BodyCurves> supplier, Supplier<BodyCurves> supplier2) {
        if (!R) {
            throw new IllegalStateException("The streamed Boobs host requires its bootstrap marker");
        }
        Y = Objects.requireNonNull(supplier);
        A = Objects.requireNonNull(supplier2);
    }
}

