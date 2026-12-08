/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import com.blacklist.bot.AnchorHunter;
import com.blacklist.bot.BotPanel;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.List;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public interface AnchorHunt
extends AutoCloseable {
    public void attach(AnchorHunter var1, Settings var2);

    public void enable(Runnable var1);

    public void disable(Runnable var1);

    public void turnOff(Runnable var1);

    public void tick();

    public void serverLine(String var1);

    public boolean ownsScreen();

    public void aimAt(Vec3d var1, float var2);

    public void aimPlacement(float var1, float var2);

    public PlayerInput steeringKeys();

    public void draw();

    public List<BotPanel.Command> commands();

    public String summary();

    public String detail();

    public BotPanel.HudCard hudCard();

    public AnchorHunter.State state();

    public boolean running();

    public int anchorsMined();

    public BlockPos target();

    public int dug();

    public double sprintShare();

    @Override
    public void close();

    public record Settings(ModeSetting region, NumberSetting playerRange, BooleanSetting ignoreFriends, BooleanSetting logOutIfCaught, BooleanSetting digToHidden, BooleanSetting pearlTravel, BooleanSetting enderChestStash, NumberSetting stopAfter, ModeSetting notifications, BooleanSetting statusCard, BooleanSetting showPath, BooleanSetting fightMobs, BooleanSetting autoSell) {
    }
}

