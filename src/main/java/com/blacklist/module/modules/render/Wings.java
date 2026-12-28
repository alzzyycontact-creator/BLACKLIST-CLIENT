/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.WingsFactory
 *  net.minecraft.client.render.entity.state.BipedEntityRenderState
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.ControlServices;
import com.blacklist.loader.WingPair;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.Theme;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.math.MatrixStack;

public final class Wings
extends Module {
    public static final String LUMINOUS = "Luminous";
    public static final String ENDER_DRAGON = "Ender Dragon";
    private static Wings x;
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Self", "Show your wings in third person", true));
    private final BooleanSetting H = this.addSetting(new BooleanSetting("Friends", "Show wings on friends", true));
    private final BooleanSetting B = this.addSetting(new BooleanSetting("Others", "Show wings on other players", false));
    private final NumberSetting T = this.addSetting(new NumberSetting("Size", "Wing size", 1.0, 0.75, 1.35, 0.05));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Custom Colors", "Cycle between your two colors", true));
    private final ColorSetting i = this.addSetting(new ColorSetting("Color 1", "First wing color", -52586));
    private final ColorSetting d = this.addSetting(new ColorSetting("Color 2", "Second wing color", -13461761));
    private final ModeSetting b = this.addSetting(new ModeSetting("Style", "Wing design", "Luminous", "Luminous", "Ender Dragon"));
    private final ColorSetting m = this.addSetting(new ColorSetting("Dragon Color", "Tints the Ender Dragon texture; white keeps it vanilla and alpha sets opacity", -1));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Replace Elytra", "Wear the wings in place of an elytra, opening, diving and beating with the flight", true));
    public static final int MAX_OTHER_WEARERS = 32;
    private static final boolean K;
    private static Supplier<WingPair> N;
    private static Supplier<WingPair> S;
    private final WingPair p = K ? null : new com.blacklist.loader.features.render.rg();

    public Wings() {
        super("Wings", "Wear glowing wings or Ender Dragon wings", Category.VISUALS, -1);
        x = this;
        this.M.visibleWhen(() -> this.b.is(LUMINOUS));
        this.i.visibleWhen(() -> this.b.is(LUMINOUS) && (Boolean)this.M.getValue() != false);
        this.d.visibleWhen(() -> this.b.is(LUMINOUS) && (Boolean)this.M.getValue() != false);
        this.m.visibleWhen(() -> this.b.is(ENDER_DRAGON));
        this.b.onChange(string -> BlacklistLog.info("Wings", "Style={}", string));
        this.A.onChange(bl -> BlacklistLog.info("Wings", bl != false ? "Replace Elytra on; wings show in place of a worn elytra" : "Replace Elytra off; elytra wearers keep the vanilla elytra and show no wings", new Object[0]));
    }

    public static Wings getInstance() {
        return x;
    }

    public List<Setting<?>> wearerSettings() {
        return List.of(this.F, this.H, this.B, this.A);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.b, this.T, this.M, this.i, this.d, this.m);
    }

    public boolean enderDragon() {
        return this.b.is(ENDER_DRAGON);
    }

    public Preview preview() {
        if (!this.isOperational() || !((Boolean)this.F.getValue()).booleanValue()) {
            return null;
        }
        if (this.enderDragon()) {
            return (Integer)this.m.getValue() >>> 24 == 0 ? null : new Preview(true, ((Double)this.T.getValue()).floatValue(), 0, 0, (Integer)this.m.getValue());
        }
        return new Preview(false, ((Double)this.T.getValue()).floatValue(), (Boolean)this.M.getValue() != false ? (Integer)this.i.getValue() : Theme.accent, (Boolean)this.M.getValue() != false ? (Integer)this.d.getValue() : Theme.secondary, 0);
    }

    public static int primary(int n, int n2, double d) {
        return ColorUtil.mix(n, n2, (Math.sin(d * 2.0) + 1.0) / 2.0);
    }

    public static int secondary(int n, int n2, double d) {
        return ColorUtil.mix(n, n2, (Math.sin(d * 2.0 + 2.1) + 1.0) / 2.0);
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("Wings", (this.enderDragon() ? "Ender Dragon wings enabled; vanilla dragon wing parts on the native torso, 48 quads per wearer, 32 nearby previews" : "Articulated membrane wings enabled on the native torso; shared bloom, 146 base quads per wearer, 32 nearby previews") + ((Boolean)this.A.getValue() != false ? "; replacing worn elytras" : "; elytra wearers keep the vanilla elytra"), new Object[0]);
    }

    @Override
    public void onDisable() {
        WingPair wingPair = this.L();
        if (wingPair != null) {
            wingPair.clear();
        }
    }

    public static boolean replacesElytra(BipedEntityRenderState bipedEntityRenderState) {
        Wings wings = x;
        if (wings == null) {
            return false;
        }
        WingPair wingPair = wings.L();
        return wingPair != null && wingPair.covers(bipedEntityRenderState);
    }

    public void prepare(float f) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        if (!this.isOperational() || !this.isInGame()) {
            WingPair wingPair = this.L();
            if (wingPair != null) {
                wingPair.prepare(null, f);
            }
            return;
        }
        WingPair wingPair = this.i();
        if (wingPair == null) {
            WingPair wingPair2 = this.L();
            if (wingPair2 != null) {
                wingPair2.prepare(null, f);
            }
            return;
        }
        MiddleClickFriend middleClickFriend = ControlServices.module(MiddleClickFriend.class);
        boolean bl = (Boolean)this.H.getValue();
        boolean bl2 = (Boolean)this.B.getValue();
        Predicate<PlayerEntity> predicate = playerEntity -> middleClickFriend != null && middleClickFriend.isFriend(playerEntity.getName().getString()) ? bl : bl2;
        wingPair.prepare(new WingPair.Look((Boolean)this.F.getValue(), predicate, ((Double)this.T.getValue()).floatValue(), (Boolean)this.M.getValue() != false ? (Integer)this.i.getValue() : Theme.accent, (Boolean)this.M.getValue() != false ? (Integer)this.d.getValue() : Theme.secondary, this.enderDragon(), (Integer)this.m.getValue(), (Boolean)this.A.getValue(), (String)this.b.getValue()), f);
    }

    public boolean renderDragon(MatrixStack matrixStack, RenderBatch renderBatch) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return false;
        if (!this.isOperational()) {
            return false;
        }
        WingPair wingPair = this.L();
        return wingPair != null && wingPair.renderDragon(matrixStack, renderBatch);
    }

    public void render(Render3D render3D, RenderBatch renderBatch) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        if (!this.isOperational()) {
            return;
        }
        WingPair wingPair = this.L();
        if (wingPair != null) {
            wingPair.render(render3D, renderBatch);
        }
    }

    public boolean glowing() {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return false;
        if (!this.isOperational()) {
            return false;
        }
        WingPair wingPair = this.L();
        return wingPair != null && wingPair.glowing();
    }

    public void renderGlow(Render3D render3D, RenderBatch renderBatch) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) return;
        if (!this.glowing()) {
            return;
        }
        WingPair wingPair = this.L();
        if (wingPair != null) {
            wingPair.renderGlow(render3D, renderBatch);
        }
    }

    public Preview menuPreview() {
        return this.u() == null ? null : this.preview();
    }

    public WingPair.MenuWearer menuWearer(WingPair.MenuWearer menuWearer) {
        WingPair wingPair = this.u();
        return wingPair == null ? null : wingPair.menuWearer(menuWearer);
    }

    private WingPair u() {
        return this.isOperational() ? this.i() : this.L();
    }

    private WingPair i() {
        return K ? (N == null ? null : N.get()) : this.p;
    }

    private WingPair L() {
        return K ? (S == null ? null : S.get()) : this.p;
    }

    public static void useStreamedPair(Supplier<WingPair> supplier, Supplier<WingPair> supplier2) {
        if (!K) {
            throw new IllegalStateException("The streamed Wings host requires its bootstrap marker");
        }
        N = Objects.requireNonNull(supplier);
        S = Objects.requireNonNull(supplier2);
    }

    static {
        K = Wings.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    public record Preview(boolean dragon, float size, int first, int second, int dragonColor) {
    }
}

