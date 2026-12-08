/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.DropHighlight
 *  com.blacklist.loader.DropHighlight$Settings
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.DropHighlight;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.client.MinecraftClient;

public final class x
implements DropHighlight {
    public static final DropHighlight O = new x();

    public void draw(DropHighlight.Settings settings) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        float f2 = minecraftClient.getRenderTickCounter().getTickProgress(false);
        EspStyle espStyle = settings.style();
        NumberSetting numberSetting = settings.range();
        try {
            int n2 = 0;
            for (Entity entity2 : EspStyle.nearest(minecraftClient.world.getEntities(), (Entity)minecraftClient.player, (double)((Double)numberSetting.getValue()), (int)((Double)settings.limit().getValue()).intValue(), entity -> entity instanceof ItemEntity || (Boolean)settings.orbs().getValue() != false && entity instanceof ExperienceOrbEntity)) {
                double d2 = minecraftClient.player.distanceTo(entity2);
                int n3 = espStyle.color(entity2 instanceof ItemEntity ? -3627265 : -7677757, d2, ((Double)numberSetting.getValue()).doubleValue(), 1.0, entity2.getId());
                Box box2 = EspStyle.interpolated((Entity)entity2, (float)f2);
                espStyle.box(box2, (String)settings.mode().getValue(), n3);
                if (!((Boolean)settings.labels().getValue()).booleanValue() || !(d2 <= 24.0) || !(entity2 instanceof ItemEntity)) continue;
                ItemEntity itemEntity = (ItemEntity)entity2;
                if (n2++ >= 24) continue;
                ItemStack itemStack = itemEntity.getStack();
                espStyle.label(box2.getCenter().add(0.0, box2.getLengthY() * 0.5 + 0.18, 0.0), itemStack.getName().getString() + " \u00d7" + itemStack.getCount() + " \u00b7 " + (int)d2 + "m", n3);
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"ESP", (String)"Item overlay failed", (Throwable)runtimeException);
        }
    }
}

