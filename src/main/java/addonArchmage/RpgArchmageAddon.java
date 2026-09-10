/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLLog
 *  cpw.mods.fml.common.Mod
 *  cpw.mods.fml.common.Mod$EventHandler
 *  cpw.mods.fml.common.SidedProxy
 *  cpw.mods.fml.common.event.FMLInitializationEvent
 *  cpw.mods.fml.common.event.FMLPreInitializationEvent
 *  cpw.mods.fml.common.registry.EntityRegistry
 *  cpw.mods.fml.common.registry.GameRegistry
 *  cpw.mods.fml.common.registry.LanguageRegistry
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemArmor$ArmorMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.common.util.EnumHelper
 */
package addonArchmage;

import addonArchmage.ItemMageARmor;
import addonArchmage.ItemMageShield;
import addonArchmage.MSCommonProxy;
import addonArchmage.MageTab;
import addonBasic.RpgBaseAddon;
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
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import com.voidsrift.riftflux.ModConfig;
import rpgInventory.RpgInventoryMod;

public class RpgArchmageAddon {
    public static final String name = "RPGMS";
    public static final String id = "RpgInv Mage Addon";
    public static String CLASSARCHMAGE = "archMage";
    public static String CLASSARCHMAGESHIELD = "shieldedArchMage";
    @SidedProxy(serverSide="addonArchmage.MSCommonProxy", clientSide="addonArchmage.MSClientProxy")
    public static MSCommonProxy proxy;
    public static CreativeTabs tab;
    public static Item archBook;
    public static Item archmageHood;
    public static Item archmageChest;
    public static Item archmageLegs;
    public static Item archMageBoots;
    public static Item archMageLeather;
    public Item[] allItems;
    public static final ItemArmor.ArmorMaterial archMage;

    @Mod.EventHandler
    public void load(FMLInitializationEvent event) {
        FMLLog.info((String)"Rpg++ ArchMage Installed. Renderers can be Used", (Object[])new Object[0]);
        GameRegistry.addRecipe((ItemStack)new ItemStack(archBook), (Object[])new Object[]{"III", "IBI", " I ", Character.valueOf('I'), new ItemStack(Items.dye, 1, 4), Character.valueOf('B'), Items.book});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archMageBoots), (Object[])new Object[]{"III", "IBI", "III", Character.valueOf('B'), RpgBaseAddon.alchemistboots, Character.valueOf('I'), Items.gold_nugget});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archmageLegs), (Object[])new Object[]{"III", "IBI", "III", Character.valueOf('B'), RpgBaseAddon.alchemistpants, Character.valueOf('I'), Items.gold_nugget});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archmageChest), (Object[])new Object[]{"III", "IBI", "III", Character.valueOf('B'), RpgBaseAddon.alchemistgown, Character.valueOf('I'), Items.gold_nugget});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archmageHood), (Object[])new Object[]{"III", "IBI", "III", Character.valueOf('B'), RpgBaseAddon.alchemisthood, Character.valueOf('I'), Items.gold_nugget});
        proxy.registerRendering();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        tab = new MageTab(CreativeTabs.getNextID(), "rpginventory.archmage");
        archBook = new ItemMageShield(1, 300, "", "subaraki:jewels/archMageShield.png").setUnlocalizedName("archTome");
        archmageHood = new ItemMageARmor(archMage, 4, 0).setUnlocalizedName("archMage1");
        archmageChest = new ItemMageARmor(archMage, 4, 1).setUnlocalizedName("archMage2");
        archmageLegs = new ItemMageARmor(archMage, 4, 2).setUnlocalizedName("archMage3");
        archMageBoots = new ItemMageARmor(archMage, 4, 3).setUnlocalizedName("archMage4");
        archBook.setCreativeTab(tab);
        archmageHood.setCreativeTab(tab);
        archmageChest.setCreativeTab(tab);
        archmageLegs.setCreativeTab(tab);
        archMageBoots.setCreativeTab(tab);
        this.allItems = new Item[]{archBook, archmageHood, archmageChest, archmageLegs, archMageBoots, archMageLeather};
        for (int i = 0; i < this.allItems.length; ++i) {
            if (this.allItems[i] != null) {
                String itemName = this.allItems[i].getUnlocalizedName().substring(this.allItems[i].getUnlocalizedName().indexOf(".") + 1);
                String itemNameCropped = itemName.substring(itemName.indexOf(".") + 1);
                this.allItems[i].setTextureName("rpginventorymod:" + itemNameCropped);
                GameRegistry.registerItem((Item)this.allItems[i], (String)this.allItems[i].getUnlocalizedName(), (String)name);
                continue;
            }
        }
    }

    static {
        archMage = EnumHelper.addArmorMaterial((String)"archmage", (int)20,
                new int[]{ModConfig.rpgInventoryArmorProtection("archMage1", 4), ModConfig.rpgInventoryArmorProtection("archMage2", 4),
                        ModConfig.rpgInventoryArmorProtection("archMage3", 4), ModConfig.rpgInventoryArmorProtection("archMage4", 2)}, (int)5);
    }
}
