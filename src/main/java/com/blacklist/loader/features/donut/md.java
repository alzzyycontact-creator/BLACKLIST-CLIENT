/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.d;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.loader.features.donut.mt;
import com.blacklist.rig.RigTable;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

@Environment(value=EnvType.CLIENT)
public class md
extends mt {
    public static final int E1 = 0;
    public static final int Ez = 1;
    private static final md EX = new md();
    private static final int[] EP = new int[]{1, 2, 3, 4, 6, 7, 8, 9};
    private static final int[] E8 = new int[]{0, 1, 2, 3, 5, 6, 7, 8};
    private int EC = 0;
    private int E9 = -1;
    private int EW;

    private md() {
    }

    public static md XL() {
        return EX;
    }

    public void Xf() {
        this.G(0);
    }

    public void X4() {
        this.G(1);
    }

    public void X7() {
        this.G(this.EC);
    }

    public void G(int n2) {
        int n3 = md.Y(n2);
        int n4 = this.F(n3);
        if (!md.C(n4)) {
            this.U();
            return;
        }
        this.E9 = n3;
        super.F(n4);
    }

    public int W() {
        return this.EC;
    }

    public void X(int n2) {
        this.EC = md.Y(n2);
    }

    public void Xg() {
        this.EC = this.EC == 1 ? 0 : 1;
    }

    public String D() {
        return this.EC == 1 ? "Even" : "Odd";
    }

    @Override
    public void W(int n2) {
        if (n2 == 1) {
            this.Xf();
        } else if (n2 == 2) {
            this.X4();
        }
    }

    @Override
    public void F(int ... nArray) {
        if (nArray == null || nArray.length == 0) {
            this.U();
            return;
        }
        for (int n2 : nArray) {
            if (n2 != 1 && n2 != 2) continue;
            this.W(n2);
            return;
        }
        this.U();
    }

    @Override
    public void U() {
        this.E9 = -1;
        this.EW = 0;
        super.U();
    }

    @Override
    public void tick(MinecraftClient minecraftClient) {
        int n2;
        if (this.EW > 0) {
            --this.EW;
        }
        if (this.t() == -1 && md.C(n2 = this.F(this.EC))) {
            this.E9 = this.EC;
            super.F(n2);
        }
        super.tick(minecraftClient);
    }

    @Override
    public String pendingLabel() {
        return super.t() == -1 || this.E9 == -1 ? "none" : md.r(this.E9);
    }

    @Override
    public int t() {
        return super.t() == -1 || this.E9 == -1 ? -1 : this.E9 + 1;
    }

    @Override
    public void X(int n2, MapIdComponent mapIdComponent) {
        if (md.C(n2)) {
            super.X(n2, mapIdComponent);
        }
    }

    @Override
    public MapIdComponent d(int n2) {
        return md.C(n2) ? super.d(n2) : null;
    }

    @Override
    public int w(int n2) {
        return md.C(n2) ? super.w(n2) : -1;
    }

    @Override
    public void X(int n2, int n3) {
        if (md.C(n2)) {
            super.X(n2, n3);
        }
    }

    @Override
    public int countTemplates() {
        int n2 = 0;
        for (int n3 : EP) {
            if (this.d(n3) == null) continue;
            ++n2;
        }
        return n2;
    }

    public void Xq() {
        if (d.K().V) {
            this.EW = 40;
        }
    }

    public boolean Xz() {
        return this.EW > 0 || this.v();
    }

    public boolean N(BlockPos blockPos) {
        return !this.Xz() || !Objects.equals(blockPos, this.K(MinecraftClient.getInstance()));
    }

    @Override
    public void v(int n2, int n3, int n4) {
        super.v(n2, n3, n4);
        if (this.y(new MapIdComponent(n4)) >= 1) {
            this.EW = 0;
        }
    }

    @Override
    protected boolean r() {
        return true;
    }

    @Override
    protected boolean G(int n2, int n3) {
        return md.C(n2) && md.C(n3) && !md.o(n2, this.EC) && md.o(n3, this.EC);
    }

    @Override
    protected BlockPos K(MinecraftClient minecraftClient) {
        return mp.c().j(RigTable.ODD_EVEN);
    }

    @Override
    protected int M() {
        return 1;
    }

    @Override
    public int J(int n2) {
        if (!md.C(n2)) {
            return -1;
        }
        return n2 - 1;
    }

    @Override
    protected boolean q(int n2, int n3) {
        return md.C(n3) && n2 == this.J(n3);
    }

    private int F(int n2) {
        Object object;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
        for (int mapIdComponent : EP) {
            if (!md.o(mapIdComponent, n2) || this.d(mapIdComponent) == null) continue;
            arrayList.add(mapIdComponent);
        }
        if (minecraftClient != null && minecraftClient.player != null && (object = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler) {
            Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)object;
            java.util.Iterator<Integer> mapIdIt = arrayList.iterator();
            block1: while (mapIdIt.hasNext()) {
                int n3 = mapIdIt.next();
                MapIdComponent mapIdComponent = this.d(n3);
                if (mapIdComponent == null) continue;
                for (Slot slot : generic3x3ContainerScreenHandler.slots) {
                    MapIdComponent mapIdComponent2;
                    ItemStack itemStack;
                    if (slot == null || slot.inventory instanceof PlayerInventory || (itemStack = slot.getStack()) == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204) || (mapIdComponent2 = itemStack.getComponents().get(DataComponentTypes.field_49646)) == null || mapIdComponent2.comp_2315() != mapIdComponent.comp_2315()) continue;
                    arrayList2.add(n3);
                    continue block1;
                }
            }
            if (!arrayList2.isEmpty()) {
                return (Integer)arrayList2.get(ThreadLocalRandom.current().nextInt(arrayList2.size()));
            }
            return -1;
        }
        if (!arrayList.isEmpty()) {
            return (Integer)arrayList.get(ThreadLocalRandom.current().nextInt(arrayList.size()));
        }
        return -1;
    }

    private static int Y(int n2) {
        return n2 == 1 ? 1 : 0;
    }

    public int[] c() {
        return (int[])E8.clone();
    }

    public int[] g() {
        return (int[])EP.clone();
    }

    private static boolean C(int n2) {
        return n2 >= 1 && n2 <= 9 && n2 != 5;
    }

    private static boolean o(int n2, int n3) {
        return (n2 & 1) == 0 == (md.Y(n3) == 1);
    }

    private int M(MapIdComponent mapIdComponent) {
        if (mapIdComponent == null) {
            return -1;
        }
        for (int n2 : EP) {
            MapIdComponent mapIdComponent2 = this.d(n2);
            if (mapIdComponent2 == null || mapIdComponent2.comp_2315() != mapIdComponent.comp_2315()) continue;
            return n2;
        }
        return -1;
    }

    private static String r(int n2) {
        return md.Y(n2) == 1 ? "Even" : "Odd";
    }
}

