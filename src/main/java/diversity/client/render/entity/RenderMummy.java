/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.renderer.entity.RenderLiving
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.ResourceLocation
 */
package diversity.client.render.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.client.model.ModelMummy;
import diversity.entity.EntityMummy;
import diversity.utils.ResourceTools;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

@SideOnly(value=Side.CLIENT)
public class RenderMummy
extends RenderLiving {
    private ModelMummy mummyModel;

    public RenderMummy() {
        super((ModelBase)new ModelMummy(0.0f), 0.5f);
        this.mummyModel = (ModelMummy)this.mainModel;
    }

    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return ResourceTools.getResource(EntityMummy.class);
    }
}

