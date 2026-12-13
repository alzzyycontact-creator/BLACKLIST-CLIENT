package com.blacklist.basefinding;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * The list of everything the finders have turned up.
 *
 * <p>Each finder posts its finds into a shared index, and this reads that index. It is a
 * separate screen rather than a HUD panel because a list of a hundred entries is something
 * to sit and read, not something to keep on screen while playing.
 *
 * <p>Entries are sorted by score, so the ones worth walking to are at the top. The score is
 * whatever the finder that posted the entry decided it meant; the screen does not interpret
 * it beyond ordering.
 */
public final class FoundListScreen extends Screen {
    private static final int ROW_HEIGHT = 14;
    private final Screen parent;
    private int scroll;

    public FoundListScreen(Screen parent) {
        super(Text.literal("Found"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> this.close())
                .dimensions(this.width - 90, this.height - 28, 80, 20)
                .build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Clear"), button -> {
            Finds.clear();
            this.scroll = 0;
        }).dimensions(10, this.height - 28, 80, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        List<Finds.Find> all = Finds.all();
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Found " + all.size() + " (" + Finds.sources().size() + " finders)"),
                this.width / 2, 12, 0xFFFFFFFF);
        if (all.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Nothing found yet. Turn a finder on and move around."),
                    this.width / 2, this.height / 2, 0xFF9098A8);
            super.render(context, mouseX, mouseY, delta);
            return;
        }
        // Copy and sort here rather than in Finds: the index is shared and must stay in
        // insertion order for the finders that append to it.
        List<Finds.Find> sorted = new java.util.ArrayList<>(all);
        sorted.sort((a, b) -> Double.compare(b.score(), a.score()));
        int top = 32;
        int visible = Math.max(1, (this.height - top - 40) / ROW_HEIGHT);
        int maxScroll = Math.max(0, sorted.size() - visible);
        this.scroll = Math.max(0, Math.min(this.scroll, maxScroll));
        for (int i = 0; i < visible && this.scroll + i < sorted.size(); i++) {
            Finds.Find find = sorted.get(this.scroll + i);
            int y = top + i * ROW_HEIGHT;
            if (y + ROW_HEIGHT > this.height - 34) {
                break;
            }
            String line = find.label() + "  " + find.x() + " " + find.y() + " " + find.z()
                    + "   " + Math.round(find.score() * 100.0) + "%   [" + find.source() + "]";
            context.fill(8, y - 1, this.width - 8, y + ROW_HEIGHT - 2, 0x60101116);
            context.drawTextWithShadow(this.textRenderer, Text.literal(line), 12, y + 2,
                    0xFFEDEFF5);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        this.scroll -= (int) Math.signum(vertical) * 3;
        return true;
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(this.parent);
    }
}
