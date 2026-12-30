/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.SelfCometFactory
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.entity.state.BipedEntityRenderState
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.texture.Sprite
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.model.ModelPart
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.CometTrails;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EntityMaskRenderer;
import com.blacklist.render.GlassMaterial;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.Render3D;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import com.blacklist.render.streamproof.StreamProofPause;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.model.ModelPart;

public final class SelfVisuals
extends Module {
    private static final boolean P = SelfVisuals.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<CometTrails> D;
    private static Supplier<CometTrails> v;
    private static SelfVisuals A;
    private final CometTrails p = P ? null : new com.blacklist.loader.features.render.rp();
    public final ModeSetting style = this.addSetting(new ModeSetting("Style", "Player material", "Rainbow Outline", "Rainbow Outline", "Hologram", "Comets", "Outline", "Liquid Glass", "Solid", "Glow", "Metallic", "Camo", "Marble", "Glitter", "Ghost"));
    public final NumberSetting speed = this.addSetting(new NumberSetting("Rainbow Speed", "Cycles per second", 0.18, 0.0, 2.0, 0.01));
    public final ModeSetting direction = this.addSetting(new ModeSetting("Direction", "Gradient flow", "Downward", "Downward", "Upward", "Horizontal", "Static"));
    public final NumberSetting scale = this.addSetting(new NumberSetting("Gradient Scale", "Rainbow cycles per block", 0.5, 0.1, 2.0, 0.05));
    public final NumberSetting saturation = this.addSetting(new NumberSetting("Saturation", "Rainbow saturation", 0.62, 0.0, 1.0, 0.02));
    public final NumberSetting brightness = this.addSetting(new NumberSetting("Brightness", "Rainbow brightness", 0.95, 0.1, 1.0, 0.025));
    public final NumberSetting opacity = this.addSetting(new NumberSetting("Model Opacity", "Body opacity", 1.0, 0.05, 1.0, 0.05));
    public final BooleanSetting outline = this.addSetting(new BooleanSetting("Outline", "Screen-space silhouette outline", true));
    public final ColorSetting outlineColor = this.addSetting(new ColorSetting("Outline Color", "Silhouette border", -1));
    public final NumberSetting thickness = this.addSetting(new NumberSetting("Outline Thickness", "Screen pixels", 1.5, 0.5, 5.0, 0.5));
    public final NumberSetting outlineOpacity = this.addSetting(new NumberSetting("Outline Opacity", "Border opacity", 0.7, 0.0, 1.0, 0.05));
    public final BooleanSetting outlineBloom = this.addSetting(new BooleanSetting("Outline Bloom", "Soft halo outside border", false));
    public final BooleanSetting modelBloom = this.addSetting(new BooleanSetting("Model Bloom", "Explicit body glow", false));
    public final BooleanSetting cape = this.addSetting(new BooleanSetting("Affect Cape", "Apply Rainbow Outline to your Minecraft cape", false));
    public final NumberSetting cometSize = this.addSetting(new NumberSetting("Comet Size", "Core radius in blocks", 0.055, 0.025, 0.12, 0.005));
    public final NumberSetting cometSpeed = this.addSetting(new NumberSetting("Orbit Speed", "Orbits per second", 0.32, 0.05, 1.2, 0.01));
    public final NumberSetting cometRadius = this.addSetting(new NumberSetting("Orbit Radius", "Blocks; kept outside the current body", 0.52, 0.3, 1.0, 0.01));
    public final NumberSetting cometTrail = this.addSetting(new NumberSetting("Trail Length", "Seconds of previous orbit positions", 0.24, 0.08, 0.6, 0.01));
    public final NumberSetting cometGlow = this.addSetting(new NumberSetting("Glow Intensity", "Halo and trail brightness", 1.0, 0.2, 2.0, 0.05));
    public final BooleanSetting cometBloom = this.addSetting(new BooleanSetting("Comet Bloom", "Submit comets to the shared bloom pass", true));
    public final BooleanSetting cometTheme = this.addSetting(new BooleanSetting("Theme Colors", "Use current theme accents for comets", true));
    public final ColorSetting cometColor = this.addSetting(new ColorSetting("Comet Color", "Core and trail head", Theme.accent));
    public final ColorSetting cometTailColor = this.addSetting(new ColorSetting("Tail Color", "Faded trail end", Theme.secondary));
    public final NumberSetting glassOpacity = this.addSetting(new NumberSetting("Glass Opacity", "Liquid surface opacity", 0.62, 0.1, 1.0, 0.02));
    public final NumberSetting glassRefraction = this.addSetting(new NumberSetting("Refraction Strength", "Screen displacement in pixels", 3.5, 0.0, 12.0, 0.25));
    public final NumberSetting glassFlow = this.addSetting(new NumberSetting("Surface Flow", "Fluid surface motion speed", 0.65, 0.0, 2.0, 0.05));
    public final NumberSetting glassGloss = this.addSetting(new NumberSetting("Gloss", "Broad soft reflections to tight highlights", 0.78, 0.0, 1.0, 0.02));
    public final NumberSetting glassEdge = this.addSetting(new NumberSetting("Edge Highlight", "Viewing-angle surface highlights", 0.8, 0.0, 1.0, 0.02));
    public final NumberSetting glassIridescence = this.addSetting(new NumberSetting("Iridescence", "Mild viewing-angle interference", 0.18, 0.0, 1.0, 0.02));
    public final BooleanSetting glassEnhanced = this.addSetting(new BooleanSetting("Enhanced Refraction", "Local scene refraction where effects quality permits", true));
    public final BooleanSetting chamsTheme = this.addSetting(new BooleanSetting("Theme Palette", "Use current theme accents for chams colors", false));
    public final ColorSetting primaryColor = this.addSetting(new ColorSetting("Primary Color", "Main chams color", -15814));
    public final ColorSetting secondaryColor = this.addSetting(new ColorSetting("Secondary Color", "Pattern, vein and shadow color", -14018044));
    public final NumberSetting shading = this.addSetting(new NumberSetting("Shading", "Flat color to fully lit faces", 0.6, 0.0, 1.0, 0.05));
    public final NumberSetting patternScale = this.addSetting(new NumberSetting("Pattern Scale", "Pattern cells per skin area", 1.0, 0.25, 4.0, 0.05));
    public final NumberSetting patternSpeed = this.addSetting(new NumberSetting("Pattern Speed", "Pattern drift and twinkle cycles per second", 0.25, 0.0, 2.0, 0.05));
    private static final List<String> j;
    public final BooleanSetting armor = this.addSetting(new BooleanSetting("Affect Armor", "Apply material to armor", false));
    public final BooleanSetting items = this.addSetting(new BooleanSetting("Affect Held Items", "Apply material to equipped items", false));
    public final BooleanSetting arms = this.addSetting(new BooleanSetting("First Person Arms", "Apply material to arms independently of held items", false));
    public final BooleanSetting third = this.addSetting(new BooleanSetting("Third Person", "Style the local player in third person", true));

    public boolean glassStyle() {
        return this.style.is("Liquid Glass");
    }

    public boolean chamsStyle() {
        return j.contains(this.style.getValue());
    }

    private boolean A() {
        return this.style.is("Camo") || this.style.is("Marble") || this.style.is("Glitter");
    }

    public int chamsPrimary() {
        return (Boolean)this.chamsTheme.getValue() != false ? Theme.accent : (Integer)this.primaryColor.getValue();
    }

    public int chamsSecondary() {
        return (Boolean)this.chamsTheme.getValue() != false ? Theme.secondary : (Integer)this.secondaryColor.getValue();
    }

    public ModelVisualRenderer.Material material() {
        return switch ((String)this.style.getValue()) {
            case "Rainbow Outline" -> ModelVisualRenderer.Material.RAINBOW;
            case "Hologram" -> ModelVisualRenderer.Material.HOLOGRAM;
            case "Liquid Glass" -> ModelVisualRenderer.Material.GLASS;
            case "Solid" -> ModelVisualRenderer.Material.CHAMS_SOLID;
            case "Glow" -> ModelVisualRenderer.Material.CHAMS_GLOW;
            case "Metallic" -> ModelVisualRenderer.Material.CHAMS_METALLIC;
            case "Camo" -> ModelVisualRenderer.Material.CHAMS_CAMO;
            case "Marble" -> ModelVisualRenderer.Material.CHAMS_MARBLE;
            case "Glitter" -> ModelVisualRenderer.Material.CHAMS_GLITTER;
            case "Ghost" -> ModelVisualRenderer.Material.CHAMS_GHOST;
            default -> null;
        };
    }

    public double bodyOpacity() {
        return this.glassStyle() ? (Double)this.glassOpacity.getValue() : (Double)this.opacity.getValue();
    }

    public boolean materialStyle() {
        return !this.style.is("Comets") && !this.style.is("Outline");
    }

    public boolean outlineStyle() {
        return this.materialStyle() || this.style.is("Outline");
    }

    public boolean stylesCape() {
        return this.style.is("Rainbow Outline") && (Boolean)this.cape.getValue() != false;
    }

    @Override
    public String getDisplayName() { return "Glass"; }

    @Override
    public List<String> getSearchAliases() { return List.of("SelfVisuals", "Self Visuals", "Liquid Glass", "Glass Hands", "Glass Body"); }

    public SelfVisuals() {
        super("SelfVisuals", "Adds colors and comets to your player", Category.VISUALS, -1);
        A = this;
        for (Setting setting : new Setting[]{this.speed, this.direction, this.scale, this.saturation, this.brightness}) {
            setting.visibleWhen(() -> this.style.is("Rainbow Outline"));
        }
        this.speed.visibleWhen(() -> this.style.is("Rainbow Outline") && !this.direction.is("Static"));
        for (Setting setting : new Setting[]{this.outlineColor, this.thickness, this.outlineOpacity, this.outlineBloom}) {
            setting.visibleWhen(() -> this.outlineStyle() && (Boolean)this.outline.getValue() != false);
        }
        this.cape.visibleWhen(() -> this.style.is("Rainbow Outline"));
        this.chamsTheme.visibleWhen(this::chamsStyle);
        this.primaryColor.visibleWhen(() -> this.chamsStyle() && (Boolean)this.chamsTheme.getValue() == false);
        this.secondaryColor.visibleWhen(() -> (this.A() || this.style.is("Metallic")) && (Boolean)this.chamsTheme.getValue() == false);
        this.shading.visibleWhen(() -> this.chamsStyle() && !this.style.is("Glow") && !this.style.is("Ghost"));
        this.patternScale.visibleWhen(this::A);
        this.patternSpeed.visibleWhen(this::A);
        for (Setting setting : new Setting[]{this.opacity, this.outline, this.modelBloom, this.armor, this.items, this.arms}) {
            setting.visibleWhen(this::materialStyle);
        }
        this.opacity.visibleWhen(() -> this.materialStyle() && !this.glassStyle());
        this.items.visibleWhen(() -> this.materialStyle() && !this.glassStyle());
        for (Setting setting : new Setting[]{this.glassOpacity, this.glassFlow, this.glassGloss, this.glassEdge, this.glassIridescence, this.glassEnhanced}) {
            setting.visibleWhen(this::glassStyle);
        }
        this.glassRefraction.visibleWhen(() -> this.glassStyle() && (Boolean)this.glassEnhanced.getValue() != false);
        this.outline.visibleWhen(this::outlineStyle);
        for (Setting setting : new Setting[]{this.cometSize, this.cometSpeed, this.cometRadius, this.cometTrail, this.cometGlow, this.cometBloom, this.cometTheme}) {
            setting.visibleWhen(() -> this.style.is("Comets"));
        }
        this.cometColor.visibleWhen(() -> this.style.is("Comets") && (Boolean)this.cometTheme.getValue() == false);
        this.cometTailColor.visibleWhen(() -> this.style.is("Comets") && (Boolean)this.cometTheme.getValue() == false);
        this.style.onChange(string -> {
            SelfVisuals.clearComets();
            BlacklistLog.info("SelfVisuals", "Style: {}", string);
        });
    }

    public List<Setting<?>> styleSettings() {
        return List.of(this.style, this.third, this.outline, this.armor, this.items, this.arms, this.cape);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.scale, this.saturation, this.brightness, this.chamsTheme, this.primaryColor, this.secondaryColor, this.shading, this.patternScale, this.opacity, this.outlineColor, this.thickness, this.outlineOpacity, this.outlineBloom, this.modelBloom, this.cometSize, this.cometGlow, this.cometBloom, this.cometTheme, this.cometColor, this.cometTailColor, this.glassOpacity, this.glassGloss, this.glassEdge, this.glassIridescence);
    }

    public List<Setting<?>> motionSettings() {
        return List.of(this.direction, this.speed, this.patternSpeed, this.cometSpeed, this.cometRadius, this.cometTrail, this.glassFlow);
    }

    public List<Setting<?>> glassSettings() {
        return List.of(this.glassEnhanced, this.glassRefraction);
    }

    public static SelfVisuals getInstance() {
        return A;
    }

    public boolean active() {
        return VisualRuntime.available() && VisualRuntime.stageAvailable("SelfVisuals") && this.isOperational() && (!this.glassStyle() || PlayerModel.getInstance() == null || !PlayerModel.getInstance().replacesBody()) && (Boolean)this.third.getValue() != false && this.isInGame() && !SelfVisuals.mc.options.getPerspective().isFirstPerson();
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean applies(LivingEntityRenderState livingEntityRenderState) {
        SelfVisuals selfVisuals = A;
        if (selfVisuals == null) return false;
        if (!selfVisuals.active()) return false;
        if (!selfVisuals.materialStyle()) return false;
        if (StreamProofRuntime.hidingWorldEffects()) return false;
        if (!VisualRuntime.replacesSelf((EntityRenderState)livingEntityRenderState)) return false;
        if (selfVisuals.glassStyle()) {
            if (!GlassMaterial.available()) return false;
        }
        if (!(livingEntityRenderState instanceof PlayerEntityRenderState)) return false;
        PlayerEntityRenderState playerEntityRenderState = (PlayerEntityRenderState)livingEntityRenderState;
        if (playerEntityRenderState.id != SelfVisuals.getMc().player.getId()) return false;
        return true;
    }

    @Override
    public void onEnable() {
        SelfVisuals.clearComets();
        BlacklistLog.info("SelfVisuals", "Style: {}; third-person: {}; first-person arms: {}", this.style.getValue(), this.third.getValue(), this.arms.getValue());
    }

    @Override
    public void onDisable() {
        SelfVisuals.clearComets();
        ModelVisualRenderer.clear();
        EntityMaskRenderer.close();
    }

    public static boolean stylesArmor(BipedEntityRenderState bipedEntityRenderState) {
        return !ModelVisualRenderer.isSubmitting() && SelfVisuals.applies((LivingEntityRenderState)bipedEntityRenderState) && (Boolean)SelfVisuals.A.armor.getValue() != false;
    }

    public static boolean replacesBody(LivingEntityRenderState livingEntityRenderState) {
        SelfVisuals selfVisuals = A;
        return selfVisuals != null && selfVisuals.isEnabled() && !ModelVisualRenderer.isSubmitting() && SelfVisuals.applies(livingEntityRenderState);
    }

    public static boolean replacesCape(PlayerEntityRenderState playerEntityRenderState) {
        return !ModelVisualRenderer.isSubmitting() && SelfVisuals.applies((LivingEntityRenderState)playerEntityRenderState) && A.stylesCape();
    }

    public static boolean submitArm(ModelPart modelPart, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, RenderLayer renderLayer, int n, int n2, Object object) {
        try {
            return !StreamProofPause.vanillaHandPass() && ModelVisualRenderer.submitArm(modelPart, matrixStack, orderedRenderCommandQueue, renderLayer, n, n2, (Sprite)object);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once("SelfVisuals", "First-person arm stage=material shader=model/material failed; restoring vanilla arms", runtimeException);
            SelfVisuals selfVisuals = A;
            if (selfVisuals != null) {
                selfVisuals.disable();
            }
            return false;
        }
    }

    public static void clearComets() {
        CometTrails cometTrails;
        SelfVisuals selfVisuals = A;
        CometTrails cometTrails2 = cometTrails = selfVisuals == null ? null : selfVisuals.z();
        if (cometTrails != null) {
            cometTrails.clear();
        }
    }

    public static void prepareComets(float f) {
        CometTrails cometTrails;
        SelfVisuals selfVisuals = A;
        if (selfVisuals == null) {
            return;
        }
        CometTrails cometTrails2 = cometTrails = selfVisuals.active() && selfVisuals.style.is("Comets") ? selfVisuals.Z() : null;
        if (cometTrails == null) {
            CometTrails cometTrails3 = selfVisuals.z();
            if (cometTrails3 != null) {
                cometTrails3.prepare(null, f);
            }
            return;
        }
        boolean bl = (Boolean)selfVisuals.cometTheme.getValue();
        cometTrails.prepare(new CometTrails.Comets((Double)selfVisuals.cometSize.getValue(), (Double)selfVisuals.cometSpeed.getValue(), (Double)selfVisuals.cometRadius.getValue(), (Double)selfVisuals.cometTrail.getValue(), (Double)selfVisuals.cometGlow.getValue(), (Boolean)selfVisuals.cometBloom.getValue(), bl ? Theme.accent : (Integer)selfVisuals.cometColor.getValue(), bl ? Theme.secondary : (Integer)selfVisuals.cometTailColor.getValue()), f);
    }

    public static boolean cometsGlowing() {
        SelfVisuals selfVisuals = A;
        CometTrails cometTrails = selfVisuals == null ? null : selfVisuals.z();
        return cometTrails != null && cometTrails.glowing();
    }

    public static void renderComets(Render3D render3D, boolean bl) {
        CometTrails cometTrails;
        SelfVisuals selfVisuals = A;
        CometTrails cometTrails2 = cometTrails = selfVisuals == null ? null : selfVisuals.z();
        if (cometTrails != null) {
            cometTrails.render(render3D, bl);
        }
    }

    private CometTrails Z() {
        return P ? (D == null ? null : D.get()) : this.p;
    }

    private CometTrails z() {
        return P ? (v == null ? null : v.get()) : this.p;
    }

    public static void useStreamedComets(Supplier<CometTrails> supplier, Supplier<CometTrails> supplier2) {
        if (!P) {
            throw new IllegalStateException("The streamed SelfVisuals host requires its bootstrap marker");
        }
        D = Objects.requireNonNull(supplier);
        v = Objects.requireNonNull(supplier2);
    }

    static {
        j = List.of("Solid", "Glow", "Metallic", "Camo", "Marble", "Glitter", "Ghost");
    }
}

