package com.wzz.starsource.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.wzz.starsource.entity.EntitySuperDimension;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import mods.flammpfeil.slashblade.client.renderer.model.obj.Face;
import mods.flammpfeil.slashblade.client.renderer.model.obj.GroupObject;
import mods.flammpfeil.slashblade.client.renderer.model.obj.Vertex;
import mods.flammpfeil.slashblade.client.renderer.model.obj.WavefrontObject;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public class RenderSuperDimension extends EntityRenderer<EntitySuperDimension> {
  private static WavefrontObject model = null;
  private static final ResourceLocation MODEL_LOCATION =
      ResourceLocation.fromNamespaceAndPath("slashblade", "model/util/slashdim.obj");
  private static final ResourceLocation TEXTURE_LOCATION =
      ResourceLocation.fromNamespaceAndPath("slashblade", "model/util/slashdim.png");

  private abstract static class Layer extends RenderType {
    private Layer() {
      super(
          "unused",
          DefaultVertexFormat.POSITION_COLOR,
          VertexFormat.Mode.TRIANGLES,
          256,
          false,
          false,
          () -> {},
          () -> {});
    }

    static final RenderType TYPE =
        RenderType.create(
            (String) "super_dimension",
            (VertexFormat) DefaultVertexFormat.POSITION_COLOR,
            (VertexFormat.Mode) VertexFormat.Mode.TRIANGLES,
            (int) 256,
            (boolean) false,
            (boolean) true,
            (RenderType.CompositeState)
                RenderType.CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    .createCompositeState(false));
  }

  private static final RenderType SUPER_DIMENSION_RENDER_TYPE = Layer.TYPE;

  public RenderSuperDimension(EntityRendererProvider.Context context) {
    super(context);
  }

  public float scale(EntitySuperDimension entitySuperDimension) {
    return 0.1f;
  }

  public void render(
      EntitySuperDimension entity,
      float entityYaw,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight) {
    if (model == null && MODEL_LOCATION != null) {
      model = new WavefrontObject(MODEL_LOCATION);
    }
    poseStack.pushPose();
    int color = entity.getColor();
    int lifetime = entity.getLifeTime();
    int seed = entity.getPersistentData().getInt("seed");
    double deathTime = lifetime;
    double remainingTime = Math.max(0.0f, (float) (lifetime - entity.tickCount) - partialTick);
    double baseAlpha = Math.sin(1.5707963267948966 * Math.min(1.0, remainingTime / deathTime));
    RandomSource random = RandomSource.create((long) seed);
    List<Integer> colors = Arrays.asList(0xFF0000, 65280, 255, 0xFFFF00, 0xFF00FF, 65535);
    if (color == 0x3333FF) {
      color = colors.get(random.nextInt(colors.size()));
    }
    float rotParTicks = 200.0f;
    float rotation =
        (float) entity.tickCount % rotParTicks / rotParTicks * 360.0f
            + partialTick * (360.0f / rotParTicks);
    float scale = this.scale(entity);
    poseStack.scale(scale, scale, scale);
    poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
    this.renderMainBody(poseStack, bufferSource, entity, color, baseAlpha, partialTick);
    this.renderWaveEffect(poseStack, bufferSource, entity, color, baseAlpha, partialTick);
    poseStack.popPose();
  }

  public float layerScale(EntitySuperDimension superDimension, int i) {
    return (float) Math.pow(0.95, i);
  }

  private void renderMainBody(
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      EntitySuperDimension entity,
      int color,
      double alpha,
      float partialTick) {
    VertexConsumer vertexConsumer = bufferSource.getBuffer(SUPER_DIMENSION_RENDER_TYPE);
    for (int i = 0; i < 5; ++i) {
      poseStack.pushPose();
      float layerScale = this.layerScale(entity, i);
      poseStack.scale(layerScale, layerScale, layerScale);
      float layerAlpha = (float) (alpha * (1.0 - (double) i * 0.1) * 0.4);
      this.renderModelPart(poseStack, vertexConsumer, "base", color, layerAlpha);
      poseStack.popPose();
    }
  }

  private void renderWaveEffect(
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      EntitySuperDimension entity,
      int color,
      double alpha,
      float partialTick) {
    VertexConsumer vertexConsumer = bufferSource.getBuffer(SUPER_DIMENSION_RENDER_TYPE);
    Color col = new Color(color);
    float[] hsb = Color.RGBtoHSB(col.getRed(), col.getGreen(), col.getBlue(), null);
    int loop = 6;
    for (int i = 0; i < loop; ++i) {
      poseStack.pushPose();
      float ticks = 15.0f;
      float wave =
          ((float) entity.tickCount + ticks / (float) loop * (float) i + partialTick) % ticks;
      double waveScale = 1.0 + 0.03 * (double) wave;
      poseStack.scale((float) waveScale, (float) waveScale, (float) waveScale);
      float[] hsbModified = Arrays.copyOf(hsb, hsb.length);
      hsbModified[0] = (hsbModified[0] + (float) i / (float) loop) % 1.0f;
      int modifiedColor = Color.HSBtoRGB(hsbModified[0], hsbModified[1], hsbModified[2]);
      float waveAlpha = (float) (alpha * 0.7);
      this.renderModelPart(poseStack, vertexConsumer, "base", modifiedColor, waveAlpha);
      poseStack.popPose();
    }
  }

  private void renderModelPart(
      PoseStack poseStack, VertexConsumer consumer, String partName, int color, float alpha) {
    if (model == null) {
      float red = (float) (color >> 16 & 0xFF) / 255.0f;
      float green = (float) (color >> 8 & 0xFF) / 255.0f;
      float blue = (float) (color & 0xFF) / 255.0f;
      this.renderFallbackCube(poseStack, consumer, red, green, blue, alpha);
      return;
    }
    float red = (float) (color >> 16 & 0xFF) / 255.0f;
    float green = (float) (color >> 8 & 0xFF) / 255.0f;
    float blue = (float) (color & 0xFF) / 255.0f;
    PoseStack.Pose pose = poseStack.last();
    for (GroupObject group : RenderSuperDimension.model.groupObjects) {
      if (!partName.equals("base") && !group.name.equals(partName)) continue;
      for (Face face : group.faces) {
        if (face.vertices.length < 3) continue;
        for (int i = 0; i < face.vertices.length - 2; ++i) {
          this.renderVertex(consumer, pose, face.vertices[0], red, green, blue, alpha);
          this.renderVertex(consumer, pose, face.vertices[i + 1], red, green, blue, alpha);
          this.renderVertex(consumer, pose, face.vertices[i + 2], red, green, blue, alpha);
        }
      }
    }
  }

  private void renderVertex(
      VertexConsumer consumer,
      PoseStack.Pose pose,
      Vertex vertex,
      float red,
      float green,
      float blue,
      float alpha) {
    consumer.addVertex(pose.pose(), vertex.x, vertex.y, vertex.z).setColor(red, green, blue, alpha);
  }

  private void renderFallbackCube(
      PoseStack poseStack,
      VertexConsumer consumer,
      float red,
      float green,
      float blue,
      float alpha) {
    PoseStack.Pose pose = poseStack.last();
    float size = 2.0f;
    consumer.addVertex(pose.pose(), -size, -size, size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), size, -size, size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), size, size, size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), size, size, size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), -size, size, size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), -size, -size, size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), -size, -size, -size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), -size, size, -size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), size, size, -size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), size, size, -size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), size, -size, -size).setColor(red, green, blue, alpha);
    consumer.addVertex(pose.pose(), -size, -size, -size).setColor(red, green, blue, alpha);
  }

  public ResourceLocation getTextureLocation(EntitySuperDimension entity) {
    return TEXTURE_LOCATION;
  }

  public boolean shouldRender(
      EntitySuperDimension entity, Frustum camera, double camX, double camY, double camZ) {
    return true;
  }
}
