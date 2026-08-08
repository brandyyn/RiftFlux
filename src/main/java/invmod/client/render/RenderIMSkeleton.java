package invmod.client.render;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderIMSkeleton extends RenderBiped
{
  private final ResourceLocation texture;

  public RenderIMSkeleton(ModelBiped model, float shadowSize)
  {
    this(model, shadowSize, false);
  }

  public RenderIMSkeleton(ModelBiped model, float shadowSize, boolean nightResources)
  {
    super(model, shadowSize);
    this.texture = new ResourceLocation(nightResources ? "invmod:textures/nightSkeletonT1.png" : "invmod:textures/skeletonT1.png");
  }

  public RenderIMSkeleton(ModelBiped model, float shadowSize, float par3)
  {
    super(model, shadowSize, par3);
    this.texture = new ResourceLocation("invmod:textures/skeletonT1.png");
  }

  protected ResourceLocation getEntityTexture(Entity entity)
  {
    return texture;
  }
}
