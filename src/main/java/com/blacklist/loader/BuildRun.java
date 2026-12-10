/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.text.Text
 */
package com.blacklist.loader;

import com.blacklist.bot.AutoBuilder;
import com.blacklist.bot.BotPanel;
import com.blacklist.bot.Schematic;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import java.util.List;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;

public interface BuildRun
extends AutoCloseable {
    public void attach(AutoBuilder var1, Settings var2);

    public void enable(Runnable var1);

    public void disable(Runnable var1);

    public void turnOff(Runnable var1);

    public void tick();

    public void clientTick();

    public void chat(Text var1);

    public void draw();

    public void schematicChanged();

    public void placementChanged();

    public void aimAt(Vec3d var1, float var2);

    public void aimPlacement(float var1, float var2);

    public boolean wantsView();

    public PlayerInput steeringKeys();

    public List<BotPanel.Command> commands();

    public String summary();

    public String detail();

    public List<BotPanel.Group> settingGroups();

    public void panelTick();

    public BotPanel.Status status();

    public BotPanel.HudCard hudCard();

    public Schematic previewSchematic();

    public String previewEmpty();

    public boolean running();

    public int placedCount();

    public Schematic schematic();

    public String loadError();

    public boolean loading();

    public int[] counts();

    @Override
    public void close();

    public record Settings(StringSetting schematicName, StringSetting origin, ModeSetting rotation, ModeSetting mirror, BooleanSetting autoMove, BooleanSetting sprint, BooleanSetting safeSneak, BooleanSetting refillHotbar, NumberSetting reach, NumberSetting placeDelay, BooleanSetting autoEat, BooleanSetting showPreview, BooleanSetting showCorrect, NumberSetting previewRange, BooleanSetting showPath, BooleanSetting statusCard, BooleanSetting notifyWhenDone, BooleanSetting pauseInGui, BooleanSetting pillars, NumberSetting pillarHeight, ModeSetting pillarBlock, BooleanSetting restock, BooleanSetting putBack, KeybindSetting markKey, StringSetting restockMarks, NumberSetting restockDistance, BooleanSetting showRestock, BooleanSetting staffStop, NumberSetting staffRange, NumberSetting logOffDelay, StringSetting logOffMessage, BooleanSetting buy, NumberSetting maxPerItem, NumberSetting maxPerBuy, NumberSetting maxSpend, ModeSetting placementMode, BooleanSetting followRecording, BooleanSetting relogOnGhosts, List<StringSetting> moreMarks, StringSetting customPillar, BooleanSetting stashShulkers) {
    }
}

