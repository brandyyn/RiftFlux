/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 *  cpw.mods.fml.client.registry.RenderingRegistry
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.item.Item
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.MinecraftForgeClient
 */
package addonDread;

import addonDread.RpgDreadAddon;
import addonDread.ServerProxy;
import addonDread.SpecialAbility;
import addonDread.minions.EntityMinionS;
import addonDread.minions.EntityMinionZ;
import addonDread.models.ModelNecroArmor;
import addonDread.models.ModelPaladinArmor;
import addonDread.models.NecroShield;
import addonDread.models.PalaShield;
import addonDread.render.NecroRenderer;
import addonDread.render.NecroShieldRenderer;
import addonDread.render.PalaRenderer;
import addonDread.render.PaladinSwordRenderer;
import addonDread.render.RenderMinionS;
import addonDread.render.RenderMinionZ;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.item.Item;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import rpgInventory.config.RpgConfig;
import rpgInventory.utils.RpgUtility;

public class ClientProxy
extends ServerProxy {
    private static final ModelNecroArmor armorNecroChest = new ModelNecroArmor(1.0f);
    private static final ModelNecroArmor armorNecro = new ModelNecroArmor(0.5f);
    private static ModelPaladinArmor armorPaladinChest = new ModelPaladinArmor(1.0f);
    private static ModelPaladinArmor armorPaladin = new ModelPaladinArmor(0.5f);

    @Override
    public ModelBiped getArmorModel(int id) {
        switch (id) {
            case 0: {
                return armorNecroChest;
            }
            case 1: {
                return armorNecro;
            }
            case 2: {
                return armorPaladinChest;
            }
            case 3: {
                return armorPaladin;
            }
        }
        return null;
    }

    @Override
    public void registerRenderInformation() {
        SpecialAbility ability = new SpecialAbility();
        RpgUtility.registerSpecialAbility(RpgDreadAddon.necroSkull, ability);
        RpgUtility.registerSpecialAbility(RpgDreadAddon.paladinSword, ability);
        if (RpgConfig.instance.render3D) {
            MinecraftForgeClient.registerItemRenderer((Item)RpgDreadAddon.necroSkull, (IItemRenderer)new NecroRenderer());
            MinecraftForgeClient.registerItemRenderer((Item)RpgDreadAddon.paladinSword, (IItemRenderer)new PaladinSwordRenderer());
            MinecraftForgeClient.registerItemRenderer((Item)RpgDreadAddon.necroShield, (IItemRenderer)new NecroShieldRenderer(new NecroShield(), "subaraki:jewels/NecroShield.png"));
            MinecraftForgeClient.registerItemRenderer((Item)RpgDreadAddon.paladinShield, (IItemRenderer)new PalaRenderer(new PalaShield(), "subaraki:jewels/PaladinShield.png"));
        }
        RenderingRegistry.registerEntityRenderingHandler(EntityMinionS.class, (Render)new RenderMinionS());
        RenderingRegistry.registerEntityRenderingHandler(EntityMinionZ.class, (Render)new RenderMinionZ());
    }
}


