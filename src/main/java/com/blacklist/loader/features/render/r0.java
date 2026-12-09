/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.EmotePlayback
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.emote.EmoteAnimation
 *  com.blacklist.render.emote.EmoteAnimation$Part
 *  com.blacklist.render.emote.EmoteCatalog
 *  com.blacklist.render.emote.EmoteCatalog$Entry
 *  com.blacklist.render.emote.EmoteRenderState
 *  com.blacklist.render.emote.RifleRenderer
 */
package com.blacklist.loader.features.render;

import com.blacklist.control.CameraState;
import com.blacklist.control.Swings;
import com.blacklist.loader.EmotePlayback;
import com.blacklist.loader.features.render.g9;
import com.blacklist.loader.features.render.gj;
import com.blacklist.loader.features.render.wg;
import com.blacklist.loader.features.render.y;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmoteCatalog;
import com.blacklist.render.emote.EmoteRenderState;
import com.blacklist.render.emote.RifleRenderer;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.function.DoubleSupplier;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.network.ClientPlayerEntity;

public final class r0
implements EmotePlayback {
    private static final int B = 3;
    private static final int u = 4;
    private EmoteAnimation b;
    private EmoteCatalog.Entry C;
    private String P = "";
    private int S;
    private int a;
    private boolean H;
    private boolean K;
    /** Ticks after the fade-in during which movement is still considered ours. */
    private static final int GRACE_TICKS = 4;
    private boolean r;
    private Perspective c = Perspective.FIRST_PERSON;
    private Perspective q = Perspective.THIRD_PERSON_BACK;
    private final float[] V = new float[EmoteAnimation.VALUES];
    private float J;
    private int R;
    private Object s;
    private Object m;
    private y I;

    private static MinecraftClient W() {
        return MinecraftClient.getInstance();
    }

    public boolean emoting() {
        return this.b != null;
    }

    public boolean playing() {
        return this.b != null && !this.H;
    }

    public boolean idle() {
        return this.r;
    }

    public String label() {
        return this.P;
    }

    public boolean play(EmoteCatalog.Entry entry, int n2, boolean bl, DoubleSupplier doubleSupplier) {
        if (!this.l(entry, false, bl, doubleSupplier)) {
            return false;
        }
        BlacklistLog.info((String)"Emotes", (String)"Playing {} from slot {} (camera switch={}, prop={})", (Object[])new Object[]{this.P, n2 + 1, this.K ? this.q : "none", entry.prop() == null ? "none" : entry.prop()});
        return true;
    }

    public boolean startIdle(EmoteCatalog.Entry entry) {
        return this.l(entry, true, false, null);
    }

    private boolean l(EmoteCatalog.Entry entry, boolean bl, boolean bl2, DoubleSupplier doubleSupplier) {
        EmoteAnimation emoteAnimation = EmoteCatalog.load((EmoteCatalog.Entry)entry);
        MinecraftClient minecraftClient = r0.W();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (emoteAnimation == null || clientPlayerEntity == null) {
            return false;
        }
        this.b = emoteAnimation;
        this.C = entry;
        this.P = entry.label();
        this.r = bl;
        this.a = 0;
        this.S = 0;
        this.H = false;
        this.s = clientPlayerEntity;
        this.m = minecraftClient.world;
        this.R = clientPlayerEntity.hurtTime;
        this.J = clientPlayerEntity.getYaw();
        if (!bl) {
            this.t(entry, doubleSupplier);
            this.R(entry, bl2);
        }
        return true;
    }

    private void R(EmoteCatalog.Entry entry, boolean bl) {
        boolean bl2;
        GameOptions gameOptions = r0.W().options;
        Perspective perspective = gameOptions.getPerspective();
        Perspective perspective2 = entry.prop() != null ? Perspective.THIRD_PERSON_FRONT : Perspective.THIRD_PERSON_BACK;
        boolean bl3 = this.K && perspective == this.q;
        boolean bl4 = bl2 = perspective.isFirstPerson() || bl3 || entry.prop() != null && perspective == Perspective.THIRD_PERSON_BACK;
        if (!bl || CameraState.owner() != CameraState.Owner.NONE || !bl2 || perspective == perspective2) {
            return;
        }
        if (!bl3) {
            this.c = perspective;
        }
        gameOptions.setPerspective(perspective2);
        this.K = true;
        this.q = perspective2;
    }

    public void stop(String string) {
        if (this.b == null || this.H) {
            return;
        }
        this.H = true;
        this.a = 0;
        if (this.I != null) {
            this.I.l();
        }
        this.g();
        BlacklistLog.info((String)"Emotes", (String)"Stopped {} after {} ticks: {}", (Object[])new Object[]{this.P, this.S, string});
    }

    public void end(String string) {
        if (this.b != null && !this.H) {
            BlacklistLog.info((String)"Emotes", (String)"Stopped {} after {} ticks: {}", (Object[])new Object[]{this.P, this.S, string});
        }
        this.g();
        this.o();
        this.b = null;
        this.C = null;
        this.P = "";
        this.H = false;
        this.r = false;
        this.m = null;
        this.s = null;
    }

    private void t(EmoteCatalog.Entry entry, DoubleSupplier doubleSupplier) {
        this.o();
        if (doubleSupplier.getAsDouble() <= 0.0) {
            return;
        }
        if (r0.W().getSoundManager().get(entry.music()) == null) {
            BlacklistLog.debug((String)"Emotes", (String)"No music for {}: add {} with the emote music resource pack", (Object[])new Object[]{entry.label(), entry.music()});
            return;
        }
        y y2 = new y(entry, doubleSupplier, 4);
        try {
            SoundSystem.PlayResult playResult = r0.W().getSoundManager().play(y2);
            this.I = y2;
            BlacklistLog.debug((String)"Emotes", (String)"Music {} started at {}% volume: {}", (Object[])new Object[]{entry.music(), Math.round(doubleSupplier.getAsDouble() * 100.0), playResult});
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"Emotes", (String)"Emote music failed to start; the dance plays silently, reload resources to retry", (Throwable)runtimeException);
        }
    }

    private void o() {
        if (this.I == null) {
            return;
        }
        y y2 = this.I;
        this.I = null;
        try {
            r0.W().getSoundManager().stop(y2);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"Emotes", (String)"Emote music stop failed; it ends with the sound engine", (Throwable)runtimeException);
        }
    }

    private void g() {
        if (!this.K) {
            return;
        }
        GameOptions gameOptions = r0.W().options;
        if (gameOptions.getPerspective() == this.q) {
            gameOptions.setPerspective(this.c);
        }
        this.K = false;
    }

    public void tick() {
        if (this.b == null) {
            return;
        }
        MinecraftClient minecraftClient = r0.W();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity == null || clientPlayerEntity != this.s || minecraftClient.world != this.m || !clientPlayerEntity.isAlive()) {
            this.end("world or player changed");
            return;
        }
        if (this.H) {
            if (++this.a >= 4) {
                this.end("blend finished");
            }
            return;
        }
        ++this.S;
        if (this.C != null && ("vape".equals(this.C.prop()) || "yart".equals(this.C.prop()))) {
            int tick = this.b.loop ? (int)(this.b.cycle(this.S, 0) * this.b.endTick) : this.S;
            if (tick >= 33 && tick <= 46 && tick % 2 == 0) {
                double angle = Math.toRadians(this.J);
                double dx = -Math.sin(angle), dz = Math.cos(angle);
                int count = "vape".equals(this.C.prop()) ? 3 : 1;
                com.blacklist.loader.WorldSmoke.emoteSmoke(this.C.prop());
                for (int i = 0; i < count; i++) {
                    minecraftClient.particleManager.addParticle(net.minecraft.particle.ParticleTypes.CAMPFIRE_COSY_SMOKE,
                            clientPlayerEntity.getX() + dx * .32, clientPlayerEntity.getY() + clientPlayerEntity.getStandingEyeHeight() - .15,
                            clientPlayerEntity.getZ() + dz * .32, dx * .025, .018, dz * .025);
                }
            }
        }
        String string = this.Y(clientPlayerEntity);
        if (string != null) {
            this.stop(string);
        } else if (this.b.finished(this.S)) {
            this.stop("emote finished");
        }
    }

    private String Y(ClientPlayerEntity clientPlayerEntity) {
        // The first few ticks after starting belong to the blend-in. Interrupting on
        // the very same tick the player releases the wheel key killed almost every
        // emote from the menu, so give the fade a moment before movement cancels it.
        if (this.S <= GRACE_TICKS) {
            return null;
        }
        PlayerInput playerInput = clientPlayerEntity.input.playerInput;
        if (playerInput.forward() || playerInput.backward() || playerInput.left() || playerInput.right()) {
            return "movement input";
        }
        if (playerInput.jump()) {
            return "jump";
        }
        if (playerInput.sneak()) {
            return "sneak";
        }
        int n2 = clientPlayerEntity.hurtTime;
        boolean bl = n2 > this.R;
        this.R = n2;
        if (bl) {
            return "took damage";
        }
        if (Swings.swinging((LivingEntity)clientPlayerEntity) || clientPlayerEntity.isUsingItem()) {
            return "attack or item use";
        }
        if (clientPlayerEntity.hasVehicle() || clientPlayerEntity.isGliding() || clientPlayerEntity.isSwimming() || clientPlayerEntity.isSleeping() || clientPlayerEntity.getAbilities().flying) {
            return "pose changed";
        }
        return null;
    }

    public void extract(PlayerEntityRenderState playerEntityRenderState, float f2, boolean bl, boolean bl2) {
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        if (this.b == null) {
            emoteRenderState.blacklist$setEmoteWeight(0.0f);
            emoteRenderState.blacklist$setEmoteProp(null, 0.0f);
            return;
        }
        float f3 = this.A(f2);
        emoteRenderState.blacklist$setEmoteWeight(f3);
        if (f3 <= 0.0f) {
            return;
        }
        int n2 = this.S;
        float f4 = this.H ? 0.0f : f2;
        this.b.sample(n2, f4, emoteRenderState.blacklist$emoteSample());
        emoteRenderState.blacklist$setEmoteProp(this.C.prop(), this.b.cycle(n2, f4));
        if (!bl) {
            playerEntityRenderState.relativeHeadYaw = 0.0f;
            playerEntityRenderState.pitch = 0.0f;
            return;
        }
        if (bl2) {
            playerEntityRenderState.bodyYaw = this.J;
            playerEntityRenderState.relativeHeadYaw = 0.0f;
            playerEntityRenderState.pitch = 0.0f;
        }
    }

    private float A(float f2) {
        float f3 = Math.min(1.0f, ((float)this.S + (this.H ? 0.0f : f2)) / 3.0f);
        float f4 = this.H ? 1.0f - Math.min(1.0f, ((float)this.a + f2) / 4.0f) : 1.0f;
        float f5 = Math.min(f3, f4);
        return f5 * f5 * (3.0f - 2.0f * f5);
    }

    e N(float f2) {
        float f3;
        if (this.b == null || this.C == null || this.C.prop() == null || this.C.handProp()) {
            return null;
        }
        ClientPlayerEntity clientPlayerEntity = r0.W().player;
        if (clientPlayerEntity == null || clientPlayerEntity != this.s) {
            return null;
        }
        this.b.sample(this.S, this.H ? 0.0f : f2, this.V);
        int n2 = EmoteAnimation.Part.PROP.ordinal() * 10;
        float[] fArray = new float[7];
        for (int i2 = 0; i2 < 7; ++i2) {
            f3 = this.V[n2 + (i2 == 6 ? 7 : i2)];
            fArray[i2] = Float.isNaN(f3) ? (float)(i2 == 6 ? 1 : 0) : f3;
        }
        float f4 = this.H ? Math.min(1.0f, ((float)this.a + f2) / 4.0f) : 0.0f;
        f3 = 1.0f - f4 * f4 * (3.0f - 2.0f * f4);
        return new e(this.C.prop(), clientPlayerEntity.getLerpedPos(f2), this.J, clientPlayerEntity.getScale(), fArray, f3, (float)this.S + (this.H ? 0.0f : f2), this.H ? (float)this.a + f2 : 0.0f, this.H);
    }

    public void clearProps() {
        g9.clear();
    }

    public void prepareProps(float f2, boolean bl) {
        g9.T(bl ? this.N(f2) : null);
    }

    public void renderProps(Render3D render3D, boolean bl) {
        g9.render(render3D, bl);
    }

    public boolean handProp(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n2) {
        try {
            if (com.blacklist.render.emote.YartRenderer.submitArm(playerEntityModel, playerEntityRenderState,
                    net.minecraft.util.Arm.RIGHT, matrixStack, orderedRenderCommandQueue, n2)) return true;
        } catch (RuntimeException ex) {
            BlacklistLog.once("Emotes", "Vape/Yart submission failed; held items stay visible", ex);
        }
        try {
            if (gj.N(playerEntityModel, playerEntityRenderState, matrixStack, orderedRenderCommandQueue, n2)) {
                return true;
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"Emotes", (String)"Cash fan submission failed; held items stay visible", (Throwable)runtimeException);
        }
        try {
            if (RifleRenderer.submit((PlayerEntityModel)playerEntityModel, (PlayerEntityRenderState)playerEntityRenderState, (MatrixStack)matrixStack, (OrderedRenderCommandQueue)orderedRenderCommandQueue, (int)n2)) {
                return true;
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"Emotes", (String)"Rifle submission failed; held items stay visible", (Throwable)runtimeException);
        }
        try {
            if (wg.e(playerEntityModel, playerEntityRenderState, matrixStack, orderedRenderCommandQueue, n2)) {
                return true;
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"Emotes", (String)"Pickaxe submission failed; held items stay visible", (Throwable)runtimeException);
        }
        return false;
    }

    public static final class e {
        private final String a;
        private final Vec3d U;
        private final float N;
        private final float p;
        private final float[] w;
        private final float i;
        private final float l;
        private final float T;
        private final boolean n;

        public e(String string, Vec3d vec3d, float f2, float f3, float[] fArray, float f4, float f5, float f6, boolean bl) {
            this.a = string;
            this.U = vec3d;
            this.N = f2;
            this.p = f3;
            this.w = fArray;
            this.i = f4;
            this.l = f5;
            this.T = f6;
            this.n = bl;
        }




        public String e() {
            return this.a;
        }

        public Vec3d s() {
            return this.U;
        }

        public float G() {
            return this.N;
        }

        public float F() {
            return this.p;
        }

        public float[] d() {
            return this.w;
        }

        public float t() {
            return this.i;
        }

        public float M() {
            return this.l;
        }

        public float N() {
            return this.T;
        }

        public boolean a() {
            return this.n;
        }
    }
}

