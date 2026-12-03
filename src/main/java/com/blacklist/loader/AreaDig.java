/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import com.blacklist.bot.AreaMiner;
import com.blacklist.bot.BotPanel;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import java.util.Collection;
import java.util.List;
import net.minecraft.util.PlayerInput;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ClientPlayerEntity;

public interface AreaDig
extends AutoCloseable {
    public void attach(AreaMiner var1, Settings var2);

    public void enable(Runnable var1);

    public void disable(Runnable var1);

    public void turnOff(Runnable var1);

    public void tick();

    public void clientTick();

    public void draw();

    public void cornerChanged();

    public String startBlockSet(Collection<BlockPos> var1, String var2);

    public boolean stopBlockSet(String var1);

    public boolean miningBlockSet();

    public int blockSetLeft();

    public boolean pickDrill(ItemStack var1);

    public boolean pickingDrill();

    public boolean selectingArea();

    public void selectClick(int var1);

    public void beforePositionCorrection(ClientPlayerEntity var1);

    public void onPositionCorrection(ClientPlayerEntity var1);

    public boolean aimsAtOpenFaces(BlockPos var1);

    public boolean aimsAtFaceCentre(BlockPos var1);

    public void digFinished(BlockPos var1);

    public boolean aimFaceAllowed(BlockPos var1, Direction var2);

    public boolean trustsSupport(BlockPos var1);

    public void aimAt(Vec3d var1, float var2);

    public void aimPlacement(float var1, float var2);

    public PlayerInput steeringKeys();

    public List<BotPanel.Command> commands();

    public String summary();

    public String detail();

    public List<BotPanel.Group> settingGroups();

    public BotPanel.Status status();

    public BotPanel.HudCard hudCard();

    public int layerIndex();

    public String phaseName();

    @Override
    public void close();

    public record Settings(StringSetting corner1, StringSetting corner2, StringSetting drillName, NumberSetting layerHeight, NumberSetting passWidth, NumberSetting reach, BooleanSetting sweepLeftovers, BooleanSetting sprint, BooleanSetting placeBlocks, BooleanSetting autoEat, NumberSetting gappleAfterLosing, BooleanSetting xpRepair, NumberSetting repairAt, BooleanSetting showArea, BooleanSetting showPath, BooleanSetting pauseInGui, BooleanSetting notifyWhenDone, BooleanSetting showProgress, BooleanSetting collectDrops, KeybindSetting selectKey, BooleanSetting autoTool, ModeSetting drillCut, BooleanSetting crouch, NumberSetting cameraSpeed) {
    }
}

