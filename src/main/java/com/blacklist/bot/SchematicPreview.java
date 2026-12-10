/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.texture.NativeImage
 *  net.minecraft.client.texture.NativeImageBackedTexture
 *  net.minecraft.client.texture.AbstractTexture
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.model.BlockStateModel
 *  net.minecraft.client.render.model.BlockModelPart
 *  net.minecraft.util.Util
 *  net.minecraft.world.BlockView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.block.BlockState
 *  net.minecraft.world.EmptyBlockView
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.resource.Resource
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.block.MapColor
 *  net.minecraft.util.math.random.Random
 *  net.minecraft.client.render.model.BakedQuad
 */
package com.blacklist.bot;

import com.blacklist.bot.AutoBuilder;
import com.blacklist.bot.Schematic;
import com.blacklist.bot.SchematicStates;
import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.component.Component;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.util.Util;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.render.model.BakedQuad;

public final class SchematicPreview
extends Component {
    static final int UP = 0;
    static final int NORTH = 1;
    static final int SOUTH = 2;
    static final int EAST = 3;
    static final int WEST = 4;
    static final int[] LEFT = new int[]{2, 3, 1, 4};
    static final int[] RIGHT = new int[]{3, 1, 4, 2};
    private static final int[] q = new int[]{100, 80, 64};
    static final int MAX_GRID = 2000000;
    static final int AREA = 104;
    static final int PAD = 6;
    static final int CAPTION = 14;
    static final int EMPTY_HEIGHT = 46;
    private static final int z = -6643287;
    private static final int A = -2630430;
    static final int CLEAR = -4598820;
    private static final Identifier f = Identifier.of((String)"blacklist-client", (String)"auto_builder/schematic_preview");
    private static int w;
    private static Object d;
    private static Object p;
    private static Image h;
    private static CompletableFuture<Image> m;
    private static boolean E;
    private final AutoBuilder r;
    private int W;
    private static final Map<Identifier, Optional<int[]>> S;
    private static Schematic a;
    private static boolean n;
    private static final Direction[] F;

    public SchematicPreview(AutoBuilder autoBuilder) {
        this.r = autoBuilder;
        this.height = 46;
    }

    @Override
    public void bounds(int n, int n2, int n3) {
        super.bounds(n, n2, n3);
        this.height = this.W > 0 ? this.W : (this.r.previewSchematic() == null ? 46 : 130);
    }

    public void pane(int n, int n2, int n3, int n4) {
        this.W = Math.max(0, n4);
        this.bounds(n, n2, n3);
        this.visible = n3 > 0 && n4 > 0;
    }

    private int X() {
        return this.W > 0 ? Math.max(24, this.W - 12 - 42 - 4) : 104;
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        int n3;
        Key key;
        Object object;
        boolean bl;
        Schematic schematic = this.r.previewSchematic();
        int n4 = this.X();
        if (schematic == null) {
            String string;
            SchematicPreview.s();
            int n5 = FontManager.Role.BODY.height();
            String string2 = string = this.W > 0 ? "Choose a file under Schematic" : "Choose a file in the list above";
            if (this.W > 0) {
                int n6 = this.y + this.height / 2 - n5;
                this.s(drawContext, this.r.previewEmpty(), n6, -2630430, FontManager.Role.BODY);
                this.s(drawContext, string, n6 + n5 + 4, -6643287, FontManager.Role.HELP);
                return;
            }
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.r.previewEmpty(), this.width - 12, FontManager.Role.BODY), this.x + 6 + 2, this.y + 6 + 2, -2630430, FontManager.Role.BODY);
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string, this.width - 12, FontManager.Role.HELP), this.x + 6 + 2, this.y + 6 + 6 + n5, -6643287, FontManager.Role.HELP);
            return;
        }
        int n7 = Math.max(1, this.width - 12);
        double d = Math.max(1, MinecraftClient.getInstance().getWindow().getScaleFactor());
        Key key2 = new Key(schematic, w, (int)Math.round((double)n7 * d), (int)Math.round((double)n4 * d));
        SchematicPreview.S(key2, schematic);
        String string = schematic.sizeX() + " x " + schematic.sizeY() + " x " + schematic.sizeZ() + ", " + String.format(Locale.ROOT, "%,d", schematic.size()) + " blocks";
        String string3 = schematic.name() + ", " + string;
        boolean bl2 = bl = h != null && (object = SchematicPreview.d) instanceof Key && (key = (Key)object).schematic() == schematic;
        if (this.W > 0) {
            int n8;
            int n9 = bl ? (int)Math.round((double)h.width() / d) : 0;
            int n10 = n8 = bl ? (int)Math.round((double)h.height() / d) : 14;
            if (bl && h.group() > 1) {
                string = string + ", 1 cube is " + h.group();
            }
            int n11 = 48;
            int n12 = this.y + Math.max(6, (this.height - n8 - n11) / 2);
            if (bl) {
                drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, f, this.x + (this.width - n9) / 2, n12, 0.0f, 0.0f, n9, n8, h.width(), h.height(), h.width(), h.height());
            } else {
                this.s(drawContext, "Drawing the preview", n12, -6643287, FontManager.Role.HELP);
            }
            int n13 = n12 + n8 + 6;
            this.s(drawContext, schematic.name(), n13, -2630430, FontManager.Role.BODY);
            this.s(drawContext, string, n13 + 14, -6643287, FontManager.Role.HELP);
            this.s(drawContext, "Click to turn", n13 + 28, -6643287, FontManager.Role.HELP);
            return;
        }
        if (bl) {
            int n14 = (int)Math.round((double)h.width() / d);
            int n15 = (int)Math.round((double)h.height() / d);
            n3 = this.x + 6 + (n7 - n14) / 2;
            int n16 = this.y + 6 + (n4 - n15) / 2;
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, f, n3, n16, 0.0f, 0.0f, n14, n15, h.width(), h.height(), h.width(), h.height());
            if (h.group() > 1) {
                string3 = string3 + ", 1 cube is " + h.group() + " blocks";
            }
        } else {
            FontManager.uiDraw(drawContext, "Drawing the preview", this.x + 6 + 2, this.y + 6 + 52 - 4, -6643287, FontManager.Role.HELP);
        }
        int n17 = this.y + 6 + 104 + 3;
        String string4 = "Click to turn";
        n3 = FontManager.uiWidth(string4, FontManager.Role.HELP);
        FontManager.uiDraw(drawContext, FontManager.uiEllipsis(string3, Math.max(1, this.width - 18 - n3), FontManager.Role.HELP), this.x + 6 + 2, n17, -2630430, FontManager.Role.HELP);
        FontManager.uiDraw(drawContext, string4, this.x + this.width - 6 - n3, n17, -6643287, FontManager.Role.HELP);
    }

    private void s(DrawContext drawContext, String string, int n, int n2, FontManager.Role role) {
        String string2 = FontManager.uiEllipsis(string, Math.max(1, this.width - 12), role);
        FontManager.uiDraw(drawContext, string2, this.x + (this.width - FontManager.uiWidth(string2, role)) / 2, n, n2, role);
    }

    @Override
    public boolean click(double d, double d2, int n) {
        if (n != 0 || this.r.previewSchematic() == null || !this.contains(d, d2)) {
            return false;
        }
        w = (w + 1) % 4;
        GuiSounds.play(GuiSounds.Cue.CLICK);
        return true;
    }

    private static void S(Key key, Schematic schematic) {
        Object object;
        if (m != null && m.isDone()) {
            object = null;
            try {
                object = m.join();
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.warn("Auto Builder", "Schematic preview failed: {}", runtimeException.toString());
            }
            if (object != null && ((Image)object).width() > 0 && ((Image)object).height() > 0) {
                SchematicPreview.O((Image)object, p);
            } else {
                h = null;
                d = p;
            }
            m = null;
        }
        if (key.equals(d) || m != null && key.equals(p)) {
            return;
        }
        if (m != null) {
            return;
        }
        int[] palette = SchematicPreview.K(schematic);
        Paint[] paintArray = SchematicPreview.D(schematic);
        if (a != schematic) {
            S.clear();
            a = schematic;
        }
        p = key;
        m = CompletableFuture.supplyAsync(() -> SchematicPreview.S(schematic, palette, paintArray, key), (Executor)Util.getMainWorkerExecutor());
    }

    private static Paint[] D(Schematic schematic) {
        List<String> list = schematic.palette();
        Paint[] paintArray = new Paint[list.size()];
        for (int i = 0; i < paintArray.length; ++i) {
            try {
                BlockState blockState = SchematicStates.parse(list.get(i));
                if (blockState == null || blockState.isAir() || blockState.isLiquid()) continue;
                paintArray[i] = SchematicPreview.I(blockState);
                continue;
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        }
        return paintArray;
    }

    private static Paint I(BlockState blockState) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Identifier[] IdentifierArray = new Identifier[5];
        int[] nArray = new int[]{-1, -1, -1, -1, -1};
        BlockStateModel blockStateModel = minecraftClient.getBakedModelManager().getBlockModels().getModel(blockState);
        Identifier identifier = blockStateModel.particleSprite().getContents().getId();
        for (BlockModelPart blockModelPart : blockStateModel.getParts(Random.create((long)42L))) {
            for (Direction direction : F) {
                for (BakedQuad bakedQuad : blockModelPart.getQuads(direction)) {
                    int n = SchematicPreview.K(bakedQuad.face());
                    if (n < 0 || IdentifierArray[n] != null) continue;
                    IdentifierArray[n] = bakedQuad.sprite().getContents().getId();
                    nArray[n] = bakedQuad.tintIndex();
                }
            }
        }
        int[] object = new int[5];
        for (int i = 0; i < 5; ++i) {
            if (IdentifierArray[i] == null) {
                IdentifierArray[i] = identifier;
            }
            object[i] = nArray[i] < 0 ? -1 : SchematicPreview.M(blockState, nArray[i]);
        }
        return new Paint(IdentifierArray, (int[])object);
    }

    private static int M(BlockState blockState, int n) {
        try {
            return MinecraftClient.getInstance().getBlockColors().getColor(blockState, null, null, n);
        }
        catch (RuntimeException runtimeException) {
            return -1;
        }
    }

    private static int K(Direction direction) {
        if (direction == Direction.UP) {
            return 0;
        }
        if (direction == Direction.NORTH) {
            return 1;
        }
        if (direction == Direction.SOUTH) {
            return 2;
        }
        if (direction == Direction.EAST) {
            return 3;
        }
        if (direction == Direction.WEST) {
            return 4;
        }
        return -1;
    }

    private static Faces[] L(Paint[] paintArray) {
        Faces[] facesArray = new Faces[paintArray.length];
        for (int i = 0; i < paintArray.length; ++i) {
            Paint paint = paintArray[i];
            if (paint == null) continue;
            int[][] nArrayArray = new int[5][];
            int[] nArray = new int[5];
            boolean bl = false;
            boolean bl2 = true;
            block1: for (int j = 0; j < 5; ++j) {
                int[] nArray2 = SchematicPreview.i(paint.sprites()[j]);
                if (nArray2 == null) {
                    bl2 = false;
                    break;
                }
                nArray[j] = (int)Math.round(Math.sqrt(nArray2.length));
                nArrayArray[j] = nArray2;
                for (int n : nArray2) {
                    if (n >>> 24 >= 128) continue;
                    bl = true;
                    continue block1;
                }
            }
            if (!bl2) continue;
            facesArray[i] = new Faces(nArrayArray, nArray, paint.tints(), bl);
        }
        return facesArray;
    }

    private static int[] i(Identifier identifier2) {
        if (identifier2 == null) {
            return null;
        }
        return S.computeIfAbsent(identifier2, identifier -> {
            Identifier identifier22d = Identifier.of((String)identifier.getNamespace(), (String)("textures/" + identifier.getPath() + ".png"));
            try {
                Optional optional = MinecraftClient.getInstance().getResourceManager().getResource(identifier22d);
                if (optional.isEmpty()) {
                    return Optional.empty();
                }
                try (InputStream inputStream = ((Resource)optional.get()).getInputStream();){
                    Optional<int[]> optional2;
                    block22: {
                        int n;
                        NativeImage nativeImage;
                        block20: {
                            Optional<int[]> optional3;
                            block21: {
                                nativeImage = NativeImage.read((InputStream)inputStream);
                                n = Math.min(nativeImage.getWidth(), nativeImage.getHeight());
                                if (n > 0 && n <= 512) break block20;
                                optional3 = Optional.empty();
                                if (nativeImage == null) break block21;
                                nativeImage.close();
                            }
                            return optional3;
                        }
                        try {
                            int[] nArray = new int[n * n];
                            for (int i = 0; i < n; ++i) {
                                for (int j = 0; j < n; ++j) {
                                    nArray[i * n + j] = nativeImage.getColorArgb(j, i);
                                }
                            }
                            optional2 = Optional.of(nArray);
                            if (nativeImage == null) break block22;
                        }
                        catch (Throwable throwable) {
                            if (nativeImage != null) {
                                try {
                                    nativeImage.close();
                                }
                                catch (Throwable throwable2) {
                                    throwable.addSuppressed(throwable2);
                                }
                            }
                            throw throwable;
                        }
                        nativeImage.close();
                    }
                    return optional2;
                }
            }
            catch (IOException | RuntimeException exception) {
                if (!n) {
                    n = true;
                    BlacklistLog.warn("Auto Builder", "Schematic preview could not read {}: {}; drawing map colors for it", identifier22d, exception.toString());
                }
                return Optional.empty();
            }
        }).orElse(null);
    }

    private static void O(Image image, Object object) {
        NativeImage nativeImage = new NativeImage(image.width(), image.height(), false);
        for (int i = 0; i < image.height(); ++i) {
            for (int j = 0; j < image.width(); ++j) {
                nativeImage.setColorArgb(j, i, image.pixels()[i * image.width() + j]);
            }
        }
        MinecraftClient.getInstance().getTextureManager().registerTexture(f, (AbstractTexture)new NativeImageBackedTexture(() -> ((Identifier)f).toString(), nativeImage));
        E = true;
        h = image;
        d = object;
    }

    private static void s() {
        if (m != null) {
            m.cancel(false);
            m = null;
            p = null;
        }
        if (!E) {
            return;
        }
        MinecraftClient.getInstance().getTextureManager().destroyTexture(f);
        E = false;
        h = null;
        d = null;
    }

    private static int[] K(Schematic schematic) {
        List<String> list = schematic.palette();
        int[] nArray = new int[list.size()];
        for (int i = 0; i < nArray.length; ++i) {
            try {
                BlockState blockState = SchematicStates.parse(list.get(i));
                if (blockState == null || blockState.isAir()) continue;
                MapColor mapColor = blockState.getMapColor((BlockView)EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
                nArray[i] = mapColor == MapColor.CLEAR ? -4598820 : 0xFF000000 | mapColor.color;
                continue;
            }
            catch (RuntimeException runtimeException) {
                nArray[i] = -8355712;
            }
        }
        return nArray;
    }

    public static Image render(Schematic schematic, int[] nArray, int n, int n2, int n3) {
        return SchematicPreview.render(schematic, nArray, null, n, n2, n3);
    }

    static Image render(Schematic schematic, int[] nArray2, Faces[] facesArray, int n, int n2, int n3) {
        int n4;
        int n5;
        int n6;
        int n7;
        int n8;
        if (schematic.size() == 0 || n2 < 4 || n3 < 4) {
            return new Image(0, 0, new int[0], 1);
        }
        boolean bl = (n & 1) == 1;
        int n9 = schematic.sizeX();
        int n10 = schematic.sizeY();
        int n11 = schematic.sizeZ();
        int n12 = bl ? n11 : n9;
        int n13 = bl ? n9 : n11;
        int n14 = 1;
        while (true) {
            long l = SchematicPreview.n(n12, n14);
            long l2 = SchematicPreview.n(n10, n14);
            long l3 = SchematicPreview.n(n13, n14);
            if ((l + l3) * 2L <= (long)n2 && l + l3 + l2 * 2L <= (long)n3 && l * l2 * l3 <= 2000000L) break;
            ++n14;
        }
        int n15 = SchematicPreview.n(n12, n14);
        int n16 = SchematicPreview.n(n10, n14);
        int n17 = SchematicPreview.n(n13, n14);
        for (n8 = 1; n8 < 48 && (n15 + n17) * (n8 + 1) * 2 <= n2 && (n15 + n17) * (n8 + 1) + n16 * (n8 + 1) * 2 <= n3; ++n8) {
        }
        int[] nArray3 = new int[n15 * n16 * n17];
        for (n7 = 0; n7 < schematic.size(); ++n7) {
            n6 = schematic.state(n7);
            if (nArray2[n6] == 0) continue;
            int n18 = schematic.x(n7) - schematic.minX();
            int n19 = schematic.y(n7) - schematic.minY();
            int n20 = schematic.z(n7) - schematic.minZ();
            switch (n & 3) {
                case 1: {
                    n5 = n11 - 1 - n20;
                    n4 = n18;
                    break;
                }
                case 2: {
                    n5 = n9 - 1 - n18;
                    n4 = n11 - 1 - n20;
                    break;
                }
                case 3: {
                    n5 = n20;
                    n4 = n9 - 1 - n18;
                    break;
                }
                default: {
                    n5 = n18;
                    n4 = n20;
                }
            }
            nArray3[(n19 / n14 * n17 + n4 / n14) * n15 + n5 / n14] = n6 + 1;
        }
        n7 = (n15 + n17) * n8 * 2;
        n6 = (n15 + n17) * n8 + n16 * n8 * 2;
        int[] nArray4 = new int[n7 * n6];
        int[] nArray5 = new int[nArray4.length];
        Arrays.fill(nArray5, -1);
        byte[] byArray = SchematicPreview.sprite(n8);
        n5 = n8 * 4;
        n4 = Math.max(1, 2 * n8);
        IdentityHashMap<int[], int[]> identityHashMap = new IdentityHashMap<int[], int[]>();
        for (int i = 0; i < n16; ++i) {
            for (int j = 0; j < n17; ++j) {
                for (int k = 0; k < n15; ++k) {
                    int n21;
                    int n22;
                    int n23;
                    int n24 = nArray3[(i * n17 + j) * n15 + k];
                    if (n24 == 0) continue;
                    int n25 = n24 - 1;
                    int n26 = nArray2[n25];
                    if (i + 1 < n16 && SchematicPreview.T(nArray3[((i + 1) * n17 + j) * n15 + k], facesArray) && k + 1 < n15 && SchematicPreview.T(nArray3[(i * n17 + j) * n15 + k + 1], facesArray) && j + 1 < n17 && SchematicPreview.T(nArray3[(i * n17 + j + 1) * n15 + k], facesArray)) continue;
                    int[] nArray6 = new int[]{n26, SchematicPreview.shade(n26, 80), SchematicPreview.shade(n26, 64), SchematicPreview.shade(n26, 88), SchematicPreview.shade(n26, 71), SchematicPreview.shade(n26, 57)};
                    Faces faces = facesArray == null ? null : facesArray[n25];
                    int[][] nArrayArray = null;
                    int[] nArray7 = null;
                    if (faces != null) {
                        nArrayArray = new int[5][];
                        nArray7 = new int[5];
                        for (n23 = 0; n23 < 5; ++n23) {
                            n22 = faces.sizes()[n23];
                            n21 = Math.min(n22, n4);
                            int[] nArray8 = faces.pixels()[n23];
                            final int originalSize = n22;
                            final int newSize = n21;
                            nArrayArray[n23] = n21 == n22 ? nArray8 : identityHashMap.computeIfAbsent(nArray8, nArray -> SchematicPreview.downscale(nArray, originalSize, newSize));
                            nArray7[n23] = n21;
                        }
                    }
                    n23 = (k - j + n17 - 1) * 2 * n8;
                    n22 = (k + j) * n8 + (n16 - 1 - i) * 2 * n8;
                    n21 = k + i + j;
                    for (int i2 = 0; i2 < n5; ++i2) {
                        for (int i3 = 0; i3 < n5; ++i3) {
                            int n27;
                            int n28;
                            byte by = byArray[i2 * n5 + i3];
                            if (by == 0) continue;
                            int n29 = n23 + i3;
                            int n30 = n22 + i2;
                            if (n29 < 0 || n30 < 0 || n29 >= n7 || n30 >= n6 || n21 < nArray5[n28 = n30 * n7 + n29]) continue;
                            if (nArrayArray != null) {
                                int n31 = (by - 1) % 3;
                                int n32 = n31 == 0 ? 0 : (n31 == 1 ? LEFT[n & 3] : RIGHT[n & 3]);
                                n27 = SchematicPreview.texel(nArrayArray[n32], nArray7[n32], n31, (double)i3 + 0.5, (double)i2 + 0.5, n8);
                                if (n27 >>> 24 < 128) continue;
                                n27 = SchematicPreview.shade(SchematicPreview.tinted(n27, faces.tints()[n32]), q[n31] * (by > 3 ? 88 : 100) / 100);
                            } else {
                                n27 = nArray6[by - 1];
                            }
                            nArray5[n28] = n21;
                            nArray4[n28] = n27;
                        }
                    }
                }
            }
        }
        return new Image(n7, n6, nArray4, n14);
    }

    private static boolean T(int n, Faces[] facesArray) {
        if (n == 0) {
            return false;
        }
        Faces faces = facesArray == null ? null : facesArray[n - 1];
        return faces == null || !faces.seeThrough();
    }

    static int texel(int[] nArray, int n, int n2, double d, double d2, int n3) {
        double d3;
        double d4;
        if (n2 == 0) {
            double d5 = (d - (double)(2 * n3)) / (4.0 * (double)n3);
            double d6 = d2 / (2.0 * (double)n3);
            d4 = d6 + d5;
            d3 = d6 - d5;
        } else if (n2 == 1) {
            d4 = d / (2.0 * (double)n3);
            d3 = (d2 - ((double)n3 + d / 2.0)) / (2.0 * (double)n3);
        } else {
            d4 = (d - (double)(2 * n3)) / (2.0 * (double)n3);
            d3 = (d2 - ((double)(2 * n3) - (d - (double)(2 * n3)) / 2.0)) / (2.0 * (double)n3);
        }
        int n4 = Math.clamp((long)((int)Math.floor(d4 * (double)n)), 0, n - 1);
        int n5 = Math.clamp((long)((int)Math.floor(d3 * (double)n)), 0, n - 1);
        return nArray[n5 * n + n4];
    }

    static int[] downscale(int[] nArray, int n, int n2) {
        int[] nArray2 = new int[n2 * n2];
        for (int i = 0; i < n2; ++i) {
            for (int j = 0; j < n2; ++j) {
                int n3 = j * n / n2;
                int n4 = Math.max(n3 + 1, (j + 1) * n / n2);
                int n5 = i * n / n2;
                int n6 = Math.max(n5 + 1, (i + 1) * n / n2);
                long l = 0L;
                long l2 = 0L;
                long l3 = 0L;
                long l4 = 0L;
                int n7 = 0;
                for (int k = n5; k < n6; ++k) {
                    for (int i2 = n3; i2 < n4; ++i2) {
                        int n8 = nArray[k * n + i2];
                        int n9 = n8 >>> 24;
                        l += (long)n9;
                        l2 += (long)(n8 >> 16 & 0xFF) * (long)n9;
                        l3 += (long)(n8 >> 8 & 0xFF) * (long)n9;
                        l4 += (long)(n8 & 0xFF) * (long)n9;
                        ++n7;
                    }
                }
                if (l == 0L) continue;
                nArray2[i * n2 + j] = (int)(l / (long)n7) << 24 | (int)(l2 / l) << 16 | (int)(l3 / l) << 8 | (int)(l4 / l);
            }
        }
        return nArray2;
    }

    static int tinted(int n, int n2) {
        if (n2 == -1) {
            return n;
        }
        int n3 = (n >> 16 & 0xFF) * (n2 >> 16 & 0xFF) / 255;
        int n4 = (n >> 8 & 0xFF) * (n2 >> 8 & 0xFF) / 255;
        int n5 = (n & 0xFF) * (n2 & 0xFF) / 255;
        return n & 0xFF000000 | n3 << 16 | n4 << 8 | n5;
    }

    static byte[] sprite(int n) {
        int n2 = n * 4;
        byte[] byArray = new byte[n2 * n2];
        for (int i = 0; i < n2; ++i) {
            for (int j = 0; j < n2; ++j) {
                boolean bl;
                double d = (double)j + 0.5;
                double d2 = (double)i + 0.5;
                int n3 = 0;
                double d3 = Math.abs(d - (double)(2 * n)) / (double)(2 * n) + Math.abs(d2 - (double)n) / (double)n;
                if (d3 <= 1.0) {
                    n3 = 1;
                    bl = (1.0 - d3) * (double)n < 0.9;
                } else if (d < (double)(2 * n) && d2 >= (double)n + d / 2.0 && d2 <= (double)(3 * n) + d / 2.0) {
                    n3 = 2;
                    bl = d < 1.0 || d2 - ((double)n + d / 2.0) < 1.0 || (double)(3 * n) + d / 2.0 - d2 < 1.0;
                } else if (d >= (double)(2 * n) && d2 >= (double)(2 * n) - (d - (double)(2 * n)) / 2.0 && d2 <= (double)(4 * n) - (d - (double)(2 * n)) / 2.0) {
                    n3 = 3;
                    bl = d > (double)(n2 - 1) || d2 - ((double)(2 * n) - (d - (double)(2 * n)) / 2.0) < 1.0 || (double)(4 * n) - (d - (double)(2 * n)) / 2.0 - d2 < 1.0;
                } else {
                    bl = false;
                }
                if (n3 != 0 && bl && n >= 2) {
                    n3 = (byte)(n3 + 3);
                }
                byArray[i * n2 + j] = (byte)n3;
            }
        }
        return byArray;
    }

    static int shade(int n, int n2) {
        int n3 = (n >> 16 & 0xFF) * n2 / 100;
        int n4 = (n >> 8 & 0xFF) * n2 / 100;
        int n5 = (n & 0xFF) * n2 / 100;
        return n & 0xFF000000 | n3 << 16 | n4 << 8 | n5;
    }

    private static int n(int n, int n2) {
        return (n + n2 - 1) / n2;
    }

    private static /* synthetic */ Image S(Schematic schematic, int[] nArray, Paint[] paintArray, Key key) {
        return SchematicPreview.render(schematic, nArray, SchematicPreview.L(paintArray), key.view(), key.width(), key.height());
    }

    static {
        S = new ConcurrentHashMap<Identifier, Optional<int[]>>();
        F = new Direction[]{Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, null};
    }

    private record Key(Schematic schematic, int view, int width, int height) {
    }

    public record Image(int width, int height, int[] pixels, int group) {
    }

    record Paint(Identifier[] sprites, int[] tints) {
    }

    record Faces(int[][] pixels, int[] sizes, int[] tints, boolean seeThrough) {
    }
}

