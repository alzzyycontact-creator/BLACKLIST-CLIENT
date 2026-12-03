/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 *  com.blacklist.rig.log.SwapOpenLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.ls;
import com.blacklist.loader.features.donut.mi;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import com.blacklist.rig.log.SwapOpenLog;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.state.State;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.block.AbstractBlock;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;

public final class mb {
    public static final mb R = new mb(true);
    public static final mb e = new mb(false);
    private final boolean O;
    private final ls Z = new ls();
    private final mi A = new mi();
    private final ItemStack[] Y = new ItemStack[5];
    private int[] v = new int[9];
    private final Set<UUID> c = new HashSet<UUID>();
    private final Set<UUID> w = new HashSet<UUID>();
    private final Set<String> H = new HashSet<String>();
    private BlockPos j;
    private ClientWorld B;
    private Generic3x3ContainerScreenHandler U;
    private boolean y;
    private boolean C;
    private int S = 1;
    private int V;
    private String W = "Open the assigned dispenser to detect armor";
    private String f = "";

    private void p(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, String string) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i2 = 0; i2 < 9; ++i2) {
            int n2 = this.Z.y(i2);
            stringBuilder.append(" v").append(i2 + 1).append("->p").append(n2 + 1).append(" real=").append(this.n(generic3x3ContainerScreenHandler.getSlot(n2).getStack())).append(" shown=").append(generic3x3ContainerScreenHandler.getSlot(n2).getStack().isEmpty() ? -1 : this.Z.Z("stock:" + n2, -1));
        }
        String string2 = stringBuilder.toString();
        if (!string.equals("snapshot") || !string2.equals(this.f)) {
            SwapOpenLog.log((String)(this.w() + " " + string + " sync=" + generic3x3ContainerScreenHandler.syncId + string2));
        }
        this.f = string2;
    }

    mb(boolean bl) {
        this.O = bl;
        Arrays.fill(this.Y, ItemStack.EMPTY);
    }

    public static mb active() {
        return mb.R.y ? R : e;
    }

    public static mb b(RigTable rigTable) {
        return rigTable == RigTable.HORSE_RACING ? R : (rigTable == RigTable.ARMOR_GAME ? e : null);
    }

    private RigTable d() {
        return this.O ? RigTable.HORSE_RACING : RigTable.ARMOR_GAME;
    }

    public int k() {
        return this.O ? 3 : 4;
    }

    public boolean A() {
        return this.y;
    }

    public int Z() {
        return this.S;
    }

    public String status() {
        return this.W;
    }

    public String w() {
        return this.O ? "Horse Racing" : "Armor Game";
    }

    public String choiceName(int n2) {
        if (n2 < 1 || n2 > this.k()) {
            return "";
        }
        return this.Y[n2].isEmpty() ? (this.O ? "Horse " + n2 : (new String[]{"", "Helmet", "Chestplate", "Leggings", "Boots"})[n2]) : this.Y[n2].getName().getString();
    }

    public void choose(int n2) {
        if (n2 >= 1 && n2 <= this.k()) {
            this.S = n2;
        }
    }

    public String a() {
        return !this.y ? "1" : (this.S == this.k() ? "off" : Integer.toString(this.S + 1));
    }

    public String U(int n2) {
        if (this.O) {
            return this.choiceName(n2);
        }
        return switch (n2) {
            case 1 -> "Helmet";
            case 2 -> "Chestplate";
            case 3 -> "Leggings";
            case 4 -> "Boots";
            default -> "";
        };
    }

    public void i(boolean bl) {
        if (this.y == bl) {
            return;
        }
        this.y = bl;
        this.b(MinecraftClient.getInstance());
    }

    private boolean T() {
        return this.j != null && !this.Y[1].isEmpty();
    }

    private static boolean d(ItemStack itemStack, ItemStack itemStack2) {
        return !itemStack.isEmpty() && !itemStack2.isEmpty() && itemStack.isOf(itemStack2.getItem()) && Objects.equals(itemStack.get(DataComponentTypes.field_49631), itemStack2.get(DataComponentTypes.field_49631));
    }

    private int n(ItemStack itemStack) {
        for (int i2 = 1; i2 <= this.k(); ++i2) {
            if (!mb.d(itemStack, this.Y[i2])) continue;
            return i2;
        }
        return -1;
    }

    boolean H(ItemStack[] ItemStackArray) {
        int n3;
        Object object;
        int n4;
        Object[] objectArray = new ItemStack[5];
        Arrays.fill(objectArray, ItemStack.EMPTY);
        int[] nArray = new int[9];
        int n5 = 0;
        if (ItemStackArray.length != 9) {
            throw new IllegalArgumentException("Expected nine dispenser slots");
        }
        for (n4 = 0; n4 < 9; ++n4) {
            object = ItemStackArray[n4];
            if (!this.O && ((ItemStack)object).isEmpty()) continue;
            if (((ItemStack)object).getCount() != 1) {
                throw new IllegalArgumentException(this.O ? "Use three horse armor types, three of each (one per slot)" : "Use one helmet, chestplate, leggings and boots");
            }
            if (this.O) {
                if (!Registries.ITEM.getId(((ItemStack)object).getItem()).getPath().endsWith("_horse_armor")) {
                    throw new IllegalArgumentException("Horse Racing requires horse armor");
                }
                for (n3 = 1; n3 <= n5 && !mb.d((ItemStack)object, (ItemStack)objectArray[n3]); ++n3) {
                }
                if (n3 > 3) {
                    throw new IllegalArgumentException("Use exactly three horse armor types");
                }
                n5 = Math.max(n5, n3);
            } else {
                n3 = mb.q((ItemStack)object);
                if (n3 < 1 || !((ItemStack)objectArray[n3]).isEmpty()) {
                    throw new IllegalArgumentException("Use one piece for each armor slot; leave other slots empty");
                }
            }
            objectArray[n3] = ((ItemStack)object).copyWithCount(1);
            nArray[n4] = n3;
        }
        if (this.O) {
            int[] nArray2 = Arrays.stream(nArray).map(n2 -> n2 - 1).toArray();
            mi.P(nArray2);
            int[] counts = new int[4];
            n3 = 1;
            for (int i2 = 1; i2 <= 3; ++i2) {
                counts[i2] = this.n((ItemStack)objectArray[i2]);
                if (counts[i2] >= 1) continue;
                n3 = 0;
            }
            if (n3 != 0) {
                int n6;
                Object[] objectArray2 = new ItemStack[5];
                Arrays.fill(objectArray2, ItemStack.EMPTY);
                for (n6 = 1; n6 <= 3; ++n6) {
                    objectArray2[counts[n6]] = objectArray[n6];
                }
                for (n6 = 0; n6 < 9; ++n6) {
                    nArray[n6] = counts[nArray[n6]];
                }
                objectArray = objectArray2;
            }
        } else {
            for (n4 = 1; n4 <= 4; ++n4) {
                if (!((ItemStack)objectArray[n4]).isEmpty()) continue;
                throw new IllegalArgumentException("Armor Game needs all four armor pieces");
            }
        }
        boolean bl = !Arrays.equals(this.v, nArray);
        for (int i3 = 1; i3 <= this.k(); ++i3) {
            bl |= !ItemStack.areItemsAndComponentsEqual(this.Y[i3], (ItemStack)objectArray[i3]);
        }
        System.arraycopy(objectArray, 0, this.Y, 0, 5);
        this.v = nArray;
        return bl;
    }

    public void v(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, BlockPos blockPos) {
        int n2;
        boolean bl;
        if (minecraftClient == null || minecraftClient.player == null || blockPos == null) {
            return;
        }
        boolean bl2 = bl = this.B != minecraftClient.world || !Objects.equals(this.j, blockPos);
        if (bl) {
            Arrays.fill(this.Y, ItemStack.EMPTY);
            this.v = new int[9];
            this.j = blockPos;
            this.B = minecraftClient.world;
            this.b(minecraftClient);
        }
        this.U = generic3x3ContainerScreenHandler;
        ItemStack[] ItemStackArray = new ItemStack[9];
        for (n2 = 0; n2 < 9; ++n2) {
            ItemStackArray[n2] = generic3x3ContainerScreenHandler.getSlot(n2).getStack();
        }
        n2 = this.T() && this.Z.s() ? 1 : 0;
        for (ItemStack itemStack : ItemStackArray) {
            if (itemStack.isEmpty() || itemStack.getCount() == 1 && this.n(itemStack) >= 1) continue;
            n2 = 0;
        }
        if (n2 != 0) {
            this.z(minecraftClient);
            for (ItemStack itemStack : ItemStackArray) {
                int n3 = this.n(itemStack);
                if (n3 <= 0) continue;
                this.Y[n3] = itemStack.copyWithCount(1);
            }
            this.W = "Refreshed armor; retained displayed slots";
            return;
        }
        try {
            this.H(ItemStackArray);
            this.b(minecraftClient);
            this.U = generic3x3ContainerScreenHandler;
            this.W = "Detected " + (this.O ? "9 horse armor slots" : "4 armor pieces and their slots");
            CardEventLog.game((String)this.w(), (String)this.W);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            int n4 = this.T() ? 1 : 0;
            for (ItemStack itemStack2 : ItemStackArray) {
                if (itemStack2.isEmpty() || itemStack2.getCount() == 1 && this.n(itemStack2) >= 1) continue;
                n4 = 0;
            }
            if (n4 != 0) {
                this.z(minecraftClient);
                for (ItemStack itemStack2 : ItemStackArray) {
                    int n5 = this.n(itemStack2);
                    if (n5 <= 0) continue;
                    this.Y[n5] = itemStack2.copyWithCount(1);
                }
                this.W = "Tracking active round; detected occupied slots";
                return;
            }
            this.W = illegalArgumentException.getMessage();
            Arrays.fill(this.Y, ItemStack.EMPTY);
            this.v = new int[9];
            this.b(minecraftClient);
            CardEventLog.game((String)this.w(), (String)("Not ready: " + this.W));
        }
    }

    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.world == null || this.B != minecraftClient.world) {
            this.j = null;
            this.B = minecraftClient == null ? null : minecraftClient.world;
            Arrays.fill(this.Y, ItemStack.EMPTY);
            this.v = new int[9];
            this.b(minecraftClient);
            return;
        }
        mp mp2 = mp.c();
        if (this.j != null && !Objects.equals(this.j, mp2.j(this.d()))) {
            this.j = null;
            Arrays.fill(this.Y, ItemStack.EMPTY);
            this.v = new int[9];
            this.b(minecraftClient);
        }
        this.z(minecraftClient);
    }

    private void b(MinecraftClient minecraftClient) {
        int n2;
        this.A.reset();
        this.Z.f(this.v);
        this.c.clear();
        this.w.clear();
        this.H.clear();
        this.U = null;
        this.V = ThreadLocalRandom.current().nextInt(2520);
        if (minecraftClient == null || minecraftClient.player == null) {
            return;
        }
        for (n2 = 0; n2 < 38; ++n2) {
            if (this.n(this.A(minecraftClient, n2)) <= 0) continue;
            this.H.add("player:" + n2);
        }
        if (!this.O) {
            for (n2 = 1; n2 <= 4; ++n2) {
                if (minecraftClient.player.getEquippedStack(mb.J(n2)).isEmpty()) continue;
                this.H.add("worn:" + n2);
            }
        }
        if (minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                this.w.add(entity.getUuid());
                if (this.O || !(entity instanceof ArmorStandEntity)) continue;
                ArmorStandEntity armorStandEntity = (ArmorStandEntity)entity;
                for (int i2 = 1; i2 <= 4; ++i2) {
                    if (armorStandEntity.getEquippedStack(mb.J(i2)).isEmpty()) continue;
                    this.H.add("stand:" + String.valueOf(armorStandEntity.getUuid()) + ":" + i2);
                }
            }
        }
    }

    private ItemStack A(MinecraftClient minecraftClient, int n2) {
        return n2 < 36 ? minecraftClient.player.getInventory().getStack(n2) : (n2 == 36 ? minecraftClient.player.currentScreenHandler.getCursorStack() : minecraftClient.player.getOffHandStack());
    }

    private Generic3x3ContainerScreenHandler j(MinecraftClient minecraftClient) {
        mp mp2 = mp.c();
        return minecraftClient != null && minecraftClient.player != null && this.U != null && minecraftClient.player.currentScreenHandler == this.U && mp2.A() == this.U.syncId && mp2.t() == this.d() && Objects.equals(this.j, mp2.Q(mp2.d())) ? this.U : null;
    }

    private ItemStack I(ItemStack itemStack, int n2) {
        return !itemStack.isEmpty() && n2 > 0 && n2 <= this.k() && !this.Y[n2].isEmpty() ? this.Y[n2].copyWithCount(itemStack.getCount()) : itemStack;
    }

    private void M(int n2, int n3) {
        CardEventLog.game((String)this.w(), (String)CardEventLog.outcome((String)this.choiceName(n2), (String)this.choiceName(n3), (boolean)true, (boolean)true));
    }

    public ItemStack P(ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.y || !this.T() || minecraftClient == null || minecraftClient.player == null || itemStack.isEmpty()) {
            return itemStack;
        }
        this.z(minecraftClient);
        for (int i2 = 0; i2 < 38; ++i2) {
            if (itemStack != this.A(minecraftClient, i2)) continue;
            return this.I(itemStack, this.Z.Z("player:" + i2, this.n(itemStack)));
        }
        return itemStack;
    }

    public ItemStack N(ItemEntity itemEntity, ItemStack itemStack) {
        if (!this.y || !this.T()) {
            return itemStack;
        }
        this.z(MinecraftClient.getInstance());
        return this.c.contains(itemEntity.getUuid()) ? this.I(itemStack, this.Z.Z("world:" + String.valueOf(itemEntity.getUuid()), this.n(itemStack))) : itemStack;
    }

    public ItemStack n(MinecraftClient minecraftClient, Slot slot2) {
        if (!this.y || !this.T() || slot2 == null) {
            return null;
        }
        if (!this.O && slot2.inventory == minecraftClient.player.getInventory() && slot2.getIndex() >= 36 && slot2.getIndex() <= 39) {
            ItemStack[] ItemStackArray = this.f(minecraftClient);
            return ItemStackArray == null ? null : ItemStackArray[40 - slot2.getIndex()];
        }
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = this.j(minecraftClient);
        if (generic3x3ContainerScreenHandler == null || slot2.inventory == minecraftClient.player.getInventory() || slot2.getIndex() < 0 || slot2.getIndex() > 8) {
            return null;
        }
        this.z(minecraftClient);
        int n2 = this.Z.y(slot2.getIndex());
        ItemStack itemStack = generic3x3ContainerScreenHandler.getSlot(n2).getStack();
        return this.I(itemStack, this.Z.Z("stock:" + n2, this.n(itemStack)));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean F(MinecraftClient minecraftClient, int n2, int n3, int n4, SlotActionType slotActionType) {
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        int n5;
        if (!this.y || !this.T() || this.C || n3 < 0 || minecraftClient == null || minecraftClient.interactionManager == null) {
            return false;
        }
        if (!this.O && minecraftClient.player != null && minecraftClient.player.currentScreenHandler == minecraftClient.player.playerScreenHandler && n2 == minecraftClient.player.playerScreenHandler.syncId && n3 >= 5 && n3 <= 8) {
            int n6;
            this.z(minecraftClient);
            n5 = n6 = n3 - 4;
            ItemStack itemStack = minecraftClient.player.currentScreenHandler.getCursorStack();
            int n7 = mb.q(itemStack);
            if (!itemStack.isEmpty() && n7 > 0 && n7 != n6 && this.Z.Z("player:36", n7) == n6 && minecraftClient.player.getEquippedStack(mb.J(n7)).isEmpty()) {
                this.C = true;
                try {
                    minecraftClient.interactionManager.clickSlot(n2, n7 + 4, n4, slotActionType, minecraftClient.player);
                }
                finally {
                    this.C = false;
                }
                return true;
            }
            for (int i2 = 1; i2 <= 4; ++i2) {
                if (minecraftClient.player.getEquippedStack(mb.J(i2)).isEmpty() || this.Z.Z("worn:" + i2, i2) != n6) continue;
                n5 = i2;
                break;
            }
            if (n5 != n6) {
                this.C = true;
                try {
                    minecraftClient.interactionManager.clickSlot(n2, n5 + 4, n4, slotActionType, minecraftClient.player);
                }
                finally {
                    this.C = false;
                }
                return true;
            }
            if (!minecraftClient.player.getEquippedStack(mb.J(n6)).isEmpty() && this.Z.Z("worn:" + n6, n6) != n6) {
                return true;
            }
        }
        if ((generic3x3ContainerScreenHandler = this.j(minecraftClient)) == null || generic3x3ContainerScreenHandler.syncId != n2) {
            return false;
        }
        if (n3 >= generic3x3ContainerScreenHandler.slots.size()) {
            return false;
        }
        this.z(minecraftClient);
        if (slotActionType == SlotActionType.QUICK_MOVE && generic3x3ContainerScreenHandler.getSlot((int)n3).inventory == minecraftClient.player.getInventory() && (n5 = this.Z.C("player:" + generic3x3ContainerScreenHandler.getSlot(n3).getIndex())) >= 0 && n5 < 9) {
            if (!generic3x3ContainerScreenHandler.getCursorStack().isEmpty() || !generic3x3ContainerScreenHandler.getSlot(n5).getStack().isEmpty() || generic3x3ContainerScreenHandler.getSlot(n3).getStack().getCount() != 1) {
                return true;
            }
            if (this.O) {
                for (int i3 = 0; i3 < 9; ++i3) {
                    if (!generic3x3ContainerScreenHandler.getSlot(this.Z.y(i3)).getStack().isEmpty()) continue;
                    this.Z.w("player:" + generic3x3ContainerScreenHandler.getSlot(n3).getIndex(), i3);
                    break;
                }
            }
            this.p(generic3x3ContainerScreenHandler, "home-return source=" + n3 + " destination=" + n5);
            this.C = true;
            try {
                int n8 = generic3x3ContainerScreenHandler.getSlot(n3).getIndex();
                if (n8 < 9) {
                    minecraftClient.interactionManager.clickSlot(n2, n5, n8, SlotActionType.SWAP, minecraftClient.player);
                } else {
                    minecraftClient.interactionManager.clickSlot(n2, n3, 40, SlotActionType.SWAP, minecraftClient.player);
                    minecraftClient.interactionManager.clickSlot(n2, n5, 40, SlotActionType.SWAP, minecraftClient.player);
                    minecraftClient.interactionManager.clickSlot(n2, n3, 40, SlotActionType.SWAP, minecraftClient.player);
                }
            }
            finally {
                this.C = false;
            }
            this.z(minecraftClient);
            return true;
        }
        if (n3 > 8) {
            return false;
        }
        n5 = this.Z.y(n3);
        if (n5 == n3) {
            return false;
        }
        this.C = true;
        try {
            minecraftClient.interactionManager.clickSlot(n2, n5, n4, slotActionType, minecraftClient.player);
        }
        finally {
            this.C = false;
        }
        return true;
    }

    public void z(MinecraftClient minecraftClient) {
        String string;
        int n2;
        Object object;
        int n3;
        if (this.C || !this.y || !this.T() || minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            return;
        }
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
        HashSet<String> hashSet = new HashSet<String>();
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = this.j(minecraftClient);
        if (generic3x3ContainerScreenHandler != null) {
            for (n3 = 0; n3 < 9; ++n3) {
                linkedHashMap.put("stock:" + n3, this.n(generic3x3ContainerScreenHandler.getSlot(n3).getStack()));
            }
        }
        for (n3 = 0; n3 < 38; ++n3) {
            object = n3 < 36 ? minecraftClient.player.getInventory().getStack(n3) : (n3 == 36 ? minecraftClient.player.currentScreenHandler.getCursorStack() : minecraftClient.player.getOffHandStack());
            String string2 = "player:" + n3;
            int n4 = this.n((ItemStack)object);
            if (n4 < 0) {
                this.H.remove(string2);
            }
            if (this.H.contains(string2)) continue;
            linkedHashMap.put(string2, n4);
            if (generic3x3ContainerScreenHandler != null) continue;
            hashSet.add(string2);
        }
        if (!this.O) {
            for (n3 = 1; n3 <= 4; ++n3) {
                object = "worn:" + n3;
                int n5 = this.n(minecraftClient.player.getEquippedStack(mb.J(n3)));
                if (n5 < 1) {
                    this.H.remove(object);
                }
                if (this.H.contains(object)) continue;
                linkedHashMap.put((String)object, n5);
            }
        }
        BlockPos blockPos = this.j;
        object = minecraftClient.world.getBlockState(blockPos);
        Vec3d vec3d = Vec3d.ofCenter(blockPos);
        if (((AbstractBlock.AbstractBlockState)object).isOf(Blocks.field_10228) || ((AbstractBlock.AbstractBlockState)object).isOf(Blocks.field_10200)) {
            Direction direction = ((State)object).get(DispenserBlock.FACING);
            vec3d = vec3d.add((double)direction.getOffsetX() * 0.7, (double)direction.getOffsetY() * 0.7, (double)direction.getOffsetZ() * 0.7);
        }
        Iterator<ls.k> iterator = minecraftClient.world.getEntities().iterator();
        while (iterator.hasNext()) {
            Entity entity;
            Entity object2 = iterator.next();
            if (!(object2 instanceof ItemEntity) || (entity = (ItemEntity)object2).isRemoved() || this.n(((ItemEntity)entity).getStack()) <= 0) continue;
            int n4 = n2 = entity.squaredDistanceTo(vec3d) <= 2.25 ? 1 : 0;
            if (!this.w.contains(entity.getUuid()) && (n2 != 0 || entity.squaredDistanceTo(minecraftClient.player) <= 9.0)) {
                this.c.add(entity.getUuid());
            }
            if (!this.c.contains(entity.getUuid())) continue;
            string = "world:" + String.valueOf(entity.getUuid());
            linkedHashMap.put(string, this.n(((ItemEntity)entity).getStack()));
            if (n2 == 0) continue;
            hashSet.add(string);
        }
        if (!this.O) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                if (!(entity instanceof ArmorStandEntity) || !(((Entity)((Object)(iterator = (ArmorStandEntity)entity))).squaredDistanceTo(vec3d) < 9.0)) continue;
                for (n2 = 1; n2 <= 4; ++n2) {
                    string = "stand:" + String.valueOf(((Entity)((Object)iterator)).getUuid()) + ":" + n2;
                    int n5 = this.n(((LivingEntity)((Object)iterator)).getEquippedStack(mb.J(n2)));
                    if (n5 < 1) {
                        this.H.remove(string);
                    }
                    if (this.H.contains(string)) continue;
                    linkedHashMap.put(string, n5);
                    hashSet.add(string);
                }
            }
        }
        if (this.O) {
            this.Z.C(linkedHashMap, hashSet, () -> this.A.t(this.S), this.V, generic3x3ContainerScreenHandler != null);
        } else {
            this.Z.q(linkedHashMap, hashSet, this.S, this.V, generic3x3ContainerScreenHandler != null);
        }
        if (this.O && generic3x3ContainerScreenHandler != null && this.Z.t()) {
            this.A.reset();
        }
        for (ls.k k2 : this.Z.G()) {
            this.M(k2.K(), k2.q());
        }
        if (generic3x3ContainerScreenHandler != null) {
            this.p(generic3x3ContainerScreenHandler, "snapshot");
        }
    }

    private static EquipmentSlot J(int n2) {
        return switch (n2) {
            case 1 -> EquipmentSlot.field_6169;
            case 2 -> EquipmentSlot.field_6174;
            case 3 -> EquipmentSlot.field_6172;
            default -> EquipmentSlot.field_6166;
        };
    }

    private static int q(ItemStack itemStack) {
        EquippableComponent equippableComponent = itemStack.get(DataComponentTypes.field_54196);
        if (equippableComponent == null) {
            return -1;
        }
        for (int i2 = 1; i2 <= 4; ++i2) {
            if (equippableComponent.comp_3174() != mb.J(i2)) continue;
            return i2;
        }
        return -1;
    }

    public ItemStack[] f(MinecraftClient minecraftClient) {
        if (this.O || !this.y || !this.T() || minecraftClient == null || minecraftClient.player == null) {
            return null;
        }
        this.z(minecraftClient);
        Object[] objectArray = new ItemStack[5];
        Arrays.fill(objectArray, ItemStack.EMPTY);
        for (int i2 = 1; i2 <= 4; ++i2) {
            ItemStack itemStack = minecraftClient.player.getEquippedStack(mb.J(i2));
            int n2 = this.Z.Z("worn:" + i2, i2);
            if (itemStack.isEmpty()) continue;
            objectArray[n2] = n2 == i2 ? itemStack : this.I(itemStack, n2);
        }
        return objectArray;
    }

    public ItemStack[] i(ArmorStandEntity armorStandEntity) {
        if (!this.y || this.O || !this.T() || armorStandEntity.squaredDistanceTo(Vec3d.ofCenter(this.j)) > 16.0) {
            return null;
        }
        this.z(MinecraftClient.getInstance());
        Object[] objectArray = new ItemStack[5];
        Arrays.fill(objectArray, ItemStack.EMPTY);
        for (int i2 = 1; i2 <= 4; ++i2) {
            ItemStack itemStack = armorStandEntity.getEquippedStack(mb.J(i2));
            int n2 = this.Z.Z("stand:" + String.valueOf(armorStandEntity.getUuid()) + ":" + i2, i2);
            if (itemStack.isEmpty()) continue;
            objectArray[this.n((ItemStack)itemStack) > 0 ? n2 : i2] = this.n(itemStack) > 0 ? this.I(itemStack, n2) : itemStack;
        }
        return objectArray;
    }

    public EntityHitResult H(ArmorStandEntity armorStandEntity, EntityHitResult entityHitResult) {
        if (this.i(armorStandEntity) == null) {
            return entityHitResult;
        }
        double d2 = (entityHitResult.getPos().y - armorStandEntity.getY()) / (armorStandEntity.isSmall() ? 0.5 : 1.0);
        int n2 = d2 >= 1.6 ? 1 : (d2 >= 0.9 ? 2 : (d2 >= 0.4 ? 3 : 4));
        for (int i2 = 1; i2 <= 4; ++i2) {
            if (armorStandEntity.getEquippedStack(mb.J(i2)).isEmpty() || this.Z.Z("stand:" + String.valueOf(armorStandEntity.getUuid()) + ":" + i2, i2) != n2) continue;
            double d3 = switch (i2) {
                case 1 -> 1.75;
                case 2 -> 1.2;
                case 3 -> 0.65;
                default -> 0.15;
            };
            return new EntityHitResult(armorStandEntity, new Vec3d(entityHitResult.getPos().x, armorStandEntity.getY() + d3 * (armorStandEntity.isSmall() ? 0.5 : 1.0), entityHitResult.getPos().z));
        }
        return entityHitResult;
    }
}

