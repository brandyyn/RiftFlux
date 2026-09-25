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
 *  cpw.mods.fml.common.event.FMLServerStoppingEvent
 *  cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
 *  cpw.mods.fml.common.registry.EntityRegistry
 *  cpw.mods.fml.common.registry.GameRegistry
 *  cpw.mods.fml.common.registry.LanguageRegistry
 *  cpw.mods.fml.relauncher.Side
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
package addonMasters;

import addonMasters.BeastMasterEvent;
import addonMasters.RBCommonProxy;
import addonMasters.RBTab;
import addonMasters.entity.EntityPetXP;
import addonMasters.entity.EntityTeleportStone;
import addonMasters.entity.IPet;
import addonMasters.entity.pet.BoarPet;
import addonMasters.entity.pet.BullPet;
import addonMasters.entity.pet.ChickenPet;
import addonMasters.entity.pet.SpiderPet;
import addonMasters.items.ItemBeastAxe;
import addonMasters.items.ItemBeastMasterArmor;
import addonMasters.items.ItemCandy;
import addonMasters.items.ItemCrystal;
import addonMasters.items.ItemPetWhistle;
import addonMasters.items.ItemRBMats;
import addonMasters.items.ItemRogueArmor;
import addonMasters.items.ItemRpgInvArmorRB;
import addonMasters.packets.PacketRogueDaggerDashParticles;
import addonMasters.packets.PacketRogueDaggerUseReleased;
import addonMasters.packets.PacketTeleport;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PacketNotify;
import rpgInventory.utils.RpgUtility;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;

public class RpgMastersAddon {
    @SidedProxy(serverSide="addonMasters.RBCommonProxy", clientSide="addonMasters.RBClientProxy")
    public static RBCommonProxy proxy;
    public static CreativeTabs tab;
    public static String CLASSBEASTMASTER;
    public static String CLASSBEASTMASTERSHIELDED;
    public static String CLASSROGUE;
    public static String CLASSROGUESHIELDED;
    private String[][] recipePatterns;
    private Object[][] recipeItems;
    public static Item[] allItems;
    public static Item beastShield;
    public static Item daggers;
    public static Item rogueBash;
    public static Item beastAxe;
    public static Item beastHood;
    public static Item beastChest;
    public static Item beastLegs;
    public static Item beastBoots;
    public static Item rogueHood;
    public static Item rogueChest;
    public static Item rogueLegs;
    public static Item rogueBoots;
    public static Item rogueLeather;
    public static Item beastLeather;
    public static Item crystal;
    public static Item whistle;
    public static Item petCandy;
    public static Item tangledBrench;
    public static final ItemArmor.ArmorMaterial rogueArmor;
    public static final ItemArmor.ArmorMaterial beastMaster;
    Item.ToolMaterial BeastAxeMaterial = EnumHelper.addToolMaterial((String)"BeastAxe", (int)4, (int)1280, (float)6.0f, (float)3.0f, (int)22);
    public static final SimpleNetworkWrapper SNW;

    @Mod.EventHandler
    public void load(FMLInitializationEvent event) {
        RpgUtility.registerAbilityWeapon(daggers);
        FMLLog.info((String)"Rpg++ Rogue and BeastMaster Installed. Renderers can be Used", (Object[])new Object[0]);
        GameRegistry.addRecipe((ItemStack)new ItemStack(daggers, 1), (Object[])new Object[]{" ei", "eie", "se ", Character.valueOf('i'), Items.iron_ingot, Character.valueOf('e'), Items.spider_eye, Character.valueOf('s'), Items.stick});
        GameRegistry.addRecipe((ItemStack)new ItemStack(rogueBash, 1), (Object[])new Object[]{" i ", "idi", " s ", Character.valueOf('i'), Items.iron_ingot, Character.valueOf('d'), daggers, Character.valueOf('s'), Items.stick});
        GameRegistry.addRecipe((ItemStack)new ItemStack(beastLeather), (Object[])new Object[]{"LLL", "LVL", "LLL", Character.valueOf('L'), Blocks.leaves, Character.valueOf('V'), Items.leather});
        GameRegistry.addRecipe((ItemStack)new ItemStack(rogueLeather), (Object[])new Object[]{"DSD", "SLS", "DSD", Character.valueOf('S'), Items.string, Character.valueOf('L'), Items.leather, Character.valueOf('D'), new ItemStack(Items.dye, 1, 5)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(beastShield), (Object[])new Object[]{"III", "IDI", " I ", Character.valueOf('I'), beastLeather, Character.valueOf('D'), Blocks.log});
        GameRegistry.addRecipe((ItemStack)new ItemStack(beastAxe), (Object[])new Object[]{" IW", " SI", "S  ", Character.valueOf('S'), tangledBrench, Character.valueOf('I'), Blocks.iron_block, Character.valueOf('W'), Blocks.log});
        GameRegistry.addShapelessRecipe((ItemStack)new ItemStack(tangledBrench), (Object[])new Object[]{Items.stick, Items.stick, Items.string, Items.string, Items.string, Items.string});
        this.recipePatterns = new String[][]{{"XXX", "X X"}, {"X X", "XXX", "XXX"}, {"XXX", "X X", "X X"}, {"X X", "X X"}};
        this.recipeItems = new Object[][]{{rogueLeather, beastLeather}, {rogueHood, beastHood}, {rogueChest, beastChest}, {rogueLegs, beastLegs}, {rogueBoots, beastBoots}};
        for (int var2 = 0; var2 < this.recipeItems[0].length; ++var2) {
            Object var3 = this.recipeItems[0][var2];
            for (int var4 = 0; var4 < this.recipeItems.length - 1; ++var4) {
                Item var5 = (Item)this.recipeItems[var4 + 1][var2];
                GameRegistry.addRecipe((ItemStack)new ItemStack(var5), (Object[])new Object[]{this.recipePatterns[var4], Character.valueOf('X'), var3});
            }
        }
        daggers.setCreativeTab(tab);
        rogueBash.setCreativeTab(tab);
        beastAxe.setCreativeTab(tab);
        rogueLeather.setCreativeTab(tab);
        beastShield.setCreativeTab(tab);
        beastLeather.setCreativeTab(tab);
        rogueHood.setCreativeTab(tab);
        rogueChest.setCreativeTab(tab);
        rogueLegs.setCreativeTab(tab);
        rogueBoots.setCreativeTab(tab);
        beastHood.setCreativeTab(tab);
        beastChest.setCreativeTab(tab);
        beastLegs.setCreativeTab(tab);
        beastBoots.setCreativeTab(tab);
        petCandy.setCreativeTab(tab);
        tangledBrench.setCreativeTab(tab);
        crystal.setCreativeTab(tab);
        whistle.setCreativeTab(tab);
        proxy.registerRendering();
        EntityRegistry.registerGlobalEntityID(BullPet.class, (String)"BullPet", (int)EntityRegistry.findGlobalUniqueEntityId());
        EntityRegistry.registerGlobalEntityID(SpiderPet.class, (String)"SpiderPet", (int)EntityRegistry.findGlobalUniqueEntityId());
        EntityRegistry.registerGlobalEntityID(BoarPet.class, (String)"BoarPet", (int)EntityRegistry.findGlobalUniqueEntityId());
        EntityRegistry.registerGlobalEntityID(ChickenPet.class, (String)"RoosterPet", (int)EntityRegistry.findGlobalUniqueEntityId());
        RiftFluxEntityRegistry.registerModEntity(EntityPetXP.class, "rpgInventoryPetXP", riftflux.instance, 80, 1, true);
        RiftFluxEntityRegistry.registerModEntity(EntityTeleportStone.class, "rpgInventoryTeleportStone", riftflux.instance, 80, 1, true);
        BeastMasterEvent beastMasterEvents = new BeastMasterEvent();
        MinecraftForge.EVENT_BUS.register((Object)beastMasterEvents);
        FMLCommonHandler.instance().bus().register((Object)beastMasterEvents);
        RogueDaggerLunge.register();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent evt) {
        SNW.registerMessage(PacketTeleport.HandlerPacketTeleport.class, PacketTeleport.class, 4, Side.SERVER);
        SNW.registerMessage(PacketNotify.HandlerPacketNotify.class, PacketNotify.class, 6, Side.SERVER);
        SNW.registerMessage(PacketRogueDaggerDashParticles.Handler.class,
                PacketRogueDaggerDashParticles.class, 7, Side.CLIENT);
        SNW.registerMessage(PacketRogueDaggerUseReleased.Handler.class,
                PacketRogueDaggerUseReleased.class, 8, Side.SERVER);
        tab = new RBTab(CreativeTabs.getNextID(), "rpginventory.masters");
        daggers = new ItemRpgInvArmorRB(1, 800, "", "subaraki:weapons/dagger.png").setUnlocalizedName("dagger");
        rogueBash = new ItemRpgInvArmorRB(1, 800, "", "subaraki:jewels/DaggerShield.png").setUnlocalizedName("rogueBash");
        beastAxe = new ItemBeastAxe(this.BeastAxeMaterial).setFull3D().setUnlocalizedName("forestAxe");
        rogueLeather = new ItemRBMats().setUnlocalizedName("r.leather");
        beastLeather = new ItemRBMats().setUnlocalizedName("b.leather");
        beastShield = new ItemRpgInvArmorRB(1, 250, "", "subaraki:jewels/lion.png").setUnlocalizedName("shieldBeastMaster");
        rogueHood = new ItemRogueArmor(rogueArmor, 4, 0).setUnlocalizedName("rogue1");
        rogueChest = new ItemRogueArmor(rogueArmor, 4, 1).setUnlocalizedName("rogue2");
        rogueLegs = new ItemRogueArmor(rogueArmor, 4, 2).setUnlocalizedName("rogue3");
        rogueBoots = new ItemRogueArmor(rogueArmor, 4, 3).setUnlocalizedName("rogue4");
        beastHood = new ItemBeastMasterArmor(beastMaster, 4, 0).setUnlocalizedName("beast1");
        beastChest = new ItemBeastMasterArmor(beastMaster, 4, 1).setUnlocalizedName("beast2");
        beastLegs = new ItemBeastMasterArmor(beastMaster, 4, 2).setUnlocalizedName("beast3");
        beastBoots = new ItemBeastMasterArmor(beastMaster, 4, 3).setUnlocalizedName("beast4");
        whistle = new ItemPetWhistle();
        petCandy = new ItemCandy(0).setUnlocalizedName("petCandy");
        tangledBrench = new ItemCandy(0).setUnlocalizedName("tangledBrench");
        crystal = new ItemCrystal(5, -1, "").setUnlocalizedName("petCrystal");
        allItems = new Item[]{beastShield, daggers, rogueBash, beastAxe, beastHood, beastChest, beastLegs, beastBoots, rogueHood, rogueChest, rogueLegs, rogueBoots, rogueLeather, beastLeather, crystal, whistle, petCandy, tangledBrench};
        for (int i = 0; i < allItems.length; ++i) {
            if (allItems[i] != null) {
                String itemName = allItems[i].getUnlocalizedName().substring(allItems[i].getUnlocalizedName().indexOf(".") + 1);
                String itemNameCropped = itemName.substring(itemName.indexOf(".") + 1);
                if (allItems[i] == rogueLeather || allItems[i] == beastLeather) {
                    allItems[i].setTextureName("minecraft:" + itemNameCropped);
                } else {
                    allItems[i].setTextureName("rpginventorymod:" + itemNameCropped);
                }
                GameRegistry.registerItem((Item)allItems[i], (String)allItems[i].getUnlocalizedName(), (String)"rpginventorymod");
                continue;
            }
        }
    }

    @Mod.EventHandler
    public void onServerStopping(FMLServerStoppingEvent evt) {
        if (IPet.playersWithActivePets.size() > 0) {
            for (IPet.PetID pet : IPet.playersWithActivePets.values()) {
                pet.retrievePet();
            }
        }
    }

    static {
        CLASSBEASTMASTER = "beastMaster";
        CLASSBEASTMASTERSHIELDED = "shieldedBeastMaster";
        CLASSROGUE = "rogue";
        CLASSROGUESHIELDED = "Ninja";
        rogueArmor = EnumHelper.addArmorMaterial((String)"rogue", 40, new int[]{
                ModConfig.rpgInventoryArmorProtection("rogue1", 3), ModConfig.rpgInventoryArmorProtection("rogue2", 5),
                ModConfig.rpgInventoryArmorProtection("rogue3", 4), ModConfig.rpgInventoryArmorProtection("rogue4", 3)}, 5);
        beastMaster = EnumHelper.addArmorMaterial((String)"beastmaster", 40, new int[]{
                ModConfig.rpgInventoryArmorProtection("beast1", 4), ModConfig.rpgInventoryArmorProtection("beast2", 5),
                ModConfig.rpgInventoryArmorProtection("beast3", 4), ModConfig.rpgInventoryArmorProtection("beast4", 3)}, 5);
        SNW = new SimpleNetworkWrapper("R_BChannel");
    }
}
