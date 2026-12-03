/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 */
package com.blacklist.loader.features.combat;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.Difficulty;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.world.explosion.ExplosionImpl;

public final class sw {
    public static final double g = 6.0;

    public static float P(double d2, double d3) {
        return sw.W(d2, d3, 6.0);
    }

    public static float W(double d2, double d3, double d4) {
        if (!Double.isFinite(d2) || !Double.isFinite(d3) || !Double.isFinite(d4) || d4 <= 0.0) {
            return 0.0f;
        }
        double d5 = d4 * 2.0;
        if (d2 > d5) {
            return 0.0f;
        }
        double d6 = (1.0 - Math.clamp(d2 / d5, 0.0, 1.0)) * Math.clamp(d3, 0.0, 1.0);
        return (float)((d6 * d6 + d6) / 2.0 * 7.0 * d5 + 1.0);
    }

    public static boolean C(double d2, double d3, double d4) {
        return Double.isFinite(d2) && d2 <= d3 && d2 < d4;
    }

    public static float C(LivingEntity livingEntity, Vec3d vec3d) {
        return sw.n(livingEntity, vec3d, 6.0);
    }

    public static float n(LivingEntity livingEntity, Vec3d vec3d, double d2) {
        return sw.H(livingEntity, vec3d, d2)[0];
    }

    public static float L(LivingEntity livingEntity, Vec3d vec3d, BlockPos blockPos) {
        return sw.A(livingEntity, vec3d, blockPos, Vec3d.ZERO);
    }

    public static float A(LivingEntity livingEntity, Vec3d vec3d, BlockPos blockPos, Vec3d vec3d2) {
        return sw.b(livingEntity, vec3d, blockPos, vec3d2, 6.0)[0];
    }

    public static float[] H(LivingEntity livingEntity, Vec3d vec3d, double ... dArray) {
        return sw.b(livingEntity, vec3d, null, Vec3d.ZERO, dArray);
    }

    private static float[] b(LivingEntity livingEntity, Vec3d vec3d, BlockPos blockPos, Vec3d vec3d2, double ... dArray) {
        float[] fArray = new float[dArray.length];
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            if (playerEntity.getAbilities().invulnerable) {
                return fArray;
            }
        }
        double d2 = livingEntity.getEntityPos().add(vec3d2).distanceTo(vec3d);
        double d3 = 0.0;
        double[] dArray2 = dArray;
        int n2 = dArray2.length;
        for (int i2 = 0; i2 < n2; ++i2) {
            double d4 = dArray2[i2];
            if (!Double.isFinite(d4)) continue;
            d3 = Math.max(d3, d4 * 2.0);
        }
        if (d2 > d3) {
            return fArray;
        }
        float f2 = sw.j(vec3d, livingEntity, blockPos, vec3d2);
        for (n2 = 0; n2 < dArray.length; ++n2) {
            fArray[n2] = sw.g(livingEntity, sw.W(d2, f2, dArray[n2]));
        }
        return fArray;
    }

    public static float X(Vec3d vec3d, Entity entity, BlockPos blockPos) {
        return sw.j(vec3d, entity, blockPos, Vec3d.ZERO);
    }

    public static float j(Vec3d vec3d, Entity entity, BlockPos blockPos, Vec3d vec3d2) {
        if (blockPos == null && vec3d2.equals(Vec3d.ZERO)) {
            return ExplosionImpl.calculateReceivedDamage(vec3d, entity);
        }
        Box box = entity.getBoundingBox().offset(vec3d2);
        Box box2 = blockPos == null ? null : new Box(blockPos);
        double d2 = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double d3 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double d4 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
        double d5 = (1.0 - Math.floor(1.0 / d2) * d2) / 2.0;
        double d6 = (1.0 - Math.floor(1.0 / d4) * d4) / 2.0;
        if (d2 < 0.0 || d3 < 0.0 || d4 < 0.0) {
            return 0.0f;
        }
        int n2 = 0;
        int n3 = 0;
        for (double d7 = 0.0; d7 <= 1.0; d7 += d2) {
            for (double d8 = 0.0; d8 <= 1.0; d8 += d3) {
                for (double d9 = 0.0; d9 <= 1.0; d9 += d4) {
                    Vec3d vec3d3 = new Vec3d(MathHelper.lerp(d7, box.minX, box.maxX) + d5, MathHelper.lerp(d8, box.minY, box.maxY), MathHelper.lerp(d9, box.minZ, box.maxZ) + d6);
                    if ((box2 == null || box2.raycast(vec3d3, vec3d).isEmpty()) && entity.getEntityWorld().raycast(new RaycastContext(vec3d3, vec3d, RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, entity)).getType() == HitResult.Type.field_1333) {
                        ++n2;
                    }
                    ++n3;
                }
            }
        }
        return (float)n2 / (float)n3;
    }

    public static float g(LivingEntity livingEntity, float f2) {
        if (f2 <= 0.0f) {
            return 0.0f;
        }
        if (livingEntity instanceof PlayerEntity) {
            f2 = switch (livingEntity.getEntityWorld().getDifficulty()) {
                default -> throw new MatchException(null, null);
                case field_5801 -> 0.0f;
                case field_5805 -> Math.min(f2 / 2.0f + 1.0f, f2);
                case field_5802 -> f2;
                case field_5807 -> f2 * 1.5f;
            };
        }
        DamageSource damageSource = livingEntity.getEntityWorld().getDamageSources().explosion(null);
        f2 = DamageUtil.getDamageLeft(livingEntity, f2, damageSource, livingEntity.getArmor(), (float)livingEntity.getAttributeValue(EntityAttributes.field_23725));
        StatusEffectInstance statusEffectInstance = livingEntity.getStatusEffect(StatusEffects.field_5907);
        if (statusEffectInstance != null) {
            f2 *= Math.max(0.0f, 1.0f - 0.2f * (float)(statusEffectInstance.getAmplifier() + 1));
        }
        int n2 = 0;
        for (EquipmentSlot equipmentSlot : new EquipmentSlot[]{EquipmentSlot.field_6169, EquipmentSlot.field_6174, EquipmentSlot.field_6172, EquipmentSlot.field_6166}) {
            ItemEnchantmentsComponent itemEnchantmentsComponent = livingEntity.getEquippedStack(equipmentSlot).get(DataComponentTypes.field_49633);
            if (itemEnchantmentsComponent == null) continue;
            for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : itemEnchantmentsComponent.getEnchantmentEntries()) {
                if (((RegistryEntry)entry.getKey()).matchesKey(Enchantments.field_9111)) {
                    n2 += entry.getIntValue();
                }
                if (!((RegistryEntry)entry.getKey()).matchesKey(Enchantments.field_9107)) continue;
                n2 += 2 * entry.getIntValue();
            }
        }
        return DamageUtil.getInflictedDamage(f2, Math.min(20, n2));
    }

    private sw() {
    }
}

