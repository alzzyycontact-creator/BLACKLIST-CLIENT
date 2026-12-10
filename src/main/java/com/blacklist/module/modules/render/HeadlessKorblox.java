/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.KorbloxFactory
 *  net.minecraft.client.render.command.RenderCommandQueue
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumerProvider$Immediate
 *  net.minecraft.client.model.ModelPart
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.BoneSpike;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.roblox.KorbloxLook;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.model.ModelPart;

public final class HeadlessKorblox
extends Module {
    public static final int HIP = -14935272;
    public static final int TIP = -10178636;
    private static final boolean k = HeadlessKorblox.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<BoneSpike> j;
    private static HeadlessKorblox Y;
    public final BooleanSetting self = this.addSetting(new BooleanSetting("Self", "Wear it on your own player", true));
    public final BooleanSetting others = this.addSetting(new BooleanSetting("Other Players", "Local preview on nearby players; only you see it", false));
    public final BooleanSetting headless = this.addSetting(new BooleanSetting("Headless", "Hide the head and hat layer like Roblox's Headless Horseman", true));
    public final BooleanSetting hideHelmets = this.addSetting(new BooleanSetting("Hide Helmets", "Also hide helmets, carved pumpkins and skulls so no head shows; off lets them float like Roblox hats", true));
    public final BooleanSetting korblox = this.addSetting(new BooleanSetting("Korblox", "Swap a leg for the Korblox Deathspeaker bone spike", true));
    public final ModeSetting leg = this.addSetting(new ModeSetting("Leg", "Which leg becomes the bone spike; Roblox's is the right", "Right", "Right", "Left", "Both"));
    public final NumberSetting length = this.addSetting(new NumberSetting("Length", "Spike length; 1 matches the Roblox leg, the longest reaches the foot", 1.0, 0.6, Math.floor(56.92307949066162) / 20.0, 0.05));
    public final NumberSetting thickness = this.addSetting(new NumberSetting("Thickness", "Spike and hip knob width", 1.0, 0.6, 1.5, 0.05));
    public final ColorSetting hipColor = this.addSetting(new ColorSetting("Hip Color", "Color at the hip knob", -14935272));
    public final ColorSetting tipColor = this.addSetting(new ColorSetting("Tip Color", "Color the bone fades to at its point", -10178636));
    public final NumberSetting glow = this.addSetting(new NumberSetting("Tip Glow", "How brightly the point glows in the dark", 0.3, 0.0, 1.0, 0.05));
    private KorbloxLook d;
    private final BoneSpike u = k ? null : new com.blacklist.loader.features.render.k();

    public HeadlessKorblox() {
        super("Headless Korblox", "Makes you headless and swaps a leg for the Korblox bone leg, like the Roblox combo", Category.VISUALS, -1);
        Y = this;
        this.hideHelmets.visibleWhen(this.headless::getValue);
        for (Setting setting : new Setting[]{this.leg, this.length, this.thickness, this.hipColor, this.tipColor, this.glow}) {
            setting.visibleWhen(this.korblox::getValue);
        }
        this.headless.onChange(bl -> BlacklistLog.info("Headless", "Headless={}", bl));
        this.hideHelmets.onChange(bl -> BlacklistLog.info("Headless", "Hide Helmets={}", bl));
        this.korblox.onChange(bl -> BlacklistLog.info("Korblox", "Korblox={}", bl));
    }

    public static HeadlessKorblox getInstance() {
        return Y;
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("Headless", "Enabled; headless={}, hideHelmets={}, korblox={}, leg={}, self={}, others={}", this.headless.getValue(), this.hideHelmets.getValue(), this.korblox.getValue(), this.leg.getValue(), this.self.getValue(), this.others.getValue());
    }

    public int head(PlayerLikeEntity playerLikeEntity) {
        if (!(this.isRuntimeActive() && ((Boolean)this.headless.getValue()).booleanValue() && this.H(playerLikeEntity))) {
            return 0;
        }
        return (Boolean)this.hideHelmets.getValue() != false ? 2 : 1;
    }

    public KorbloxLook look(PlayerLikeEntity playerLikeEntity) {
        if (!(this.isRuntimeActive() && ((Boolean)this.korblox.getValue()).booleanValue() && this.H(playerLikeEntity))) {
            return null;
        }
        return this.g();
    }

    public boolean previewHeadless() {
        return this.isOperational() && (Boolean)this.self.getValue() != false && (Boolean)this.headless.getValue() != false;
    }

    public KorbloxLook previewLook() {
        if (!(this.isOperational() && ((Boolean)this.self.getValue()).booleanValue() && ((Boolean)this.korblox.getValue()).booleanValue())) {
            return null;
        }
        return this.g();
    }

    private boolean H(PlayerLikeEntity playerLikeEntity) {
        PlayerEntity playerEntity;
        MinecraftClient minecraftClient = HeadlessKorblox.getMc();
        if (minecraftClient != null && playerLikeEntity == minecraftClient.player) {
            return (Boolean)this.self.getValue();
        }
        return (Boolean)this.others.getValue() != false && playerLikeEntity instanceof PlayerEntity && !(playerEntity = (PlayerEntity)playerLikeEntity).isSpectator();
    }

    private KorbloxLook g() {
        int n = this.leg.is("Both") ? 3 : (this.leg.is("Left") ? 2 : 1);
        int n2 = (Integer)this.hipColor.getValue();
        int n3 = (Integer)this.tipColor.getValue();
        float f = ((Double)this.glow.getValue()).floatValue();
        float f2 = ((Double)this.length.getValue()).floatValue();
        float f3 = ((Double)this.thickness.getValue()).floatValue();
        KorbloxLook korbloxLook = this.d;
        if (korbloxLook == null || korbloxLook.legs() != n || korbloxLook.hip() != n2 || korbloxLook.tip() != n3 || korbloxLook.glow() != f || korbloxLook.length() != f2 || korbloxLook.thickness() != f3) {
            this.d = korbloxLook = new KorbloxLook(n, n2, n3, f, f2, f3);
        }
        return korbloxLook;
    }

    public static boolean prepareLeg() {
        BoneSpike boneSpike = Y == null ? null : Y.V();
        return boneSpike != null && boneSpike.prepare();
    }

    public static void submitLeg(MatrixStack matrixStack, RenderCommandQueue renderCommandQueue, ModelPart modelPart, KorbloxLook korbloxLook, int n, int n2, boolean bl) {
        BoneSpike boneSpike;
        BoneSpike boneSpike2 = boneSpike = Y == null ? null : Y.V();
        if (boneSpike != null) {
            boneSpike.submit(matrixStack, renderCommandQueue, modelPart, korbloxLook, n, n2, bl);
        }
    }

    public static void renderLeg(MatrixStack matrixStack, VertexConsumerProvider.Immediate immediate, ModelPart modelPart, KorbloxLook korbloxLook, int n, int n2, boolean bl) {
        BoneSpike boneSpike;
        BoneSpike boneSpike2 = boneSpike = Y == null ? null : Y.V();
        if (boneSpike != null) {
            boneSpike.render(matrixStack, immediate, modelPart, korbloxLook, n, n2, bl);
        }
    }

    private BoneSpike V() {
        return k ? (j == null ? null : j.get()) : this.u;
    }

    public static void useStreamedSpike(Supplier<BoneSpike> supplier) {
        if (!k) {
            throw new IllegalStateException("The streamed Headless Korblox host requires its bootstrap marker");
        }
        j = Objects.requireNonNull(supplier);
    }
}

