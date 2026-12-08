package com.blacklist.gui;

import com.blacklist.module.modules.render.SantaBag;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/** Local gift preview. Claiming spawns a client-only item and never clicks a slot. */
public final class SantaBagScreen extends Screen {
    private final Screen parent;
    private static final ItemStack[] GIFTS = {
            new ItemStack(Items.SNOWBALL), new ItemStack(Items.COOKIE),
            new ItemStack(Items.GOLDEN_APPLE), new ItemStack(Items.ENDER_PEARL),
            new ItemStack(Items.FIREWORK_ROCKET)
    };
    private static final String[] LABELS = {"Snowball", "Cookie", "Golden Apple", "Ender Pearl", "Rocket"};

    public SantaBagScreen(Screen parent) {
        super(Text.literal("Santa's Bag"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int columns = 5;
        int width = 54;
        int total = columns * width + (columns - 1) * 8;
        int start = (this.width - total) / 2;
        int y = height / 2 - 20;
        for (int i = 0; i < GIFTS.length; i++) {
            final int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(LABELS[i]), button -> {
                        SantaBag bag = SantaBag.getInstance();
                        if (bag != null) bag.claim(index);
                    }).dimensions(start + i * (width + 8), y + 28, width, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> close())
                .dimensions(this.width / 2 - 50, y + 62, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 72, 0xFFF4F7FF);
        context.drawCenteredTextWithShadow(textRenderer, "Client-only gifts · no server inventory changes", width / 2, height / 2 - 56, 0xFF9FB3C8);
        int columns = 5, buttonWidth = 54, total = columns * buttonWidth + (columns - 1) * 8;
        int start = (width - total) / 2, y = height / 2 - 20;
        for (int i = 0; i < GIFTS.length; i++) {
            int x = start + i * (buttonWidth + 8);
            context.fill(x, y, x + buttonWidth, y + 24, 0xE8122C2C);
            context.drawItem(GIFTS[i], x + buttonWidth / 2 - 8, y + 4);
            SantaBag bag = SantaBag.getInstance();
            int left = bag == null ? 0 : bag.stock(i);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(String.valueOf(left)), x + buttonWidth / 2, y + 48, left > 0 ? 0xFF63E6A7 : 0xFF788896);
        }
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
