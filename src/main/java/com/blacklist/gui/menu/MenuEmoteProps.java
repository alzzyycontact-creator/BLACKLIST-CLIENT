package com.blacklist.gui.menu;

import com.blacklist.loader.features.render.b2;
import com.blacklist.loader.features.render.g9;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.emote.*;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

/** Menu preview uses the same meshes and sampled animation as world playback. */
public final class MenuEmoteProps {
    private static boolean warned;
    private static final java.util.Set<String> SMOKE_RENDERED = new java.util.HashSet<>();
    public static boolean smokeRendered(String prop) { return SMOKE_RENDERED.contains(prop); }
    private static void smokeMark(String prop) {
        if (Boolean.getBoolean("blacklist.smoke.mainMenu")) SMOKE_RENDERED.add(prop);
    }
    private static void menuSmoke(MenuPlayerModel model, MatrixStack matrices, VertexConsumerProvider.Immediate immediate) {
        EmoteCatalog.Entry selected = MenuEmotePreview.selected();
        EmoteAnimation animation = selected == null ? null : EmoteCatalog.load(selected);
        if (animation == null) return;
        float tick = MenuEmotePreview.cycle() * (animation.endTick + 1);
        if (tick < 33 || tick > 61) return;
        matrices.push();
        try {
            model.getRootPart().applyTransform(matrices);
            model.head.applyTransform(matrices);
            var buffer = immediate.getBuffer(RenderLayers.entityTranslucent(Identifier.of("blacklist-client", "textures/particles/menu-smoke.png")));
            for (int i = 0; i < 4; i++) {
                float age = tick - 33 - i * 3;
                if (age < 0) continue;
                float progress = Math.min(1, age / 22f);
                float radius = .05f + .16f * progress;
                float x = (i % 2 == 0 ? 1 : -1) * .05f * progress;
                float y = .08f - .30f * progress;
                float z = -.29f - .26f * progress;
                int alpha = Math.round(180 * (1 - progress));
                int color = (alpha << 24) | 0xffffff;
                for (int side = 0; side < 2; side++) {
                    for (int k = 0; k < 4; k++) {
                        int v = side == 0 ? k : 3 - k;
                        float u = v == 1 || v == 2 ? 1 : 0, vv = v >= 2 ? 1 : 0;
                        buffer.vertex(matrices.peek(), x + (u * 2 - 1) * radius, y + (vv * 2 - 1) * radius, z)
                                .color(color).texture(u, vv).overlay(OverlayTexture.DEFAULT_UV).light(0xf000f0)
                                .normal(matrices.peek(), 0, 0, -1);
                    }
                }
            }
            immediate.draw();
        } finally { matrices.pop(); }
    }

    private MenuEmoteProps() {}
    private static double value(float f, double fallback) { return Float.isNaN(f) ? fallback : f; }

    public static void render(MenuPlayerModel model, MatrixStack matrices, MatrixStack worldPropStack, VertexConsumerProvider.Immediate immediate) {
        EmoteCatalog.Entry entry = MenuEmotePreview.selected();
        if (entry == null || entry.prop() == null) return;
        String prop = entry.prop();
        float[] sample = MenuEmotePreview.sample();
        int index = EmoteAnimation.Part.PROP.ordinal() * 10;
        double pitch = value(sample[index + 3], 0), yaw = value(sample[index + 4], 0), roll = value(sample[index + 5], 0);
        double size = value(sample[index + 7], 1);
        try {
            if (prop.equals("maybach") || prop.equals("crypto_rock") || SceneProps.NAMES.contains(prop)) {
                g9.renderMenu(prop, worldPropStack, immediate, sample);
                if (prop.equals("crypto_rock")) {
                    float[] tool = com.blacklist.loader.features.render.wg.menuMesh();
                    if (tool != null) {
                        int t = EmoteAnimation.Part.TOOL.ordinal() * 10;
                        matrices.push();
                        try {
                            model.getRootPart().applyTransform(matrices);
                            CryptoMine.placeTool(matrices, value(sample[t], 0), value(sample[t + 1], 0), value(sample[t + 2], 0),
                                    value(sample[t + 3], 0), value(sample[t + 4], 0), value(sample[t + 5], 0), value(sample[t + 7], 1));
                            RifleRenderer.emit(tool, matrices.peek(), immediate.getBuffer(RenderLayers.entitySolid(
                                    Identifier.of("blacklist-client", "models/emotes/diamond_pickaxe/albedo.png"))), 0xf000f0);
                            immediate.draw();
                        } finally { matrices.pop(); }
                    }
                }
                smokeMark(prop);
                return;
            }
            HitProp hit = HitProp.of(prop);
            if (hit != null && YartRenderer.ready(hit)) {
                matrices.push();
                try {
                    model.setArmAngle(model.state(), Arm.RIGHT, matrices);
                    hit.place(matrices, pitch, yaw, roll, size);
                    var consumer = immediate.getBuffer(RenderLayers.entitySolid(YartRenderer.texture(hit)));
                    RifleRenderer.emit(hit == HitProp.VAPE ? Vape.SOLID : Yart.BODY, matrices.peek(), consumer, 0xf000f0);
                    immediate.draw();
                    if (hit == HitProp.VAPE) {
                        RifleRenderer.emit(Vape.TANK, matrices.peek(), immediate.getBuffer(RenderLayers.entityTranslucent(YartRenderer.texture(hit))), 0xf000f0);
                        immediate.draw();
                    }
                } finally { matrices.pop(); }
                menuSmoke(model, matrices, immediate);
            } else if (prop.equals(EmoteCatalog.CASH_FANS)) {
                Identifier texture = com.blacklist.loader.features.render.gj.menuTexture();
                if (texture == null) return;
                for (Arm arm : Arm.values()) {
                    float[] vertices = b2.y(arm == Arm.RIGHT, pitch, yaw, roll, value(sample[index + 8], 0), size, MenuEmotePreview.cycle());
                    matrices.push();
                    try {
                        model.setArmAngle(model.state(), arm, matrices);
                        var consumer = immediate.getBuffer(RenderLayers.entityCutout(texture));
                        for (int i = 0; i < vertices.length; i += 9) {
                            int shade = Math.round(Math.clamp(vertices[i + 8], 0, 1) * 255);
                            consumer.vertex(matrices.peek(), vertices[i], vertices[i + 1], vertices[i + 2])
                                    .color(0xff000000 | shade * 65793).texture(vertices[i + 3], vertices[i + 4])
                                    .overlay(OverlayTexture.DEFAULT_UV).light(0xf000f0)
                                    .normal(matrices.peek(), vertices[i + 5], vertices[i + 6], vertices[i + 7]);
                        }
                        immediate.draw();
                    } finally { matrices.pop(); }
                }
            } else if (prop.equals(EmoteCatalog.RIFLE)) {
                float[] mesh = RifleRenderer.menuMesh();
                if (mesh == null) return;
                boolean hand = value(sample[index + 9], 0) >= .5;
                matrices.push();
                try {
                    if (hand) model.setArmAngle(model.state(), Arm.RIGHT, matrices);
                    else { model.getRootPart().applyTransform(matrices); model.body.applyTransform(matrices); }
                    Rifle.place(matrices, hand, pitch, yaw, roll, size);
                    RifleRenderer.emit(mesh, matrices.peek(), immediate.getBuffer(RenderLayers.entitySolid(Identifier.of("blacklist-client", "models/emotes/ak47/albedo.png"))), 0xf000f0);
                    immediate.draw();
                } finally { matrices.pop(); }
            }
            smokeMark(prop);
        } catch (RuntimeException e) {
            if (!warned) { warned = true; BlacklistLog.error("Menu", "Emote prop preview failed", e); }
        }
    }
}
