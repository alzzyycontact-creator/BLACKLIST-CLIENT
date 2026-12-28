/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.CustomSkyFactory
 *  net.minecraft.client.gl.Framebuffer
 *  net.minecraft.world.dimension.DimensionType$Skybox
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.block.enums.CameraSubmersionType
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.CustomSkyPass;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.SkyPalette;
import com.blacklist.render.VisualClock;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.enums.CameraSubmersionType;

public class CustomSky
extends Module {
    private static final boolean F = CustomSky.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<CustomSkyPass> w;
    private static Supplier<CustomSkyPass> s;
    private static CustomSky K;
    private final CustomSkyPass l = F ? null : new com.blacklist.loader.features.render.rn();
    private final ModeSetting g = this.addSetting(new ModeSetting("Sky Style", "World sky effect", "Nebula", "Nebula", "Ocean", "Blacklist Flag"));
    private final NumberSetting h = this.addSetting(new NumberSetting("Animation Speed", "Effect motion speed; zero freezes it", 0.5, 0.0, 2.0, 0.1));
    private final BooleanSetting R = this.addSetting(new BooleanSetting("Stars", "Keep a star field visible in the custom sky", true));
    private final NumberSetting x = this.addSetting(new NumberSetting("Star Brightness", "Star field brightness", 0.65, 0.0, 1.0, 0.05));
    private final BooleanSetting m = this.addSetting(new BooleanSetting("Clouds", "Show vanilla clouds", false));
    private final BooleanSetting C = this.addSetting(new BooleanSetting("Match Fog", "Blend atmospheric fog into the horizon", true));
    private final NumberSetting b = this.addSetting(new NumberSetting("Fog Distance", "Multiplier of vanilla atmospheric distance", 1.0, 0.1, 10.0, 0.1));
    private final NumberSetting O = this.addSetting(new NumberSetting("Nebula Brightness", "Overall nebula exposure", 1.0, 0.2, 2.0, 0.05));
    private final NumberSetting k = this.addSetting(new NumberSetting("Nebula Saturation", "Nebula color richness", 0.9, 0.0, 1.5, 0.05));
    private final NumberSetting c = this.addSetting(new NumberSetting("Nebula Intensity", "Cloud and highlight strength", 0.85, 0.0, 1.5, 0.05));
    private final NumberSetting j = this.addSetting(new NumberSetting("Nebula Animation Speed", "Cloud motion multiplier; zero freezes cloud motion", 1.0, 0.0, 3.0, 0.1));
    private final ModeSetting D = this.addSetting(new ModeSetting("Nebula Motion", "Flowing clouds or the original slow drift", "Flow", "Flow", "Classic"));
    private final NumberSetting u = this.w("Nebula Flow Strength", "Cloud deformation", 0.35, 0.0, 1.0, 0.05);
    private final NumberSetting i = this.w("Nebula Scale", "Cloud pattern scale", 1.0, 0.5, 2.0, 0.05);
    private final ColorSetting H = this.addSetting(new ColorSetting("Nebula Color", "Cloud artwork tint", -1));
    private final NumberSetting Q = this.addSetting(new NumberSetting("Star Density", "Procedural star field density", 0.45, 0.0, 1.0, 0.05));
    private final NumberSetting J = this.addSetting(new NumberSetting("Nebula Rotation Speed", "Degrees per second; zero stops rotation", 0.02, 0.0, 0.15, 0.01));
    private final BooleanSetting t = this.addSetting(new BooleanSetting("Show Vanilla Sun", "Show Minecraft's sun", false));
    private final BooleanSetting B = this.addSetting(new BooleanSetting("Show Vanilla Moon", "Show Minecraft's moon", false));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Horizon Blend", "Subtle fade into the fog palette", true));
    private final NumberSetting W = this.w("Exposure", "Sky brightness", 1.0, 0.25, 2.0, 0.05);
    private final NumberSetting z = this.w("Rotation Speed", "Degrees per second", 0.02, -0.2, 0.2, 0.01);
    private final ModeSetting U = this.addSetting(new ModeSetting("Sky Quality", "Procedural noise and caustic detail", "High", "Low", "Medium", "High", "Ultra"));
    private final NumberSetting p = this.w("Caustic Scale", "Size of the fluid light cells", 5.0, 2.0, 10.0, 0.25);
    private final NumberSetting T = this.w("Caustic Intensity", "Brightness of converging light", 0.65, 0.0, 1.5, 0.05);
    private final NumberSetting d = this.w("Caustic Distortion", "Fluid warping strength", 0.8, 0.0, 2.0, 0.1);
    private final ColorSetting G = this.addSetting(new ColorSetting("Ocean Base Color", "Deep water color", -16635057));
    private final ColorSetting S = this.addSetting(new ColorSetting("Ocean Highlight Color", "Caustic light color", -12133155));
    private SkyPalette f;

    private NumberSetting w(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    public ModeSetting styleSelector() {
        return this.g;
    }

    public List<Setting<?>> effectSettings() {
        return switch (this.mode()) {
            case "Nebula" -> List.of(this.O, this.k, this.c, this.D, this.j, this.u, this.i, this.H, this.J);
            case "Ocean" -> List.of(this.p, this.T, this.d, this.G, this.S);
            default -> List.of();
        };
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.O, this.k, this.c, this.H, this.T, this.G, this.S, this.W);
    }

    public List<Setting<?>> motionSettings() {
        return List.of(this.h, this.D, this.j, this.J, this.z);
    }

    public List<Setting<?>> atmosphereSettings() {
        return List.of(this.R, this.x, this.Q, this.m, this.t, this.B, this.r, this.C, this.b);
    }

    public List<Setting<?>> tuningSettings() {
        return List.of(this.u, this.i, this.p, this.d, this.U);
    }

    public String mode() {
        return (String)this.g.getValue();
    }

    public float animationSpeed() {
        return ((Double)this.h.getValue()).floatValue();
    }

    public float rotationSpeed() {
        return ((Double)this.z.getValue()).floatValue();
    }

    public float exposure() {
        return ((Double)this.W.getValue()).floatValue();
    }

    public boolean horizonBlend() {
        return (Boolean)this.r.getValue();
    }

    public float quality() {
        return this.U.getModes().indexOf(this.U.getValue());
    }

    public float causticScale() {
        return ((Double)this.p.getValue()).floatValue();
    }

    public float causticIntensity() {
        return ((Double)this.T.getValue()).floatValue();
    }

    public float causticDistortion() {
        return ((Double)this.d.getValue()).floatValue();
    }

    public int primaryColor() {
        return (Integer)this.G.getValue();
    }

    public int secondaryColor() {
        return (Integer)this.S.getValue();
    }

    public boolean sun() {
        return (Boolean)this.t.getValue();
    }

    public boolean moon() {
        return (Boolean)this.B.getValue();
    }

    public boolean proceduralStars() {
        return !this.g.is("Blacklist Flag");
    }

    public boolean nebula() {
        return this.g.is("Nebula");
    }

    public float nebulaBrightness() {
        return ((Double)this.O.getValue()).floatValue();
    }

    public float nebulaSaturation() {
        return ((Double)this.k.getValue()).floatValue();
    }

    public float nebulaIntensity() {
        return ((Double)this.c.getValue()).floatValue();
    }

    public float starDensity() {
        return ((Double)this.Q.getValue()).floatValue();
    }

    public float nebulaAnimation() {
        return ((Double)this.j.getValue()).floatValue();
    }

    public float nebulaRotation() {
        return ((Double)this.J.getValue()).floatValue();
    }

    public boolean nebulaFlowing() {
        return this.D.is("Flow");
    }

    public float nebulaFlow() {
        return ((Double)this.u.getValue()).floatValue();
    }

    public float nebulaScale() {
        return ((Double)this.i.getValue()).floatValue();
    }

    public int nebulaColor() {
        return (Integer)this.H.getValue();
    }

    public CustomSky() {
        super("CustomSky", "Swaps the sky for an animated custom one", Category.VISUALS, -1);
        K = this;
        for (Setting setting : new Setting[]{this.O, this.k, this.c, this.j, this.J, this.D, this.u, this.i, this.H}) {
            setting.visibleWhen(this::nebula);
        }
        this.u.visibleWhen(() -> this.nebula() && this.nebulaFlowing());
        for (Setting setting : new Setting[]{this.p, this.T, this.d, this.G, this.S}) {
            setting.visibleWhen(() -> this.g.is("Ocean"));
        }
        this.h.visibleWhen(() -> this.g.is("Ocean"));
        this.z.visibleWhen(() -> !this.nebula());
        this.W.visibleWhen(() -> !this.nebula());
        this.r.visibleWhen(() -> !this.nebula());
        this.U.visibleWhen(() -> this.g.is("Ocean"));
        this.R.visibleWhen(this::nebula);
        this.x.visibleWhen(() -> this.R.isVisible() && (Boolean)this.R.getValue() != false);
        this.Q.visibleWhen(this.x::isVisible);
    }

    @Override
    public void onEnable() {
        ShaderSkies.disableForLegacySky();
        CustomSkyPass customSkyPass = this.P();
        if (customSkyPass != null) {
            customSkyPass.requestRetry();
        }
    }

    public static CustomSky getInstance() {
        return K;
    }

    public static boolean skyDimension(DimensionType.Skybox skybox) {
        return skybox == DimensionType.Skybox.OVERWORLD || skybox == DimensionType.Skybox.END;
    }

    public static boolean active() {
        CustomSkyPass customSkyPass;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return K != null && K.isOperational() && (customSkyPass = K.y()) != null && customSkyPass.available(K.mode()) && minecraftClient.world != null && CustomSky.skyDimension(minecraftClient.world.getDimension().skybox()) && minecraftClient.gameRenderer.getCamera().getSubmersionType() == CameraSubmersionType.NONE;
    }

    public boolean render(Framebuffer framebuffer) {
        CustomSkyPass customSkyPass = this.y();
        return customSkyPass != null && customSkyPass.render(framebuffer, this);
    }

    public static void beginFrame() {
        if (K == null) {
            return;
        }
        CustomSkyPass customSkyPass = K.P();
        if (customSkyPass != null) {
            customSkyPass.beginFrame(K.isOperational() && MinecraftClient.getInstance().world != null);
        }
    }

    public static void closeSky() {
        if (K == null) {
            return;
        }
        CustomSkyPass customSkyPass = K.P();
        if (customSkyPass != null) {
            customSkyPass.close();
        }
    }

    private CustomSkyPass y() {
        return F ? (w == null ? null : w.get()) : this.l;
    }

    private CustomSkyPass P() {
        return F ? (s == null ? null : s.get()) : this.l;
    }

    public static void useStreamedPass(Supplier<CustomSkyPass> supplier, Supplier<CustomSkyPass> supplier2) {
        if (!F) {
            throw new IllegalStateException("The streamed CustomSky host requires its bootstrap marker");
        }
        w = Objects.requireNonNull(supplier);
        s = Objects.requireNonNull(supplier2);
    }

    private SkyPalette M(int n, int n2) {
        if (this.f == null || this.f.zenith() != n || this.f.horizon() != n2) {
            this.f = new SkyPalette(n, n2);
        }
        return this.f;
    }

    public SkyPalette palette() {
        if (this.g.is("Ocean")) {
            return this.M((Integer)this.G.getValue(), (Integer)this.G.getValue());
        }
        if (this.g.is("Blacklist Flag")) {
            return this.M(-1, -1);
        }
        return this.M(this.x(-16251885), this.x(-15265755));
    }

    private int x(int n) {
        float f = n >> 16 & 0xFF;
        float f2 = n >> 8 & 0xFF;
        float f3 = n & 0xFF;
        float f4 = f * 0.2126f + f2 * 0.7152f + f3 * 0.0722f;
        float f5 = this.nebulaSaturation();
        float f6 = this.nebulaBrightness();
        int n2 = (int)Math.clamp((f4 + (f - f4) * f5) * f6, 0.0f, 255.0f);
        int n3 = (int)Math.clamp((f4 + (f2 - f4) * f5) * f6, 0.0f, 255.0f);
        int n4 = (int)Math.clamp((f4 + (f3 - f4) * f5) * f6, 0.0f, 255.0f);
        return 0xFF000000 | n2 << 16 | n3 << 8 | n4;
    }

    public float time() {
        return (float)(VisualClock.time() * (Double)this.h.getValue());
    }

    public float stars() {
        return !this.g.is("Blacklist Flag") && (Boolean)this.R.getValue() != false ? ((Double)this.x.getValue()).floatValue() : 0.0f;
    }

    public boolean clouds() {
        return (Boolean)this.m.getValue();
    }

    public boolean matchFog() {
        return (Boolean)this.C.getValue();
    }

    public float getFogDistance() {
        return ((Double)this.b.getValue()).floatValue();
    }
}

