/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.StorageHighlight
 *  com.blacklist.loader.StorageHighlight$Settings
 *  com.blacklist.module.modules.render.StorageESP
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ProjectedBox
 *  com.blacklist.render.Render2D
 *  com.blacklist.render.RenderFrameContext
 *  com.blacklist.render.RenderProfiler
 *  org.joml.Matrix4f
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.StorageHighlight;
import com.blacklist.module.modules.render.StorageESP;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ProjectedBox;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.RenderProfiler;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.render.Camera;
import net.minecraft.text.StringVisitable;
import net.minecraft.client.world.ClientWorld;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class bc
implements StorageHighlight {
    private final List<BlockEntity> Q = new ArrayList<BlockEntity>();
    private final Map<Block, ItemStack> V = new HashMap<Block, ItemStack>();
    private ClientWorld j;
    private int P;
    private static final int X = 12;
    private static final int F = 10;
    private static final int x = 160;
    private static final int s = 0x40000000;
    private static final int w = -1;
    private static final int z = 0xD8D8D8;

    public void reset() {
        this.P = 0;
        this.Q.clear();
        this.j = null;
    }

    public void invalidate() {
        this.P = 0;
        this.Q.clear();
    }

    public void clear() {
        BlacklistLog.debug((String)"ESP", (String)"StorageESP cleanup; discarded {} cached blocks", (Object[])new Object[]{this.Q.size()});
        this.Q.clear();
        this.V.clear();
        this.j = null;
    }

    public void tick(StorageHighlight.Settings settings) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.j != minecraftClient.world) {
            this.Q.clear();
            this.j = minecraftClient.world;
            this.P = 0;
        }
        if (this.P++ % 10 != 0) {
            return;
        }
        this.Q.clear();
        NumberSetting numberSetting = settings.range();
        NumberSetting numberSetting2 = settings.limit();
        int n2 = (int)Math.ceil((Double)numberSetting.getValue() / 16.0) + 1;
        ChunkPos chunkPos = minecraftClient.player.getChunkPos();
        for (int i2 = chunkPos.x - n2; i2 <= chunkPos.x + n2; ++i2) {
            for (int i3 = chunkPos.z - n2; i3 <= chunkPos.z + n2; ++i3) {
                WorldChunk worldChunk = minecraftClient.world.method_2935().getWorldChunk(i2, i3);
                if (worldChunk == null) continue;
                for (BlockEntity blockEntity2 : worldChunk.getBlockEntities().values()) {
                    if (blockEntity2.isRemoved() || !settings.included().test(blockEntity2) || !(minecraftClient.player.squaredDistanceTo(Vec3d.ofCenter(blockEntity2.getPos())) <= (Double)numberSetting.getValue() * (Double)numberSetting.getValue())) continue;
                    this.Q.add(blockEntity2);
                }
            }
        }
        this.Q.sort(Comparator.comparingDouble(blockEntity -> minecraftClient.player.squaredDistanceTo(Vec3d.ofCenter(blockEntity.getPos()))));
        if (this.Q.size() > ((Double)numberSetting2.getValue()).intValue()) {
            this.Q.subList(((Double)numberSetting2.getValue()).intValue(), this.Q.size()).clear();
        }
    }

    public boolean scanned(Object object) {
        return this.j == object;
    }

    private static boolean R(StorageHighlight.Settings settings, BlockEntity blockEntity) {
        if (blockEntity.isRemoved() || !settings.included().test(blockEntity)) {
            return false;
        }
        BlockPos blockPos = blockEntity.getPos();
        WorldChunk worldChunk = MinecraftClient.getInstance().world.method_2935().getWorldChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        return worldChunk != null && worldChunk.getBlockEntities().get(blockPos) == blockEntity;
    }

    private static Box r(BlockEntity blockEntity) {
        BlockPos blockPos = blockEntity.getPos();
        VoxelShape voxelShape = blockEntity.getCachedState().getOutlineShape(MinecraftClient.getInstance().world, blockPos);
        return (voxelShape.isEmpty() ? new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : voxelShape.getBoundingBox()).offset(blockPos).expand(0.003);
    }

    private static int y(StorageHighlight.Settings settings, BlockEntity blockEntity, double d2) {
        int n2 = blockEntity instanceof MobSpawnerBlockEntity ? -943189 : (blockEntity instanceof EnderChestBlockEntity ? -5071873 : (blockEntity instanceof ShulkerBoxBlockEntity ? -1400362 : -1521772));
        return settings.style().color(n2, d2, ((Double)settings.range().getValue()).doubleValue(), 1.0, blockEntity.getPos().hashCode());
    }

    public void draw(StorageHighlight.Settings settings) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.j != minecraftClient.world) {
            return;
        }
        try {
            int n2 = 0;
            int n3 = 0;
            Camera camera = minecraftClient.gameRenderer.getCamera();
            Vec3d vec3d = (Boolean)settings.tracers().getValue() != false ? StorageESP.tracerStart((Vec3d)camera.getCameraPos(), (Quaternionf)camera.getRotation(), (Vec3d)minecraftClient.player.getEntityPos(), (String)((String)settings.tracerOrigin().getValue())) : null;
            for (BlockEntity blockEntity : this.Q) {
                double d2;
                if (!bc.R(settings, blockEntity) || (d2 = minecraftClient.player.getEntityPos().distanceTo(Vec3d.ofCenter(blockEntity.getPos()))) >= (Double)settings.range().getValue()) continue;
                if (n2++ < ((Double)settings.limit().getValue()).intValue()) {
                    Box box2 = bc.r(blockEntity);
                    int n4 = bc.y(settings, blockEntity, d2);
                    if (((Boolean)settings.boxes().getValue()).booleanValue()) {
                        settings.style().box(box2, (String)settings.mode().getValue(), n4);
                    }
                    if (vec3d == null || !(d2 <= (Double)settings.tracerRange().getValue()) || n3++ >= ((Double)settings.tracerLimit().getValue()).intValue() || n4 >>> 24 == 0) continue;
                    settings.style().line(vec3d, box2.getCenter(), n4);
                    continue;
                }
                break;
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"ESP", (String)"Storage overlay failed", (Throwable)runtimeException);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderLabels(StorageHighlight.Settings settings, DrawContext drawContext) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        long l5 = RenderProfiler.begin();
        try {
            Camera camera = minecraftClient.gameRenderer.getCamera();
            Vec3d vec3d = camera.getCameraPos();
            Matrix4f matrix4f = RenderFrameContext.viewProjection((Matrix4f)new Matrix4f());
            Vector3f vector3f = camera.getRotation().transform(new Vector3f(0.0f, 1.0f, 0.0f));
            int n2 = minecraftClient.getWindow().getScaledWidth();
            int n3 = minecraftClient.getWindow().getScaledHeight();
            boolean bl = false;
            float f2 = ((Double)settings.labelScale().getValue()).floatValue();
            int n4 = ((Double)settings.labelLimit().getValue()).intValue();
            HashSet<BlockPos> hashSet = new HashSet<BlockPos>();
            ArrayList<float[]> arrayList = new ArrayList<float[]>();
            ArrayList<s> arrayList2 = new ArrayList<s>();
            for (BlockEntity blockEntity : this.Q) {
                String string;
                Object object;
                int n5;
                double d2;
                Object object2;
                BlockEntity blockEntity2;
                if (arrayList2.size() >= n4) break;
                if (!bc.R(settings, blockEntity)) continue;
                BlockPos blockPos = blockEntity.getPos();
                double d3 = minecraftClient.player.getEntityPos().distanceTo(Vec3d.ofCenter(blockPos));
                if (d3 >= (Double)settings.range().getValue() || d3 > (Double)settings.labelRange().getValue()) continue;
                BlockPos blockPos2 = StorageESP.chestPartner((BlockEntity)blockEntity);
                Box box2 = bc.r(blockEntity);
                if (blockPos2 != null) {
                    if (hashSet.contains(blockPos2)) continue;
                    blockEntity2 = minecraftClient.world.getBlockEntity(blockPos2);
                    if (blockEntity2 instanceof ChestBlockEntity && bc.R(settings, (BlockEntity)(object2 = (ChestBlockEntity)blockEntity2))) {
                        box2 = box2.union(bc.r((BlockEntity)object2));
                    } else {
                        blockPos2 = null;
                    }
                }
                hashSet.add(blockPos);
                object2 = new Vec3d((box2.minX + box2.maxX) / 2.0, box2.maxY + 0.25, (box2.minZ + box2.maxZ) / 2.0);
                blockEntity2 = ProjectedBox.label((Vec3d)object2, (Vec3d)vec3d, (Matrix4f)matrix4f, (Vector3f)vector3f, (int)n2, (int)n3, (boolean)bl);
                if (blockEntity2 == null || (d2 = (double)((n5 = bc.y(settings, blockEntity, d3)) >>> 24) / 255.0) < 0.03 || !settings.style().throughWalls() && bc.V(vec3d, (Vec3d)object2, blockPos, blockPos2)) continue;
                if (blockEntity instanceof MobSpawnerBlockEntity) {
                    object = (MobSpawnerBlockEntity)blockEntity;
                    string = bc.Z((MobSpawnerBlockEntity)object);
                } else {
                    string = null;
                }
                String string2 = string;
                object = Text.literal(bc.a(StorageESP.tagName((BlockEntity)blockEntity, (blockPos2 != null ? 1 : 0) != 0)) + " ").append(Text.literal(StorageESP.tagDetail((String)string2, (double)d3)).withColor(0xD8D8D8));
                ItemStack itemStack = (Boolean)settings.labelIcons().getValue() != false ? this.E(blockEntity) : ItemStack.EMPTY;
                int n6 = 1 + (itemStack.isEmpty() ? 0 : 12) + minecraftClient.textRenderer.getWidth((StringVisitable)object) + 1;
                float f3 = blockEntity2.x() - (float)n6 * f2 / 2.0f;
                float f4 = blockEntity2.y() - 12.0f * f2;
                float[] fArray = new float[]{f3, f4, f3 + (float)n6 * f2, f4 + 12.0f * f2};
                if (((Boolean)settings.labelOverlap().getValue()).booleanValue() && arrayList.stream().anyMatch(fArray2 -> fArray[0] < fArray2[2] + 1.0f && fArray[2] + 1.0f > fArray2[0] && fArray[1] < fArray2[3] + 1.0f && fArray[3] + 1.0f > fArray2[1])) continue;
                arrayList.add(fArray);
                arrayList2.add(new s(blockEntity2.x(), blockEntity2.y(), n6, (Text)object, itemStack, d2));
            }
            for (int i2 = arrayList2.size() - 1; i2 >= 0; --i2) {
                bc.Z(drawContext, (s)arrayList2.get(i2), f2);
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"ESP", (String)"Storage name tags failed", (Throwable)runtimeException);
        }
        finally {
            RenderProfiler.end((String)"StorageESP labels", (long)l5);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void Z(DrawContext drawContext, s s10, float f2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        drawContext.getMatrices().pushMatrix();
        try {
            drawContext.getMatrices().translate(bc.K(s10.j() - (float)s10.m() * f2 / 2.0f), bc.K(s10.N() - 12.0f * f2)).scale(f2);
            Render2D.rect((DrawContext)drawContext, (int)0, (int)0, (int)s10.m(), (int)12, (int)ColorUtil.fade((int)0x40000000, (double)s10.w()));
            int n2 = 1;
            if (!s10.U().isEmpty()) {
                if (s10.w() > 0.5) {
                    drawContext.getMatrices().pushMatrix();
                    drawContext.getMatrices().translate((float)n2, 1.0f).scale(0.625f);
                    drawContext.drawItem(s10.U(), 0, 0);
                    drawContext.getMatrices().popMatrix();
                }
                n2 += 12;
            }
            drawContext.drawText(minecraftClient.textRenderer, s10.Z(), n2, 2, ColorUtil.fade((int)-1, (double)s10.w()), true);
        }
        finally {
            drawContext.getMatrices().popMatrix();
        }
    }

    private static String a(String string) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        if (textRenderer.getWidth(string) <= 160) {
            return string;
        }
        return textRenderer.trimToWidth(string, 160 - textRenderer.getWidth("...")) + "...";
    }

    private static float K(float f2) {
        double d2 = MinecraftClient.getInstance().getWindow().getScaleFactor();
        return (float)((double)Math.round((double)f2 * d2) / d2);
    }

    private static boolean V(Vec3d vec3d, Vec3d vec3d2, BlockPos blockPos, BlockPos blockPos2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, minecraftClient.player));
        if (blockHitResult.getType() != HitResult.Type.field_1332) {
            return false;
        }
        return !blockHitResult.getBlockPos().equals(blockPos) && !blockHitResult.getBlockPos().equals(blockPos2);
    }

    private ItemStack E(BlockEntity blockEntity) {
        return this.V.computeIfAbsent(blockEntity.getCachedState().getBlock(), block2 -> new ItemStack(block2.asItem()));
    }

    private static String Z(MobSpawnerBlockEntity mobSpawnerBlockEntity) {
        try {
            Entity entity = mobSpawnerBlockEntity.getLogic().getRenderedEntity(MinecraftClient.getInstance().world, mobSpawnerBlockEntity.getPos());
            return entity == null ? null : entity.getType().getName().getString();
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"ESP", (String)"Spawner mob name unavailable; tag shows the block name", (Throwable)runtimeException);
            return null;
        }
    }

    private static final class s {
        private final float R;
        private final float I;
        private final int u;
        private final Text A;
        private final ItemStack D;
        private final double O;

        private s(float f2, float f3, int n2, Text text, ItemStack itemStack, double d2) {
            this.R = f2;
            this.I = f3;
            this.u = n2;
            this.A = text;
            this.D = itemStack;
            this.O = d2;
        }




        public float j() {
            return this.R;
        }

        public float N() {
            return this.I;
        }

        public int m() {
            return this.u;
        }

        public Text Z() {
            return this.A;
        }

        public ItemStack U() {
            return this.D;
        }

        public double w() {
            return this.O;
        }
    }
}

