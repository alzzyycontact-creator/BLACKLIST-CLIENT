/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.InteractionGeometry
 *  com.blacklist.loader.CrystalTaps
 *  com.blacklist.loader.CrystalTaps$Host
 *  com.blacklist.loader.CrystalTaps$Tap
 *  com.blacklist.module.modules.combat.CrystalOptimizer
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.InteractionController;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.loader.CrystalTaps;
import com.blacklist.loader.features.combat.sw;
import com.blacklist.loader.features.combat.v;
import com.blacklist.module.modules.combat.CrystalOptimizer;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;

public final class sx
implements CrystalTaps {
    private final v i = new v();
    private boolean l;

    public void placed(BlockPos blockPos, long l5, int n2, int n3) {
        int n4 = ThreadLocalRandom.current().nextInt(n3 + 1);
        this.i.h(blockPos, l5, n2 + n4);
    }

    public boolean isEmpty() {
        return this.i.isEmpty();
    }

    public CrystalTaps.Tap next(CrystalTaps.Host host, ClientPlayerEntity clientPlayerEntity) {
        long l5 = clientPlayerEntity.age;
        int n2 = host.hitWindow();
        String string = null;
        Iterator<BlockPos> iterator = this.i.p().iterator();
        while (iterator.hasNext()) {
            BlockPos blockPos;
            EndCrystalEntity endCrystalEntity = sx.A(blockPos = iterator.next());
            if (this.i.Q(blockPos, endCrystalEntity != null, l5, n2) != v.j.s) continue;
            String string2 = this.rejection(host, clientPlayerEntity, endCrystalEntity);
            if (string2 == null) {
                return new CrystalTaps.Tap(blockPos, endCrystalEntity);
            }
            if (string != null) continue;
            string = string2;
        }
        if (string != null) {
            host.show(string);
        } else if (!this.i.isEmpty()) {
            host.show("Waiting for the crystal");
        }
        return null;
    }

    public void mined(boolean bl) {
        this.l = bl;
    }

    private static EndCrystalEntity A(BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        List<EndCrystalEntity> list = MinecraftClient.getInstance().world.getEntitiesByClass(EndCrystalEntity.class, new Box(blockPos2), endCrystalEntity -> !endCrystalEntity.isRemoved() && endCrystalEntity.getBlockPos().equals(blockPos2));
        return list.isEmpty() ? null : list.getFirst();
    }

    public String rejection(CrystalTaps.Host host, ClientPlayerEntity clientPlayerEntity, EndCrystalEntity endCrystalEntity) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!CombatPortSupport.canAct((MinecraftClient)minecraftClient)) {
            return "Paused";
        }
        if (!CombatPortSupport.handsFree((MinecraftClient)minecraftClient, (ClientPlayerEntity)clientPlayerEntity) || this.l) {
            return "Your hands are busy";
        }
        if (CombatPortSupport.actedThisTick((ClientPlayerEntity)clientPlayerEntity)) {
            return "You already acted this tick";
        }
        ItemStack itemStack = clientPlayerEntity.getMainHandStack();
        if (itemStack.contains(DataComponentTypes.PIERCING_WEAPON) || !itemStack.isItemEnabled(minecraftClient.world.getEnabledFeatures()) || clientPlayerEntity.isBelowMinimumAttackCharge(itemStack, 0)) {
            return "This item cannot hit";
        }
        if (endCrystalEntity.isInvulnerable()) {
            return "This crystal cannot be broken";
        }
        if (!CrystalOptimizer.canBreak((PlayerEntity)clientPlayerEntity)) {
            return "Your hit deals no damage";
        }
        double d2 = InteractionController.effectiveRange((double)host.range());
        if (InteractionGeometry.hit((Vec3d)clientPlayerEntity.getEyePos(), (Vec3d)clientPlayerEntity.getRotationVector(), (Box)endCrystalEntity.getBoundingBox(), (double)d2).isEmpty()) {
            return "Aim at the crystal";
        }
        String string = InteractionController.rejection((Entity)endCrystalEntity, (double)d2, (Vec3d)clientPlayerEntity.getRotationVector());
        if (string != null) {
            return "Blocked by " + string;
        }
        if (host.antiSuicide() && !sw.C(sw.C(clientPlayerEntity, endCrystalEntity.getEntityPos()), Double.MAX_VALUE, clientPlayerEntity.getHealth() + clientPlayerEntity.getAbsorptionAmount())) {
            return "This crystal would kill you";
        }
        return null;
    }

    public long finish(BlockPos blockPos, long l5) {
        long l9 = this.i.n(blockPos, l5);
        this.i.X(blockPos);
        return l9;
    }

    public void clear() {
        this.i.clear();
        this.l = false;
    }
}

