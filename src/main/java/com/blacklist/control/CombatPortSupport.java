/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.entity.vehicle.AbstractBoatEntity
 *  net.minecraft.component.type.WeaponComponent
 *  net.minecraft.component.type.BlocksAttacksComponent
 *  net.minecraft.entity.damage.DamageSource
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EquipmentSlot
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.attribute.EntityAttributeModifier$Operation
 *  net.minecraft.entity.decoration.ArmorStandEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.entity.attribute.EntityAttributes
 *  net.minecraft.client.network.PlayerListEntry
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.control;

import com.blacklist.control.CameraState;
import com.blacklist.control.ControlServices;
import com.blacklist.control.InteractionController;
import com.blacklist.mixin.CombatKeyAccessor;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.mixin.CombatMinecraftAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.Mace;
import com.blacklist.module.modules.player.MiddleClickFriend;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.component.type.WeaponComponent;
import net.minecraft.component.type.BlocksAttacksComponent;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;

public final class CombatPortSupport {
    private static PlayerEntity U;
    private static Object L;
    private static int T;
    private static LivingEntity p;
    private static int A;
    private static final double K;

    public static void noteAction(PlayerEntity playerEntity) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (playerEntity != minecraftClient.player) {
            return;
        }
        U = playerEntity;
        L = minecraftClient.world;
        T = playerEntity.age;
    }

    public static boolean actedThisTick(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity != null && U == clientPlayerEntity && L == clientPlayerEntity.getEntityWorld() && T == clientPlayerEntity.age;
    }

    public static void clear() {
        U = null;
        L = null;
        T = -1;
        p = null;
    }

    public static boolean canAct(MinecraftClient minecraftClient) {
        return CombatPortSupport.canAct(minecraftClient, CameraState.Owner.NONE);
    }

    public static boolean canAct(MinecraftClient minecraftClient, CameraState.Owner owner) {
        CameraState.Owner owner2 = CameraState.owner();
        return InteractionController.allowed() && minecraftClient.getOverlay() == null && minecraftClient.isWindowFocused() && minecraftClient.getCameraEntity() == minecraftClient.player && (owner2 == CameraState.Owner.NONE || owner2 == owner || owner2 == CameraState.Owner.RETURN && owner != CameraState.Owner.NONE);
    }

    public static boolean handsFree(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity.isUsingItem() || clientPlayerEntity.isRiding() || minecraftClient.interactionManager.isBreakingBlock() || CombatPortSupport.clicks(minecraftClient.options.swapHandsKey) || CombatPortSupport.clicks(minecraftClient.options.dropKey)) {
            return false;
        }
        PlayerInput playerInput = clientPlayerEntity.getLastPlayerInput();
        return !(clientPlayerEntity.getVehicle() instanceof AbstractBoatEntity) || playerInput.comp_3159() == playerInput.comp_3160() && playerInput.comp_3161() == playerInput.comp_3162();
    }

    public static boolean clicks(KeyBinding keyBinding) {
        return ((CombatKeyAccessor)keyBinding).blacklistClickCount() > 0;
    }

    public static boolean clickPending(MinecraftClient minecraftClient) {
        return CombatPortSupport.clicks(minecraftClient.options.attackKey);
    }

    public static boolean rightClickComing(MinecraftClient minecraftClient) {
        return minecraftClient.options.useKey.isPressed() || CombatPortSupport.clicks(minecraftClient.options.useKey);
    }

    public static PlayerInput withoutSprint(PlayerInput playerInput) {
        return !playerInput.comp_3165() ? playerInput : new PlayerInput(playerInput.comp_3159(), playerInput.comp_3160(), playerInput.comp_3161(), playerInput.comp_3162(), playerInput.comp_3163(), playerInput.sneak(), false);
    }

    public static int attackDelay(MinecraftClient minecraftClient) {
        return ((CombatMinecraftAccessor)minecraftClient).blacklistAttackDelay();
    }

    public static void setAttackDelay(MinecraftClient minecraftClient, int n) {
        ((CombatMinecraftAccessor)minecraftClient).blacklistAttackDelay(n);
    }

    public static void claimTick(MinecraftClient minecraftClient) {
        while (minecraftClient.options.attackKey.wasPressed()) {
        }
        while (minecraftClient.options.useKey.wasPressed()) {
        }
        CombatMinecraftAccessor combatMinecraftAccessor = (CombatMinecraftAccessor)minecraftClient;
        combatMinecraftAccessor.blacklistAttackDelay(Math.max(combatMinecraftAccessor.blacklistAttackDelay(), 1));
        combatMinecraftAccessor.blacklistUseDelay(Math.max(combatMinecraftAccessor.blacklistUseDelay(), 2));
    }

    public static boolean enemy(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        block7: {
            block6: {
                if (!(entity instanceof LivingEntity)) break block6;
                LivingEntity livingEntity = (LivingEntity)entity;
                if (entity != clientPlayerEntity && !(entity instanceof ArmorStandEntity) && entity != clientPlayerEntity.getVehicle() && livingEntity.isAlive() && entity.isAttackable() && !entity.isRemoved() && entity.getEntityWorld() == clientPlayerEntity.getEntityWorld()) break block7;
            }
            return false;
        }
        if (entity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)entity;
            if (playerEntity.isSpectator() || playerEntity.isCreative() || !clientPlayerEntity.shouldDamagePlayer(playerEntity) || clientPlayerEntity.networkHandler.getPlayerListEntry(playerEntity.getUuid()) == null) {
                return false;
            }
            MiddleClickFriend middleClickFriend = ControlServices.module(MiddleClickFriend.class);
            if (middleClickFriend != null && middleClickFriend.isFriend(playerEntity.getName().getString())) {
                return false;
            }
        }
        return true;
    }

    public static boolean lineClear(ClientPlayerEntity clientPlayerEntity, Vec3d vec3d, Vec3d vec3d2) {
        BlockHitResult blockHitResult = clientPlayerEntity.getEntityWorld().raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, (Entity)clientPlayerEntity));
        return blockHitResult.getType() == HitResult.Type.field_1333 || vec3d.squaredDistanceTo(blockHitResult.getPos()) >= vec3d.squaredDistanceTo(vec3d2) - 0.001;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static EntityHitResult crosshairHit(MinecraftClient minecraftClient) {
        if (minecraftClient.player == null) return null;
        if (minecraftClient.world == null) {
            return null;
        }
        HitResult hitResult = minecraftClient.player.getCrosshairTarget(1.0f, (Entity)minecraftClient.player);
        if (!(hitResult instanceof EntityHitResult)) return null;
        EntityHitResult entityHitResult = (EntityHitResult)hitResult;
        if (!CombatPortSupport.lineClear(minecraftClient.player, minecraftClient.player.getEyePos(), hitResult.getPos())) return null;
        EntityHitResult entityHitResult2 = entityHitResult;
        return entityHitResult2;
    }

    public static float charge(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.getAttackCooldownProgress(0.5f);
    }

    public static double attackDamage(ItemStack itemStack) {
        double[] dArray = new double[]{0.0};
        itemStack.applyAttributeModifiers(EquipmentSlot.field_6173, (registryEntry, value) -> {
            if (registryEntry.equals((Object)EntityAttributes.field_23721) && value.comp_2450() == EntityAttributeModifier.Operation.field_6328) {
                dArray[0] = dArray[0] + value.value();
            }
        });
        return dArray[0];
    }

    public static boolean wouldCrit(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        return CombatPortSupport.charge(clientPlayerEntity) > 0.9f && clientPlayerEntity.fallDistance > 0.0 && !clientPlayerEntity.isOnGround() && !clientPlayerEntity.isClimbing() && !clientPlayerEntity.isTouchingWater() && !clientPlayerEntity.hasBlindnessEffect() && !clientPlayerEntity.hasVehicle() && !clientPlayerEntity.isSprinting();
    }

    public static boolean shieldBlocks(LivingEntity livingEntity, ClientPlayerEntity clientPlayerEntity) {
        if (!livingEntity.isUsingItem()) {
            return false;
        }
        ItemStack itemStack = livingEntity.getActiveItem();
        BlocksAttacksComponent blocksAttacksComponent = (BlocksAttacksComponent)itemStack.get(DataComponentTypes.field_56396);
        if (blocksAttacksComponent == null || livingEntity.getItemUseTime() + CombatPortSupport.roundTripTicks(clientPlayerEntity) < blocksAttacksComponent.getBlockDelayTicks()) {
            return false;
        }
        DamageSource damageSource = clientPlayerEntity.getDamageSources().playerAttack((PlayerEntity)clientPlayerEntity);
        if (blocksAttacksComponent.comp_3637().map(value2 -> damageSource.isIn(value2)).orElse(false).booleanValue()) {
            return false;
        }
        Vec3d vec3d = clientPlayerEntity.getEntityPos().subtract(livingEntity.getEntityPos()).multiply(1.0, 0.0, 1.0).normalize();
        double d = Math.acos(Math.clamp(vec3d.dotProduct(Vec3d.fromPolar((float)0.0f, (float)livingEntity.getHeadYaw())), -1.0, 1.0));
        return blocksAttacksComponent.getDamageReductionAmount(damageSource, 1.0f, Math.max(0.0, d - K)) > 0.0f;
    }

    public static int roundTripTicks(ClientPlayerEntity clientPlayerEntity) {
        PlayerListEntry playerListEntry = clientPlayerEntity.networkHandler.getPlayerListEntry(clientPlayerEntity.getUuid());
        return playerListEntry == null ? 1 : Math.max(0, (playerListEntry.getLatency() + 49) / 50) + 1;
    }

    public static void noteShieldBroken(LivingEntity livingEntity) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        p = livingEntity;
        A = livingEntity.age + Math.clamp(clientPlayerEntity == null ? 3L : (long)(CombatPortSupport.roundTripTicks(clientPlayerEntity) + 2), 3, 20);
    }

    public static boolean shieldBroken(LivingEntity livingEntity) {
        return livingEntity == p && livingEntity.age < A;
    }

    public static int shieldBreakerSlot(ClientPlayerEntity clientPlayerEntity) {
        int n = -1;
        double d = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < PlayerInventory.getHotbarSize(); ++i) {
            double d2;
            ItemStack itemStack = clientPlayerEntity.getInventory().getStack(i);
            WeaponComponent weaponComponent = (WeaponComponent)itemStack.get(DataComponentTypes.field_55878);
            if (itemStack.willBreakNextUse() || weaponComponent == null || weaponComponent.comp_3602() <= 0.0f || !((d2 = CombatPortSupport.attackDamage(itemStack)) > d)) continue;
            n = i;
            d = d2;
        }
        return n;
    }

    public static boolean attack(MinecraftClient minecraftClient, EntityHitResult entityHitResult) {
        return CombatPortSupport.attack(minecraftClient, entityHitResult, Mace.getInstance());
    }

    public static boolean attack(MinecraftClient minecraftClient, EntityHitResult entityHitResult, Module module) {
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity == null || CombatPortSupport.attackDelay(minecraftClient) > 0 || CombatPortSupport.actedThisTick(clientPlayerEntity) || !CombatPortSupport.handsFree(minecraftClient, clientPlayerEntity) || clientPlayerEntity.isSpectator() || clientPlayerEntity.isSprinting() != ((CombatLocalPlayerAccessor)clientPlayerEntity).blacklistWasSprinting()) {
            return false;
        }
        ItemStack itemStack = clientPlayerEntity.getMainHandStack();
        if (itemStack.contains(DataComponentTypes.field_63631) || !itemStack.isItemEnabled(minecraftClient.world.getEnabledFeatures()) || clientPlayerEntity.isBelowMinimumAttackCharge(itemStack, 0)) {
            return false;
        }
        return InteractionController.attackNow(module, entityHitResult.getEntity(), clientPlayerEntity.getEntityInteractionRange());
    }

    private CombatPortSupport() {
    }

    static {
        T = -1;
        K = Math.toRadians(10.0);
    }
}

