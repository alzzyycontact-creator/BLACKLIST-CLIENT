package com.blacklist.gui.menu;

import com.blacklist.loader.KnifeKind;
import com.blacklist.loader.features.render.rc;
import com.blacklist.render.PostEffects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3x2fc;
import org.joml.Matrix3x2fStack;

/** A real render of the selected knife mesh, not an illustration or thumbnail. */
public final class KnifePreviewPicture {
    private MenuPlayerModel model;
    private int generation = -1;

    public boolean draw(DrawContext context, int x, int y, int width, int height,
                        KnifeKind kind, int finish, float yaw) {
        if (width < 16 || height < 32 || !rc.preparePreview(kind)) return false;
        MinecraftClient client = MinecraftClient.getInstance();
        int current = PostEffects.resourceGeneration;
        if (model == null || generation != current) {
            model = new MenuPlayerModel(client.getLoadedEntityModels().getModelPart(EntityModelLayers.PLAYER));
            generation = current;
        }
        model.setVisible(false);
        Matrix3x2fStack pose = context.getMatrices();
        ScreenRect rect = new ScreenRect(x, y, width, height).transform((Matrix3x2fc)pose);
        if (rect.width() <= 0 || rect.height() <= 0) return false;
        float scale = Math.min(rect.width(), rect.height()) * .95f;
        float centerY = -(float)rect.height() / (2 * scale);
        model.extra((matrix, buffers) -> {
            MatrixStack stack = new MatrixStack();
            stack.peek().getPositionMatrix().set(matrix);
            stack.translate(0.0f, centerY - .15f, 0.0f);
            stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-45));
            stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
            stack.scale(1.0f, -1.0f, 1.0f);
            // M9 is appreciably longer than the folding knives; fit its tip and
            // handle inside the same preview card without cropping either end.
            if (kind == KnifeKind.M9) stack.scale(.78f, .78f, .78f);
            stack.translate(0.0f, kind == KnifeKind.M9 ? -.33f : -.25f, 0.0f);
            rc.renderPreview(kind, finish, stack, buffers);
        });
        context.addPlayerSkin(model, Identifier.ofVanilla("textures/entity/player/wide/steve.png"),
                scale, 0, 0, 0, rect.getLeft(), rect.getTop(), rect.getRight(), rect.getBottom());
        return true;
    }
}
