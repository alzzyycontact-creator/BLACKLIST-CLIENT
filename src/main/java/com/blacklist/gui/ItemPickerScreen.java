/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemConvertible
 *  net.minecraft.text.Text
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.registry.Registries
 */
package com.blacklist.gui;

import com.blacklist.control.KeyCodes;
import com.blacklist.finding.ItemSelection;
import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.ComponentScreen;
import com.blacklist.gui.component.TextField;
import com.blacklist.module.modules.finding.AutoSell;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import com.blacklist.render.UiOpacity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemConvertible;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.registry.Registries;

public final class ItemPickerScreen
extends ComponentScreen {
    private final Screen r;
    private final AutoSell B;
    private final boolean b;
    private final LinkedHashSet<String> j;
    private final List<Entry> q = new ArrayList<Entry>();
    private final List<Component> I = new ArrayList<Component>();
    private List<Entry> n = List.of();
    private TextField t;
    private Button a;
    private Button e;
    private Button N;
    private Button d;
    private Button Z;
    private Button o;
    private Button f;
    private String O = "";
    private String i = "";
    private boolean k;
    private boolean V;
    private int F;
    private int c;
    private int R;
    private int S;
    private int g;
    private int A;
    private int y;
    private int z;
    private int Q;
    private Set<String> m = Set.of();
    private Map<String, Integer> p = Map.of();
    private final Animation Y = new Animation(0.0);

    public ItemPickerScreen(Screen screen, AutoSell autoSell, boolean bl) {
        super(bl ? "Never sell" : "Choose sell items");
        this.r = screen;
        this.B = autoSell;
        this.b = bl;
        this.j = new LinkedHashSet<String>(autoSell.selectedItems(bl));
        for (Item object : Registries.ITEM) {
            ItemStack itemStack = new ItemStack((ItemConvertible)object);
            if (itemStack.isEmpty()) continue;
            String string = Registries.ITEM.getId((Object)object).toString();
            String string2 = itemStack.getName().getString();
            this.q.add(new Entry(string, string2, itemStack, (string2 + " " + string).toLowerCase(Locale.ROOT).replace('_', ' ')));
        }
        for (String string : this.j) {
            if (!this.q.stream().noneMatch(entry -> entry.id.equals(string))) continue;
            this.q.add(new Entry(string, string + " (unavailable)", ItemStack.EMPTY, string.replace('_', ' ')));
        }
        this.q.sort(Comparator.comparing(Entry::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Entry::id));
        this.j();
        this.Y.to(1.0, 200);
        BlacklistLog.debug("AutoSell", "Opened {} item picker; draft size={}", bl ? "excluded" : "selected", this.j.size());
    }

    private void j() {
        HashSet<String> hashSet = new HashSet<String>();
        if (this.client.player != null) {
            for (int i = 0; i < 36; ++i) {
                ItemStack itemStack = this.client.player.getInventory().getStack(i);
                if (itemStack.isEmpty()) continue;
                hashSet.add(Registries.ITEM.getId((Object)itemStack.getItem()).toString());
            }
        }
        this.m = Set.copyOf(hashSet);
    }

    protected void init() {
        this.resetControls();
        this.I.clear();
        this.R = Math.max(1, Math.min(700, this.width - 24));
        this.S = Math.max(1, Math.min(500, this.height - 20));
        this.F = (this.width - this.R) / 2;
        this.c = (this.height - this.S) / 2;
        this.y = this.R >= 440 ? 2 : 1;
        this.g = this.c + 111;
        this.A = this.c + this.S - 66;
        this.z = Math.max(1, (this.A - this.g) / 34);
        this.t = new TextField("Search items or namespace:item...", string -> {
            this.O = string;
            this.Q = 0;
            this.O();
        }, 96);
        this.t.value = this.O;
        this.t.bounds(this.F + 12, this.c + 40, this.R - 24);
        this.t.height = 24;
        this.controls.add(this.t);
        this.a = this.v("In inventory", () -> {
            this.j();
            this.k = !this.k;
            this.Q = 0;
            this.O();
        });
        this.e = this.v("Selected", () -> {
            this.V = !this.V;
            this.Q = 0;
            this.O();
        });
        this.N = this.v("Add held", () -> {
            if (this.client.player == null || this.client.player.getMainHandStack().isEmpty()) {
                this.i = "Hold an item first.";
                return;
            }
            String string = Registries.ITEM.getId((Object)this.client.player.getMainHandStack().getItem()).toString();
            this.Y(() -> {
                LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>(this.j);
                linkedHashSet.add(string);
                this.Y(linkedHashSet);
            });
        });
        this.d = this.v("Select results", () -> this.Y(() -> {
            LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>(this.j);
            this.n.forEach(entry -> linkedHashSet.add(entry.id));
            this.Y(linkedHashSet);
        }));
        this.Z = this.v("Clear", () -> this.Y(this.j::clear));
        this.o = this.v("Cancel", this::close);
        this.f = this.v("Done", () -> {
            try {
                this.B.setItems(this.b, this.j);
                this.B.saveSelection();
                BlacklistLog.debug("AutoSell", "Saved {} item selection; size={}", this.b ? "excluded" : "selected", this.j.size());
                this.client.setScreen(this.r);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                this.i = illegalArgumentException.getMessage();
            }
        });
        this.f.primary = true;
        int n = (this.R - 32) / 3;
        this.a.bounds(this.F + 12, this.c + 73, n);
        this.e.bounds(this.F + 16 + n, this.c + 73, n);
        this.N.bounds(this.F + 20 + n * 2, this.c + 73, n);
        int n2 = this.c + this.S - 31;
        int n3 = (this.R - 36) / 4;
        this.d.bounds(this.F + 12, n2, n3);
        this.Z.bounds(this.F + 16 + n3, n2, n3);
        this.o.bounds(this.F + 20 + n3 * 2, n2, n3);
        this.f.bounds(this.F + 24 + n3 * 3, n2, n3);
        this.O();
        this.focused = this.t;
        this.t.focused = true;
    }

    private Button v(String string, Runnable runnable) {
        Button button = new Button(string, runnable);
        this.controls.add(button);
        return button;
    }

    private void Y(Collection<String> collection) {
        List<String> list = ItemSelection.normalized(collection);
        this.j.clear();
        this.j.addAll(list);
    }

    private void Y(Runnable runnable) {
        try {
            runnable.run();
            this.i = "";
            this.O();
        }
        catch (IllegalArgumentException illegalArgumentException) {
            this.i = illegalArgumentException.getMessage();
        }
    }

    private void O() {
        String[] stringArray = this.O.strip().toLowerCase(Locale.ROOT).replace('_', ' ').split("\\s+");
        this.n = this.q.stream().filter(entry -> !this.k || this.m.contains(entry.id)).filter(entry -> !this.V || this.j.contains(entry.id)).filter(entry -> Arrays.stream(stringArray).allMatch(entry.search::contains)).sorted(Comparator.comparing(entry -> !this.j.contains(entry.id))).toList();
        this.Q = Math.clamp((long)this.Q, 0, Math.max(0, (this.n.size() + this.y - 1) / this.y - this.z));
        this.a.selected = this.k;
        this.e.selected = this.V;
        this.C();
        this.E();
    }

    private void C() {
        ItemSelection.Policy policy = this.B.selectionPolicy();
        boolean bl = !policy.error().isEmpty();
        ItemSelection.Policy policy2 = new ItemSelection.Policy(bl ? ItemSelection.MODES.getFirst() : policy.mode(), this.b ? policy.selected() : this.j, this.b ? this.j : policy.excluded(), bl || policy.hotbar(), bl || policy.named(), bl || policy.enchanted(), bl || policy.filled(), "");
        HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
        if (this.client.player != null) {
            for (int i = 0; i < 36; ++i) {
                ItemSelection.Stack stack = AutoSell.describe(this.client.player.getInventory().getStack(i), i);
                if (!policy2.eligible(stack)) continue;
                hashMap.merge(stack.id(), 1, Integer::sum);
            }
        }
        this.p = Map.copyOf(hashMap);
    }

    private void E() {
        if (this.focused != null && this.I.contains(this.focused)) {
            this.focused.blur();
            this.focused = null;
        }
        this.controls.removeAll(this.I);
        this.I.clear();
        int n = (this.R - 28) / this.y;
        for (int i = this.Q * this.y; i < Math.min(this.n.size(), (this.Q + this.z) * this.y); ++i) {
            ItemRow itemRow = new ItemRow(this.n.get(i));
            int n2 = i - this.Q * this.y;
            itemRow.bounds(this.F + 12 + n2 % this.y * n, this.g + n2 / this.y * 34, n - 4);
            itemRow.height = 30;
            this.I.add(itemRow);
            this.controls.add(itemRow);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext drawContext, int n, int n2, float f) {
        double d = this.Y.to(1.0, 200);
        Render2D.rect(drawContext, 0, 0, this.width, this.height, -1609560044);
        try (UiOpacity uiOpacity = UiOpacity.push(d);){
            GlassUi.material(drawContext, this.F, this.c, this.R, this.S, Theme.RADIUS_PANEL, Theme.SOLID, 0.6);
            FontManager.uiDraw(drawContext, this.b ? "Never sell" : "Choose sell items", this.F + 12, this.c + 12, Theme.TEXT, FontManager.Role.TITLE);
            String string = this.j.size() + " / 32";
            FontManager.uiDraw(drawContext, string, this.F + this.R - 12 - FontManager.uiWidth(string), this.c + 16, Theme.MUTED);
            for (Component object2 : this.controls) {
                if (this.I.contains(object2)) continue;
                object2.render(drawContext, n, n2);
            }
            drawContext.enableScissor(this.F + 8, this.g, this.F + this.R - 8, this.A);
            try {
                for (Component component : this.I) {
                    component.render(drawContext, n, n2);
                }
            }
            finally {
                drawContext.disableScissor();
            }
            if (this.n.isEmpty()) {
                FontManager.uiDraw(drawContext, "No matching items", this.F + 16, this.g + 12, Theme.MUTED);
            }
            int n3 = (this.n.size() + this.y - 1) / this.y * 34;
            GlassUi.scrollbar(drawContext, this.F + this.R - 7, this.g, Math.max(1, this.A - this.g), n3, this.Q * 34);
            String string2 = !this.i.isEmpty() ? this.i : this.n.size() + " results, " + this.p.values().stream().mapToInt(Integer::intValue).sum() + " eligible inventory stacks. Escape cancels.";
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string2, this.R - 24, FontManager.Role.HELP), this.F + 12, this.c + this.S - 50, this.i.isEmpty() ? Theme.MUTED : -24915, FontManager.Role.HELP);
        }
    }

    @Override
    protected boolean accepts(Component component, double d, double d2) {
        return super.accepts(component, d, d2) && (!this.I.contains(component) || d2 >= (double)this.g && d2 < (double)this.A);
    }

    @Override
    public boolean mouseClicked(Click click2, boolean bl) {
        return super.mouseClicked(click2, bl);
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        if (d < (double)this.F || d >= (double)(this.F + this.R) || d2 < (double)this.g || d2 >= (double)this.A) {
            return false;
        }
        this.Q -= (int)Math.signum(d4) * 2;
        this.O();
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (KeyCodes.key(keyInput) == 256) {
            this.close();
            return true;
        }
        if (this.focused != this.t && (KeyCodes.key(keyInput) == 266 || KeyCodes.key(keyInput) == 267 || KeyCodes.key(keyInput) == 264 || KeyCodes.key(keyInput) == 265)) {
            this.Q += KeyCodes.key(keyInput) == 266 ? -this.z : (KeyCodes.key(keyInput) == 267 ? this.z : (KeyCodes.key(keyInput) == 264 ? 1 : -1));
            this.O();
            return true;
        }
        return super.keyPressed(keyInput);
    }

    public void close() {
        BlacklistLog.debug("AutoSell", "Item picker draft discarded", new Object[0]);
        this.client.setScreen(this.r);
    }

    private record Entry(String id, String name, ItemStack icon, String search) {
    }

    private final class ItemRow
    extends Component {
        private final Entry g;
        private final Animation z = new Animation(0.0);

        ItemRow(Entry entry) {
            this.g = entry;
        }

        @Override
        public void render(DrawContext drawContext, int n, int n2) {
            boolean bl = ItemPickerScreen.this.j.contains(this.g.id);
            double d = this.z.to(this.contains(n, n2) || this.focused ? 1.0 : 0.0, 160);
            GlassUi.round(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_CONTROL, ColorUtil.mix(bl ? Theme.SELECTED : Theme.INPUT, Theme.HOVER, d * 0.6));
            if (!this.g.icon.isEmpty()) {
                drawContext.drawItem(this.g.icon, this.x + 7, this.y + 7);
            }
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.g.name, this.width - 54), this.x + 29, this.y + 5, Theme.TEXT);
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.g.id, this.width - 54, FontManager.Role.HELP), this.x + 29, this.y + 18, Theme.MUTED, FontManager.Role.HELP);
            if (bl) {
                FontManager.uiDraw(drawContext, "+", this.x + this.width - 15, this.y + 10, Theme.controlAccent(this.x));
            }
            if (this.focused && this.keyboardFocus) {
                GlassUi.focus(drawContext, this.x, this.y, this.width, this.height, Theme.RADIUS_CONTROL);
            }
            if (this.contains(n, n2)) {
                String string = this.g.id + (String)(ItemPickerScreen.this.m.contains(this.g.id) ? " | " + String.valueOf(ItemPickerScreen.this.p.getOrDefault(this.g.id, 0)) + " eligible inventory stacks" : "") + (ItemPickerScreen.this.B.selectedItems(!ItemPickerScreen.this.b).contains(this.g.id) ? (ItemPickerScreen.this.b ? " | Also selected for selling; exclusion wins" : " | Excluded from selling") : "");
                drawContext.drawTooltip((Text)Text.literal((String)string), n, n2);
            }
        }

        private void x() {
            boolean bl = this.keyboardFocus;
            ItemPickerScreen.this.Y(() -> {
                LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>(ItemPickerScreen.this.j);
                if (!linkedHashSet.remove(this.g.id)) {
                    linkedHashSet.add(this.g.id);
                }
                ItemPickerScreen.this.Y(linkedHashSet);
            });
            for (Component component : ItemPickerScreen.this.I) {
                if (!(component instanceof ItemRow)) continue;
                ItemRow itemRow = (ItemRow)component;
                if (!itemRow.g.id.equals(this.g.id)) continue;
                ItemPickerScreen.this.focused = itemRow;
                itemRow.focused = true;
                itemRow.keyboardFocus = bl;
                break;
            }
            GuiSounds.play(GuiSounds.Cue.CLICK);
        }

        @Override
        public boolean click(double d, double d2, int n) {
            if (n != 0 || !this.contains(d, d2)) {
                return false;
            }
            this.x();
            return true;
        }

        @Override
        public boolean key(int n) {
            if (!this.focused || n != 257 && n != 32) {
                return false;
            }
            this.x();
            return true;
        }
    }
}

