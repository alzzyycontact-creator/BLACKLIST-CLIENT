/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.KnifeKind
 *  com.blacklist.loader.KnifeSkins
 *  com.blacklist.loader.KnifeSkins$Look
 *  com.blacklist.module.modules.render.SwordModels
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.control.Swings;
import com.blacklist.loader.KnifeKind;
import com.blacklist.loader.KnifeSkins;
import com.blacklist.loader.features.render.bb;
import com.blacklist.loader.features.render.be;
import com.blacklist.loader.features.render.e;
import com.blacklist.loader.features.render.gn;
import com.blacklist.loader.features.render.go;
import com.blacklist.loader.features.render.j;
import com.blacklist.loader.features.render.rc;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.render.BlacklistLog;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;

public final class o
implements KnifeSkins {
    private final j[] g = new j[]{new j(), new j()};
    private final gn[] I = new gn[]{new gn(), new gn()};
    private final e[] G = new e[]{new e(), new e()};
    private final go[] q = new go[]{new go(), new go()};
    private final bb[] c = new bb[]{new bb(), new bb()};
    private final ItemStack[] T = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY};
    private final ItemStack[] A = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY};
    private final Object[] M = new Object[]{new Object(), new Object()};
    private final Set<String> n = new HashSet<String>();
    private int x = -1;
    private ClientPlayerEntity X;
    private ClientWorld l;

    private static int a(Hand hand) {
        return hand == Hand.field_5808 ? 0 : 1;
    }

    Object b(Hand hand, ItemStack itemStack) {
        int n2 = o.a(hand);
        if (itemStack != this.A[n2]) {
            if (!SwordModels.continues((ItemStack)this.A[n2], (ItemStack)itemStack)) {
                this.M[n2] = new Object();
            }
            this.A[n2] = itemStack;
        }
        return this.M[n2];
    }

    j X(Hand hand) {
        return this.g[o.a(hand)];
    }

    gn J(Hand hand) {
        return this.I[o.a(hand)];
    }

    e b(Hand hand) {
        return this.G[o.a(hand)];
    }

    go H(Hand hand) {
        return this.q[o.a(hand)];
    }

    bb m(Hand hand) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        ClientWorld clientWorld = minecraftClient.world;
        if (clientPlayerEntity != this.X || clientWorld != this.l) {
            for (bb bb2 : this.c) {
                bb2.clear();
            }
            this.X = clientPlayerEntity;
            this.l = clientWorld;
        }
        return this.c[o.a(hand)];
    }

    private void c(int n2) {
        this.g[n2].clear();
        this.I[n2].clear();
        this.G[n2].clear();
        this.q[n2].clear();
        this.c[n2].clear();
    }

    public void clear() {
        for (int i2 = 0; i2 < this.g.length; ++i2) {
            this.c(i2);
        }
        this.T[0] = this.T[1] = ItemStack.EMPTY;
        this.A[0] = this.A[1] = ItemStack.EMPTY;
        this.X = null;
        this.l = null;
        this.x = -1;
    }

    public void forgetSwaps() {
        this.n.clear();
    }

    public void tick(ClientPlayerEntity clientPlayerEntity) {
        boolean bl;
        int n2 = clientPlayerEntity.getInventory().getSelectedSlot();
        boolean bl2 = bl = n2 != this.x;
        if (bl) {
            this.c(0);
            this.x = n2;
        }
        for (Hand hand : Hand.values()) {
            int n3 = o.a(hand);
            ItemStack itemStack = clientPlayerEntity.getStackInHand(hand);
            if (!(itemStack == this.T[n3] || bl && hand == Hand.field_5808)) {
                this.p(clientPlayerEntity, hand, this.T[n3], itemStack);
            }
            if (itemStack != this.T[n3] && !SwordModels.continues((ItemStack)this.T[n3], (ItemStack)itemStack) || !SwordModels.eligible((ItemStack)itemStack)) {
                this.c(n3);
            }
            this.T[n3] = itemStack;
            if (Swings.arm((LivingEntity)clientPlayerEntity) != hand) continue;
            this.g[n3].G();
        }
    }

    private void p(ClientPlayerEntity clientPlayerEntity, Hand hand, ItemStack itemStack, ItemStack itemStack2) {
        if (!SwordModels.eligible((ItemStack)itemStack) || itemStack2.isEmpty()) {
            return;
        }
        boolean bl = SwordModels.borrowsSwordModel((ItemStack)itemStack2);
        if (!bl && SwordModels.eligible((ItemStack)itemStack2)) {
            return;
        }
        String string = Registries.ITEM.getId(itemStack2.getItem()).toString();
        Identifier identifier = itemStack2.get(DataComponentTypes.field_54199);
        if (!this.n.add(String.valueOf((Object)hand) + "|" + string + "|" + String.valueOf(identifier))) {
            return;
        }
        if (bl) {
            BlacklistLog.info((String)"SwordModels", (String)"{} sword swapped to {} drawn with sword model {}; keeping the skin", (Object[])new Object[]{hand, string, identifier});
        } else {
            BlacklistLog.info((String)"SwordModels", (String)"{} sword swapped to {} (item model {}, use {}, using {}); not a sword model, vanilla draws it", (Object[])new Object[]{hand, string, identifier, itemStack2.getUseAction(), clientPlayerEntity.isUsingItem()});
        }
    }

    void c(Hand hand, ItemStack itemStack, KnifeKind knifeKind) {
        String string = Registries.ITEM.getId(itemStack.getItem()).toString();
        if (this.n.add("use|" + String.valueOf((Object)hand) + "|" + string)) {
            BlacklistLog.info((String)"SwordModels", (String)"{} {} is being used ({}); vanilla draws its use pose instead of {}", (Object[])new Object[]{hand, string, itemStack.getUseAction(), knifeKind.label});
        }
    }

    public boolean available(KnifeKind knifeKind) {
        be.P();
        return be.z(knifeKind) != null;
    }

    public boolean inspect(Hand hand, double d2, double d3) {
        return this.X(hand).s(d2, d3);
    }

    public boolean render(AbstractClientPlayerEntity abstractClientPlayerEntity, Hand hand, ItemStack itemStack, float f2, float f3, float f4, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n2, KnifeSkins.Look look) {
        if (!this.available(look.kind())) {
            return false;
        }
        return rc.Y(this, look, abstractClientPlayerEntity, hand, itemStack, f2, f3, f4, matrixStack, orderedRenderCommandQueue, n2);
    }

    public void reload() {
        be.reload();
    }
}

