/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.TrainingDummy
 *  com.blacklist.loader.TrainingDummy$Choice
 *  com.blacklist.render.BlacklistLog
 *  com.mojang.authlib.GameProfile
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.TrainingDummy;
import com.blacklist.render.BlacklistLog;
import com.mojang.authlib.GameProfile;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Util;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.component.DataComponentTypes;

public final class g4
implements TrainingDummy {
    private static final UUID w = UUID.fromString("32d0a964-137a-2c03-7cc9-df6700000000");
    private static final int R = -2000000000;
    private static final long o = 600000000L;
    private static final byte F = 127;
    private static final EquipmentSlot[] Y = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] q = new String[]{"helmet", "chestplate", "leggings", "boots"};
    private TrainingDummy.Choice n;
    private x P;
    private long T;
    private int s;
    private int defeatTicks;
    private boolean dead;
    private net.minecraft.util.math.Vec3d spawnPoint;
    private float O;
    private float r;
    private Supplier<SkinTextures> l;
    private String Z = "";
    private String f = "";
    private long L;
    private long K;
    private String b = "";

    private static MinecraftClient l() {
        return MinecraftClient.getInstance();
    }

    public String status() {
        return this.b;
    }

    public void spawn(ClientPlayerEntity clientPlayerEntity, TrainingDummy.Choice choice) {
        this.n = choice;
        this.O = clientPlayerEntity.getYaw();
        this.r = clientPlayerEntity.getPitch();
        if(P!=null)P.discard();
        dead=false;
        spawnPoint=clientPlayerEntity.getEntityPos();
        this.c(spawnPoint.x,spawnPoint.y,spawnPoint.z);
        this.P.getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(choice.health());
        // Modern LivingEntity clamps absorption to this attribute (players default to zero).
        this.P.getAttributeInstance(EntityAttributes.MAX_ABSORPTION).setBaseValue(40);
        this.P.setHealth(choice.health());
        this.P.setAbsorptionAmount(0.0f);
        this.s = 0;
        this.defeatTicks = 0;
        this.Z = this.a();
        this.L = System.nanoTime() - 600000000L;
        BlacklistLog.debug((String)"FakePlayer", (String)"Spawned {} at {} {} {}", (Object[])new Object[]{choice.name(), clientPlayerEntity.getX(), clientPlayerEntity.getY(), clientPlayerEntity.getZ()});
    }

    public Entity entity() { return P; }
    public boolean dead() { return dead; }
    public int defeatTicks() { return defeatTicks; }
    public void respawn(ClientPlayerEntity player, TrainingDummy.Choice choice) {
        var position=spawnPoint;
        remove();
        spawn(player,choice);
        if(position!=null) {
            spawnPoint=position;
            P.refreshPositionAndAngles(position.x,position.y,position.z,P.getYaw(),P.getPitch());
        }
        BlacklistLog.info("FakePlayer","Respawned locally; health={}, immortal={}",choice.health(),choice.immortal());
    }

    public void remove() {
        dead=false;
        defeatTicks=0;
        if (this.P != null) {
            this.P.discard();
            BlacklistLog.debug((String)"FakePlayer", (String)"Removed", (Object[])new Object[0]);
        }
        this.P = null;
        ++this.K;
        this.l = null;
        this.f = "";
    }

    public void tick(ClientPlayerEntity clientPlayerEntity, TrainingDummy.Choice choice) {
        this.n = choice;
        if (clientPlayerEntity == null || this.P == null) {
            return;
        }
        this.L(clientPlayerEntity);
        if(dead) {
            if(choice.autoRespawn() && ++defeatTicks>=choice.respawnTicks())respawn(clientPlayerEntity,choice);
            return;
        }
        this.P.setMainArm(clientPlayerEntity.getMainArm());
        this.P.A(choice.skin().equalsIgnoreCase("Yours") ? clientPlayerEntity : null);
        this.s();
        if (choice.immortal() && this.s > 0 && --this.s % 20 == 0) {
            this.P.setHealth(Math.min(this.P.getHealth() + 1.0f, 20.0f));
        }
    }

    public void attacked(Entity entity, ClientPlayerEntity clientPlayerEntity) {
        if (this.P != null && entity == this.P) {
            this.Y(clientPlayerEntity);
        }
    }

    private void c(double d2, double d3, double d4) {
        ClientWorld clientWorld = g4.l().world;
        x x2 = new x(clientWorld, new GameProfile(w, this.n.name()));
        x2.setId(-2000000000);
        x2.refreshPositionAndAngles(d2, d3, d4, 0.0f, 0.0f);
        this.P = x2;
        this.equip(this.n);
        this.L(g4.l().player);
        clientWorld.addEntity(x2);
    }

    public void rename(TrainingDummy.Choice choice) {
        this.n = choice;
        if (this.P == null) {
            return;
        }
        if(dead)return;
        x x2 = this.P;
        x2.discard();
        this.c(x2.getX(), x2.getY(), x2.getZ());
        this.P.setHealth(x2.getHealth());
        this.P.setAbsorptionAmount(x2.getAbsorptionAmount());
        for (StatusEffectInstance statusEffectInstance : x2.getStatusEffects()) {
            this.P.addStatusEffect(new StatusEffectInstance(statusEffectInstance));
        }
        BlacklistLog.debug((String)"FakePlayer", (String)"Renamed to {}", (Object[])new Object[]{choice.name()});
    }

    public void equip(TrainingDummy.Choice choice) {
        this.n = choice;
        if (this.P == null) {
            return;
        }
        this.P.setStackInHand(Hand.MAIN_HAND, this.z(g4.j(choice.mainHand())));
        this.P.setStackInHand(Hand.OFF_HAND, this.z(g4.j(choice.offHand())));
        String string = choice.armor().toLowerCase(Locale.ROOT);
        for (int i2 = 0; i2 < Y.length; ++i2) {
            this.P.equipStack(Y[i2], choice.armor().equalsIgnoreCase("None") ? ItemStack.EMPTY : this.z(g4.j("minecraft:" + string + "_" + q[i2])));
        }
    }

    private ItemStack z(Item item) {
        if (item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        ItemStack itemStack = new ItemStack(item);
        if (this.n.glint()) {
            itemStack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
        return itemStack;
    }

    private static Item j(String string) {
        Identifier identifier = Identifier.tryParse(string);
        return identifier == null ? Items.AIR : Registries.ITEM.get(identifier);
    }

    private void L(ClientPlayerEntity clientPlayerEntity) {
        float f2 = 0.0f;
        float f3 = 0.0f;
        if (this.n.facing().equalsIgnoreCase("Spawn Direction")) {
            f2 = this.O;
            f3 = this.r;
        } else if (this.n.facing().equalsIgnoreCase("Face You")) {
            double d2 = clientPlayerEntity.getX() - this.P.getX();
            double d3 = clientPlayerEntity.getZ() - this.P.getZ();
            double d4 = clientPlayerEntity.getEyeY() - this.P.getEyeY();
            f2 = (float)(MathHelper.atan2(d3, d2) * 57.2957763671875) - 90.0f;
            f3 = (float)(-(MathHelper.atan2(d4, Math.sqrt(d2 * d2 + d3 * d3)) * 57.2957763671875));
        }
        this.P.setYaw(f2);
        this.P.setPitch(f3);
        this.P.setHeadYaw(f2);
        this.P.setBodyYaw(f2);
        this.P.setSneaking(this.n.sneak());
        this.P.setPose(this.n.sneak() ? EntityPose.CROUCHING : EntityPose.STANDING);
    }

    private String a() {
        if (!this.n.skin().equalsIgnoreCase("Player")) {
            return "";
        }
        String string = this.n.skinPlayer().strip();
        return string.isEmpty() ? this.n.name() : string;
    }

    private void s() {
        String string = this.a();
        long l5 = System.nanoTime();
        if (!string.equals(this.Z)) {
            this.Z = string;
            this.L = l5;
        }
        if (string.equals(this.f) || l5 - this.L < 600000000L) {
            return;
        }
        long l9 = ++this.K;
        this.f = string;
        this.l = null;
        if (string.isEmpty()) {
            return;
        }
        this.b = "Looking up " + string + "...";
        MinecraftClient minecraftClient = g4.l();
        CompletableFuture.supplyAsync(() -> minecraftClient.getApiServices().profileResolver().getProfileByName(string), Util.getDownloadWorkerExecutor()).whenComplete((optional, throwable) -> minecraftClient.execute(() -> this.p(l9, string, (Optional<GameProfile>)optional, (Throwable)throwable)));
    }

    private void p(long l5, String string, Optional<GameProfile> optional, Throwable throwable) {
        if (l5 != this.K) {
            return;
        }
        if (throwable != null) {
            this.b = "Skin lookup failed; showing the default skin";
            BlacklistLog.error((String)"FakePlayer", (String)("Skin lookup for " + string + " failed; default skin kept"), (Throwable)throwable);
        } else if (optional.isEmpty()) {
            this.b = "No player named " + string;
            BlacklistLog.warn((String)"FakePlayer", (String)"No profile for {}; default skin kept", (Object[])new Object[]{string});
        } else {
            this.l = g4.l().getSkinProvider().supplySkinTextures(optional.get(), false);
            this.b = "Copied " + optional.get().name();
            BlacklistLog.info((String)"FakePlayer", (String)"Copying the skin of {}", (Object[])new Object[]{optional.get().name()});
        }
    }

    private void Y(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity == null || this.dead || clientPlayerEntity.squaredDistanceTo(this.P) > 36.0) {
            return;
        }
        float f2 = this.u(clientPlayerEntity);
        long l5 = System.currentTimeMillis();
        if (l5 - this.T >= 100L) {
            clientPlayerEntity.playSound(g4.E(clientPlayerEntity) ? SoundEvents.ENTITY_PLAYER_ATTACK_CRIT : SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1.0f, 1.0f);
            this.T = l5;
        }
        this.i(f2);
    }

    private static boolean E(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.getVelocity().y < -0.08 && !clientPlayerEntity.isOnGround() && !clientPlayerEntity.isSprinting();
    }

    private float u(ClientPlayerEntity clientPlayerEntity) {
        float f2 = clientPlayerEntity.getAttackCooldownProgress(0.5f);
        float f3 = (float)(clientPlayerEntity.getAttributeValue(EntityAttributes.ATTACK_DAMAGE) * (double)(0.2f + f2 * f2 * 0.8f));
        if (g4.E(clientPlayerEntity)) {
            f3 *= 1.5f;
        }
        ItemStack itemStack = clientPlayerEntity.getMainHandStack();
        int n2 = clientPlayerEntity.getEntityWorld().getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOptional(Enchantments.SHARPNESS).map(reference -> EnchantmentHelper.getLevel(reference, itemStack)).orElse(0);
        return n2 > 0 ? f3 + 0.5f + 0.5f * (float)n2 : f3;
    }

    private void i(float f2) {
        if(dead)return;
        var hit=com.blacklist.loader.TrainingDummyLife.hit(P.getHealth(),P.getAbsorptionAmount(),f2,n.immortal(),P.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING));
        P.setAbsorptionAmount(hit.absorption());
        P.hurtTime=10;P.timeUntilRegen=10;
        if(hit.popTotem()) { p();return; }
        // Notify the native attribution path locally, never through ClientPlayNetworkHandler.
        var client=g4.l();
        var kill=com.blacklist.module.modules.render.KillFX.getInstance();
        if(kill!=null && client.world!=null && client.player!=null) {
            kill.onDamage(new net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket(P,client.world.getDamageSources().playerAttack(client.player)));
        }
        P.setHealth(hit.health());
        if(hit.died()) {
            dead=true;defeatTicks=0;s=0;P.deathTime=1;
            if(kill!=null)kill.onEntityEvent(new net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket(P,(byte)3));
            BlacklistLog.info("FakePlayer","Local death confirmed; autoRespawn={}",n.autoRespawn());
        }
    }

    private void F(RegistryEntry<StatusEffect> registryEntry, int n2, int n3) {
        StatusEffectInstance statusEffectInstance = this.P.getStatusEffect(registryEntry);
        if (statusEffectInstance == null || statusEffectInstance.getDuration() < n2) {
            this.P.addStatusEffect(new StatusEffectInstance(registryEntry, n3, 1));
        }
    }

    private void p() {
        MinecraftClient minecraftClient = g4.l();
        minecraftClient.player.playSound(SoundEvents.ITEM_TOTEM_USE, 1.0f, 1.0f);
        minecraftClient.particleManager.addEmitter(this.P, ParticleTypes.TOTEM_OF_UNDYING, 30);
        this.P.clearStatusEffects();
        this.P.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
        this.P.setHealth(4.0f);
        this.P.setAbsorptionAmount(12.0f);
        this.s = 1400;
        BlacklistLog.debug((String)"FakePlayer", (String)"Totem popped", (Object[])new Object[0]);
    }

    private final class x
    extends OtherClientPlayerEntity {
        x(ClientWorld clientWorld, GameProfile gameProfile) {
            super(clientWorld, gameProfile);
        }

        public SkinTextures k() {
            ClientPlayerEntity clientPlayerEntity = g4.l().player;
            if (g4.this.n.skin().equalsIgnoreCase("Yours") && clientPlayerEntity != null) {
                return clientPlayerEntity.getSkin();
            }
            if (g4.this.n.skin().equalsIgnoreCase("Player") && g4.this.l != null) {
                return g4.this.l.get();
            }
            return super.getSkin();
        }

        void A(ClientPlayerEntity clientPlayerEntity) {
            byte by;
            byte by2 = by = clientPlayerEntity == null ? (byte)127 : (byte)((Byte)clientPlayerEntity.getDataTracker().get(PLAYER_MODE_CUSTOMIZATION_ID));
            if ((Byte)this.getDataTracker().get(PLAYER_MODE_CUSTOMIZATION_ID) != by) {
                this.getDataTracker().set(PLAYER_MODE_CUSTOMIZATION_ID, by);
            }
        }
    }
}

