package com.wzz.starsource.renderer;

import com.wzz.starsource.entity.EntitySuperDimension;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class RenderDyingDimension extends RenderSuperDimension {
  public RenderDyingDimension(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public float scale(EntitySuperDimension superDimension) {
    return (float) superDimension.tickCount * 0.001f;
  }

  @Override
  public float layerScale(EntitySuperDimension superDimension, int i) {
    return (float) superDimension.tickCount * 0.001f;
  }
}
