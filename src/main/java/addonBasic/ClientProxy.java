/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.client.registry.RenderingRegistry
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.renderer.entity.RenderArrow
 *  net.minecraft.item.Item
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.MinecraftForgeClient
 */
package addonBasic;

import addonBasic.EntityHellArrow;
import addonBasic.KeyHandler;
import addonBasic.RpgBaseAddon;
import addonBasic.ServerProxy;
import addonBasic.models.item.ModelBerserkerArmor;
import addonBasic.models.item.ModelIronThorn;
import addonBasic.models.item.ModelMageArmor;
import addonBasic.models.item.ModelMageBook;
import addonBasic.models.item.ModelShield;
import addonBasic.renderer.shields.ArcherShield;
import addonBasic.renderer.shields.BerserkerShield;
import addonBasic.renderer.shields.BookRenderer;
import addonBasic.renderer.weapons.BowRender;
import addonBasic.renderer.weapons.HammerRender;
import addonBasic.renderer.weapons.SoulSphereRender;
import addonBasic.renderer.weapons.StaffRenderer;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.item.Item;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import rpgInventory.config.RpgConfig;
import rpgInventory.utils.RpgUtility;

public class ClientProxy
extends ServerProxy {
    private static final ModelMageArmor armorMageChest = new ModelMageArmor(1.0f);
    private static final ModelMageArmor armorMage = new ModelMageArmor(0.5f);
    private static final ModelBerserkerArmor armorBerserkChest = new ModelBerserkerArmor(1.0f);
    private static final ModelBerserkerArmor armorBerserk = new ModelBerserkerArmor(0.5f);

    @Override
    public ModelBiped getArmorModel(int id) {
        switch (id) {
            case 0: {
                return armorMage;
            }
            case 1: {
                return armorMageChest;
            }
            case 2: {
                return armorBerserk;
            }
            case 3: {
                return armorBerserkChest;
            }
        }
        return armorMage;
    }

    @Override
    public void registerRenderInformation() {
        KeyHandler ability = new KeyHandler();
        RpgUtility.registerSpecialAbility(RpgBaseAddon.hammer, ability);
        RpgUtility.registerSpecialAbility(RpgBaseAddon.soulSphere, ability);
        RpgUtility.registerSpecialAbility(RpgBaseAddon.elfbow, ability);
        RpgUtility.registerSpecialAbility(RpgBaseAddon.lunarStaff, ability);
        if (RpgConfig.instance.render3D) {
            MinecraftForgeClient.registerItemRenderer((Item)RpgBaseAddon.hammer, (IItemRenderer)new HammerRender());
            MinecraftForgeClient.registerItemRenderer((Item)RpgBaseAddon.soulSphere, (IItemRenderer)new SoulSphereRender());
            MinecraftForgeClient.registerItemRenderer((Item)RpgBaseAddon.lunarStaff, (IItemRenderer)new StaffRenderer());
            MinecraftForgeClient.registerItemRenderer((Item)RpgBaseAddon.elfbow, (IItemRenderer)new BowRender());
            MinecraftForgeClient.registerItemRenderer((Item)RpgBaseAddon.berserkerShield, (IItemRenderer)new BerserkerShield(new ModelIronThorn(), "subaraki:jewels/IronThorn.png"));
            MinecraftForgeClient.registerItemRenderer((Item)RpgBaseAddon.archerShield, (IItemRenderer)new ArcherShield(new ModelShield(), "subaraki:jewels/Shield1.png"));
            MinecraftForgeClient.registerItemRenderer((Item)RpgBaseAddon.talisman, (IItemRenderer)new BookRenderer(new ModelMageBook(), "subaraki:jewels/mageShield.png"));
            RenderingRegistry.registerEntityRenderingHandler(EntityHellArrow.class, (Render)new RenderArrow());
        }
    }
}
