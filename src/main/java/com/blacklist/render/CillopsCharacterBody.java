package com.blacklist.render;

import com.blacklist.module.modules.render.Ui3D;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Textured Cillops meshes with a simple Blacklist walk rig; not a port of Cillops animation. */
public final class CillopsCharacterBody {
    private static final String ROOT = "models/player/cillops/";
    private static final EnumMap<CillopsCharacter, RenderLayer> LAYERS = new EnumMap<>(CillopsCharacter.class);
    private CillopsCharacter selected;
    private CillopsMesh mesh;
    private int generation = -1;
    private Matrix4f[] joints;
    private CillopsRig.Role[] roles;
    private float[] posed, triangles;
    private int[] colors;
    private final Matrix4f transform = new Matrix4f();
    private CillopsRig.Pose pose;
    private final Vector3f first = new Vector3f(), second = new Vector3f();
    private float scale;
    private float hurtLean;
    private boolean sneaking;

    /** Extra forward lean (radians) applied while the hurt overlay flashes. */
    public void hurt(float radians) {
        this.hurtLean = Math.clamp(radians, -0.35f, 0.35f);
    }

    public boolean ready(CillopsCharacter model) {
        return model != null && selected == model && mesh != null && generation == PostEffects.resourceGeneration;
    }

    public void load(CillopsCharacter model) {
        if (ready(model)) return;
        mesh = null;
        try {
            Identifier path = Identifier.of("blacklist-client", ROOT + model.id + ".b3d.gz");
            try (InputStream input = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(path).getInputStream()) {
                mesh = CillopsMesh.read(input);
            }
            RenderLayer layer = layer(model);
            ShaderManager.check(layer.getRenderPipeline());
            joints = new Matrix4f[mesh.bones.length];
            roles = new CillopsRig.Role[joints.length];
            for (int i = 0; i < joints.length; i++) {
                joints[i] = new Matrix4f();
                roles[i] = CillopsRig.role(mesh.bones[i].name());
            }
            pose = new CillopsRig.Pose(joints.length);
            posed = new float[mesh.positions.length];
            triangles = new float[mesh.indices.length * 5];
            colors = new int[mesh.indices.length];
            Arrays.fill(colors, 0xFFFFFFFF);
            selected = model;
            generation = PostEffects.resourceGeneration;
            BlacklistLog.info("PlayerModel", "Loaded {}: {} bones and {} triangles", model.label, mesh.bones.length - 1, mesh.indices.length / 3);
        } catch (IOException | RuntimeException error) {
            selected = null;
            mesh = null;
            throw new IllegalStateException("Cannot load character " + model.label, error);
        }
    }

    private static RenderLayer layer(CillopsCharacter model) {
        return LAYERS.computeIfAbsent(model, key -> {
            RenderPipeline pipeline = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
                    .withLocation(Identifier.of("blacklist-client", "cillops_character_" + key.id))
                    .withFragmentShader(Identifier.of("blacklist-client", "particle/sprite"))
                    .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.TRIANGLES)
                    .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                    .withDepthWrite(true).withoutBlend().withCull(false).build();
            return RenderLayer.of("blacklist_character_" + key.id,
                    RenderSetup.builder(pipeline).texture("Sampler0", Identifier.of("blacklist-client", ROOT + key.id + ".png")).build());
        });
    }

    public void pose(ClientPlayerEntity player, LivingEntityRenderState state, float delta, Vec3d camera, float modelScale) {
        if (mesh == null) return;
        scale = modelScale;
        sneaking = player.isInSneakingPose();
        float yaw = Ui3D.bodyYaw(player, MathHelper.lerpAngleDegrees(delta, player.lastBodyYaw, player.bodyYaw), delta);
        float unit = 1.8f * scale / mesh.height;
        transform.identity().translate((float)(MathHelper.lerp(delta, player.lastRenderX, player.getX()) - camera.x),
                        (float)(MathHelper.lerp(delta, player.lastRenderY, player.getY()) - camera.y),
                        (float)(MathHelper.lerp(delta, player.lastRenderZ, player.getZ()) - camera.z))
                .rotateY((float)Math.PI - (float)Math.toRadians(yaw))
                .rotateX(hurtLean)
                .scale(unit, unit * (sneaking ? 0.8333333f : 1.0f), unit)
                .translate(0, -mesh.minY, 0);

        float walk = (float)Math.cos(state.limbSwingAnimationProgress * 0.6662f)
                * Math.clamp(state.limbSwingAmplitude, 0f, 1f);
        // Limbs in the air keep the last grounded swing so legs do not pump
        // while jumping or falling.
        boolean airborne = !player.isOnGround() && player.getVelocity().y != 0.0;
        if (airborne) walk = 0f;
        if (pose == null || poseLength() != joints.length) pose = new CillopsRig.Pose(joints.length);
        for (int i = 1; i < mesh.bones.length; i++) {
            pose.target(i, CillopsRig.limbTarget(roles[i], walk),
                    roles[i] == CillopsRig.Role.HEAD ? CillopsRig.headYawTarget(state.relativeHeadYaw) : 0f);
        }
        // About 70 ms worth of easing at 20 TPS; large enough to remove pops,
        // small enough that attacks still read correctly.
        pose.approach(Math.clamp(delta * 0.5f, 0f, 1f));
        joints[0].identity();
        for (int i = 1; i < mesh.bones.length; i++) {
            CillopsMesh.Bone bone = mesh.bones[i];
            float tilt = roles[i] == CillopsRig.Role.HEAD ? CillopsRig.headTiltTarget(state.pitch) : 0f;
            CillopsRig.applyPosed(joints[i], joints[bone.parent()], bone, roles[i], pose.x(i), pose.y(i), tilt);
        }
        for (int i = 0; i < mesh.weights.length; i++) {
            float x = mesh.positions[i * 3], y = mesh.positions[i * 3 + 1], z = mesh.positions[i * 3 + 2];
            int a = mesh.boneA[i], b = mesh.boneB[i];
            joints[a].transformPosition(x, y, z, first);
            if (a == b || mesh.weights[i] >= 0.99999f) {
                posed[i * 3] = first.x; posed[i * 3 + 1] = first.y; posed[i * 3 + 2] = first.z;
            } else {
                joints[b].transformPosition(x, y, z, second);
                float weight = mesh.weights[i];
                posed[i * 3] = first.x * weight + second.x * (1 - weight);
                posed[i * 3 + 1] = first.y * weight + second.y * (1 - weight);
                posed[i * 3 + 2] = first.z * weight + second.z * (1 - weight);
            }
        }
        for (int i = 0; i < mesh.indices.length; i++) {
            int vertex = mesh.indices[i], p = i * 5;
            triangles[p] = posed[vertex * 3]; triangles[p + 1] = posed[vertex * 3 + 1]; triangles[p + 2] = posed[vertex * 3 + 2];
            triangles[p + 3] = mesh.uv[vertex * 2]; triangles[p + 4] = mesh.uv[vertex * 2 + 1];
        }
    }

    private int poseLength() {
        return pose == null ? -1 : joints == null ? -1 : joints.length;
    }

    public void render(MatrixStack matrices, RenderBatch batch) {
        if (mesh == null || selected == null) return;
        Matrix4f matrix = new Matrix4f(matrices.peek().getPositionMatrix()).mul(transform);
        Render3D.texturedModel(batch, layer(selected), matrix, triangles, colors);
        RenderProfiler.add("Character triangles", mesh.indices.length / 3L);
        com.blacklist.loader.WorldSmoke.characterRendered(selected.label);
        com.blacklist.loader.WorldSmoke.characterSubmitted(selected.label);
    }

    /** GUI-only bind-pose draw; no live player/world or world render cache is reused. */
    public void renderMenu(CillopsCharacter character, MatrixStack matrices,
            net.minecraft.client.render.VertexConsumerProvider.Immediate buffers, float modelScale) {
        load(character);
        Matrix4f matrix=new Matrix4f(matrices.peek().getPositionMatrix());
        float unit=1.8f*modelScale/mesh.height;
        matrix.translate(0,1.5f,0).scale(-unit,-unit,unit).translate(0,-mesh.minY,0);
        var vertices=buffers.getBuffer(layer(character));
        for(int index:mesh.indices) vertices.vertex(matrix,mesh.positions[index*3],mesh.positions[index*3+1],mesh.positions[index*3+2])
                .texture(mesh.uv[index*2],mesh.uv[index*2+1]).color(0xFFFFFFFF);
        buffers.draw();
    }

    /** Approximate held-item attachment from the selected model's hand bone. */
    public boolean attach(Arm arm, MatrixStack matrices, float baseScale) {
        if (mesh == null) return false;
        boolean right = arm == Arm.RIGHT;
        for (int i = 1; i < mesh.bones.length; i++) {
            String n = mesh.bones[i].name().toLowerCase(Locale.ROOT);
            boolean side = right ? (n.contains("right") || n.endsWith("r") || n.contains("_r_") || n.endsWith(".r"))
                    : (n.contains("left") || n.endsWith("l") || n.contains("_l_") || n.endsWith(".l"));
            if (!side || !n.contains("hand") || n.contains("end") || n.contains("ik_")) continue;
            CillopsMesh.Bone bone = mesh.bones[i];
            joints[i].transformPosition(bone.x(), bone.y(), bone.z(), first);
            float unit = 1.8f * scale / mesh.height, denominator = Math.max(0.001f, baseScale * 0.9375f);
            matrices.translate(-first.x * unit / denominator,
                    1.501 - ((first.y - mesh.minY) * unit * (sneaking ? 0.8333333f : 1.0f) / denominator),
                    first.z * unit / denominator);
            matrices.translate((right ? 1f : -1f) / 16f, -0.625f, 0.125f);
            return true;
        }
        return false;
    }
}
