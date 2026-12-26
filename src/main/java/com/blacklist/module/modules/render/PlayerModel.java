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
import com.blacklist.render.GlassUi;
import com.blacklist.render.PostEffects;
import com.blacklist.loader.Headwear;
import com.blacklist.render.Render3D;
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
import net.minecraft.client.gui.DrawContext;


import com.blacklist.render.Theme;

public final class PlayerModel
extends Module {
    private static final boolean N = PlayerModel.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<CharacterBody> h;
    private static PlayerModel S;
    private final ModeSetting g = this.addSetting(new CharacterSetting("Character", "Which character replaces your body", "Tung Tung Tung Sahur", CillopsCharacter.choices(PlayerModel.bananaPackaged())));
    private final NumberSetting Y = this.addSetting(new NumberSetting("Scale", "Visual character size", 1.0, 0.5, 2.0, 0.05));
    private final ModeSetting hat = this.addSetting(new ModeSetting("Hat", "Hat worn by the character (same hats as the China Hat module)", "None",
            "None", "Cone", "Crown", "Halo", "Horns", "Poisoned Horns", "Frozen Horns", "Headband", "Ninja Headband", "Flame Headband", "Rainbow Headband"));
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
    private Headwear localHat;
    private boolean localHatTried;
    private static Supplier<Headwear> hatSupplier;
    private final CillopsCharacterBody cillopsBody = new CillopsCharacterBody();

    public static boolean bananaPackaged() {
        return PlayerModel.class.getResource("/assets/blacklist-client/models/player/banana/mesh.bin") != null;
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

    public String previewCharacter() { return isOperational() ? g.getValue() : null; }
    public float previewScale() { return Y.getValue().floatValue(); }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.g, this.Y, this.hat);
    }

    /** The selected hat as a China Hat preview, so the GUI 3D preview and the in-world renderer draw exactly what the Hats module draws. */
    public ChinaHat.Preview hatPreview() {
        if (!this.isOperational()) {
            return null;
        }
        String selected = this.hat.getValue();
        if (selected == null || selected.equals("None")) {
            return null;
        }
        ChinaHat chinaHat = ChinaHat.getInstance();
        if (chinaHat == null) {
            return null;
        }
        for (Setting<?> setting : chinaHat.getSettings()) {
            if (selected.equals(setting.getName()) && setting instanceof BooleanSetting) {
                try {
                    return chinaHat.preview(setting);
                } catch (RuntimeException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    /** The hat currently chosen for the character model ("None" when bare-headed). */
    public String selectedHat() {
        String selected = this.hat.getValue();
        return selected == null ? "None" : selected;
    }

    public void setHat(String name) {
        if (name != null && this.hat.getModes().contains(name)) {
            this.hat.setValue(name);
        }
    }

    /** Preview for any hat by name, whether or not it is currently selected (catalog browsing). */
    public ChinaHat.Preview previewForHat(String name) {
        ChinaHat chinaHat = ChinaHat.getInstance();
        if (chinaHat == null || name == null || name.equals("None")) {
            return null;
        }
        for (Setting<?> setting : chinaHat.getSettings()) {
            if (name.equals(setting.getName()) && setting instanceof BooleanSetting) {
                try {
                    return chinaHat.preview(setting);
                } catch (RuntimeException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    public void prepareHat(float tickDelta) {
        if (com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) {
            return;
        }
        Headwear headwear = this.hatRenderer();
        if (headwear == null) {
            return;
        }
        ChinaHat.Preview preview = this.hatPreview();
        if (preview == null) {
            headwear.clear();
            return;
        }
        headwear.prepare(PlayerModel.wardrobeFor(preview), tickDelta);
    }

    public void renderHat(Render3D render3D) {
        if (PlayerModel.mc.world == null || this.hatPreview() == null
                || com.blacklist.render.vamp.ExpandedVisuals.usesExpanded(this)) {
            return;
        }
        Headwear headwear = this.hatRenderer();
        if (headwear != null) {
            headwear.render(render3D, PlayerModel.mc.world);
        }
    }

    private Headwear hatRenderer() {
        if (!this.localHatTried) {
            this.localHatTried = true;
            try {
                this.localHat = new com.blacklist.loader.features.render.bp();
            } catch (LinkageError | RuntimeException ignored) {
                this.localHat = null;
            }
        }
        if (this.localHat != null) {
            return this.localHat;
        }
        return PlayerModel.N && PlayerModel.hatSupplier != null ? PlayerModel.hatSupplier.get() : null;
    }

    public static void useStreamedHat(Supplier<Headwear> supplier) {
        if (!PlayerModel.N) {
            throw new IllegalStateException("The streamed Player Model hat host requires its bootstrap marker");
        }
        PlayerModel.hatSupplier = Objects.requireNonNull(supplier);
    }

    private static Headwear.Wardrobe wardrobeFor(ChinaHat.Preview preview) {
        boolean cone = preview.accessory() == null && preview.horns() == null && preview.headband() == null
                && preview.model() == null && !preview.dominus();
        return new Headwear.Wardrobe(true, true, true, false,
                cone, preview.top(), preview.rim(), preview.radius(), preview.height(), preview.offset(), 1.0, preview.outline(),
                preview.cap(), 0, 0, preview.radius(), preview.height(), preview.offset(),
                preview.accessory() == null ? List.of() : List.of(preview.accessory()),
                preview.accessory() == null ? 1.0 : preview.radius(),
                preview.accessory() == null ? -1 : preview.top(),
                preview.horns(), preview.dominus(), 0,
                preview.model() == null ? List.of() : List.of(preview.model()),
                preview.headband());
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

    /**
     * Character picker with a visual cue per entry.
     *
     * <p>The Cillops skin files are UV atlases, not portraits, so there is no
     * face to crop for a thumbnail. What they do carry is a distinct palette per
     * character, so each row shows two swatches taken from that character's
     * dominant colours. It reads at a glance (the banana and SpongeBob are
     * yellow, Charizard orange, the Meme Duo blue) without pretending to be a
     * render. Selecting a row updates the main menu preview immediately, which
     * is the live 3D view of the character.
     */
    static final class CharacterSetting
    extends ModeSetting {
        private static final java.util.Map<String, int[]> SWATCH = java.util.Map.ofEntries(
                java.util.Map.entry("Tung Tung Tung Sahur", new int[]{0x4A3320, 0x7A5535}),
                java.util.Map.entry("Banana", new int[]{0xF0C030, 0x906000}),
                java.util.Map.entry("Batman", new int[]{0x2E2E38, 0x55555F}),
                java.util.Map.entry("Bonnie", new int[]{0x6E6E76, 0x3A3A5C}),
                java.util.Map.entry("Breckie Hill", new int[]{0xC08880, 0x6E6E6E}),
                java.util.Map.entry("Charizard", new int[]{0xE07000, 0xC0A090}),
                java.util.Map.entry("Charlie Kirk", new int[]{0xC8C8C8, 0xC09060}),
                java.util.Map.entry("Dancing Banana", new int[]{0xF0C030, 0x906000}),
                java.util.Map.entry("Ghost Azrael", new int[]{0x3A3A44, 0x1A1A34}),
                java.util.Map.entry("Hitler", new int[]{0x8A8A50, 0xC09060}),
                java.util.Map.entry("Juri Han", new int[]{0xC09060, 0x8A2A4A}),
                java.util.Map.entry("Meme Duo", new int[]{0x1080E0, 0x0030A0}),
                java.util.Map.entry("Meme Kid", new int[]{0x4A4A4A, 0x603030}),
                java.util.Map.entry("Rico", new int[]{0xC8C8C8, 0x603000}),
                java.util.Map.entry("Skibidi Toilet", new int[]{0x8A8A8A, 0x300000}),
                java.util.Map.entry("SpongeBob", new int[]{0xF0C000, 0x603000}),
                java.util.Map.entry("Verity", new int[]{0x906030, 0x606000}));

        CharacterSetting(String string, String string2, String string3, String... stringArray) {
            super(string, string2, string3, stringArray);
        }

        @Override public String normalizeStoredValue(String value) {
            return "Cillops Tung Tung Sahur".equals(value) ? "Tung Tung Tung Sahur" : value;
        }

        private static int[] swatch(String label) {
            int[] pair = SWATCH.get(label);
            return pair != null ? pair : new int[]{Theme.MUTED, Theme.HOVER};
        }

        @Override
        public int previewSize() {
            return 16;
        }

        /** Collapsed row: the selected character's swatch beside its name. */
        @Override
        public void drawPreview(DrawContext drawContext, String string, int n, int n2, int n3) {
            int[] pair = CharacterSetting.swatch(string);
            int edge = Math.min(n3, 14);
            GlassUi.round(drawContext, n, n2, edge, edge, 3, pair[0]);
            GlassUi.round(drawContext, n + edge / 2, n2 + edge / 2, edge, edge, 3, pair[1]);
        }

        /** Open list: same swatch on every row, so the palette is scannable. */
        @Override
        public int drawModeIcon(DrawContext drawContext, String string, int n, int n2) {
            int[] pair = CharacterSetting.swatch(string);
            GlassUi.round(drawContext, n, n2, 12, 12, 3, pair[0]);
            GlassUi.round(drawContext, n + 6, n2 + 6, 12, 12, 3, pair[1]);
            return 20;
        }
    }
}
