package invmod.client.render;

import invmod.common.entity.EntityIMImp;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

public class RenderImp extends RenderLiving {
	private final ResourceLocation texture;

	public RenderImp(ModelBase modelbase, float f) {
		this(modelbase, f, false);
	}

	public RenderImp(ModelBase modelbase, float f, boolean nightResources) {
		super(modelbase, f);
		this.texture = new ResourceLocation(nightResources ? "invmod:textures/nightImp.png" : "invmod:textures/imp.png");
	}

	protected void preRenderScale(EntityIMImp entity, float f) {
		GL11.glScalef(1.0F, 1.0F, 1.0F);
	}

	protected void preRenderCallback(EntityLivingBase entityliving, float f) {
		preRenderScale((EntityIMImp) entityliving, f);
	}

	protected ResourceLocation getEntityTexture(Entity entity) {
		return texture;
	}
}
