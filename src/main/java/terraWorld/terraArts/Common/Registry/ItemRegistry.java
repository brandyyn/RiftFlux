package terraWorld.terraArts.Common.Registry;

import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.Hashtable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.API.CombineryRecipe;
import terraWorld.terraArts.API.TAApi;
import terraWorld.terraArts.Common.Item.*;

public final class ItemRegistry {
    public static final Item[] art = new Item[128];
    public static final Hashtable<String, Item> arts = new Hashtable<String, Item>();
    public static Item key;
    public static int artIndex;

    private ItemRegistry() {
    }

    public static void register() {
        if (key != null) return;
        key = new ItemKey().setUnlocalizedName("ta.key");
        GameRegistry.registerItem(key, "ta.key");
        registerArtifact(new ItemArtifact_BandOfRegen(), "regenBand", "band_of_regeneration", 0);
        registerArtifact(new ItemArtifact_Aglet(), "aglet", "aglet", 0);
        registerArtifact(new ItemArtifact_IseSkates(), "iceSkates", "ice_skates", 0);
        registerArtifact(new ItemArtifact_LuckyHorseshoe(), "luckyHorseshoe", "lucky_horseshoe", 2);
        registerArtifact(new ItemArtifact_Ankh(), "ankh", "ankh", 4);
        registerArtifact(new ItemArtifact_ShinyRedBaloon(), "baloonRed", "shiny_red_baloon", 1);
        registerArtifact(new ItemArtifact_CobaltShield(), "cobaltShield", "cobalt_shield", 2);
        registerArtifact(new ItemArtifact_CloudInABottle(), "cloudInABottle", "cloud_in_a_bottle", 3);
        registerArtifact(new ItemArtifact_BlizzardInABottle(), "blizzardInABottle", "blizzard_in_a_bottle", 3);
        registerArtifact(new ItemArtifact_SandstormInABottle(), "sandstormInABottle", "sandstorm_in_a_bottle", 3);
        registerArtifact(new ItemArtifact_CloudInABaloon(), "cloudInABaloon", "cloud_in_a_baloon", 4);
        registerArtifact(new ItemArtifact_BlizzardInABaloon(), "blizzardInABaloon", "blizzard_in_a_baloon", 4);
        registerArtifact(new ItemArtifact_SandstormInABaloon(), "sandstormInABaloon", "sandstorm_in_a_baloon", 4);
        registerArtifact(new ItemArtifact_RocketBoots(), "rocketBoots", "rocket_boots", 3);
        registerArtifact(new ItemArtifact_HermesBoots(), "hermesBoots", "hermets_boots", 1);
        registerArtifact(new ItemArtifact_FluffyBoots(), "fluffyBoots", "fluffy_boots", 4);
        registerArtifact(new ItemArtifact_Wings(), "wings", "wings_angel", 4);
        registerArtifact(new ItemArtifact_StarCloak(), "starCloak", "star_cloak", 2);
        registerArtifact(new ItemArtifact_TitansGlove(), "titansGlove", "titans_glove", 2);
        registerArtifact(new ItemArtifact_BracerOfWind(), "windBracer", "bracer_of_the_wind", 1);
        registerArtifact(new ItemArtifact_GoldenCross(), "goldenCross", "golden_cross", 2);
        registerArtifact(new ItemArtifact_StarVeil(), "starVeil", "star_veil", 4);
        registerArtifact(new ItemArtifact_WaterWalkers(), "waterWalkers", "water_walkers", 2);
        registerArtifact(new ItemArtifact_LavaWalkers(), "lavaWalkers", "lava_walkers", 3);
        registerArtifact(new ItemArtifact_ObsidianSkull(), "obsidianSkull", "obsidian_skull", 0);
        registerArtifact(new ItemArtifact_ObsidianHorseshoe(), "obsidianHorseshoe", "obsidian_horseshoe", 3);
        registerArtifact(new ItemArtifact_ObsidianShield(), "obsidianShield", "obsidian_shield", 3);
        registerArtifact(new ItemArtifact_AnkhShield(), "ankhShield", "ankh_shield", 4);
        registerArtifact(new ItemArtifact_Flippers(), "flippers", "swimmers", 1);
        registerArtifact(new ItemArtifact_DivingGear(), "divingGear", "diving_gear", 1);
        registerArtifact(new ItemArtifact_JellyfishNeclase(), "jellyfishsNeclase", "jellyfishs_neclase", 2);
        registerArtifact(new ItemArtifact_JellyfishDivingGear(), "jellyfishsDG", "jellyfish_diving_gear", 3);
        registerArtifact(new ItemArtifact_ArcticDivingGear(), "ADG", "arctic_diving_gear", 4);
        registerArtifact(new ItemArtifact_LavaAmulet(), "lavaAmulet", "lava_amulet", 3);
        registerArtifact(new ItemArtifact_GolemsEye(), "golemsEye", "golems_eye", 3);
        registerArtifact(new ItemArtifact_SunStone(), "sunStone", "sun_stone", 3);
        registerArtifact(new ItemArtifact_MoonStone(), "moonStone", "moon_stone", 3);
        registerArtifact(new ItemArtifact_CelestialStone(), "celestialStone", "celestial_stone", 4);
        registerArtifact(new ItemArtifact_PaladinsShield(), "paladinsShield", "paladins_shield", 4);
        registerArtifact(new ItemArtifact_MagmaStone(), "magmaStone", "magma_stone", 2);
        registerArtifact(new ItemArtifact_LuckyEmerald(), "luckyEmerald", "lucky_emerald", 3);

        addCombineryRecipe("sandstormInABottle", "baloonRed", "sandstormInABaloon", 15);
        addCombineryRecipe("blizzardInABottle", "baloonRed", "blizzardInABaloon", 15);
        addCombineryRecipe("cloudInABottle", "baloonRed", "cloudInABaloon", 15);
        addCombineryRecipe("obsidianSkull", "luckyHorseshoe", "obsidianHorseshoe", 8);
        addCombineryRecipe("starCloak", "goldenCross", "starVeil", 23);
        addCombineryRecipe("divingGear", "jellyfishsNeclase", "jellyfishsDG", 12);
        addCombineryRecipe("fluffyBoots", "jellyfishsDG", "ADG", 30);
        addCombineryRecipe("iceSkates", "rocketBoots", "fluffyBoots", 18);
        addCombineryRecipe("ankh", "obsidianShield", "ankhShield", 30);
        addCombineryRecipe("obsidianSkull", "cobaltShield", "obsidianShield", 12);
        addCombineryRecipe("sunStone", "moonStone", "celestialStone", 30);
        addCombineryRecipe("lavaAmulet", "waterWalkers", "lavaWalkers", 15);
    }

    private static void registerArtifact(ItemArtifact artifact, String codeName, String textureName, int rarity) {
        ArtifactRarity[] rarities = ArtifactRarity.values();
        artifact.setArtifactRarity(rarities[rarity]);
        artifact.setUnlocalizedName("ta." + codeName).setMaxStackSize(1).setMaxDamage(0)
                .setTextureName("terraarts:arts/" + textureName);
        GameRegistry.registerItem(artifact, codeName);
        art[artIndex++] = artifact;
        TAApi.itemsNamesByID.add(codeName);
        TAApi.itemsByNames.put(codeName, artifact);
        TAApi.artRarityTable.put(codeName, rarity);
        arts.put(codeName, artifact);
        if (TAApi.rarityLists[rarity] == null) TAApi.rarityLists[rarity] = new ArrayList<Item>();
        TAApi.rarityLists[rarity].add(artifact);
    }

    private static void addCombineryRecipe(String first, String second, String result, int cost) {
        Item left = arts.get(first);
        Item right = arts.get(second);
        Item output = arts.get(result);
        if (left != null && right != null && output != null) {
            new CombineryRecipe(new ItemStack(left), new ItemStack(right), new ItemStack(output), cost);
        }
    }

    public static Item getByRegistryName(String name) {
        if (name == null) return null;
        Item direct = arts.get(name);
        if (direct != null) return direct;
        for (String codeName : arts.keySet()) {
            if (codeName.equalsIgnoreCase(name)) return arts.get(codeName);
        }
        return null;
    }
}
