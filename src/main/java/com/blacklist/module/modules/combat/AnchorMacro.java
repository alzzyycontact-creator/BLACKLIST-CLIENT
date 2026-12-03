/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.AnchorMacroFactory
 *  net.minecraft.world.attribute.EnvironmentAttributes
 *  net.minecraft.block.Blocks
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.hit.BlockHitResult
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.ControlServices;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.loader.AnchorPress;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.AnchorTap;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.BlockHitResult;

public final class AnchorMacro
extends Module {
    private static AnchorMacro n;
    private final NumberSetting J = this.addSetting(new NumberSetting("Delay", "Milliseconds to wait after a slot switch before using the anchor", 0.0, 0.0, 500.0, 5.0));
    private final NumberSetting t = this.addSetting(new NumberSetting("Charge Delay", "Minimum milliseconds between glowstone charges", 0.0, 0.0, 500.0, 5.0));
    private final NumberSetting b = this.addSetting(new NumberSetting("Totem Slot", "Hotbar slot to move to once the anchor is charged", 1.0, 1.0, 9.0, 1.0));
    private final BooleanSetting Q = this.addSetting(new BooleanSetting("Auto Explode", "Detonate the charged anchor from the totem slot", false));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Spam", "Keep working on anchors while Use stays held; off needs a new press for each one", true));
    private static final boolean W;
    private static Supplier<AnchorPress> L;
    private static Supplier<AnchorPress> K;
    private AnchorPress k;
    private final View v = new View();
    private String F = "Hold Use on an anchor";

    public AnchorMacro() {
        super("Anchor Macro", "Hold use on an anchor to charge it, then it switches to your totem slot", Category.COMBAT, -1);
        n = this;
    }

    public static boolean interceptManualUse() {
        AnchorMacro anchorMacro = n;
        if (anchorMacro == null || !anchorMacro.isRuntimeActive() || anchorMacro.j()) {
            return false;
        }
        AnchorPress anchorPress = anchorMacro.H();
        if (anchorPress == null) {
            return false;
        }
        return anchorPress.claimed() || AnchorMacro.mc.options.useKey.isPressed() && anchorMacro.Z() != null;
    }

    @Override
    public String getStatus() {
        return this.F;
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public void onTick() {
        PlacementControl.cancel(this);
        if (!InteractionController.allowed() || !mc.isWindowFocused()) {
            this.n("Anchor interaction suspended");
            return;
        }
        if (this.j()) {
            this.n("AnchorTap handles anchors while it is enabled");
            return;
        }
        if (!AnchorMacro.mc.options.useKey.isPressed()) {
            this.n("Hold Use on an anchor");
            return;
        }
        AnchorPress anchorPress = this.S();
        if (anchorPress == null) {
            this.n("Waiting for the feature to load");
            return;
        }
        anchorPress.tick(this.v, System.currentTimeMillis());
    }

    private BlockHitResult Z() {
        BlockHitResult blockHitResult;
        HitResult hitResult;
        if (!InteractionController.allowed() || !mc.isWindowFocused() || AnchorMacro.mc.player.isUsingItem() || AnchorMacro.mc.player.shouldCancelInteraction() || !((hitResult = AnchorMacro.mc.crosshairTarget) instanceof BlockHitResult) || (blockHitResult = (BlockHitResult)hitResult).getType() != HitResult.Type.BLOCK) {
            return null;
        }
        hitResult = blockHitResult.getBlockPos();
        if (!AnchorMacro.mc.world.getBlockState((BlockPos)hitResult).isOf(Blocks.RESPAWN_ANCHOR) || Boolean.TRUE.equals(AnchorMacro.mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, (BlockPos)hitResult))) {
            return null;
        }
        return blockHitResult;
    }

    private boolean j() {
        AnchorTap anchorTap = ControlServices.module(AnchorTap.class);
        return anchorTap != null && anchorTap.isRuntimeActive();
    }

    private AnchorPress S() {
        if (W) {
            return L == null ? null : L.get();
        }
        if (this.k == null) {
            this.k = null;
        }
        return this.k;
    }

    private AnchorPress H() {
        return W ? (K == null ? null : K.get()) : this.S();
    }

    public static void useStreamedPress(Supplier<AnchorPress> supplier, Supplier<AnchorPress> supplier2) {
        if (!W) {
            throw new IllegalStateException("The streamed Anchor Macro host requires its bootstrap marker");
        }
        L = Objects.requireNonNull(supplier);
        K = Objects.requireNonNull(supplier2);
    }

    private void n(String string) {
        AnchorPress anchorPress = this.H();
        if (anchorPress != null) {
            anchorPress.endPress();
        }
        this.F = string;
    }

    @Override
    public void onEnable() {
        AnchorPress anchorPress = this.H();
        if (anchorPress != null) {
            anchorPress.reset();
        }
        this.n("Hold Use on an anchor");
        BlacklistLog.info("AnchorMacro", "Enabled; totemSlot={}, autoExplode={}, spam={}, delay={}ms, chargeDelay={}ms", ((Double)this.b.getValue()).intValue(), this.Q.getValue(), this.Y.getValue(), ((Double)this.J.getValue()).intValue(), ((Double)this.t.getValue()).intValue());
    }

    @Override
    public void onDisable() {
        PlacementControl.cancel(this);
        this.n("Hold Use on an anchor");
        BlacklistLog.debug("AnchorMacro", "Anchor intents cleared", new Object[0]);
    }

    static {
        W = AnchorMacro.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    private final class View
    implements AnchorPress.Host {
        private View() {
        }

        @Override
        public Module module() {
            return AnchorMacro.this;
        }

        @Override
        public long switchDelay() {
            return Math.round((Double)AnchorMacro.this.J.getValue());
        }

        @Override
        public long chargeDelay() {
            return Math.round((Double)AnchorMacro.this.t.getValue());
        }

        @Override
        public int totemSlot() {
            return ((Double)AnchorMacro.this.b.getValue()).intValue() - 1;
        }

        @Override
        public boolean autoExplode() {
            return (Boolean)AnchorMacro.this.Q.getValue();
        }

        @Override
        public boolean spam() {
            return (Boolean)AnchorMacro.this.Y.getValue();
        }

        @Override
        public BlockHitResult anchorTarget() {
            return AnchorMacro.this.Z();
        }

        @Override
        public void status(String string) {
            AnchorMacro.this.F = string;
        }
    }
}

