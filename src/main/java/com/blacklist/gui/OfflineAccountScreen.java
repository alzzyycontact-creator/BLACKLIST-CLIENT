package com.blacklist.gui;

import com.blacklist.account.OfflineAccounts;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class OfflineAccountScreen extends Screen {
    private final Screen parent;
    private final Runnable afterSwitch;
    private TextFieldWidget name;
    private String message = "Offline accounts work only on servers that allow them.";

    public OfflineAccountScreen(Screen parent, Runnable afterSwitch) {
        super(Text.literal("Accounts"));
        this.parent = parent;
        this.afterSwitch = afterSwitch;
    }

    @Override protected void init() {
        int x = width / 2 - 100, y = height / 2 - 35;
        name = new TextFieldWidget(textRenderer, x, y, 200, 20, Text.literal("Offline username"));
        name.setMaxLength(16);
        name.setText(client.getSession().getUsername());
        addDrawableChild(name);
        addDrawableChild(ButtonWidget.builder(Text.literal("Use offline account"), button -> {
            try {
                OfflineAccounts.use(name.getText());
                if (afterSwitch != null) afterSwitch.run(); else client.setScreen(parent);
            } catch (IllegalArgumentException | IllegalStateException error) { message = error.getMessage(); }
        }).dimensions(x, y + 26, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Restore launcher account"), button -> {
            try { OfflineAccounts.restore(); client.setScreen(parent); }
            catch (IllegalStateException error) { message = error.getMessage(); }
        }).dimensions(x, y + 50, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> client.setScreen(parent))
                .dimensions(x, y + 74, 200, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 68, 0xffffffff);
        context.drawCenteredTextWithShadow(textRenderer, message, width / 2, height / 2 - 53, 0xffcccccc);
    }

    @Override public void close() { client.setScreen(parent); }
}
