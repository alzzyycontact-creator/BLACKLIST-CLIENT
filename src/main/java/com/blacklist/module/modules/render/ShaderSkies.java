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
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.joml.Matrix4f;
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
import com.blacklist.render.RenderFrameContext;

/**
 * Shader Skies: animated skies (assets/vamp/shaders/core/shader_sky.fsh), ported from the Shader Skies mod and
 * extended. Instead of hooking Minecraft's sky renderer, the sky is drawn after the world over every pixel where
 * only sky is visible (depth at the far plane), so it works without mixins and the rain's puddles reflect it.
 * The vanilla sun, moon and stars are covered, as in the original mod.
 */
public final class ShaderSkies extends Module {
   @Override public java.util.Set<com.blacklist.module.NetworkImpact> getNetworkImpacts() {
      return java.util.Set.of(com.blacklist.module.NetworkImpact.RENDER_ONLY);
   }
   private static final Logger LOGGER = LoggerFactory.getLogger("BlackList");
   private static final List<String> SKIES = List.of("Nebula", "Lines", "Aurora", "Galaxy", "Synthwave", "Twilight", "Void Rift");
   private static final int CONFIG_BYTES = 192;

   /** Colours each sky had in the original mod (colour 1, colour 2), for the "Sky Default" colour mode. */
   private static final float[][][] DEFAULTS = {
      {{0.55F, 0.05F, 0.65F}, {0.05F, 0.35F, 1.0F}},  // nebula
      {{1.0F, 1.0F, 1.0F}, {0.78F, 0.88F, 1.0F}},     // lines
      {{0.1F, 1.0F, 0.45F}, {0.7F, 0.2F, 0.9F}},      // aurora
      {{0.55F, 0.6F, 1.0F}, {1.0F, 0.75F, 0.5F}},     // galaxy
      {{0.95F, 0.2F, 0.75F}, {1.0F, 0.55F, 0.2F}},    // synthwave
      {{0.45F, 0.3F, 0.95F}, {1.0F, 0.5F, 0.35F}},    // twilight
      {{0.7F, 0.25F, 1.0F}, {0.15F, 0.55F, 0.75F}}    // void rift
   };

   private static final RenderPipeline SKY = RenderPipeline.builder(new RenderPipeline.Snippet[0])
      .withLocation(Identifier.of("blacklist-client", "pipeline/shader_sky"))
      .withVertexShader("core/screenquad")
      .withFragmentShader(Identifier.of("blacklist-client", "core/shader_sky"))
      .withSampler("DepthSampler")
      .withUniform("SkyConfig", UniformType.UNIFORM_BUFFER)
      .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
      .withColorWrite(true, false)
      .withDepthWrite(false)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .build();
   private static final Supplier<String> PASS_LABEL = () -> "BlackList shader sky";

   private final ModeSetting sky = addSetting(new ModeSetting("Sky", "Sky", "Nebula", SKIES.toArray(String[]::new)));
   private final NumberSetting speed = addSetting(new NumberSetting("Speed", "Speed", 1.0, 0.0, 3.0, 0.05));
   private final NumberSetting amount = addSetting(new NumberSetting("Amount", "Amount", 5.0, 1.0, 12.0, 1.0));
   private final NumberSetting glow = addSetting(new NumberSetting("Glow", "Glow", 1.0, 0.0, 3.0, 0.05));
   private final NumberSetting wiggle = addSetting(new NumberSetting("Wiggle", "Wiggle", 0.3, 0.0, 1.0, 0.05));
   private final BooleanSetting stars = addSetting(new BooleanSetting("Stars", "Stars", true));
   private final ModeSetting colorMode = addSetting(new ModeSetting("Color Mode", "Color Mode", "Theme", List.of("Theme", "Custom", "Sky Default", "Rainbow").toArray(String[]::new)));
   private final ColorSetting color1 = addSetting(new ColorSetting("Color 1", "Color 1", 0xFF9D6BFF));
   private final ColorSetting color2 = addSetting(new ColorSetting("Color 2", "Color 2", 0xFF5AC8FF));
   private final NumberSetting opacity = addSetting(new NumberSetting("Opacity", "Opacity", 1.0, 0.1, 1.0, 0.05));
   private final NumberSetting dayFade = addSetting(new NumberSetting("Day Fade", "Day Fade", 0.0, 0.0, 1.0, 0.05));
   private final BooleanSetting overworldOnly = addSetting(new BooleanSetting("Overworld Only", "Overworld Only", true));

   private GpuBuffer configBuffer;
   private GpuBufferSlice configSlice;
   private ByteBuffer configData;
   private boolean warned;
   private final java.util.Set<String> reviewed = new java.util.HashSet<>();
   private float skyTime;
   private long lastNanos;

   public ShaderSkies() {
      super("Shader Skies", "Original animated shader skies; controlled through Sky", Category.VISUALS, -1);
      this.color1.visibleWhen(() -> this.colorMode.getValue().equals("Custom"));
      this.color2.visibleWhen(() -> this.colorMode.getValue().equals("Custom"));
   }

   /** Original hidden backend is enabled through the single Sky facade, including legacy keybinds. */
   @Override public void onEnable() {
      var world=CustomSky.getInstance();if(world!=null)world.disable();
      var shader=SkyShader.getInstance();if(shader!=null)shader.disable();
   }

   public static void disableForLegacySky() {
      var instance=com.blacklist.control.ControlServices.module(ShaderSkies.class);
      if(instance!=null)instance.disable();
   }

   public void reviewVerify() {
      if(!Boolean.getBoolean("blacklist.smoke.vampTour"))throw new IllegalStateException("Review is opt-in");
      if(!reviewed.containsAll(SKIES))throw new IllegalStateException("Sky modes not rendered: "+reviewed);
      LOGGER.info("PASS: all seven original shader skies compiled and rendered: {}",reviewed);
   }

   public ModeSetting styleSelector() { return sky; }

   @Override
   public void onDisable() {
      if (RenderSystem.isOnRenderThread()) {
         this.release();
      } else {
         MinecraftClient.getInstance().execute(() -> {
            if (!this.isEnabled()) {
               this.release();
            }
         });
      }
      super.onDisable();
   }

   public void release() {
      lastNanos=0;
      if (this.configBuffer != null) {
         this.configBuffer.close();
         this.configBuffer = null;
      }
      this.configSlice = null;
      this.configData = null;
   }

   // HIGH: runs before Rain and other world effects, so they draw on top of the sky
   public void onWorldRender(float tickDelta, Matrix4f matrix) {
      if(!isRuntimeActive())return;
      MinecraftClient mc = MinecraftClient.getInstance();
      ClientWorld world = mc.world;
      if (world == null || mc.player == null || mc.gameRenderer.isRenderingPanorama()) {
         return;
      }
      if (RenderSystem.outputColorTextureOverride != null || RenderSystem.outputDepthTextureOverride != null || ShaderPackCheck.inUse()) {
         return;
      }
      if (this.overworldOnly.getValue() && world.getRegistryKey() != World.OVERWORLD) {
         return;
      }
      Framebuffer fb = mc.getFramebuffer();
      if (fb.getColorAttachment() == null || fb.getDepthAttachmentView() == null || fb.textureWidth <= 0 || fb.textureHeight <= 0) {
         return;
      }
      long now = System.nanoTime();
      float dt = this.lastNanos == 0L ? 0.0F : Math.min(0.1F, (now - this.lastNanos) / 1.0E9F);
      this.lastNanos = now;
      this.skyTime = (this.skyTime + dt * this.speed.getValue().floatValue()) % 100000.0F;

      float alpha = this.opacity.getValue().floatValue() * (1.0F - this.dayFade.getValue().floatValue() * daylight(world, tickDelta));
      if (alpha < 0.01F) {
         return;
      }
      GpuDevice device = RenderSystem.getDevice();
      if (!this.ready(device)) {
         return;
      }
      if (this.configBuffer == null) {
         this.configBuffer = device.createBuffer(() -> "BlackList shader sky config", 136, (long)CONFIG_BYTES);
         this.configSlice = this.configBuffer.slice();
         this.configData = BufferUtils.createByteBuffer(CONFIG_BYTES);
      }
      this.writeConfig(matrix, alpha);
      CommandEncoder encoder = device.createCommandEncoder();
      encoder.writeToBuffer(this.configSlice, this.configData);
      try (RenderPass pass = encoder.createRenderPass(PASS_LABEL, fb.getColorAttachmentView(), OptionalInt.empty())) {
         pass.setPipeline(SKY);
         pass.setUniform("SkyConfig", this.configSlice);
         pass.bindTexture("DepthSampler", fb.getDepthAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
         pass.draw(0, 3);
         if(Boolean.getBoolean("blacklist.smoke.vampTour"))reviewed.add(sky.getValue());
      }
   }

   /** 1 at noon, 0 at night, smooth around sunrise and sunset (time 0 = sunrise, 6000 = noon). */
   private static float daylight(ClientWorld world, float tickDelta) {
      double tod = (((world.getTimeOfDay() % 24000L) + 24000L) % 24000L) / 24000.0;
      float sun = (float)Math.sin(tod * Math.PI * 2.0);
      return Math.max(0.0F, Math.min(1.0F, sun * 2.0F + 0.5F));
   }

   private boolean ready(GpuDevice device) {
      if (device.precompilePipeline(SKY).isValid()) {
         this.warned = false;
         return true;
      }
      if (!this.warned) {
         this.warned = true;
         LOGGER.warn("Shader sky did not compile; the normal sky is kept");
      }
      return false;
   }

   private void writeConfig(Matrix4f matrix, float alpha) {
      new Matrix4f(RenderFrameContext.projection()).invert().get(0, this.configData);
      new Matrix4f(matrix).invert().get(64, this.configData);
      this.vec(128, this.skyTime, this.amount.getValue().floatValue(), this.glow.getValue().floatValue(), this.wiggle.getValue().floatValue());
      int index = Math.max(0, SKIES.indexOf(this.sky.getValue()));
      float[] a;
      float[] b;
      switch (this.colorMode.getValue()) {
         case "Custom" -> {
            a = rgb(this.color1.getValue());
            b = rgb(this.color2.getValue());
         }
         case "Sky Default" -> {
            a = DEFAULTS[index][0];
            b = DEFAULTS[index][1];
         }
         case "Rainbow" -> {
            float h = (float)((System.currentTimeMillis() % 20000L) / 20000.0);
            a = rgb(Color.HSBtoRGB(h, 0.7F, 1.0F));
            b = rgb(Color.HSBtoRGB(h + 0.33F, 0.7F, 1.0F));
         }
         default -> {
            // theme: the accent, and the accent turned a little around the colour wheel
            int accent = Theme.accent;
            a = rgb(accent);
            float[] hsb = Color.RGBtoHSB(accent >> 16 & 0xFF, accent >> 8 & 0xFF, accent & 0xFF, null);
            b = rgb(Color.HSBtoRGB(hsb[0] - 0.12F, Math.min(1.0F, hsb[1] * 0.9F), Math.max(0.75F, hsb[2])));
         }
      }
      this.vec(144, a[0], a[1], a[2], alpha);
      this.vec(160, b[0], b[1], b[2], (float)index);
      this.vec(176, this.stars.getValue() ? 1.0F : 0.0F, 0.0F, 0.0F, 0.0F);
   }

   private static float[] rgb(int argb) {
      return new float[]{(argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F};
   }

   private void vec(int offset, float x, float y, float z, float w) {
      this.configData.putFloat(offset, x);
      this.configData.putFloat(offset + 4, y);
      this.configData.putFloat(offset + 8, z);
      this.configData.putFloat(offset + 12, w);
   }
}
