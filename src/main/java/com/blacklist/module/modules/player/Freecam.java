/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.FreecamFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.option.GameOptions
 */
package com.blacklist.module.modules.player;

import com.blacklist.auth.AuthManager;
import com.blacklist.control.CameraState;
import com.blacklist.control.InputBinding;
import com.blacklist.loader.DetachedCamera;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;

public class Freecam
extends Module {
    private final NumberSetting k = this.addSetting(new NumberSetting("Speed", "Detached camera speed", 1.0, 0.1, 50.0, 0.1));
    private final NumberSetting N = this.addSetting(new NumberSetting(this, "Vertical", "Vertical speed multiplier", 1.0, 0.2, 5.0, 0.05){

        @Override
        public String getValueAsString() {
            return String.format(Locale.ROOT, "%.2f", this.getValue());
        }
    });
    private final BooleanSetting T = this.addSetting(new BooleanSetting("Smooth", "Use smooth half-speed camera travel", true));
    private final BooleanSetting l = this.addSetting(new BooleanSetting("Body", "Show your body from the detached camera", true));
    private final BooleanSetting W = this.addSetting(new BooleanSetting("Hands", "Show first-person hands while detached", true));
    private final BooleanSetting n = this.addSetting(new BooleanSetting("Keys Move Body", "Also steer your body with movement keys", false));
    private final BooleanSetting K = this.addSetting(new BooleanSetting("Keep Walking", "Carry movement held when Freecam starts", true));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Scroll Speed", "Adjust camera speed with the mouse wheel", true));
    private final BooleanSetting U = this.addSetting(new BooleanSetting("Reset Scroll Speed", "Keep wheel changes temporary until Freecam ends", true));
    private final NumberSetting w = this.addSetting(new NumberSetting("Chunks", "Client chunk-view radius, within server-provided terrain", 12.0, 2.0, 32.0, 1.0));
    private final ModeSetting F = this.addSetting(new ModeSetting("Activation", "Toggle the module key or keep it held to use Freecam", "Toggle", "Toggle", "Hold"));
    private static Freecam P;
    private boolean h;
    private double c;
    private static final boolean R;
    private static Supplier<DetachedCamera> f;
    private static Supplier<DetachedCamera> H;
    private final DetachedCamera.Host s = new DetachedCamera.Host(){

        @Override
        public MinecraftClient client() {
            return Freecam.getMc();
        }

        @Override
        public double speed() {
            return (Double)Freecam.this.k.getValue();
        }

        @Override
        public double vertical() {
            return (Double)Freecam.this.N.getValue();
        }

        @Override
        public boolean smooth() {
            return (Boolean)Freecam.this.T.getValue();
        }

        @Override
        public boolean keysMoveBody() {
            return (Boolean)Freecam.this.n.getValue();
        }

        @Override
        public boolean keepWalking() {
            return (Boolean)Freecam.this.K.getValue();
        }

        @Override
        public boolean resetScroll() {
            return (Boolean)Freecam.this.U.getValue();
        }

        @Override
        public int chunks() {
            return ((Double)Freecam.this.w.getValue()).intValue();
        }

        @Override
        public double guidedSpeed() {
            return Freecam.this.c;
        }

        @Override
        public String activation() {
            return (String)Freecam.this.F.getValue();
        }
    };
    private final DetachedCamera G;
    private DetachedCamera A = this.G = R ? null : new com.blacklist.loader.features.gameplay.mo();

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.CAMERA;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    public Freecam() {
        super("Freecam", "Lets your camera fly around on its own while your player stays put", Category.PLAYER, -1);
        P = this;
        this.U.visibleWhen(this.M::getValue);
        this.k.onChange(d -> {
            DetachedCamera detachedCamera = this.h();
            if (detachedCamera != null) {
                detachedCamera.resetScroll();
            }
        });
        this.K.onChange(bl -> {
            DetachedCamera detachedCamera = this.h();
            if (!bl.booleanValue() && detachedCamera != null) {
                detachedCamera.clearWalking();
            }
        });
        this.F.onChange(string -> {
            if (this.isHoldMode() || this.h) {
                this.setEnabled(false);
            }
        });
    }

    public boolean isHoldMode() {
        return this.F.is("Hold");
    }

    private DetachedCamera S() {
        DetachedCamera detachedCamera;
        if (!R) {
            return this.G;
        }
        DetachedCamera detachedCamera2 = detachedCamera = f == null ? null : f.get();
        if (detachedCamera != this.A) {
            this.A = detachedCamera;
            if (detachedCamera != null) {
                BlacklistLog.debug("Freecam", "Detached camera attached", new Object[0]);
                detachedCamera.start(this.s);
            }
        }
        return detachedCamera;
    }

    private DetachedCamera h() {
        if (!R) {
            return this.G;
        }
        DetachedCamera detachedCamera = H == null ? null : H.get();
        return detachedCamera != null && detachedCamera == this.A ? detachedCamera : null;
    }

    public static void useStreamedCamera(Supplier<DetachedCamera> supplier, Supplier<DetachedCamera> supplier2) {
        if (!R) {
            throw new IllegalStateException("The streamed Freecam host requires its bootstrap marker");
        }
        f = Objects.requireNonNull(supplier);
        H = Objects.requireNonNull(supplier2);
    }

    public void guide(double d) {
        this.c = Math.clamp(d, 1.0, 40.0);
        BlacklistLog.info("Freecam", "Guided camera speed {} blocks/s; Speed setting stays {}", this.c, this.k.getValue());
    }

    public void endGuide() {
        this.c = 0.0;
    }

    public double guidedSpeed() {
        return this.c;
    }

    private boolean Q() {
        return InputBinding.down(Freecam.getMc().getWindow().getHandle(), this.getKeyBind());
    }

    public boolean activateHeldKey() {
        if (!this.isHoldMode() || !this.Q()) {
            return false;
        }
        this.h = true;
        this.enable();
        return this.isEnabled();
    }

    @Override
    public void enable() {
        if (!this.isHoldMode() || this.h) {
            super.enable();
        }
    }

    @Override
    public void disable() {
        this.h = false;
        super.disable();
    }

    @Override
    public void suspendForDisconnect() {
        if (this.isHoldMode()) {
            this.disable();
        } else {
            super.suspendForDisconnect();
        }
    }

    public static void validateHoldInput() {
        Freecam freecam = P;
        if (freecam == null || !freecam.isHoldMode() || !freecam.isEnabled()) {
            return;
        }
        MinecraftClient minecraftClient = Freecam.getMc();
        DetachedCamera detachedCamera = freecam.h();
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || !minecraftClient.player.isAlive() || minecraftClient.currentScreen != null || minecraftClient.getOverlay() != null || !minecraftClient.isWindowFocused() || !AuthManager.isAuthenticated() || detachedCamera != null && detachedCamera.sessionChanged(minecraftClient) || !freecam.Q()) {
            freecam.setEnabled(false);
        }
    }

    @Override
    public void setKeyBind(int n) {
        if (this.isHoldMode() && n != this.getKeyBind()) {
            this.setEnabled(false);
        }
        super.setKeyBind(n);
    }

    @Override
    public void onEnable() {
        DetachedCamera detachedCamera = this.h();
        if (detachedCamera != null) {
            detachedCamera.start(this.s);
        }
    }

    @Override
    public void onDisable() {
        try {
            DetachedCamera detachedCamera = this.h();
            if (detachedCamera != null) {
                detachedCamera.stop(this.s);
            } else {
                CameraState.release(CameraState.Owner.FREECAM);
            }
        }
        finally {
            this.h = false;
            this.c = 0.0;
        }
    }

    @Override
    public void onTick() {
        Freecam.validateHoldInput();
        if (!this.isRuntimeActive()) {
            return;
        }
        DetachedCamera detachedCamera = this.S();
        if (detachedCamera != null) {
            detachedCamera.tick(this.s);
        }
    }

    public static boolean isActiveCamera() {
        return CameraState.free();
    }

    public static boolean showBody() {
        return P != null && (Boolean)Freecam.P.l.getValue() != false;
    }

    public static boolean showHands() {
        return P != null && (Boolean)Freecam.P.W.getValue() != false;
    }

    public static PlayerInput bodyInput(PlayerInput playerInput) {
        Freecam freecam = P;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (freecam == null || minecraftClient.currentScreen != null || !minecraftClient.isWindowFocused()) {
            return PlayerInput.DEFAULT;
        }
        DetachedCamera detachedCamera = freecam.h();
        return detachedCamera == null ? PlayerInput.DEFAULT : detachedCamera.bodyInput(playerInput, (Boolean)freecam.n.getValue());
    }

    public static Vec2f bodyMoveVector(PlayerInput playerInput) {
        Freecam freecam = P;
        DetachedCamera detachedCamera = freecam == null ? null : freecam.h();
        return detachedCamera == null ? Vec2f.ZERO : detachedCamera.moveVector(playerInput);
    }

    public static Vec3d travelStep(float f, double d, double d2, boolean bl) {
        Freecam freecam = P;
        DetachedCamera detachedCamera = freecam == null ? null : freecam.h();
        return detachedCamera == null ? Vec3d.ZERO : detachedCamera.step(f, Freecam.mappedKeys(), d, d2, bl);
    }

    public static PlayerInput mappedKeys() {
        GameOptions gameOptions = MinecraftClient.getInstance().options;
        return new PlayerInput(gameOptions.forwardKey.isPressed(), gameOptions.backKey.isPressed(), gameOptions.leftKey.isPressed(), gameOptions.rightKey.isPressed(), gameOptions.jumpKey.isPressed(), gameOptions.sneakKey.isPressed(), gameOptions.sprintKey.isPressed());
    }

    public static PlayerInput previewBodyInput() {
        Freecam freecam = P;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (freecam == null || minecraftClient.currentScreen != null || !minecraftClient.isWindowFocused()) {
            return PlayerInput.DEFAULT;
        }
        DetachedCamera detachedCamera = freecam.h();
        return detachedCamera == null ? PlayerInput.DEFAULT : detachedCamera.previewBodyInput(Freecam.mappedKeys(), (Boolean)freecam.n.getValue());
    }

    public static void beforeServerAbilities() {
        if (P == null) {
            return;
        }
        DetachedCamera detachedCamera = P.h();
        if (detachedCamera != null) {
            detachedCamera.serverAbilities();
        }
    }

    public static boolean scroll(double d) {
        Freecam freecam = P;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (freecam == null || !CameraState.free() || (Boolean)freecam.M.getValue() == false && freecam.c <= 0.0 || minecraftClient.currentScreen != null || minecraftClient.getOverlay() != null || !minecraftClient.isWindowFocused()) {
            return false;
        }
        DetachedCamera detachedCamera = freecam.h();
        if (detachedCamera == null) {
            return false;
        }
        if (freecam.c > 0.0) {
            if (!Double.isFinite(d) || d == 0.0) {
                return false;
            }
            freecam.c = detachedCamera.guidedScroll(freecam.c, d);
            BlacklistLog.debug("Freecam", "Wheel guided camera speed={} blocks/s", freecam.c);
            return true;
        }
        if (!detachedCamera.scroll(d, (Double)freecam.k.getValue(), (Boolean)freecam.U.getValue())) {
            return false;
        }
        if (!((Boolean)freecam.U.getValue()).booleanValue()) {
            freecam.k.setValue((Double)freecam.k.getValue() * (d > 0.0 ? 1.2 : 0.8333333333333334));
        }
        BlacklistLog.debug("Freecam", "Wheel camera speed={}", detachedCamera.speed((Double)freecam.k.getValue(), (Boolean)freecam.U.getValue()));
        return true;
    }

    static {
        R = Freecam.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

