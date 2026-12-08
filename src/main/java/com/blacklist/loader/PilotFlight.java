/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.text.Text
 */
package com.blacklist.loader;

import com.blacklist.bot.BotPanel;
import com.blacklist.bot.ElytraPilot;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import java.util.List;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;

public interface PilotFlight
extends AutoCloseable {
    public void attach(ElytraPilot var1, Settings var2);

    public void enable(Runnable var1);

    public void disable(Runnable var1);

    public void turnOff(Runnable var1);

    public void tick();

    public void clientTick();

    public void chat(Text var1);

    public void draw();

    public PlayerInput steeringKeys();

    public List<BotPanel.Command> commands();

    public String summary();

    public String detail();

    public BotPanel.HudCard hudCard();

    public ElytraPilot.State state();

    public boolean flying();

    public double distanceLeft();

    public int rocketsUsed();

    public Vec3d landingSpot();

    @Override
    public void close();

    public record Settings(StringSetting destination, NumberSetting flightHeight, BooleanSetting autoMending, BooleanSetting logOff, BooleanSetting waypointLine, BooleanSetting statusCard, ModeSetting notifications, BooleanSetting autoBuyRockets, NumberSetting rocketStacks, BooleanSetting autoBuyXp, NumberSetting xpStacks, ModeSetting priceLimit, ModeSetting tripBudget) {
    }
}

