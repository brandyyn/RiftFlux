/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLCommonHandler
 *  cpw.mods.fml.common.FMLLog
 *  cpw.mods.fml.common.Mod
 *  cpw.mods.fml.common.Mod$EventHandler
 *  cpw.mods.fml.common.SidedProxy
 *  cpw.mods.fml.common.event.FMLInitializationEvent
 *  cpw.mods.fml.common.event.FMLPreInitializationEvent
 *  cpw.mods.fml.common.registry.GameRegistry
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.common.MinecraftForge
 */
package rpgVanillaShields;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import rpgVanillaShields.CommonProxy;
import rpgVanillaShields.ItemRpgInvShields;
import rpgVanillaShields.ShieldTab;
import rpgVanillaShields.VanillaEvents;

public class RpgVanillaShields {
    @SidedProxy(serverSide="rpgVanillaShields.CommonProxy", clientSide="rpgVanillaShields.ClientProxy")
    public static CommonProxy proxy;
    public static CreativeTabs tab;
    public static String WOODENSHIELD;
    public static String IRONSHIELD;
    public static String GOLDENSHIELD;
    public static String DIAMONDSHIELD;
    public static Item shieldWood;
    public static Item shieldIron;
    public static Item shieldGold;
    public static Item shieldDiamond;
    public Item[] allItems;

    @Mod.EventHandler
    public void load(FMLInitializationEvent event) {
        FMLLog.info((String)"Rpg++ Vanilla Shields is installed. Renderers can be Used", (Object[])new Object[0]);
        shieldWood.setCreativeTab(tab);
        shieldIron.setCreativeTab(tab);
        shieldGold.setCreativeTab(tab);
        shieldDiamond.setCreativeTab(tab);
        GameRegistry.addRecipe((ItemStack)new ItemStack(shieldWood, 1), (Object[])new Object[]{"BBB", "BBB", " B ", Character.valueOf('W'), Blocks.planks, Character.valueOf('B'), Blocks.log});
        GameRegistry.addRecipe((ItemStack)new ItemStack(shieldIron, 1), (Object[])new Object[]{"WWW", "WWW", " W ", Character.valueOf('W'), Items.iron_ingot});
        GameRegistry.addRecipe((ItemStack)new ItemStack(shieldGold, 1), (Object[])new Object[]{"WWW", "WWW", " W ", Character.valueOf('W'), Items.gold_ingot});
        GameRegistry.addRecipe((ItemStack)new ItemStack(shieldDiamond, 1), (Object[])new Object[]{"WWW", "WwW", " W ", Character.valueOf('W'), Items.diamond, Character.valueOf('B'), Blocks.diamond_block});
        proxy.registerRenderers();
        MinecraftForge.EVENT_BUS.register((Object)new VanillaEvents());
        FMLCommonHandler.instance().bus().register((Object)new VanillaEvents());
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        tab = new ShieldTab(CreativeTabs.getNextID(), "rpginventory.shields");
        shieldWood = new ItemRpgInvShields(1, 75, "wood", "subaraki:jewels/ShieldWood.png").setUnlocalizedName("shieldWood");
        shieldIron = new ItemRpgInvShields(1, 200, "iron", "subaraki:jewels/ShieldIron.png").setUnlocalizedName("shieldIron");
        shieldGold = new ItemRpgInvShields(1, 250, "gold", "subaraki:jewels/ShieldGold.png").setUnlocalizedName("shieldGold");
        shieldDiamond = new ItemRpgInvShields(1, 500, "diamond", "subaraki:jewels/ShieldDiamond.png").setUnlocalizedName("shieldDiamond");
        this.allItems = new Item[]{shieldWood, shieldIron, shieldGold, shieldDiamond};
        for (int i = 0; i < this.allItems.length; ++i) {
            if (this.allItems[i] != null) {
                String itemName = this.allItems[i].getUnlocalizedName().substring(this.allItems[i].getUnlocalizedName().indexOf(".") + 1);
                String itemNameCropped = itemName.substring(itemName.indexOf(".") + 1);
                this.allItems[i].setTextureName("rpginventorymod:" + itemNameCropped);
                GameRegistry.registerItem((Item)this.allItems[i], (String)this.allItems[i].getUnlocalizedName(), (String)"rpginventorymod");
                continue;
            }
            System.out.println("Item is null !" + i);
        }
    }

    static {
        WOODENSHIELD = "vanillaWood";
        IRONSHIELD = "vanillaIron";
        GOLDENSHIELD = "vanillaGolden";
        DIAMONDSHIELD = "vanillaDiamond";
    }
}
