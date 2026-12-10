/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.control.KeyCodes;
import com.blacklist.gui.WorkspaceHost;
import com.blacklist.gui.WorkspaceLayout;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.ComponentScreen;
import com.blacklist.gui.component.SectionHeading;
import com.blacklist.gui.component.SettingChipLayout;
import com.blacklist.gui.component.SettingControl;
import com.blacklist.gui.component.TextField;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import com.blacklist.render.UiOpacity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;

abstract class WorkspaceView
extends ComponentScreen {
    protected WorkspaceHost host;
    protected WorkspaceLayout frame;
    protected final List<Component> content = new ArrayList<Component>();
    protected final List<Button> tabs = new ArrayList<Button>();
    protected int scroll;
    protected int contentLeft;
    protected int contentTop;
    protected int contentRight;
    protected int contentBottom;
    protected int contentHeight;
    protected boolean dialog;
    protected String title;
    protected String dialogTitle = "";
    protected String dialogSubtitle = "";
    private final List<Button> m = new ArrayList<Button>();
    private final List<Button> K = new ArrayList<Button>();
    private final Button U = new Button("", this::dismissDialog);
    private List<String> c = List.of();
    private List<String> o = List.of();
    private int t;
    private int A;
    private int z;
    private int k;
    private final Animation p = new Animation(1.0);
    private final Animation q = new Animation(0.0);
    private final Animation n = new Animation(0.0);
    private final Animation i = new Animation(0.0);
    private boolean R;
    private boolean x;
    private boolean W;
    private static final int X = 300;
    private static final int j = 14;
    private static final int F = 20;
    private static final int u = 6;

    /*
     * Content reveal. The old 200 ms cubic slide moved six pixels and read as a
     * flicker. This runs longer, overshoots slightly through BACK_OUT, and the slide
     * distance below is large enough to see the cards settle in.
     */
    private static final int REVEAL_MILLIS = 320;
    private static final double REVEAL_SLIDE = 18.0;

    protected final void reveal() {
        this.p.reset(0.0);
        this.p.to(1.0, REVEAL_MILLIS, Animation.Ease.BACK_OUT);
    }

    protected double revealAmount() {
        return this.p.to(1.0, REVEAL_MILLIS, Animation.Ease.BACK_OUT);
    }

    /** Vertical offset, in pixels, of the reveal slide for the current frame. */
    protected final double revealSlide() {
        double inverted = 1.0 - this.revealAmount();
        return inverted * REVEAL_SLIDE;
    }

    WorkspaceView(String string) {
        super(string);
        this.title = string;
        this.U.quiet = true;
        this.U.icon = "x";
        this.U.height = 18;
        this.U.visible = false;
    }

    final void embed(WorkspaceHost workspaceHost, WorkspaceLayout workspaceLayout) {
        this.host = workspaceHost;
        this.frame = workspaceLayout;
        this.init(workspaceHost.viewportWidth(), workspaceHost.viewportHeight());
        this.reveal();
    }

    void resize(WorkspaceLayout workspaceLayout) {
        if (this.frame == null || this.frame.width() != workspaceLayout.width() || this.frame.height() != workspaceLayout.height()) {
            this.R = false;
        }
        this.frame = workspaceLayout;
        this.layout();
    }

    protected abstract void build();

    protected void init() {
        this.build();
    }

    protected void clear() {
        this.resetControls();
        this.content.clear();
        this.tabs.clear();
        this.m.clear();
        this.K.clear();
        this.dialogSubtitle = "";
        this.dialogTitle = "";
        this.add(this.U);
    }

    protected void dismissDialog() {
    }

    protected Button footer(String string, Runnable runnable) {
        Button button = new Button(string, runnable);
        button.configAction = true;
        button.height = 20;
        this.m.add(button);
        this.add(button);
        return button;
    }

    protected Button option(String string, String string2, Runnable runnable) {
        Button button = this.command(string, runnable);
        button.quiet = true;
        button.primary = false;
        button.subtitle = string2;
        button.height = 30;
        this.K.add(button);
        return button;
    }

    protected void divider() {
        this.add(new Divider());
    }

    private boolean Y(Component component) {
        Button button;
        return component == this.U || component instanceof Button && this.m.contains(button = (Button)component);
    }

    protected void add(Component component) {
        this.content.add(component);
        this.controls.add(component);
    }

    protected void text(String string) {
        this.add(new Note(string));
    }

    protected void text(Supplier<String> supplier) {
        this.add(new Note(supplier));
    }

    protected void text(Supplier<String> supplier, IntSupplier intSupplier) {
        this.add(new Note(supplier, intSupplier));
    }

    protected void value(String string, Supplier<String> supplier) {
        this.add(new Note(string, supplier));
    }

    protected Button command(String string, Runnable runnable) {
        Button button = new Button(string, runnable);
        button.primary = string.equals("Load") || string.startsWith("Save") || string.equals("Fetch preview");
        button.danger = string.startsWith("Delete");
        this.add(button);
        return button;
    }

    protected void tab(String string, boolean bl, Runnable runnable) {
        Button button = new Button(string, runnable);
        button.quiet = true;
        button.navigationMarker = true;
        button.selected = bl;
        this.tabs.add(button);
        this.controls.add(button);
    }

    protected int bodyTop() {
        return this.frame.bodyTop() + 28;
    }

    protected void layout() {
        int n = this.frame.contentX();
        int n2 = Math.max(1, (this.frame.right() - n) / Math.max(1, this.tabs.size()));
        for (Button button : this.tabs) {
            int n3 = Math.min(n2, Math.max(62, FontManager.uiWidth(button.label) + 20));
            button.bounds(n, this.frame.top() + 12, n3 - 4);
            button.height = 24;
            n += n3;
        }
        this.U.visible = this.dialog;
        if (this.dialog) {
            this.C();
            return;
        }
        this.contentLeft = this.frame.contentX();
        this.contentRight = this.frame.right();
        this.contentTop = this.bodyTop();
        this.contentBottom = this.frame.bottom();
        this.layoutContent();
    }

    private void C() {
        int n = this.frame.bodyTop() + 8;
        int n2 = Math.max(1, this.frame.bottom() - 8 - n);
        int n3 = this.frame.right() - this.frame.contentX();
        this.z = Math.max(1, Math.min(300, n3 - 16));
        this.t = this.frame.contentX() + (n3 - this.z) / 2;
        this.contentLeft = this.t + 14 - 8;
        this.contentRight = this.t + this.z - 14 + 12;
        int n4 = Math.max(1, this.z - 28 - 22);
        this.c = this.dialogTitle.isEmpty() ? List.of() : WorkspaceView.wrap(this.dialogTitle, n4, string -> FontManager.uiWidth(string, FontManager.Role.TITLE));
        this.o = this.dialogSubtitle.isEmpty() ? List.of() : WorkspaceView.wrap(this.dialogSubtitle, n4, string -> FontManager.uiWidth(string, FontManager.Role.HELP));
        int n5 = 14 + Math.max(14, this.c.size() * (FontManager.Role.TITLE.height() + 3) + (this.o.isEmpty() ? 0 : 1 + this.o.size() * (FontManager.Role.HELP.height() + 3))) + 8;
        this.b();
        int n6 = Math.max(0, this.contentHeight - 4);
        int n7 = this.m.isEmpty() ? 10 : 46;
        this.k = Math.min(n2, n5 + n6 + n7);
        this.A = n + (n2 - this.k) * 2 / 5 + (int)Math.round(this.revealSlide());
        this.contentTop = this.A + n5;
        this.contentBottom = Math.max(this.contentTop, this.A + this.k - n7);
        this.d(0);
        this.U.bounds(this.t + this.z - 14 - 18 + 4, this.A + 14 - 4, 18);
        int n8 = this.A + this.k - 14 - 20;
        List<Integer> list = this.m.stream().map(button -> Math.max(64, FontManager.uiWidth(button.label, FontManager.Role.HELP) + 24)).toList();
        int n9 = Math.max(0, this.m.size() - 1) * 6;
        int n10 = list.stream().mapToInt(Integer::intValue).sum();
        double d = Math.min(1.0, (double)Math.max(1, this.z - 28 - n9) / (double)Math.max(1, n10));
        int n11 = this.t + this.z - 14;
        for (int i = this.m.size() - 1; i >= 0; --i) {
            int n12 = Math.max(1, (int)((double)list.get(i).intValue() * d));
            this.m.get(i).bounds(n11 -= n12, n8, n12);
            n11 -= 6;
        }
    }

    protected final void layoutContent() {
        if (this.layoutCustomContent()) {
            return;
        }
        this.b();
        this.d((int)Math.round((1.0 - this.revealAmount()) * 6.0));
    }

    private void b() {
        Component component;
        this.contentHeight = 0;
        for (Component component2 : this.content) {
            if (this.Y(component2)) continue;
            component2.visible = this.componentShown(component2);
            if (!component2.visible) {
                component2.blur();
                continue;
            }
            component2.bounds(this.contentLeft + 8, 0, Math.max(1, this.contentRight - this.contentLeft - 20));
            if (this.dialog && component2 instanceof Button && this.K.contains(component = (Button)component2)) {
                component2.x -= 8;
                component2.width += 16;
            }
            if (!(component2 instanceof Note)) continue;
            component = (Note)component2;
            if (this.dialog) {
                ((Note)component).x -= 4;
            }
            ((Note)component).measure();
        }
        int n = 0;
        while (n < this.content.size()) {
            int n2;
            ArrayList<Object> arrayList;
            Component component2;
            component2 = this.content.get(n);
            if (!component2.visible || this.Y(component2)) {
                ++n;
                continue;
            }
            if (component2 instanceof SettingControl && ((SettingControl)(component = (SettingControl)component2)).isChip()) {
                Object object;
                Component component3;
                arrayList = new ArrayList<Object>();
                while (n < this.content.size() && (component3 = this.content.get(n)) instanceof SettingControl && ((SettingControl)(object = (SettingControl)component3)).isChip()) {
                    if (((SettingControl)object).visible) {
                        arrayList.add(object);
                    }
                    ++n;
                }
                object = SettingChipLayout.pack(Math.max(1, this.contentRight - this.contentLeft - 20), arrayList.stream().map(entry -> ((SettingControl)entry).chipWidth()).toList());
                for (n2 = 0; n2 < arrayList.size(); ++n2) {
                    SettingChipLayout.Cell cell = ((SettingChipLayout.Layout)object).cells().get(n2);
                    ((SettingControl)arrayList.get(n2)).bounds(this.contentLeft + 8 + cell.x(), this.contentHeight + cell.y(), cell.width());
                }
                this.contentHeight += ((SettingChipLayout.Layout)object).height() + 4;
                continue;
            }
            if (component2 instanceof Tile) {
                int n3;
                Tile tile = (Tile)((Object)component2);
                arrayList = new ArrayList();
                while (n < this.content.size() && this.content.get(n) instanceof Tile) {
                    if (this.content.get((int)n).visible) {
                        arrayList.add(this.content.get(n));
                    }
                    ++n;
                }
                int n4 = Math.max(1, this.contentRight - this.contentLeft - 20);
                n2 = Math.max(1, tile.tileColumns(n4));
                int n5 = Math.max(1, (n4 - (n2 - 1) * 6) / n2);
                int n6 = tile.tileHeight(n5);
                for (n3 = 0; n3 < arrayList.size(); ++n3) {
                    Component component4 = (Component)arrayList.get(n3);
                    component4.bounds(this.contentLeft + 8 + n3 % n2 * (n5 + 6), this.contentHeight + n3 / n2 * (n6 + 6), n5);
                    component4.height = n6;
                }
                n3 = (arrayList.size() + n2 - 1) / n2;
                this.contentHeight += n3 * n6 + Math.max(0, n3 - 1) * 6 + 4;
                continue;
            }
            if (component2 instanceof Button) {
                Button button2 = (Button)component2;
                if (button2.rowKey != null) {
                    Component component5;
                    arrayList = new ArrayList();
                    while (n < this.content.size() && (component5 = this.content.get(n)) instanceof Button) {
                        Button button3 = (Button)component5;
                        if (button3.rowKey != button2.rowKey) break;
                        if (button3.visible) {
                            arrayList.add(button3);
                        }
                        ++n;
                    }
                    SettingChipLayout.Layout layout = SettingChipLayout.packFilled(Math.max(1, this.contentRight - this.contentLeft - 20), arrayList.stream().map(button -> FontManager.uiWidth(((Button)button).label, FontManager.Role.BODY) + 18).toList());
                    for (n2 = 0; n2 < arrayList.size(); ++n2) {
                        SettingChipLayout.Cell cell = layout.cells().get(n2);
                        ((Button)arrayList.get(n2)).bounds(this.contentLeft + 8 + cell.x(), this.contentHeight + cell.y(), cell.width());
                        ((Button)arrayList.get((int)n2)).height = 24;
                    }
                    this.contentHeight += layout.height() + 4;
                    continue;
                }
            }
            component2.y = this.contentHeight;
            this.contentHeight += component2.height + 4;
            ++n;
        }
    }

    private void d(int n) {
        int n2 = this.contentHeight - (this.dialog ? 4 : 0) - (this.contentBottom - this.contentTop);
        this.scroll = Math.clamp((long)this.scroll, 0, Math.max(0, n2));
        if (!this.R) {
            this.q.reset(this.scroll);
            this.R = true;
        }
        int n3 = (int)Math.round(this.q.to(this.scroll, 150));
        int n4 = this.contentTop - n3 + n;
        for (Component component : this.content) {
            if (!component.visible || this.Y(component)) continue;
            component.y += n4;
            if (!(component instanceof SettingControl)) continue;
            SettingControl settingControl = (SettingControl)component;
            settingControl.popupBounds(this.frame.top() + 12, this.contentBottom);
        }
    }

    protected boolean componentShown(Component component) {
        boolean bl;
        if (component instanceof SettingControl) {
            SettingControl settingControl = (SettingControl)component;
            bl = settingControl.settingVisible();
        } else {
            SectionHeading sectionHeading;
            bl = !(component instanceof SectionHeading) || (sectionHeading = (SectionHeading)component).shown();
        }
        return bl;
    }

    protected boolean layoutCustomContent() {
        return false;
    }

    protected boolean contentShown() {
        return true;
    }

    protected boolean showTitle() {
        return true;
    }

    protected int titleX() {
        return this.frame.contentX() + 8;
    }

    protected int titleY() {
        return this.frame.bodyTop() + 8;
    }

    protected void renderExtra(DrawContext drawContext, int n, int n2) {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext drawContext, int n, int n2, float f) {
        if (!this.horizontalInput(n)) {
            n = -1;
        }
        if (this.dialog != this.W) {
            this.reveal();
            this.W = this.dialog;
        }
        this.layout();
        for (Button object : this.tabs) {
            if (!object.selected) continue;
            if (!this.x) {
                this.n.reset(object.x);
                this.i.reset(object.width);
                this.x = true;
            }
            int n3 = (int)Math.round(this.n.to(object.x, 200));
            int n4 = (int)Math.round(this.i.to(object.width, 200));
            int n5 = Theme.workspaceStyle() ? Theme.focusAccent(n3, Theme.SOLID) : ColorUtil.alpha(Theme.TEXT, 0.75);
            GlassUi.glow(drawContext, n3 + 7, object.y + object.height, Math.max(1, n4 - 14), 2.0f, 1.0f, 4.0f, ColorUtil.alpha(n5, 0.45));
            GlassUi.round(drawContext, n3 + 7, object.y + object.height, Math.max(1, n4 - 14), 2, 1, n5);
        }
        for (Button button : this.tabs) {
            button.render(drawContext, this.dialog ? -1 : n, n2);
        }
        if (this.showTitle()) {
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.title, Math.max(1, this.contentRight - this.titleX() - 32), FontManager.Role.TITLE), this.titleX(), this.titleY(), Theme.TEXT, FontManager.Role.TITLE);
        }
        this.renderExtra(drawContext, this.dialog ? -1 : n, n2);
        if (this.dialog) {
            this.k(drawContext, n, n2);
        }
        drawContext.enableScissor(this.contentLeft, this.contentTop, this.contentRight, this.contentBottom);
        try (UiOpacity uiOpacity = UiOpacity.push(this.revealAmount());){
            for (Component component : this.content) {
                if (!this.contentShown() || !component.visible || this.Y(component) || component.y + component.height <= this.contentTop || component.y >= this.contentBottom) continue;
                component.render(drawContext, n2 >= this.contentTop && n2 < this.contentBottom ? n : -1, n2);
            }
        }
        finally {
            drawContext.disableScissor();
        }
        int n6 = this.contentBottom - this.contentTop;
        if (this.contentShown()) {
            GlassUi.scrollbar(drawContext, this.contentRight - 3, this.contentTop, Math.max(1, n6), this.contentHeight - (this.dialog ? 4 : 0), (int)Math.round(this.q.value()));
        }
        if (this.dialog) {
            try (UiOpacity uiOpacity = UiOpacity.push(this.revealAmount());){
                if (this.contentHeight - 4 > n6) {
                    int n7 = ColorUtil.fade(Theme.EDGE, 1.2);
                    if (this.scroll > 0) {
                        GlassUi.round(drawContext, this.t + 14, this.contentTop - 1, this.z - 28, 1, 0, n7);
                    }
                    GlassUi.round(drawContext, this.t + 14, this.contentBottom, this.z - 28, 1, 0, n7);
                }
                this.U.render(drawContext, n, n2);
                for (Button button : this.m) {
                    button.render(drawContext, n, n2);
                }
            }
        }
        if (this.renderPopupInline()) {
            this.renderPopup(drawContext, n, n2);
        }
    }

    private void k(DrawContext drawContext, int n, int n2) {
        double d = this.revealAmount();
        GlassUi.round(drawContext, this.frame.contentX(), this.frame.bodyTop(), this.frame.right() - this.frame.contentX(), this.frame.bottom() - this.frame.bodyTop(), Theme.RADIUS_PANEL, ColorUtil.fade(-1728053248, d));
        RoundedUi.glow(drawContext, this.t, this.A + 3, this.z, this.k, Theme.RADIUS_PANEL, 16.0f, ColorUtil.fade(0x30000000, d), ColorUtil.fade(0x50000000, d));
        GlassUi.card(drawContext, this.t, this.A, this.z, this.k, Theme.RADIUS_PANEL, ColorUtil.fade(Theme.ELEVATED, d), 0.0);
        try (UiOpacity uiOpacity = UiOpacity.push(d);){
            int n3 = this.A + 14;
            for (String string : this.c) {
                FontManager.uiDraw(drawContext, string, this.t + 14, n3, Theme.TEXT, FontManager.Role.TITLE);
                n3 += FontManager.Role.TITLE.height() + 3;
            }
            ++n3;
            for (String string : this.o) {
                FontManager.uiDraw(drawContext, string, this.t + 14, n3, Theme.MUTED, FontManager.Role.HELP);
                n3 += FontManager.Role.HELP.height() + 3;
            }
        }
    }

    private boolean C(double d, double d2) {
        return this.dialog && !Render2D.contains(d, d2, this.t, this.A, this.z, this.k) && d >= (double)this.frame.contentX() && d < (double)this.frame.right() && d2 >= (double)this.frame.top() && d2 < (double)this.frame.bottom();
    }

    protected boolean renderPopupInline() {
        return true;
    }

    final void renderPopup(DrawContext drawContext, int n, int n2) {
        SettingControl settingControl = this.F();
        if (settingControl != null) {
            settingControl.renderPopup(drawContext, this.horizontalInput(n) ? n : -1, n2);
        }
    }

    private SettingControl F() {
        for (Component component : this.content) {
            SettingControl settingControl;
            if (!(component instanceof SettingControl) || !(settingControl = (SettingControl)component).popupOpen()) continue;
            return settingControl;
        }
        return null;
    }

    @Override
    protected boolean accepts(Component component, double d, double d2) {
        if (!this.horizontalInput(d)) {
            return false;
        }
        if (!super.accepts(component, d, d2)) {
            return false;
        }
        if (this.dialog && !this.content.contains(component)) {
            return false;
        }
        if (this.Y(component)) {
            return this.dialog;
        }
        return !this.content.contains(component) || this.contentShown() && d2 >= (double)this.contentTop && d2 < (double)this.contentBottom && d >= (double)this.contentLeft && d < (double)this.contentRight;
    }

    @Override
    public boolean mouseClicked(Click click, boolean bl) {
        this.layout();
        SettingControl settingControl = this.F();
        if (settingControl != null) {
            if (this.horizontalInput(click.x()) && settingControl.popupContains(click.x(), click.y())) {
                settingControl.popupClick(click.x(), click.y(), KeyCodes.button(click));
                this.dragged = settingControl;
            } else {
                settingControl.closePopup();
            }
            return true;
        }
        if (KeyCodes.button(click) == 0 && this.C(click.x(), click.y()) && this.horizontalInput(click.x()) && this.content.stream().noneMatch(component -> component instanceof TextField)) {
            this.dismissDialog();
            return true;
        }
        return super.mouseClicked(click, bl);
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        SettingControl settingControl = this.F();
        if (settingControl != null) {
            if (this.horizontalInput(d) && settingControl.popupContains(d, d2)) {
                settingControl.popupScroll(d4);
            }
            return true;
        }
        if (!this.horizontalInput(d) || !this.contentShown() || d < (double)this.contentLeft || d >= (double)this.contentRight || d2 < (double)this.contentTop || d2 >= (double)this.contentBottom) {
            return false;
        }
        this.scroll -= (int)(d4 * 27.0);
        this.layout();
        return true;
    }

    @Override
    protected void focusChanged(Component component) {
        if (!this.content.contains(component)) {
            return;
        }
        if (component.y < this.contentTop) {
            this.scroll -= this.contentTop - component.y;
        } else if (component.y + component.height > this.contentBottom) {
            this.scroll += component.y + component.height - this.contentBottom;
        }
        this.q.reset(this.scroll);
        this.layout();
    }

    protected void focus(Component component) {
        this.focused = component;
        component.keyboardFocus = true;
        component.focused = true;
    }

    protected boolean horizontalInput(double d) {
        return true;
    }

    List<Component> keyboardControls() {
        return this.controls.stream().filter(component -> !(!component.visible || !component.enabled || this.content.contains(component) && !this.contentShown() || this.dialog && !this.content.contains(component))).toList();
    }

    Component currentFocus() {
        return this.focused;
    }

    void blurFocus() {
        if (this.focused != null) {
            this.focused.blur();
        }
        this.dragged = null;
        this.focused = null;
    }

    void focusControl(Component component) {
        this.focus(component);
        this.focusChanged(component);
    }

    void suspend() {
        this.resetControls();
    }

    String helpText(int n, int n2) {
        if (this.dialog) {
            return "";
        }
        Component component2 = this.focused;
        if (component2 instanceof SettingControl) {
            SettingControl settingControl = (SettingControl)component2;
            if (this.focused.keyboardFocus) {
                return settingControl.description();
            }
        }
        if (!this.horizontalInput(n) || n2 < this.contentTop || n2 >= this.contentBottom) {
            return "";
        }
        for (Component component22d : this.content) {
            SettingControl settingControl;
            if (!(component22d instanceof SettingControl) || !(settingControl = (SettingControl)component22d).contains(n, n2)) continue;
            return settingControl.description();
        }
        return "";
    }

    boolean modal() {
        return this.dialog || this.F() != null;
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        SettingControl settingControl = this.F();
        if (KeyCodes.key(keyInput) == 256 && settingControl != null) {
            settingControl.closePopup();
            return true;
        }
        if (KeyCodes.key(keyInput) == 258) {
            int n;
            List<Component> list = this.keyboardControls();
            int n2 = n = (keyInput.modifiers() & 1) != 0 ? -1 : 1;
            int n3 = this.focused == null ? (n > 0 ? -1 : 0) : list.indexOf(this.focused);
            this.blurFocus();
            if (!list.isEmpty()) {
                this.focusControl(list.get(Math.floorMod(n3 + n, list.size())));
            }
            return true;
        }
        return super.keyPressed(keyInput);
    }

    public void close() {
        this.host.close();
    }

    static List<String> wrap(String string, int n, ToIntFunction<String> toIntFunction) {
        ArrayList<String> arrayList = new ArrayList<String>();
        String[] stringArray = string.split("\n", -1);
        int n2 = stringArray.length;
        for (int i = 0; i < n2; ++i) {
            String string2;
            String string3 = string2 = stringArray[i];
            while (!string3.isEmpty() && toIntFunction.applyAsInt(string3) > n) {
                int n3 = string3.length();
                while (n3 > Character.charCount(string3.codePointAt(0)) && toIntFunction.applyAsInt(string3.substring(0, n3)) > n) {
                    n3 = string3.offsetByCodePoints(n3, -1);
                }
                int n4 = string3.lastIndexOf(32, n3 - 1);
                if (n4 > 0) {
                    n3 = n4 + 1;
                }
                arrayList.add(string3.substring(0, n3));
                string3 = string3.substring(n3);
            }
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static final class Divider
    extends Component {
        Divider() {
            this.enabled = false;
            this.height = 5;
        }

        @Override
        public void render(DrawContext drawContext, int n, int n2) {
            GlassUi.round(drawContext, this.x, this.y + 2, Math.max(1, this.width), 1, 0, ColorUtil.fade(Theme.EDGE, 1.2));
        }
    }

    private static final class Note
    extends Component {
        private final Supplier<String> X;
        private List<String> U = List.of();
        private int Q = -1;
        private String A;
        private final String P;
        private final IntSupplier V;

        Note(String string) {
            this(() -> string);
        }

        Note(Supplier<String> supplier) {
            this(supplier, () -> Theme.MUTED);
        }

        Note(Supplier<String> supplier, IntSupplier intSupplier) {
            this(null, supplier, intSupplier);
        }

        Note(String string, Supplier<String> supplier) {
            this(string, supplier, () -> Theme.MUTED);
        }

        private Note(String string, Supplier<String> supplier, IntSupplier intSupplier) {
            this.P = string;
            this.X = supplier;
            this.V = intSupplier;
            this.enabled = false;
        }

        void measure() {
            if (this.P != null) {
                return;
            }
            String string = this.X.get();
            if (this.Q == this.width && string.equals(this.A)) {
                return;
            }
            this.Q = this.width;
            this.A = string;
            this.U = WorkspaceView.wrap(string, this.width - 8, FontManager::uiWidth);
            this.height = Math.max(22, this.U.size() * 12 + 6);
        }

        @Override
        public void render(DrawContext drawContext, int n, int n2) {
            if (this.P != null) {
                String string = FontManager.uiEllipsis(this.X.get(), Math.max(1, this.width * 2 / 3));
                int n3 = FontManager.uiWidth(string);
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.P, Math.max(1, this.width - n3 - 20)), this.x + 4, this.y + 7, Theme.TEXT);
                FontManager.uiDraw(drawContext, string, this.x + this.width - 4 - n3, this.y + 7, this.V.getAsInt());
                return;
            }
            for (int i = 0; i < this.U.size(); ++i) {
                FontManager.uiDraw(drawContext, this.U.get(i), this.x + 4, this.y + 4 + i * 12, this.V.getAsInt());
            }
        }
    }

    static interface Tile {
        public int tileColumns(int var1);

        public int tileHeight(int var1);
    }
}

