package com.blacklist.module.modules.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import net.minecraft.util.Identifier;
import org.lwjgl.BufferUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.blacklist.render.Theme;
import com.blacklist.module.Module;
import com.blacklist.module.Category;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;

/**
 * Glass Hands: your hands and held items turn into frosted glass. The hand is drawn into its own buffer,
 * the scene behind it is blurred, and the two are combined with a tint and a glowing edge.
 * HeldItemRendererGlassMixin calls beginCapture / endCapture around the hand drawing.
 *
 * In third person (F5) the same treatment is given to your whole body: the body is drawn into its own buffer
 * (instead of the world), and then goes through exactly the same glass shader as the hands.
 */
public final class Glass extends Module {
   @Override public java.util.Set<com.blacklist.module.NetworkImpact> getNetworkImpacts() {
      return java.util.Set.of(com.blacklist.module.NetworkImpact.RENDER_ONLY);
   }
   private static final Logger LOGGER = LoggerFactory.getLogger("BlackList");

   private static final RenderPipeline COMPOSITE = RenderPipeline.builder(new RenderPipeline.Snippet[0])
      .withLocation(Identifier.of("blacklist-client", "pipeline/glass_hands"))
      .withVertexShader("core/screenquad")
      .withFragmentShader(Identifier.of("blacklist-client", "core/glass_hands"))
      .withSampler("HandSampler")
      .withSampler("BlurSampler")
      .withUniform("GlassConfig", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withColorWrite(true, false)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .build();
   private static final Supplier<String> PASS_LABEL = () -> "BlackList glass hands";
   private static final Supplier<String> BUFFER_LABEL = () -> "BlackList glass hands config";

   /** The enabled instance; read by the hand-render mixin. */
   public static volatile Glass active;

   private final BooleanSetting hands = addSetting(new BooleanSetting("Hands", "Glass hands and held items in first person", true));
   private final BooleanSetting glassBody = addSetting(new BooleanSetting("Body", "Body", true));
   private final NumberSetting strength = addSetting(new NumberSetting("Blur Strength", "Blur Strength", 14.0, 2.0, 40.0, 1.0));
   private final NumberSetting quality = addSetting(new NumberSetting("Quality", "Quality", 3.0, 1.0, 5.0, 1.0));
   private final NumberSetting saturation = addSetting(new NumberSetting("Saturation", "Saturation", 0.7, 0.0, 2.0, 0.1));
   private final ModeSetting tintMode = addSetting(new ModeSetting("Tint Mode", "Tint Mode", "Theme", List.of("Theme", "Custom").toArray(String[]::new)));
   private final ColorSetting tintColor = addSetting(new ColorSetting("Tint Color", "Tint Color", 0xFFA020F0));
   private final NumberSetting tintIntensity = addSetting(new NumberSetting("Tint Intensity", "Tint Intensity", 0.2, 0.0, 1.0, 0.01));
   private final NumberSetting detail = addSetting(new NumberSetting("Hand Detail", "Hand Detail", 0.6, 0.0, 1.0, 0.05));
   private final BooleanSetting edgeGlow = addSetting(new BooleanSetting("Edge Glow", "Edge Glow", true));
   private final NumberSetting edgeStrength = addSetting(new NumberSetting("Edge Strength", "Edge Strength", 0.6, 0.0, 1.0, 0.05));
   private final NumberSetting edgeReach = addSetting(new NumberSetting("Edge Width", "Edge Width", 2.0, 1.0, 6.0, 0.5));
   private final ModeSetting edgeMode = addSetting(new ModeSetting("Edge Color Mode", "Edge Color Mode", "Theme", List.of("Theme", "Custom").toArray(String[]::new)));
   private final ColorSetting edgeColor = addSetting(new ColorSetting("Edge Color", "Edge Color", 0xFFC060FF));
   private final BooleanSetting shimmer = addSetting(new BooleanSetting("Shimmer", "Shimmer", true));
   private final NumberSetting shimmerSpeed = addSetting(new NumberSetting("Shimmer Speed", "Shimmer Speed", 0.5, 0.1, 2.0, 0.1));

   private static SimpleFramebuffer hand;
   private static BlurChain blur;
   private static GpuBuffer configBuffer;
   private static GpuBufferSlice configSlice;
   private static ByteBuffer configData;
   private static boolean capturing;
   private static boolean warned;
   private static int reviewedHands, reviewedBodies;

   public Glass() {
      super("Glass", "Frosted glass for hands, held items and your third-person body", Category.VISUALS, -1);
      this.tintColor.visibleWhen(() -> this.tintMode.getValue().equals("Custom"));
      this.edgeStrength.visibleWhen(this.edgeGlow::getValue);
      this.edgeReach.visibleWhen(this.edgeGlow::getValue);
      this.edgeMode.visibleWhen(this.edgeGlow::getValue);
      this.edgeColor.visibleWhen(() -> this.edgeGlow.getValue() && this.edgeMode.getValue().equals("Custom"));
      this.shimmer.visibleWhen(this.edgeGlow::getValue);
      this.shimmerSpeed.visibleWhen(() -> this.edgeGlow.getValue() && this.shimmer.getValue());
   }

   @Override
   public void onEnable() {
      active = this;
      super.onEnable();
   }

   @Override
   public void onDisable() {
      active = null;
      if (RenderSystem.isOnRenderThread()) {
         release();
      } else {
         MinecraftClient.getInstance().execute(Glass::releaseIfOff);
      }
      super.onDisable();
   }

   private static void releaseIfOff() {
      if (active == null) {
         release();
      }
   }

   // ------------------------------------------------------------------ glass body (third person)

   /** The render state of your own character while it should be glass; set by PlayerEntityRendererGlassBodyMixin. */
   public static volatile PlayerEntityRenderState localBodyState;
   private static boolean worldPass;
   private static boolean bodyShadersOk;
   private static boolean bodyRecorded;
   private static BufferAllocator bodyAllocator;
   private static VertexConsumerProvider.Immediate bodyImmediate;
   private static SimpleFramebuffer bodyFb;

   public static void applyBodyGlass(Entity entity, PlayerEntityRenderState state) {
      Glass module = active;
      MinecraftClient mc = MinecraftClient.getInstance();
      boolean mine = module != null && module.isRuntimeActive() && module.glassBody.getValue() && entity == mc.player
         && !mc.options.getPerspective().isFirstPerson();
      if (mine) {
         localBodyState = state;
      } else if (localBodyState == state) {
         localBodyState = null;
      }
   }

   /** Start of a world pass: drop anything left over and check the glass shaders are usable. */
   public static void beginWorldPass() {
      worldPass = !com.blacklist.render.streamproof.StreamProofRuntime.hidingWorldEffects()
         && !com.blacklist.render.VisualRuntime.quarantined("Glass Body");
      discardBody();
      Glass module = active;
      bodyShadersOk = false;
      if (worldPass && module != null && module.isRuntimeActive() && module.glassBody.getValue() && !ShaderPackCheck.inUse()) {
         GpuDevice device = RenderSystem.getDevice();
         bodyShadersOk = device != null && ready(device);
      }
   }

   public static void endWorldPass() {
      worldPass = false;
   }

   private static boolean bodyIsMine(Object state) {
      return worldPass && bodyShadersOk && state != null && state == localBodyState;
   }

   /** True while the normal body model must not be drawn because the glass version replaces it. */
   public static boolean hidesBody(LivingEntityRenderState state) {
      return bodyIsMine(state);
   }

   public static boolean wantsBody(PlayerEntityRenderState state) {
      return bodyIsMine(state);
   }

   public static boolean hasBody() {
      return bodyRecorded;
   }

   /** Called while your character is submitted for drawing: remember the posed body so it can be drawn glass later. */
   public static void recordBody(PlayerEntityRenderState state, PlayerEntityModel model, MatrixStack matrices, int light, Identifier skin) {
      try {
         if (skin == null) {
            bodyShadersOk = false;
            return;
         }
         if (bodyImmediate == null) {
            bodyAllocator = new BufferAllocator(1 << 17);
            bodyImmediate = VertexConsumerProvider.immediate(bodyAllocator);
         }
         model.setAngles(state);
         VertexConsumer consumer = bodyImmediate.getBuffer(RenderLayers.entityTranslucent(skin));
         model.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV, -1);
         bodyRecorded = true;
      } catch (RuntimeException e) {
         LOGGER.warn("Glass body failed, using the normal body", e);
         bodyShadersOk = false;
         discardBody();
      }
   }

   private static void discardBody() {
      bodyRecorded = false;
      bodyImmediate = null;
      if (bodyAllocator != null) {
         bodyAllocator.close();
         bodyAllocator = null;
      }
   }

   /** After the world is drawn: draw the recorded body into its own buffer and run the glass shader over it. */
   public static void renderBody(Matrix4f positionMatrix) {
      if (!bodyRecorded || bodyImmediate == null) {
         return;
      }
      bodyRecorded = false;
      MinecraftClient mc = MinecraftClient.getInstance();
      Framebuffer main = mc.getFramebuffer();
      Glass module = active;
      GpuDevice device = RenderSystem.getDevice();
      boolean glass = module != null && bodyShadersOk && !capturing
         && RenderSystem.outputColorTextureOverride == null && RenderSystem.outputDepthTextureOverride == null
         && main.getColorAttachment() != null && main.getDepthAttachmentView() != null
         && main.textureWidth > 0 && main.textureHeight > 0;

      Matrix4fStack modelView = RenderSystem.getModelViewStack();
      modelView.pushMatrix();
      modelView.mul(positionMatrix);
      try {
         if (!glass) {
            bodyImmediate.draw(); // fall back to the normal-looking body so you never vanish
            return;
         }
         ensureShared(device);
         if (bodyFb == null) {
            bodyFb = new SimpleFramebuffer("BlackList glass body", main.textureWidth, main.textureHeight, true);
         } else if (bodyFb.textureWidth != main.textureWidth || bodyFb.textureHeight != main.textureHeight) {
            bodyFb.resize(main.textureWidth, main.textureHeight);
         }
         device.createCommandEncoder().clearColorAndDepthTextures(bodyFb.getColorAttachment(), 0, bodyFb.getDepthAttachment(), 1.0);
         RenderSystem.outputColorTextureOverride = bodyFb.getColorAttachmentView();
         RenderSystem.outputDepthTextureOverride = main.getDepthAttachmentView(); // so walls and mobs still hide the body
         try {
            bodyImmediate.draw();
         } finally {
            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
         }
      } finally {
         modelView.popMatrix();
      }
      if (glass) {
         if(Boolean.getBoolean("blacklist.smoke.vampTour"))reviewedBodies++;
         module.compose(bodyFb.getColorAttachmentView());
      }
   }

   private static void ensureShared(GpuDevice device) {
      if (blur == null) {
         blur = new BlurChain("BlackList glass hands");
         configBuffer = device.createBuffer(BUFFER_LABEL, 136, 64L);
         configSlice = configBuffer.slice();
         configData = BufferUtils.createByteBuffer(64);
      }
   }

   // ------------------------------------------------------------------ capture (called by the mixin)

   public static void failSafe(RuntimeException failure) {
      Glass module=active;
      if(module!=null)module.disable();else release();
      LOGGER.warn("Glass capture failed; restored vanilla rendering",failure);
   }

   public static boolean beginCapture() {
      Glass module = active;
      if (module == null || !module.isRuntimeActive() || !module.hands.getValue() || capturing) {
         return false;
      }
      if (RenderSystem.outputColorTextureOverride != null || RenderSystem.outputDepthTextureOverride != null) {
         return false;
      }
      MinecraftClient mc = MinecraftClient.getInstance();
      Framebuffer main = mc.getFramebuffer();
      if (mc.world == null || mc.gameRenderer.isRenderingPanorama() || main.getColorAttachment() == null
         || main.textureWidth <= 0 || main.textureHeight <= 0 || ShaderPackCheck.inUse()) {
         return false;
      }
      GpuDevice device = RenderSystem.getDevice();
      if (!ready(device)) {
         return false;
      }
      ensureShared(device);
      if (hand == null) {
         hand = new SimpleFramebuffer("BlackList glass hands", main.textureWidth, main.textureHeight, true);
      } else if (hand.textureWidth != main.textureWidth || hand.textureHeight != main.textureHeight) {
         hand.resize(main.textureWidth, main.textureHeight);
      }
      device.createCommandEncoder().clearColorAndDepthTextures(hand.getColorAttachment(), 0, hand.getDepthAttachment(), 1.0);
      RenderSystem.outputColorTextureOverride = hand.getColorAttachmentView();
      RenderSystem.outputDepthTextureOverride = hand.getDepthAttachmentView();
      capturing = true;
      return true;
   }

   public static void endCapture(boolean drawn) {
      if (!capturing) {
         return;
      }
      capturing = false;
      RenderSystem.outputColorTextureOverride = null;
      RenderSystem.outputDepthTextureOverride = null;
      Glass module = active;
      if (drawn && module != null) {
         if(Boolean.getBoolean("blacklist.smoke.vampTour"))reviewedHands++;
         module.compose(hand.getColorAttachmentView());
      }
   }

   private static boolean ready(GpuDevice device) {
      if (device.precompilePipeline(COMPOSITE).isValid() && BlurChain.compiled(device)) {
         warned = false;
         return true;
      }
      if (!warned) {
         warned = true;
         LOGGER.warn("Glass Hands shaders did not compile; the hand is drawn as usual");
      }
      return false;
   }

   private void compose(GpuTextureView overlay) {
      Framebuffer main = MinecraftClient.getInstance().getFramebuffer();
      CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();

      // the main buffer holds the world without hands right now: blur it for the "behind the glass" look
      GpuTextureView blurred = blur.blur(
         encoder, main.getColorAttachmentView(), main.textureWidth, main.textureHeight,
         this.strength.getValue().floatValue(), this.quality.getValue().intValue()
      );

      int tint = this.tintMode.getValue().equals("Theme") ? Theme.accent : this.tintColor.getValue();
      int edge = this.edgeMode.getValue().equals("Theme") ? Theme.secondary : this.edgeColor.getValue();
      float scale = Math.max(1.0F, (float)main.textureHeight / 1080.0F);
      float phase = 0.0F;
      float shimmerAmount = 0.0F;
      if (this.edgeGlow.getValue() && this.shimmer.getValue()) {
         long period = (long)(5.0E9 / Math.max(0.1F, this.shimmerSpeed.getValue().floatValue()));
         phase = (float)((double)(System.nanoTime() % period) / (double)period);
         shimmerAmount = 0.8F;
      }

      putColor(0, tint, this.tintIntensity.getValue().floatValue());
      putColor(16, edge, this.edgeGlow.getValue() ? this.edgeStrength.getValue().floatValue() : 0.0F);
      configData.putFloat(32, this.saturation.getValue().floatValue());
      configData.putFloat(36, this.detail.getValue().floatValue());
      configData.putFloat(40, this.edgeReach.getValue().floatValue() * scale);
      configData.putFloat(44, phase);
      configData.putFloat(48, shimmerAmount);
      configData.putFloat(52, 0.0F);
      configData.putFloat(56, 0.0F);
      configData.putFloat(60, 0.0F);
      encoder.writeToBuffer(configSlice, configData);

      try (RenderPass pass = encoder.createRenderPass(PASS_LABEL, main.getColorAttachmentView(), OptionalInt.empty())) {
         pass.setPipeline(COMPOSITE);
         pass.setUniform("GlassConfig", configSlice);
         pass.bindTexture("HandSampler", overlay, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
         pass.bindTexture("BlurSampler", blurred, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
         pass.draw(0, 3);
      }
   }

   private static void putColor(int offset, int argb, float w) {
      configData.putFloat(offset, (float)(argb >> 16 & 0xFF) / 255.0F);
      configData.putFloat(offset + 4, (float)(argb >> 8 & 0xFF) / 255.0F);
      configData.putFloat(offset + 8, (float)(argb & 0xFF) / 255.0F);
      configData.putFloat(offset + 12, w);
   }

   /** Called by the opt-in disposable-world review after first/third person rendering. */
   public static void reviewVerify() {
      if(!Boolean.getBoolean("blacklist.smoke.vampTour"))throw new IllegalStateException("Review is opt-in");
      if(reviewedHands==0 || reviewedBodies==0)throw new IllegalStateException("Glass capture missing: hands="+reviewedHands+", body="+reviewedBodies);
      LOGGER.info("PASS: Glass hand and third-person body shaders composed; hands={}, body={}",reviewedHands,reviewedBodies);
   }

   public static void release() {
      if (capturing) {
         capturing = false;
         RenderSystem.outputColorTextureOverride = null;
         RenderSystem.outputDepthTextureOverride = null;
      }
      discardBody();
      localBodyState = null;
      if (bodyFb != null) {
         bodyFb.delete();
         bodyFb = null;
      }
      if (hand != null) {
         hand.delete();
         hand = null;
      }
      if (blur != null) {
         blur.release();
         blur = null;
      }
      if (configBuffer != null) {
         configBuffer.close();
         configBuffer = null;
      }
      configSlice = null;
      configData = null;
   }
}
