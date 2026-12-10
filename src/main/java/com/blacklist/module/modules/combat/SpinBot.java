/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.SpinFactory
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.module.modules.combat;

import com.blacklist.loader.ModelSpin;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class SpinBot
extends Module {
    private static SpinBot r;
    private static final boolean B;
    private static Supplier<ModelSpin> h;
    private final NumberSetting u = this.addSetting(new NumberSetting("Speed", "Model spin speed in degrees per second", 360.0, 15.0, 1440.0, 15.0));
    private final ModeSetting b = this.addSetting(new ModeSetting("Direction", "Model spin direction", "Clockwise", "Clockwise", "Counterclockwise"));
    private ModelSpin P;
    private ModelSpin H;

    public SpinBot() {
        super("Spin Bot", "Spins your player model on your screen only. Where you actually face and move doesn't change", Category.COMBAT, -1);
        r = this;
    }

    public static SpinBot getInstance() {
        return r;
    }

    @Override
    public void onEnable() {
        SpinBot.getMc();
        this.H = this.Z();
        if (this.H != null) {
            this.H.start(this.Z2());
        }
        BlacklistLog.info(this.getName(), "Enabled: client-side model spin at {} degrees/s, {}", this.u.getValue(), this.b.getValue());
    }

    @Override
    public void onDisable() {
        this.H = null;
        BlacklistLog.debug(this.getName(), "Disabled: native model facing restored", new Object[0]);
    }

    @Override
    public void onTick() {
        ModelSpin modelSpin = this.Z();
        if (modelSpin == null) {
            return;
        }
        if (modelSpin != this.H) {
            this.H = modelSpin;
            modelSpin.start(this.Z2());
        }
        modelSpin.tick(((Double)this.u.getValue()).floatValue(), this.b.is("Clockwise"));
    }

    private float Z2() {
        return SpinBot.mc.player == null ? 0.0f : SpinBot.mc.player.bodyYaw;
    }

    public float renderBodyYaw(float f, float f2) {
        ModelSpin modelSpin = this.M();
        return modelSpin == null ? f : modelSpin.bodyYaw(f2);
    }

    public float renderHeadYaw(float f) {
        return this.M() == null ? f : 0.0f;
    }

    private ModelSpin M() {
        if (!this.isRuntimeActive() || mc == null || SpinBot.mc.player == null) {
            return null;
        }
        if (SpinBot.mc.options == null || SpinBot.mc.options.getPerspective().isFirstPerson()) {
            return null;
        }
        Screen screen2 = SpinBot.mc.currentScreen;
        if (screen2 != null && !(screen2 instanceof ChatScreen)) {
            return null;
        }
        ModelSpin modelSpin = this.Z();
        return modelSpin != null && modelSpin == this.H ? modelSpin : null;
    }

    private ModelSpin Z() {
        if (B) {
            return h == null ? null : h.get();
        }
        if (this.P == null) {
            this.P = null;
        }
        return this.P;
    }

    public static void useStreamedSpin(Supplier<ModelSpin> supplier) {
        if (!B) {
            throw new IllegalStateException("The streamed Spin Bot host requires its bootstrap marker");
        }
        h = Objects.requireNonNull(supplier);
    }

    static {
        B = SpinBot.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

