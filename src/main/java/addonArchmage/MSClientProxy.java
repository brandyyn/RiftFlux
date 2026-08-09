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

import addonArchmage.EntityElementalBlock;
import addonArchmage.MSCommonProxy;
import addonArchmage.RenderElementStaff;
import addonArchmage.RpgArchmageAddon;
import addonArchmage.weapons.RenderElementalBlock;
import addonBasic.models.item.ModelMageArmor;
import addonBasic.models.item.ModelMageBook;
import addonBasic.renderer.shields.BookRenderer;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.item.Item;
import net.minecraftforge.client.IItemRenderer;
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
        RenderingRegistry.registerEntityRenderingHandler(EntityElementalBlock.class, (Render)new RenderElementalBlock());
        if (RpgConfig.instance.render3D) {
            MinecraftForgeClient.registerItemRenderer((Item)RpgArchmageAddon.frostStaff, (IItemRenderer)new RenderElementStaff());
            MinecraftForgeClient.registerItemRenderer((Item)RpgArchmageAddon.fireStaff, (IItemRenderer)new RenderElementStaff());
            MinecraftForgeClient.registerItemRenderer((Item)RpgArchmageAddon.earthStaff, (IItemRenderer)new RenderElementStaff());
            MinecraftForgeClient.registerItemRenderer((Item)RpgArchmageAddon.windStaff, (IItemRenderer)new RenderElementStaff());
            MinecraftForgeClient.registerItemRenderer((Item)RpgArchmageAddon.ultimateStaff, (IItemRenderer)new RenderElementStaff());
            MinecraftForgeClient.registerItemRenderer((Item)RpgArchmageAddon.archBook, (IItemRenderer)new BookRenderer(new ModelMageBook(), "subaraki:jewels/talisman.png"));
        }
    }
}

