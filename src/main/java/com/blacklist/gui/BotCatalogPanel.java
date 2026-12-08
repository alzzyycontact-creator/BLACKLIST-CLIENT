package com.blacklist.gui;

import com.blacklist.bot.BotPanel;
import com.blacklist.gui.component.Component;
import com.blacklist.loader.WorldSmoke;
import com.blacklist.module.Module;
import com.blacklist.module.modules.bot.NobleBotModule;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import com.blacklist.render.UiIcons;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;

/** Scrollable PvP/utility bot card catalog used by the single ClickGUI workspace. */
final class BotCatalogPanel extends Component {
    private record Card(int x, int y, int w, int h, Module module) {}

    private static final List<String> CARD_ORDER = List.of(
            "Crystal PvP Bot", "Sword PvP Bot", "Mace PvP Bot", "UHC Bot",
            "Auto Builder", "Auto Area Miner", "Auto Elytra Pilot", "Anchor Hunter");

    private final Consumer<Module> selector;
    private final Consumer<Module> toggler;
    private final List<Card> cards = new ArrayList<>();
    private List<Module> modules = List.of();
    private Module selected;
    private int scroll;
    private int contentHeight;

    BotCatalogPanel(Consumer<Module> selector, Consumer<Module> toggler) {
        this.selector = selector;
        this.toggler = toggler;
    }

    void update(List<Module> modules, Module selected) {
        this.modules = modules;
        this.selected = selected;
        int visible = Math.max(1, this.height - 46);
        this.scroll = Math.clamp(this.scroll, 0, Math.max(0, this.contentHeight - visible));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY) {
        this.cards.clear();
        if (this.width < 80 || this.height < 80) return;
        int accent = Theme.controlAccent(this.x);
        GlassUi.round(context, this.x, this.y, this.width, this.height, Theme.RADIUS_CARD, 0xE611151A);
        RoundedUi.rim(context, this.x, this.y, this.width, this.height, Theme.RADIUS_CARD,
                ColorUtil.alpha(accent, 105), ColorUtil.alpha(0xFF84919A, 120));
        FontManager.uiDraw(context, "DONUTSMP", this.x + 12, this.y + 6, Theme.MUTED, FontManager.Role.HELP);
        FontManager.uiDraw(context, "BOTS", this.x + 12, this.y + 16, Theme.TEXT, FontManager.Role.TITLE);
        String count = this.modules.size() + (this.modules.size() == 1 ? " bot" : " bots");
        int countW = FontManager.uiWidth(count, FontManager.Role.HELP);
        FontManager.uiDraw(context, count, this.x + this.width - countW - 12, this.y + 20,
                Theme.MUTED, FontManager.Role.HELP);
        Render2D.rect(context, this.x + 10, this.y + 34, this.width - 20, 1, ColorUtil.alpha(accent, 90));

        int top = this.y + 40;
        int bottom = this.y + this.height - 6;
        int viewH = Math.max(1, bottom - top);
        boolean compact = this.height < 300;
        int gap = compact ? 3 : 5;
        int columns = this.width >= 260 ? 2 : 1;
        int cardW = Math.max(112, (this.width - 20 - gap * (columns - 1)) / columns);
        int cardH = compact ? 34 : 52;
        int groupHeaderH = compact ? 16 : 22;
        List<Module> pvp = ordered(this.modules.stream().filter(NobleBotModule.class::isInstance).toList());
        List<Module> utility = ordered(this.modules.stream().filter(m -> !(m instanceof NobleBotModule)).toList());
        this.contentHeight = 0;
        for (List<Module> group : List.of(pvp, utility)) {
            if (!group.isEmpty()) {
                int rows = (group.size() + columns - 1) / columns;
                this.contentHeight += groupHeaderH + rows * (cardH + gap);
            }
        }
        this.scroll = Math.clamp(this.scroll, 0, Math.max(0, this.contentHeight - viewH));

        context.enableScissor(this.x + 2, top, this.x + this.width - 2, bottom);
        try {
            int cy = top + 2 - this.scroll;
            renderGroup(context, "PVP BOTS", pvp, this.x + 10, cy, cardW, cardH, gap, columns,
                    groupHeaderH, compact, top, bottom, mouseX, mouseY, accent);
            cy += pvp.isEmpty() ? 0 : groupHeaderH + ((pvp.size() + columns - 1) / columns) * (cardH + gap);
            renderGroup(context, "UTILITY BOTS", utility, this.x + 10, cy, cardW, cardH, gap, columns,
                    groupHeaderH, compact, top, bottom, mouseX, mouseY, accent);
        } finally {
            context.disableScissor();
        }
        if (this.contentHeight > viewH) {
            int barH = Math.max(20, viewH * viewH / this.contentHeight);
            int barY = top + (viewH - barH) * this.scroll / Math.max(1, this.contentHeight - viewH);
            GlassUi.round(context, this.x + this.width - 4, barY, 3, barH, 2, ColorUtil.alpha(accent, 170));
        }
        WorldSmoke.characterPreviewRendered("bot-catalog");
    }

    private void renderGroup(DrawContext context, String title, List<Module> group, int x, int y,
                             int cardW, int cardH, int gap, int columns, int groupHeaderH, boolean compact,
                             int clipTop, int clipBot, int mouseX, int mouseY, int accent) {
        if (group.isEmpty()) return;
        FontManager.uiDraw(context, title, x + 2, y + 3, Theme.MUTED, FontManager.Role.HELP);
        int cy = y + groupHeaderH;
        for (int i = 0; i < group.size(); i++) {
            int column = i % columns;
            int row = i / columns;
            int cx = x + column * (cardW + gap);
            int cy2 = cy + row * (cardH + gap);
            if (cy2 + cardH < clipTop || cy2 > clipBot) continue;
            Module module = group.get(i);
            if ("Anchor Hunter".equals(module.getDisplayName())) WorldSmoke.characterPreviewRendered("bot-anchor-hunter");
            boolean active = module == this.selected;
            boolean hover = mouseX >= cx && mouseX < cx + cardW && mouseY >= Math.max(cy2, clipTop)
                    && mouseY < Math.min(cy2 + cardH, clipBot);
            GlassUi.round(context, cx, cy2, cardW, cardH, 6,
                    active ? ColorUtil.alpha(accent, 38) : (hover ? 0xFF20262D : 0xFF171C22));
            RoundedUi.rim(context, cx, cy2, cardW, cardH, 6,
                    active ? accent : ColorUtil.alpha(0xFF84919A, hover ? 160 : 95),
                    active ? ColorUtil.alpha(accent, 140) : ColorUtil.alpha(0xFF84919A, 75));

            int badgeSize = compact ? 20 : 24;
            int badgeX = cx + 6;
            int badgeY = cy2 + (compact ? 6 : 7);
            GlassUi.round(context, badgeX, badgeY, badgeSize, badgeSize, 5, ColorUtil.alpha(accent, active ? 55 : 28));
            UiIcons.draw(context, UiIcons.named(ModuleCategory.of(module).icon), badgeX + (badgeSize - 12) / 2,
                    badgeY + (badgeSize - 12) / 2, 12, active ? accent : Theme.MUTED);
            int textX = badgeX + badgeSize + 6;
            int switchW = compact ? 18 : 20;
            int textW = Math.max(22, cardW - (badgeSize + 6) - switchW - 13);
            FontManager.uiDraw(context, FontManager.uiEllipsis(module.getDisplayName(), textW, FontManager.Role.BODY),
                    textX, cy2 + (compact ? 4 : 6), Theme.TEXT, FontManager.Role.BODY);
            String detail = module instanceof BotPanel bot ? bot.summary() : module.getDescription();
            if (detail == null || detail.isBlank()) detail = module.getDescription();
            FontManager.uiDraw(context, FontManager.uiEllipsis(detail, textW, FontManager.Role.HELP),
                    textX, cy2 + (compact ? 18 : 21), Theme.MUTED, FontManager.Role.HELP);
            if (!compact) {
                String status = module instanceof NobleBotModule bot ? bot.getStatus() : module.getStatus();
                if (status != null && !status.isBlank()) {
                    FontManager.uiDraw(context, FontManager.uiEllipsis(status, textW, FontManager.Role.HELP),
                            textX, cy2 + 35, active ? accent : Theme.QUIET, FontManager.Role.HELP);
                }
            }
            drawToggle(context, cx + cardW - (compact ? 24 : 26), cy2 + (compact ? 8 : 10),
                    compact ? 16 : 18, compact ? 10 : 11, module.isEnabled(), accent);
            int hitTop = Math.max(cy2, clipTop);
            int hitBottom = Math.min(cy2 + cardH, clipBot);
            if (hitBottom > hitTop) this.cards.add(new Card(cx, hitTop, cardW, hitBottom - hitTop, module));
        }
    }

    private static List<Module> ordered(List<Module> modules) {
        return modules.stream().sorted(Comparator.comparingInt(BotCatalogPanel::cardOrder)
                .thenComparing(Module::getDisplayName, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    private static int cardOrder(Module module) {
        int index = CARD_ORDER.indexOf(module.getDisplayName());
        return index < 0 ? CARD_ORDER.size() : index;
    }

    private static void drawToggle(DrawContext context, int x, int y, int w, int h, boolean on, int accent) {
        GlassUi.round(context, x, y, w, h, h / 2, on ? accent : 0xFF3A424B);
        int knob = h - 4;
        GlassUi.round(context, on ? x + w - knob - 2 : x + 2, y + 2, knob, knob, knob / 2, 0xFFFFFFFF);
    }

    @Override
    public boolean click(double mouseX, double mouseY, int button) {
        if (!this.contains(mouseX, mouseY)) return false;
        for (int i = this.cards.size() - 1; i >= 0; i--) {
            Card card = this.cards.get(i);
            if (!Render2D.contains(mouseX, mouseY, card.x(), card.y(), card.w(), card.h())) continue;
            if (mouseX >= card.x() + card.w() - 36) {
                this.toggler.accept(card.module());
            } else {
                this.selector.accept(card.module());
            }
            return true;
        }
        return true;
    }

    void scroll(double vertical) {
        int visible = Math.max(1, this.height - 46);
        this.scroll = Math.clamp(this.scroll - (int) Math.round(vertical * 42.0), 0,
                Math.max(0, this.contentHeight - visible));
    }
}
