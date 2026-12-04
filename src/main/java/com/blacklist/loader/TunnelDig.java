/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import com.blacklist.world.AutoTunnel;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;

public interface TunnelDig
extends AutoCloseable {
    public void attach(AutoTunnel var1, Settings var2);

    public void reset();

    public void storageChanged();

    public void tick();

    public void aimAt(Vec3d var1, float var2);

    public PlayerInput steeringKeys();

    @Override
    public void close();

    public record Settings(BooleanSetting legit, ModeSetting width, NumberSetting reach, BooleanSetting baseFinder, NumberSetting hazardScan, BooleanSetting avoidLava, BooleanSetting avoidWater, BooleanSetting avoidDrops, BooleanSetting avoidGravel, NumberSetting detour, BooleanSetting chests, BooleanSetting barrels, BooleanSetting enderChests, BooleanSetting hoppers, BooleanSetting spawners, BooleanSetting shulkers, NumberSetting blocksToFlag, BooleanSetting skipDungeons, NumberSetting ignoreStart, ModeSetting onFind, BooleanSetting logFinds, NumberSetting saveTool, NumberSetting stopHealth) {
    }
}

