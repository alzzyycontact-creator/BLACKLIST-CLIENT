/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.gui.HudServices
 *  com.blacklist.loader.NameplateLabels
 *  com.blacklist.loader.NameplateLabels$Settings
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.FontManager
 *  com.blacklist.render.FontManager$Weight
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.ProjectedBox
 *  com.blacklist.render.ProjectedBox$Label
 *  com.blacklist.render.Render2D
 *  com.blacklist.render.RenderFrameContext
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.util.EntityHealth
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.gui.HudServices;
import com.blacklist.loader.NameplateLabels;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ProjectedBox;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderFrameContext;
import com.blacklist.render.RenderProfiler;
import com.blacklist.util.EntityHealth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.text.MutableText;
import net.minecraft.entity.EntityAttachmentType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class rk
implements NameplateLabels {
    private final Set<Integer> I = new HashSet<Integer>();
    private static final int s = -15;
    private static final int R = 4;
    private static final int q = 3;
    private static final int C = 4;
    private static final float W = 0.75f;
    private static final float H = 13.0f;
    private static final int y = -15329768;
    private static final int X = -1;
    private static final int a = -4934470;
    private static final int i = -41892;

    public void clear() {
        this.I.clear();
    }

    public boolean drew(int n2) {
        return this.I.contains(n2);
    }

    private static boolean u(NameplateLabels.Settings settings, boolean bl, boolean bl2) {
        return bl ? ((Boolean)settings.self().getValue()).booleanValue() && bl2 : (Boolean)settings.players().getValue();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(NameplateLabels.Settings settings, DrawContext drawContext, float f2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        long l5 = RenderProfiler.begin();
        Camera camera = minecraftClient.gameRenderer.getCamera();
        Vec3d vec3d = camera.getCameraPos();
        Matrix4f matrix4f = RenderFrameContext.viewProjection((Matrix4f)new Matrix4f());
        Vector3f vector3f = camera.getRotation().transform(new Vector3f(0.0f, 0.025f * ((Double)settings.scale().getValue()).floatValue(), 0.0f));
        int n2 = minecraftClient.getWindow().getScaledWidth();
        int n3 = minecraftClient.getWindow().getScaledHeight();
        boolean bl = false;
        int n4 = 0;
        for (Entity entity : minecraftClient.world.getEntities()) {
            double d2;
            Vec3d vec3d2;
            double d3;
            LivingEntity livingEntity;
            if (!(entity instanceof LivingEntity) || !(livingEntity = (LivingEntity)entity).isAlive()) continue;
            if (entity instanceof PlayerEntity) {
                if (!rk.u(settings, entity == minecraftClient.player, camera.isThirdPerson())) {
                    continue;
                }
            } else if (!(entity instanceof Monster) ? !(entity instanceof AnimalEntity) || (Boolean)settings.animals().getValue() == false : (Boolean)settings.mobs().getValue() == false) continue;
            if ((d3 = (double)minecraftClient.player.distanceTo(entity)) > (Double)settings.range().getValue()) continue;
            Vec3d vec3d3 = entity.getLerpedPos(f2);
            ProjectedBox.Label label = ProjectedBox.label((Vec3d)vec3d3.add((vec3d2 = entity.getAttachments().getPointNullable(EntityAttachmentType.field_47745, 0, entity.getLerpedYaw(f2))) == null ? 0.0 : vec3d2.x, (d2 = Math.max((double)entity.getHeight(), vec3d2 == null ? 0.0 : vec3d2.y)) + (Double)settings.height().getValue(), vec3d2 == null ? 0.0 : vec3d2.z), (Vec3d)vec3d, (Matrix4f)matrix4f, (Vector3f)vector3f, (int)n2, (int)n3, (boolean)bl);
            if (label == null) continue;
            if (++n4 > 128) break;
            String string = (Boolean)settings.health().getValue() != false ? String.format(Locale.ROOT, "%.1f", Float.valueOf(EntityHealth.current((LivingEntity)livingEntity))) : null;
            String string2 = (Boolean)settings.distance().getValue() != false && entity != minecraftClient.player ? (int)d3 + "m" : null;
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate(label.x(), label.y()).scale(label.scale());
                MutableText mutableText = Text.empty().append(FontManager.text((String)FontManager.ellipsis((String)HudServices.displayedName((UUID)entity.getUuid(), (String)entity.getName().getString()), (int)160, (FontManager.Weight)FontManager.Weight.MEDIUM), (FontManager.Weight)FontManager.Weight.MEDIUM));
                if (string != null) {
                    mutableText.append(rk.b(" [", -4934470)).append(rk.b(string, -41892)).append(rk.b("]", -4934470));
                }
                if (string2 != null) {
                    mutableText.append(rk.b(" " + string2, -4934470));
                }
                int n5 = (Boolean)settings.background().getValue() != false ? ColorUtil.alpha((int)-15329768, (double)((Double)settings.opacity().getValue())) : 0;
                rk.y(drawContext, mutableText, -15, -1, n5);
                if (((Boolean)settings.items().getValue()).booleanValue()) {
                    ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>(6);
                    EquipmentSlot[] EquipmentSlotArray = new EquipmentSlot[]{EquipmentSlot.field_6173, EquipmentSlot.field_6169, EquipmentSlot.field_6174, EquipmentSlot.field_6172, EquipmentSlot.field_6166, EquipmentSlot.field_6171};
                    int n6 = EquipmentSlotArray.length;
                    for (int i2 = 0; i2 < n6; ++i2) {
                        EquipmentSlot equipmentSlot = EquipmentSlotArray[i2];
                        ItemStack itemStack = livingEntity.getEquippedStack(equipmentSlot);
                        if (itemStack.isEmpty()) continue;
                        arrayList.add(itemStack);
                    }
                    float f3 = -32.0f;
                    for (n6 = 0; n6 < arrayList.size(); ++n6) {
                        drawContext.getMatrices().pushMatrix();
                        try {
                            drawContext.getMatrices().translate(((float)n6 - (float)(arrayList.size() - 1) / 2.0f) * 13.0f - 6.0f, f3).scale(0.75f);
                            drawContext.drawItem(livingEntity, (ItemStack)arrayList.get(n6), 0, 0, entity.getId());
                            continue;
                        }
                        finally {
                            drawContext.getMatrices().popMatrix();
                        }
                    }
                }
                this.I.add(entity.getId());
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.once((String)"Render", (String)"Nametag submission failed", (Throwable)runtimeException);
            }
            finally {
                drawContext.getMatrices().popMatrix();
            }
        }
        RenderProfiler.end((String)"Nametags", (long)l5);
    }

    private static MutableText b(String string, int n2) {
        return FontManager.text((String)string, (FontManager.Weight)FontManager.Weight.REGULAR).copy().withColor(n2 & 0xFFFFFF);
    }

    private static void y(DrawContext drawContext, Text text2, int n2, int n3, int n4) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        int n5 = textRenderer.getWidth(text2);
        int n6 = -n5 / 2;
        if (n4 != 0) {
            Render2D.rounded((DrawContext)drawContext, (float)(n6 - 4), (float)(n2 - 3), (float)(n5 + 8), (float)15.0f, (float)4.0f, (int)n4);
        }
        drawContext.createNewRootLayer();
        drawContext.drawText(textRenderer, text2, n6, n2, n3, n4 == 0);
    }
}

