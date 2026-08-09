/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLCommonHandler
 *  cpw.mods.fml.common.Mod
 *  cpw.mods.fml.common.Mod$EventHandler
 *  cpw.mods.fml.common.SidedProxy
 *  cpw.mods.fml.common.event.FMLInitializationEvent
 *  cpw.mods.fml.common.event.FMLPreInitializationEvent
 *  cpw.mods.fml.common.network.NetworkRegistry
 *  cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
 *  cpw.mods.fml.common.registry.EntityRegistry
 *  cpw.mods.fml.common.registry.GameRegistry
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemArmor$ArmorMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.common.util.EnumHelper
 */
package addonBasic;

import addonBasic.BaseaddonEventHooks;
import addonBasic.EntityHellArrow;
import addonBasic.ServerProxy;
import addonBasic.TickHandlerServer;
import addonBasic.items.ItemRpg;
import addonBasic.items.armor.ItemAddonShields;
import addonBasic.items.armor.ItemArcherArmor;
import addonBasic.items.armor.ItemBerserkerArmor;
import addonBasic.items.armor.ItemMageArmor;
import addonBasic.items.weapons.ItemArcherBow;
import addonBasic.items.weapons.ItemHammer;
import addonBasic.items.weapons.ItemLunarStaff;
import addonBasic.items.weapons.ItemSoulSphere;
import addonBasic.packets.PacketArcher;
import addonBasic.packets.PacketBerserker;
import addonBasic.packets.PacketMageHeal;
import addonBasic.packets.PacketMageVortex;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import rpgInventory.utils.RpgUtility;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;

public class RpgBaseAddon {
    public static String CLASSARCHER = "archer";
    public static String CLASSBERSERKER = "berserker";
    public static String CLASSALCHEMIST = "basicalchemist";
    public static String CLASSARCHERSHIELD = "shieldedArcher";
    public static String CLASSBERSERKERSHIELD = "shieldedBerserker";
    public static String CLASSALCHEMISTSHIELD = "shieldedBasicalchemist";
    public static final String id = "RpgBase";
    public static final String name = "Berserker, alchemist and Archer Patch";
    public static CreativeTabs tab;
    public Item[] allItems;
    public static Item elfbow;
    public static Item hammer;
    public static Item soulSphere;
    public static Item lunarStaff;
    public static Item alchemisthood;
    public static Item alchemistgown;
    public static Item alchemistpants;
    public static Item alchemistboots;
    public static Item archerhood;
    public static Item archerchest;
    public static Item archerpants;
    public static Item archerboots;
    public static Item berserkerHood;
    public static Item berserkerChest;
    public static Item berserkerLegs;
    public static Item berserkerBoots;
    public static Item animalskin;
    public static Item tanHide;
    public static Item alchemistcloth;
    public static Item archerShield;
    public static Item berserkerShield;
    public static Item talisman;
    private String[][] recipePatterns;
    private Object[][] recipeItems;
    public final ItemArmor.ArmorMaterial alchemist = EnumHelper.addArmorMaterial((String)"alchemist", (int)40, (int[])new int[]{2, 2, 2, 1}, (int)5);
    public final ItemArmor.ArmorMaterial archer = EnumHelper.addArmorMaterial((String)"archer", (int)40, (int[])new int[]{2, 3, 2, 2}, (int)5);
    public final ItemArmor.ArmorMaterial berserker = EnumHelper.addArmorMaterial((String)"berserker", (int)40, (int[])new int[]{2, 4, 3, 2}, (int)5);
    Item.ToolMaterial clay = EnumHelper.addToolMaterial((String)"claymore", (int)0, (int)500, (float)5.0f, (float)4.0f, (int)0);
    Item.ToolMaterial lunarstaff = EnumHelper.addToolMaterial((String)"lunarstaff", (int)0, (int)750, (float)0.0f, (float)0.0f, (int)0);
    Item.ToolMaterial rageBreaker = EnumHelper.addToolMaterial((String)"RageBreaker", (int)0, (int)1024, (float)4.0f, (float)2.0f, (int)0);
    public static final SimpleNetworkWrapper SNW;
    @SidedProxy(serverSide="addonBasic.ServerProxy", clientSide="addonBasic.ClientProxy")
    public static ServerProxy proxy;

    @Mod.EventHandler
    public void load(FMLInitializationEvent evt) {
        proxy.registerRenderInformation();
        GameRegistry.addRecipe((ItemStack)new ItemStack(animalskin, 1), (Object[])new Object[]{"WWW", "WLW", "WWW", Character.valueOf('W'), new ItemStack(Blocks.wool, 1, 12), Character.valueOf('L'), Items.leather});
        GameRegistry.addShapelessRecipe((ItemStack)new ItemStack(tanHide, 1), (Object[])new Object[]{Items.leather, Items.string, Items.string, Items.string, Items.string});
        GameRegistry.addRecipe((ItemStack)new ItemStack(alchemistcloth, 1), (Object[])new Object[]{"WWW", "WLW", "WWW", Character.valueOf('W'), new ItemStack(Items.dye, 1, 4), Character.valueOf('L'), Items.leather});
        GameRegistry.addRecipe((ItemStack)new ItemStack(elfbow, 1), (Object[])new Object[]{"EPP", "P S", "PS ", Character.valueOf('E'), Items.emerald, Character.valueOf('S'), Items.string, Character.valueOf('P'), new ItemStack(Blocks.log, 1, 2)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(soulSphere, 1), (Object[])new Object[]{"GGG", "GLG", "GGG", Character.valueOf('L'), Blocks.lapis_block, Character.valueOf('G'), Items.gold_ingot});
        GameRegistry.addRecipe((ItemStack)new ItemStack(lunarStaff, 1), (Object[])new Object[]{" ML", " SM", "S  ", Character.valueOf('M'), Items.speckled_melon, Character.valueOf('S'), Items.stick, Character.valueOf('L'), new ItemStack(Items.dye, 1, 4)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(hammer, 1), (Object[])new Object[]{"SSS", "LI ", "LI ", Character.valueOf('I'), Items.iron_ingot, Character.valueOf('S'), Blocks.iron_block, Character.valueOf('L'), Items.leather});
        GameRegistry.addRecipe((ItemStack)new ItemStack(archerShield, 1), (Object[])new Object[]{"WWW", "WBW", " W ", Character.valueOf('W'), Items.iron_ingot, Character.valueOf('B'), Blocks.log});
        GameRegistry.addRecipe((ItemStack)new ItemStack(berserkerShield, 1), (Object[])new Object[]{"WWW", "WBW", " W ", Character.valueOf('W'), Items.iron_ingot, Character.valueOf('B'), Blocks.iron_block});
        GameRegistry.addRecipe((ItemStack)new ItemStack(talisman, 1), (Object[])new Object[]{"WWW", "WBW", " W ", Character.valueOf('W'), new ItemStack(Items.dye, 1, 4), Character.valueOf('B'), Blocks.lapis_block});
        this.recipePatterns = new String[][]{{"XXX", "X X"}, {"X X", "XXX", "XXX"}, {"XXX", "X X", "X X"}, {"X X", "X X"}};
        this.recipeItems = new Object[][]{{animalskin, tanHide, alchemistcloth}, {berserkerHood, archerhood, alchemisthood}, {berserkerChest, archerchest, alchemistgown}, {berserkerLegs, archerpants, alchemistpants}, {berserkerBoots, archerboots, alchemistboots}};
        for (int var2 = 0; var2 < this.recipeItems[0].length; ++var2) {
            Object var3 = this.recipeItems[0][var2];
            for (int var4 = 0; var4 < this.recipeItems.length - 1; ++var4) {
                Item var5 = (Item)this.recipeItems[var4 + 1][var2];
                GameRegistry.addRecipe((ItemStack)new ItemStack(var5), (Object[])new Object[]{this.recipePatterns[var4], Character.valueOf('X'), var3});
            }
        }
        RpgUtility.registerAbilityWeapon(lunarStaff);
        RpgUtility.registerAbilityWeapon(hammer);
        RpgUtility.registerAbilityWeapon(elfbow);
        RpgUtility.registerAbilityWeapon(soulSphere);
        RiftFluxEntityRegistry.registerModEntity(EntityHellArrow.class, "rpgInventoryHellArrow", riftflux.instance, 250, 1, true);
        FMLCommonHandler.instance().bus().register((Object)new TickHandlerServer());
        MinecraftForge.EVENT_BUS.register((Object)new BaseaddonEventHooks());
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        SNW.registerMessage(PacketArcher.HandlerPacketArcher.class, PacketArcher.class, 0, Side.SERVER);
        SNW.registerMessage(PacketMageVortex.HandlerPacketMageVortex.class, PacketMageVortex.class, 1, Side.SERVER);
        SNW.registerMessage(PacketBerserker.HandlerPacketBerserker.class, PacketBerserker.class, 2, Side.SERVER);
        SNW.registerMessage(PacketMageHeal.HandlerPacketMageHeal.class, PacketMageHeal.class, 3, Side.SERVER);
        tab = new AddonTab(CreativeTabs.getNextID(), "rpginventory.base");
        archerShield = new ItemAddonShields(1, 200, "", "subaraki:jewels/Shield1.png").setUnlocalizedName("shieldArcher").setCreativeTab(tab);
        berserkerShield = new ItemAddonShields(1, 450, "", "subaraki:jewels/IronThorn.png").setUnlocalizedName("shieldBerserker").setCreativeTab(tab);
        talisman = new ItemAddonShields(1, 500, "", "subaraki:jewels/mageShield.png").setUnlocalizedName("shieldalchemist").setCreativeTab(tab);
        alchemisthood = new ItemMageArmor(this.alchemist, 4, 0).setUnlocalizedName("mage1").setCreativeTab(tab);
        alchemistgown = new ItemMageArmor(this.alchemist, 4, 1).setUnlocalizedName("mage2").setCreativeTab(tab);
        alchemistpants = new ItemMageArmor(this.alchemist, 4, 2).setUnlocalizedName("mage3").setCreativeTab(tab);
        alchemistboots = new ItemMageArmor(this.alchemist, 4, 3).setUnlocalizedName("mage4").setCreativeTab(tab);
        archerhood = new ItemArcherArmor(this.archer, 4, 0).setUnlocalizedName("archer1").setCreativeTab(tab);
        archerchest = new ItemArcherArmor(this.archer, 4, 1).setUnlocalizedName("archer2").setCreativeTab(tab);
        archerpants = new ItemArcherArmor(this.archer, 4, 2).setUnlocalizedName("archer3").setCreativeTab(tab);
        archerboots = new ItemArcherArmor(this.archer, 4, 3).setUnlocalizedName("archer4").setCreativeTab(tab);
        berserkerHood = new ItemBerserkerArmor(this.berserker, 4, 0).setUnlocalizedName("berserk1").setCreativeTab(tab);
        berserkerChest = new ItemBerserkerArmor(this.berserker, 4, 1).setUnlocalizedName("berserk2").setCreativeTab(tab);
        berserkerLegs = new ItemBerserkerArmor(this.berserker, 4, 2).setUnlocalizedName("berserk3").setCreativeTab(tab);
        berserkerBoots = new ItemBerserkerArmor(this.berserker, 4, 3).setUnlocalizedName("berserk4").setCreativeTab(tab);
        soulSphere = new ItemSoulSphere().setFull3D().setMaxDamage(750).setUnlocalizedName("soulsphere").setCreativeTab(tab);
        elfbow = new ItemArcherBow().setFull3D().setMaxDamage(350).setUnlocalizedName("elmBow").setCreativeTab(tab);
        animalskin = new ItemRpg().setUnlocalizedName("a.leather").setCreativeTab(tab);
        tanHide = new ItemRpg().setUnlocalizedName("t.leather").setCreativeTab(tab);
        alchemistcloth = new ItemRpg().setUnlocalizedName("m.leather").setCreativeTab(tab);
        hammer = new ItemHammer(this.rageBreaker).setUnlocalizedName("rageBreaker").setCreativeTab(tab);
        lunarStaff = new ItemLunarStaff(this.lunarstaff).setMaxStackSize(1).setMaxDamage(1500).setUnlocalizedName("lunarStaff").setCreativeTab(tab);
        this.allItems = new Item[]{elfbow, hammer, soulSphere, lunarStaff, berserkerShield, archerShield, talisman, alchemisthood, alchemistgown, alchemistpants, alchemistboots, archerhood, archerchest, archerpants, archerboots, berserkerHood, berserkerChest, berserkerLegs, berserkerBoots, animalskin, tanHide, alchemistcloth};
        for (int i = 0; i < this.allItems.length; ++i) {
            if (this.allItems[i] != null) {
                String itemName = this.allItems[i].getUnlocalizedName().substring(this.allItems[i].getUnlocalizedName().indexOf(".") + 1);
                String itemNameCropped = itemName.substring(itemName.indexOf(".") + 1);
                if (this.allItems[i] == animalskin || this.allItems[i] == tanHide || this.allItems[i] == alchemistcloth) {
                    this.allItems[i].setTextureName("minecraft:" + itemNameCropped);
                } else {
                    this.allItems[i].setTextureName("rpginventorymod:" + itemNameCropped);
                }
                GameRegistry.registerItem((Item)this.allItems[i], (String)this.allItems[i].getUnlocalizedName(), (String)"rpginventorymod");
                continue;
            }
            System.out.println("Item is null !" + i);
        }
    }

    static {
        SNW = NetworkRegistry.INSTANCE.newSimpleChannel("BaseAddon");
    }

    private class AddonTab
    extends CreativeTabs {
        public AddonTab(int par1, String par2Str) {
            super(par1, par2Str);
        }

        @SideOnly(value=Side.CLIENT)
        public Item getTabIconItem() {
            return berserkerHood;
        }

        public String getTranslatedTabLabel() {
            return super.getTranslatedTabLabel();
        }
    }
}
