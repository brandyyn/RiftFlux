package invmod.client.render;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderPigEngy extends RenderBiped
{
  private final ResourceLocation texture;

  public RenderPigEngy(ModelBiped model, float shadowSize)
  {
    this(model, shadowSize, false);
  }

  public RenderPigEngy(ModelBiped model, float shadowSize, boolean nightResources)
  {
    super(model, shadowSize);
    this.texture = new ResourceLocation(nightResources ? "invmod:textures/nightPigEngT1.png" : "invmod:textures/pigengT1.png");
  }

  public RenderPigEngy(ModelBiped model, float shadowSize, float par3)
  {
    super(model, shadowSize, par3);
    this.texture = new ResourceLocation("invmod:textures/pigengT1.png");
  }

  protected ResourceLocation getEntityTexture(Entity entity)
  {
    return texture;
  }
}
