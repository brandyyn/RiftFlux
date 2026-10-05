package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;

/**
 * Renderer for tamable creeps. Tamed pets get their name through the vanilla 1.7.10 nametag (shown when looked at,
 * or always when name-tagged), with the pet level appended for creatures that level up. This replaces the 1.12.2
 * status plate, which used a fixed height offset and drew for pets riding the viewer.
 */
@SideOnly(Side.CLIENT)
public class RenderCreepOwnable extends RenderCreep {
    public RenderCreepOwnable(ModelBase model, float shadowSize) {
        super(model, shadowSize);
    }

    public RenderCreepOwnable(ModelBase model) {
        this(model, 1.0F);
    }

    @Override
    protected void func_96449_a(EntityLivingBase entity, double x, double y, double z, String name, float scale, double distanceSq) {
        EntityCreepBaseOwnable ownable = (EntityCreepBaseOwnable) entity;
        String label = ownable.isTamed() && ownable.canLevelUp()
                ? name + " 00a77(" + ownable.getLevel() + ")"
                : name;
        super.func_96449_a(entity, x, y, z, label, scale, distanceSq);
    }
}
