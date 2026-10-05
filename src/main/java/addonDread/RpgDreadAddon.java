package addonDread;

import addonDread.items.ItemNecroArmor;
import addonDread.items.ItemNecroPaladinMats;
import addonDread.items.ItemNecroSkull;
import addonDread.items.ItemPaladinArmor;
import addonDread.items.ItemPaladinSword;
import addonDread.items.ItemRpgInvArmorPlus;
import addonDread.minions.EntityMinionS;
import addonDread.minions.EntityMinionZ;
import addonDread.packets.PacketNecroSpecial;
import addonDread.packets.PacketPalaSpecial;
import addonDread.packets.PacketSpawnMinion;
import addonDread.richutils.potions.DecomposePotion;
import addonDread.richutils.potions.MasochismPotion;
import com.voidsrift.riftflux.util.RegistryIdGuard;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.EnumHelper;
import com.voidsrift.riftflux.ModConfig;
import rpgInventory.handlers.RPGEventHooks;
import rpgInventory.utils.RpgUtility;

public class RpgDreadAddon {
    public static final String CLASSNECRO = "necro";
    public static final String CLASSNECROSHIELD = "shieldedNecro";
    public static final String CLASSPALADIN = "paladin";
    public static final String CLASSPALADINSHIELD = "shieldedPaladin";

    public static final ItemArmor.ArmorMaterial NECROARMOR =
            EnumHelper.addArmorMaterial("necromancer", 20, new int[]{
                    ModConfig.rpgInventoryArmorProtection("necro1", 2), ModConfig.rpgInventoryArmorProtection("necro2", 5),
                    ModConfig.rpgInventoryArmorProtection("necro3", 1), ModConfig.rpgInventoryArmorProtection("necro4", 1)}, 5);
    public static final ItemArmor.ArmorMaterial PALADINARMOR =
            EnumHelper.addArmorMaterial("paladin", 20, new int[]{
                    ModConfig.rpgInventoryArmorProtection("paladin1", 4), ModConfig.rpgInventoryArmorProtection("paladin2", 7),
                    ModConfig.rpgInventoryArmorProtection("paladin3", 2), ModConfig.rpgInventoryArmorProtection("paladin4", 1)}, 5);
    public static final Item.ToolMaterial NECRO = EnumHelper.addToolMaterial("souls", 0, 1024, 5.0f, 1.0f, 0);
    public static final Item.ToolMaterial PALADIN = EnumHelper.addToolMaterial("steel", 0, 1024, 5.0f, 0.0f, 0);
    public static final SimpleNetworkWrapper SNW = NetworkRegistry.INSTANCE.newSimpleChannel("DreadPacket");

    public static ServerProxy proxy;
    public static Potion decomposePotion;
    public static Potion masochismPotion;
    public static CreativeTabs tab;
    public static Item[] allItems;
    public static Item paladinShield;
    public static Item necroShield;
    public static Item paladinSword;
    public static Item necroSkull;
    public static Item necroHood;
    public static Item necroChestplate;
    public static Item necroLeggings;
    public static Item necroBoots;
    public static Item palaHelm;
    public static Item palaChest;
    public static Item palaLeggings;
    public static Item palaBoots;
    public static Item necroleather;
    public static Item paladinSteel;

    public void preInit(FMLPreInitializationEvent event) {
        SNW.registerMessage(PacketNecroSpecial.HandlerNecroSpecial.class, PacketNecroSpecial.class, 0, Side.SERVER);
        SNW.registerMessage(PacketPalaSpecial.HandlerPacketPalaSpecial.class, PacketPalaSpecial.class, 1, Side.SERVER);
        SNW.registerMessage(PacketSpawnMinion.HandlerPacketSpawnMinion.class, PacketSpawnMinion.class, 2, Side.SERVER);

        tab = new PlusTab(CreativeTabs.getNextID(), "rpginventory.dread");
        necroHood = new ItemNecroArmor(NECROARMOR, 4, 0).setUnlocalizedName("necro1");
        necroChestplate = new ItemNecroArmor(NECROARMOR, 4, 1).setUnlocalizedName("necro2");
        necroLeggings = new ItemNecroArmor(NECROARMOR, 4, 2).setUnlocalizedName("necro3");
        necroBoots = new ItemNecroArmor(NECROARMOR, 4, 3).setUnlocalizedName("necro4");
        palaHelm = new ItemPaladinArmor(PALADINARMOR, 4, 0).setUnlocalizedName("paladin1");
        palaChest = new ItemPaladinArmor(PALADINARMOR, 4, 1).setUnlocalizedName("paladin2");
        palaLeggings = new ItemPaladinArmor(PALADINARMOR, 4, 2).setUnlocalizedName("paladin3");
        palaBoots = new ItemPaladinArmor(PALADINARMOR, 4, 3).setUnlocalizedName("paladin4");
        necroShield = new ItemRpgInvArmorPlus(1, 250, "necro", "subaraki:jewels/NecroShield.png")
                .setUnlocalizedName("shieldNecro");
        necroSkull = new ItemNecroSkull(NECRO).setFull3D().setUnlocalizedName("Skull");
        paladinShield = new ItemRpgInvArmorPlus(1, 450, "pala", "subaraki:jewels/PaladinShield.png")
                .setUnlocalizedName("shieldPaladin");
        paladinSword = new ItemPaladinSword(0, PALADIN).setFull3D().setUnlocalizedName("paladinPride");
        necroleather = new ItemNecroPaladinMats(0).setUnlocalizedName("n.leather");
        paladinSteel = new ItemNecroPaladinMats(0).setUnlocalizedName("p.iron_ingot");

        allItems = new Item[]{paladinShield, necroShield, paladinSword, necroSkull, necroHood,
                necroChestplate, necroLeggings, necroBoots, palaHelm, palaChest, palaLeggings,
                palaBoots, necroleather, paladinSteel};
        for (Item item : allItems) {
            String itemName = item.getUnlocalizedName().substring(item.getUnlocalizedName().indexOf('.') + 1);
            String textureName = itemName.substring(itemName.indexOf('.') + 1);
            item.setTextureName((item == necroleather || item == paladinSteel ? "minecraft:" : "rpginventorymod:")
                    + textureName);
            item.setCreativeTab(tab);
            GameRegistry.registerItem(item, item.getUnlocalizedName(), "rpginventorymod");
        }
    }

    public void load(FMLInitializationEvent event) {
        FMLLog.info("RPGInventory Necromancer and Paladin addon enabled");
        registerRecipes();
        registerPotions();
        FMLCommonHandler.instance().bus().register(new CommonTickHandlerRpgPlus());
        DreadEventHooks dreadEvents = new DreadEventHooks();
        MinecraftForge.EVENT_BUS.register(dreadEvents);
        com.voidsrift.riftflux.util.PlayerTicks.register(dreadEvents);
        RiftFluxEntityRegistry.registerModEntity(
                EntityMinionS.class, "rpgInventorySkeletonMinion", riftflux.instance, 80, 1, true);
        RiftFluxEntityRegistry.registerModEntity(
                EntityMinionZ.class, "rpgInventoryZombieMinion", riftflux.instance, 80, 1, true);
        RpgUtility.registerAbilityWeapon(necroSkull);
        RpgUtility.registerAbilityWeapon(paladinSword);
    }

    public void postInit(FMLPostInitializationEvent event) {
        proxy.registerRenderInformation();
    }

    private static void registerRecipes() {
        GameRegistry.addRecipe(new ItemStack(necroleather), "BWB", "WLW", "BWB", 'W', Items.spider_eye,
                'B', Items.bone, 'L', Items.leather);
        GameRegistry.addRecipe(new ItemStack(paladinSteel), "GGG", "BIB", "GGG", 'I', Items.gold_ingot,
                'B', new ItemStack(Items.potionitem, 1, 0), 'G', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(necroShield), "WWW", "WBW", " W ", 'W', necroleather,
                'B', new ItemStack(Items.skull, 1, 1));
        GameRegistry.addRecipe(new ItemStack(paladinShield), "WWW", "WBW", " W ", 'W', paladinSteel,
                'B', Blocks.iron_block);
        GameRegistry.addRecipe(new ItemStack(necroSkull), "WWW", "WBW", "WWW", 'W', Items.bone,
                'B', new ItemStack(Items.skull, 1, 1));
        GameRegistry.addRecipe(new ItemStack(paladinSword), "S", "S", "G", 'S', Items.iron_ingot,
                'G', paladinSteel);

        String[][] patterns = {{"XXX", "X X"}, {"X X", "XXX", "XXX"}, {"XXX", "X X", "X X"}, {"X X", "X X"}};
        Item[][] results = {{palaHelm, necroHood}, {palaChest, necroChestplate},
                {palaLeggings, necroLeggings}, {palaBoots, necroBoots}};
        Item[] materials = {paladinSteel, necroleather};
        for (int material = 0; material < materials.length; ++material) {
            for (int armor = 0; armor < patterns.length; ++armor) {
                GameRegistry.addRecipe(new ItemStack(results[armor][material]), patterns[armor], 'X', materials[material]);
            }
        }
    }

    private static void registerPotions() {
        RegistryIdGuard.requireFreePotionId(
                ModConfig.rpgInventoryDreadDecomposePotionId,
                "RPGInventory Dread Decompose",
                "RPGInventory.DreadDecomposePotionId"
        );
        decomposePotion = new DecomposePotion(ModConfig.rpgInventoryDreadDecomposePotionId);

        RegistryIdGuard.requireFreePotionId(
                ModConfig.rpgInventoryDreadMasochismPotionId,
                "RPGInventory Dread Masochism",
                "RPGInventory.DreadMasochismPotionId"
        );
        masochismPotion = new MasochismPotion(ModConfig.rpgInventoryDreadMasochismPotionId);
        RPGEventHooks.negativeEffects.add(decomposePotion.id);
        int[] vanillaNegativeEffects = {2, 4, 9, 15, 17, 18, 19, 20};
        for (int id : vanillaNegativeEffects) {
            if (!RPGEventHooks.negativeEffects.contains(id)) {
                RPGEventHooks.negativeEffects.add(id);
            }
        }
    }

    public static class PlusTab extends CreativeTabs {
        public PlusTab(int id, String label) {
            super(id, label);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return necroSkull;
        }

        @Override
        public String getTranslatedTabLabel() {
            return super.getTranslatedTabLabel();
        }
    }
}
