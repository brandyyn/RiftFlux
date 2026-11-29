package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.morecreeps.client.render.CreepsHeldItemRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Draws a fetched frisbee in a wolf's jaws (pets.EntityAIFetchFrisbee holds it as the wolf's held item, which
 * vanilla syncs). RenderWolf has no equipped-item pass, so this adds one; it returns at once for wolves holding nothing.
 */
@Mixin(RenderWolf.class)
public abstract class MixinRenderWolf_MouthItem extends RenderLiving {
    private MixinRenderWolf_MouthItem(ModelBase model, float shadowSize) {
        super(model, shadowSize);
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        if (entity.getHeldItem() != null) {
            // ModelWolf snout: 3 x 3 x 4 box from (-1.5, 0, -5) on the head part; the jaws are at its lower front.
            CreepsHeldItemRenderer.renderInMouth(renderManager, entity, ((ModelWolf) mainModel).wolfHeadMain,
                    0.0F, 2.5F, -5.0F, 0.5F);
        }
    }
}
