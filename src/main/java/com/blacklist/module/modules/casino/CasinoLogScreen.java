/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.module.modules.casino;

import com.blacklist.control.KeyCodes;
import com.blacklist.gui.ClientInterfaceScreen;
import com.blacklist.rig.log.CardEventLog;
import java.util.List;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public final class CasinoLogScreen
extends Screen
implements ClientInterfaceScreen {
    private static final int C = 11;
    private int A;

    private CasinoLogScreen() {
        super((Text)Text.literal((String)"Casino log"));
    }

    public static void openFromMenu() {
        MinecraftClient.getInstance().setScreen((Screen)new CasinoLogScreen());
    }

    public static void open() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.currentScreen == null) {
            minecraftClient.setScreen((Screen)new CasinoLogScreen());
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        this.A = Math.max(0, this.A - (int)Math.signum(d4) * 3);
        return true;
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (KeyCodes.key(keyInput) == 67) {
            CardEventLog.clear();
            this.A = 0;
            return true;
        }
        return super.keyPressed(keyInput);
    }

    public void render(DrawContext drawContext, int n, int n2, float f) {
        super.render(drawContext, n, n2, f);
        int n3 = Math.max(1, Math.min(520, this.width - 24));
        int n4 = Math.max(1, Math.min(300, this.height - 24));
        int n5 = (this.width - n3) / 2;
        int n6 = (this.height - n4) / 2;
        drawContext.fill(n5, n6, n5 + n3, n6 + n4, -804253672);
        drawContext.drawTextWithShadow(this.textRenderer, "Casino log   Scroll to move, C clears, Esc closes", n5 + 8, n6 + 6, -1513232);
        List<String> list = CardEventLog.snapshot();
        int n7 = Math.max(1, (n4 - 28) / 11);
        int n8 = Math.max(0, list.size() - this.A);
        int n9 = Math.max(0, n8 - n7);
        int n10 = n6 + 22;
        for (int i = n9; i < n8; ++i) {
            String string = this.textRenderer.trimToWidth(list.get(i), n3 - 16);
            drawContext.drawTextWithShadow(this.textRenderer, string, n5 + 8, n10, -3618600);
            n10 += 11;
        }
        if (list.isEmpty()) {
            drawContext.drawTextWithShadow(this.textRenderer, "No game events yet", n5 + 8, n10, -7829352);
        }
    }
}

