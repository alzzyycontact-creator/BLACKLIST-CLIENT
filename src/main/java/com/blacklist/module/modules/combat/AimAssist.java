/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.AimAssistFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.registry.tag.ItemTags
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.RotationController;
import com.blacklist.loader.MouseAssist;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.network.ClientPlayerEntity;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class AimAssist
extends Module {
    private static AimAssist L;
    private final NumberSetting D = this.addSetting(new NumberSetting(this, "Anubis Range", "Maximum eye-to-hitbox acquisition distance", 4.0, 3.0, 6.0, 0.1){

        @Override
        public String getDisplayName() {
            return "Range";
        }
    });
    private final NumberSetting l = this.addSetting(new NumberSetting(this, "Anubis FOV", "Total acquisition width around the crosshair", 60.0, 10.0, 180.0, 5.0){

        @Override
        public String getDisplayName() {
            return "FOV";
        }
    });
    private final NumberSetting m = this.addSetting(new NumberSetting(this, "Anubis Speed", "Maximum correction in degrees per second, varied slightly for each target", 60.0, 10.0, 180.0, 5.0){

        @Override
        public String getDisplayName() {
            return "Speed";
        }
    });
    private final BooleanSetting N = this.addSetting(new BooleanSetting(this, "Anubis Weapons Only", "Require a sword, axe, spear, mace or trident", true){

        @Override
        public String getDisplayName() {
            return "Weapons Only";
        }
    });
    private final BooleanSetting g = this.addSetting(new BooleanSetting(this, "Anubis Vertical", "Also ease pitch toward the target's core", true){

        @Override
        public String getDisplayName() {
            return "Vertical";
        }
    });
    private static final boolean P;
    private static Supplier<MouseAssist> T;
    private static Supplier<MouseAssist> F;
    private MouseAssist p;
    private long W;
    private ClientPlayerEntity Y;
    private Object h;
    private static final String u = "No eligible target";
    private String A = "Waiting for input";
    private String z = "";
    private String S = "";

    public AimAssist() {
        super("Aim Assist", "Gently pulls your aim toward targets while you're aiming", Category.COMBAT, -1);
        L = this;
        for (Setting<?> setting : this.getSettings()) {
            setting.onChange(object -> this.N("Settings changed"));
        }
        this.C();
    }

    private void C() {
        for (Setting setting : List.of(new BooleanSetting("Require Attack", "Retired profile value", true), new BooleanSetting("Weapons Only", "Retired profile value", true), new BooleanSetting("Players Only", "Retired profile value", true), new BooleanSetting("Vertical Assistance", "Retired profile value", false), new NumberSetting("Range", "Retired profile value", 3.0, 0.5, 6.0, 0.25), new NumberSetting("Aim Cone", "Retired profile value", 60.0, 10.0, 180.0, 5.0), new NumberSetting("Correction Speed", "Retired profile value", 60.0, 5.0, 180.0, 5.0))) {
            this.addSetting(setting).visibleWhen(() -> false);
        }
    }

    private String e() {
        MinecraftClient minecraftClient = AimAssist.getMc();
        if (minecraftClient.player == null || minecraftClient.world == null || minecraftClient.interactionManager == null) {
            return "Waiting for world";
        }
        if (!minecraftClient.player.isAlive() || minecraftClient.player.isSpectator() || minecraftClient.player.isSleeping()) {
            return "Paused: player unavailable";
        }
        if (minecraftClient.currentScreen != null || minecraftClient.getOverlay() != null) {
            return "Paused: menu open";
        }
        if (!minecraftClient.isWindowFocused() || !minecraftClient.mouse.isCursorLocked()) {
            return "Paused: mouse not captured";
        }
        if (minecraftClient.getCameraEntity() != minecraftClient.player) {
            return "Paused: camera is on another entity";
        }
        if (CameraState.owner() != CameraState.Owner.NONE) {
            return "Paused: camera held by " + AimAssist.j(CameraState.owner());
        }
        if (RotationController.hasOwner()) {
            return "Paused: rotation held by " + AimAssist.j(RotationController.owner());
        }
        if (minecraftClient.player.isUsingItem() || minecraftClient.options.useKey.isPressed()) {
            return "Paused: using an item";
        }
        if (((Boolean)this.N.getValue()).booleanValue() && !AimAssist.h((PlayerEntity)minecraftClient.player)) {
            return "Waiting for a melee weapon";
        }
        return null;
    }

    private static String j(Enum<?> enum_) {
        if (enum_ == null) {
            return "another module";
        }
        String string = enum_.name().replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(string.charAt(0)) + string.substring(1);
    }

    private static boolean h(PlayerEntity playerEntity) {
        ItemStack itemStack = playerEntity.getMainHandStack();
        return itemStack.isIn(ItemTags.SWORDS) || itemStack.isIn(ItemTags.AXES) || itemStack.isIn(ItemTags.SPEARS) || itemStack.isOf(Items.MACE) || itemStack.isOf(Items.TRIDENT);
    }

    public static void nativeAttack(PlayerEntity playerEntity, Entity entity2) {
        MouseAssist mouseAssist;
        PlayerEntity playerEntity2;
        AimAssist aimAssist = L;
        MinecraftClient minecraftClient = AimAssist.getMc();
        if (aimAssist != null && playerEntity == minecraftClient.player && entity2 instanceof PlayerEntity && (playerEntity2 = (PlayerEntity)entity2).isAlive() && !playerEntity2.isRemoved() && playerEntity2.getEntityWorld() == minecraftClient.world && (mouseAssist = aimAssist.a()) != null) {
            mouseAssist.hit(playerEntity2, System.nanoTime() / 1000000L);
        }
    }

    public static MouseAssist.Nudge mouseNudge(ClientPlayerEntity clientPlayerEntity, double d, double d2, double d3) {
        AimAssist aimAssist = L;
        if (aimAssist == null || !aimAssist.isRuntimeActive()) {
            return MouseAssist.Nudge.STILL;
        }
        // The bypass core owns the "do not be seen" decision. When staff are close
        // enough to watch, no correction is applied at all, so there is no snap for
        // them to catch and nothing to explain afterwards.
        if (com.blacklist.module.modules.finding.BypassCore.rotationPinned()) {
            return MouseAssist.Nudge.STILL;
        }
        try {
            return aimAssist.F(clientPlayerEntity, d, d2, d3);
        }
        catch (RuntimeException runtimeException) {
            aimAssist.N("Paused: aim correction failed");
            BlacklistLog.error("AimAssist", "Mouse correction failed; disabling and retaining native input", runtimeException);
            aimAssist.disable();
            return MouseAssist.Nudge.STILL;
        }
    }

    private MouseAssist.Nudge F(ClientPlayerEntity clientPlayerEntity, double d, double d2, double d3) {
        String string = this.e();
        if (string != null || clientPlayerEntity != AimAssist.mc.player) {
            this.N(string == null ? "Waiting for input" : string);
            return MouseAssist.Nudge.STILL;
        }
        MouseAssist mouseAssist = this.Y();
        if (mouseAssist == null) {
            this.N("Waiting for the feature to load");
            return MouseAssist.Nudge.STILL;
        }
        this.U(clientPlayerEntity, mouseAssist);
        MouseAssist.Nudge nudge = mouseAssist.frame(clientPlayerEntity, d, d2, d3, System.nanoTime() / 1000000L, (Double)this.D.getValue(), (Double)this.l.getValue(), (Double)this.m.getValue(), (Boolean)this.g.getValue());
        this.F(mouseAssist.status());
        return nudge;
    }

    private void U(ClientPlayerEntity clientPlayerEntity, MouseAssist mouseAssist) {
        if (this.Y == clientPlayerEntity && this.h == AimAssist.mc.world) {
            return;
        }
        mouseAssist.bind(this.Y != null, AimAssist.mc.world);
        this.N("Waiting for input");
        this.Y = clientPlayerEntity;
        this.h = AimAssist.mc.world;
    }

    private String Y2() {
        MouseAssist mouseAssist = this.a();
        return mouseAssist == null ? "" : mouseAssist.nearestRejection(AimAssist.mc.player, (Double)this.D.getValue(), (Double)this.l.getValue());
    }

    private void F(String string) {
        if (this.A.equals(string)) {
            return;
        }
        this.A = string;
        if (!string.equals(u)) {
            this.z = "";
        }
    }

    private void S() {
        if (this.A.equals(u)) {
            this.z = this.Y2();
        }
        String string = this.A + this.z;
        long l = System.nanoTime() / 1000000L;
        if (string.equals(this.S) || l - this.W < 1000L) {
            return;
        }
        this.W = l;
        this.S = string;
        BlacklistLog.info("AimAssist", "{}", string);
    }

    private void N(String string) {
        MouseAssist mouseAssist = this.a();
        if (mouseAssist != null) {
            mouseAssist.reset();
        }
        this.F(string);
    }

    private MouseAssist Y() {
        return P ? (T == null ? null : T.get()) : this.I();
    }

    private MouseAssist a() {
        return P ? (F == null ? null : F.get()) : this.I();
    }

    private MouseAssist I() {
        if (this.p == null) {
            this.p = null;
        }
        return this.p;
    }

    public static void useStreamedAssist(Supplier<MouseAssist> supplier, Supplier<MouseAssist> supplier2) {
        if (!P) {
            throw new IllegalStateException("The streamed Aim Assist host requires its bootstrap marker");
        }
        T = Objects.requireNonNull(supplier);
        F = Objects.requireNonNull(supplier2);
    }

    public static void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        AimAssist aimAssist = L;
        if (aimAssist != null && aimAssist.Y == clientPlayerEntity) {
            aimAssist.N("Waiting for input");
        }
    }

    public static void validateInputContext() {
        AimAssist aimAssist = L;
        if (aimAssist == null) {
            return;
        }
        MinecraftClient minecraftClient = AimAssist.getMc();
        MouseAssist mouseAssist = aimAssist.a();
        if (mouseAssist != null) {
            mouseAssist.expireHit(minecraftClient.world, System.nanoTime() / 1000000L);
        }
        if (!aimAssist.isRuntimeActive()) {
            aimAssist.N("Waiting for input");
            return;
        }
        String string = aimAssist.e();
        if (string != null || aimAssist.Y != minecraftClient.player || aimAssist.h != minecraftClient.world) {
            aimAssist.N(string == null ? "Waiting for input" : string);
        }
    }

    @Override
    public void onTick() {
        AimAssist.validateInputContext();
        this.S();
    }

    @Override
    public void onEnable() {
        this.N("Waiting for input");
        this.S = "";
        BlacklistLog.info("AimAssist", "Aim assistance active; range={}, FOV={}, speed={}, weapons={}, vertical={}", this.D.getValue(), this.l.getValue(), this.m.getValue(), this.N.getValue(), this.g.getValue());
    }

    @Override
    public void onDisable() {
        this.N("Waiting for input");
        this.Y = null;
        this.h = null;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    @Override
    public String getStatus() {
        return this.A + this.z;
    }

    static {
        P = AimAssist.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

