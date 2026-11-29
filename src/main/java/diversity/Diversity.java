/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.Mod
 *  cpw.mods.fml.common.Mod$EventHandler
 *  cpw.mods.fml.common.Mod$Instance
 *  cpw.mods.fml.common.SidedProxy
 *  cpw.mods.fml.common.event.FMLInitializationEvent
 *  cpw.mods.fml.common.event.FMLPostInitializationEvent
 *  cpw.mods.fml.common.event.FMLPreInitializationEvent
 *  cpw.mods.fml.common.registry.GameRegistry
 *  net.minecraft.block.Block
 *  net.minecraft.entity.EntityList
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.gen.structure.MapGenStructureIO
 */
package diversity;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import diversity.MapGenCaveDiversity;
import diversity.MapGenStructureDiversity;
import diversity.MapGenVillageDiversity;
import diversity.configurations.AConfigTool;
import diversity.configurations.ConfigVillager;
import diversity.proxy.ServerProxy;
import diversity.suppliers.EnumBlock;
import diversity.suppliers.EnumCave;
import diversity.suppliers.EnumEntity;
import diversity.suppliers.EnumFluid;
import diversity.suppliers.EnumItem;
import diversity.suppliers.EnumStructure;
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillage;
import diversity.suppliers.EnumVillageBasicPiece;
import diversity.suppliers.EnumVillagePiece;
import diversity.suppliers.EnumVillager;
import diversity.utils.Economy;
import java.util.logging.Logger;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.structure.MapGenStructureIO;

public class Diversity {
    public static final String MODID = "diversity";
    public static final String NAME = "Diversity";
    public static final String VERSION = "ALPHA 1.6.1";
    public static Object instance;
    public static Logger Divlogger;
    public static ServerProxy proxy;

    public void preInit(FMLPreInitializationEvent event) {
        AConfigTool.loadAllConfig(false);
        Divlogger = Logger.getLogger(NAME);
        EnumFluid.register();
        EnumBlock.register();
        EnumItem.register();
        GameRegistry.addShapelessRecipe((ItemStack)new ItemStack(Items.mushroom_stew), (Object[])new Object[]{Item.getItemFromBlock((Block)Blocks.red_mushroom), Item.getItemFromBlock((Block)EnumBlock.blue_mushroom.block), Items.bowl});
        GameRegistry.addShapelessRecipe((ItemStack)new ItemStack(Items.mushroom_stew), (Object[])new Object[]{Item.getItemFromBlock((Block)Blocks.brown_mushroom), Item.getItemFromBlock((Block)EnumBlock.blue_mushroom.block), Items.bowl});
        EnumTribe.register();
        Economy.GPrice.values();
        Economy.EPrice.values();
        proxy.registerRenderers();
    }

    public void init(FMLInitializationEvent event) {
        EnumVillage.values();
        EnumVillageBasicPiece.register();
        EnumVillagePiece.register();
        EnumStructure.values();
        EnumCave.values();
        EnumStructure.register();
        EnumCave.register();
        MapGenStructureIO.registerStructure(MapGenVillageDiversity.Start.class, (String)"diversity.Village");
        MapGenStructureIO.registerStructure(MapGenStructureDiversity.Start.class, (String)"diversity.Structure");
        MapGenStructureIO.registerStructure(MapGenCaveDiversity.Start.class, (String)"diversity.CaveStructure");
        EnumVillager.register();
        EnumEntity.register();
        proxy.registerHandler();
    }

    public void postInit(FMLPostInitializationEvent event) {
        EnumEntity.load();
        diversity.world.GlowshroomGeneration.postInit();
        if ("true".equalsIgnoreCase(ConfigVillager.REMOVE_VANILLA_SPAWN_EGG.getStringConfig())) {
            EntityList.entityEggs.remove(120);
        }
    }
}
