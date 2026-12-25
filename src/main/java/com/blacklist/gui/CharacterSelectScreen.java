package com.blacklist.gui;

import com.blacklist.gui.menu.GuiPlayerPreviewPicture;
import com.blacklist.module.modules.render.PartyHat;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.Theme;
import com.blacklist.render.vamp.ExpandedVisuals;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Wardrobe: pick your 3D character model and hat with a live rotating
 * preview. Applies instantly (Player Model + Party Hat modules), no
 * settings digging required.
 */
public final class CharacterSelectScreen extends Screen {
    private static final int ROW_H = 19;
    private static final int VISIBLE_ROWS = 6;
    private final Screen parent;
    private final GuiPlayerPreviewPicture preview = new GuiPlayerPreviewPicture();
    private int scroll;
    private boolean dragging;
    private int mouseX, mouseY;

    public CharacterSelectScreen(Screen parent) {
        super(Text.literal("Wardrobe"));
        this.parent = parent;
    }

    private PlayerModel playerModel() {
        return PlayerModel.getInstance();
    }

    private ModeSetting characterSetting() {
        PlayerModel model = this.playerModel();
        if (model == null || model.appearanceSettings().isEmpty()) return null;
        return (ModeSetting)model.appearanceSettings().get(0);
    }

    private List<String> characters() {
        List<String> result = new ArrayList<String>();
        result.add("Vanilla");
        ModeSetting setting = this.characterSetting();
        if (setting != null) result.addAll(setting.getModes());
        return result;
    }

    private String selectedCharacter() {
        PlayerModel model = this.playerModel();
        ModeSetting setting = this.characterSetting();
        if (model == null || setting == null || !model.isEnabled()) return "Vanilla";
        String value = setting.getValue();
        return value == null ? "Vanilla" : value;
    }

    private PartyHat partyHat() {
        return PartyHat.getInstance();
    }

    private ModeSetting hatSetting() {
        PartyHat hat = this.partyHat();
        if (hat == null) return null;
        return (ModeSetting)ExpandedVisuals.find(hat, "Style");
    }

    private List<String> hatOptions() {
        List<String> result = new ArrayList<String>();
        result.add("None");
        ModeSetting setting = this.hatSetting();
        if (setting != null) result.addAll(setting.getModes());
        return result;
    }

    private String selectedHat() {
        PartyHat hat = this.partyHat();
        ModeSetting setting = this.hatSetting();
        if (hat == null || setting == null || !hat.isEnabled()) return "None";
        String value = setting.getValue();
        return value == null ? "None" : value;
    }

    private void applyCharacter(String label) {
        PlayerModel model = this.playerModel();
        ModeSetting setting = this.characterSetting();
        if (model == null || setting == null) return;
        if ("Vanilla".equals(label)) {
            model.setEnabled(false);
        } else {
            setting.setValue(label);
            model.setEnabled(true);
        }
    }

    private void applyHat(String label) {
        PartyHat hat = this.partyHat();
        ModeSetting setting = this.hatSetting();
        if (hat == null || setting == null) return;
        if ("None".equals(label)) {
            hat.setEnabled(false);
        } else {
            setting.setValue(label);
            hat.setEnabled(true);
        }
    }

    private int panelW() { return Math.min(600, Math.max(300, this.width - 24)); }
    private int panelH() { return Math.min(344, Math.max(250, this.height - 36)); }
    private int panelX() { return (this.width - this.panelW()) / 2; }
    private int panelY() { return (this.height - this.panelH()) / 2; }
    private int previewX() { return this.panelX() + 14; }
    private int previewY() { return this.panelY() + 42; }
    private int previewW() { return 184; }
    private int previewH() { return this.panelH() - 62; }
    private int listX() { return this.panelX() + 212; }
    private int listW() { return this.panelW() - 226; }
    private int listY() { return this.panelY() + 54; }
    private int hatLabelY() { return this.listY() + VISIBLE_ROWS * ROW_H + 10; }
    private int hatChipsY() { return this.hatLabelY() + 16; }

    @Override
    protected void init() {
        this.preview.resetBodyYaw();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        int w = this.width, h = this.height;
        for (int y = 0; y < h; y += 3) {
            double p = (double)y / Math.max(1, h);
            int c = lerp(0xFF120A24, 0xFF040208, p);
            context.fill(0, y, w, Math.min(h, y + 3), c);
        }
        int px = this.panelX(), py = this.panelY(), pw = this.panelW(), ph = this.panelH();
        context.fill(px, py, px + pw, py + ph, ColorUtil.alpha(0xFF121019, 0.94));
        context.fill(px, py, px + pw, py + 1, ColorUtil.alpha(Theme.accent, 0.55));
        context.fill(px, py + ph - 1, px + pw, py + ph, ColorUtil.alpha(0xFF000000, 0.6));

        String title = "WARDROBE";
        FontManager.uiDraw(context, title, (w - FontManager.uiWidth(title, FontManager.Role.MODULE)) / 2, py + 10, 0xFFF2EEFF, FontManager.Role.MODULE);
        String sub = "Pick a character and a hat - applied instantly";
        FontManager.uiDraw(context, sub, (w - FontManager.uiWidth(sub, FontManager.Role.HELP)) / 2, py + 26, ColorUtil.alpha(0xFF9A97A5, 0.9), FontManager.Role.HELP);

        // Live preview stage.
        int pvx = this.previewX(), pvy = this.previewY(), pvw = this.previewW(), pvh = this.previewH();
        context.fill(pvx, pvy, pvx + pvw, pvy + pvh, ColorUtil.alpha(0xFF0A0B12, 0.85));
        context.fill(pvx, pvy, pvx + pvw, pvy + 1, ColorUtil.alpha(Theme.accent, 0.35));
        if (!this.dragging) {
            this.preview.addBodyYaw(0.22f);
        }
        this.preview.draw(context, pvx, pvy, pvw, pvh, mouseX, mouseY, Theme.accent);
        String hint = "Drag to rotate";
        FontManager.uiDraw(context, hint, pvx + (pvw - FontManager.uiWidth(hint, FontManager.Role.HELP)) / 2, pvy + pvh + 4, ColorUtil.alpha(0xFF8B8896, 0.9), FontManager.Role.HELP);

        int rx = this.listX(), rw = this.listW();
        FontManager.uiDraw(context, "CHARACTER", rx, py + 36, ColorUtil.alpha(0xFFB79CFF, 0.95), FontManager.Role.HELP);
        List<String> chars = this.characters();
        String selected = this.selectedCharacter();
        int maxScroll = Math.max(0, chars.size() - VISIBLE_ROWS);
        if (this.scroll > maxScroll) this.scroll = maxScroll;
        for (int i = 0; i < VISIBLE_ROWS; i++) {
            int idx = this.scroll + i;
            if (idx >= chars.size()) break;
            String label = chars.get(idx);
            int ry = this.listY() + i * ROW_H;
            boolean active = label.equals(selected);
            boolean hover = mouseX >= rx && mouseX < rx + rw && mouseY >= ry && mouseY < ry + ROW_H - 2;
            context.fill(rx, ry, rx + rw, ry + ROW_H - 2, ColorUtil.alpha(active ? Theme.accent : (hover ? 0xFF2A2438 : 0xFF1B1826), active ? (hover ? 0.85 : 0.65) : 0.9));
            String text = (active ? "> " : "  ") + label;
            FontManager.uiDraw(context, text, rx + 8, ry + 4, active ? 0xFF0B0812 : (hover ? 0xFFFFFFFF : 0xFFD8D3E0), FontManager.Role.BODY);
        }

        this.hatChipRects.clear();
        FontManager.uiDraw(context, "HAT", rx, this.hatLabelY(), ColorUtil.alpha(0xFFB79CFF, 0.95), FontManager.Role.HELP);
        String selectedHat = this.selectedHat();
        int chipX = rx, chipY = this.hatChipsY();
        for (String option : this.hatOptions()) {
            int chipW = FontManager.uiWidth(option, FontManager.Role.BODY) + 18;
            if (chipX + chipW > rx + rw && chipX > rx) {
                chipX = rx;
                chipY += ROW_H + 2;
            }
            boolean active = option.equals(selectedHat);
            boolean hover = mouseX >= chipX && mouseX < chipX + chipW && mouseY >= chipY && mouseY < chipY + ROW_H - 2;
            context.fill(chipX, chipY, chipX + chipW, chipY + ROW_H - 2, ColorUtil.alpha(active ? Theme.accent : (hover ? 0xFF2A2438 : 0xFF1B1826), active ? (hover ? 0.85 : 0.65) : 0.9));
            FontManager.uiDraw(context, option, chipX + 9, chipY + 4, active ? 0xFF0B0812 : (hover ? 0xFFFFFFFF : 0xFFD8D3E0), FontManager.Role.BODY);
            this.hatChipRects.add(new int[]{chipX, chipY, chipW, option.hashCode()});
            chipX += chipW + 6;
        }
        this.hatChipLabels = this.hatOptions();
        // Done button (manual: keeps layering deterministic).
        int bx = px + pw - 98, by = py + ph - 28;
        boolean doneHover = mouseX >= bx && mouseX < bx + 86 && mouseY >= by && mouseY < by + 18;
        context.fill(bx, by, bx + 86, by + 18, ColorUtil.alpha(doneHover ? 0xFF2A2438 : 0xFF1B1826, 0.95));
        context.fill(bx, by, bx + 86, by + 1, ColorUtil.alpha(Theme.accent, doneHover ? 0.8 : 0.45));
        FontManager.uiDraw(context, "Done", bx + (86 - FontManager.uiWidth("Done", FontManager.Role.BODY)) / 2, by + 4, doneHover ? 0xFFFFFFFF : 0xFFD8D3E0, FontManager.Role.BODY);
    }

    private final java.util.List<int[]> hatChipRects = new ArrayList<int[]>();
    private List<String> hatChipLabels = new ArrayList<String>();

    @Override
    public boolean mouseClicked(Click click, boolean bl) {
        double mx = click.x(), my = click.y();
        int bx = this.panelX() + this.panelW() - 98, by = this.panelY() + this.panelH() - 28;
        if (mx >= bx && mx < bx + 86 && my >= by && my < by + 18) {
            this.client.setScreen(this.parent);
            return true;
        }
        if (mx >= this.previewX() && mx < this.previewX() + this.previewW()
                && my >= this.previewY() && my < this.previewY() + this.previewH()) {
            this.dragging = true;
            return true;
        }
        int rx = this.listX(), rw = this.listW();
        List<String> chars = this.characters();
        for (int i = 0; i < VISIBLE_ROWS; i++) {
            int idx = this.scroll + i;
            if (idx >= chars.size()) break;
            int ry = this.listY() + i * ROW_H;
            if (mx >= rx && mx < rx + rw && my >= ry && my < ry + ROW_H - 2) {
                this.applyCharacter(chars.get(idx));
                return true;
            }
        }
        for (int i = 0; i < this.hatChipRects.size() && i < this.hatChipLabels.size(); i++) {
            int[] r = this.hatChipRects.get(i);
            if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + ROW_H - 2) {
                this.applyHat(this.hatChipLabels.get(i));
                return true;
            }
        }
        return super.mouseClicked(click, bl);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (this.dragging) {
            this.preview.addBodyYaw((float)(dx * 0.55));
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        this.dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int maxScroll = Math.max(0, this.characters().size() - VISIBLE_ROWS);
        this.scroll = Math.max(0, Math.min(maxScroll, this.scroll - (vertical > 0 ? 1 : -1)));
        return true;
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }

    private static int lerp(int a, int b, double p) {
        int r = (int)Math.round(((a >> 16) & 0xFF) * (1.0 - p) + ((b >> 16) & 0xFF) * p);
        int g = (int)Math.round(((a >> 8) & 0xFF) * (1.0 - p) + ((b >> 8) & 0xFF) * p);
        int bl2 = (int)Math.round((a & 0xFF) * (1.0 - p) + (b & 0xFF) * p);
        return 0xFF000000 | (r << 16) | (g << 8) | bl2;
    }
}
