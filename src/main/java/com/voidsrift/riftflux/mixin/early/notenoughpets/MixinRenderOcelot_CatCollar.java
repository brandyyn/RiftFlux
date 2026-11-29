package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.CatCollar;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderOcelot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Renders a tamed cat's collar as a second model pass tinted with its colour, like the vanilla wolf collar.
 * RenderOcelot does not override shouldRenderPass, so this mixin adds the override to RenderOcelot itself;
 * other renderers keep the inherited method untouched.
 */
@Mixin(RenderOcelot.class)
public abstract class MixinRenderOcelot_CatCollar extends RenderLiving {
    @Unique
    private static final ResourceLocation RIFTFLUX$COLLAR = new ResourceLocation("riftflux", "textures/entity/pets/cat/cat_collar.png");

    private MixinRenderOcelot_CatCollar(ModelBase model, float shadow) {
        super(model, shadow);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 1) return -1;
        EntityOcelot cat = (EntityOcelot) entity;
        if (!cat.isTamed() || cat.isInvisible()) return -1;
        setRenderPassModel(mainModel);
        bindTexture(RIFTFLUX$COLLAR);
        float[] rgb = EntitySheep.fleeceColorTable[((CatCollar) cat).riftflux$getCollarColor()];
        GL11.glColor3f(rgb[0], rgb[1], rgb[2]);
        return 1;
    }
}
