package com.blacklist.gui.menu;

import com.blacklist.render.emote.EmoteCatalog;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Menu-only picker; selecting an emote never starts an in-world animation. */
public final class MenuEmoteScreen extends Screen {
    private final Screen parent;
    private final List<Card> cards = new ArrayList<>();
    public MenuEmoteScreen(Screen parent) { super(Text.literal("Menu emotes")); this.parent = parent; }

    @Override protected void init() {
        cards.clear();
        int columns = Math.max(2, Math.min(4, (width - 24) / 105));
        int rows = (MenuEmoteCatalog.ENTRIES.size() + 1 + columns - 1) / columns;
        int cellWidth = Math.max(70, Math.min(145, (width - 24) / columns));
        int cellHeight = Math.max(25, Math.min(52, (height - 66) / rows));
        int left = (width - cellWidth * columns) / 2;
        for (int i = 0; i <= MenuEmoteCatalog.ENTRIES.size(); i++) {
            EmoteCatalog.Entry entry = i == 0 ? null : MenuEmoteCatalog.ENTRIES.get(i - 1);
            int x = left + i % columns * cellWidth, y = 28 + i / columns * cellHeight;
            ButtonWidget button = addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
                MenuEmotePreview.select(entry);
                client.setScreen(parent);
            }).dimensions(x, y, cellWidth - 4, cellHeight - 4).build());
            cards.add(new Card(entry, button));
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close()).dimensions(width / 2 - 45, height - 25, 90, 20).build());
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, MenuEmoteCatalog.ENTRIES.isEmpty() ? "Menu emotes coming soon" : "Choose a looping menu emote", width / 2, 10, 0xffffffff);
        for (Card card : cards) {
            ButtonWidget b = card.button();
            int icon = Math.max(12, Math.min(36, b.getHeight() - 4));
            if (card.entry() != null) context.drawTexture(RenderPipelines.GUI_TEXTURED, card.entry().icon(), b.getX() + 3, b.getY() + (b.getHeight() - icon) / 2, 0, 0, icon, icon, 192, 192, 192, 192, -1);
            String label = card.entry() == null ? "None" : card.entry().label();
            int textX = b.getX() + (card.entry() == null ? 6 : icon + 5);
            String clipped = textRenderer.trimToWidth(label, Math.max(8, b.getX() + b.getWidth() - textX - 3));
            context.drawTextWithShadow(textRenderer, clipped, textX, b.getY() + (b.getHeight() - 8) / 2, 0xffffffff);
        }
    }

    @Override public void close() { client.setScreen(parent); }
    private record Card(EmoteCatalog.Entry entry, ButtonWidget button) {}
}
