/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.client.registry.RenderingRegistry
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.item.Item
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.MinecraftForgeClient
 */
package addonArchmage;

import addonArchmage.MSCommonProxy;
import addonArchmage.RpgArchmageAddon;
import addonBasic.models.item.ModelMageArmor;
import addonBasic.models.item.ModelMageBook;
import addonBasic.renderer.shields.BookRenderer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraftforge.client.MinecraftForgeClient;
import rpgInventory.config.RpgConfig;

public class MSClientProxy
extends MSCommonProxy {
    private static final ModelMageArmor armorMageChest = new ModelMageArmor(1.0f);
    private static final ModelMageArmor armorMage = new ModelMageArmor(0.5f);

    @Override
    public ModelBiped getArmorModel(int id) {
        switch (id) {
            case 0: {
                return armorMageChest;
            }
            case 1: {
                return armorMage;
            }
        }
        return null;
    }

    @Override
    public void registerRendering() {
        if (RpgConfig.instance.render3D) {
            MinecraftForgeClient.registerItemRenderer((net.minecraft.item.Item)RpgArchmageAddon.archBook,
                    (net.minecraftforge.client.IItemRenderer)new BookRenderer(new ModelMageBook(), "subaraki:jewels/archMageShield.png"));
        }
    }
}
