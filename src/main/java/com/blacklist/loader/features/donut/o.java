/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.util.Hand;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.world.ClientWorld;

public final class o {
    private static ClientWorld w;
    private static final Map<UUID, ItemStack> X;
    private static final List<ItemEntity> o;
    private static final Map<Integer, ItemStack> f;
    private static ItemStack u;
    private static ScreenHandler p;
    private static int Z;

    private static void N(MinecraftClient minecraftClient) {
        if (w == minecraftClient.world) {
            return;
        }
        if (minecraftClient.player != null) {
            for (Map.Entry object : f.entrySet()) {
                if (minecraftClient.player.getInventory().getStack((Integer)object.getKey()) != object.getValue()) continue;
                minecraftClient.player.getInventory().setStack((Integer)object.getKey(), ItemStack.EMPTY);
            }
        }
        if (p != null && p.getCursorStack() == u) {
            p.setCursorStack(ItemStack.EMPTY);
        }
        for (ItemEntity itemEntity : o) {
            itemEntity.discard();
        }
        X.clear();
        o.clear();
        f.clear();
        u = ItemStack.EMPTY;
        p = null;
        w = minecraftClient.world;
    }

    public static ItemStack frameVisual(ItemFrameEntity itemFrameEntity) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        com.blacklist.loader.features.donut.o.N(minecraftClient);
        return itemFrameEntity.getEntityWorld() == w ? X.get(itemFrameEntity.getUuid()) : null;
    }

    public static void E(ItemFrameEntity itemFrameEntity) {
        X.remove(itemFrameEntity.getUuid());
    }

    public static void B(MinecraftClient minecraftClient, ItemFrameEntity itemFrameEntity) {
        com.blacklist.loader.features.donut.o.N(minecraftClient);
        ItemStack itemStack = itemFrameEntity.getHeldItemStack().copy();
        X.put(itemFrameEntity.getUuid(), ItemStack.EMPTY);
        if (!itemStack.isEmpty()) {
            com.blacklist.loader.features.donut.o.G(minecraftClient, itemStack.copyWithCount(1), new Vec3d(itemFrameEntity.getX(), itemFrameEntity.getY(), itemFrameEntity.getZ()).add(0.0, 0.15, 0.0));
        }
    }

    private static void G(MinecraftClient minecraftClient, ItemStack itemStack, Vec3d vec3d) {
        ItemEntity itemEntity = new ItemEntity(minecraftClient.world, vec3d.x, vec3d.y, vec3d.z, itemStack.copy());
        itemEntity.setId(Z--);
        itemEntity.setToDefaultPickupDelay();
        itemEntity.setNeverDespawn();
        minecraftClient.world.addEntity(itemEntity);
        o.add(itemEntity);
    }

    private static int v(MinecraftClient minecraftClient, int n2, int n3) {
        for (int i2 = n2; i2 < n3; ++i2) {
            if (!minecraftClient.player.getInventory().getStack(i2).isEmpty() || f.containsKey(i2)) continue;
            return i2;
        }
        return -1;
    }

    private static void s(MinecraftClient minecraftClient, int n2, ItemStack itemStack) {
        f.put(n2, itemStack);
        minecraftClient.player.getInventory().setStack(n2, itemStack);
    }

    private static int i(ItemStack itemStack, ItemStack itemStack2, int n2) {
        if (!ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2)) {
            return 0;
        }
        int n3 = Math.min(n2, Math.min(itemStack2.getCount(), Math.max(0, itemStack.getMaxCount() - itemStack.getCount())));
        itemStack.increment(n3);
        itemStack2.decrement(n3);
        return n3;
    }

    private static void m(MinecraftClient minecraftClient, ItemStack itemStack, int n2, int n3) {
        int n4;
        ItemStack itemStack2 = f.get(40);
        if (itemStack2 != null && itemStack2 != itemStack && minecraftClient.player.getInventory().getStack(40) == itemStack2) {
            com.blacklist.loader.features.donut.o.i(itemStack2, itemStack, itemStack.getCount());
        }
        for (n4 = n2; n4 < n3 && !itemStack.isEmpty(); ++n4) {
            ItemStack itemStack3 = f.get(n4);
            if (itemStack3 == null || minecraftClient.player.getInventory().getStack(n4) != itemStack3) continue;
            com.blacklist.loader.features.donut.o.i(itemStack3, itemStack, itemStack.getCount());
        }
        while (!itemStack.isEmpty()) {
            n4 = com.blacklist.loader.features.donut.o.v(minecraftClient, n2, n3);
            if (n4 < 0) {
                return;
            }
            int n5 = Math.min(itemStack.getCount(), itemStack.getMaxCount());
            com.blacklist.loader.features.donut.o.s(minecraftClient, n4, itemStack.copyWithCount(n5));
            itemStack.decrement(n5);
        }
    }

    private static void D(MinecraftClient minecraftClient, int n2, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            return;
        }
        f.remove(n2);
        if (minecraftClient.player.getInventory().getStack(n2) == itemStack) {
            minecraftClient.player.getInventory().setStack(n2, ItemStack.EMPTY);
        }
    }

    public static boolean B(MinecraftClient minecraftClient, Hand hand) {
        return minecraftClient.player != null && f.containsKey(hand == Hand.OFF_HAND ? 40 : minecraftClient.player.getInventory().getSelectedSlot());
    }

    public static void tick(MinecraftClient minecraftClient) {
        com.blacklist.loader.features.donut.o.N(minecraftClient);
        if (minecraftClient.world == null || minecraftClient.player == null) {
            return;
        }
        if (!u.isEmpty() && p != minecraftClient.player.currentScreenHandler) {
            com.blacklist.loader.features.donut.o.m(minecraftClient);
        }
        for (Map.Entry<Integer, ItemStack> object : new ArrayList<Map.Entry<Integer, ItemStack>>(f.entrySet())) {
            int n2 = object.getKey();
            ItemStack itemStack = object.getValue();
            ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(n2);
            if (itemStack2 == itemStack) continue;
            if (itemStack2.isEmpty()) {
                minecraftClient.player.getInventory().setStack(n2, itemStack);
                continue;
            }
            f.remove(n2);
            com.blacklist.loader.features.donut.o.m(minecraftClient, itemStack, 0, 36);
            if (itemStack.isEmpty()) continue;
            com.blacklist.loader.features.donut.o.G(minecraftClient, itemStack, new Vec3d(minecraftClient.player.getX(), minecraftClient.player.getY(), minecraftClient.player.getZ()));
        }
        if (!u.isEmpty() && p == minecraftClient.player.currentScreenHandler) {
            if (p.getCursorStack().isEmpty()) {
                p.setCursorStack(u);
            } else if (p.getCursorStack() != u) {
                com.blacklist.loader.features.donut.o.m(minecraftClient);
            }
        }
        Iterator<ItemEntity> iterator = o.iterator();
        while (iterator.hasNext()) {
            ItemEntity itemEntity = (ItemEntity)iterator.next();
            if (itemEntity.isRemoved()) {
                iterator.remove();
                continue;
            }
            if (itemEntity.cannotPickup() || !itemEntity.getBoundingBox().intersects(minecraftClient.player.getBoundingBox().expand(1.0, 0.5, 1.0))) continue;
            ItemStack itemStack3 = itemEntity.getStack().copy();
            int n3 = itemStack3.getCount();
            com.blacklist.loader.features.donut.o.m(minecraftClient, itemStack3, 0, 36);
            int n4 = n3 - itemStack3.getCount();
            if (n4 == 0) continue;
            minecraftClient.getNetworkHandler().onItemPickupAnimation(new ItemPickupAnimationS2CPacket(itemEntity.getId(), minecraftClient.player.getId(), n4));
            if (!itemEntity.isRemoved() && !itemEntity.getStack().isEmpty()) continue;
            itemEntity.discard();
            iterator.remove();
        }
    }

    public static boolean A(MinecraftClient minecraftClient, ItemFrameEntity itemFrameEntity, Hand hand) {
        com.blacklist.loader.features.donut.o.N(minecraftClient);
        if (!itemFrameEntity.getHeldItemStack().isEmpty()) {
            if (!X.containsKey(itemFrameEntity.getUuid()) && !com.blacklist.loader.features.donut.o.B(minecraftClient, hand)) {
                return false;
            }
            itemFrameEntity.setRotation((itemFrameEntity.getRotation() + 1) % 8);
            itemFrameEntity.playSound(itemFrameEntity.getRotateItemSound(), 1.0f, 1.0f);
            return true;
        }
        if (!com.blacklist.loader.features.donut.o.B(minecraftClient, hand)) {
            return X.containsKey(itemFrameEntity.getUuid());
        }
        int n2 = hand == Hand.OFF_HAND ? 40 : minecraftClient.player.getInventory().getSelectedSlot();
        ItemStack itemStack = f.get(n2);
        X.put(itemFrameEntity.getUuid(), itemStack.copyWithCount(1));
        if (itemStack.getCount() == 1) {
            f.remove(n2);
            if (minecraftClient.player.getInventory().getStack(n2) == itemStack) {
                minecraftClient.player.getInventory().setStack(n2, ItemStack.EMPTY);
            }
        } else {
            itemStack.decrement(1);
        }
        itemFrameEntity.playSound(SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, 1.0f, 1.0f);
        return true;
    }

    public static boolean i(MinecraftClient minecraftClient, ItemFrameEntity itemFrameEntity) {
        com.blacklist.loader.features.donut.o.N(minecraftClient);
        X.remove(itemFrameEntity.getUuid());
        return false;
    }

    public static boolean J(MinecraftClient minecraftClient) {
        if (minecraftClient.player == null) {
            return false;
        }
        int n2 = minecraftClient.player.getInventory().getSelectedSlot();
        ItemStack itemStack = f.get(n2);
        ItemStack itemStack2 = f.get(40);
        if (itemStack == null && itemStack2 == null) {
            return false;
        }
        if (itemStack == null && !minecraftClient.player.getMainHandStack().isEmpty() || itemStack2 == null && !minecraftClient.player.getOffHandStack().isEmpty()) {
            return true;
        }
        f.remove(n2);
        f.remove(40);
        minecraftClient.player.getInventory().setStack(n2, ItemStack.EMPTY);
        minecraftClient.player.getInventory().setStack(40, ItemStack.EMPTY);
        if (itemStack != null) {
            com.blacklist.loader.features.donut.o.s(minecraftClient, 40, itemStack);
        }
        if (itemStack2 != null) {
            com.blacklist.loader.features.donut.o.s(minecraftClient, n2, itemStack2);
        }
        return true;
    }

    public static boolean O(MinecraftClient minecraftClient, boolean bl) {
        if (!com.blacklist.loader.features.donut.o.B(minecraftClient, Hand.MAIN_HAND)) {
            return false;
        }
        int n2 = minecraftClient.player.getInventory().getSelectedSlot();
        ItemStack itemStack = f.get(n2);
        ItemStack itemStack2 = itemStack.split(bl ? itemStack.getCount() : 1);
        com.blacklist.loader.features.donut.o.D(minecraftClient, n2, itemStack);
        com.blacklist.loader.features.donut.o.G(minecraftClient, itemStack2, minecraftClient.player.getEyePos().add(minecraftClient.player.getRotationVec(1.0f).multiply(0.3)));
        return true;
    }

    public static void m(MinecraftClient minecraftClient) {
        if (u.isEmpty() || minecraftClient.player == null) {
            return;
        }
        if (p != null && p.getCursorStack() == u) {
            p.setCursorStack(ItemStack.EMPTY);
        }
        com.blacklist.loader.features.donut.o.m(minecraftClient, u, 0, 36);
        if (!u.isEmpty() && minecraftClient.world != null) {
            com.blacklist.loader.features.donut.o.G(minecraftClient, u, new Vec3d(minecraftClient.player.getX(), minecraftClient.player.getY(), minecraftClient.player.getZ()));
        }
        u = ItemStack.EMPTY;
        p = null;
    }

    public static boolean F(MinecraftClient minecraftClient, int n2, int n3, SlotActionType slotActionType) {
        boolean bl;
        if (minecraftClient.player == null) {
            return false;
        }
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        Slot slot = n2 >= 0 && n2 < screenHandler.slots.size() ? screenHandler.getSlot(n2) : null;
        int n4 = slot != null && slot.inventory == minecraftClient.player.getInventory() ? slot.getIndex() : -1;
        ItemStack itemStack = f.get(n4);
        if (itemStack != null && slot.getStack() != itemStack) {
            com.blacklist.loader.features.donut.o.tick(minecraftClient);
            return true;
        }
        boolean bl2 = bl = slotActionType == SlotActionType.SWAP && f.containsKey(n3);
        if (itemStack == null && u.isEmpty() && !bl) {
            ItemStack itemStack2 = null;
            ItemStack itemStack3 = slotActionType == SlotActionType.PICKUP_ALL ? screenHandler.getCursorStack() : (itemStack2 = slot == null ? ItemStack.EMPTY : slot.getStack());
            if (slotActionType == SlotActionType.PICKUP_ALL || slotActionType == SlotActionType.QUICK_MOVE) {
                for (ItemStack itemStack4 : f.values()) {
                    if (!ItemStack.areItemsAndComponentsEqual(itemStack2, itemStack4)) continue;
                    return true;
                }
            }
            return false;
        }
        if (u.isEmpty() && !screenHandler.getCursorStack().isEmpty()) {
            return true;
        }
        if (slotActionType == SlotActionType.PICKUP) {
            if (!u.isEmpty()) {
                if (!(n4 < 0 || n4 >= 36 && n4 != 40 || !slot.getStack().isEmpty() && itemStack == null)) {
                    if (itemStack == null) {
                        com.blacklist.loader.features.donut.o.s(minecraftClient, n4, u.split(n3 == 1 ? 1 : u.getCount()));
                    } else if (ItemStack.areItemsAndComponentsEqual(itemStack, u)) {
                        com.blacklist.loader.features.donut.o.i(itemStack, u, n3 == 1 ? 1 : u.getCount());
                    } else {
                        ItemStack itemStack5 = itemStack;
                        com.blacklist.loader.features.donut.o.s(minecraftClient, n4, u);
                        u = itemStack5;
                    }
                } else if (n2 == -999) {
                    com.blacklist.loader.features.donut.o.G(minecraftClient, u.split(n3 == 1 ? 1 : u.getCount()), minecraftClient.player.getEyePos());
                }
            } else if (itemStack != null && screenHandler.getCursorStack().isEmpty()) {
                u = itemStack.split(n3 == 1 ? (itemStack.getCount() + 1) / 2 : itemStack.getCount());
                com.blacklist.loader.features.donut.o.D(minecraftClient, n4, itemStack);
            }
            if (u.isEmpty()) {
                u = ItemStack.EMPTY;
            }
            screenHandler.setCursorStack(u);
            p = u.isEmpty() ? null : screenHandler;
        } else if (slotActionType == SlotActionType.QUICK_MOVE && itemStack != null) {
            com.blacklist.loader.features.donut.o.m(minecraftClient, itemStack, n4 < 9 ? 9 : 0, n4 < 9 || n4 == 40 ? 36 : 9);
            com.blacklist.loader.features.donut.o.D(minecraftClient, n4, itemStack);
        } else if (!(slotActionType != SlotActionType.SWAP || n4 < 0 || n4 >= 36 && n4 != 40 || n3 < 0 || n3 >= 9 && n3 != 40)) {
            ItemStack itemStack6 = f.get(n3);
            if ((itemStack != null || slot.getStack().isEmpty()) && (itemStack6 != null || minecraftClient.player.getInventory().getStack(n3).isEmpty())) {
                f.remove(n4);
                f.remove(n3);
                minecraftClient.player.getInventory().setStack(n4, ItemStack.EMPTY);
                minecraftClient.player.getInventory().setStack(n3, ItemStack.EMPTY);
                if (itemStack != null) {
                    com.blacklist.loader.features.donut.o.s(minecraftClient, n3, itemStack);
                }
                if (itemStack6 != null) {
                    com.blacklist.loader.features.donut.o.s(minecraftClient, n4, itemStack6);
                }
            }
        } else if (slotActionType == SlotActionType.THROW && itemStack != null) {
            ItemStack itemStack7 = itemStack.split(n3 == 0 ? 1 : itemStack.getCount());
            com.blacklist.loader.features.donut.o.D(minecraftClient, n4, itemStack);
            com.blacklist.loader.features.donut.o.G(minecraftClient, itemStack7, minecraftClient.player.getEyePos());
        }
        return true;
    }

    static {
        X = new HashMap<UUID, ItemStack>();
        o = new ArrayList<ItemEntity>();
        f = new HashMap<Integer, ItemStack>();
        u = ItemStack.EMPTY;
        Z = -1900000000;
    }
}

