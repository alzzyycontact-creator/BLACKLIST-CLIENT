/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.PlayerModelFactory
 *  net.minecraft.client.render.entity.state.EntityRenderState
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.util.Arm
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.text.Text
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.CameraState;
import com.blacklist.loader.CharacterBody;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.CillopsCharacter;
import com.blacklist.render.CillopsCharacterBody;
import com.blacklist.render.PostEffects;
import com.blacklist.render.RenderBatch;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.ClientPlayerEntity;

public final class PlayerModel
extends Module {
    private static final boolean N = PlayerModel.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<CharacterBody> h;
    private static PlayerModel S;
    private final ModeSetting g = this.addSetting(new ModeSetting("Character", "Which character replaces your body", "Tung Tung Tung Sahur", CillopsCharacter.choices(PlayerModel.bananaPackaged())));
    private final NumberSetting Y = this.addSetting(new NumberSetting("Scale", "Visual character size", 1.0, 0.5, 2.0, 0.05));
    private final BooleanSetting G = this.addSetting(new BooleanSetting("Show Timing", "Show CPU model submission timing", false));
    private Object P;
    private Object R;
    private long H;
    private long O;
    private long o;
    private boolean w;
    private LivingEntityRenderState l;
    private int J = -1;
    private final CharacterBody p = N ? null : new com.blacklist.loader.features.render.gt();
    private final CillopsCharacterBody cillopsBody = new CillopsCharacterBody();

    public static boolean bananaPackaged() {
        return PlayerModel.class.getResource("/assets/blacklist/models/player/cillops/dancing_banana.b3d.gz") != null;
    }

    public PlayerModel() {
        super("Player Model", "Shows a character model instead of your player", Category.VISUALS, -1);
        S = this;
        this.g.onChange(string -> {
            this.clear();
            BlacklistLog.debug("PlayerModel", "Character changed to {}", string);
        });
    }

    @Override
    public List<String> getSearchAliases() { return List.of("3D Character"); }

    public static PlayerModel getInstance() {
        return S;
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.g, this.Y);
    }

    public List<Setting<?>> diagnosticSettings() {
        return List.of(this.G);
    }

    private boolean R() {
        return "Banana".equals(this.g.getValue());
    }

    public boolean replacesBody() {
        if (!this.isRuntimeActive() || this.J == PostEffects.resourceGeneration) {
            return false;
        }
        CillopsCharacter character = CillopsCharacter.named(this.g.getValue());
        if (character != null) return this.cillopsBody.ready(character);
        CharacterBody characterBody = this.t();
        return characterBody != null && characterBody.ready(this.R());
    }

    public boolean isModelState(EntityRenderState entityRenderState) {
        return this.replacesBody() && this.l == entityRenderState;
    }

    public void mark(LivingEntityRenderState livingEntityRenderState) {
        this.l = livingEntityRenderState;
    }

    @Override
    public void onEnable() {
        this.clear();
        try {
            CillopsCharacter character = CillopsCharacter.named(this.g.getValue());
            if (character != null) {
                this.cillopsBody.load(character);
            } else {
                CharacterBody characterBody = this.t();
                if (characterBody != null) characterBody.load(this.R(), (Double)this.Y.getValue());
            }
        }
        catch (Exception exception) {
            BlacklistLog.error("PlayerModel", "Mesh stage failed; retaining native body", exception);
            this.setEnabled(false);
        }
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    public void clear() {
        this.w = false;
        this.l = null;
        this.R = null;
        this.P = null;
        this.O = 0L;
        this.o = 0L;
    }

    public void suspendRendering() {
        this.clear();
        this.J = PostEffects.resourceGeneration;
    }

    public void prepare(float f, Vec3d vec3d) {
        this.w = false;
        if (!this.isRuntimeActive() || !this.isInGame() || this.J == PostEffects.resourceGeneration) {
            return;
        }
        CillopsCharacter character = CillopsCharacter.named(this.g.getValue());
        CharacterBody characterBody = character == null ? this.t() : null;
        if (character != null) {
            if (!this.cillopsBody.ready(character)) this.cillopsBody.load(character);
        } else {
            if (characterBody == null) return;
            if (!characterBody.loaded(this.R())) characterBody.load(this.R(), (Double)this.Y.getValue());
        }
        if (!this.replacesBody() || !this.isInGame()) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = PlayerModel.mc.player;
        if (this.P != clientPlayerEntity || this.R != PlayerModel.mc.world) {
            LivingEntityRenderState livingEntityRenderState = this.l;
            this.clear();
            this.l = livingEntityRenderState;
            this.P = clientPlayerEntity;
            this.R = PlayerModel.mc.world;
        }
        if (PlayerModel.mc.options.getPerspective().isFirstPerson() && !CameraState.free()) {
            return;
        }
        if (this.l == null) {
            return;
        }
        long l;
        if (character != null) {
            long start = System.nanoTime();
            // Lean the body briefly while the player's hurt timer is running.
            this.cillopsBody.hurt(clientPlayerEntity.hurtTime > 0 ? 0.16f : 0.0f);
            this.cillopsBody.pose(clientPlayerEntity, this.l, f, vec3d, this.Y.getValue().floatValue());
            l = System.nanoTime() - start;
        } else {
            l = characterBody.pose(this.R(), clientPlayerEntity, this.l, f, vec3d, this.Y.getValue().floatValue());
        }
        if (((Boolean)this.G.getValue()).booleanValue()) {
            this.O += l;
        }
        this.w = true;
    }

    public void render(MatrixStack matrixStack, RenderBatch renderBatch) {
        if (!this.w || !this.replacesBody() || this.P != PlayerModel.mc.player || this.R != PlayerModel.mc.world) {
            return;
        }
        CillopsCharacter character = CillopsCharacter.named(this.g.getValue());
        CharacterBody characterBody = character == null ? this.t() : null;
        if (character == null && characterBody == null) return;
        long l = System.nanoTime();
        try {
            if (character != null) this.cillopsBody.render(matrixStack, renderBatch);
            else characterBody.render(matrixStack, renderBatch, this.R());
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("PlayerModel", "Submission failed; restoring native body", runtimeException);
            this.setEnabled(false);
        }
        if (((Boolean)this.G.getValue()).booleanValue()) {
            this.O += System.nanoTime() - l;
            ++this.o;
            if (System.nanoTime() - this.H > 1000000000L) {
                PlayerModel.mc.player.sendMessage((Text)Text.literal((String)String.format(Locale.ROOT, "%s: %.3f ms CPU/frame", this.g.getValue(), (double)this.O / 1000000.0 / (double)Math.max(1L, this.o))), true);
                this.H = System.nanoTime();
                this.o = 0L;
                this.O = 0L;
            }
        }
    }

    public boolean handPose(EntityRenderState entityRenderState, Arm arm, MatrixStack matrixStack) {
        if (!this.isModelState(entityRenderState) || !this.w) {
            return false;
        }
        CillopsCharacter character = CillopsCharacter.named(this.g.getValue());
        if (character != null) return this.cillopsBody.attach(arm, matrixStack, this.l.baseScale);
        CharacterBody characterBody = this.t();
        if (characterBody == null) return false;
        characterBody.attach(this.R(), this.l, arm, matrixStack);
        return true;
    }

    private CharacterBody t() {
        return N ? (h == null ? null : h.get()) : this.p;
    }

    public static void useStreamedBody(Supplier<CharacterBody> supplier) {
        if (!N) {
            throw new IllegalStateException("The streamed Player Model host requires its bootstrap marker");
        }
        h = Objects.requireNonNull(supplier);
    }
}

