/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 */
package rpgInventory.models;

import java.util.ArrayList;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class MainShield
extends ModelBase {
    public ArrayList<ModelRenderer> parts = new ArrayList();

    public void renderShield(float f5) {
    }

    /**
     * Item renderers need the same complete model that the player renderer
     * uses.  Most shield models implement that path in renderShield; models
     * with special player-only GL state can override this hook.
     */
    public void renderItemModel(float f5) {
        this.renderShield(f5);
    }
}
