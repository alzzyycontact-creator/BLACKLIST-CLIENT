/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.TapFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.registry.tag.ItemTags
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatServices;
import com.blacklist.control.ControlServices;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.gui.KeystrokesHud;
import com.blacklist.loader.ForwardTap;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.Fly;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.network.ClientPlayerEntity;

public final class WTap
extends Module {
    private static WTap j;
    private final BooleanSetting u = this.addSetting(new BooleanSetting("Players Only", "Only release forward after attacking a player", true));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Weapons Only", "Require a held melee weapon", true));
    private final NumberSetting N = this.addSetting(new NumberSetting("Release Duration", "Forward release in native input ticks", 1.0, 1.0, 3.0, 1.0));
    private static final boolean v;
    private static Supplier<ForwardTap> U;
    private static Supplier<ForwardTap> m;
    private ForwardTap c;
    private ClientPlayerEntity L;
    private Object A;
    private String k = "Waiting for a sprint attack";

    public WTap() {
        super("W Tap", "Lets go of forward for a moment after a charged sprint hit", Category.COMBAT, -1);
        j = this;
    }

    public static void beforeAttack(PlayerEntity playerEntity, Entity entity) {
        EntityHitResult entityHitResult;
        HitResult hitResult;
        WTap wTap = j;
        if (wTap == null || playerEntity != WTap.getMc().player) {
            return;
        }
        ForwardTap forwardTap = wTap.U();
        if (forwardTap != null) {
            forwardTap.forgetAttack();
        }
        if (!wTap.isRuntimeActive() || playerEntity != WTap.getMc().player || !(playerEntity instanceof ClientPlayerEntity)) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)playerEntity;
        ForwardTap forwardTap2 = wTap.m();
        if (forwardTap2 == null) {
            return;
        }
        boolean bl = !InteractionController.automatedAttack() && WTap.mc.options.attackKey.isPressed() && (hitResult = WTap.mc.crosshairTarget) instanceof EntityHitResult && (entityHitResult = (EntityHitResult)hitResult).getEntity() == entity;
        boolean bl2 = wTap.f(entity);
        boolean bl3 = forwardTap2.qualifies(bl, wTap.q(clientPlayerEntity), clientPlayerEntity.isSprinting(), WTap.mc.options.forwardKey.isPressed(), WTap.mc.options.backKey.isPressed(), WTap.mc.options.sneakKey.isPressed(), clientPlayerEntity.getAttackCooldownProgress(0.5f), bl2);
        forwardTap2.beginAttack(playerEntity, entity, bl3);
        if (bl3) {
            wTap.L = clientPlayerEntity;
            wTap.A = WTap.mc.world;
        }
    }

    public static void nativeAttack(PlayerEntity playerEntity, Entity entity) {
        ForwardTap forwardTap;
        WTap wTap = j;
        ForwardTap forwardTap2 = forwardTap = wTap == null ? null : wTap.U();
        if (forwardTap != null) {
            forwardTap.observeAttack(playerEntity, entity);
        }
    }

    public static void afterAttack(PlayerEntity playerEntity, Entity entity) {
        WTap wTap = j;
        if (wTap == null || playerEntity != WTap.getMc().player) {
            return;
        }
        ForwardTap forwardTap = wTap.U();
        if (forwardTap != null && forwardTap.finishAttack(playerEntity, entity) && wTap.isRuntimeActive() && playerEntity == wTap.L && wTap.q(wTap.L)) {
            forwardTap.arm(((Double)wTap.N.getValue()).intValue());
            wTap.k = "Forward release queued";
            BlacklistLog.debug("WTap", "Executed manual sprint attack; release queued for {} input ticks", ((Double)wTap.N.getValue()).intValue());
        }
    }

    public static PlayerInput assistInput(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        WTap wTap = j;
        if (wTap == null || !wTap.isRuntimeActive()) {
            return playerInput;
        }
        ForwardTap forwardTap = wTap.m();
        if (forwardTap == null) {
            return playerInput;
        }
        if (wTap.L != clientPlayerEntity || wTap.A != WTap.getMc().world || !wTap.q(clientPlayerEntity) || !playerInput.comp_3159() || playerInput.comp_3160() || playerInput.sneak()) {
            wTap.F("Input or movement context changed");
            return playerInput;
        }
        if (!forwardTap.poll(clientPlayerEntity.age, true)) {
            wTap.k = "Waiting for a sprint attack";
            return playerInput;
        }
        wTap.k = "Releasing forward";
        KeystrokesHud.assistedForwardRelease();
        clientPlayerEntity.setSprinting(false);
        PlayerInput playerInput2 = forwardTap.release(playerInput);
        clientPlayerEntity.input.movementVector = forwardTap.vector(playerInput2);
        return playerInput2;
    }

    public static boolean suppressSprint() {
        WTap wTap = j;
        MinecraftClient minecraftClient = WTap.getMc();
        if (wTap == null || !wTap.isRuntimeActive() || minecraftClient.player == null) {
            return false;
        }
        if (wTap.L != minecraftClient.player || wTap.A != minecraftClient.world || !wTap.q(minecraftClient.player)) {
            wTap.F("Sprint ownership changed");
            return false;
        }
        ForwardTap forwardTap = wTap.U();
        return forwardTap != null && forwardTap.suppressing(minecraftClient.player.age);
    }

    private boolean q(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity == null || clientPlayerEntity != WTap.getMc().player || !MovementControl.canMove() || !InteractionController.ready() || !mc.isWindowFocused() || CameraState.owner() != CameraState.Owner.NONE || clientPlayerEntity.isUsingItem() || clientPlayerEntity.isTouchingWater() || clientPlayerEntity.isInLava() || clientPlayerEntity.isClimbing() || clientPlayerEntity.hasVehicle() || clientPlayerEntity.getAbilities().flying || clientPlayerEntity.isGliding() || clientPlayerEntity.isSleeping() || clientPlayerEntity.hasBlindnessEffect() || clientPlayerEntity.noClip || clientPlayerEntity.isInSneakingPose() || clientPlayerEntity.isSneaking() || CombatServices.tunnelSteering()) {
            return false;
        }
        AirStuck airStuck = AirStuck.getInstance();
        Fly fly = Fly.getInstance();
        return !(airStuck != null && airStuck.shouldFreeze() || ControlServices.elytraHoldsMotion() || fly != null && fly.controlsMotion() || Aura.suppressSprint());
    }

    private boolean f(Entity entity) {
        block5: {
            block4: {
                if (!(entity instanceof LivingEntity)) break block4;
                LivingEntity livingEntity = (LivingEntity)entity;
                if (entity != WTap.mc.player && livingEntity.isAlive() && !entity.isRemoved() && !entity.isSpectator() && entity.getEntityWorld() == WTap.mc.world && !entity.isInvisible() && !WTap.mc.player.isTeammate(entity) && (!((Boolean)this.u.getValue()).booleanValue() || entity instanceof PlayerEntity) && WTap.mc.player.canSee(entity) && !(InteractionController.distance(entity) > WTap.mc.player.getEntityInteractionRange() + 1.0E-7)) break block5;
            }
            return false;
        }
        if (((Boolean)this.F.getValue()).booleanValue() && !WTap.meleeWeapon((PlayerEntity)WTap.mc.player)) {
            return false;
        }
        MiddleClickFriend middleClickFriend = ControlServices.module(MiddleClickFriend.class);
        return !(entity instanceof PlayerEntity) || middleClickFriend == null || !middleClickFriend.isFriend(entity.getName().getString());
    }

    public static boolean meleeWeapon(PlayerEntity playerEntity) {
        ItemStack itemStack = playerEntity.getMainHandStack();
        return !itemStack.isEmpty() && (itemStack.isIn(ItemTags.field_42611) || itemStack.isIn(ItemTags.field_42612) || itemStack.isIn(ItemTags.field_63258));
    }

    private void F(String string) {
        ForwardTap forwardTap = this.U();
        if (forwardTap != null) {
            if (forwardTap.pending()) {
                BlacklistLog.debug("WTap", "Release cancelled: {}; native input resumes", string);
            }
            forwardTap.clear();
        }
        this.k = "Waiting for a sprint attack";
    }

    private ForwardTap m() {
        return v ? (U == null ? null : U.get()) : this.j();
    }

    private ForwardTap U() {
        return v ? (m == null ? null : m.get()) : this.j();
    }

    private ForwardTap j() {
        if (this.c == null) {
            this.c = null;
        }
        return this.c;
    }

    public static void useStreamedTap(Supplier<ForwardTap> supplier, Supplier<ForwardTap> supplier2) {
        if (!v) {
            throw new IllegalStateException("The streamed W Tap host requires its bootstrap marker");
        }
        U = Objects.requireNonNull(supplier);
        m = Objects.requireNonNull(supplier2);
    }

    public static void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        WTap wTap = j;
        if (wTap != null && wTap.L == clientPlayerEntity) {
            wTap.F("Position correction");
        }
    }

    @Override
    public void onEnable() {
        this.F("Activated");
    }

    @Override
    public void onDisable() {
        this.F("Disabled or disconnected");
        this.L = null;
        this.A = null;
    }

    public static void validateInputContext() {
        WTap wTap = j;
        if (wTap == null) {
            return;
        }
        if (!wTap.isRuntimeActive()) {
            wTap.F("Runtime unavailable");
            return;
        }
        if (!(wTap.L == null || wTap.L == WTap.getMc().player && wTap.A == WTap.mc.world && wTap.q(WTap.mc.player))) {
            wTap.F("Context unavailable");
        }
    }

    @Override
    public void onTick() {
        WTap.validateInputContext();
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    @Override
    public String getStatus() {
        return this.k;
    }

    static {
        v = WTap.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

