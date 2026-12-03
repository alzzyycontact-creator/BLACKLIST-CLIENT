/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.blacklist.control.KeyCodes
 *  com.blacklist.module.modules.player.FakeSpawner
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.spawner.RealItemProtection
 *  com.blacklist.spawner.SpawnerFeedback
 *  com.blacklist.spawner.SpawnerFiles
 *  com.blacklist.spawner.SpawnerKind
 *  com.blacklist.spawner.VisibleBoneStacks
 *  it.unimi.dsi.fastutil.longs.Long2ObjectMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  it.unimi.dsi.fastutil.longs.LongSet
 *  it.unimi.dsi.fastutil.longs.LongSets
 */
package com.blacklist.loader.features.donut;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.control.KeyCodes;
import com.blacklist.loader.features.donut.a;
import com.blacklist.loader.features.donut.b;
import com.blacklist.loader.features.donut.l2;
import com.blacklist.loader.features.donut.lf;
import com.blacklist.loader.features.donut.lu;
import com.blacklist.loader.features.donut.m9;
import com.blacklist.loader.features.donut.mc;
import com.blacklist.loader.features.donut.w;
import com.blacklist.module.modules.player.FakeSpawner;
import com.blacklist.render.BlacklistLog;
import com.blacklist.spawner.RealItemProtection;
import com.blacklist.spawner.SpawnerFeedback;
import com.blacklist.spawner.SpawnerFiles;
import com.blacklist.spawner.SpawnerKind;
import com.blacklist.spawner.VisibleBoneStacks;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.util.Window;
import net.minecraft.util.Formatting;
import net.minecraft.inventory.Inventory;
import net.minecraft.util.Hand;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Rarity;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.util.hit.HitResult;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.util.WorldSavePath;
import net.minecraft.text.MutableText;
import net.minecraft.text.TextColor;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;

public final class ma {
    private static final ma U = new ma();
    private static final int q = 45;
    private static final String M = "\u1d00\u0299\u1d04\u1d05\u1d07\ua730\u0262\u029c\u026a\u1d0a\u1d0b\u029f\u1d0d\u0274\u1d0f\u1d18\u01eb\u0280s\u1d1b\u1d1c\u1d20\u1d21x\u028f\u1d22";
    private static final long D = 1800L;
    private static final long Q = 650L;
    private static final int x = 64648;
    private static final int B = 0xFF0000;
    private static final double nr = 75.0;
    private final Map<Long, Long> v = new HashMap<Long, Long>();
    private final Map<Long, Map<Item, Integer>> R = new HashMap<Long, Map<Item, Integer>>();
    private final Map<Long, Integer> l = new ConcurrentHashMap<Long, Integer>();
    private final Set<Long> g = ConcurrentHashMap.newKeySet();
    private final Map<Long, g> J = new HashMap<Long, g>();
    private final Map<Long, Deque<y>> F = new HashMap<Long, Deque<y>>();
    private final Map<Integer, ItemStack> w = new HashMap<Integer, ItemStack>();
    private final Map<Long, k> c = new HashMap<Long, k>();
    private volatile Map<Long, MobSpawnerBlockEntity> X = new ConcurrentHashMap<Long, MobSpawnerBlockEntity>();
    private final Long2ObjectMap<List<MobSpawnerBlockEntity>> I = new Long2ObjectOpenHashMap();
    private final Map<Long, Long> r = new HashMap<Long, Long>();
    private final Map<Long, Float> a = new HashMap<Long, Float>();
    private final Map<Long, Integer> p = new HashMap<Long, Integer>();
    private int L;
    private final Set<Integer> O = new HashSet<Integer>();
    private final Map<Integer, o> W = new HashMap<Integer, o>();
    private BlockPos y;
    private int z = -1;
    private final Map<Long, Integer> m = new HashMap<Long, Integer>();
    private final Map<Long, Double> P = new HashMap<Long, Double>();
    private final Map<Long, Integer> V = new ConcurrentHashMap<Long, Integer>();
    private final Set<Long> u = new HashSet<Long>();
    private final Map<Item, Double> ni = new HashMap<Item, Double>();
    private final Set<Long> K = ConcurrentHashMap.newKeySet();
    private volatile World Z;
    private ClientPlayerEntity d;
    private Item E;
    private String T;
    private volatile Map<Item, SpawnerKind> e = Map.of();
    private volatile LongSet nW = LongSets.EMPTY_SET;
    private volatile LongSet h = LongSets.EMPTY_SET;
    private final Map<Long, Long> S = new ConcurrentHashMap<Long, Long>();
    private final Map<Long, SpawnerKind> G = new ConcurrentHashMap<Long, SpawnerKind>();
    private final Map<Long, s> H = new HashMap<Long, s>();
    private final List<JsonElement> C = new ArrayList<JsonElement>();
    private String na;
    private boolean j = true;
    private long s;
    private long nI;
    private long o;
    private long N;
    private long t;
    private long A;
    private final Set<ItemStack> k = Collections.newSetFromMap(new IdentityHashMap());
    private final Set<ItemStack> Y = Collections.newSetFromMap(new WeakHashMap());
    private Hand n;
    private int f = -1;
    private int b = -1;
    private final Set<Long> n5 = ConcurrentHashMap.newKeySet();
    private long i;

    private static Path v() {
        return FabricLoader.getInstance().getConfigDir().resolve("blacklist-client/fake-spawner-piles.json");
    }

    void c(Inventory inventory2) {
        this.k.clear();
        this.Y.clear();
        for (int i2 = 0; i2 < inventory2.size(); ++i2) {
            ItemStack itemStack = inventory2.getStack(i2);
            if (itemStack.isEmpty()) continue;
            this.k.add(itemStack);
        }
    }

    public ItemStack observeDisplayCopy(ItemStack itemStack, ItemStack itemStack2) {
        if (!itemStack2.isEmpty() && (this.k.contains(itemStack) || this.Y.contains(itemStack))) {
            this.Y.add(itemStack2);
            if (Boolean.getBoolean("blacklist.debug")) {
                ++this.t;
            }
        }
        return itemStack2;
    }

    public void t() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.isOnThread() || minecraftClient.player == null) {
            return;
        }
        this.c(minecraftClient.player.getInventory());
        if (!minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            this.k.add(minecraftClient.player.currentScreenHandler.getCursorStack());
        }
        com.blacklist.loader.features.donut.x.R();
    }

    public void G() {
        this.M();
        if (Boolean.getBoolean("blacklist.debug")) {
            ++this.nI;
        }
    }

    public void recordRenderWork(int n2, int n3) {
        if (!Boolean.getBoolean("blacklist.debug")) {
            return;
        }
        this.o += (long)n2;
        this.N += (long)n3;
    }

    public boolean C(ItemStack itemStack) {
        if (!this.K()) {
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        return clientPlayerEntity != null && (itemStack == clientPlayerEntity.getMainHandStack() && this.J(clientPlayerEntity.getInventory().getSelectedSlot()) || itemStack == clientPlayerEntity.getOffHandStack() && this.J(40));
    }

    public void reset() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && !minecraftClient.isOnThread()) {
            throw new IllegalStateException("Fake spawner reset must run on the client thread");
        }
        this.d();
        m9.E("controller cleanup");
        com.blacklist.loader.features.donut.x.reset();
        this.k.clear();
        this.Y.clear();
        this.X = new ConcurrentHashMap<Long, MobSpawnerBlockEntity>();
        this.I.clear();
        this.nW = LongSets.EMPTY_SET;
        this.h = LongSets.EMPTY_SET;
        this.Z = null;
        this.z = -1;
        this.n = null;
        this.b = -1;
        this.p.clear();
        this.L = 0;
        this.n5.clear();
        this.O.clear();
        this.W.clear();
        this.m.clear();
        this.P.clear();
        this.V.clear();
        this.u.clear();
        this.ni.clear();
        this.K.clear();
        for (Long object2 : new ArrayList<Long>(this.a.keySet())) {
            this.v(BlockPos.fromLong(object2));
        }
        boolean bl = !this.l.isEmpty() || !this.g.isEmpty();
        this.l.clear();
        this.G.clear();
        this.H.clear();
        this.C.clear();
        this.na = null;
        this.g.clear();
        this.v.clear();
        this.R.clear();
        this.J.clear();
        this.F.clear();
        this.w.clear();
        for (long l5 : this.S.keySet()) {
            this.V(BlockPos.fromLong(l5));
        }
        this.S.clear();
        this.h = LongSets.EMPTY_SET;
        this.c.clear();
        this.a.clear();
        this.r.clear();
        this.y = null;
        this.d = null;
        this.E = null;
        if (minecraftClient != null) {
            if (minecraftClient.currentScreen instanceof mc || minecraftClient.currentScreen instanceof b) {
                minecraftClient.setScreen(null);
            }
            if (bl && minecraftClient.world != null) {
                minecraftClient.worldRenderer.reload();
            }
        }
    }

    private void c() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && !minecraftClient.isOnThread()) {
            throw new IllegalStateException("Fake spawner state must be updated on the client thread");
        }
        ClientWorld clientWorld = minecraftClient == null ? null : minecraftClient.world;
        ClientPlayerEntity clientPlayerEntity = minecraftClient == null ? null : minecraftClient.player;
        Item item2 = this.w();
        if (clientWorld != this.Z || clientPlayerEntity != this.d || !this.X().equals(this.T) || !this.K()) {
            this.reset();
            this.Z = clientWorld;
            this.d = clientPlayerEntity;
            this.E = item2;
            this.T = this.X();
            HashMap<Item, SpawnerKind> hashMap = new HashMap<Item, SpawnerKind>();
            FakeSpawner fakeSpawner = FakeSpawner.getInstance();
            if (fakeSpawner != null) {
                for (SpawnerKind spawnerKind : SpawnerKind.values()) {
                    String string = fakeSpawner.getSpawnerItemId(spawnerKind.ordinal());
                    if (string == null || string.isBlank()) continue;
                    hashMap.put(ma.t(string), spawnerKind);
                }
            }
            this.e = Map.copyOf(hashMap);
            if (clientWorld != null && clientPlayerEntity != null && this.K()) {
                this.na = this.D(minecraftClient);
                this.z();
                this.j = true;
            }
        }
    }

    private String D(MinecraftClient minecraftClient) {
        String string = minecraftClient.getCurrentServerEntry() != null ? minecraftClient.getCurrentServerEntry().address : (minecraftClient.getServer() != null ? "singleplayer:" + String.valueOf(minecraftClient.getServer().getSavePath(WorldSavePath.ROOT).toAbsolutePath().normalize()) : null);
        return string == null ? null : string + "|" + String.valueOf(minecraftClient.world.getRegistryKey().getValue()) + "|" + String.valueOf(minecraftClient.player.getUuid());
    }

    private void z() {
        if (this.na != null) {
            this.w(ma.v());
        }
    }

    private void w(Path path) {
        if (this.na == null || !Files.exists(path, new LinkOption[0])) {
            return;
        }
        try {
            JsonObject jsonObject = SpawnerFiles.readObject((Path)path);
            if (jsonObject.has("quarantined") && jsonObject.get("quarantined").isJsonObject() && jsonObject.getAsJsonObject("quarantined").has(this.na)) {
                for (Iterator iterator : jsonObject.getAsJsonObject("quarantined").getAsJsonArray(this.na)) {
                    this.C.add(iterator.deepCopy());
                }
            }
            if (!jsonObject.has(this.na)) {
                return;
            }
            int n2 = 0;
            for (JsonElement jsonElement : jsonObject.getAsJsonArray(this.na)) {
                try {
                    Object object;
                    JsonObject jsonObject2 = jsonElement.getAsJsonObject();
                    long l5 = jsonObject2.get("pos").getAsLong();
                    SpawnerKind spawnerKind = SpawnerKind.valueOf((String)jsonObject2.get("kind").getAsString());
                    int n3 = jsonObject2.get("count").getAsInt();
                    long l9 = jsonObject2.get("placedAt").getAsLong();
                    ArrayList<x> arrayList = new ArrayList<x>();
                    for (Object object2 : jsonObject2.getAsJsonArray("backing")) {
                        object = object2.getAsJsonObject();
                        arrayList.add(new x(object.get("slot").getAsInt(), object.get("item").getAsString(), object.get("amount").getAsInt(), object.get("reserved").getAsInt()));
                    }
                    HashMap hashMap = new HashMap();
                    if (jsonObject2.has("purchased")) {
                        Object object2;
                        object2 = jsonObject2.getAsJsonObject("purchased").entrySet().iterator();
                        while (object2.hasNext()) {
                            object = (Map.Entry)object2.next();
                            int n4 = ((JsonElement)object.getValue()).getAsInt();
                            if (n4 <= 0) continue;
                            hashMap.put((String)object.getKey(), n4);
                        }
                    }
                    if (n3 < 1 || n3 > 100000 || n3 > 1 && arrayList.isEmpty() || this.H.containsKey(l5)) {
                        throw new IllegalArgumentException("Invalid or conflicting saved pile");
                    }
                    this.H.put(l5, new s(l5, spawnerKind, n3, l9, arrayList, hashMap));
                }
                catch (RuntimeException runtimeException) {
                    ++n2;
                    this.C.add(jsonElement.deepCopy());
                }
            }
            if (n2 > 0) {
                BlacklistLog.warn((String)"FakeSpawner", (String)"Retaining {} unmatched pile records for recovery; no inventory was restored", (Object[])new Object[]{n2});
            }
        }
        catch (Exception exception) {
            BlacklistLog.error((String)"FakeSpawner", (String)"Pile load failed; retaining the file for recovery", (Throwable)exception);
        }
    }

    private void d() {
        if (this.na != null) {
            this.m(ma.v());
        }
    }

    private void m(Path path) {
        if (this.na == null) {
            return;
        }
        try {
            JsonObject jsonObject;
            JsonObject jsonObject2 = Files.exists(path, new LinkOption[0]) ? SpawnerFiles.readObject((Path)path) : new JsonObject();
            JsonArray jsonArray = new JsonArray();
            if (jsonObject2.has(this.na) && !jsonObject2.get(this.na).isJsonArray()) {
                throw new IOException("Unrecognized saved pile data; original file retained");
            }
            if (jsonObject2.has("quarantined") && !jsonObject2.get("quarantined").isJsonObject()) {
                throw new IOException("Unrecognized pile quarantine data; original file retained");
            }
            JsonObject jsonObject3 = jsonObject = jsonObject2.has("quarantined") ? jsonObject2.getAsJsonObject("quarantined") : new JsonObject();
            if (jsonObject.has(this.na) && !jsonObject.get(this.na).isJsonArray()) {
                throw new IOException("Unrecognized retained pile records; original file retained");
            }
            JsonArray jsonArray2 = new JsonArray();
            for (JsonElement object : this.C) {
                jsonArray2.add(object.deepCopy());
            }
            if (!jsonArray2.isEmpty()) {
                jsonObject.add(this.na, (JsonElement)jsonArray2);
                jsonObject2.add("quarantined", (JsonElement)jsonObject);
            }
            for (s s10 : this.H.values()) {
                jsonArray.add((JsonElement)s10.l());
            }
            for (Map.Entry entry : this.l.entrySet()) {
                long l5 = (Long)entry.getKey();
                if (this.H.containsKey(l5) || (Integer)entry.getValue() < 1) continue;
                Deque<y> deque = this.F.get(l5);
                if (deque == null) {
                    deque = new ArrayDeque<y>();
                }
                if ((Integer)entry.getValue() > 1 && deque.isEmpty()) continue;
                ArrayList<x> arrayList = new ArrayList<x>();
                for (y y2 : deque) {
                    ItemStack itemStack = this.w.get(y2.T);
                    if (itemStack == null || itemStack.isEmpty()) {
                        arrayList.clear();
                        break;
                    }
                    arrayList.add(new x(y2.T, Registries.ITEM.getId(y2.Y.getItem()).toString(), y2.Y.getCount(), itemStack.getCount()));
                }
                if (arrayList.isEmpty() && (Integer)entry.getValue() != 1) continue;
                HashMap hashMap = new HashMap();
                this.R.getOrDefault(l5, Map.of()).forEach((item2, n2) -> hashMap.put(Registries.ITEM.getId((Item)item2).toString(), n2));
                jsonArray.add((JsonElement)new s(l5, this.U(BlockPos.fromLong(l5)), (Integer)entry.getValue(), this.v.getOrDefault(l5, System.currentTimeMillis()), arrayList, hashMap).l());
            }
            jsonObject2.add(this.na, (JsonElement)jsonArray);
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            SpawnerFiles.write((Path)path, (String)jsonObject2.toString());
        }
        catch (Exception exception) {
            BlacklistLog.error((String)"FakeSpawner", (String)"Pile save failed; previous file retained", (Throwable)exception);
        }
    }

    public void M() {
        this.j = true;
    }

    private void P(MinecraftClient minecraftClient) {
        if (!this.j || this.H.isEmpty()) {
            return;
        }
        this.j = false;
        boolean bl = false;
        for (s s10 : new ArrayList<s>(this.H.values())) {
            int n3;
            HashMap hashMap;
            BlockState blockState;
            BlockPos blockPos = BlockPos.fromLong(s10.l);
            if (!minecraftClient.world.isChunkLoaded(blockPos)) continue;
            WorldChunk worldChunk = minecraftClient.world.getWorldChunk(blockPos);
            int n4 = worldChunk.getSectionIndex(blockPos.getY());
            BlockState blockState2 = blockState = n4 < 0 || n4 >= worldChunk.getSectionArray().length ? Blocks.field_10124.getDefaultState() : worldChunk.getSection(n4).getBlockState(blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF);
            if (this.s(blockState.getBlock().asItem()) != s10.b) continue;
            HashMap<Integer, ItemStack> hashMap2 = new HashMap<Integer, ItemStack>();
            for (x x3 : s10.H) {
                if ((x3.l < 0 || x3.l >= 36) && x3.l != 40 || x3.j < 1 || x3.s < 1 || x3.j > x3.s + 1 || x3.s > 64 || hashMap2.containsKey(x3.l) || this.J(x3.l) || ((ItemStack)((Object)(hashMap = minecraftClient.player.getInventory().getStack(x3.l)))).isEmpty() || ((ItemStack)((Object)hashMap)).getCount() != x3.s || !Registries.ITEM.getId(((ItemStack)((Object)hashMap)).getItem()).toString().equals(x3.L)) break;
                hashMap2.put(x3.l, ((ItemStack)((Object)hashMap)).copy());
            }
            if (hashMap2.size() != s10.H.size() || (n3 = s10.H.stream().mapToInt(x2 -> Math.min(x2.j, x2.s)).sum()) != s10.j - 1 && n3 != s10.j) continue;
            ArrayDeque<y> arrayDeque = new ArrayDeque<y>();
            com.blacklist.loader.features.donut.x.s();
            for (x x4 : s10.H) {
                ItemStack itemStack = (ItemStack)hashMap2.get(x4.l);
                this.w.put(x4.l, itemStack);
                arrayDeque.addLast(new y(x4.l, itemStack.copyWithCount(Math.min(x4.j, x4.s))));
            }
            this.F.put(s10.l, arrayDeque);
            this.l.put(s10.l, s10.j);
            this.G.put(s10.l, s10.b);
            this.v.put(s10.l, s10.t);
            hashMap = new HashMap();
            s10.m.forEach((string, n2) -> {
                Identifier identifier = Identifier.tryParse(string);
                if (identifier != null && Registries.ITEM.get(identifier) != Items.AIR) {
                    hashMap.put(Registries.ITEM.get(identifier), n2);
                }
            });
            if (!hashMap.isEmpty()) {
                this.R.put(s10.l, hashMap);
            }
            this.H.remove(s10.l);
            this.a(s10.l);
            this.R(minecraftClient.world, blockPos);
            this.V(blockPos);
            com.blacklist.loader.features.donut.x.s();
            bl = true;
        }
        if (bl) {
            this.d();
        }
    }

    private ma() {
    }

    public static ma Q() {
        return U;
    }

    public boolean K() {
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        return fakeSpawner != null && fakeSpawner.isEnabled() && fakeSpawner.isRuntimeActive();
    }

    public boolean F(ItemStack itemStack) {
        return this.K() && this.A(itemStack);
    }

    public boolean A(ItemStack itemStack) {
        return this.Y(itemStack) && (this.k.contains(itemStack) || this.Y.contains(itemStack) || RealItemProtection.isPreview((ItemStack)itemStack));
    }

    private boolean Y(ItemStack itemStack) {
        return itemStack != null && !itemStack.isEmpty() && !lu.r(itemStack) && this.s(itemStack.getItem()) != null;
    }

    private String X() {
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        return fakeSpawner.getSpawnerItemId(0) + "|" + fakeSpawner.getSpawnerItemId(1) + "|" + fakeSpawner.getSpawnerItemId(2);
    }

    public SpawnerKind s(Item item2) {
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        for (SpawnerKind spawnerKind : SpawnerKind.values()) {
            String string = fakeSpawner.getSpawnerItemId(spawnerKind.ordinal());
            if (string == null || string.isBlank() || item2 != ma.t(string)) continue;
            return spawnerKind;
        }
        return null;
    }

    public SpawnerKind U(BlockPos blockPos) {
        return blockPos == null ? SpawnerKind.SKELETON : this.G.getOrDefault(blockPos.asLong(), SpawnerKind.SKELETON);
    }

    private Item i(long l5) {
        return ma.t(FakeSpawner.getInstance().getSpawnerItemId(this.U(BlockPos.fromLong(l5)).ordinal()));
    }

    public Item w() {
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        return ma.t(fakeSpawner == null ? null : fakeSpawner.getSpawnerControllerItemId());
    }

    public static Item t(String string) {
        return FakeSpawner.resolveBaseItem((String)string);
    }

    private Block Z() {
        Block block2;
        Item item2 = this.w();
        if (item2 instanceof BlockItem) {
            BlockItem blockItem = (BlockItem)item2;
            block2 = blockItem.getBlock();
        } else {
            block2 = Blocks.field_10445;
        }
        return block2;
    }

    public boolean V(BlockState blockState) {
        if (this.K() && blockState != null) {
            return this.s(blockState.getBlock().asItem()) != null || blockState.isOf(Blocks.field_10260);
        }
        return false;
    }

    public void protectRealPlacement(BlockPos blockPos) {
        this.c();
        this.K.add(blockPos.asLong());
        this.l.remove(blockPos.asLong());
        this.a(blockPos.asLong());
        this.V(blockPos);
    }

    public BlockState U(BlockPos blockPos, BlockState blockState) {
        return blockPos == null ? blockState : this.b(blockPos.asLong(), blockState);
    }

    public BlockState b(long l5, BlockState blockState) {
        if (!this.nW.contains(l5) || !this.Y() || blockState == null || this.n5.contains(l5)) {
            return blockState;
        }
        if (this.V.containsKey(l5)) {
            return Blocks.field_10124.getDefaultState();
        }
        if (this.K.contains(l5)) {
            return blockState;
        }
        if (this.g.contains(l5) && (blockState.isOf(Blocks.field_10260) || this.e.containsKey(blockState.getBlock().asItem()))) {
            return Blocks.field_10124.getDefaultState();
        }
        int n2 = this.l.getOrDefault(l5, 0);
        if (n2 <= 0) {
            return blockState;
        }
        return blockState.isAir() || blockState.isOf(Blocks.field_10260) || this.e.containsKey(blockState.getBlock().asItem()) ? Blocks.field_10260.getDefaultState() : blockState;
    }

    public boolean Y() {
        return (!this.l.isEmpty() || !this.g.isEmpty() || !this.V.isEmpty()) && this.K() && this.Z == MinecraftClient.getInstance().world;
    }

    private void V() {
        long l5;
        LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
        LongOpenHashSet longOpenHashSet2 = this.l.keySet().iterator();
        while (longOpenHashSet2.hasNext()) {
            l5 = longOpenHashSet2.next();
            longOpenHashSet.add(l5);
        }
        longOpenHashSet2 = this.g.iterator();
        while (longOpenHashSet2.hasNext()) {
            l5 = longOpenHashSet2.next();
            longOpenHashSet.add(l5);
        }
        longOpenHashSet2 = this.V.keySet().iterator();
        while (longOpenHashSet2.hasNext()) {
            l5 = longOpenHashSet2.next();
            longOpenHashSet.add(l5);
        }
        this.nW = LongSets.unmodifiable((LongSet)longOpenHashSet);
        longOpenHashSet2 = new LongOpenHashSet();
        for (long l9 : this.S.keySet()) {
            longOpenHashSet2.add(l9);
        }
        this.h = LongSets.unmodifiable((LongSet)longOpenHashSet2);
    }

    public void trackWorldState(BlockPos blockPos, BlockState blockState) {
        this.c();
        if (blockPos != null) {
            long l5 = blockPos.asLong();
            if (this.O(l5)) {
                this.L = 0;
                this.V(blockPos);
                BlacklistLog.debug((String)"FakeSpawner", (String)"Final break {} at {}; server state={}", (Object[])new Object[]{blockState != null && blockState.isAir() ? "confirmed" : "corrected", blockPos, blockState});
            }
            if (this.K.contains(l5)) {
                if (blockState != null && !blockState.isAir()) {
                    return;
                }
                com.blacklist.loader.features.donut.a.H(blockPos);
                this.K.remove(l5);
            }
            if (this.g.contains(l5)) {
                if (blockState != null && this.V(blockState)) {
                    this.L = 0;
                }
                this.c.put(l5, new k(blockPos.toImmutable(), System.currentTimeMillis() + 10000L));
                this.g.remove(l5);
                this.V(blockPos);
            }
            int n2 = this.l.getOrDefault(l5, 0);
            if (blockState != null && !blockState.isAir()) {
                if (this.K()) {
                    if (this.V(blockState)) {
                        if (n2 <= 0 && !this.J.containsKey(l5)) {
                            return;
                        }
                        SpawnerKind spawnerKind = this.s(blockState.getBlock().asItem());
                        if (spawnerKind != null && this.G.put(l5, spawnerKind) != spawnerKind) {
                            this.a(l5);
                        }
                        this.v.putIfAbsent(l5, System.currentTimeMillis());
                        g g10 = this.J.remove(l5);
                        int n3 = g10 == null ? this.l.getOrDefault(l5, 1) : Math.max(1, g10.P);
                        this.l.put(l5, Math.max(1, n3));
                        this.o("track:" + l5, 1500L, "trackWorldState fake pos={} state={} resolvedCount={} pending={}", blockPos, blockState.getBlock(), n3, g10 != null);
                        if (g10 != null && g10.J != null) {
                            this.P(l5, g10.J, true);
                        }
                        if (g10 != null) {
                            this.d();
                        }
                        this.R(MinecraftClient.getInstance() == null ? null : MinecraftClient.getInstance().world, blockPos);
                        if (n2 <= 0) {
                            this.V(blockPos);
                        }
                    } else {
                        this.trackWorldState(blockPos, null);
                    }
                }
            } else {
                if (n2 > 0) {
                    this.e("trackWorldState removed pos={} previousCount={} state={}", blockPos, n2, blockState);
                }
                if (n2 > 0 && !this.isPlacementPending(blockPos)) {
                    this.O(blockPos);
                } else if (this.isPlacementPending(blockPos)) {
                    this.f(l5, Integer.MAX_VALUE);
                    com.blacklist.loader.features.donut.x.R();
                    this.e("Placement rejected at {}; reservations released without inventory replay", blockPos);
                }
                this.v.remove(l5);
                this.R.remove(l5);
                this.l.remove(l5);
                this.J.remove(l5);
                this.F.remove(l5);
                this.a(l5);
                if (n2 > 0) {
                    this.V(blockPos);
                }
                this.a.remove(l5);
                this.r.remove(l5);
                this.P.remove(l5);
                this.v(blockPos);
                if (blockPos.equals(this.y)) {
                    this.y = null;
                }
            }
        }
    }

    public void preparePlacement(BlockPos blockPos, ItemStack itemStack, int n2, boolean bl) {
        this.c();
        if (this.K() && blockPos != null && this.A(itemStack)) {
            s s10 = this.H.remove(blockPos.asLong());
            if (s10 != null) {
                this.C.add((JsonElement)s10.l());
                this.e("New placement at {} archives a superseded saved pile for recovery", blockPos);
            }
            this.G.put(blockPos.asLong(), this.s(itemStack.getItem()));
            ItemStack itemStack2 = bl ? itemStack.copy() : ItemStack.EMPTY;
            int n3 = bl ? itemStack.getCount() : 1;
            this.J.put(blockPos.asLong(), new g(n3, new y(n2, itemStack2), System.currentTimeMillis()));
        }
    }

    public void predictPlacement(BlockPos blockPos, BlockState blockState) {
        this.c();
        g g10 = this.J.get(blockPos.asLong());
        if (g10 == null || !this.V(blockState)) {
            return;
        }
        this.g.remove(blockPos.asLong());
        this.l.put(blockPos.asLong(), g10.P);
        this.v.putIfAbsent(blockPos.asLong(), g10.C);
        this.R(this.Z, blockPos);
        this.V(blockPos);
    }

    public void finishPredictedPlacements() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.K() || minecraftClient.player == null) {
            return;
        }
        for (Map.Entry<Long, g> entry : new ArrayList<Map.Entry<Long, g>>(this.J.entrySet())) {
            if (!this.l.containsKey(entry.getKey())) continue;
            g g10 = entry.getValue();
            if (g10.J != null && !g10.J.Y.isEmpty()) {
                this.P(entry.getKey(), g10.J, true);
            }
            this.l.put(entry.getKey(), g10.P);
        }
    }

    public void F() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.isOnThread() || minecraftClient.player == null || !this.K() || minecraftClient.world != this.Z || minecraftClient.player != this.d || m9.a()) {
            return;
        }
        this.n(minecraftClient.player.getInventory());
        this.W.entrySet().removeIf(entry -> {
            ItemStack itemStack = minecraftClient.player.getInventory().getStack((Integer)entry.getKey());
            o o2 = (o)entry.getValue();
            return minecraftClient.player.age >= o2.m || !itemStack.isEmpty() && !itemStack.isOf(o2.L.getItem()) || itemStack.isOf(o2.L.getItem()) && itemStack.getCount() >= o2.v;
        });
        for (Map.Entry<Integer, ItemStack> entry2 : this.w.entrySet()) {
            ItemStack itemStack;
            if (this.J.values().stream().anyMatch(g10 -> g10.J != null && g10.J.T == (Integer)entry2.getKey()) || !(itemStack = minecraftClient.player.getInventory().getStack(entry2.getKey())).isOf(entry2.getValue().getItem()) || itemStack.getCount() <= entry2.getValue().getCount() || !this.J(entry2.getKey(), itemStack.getCount() - entry2.getValue().getCount())) continue;
            break;
        }
    }

    void n(Inventory inventory2) {
        Iterator<Map.Entry<Integer, ItemStack>> iterator = this.w.entrySet().iterator();
        while (iterator.hasNext()) {
            ItemStack itemStack;
            Map.Entry<Integer, ItemStack> entry = iterator.next();
            int n2 = entry.getKey();
            ItemStack itemStack2 = inventory2.getStack(n2);
            if (itemStack2.isOf((itemStack = entry.getValue()).getItem()) && itemStack2.getCount() >= itemStack.getCount()) {
                this.L(n2, itemStack2);
                continue;
            }
            int n4 = itemStack2.isOf(itemStack.getItem()) ? itemStack2.getCount() : 0;
            int n5 = itemStack.getCount() - n4;
            if (n4 == 0) {
                iterator.remove();
            } else {
                entry.setValue(itemStack2.copyWithCount(n4));
            }
            for (Map.Entry<Long, Deque<y>> entry2 : this.F.entrySet()) {
                ArrayDeque<y> arrayDeque = new ArrayDeque<y>();
                for (y y2 : entry2.getValue()) {
                    int n6 = y2.T == n2 ? Math.min(n5, y2.Y.getCount()) : 0;
                    n5 -= n6;
                    if (n6 > 0) {
                        this.l.computeIfPresent(entry2.getKey(), (l5, n3) -> Math.max(1, n3 - n6));
                    }
                    if (y2.Y.getCount() <= n6) continue;
                    arrayDeque.addLast(new y(y2.T, y2.Y.copyWithCount(y2.Y.getCount() - n6)));
                }
                entry2.getValue().clear();
                entry2.getValue().addAll(arrayDeque);
            }
            BlacklistLog.debug((String)"FakeSpawner", (String)"Reservation corrected physical={} item={} old={} available={}; real inventory retained", (Object[])new Object[]{n2, Registries.ITEM.getId(itemStack.getItem()), itemStack.getCount(), n4});
            com.blacklist.loader.features.donut.x.R();
        }
    }

    private boolean J(int n2, int n3) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n4 = this.s();
        if (n4 < 0 || minecraftClient.player == null) {
            return false;
        }
        return m9.N("separate reservation surplus", m9.p(n2, n4, n3, minecraftClient.player.getInventory().getStack(n2).getCount()), com.blacklist.loader.features.donut.x::R, com.blacklist.loader.features.donut.x::R);
    }

    public boolean isPlacementPending(BlockPos blockPos) {
        return blockPos != null && this.J.containsKey(blockPos.asLong());
    }

    public boolean isMinedSpawner(BlockPos blockPos) {
        return this.K() && this.Z == MinecraftClient.getInstance().world && blockPos != null && this.g.contains(blockPos.asLong());
    }

    public void noteSinglePlacement(Hand hand) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return;
        }
        this.n = hand;
        this.f = clientPlayerEntity.getInventory().getSelectedSlot();
        this.b = clientPlayerEntity.age + 4;
    }

    public boolean J(Hand hand) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        return this.K() && clientPlayerEntity == this.d && hand == this.n && clientPlayerEntity.age <= this.b && clientPlayerEntity.getInventory().getSelectedSlot() == this.f && this.A(clientPlayerEntity.getStackInHand(hand));
    }

    public void showStackingPreview(BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.K() || minecraftClient.world == null || !minecraftClient.world.getBlockState(blockPos).isAir()) {
            return;
        }
        if (this.S.put(blockPos.asLong(), minecraftClient.world.getTime() + 10L) == null) {
            this.V(blockPos);
        }
    }

    public BlockState r(BlockPos blockPos, BlockState blockState) {
        return this.O(blockPos.asLong(), blockState);
    }

    public BlockState O(long l5, BlockState blockState) {
        return this.h.contains(l5) && blockState.isAir() && this.K() && this.Z == MinecraftClient.getInstance().world ? Blocks.field_10260.getDefaultState() : blockState;
    }

    public boolean h(BlockPos blockPos, ItemStack itemStack, int n2, boolean bl) {
        int n3;
        this.c();
        if (!this.K() || blockPos == null || this.isPlacementPending(blockPos) || this.b(blockPos) <= 0 || !this.A(itemStack) || this.s(itemStack.getItem()) != this.U(blockPos) || this.J(n2) || m9.a()) {
            return false;
        }
        long l5 = blockPos.asLong();
        int n4 = n3 = bl ? itemStack.getCount() : 1;
        if (n3 < itemStack.getCount()) {
            int n5 = this.s();
            if (n5 < 0) {
                return false;
            }
            Item item2 = itemStack.getItem();
            return m9.N("single pile addition", m9.p(n2, n5, n3, itemStack.getCount()), () -> {
                MinecraftClient minecraftClient = MinecraftClient.getInstance();
                ItemStack itemStack = minecraftClient.player.getInventory().getStack(n5);
                if (this.l.containsKey(l5) && itemStack.isOf(item2) && itemStack.getCount() == n3) {
                    this.K(l5, n5, itemStack, n3);
                }
            }, com.blacklist.loader.features.donut.x::R);
        }
        return this.K(l5, n2, itemStack, n3);
    }

    private boolean K(long l5, int n2, ItemStack itemStack, int n3) {
        if (!this.P(l5, new y(n2, itemStack.copy()), false)) {
            return false;
        }
        int n4 = (int)Math.min(Integer.MAX_VALUE, (long)this.l.getOrDefault(l5, 1).intValue() + (long)n3);
        this.l.put(l5, n4);
        this.v.putIfAbsent(l5, System.currentTimeMillis());
        this.a(MinecraftClient.getInstance().world, BlockPos.fromLong(l5));
        this.v("You just added another spawner! There are now " + n4 + " spawners in the stack.");
        this.d();
        return true;
    }

    public boolean L() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null || !clientPlayerEntity.getMainHandStack().isIn(ItemTags.field_42614)) {
            return false;
        }
        ItemEnchantmentsComponent itemEnchantmentsComponent = clientPlayerEntity.getMainHandStack().get(DataComponentTypes.field_49633);
        RegistryEntry$Reference reference = clientPlayerEntity.getEntityWorld().getRegistryManager().get(RegistryKeys.field_41265).getOrThrow(Enchantments.field_9099);
        return itemEnchantmentsComponent != null && itemEnchantmentsComponent.getLevel(reference) > 0;
    }

    public boolean J(BlockPos blockPos, Direction direction) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.u(blockPos)) {
            return false;
        }
        long l9 = blockPos.asLong();
        if (this.V.containsKey(l9)) {
            return true;
        }
        if (this.L()) {
            this.m.remove(l9);
            this.P.remove(l9);
            this.u.remove(l9);
            return false;
        }
        if (this.u.contains(l9)) {
            return true;
        }
        int n2 = minecraftClient.player.age;
        long l10 = blockPos.asLong();
        if (this.p.getOrDefault(l10, -1) == n2) {
            return true;
        }
        this.p.put(l10, n2);
        this.m.computeIfAbsent(l9, l5 -> n2);
        double d2 = minecraftClient.player.getAbilities().creativeMode ? 1.0 : (double)Blocks.field_10260.getDefaultState().calcBlockBreakingDelta(minecraftClient.player, minecraftClient.world, blockPos);
        double d3 = Math.min(1.0, this.P.getOrDefault(l9, 0.0) + d2);
        this.P.put(l9, d3);
        this.u(minecraftClient, blockPos, direction, d3);
        if (d3 >= 1.0) {
            this.m.remove(l9);
            this.P.remove(l9);
            this.u.add(l9);
            this.V.put(l9, n2 + 4);
            this.v(blockPos);
            this.n(blockPos, direction);
            this.S(blockPos, true);
            this.V(blockPos);
        }
        return true;
    }

    private void e() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        for (Map.Entry<Long, Integer> entry : new ArrayList<Map.Entry<Long, Integer>>(this.V.entrySet())) {
            if (minecraftClient.player.age < entry.getValue()) continue;
            this.V.remove(entry.getKey());
            this.V(BlockPos.fromLong(entry.getKey()));
            this.v("You cannot break spawners without a silk touch!");
        }
        if (!minecraftClient.options.attackKey.isPressed()) {
            Iterator<Object> iterator = this.m.keySet().iterator();
            while (iterator.hasNext()) {
                long l9 = (Long)iterator.next();
                this.v(BlockPos.fromLong(l9));
            }
            this.m.clear();
            this.P.clear();
            this.u.clear();
        } else {
            this.m.keySet().removeIf(l5 -> {
                BlockHitResult blockHitResult;
                boolean bl;
                HitResult hitResult = minecraftClient.crosshairTarget;
                boolean bl2 = bl = !(hitResult instanceof BlockHitResult) || (blockHitResult = (BlockHitResult)hitResult).getBlockPos().asLong() != l5.longValue();
                if (bl) {
                    this.v(BlockPos.fromLong(l5));
                }
                return bl;
            });
        }
    }

    public boolean B(BlockPos blockPos) {
        if (this.J(blockPos, null)) {
            return true;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.K() || minecraftClient == null || minecraftClient.world == null || minecraftClient.player == null || blockPos == null) {
            return false;
        }
        if (this.V(minecraftClient.world.getBlockState(blockPos)) && this.b(blockPos) > this.A()) {
            long l5 = blockPos.asLong();
            this.a.putIfAbsent(l5, Float.valueOf(0.0f));
            this.u(minecraftClient, blockPos, null, 0.0);
            return true;
        }
        return false;
    }

    public boolean k(BlockPos blockPos, Direction direction) {
        if (this.J(blockPos, direction)) {
            return true;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.K() && minecraftClient != null && minecraftClient.world != null && minecraftClient.player != null && blockPos != null) {
            if (this.u(blockPos) && minecraftClient.player.age < this.L) {
                return true;
            }
            if (this.V(minecraftClient.world.getBlockState(blockPos)) && this.b(blockPos) > this.A()) {
                long l5 = blockPos.asLong();
                int n2 = minecraftClient.player.age;
                if (this.p.getOrDefault(l5, -1) == n2) {
                    return true;
                }
                this.p.put(l5, n2);
                float f2 = minecraftClient.player.getAbilities().creativeMode ? 1.0f : Blocks.field_10260.getDefaultState().calcBlockBreakingDelta(minecraftClient.player, minecraftClient.world, blockPos);
                float f3 = Math.min(1.0f, this.a.getOrDefault(l5, Float.valueOf(0.0f)).floatValue() + f2);
                this.a.put(l5, Float.valueOf(f3));
                this.u(minecraftClient, blockPos, direction, f3);
                if (f3 >= 1.0f) {
                    if (this.U(blockPos, this.A())) {
                        this.L = n2 + 5;
                        this.S(blockPos, true);
                    }
                    this.a.remove(l5);
                    this.r.remove(l5);
                    this.v(blockPos);
                }
                return true;
            }
            if (blockPos != null) {
                this.a.remove(blockPos.asLong());
                this.r.remove(blockPos.asLong());
                this.v(blockPos);
            }
            return false;
        }
        if (blockPos != null) {
            this.a.remove(blockPos.asLong());
            this.r.remove(blockPos.asLong());
            this.v(blockPos);
        }
        return false;
    }

    public void O(BlockPos blockPos) {
        if (blockPos != null && this.K.contains(blockPos.asLong())) {
            com.blacklist.loader.features.donut.a.H(blockPos);
        }
        if (blockPos != null && this.g.contains(blockPos.asLong())) {
            this.c.put(blockPos.asLong(), new k(blockPos.toImmutable(), System.currentTimeMillis() + 10000L));
        }
        if (blockPos != null && this.b(blockPos) > 0) {
            this.c.put(blockPos.asLong(), new k(blockPos.toImmutable(), System.currentTimeMillis() + 10000L));
            int n2 = this.l.getOrDefault(blockPos.asLong(), 0);
            y y2 = this.f(blockPos.asLong(), n2);
            this.M(blockPos.asLong(), n2);
            this.A(new ItemStack(this.i(blockPos.asLong()), 1), 1);
            com.blacklist.loader.features.donut.x.R();
            this.a.remove(blockPos.asLong());
            this.r.remove(blockPos.asLong());
            this.v(blockPos);
        }
    }

    private int A() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.player != null && (minecraftClient.player.isSneaking() || minecraftClient.options.sneakKey.isPressed()) ? 64 : 1;
    }

    public boolean D(BlockPos blockPos) {
        return this.U(blockPos, 64);
    }

    private boolean U(BlockPos blockPos, int n2) {
        if (this.isPlacementPending(blockPos)) {
            return false;
        }
        if (this.u(blockPos)) {
            long l5 = blockPos.asLong();
            int n3 = this.l.getOrDefault(l5, 0);
            if (n3 <= 0) {
                return false;
            }
            int n4 = Math.min(n2, n3);
            Deque<y> deque = this.F.get(l5);
            if (deque != null && !deque.isEmpty()) {
                ItemStack itemStack = MinecraftClient.getInstance().player.getInventory().getStack(deque.getLast().T);
                int n5 = 0;
                for (y y2 : deque.reversed()) {
                    if (!ItemStack.areItemsAndComponentsEqual(itemStack, MinecraftClient.getInstance().player.getInventory().getStack(y2.T))) break;
                    n5 += y2.Y.getCount();
                }
                if (n5 < n4 && n5 < n3 - 1) {
                    n4 = n5;
                }
            }
            if (!this.l(l5, n4)) {
                return false;
            }
            this.M(l5, n4);
            return true;
        }
        return false;
    }

    private void M(long l5, int n2) {
        int n3 = Math.max(0, this.l.getOrDefault(l5, 0) - n2);
        BlockPos blockPos = BlockPos.fromLong(l5);
        if (n3 > 0) {
            this.l.put(l5, n3);
            this.v.put(l5, System.currentTimeMillis());
        } else {
            this.g.add(l5);
            this.l.remove(l5);
            this.J.remove(l5);
            this.v.remove(l5);
            this.R.remove(l5);
            this.F.remove(l5);
            this.a(l5);
            this.V(blockPos);
            if (blockPos.equals(this.y)) {
                this.y = null;
            }
        }
        this.c.put(l5, new k(blockPos.toImmutable(), System.currentTimeMillis() + 10000L));
        this.d();
    }

    public boolean u(BlockPos blockPos) {
        if (blockPos == null) {
            return false;
        }
        long l5 = blockPos.asLong();
        return this.l.getOrDefault(l5, 0) > 0 && !this.n5.contains(l5) && this.Z == MinecraftClient.getInstance().world && this.K();
    }

    public n c(BlockPos blockPos, SoundEvent soundEvent, float f2, float f3) {
        if (blockPos == null || soundEvent == null || !this.u(blockPos)) {
            return null;
        }
        BlockState blockState = ((BlockItem)this.i(blockPos.asLong())).getBlock().getDefaultState();
        if (blockState == null) {
            return null;
        }
        BlockSoundGroup blockSoundGroup = blockState.getSoundGroup();
        BlockSoundGroup blockSoundGroup2 = Blocks.field_10260.getDefaultState().getSoundGroup();
        if (ma.q(soundEvent, blockSoundGroup.getPlaceSound())) {
            return new n(blockSoundGroup2.getPlaceSound(), (blockSoundGroup2.getVolume() + 1.0f) / 2.0f, blockSoundGroup2.getPitch() * 0.8f);
        }
        if (ma.q(soundEvent, blockSoundGroup.getBreakSound())) {
            return new n(blockSoundGroup2.getBreakSound(), (blockSoundGroup2.getVolume() + 1.0f) / 2.0f, blockSoundGroup2.getPitch() * 0.8f);
        }
        if (ma.q(soundEvent, blockSoundGroup.getHitSound())) {
            return new n(blockSoundGroup2.getHitSound(), (blockSoundGroup2.getVolume() + 1.0f) / 8.0f, blockSoundGroup2.getPitch() * 0.5f);
        }
        return null;
    }

    private static boolean q(SoundEvent soundEvent, SoundEvent soundEvent2) {
        return soundEvent == soundEvent2 || soundEvent.id().equals(soundEvent2.id());
    }

    private void a(World world, BlockPos blockPos) {
        if (world == null || blockPos == null || !this.u(blockPos)) {
            return;
        }
        BlockSoundGroup blockSoundGroup = Blocks.field_10260.getDefaultState().getSoundGroup();
        world.playSoundClient((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, blockSoundGroup.getPlaceSound(), SoundCategory.field_15245, (blockSoundGroup.getVolume() + 1.0f) / 2.0f, blockSoundGroup.getPitch() * 0.8f, false);
    }

    private void S(BlockPos blockPos, boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.world == null || blockPos == null || !this.u(blockPos)) {
            return;
        }
        BlockSoundGroup blockSoundGroup = Blocks.field_10260.getDefaultState().getSoundGroup();
        minecraftClient.world.playSoundClient((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, bl ? blockSoundGroup.getBreakSound() : blockSoundGroup.getHitSound(), SoundCategory.field_15245, (blockSoundGroup.getVolume() + 1.0f) / (bl ? 2.0f : 8.0f), blockSoundGroup.getPitch() * (bl ? 0.8f : 0.5f), false);
    }

    public BlockState I(BlockPos blockPos, BlockState blockState) {
        return this.U(blockPos, blockState);
    }

    public MobSpawnerBlockEntity R(World world, BlockPos blockPos) {
        Map<Long, MobSpawnerBlockEntity> map = this.X;
        if (world == null || world != this.Z || !this.u(blockPos) || this.V.containsKey(blockPos.asLong())) {
            return null;
        }
        long l9 = blockPos.asLong();
        MobSpawnerBlockEntity mobSpawnerBlockEntity = map.get(l9);
        if (mobSpawnerBlockEntity == null && MinecraftClient.getInstance().isOnThread()) {
            mobSpawnerBlockEntity = new MobSpawnerBlockEntity(blockPos.toImmutable(), Blocks.field_10260.getDefaultState());
            mobSpawnerBlockEntity.setEntityType(this.U((BlockPos)blockPos).entity, world.getRandom());
            mobSpawnerBlockEntity.setWorld(world);
            mobSpawnerBlockEntity.getLogic().getRenderedEntity(world, blockPos);
            map.put(l9, mobSpawnerBlockEntity);
            ((List)this.I.computeIfAbsent(ChunkPos.toLong(blockPos.getX() >> 4, blockPos.getZ() >> 4), l5 -> new ArrayList())).add(mobSpawnerBlockEntity);
        }
        return map == this.X && world == this.Z && this.u(blockPos) ? mobSpawnerBlockEntity : null;
    }

    private void V(BlockPos blockPos) {
        this.V();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.world != null && minecraftClient.world == this.Z) {
            ++this.s;
            minecraftClient.worldRenderer.scheduleBlockRenders(blockPos.getX() - 1, blockPos.getY() - 1, blockPos.getZ() - 1, blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1);
        }
    }

    public Collection<MobSpawnerBlockEntity> z(World world) {
        return world == this.Z && this.K() ? this.X.values() : List.of();
    }

    private void a(long l5) {
        MobSpawnerBlockEntity mobSpawnerBlockEntity = this.X.remove(l5);
        if (mobSpawnerBlockEntity == null) {
            return;
        }
        BlockPos blockPos = mobSpawnerBlockEntity.getPos();
        long l9 = ChunkPos.toLong(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        List list = (List)this.I.get(l9);
        if (list != null) {
            list.remove(mobSpawnerBlockEntity);
            if (list.isEmpty()) {
                this.I.remove(l9);
            }
        }
    }

    public Collection<MobSpawnerBlockEntity> k(World world, Vec3d vec3d, int n2) {
        if (world != this.Z || !this.K() || this.I.isEmpty()) {
            return List.of();
        }
        ArrayList arrayList = null;
        int n3 = MathHelper.floor(vec3d.x - (double)n2) >> 4;
        int n4 = MathHelper.floor(vec3d.x + (double)n2) >> 4;
        int n5 = MathHelper.floor(vec3d.z - (double)n2) >> 4;
        int n6 = MathHelper.floor(vec3d.z + (double)n2) >> 4;
        for (int i2 = n3; i2 <= n4; ++i2) {
            for (int i3 = n5; i3 <= n6; ++i3) {
                List list = (List)this.I.get(ChunkPos.toLong(i2, i3));
                if (list == null) continue;
                if (arrayList == null) {
                    arrayList = new ArrayList();
                }
                arrayList.addAll(list);
            }
        }
        return arrayList == null ? List.of() : arrayList;
    }

    public boolean V(BlockEntity blockEntity) {
        if (blockEntity instanceof MobSpawnerBlockEntity) {
            MobSpawnerBlockEntity mobSpawnerBlockEntity = (MobSpawnerBlockEntity)blockEntity;
            BlockPos blockPos = mobSpawnerBlockEntity.getPos();
            if (blockPos == null) {
                return false;
            }
            MobSpawnerBlockEntity mobSpawnerBlockEntity2 = this.X.get(blockPos.asLong());
            return mobSpawnerBlockEntity2 == blockEntity;
        }
        return false;
    }

    public void C(String string, BlockPos blockPos, BlockEntity blockEntity) {
        if (!Boolean.getBoolean("blacklist.debug")) {
            return;
        }
        if (blockPos != null) {
            this.o("request:" + string + ":" + blockPos.asLong(), 1500L, "{} requested fake block entity pos={} result={} count={}", string, blockPos, blockEntity != null ? blockEntity.getClass().getSimpleName() : "null", this.b(blockPos));
        }
    }

    public void Y(String string, BlockPos blockPos, String string2) {
        if (!Boolean.getBoolean("blacklist.debug")) {
            return;
        }
        if (blockPos == null) {
            this.o("render:" + string, 1500L, "renderer {} {}", string, string2);
        } else {
            this.o("render:" + string + ":" + blockPos.asLong(), 1500L, "renderer {} pos={} count={} {}", string, blockPos, this.b(blockPos), string2);
        }
    }

    public void Y(WorldChunk worldChunk, Collection<BlockPos> collection) {
        this.c();
        this.M();
        if (this.K() && worldChunk != null) {
            int n2 = worldChunk.getPos().x;
            int n3 = worldChunk.getPos().z;
            int n4 = n2 << 4;
            int n5 = n3 << 4;
            int n6 = n4 + 15;
            int n7 = n5 + 15;
            BlockPos$Mutable mutable = new BlockPos$Mutable();
            HashSet<Long> hashSet = new HashSet<Long>(this.l.keySet());
            hashSet.addAll(this.g);
            for (Long comparable : hashSet) {
                BlockPos blockPos = BlockPos.fromLong(comparable);
                int n8 = blockPos.getX();
                int n9 = blockPos.getZ();
                if (n8 < n4 || n8 > n6 || n9 < n5 || n9 > n7) continue;
                mutable.set(n8, blockPos.getY(), n9);
                if (worldChunk.getWorld().isOutOfHeightLimit(mutable)) continue;
                this.trackWorldState(mutable, worldChunk.getSection(worldChunk.getSectionIndex(mutable.getY())).getBlockState(mutable.getX() & 0xF, mutable.getY() & 0xF, mutable.getZ() & 0xF));
            }
            if (collection != null) {
                for (BlockPos blockPos2 : new ArrayList<BlockPos>(collection)) {
                    if (blockPos2 == null) continue;
                    this.trackWorldState(blockPos2, worldChunk.getBlockState(blockPos2));
                }
            }
        }
    }

    public void l() {
        long l5 = Boolean.getBoolean("blacklist.debug") ? System.nanoTime() : 0L;
        this.c();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.world == null || minecraftClient.player == null || !this.K()) {
            this.reset();
            return;
        }
        this.P(minecraftClient);
        this.t();
        for (Map.Entry<Long, Long> object2 : this.S.entrySet()) {
            if (minecraftClient.world.getTime() < object2.getValue()) continue;
            this.S.remove(object2.getKey());
            this.V(BlockPos.fromLong(object2.getKey()));
        }
        this.e();
        if (!(this.c.isEmpty() && this.a.isEmpty() && this.g.isEmpty())) {
            for (Entity entity2 : minecraftClient.world.getEntities()) {
                if (!(entity2 instanceof ItemEntity)) continue;
                Iterator<Object> iterator = (ItemEntity)entity2;
                this.C((ItemEntity)((Object)iterator));
            }
        }
        this.x();
        this.c.entrySet().removeIf(entry -> ((k)entry.getValue()).p < System.currentTimeMillis());
        this.O.removeIf(n2 -> !(minecraftClient.world.getEntityById((int)n2) instanceof ItemEntity));
        m9.tick();
        this.F();
        for (Map.Entry<Long, g> entry2 : new ArrayList<Map.Entry<Long, g>>(this.J.entrySet())) {
            if (this.l.containsKey(entry2.getKey()) || System.currentTimeMillis() - entry2.getValue().C <= 5000L) continue;
            this.trackWorldState(BlockPos.fromLong(entry2.getKey()), null);
        }
        if (!minecraftClient.options.attackKey.isPressed()) {
            for (Long l9 : new ArrayList<Long>(this.a.keySet())) {
                this.v(BlockPos.fromLong(l9));
            }
            this.a.clear();
            this.r.clear();
        }
        for (Long l10 : new ArrayList<Long>(this.a.keySet())) {
            BlockHitResult blockHitResult;
            HitResult hitResult = minecraftClient.crosshairTarget;
            if (hitResult instanceof BlockHitResult && (blockHitResult = (BlockHitResult)hitResult).getBlockPos().equals(BlockPos.fromLong(l10))) continue;
            this.v(BlockPos.fromLong(l10));
            this.a.remove(l10);
            this.r.remove(l10);
        }
        if (minecraftClient != null && minecraftClient.world != null && minecraftClient.player != null && this.K()) {
            for (BlockEntity blockEntity : this.k(minecraftClient.world, minecraftClient.player.getEntityPos(), 32)) {
                MobSpawnerBlockEntity mobSpawnerBlockEntity;
                if (!(blockEntity instanceof MobSpawnerBlockEntity) || (mobSpawnerBlockEntity = (MobSpawnerBlockEntity)blockEntity).getPos() == null || !minecraftClient.world.isChunkLoaded(mobSpawnerBlockEntity.getPos()) || !this.u(mobSpawnerBlockEntity.getPos()) || !(mobSpawnerBlockEntity.getPos().getSquaredDistance(minecraftClient.player.getEntityPos()) <= 1024.0)) continue;
                MobSpawnerBlockEntity.clientTick(minecraftClient.world, mobSpawnerBlockEntity.getPos(), mobSpawnerBlockEntity.getCachedState(), mobSpawnerBlockEntity);
            }
            long l9 = minecraftClient.world.getTime();
            for (BlockPos blockPos : this.q(minecraftClient.player.getBlockPos(), 16, 8)) {
                if ((l9 + Math.floorMod(blockPos.asLong(), 3L)) % 20L != 0L) continue;
                this.P(minecraftClient.world, blockPos);
            }
        } else {
            for (Long l11 : new ArrayList<Long>(this.a.keySet())) {
                this.v(BlockPos.fromLong(l11));
            }
            this.a.clear();
            this.r.clear();
        }
        if (l5 != 0L) {
            long l10 = System.nanoTime() - l5;
            long l12 = System.currentTimeMillis();
            if (l12 >= this.A) {
                this.A = l12 + 5000L;
                this.e("Work counters: piles={} reservations={} mappingRebuilds={} terrainInvalidations={} inventoryUpdates={} renderCandidates={} renderExtractions={} displayCopies={} tickMicros={}", this.l.size(), this.w.size(), com.blacklist.loader.features.donut.x.U(), this.s, this.nI, this.o, this.N, this.t, l10 / 1000L);
            }
            if (l10 > 5000000L) {
                this.o("tick-spike", 2000L, "Client tick CPU spike micros={} piles={} reservations={}", l10 / 1000L, this.l.size(), this.w.size());
            }
        }
    }

    public int b(BlockPos blockPos) {
        return !this.u(blockPos) ? 0 : this.l.getOrDefault(blockPos.asLong(), 0);
    }

    public List<BlockPos> q(BlockPos blockPos, int n2, int n3) {
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        if (this.K() && blockPos != null && !this.l.isEmpty()) {
            int n4 = blockPos.getX();
            int n5 = blockPos.getY();
            int n6 = blockPos.getZ();
            for (MobSpawnerBlockEntity mobSpawnerBlockEntity : this.k(this.Z, Vec3d.ofCenter(blockPos), n2 + 1)) {
                BlockPos blockPos2 = mobSpawnerBlockEntity.getPos();
                if (!this.u(blockPos2) || Math.abs(blockPos2.getX() - n4) > n2 || Math.abs(blockPos2.getY() - n5) > n3 || Math.abs(blockPos2.getZ() - n6) > n2) continue;
                arrayList.add(blockPos2);
            }
            return arrayList;
        }
        return arrayList;
    }

    public boolean C(ItemEntity itemEntity) {
        if (this.K() && itemEntity != null && this.Y(itemEntity.getStack()) && !RealItemProtection.isProtected((ItemStack)itemEntity.getStack())) {
            long l5 = System.currentTimeMillis();
            if (this.O.contains(itemEntity.getId())) {
                return true;
            }
            HashSet<Long> hashSet = new HashSet<Long>(this.g);
            hashSet.addAll(this.a.keySet());
            Iterator<Object> iterator = hashSet.iterator();
            while (iterator.hasNext()) {
                long l9 = iterator.next();
                BlockPos blockPos = BlockPos.fromLong(l9);
                if (!(itemEntity.squaredDistanceTo((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5) <= 4.84)) continue;
                this.O.add(itemEntity.getId());
                return true;
            }
            this.c.entrySet().removeIf(entry -> ((k)entry.getValue()).p < l5);
            for (k k2 : this.c.values()) {
                double d2;
                double d3;
                double d4 = (double)k2.R.getX() + 0.5 - itemEntity.getX();
                if (!(d4 * d4 + (d3 = (double)k2.R.getY() + 0.5 - itemEntity.getY()) * d3 + (d2 = (double)k2.R.getZ() + 0.5 - itemEntity.getZ()) * d2 <= 4.840000000000001)) continue;
                this.O.add(itemEntity.getId());
                return true;
            }
            return false;
        }
        return false;
    }

    public boolean P(ItemEntity itemEntity) {
        return this.C(itemEntity);
    }

    public ItemStack r(ItemStack itemStack) {
        if (!this.F(itemStack)) {
            return itemStack;
        }
        ItemStack itemStack2 = new ItemStack(Items.SPAWNER, itemStack.getCount());
        itemStack2.set(DataComponentTypes.field_49631, this.S(itemStack));
        itemStack2.set(DataComponentTypes.field_49632, new LoreComponent(List.of(ma.d(this.s((Item)itemStack.getItem()).label, Formatting.field_1054))));
        if (this.y()) {
            itemStack2.set(DataComponentTypes.field_49641, true);
        }
        return itemStack2;
    }

    public ItemStack n(ItemStack itemStack) {
        return itemStack;
    }

    public boolean k(ItemStack itemStack) {
        return this.K() && itemStack != null && !itemStack.isEmpty() && !lu.r(itemStack) && this.M(itemStack) && this.s(itemStack) > 0L;
    }

    public Text B(long l5) {
        return ma.d("~", Formatting.field_1063).append(ma.s("$ ", 65280)).append(ma.d(this.P(l5), Formatting.field_1068));
    }

    public Text H(ItemStack itemStack) {
        return this.x(this.L(itemStack));
    }

    public Text K(ItemStack itemStack) {
        long l5 = this.s(itemStack);
        long l9 = Math.max(1L, (l5 + 63L) / 64L);
        return ma.d("Contains: " + l9 + " stack(s)", Formatting.field_1068);
    }

    public Text W() {
        return ma.d("Left Shift", Formatting.field_1065).append(ma.d(": ", Formatting.field_1065)).append(ma.d("view contents", Formatting.field_1068));
    }

    public Text a() {
        return ma.d("Left Alt + Left Shift", Formatting.field_1065).append(ma.d(": ", Formatting.field_1065)).append(ma.d("view contents", Formatting.field_1068));
    }

    public Text j() {
        return ma.d("Left Control", Formatting.field_1065).append(ma.d(": ", Formatting.field_1065)).append(ma.d("lock tooltip", Formatting.field_1068));
    }

    public List<Text> m(ItemStack itemStack, boolean bl) {
        ArrayList<Text> arrayList = new ArrayList<Text>();
        arrayList.add(itemStack.getName());
        arrayList.add(this.H(itemStack));
        if (!bl) {
            return arrayList;
        }
        boolean bl2 = this.S(341);
        boolean bl3 = this.S(340);
        boolean bl4 = this.S(342);
        if (bl2) {
            return arrayList;
        }
        if (bl3 && bl4) {
            arrayList.add(this.j());
            return arrayList;
        }
        if (bl3) {
            arrayList.add(this.K(itemStack));
            arrayList.add(this.a());
            arrayList.add(this.j());
            return arrayList;
        }
        arrayList.add(this.K(itemStack));
        arrayList.add(this.W());
        return arrayList;
    }

    public Text J() {
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        String string = fakeSpawner != null ? fakeSpawner.getSpawnerControllerItemName() : "\u00a7dSpawner";
        return ma.A(string);
    }

    public Text S(ItemStack itemStack) {
        Text text = itemStack.get(DataComponentTypes.field_49631);
        if (text != null) {
            return Text.literal(text.getString()).formatted(Formatting.field_1068, Formatting.field_1056);
        }
        SpawnerKind spawnerKind = this.s(itemStack.getItem());
        return ma.d("Spawner", Formatting.field_1076);
    }

    public List<Text> P(int n2, boolean bl, boolean bl2) {
        return this.u(new ItemStack(this.w(), n2), bl, bl2);
    }

    public List<Text> u(ItemStack itemStack, boolean bl, boolean bl2) {
        int n2 = itemStack.getCount();
        ArrayList<Text> arrayList = new ArrayList<Text>();
        arrayList.add(ma.d(this.s((Item)itemStack.getItem()).label, Formatting.field_1054));
        if (bl) {
            arrayList.add(ma.d("~", Formatting.field_1063).append(ma.s("$ ", 65280)).append(ma.d(this.Y(n2), Formatting.field_1068)));
        }
        arrayList.add(Text.empty());
        arrayList.add(ma.d("Interact with Spawn Egg:", Formatting.field_1080));
        arrayList.add(ma.d(" Sets Mob Type", Formatting.field_1078));
        if (bl2) {
            arrayList.add(ma.d("minecraft:spawner", Formatting.field_1063));
            arrayList.add(ma.d("13 component(s)", Formatting.field_1063));
        }
        return arrayList;
    }

    public boolean P() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null) {
            return false;
        }
        Object object = minecraftClient.currentScreen;
        if (object instanceof HandledScreen) {
            HandledScreen handledScreen = (HandledScreen)object;
            return (object = handledScreen.getTitle()) == null ? false : object.getString().toLowerCase(Locale.ROOT).contains("shulker");
        }
        return false;
    }

    public boolean y() {
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        return fakeSpawner != null && fakeSpawner.isSpawnerControllerEnchantGlint();
    }

    public void f() {
        this.openSpawnerGui(this.y);
    }

    public void openSpawnerGui(BlockPos blockPos) {
        this.c();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.K() && minecraftClient != null && minecraftClient.world != null && minecraftClient.player != null) {
            this.y = blockPos == null ? null : blockPos.toImmutable();
            long l5 = this.S(blockPos);
            int n2 = this.r(blockPos);
            SpawnerKind spawnerKind = this.U(blockPos);
            h h2 = this.c(l5, n2, spawnerKind);
            Map map = blockPos == null ? Map.of() : this.R.getOrDefault(blockPos.asLong(), Map.of());
            h2 = new h(Math.max(0, h2.B - map.getOrDefault(spawnerKind.primary, 0) - com.blacklist.loader.features.donut.w.U(spawnerKind.primary)), Math.max(0, h2.h - map.getOrDefault(spawnerKind.secondary, 0) - com.blacklist.loader.features.donut.w.U(spawnerKind.secondary)), h2.P, h2.f);
            String string = n2 + " " + ma.L(spawnerKind.label.toLowerCase(Locale.ROOT) + " spawner" + (n2 == 1 ? "" : "s"));
            SimpleInventory simpleInventory = new SimpleInventory(54);
            int n3 = 0;
            n3 = ma.v(simpleInventory, n3, spawnerKind.primary, h2.B);
            ma.v(simpleInventory, n3, spawnerKind.secondary, h2.h);
            simpleInventory.setStack(48, ma.k(Items.field_8695.getDefaultStack(), ma.d("Sell All", Formatting.field_1068), List.of(ma.d("Click to sell all loot", Formatting.field_1080).formatted(Formatting.field_1056))));
            simpleInventory.setStack(49, ma.k(spawnerKind.head(), ma.b(n2 + " " + spawnerKind.label.toLowerCase(Locale.ROOT) + " spawner" + (n2 == 1 ? "" : "s"), 64648), this.l(h2, spawnerKind)));
            simpleInventory.setStack(50, ma.k(Items.DROPPER.getDefaultStack(), ma.d("Drop Loot", Formatting.field_1068), List.of(ma.d("Click to drop all loot on the page", Formatting.field_1080).formatted(Formatting.field_1056))));
            GenericContainerScreenHandler genericContainerScreenHandler = new GenericContainerScreenHandler(ScreenHandlerType.field_17327, 0, minecraftClient.player.getInventory(), simpleInventory, 6);
            minecraftClient.setScreen(new mc(genericContainerScreenHandler, minecraftClient.player.getInventory(), Text.literal(string), blockPos));
        }
    }

    public void y(BlockPos blockPos, Item item2, int n2) {
        if (blockPos == null || item2 == null || n2 <= 0) {
            return;
        }
        this.R.computeIfAbsent(blockPos.asLong(), l5 -> new HashMap()).merge(item2, n2, Integer::sum);
    }

    public long L(ItemStack itemStack) {
        if (!this.K() || itemStack.isEmpty() || lu.r(itemStack)) {
            return 0L;
        }
        if (this.Y(itemStack)) {
            return (long)itemStack.getCount() * 1000L;
        }
        if (SpawnerKind.isLoot((Item)itemStack.getItem())) {
            return this.l(itemStack.getItem(), itemStack.getCount());
        }
        ContainerComponent containerComponent = itemStack.get(DataComponentTypes.field_49622);
        return containerComponent == null ? 0L : StreamSupport.stream(containerComponent.iterateNonEmptyCopy().spliterator(), false).mapToLong(this::L).sum() * (long)itemStack.getCount();
    }

    public Text x(long l5) {
        double d2;
        double d3 = l5 >= 1000000000L ? 1.0E9 : (l5 >= 1000000L ? 1000000.0 : (d2 = l5 >= 1000L ? 1000.0 : 1.0));
        String string = d2 == 1.0E9 ? "B" : (d2 == 1000000.0 ? "M" : (d2 == 1000.0 ? "K" : ""));
        return ma.d("~", Formatting.field_1063).append(ma.s("$ ", 65280)).append(ma.d(ma.q((double)l5 / d2, d2 == 1.0 ? 0 : 1) + string, Formatting.field_1068));
    }

    public long s(int n2) {
        return this.l(Items.field_8606, n2);
    }

    public long l(Item item2, int n2) {
        Double d2 = FakeSpawner.getInstance().getSpawnerLootPrice(Registries.ITEM.getId(item2).toString());
        if (d2 != null) {
            return Math.round(d2 * (double)Math.max(0, n2));
        }
        String string = Registries.ITEM.getId(item2).getPath().replace('_', ' ');
        lf lf2 = lf.x();
        lf2.c(string, l5 -> {});
        double d3 = this.ni.getOrDefault(item2, Double.valueOf(lf2.e(string)));
        return Math.round(d3 * (double)Math.max(0, n2));
    }

    public void x() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.currentScreen == null || !minecraftClient.currentScreen.getTitle().getString().toLowerCase(Locale.ROOT).contains("order")) {
            return;
        }
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        HashMap<Item, Double> hashMap = new HashMap<Item, Double>();
        for (Slot slot2 : screenHandler.slots) {
            LoreComponent loreComponent;
            ItemStack itemStack;
            if (slot2.inventory == minecraftClient.player.getInventory() || !SpawnerKind.isLoot((Item)(itemStack = slot2.getStack()).getItem()) || (loreComponent = itemStack.get(DataComponentTypes.field_49632)) == null) continue;
            for (Text text : loreComponent.comp_2400()) {
                Matcher matcher;
                String string = text.getString().toLowerCase(Locale.ROOT);
                if (!string.contains("each") && !string.contains("per item") && !string.contains("unit price") || !(matcher = Pattern.compile("\\$\\s*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kmb]?)").matcher(string)).find()) continue;
                double d3 = Double.parseDouble(matcher.group(1).replace(",", ""));
                if (!Double.isFinite(d3 *= (double)(switch (matcher.group(2)) {
                    case "k" -> 1000;
                    case "m" -> 1000000;
                    case "b" -> 1000000000;
                    default -> 1;
                })) || !(d3 > 0.0)) continue;
                hashMap.merge(itemStack.getItem(), d3, Math::max);
            }
        }
        hashMap.forEach((item2, d2) -> this.ni.merge((Item)item2, (Double)d2, Math::max));
    }

    public int g() {
        return this.n(Items.field_8606);
    }

    private boolean l(ItemStack itemStack) {
        if (itemStack.contains(DataComponentTypes.field_49631)) {
            return false;
        }
        FakeSpawner fakeSpawner = FakeSpawner.getInstance();
        for (SpawnerKind spawnerKind : SpawnerKind.values()) {
            String string = fakeSpawner.getSpawnerItemId(spawnerKind.ordinal());
            if (string == null || string.isBlank() || !itemStack.isOf(spawnerKind.primary)) continue;
            return true;
        }
        return false;
    }

    private int n(Item item2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.K() || minecraftClient.player == null) {
            return -1;
        }
        int n2 = -1;
        int n3 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = minecraftClient.player.getInventory().getStack(i2);
            if (!itemStack.isOf(item2) || itemStack.contains(DataComponentTypes.field_49631) || VisibleBoneStacks.isVisible((ItemStack)itemStack) || itemStack.getCount() <= n3) continue;
            n2 = i2;
            n3 = itemStack.getCount();
        }
        this.z = n2;
        return this.z;
    }

    public void keepBoneSlotVisible(int n2) {
    }

    public void z(ScreenHandler screenHandler, Slot slot2) {
    }

    public void h(Slot slot2) {
    }

    public void notePredictedBreak(BlockPos blockPos) {
        if (blockPos == null || !this.D(blockPos.asLong())) {
            return;
        }
        this.v(blockPos);
        this.V(blockPos);
        BlacklistLog.debug((String)"FakeSpawner", (String)"Final break predicted at {}; retaining pile and reservations until server acknowledgment", (Object[])new Object[]{blockPos});
    }

    boolean D(long l5) {
        return this.l.getOrDefault(l5, 0) > 0 && this.n5.add(l5);
    }

    boolean O(long l5) {
        return this.n5.remove(l5);
    }

    public BlockState miningState(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.K() || world != this.Z || this.l.getOrDefault(blockPos.asLong(), 0) <= 0 || !(world instanceof ClientWorld)) {
            return blockState;
        }
        ClientWorld clientWorld = (ClientWorld)world;
        if (world.isOutOfHeightLimit(blockPos)) {
            return Blocks.field_10124.getDefaultState();
        }
        WorldChunk worldChunk = clientWorld.getWorldChunk(blockPos);
        return worldChunk.getSection(worldChunk.getSectionIndex(blockPos.getY())).getBlockState(blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF);
    }

    public void withRevealedInventory(Runnable runnable) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.K() || minecraftClient.player == null || !minecraftClient.isOnThread()) {
            runnable.run();
            return;
        }
        try {
            this.Y(minecraftClient.player.getInventory(), runnable);
        }
        finally {
            this.t();
        }
    }

    void Y(Inventory inventory2, Runnable runnable) {
        try {
            runnable.run();
        }
        finally {
            com.blacklist.loader.features.donut.x.R();
        }
    }

    private void L(int n2, ItemStack itemStack) {
        ItemStack itemStack2 = this.w.get(n2);
        if (itemStack2 == null || !itemStack.isOf(itemStack2.getItem()) || itemStack.getCount() < itemStack2.getCount() || ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2)) {
            return;
        }
        this.w.put(n2, itemStack.copyWithCount(itemStack2.getCount()));
        for (Deque<y> deque : this.F.values()) {
            ArrayDeque<y> arrayDeque = new ArrayDeque<y>();
            for (y y2 : deque) {
                arrayDeque.addLast(y2.T == n2 && y2.Y.isOf(itemStack.getItem()) ? new y(n2, itemStack.copyWithCount(y2.Y.getCount())) : y2);
            }
            deque.clear();
            deque.addAll(arrayDeque);
        }
    }

    public boolean collectTouchesReservation(ItemStack itemStack) {
        return this.K() && !itemStack.isEmpty() && this.w.values().stream().anyMatch(itemStack2 -> ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2));
    }

    public boolean G(int n2, int n3, int n4, SlotActionType slotActionType) {
        if (!this.K() || m9.T()) {
            return true;
        }
        if (m9.a()) {
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null || clientPlayerEntity.currentScreenHandler.syncId != n2) {
            return true;
        }
        return this.s(clientPlayerEntity.currentScreenHandler, n3, n4, slotActionType);
    }

    public boolean s(ScreenHandler screenHandler, int n2, int n3, SlotActionType slotActionType) {
        if (!this.K() || m9.T()) {
            return true;
        }
        if (m9.a()) {
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return true;
        }
        if (screenHandler != clientPlayerEntity.currentScreenHandler && screenHandler != clientPlayerEntity.playerScreenHandler) {
            return false;
        }
        if (n2 >= 0 && n2 < screenHandler.slots.size()) {
            Slot slot2 = screenHandler.getSlot(n2);
            if (slot2.inventory == clientPlayerEntity.getInventory() && (this.J(slot2.getIndex()) || com.blacklist.loader.features.donut.w.L(slot2.getIndex()) || this.B(slot2.getIndex()))) {
                return false;
            }
        }
        if (slotActionType == SlotActionType.SWAP && (this.J(n3) || com.blacklist.loader.features.donut.w.L(n3) || this.B(n3))) {
            return false;
        }
        return slotActionType != SlotActionType.PICKUP_ALL || !this.collectTouchesReservation(screenHandler.getCursorStack());
    }

    public void n(int n2, Runnable runnable) {
        this.withRevealedInventory(runnable);
    }

    public boolean G(int n2, int n3) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ItemStack itemStack = this.w.get(n3);
        if (itemStack == null || itemStack.isEmpty()) {
            return false;
        }
        if (minecraftClient.player == null || minecraftClient.interactionManager == null || n2 < 9 || n2 >= 36 || this.J(n2) || !minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty() || minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler) {
            return false;
        }
        if (this.l(minecraftClient.player.getInventory().getStack(n2))) {
            this.keepBoneSlotVisible(n3);
        }
        m9.t(() -> minecraftClient.interactionManager.clickSlot(0, n2, n3, SlotActionType.SWAP, minecraftClient.player));
        if (itemStack != null && !itemStack.isEmpty()) {
            this.w.remove(n3);
            this.w.put(n2, itemStack);
            for (Deque<y> deque : this.F.values()) {
                ArrayDeque<y> arrayDeque = new ArrayDeque<y>();
                for (y y2 : deque) {
                    arrayDeque.addLast(y2.T == n3 ? new y(n2, y2.Y) : y2);
                }
                deque.clear();
                deque.addAll(arrayDeque);
            }
            com.blacklist.loader.features.donut.x.R();
        }
        return true;
    }

    public boolean J(int n2) {
        return this.K() && this.w.containsKey(n2) && !this.w.get(n2).isEmpty();
    }

    public int f(int n2, ItemStack itemStack) {
        ItemStack itemStack2 = this.w.get(n2);
        return this.K() && itemStack2 != null && itemStack.isOf(itemStack2.getItem()) ? Math.max(0, itemStack.getCount() - itemStack2.getCount()) : 0;
    }

    public ItemStack g(int n2, ItemStack itemStack) {
        if (!this.J(n2)) {
            return itemStack;
        }
        int n3 = this.f(n2, itemStack);
        return n3 == 0 ? ItemStack.EMPTY : RealItemProtection.preview((ItemStack)itemStack.copyWithCount(n3));
    }

    public boolean y(ScreenHandler screenHandler, List<m9.p> list) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || screenHandler != minecraftClient.player.playerScreenHandler || !minecraftClient.player.isInCreativeMode() || !(minecraftClient.player.currentScreenHandler instanceof CreativeInventoryScreen$CreativeScreenHandler)) {
            return false;
        }
        this.withRevealedInventory(() -> {
            for (m9.p p2 : list) {
                screenHandler.onSlotClick(p2.M(), p2.Z(), p2.K(), minecraftClient.player);
            }
            screenHandler.sendContentUpdates();
        });
        return true;
    }

    public boolean S(ScreenHandler screenHandler, Slot slot2, int n2) {
        int n3;
        ItemStack itemStack;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || slot2 == null || slot2.inventory != minecraftClient.player.getInventory() || n2 < 0 || n2 > 1) {
            return false;
        }
        int n4 = slot2.getIndex();
        int n5 = this.f(n4, itemStack = minecraftClient.player.getInventory().getStack(n4));
        if (n5 == 0 || !screenHandler.getCursorStack().isEmpty()) {
            return false;
        }
        int n6 = n2 == 0 ? n5 : (n5 + 1) / 2;
        ArrayList<m9.p> arrayList = new ArrayList<m9.p>();
        arrayList.add(new m9.p(slot2.id, 0, SlotActionType.PICKUP));
        for (n3 = 0; n3 < itemStack.getCount() - n6; ++n3) {
            arrayList.add(new m9.p(slot2.id, 1, SlotActionType.PICKUP));
        }
        n3 = itemStack.getCount() - n5;
        if (this.y(screenHandler, arrayList)) {
            BlacklistLog.debug((String)"FakeSpawner", (String)"Creative surplus picked physical={} amount={} reserved={}", (Object[])new Object[]{n4, n6, n3});
            return true;
        }
        m9.t(screenHandler, "pick unreserved surplus", arrayList, itemStack.copyWithCount(n6), com.blacklist.loader.features.donut.x::R, com.blacklist.loader.features.donut.x::R);
        return true;
    }

    private int s() {
        PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
        for (int i2 = 0; i2 < 36; ++i2) {
            if (this.J(i2) || this.B(i2) || !playerInventory.getStack(i2).isEmpty()) continue;
            return i2;
        }
        return -1;
    }

    public int C(int n2) {
        return this.q(Items.field_8606, n2);
    }

    public int q(Item item2, int n2) {
        return com.blacklist.loader.features.donut.w.T(item2, n2);
    }

    public boolean R(ItemStack itemStack) {
        return false;
    }

    public boolean O() {
        return this.q(1) == 1;
    }

    public int q(int n2) {
        return this.g(Items.field_8606, n2);
    }

    public int g(Item item2, int n2) {
        return this.q(item2, n2);
    }

    public boolean t(int n2) {
        return n2 == 48 || n2 == 50;
    }

    public boolean W(Text text, ScreenHandler screenHandler) {
        if (text != null && screenHandler != null) {
            String string = text.getString().toLowerCase(Locale.ROOT);
            return string.contains("sell") && screenHandler.slots.size() >= 72;
        }
        return false;
    }

    public Text T(Text text) {
        return text == null ? Text.literal(ma.L("place items in here to sell")) : Text.literal(ma.L(text.getString()));
    }

    public void B(Text text, ScreenHandler screenHandler) {
        if (!this.K() || !this.W(text, screenHandler)) {
            return;
        }
        long l5 = 0L;
        for (int i2 = 0; i2 < Math.max(0, screenHandler.slots.size() - 36); ++i2) {
            l5 += this.L(screenHandler.getSlot(i2).getStack());
        }
        if (l5 > 0L) {
            l2.I(l5);
        }
    }

    private long S(BlockPos blockPos) {
        long l5 = System.currentTimeMillis();
        return blockPos == null ? l5 : this.v.computeIfAbsent(blockPos.asLong(), l9 -> l5);
    }

    private int r(BlockPos blockPos) {
        return blockPos == null ? Math.max(1, FakeSpawner.getInstance().getSpawnerControllerCount()) : Math.max(1, this.l.getOrDefault(blockPos.asLong(), 1));
    }

    private h w(long l5, int n2) {
        return this.c(l5, n2, SpawnerKind.SKELETON);
    }

    private h c(long l5, int n2, SpawnerKind spawnerKind) {
        double d2 = this.G(n2);
        double d3 = spawnerKind.secondary == Items.AIR ? 0.0 : Math.max(0.15, d2 * 0.33);
        long l9 = Math.max(0L, System.currentTimeMillis() - l5);
        long l10 = l9 / 60000L;
        return new h(Math.max(0, (int)((double)l10 * d2)), Math.max(0, (int)((double)l10 * d3)), d2, d3);
    }

    private double G(int n2) {
        int n3 = Math.max(1, n2);
        if (n3 == 1) {
            return 1.9;
        }
        return n3 <= 64 ? (double)n3 * 1.9453125 : 124.5 + (double)(n3 - 64) * 0.88671875;
    }

    private static int v(SimpleInventory simpleInventory, int n2, Item item2, int n3) {
        int n4;
        for (int i2 = Math.max(0, n3); i2 > 0 && n2 < 45; i2 -= n4) {
            n4 = Math.min(64, i2);
            simpleInventory.setStack(n2++, new ItemStack(item2, n4));
        }
        return n2;
    }

    private List<Text> l(h h2, SpawnerKind spawnerKind) {
        int n2;
        int n3 = h2 == null ? 0 : Math.max(0, h2.h);
        int n4 = n2 = h2 == null ? 0 : Math.max(0, h2.B);
        if (n3 <= 0 && n2 <= 0) {
            return List.of(ma.s("(0% filled)", 64648));
        }
        ArrayList<Text> arrayList = new ArrayList<Text>();
        if (n3 > 0) {
            arrayList.add(ma.s(n3 + " ", 64648).append(spawnerKind.secondary.getName(new ItemStack(spawnerKind.secondary)).copy().formatted(Formatting.field_1068)));
        }
        if (n2 > 0) {
            arrayList.add(ma.s(n2 + " ", 64648).append(spawnerKind.primary.getName(new ItemStack(spawnerKind.primary)).copy().formatted(Formatting.field_1068)));
        }
        arrayList.add(ma.s("(0% filled)", 64648));
        return arrayList;
    }

    private boolean l(long l5, int n2) {
        Object object;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || m9.a() || minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler || !minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty()) {
            return false;
        }
        Deque<y> deque = this.F.get(l5);
        if (deque == null || deque.isEmpty()) {
            this.A(new ItemStack(this.i(l5), n2), n2);
            return true;
        }
        LinkedHashMap<Integer, Integer> linkedHashMap = new LinkedHashMap<Integer, Integer>();
        int n3 = n2;
        for (y y2 : deque.reversed()) {
            object = minecraftClient.player.getInventory().getStack(y2.T);
            if (!((ItemStack)object).isOf(y2.Y.getItem()) || ((ItemStack)object).getCount() < y2.Y.getCount()) {
                return false;
            }
            int n4 = Math.min(n3, y2.Y.getCount());
            linkedHashMap.merge(y2.T, n4, Integer::sum);
            if ((n3 -= n4) > 0) continue;
            break;
        }
        int n5 = n2 - n3;
        int n6 = -1;
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            Map.Entry entry2 = this.w.get(entry.getKey());
            if (entry2 == null || ((ItemStack)((Object)entry2)).getCount() != ((Integer)entry.getValue()).intValue() || minecraftClient.player.getInventory().getStack((Integer)entry.getKey()).getCount() != ((Integer)entry.getValue()).intValue()) continue;
            n6 = (Integer)entry.getKey();
            break;
        }
        if (n6 < 0) {
            n6 = this.s();
        }
        if (n6 < 0) {
            return false;
        }
        object = new ArrayList<m9.p>();
        for (Map.Entry entry2 : linkedHashMap.entrySet()) {
            if ((Integer)entry2.getKey() == n6) continue;
            ((ArrayList)object).addAll(m9.p((Integer)entry2.getKey(), n6, (Integer)entry2.getValue(), minecraftClient.player.getInventory().getStack((Integer)entry2.getKey()).getCount()));
        }
        if (((ArrayList)object).isEmpty()) {
            this.f(l5, n2);
            if (n3 > 0) {
                this.A(new ItemStack(this.i(l5), n3), n3);
            }
            com.blacklist.loader.features.donut.x.R();
            return true;
        }
        int n7 = n6;
        int n8 = n3;
        m9.N("mining return", object, () -> {
            this.f(l5, n2);
            this.M(l5, n2);
            if (n8 > 0) {
                this.A(new ItemStack(this.i(l5), n8), n8);
            }
            this.S(BlockPos.fromLong(l5), true);
            com.blacklist.loader.features.donut.x.R();
            this.e("Mining return predicted pile={} physical={} amount={} worldPending={}", l5, n7, n5, n8);
        }, () -> this.F());
        return false;
    }

    private void A(ItemStack itemStack, int n2) {
        int n3;
        if (n2 <= 0 || itemStack.isEmpty()) {
            return;
        }
        PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
        int n4 = -1;
        for (n3 = 0; n3 < 36; ++n3) {
            if (this.J(n3)) continue;
            ItemStack itemStack2 = playerInventory.getStack(n3);
            o o2 = this.W.get(n3);
            if (o2 != null && ItemStack.areItemsAndComponentsEqual(o2.L, itemStack) && o2.v + n2 <= itemStack.getMaxCount()) {
                n4 = n3;
                break;
            }
            if (o2 != null || itemStack2.isEmpty() || !ItemStack.areItemsAndComponentsEqual(itemStack2, itemStack) || itemStack2.getCount() + n2 > itemStack2.getMaxCount()) continue;
            n4 = n3;
            break;
        }
        if (n4 < 0) {
            n4 = this.s();
        }
        if (n4 < 0) {
            return;
        }
        n3 = playerInventory.getStack(n4).isEmpty() && !this.W.containsKey(n4) ? com.blacklist.loader.features.donut.x.t() : -1;
        this.E(n4, itemStack, 0, n2);
        if (n3 >= 0) {
            com.blacklist.loader.features.donut.x.i(n3, n4);
        }
    }

    private void E(int n2, ItemStack itemStack, int n3, int n4) {
        if (n4 <= 0) {
            return;
        }
        o o2 = this.W.get(n2);
        int n5 = MinecraftClient.getInstance().player.getInventory().getStack(n2).getCount();
        int n6 = o2 != null && ItemStack.areItemsAndComponentsEqual(o2.L, itemStack) ? Math.max(o2.v + n3, n5) : n5;
        this.W.put(n2, new o(itemStack.copyWithCount(1), n6 + n4, MinecraftClient.getInstance().player.age + 100));
        com.blacklist.loader.features.donut.x.s();
    }

    public boolean B(int n2) {
        return this.W.containsKey(n2);
    }

    public ItemStack y(int n2, ItemStack itemStack) {
        o o2 = this.W.get(n2);
        if (o2 == null || !itemStack.isEmpty()) {
            return itemStack;
        }
        return RealItemProtection.preview((ItemStack)o2.L.copyWithCount(o2.v));
    }

    private y f(long l5, int n2) {
        Deque<y> deque = this.F.get(l5);
        if (deque != null && !deque.isEmpty() && n2 > 0) {
            int n3 = n2;
            int n4 = -1;
            ItemStack itemStack = ItemStack.EMPTY;
            while (n3 > 0 && !deque.isEmpty()) {
                y y2 = deque.removeLast();
                if (y2 == null || y2.Y == null || y2.Y.isEmpty()) continue;
                if (n4 < 0) {
                    n4 = y2.T;
                }
                if (itemStack.isEmpty()) {
                    itemStack = y2.Y.copy();
                }
                int n5 = Math.min(n3, y2.Y.getCount());
                ItemStack itemStack2 = this.w.get(y2.T);
                if (itemStack2 != null && ItemStack.areItemsAndComponentsEqual(itemStack2, y2.Y)) {
                    if (itemStack2.getCount() <= n5) {
                        this.w.remove(y2.T);
                    } else {
                        this.w.put(y2.T, itemStack2.copyWithCount(itemStack2.getCount() - n5));
                    }
                }
                n3 -= n5;
                int n6 = y2.Y.getCount() - n5;
                if (n6 <= 0) continue;
                deque.addLast(new y(y2.T, y2.Y.copyWithCount(n6)));
            }
            if (deque.isEmpty()) {
                this.F.remove(l5);
            }
            return itemStack.isEmpty() ? null : new y(n4, itemStack.copyWithCount(n2));
        }
        return null;
    }

    private boolean P(long l9, y y2, boolean bl) {
        int n2;
        if (y2 == null || y2.Y.isEmpty()) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return false;
        }
        int n3 = y2.T;
        if (n3 < 0 || n3 >= minecraftClient.player.getInventory().size() || this.w.containsKey(n3)) {
            return false;
        }
        ItemStack itemStack = minecraftClient.player.getInventory().getStack(n3);
        int n4 = y2.Y.getCount();
        int n5 = n2 = bl && !minecraftClient.player.isInCreativeMode() ? n4 - 1 : n4;
        if (n2 <= 0) {
            return true;
        }
        if (!itemStack.isOf(y2.Y.getItem()) || itemStack.getCount() < n2) {
            return false;
        }
        this.w.put(n3, itemStack.copyWithCount(n2));
        this.F.computeIfAbsent(l9, l5 -> new ArrayDeque()).addFirst(new y(n3, itemStack.copyWithCount(n2)));
        com.blacklist.loader.features.donut.x.R();
        BlacklistLog.debug((String)"FakeSpawner", (String)"Reservation created pile={} physical={} item={} reserved={} real={}", (Object[])new Object[]{l9, n3, Registries.ITEM.getId(itemStack.getItem()), n2, itemStack.getCount()});
        return true;
    }

    private void n(BlockPos blockPos, Direction direction) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.particleManager == null || minecraftClient.world == null || blockPos == null) {
            return;
        }
        double d2 = (double)blockPos.getX() + 0.5;
        double d3 = (double)blockPos.getY() + 0.55;
        double d4 = (double)blockPos.getZ() + 0.5;
        if (direction != null) {
            d2 += (double)direction.getOffsetX() * 0.42;
            d3 += (double)direction.getOffsetY() * 0.42;
            d4 += (double)direction.getOffsetZ() * 0.42;
        }
        BlockStateParticleEffect blockStateParticleEffect = new BlockStateParticleEffect(ParticleTypes.field_11217, Blocks.field_10260.getDefaultState());
        for (int i2 = 0; i2 < 1; ++i2) {
            minecraftClient.particleManager.addParticle(blockStateParticleEffect, d2, d3, d4, (minecraftClient.world.getRandom().nextDouble() - 0.5) * 0.14, minecraftClient.world.getRandom().nextDouble() * 0.12 + 0.02, (minecraftClient.world.getRandom().nextDouble() - 0.5) * 0.14);
        }
    }

    private void u(MinecraftClient minecraftClient, BlockPos blockPos, Direction direction, double d2) {
        if (minecraftClient != null && minecraftClient.player != null && minecraftClient.worldRenderer != null && blockPos != null) {
            int n2 = MathHelper.clamp((int)(d2 * 10.0), 0, 9);
            minecraftClient.world.setBlockBreakingInfo(minecraftClient.player.getId(), blockPos, n2);
            if (d2 <= 0.0) {
                return;
            }
            long l5 = minecraftClient.player.age;
            long l9 = blockPos.asLong();
            long l10 = this.r.getOrDefault(l9, 0L);
            if (l5 - l10 >= 4L) {
                this.r.put(l9, l5);
                this.n(blockPos, direction);
                this.S(blockPos, false);
            }
        }
    }

    private void v(BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.player != null && minecraftClient.worldRenderer != null && blockPos != null) {
            minecraftClient.world.setBlockBreakingInfo(minecraftClient.player.getId(), blockPos, -1);
        }
    }

    private void P(World world, BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.particleManager != null && blockPos != null) {
            double d2 = (double)blockPos.getX() + 0.5 + (world.getRandom().nextDouble() - 0.5) * 0.45;
            double d3 = (double)blockPos.getY() + 0.35 + world.getRandom().nextDouble() * 0.45;
            double d4 = (double)blockPos.getZ() + 0.5 + (world.getRandom().nextDouble() - 0.5) * 0.45;
            minecraftClient.particleManager.addParticle(ParticleTypes.field_11240, d2, d3, d4, 0.0, 0.006, 0.0);
            if (world.getRandom().nextInt(4) == 0) {
                minecraftClient.particleManager.addParticle(ParticleTypes.field_11251, d2, d3 + 0.02, d4, 0.0, 0.004, 0.0);
            }
        }
    }

    private void v(String string) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.player != null && string != null && !string.isBlank()) {
            SpawnerFeedback.show((Text)ma.s(string, 0xFF0000), (boolean)false);
            SpawnerFeedback.show((Text)ma.s(string, 0xFF0000), (boolean)true);
        }
    }

    private void e(String string, Object ... objectArray) {
        if (Boolean.getBoolean("blacklist.debug")) {
            BlacklistLog.debug((String)"FakeSpawner", (String)string, (Object[])objectArray);
        }
    }

    private void o(String string, long l5, String string2, Object ... objectArray) {
        if (!Boolean.getBoolean("blacklist.debug")) {
            return;
        }
        long l9 = System.currentTimeMillis();
        if (l9 < this.i) {
            return;
        }
        this.i = l9 + l5;
        this.e(string2, objectArray);
    }

    private static ItemStack k(ItemStack itemStack, Text text, List<Text> list) {
        itemStack.set(DataComponentTypes.field_49631, text);
        itemStack.set(DataComponentTypes.field_50073, Rarity.field_8906);
        if (list != null && !list.isEmpty()) {
            itemStack.set(DataComponentTypes.field_49632, new LoreComponent(list));
        }
        return itemStack;
    }

    private static Text Z(String string, Formatting formatting) {
        return ma.d(ma.L(string), formatting);
    }

    private static MutableText d(String string, Formatting formatting) {
        return Text.literal(string).setStyle(Style.EMPTY.withFormatting(formatting).withItalic(false));
    }

    private static Text b(String string, int n2) {
        return ma.s(ma.L(string), n2);
    }

    private static MutableText s(String string, int n2) {
        return Text.literal(string).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(n2)).withItalic(false));
    }

    private static String L(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i2 = 0; i2 < string.length(); ++i2) {
            char c2 = string.charAt(i2);
            if (c2 >= 'A' && c2 <= 'Z') {
                stringBuilder.append(M.charAt(c2 - 65));
                continue;
            }
            if (c2 >= 'a' && c2 <= 'z') {
                stringBuilder.append(M.charAt(c2 - 97));
                continue;
            }
            stringBuilder.append(c2);
        }
        return stringBuilder.toString();
    }

    private static String q(double d2, int n2) {
        String string = String.format(Locale.US, "%." + n2 + "f", d2);
        while (string.contains(".") && string.endsWith("0")) {
            string = string.substring(0, string.length() - 1);
        }
        if (string.endsWith(".")) {
            string = string.substring(0, string.length() - 1);
        }
        return string;
    }

    private static Text A(String string) {
        if (string != null && !string.isEmpty()) {
            MutableText mutableText = Text.empty();
            Style style = Style.EMPTY.withItalic(false);
            StringBuilder stringBuilder = new StringBuilder();
            for (int i2 = 0; i2 < string.length(); ++i2) {
                char c2 = string.charAt(i2);
                if ((c2 == '\u00a7' || c2 == '&') && i2 + 1 < string.length()) {
                    Object object;
                    if (c2 == '&' && i2 + 7 < string.length() && string.charAt(i2 + 1) == '#' && (object = ma.c(string.substring(i2 + 2, i2 + 8))) != null) {
                        ma.Y(mutableText, stringBuilder, style);
                        style = style.withColor(TextColor.fromRgb((Integer)object)).withItalic(false);
                        i2 += 7;
                        continue;
                    }
                    object = Formatting.byCode(string.charAt(i2 + 1));
                    if (object != null) {
                        ma.Y(mutableText, stringBuilder, style);
                        style = object == Formatting.field_1070 ? Style.EMPTY.withItalic(false) : ("0123456789abcdef".indexOf(Character.toLowerCase(string.charAt(i2 + 1))) >= 0 ? Style.EMPTY.withFormatting((Formatting)object).withItalic(false) : style.withFormatting((Formatting)object).withItalic(false));
                        ++i2;
                        continue;
                    }
                }
                stringBuilder.append(c2);
            }
            ma.Y(mutableText, stringBuilder, style);
            return mutableText;
        }
        return Text.empty();
    }

    private static void Y(MutableText mutableText, StringBuilder stringBuilder, Style style) {
        if (stringBuilder.length() != 0) {
            mutableText.append(Text.literal(stringBuilder.toString()).setStyle(style));
            stringBuilder.setLength(0);
        }
    }

    private static Integer c(String string) {
        try {
            return Integer.parseInt(string, 16);
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
    }

    private String Y(long l5) {
        long l9 = Math.max(1L, l5);
        double d2 = (double)l9 * 1000.0;
        if (d2 >= 1.0E9) {
            return ma.q(d2 / 1.0E9, 1) + "B";
        }
        if (d2 >= 1000000.0) {
            return ma.q(d2 / 1000000.0, 1) + "M";
        }
        return d2 >= 1000.0 ? ma.q(d2 / 1000.0, 1) + "K" : ma.q(d2, 0);
    }

    private String P(long l5) {
        long l9 = Math.max(1L, l5);
        double d2 = (double)l9 * 1000.0 + 75.0;
        if (d2 >= 1.0E9) {
            return ma.q(d2 / 1.0E9, 1) + "B";
        }
        if (d2 >= 1000000.0) {
            return ma.q(d2 / 1000000.0, 1) + "M";
        }
        return d2 >= 1000.0 ? ma.q(d2 / 1000.0, 1) + "K" : ma.q(d2, 0);
    }

    private boolean M(ItemStack itemStack) {
        BlockItem blockItem;
        Item item2;
        return itemStack != null && !itemStack.isEmpty() ? (item2 = itemStack.getItem()) instanceof BlockItem && (blockItem = (BlockItem)item2).getBlock() instanceof ShulkerBoxBlock : false;
    }

    private long s(ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) {
            return 0L;
        }
        long l5 = 0L;
        ContainerComponent containerComponent = itemStack.get(DataComponentTypes.field_49622);
        if (containerComponent != null) {
            for (ItemStack itemStack2 : containerComponent.iterateNonEmpty()) {
                if (itemStack2 == null || itemStack2.isEmpty() || !this.Y(itemStack2)) continue;
                l5 += (long)itemStack2.getCount();
            }
        }
        return l5;
    }

    private int v(NbtCompound nbtCompound) {
        if (nbtCompound == null) {
            return 0;
        }
        if (nbtCompound.contains("count")) {
            return Math.max(0, nbtCompound.getInt("count", 0));
        }
        return nbtCompound.contains("Count") ? Math.max(0, nbtCompound.getInt("Count", 0)) : 0;
    }

    private boolean S(int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && minecraftClient.getWindow() != null ? KeyCodes.isDown((Window)minecraftClient.getWindow(), (int)n2) : false;
    }

    private static final class x {
        private final int l;
        private final String L;
        private final int j;
        private final int s;

        private x(int n2, String string, int n3, int n4) {
            this.l = n2;
            this.L = string;
            this.j = n3;
            this.s = n4;
        }




        public int v() {
            return this.l;
        }

        public String N() {
            return this.L;
        }

        public int w() {
            return this.j;
        }

        public int H() {
            return this.s;
        }
    }

    private static final class s {
        private final long l;
        private final SpawnerKind b;
        private final int j;
        private final long t;
        private final List<x> H;
        private final Map<String, Integer> m;

        private s(long l5, SpawnerKind spawnerKind, int n2, long l9, List<x> list, Map<String, Integer> map) {
            this.l = l5;
            this.b = spawnerKind;
            this.j = n2;
            this.t = l9;
            this.H = list;
            this.m = map;
        }

        JsonObject l() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("pos", (Number)this.l);
            jsonObject.addProperty("kind", this.b.name());
            jsonObject.addProperty("count", (Number)this.j);
            jsonObject.addProperty("placedAt", (Number)this.t);
            JsonArray jsonArray = new JsonArray();
            for (x x2 : this.H) {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("slot", (Number)x2.l);
                jsonObject2.addProperty("item", x2.L);
                jsonObject2.addProperty("amount", (Number)x2.j);
                jsonObject2.addProperty("reserved", (Number)x2.s);
                jsonArray.add((JsonElement)jsonObject2);
            }
            jsonObject.add("backing", (JsonElement)jsonArray);
            JsonObject jsonObject3 = new JsonObject();
            this.m.forEach((arg_0, arg_1) -> ((JsonObject)jsonObject3).addProperty(arg_0, arg_1));
            jsonObject.add("purchased", (JsonElement)jsonObject3);
            return jsonObject;
        }




        public long T() {
            return this.l;
        }

        public SpawnerKind p() {
            return this.b;
        }

        public int e() {
            return this.j;
        }

        public long v() {
            return this.t;
        }

        public List<x> C() {
            return this.H;
        }

        public Map<String, Integer> H() {
            return this.m;
        }
    }

    private static final class y {
        private final int T;
        private final ItemStack Y;

        private y(int n2, ItemStack itemStack) {
            this.T = n2;
            this.Y = itemStack;
        }




        public int Q() {
            return this.T;
        }

        public ItemStack X() {
            return this.Y;
        }
    }

    private static final class k {
        private final BlockPos R;
        private final long p;

        private k(BlockPos blockPos, long l5) {
            this.R = blockPos;
            this.p = l5;
        }




        public BlockPos h() {
            return this.R;
        }

        public long J() {
            return this.p;
        }
    }

    private static final class g {
        private final int P;
        private final y J;
        private final long C;

        private g(int n2, y y2, long l5) {
            this.P = n2;
            this.J = y2;
            this.C = l5;
        }




        public int C() {
            return this.P;
        }

        public y l() {
            return this.J;
        }

        public long P() {
            return this.C;
        }
    }

    public static final class n {
        private final SoundEvent s;
        private final float o;
        private final float v;

        public n(SoundEvent soundEvent, float f2, float f3) {
            this.s = soundEvent;
            this.o = f2;
            this.v = f3;
        }




        public SoundEvent q() {
            return this.s;
        }

        public float Y() {
            return this.o;
        }

        public float n() {
            return this.v;
        }
    }

    public static final class h {
        public final int B;
        public final int h;
        public final double P;
        public final double f;

        public h(int n2, int n3, double d2, double d3) {
            this.B = Math.max(0, n2);
            this.h = Math.max(0, n3);
            this.P = Math.max(0.0, d2);
            this.f = Math.max(0.0, d3);
        }
    }

    private static final class o {
        private final ItemStack L;
        private final int v;
        private final int m;

        private o(ItemStack itemStack, int n2, int n3) {
            this.L = itemStack;
            this.v = n2;
            this.m = n3;
        }




        public ItemStack d() {
            return this.L;
        }

        public int D() {
            return this.v;
        }

        public int X() {
            return this.m;
        }
    }
}

