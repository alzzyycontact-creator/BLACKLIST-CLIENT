/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.blacklist.loader.features.donut.SpawnerDisguiseFactory
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.block.Blocks
 *  net.minecraft.block.BlockEntityProvider
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.registry.Registries
 */
package com.blacklist.module.modules.player;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.loader.SpawnerDisguise;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.spawner.SpawnerFiles;
import com.blacklist.spawner.SpawnerKind;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;

public final class FakeSpawner
extends Module {
    private static final List<String> B = List.of("None", "minecraft:cobblestone", "minecraft:stone", "minecraft:deepslate", "minecraft:netherrack", "minecraft:end_stone", "minecraft:iron_block", "minecraft:gold_block", "minecraft:glass");
    private static final boolean n = FakeSpawner.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SpawnerDisguise> F;
    private static Supplier<SpawnerDisguise> T;
    private static FakeSpawner z;
    private static volatile SpawnerDisguise Y;
    private static final SpawnerDisguise L;
    private SpawnerDisguise J;
    private final ModeSetting[] O = new ModeSetting[3];
    public final NumberSetting count = this.addSetting(new NumberSetting("Preview Count", "Count for a standalone menu preview", 1.0, 1.0, 5000.0, 1.0));
    public final BooleanSetting glint = this.addSetting(new BooleanSetting("Enchant Glint", "Show an enchantment glint on spawner items", false));
    public final BooleanSetting captureDonutApiKey = this.addSetting(new BooleanSetting("Capture Donut API Key", "Allow capturing and using a DonutSMP API key; stored locally", false));
    private final Map<String, NumberSetting> p = new LinkedHashMap<String, NumberSetting>();
    private boolean U;
    private String f = "\u00a7dSpawner";
    private String t = "";
    private final Path W;

    private Path E() {
        return this.W != null ? this.W : FabricLoader.getInstance().getConfigDir().resolve("blacklist-client/fake-spawner-local.json");
    }

    public FakeSpawner() {
        this(null);
    }

    public FakeSpawner(Path path) {
        super("Fake Spawner", "Makes blocks look like spawners. Looting them buys the real items through /shop", Category.PLAYER, -1);
        this.W = path;
        z = this;
        String[] stringArray = FakeSpawner.W();
        for (final SpawnerKind spawnerKind : SpawnerKind.values()) {
            this.O[spawnerKind.ordinal()] = new ModeSetting(this, spawnerKind.label + " Block", "Use a different ordinary block for each mob type", spawnerKind == SpawnerKind.SKELETON ? "minecraft:cobblestone" : "None", stringArray){
                private final Map<String, ItemStack> Z;
                final /* synthetic */ FakeSpawner this$0;
                {
                    this.this$0 = FakeSpawner.this;
                    this.Z = new HashMap<String, ItemStack>();
                }

                @Override
                public String getDisplayName() {
                    return switch (spawnerKind) {
                        default -> throw new MatchException(null, null);
                        case SKELETON -> "Skeleton";
                        case IRON_GOLEM -> "Iron";
                        case PIGLIN -> "Piglin";
                    };
                }

                @Override
                public List<String> getVisibleModes() {
                    if (B.contains(this.getValue())) {
                        return B;
                    }
                    ArrayList<String> arrayList = new ArrayList<String>(B);
                    arrayList.add((String)this.getValue());
                    return List.copyOf(arrayList);
                }

                @Override
                public ItemStack getModeIcon(String string2) {
                    if (string2.equals("None")) {
                        return ItemStack.EMPTY;
                    }
                    Item item2 = FakeSpawner.resolveBaseItem(string2);
                    return this.Z.computeIfAbsent(string2, string -> item2.getDefaultStack());
                }

                @Override
                public boolean isSearchable() {
                    return true;
                }

                @Override
                public String getModeLabel(String string2) {
                    String string3 = string2.startsWith("minecraft:") ? string2.substring("minecraft:".length()) : string2;
                    return Arrays.stream(string3.replace('_', ' ').split(" ")).map(string -> string.isEmpty() ? string : Character.toUpperCase(string.charAt(0)) + string.substring(1)).collect(Collectors.joining(" "));
                }

                @Override
                public void setValue(String string) {
                    if (!string.equals("None")) {
                        for (ModeSetting modeSetting : this.this$0.O) {
                            if (modeSetting == null || modeSetting == this || !((String)modeSetting.getValue()).equals(string)) continue;
                            throw new IllegalArgumentException("Each spawner type needs a different backing block");
                        }
                    }
                    super.setValue(string);
                }
            };
            this.O[spawnerKind.ordinal()].onChange(string -> this.saveLocalPreferences());
        }
        for (String string2 : List.of("bone", "arrow", "iron_ingot", "rotten_flesh", "gold_nugget")) {
            NumberSetting numberSetting = new NumberSetting(string2.replace('_', ' ') + " Unit Price", "Cosmetic worth per item; -1 uses server order/API prices", -1.0, -1.0, 1.0E12, 0.01);
            numberSetting.onChange(d -> this.saveLocalPreferences());
            this.p.put("minecraft:" + string2, numberSetting);
        }
        if (path != null) {
            this.loadLocalPreferences();
        }
    }

    private static String[] W() {
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add("None");
        Registries.ITEM.stream().filter(item2 -> {
            BlockItem blockItem;
            return item2 instanceof BlockItem && !((blockItem = (BlockItem)item2).getBlock() instanceof BlockEntityProvider) && item2 != Items.SPAWNER && !blockItem.getBlock().getDefaultState().isAir();
        }).map(item2 -> Registries.ITEM.getId(item2).toString()).sorted().forEach(arrayList::add);
        return (String[])arrayList.toArray(String[]::new);
    }

    public static FakeSpawner getInstance() {
        return z;
    }

    public static Item resolveBaseItem(String string) {
        Item item2;
        Identifier identifier = string == null ? null : Identifier.tryParse((String)string);
        Item item3 = item2 = identifier == null ? Items.COBBLESTONE : (Item)Registries.ITEM.get(identifier);
        if (item2 instanceof BlockItem) {
            BlockItem blockItem = (BlockItem)item2;
            if (item2 != Items.AIR && !blockItem.getBlock().getDefaultState().isAir() && !(blockItem.getBlock() instanceof BlockEntityProvider) && blockItem.getBlock() != Blocks.SPAWNER) {
                return item2;
            }
        }
        return Items.COBBLESTONE;
    }

    public SpawnerDisguise disguise() {
        SpawnerDisguise spawnerDisguise = n ? (F == null ? null : F.get()) : L;
        if (spawnerDisguise != null && spawnerDisguise != this.J) {
            this.J = spawnerDisguise;
            BlacklistLog.info("FakeSpawner", "Spawner disguise attached", new Object[0]);
        }
        return spawnerDisguise;
    }

    public SpawnerDisguise attachedDisguise() {
        return n ? (T == null ? null : T.get()) : L;
    }

    public static SpawnerDisguise hooked() {
        SpawnerDisguise spawnerDisguise;
        if (!n) {
            return L;
        }
        FakeSpawner fakeSpawner = z;
        if (fakeSpawner == null) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || !minecraftClient.isOnThread()) {
            return Y;
        }
        Y = spawnerDisguise = fakeSpawner.isEnabled() ? fakeSpawner.disguise() : null;
        return spawnerDisguise;
    }

    public static void disguiseReleased() {
        Y = null;
    }

    public static void useStreamedDisguise(Supplier<SpawnerDisguise> supplier, Supplier<SpawnerDisguise> supplier2) {
        if (!n) {
            throw new IllegalStateException("The streamed FakeSpawner host requires its bootstrap marker");
        }
        F = Objects.requireNonNull(supplier);
        T = Objects.requireNonNull(supplier2);
    }

    public String getSpawnerItemId(int n) {
        String string = (String)this.O[n].getValue();
        return string.equals("None") ? "" : string;
    }

    public String getSpawnerControllerItemId() {
        return this.getSpawnerItemId(0);
    }

    public int getSpawnerControllerCount() {
        return ((Double)this.count.getValue()).intValue();
    }

    public String getSpawnerControllerItemName() {
        return this.f;
    }

    public boolean isSpawnerControllerEnchantGlint() {
        return (Boolean)this.glint.getValue();
    }

    public Double getSpawnerLootPrice(String string) {
        NumberSetting numberSetting = this.p.get(string);
        return numberSetting == null || (Double)numberSetting.getValue() < 0.0 ? null : (Double)numberSetting.getValue();
    }

    public String getDonutApiKey() {
        return this.t;
    }

    public void setDonutApiKey(String string) {
        this.t = string == null ? "" : string.trim();
    }

    public String itemName() {
        return this.f;
    }

    public void setItemName(String string) {
        this.f = string == null ? "\u00a7dSpawner" : string;
        this.saveLocalPreferences();
    }

    public void saveLocalPreferences() {
        if (this.U) {
            return;
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("itemName", this.f);
        jsonObject.addProperty("apiKey", this.t);
        for (SpawnerKind spawnerKind : SpawnerKind.values()) {
            jsonObject.addProperty(spawnerKind.name() + "Block", (String)this.O[spawnerKind.ordinal()].getValue());
        }
        JsonObject jsonObject2 = new JsonObject();
        this.p.forEach((string, numberSetting) -> jsonObject2.addProperty(string, (Number)numberSetting.getValue()));
        jsonObject.add("prices", (JsonElement)jsonObject2);
        try {
            SpawnerFiles.write(this.E(), jsonObject.toString());
        }
        catch (IOException iOException) {
            BlacklistLog.error("FakeSpawner", "Local preference save failed", iOException);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void loadLocalPreferences() {
        if (!Files.exists(this.E(), new LinkOption[0])) {
            return;
        }
        this.U = true;
        try {
            JsonObject jsonObject = SpawnerFiles.readObject(this.E());
            for (ModeSetting modeSetting : this.O) {
                modeSetting.setValue("None");
            }
            for (SpawnerKind spawnerKind : SpawnerKind.values()) {
                String string2 = spawnerKind.name() + "Block";
                if (jsonObject.has(string2)) {
                    this.O[spawnerKind.ordinal()].setValue(jsonObject.get(string2).getAsString());
                    continue;
                }
                this.O[spawnerKind.ordinal()].reset();
            }
            if (jsonObject.has("prices")) {
                this.p.forEach((string, numberSetting) -> {
                    if (jsonObject.getAsJsonObject("prices").has(string)) {
                        numberSetting.setValue(jsonObject.getAsJsonObject("prices").get(string).getAsDouble());
                    }
                });
            }
            if (jsonObject.has("itemName")) {
                this.f = jsonObject.get("itemName").getAsString();
            }
            if (jsonObject.has("apiKey")) {
                this.t = jsonObject.get("apiKey").getAsString();
            }
        }
        catch (Exception exception) {
            BlacklistLog.error("FakeSpawner", "Local preferences unreadable; valid values retained and file preserved", exception);
        }
        finally {
            this.U = false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void resetLocalControls() {
        this.U = true;
        try {
            for (ModeSetting modeSetting : this.O) {
                modeSetting.setValue("None");
            }
            for (ModeSetting modeSetting : this.O) {
                modeSetting.reset();
            }
            for (NumberSetting numberSetting : this.p.values()) {
                numberSetting.reset();
            }
        }
        finally {
            this.U = false;
        }
        this.saveLocalPreferences();
    }

    public List<Setting<?>> blockSettings() {
        return List.of(this.O);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.count, this.glint);
    }

    public List<Setting<?>> priceSettings() {
        return List.copyOf(this.p.values());
    }

    @Override
    public String getStatus() {
        SpawnerDisguise attached = this.attachedDisguise();
        if (attached == null) {
            return n ? "Loading disguise" : "Unavailable";
        }
        return attached.active() ? "Disguise active" : "Disguise ready";
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onEnable() {
        this.loadLocalPreferences();
        SpawnerDisguise spawnerDisguise = this.disguise();
        if (spawnerDisguise != null) {
            spawnerDisguise.enable();
        } else {
            BlacklistLog.info("FakeSpawner", "Enabled before its implementation attached; piles start on the first tick that has it", new Object[0]);
        }
        BlacklistLog.info("FakeSpawner", "Active: {} / {} / {}; withdrawal purchases validate raw server lore", this.getSpawnerItemId(0), this.getSpawnerItemId(1), this.getSpawnerItemId(2));
        BlacklistLog.debug("FakeSpawner", "Inventory clicks predict against real backing reservations; compact block choices show native icons and retain saved legacy selections", new Object[0]);
    }

    @Override
    public void onTick() {
        SpawnerDisguise spawnerDisguise = this.disguise();
        if (spawnerDisguise != null) {
            spawnerDisguise.tick(FakeSpawner.getMc());
        }
    }

    @Override
    public void onDisable() {
        SpawnerDisguise spawnerDisguise = this.attachedDisguise();
        if (spawnerDisguise != null) {
            try {
                spawnerDisguise.release();
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.error("FakeSpawner", "Runtime release failed at disable; saved piles retained", runtimeException);
            }
        }
        Y = null;
        BlacklistLog.info("FakeSpawner", "Runtime released; saved piles retained for matching world/player restoration", new Object[0]);
    }

    static {
        L = n ? null : new com.blacklist.loader.features.donut.f();
    }
}

