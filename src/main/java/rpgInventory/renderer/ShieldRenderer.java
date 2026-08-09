/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  net.minecraftforge.client.IItemRenderer$ItemRendererHelper
 */
package rpgInventory.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

public abstract class ShieldRenderer
implements IItemRenderer {
    ModelBase model;
    ResourceLocation texture;

    public ShieldRenderer(ModelBase model, String texture) {
        this.model = model;
        this.texture = new ResourceLocation(texture);
    }

    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return type != IItemRenderer.ItemRenderType.EQUIPPED || type != IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    public abstract void renderEntity();

    public abstract void renderEquipped();

    public abstract void renderEquippedFP();

    public abstract void renderInventory();

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
        this.renderScale();
        if (type == IItemRenderer.ItemRenderType.INVENTORY) {
            this.renderInventory();
            this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        }
        if (type == IItemRenderer.ItemRenderType.ENTITY) {
            this.renderEntity();
            this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        }
        if (type == IItemRenderer.ItemRenderType.EQUIPPED) {
            this.renderEquipped();
            this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        }
        if (type == IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON) {
            this.renderEquippedFP();
            this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        }
    }

    public abstract void renderScale();

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        return true;
    }
}

