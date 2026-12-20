package com.voidsrift.riftflux.campfire.config;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import org.apache.commons.lang3.ArrayUtils;

import com.google.common.io.Files;

import com.voidsrift.riftflux.campfire.common.CommonProxy;
import com.voidsrift.riftflux.campfire.common.compat.CampfireBackportCompat;
import com.voidsrift.riftflux.campfire.common.recipes.BurnOutRule;
import com.voidsrift.riftflux.campfire.common.recipes.CampfireBackportRecipes;
import com.voidsrift.riftflux.campfire.common.recipes.CampfireRecipe;
import com.voidsrift.riftflux.campfire.common.recipes.CampfireStateChanger;
import com.voidsrift.riftflux.campfire.util.EnumCampfireType;
import com.voidsrift.riftflux.campfire.util.Reference;
import com.voidsrift.riftflux.campfire.util.StringParsers;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.oredict.OreDictionary;

public class CampfireBackportConfig
{

    // config

    public static Configuration config;
    public static File configDirectory;

    public static final String CONFIGPREFIX = Reference.MODID + ".config.";

    public static boolean useDefaults = false;
    public static boolean initialLoad = true;

    // config settings
    // ones ending with "Obj" are for the config object for separating client config while connected to server
    // @formatter:off

    public static boolean charcoalOnly;
        public static boolean charcoalOnlyObj;
    public static boolean soulSoilOnly;
        public static boolean soulSoilOnlyObj;

    public static boolean renderItem3D;

    public static boolean enableExtraCampfires;
        public static boolean enableExtraCampfiresObj;

    public static EnumCampfireType regenCampfires;
    public static int[] regularRegen;
    public static int[] soulRegen;

    public static EnumCampfireType autoRecipe;
        public static EnumCampfireType autoRecipeObj;
    public static String[] autoBlacklistStrings;
    // Item and Block use identity equality, so reference maps keep lookup semantics without hashCode() calls.
    public static Reference2ObjectOpenHashMap<Item, IntSet> autoBlacklistStacks = new Reference2ObjectOpenHashMap<Item, IntSet>();
    public static ObjectOpenHashSet<String> autoBlacklistOres = new ObjectOpenHashSet<String>();

    public static String[] regularRecipeList;
    public static String[] soulRecipeList;
    public static String recipeListInheritance;
    public static int[] defaultCookingTimes;
        public static int[] defaultCookingTimesObj;

    public static EnumCampfireType spawnpointable;
        public static EnumCampfireType spawnpointableObj;
    public static boolean spawnpointableAltTrigger;
        public static boolean spawnpointableAltTriggerObj;
    public static EnumCampfireType burnOutOnRespawn;
        public static EnumCampfireType burnOutOnRespawnObj;

    public static EnumCampfireType automation;

    public static EnumCampfireType startUnlit;
        public static EnumCampfireType startUnlitObj;
    public static EnumCampfireType rememberState;
        public static EnumCampfireType rememberStateObj;
    public static EnumCampfireType silkNeeded;
        public static EnumCampfireType silkNeededObj;

    public static EnumCampfireType putOutByRain;
        public static EnumCampfireType putOutByRainObj;
    public static EnumCampfireType worksUnderwater;
        public static EnumCampfireType worksUnderwaterObj;

    public static EnumCampfireType damaging;

    public static double[] visCosts;
        public static double[] visCostsObj;

    public static int[] burnOutTimer;
    public static String[] burnOutRules;
    public static EnumCampfireType signalFiresBurnOut;
        public static EnumCampfireType signalFiresBurnOutObj;
    public static double[] burnToNothingChances;
    public static EnumCampfireType burnOutAsItem;
        public static EnumCampfireType burnOutAsItemObj;

    public static String[] signalFireStrings;
    public static Reference2ObjectLinkedOpenHashMap<Block, IntSet> signalFireBlocks = new Reference2ObjectLinkedOpenHashMap<Block, IntSet>();
    public static ObjectLinkedOpenHashSet<String> signalFireOres = new ObjectLinkedOpenHashSet<String>();

    public static String[] campfireDropsStrings;
    public static ItemStack[] campfireDropsStacks = new ItemStack[4];

    public static EnumCampfireType colourfulSmoke;
        public static EnumCampfireType colourfulSmokeObj;

    public static String[] dispenserBlacklistStrings;
    public static ReferenceOpenHashSet<Item> dispenserBlacklistItems = new ReferenceOpenHashSet<Item>();

    public static String[] regularExtinguishersList;
    public static String[] soulExtinguishersList;
    public static String extinguishersListInheritance;
    public static String[] regularIgnitorsList;
    public static String[] soulIgnitorsList;
    public static String ignitorsListInheritance;

    public static boolean printCustomRecipes;
    public static boolean suppressInputErrors;

    // @formatter:on

    static
    {
        getConfigDefaults();
    }

    public static ObjectOpenHashSet<String> possiblyInvalidOres = new ObjectOpenHashSet<String>();

    // doing config things!

    /**
     * makes config file
     */
    public static void prepareConfig()
    {
        config = com.voidsrift.riftflux.ModConfig.config;
        configDirectory = config.getConfigFile().getParentFile();
    }

    /**
     * Handles loading/saving config settings. <br>
     * Flags: <br>
     * 1 - Loads Configuration object from file. <br>
     * 2 - Gets settings from Configuration object. <br>
     * 4 - Applies settings. <br>
     * 8 - Saves Configuration object to file. <br>
     * Flags can be added together.
     * 
     * @param flag
     * @param stopPrinting
     *            - if true, info won't be printed to console, regardless of {@link #printCustomRecipes}
     * @param stopErrors
     *            - if true, errors won't be printed to console, regardless of {@link #suppressInputErrors}
     */
    public static void doConfig(int flag, boolean stopPrinting, boolean stopErrors)
    {
        if ((flag & 1) != 0 && !useDefaults)
            config.load();

        if ((flag & 2) != 0)
            getConfig();

        if ((flag & 4) != 0)
        {
            boolean tempPrint = printCustomRecipes;
            boolean tempSuppress = suppressInputErrors;

            printCustomRecipes = tempPrint && !stopPrinting;
            suppressInputErrors = tempSuppress || stopErrors;

            setConfig();

            printCustomRecipes = tempPrint;
            suppressInputErrors = tempSuppress;
        }

        if ((flag & 8) != 0 && !useDefaults)
            config.save();
    }

    /**
     * grabs settings from Configuration object
     */
    private static void getConfig()
    {
        if (useDefaults)
        {
            getConfigDefaults();
            return;
        }

        config.setCategoryPropertyOrder(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.configOrder);

        renderItem3D = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.renderItem3D, true,
                StringParsers.translateTooltip("render_3d")).setLanguageKey(CONFIGPREFIX + "render_3d").getBoolean();

        enableExtraCampfiresObj = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.enableExtraCampfires, true,
                StringParsers.translateTooltip("show_extra_campfires")).setLanguageKey(CONFIGPREFIX + "show_extra_campfires").setRequiresMcRestart(true)
                .getBoolean();

        charcoalOnlyObj = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.charcoalOnly, false,
                StringParsers.translateTooltip("charcoal")).setLanguageKey(CONFIGPREFIX + "charcoal").getBoolean();

        soulSoilOnlyObj = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.soulSoilOnly, false,
                StringParsers.translateTooltip("soul_soil")).setLanguageKey(CONFIGPREFIX + "soul_soil").getBoolean();

        regenCampfires = enumFromConfig(ConfigReference.regenCampfires, ConfigReference.BOTH, "regen");

        regularRegen = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.regularRegen, ConfigReference.defaultRegRegen,
                StringParsers.translateTooltip("regen_settings.reg"), 0, 10000, true, 4).setLanguageKey(CONFIGPREFIX + "regen_settings.reg").getIntList();

        soulRegen = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.soulRegen, ConfigReference.defaultSoulRegen,
                StringParsers.translateTooltip("regen_settings.soul"), 0, 10000, true, 4).setLanguageKey(CONFIGPREFIX + "regen_settings.soul").getIntList();

        autoRecipeObj = enumFromConfig(ConfigReference.autoRecipe, ConfigReference.BOTH, "auto");

        autoBlacklistStrings = listFromConfig(ConfigReference.autoBlacklistStrings, ConfigReference.empty,
                StringParsers.itemMetaOrePat, "auto_blacklist");

        regularRecipeList = listFromConfig(ConfigReference.regularRecipeList, ConfigReference.defaultRecipeList,
                StringParsers.recipePat, "recipes.reg");

        soulRecipeList = listFromConfig(ConfigReference.soulRecipeList, ConfigReference.empty,
                StringParsers.recipePat, "recipes.soul");

        recipeListInheritance = inheritanceFromConfig(ConfigReference.recipeListInheritance, "recipes_inheritance");

        defaultCookingTimesObj = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.defaultCookingTimes, ConfigReference.defaultDefaultCookingTimes,
                StringParsers.translateTooltip("default_cooking_times"), 1, Integer.MAX_VALUE, true, 2).setLanguageKey(CONFIGPREFIX + "default_cooking_times")
                .getIntList();

        spawnpointableObj = enumFromConfig(ConfigReference.spawnpointable, ConfigReference.BOTH, "spawnpointable");

        spawnpointableAltTriggerObj = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.spawnpointableAltTriggerObj, true,
                StringParsers.translateTooltip("spawnpointable_alt_trigger")).setLanguageKey(CONFIGPREFIX + "spawnpointable_alt_trigger").getBoolean();

        burnOutOnRespawnObj = enumFromConfig(ConfigReference.burnOutOnRespawn, ConfigReference.BOTH, "burn_out_on_respawn");

        automation = enumFromConfig(ConfigReference.automation, ConfigReference.NEITHER, "automation");

        startUnlitObj = enumFromConfig(ConfigReference.startUnlit, ConfigReference.NEITHER, "default_unlit");

        rememberStateObj = enumFromConfig(ConfigReference.rememberState, ConfigReference.NEITHER, "remember_state");

        silkNeededObj = enumFromConfig(ConfigReference.silkNeeded, ConfigReference.BOTH, "silk");

        putOutByRainObj = enumFromConfig(ConfigReference.putOutByRain, ConfigReference.NEITHER, "rained_out");

        worksUnderwaterObj = enumFromConfig(ConfigReference.worksUnderwater, ConfigReference.BOTH, "works_underwater");

        damaging = enumFromConfig(ConfigReference.damaging, ConfigReference.NEITHER, "damaging");

        visCostsObj = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.visCostsObj, ConfigReference.defaultVisCosts,
                StringParsers.translateTooltip("vis_costs"), 0.0, Double.MAX_VALUE, true, 4).setLanguageKey(CONFIGPREFIX + "vis_costs").getDoubleList();

        burnOutTimer = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.burnOutTimer, ConfigReference.defaultBurnOuts,
                StringParsers.translateTooltip("burn_out_timer"), -1, Integer.MAX_VALUE, true, 2).setLanguageKey(CONFIGPREFIX + "burn_out_timer").getIntList();

        burnOutRules = listFromConfig(ConfigReference.burnOutRules, ConfigReference.empty,
                StringParsers.burnOutRulesPat, "burn_out_rules");

        signalFiresBurnOutObj = enumFromConfig(ConfigReference.signalFiresBurnOut, ConfigReference.NEITHER, "signals_burn_out");

        burnToNothingChances = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.burnToNothingChances, ConfigReference.defaultBurnToNothingChances,
                StringParsers.translateTooltip("burn_to_nothing"), 0.0, 1.0, true, 2).setLanguageKey(CONFIGPREFIX + "burn_to_nothing").getDoubleList();

        burnOutAsItemObj = enumFromConfig(ConfigReference.burnOutAsItem, ConfigReference.NEITHER, "burn_out_as_item");

        signalFireStrings = listFromConfig(ConfigReference.signalFireStrings, ConfigReference.defaultSignalFireBlocks,
                StringParsers.itemMetaOrePat, "signal_fire_blocks");

        campfireDropsStrings = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.campfireDropsStrings, ConfigReference.defaultCampfireDrops,
                StringParsers.translateTooltip("campfire_drops"), true, 2, StringParsers.itemMetaAnySimpleDataSizeOREmptyPat)
                .setLanguageKey(CONFIGPREFIX + "campfire_drops").getStringList();

        colourfulSmokeObj = enumFromConfig(ConfigReference.colourfulSmoke, ConfigReference.BOTH, "colourful_smoke");

        dispenserBlacklistStrings = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.dispenserBlacklistStrings, ConfigReference.empty,
                StringParsers.translateTooltip("dispenser_blacklist"), StringParsers.itemPat).setLanguageKey(CONFIGPREFIX + "dispenser_blacklist")
                .setRequiresMcRestart(true).getStringList();

        // due to recipe updates, the old default extinguisher "right/minecraft:water_bucket/stackable>minecraft:bucket" is no longer necessary.
        // also, it would end up giving the player back 2 buckets with the new system. so we remove it here.
        Property regularExtinguishersListProperty = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY,
                ConfigReference.regularExtinguishersList, ConfigReference.defaultExtinguishersList,
                StringParsers.translateTooltip("state_changers.extinguisher.reg"),
                StringParsers.stateChangePat).setLanguageKey(CONFIGPREFIX + "state_changers.extinguisher.reg");

        regularExtinguishersList = ArrayUtils.removeElement(regularExtinguishersListProperty.getStringList(),
                "right/minecraft:water_bucket/stackable>minecraft:bucket");

        regularExtinguishersListProperty.setValues(regularExtinguishersList);
        //

        soulExtinguishersList = listFromConfig(ConfigReference.soulExtinguishersList, ConfigReference.empty,
                StringParsers.stateChangePat, "state_changers.extinguisher.soul");

        extinguishersListInheritance = inheritanceFromConfig(ConfigReference.extinguishersListInheritance, "extinguishers_inheritance");

        regularIgnitorsList = listFromConfig(ConfigReference.regularIgnitorsList, ConfigReference.defaultIgnitorsList,
                StringParsers.stateChangePat, "state_changers.ignitor.reg");

        soulIgnitorsList = listFromConfig(ConfigReference.soulIgnitorsList, ConfigReference.empty,
                StringParsers.stateChangePat, "state_changers.ignitor.soul");

        ignitorsListInheritance = inheritanceFromConfig(ConfigReference.ignitorsListInheritance, "ignitors_inheritance");

        printCustomRecipes = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.printCustomRecipes, false,
                StringParsers.translateTooltip("print_recipes")).setLanguageKey(CONFIGPREFIX + "print_recipes").getBoolean();

        suppressInputErrors = config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, ConfigReference.suppressInputErrors, false,
                StringParsers.translateTooltip("suppress_errors")).setLanguageKey(CONFIGPREFIX + "suppress_errors").getBoolean();

        // some values have to be applied immediately on initial load instead of waiting for setConfig().
        if (initialLoad)
        {
            charcoalOnly = charcoalOnlyObj;
            soulSoilOnly = soulSoilOnlyObj;
            startUnlit = startUnlitObj;

            enableExtraCampfires = enableExtraCampfiresObj; // this is ONLY applied here.
        }
    }

    private static EnumCampfireType enumFromConfig(String key, String defaultValue, String translationKey)
    {
        return Optional.ofNullable(EnumCampfireType.FROM_NAME.get(config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, key, defaultValue,
                StringParsers.translateTooltip(translationKey), ConfigReference.enumSettings).setLanguageKey(CONFIGPREFIX + translationKey).getString()))
                .orElse(EnumCampfireType.FROM_NAME.get(defaultValue));
    }

    private static String inheritanceFromConfig(String key, String translationKey)
    {
        return config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, key, ConfigReference.SOUL_GETS_REG, StringParsers.translateTooltip(translationKey),
                ConfigReference.inheritanceSettings).setLanguageKey(CONFIGPREFIX + translationKey).getString();
    }

    private static String[] listFromConfig(String key, String[] defaultList, Pattern pat, String translationKey)
    {
        return config.get(com.voidsrift.riftflux.campfire.CampfiresConfig.CATEGORY, key, defaultList, StringParsers.translateTooltip(translationKey), pat)
                .setLanguageKey(CONFIGPREFIX + translationKey).getStringList();
    }

    /**
     * sets up recipe lists, etc from config settings
     */
    private static void setConfig()
    {
        ConfigReference.logInfo("setting_config");

        // regularRegen & soulRegen
        regularRegen[0] = MathHelper.clamp_int(regularRegen[0], 0, 31);
        regularRegen[2] = MathHelper.clamp_int(regularRegen[2], 0, 50);

        soulRegen[0] = MathHelper.clamp_int(soulRegen[0], 0, 31);
        soulRegen[2] = MathHelper.clamp_int(soulRegen[2], 0, 50);

        // spawnpointableObj & spawnpointableAltTriggerObj & burnOutOnRespawnObj
        spawnpointable = spawnpointableObj;
        spawnpointableAltTrigger = spawnpointableAltTriggerObj;
        burnOutOnRespawn = burnOutOnRespawnObj;

        // charcoalOnlyObj & soulSoilOnlyObj & startUnlitObj
        boolean resetCoal = charcoalOnly != charcoalOnlyObj;
        boolean resetSoulSand = soulSoilOnly != soulSoilOnlyObj;
        EnumCampfireType startUnlitDiff = startUnlit.xor(startUnlitObj);
        charcoalOnly = charcoalOnlyObj;
        soulSoilOnly = soulSoilOnlyObj;
        startUnlit = startUnlitObj;

        // only need to reset recipes when config is being reloaded after initial load.
        if (!initialLoad)
        {
            // and only reset if the recipe-changing configs changed - otherwise reloading the config would re-add a recipe that might have been removed using crafttweaker.
            if (startUnlitDiff.acceptsRegular())
            {
                CampfireBackportRecipes.charcoalRecipe.reset();
                CampfireBackportRecipes.coalRecipe.reset();
            }
            else if (resetCoal)
                CampfireBackportRecipes.coalRecipe.reset();

            if (startUnlitDiff.acceptsSoul())
            {
                CampfireBackportRecipes.soulSoilRecipe.reset();
                CampfireBackportRecipes.soulSandRecipe.reset();
                CampfireBackportRecipes.foxfireRecipe.reset();
                CampfireBackportRecipes.shadowRecipe.reset();
            }
            else if (resetSoulSand)
                CampfireBackportRecipes.soulSandRecipe.reset();
        }

        // rememberStateObj & silkNeededObj
        rememberState = rememberStateObj;
        silkNeeded = silkNeededObj;

        // putOutByRainObj & worksUnderwaterObj
        putOutByRain = putOutByRainObj;
        worksUnderwater = worksUnderwaterObj;

        // visCostsObj
        visCosts = Arrays.copyOf(visCostsObj, visCostsObj.length);

        // defaultCookingTimesObj & regularRecipeList & soulRecipeList & recipeListInheritance
        defaultCookingTimes = Arrays.copyOf(defaultCookingTimesObj, defaultCookingTimesObj.length);
        CampfireRecipe.clearRecipeLists();

        if (regularRecipeList.length != 0 || soulRecipeList.length != 0)
            ConfigReference.logInfo("parsing_recipes");

        possiblyInvalidOres.clear();

        boolean inheritanceBool = recipeListInheritance.equals(ConfigReference.SOUL_GETS_REG);
        for (String recipe : regularRecipeList)
            CampfireRecipe.addToRecipeLists(recipe, inheritanceBool ? EnumCampfireType.BOTH : EnumCampfireType.REG_ONLY);

        clearInvalidOresNoCT();

        inheritanceBool = recipeListInheritance.equals(ConfigReference.REG_GETS_SOUL);
        for (String recipe : soulRecipeList)
            CampfireRecipe.addToRecipeLists(recipe, inheritanceBool ? EnumCampfireType.BOTH : EnumCampfireType.SOUL_ONLY);

        clearInvalidOresNoCT();

        // add crafttweaker recipes before auto recipes, so that auto recipe can check crafttweaker eclipsing
        for (CampfireRecipe crecipe : CampfireRecipe.getCraftTweakerList())
            CampfireRecipe.addToRecipeLists(crecipe);

        // autoRecipeObj & autoBlacklistStrings
        autoRecipe = autoRecipeObj;
        CampfireRecipe.getFurnaceList().clear();

        if (autoRecipe != EnumCampfireType.NEITHER)
        {
            if (autoBlacklistStrings.length != 0)
                ConfigReference.logInfo("parsing_auto_blacklist");

            autoBlacklistStacks.clear();
            autoBlacklistOres.clear();
            for (String input : autoBlacklistStrings)
            {
                try
                {
                    Object[] output = StringParsers.parseItemOrOreOrToolOrClass(input, 1, new NBTTagCompound(), true);
                    if (output[0] instanceof String && ((String) output[0]).startsWith("ore:"))
                        autoBlacklistOres.add(((String) output[0]).substring(4));
                    else if (output[0] instanceof Item)
                    {
                        if (!autoBlacklistStacks.containsKey((Item) output[0]))
                            autoBlacklistStacks.put((Item) output[0], new IntOpenHashSet());

                        IntSet metas = autoBlacklistStacks.get((Item) output[0]);

                        if (!metas.contains(OreDictionary.WILDCARD_VALUE))
                        {
                            if (((Integer) output[2]) == OreDictionary.WILDCARD_VALUE)
                                metas.clear();
                            metas.add(((Integer) output[2]).intValue());
                        }
                    }
                    else
                        throw new Exception();
                }
                catch (Exception excep)
                {
                    ConfigReference.logError("invalid_auto_blacklist", input);
                }
            }

            clearInvalidOresNoCT();

            addFurnaceRecipes();
        }

        CampfireRecipe.sortRecipeLists();

        // dispenserBlacklistStrings
        if (dispenserBlacklistStrings.length != 0)
            ConfigReference.logInfo("parsing_dispenser_blacklist");

        dispenserBlacklistItems.clear();
        for (String input : dispenserBlacklistStrings)
        {
            try
            {
                Item item = (Item) StringParsers.parseItemAndMaybeMeta(input, 1, new NBTTagCompound(), true)[0];
                if (item == null)
                    throw new Exception();
                dispenserBlacklistItems.add(item);
            }
            catch (Exception excep)
            {
                ConfigReference.logError("invalid_dispenser_blacklist", input);
            }
        }

        // regularExtinguishers & soulExtinguishers & extinguishersInheritance & regularIgnitors & soulIgnitors & ignitorsInheritance
        CampfireStateChanger.clearStateChangerLists();

        if (regularExtinguishersList.length != 0 || regularIgnitorsList.length != 0 || soulExtinguishersList.length != 0 || soulIgnitorsList.length != 0)
            ConfigReference.logInfo("parsing_state_changers");

        inheritanceBool = extinguishersListInheritance.equals(ConfigReference.SOUL_GETS_REG);
        for (String recipe : regularExtinguishersList)
            CampfireStateChanger.addToStateChangerLists(recipe, inheritanceBool ? EnumCampfireType.BOTH : EnumCampfireType.REG_ONLY, true);

        clearInvalidOresNoCT();

        inheritanceBool = extinguishersListInheritance.equals(ConfigReference.REG_GETS_SOUL);
        for (String recipe : soulExtinguishersList)
            CampfireStateChanger.addToStateChangerLists(recipe, inheritanceBool ? EnumCampfireType.BOTH : EnumCampfireType.SOUL_ONLY, true);

        clearInvalidOresNoCT();

        inheritanceBool = ignitorsListInheritance.equals(ConfigReference.SOUL_GETS_REG);
        for (String recipe : regularIgnitorsList)
            CampfireStateChanger.addToStateChangerLists(recipe, inheritanceBool ? EnumCampfireType.BOTH : EnumCampfireType.REG_ONLY, false);

        clearInvalidOresNoCT();

        inheritanceBool = ignitorsListInheritance.equals(ConfigReference.REG_GETS_SOUL);
        for (String recipe : soulIgnitorsList)
            CampfireStateChanger.addToStateChangerLists(recipe, inheritanceBool ? EnumCampfireType.BOTH : EnumCampfireType.SOUL_ONLY, false);

        clearInvalidOresNoCT();

        for (CampfireStateChanger cstate : CampfireStateChanger.getCraftTweakerList())
            CampfireStateChanger.addToStateChangerLists(cstate);

        CampfireStateChanger.sortStateChangerLists();

        // signalFireStrings
        signalFireBlocks.clear();
        signalFireOres.clear();

        if (signalFireStrings.length != 0)
            ConfigReference.logInfo("parsing_signal_blocks");

        for (String input : signalFireStrings)
        {
            try
            {
                Object[] output = StringParsers.parseBlockOrOre(input, true);
                if (output[0] instanceof String && ((String) output[0]).startsWith("ore:"))
                    signalFireOres.add(((String) output[0]).substring(4));
                else if (output[0] instanceof Block)
                {
                    Block block = (Block) output[0];
                    if (!signalFireBlocks.containsKey(block))
                        signalFireBlocks.put(block, new IntOpenHashSet());

                    IntSet metas = signalFireBlocks.get(block);

                    if (!metas.contains(OreDictionary.WILDCARD_VALUE))
                    {
                        int meta = (Integer) output[2];
                        if (meta == OreDictionary.WILDCARD_VALUE)
                            metas.clear();
                        else if (meta < 0 || meta > 15)
                        {
                            ConfigReference.logError("invalid_block_meta", meta);
                            throw new Exception();
                        }
                        metas.add(meta);
                    }
                }
                else
                    throw new Exception();
            }
            catch (Exception excep)
            {
                ConfigReference.logError("invalid_signal_fire_block", input);
            }
        }

        clearInvalidOresNoCT();

        // burnOutTimer & burnOutRules
        BurnOutRule.setDefaultBurnOutRules(burnOutTimer[0], burnOutTimer[1]);

        if (burnOutRules.length != 0)
            ConfigReference.logInfo("parsing_burn_out_rules");

        BurnOutRule.clearRules();
        for (String input : burnOutRules)
            BurnOutRule.addToRules(input);

        for (BurnOutRule brule : BurnOutRule.getCraftTweakerRules())
            BurnOutRule.addToRules(brule);

        // signalFiresBurnOutObj & burnOutAsItemObj
        signalFiresBurnOut = signalFiresBurnOutObj;
        burnOutAsItem = burnOutAsItemObj;

        // colourfulSmokeObj
        colourfulSmoke = colourfulSmokeObj;

        // campfireDropsStrings
        setCampfireDrops();

        ConfigReference.logInfo("done");

        // printCustomRecipes
        if (printCustomRecipes)
        {
            if (!CampfireRecipe.getMasterList().isEmpty())
            {
                ConfigReference.logInfo("print_recipes");
                for (CampfireRecipe crecipe : CampfireRecipe.getMasterList())
                    CommonProxy.modlog.info(crecipe);
                CommonProxy.modlog.info("---");
            }

            if (!CampfireStateChanger.getMasterList().isEmpty())
            {
                ConfigReference.logInfo("print_state_changers");
                for (CampfireStateChanger cstate : CampfireStateChanger.getMasterList())
                    CommonProxy.modlog.info(cstate);
                CommonProxy.modlog.info("---");
            }

            if (!BurnOutRule.getRules().isEmpty())
            {
                ConfigReference.logInfo("print_burn_out_rules");
                for (BurnOutRule brule : BurnOutRule.getRules())
                    CommonProxy.modlog.info(brule);
                CommonProxy.modlog.info("---");
            }
        }

        initialLoad = false;
    }

    /**
     * Discovers furnace recipes that result in an ItemFood, and adds them to the campfire types that were specified by autoRecipe. <br>
     * It's also accessed from {@link com.voidsrift.riftflux.campfire.common.compat.crafttweaker.CampfireBackportCraftTweaking.PostReloadEventHandler}. <br>
     * CraftTweaker can change furnace recipes and auto blacklist ores, so it's gotta be re-parsed.
     */
    public static void addFurnaceRecipes()
    {
        ConfigReference.logInfo("discovering_autos");

        Iterator inputsit = FurnaceRecipes.smelting().getSmeltingList().keySet().iterator();
        Iterator resultsit = FurnaceRecipes.smelting().getSmeltingList().values().iterator();

        iteratorLoop: while (resultsit.hasNext())
        {
            ItemStack inputstack = (ItemStack) inputsit.next();
            ItemStack resultstack = (ItemStack) resultsit.next();

            if (inputstack == null || resultstack == null)
                continue iteratorLoop;

            if (CampfireBackportCompat.allowAutoRecipe(inputstack, resultstack))
            {
                if (!autoBlacklistStacks.isEmpty())
                {
                    IntSet metas = autoBlacklistStacks.get(inputstack.getItem());
                    if (metas != null && (inputstack.getItemDamage() == OreDictionary.WILDCARD_VALUE || metas.contains(OreDictionary.WILDCARD_VALUE)
                            || metas.contains(inputstack.getItemDamage())))
                        continue iteratorLoop;
                }

                if (!autoBlacklistOres.isEmpty())
                {
                    ItemStack oreStack = inputstack.getItemDamage() == OreDictionary.WILDCARD_VALUE ? new ItemStack(inputstack.getItem(), 1, 0) : inputstack;
                    for (int id : OreDictionary.getOreIDs(oreStack))
                    {
                        if (autoBlacklistOres.contains(OreDictionary.getOreName(id)))
                            continue iteratorLoop;
                    }
                }

                CampfireRecipe.addAutoDiscoveryRecipe(inputstack, resultstack, autoRecipe);
            }
        }
    }

    /**
     * Sets campfire drops to default and then parses config drops. <br>
     * It's also accessed from {@link com.voidsrift.riftflux.campfire.common.compat.crafttweaker.CampfireBackportCraftTweaking.PostReloadEventHandler}. <br>
     * CraftTweaker can change ores and the default soul drop cares about ores, so it's gotta be re-parsed.
     */
    public static void setCampfireDrops()
    {
        // campfireDropsStrings
        campfireDropsStacks[0] = ConfigReference.getDefaultRegDrop();
        campfireDropsStacks[1] = ConfigReference.getDefaultSoulDrop(); // cares about ores!
        // not yet controlled by campfireDropsStrings. if you want to edit the drop, subscribe to BlockEvent.HarvestDropsEvent.
        campfireDropsStacks[2] = ConfigReference.getDefaultFoxfireDrop();
        campfireDropsStacks[3] = ConfigReference.getDefaultShadowDrop();

        ConfigReference.logInfo("parsing_drops");

        for (int i = 0; i < campfireDropsStrings.length; ++i)
        {
            try
            {
                if (!campfireDropsStrings[i].isEmpty())
                {
                    Object[] output = StringParsers.parseItemOrOreOrToolOrClassWithNBTOrDataWithSize(campfireDropsStrings[i], false);
                    if (output[0] == null)
                        throw new Exception();

                    ItemStack drop = new ItemStack((Item) output[0], (Integer) output[1], (Integer) output[2]);
                    if (output[3] != null && !((NBTTagCompound) output[3]).hasNoTags())
                    {
                        ((NBTTagCompound) output[3]).removeTag(StringParsers.KEY_GCIDataType);
                        drop.setTagCompound((NBTTagCompound) output[3]);
                    }

                    campfireDropsStacks[i] = drop;
                }
            }
            catch (Exception excep)
            {
                ConfigReference.logError("invalid_drops", campfireDropsStrings[i]);
            }
        }
    }

    /**
     * Does {@link #checkInvalidOres()} and then clears it, but only if CraftTweaker isn't loaded.
     */
    public static void clearInvalidOresNoCT()
    {
        if (!CampfireBackportCompat.isMineTweaker3Loaded)
        {
            checkInvalidOres();
            possiblyInvalidOres.clear();
        }
    }

    /**
     * Goes through {@link #possiblyInvalidOres} and logs any truly invalid ones.
     */
    public static void checkInvalidOres()
    {
        for (String ore : possiblyInvalidOres)
        {
            if (!OreDictionary.doesOreNameExist(ore))
                ConfigReference.logError("unknown_ore", ore);
            else if (OreDictionary.getOres(ore, false).isEmpty())
                ConfigReference.logError("empty_ore", ore);
        }
    }

    /**
     * sets settings to the default
     */
    private static void getConfigDefaults()
    {
        renderItem3D = true;

        charcoalOnlyObj = false;
        soulSoilOnlyObj = false;

        enableExtraCampfiresObj = true;

        regenCampfires = EnumCampfireType.BOTH;
        regularRegen = ConfigReference.defaultRegRegen;
        soulRegen = ConfigReference.defaultSoulRegen;

        autoRecipeObj = EnumCampfireType.BOTH;
        autoBlacklistStrings = ConfigReference.empty;

        regularRecipeList = ConfigReference.defaultRecipeList;
        soulRecipeList = ConfigReference.empty;
        recipeListInheritance = ConfigReference.SOUL_GETS_REG;
        defaultCookingTimesObj = ConfigReference.defaultDefaultCookingTimes;

        spawnpointableObj = EnumCampfireType.BOTH;
        spawnpointableAltTriggerObj = true;
        burnOutOnRespawnObj = EnumCampfireType.BOTH;

        automation = EnumCampfireType.NEITHER;

        startUnlitObj = EnumCampfireType.NEITHER;
        rememberStateObj = EnumCampfireType.NEITHER;
        silkNeededObj = EnumCampfireType.BOTH;

        putOutByRainObj = EnumCampfireType.NEITHER;
        worksUnderwaterObj = EnumCampfireType.BOTH;

        damaging = EnumCampfireType.NEITHER;

        visCostsObj = ConfigReference.defaultVisCosts;

        burnOutTimer = ConfigReference.defaultBurnOuts;
        burnOutRules = ConfigReference.empty;
        signalFiresBurnOutObj = EnumCampfireType.NEITHER;
        burnToNothingChances = ConfigReference.defaultBurnToNothingChances;
        burnOutAsItemObj = EnumCampfireType.NEITHER;

        signalFireStrings = ConfigReference.defaultSignalFireBlocks;

        campfireDropsStrings = ConfigReference.defaultCampfireDrops;

        colourfulSmokeObj = EnumCampfireType.BOTH;

        dispenserBlacklistStrings = ConfigReference.empty;

        regularExtinguishersList = ConfigReference.defaultExtinguishersList;
        soulExtinguishersList = ConfigReference.empty;
        extinguishersListInheritance = ConfigReference.SOUL_GETS_REG;
        regularIgnitorsList = ConfigReference.defaultIgnitorsList;
        soulIgnitorsList = ConfigReference.empty;
        ignitorsListInheritance = ConfigReference.SOUL_GETS_REG;

        printCustomRecipes = false;
        suppressInputErrors = false;
    }

}
