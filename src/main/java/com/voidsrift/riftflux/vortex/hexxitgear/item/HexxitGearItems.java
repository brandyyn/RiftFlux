package com.voidsrift.riftflux.vortex.hexxitgear.item;

import com.voidsrift.riftflux.vortex.hexxitgear.core.HexxitGearSet;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.oredict.ShapedOreRecipe;

public final class HexxitGearItems {
    private static final ItemArmor.ArmorMaterial TRIBAL_ARMOR = material("hexxitTribal", "tribal");
    private static final ItemArmor.ArmorMaterial THIEF_ARMOR = material("hexxitThief", "thief");
    private static final ItemArmor.ArmorMaterial SCALE_ARMOR = material("hexxitScale", "scale");
    private static final ItemArmor.ArmorMaterial MAGIC_ARMOR = material("hexxitMagic", "magic");
    public static Item voidEssence;
    public static Item voidDiamond;
    /** Compatibility aliases for code that referenced the pre-RiftFlux names. */
    public static Item hexicalEssence;
    public static Item hexicalDiamond;
    public static Item tribalHelmet;
    public static Item tribalChest;
    public static Item tribalLeggings;
    public static Item tribalBoots;
    public static Item thiefHelmet;
    public static Item thiefChest;
    public static Item thiefLeggings;
    public static Item thiefBoots;
    public static Item scaleHelmet;
    public static Item scaleChest;
    public static Item scaleLeggings;
    public static Item scaleBoots;
    public static Item magicHelmet;
    public static Item magicChest;
    public static Item magicLeggings;
    public static Item magicBoots;
    public static Item tribalCape;
    public static Item thiefCape;
    public static Item scaleCape;
    public static Item magicCape;

    private HexxitGearItems() {
    }

    public static void init() {
        voidEssence = register(new ItemVoidMaterial()
                        .setCreativeTab(CreativeTabs.tabMaterials)
                        .setUnlocalizedName("hexxitgear.voidessence")
                        .setTextureName("riftflux:hexxitgear/hexicalEssence"),
                "void_essence");
        voidDiamond = register(new ItemVoidMaterial()
                        .setCreativeTab(CreativeTabs.tabMaterials)
                        .setUnlocalizedName("hexxitgear.voiddiamond")
                        .setTextureName("riftflux:hexxitgear/hexicalDiamond"),
                "void_diamond");
        hexicalEssence = voidEssence;
        hexicalDiamond = voidDiamond;

        tribalHelmet = armor(HexxitGearSet.TRIBAL, 0, "tribalHelmet", "tribal.helmet");
        tribalChest = armor(HexxitGearSet.TRIBAL, 1, "tribalChest", "tribal.chest");
        tribalLeggings = armor(HexxitGearSet.TRIBAL, 2, "tribalLeggings", "tribal.leggings");
        tribalBoots = armor(HexxitGearSet.TRIBAL, 3, "tribalBoots", "tribal.boots");
        thiefHelmet = armor(HexxitGearSet.THIEF, 0, "thiefHelmet", "thief.helmet");
        thiefChest = armor(HexxitGearSet.THIEF, 1, "thiefChest", "thief.chest");
        thiefLeggings = armor(HexxitGearSet.THIEF, 2, "thiefLeggings", "thief.leggings");
        thiefBoots = armor(HexxitGearSet.THIEF, 3, "thiefBoots", "thief.boots");
        scaleHelmet = armor(HexxitGearSet.SCALE, 0, "scaleHelmet", "scale.helmet");
        scaleChest = armor(HexxitGearSet.SCALE, 1, "scaleChest", "scale.chest");
        scaleLeggings = armor(HexxitGearSet.SCALE, 2, "scaleLeggings", "scale.leggings");
        scaleBoots = armor(HexxitGearSet.SCALE, 3, "scaleBoots", "scale.boots");
        magicHelmet = armor(HexxitGearSet.MAGICIAN, 0, "magicHelmet", "sage.helmet");
        magicChest = armor(HexxitGearSet.MAGICIAN, 1, "magicChest", "sage.chest");
        magicLeggings = armor(HexxitGearSet.MAGICIAN, 2, "magicLeggings", "sage.leggings");
        magicBoots = armor(HexxitGearSet.MAGICIAN, 3, "magicBoots", "sage.boots");

        tribalCape = cape(HexxitGearSet.TRIBAL, "tribal_cape", "brownrags.png", "item.hexxitgear.tribalCape");
        thiefCape = cape(HexxitGearSet.THIEF, "thief_cape", "redcape.png", "item.hexxitgear.thiefCape");
        scaleCape = cape(HexxitGearSet.SCALE, "scale_cape", "purplecape.png", "item.hexxitgear.scaleCape");
        magicCape = cape(HexxitGearSet.MAGICIAN, "magic_cape", "magiccape.png", "item.hexxitgear.magicCape");
    }

    public static void registerRecipes() {
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(hexicalDiamond),
                " I ", "IDI", " I ", 'I', hexicalEssence, 'D', Items.diamond));

        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(tribalHelmet),
                "BBB", "BHB", "   ", 'B', Items.bone, 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(tribalChest),
                "I I", "LHL", "ILI", 'I', "ingotIron", 'L', Items.leather, 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(tribalLeggings),
                "LLL", "IHI", "L L", 'I', "ingotIron", 'L', Items.leather, 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(tribalBoots),
                "   ", "SHS", "L L", 'S', Items.string, 'L', Items.leather, 'H', hexicalDiamond));

        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(thiefHelmet),
                "RRR", "RHR", "   ", 'R', new ItemStack(Blocks.wool, 1, 14), 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(thiefChest),
                "R R", "LHL", "LLL", 'R', new ItemStack(Blocks.wool, 1, 14),
                'L', Items.leather, 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(thiefLeggings),
                "LSL", "LHL", "L L", 'L', Items.leather, 'S', Items.string, 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(thiefBoots),
                "   ", "LHL", "B B", 'L', Items.leather, 'H', hexicalDiamond,
                'B', new ItemStack(Blocks.wool, 1, 7)));

        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(scaleHelmet),
                "GOG", "OHO", "   ", 'G', "ingotGold", 'O', Blocks.obsidian, 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(scaleChest),
                "G G", "OHO", "GOG", 'G', "ingotGold", 'O', Blocks.obsidian, 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(scaleLeggings),
                "OOO", "GHG", "O O", 'O', Blocks.obsidian, 'G', "ingotGold", 'H', hexicalDiamond));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(scaleBoots),
                "   ", "OHO", "O O", 'O', Blocks.obsidian, 'H', hexicalDiamond));

        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(magicHelmet),
                " B ", "OHO", "W W", 'B', Items.book, 'O', Blocks.obsidian,
                'H', hexicalDiamond, 'W', Blocks.wool));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(magicChest),
                "G G", "WHW", "GBG", 'G', "ingotGold", 'W', Blocks.wool,
                'H', hexicalDiamond, 'B', Items.book));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(magicLeggings),
                "GBG", "WHW", "G G", 'G', "ingotGold", 'W', Blocks.wool,
                'H', hexicalDiamond, 'B', Items.book));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(magicBoots),
                "WHW", "G G", 'G', "ingotGold", 'W', Blocks.wool, 'H', hexicalDiamond));

        GameRegistry.addShapelessRecipe(new ItemStack(tribalHelmet),
                new ItemStack(tribalHelmet, 1, Short.MAX_VALUE), hexicalEssence);

        capeRecipe(tribalCape, 12);
        capeRecipe(thiefCape, 14);
        capeRecipe(scaleCape, 10);
        capeRecipe(magicCape, 2);
    }

    private static Item armor(HexxitGearSet set, int armorType, String registryName, String texture) {
        return register(new ItemHexxitArmor(set, armorType, armorMaterial(set))
                        .setUnlocalizedName("hexxitgear." + texture.replace("sage", "magic"))
                        .setTextureName("riftflux:hexxitgear/" + texture),
                registryName);
    }

    private static ItemArmor.ArmorMaterial armorMaterial(HexxitGearSet set) {
        switch (set) {
            case TRIBAL: return TRIBAL_ARMOR;
            case THIEF: return THIEF_ARMOR;
            case SCALE: return SCALE_ARMOR;
            case MAGICIAN: return MAGIC_ARMOR;
            default: throw new IllegalStateException(set.name());
        }
    }

    private static ItemArmor.ArmorMaterial material(String name, String registryPrefix) {
        return EnumHelper.addArmorMaterial(name, 33, new int[]{
                ModConfig.rpgInventoryArmorProtection("riftflux:" + registryPrefix + "Helmet", 3),
                ModConfig.rpgInventoryArmorProtection("riftflux:" + registryPrefix + "Chest", 8),
                ModConfig.rpgInventoryArmorProtection("riftflux:" + registryPrefix + "Leggings", 6),
                ModConfig.rpgInventoryArmorProtection("riftflux:" + registryPrefix + "Boots", 3)}, 10);
    }

    private static Item cape(HexxitGearSet set, String registryName, String capeFile, String unlocalizedName) {
        return register(new ItemHexxitCape(set, "riftflux:hexxitgear/cloaks/" + capeFile, unlocalizedName)
                        .setTextureName("riftflux:hexxitgear/capes/" + capeFile.replace(".png", "")), registryName);
    }

    private static void capeRecipe(Item cape, int woolColor) {
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(cape),
                "WWW", "WVW", " S ",
                'W', new ItemStack(Blocks.wool, 1, woolColor),
                'V', voidDiamond,
                'S', Items.string));
    }

    private static Item register(Item item, String name) {
        GameRegistry.registerItem(item, name);
        return item;
    }
}
