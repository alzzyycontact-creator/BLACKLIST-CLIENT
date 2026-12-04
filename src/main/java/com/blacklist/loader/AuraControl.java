/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.ClientPlayerEntity;

public interface AuraControl
extends AutoCloseable {
    public void enable(Aura var1);

    public void disable(Aura var1);

    public void returnShieldSlot();

    public void pause(Aura var1, String var2);

    public void tick(Aura var1, Settings var2, String var3);

    public double meleeReach(Aura var1, Settings var2, LivingEntity var3);

    public LivingEntity target();

    public String status();

    public boolean resetting(ClientPlayerEntity var1);

    public boolean blocksUse();

    public double indicatorReach(LivingEntity var1);

    public String zone(LivingEntity var1);

    @Override
    public void close();

    public record Settings(ModeSetting rotation, ModeSetting auraMode, ModeSetting version, NumberSetting attackRange, NumberSetting aimRange, NumberSetting fov, BooleanSetting players, BooleanSetting mobs, BooleanSetting animals, BooleanSetting invisibles, BooleanSetting naked, ModeSetting criticals, ModeSetting aimPoint, BooleanSetting predict, NumberSetting predictValue, BooleanSetting entityRaycast, BooleanSetting dynamicReach, BooleanSetting predictCriticals, BooleanSetting randomizeTiming, ModeSetting sprintMode, BooleanSetting throughWalls, BooleanSetting wallBypass, BooleanSetting shieldBreaker, BooleanSetting shieldUnpress, BooleanSetting raycast, BooleanSetting tpsSync, BooleanSetting noEating, NumberSetting minCps, NumberSetting maxCps, BooleanSetting autoJump, BooleanSetting smartAim, BooleanSetting focusTarget, ModeSetting sortMode, BooleanSetting deliberateMiss, NumberSetting missThreshold) {
    }
}

