/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 */
package diversity.client.render.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.client.model.ModelTibetan;
import diversity.client.render.entity.RenderGlobalVillager;

@SideOnly(value=Side.CLIENT)
public class RenderTibetan
extends RenderGlobalVillager {
    protected ModelTibetan villagerModel;

    public RenderTibetan() {
        super(new ModelTibetan(0.0f), 0.5f);
        this.villagerModel = (ModelTibetan)this.mainModel;
    }
}

