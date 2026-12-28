/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandManager
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
 *  net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
 *  net.minecraft.text.Text
 */
package com.blacklist.loader;

import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.loader.TimeChangerPilot;
import com.blacklist.module.modules.render.TimeChanger;
import com.blacklist.module.setting.NumberSetting;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

public final class TimeChangerThinPilot
implements ClientModInitializer {
    public void onInitializeClient() {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        // The workspace is built by the bootstrap entrypoint, which can fail and report
        // the reason. When it did, this entrypoint used to throw a NullPointerException
        // that buried the real cause; step aside instead so the log keeps the first error.
        if (loaderWorkspace == null) {
            return;
        }
        TimeChanger timeChanger = loaderWorkspace.time();
        TimeChangerPilot timeChangerPilot = new TimeChangerPilot(timeChanger::isRuntimeActive);
        TimeChanger.useStreamedTransform(timeChangerPilot::current);
        NumberSetting numberSetting = (NumberSetting)timeChanger.getSettings().stream().filter(setting -> setting.getName().equals("Time")).findFirst().orElseThrow();
        ClientCommandRegistrationCallback.EVENT.register((commandDispatcher, value) -> commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal((String)"blacklisttime").executes(commandContext -> {
            timeChanger.toggle();
            if (!timeChanger.isEnabled()) {
                timeChangerPilot.suspend();
            }
            loaderWorkspace.save();
            ((FabricClientCommandSource)commandContext.getSource()).sendFeedback((Text)Text.literal((String)(timeChanger.isEnabled() ? "TimeChanger enabled." : "TimeChanger disabled.")));
            return 1;
        })).then(ClientCommandManager.argument((String)"ticks", (ArgumentType)IntegerArgumentType.integer((int)0, (int)24000)).executes(commandContext -> {
            int n = IntegerArgumentType.getInteger((CommandContext)commandContext, (String)"ticks");
            if (n % 500 != 0) {
                ((FabricClientCommandSource)commandContext.getSource()).sendError((Text)Text.literal((String)"Choose a time in steps of 500 ticks."));
                return 0;
            }
            numberSetting.setValue(Double.valueOf(n));
            loaderWorkspace.save();
            ((FabricClientCommandSource)commandContext.getSource()).sendFeedback((Text)Text.literal((String)("TimeChanger time set to " + n + ".")));
            return 1;
        }))));
    }

    public static long overrideTime(long l) {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        return loaderWorkspace == null ? l : loaderWorkspace.time().overrideTime(l);
    }
}

