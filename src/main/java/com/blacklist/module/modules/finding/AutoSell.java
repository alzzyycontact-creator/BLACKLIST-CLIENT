/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.donut.AutoSellFactory
 *  net.minecraft.screen.GenericContainerScreenHandler
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.GenericContainerScreen
 *  net.minecraft.registry.Registries
 *  net.minecraft.component.type.BundleContentsComponent
 *  net.minecraft.component.type.ContainerComponent
 *  net.minecraft.component.type.ItemEnchantmentsComponent
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.module.modules.finding;

import com.blacklist.control.ControlServices;
import com.blacklist.finding.ItemSelection;
import com.blacklist.finding.SellCycle;
import com.blacklist.finding.SellSelection;
import com.blacklist.gui.ItemPickerScreen;
import com.blacklist.loader.SellRun;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;

public final class AutoSell
extends Module {
    private static AutoSell p;
    private final StringSetting F = this.addSetting(new StringSetting("Menu Title", "Exact sell-menu title, ignoring case and surrounding spaces", "Sell"));
    private final NumberSetting n = this.r("Min Cycle Delay", "Minimum ticks between inventory cycles", 1);
    private final NumberSetting Q = this.r("Max Cycle Delay", "Maximum ticks between inventory cycles", 3);
    private final NumberSetting f = this.r("Min Click Delay", "Archived reference preference; transfers wait for server acknowledgment", 1);
    private final NumberSetting M = this.r("Max Click Delay", "Archived reference preference; transfers wait for server acknowledgment", 3);
    private final NumberSetting G = this.r("Menu Open Wait", "Ticks before the additional 20-tick server-response grace period", 3);
    private final BooleanSetting N = this.U("Randomize Delays", "Random cycle range and source pause jitter", true);
    private final BooleanSetting c = this.U("Show Messages", "Report menu opening, transfers, sell clicks and recovery", true);
    private final BooleanSetting u = this.U("Show Stats", "Report attempted confirmations and acknowledged transfers when stopped", true);
    private final BooleanSetting D = this.U("Background Mode", "Archived source preference", true);
    private final ModeSetting J = this.addSetting(new ModeSetting("Item Mode", "Choose selected items or explicitly allow all inventory items; exclusions always win", ItemSelection.MODES.getFirst(), (String[])ItemSelection.MODES.toArray(String[]::new)));
    private final BooleanSetting O = this.U("Protect Hotbar", "Keep items in the nine hotbar slots", true);
    private final BooleanSetting z = this.U("Protect Named Items", "Keep items with a custom name", true);
    private final BooleanSetting k = this.U("Protect Enchanted Items", "Keep enchanted items and enchanted books", true);
    private final BooleanSetting T = this.U("Protect Filled Containers", "Keep containers and bundles that contain items", true);
    private final StringSetting A = this.P("Selection Version", "1");
    private final StringSetting v = this.P("Selection Error", "");
    private final List<StringSetting> L = new ArrayList<StringSetting>();
    private final List<StringSetting> C = new ArrayList<StringSetting>();
    private long r;
    private ItemSelection.Policy R;
    private static final boolean b;
    private static Supplier<SellRun> l;
    private static Supplier<SellRun> B;
    private SellRun P;
    private SellRun j;
    private boolean S;
    private final SellRun.Host i = new SellRun.Host(){

        @Override
        public Module module() {
            return AutoSell.this;
        }

        @Override
        public boolean inGame() {
            return AutoSell.this.isInGame();
        }

        @Override
        public ItemSelection.Policy policy() {
            return AutoSell.this.selectionPolicy();
        }

        @Override
        public long selectionRevision() {
            return AutoSell.this.r;
        }

        @Override
        public GenericContainerScreenHandler sellMenu() {
            return AutoSell.this.T();
        }

        @Override
        public String menuTitle() {
            return (String)AutoSell.this.F.getValue();
        }

        @Override
        public String itemMode() {
            return (String)AutoSell.this.J.getValue();
        }

        @Override
        public int minCycle() {
            return ((Double)AutoSell.this.n.getValue()).intValue();
        }

        @Override
        public int maxCycle() {
            return ((Double)AutoSell.this.Q.getValue()).intValue();
        }

        @Override
        public int openWait() {
            return ((Double)AutoSell.this.G.getValue()).intValue();
        }

        @Override
        public boolean randomize() {
            return (Boolean)AutoSell.this.N.getValue();
        }

        @Override
        public boolean messages() {
            return (Boolean)AutoSell.this.c.getValue();
        }

        @Override
        public boolean stats() {
            return (Boolean)AutoSell.this.u.getValue();
        }
    };

    public AutoSell() {
        super("Auto Sell", "Sells the items you pick through the server's sell menu after checking it's the right menu", Category.PLAYER, -1);
        p = this;
        this.f.visibleWhen(() -> false);
        this.M.visibleWhen(() -> false);
        this.D.visibleWhen(() -> false);
        for (int i = 0; i < 32; ++i) {
            this.L.add(this.P(ItemSelection.selectedKey(i), ""));
            this.C.add(this.P(ItemSelection.excludedKey(i), ""));
        }
        for (Setting<?> setting : this.getSettings()) {
            if (!ItemSelection.keys().contains(setting.getName())) continue;
            this.T(setting);
        }
    }

    private void T(Setting setting) {
        setting.onChange(object -> {
            this.R = null;
            ++this.r;
        });
    }

    private StringSetting P(String string, String string2) {
        StringSetting stringSetting = this.addSetting(new StringSetting(string, "Auto Sell item selection data", string2));
        stringSetting.visibleWhen(() -> false);
        return stringSetting;
    }

    private NumberSetting r(String string, String string2, int n) {
        return this.addSetting(new NumberSetting(string, string2, n, 0.0, 20.0, 1.0));
    }

    private BooleanSetting U(String string, String string2, boolean bl) {
        return this.addSetting(new BooleanSetting(string, string2, bl));
    }

    public List<Setting<?>> menuSettings() {
        return List.of(this.F, this.G);
    }

    public List<Setting<?>> timingSettings() {
        return List.of(this.n, this.Q, this.f, this.M, this.N);
    }

    public List<Setting<?>> feedbackSettings() {
        return List.of(this.c, this.u, this.D);
    }

    public List<Setting<?>> itemsSettings() {
        return List.of(this.J, this.O, this.z, this.k, this.T);
    }

    public ItemSelection.Policy selectionPolicy() {
        if (this.R == null) {
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            for (Setting<?> setting : this.getSettings()) {
                if (!ItemSelection.keys().contains(setting.getName())) continue;
                linkedHashMap.put(setting.getName(), setting.getValue());
            }
            this.R = ItemSelection.policy(linkedHashMap);
        }
        return this.R;
    }

    public String selectionSummary() {
        ItemSelection.Policy policy = this.selectionPolicy();
        if (!policy.error().isEmpty()) {
            return policy.error();
        }
        long l = policy.selected().stream().filter(string -> !Registries.ITEM.containsId(Identifier.of((String)string))).count();
        return policy.mode() + ": " + policy.selected().size() + " selected, " + policy.excluded().size() + " excluded" + (String)(l == 0L ? "" : ", " + l + " unavailable") + (policy.needsSelection() ? ". Choose items to begin." : "");
    }

    public Set<String> selectedItems(boolean bl) {
        return bl ? this.selectionPolicy().excluded() : this.selectionPolicy().selected();
    }

    public void setItems(boolean bl, Collection<String> collection) {
        List<StringSetting> list;
        List<String> list2 = ItemSelection.normalized(collection);
        List<StringSetting> list3 = list = bl ? this.C : this.L;
        if (!this.selectionPolicy().error().isEmpty()) {
            this.J.setValue(ItemSelection.MODES.getFirst());
            for (StringSetting stringSetting : this.L) {
                stringSetting.setValue("");
            }
            for (StringSetting stringSetting : this.C) {
                stringSetting.setValue("");
            }
            this.O.setValue(true);
            this.z.setValue(true);
            this.k.setValue(true);
            this.T.setValue(true);
        }
        for (int i = 0; i < list.size(); ++i) {
            list.get(i).setValue(i < list2.size() ? list2.get(i) : "");
        }
        this.A.setValue("1");
        this.v.setValue("");
    }

    public void openItemPicker(Screen screen, boolean bl) {
        AutoSell.getMc().setScreen((Screen)new ItemPickerScreen(screen, this, bl));
    }

    public void addHeldItem(boolean bl) {
        if (!this.isInGame() || AutoSell.mc.player.getMainHandStack().isEmpty()) {
            throw new IllegalArgumentException("Hold an item first.");
        }
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>(this.selectedItems(bl));
        linkedHashSet.add(AutoSell.k(AutoSell.mc.player.getMainHandStack()));
        this.setItems(bl, linkedHashSet);
        this.saveSelection();
    }

    public void clearItems(boolean bl) {
        this.setItems(bl, Set.of());
        this.saveSelection();
    }

    public void saveSelection() {
        ControlServices.saveProfileLater();
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "Idle";
        }
        ItemSelection.Policy policy = this.selectionPolicy();
        if (!policy.error().isEmpty()) {
            return "Repair item selection";
        }
        if (policy.needsSelection()) {
            return "Choose items to begin";
        }
        SellRun sellRun = this.h();
        return sellRun == null ? "Waiting for the feature to load" : sellRun.status();
    }

    @Override
    public void onEnable() {
        if (this.A() == null) {
            BlacklistLog.info("AutoSell", "Enabled; waiting for the delivered sale to attach", new Object[0]);
        }
    }

    @Override
    public void onDisable() {
        SellRun sellRun = this.h();
        if (sellRun != null) {
            sellRun.disable();
        }
        this.S = false;
    }

    @Override
    public void onTick() {
        SellRun sellRun = this.A();
        if (sellRun != null && this.isRuntimeActive()) {
            sellRun.tick();
        }
    }

    private SellRun A() {
        SellRun sellRun;
        if (b) {
            sellRun = l == null ? null : l.get();
        } else {
            if (this.P == null) {
                this.P = null;
            }
            sellRun = this.P;
        }
        if (sellRun != this.j) {
            this.j = sellRun;
            this.S = false;
            if (sellRun != null) {
                sellRun.attach(this.i);
            }
        }
        if (sellRun != null && !this.S && this.isRuntimeActive()) {
            this.S = true;
            sellRun.enable();
        }
        return sellRun;
    }

    private SellRun h() {
        SellRun sellRun = b ? (B == null ? null : B.get()) : this.P;
        return sellRun != null && sellRun == this.j ? sellRun : null;
    }

    public static void useStreamedRun(Supplier<SellRun> supplier, Supplier<SellRun> supplier2) {
        if (!b) {
            throw new IllegalStateException("The streamed Auto Sell host requires its bootstrap marker");
        }
        l = Objects.requireNonNull(supplier);
        B = Objects.requireNonNull(supplier2);
    }

    public static ItemSelection.Stack describe(ItemStack itemStack, int n) {
        ContainerComponent containerComponent = (ContainerComponent)itemStack.get(DataComponentTypes.CONTAINER);
        BundleContentsComponent bundleContentsComponent = (BundleContentsComponent)itemStack.get(DataComponentTypes.BUNDLE_CONTENTS);
        ItemEnchantmentsComponent itemEnchantmentsComponent = (ItemEnchantmentsComponent)itemStack.get(DataComponentTypes.STORED_ENCHANTMENTS);
        boolean bl = containerComponent != null && containerComponent.iterateNonEmpty().iterator().hasNext() || bundleContentsComponent != null && !bundleContentsComponent.isEmpty();
        return new ItemSelection.Stack(AutoSell.k(itemStack), itemStack.getCount(), n, itemStack.contains(DataComponentTypes.CUSTOM_NAME), itemStack.hasEnchantments() || itemEnchantmentsComponent != null && !itemEnchantmentsComponent.isEmpty(), bl);
    }

    public static SellSelection.Key key(ItemStack itemStack) {
        ItemStack itemStack2 = itemStack.copy();
        itemStack2.remove(DataComponentTypes.LORE);
        return new SellSelection.Key(AutoSell.k(itemStack2), itemStack2.getComponents());
    }

    private static String k(ItemStack itemStack) {
        return Registries.ITEM.getId((Object)itemStack.getItem()).toString();
    }

    private GenericContainerScreenHandler T() {
        GenericContainerScreenHandler genericContainerScreenHandler;
        block3: {
            block2: {
                Screen screen = AutoSell.mc.currentScreen;
                if (!(screen instanceof GenericContainerScreen)) break block2;
                GenericContainerScreen genericContainerScreen = (GenericContainerScreen)screen;
                screen = AutoSell.mc.player.currentScreenHandler;
                if (!(screen instanceof GenericContainerScreenHandler)) break block2;
                genericContainerScreenHandler = (GenericContainerScreenHandler)screen;
                if (genericContainerScreen.getScreenHandler() == genericContainerScreenHandler && SellCycle.matchesTitle(genericContainerScreen.getTitle().getString(), (String)this.F.getValue())) break block3;
            }
            return null;
        }
        return genericContainerScreenHandler;
    }

    public static boolean controlsMenu(GenericContainerScreenHandler genericContainerScreenHandler) {
        return p != null && p.isRuntimeActive() && p.isInGame() && p.T() == genericContainerScreenHandler;
    }

    public static void onServerMenuClosed(int n) {
        AutoSell autoSell = p;
        if (autoSell == null || !autoSell.isRuntimeActive()) {
            return;
        }
        SellRun sellRun = autoSell.h();
        if (sellRun != null) {
            sellRun.serverClosed(n);
        }
    }

    static {
        b = AutoSell.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

