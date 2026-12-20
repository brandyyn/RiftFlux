package com.voidsrift.riftflux.inventorypets;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.util.LegacyRegistryAliasHelper;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import cpw.mods.fml.client.registry.RenderingRegistry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class InventoryPetsContent {
    private static final PetDefinition[] PETS = new PetDefinition[]{
            pet("cow", "petCow", "cow_pet"),
            variant("cow_variant", "petCowVariant", "cow_new"),
            pet("sheep", "petSheep", "sheep_pet"),
            variant("sheep_variant", "petSheepVariant", "sheep_new"),
            pet("pig", "petPig", "pig_pet"),
            variant("pig_variant", "petPigVariant", "pig_new"),
            pet("chicken", "petChicken", "chicken_pet"),
            variant("chicken_variant", "petChickenVariant", "chicken_new"),
            pet("squid", "petSquid", "squid_pet"),
            variant("squid_variant", "petSquidVariant", "squid_new"),
            pet("ocelot", "petOcelot", "ocelot_pet"),
            variant("ocelot_variant", "petOcelotVariant", "ocelot_new"),
            pet("mooshroom", "petMooshroom", "mooshroom_pet"),
            variant("mooshroom_variant", "petMooshroomVariant", "mooshroom_new"),
            pet("ghast", "petGhast", "ghast_pet"),
            variant("ghast_variant", "petGhastVariant", "ghast_new"),
            pet("spider", "petSpider", "spider_pet"),
            variant("spider_variant", "petSpiderVariant", "spider_new"),
            pet("iron_golem", "petIronGolem", "iron_golem_pet"),
            variant("iron_golem_variant", "petIronGolemVariant", "iron_golem_new"),
            pet("snow_golem", "petSnowGolem", "snow_golem_pet"),
            variant("snow_golem_variant", "petSnowGolemVariant", "snow_golem_new"),
            pet("enderman", "petEnderman", "enderman_pet"),
            variant("enderman_variant", "petEndermanVariant", "enderman_new"),
            pet("creeper", "petCreeper", "creeper_pet"),
            variant("creeper_variant", "petCreeperVariant", "creeper_new"),
            pet("magma_cube", "petMagmaCube", "magma_cube_pet"),
            variant("magma_cube_variant", "petMagmaCubeVariant", "magma_cube_new"),
            pet("wither", "petWither", "wither_pet"),
            variant("wither_variant", "petWitherVariant", "wither_new"),
            pet("blaze", "petBlaze", "blaze_pet"),
            variant("blaze_variant", "petBlazeVariant", "blaze_new"),
            pet("bed", "petBed", "bed_pet"),
            variant("bed_variant", "petBedVariant", "bed_new"),
            pet("chest", "petChest", "chest_pet"),
            variant("chest_variant", "petChestVariant", "chest_new"),
            pet("sated_chest", "pet_sated_chest", "sated_chest"),
            pet("double_chest", "petDoubleChest", "double_chest_pet"),
            variant("double_chest_variant", "petDoubleChestVariant", "double_chest_new"),
            pet("sated_double_chest", "pet_sated_double_chest", "sated_double_chest"),
            pet("ender_chest", "petEnderChest", "ender_chest_pet"),
            variant("ender_chest_variant", "petEnderChestVariant", "ender_chest_new"),
            pet("furnace", "petFurnace", "furnace_pet"),
            variant("furnace_variant", "petFurnaceVariant", "furnace_new"),
            pet("crafting_table", "petCraftingTable", "crafting_table_pet"),
            variant("crafting_table_variant", "petCraftingTableVariant", "crafting_table_new"),
            pet("enchanting_table", "petEnchantingTable", "enchanting_table_pet"),
            variant("enchanting_table_variant", "petEnchantingTableVariant", "enchanting_table_new"),
            pet("jukebox", "petJukebox", "jukebox_pet"),
            variant("jukebox_variant", "petJukeboxVariant", "jukebox_new"),
            pet("anvil", "petAnvil", "anvil_pet"),
            variant("anvil_variant", "petAnvilVariant", "anvil_new"),
            pet("brewing_stand", "petBrewingStand", "brewing_stand_pet"),
            variant("brewing_stand_variant", "petBrewingStandVariant", "brewing_stand_new"),
            pet("nether_portal", "petNetherPortal", "nether_portal_pet"),
            variant("nether_portal_variant", "petNetherPortalVariant", "nether_portal_new"),
            pet("end_portal", "pet_end_portal", "end_portal_pet"),
            pet("sponge", "petSponge", "sponge_pet"),
            variant("sponge_variant", "petSpongeVariant", "sponge_new"),
            pet("purplicious_cow", "petPurpliciousCow", "purplicious_cow_pet"),
            variant("purplicious_cow_variant", "petPurpliciousCowVariant", "purplicious_cow_new"),
            pet("mickerson", "petMickerson", "mickerson_pet"),
            variant("mickerson_variant", "petMickersonVariant", "mickerson_new"),
            pet("pingot", "petPingot", "pingot"),
            pet("dingot", "pet_dingot", "dingot"),
            pet("quantum_crystal_monster", "petQuantumCrystalMonster", "qcm_pet"),
            banana("banana", "petBanana"),
            pet("loot", "petLoot", "loot_pet"),
            variant("loot_variant", "petLootVariant", "loot_new"),
            pet("illuminati", "petIlluminati", "illuminati_pet2"),
            variant("illuminati_variant", "petIlluminatiVariant", "illuminati_new"),
            pet("juggernaut", "petJuggernaut", "juggernaut_pet"),
            variant("juggernaut_variant", "petJuggernautVariant", "juggernaut_new"),
            pet("grave", "petGrave", "grave_pet"),
            pet("quiver", "petQuiver", "quiver_pet"),
            variant("quiver_variant", "petQuiverVariant", "quiver_new"),
            pet("pacman", "petPacMan", "pacman_pet"),
            variant("pacman_variant", "petPacManVariant", "pac-man_new"),
            pet("cheetah", "petCheetah", "cheetah_pet"),
            variant("cheetah_variant", "petCheetahVariant", "cheetah_new"),
            pet("biome", "pet_biome", "biome_new"),
            pet("house", "petHouse", "house_pet"),
            variant("house_variant", "petHouseVariant", "house_new"),
            pet("silverfish", "petSilverfish", "silverfish_pet"),
            variant("silverfish_variant", "petSilverfishVariant", "silverfish_new"),
            pet("wolf", "petWolf", "wolf_pet"),
            variant("wolf_variant", "petWolfVariant", "wolf_new"),
            pet("siamese", "pet_siamese", "siamese_new"),
            pet("apple", "petApple", "apple_pet"),
            variant("apple_variant", "petAppleVariant", "apple_new"),
            pet("sun", "pet_sun", "sun_new"),
            pet("slime", "petSlime", "slime_pet"),
            variant("slime_variant", "petSlimeVariant", "slime_new"),
            pet("cloud", "petCloud", "cloud_pet"),
            variant("cloud_variant", "petCloudVariant", "cloud_new"),
            pet("pixie", "pet_pixie", "pixie_new"),
            pet("pufferfish", "petPufferfish", "pufferfish_pet"),
            variant("pufferfish_variant", "petPufferfishVariant", "pufferfish_new"),
            pet("black_hole", "petBlackHole", "black_hole_pet"),
            variant("black_hole_variant", "petBlackHoleVariant", "black_hole_new"),
            pet("lead", "pet_lead", "lead_new"),
            pet("saddle", "pet_saddle", "saddle_new"),
            pet("flying_saddle", "pet_flying_saddle", "flying_saddle_new"),
            pet("shield", "petShield", "shield_pet"),
            variant("shield_variant", "petShieldVariant", "shield_new"),
            pet("torch", "pet_torch", "torch_new"),
            pet("heart", "petHeart", "heart_pet"),
            variant("heart_variant", "petHeartVariant", "heart_new"),
            pet("moon", "petMoon", "moon_pet"),
            variant("moon_variant", "petMoonVariant", "moon_new"),
            pet("dubstep", "petDubstep", "dubstep_pet"),
            variant("dubstep_variant", "petDubstepVariant", "dubstep_new"),
            pet("custom", "petCustom", "custom_pet_1"),
            pet("dirt", "pet_dirt", "dirt"),
            pet("cobblestone", "pet_cobblestone", "cobblestone"),
            pet("christmas_tree", "christmasTreePet", "christmas_tree_pet"),
            variant("christmas_tree_variant", "christmasTreePetVariant", "christmas_tree_new"),
            pet("menorah", "menorahPet", "menorah_pet"),
            variant("menorah_variant", "menorahPetVariant", "menorah_new"),
            pet("mishumaa_saba", "mishumaaSabaPet", "kwanzaa_pet"),
            variant("mishumaa_saba_variant", "mishumaaSabaPetVariant", "mishumaa_saba_pet"),
            pet("politically_correct", "politicallyCorrectPet", "politically_correct_pet"),
            variant("politically_correct_variant", "politicallyCorrectPetVariant", "politically_correct_new"),
            pet("april_fool", "petAprilFool", "april_fool_pet"),
            variant("april_fool_variant", "petAprilFoolVariant", "april_fool_new")
    };

    private static final Map<String, PetDefinition> PETS_BY_KEY = new Object2ObjectLinkedOpenHashMap<String, PetDefinition>();

    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInited;

    static {
        for (PetDefinition definition : PETS) {
            PETS_BY_KEY.put(definition.key, definition);
        }
    }

    private InventoryPetsContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableInventoryPetsModule;
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (!isEnabled() || preInited) {
            return;
        }
        preInited = true;
        Set<String> enabled = getConfiguredPetKeys(ModConfig.inventoryPetsEnabledEntries);

        for (PetDefinition definition : PETS) {
            if (!isPetEnabled(definition, enabled)) {
                continue;
            }
            String texturePath = "riftflux:inventorypets/" + definition.textureName;
            Item item = definition.banana ? new ItemBananaPet()
                    : isShieldPet(definition) ? new ItemInventoryShieldPet(definition.registryName, texturePath, definition.key.endsWith("_variant"))
                    : new ItemInventoryPet(definition.registryName, texturePath);
            definition.item = item;
            GameRegistry.registerItem(item, definition.registryName);
        }

        RiftFluxEntityRegistry.registerModEntity(EntityBananaBoomerang.class, "inventoryPetBananaBoomerang", riftflux.instance, 64, 10, true);
    }

    public static void init(FMLInitializationEvent event) {
        if (!isEnabled() || initialized) {
            return;
        }
        initialized = true;
        EntityBananaBoomerang.BOOMERANG_DAMAGE = ModConfig.inventoryPetsBananaDamage;
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public static void initClient() {
        if (!isEnabled() || clientInited) {
            return;
        }
        clientInited = true;
        RenderingRegistry.registerEntityRenderingHandler(EntityBananaBoomerang.class, new RenderBananaBoomerang());
    }

    public static String[] getDefaultLootPetKeys() {
        String[] values = new String[PETS.length];
        for (int i = 0; i < PETS.length; i++) {
            values[i] = fluxKey(PETS[i].key);
        }
        return values;
    }

    public static String getValidLootPetKeyComment() {
        return Arrays.toString(getDefaultLootPetKeys());
    }

    public static Item[] getRegisteredPetItems() {
        Item[] registered = new Item[PETS.length];
        int count = 0;
        for (PetDefinition definition : PETS) {
            if (definition.item != null) {
                registered[count++] = definition.item;
            }
        }
        return Arrays.copyOf(registered, count);
    }

    public static Item[] getDungeonLootItems() {
        if (!isEnabled()) {
            return new Item[0];
        }

        Set<String> registered = getConfiguredPetKeys(ModConfig.inventoryPetsEnabledEntries);
        Set<String> loot = getConfiguredPetKeys(ModConfig.inventoryPetsDungeonLootEntries);
        if (registered.isEmpty() || loot.isEmpty()) {
            return new Item[0];
        }

        ArrayList<Item> eligible = new ArrayList<Item>();
        for (PetDefinition definition : PETS) {
            if (definition.item != null
                    && isPetEnabled(definition, registered)
                    && isPetEnabled(definition, loot)) {
                eligible.add(definition.item);
            }
        }
        return eligible.toArray(new Item[eligible.size()]);
    }

    public static Item resolveLegacyItemAlias(String fullName) {
        if (fullName == null) {
            return null;
        }
        if (!CaseInsensitiveString.startsWith(fullName, "inventorypets:")) {
            return null;
        }
        for (PetDefinition definition : PETS) {
            if (fullName.equalsIgnoreCase(definition.legacyAlias)) {
                return definition.item;
            }
        }
        return null;
    }

    public static Item getItemByKey(String key) {
        if (key == null) {
            return null;
        }
        PetDefinition definition = PETS_BY_KEY.get(normalizeKey(key));
        return definition == null ? null : definition.item;
    }

    public static void registerLegacyItemAliases() {
        if (!preInited) {
            return;
        }

        for (PetDefinition definition : PETS) {
            if (definition.item == null) {
                continue;
            }
            LegacyRegistryAliasHelper.registerItemAliases(
                    definition.item,
                    definition.legacyAlias,
                    definition.lowercaseLegacyAlias
            );
        }
    }

    private static String normalizeKey(String value) {
        String normalized = value.trim().toLowerCase(Locale.ROOT)
                .replace(' ', '_')
                .replace('-', '_');
        if (normalized.endsWith("_flux")) {
            return normalized.substring(0, normalized.length() - "_flux".length()) + "_variant";
        }
        return normalized;
    }

    private static Set<String> getConfiguredPetKeys(String[] configuredEntries) {
        Set<String> enabled = new LinkedHashSet<String>();
        if (configuredEntries == null) {
            return enabled;
        }
        for (String raw : configuredEntries) {
            if (raw == null) {
                continue;
            }
            String key = normalizeKey(raw);
            if (!key.isEmpty()) {
                enabled.add(key);
            }
        }
        return enabled;
    }

    private static boolean isPetEnabled(PetDefinition definition, Set<String> enabled) {
        if (definition == null || enabled == null || enabled.isEmpty()) {
            return false;
        }
        return enabled.contains(definition.key)
                || enabled.contains(definition.normalizedRegistryName);
    }

    private static PetDefinition pet(String key, String registryName, String textureName) {
        return new PetDefinition(key, registryName, textureName, false);
    }

    private static PetDefinition variant(String key, String registryName, String textureName) {
        return new PetDefinition(key, registryName, textureName, false);
    }

    private static String fluxKey(String key) {
        return key.endsWith("_variant")
                ? key.substring(0, key.length() - "_variant".length()) + "_flux"
                : key;
    }

    private static boolean isShieldPet(PetDefinition definition) {
        return definition != null && ("shield".equals(definition.key) || "shield_variant".equals(definition.key));
    }

    private static PetDefinition banana(String key, String registryName) {
        return new PetDefinition(key, registryName, "banana_pet2", true);
    }

    private static final class PetDefinition {
        private final String key;
        private final String registryName;
        private final String normalizedRegistryName;
        private final String legacyAlias;
        private final String lowercaseLegacyAlias;
        private final String textureName;
        private final boolean banana;
        private Item item;

        private PetDefinition(String key, String registryName, String textureName, boolean banana) {
            this.key = key;
            this.registryName = registryName;
            this.normalizedRegistryName = normalizeKey(registryName);
            this.legacyAlias = "inventorypets:" + registryName;
            this.lowercaseLegacyAlias = this.legacyAlias.toLowerCase(Locale.ROOT);
            this.textureName = textureName;
            this.banana = banana;
        }
    }
}
