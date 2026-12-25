package com.blacklist.gui;

import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.text.Text;

/** Minimal add-server form used by the home Quick Connect panel. */
public final class QuickAddServerScreen extends Screen {
    private final Screen parent;
    private final ServerList servers;
    private final Consumer<ServerList> onAdded;
    private TextFieldWidget nameField;
    private TextFieldWidget addressField;
    private String message = "The server appears in Quick Connect after adding.";

    public QuickAddServerScreen(Screen parent, ServerList servers, Consumer<ServerList> onAdded) {
        super(Text.literal("Add Server"));
        this.parent = parent;
        this.servers = servers;
        this.onAdded = onAdded;
    }

    @Override protected void init() {
        int x = width / 2 - 100, y = height / 2 - 45;
        nameField = new TextFieldWidget(textRenderer, x, y, 200, 20, Text.literal("Server name"));
        nameField.setMaxLength(64);
        addressField = new TextFieldWidget(textRenderer, x, y + 26, 200, 20, Text.literal("Server address"));
        addressField.setMaxLength(128);
        addDrawableChild(nameField);
        addDrawableChild(addressField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Add Server"), button -> {
            String name = nameField.getText().trim();
            String address = addressField.getText().trim();
            if (address.isEmpty()) {
                message = "Enter a server address first.";
                return;
            }
            if (name.isEmpty()) name = address;
            ServerInfo info = new ServerInfo(name, address, ServerInfo.ServerType.NETWORK);
            servers.add(info, false);
            servers.saveFile();
            if (onAdded != null) onAdded.accept(servers);
            client.setScreen(parent);
        }).dimensions(x, y + 52, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), button -> client.setScreen(parent))
                .dimensions(x, y + 76, 200, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 78, 0xffffffff);
        context.drawCenteredTextWithShadow(textRenderer, message, width / 2, height / 2 - 63, 0xffcccccc);
    }

    @Override public void close() { client.setScreen(parent); }
}
