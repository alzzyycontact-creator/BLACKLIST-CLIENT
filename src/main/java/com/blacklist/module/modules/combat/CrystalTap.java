/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.CrystalTapFactory
 *  net.minecraft.util.Hand
 *  net.minecraft.util.ActionResult
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.Items
 *  net.minecraft.block.Blocks
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.InteractionController;
import com.blacklist.loader.CrystalTaps;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class CrystalTap
extends Module {
    private static CrystalTap w;
    private final NumberSetting G = this.addSetting(new NumberSetting("Delay", "Extra ticks to wait once the crystal appears; 0 hits it on the first tick it exists", 0.0, 0.0, 10.0, 1.0));
    private final NumberSetting d = this.addSetting(new NumberSetting("Random Delay", "Adds up to this many more ticks at random to each hit", 0.0, 0.0, 5.0, 1.0));
    private final NumberSetting Y = this.addSetting(new NumberSetting("Hit Window", "Ticks your crosshair has to reach a new crystal before it is left alone", 8.0, 1.0, 40.0, 1.0));
    private final NumberSetting L = this.addSetting(new NumberSetting("Range", "Hit reach in blocks, capped by your real reach", 3.0, 1.0, 6.0, 0.1));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Anti Suicide", "Leave a crystal alone when its blast would kill you", true));
    private static final boolean b;
    private static Supplier<CrystalTaps> F;
    private static Supplier<CrystalTaps> J;
    private CrystalTaps O;
    private final View W = new View();
    private ClientPlayerEntity M;
    private ClientWorld T;
    private BlockPos m;
    private String h = "Place a crystal";
    private String S = "";

    public CrystalTap() {
        super("Crystal Tap", "Hits your crystal the moment it shows up", Category.COMBAT, -1);
        w = this;
    }

    @Override
    public String getStatus() {
        return this.isEnabled() ? this.h : "";
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public static void useStarting(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult) {
        CrystalTap crystalTap = w;
        if (crystalTap == null) {
            return;
        }
        crystalTap.m = null;
        if (!crystalTap.isRuntimeActive() || clientPlayerEntity != CrystalTap.mc.player || InteractionController.automatedInteraction() || !clientPlayerEntity.getStackInHand(hand).isOf(Items.field_8301)) {
            return;
        }
        BlockState blockState = CrystalTap.mc.world.getBlockState(blockHitResult.getBlockPos());
        if (blockState.isOf(Blocks.field_10540) || blockState.isOf(Blocks.field_9987)) {
            crystalTap.m = blockHitResult.getBlockPos().toImmutable();
        }
    }

    public static void useFinished(ActionResult actionResult) {
        CrystalTap crystalTap = w;
        if (crystalTap == null || crystalTap.m == null) {
            return;
        }
        BlockPos blockPos = crystalTap.m;
        crystalTap.m = null;
        if (!crystalTap.isRuntimeActive() || !actionResult.isAccepted()) {
            return;
        }
        CrystalTaps crystalTaps = crystalTap.X();
        if (crystalTaps == null) {
            return;
        }
        crystalTaps.placed(blockPos, CrystalTap.mc.player.age, ((Double)crystalTap.G.getValue()).intValue(), ((Double)crystalTap.d.getValue()).intValue());
        crystalTap.l("Waiting for the crystal");
    }

    public static boolean interceptManualUse() {
        CrystalTap crystalTap = w;
        if (crystalTap == null || !crystalTap.isRuntimeActive()) {
            return false;
        }
        CrystalTaps crystalTaps = crystalTap.J();
        return crystalTaps != null && !crystalTaps.isEmpty() && crystalTap.M == CrystalTap.mc.player && crystalTap.T == CrystalTap.mc.world && crystalTaps.next(crystalTap.W, CrystalTap.mc.player) != null;
    }

    @Override
    public void onTick() {
        CrystalTaps crystalTaps;
        if (!this.isInGame()) {
            this.J2();
            return;
        }
        if (this.M != CrystalTap.mc.player || this.T != CrystalTap.mc.world) {
            this.J2();
            this.M = CrystalTap.mc.player;
            this.T = CrystalTap.mc.world;
        }
        if ((crystalTaps = this.X()) == null) {
            this.J2();
            this.l("Waiting for the feature to load");
            return;
        }
        boolean bl = CrystalTap.mc.interactionManager.isBreakingBlock();
        CrystalTaps.Tap tap = crystalTaps.isEmpty() ? null : crystalTaps.next(this.W, CrystalTap.mc.player);
        crystalTaps.mined(bl);
        if (tap == null) {
            if (crystalTaps.isEmpty()) {
                this.l("Place a crystal");
            }
            return;
        }
        double d = InteractionController.effectiveRange((Double)this.L.getValue());
        InteractionController.requestTracked(this, (Entity)tap.crystal(), d, false, () -> crystalTaps.rejection(this.W, CrystalTap.mc.player, tap.crystal()) == null, 1, () -> this.z(crystalTaps, tap), string -> this.l("Waiting: " + string));
    }

    private void z(CrystalTaps crystalTaps, CrystalTaps.Tap tap) {
        long l = crystalTaps.finish(tap.base(), CrystalTap.mc.player.age);
        this.l("Hit");
        BlacklistLog.debug("CrystalTap", "Hit crystal {} on {}, {} ticks after placing it", tap.crystal().getId(), tap.base().toShortString(), l);
    }

    private CrystalTaps X() {
        if (b) {
            return F == null ? null : F.get();
        }
        if (this.O == null) {
            this.O = null;
        }
        return this.O;
    }

    private CrystalTaps J() {
        return b ? (J == null ? null : J.get()) : this.O;
    }

    public static void useStreamedTaps(Supplier<CrystalTaps> supplier, Supplier<CrystalTaps> supplier2) {
        if (!b) {
            throw new IllegalStateException("The streamed Crystal Tap host requires its bootstrap marker");
        }
        F = Objects.requireNonNull(supplier);
        J = Objects.requireNonNull(supplier2);
    }

    private void l(String string) {
        this.h = string;
        if (string.equals(this.S)) {
            return;
        }
        this.S = string;
        BlacklistLog.debug("CrystalTap", "Status: {}", string);
    }

    private void J2() {
        CrystalTaps crystalTaps = this.J();
        if (crystalTaps != null) {
            crystalTaps.clear();
        }
        InteractionController.cancel(this);
        this.m = null;
        this.M = null;
        this.T = null;
        this.h = "Place a crystal";
    }

    @Override
    public void onEnable() {
        this.J2();
        BlacklistLog.info("CrystalTap", "Enabled; hits your own placed crystals with the native attack on your real look", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.J2();
        BlacklistLog.debug("CrystalTap", "Disabled; tracked placements cleared", new Object[0]);
    }

    static {
        b = CrystalTap.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    private final class View
    implements CrystalTaps.Host {
        private View() {
        }

        @Override
        public int hitWindow() {
            return ((Double)CrystalTap.this.Y.getValue()).intValue();
        }

        @Override
        public double range() {
            return (Double)CrystalTap.this.L.getValue();
        }

        @Override
        public boolean antiSuicide() {
            return (Boolean)CrystalTap.this.D.getValue();
        }

        @Override
        public void show(String string) {
            CrystalTap.this.l(string);
        }
    }
}

