package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelRagingBull;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 1.2.5 Raging Bull renderer: model scaled by the entity's model size (2.0); the raging texture and lowered head come
 * from the entity's synced rage state.
 */
@SideOnly(Side.CLIENT)
public class RenderRagingBull extends RenderCreep {
    public RenderRagingBull() {
        super(new ModelRagingBull(), 0.5F);
    }
}
