/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.block.DispenserBlock
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.casino;

import com.blacklist.control.InputBinding;
import com.blacklist.loader.CasinoGameRig;
import com.blacklist.loader.CasinoRig;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.casino.CasinoGames;
import com.blacklist.module.modules.casino.CasinoLogScreen;
import com.blacklist.module.modules.casino.CasinoPicker;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.rig.RigHooks;
import com.blacklist.rig.RigMode;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;

public abstract class CasinoGameModule
extends Module {
    private static final boolean v = CasinoGameModule.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static final List<CasinoGameModule> B = new CopyOnWriteArrayList<CasinoGameModule>();
    private static final Map<Class<?>, Supplier<?>[]> k = new ConcurrentHashMap();
    private static CasinoRig W;
    private static final Consumer<RigMode> d;
    private static boolean J;
    private static boolean p;
    protected static final String NEEDS_ENGINE = "Turn the game on to set it up";
    private final RigMode N;
    private final List<Binding> h = new ArrayList<Binding>();
    private final Map<KeybindSetting, Boolean> w = new IdentityHashMap<KeybindSetting, Boolean>();
    private final CasinoGameRig b;
    private CasinoGameRig P;
    private final List<SetupAction> T = new ArrayList<SetupAction>();
    private final List<Map.Entry<String, RigTable>> x = new ArrayList<Map.Entry<String, RigTable>>();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    protected CasinoGameModule(String string, String string2, RigMode rigMode) {
        super(string, string2, Category.PLAYER, -1);
        this.N = rigMode;
        CasinoGameRig casinoGameRig = this.b = v ? null : Objects.requireNonNull(this.newLocalRig());
        if (this.b != null) {
            Class<CasinoGameModule> clazz = CasinoGameModule.class;
            // MONITORENTER : com.blacklist.module.modules.casino.CasinoGameModule.class
            if (W == null) {
                W = this.b.engine();
            }
            // MONITOREXIT : clazz
            this.b.engine().addListener(d);
        }
        B.add(this);
    }

    protected abstract CasinoGameRig newLocalRig();

    protected static void bindStreamed(Class<? extends CasinoGameModule> clazz, Supplier<? extends CasinoGameRig> supplier, Supplier<? extends CasinoGameRig> supplier2) {
        if (!v) {
            throw new IllegalStateException("The streamed casino hosts require their bootstrap marker");
        }
        k.put(clazz, new Supplier[]{Objects.requireNonNull(supplier), Objects.requireNonNull(supplier2)});
    }

    private CasinoGameRig q(int n) {
        Supplier<?>[] supplierArray = k.get(this.getClass());
        return supplierArray == null ? null : (CasinoGameRig)supplierArray[n].get();
    }

    protected CasinoGameRig game() {
        return v ? this.q(0) : this.b;
    }

    protected CasinoGameRig attachedGame() {
        return v ? this.q(1) : this.b;
    }

    protected CasinoRig rig() {
        CasinoGameRig casinoGameRig = this.game();
        return casinoGameRig == null ? null : casinoGameRig.engine();
    }

    protected CasinoRig attachedRig() {
        CasinoGameRig casinoGameRig = this.attachedGame();
        return casinoGameRig == null ? null : casinoGameRig.engine();
    }

    public static CasinoRig engine() {
        if (!v) {
            CasinoRig casinoRig = W;
            return casinoRig != null ? casinoRig : CasinoGameModule.h();
        }
        for (CasinoGameModule casinoGameModule : B) {
            CasinoRig casinoRig;
            if (!casinoGameModule.isEnabled() || (casinoRig = casinoGameModule.rig()) == null) continue;
            return casinoRig;
        }
        return CasinoGameModule.o();
    }

    private static synchronized CasinoRig h() {
        if (W == null) {
            W = CasinoGames.Paper.ownEngine().engine();
            W.addListener(d);
        }
        return W;
    }

    private static CasinoRig o() {
        if (!v) {
            return W;
        }
        for (CasinoGameModule casinoGameModule : B) {
            CasinoRig casinoRig = casinoGameModule.attachedRig();
            if (casinoRig == null) continue;
            return casinoRig;
        }
        return null;
    }

    public final RigMode mode() {
        return this.N;
    }

    protected final KeybindSetting action(String string, String string2, Runnable runnable) {
        return this.action(string, string2, runnable, false);
    }

    protected final KeybindSetting action(String string, String string2, Runnable runnable, boolean bl) {
        KeybindSetting keybindSetting = this.addSetting(new KeybindSetting(string, string2, -1));
        this.h.add(new Binding(keybindSetting, runnable, bl));
        return keybindSetting;
    }

    protected final KeybindSetting assignBind(String string, RigTable rigTable) {
        return this.action(string, "Look at a dispenser and press to assign it as the " + rigTable.label + " table", () -> {
            CasinoRig casinoRig = this.rig();
            CasinoGameModule.say(casinoRig == null ? NEEDS_ENGINE : casinoRig.assignTargeted(rigTable));
        });
    }

    public final List<SetupAction> setupActions() {
        return List.copyOf(this.T);
    }

    public final List<Setting<?>> bindSettings() {
        ArrayList arrayList = new ArrayList();
        for (Binding binding : this.h) {
            arrayList.add(binding.key());
        }
        return arrayList;
    }

    protected final void setup(String string, Runnable runnable) {
        this.T.add(new SetupAction(string, runnable));
    }

    protected final void setup(String string, Runnable runnable, Supplier<String> supplier) {
        this.T.add(new SetupAction(string, runnable, supplier));
    }

    protected static String selectedLabel(String string, String string2) {
        String string3 = string.startsWith("Select ") ? string.substring(7) : string;
        String string4 = Character.toUpperCase(string3.charAt(0)) + string3.substring(1) + " selected";
        return string2 == null || string2.isBlank() ? string4 : string4 + ": " + string2;
    }

    protected final void tableSetup(String string, RigTable rigTable) {
        String string2 = string.startsWith("Select ") ? string.substring(7) : string;
        this.x.add(Map.entry(Character.toUpperCase(string2.charAt(0)) + string2.substring(1), rigTable));
        this.setup(string, () -> CasinoPicker.pickBlock("Right-click the " + rigTable.label + " dispenser (Esc cancels)", blockState -> blockState.getBlock() instanceof DispenserBlock, "That is not a dispenser", blockPos -> {
            CasinoRig casinoRig = this.rig();
            return casinoRig == null ? NEEDS_ENGINE : casinoRig.assign((BlockPos)blockPos, rigTable);
        }), () -> {
            int n;
            CasinoRig casinoRig = this.rig();
            int n2 = n = casinoRig == null ? 0 : casinoRig.assignedCount(rigTable);
            if (n == 0) {
                return string;
            }
            String string22d = CasinoGameModule.selectedLabel(string, "");
            return n == 1 ? string22d : n + " " + string22d.replace("table selected", "tables selected");
        });
    }

    protected final void removeSetup() {
        this.setup("Remove a table", () -> CasinoPicker.pickBlock("Right-click the dispenser to remove (Esc cancels)", blockState -> blockState.getBlock() instanceof DispenserBlock, "That is not a dispenser", blockPos -> {
            CasinoRig casinoRig = this.rig();
            return casinoRig == null ? NEEDS_ENGINE : casinoRig.unassign((BlockPos)blockPos);
        }));
    }

    protected final void itemSetup(String string, String string2, Predicate<ItemStack> predicate, String string3, Function<ItemStack, String> function) {
        this.setup(string, () -> CasinoPicker.pickSlot("Click the " + string2 + " in your inventory (Esc cancels)", predicate, string3, function));
    }

    protected final void itemSetup(String string, String string2, Predicate<ItemStack> predicate, String string3, Function<ItemStack, String> function, Supplier<String> supplier) {
        this.setup(string, () -> CasinoPicker.pickSlot("Click the " + string2 + " in your inventory (Esc cancels)", predicate, string3, function), () -> {
            String string22d = (String)supplier.get();
            return string22d == null ? string : CasinoGameModule.selectedLabel(string, string22d);
        });
    }

    protected final void commonSetup() {
        this.removeSetup();
        this.setup("Open game log", CasinoLogScreen::openFromMenu);
        this.setup("Stop all games", CasinoGameModule::stopAll);
    }

    public String setupHint() {
        return "Press a Select button, then right-click the block or click the item. It flashes green when chosen. Press a selected button again to change it.";
    }

    public static void stopAll() {
        CasinoRig casinoRig = CasinoGameModule.engine();
        if (casinoRig != null) {
            casinoRig.panic();
        }
        for (CasinoGameModule casinoGameModule : B) {
            if (!casinoGameModule.isEnabled()) continue;
            casinoGameModule.disable();
        }
        CasinoGameModule.say("All casino games stopped");
    }

    public static CasinoGameModule activeModule() {
        CasinoGameModule casinoGameModule = null;
        for (CasinoGameModule casinoGameModule2 : B) {
            if (!casinoGameModule2.isEnabled()) continue;
            if (casinoGameModule2.N != RigMode.OFF) {
                return casinoGameModule2;
            }
            casinoGameModule = casinoGameModule2;
        }
        return casinoGameModule;
    }

    public final List<String[]> hudRows() {
        ArrayList<String[]> arrayList = new ArrayList<String[]>();
        CasinoRig casinoRig = this.rig();
        if (this.N != RigMode.OFF) {
            String string = this.getStatus();
            arrayList.add(new String[]{this.targetName(), string.isEmpty() ? "-" : string});
            if (casinoRig != null) {
                if (casinoRig.suspended()) {
                    arrayList.add(new String[]{"State", "Paused: unassigned dispenser"});
                } else if (casinoRig.inventoryOwned()) {
                    arrayList.add(new String[]{"State", "Swapping cards"});
                }
                for (Map.Entry<String, RigTable> entry : this.x) {
                    int n = casinoRig.assignedCount(entry.getValue());
                    arrayList.add(new String[]{entry.getKey(), n == 0 ? "Not selected" : (n == 1 ? "Selected" : n + " selected")});
                }
            }
        }
        if (casinoRig != null) {
            this.addHudRows(arrayList);
        }
        return arrayList;
    }

    protected String targetName() {
        return "Target";
    }

    protected void addHudRows(List<String[]> list) {
    }

    public String setupSummary() {
        if (CasinoGameModule.getMc() == null || CasinoGameModule.getMc().world == null) {
            return "Join a world to select tables";
        }
        CasinoRig casinoRig = this.rig();
        if (casinoRig == null) {
            return NEEDS_ENGINE;
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (Map.Entry<String, RigTable> entry : this.x) {
            if (!stringBuilder.isEmpty()) {
                stringBuilder.append('\n');
            }
            stringBuilder.append(CasinoGameModule.tables(casinoRig, entry.getKey(), entry.getValue()));
        }
        return stringBuilder.toString();
    }

    protected static String tables(CasinoRig casinoRig, String string, RigTable rigTable) {
        List<BlockPos> list = casinoRig.assignedPositions(rigTable);
        if (list.isEmpty()) {
            return string + ": none selected";
        }
        StringBuilder stringBuilder = new StringBuilder(string).append(": ");
        for (int i = 0; i < list.size(); ++i) {
            BlockPos blockPos = list.get(i);
            if (i > 0) {
                stringBuilder.append(", ");
            }
            if (i == 3) {
                stringBuilder.append("+").append(list.size() - 3).append(" more");
                break;
            }
            stringBuilder.append(blockPos.getX()).append(" ").append(blockPos.getY()).append(" ").append(blockPos.getZ());
        }
        return stringBuilder.toString();
    }

    protected static String itemName(Item item2) {
        return item2.getName().getString();
    }

    protected final KeybindSetting removeBind() {
        return this.action("Remove Bind", "Look at an assigned dispenser and press to remove its game assignment", () -> {
            CasinoRig casinoRig = this.rig();
            CasinoGameModule.say(casinoRig == null ? NEEDS_ENGINE : casinoRig.unassignTargeted());
        });
    }

    protected final KeybindSetting logBind() {
        return this.action("Log Bind", "Open the recent game log", CasinoLogScreen::open);
    }

    protected final KeybindSetting panicBind() {
        return this.action("Stop Bind", "Stop every casino game and drop pending actions", CasinoGameModule::stopAll, true);
    }

    protected static void say(String string) {
        if (string == null || string.isBlank()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.player != null) {
            minecraftClient.player.sendMessage((Text)Text.literal((String)string), true);
        }
        CardEventLog.game("Casino", string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void j(RigMode rigMode) {
        if (J) {
            return;
        }
        J = true;
        try {
            for (CasinoGameModule casinoGameModule : B) {
                boolean bl;
                if (casinoGameModule.N == RigMode.OFF) continue;
                boolean bl2 = bl = casinoGameModule.N == rigMode;
                if (bl && !casinoGameModule.isEnabled()) {
                    casinoGameModule.enable();
                    continue;
                }
                if (bl || !casinoGameModule.isEnabled()) continue;
                casinoGameModule.disable();
            }
        }
        finally {
            J = false;
        }
    }

    private static synchronized void Y() {
        if (p) {
            return;
        }
        p = true;
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> {
            CasinoRig casinoRig = CasinoGameModule.o();
            if (casinoRig != null) {
                casinoRig.stopping();
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(RigHooks::endTick);
    }

    @Override
    public void onEnable() {
        this.w.clear();
        this.P = null;
        this.S();
    }

    private CasinoRig S() {
        CasinoGameRig casinoGameRig = this.game();
        if (casinoGameRig == null) {
            return null;
        }
        if (casinoGameRig != this.P) {
            this.P = casinoGameRig;
            if (v) {
                BlacklistLog.info("Rig", "{} attached to its casino engine", this.getName());
            }
            this.start(casinoGameRig.engine());
        }
        return casinoGameRig.engine();
    }

    protected void start(CasinoRig casinoRig) {
        CasinoGameModule.Y();
        casinoRig.addListener(d);
        casinoRig.init();
        this.applySettings();
        if (this.N != RigMode.OFF) {
            casinoRig.select(this.N);
            BlacklistLog.info("Rig", "{} enabled", this.getName());
        }
    }

    @Override
    public void onDisable() {
        this.w.clear();
        CasinoRig casinoRig = this.attachedRig();
        if (casinoRig != null && this.N != RigMode.OFF && casinoRig.active() == this.N) {
            casinoRig.release();
            casinoRig.resetTables();
            BlacklistLog.info("Rig", "{} disabled; game state released", this.getName());
        }
        if (casinoRig != null) {
            this.releaseExtra(casinoRig);
        }
        this.P = null;
    }

    protected void releaseExtra(CasinoRig casinoRig) {
    }

    protected abstract void applySettings();

    @Override
    public void onTick() {
        MinecraftClient minecraftClient = CasinoGameModule.getMc();
        CasinoRig casinoRig = this.S();
        if (casinoRig != null) {
            casinoRig.tick(minecraftClient);
        }
        this.j(minecraftClient);
        this.afterTick(minecraftClient);
    }

    protected void afterTick(MinecraftClient minecraftClient) {
    }

    private void j(MinecraftClient minecraftClient) {
        if (minecraftClient.getWindow() == null) {
            return;
        }
        boolean bl = minecraftClient.currentScreen != null;
        long l = minecraftClient.getWindow().getHandle();
        for (Binding binding : this.h) {
            int n = (Integer)binding.key().getValue();
            boolean bl2 = n > 0 && InputBinding.down(l, n);
            boolean bl3 = this.w.getOrDefault(binding.key(), false);
            this.w.put(binding.key(), bl2);
            if (!bl2 || bl3 || bl && !binding.inScreen() && !this.screenAllowsBinds(minecraftClient)) continue;
            try {
                binding.action().run();
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.error("Rig", this.getName() + " bind failed", runtimeException);
            }
        }
    }

    protected boolean screenAllowsBinds(MinecraftClient minecraftClient) {
        return false;
    }

    @Override
    public String getStatus() {
        CasinoRig casinoRig = this.rig();
        return casinoRig != null && casinoRig.active() == this.N ? casinoRig.targetLabel(this.N) : "";
    }

    static {
        d = CasinoGameModule::j;
    }

    private record Binding(KeybindSetting key, Runnable action, boolean inScreen) {
    }

    public record SetupAction(String label, Runnable run, Supplier<String> current) {
        public SetupAction(String string, Runnable runnable) {
            this(string, runnable, () -> string);
        }

        public String currentLabel() {
            try {
                String string = this.current.get();
                return string == null || string.isBlank() ? this.label : string;
            }
            catch (RuntimeException runtimeException) {
                return this.label;
            }
        }
    }
}

