/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.gui.render.state.special.PlayerSkinGuiElementRenderState
 *  net.minecraft.client.render.RenderLayers
 *  net.minecraft.entity.player.PlayerModelPart
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.VertexConsumerProvider$Immediate
 *  net.minecraft.client.render.OverlayTexture
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.entity.player.SkinTextures
 *  net.minecraft.client.render.entity.model.PlayerCapeModel
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.MenuPlayerModel;
import com.blacklist.gui.menu.MenuPlayerPresentation;
import com.blacklist.cosmetic.BitcoinMesh;
import com.blacklist.loader.Headwear;
import com.blacklist.loader.MenuPicture;
import com.blacklist.loader.WingPair;
import com.blacklist.module.modules.render.Capes;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.HeadlessKorblox;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.render.BitcoinRenderer;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.roblox.KorbloxLook;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.gui.render.state.special.PlayerSkinGuiElementRenderState;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class MenuCosmetics {
    private static final int R = 0xF000F0;
    static final float WING_HALF_SPAN = 1.85f;
    static final float WING_RISE = 0.15f;
    static final float DRAGON_HALF_SPAN = 1.4f;
    static final float DRAGON_RISE = 0.15f;
    private static boolean d;
    private static boolean J;
    private WingPair.MenuWearer S;
    private String m = "";
    private static int y;
    private static Headwear.MenuWearer I;

    static List<ChinaHat.Preview> hats() {
        ChinaHat chinaHat = ChinaHat.getInstance();
        if (chinaHat == null) {
            I = null;
            return List.of();
        }
        List<ChinaHat.Preview> list = chinaHat.menuPreviews();
        d = MenuCosmetics.j("China Hat", d, list.isEmpty() && !chinaHat.previews().isEmpty());
        if (list.isEmpty() && I != null) {
            I = chinaHat.menuWearer(I, 0);
        }
        return list;
    }

    static Wings.Preview wings() {
        Wings wings = Wings.getInstance();
        if (wings == null) {
            return null;
        }
        Wings.Preview preview = wings.menuPreview();
        J = MenuCosmetics.j("Wings", J, preview == null && wings.preview() != null);
        return preview;
    }

    private static boolean j(String string, boolean bl, boolean bl2) {
        if (bl2 != bl) {
            BlacklistLog.info("Menu", bl2 ? "Account model leaves out " + string + "; its implementation is not attached, so the body shows without it" : "Account model wears " + string + " again; its implementation is attached", new Object[0]);
        }
        return bl2;
    }

    static boolean headless() {
        HeadlessKorblox headlessKorblox = HeadlessKorblox.getInstance();
        return headlessKorblox != null && headlessKorblox.previewHeadless() || MenuCosmetics.hats().stream().anyMatch(ChinaHat.Preview::hidesHead);
    }

    static KorbloxLook korblox() {
        HeadlessKorblox headlessKorblox = HeadlessKorblox.getInstance();
        return headlessKorblox == null ? null : headlessKorblox.previewLook();
    }

    static double rise(List<ChinaHat.Preview> list, Wings.Preview preview) {
        double d = 0.0;
        for (ChinaHat.Preview preview2 : list) {
            d = Math.max(d, preview2.rise() + 0.05);
        }
        if (preview != null) {
            d = Math.max(d, (double)((preview.dragon() ? 0.15f : 0.15f) * preview.size()));
        }
        return d;
    }

    static double halfSpan(List<ChinaHat.Preview> list, Wings.Preview preview) {
        double d = 0.0;
        for (ChinaHat.Preview preview2 : list) {
            d = Math.max(d, preview2.radius() + 0.05);
        }
        if (preview != null) {
            d = Math.max(d, (double)((preview.dragon() ? 1.4f : 1.85f) * preview.size()));
        }
        return d;
    }

    static SkinTextures appearance(UUID uUID, SkinTextures skinTextures) {
        Capes capes;
        SkinTextures skinTextures2 = MenuServices.localAppearance(uUID, skinTextures);
        SkinChanger skinChanger = SkinChanger.getInstance();
        if (skinChanger != null) {
            skinTextures2 = skinChanger.preview(skinTextures2);
        }
        return (capes = Capes.getInstance()) == null ? skinTextures2 : capes.preview(skinTextures2);
    }

    static void capePose(PlayerEntityRenderState playerEntityRenderState, MenuPlayerPresentation.Pose pose) {
        float f = pose.walkSpeed() / 4.0f;
        playerEntityRenderState.field_53537 = Math.clamp(f * 300.0f, 0.0f, 150.0f);
        playerEntityRenderState.field_53538 = 0.0f;
        float f2 = pose.walkPosition() * 0.15f;
        float f3 = Math.min(0.1f, f);
        playerEntityRenderState.field_53536 = (float)Math.sin(f2 * 6.0f) * 32.0f * f3;
    }

    static Identifier cape(SkinTextures skinTextures) {
        return skinTextures.comp_1627() != null && MinecraftClient.getInstance().options.isPlayerModelPartEnabled(PlayerModelPart.field_7559) ? skinTextures.comp_1627().comp_3627() : null;
    }

    Frame frame(Identifier identifier, List<ChinaHat.Preview> list, Wings.Preview preview, MenuPlayerPresentation.Pose pose, PlayerCapeModel playerCapeModel) {
        return this.frame(identifier, list, preview, false, null, pose, playerCapeModel);
    }

    Frame frame(Identifier identifier, List<ChinaHat.Preview> list, Wings.Preview preview, boolean bl, KorbloxLook korbloxLook, MenuPlayerPresentation.Pose pose, PlayerCapeModel playerCapeModel) {
        WingPair.MenuFrame menuFrame;
        if (playerCapeModel == null) {
            identifier = null;
        }
        float f = pose.ageInTicks();
        Wings wings = Wings.getInstance();
        WingPair.MenuWearer menuWearer = this.S = wings == null ? null : wings.menuWearer(this.S);
        WingPair.MenuFrame menuFrame2 = this.S == null ? null : (menuFrame = this.S.advance(f, pose.walkSpeed(), preview != null && preview.dragon()));
        if (menuFrame == null) {
            preview = null;
        }
        String string = list.isEmpty() ? "none" : String.join((CharSequence)"+", list.stream().map(ChinaHat.Preview::label).toList());
        String string2 = String.valueOf(identifier == null ? "-" : identifier) + "|" + string + "|" + (preview == null ? "-" : (preview.dragon() ? "dragon" : "luminous")) + "|" + bl + "|" + String.valueOf(korbloxLook == null ? "-" : Integer.valueOf(korbloxLook.legs()));
        if (!string2.equals(this.m)) {
            this.m = string2;
            BlacklistLog.info("Menu", "Account model cosmetics: cape={}, hats={}, wings={}, headless={}, korblox={}", identifier == null ? "none" : identifier, string, preview == null ? "none" : (preview.dragon() ? "Ender Dragon" : "Luminous"), bl, korbloxLook == null ? "none" : (korbloxLook.right() && korbloxLook.left() ? "both legs" : (korbloxLook.right() ? "right leg" : "left leg")));
        }
        if (identifier == null && list.isEmpty() && preview == null && !bl && korbloxLook == null) {
            return null;
        }
        int n = preview == null ? 0 : Wings.primary(preview.first(), preview.second(), (double)f / 20.0);
        int n2 = preview == null ? 0 : Wings.secondary(preview.first(), preview.second(), (double)f / 20.0);
        return new Frame(playerCapeModel, identifier, list, preview, n, n2, preview == null ? null : menuFrame, f, bl, korbloxLook);
    }

    public static void submit(PlayerSkinGuiElementRenderState playerSkinGuiElementRenderState, Matrix4fc matrix4fc, MatrixStack matrixStack, VertexConsumerProvider.Immediate immediate) {
        MenuPlayerModel menuPlayerModel;
        PlayerEntityModel playerEntityModel = playerSkinGuiElementRenderState.comp_4141();
        if (!(playerEntityModel instanceof MenuPlayerModel) || (menuPlayerModel = (MenuPlayerModel)playerEntityModel).cosmetics() == null && menuPlayerModel.extra() == null) {
            return;
        }
        int n = PostEffects.resourceGeneration;
        if (y == n) {
            return;
        }
        Frame frame = menuPlayerModel.cosmetics();
        try {
            if (frame != null) {
                MenuCosmetics.s(menuPlayerModel, frame, matrix4fc, matrixStack, immediate);
            }
            if (menuPlayerModel.extra() != null) {
                menuPlayerModel.extra().submit(matrix4fc, immediate);
            }
        }
        catch (RuntimeException runtimeException) {
            y = n;
            BlacklistLog.error("Menu", "Account model cosmetics submission failed; body only until resource reload", runtimeException);
        }
    }

    private static void s(MenuPlayerModel menuPlayerModel, Frame frame, Matrix4fc matrix4fc, MatrixStack matrixStack, VertexConsumerProvider.Immediate immediate) {
        Object object;
        Wings.Preview preview;
        MenuPicture.Native native_;
        KorbloxLook korbloxLook;
        if (frame.cape() != null) {
            frame.capeModel().method_62110(menuPlayerModel.state());
            frame.capeModel().render(matrixStack, immediate.getBuffer(RenderLayers.entitySolid((Identifier)frame.cape())), 0xF000F0, OverlayTexture.DEFAULT_UV);
            immediate.draw();
        }
        if ((korbloxLook = frame.korblox()) != null) {
            if (korbloxLook.right()) {
                HeadlessKorblox.renderLeg(matrixStack, immediate, menuPlayerModel.rightLeg(), korbloxLook, 0xF000F0, OverlayTexture.DEFAULT_UV, false);
            }
            if (korbloxLook.left()) {
                HeadlessKorblox.renderLeg(matrixStack, immediate, menuPlayerModel.leftLeg(), korbloxLook, 0xF000F0, OverlayTexture.DEFAULT_UV, true);
            }
        }
        MenuPicture.Native native_2 = native_ = (preview = frame.wings()) != null && preview.dragon() && frame.wingFrame() != null ? frame.wingFrame().dragon(preview.size(), preview.dragonColor(), 0xF000F0) : null;
        if (native_ != null) {
            object = new MatrixStack();
            ((MatrixStack)object).peek().copy(matrixStack.peek());
            menuPlayerModel.body().applyTransform((MatrixStack)object);
            native_.emitter().emit(((MatrixStack)object).peek(), immediate.getBuffer(native_.type()));
            immediate.draw();
        }
        object = new Recorder();
        MenuCosmetics.geometry((Recorder)object, menuPlayerModel, new Matrix4f(matrix4fc).invert().mul((Matrix4fc)matrixStack.peek().getPositionMatrix()), frame);
        MatrixStack matrixStack2 = new MatrixStack();
        matrixStack2.peek().getPositionMatrix().set(matrix4fc);
        ((Recorder)object).submit(immediate, matrixStack2);
    }

    static void geometry(Recorder recorder, MenuPlayerModel menuPlayerModel, Matrix4f matrix4f, Frame frame) {
        Wings.Preview preview;
        if (!frame.hats().isEmpty()) {
            MatrixStack hatStack = new MatrixStack();
            hatStack.peek().getPositionMatrix().set((Matrix4fc)matrix4f);
            menuPlayerModel.head().applyTransform(hatStack);
            MenuCosmetics.hats(recorder, matrix4f, hatStack.peek().getPositionMatrix(), frame.hats(), (double)frame.age() / 20.0, MenuCosmetics.T());
        }
        if ((preview = frame.wings()) != null && !preview.dragon() && frame.wingFrame() != null) {
            MatrixStack matrixStack = new MatrixStack();
            matrixStack.peek().getPositionMatrix().set((Matrix4fc)matrix4f);
            menuPlayerModel.body().applyTransform(matrixStack);
            frame.wingFrame().luminous(recorder, matrixStack.peek().getPositionMatrix(), frame.age(), preview.size(), frame.primary(), frame.secondary());
        }
    }

    private static Headwear.MenuWearer T() {
        ChinaHat chinaHat = ChinaHat.getInstance();
        I = chinaHat == null ? null : chinaHat.menuWearer(I, 0);
        return I;
    }

    static Headwear.MenuWearer wearer(Headwear.MenuWearer menuWearer, int n) {
        ChinaHat chinaHat = ChinaHat.getInstance();
        return chinaHat == null ? null : chinaHat.menuWearer(menuWearer, n);
    }

    static void hats(Recorder recorder, Matrix4f matrix4f, Matrix4f matrix4f2, List<ChinaHat.Preview> list, double d, Headwear.MenuWearer menuWearer) {
        ChinaHat chinaHat = ChinaHat.getInstance();
        if (chinaHat != null) {
            chinaHat.drawMenu(recorder, matrix4f, matrix4f2, list, d, menuWearer);
        }
    }

    static {
        y = -1;
    }

    record Frame(PlayerCapeModel capeModel, Identifier cape, List<ChinaHat.Preview> hats, Wings.Preview wings, int primary, int secondary, WingPair.MenuFrame wingFrame, float age, boolean headless, KorbloxLook korblox) {
        float walking() {
            return this.wingFrame == null ? 0.0f : this.wingFrame.walking();
        }
    }

    static interface Extra {
        public void submit(Matrix4fc var1, VertexConsumerProvider.Immediate var2);
    }

    static final class Recorder
    implements MenuPicture {
        private final List<Run> R = new ArrayList<Run>();
        private final List<CoinRun> p = new ArrayList<CoinRun>();
        private final List<MenuPicture.Native> i = new ArrayList<MenuPicture.Native>();
        private final List<MenuPicture.Native> j = new ArrayList<MenuPicture.Native>();
        private final Vector3f g = new Vector3f();
        private ParticleEmitter.Blend F = ParticleEmitter.Blend.ALPHA;
        private ParticleEmitter.Blend N;
        private boolean T;
        private boolean O;
        private float[] t = new float[768];
        private int[] Q = new int[256];
        private int r;

        Recorder() {
        }

        @Override
        public void blend(ParticleEmitter.Blend blend) {
            this.F = blend;
        }

        @Override
        public void solid(boolean bl) {
            this.T = bl;
        }

        @Override
        public Vector3f viewer(Matrix4f matrix4f, Vector3f vector3f) {
            new Matrix4f((Matrix4fc)matrix4f).invert().transformPosition(vector3f.set(0.0f, 0.0f, 1000.0f));
            if (vector3f.z > 0.0f) {
                new Matrix4f((Matrix4fc)matrix4f).invert().transformPosition(vector3f.set(0.0f, 0.0f, -1000.0f));
            }
            return vector3f;
        }

        @Override
        public void coin(int n, Matrix4f matrix4f) {
            this.p.add(new CoinRun(n, matrix4f));
        }

        @Override
        public void submit(MenuPicture.Stage stage, MenuPicture.Native native_) {
            (stage == MenuPicture.Stage.OPAQUE ? this.i : this.j).add(native_);
        }

        @Override
        public void modelVertex(Matrix4f matrix4f, float f, float f2, float f3, int n) {
            matrix4f.transformPosition(f, f2, f3, this.g);
            this.vertex(this.g.x, this.g.y, this.g.z, n);
        }

        @Override
        public void vertex(double d, double d2, double d3, int n) {
            if (this.N != this.F || this.O != this.T) {
                this.W();
                this.N = this.F;
                this.O = this.T;
            }
            if (this.r == this.Q.length) {
                this.Q = Arrays.copyOf(this.Q, this.r * 2);
                this.t = Arrays.copyOf(this.t, this.r * 6);
            }
            this.t[this.r * 3] = (float)d;
            this.t[this.r * 3 + 1] = (float)d2;
            this.t[this.r * 3 + 2] = (float)d3;
            this.Q[this.r++] = n;
        }

        @Override
        public void ribbon(Vec3d vec3d, Vec3d vec3d2, double d, int n, int n2) {
            double d2 = vec3d2.x - vec3d.x;
            double d3 = vec3d2.y - vec3d.y;
            double d4 = vec3d2.z - vec3d.z;
            if (d2 * d2 + d3 * d3 + d4 * d4 < 1.0E-10) {
                return;
            }
            double d5 = Math.hypot(d2, d3);
            double d6 = d5 < 1.0E-8 ? 0.5 : d3 / d5 / 2.0;
            double d7 = d5 < 1.0E-8 ? 0.0 : -d2 / d5 / 2.0;
            this.vertex(vec3d.x + d6 * d, vec3d.y + d7 * d, vec3d.z, n);
            this.vertex(vec3d2.x + d6 * d, vec3d2.y + d7 * d, vec3d2.z, n2);
            this.vertex(vec3d2.x - d6 * d, vec3d2.y - d7 * d, vec3d2.z, n2);
            this.vertex(vec3d.x - d6 * d, vec3d.y - d7 * d, vec3d.z, n);
        }

        List<Vector3f> corners() {
            this.W();
            ArrayList<Vector3f> arrayList = new ArrayList<Vector3f>();
            for (Run run : this.R) {
                for (int i = 0; i < run.colors.length; ++i) {
                    arrayList.add(new Vector3f(run.points[i * 3], run.points[i * 3 + 1], run.points[i * 3 + 2]));
                }
            }
            return arrayList;
        }

        private void W() {
            if (this.N != null && this.r > 0) {
                this.R.add(new Run(this.N, this.O, Arrays.copyOf(this.t, this.r * 3), Arrays.copyOf(this.Q, this.r)));
            }
            this.r = 0;
        }

        void submit(VertexConsumerProvider.Immediate immediate, MatrixStack matrixStack) {
            this.W();
            for (MenuPicture.Native native_ : this.i) {
                native_.emitter().emit(matrixStack.peek(), immediate.getBuffer(native_.type()));
                immediate.draw();
            }
            this.i.clear();
            for (Object object : (Iterator<MenuPicture.Native>)new boolean[]{true, false}) {
                Object object2 = this.R.iterator();
                while (object2.hasNext()) {
                    Run run = object2.next();
                    if (run.solid != object) continue;
                    Object object3 = immediate.getBuffer(run.solid ? Render3D.solidGeometry() : Render3D.geometry(run.blend));
                    for (int i = 0; i < run.colors.length; ++i) {
                        object3.vertex(matrixStack.peek(), run.points[i * 3], run.points[i * 3 + 1], run.points[i * 3 + 2]).color(run.colors[i]);
                    }
                    immediate.draw();
                }
                if (object == false || (object2 = BitcoinRenderer.mesh()) == null) continue;
                for (Object object3 : this.p) {
                    BitcoinRenderer.Coin coin = BitcoinRenderer.COINS.get(((CoinRun)object3).coin());
                    VertexConsumer vertexConsumer = immediate.getBuffer(coin.type());
                    Matrix4f matrix4f = new Matrix4f((Matrix4fc)matrixStack.peek().getPositionMatrix()).mul((Matrix4fc)((CoinRun)object3).transform());
                    float[] fArray = ((BitcoinMesh.Data)object2).vertices();
                    int[] nArray = ((BitcoinMesh.Data)object2).colors();
                    for (int i = 0; i < nArray.length; ++i) {
                        vertexConsumer.vertex((Matrix4fc)matrix4f, fArray[i * 5], fArray[i * 5 + 1], fArray[i * 5 + 2]).texture(fArray[i * 5 + 3], fArray[i * 5 + 4]).color(nArray[i]);
                    }
                    immediate.draw();
                }
            }
            this.R.clear();
            this.p.clear();
            for (MenuPicture.Native native_ : this.j) {
                native_.emitter().emit(matrixStack.peek(), immediate.getBuffer(native_.type()));
                immediate.draw();
            }
            this.j.clear();
        }

        private record CoinRun(int coin, Matrix4f transform) {
        }

        private record Run(ParticleEmitter.Blend blend, boolean solid, float[] points, int[] colors) {
        }
    }
}

