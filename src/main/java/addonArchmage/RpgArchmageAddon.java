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

import addonArchmage.EntityElementalBlock;
import addonArchmage.ItemMageARmor;
import addonArchmage.ItemMageShield;
import addonArchmage.MSCommonProxy;
import addonArchmage.MageEvents;
import addonArchmage.MageTab;
import addonArchmage.weapons.ItemElementalStaff;
import addonBasic.RpgBaseAddon;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import rpgInventory.RpgInventoryMod;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;

public class RpgArchmageAddon {
    public static final String name = "RPGMS";
    public static final String id = "RpgInv Mage Addon";
    public static String CLASSARCHMAGE = "archMage";
    public static String CLASSARCHMAGESHIELD = "shieldedArchMage";
    @SidedProxy(serverSide="addonArchmage.MSCommonProxy", clientSide="addonArchmage.MSClientProxy")
    public static MSCommonProxy proxy;
    public static CreativeTabs tab;
    public static Item archBook;
    public static Item fireStaff;
    public static Item frostStaff;
    public static Item earthStaff;
    public static Item windStaff;
    public static Item ultimateStaff;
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
        GameRegistry.addShapelessRecipe((ItemStack)new ItemStack(ultimateStaff), (Object[])new Object[]{windStaff, earthStaff, frostStaff, fireStaff, Items.nether_star});
        GameRegistry.addRecipe((ItemStack)new ItemStack(windStaff), (Object[])new Object[]{"III", "DSD", "III", Character.valueOf('I'), Items.feather, Character.valueOf('D'), Items.diamond, Character.valueOf('S'), RpgBaseAddon.lunarStaff});
        GameRegistry.addRecipe((ItemStack)new ItemStack(frostStaff), (Object[])new Object[]{"III", "DSD", "III", Character.valueOf('I'), Blocks.ice, Character.valueOf('D'), Items.diamond, Character.valueOf('S'), RpgBaseAddon.lunarStaff});
        GameRegistry.addRecipe((ItemStack)new ItemStack(earthStaff), (Object[])new Object[]{"III", "DSD", "III", Character.valueOf('I'), Blocks.grass, Character.valueOf('D'), Items.diamond, Character.valueOf('S'), RpgBaseAddon.lunarStaff});
        GameRegistry.addRecipe((ItemStack)new ItemStack(fireStaff), (Object[])new Object[]{"III", "DSD", "III", Character.valueOf('I'), Items.blaze_powder, Character.valueOf('D'), Items.diamond, Character.valueOf('S'), RpgBaseAddon.lunarStaff});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archBook), (Object[])new Object[]{"III", "IBI", " I ", Character.valueOf('I'), new ItemStack(Items.dye, 1, 4), Character.valueOf('B'), Items.book});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archMageBoots), (Object[])new Object[]{"III", "IBI", "III", Character.valueOf('B'), RpgBaseAddon.alchemistboots, Character.valueOf('I'), Items.gold_nugget});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archmageLegs), (Object[])new Object[]{"III", "IBI", "III", Character.valueOf('B'), RpgBaseAddon.alchemistpants, Character.valueOf('I'), Items.gold_nugget});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archmageChest), (Object[])new Object[]{"III", "IBI", "III", Character.valueOf('B'), RpgBaseAddon.alchemistgown, Character.valueOf('I'), Items.gold_nugget});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archmageHood), (Object[])new Object[]{"III", "IBI", "III", Character.valueOf('B'), RpgBaseAddon.alchemisthood, Character.valueOf('I'), Items.gold_nugget});
        RiftFluxEntityRegistry.registerModEntity(EntityElementalBlock.class, "rpgInventoryElemental", riftflux.instance, 250, 1, true);
        proxy.registerRendering();
        MinecraftForge.EVENT_BUS.register((Object)new MageEvents());
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        tab = new MageTab(CreativeTabs.getNextID(), "rpginventory.archmage");
        fireStaff = new ItemElementalStaff(1, 150).setMaxStackSize(1).setMaxDamage(150).setUnlocalizedName("staffFire");
        frostStaff = new ItemElementalStaff(2, 150).setMaxStackSize(1).setMaxDamage(150).setUnlocalizedName("staffIce");
        earthStaff = new ItemElementalStaff(3, 150).setMaxStackSize(1).setMaxDamage(150).setUnlocalizedName("staffEarth");
        windStaff = new ItemElementalStaff(4, 500).setMaxStackSize(1).setMaxDamage(150).setUnlocalizedName("staffWind");
        ultimateStaff = new ItemElementalStaff(5, 300).setMaxStackSize(1).setMaxDamage(150).setUnlocalizedName("staffElemental");
        archBook = new ItemMageShield(1, 300, "", "subaraki:jewels/archMageShield.png").setUnlocalizedName("archTome");
        archmageHood = new ItemMageARmor(archMage, 4, 0).setUnlocalizedName("archMage1");
        archmageChest = new ItemMageARmor(archMage, 4, 1).setUnlocalizedName("archMage2");
        archmageLegs = new ItemMageARmor(archMage, 4, 2).setUnlocalizedName("archMage3");
        archMageBoots = new ItemMageARmor(archMage, 4, 3).setUnlocalizedName("archMage4");
        fireStaff.setCreativeTab(tab);
        frostStaff.setCreativeTab(tab);
        earthStaff.setCreativeTab(tab);
        windStaff.setCreativeTab(tab);
        ultimateStaff.setCreativeTab(tab);
        archBook.setCreativeTab(tab);
        archmageHood.setCreativeTab(tab);
        archmageChest.setCreativeTab(tab);
        archmageLegs.setCreativeTab(tab);
        archMageBoots.setCreativeTab(tab);
        this.allItems = new Item[]{archBook, fireStaff, frostStaff, earthStaff, windStaff, ultimateStaff, archmageHood, archmageChest, archmageLegs, archMageBoots, archMageLeather};
        for (int i = 0; i < this.allItems.length; ++i) {
            if (this.allItems[i] != null) {
                String itemName = this.allItems[i].getUnlocalizedName().substring(this.allItems[i].getUnlocalizedName().indexOf(".") + 1);
                String itemNameCropped = itemName.substring(itemName.indexOf(".") + 1);
                this.allItems[i].setTextureName("rpginventorymod:" + itemNameCropped);
                GameRegistry.registerItem((Item)this.allItems[i], (String)this.allItems[i].getUnlocalizedName(), (String)name);
                continue;
            }
            System.out.println("Item is null !" + i);
        }
    }

    static {
        archMage = EnumHelper.addArmorMaterial((String)"archmage", (int)20, (int[])new int[]{4, 4, 4, 2}, (int)5);
    }
}
