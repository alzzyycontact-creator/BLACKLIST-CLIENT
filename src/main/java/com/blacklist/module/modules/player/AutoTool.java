/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.automation.AutoToolFactory
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.hit.BlockHitResult
 */
package com.blacklist.module.modules.player;

import com.blacklist.control.InteractionController;
import com.blacklist.loader.ToolSwitch;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.BlockHitResult;

public final class AutoTool
extends Module {
    private static AutoTool f;
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Switch Back", "Restore the previous slot after mining", true));
    private final BooleanSetting P = this.addSetting(new BooleanSetting("Protect Tools", "Avoid tools with only one durability remaining", true));
    private static final boolean G;
    private static Supplier<ToolSwitch> x;
    private static Supplier<ToolSwitch> c;
    private ToolSwitch M;
    private final View n = new View();

    public AutoTool() {
        super("AutoTool", "Switches to the best tool in your hotbar while you mine", Category.PLAYER, -1);
        f = this;
    }

    @Override
    public void onEnable() {
        ToolSwitch toolSwitch = this.v();
        if (toolSwitch != null) {
            toolSwitch.enable(this.n);
        } else {
            BlacklistLog.info("AutoTool", "Tool choice not loaded yet; mining stays manual until the feature arrives", new Object[0]);
        }
        BlacklistLog.info("AutoTool", "AutoTool active: hotbar tools, harvestability, Efficiency and durability protection", new Object[0]);
    }

    @Override
    public void onDisable() {
        ToolSwitch toolSwitch = this.r();
        if (toolSwitch != null) {
            toolSwitch.release(this.n);
        }
    }

    private boolean b() {
        BlockHitResult blockHitResult;
        HitResult hitResult;
        return InteractionController.allowed() && !AutoTool.mc.player.isCreative() && !AutoTool.mc.player.isUsingItem() && AutoTool.mc.options.attackKey.isPressed() && (hitResult = AutoTool.mc.crosshairTarget) instanceof BlockHitResult && (blockHitResult = (BlockHitResult)hitResult).getType() == HitResult$Type.field_1332;
    }

    @Override
    public void onTick() {
        ToolSwitch toolSwitch = this.v();
        if (toolSwitch != null) {
            toolSwitch.tick(this.n);
        }
    }

    public static boolean beforeMine(BlockPos blockPos) {
        AutoTool autoTool = f;
        if (autoTool == null || !autoTool.isRuntimeActive() || InteractionController.automatedInteraction() || !autoTool.b()) {
            return false;
        }
        ToolSwitch toolSwitch = autoTool.v();
        return toolSwitch != null && toolSwitch.beforeMine(autoTool.n, blockPos);
    }

    private ToolSwitch v() {
        if (G) {
            return x == null ? null : x.get();
        }
        if (this.M == null) {
            this.M = null;
        }
        return this.M;
    }

    private ToolSwitch r() {
        return G ? (c == null ? null : c.get()) : this.M;
    }

    public static void useStreamedSwitch(Supplier<ToolSwitch> supplier, Supplier<ToolSwitch> supplier2) {
        if (!G) {
            throw new IllegalStateException("The streamed AutoTool host requires its bootstrap marker");
        }
        x = Objects.requireNonNull(supplier);
        c = Objects.requireNonNull(supplier2);
        BlacklistLog.info("AutoTool", "Streamed tool choice bound", new Object[0]);
    }

    static {
        G = AutoTool.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    private final class View
    implements ToolSwitch.Host {
        private View() {
        }

        @Override
        public boolean restore() {
            return (Boolean)AutoTool.this.j.getValue();
        }

        @Override
        public boolean protect() {
            return (Boolean)AutoTool.this.P.getValue();
        }

        @Override
        public boolean mining() {
            return AutoTool.this.b();
        }
    }
}

