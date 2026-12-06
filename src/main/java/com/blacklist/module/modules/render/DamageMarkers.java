/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.DamageLabelFactory
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.ControlServices;
import com.blacklist.loader.DamageLabels;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;

public final class DamageMarkers
extends Module {
    private static final boolean O = DamageMarkers.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<DamageLabels> J;
    private static Supplier<DamageLabels> v;
    private static DamageMarkers u;
    private final NumberSetting L = this.addSetting(new NumberSetting("Size", "Damage text size", 1.0, 0.5, 2.5, 0.1));
    private final NumberSetting i = this.addSetting(new NumberSetting("Life Time", "Marker lifetime in milliseconds", 1000.0, 300.0, 2500.0, 100.0));
    private final BooleanSetting P = this.addSetting(new BooleanSetting("Self Damage", "Show your own health loss", true));
    private final BooleanSetting K = this.addSetting(new BooleanSetting("Friend Hits", "Show damage attributed to friends", true));
    private final ModeSetting x = this.addSetting(new ModeSetting("Color", "Color by damage or a chosen tint", "Damage", "Damage", "Custom"));
    private final ColorSetting G = this.addSetting(new ColorSetting("Custom Color", "Chosen damage marker tint", -48060));
    private final DamageLabels Q = O ? null : new com.blacklist.loader.features.render.u();
    private final Predicate<Entity> Y = this::f;

    public DamageMarkers() {
        super("Damage Markers", "Shows floating numbers for damage you deal and health you lose", Category.VISUALS, -1);
        u = this;
        this.G.visibleWhen(() -> this.x.is("Custom"));
    }

    @Override
    public List<String> getSearchAliases() { return List.of("3D Damage Pops", "Damage Numbers"); }

    public static DamageMarkers getInstance() {
        return u;
    }

    public List<Setting<?>> sourceSettings() {
        return List.of(this.P, this.K);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.L, this.i, this.x, this.G);
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info("DamageMarkers", "Enabled; observed health loss, 8-block trigger range, 256 marker budget", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    public void clear() {
        DamageLabels damageLabels = this.k();
        if (damageLabels != null) {
            damageLabels.clear();
        }
    }

    private boolean f(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }
        MiddleClickFriend middleClickFriend = ControlServices.module(MiddleClickFriend.class);
        return middleClickFriend != null && middleClickFriend.isFriend(entity.getName().getString());
    }

    private DamageLabels H() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return null;
        }
        DamageLabels damageLabels = this.K();
        if (damageLabels != null) {
            damageLabels.bind(DamageMarkers.getMc().world, this.getPlayer());
        }
        return damageLabels;
    }

    public void onAttack(Entity entity) {
        LivingEntity livingEntity;
        DamageLabels damageLabels;
        block3: {
            block2: {
                damageLabels = this.H();
                if (damageLabels == null || !(entity instanceof LivingEntity)) break block2;
                livingEntity = (LivingEntity)entity;
                if (entity != this.getPlayer()) break block3;
            }
            return;
        }
        damageLabels.attack(livingEntity);
    }

    public void onDamage(EntityDamageS2CPacket entityDamageS2CPacket) {
        DamageLabels damageLabels = this.H();
        if (damageLabels != null) {
            damageLabels.damage(DamageMarkers.getMc().world, (PlayerEntity)this.getPlayer(), entityDamageS2CPacket, (Boolean)this.P.getValue(), (Boolean)this.K.getValue(), this.Y);
        }
    }

    public void onAnimation(EntityAnimationS2CPacket entityAnimationS2CPacket) {
        DamageLabels damageLabels = this.H();
        if (damageLabels != null && ((Boolean)this.K.getValue()).booleanValue()) {
            damageLabels.animation(DamageMarkers.getMc().world, entityAnimationS2CPacket, this.Y);
        }
    }

    @Override
    public void onTick() {
        DamageLabels damageLabels = this.H();
        if (damageLabels == null) {
            this.clear();
            return;
        }
        damageLabels.tick(DamageMarkers.getMc().world, (PlayerEntity)this.getPlayer(), (Boolean)this.P.getValue(), (Boolean)this.K.getValue(), (Double)this.i.getValue() / 1000.0, this.Y);
    }

    public void prepare(CameraRenderState cameraRenderState) {
        DamageLabels damageLabels = this.H();
        if (damageLabels != null) {
            damageLabels.prepare(cameraRenderState, (Double)this.L.getValue(), this.x.is("Custom"), (Integer)this.G.getValue());
        }
    }

    public void render(MatrixStack matrixStack, CameraRenderState cameraRenderState) {
        if (!this.isRuntimeActive()) {
            return;
        }
        DamageLabels damageLabels = this.K();
        if (damageLabels != null) {
            damageLabels.render(matrixStack, cameraRenderState, DamageMarkers.getMc().world);
        }
    }

    public void endFrame() {
        DamageLabels damageLabels = this.k();
        if (damageLabels != null) {
            damageLabels.endFrame();
        }
    }

    private DamageLabels K() {
        return O ? (J == null ? null : J.get()) : this.Q;
    }

    private DamageLabels k() {
        return O ? (v == null ? null : v.get()) : this.Q;
    }

    public static void useStreamedLabels(Supplier<DamageLabels> supplier, Supplier<DamageLabels> supplier2) {
        if (!O) {
            throw new IllegalStateException("The streamed Damage Markers host requires its bootstrap marker");
        }
        J = Objects.requireNonNull(supplier);
        v = Objects.requireNonNull(supplier2);
    }
}

