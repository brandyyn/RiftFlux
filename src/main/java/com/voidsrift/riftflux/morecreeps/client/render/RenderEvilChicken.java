package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelEvilChicken;
import com.voidsrift.riftflux.morecreeps.entity.EntityEvilChicken;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

@SideOnly(Side.CLIENT)
public class RenderEvilChicken extends RenderCreep {
    public RenderEvilChicken() {
        super(new ModelEvilChicken(), 0.5F);
        setNameTagModelHeight(1.63F);
    }

    /**
     * Wing flap angle passed to the model as its "age" argument, as vanilla RenderChicken and the 1.2.5 renderer
     * did. The 1.12.2 renderer dropped this override, so the wings spun with the entity's age.
     */
    @Override
    protected float handleRotationFloat(EntityLivingBase entity, float partialTicks) {
        EntityEvilChicken chicken = (EntityEvilChicken) entity;
        float flap = chicken.oFlap + (chicken.wingRotation - chicken.oFlap) * partialTicks;
        float flapSpeed = chicken.oFlapSpeed + (chicken.destPos - chicken.oFlapSpeed) * partialTicks;
        return (MathHelper.sin(flap) + 1.0F) * flapSpeed;
    }
}
