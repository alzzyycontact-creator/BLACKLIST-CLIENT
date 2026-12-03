/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.dialog.DialogCommonData
 *  net.minecraft.dialog.type.Dialog
 *  net.minecraft.dialog.body.DialogBody
 *  net.minecraft.client.gui.screen.dialog.DialogScreen
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen
 *  net.minecraft.registry.Registries
 *  net.minecraft.component.type.ContainerComponent
 *  net.minecraft.component.type.LoreComponent
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.finding;

import com.blacklist.mixin.bot.BotDialogAccessor;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import net.minecraft.dialog.DialogCommonData;
import net.minecraft.dialog.type.Dialog;
import net.minecraft.dialog.body.DialogBody;
import net.minecraft.client.gui.screen.dialog.DialogScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AbstractSignEditScreen;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;

public final class MenuTrace {
    private static final boolean v = Boolean.getBoolean("blacklist.menuTrace");
    private static int b;
    private static Object R;

    private MenuTrace() {
    }

    public static void tick(MinecraftClient minecraftClient) {
        if (!v || minecraftClient.player == null) {
            return;
        }
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        Screen screen2 = minecraftClient.currentScreen;
        MenuTrace.b(screen2);
        if (screenHandler == minecraftClient.player.playerScreenHandler) {
            b = 0;
            return;
        }
        String string = screen2 == null ? "<no screen>" : screen2.getTitle().getString();
        int n = Objects.hash(screenHandler.syncId, string);
        for (Slot slot : screenHandler.slots) {
            n = 31 * n + ItemStack.hashCode((ItemStack)slot.getStack()) * 7 + slot.getStack().getCount();
        }
        if (n == b) {
            return;
        }
        b = n;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Menu '").append(string).append("' id=").append(screenHandler.syncId).append(" state=").append(screenHandler.getRevision()).append(" type=").append(screenHandler.getClass().getSimpleName()).append(" slots=").append(screenHandler.slots.size());
        for (int i = 0; i < screenHandler.slots.size(); ++i) {
            ItemStack itemStack;
            Slot slot2 = (Slot)screenHandler.slots.get(i);
            if (slot2.inventory == minecraftClient.player.getInventory() || (itemStack = slot2.getStack()).isEmpty()) continue;
            stringBuilder.append("\n  #").append(i).append(' ').append(MenuTrace.describe(itemStack));
        }
        BlacklistLog.info("MenuTrace", "{}", stringBuilder);
    }

    private static void b(Screen screen2) {
        if (screen2 == R) {
            return;
        }
        R = screen2;
        if (screen2 instanceof DialogScreen) {
            DialogScreen dialogScreen = (DialogScreen)screen2;
            Dialog dialog2 = ((BotDialogAccessor)dialogScreen).blacklist$dialog();
            if (dialog2 == null) {
                BlacklistLog.info("MenuTrace", "Dialog '{}' with no dialog data", screen2.getTitle().getString());
                return;
            }
            DialogCommonData dialogCommonData = dialog2.comp_4305();
            StringBuilder stringBuilder = new StringBuilder("Dialog '").append(dialogCommonData.comp_4301().getString()).append("' type=").append(dialog2.getClass().getSimpleName()).append(" inputs=").append(dialogCommonData.comp_4394().size());
            for (DialogBody dialogBody : dialogCommonData.comp_4304()) {
                stringBuilder.append("\n  body ").append(dialogBody);
            }
            for (DialogBody dialogBody : dialogCommonData.comp_4394()) {
                stringBuilder.append("\n  input ").append(dialogBody);
            }
            stringBuilder.append("\n  raw ").append(dialog2);
            BlacklistLog.info("MenuTrace", "{}", stringBuilder);
        } else if (screen2 instanceof AbstractSignEditScreen) {
            BlacklistLog.info("MenuTrace", "Sign editor '{}' opened ({})", screen2.getTitle().getString(), screen2.getClass().getSimpleName());
        }
    }

    public static String describe(ItemStack itemStack) {
        ContainerComponent containerComponent;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(Registries.ITEM.getId((Object)itemStack.getItem())).append(" x").append(itemStack.getCount()).append(" '").append(itemStack.getName().getString()).append('\'');
        LoreComponent loreComponent = (LoreComponent)itemStack.get(DataComponentTypes.field_49632);
        if (loreComponent != null) {
            containerComponent = loreComponent.comp_2400().iterator();
            while (containerComponent.hasNext()) {
                Text text = (Text)containerComponent.next();
                stringBuilder.append("\n      | ").append(text.getString());
            }
        }
        if ((containerComponent = (ContainerComponent)itemStack.get(DataComponentTypes.field_49622)) != null) {
            stringBuilder.append("\n      container items=").append(containerComponent.iterateNonEmpty().iterator().hasNext());
        }
        return stringBuilder.toString();
    }
}

