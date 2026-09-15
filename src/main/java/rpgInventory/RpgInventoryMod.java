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
 *  cpw.mods.fml.common.event.FMLPostInitializationEvent
 *  cpw.mods.fml.common.event.FMLPreInitializationEvent
 *  cpw.mods.fml.common.network.IGuiHandler
 *  cpw.mods.fml.common.network.NetworkRegistry
 *  cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper
 *  cpw.mods.fml.common.registry.GameRegistry
 *  cpw.mods.fml.relauncher.Side
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.WeightedRandomChestContent
 *  net.minecraftforge.common.ChestGenHooks
 *  net.minecraftforge.common.MinecraftForge
 */
package rpgInventory;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;
import com.voidsrift.riftflux.ModConfig;
import rpgInventory.ToLoad;
import rpgInventory.accessory.AccessoryRegistry;
import rpgInventory.config.RpgConfig;
import rpgInventory.gui.RpgInventoryTab;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.PlayerTracker;
import rpgInventory.handlers.RPGEventHooks;
import rpgInventory.handlers.ServerTickHandler;
import rpgInventory.handlers.packets.PacketSyncBlockShield;
import rpgInventory.handlers.packets.PacketSyncOtherInventory;
import rpgInventory.handlers.packets.PacketSyncOwnInventory;
import rpgInventory.handlers.proxy.ClientProxy;
import rpgInventory.handlers.proxy.CommonProxy;
import rpgInventory.item.ItemMold;
import rpgInventory.item.armor.ItemRpgCape;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgInventory.utils.AbstractArmor;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.core.HexxitGearSet;

public class RpgInventoryMod {
    private static final int MIN_SET_PIECES = 3;
    public static final String name = "rpginventorymod";
    public static final String ID = "Rpg Inventory";
    protected static final String version = "1.7.2";
    public static String playerClass = "none";
    public static RpgInventoryMod instance;
    public static final String channelName = "RpgInv";
    public static final SimpleNetworkWrapper SNW;
    @SidedProxy(serverSide="rpgInventory.handlers.proxy.CommonProxy", clientSide="rpgInventory.handlers.proxy.ClientProxy")
    public static CommonProxy proxy;
    public static Item neckgold;
    public static Item neckdia;
    public static Item neckem;
    public static Item necklap;
    public static Item neckpurple;
    public static Item neckspell;
    public static Item neckopalescent;
    public static Item neckradiant;
    public static Item glovesbutter;
    public static Item glovesdia;
    public static Item glovesem;
    public static Item gloveslap;
    public static Item glovespurple;
    public static Item glovesspell;
    public static Item glovesopalescent;
    public static Item glovesradiant;
    public static Item ringgold;
    public static Item ringdia;
    public static Item ringem;
    public static Item ringlap;
    public static Item ringpurple;
    public static Item ringspell;
    public static Item ringopalescent;
    public static Item ringradiant;
    public static Item cloakWhite;
    public static Item cloakBlack;
    public static Item cloakRed;
    public static Item cloakGreen;
    public static Item cloakBrown;
    public static Item cloakBlue;
    public static Item cloakPurple;
    public static Item cloakCyan;
    public static Item cloakSilver;
    public static Item cloakGray;
    public static Item cloakPink;
    public static Item cloakLime;
    public static Item cloakYellow;
    public static Item cloakLightblue;
    public static Item cloakMagenta;
    public static Item cloakOrange;
    public static Item cloakI;
    public static Item colmold;
    public static Item ringmold;
    public static Item wantmold;
    public Item[] allItems;
    public static List<String> developers;
    public static List<Integer> rpvInvIDs;
    private static int uniqueID;
    public static CreativeTabs tab;

    public RpgInventoryMod() {
        instance = this;
    }

    public void addCandyChestLoot(ItemStack is, int min, int max, int rarity, String item) {
        FMLLog.info((String)("Adding to chests: " + item), (Object[])new Object[]{min});
        WeightedRandomChestContent chestGen = new WeightedRandomChestContent(is.copy(), min, max, rarity);
        ChestGenHooks.getInfo((String)"dungeonChest").addItem(chestGen);
        ChestGenHooks.getInfo((String)"mineshaftCorridor").addItem(chestGen);
        ChestGenHooks.getInfo((String)"strongholdCorridor").addItem(chestGen);
        ChestGenHooks.getInfo((String)"strongholdLibrary").addItem(chestGen);
        ChestGenHooks.getInfo((String)"strongholdCrossing").addItem(chestGen);
        ChestGenHooks.getInfo((String)"bonusChest").addItem(chestGen);
    }

    public void addChestLoot(ItemStack is, int min, int max, int rarity, String item) {
        FMLLog.info((String)("Adding to chests: " + item), (Object[])new Object[]{min});
        WeightedRandomChestContent chestGen = new WeightedRandomChestContent(is.copy(), min, max, rarity);
        ChestGenHooks.getInfo((String)"dungeonChest").addItem(chestGen);
        ChestGenHooks.getInfo((String)"villageBlacksmith").addItem(chestGen);
        ChestGenHooks.getInfo((String)"pyramidJungleChest").addItem(chestGen);
        ChestGenHooks.getInfo((String)"pyramidDesertyChest").addItem(chestGen);
        ChestGenHooks.getInfo((String)"mineshaftCorridor").addItem(chestGen);
    }

    public void addRareLoot(ItemStack is, int min, int max, int rarity, String item) {
        FMLLog.info((String)("Adding to chests: " + item), (Object[])new Object[]{min});
        WeightedRandomChestContent chestGen = new WeightedRandomChestContent(is.copy(), min, max, rarity);
        ChestGenHooks.getInfo((String)"dungeonChest").addItem(chestGen);
        ChestGenHooks.getInfo((String)"mineshaftCorridor").addItem(chestGen);
        ChestGenHooks.getInfo((String)"strongholdCorridor").addItem(chestGen);
        ChestGenHooks.getInfo((String)"strongholdLibrary").addItem(chestGen);
        ChestGenHooks.getInfo((String)"strongholdCrossing").addItem(chestGen);
    }

    public int getUniqueID() {
        return uniqueID++;
    }

    public static boolean isDeveloper(String playerName) {
        if (playerName == null) {
            return false;
        }
        for (String developer : developers) {
            if (developer.equalsIgnoreCase(playerName)) {
                return true;
            }
        }
        return false;
    }

    public static boolean playerClassContains(String className) {
        return containsIgnoreCase(playerClass, className);
    }

    public static boolean playerHasClass(EntityPlayer player, String className) {
        if (player == null || className == null || className.isEmpty()) {
            return false;
        }
        if (countClassPieces(player, className) >= MIN_SET_PIECES) {
            return true;
        }
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        ItemStack shieldStack = inventory == null ? null : inventory.getShield();
        if (shieldStack == null || !(shieldStack.getItem() instanceof ItemRpgInvArmor)) {
            return false;
        }
        ItemRpgInvArmor shield = (ItemRpgInvArmor)shieldStack.getItem();
        String shieldClass = shield.shieldClass();
        if (!classMatches(shieldClass, className)) {
            return false;
        }
        String boundClass = shield.bindShieldToArmorClass();
        if (boundClass == null || "none".equals(boundClass)) {
            // Vanilla/general shields are standalone equipment, not class sets.
            return true;
        }
        return countArmorPieces(player, boundClass) + 1 >= MIN_SET_PIECES;
    }

    /** Applies the highest active magical set discount to a LegendGear mana cost. */
    public static float modifyLegendGearManaCost(EntityPlayer player, float baseCost) {
        if (player == null || baseCost <= 0.0F) {
            return baseCost;
        }
        float discount = 0.0F;
        if (playerHasClass(player, addonBasic.RpgBaseAddon.CLASSALCHEMIST)) {
            discount = Math.max(discount, ModConfig.rpgInventoryMageLegendGearManaDiscountPercent);
        }
        if (playerHasClass(player, addonArchmage.RpgArchmageAddon.CLASSARCHMAGE)) {
            discount = Math.max(discount, ModConfig.rpgInventoryArchmageLegendGearManaDiscountPercent);
        }
        if (HexxitGearSet.MAGICIAN.isEquipped(player)) {
            discount = Math.max(discount, ModConfig.rpgInventoryMagicianLegendGearManaDiscountPercent);
        }
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        if (inventory != null) {
            discount += (float)inventory.getAccessoryEffect(AccessoryRegistry.EffectType.MANA_COST_REDUCTION);
        }
        return baseCost * Math.max(0.0F, 1.0F - Math.min(100.0F, discount) / 100.0F);
    }

    /** Flat spell power contributed by every active magical armor set. */
    public static double getLegendGearSpellDamageBonus(EntityPlayer player) {
        if (player == null) {
            return 0.0D;
        }
        double bonus = 0.0D;
        if (playerHasClass(player, addonBasic.RpgBaseAddon.CLASSALCHEMIST)) {
            bonus += ModConfig.rpgInventoryMageLegendGearSpellDamage;
        }
        if (playerHasClass(player, addonArchmage.RpgArchmageAddon.CLASSARCHMAGE)) {
            bonus += ModConfig.rpgInventoryArchmageLegendGearSpellDamage;
        }
        if (HexxitGearSet.MAGICIAN.isEquipped(player)) {
            bonus += ModConfig.rpgInventoryMagicianLegendGearSpellDamage;
        }
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        if (inventory != null) {
            bonus += inventory.getAccessoryEffect(AccessoryRegistry.EffectType.SPELL_DAMAGE);
        }
        return bonus;
    }

    public static String getPlayerClass(EntityPlayer player) {
        String baseClass = getBasePlayerClass(player);
        ItemRpgInvArmor shield = getActiveShield(player, baseClass);
        return shield == null ? baseClass : baseClass + shield.shieldClass();
    }

    public static boolean isShieldActive(EntityPlayer player, ItemRpgInvArmor shield) {
        if (player == null || shield == null) {
            return false;
        }
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        ItemStack equipped = inventory == null ? null : inventory.getShield();
        if (equipped == null || equipped.getItem() != shield) {
            return false;
        }
        String boundClass = shield.bindShieldToArmorClass();
        return boundClass == null || "none".equals(boundClass)
                || countArmorPieces(player, boundClass) + 1 >= MIN_SET_PIECES;
    }

    /** Counts all equipped pieces belonging to a normal RPGInventory armor class. */
    private static int countClassPieces(EntityPlayer player, String requestedClass) {
        int count = countArmorPieces(player, requestedClass);
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        if (inventory == null) {
            return count;
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null || !(stack.getItem() instanceof ItemRpgInvArmor)) {
                continue;
            }
            ItemRpgInvArmor accessory = (ItemRpgInvArmor)stack.getItem();
            if (classMatches(accessory.bindShieldToArmorClass(), requestedClass)
                    || isMageSetAccessory(accessory, requestedClass)) {
                count++;
            }
        }
        return count;
    }

    private static boolean isMageSetAccessory(ItemRpgInvArmor accessory, String requestedClass) {
        if (accessory == null || requestedClass == null) {
            return false;
        }
        boolean magicalAccessory = accessory == addonBasic.RpgBaseAddon.talisman
                || accessory == addonArchmage.RpgArchmageAddon.archBook;
        boolean mageSet = addonBasic.RpgBaseAddon.CLASSALCHEMIST.equals(requestedClass)
                || addonBasic.RpgBaseAddon.CLASSALCHEMISTSHIELD.equals(requestedClass);
        boolean archmageSet = addonArchmage.RpgArchmageAddon.CLASSARCHMAGE.equals(requestedClass)
                || addonArchmage.RpgArchmageAddon.CLASSARCHMAGESHIELD.equals(requestedClass);
        return magicalAccessory && (mageSet || archmageSet);
    }

    /** Counts only vanilla armor slots; caller adds matching shields/capes separately. */
    private static int countArmorPieces(EntityPlayer player, String requestedClass) {
        if (player == null || player.inventory == null) {
            return 0;
        }
        int count = 0;
        for (ItemStack armor : player.inventory.armorInventory) {
            if (armor != null && armor.getItem() instanceof AbstractArmor
                    && classMatches(((AbstractArmor)armor.getItem()).armorClassName(), requestedClass)) {
                count++;
            }
        }
        return count;
    }

    private static boolean classMatches(String actualClass, String requestedClass) {
        return actualClass != null && requestedClass != null
                && containsIgnoreCase(actualClass, requestedClass);
    }

    private static String getBasePlayerClass(EntityPlayer player) {
        if (player == null || player.inventory == null) {
            return "none";
        }
        for (ItemStack armor : player.inventory.armorInventory) {
            if (armor == null || !(armor.getItem() instanceof AbstractArmor)) {
                continue;
            }
            String slotClass = ((AbstractArmor)armor.getItem()).armorClassName();
            if (slotClass != null && !slotClass.isEmpty()
                    && countArmorPieces(player, slotClass) >= MIN_SET_PIECES) {
                return slotClass;
            }
        }

        // A class shield is the third piece when two matching armor pieces are
        // equipped. Keep the base-class identity usable for shielded effects.
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        ItemStack shieldStack = inventory == null ? null : inventory.getShield();
        if (shieldStack != null && shieldStack.getItem() instanceof ItemRpgInvArmor) {
            String boundClass = ((ItemRpgInvArmor)shieldStack.getItem()).bindShieldToArmorClass();
            if (boundClass != null && !"none".equals(boundClass)
                    && countArmorPieces(player, boundClass) + 1 >= MIN_SET_PIECES) {
                return boundClass;
            }
        }
        return "none";
    }

    private static ItemRpgInvArmor getActiveShield(EntityPlayer player, String baseClass) {
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        ItemStack shieldStack = inventory == null ? null : inventory.getShield();
        if (shieldStack == null || !(shieldStack.getItem() instanceof ItemRpgInvArmor)) {
            return null;
        }
        ItemRpgInvArmor shield = (ItemRpgInvArmor)shieldStack.getItem();
        String boundClass = shield.bindShieldToArmorClass();
        if ("none".equals(boundClass) || boundClass != null && boundClass.equals(baseClass)) {
            return shield;
        }
        return null;
    }

    private static boolean containsIgnoreCase(String value, String part) {
        if (value == null || part == null || part.isEmpty()) {
            return false;
        }
        int max = value.length() - part.length();
        for (int i = 0; i <= max; ++i) {
            if (value.regionMatches(true, i, part, 0, part.length())) {
                return true;
            }
        }
        return false;
    }

    @Mod.EventHandler
    public void load(FMLInitializationEvent event) {
        AccessoryRegistry.bootstrap();
        RPGEventHooks.initializeNegativeEffects();
        ToLoad.loadMoldRecipes();
        ToLoad.loadGameRecipes();
        proxy.load();
        this.setDonators();
        developers.add("unjustice");
        developers.add("artix_all_mighty");
        developers.add("rich1051414");
        proxy.registerRenderInformation();
        if (ModConfig.rpgInventoryMoldLootRarity > 0) {
            int moldLootRarity = ModConfig.rpgInventoryMoldLootRarity;
            this.addChestLoot(new ItemStack(colmold), 1, 1, moldLootRarity, "Amulet Mold");
            this.addChestLoot(new ItemStack(ringmold), 1, 1, moldLootRarity, "Ring Mold");
            this.addChestLoot(new ItemStack(wantmold), 1, 1, moldLootRarity, "Gauntlet Mold");
        }
        this.addChestLoot(new ItemStack(Items.gold_ingot), 1, 3, 15, "More Golden Ingots");
        this.addChestLoot(new ItemStack(Blocks.gold_block), 1, 1, 8, "Golden Blocks");
        MinecraftForge.EVENT_BUS.register((Object)new RPGEventHooks());
        FMLCommonHandler.instance().bus().register((Object)new PlayerTracker());
        FMLCommonHandler.instance().bus().register((Object)new ServerTickHandler());
        ClientProxy.renderHandler();
    }

    public String playerClass() {
        return playerClass;
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent evt) {
        proxy.registerLate();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        RpgConfig.instance.syncFromRiftFluxConfig();
        tab = new RpgInventoryTab(CreativeTabs.getNextID(), "rpginventory");
        neckgold = new ItemRpgInvArmor(0, -1, 17, "subaraki:jewels/NeckGold.png").setUnlocalizedName("neckGold").setCreativeTab(tab);
        neckdia = new ItemRpgInvArmor(0, -1, 17, "subaraki:jewels/NeckDia.png").setUnlocalizedName("neckDia").setCreativeTab(tab);
        neckem = new ItemRpgInvArmor(0, -1, 17, "subaraki:jewels/NeckEm.png").setUnlocalizedName("neckEm").setCreativeTab(tab);
        necklap = new ItemRpgInvArmor(0, -1, 17, "subaraki:jewels/NeckLap.png").setUnlocalizedName("neckLap").setCreativeTab(tab);
        neckpurple = new ItemRpgInvArmor(0, -1, 17, "subaraki:jewels/NeckPurple.png").setUnlocalizedName("neckPurple").setCreativeTab(tab);
        neckspell = new ItemRpgInvArmor(0, -1, 17, "subaraki:jewels/NeckSpell.png").setUnlocalizedName("neckSpell").setCreativeTab(tab);
        neckopalescent = new ItemRpgInvArmor(0, -1, 17, "subaraki:jewels/NeckOpalescent.png").setUnlocalizedName("neckOpalescent").setCreativeTab(tab);
        neckradiant = new ItemRpgInvArmor(0, -1, 17, "subaraki:jewels/NeckRadiant.png").setUnlocalizedName("neckRadiant").setCreativeTab(tab);
        ringgold = new ItemRpgInvArmor(4, -1, 17, "").setUnlocalizedName("ringGold").setCreativeTab(tab);
        ringdia = new ItemRpgInvArmor(4, -1, 17, "").setUnlocalizedName("ringDia").setCreativeTab(tab);
        ringem = new ItemRpgInvArmor(4, -1, 17, "").setUnlocalizedName("ringEm").setCreativeTab(tab);
        ringlap = new ItemRpgInvArmor(4, -1, 17, "").setUnlocalizedName("ringLap").setCreativeTab(tab);
        ringpurple = new ItemRpgInvArmor(4, -1, 17, "").setUnlocalizedName("ringPurple").setCreativeTab(tab);
        ringspell = new ItemRpgInvArmor(4, -1, 17, "").setUnlocalizedName("ringSpell").setCreativeTab(tab);
        ringopalescent = new ItemRpgInvArmor(4, -1, 17, "").setUnlocalizedName("ringOpalescent").setCreativeTab(tab);
        ringradiant = new ItemRpgInvArmor(4, -1, 17, "").setUnlocalizedName("ringRadiant").setCreativeTab(tab);
        glovesbutter = new ItemRpgInvArmor(3, -1, 17, "subaraki:jewels/Glove.png").setUnlocalizedName("gloveGold").setCreativeTab(tab);
        glovesdia = new ItemRpgInvArmor(3, -1, 17, "subaraki:jewels/GloveDia.png").setUnlocalizedName("gloveDia").setCreativeTab(tab);
        glovesem = new ItemRpgInvArmor(3, -1, 17, "subaraki:jewels/gloveem.png").setUnlocalizedName("gloveEm").setCreativeTab(tab);
        gloveslap = new ItemRpgInvArmor(3, -1, 17, "subaraki:jewels/GloveLap.png").setUnlocalizedName("gloveLap").setCreativeTab(tab);
        glovespurple = new ItemRpgInvArmor(3, -1, 17, "subaraki:jewels/GlovePurple.png").setUnlocalizedName("glovePurple").setCreativeTab(tab);
        glovesspell = new ItemRpgInvArmor(3, -1, 17, "subaraki:jewels/GloveSpell.png").setUnlocalizedName("gloveSpell").setCreativeTab(tab);
        glovesopalescent = new ItemRpgInvArmor(3, -1, 17, "subaraki:jewels/GloveOpalescent.png").setUnlocalizedName("gloveOpalescent").setCreativeTab(tab);
        glovesradiant = new ItemRpgInvArmor(3, -1, 17, "subaraki:jewels/GloveRadiant.png").setUnlocalizedName("gloveRadiant").setCreativeTab(tab);
        cloakI = new ItemRpgCape(-1, 17, "subaraki:capes/GreyCape.png", "item.cloakInvisibility").setFull3D().setUnlocalizedName("i.capeGrey").setCreativeTab(tab);
        cloakBlack = new ItemRpgCape(-1, 0, "textures/blocks/wool_colored_black.png", "item.cloakBlack").setFull3D().setUnlocalizedName("bla.capeGrey").setCreativeTab(tab);
        cloakRed = new ItemRpgCape(-1, 1, "textures/blocks/wool_colored_red.png", "item.cloakRed").setFull3D().setUnlocalizedName("red.capeGrey").setCreativeTab(tab);
        cloakGreen = new ItemRpgCape(-1, 2, "textures/blocks/wool_colored_green.png", "item.cloakGreen").setFull3D().setUnlocalizedName("gre.capeGrey").setCreativeTab(tab);
        cloakBrown = new ItemRpgCape(-1, 3, "textures/blocks/wool_colored_brown.png", "item.cloakBrown").setFull3D().setUnlocalizedName("bro.capeGrey").setCreativeTab(tab);
        cloakBlue = new ItemRpgCape(-1, 4, "textures/blocks/wool_colored_blue.png", "item.cloakBlue").setFull3D().setUnlocalizedName("ble.capeGrey").setCreativeTab(tab);
        cloakPurple = new ItemRpgCape(-1, 5, "textures/blocks/wool_colored_purple.png", "item.cloakPurple").setFull3D().setUnlocalizedName("pur.capeGrey").setCreativeTab(tab);
        cloakCyan = new ItemRpgCape(-1, 6, "textures/blocks/wool_colored_cyan.png", "item.cloakCyan").setFull3D().setUnlocalizedName("cya.capeGrey").setCreativeTab(tab);
        cloakSilver = new ItemRpgCape(-1, 7, "textures/blocks/wool_colored_silver.png", "item.cloakSilver").setFull3D().setUnlocalizedName("sil.capeGrey").setCreativeTab(tab);
        cloakGray = new ItemRpgCape(-1, 8, "textures/blocks/wool_colored_gray.png", "item.cloakGray").setFull3D().setUnlocalizedName("gra.capeGrey").setCreativeTab(tab);
        cloakPink = new ItemRpgCape(-1, 9, "textures/blocks/wool_colored_pink.png", "item.cloakPink").setFull3D().setUnlocalizedName("pin.capeGrey").setCreativeTab(tab);
        cloakLime = new ItemRpgCape(-1, 10, "textures/blocks/wool_colored_lime.png", "item.cloakLime").setFull3D().setUnlocalizedName("lim.capeGrey").setCreativeTab(tab);
        cloakYellow = new ItemRpgCape(-1, 11, "textures/blocks/wool_colored_yellow.png", "item.cloakYellow").setFull3D().setUnlocalizedName("yel.capeGrey").setCreativeTab(tab);
        cloakLightblue = new ItemRpgCape(-1, 12, "textures/blocks/wool_colored_light_blue.png", "item.cloakLightBlue").setFull3D().setUnlocalizedName("lig.capeGrey").setCreativeTab(tab);
        cloakMagenta = new ItemRpgCape(-1, 13, "textures/blocks/wool_colored_magenta.png", "item.cloakMagenta").setFull3D().setUnlocalizedName("mag.capeGrey").setCreativeTab(tab);
        cloakOrange = new ItemRpgCape(-1, 14, "textures/blocks/wool_colored_orange.png", "item.cloakOrange").setFull3D().setUnlocalizedName("ora.capeGrey").setCreativeTab(tab);
        cloakWhite = new ItemRpgCape(-1, 15, "textures/blocks/wool_colored_white.png", "item.cloakWhite").setFull3D().setUnlocalizedName("whi.capeGrey").setCreativeTab(tab);
        colmold = new ItemMold().setUnlocalizedName("moldNeck").setCreativeTab(tab);
        ringmold = new ItemMold().setUnlocalizedName("moldRing").setCreativeTab(tab);
        wantmold = new ItemMold().setUnlocalizedName("moldGlove").setCreativeTab(tab);
        this.allItems = new Item[]{neckgold, neckdia, neckem, necklap, neckpurple, neckspell, neckopalescent, neckradiant, glovesbutter, glovesdia, glovesem, gloveslap, glovespurple, glovesspell, glovesopalescent, glovesradiant, ringgold, ringdia, ringem, ringlap, ringpurple, ringspell, ringopalescent, ringradiant, colmold, ringmold, wantmold, cloakWhite, cloakBlack, cloakRed, cloakGreen, cloakBrown, cloakBlue, cloakPurple, cloakCyan, cloakSilver, cloakGray, cloakPink, cloakLime, cloakYellow, cloakLightblue, cloakMagenta, cloakOrange, cloakI};
        for (int i = 0; i < this.allItems.length; ++i) {
            if (this.allItems[i] != null) {
                String itemName = this.allItems[i].getUnlocalizedName().substring(this.allItems[i].getUnlocalizedName().indexOf(".") + 1);
                String itemNameCropped = itemName.substring(itemName.indexOf(".") + 1);
                this.allItems[i].setTextureName("rpginventorymod:" + itemNameCropped);
                GameRegistry.registerItem((Item)this.allItems[i], (String)this.allItems[i].getUnlocalizedName(), (String)name);
                continue;
            }
        }
        SNW.registerMessage(PacketSyncOtherInventory.HandlerSyncOtherInventory.class, PacketSyncOtherInventory.class, 1, Side.CLIENT);
        SNW.registerMessage(PacketSyncOwnInventory.HandlerSyncOwnInventory.class, PacketSyncOwnInventory.class, 2, Side.CLIENT);
        SNW.registerMessage(PacketSyncBlockShield.HandlerSyncBlockShield.class, PacketSyncBlockShield.class, 3, Side.SERVER);
    }

    private void setDonators() {
    }

    static {
        SNW = NetworkRegistry.INSTANCE.newSimpleChannel(channelName);
        developers = new ArrayList<String>();
        rpvInvIDs = new ArrayList<Integer>();
        uniqueID = 0;
    }

    public static class ITEMTYPE {
        public static final int NECKLACE = 0;
        public static final int SHIELD = 1;
        public static final int CLOAK = 2;
        public static final int GLOVES = 3;
        public static final int RING = 4;
        public static final int CRYSTAL = 5;
    }
}
