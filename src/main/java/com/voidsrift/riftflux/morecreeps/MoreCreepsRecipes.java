package com.voidsrift.riftflux.morecreeps;

import com.voidsrift.riftflux.morecreeps.entity.NewMobsBConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * The 24 crafting recipes of 1.2.5 {@code mod_MoreCreepsAndWeirdos.addRecipes()}, with 1.2.5 patterns and output
 * counts. Where the 1.12.2 revival changed an output count, the "mocreeps.recipes" options in {@link NewMobsBConfig} offer it.
 */
final class MoreCreepsRecipes {
    private MoreCreepsRecipes() {
    }

    static void register() {
        int medicineCount = NewMobsBConfig.MEDICINE_RECIPE_OUTPUT;

        ItemStack redFlower = new ItemStack(Blocks.red_flower, 1, 0);
        ItemStack yellowFlower = new ItemStack(Blocks.yellow_flower, 1, 0);

        GameRegistry.addRecipe(new ItemStack(CreepsItems.frisbee, 4),
                "###", "#X#", "###",
                '#', new ItemStack(Items.dye, 1, 4), 'X', Items.clay_ball);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.guineaPigRadio, 1),
                "###", "#X#", "###",
                '#', Items.wheat, 'X', Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.rocket, 8),
                "#", "X", "X",
                '#', Items.iron_ingot, 'X', Blocks.torch);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.atom, 8),
                "XXX", "X#X", "XXX",
                '#', CreepsItems.battery, 'X', CreepsItems.ram16k);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.shrinkRay, 1),
                " # ", "XXX", "ZZZ",
                '#', Items.diamond, 'X', CreepsItems.ram16k, 'Z', CreepsItems.battery);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.armSword, 1),
                " X ", " X ", " X ",
                'X', CreepsItems.limbs);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.money, 10),
                "###", "#X#", "###",
                '#', new ItemStack(Items.dye, 1, 2), 'X', Items.paper);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.medicine, medicineCount),
                "XXX", "###", "###",
                '#', Items.redstone, 'X', redFlower);
        GameRegistry.addShapelessRecipe(new ItemStack(CreepsItems.armSword, 1),
                CreepsItems.limbs, CreepsItems.limbs, CreepsItems.limbs,
                CreepsItems.limbs, CreepsItems.limbs, CreepsItems.limbs,
                CreepsItems.limbs, CreepsItems.limbs, CreepsItems.limbs);
        GameRegistry.addShapelessRecipe(new ItemStack(CreepsItems.lovePotion, 1),
                redFlower, CreepsItems.peeBucket, Items.glass_bottle);
        GameRegistry.addShapelessRecipe(new ItemStack(CreepsItems.bomb, 6),
                CreepsItems.battery, CreepsItems.diodes, Items.iron_ingot);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.babyJarEmpty, 1),
                "ZZZ", "XXX", "XXX",
                'Z', Items.iron_ingot, 'X', Blocks.glass);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.mobilePhone, 1),
                "ZZZ", "ZYZ", "XXX",
                'X', CreepsItems.ram16k, 'Z', Blocks.glass, 'Y', CreepsItems.battery);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.slotMachine, 1),
                "YYY", "XXX", "ZZZ",
                'X', CreepsItems.ram16k, 'Y', Blocks.gold_block, 'Z', CreepsItems.battery);
        // 1.2.5 accepted only white wool; any colour is kept from the 1.12.2 revival.
        GameRegistry.addRecipe(new ItemStack(CreepsItems.luckyDress, 1),
                "YYY", "XYX", "ZYZ",
                'Z', yellowFlower, 'Y', new ItemStack(Blocks.wool, 1, OreDictionary.WILDCARD_VALUE), 'X', redFlower);
        GameRegistry.addRecipe(new ItemStack(CreepsItems.petRadio, 1),
                "YYY", "XWX", "ZZZ",
                'Z', Items.bone, 'Y', Items.wheat, 'X', CreepsItems.battery, 'W', Items.iron_ingot);

        armor(CreepsItems.zebraHelmet, CreepsItems.zebraBody, CreepsItems.zebraLegs, CreepsItems.zebraBoots, CreepsItems.zebraHide);
        armor(CreepsItems.rageHelmet, CreepsItems.rageBody, CreepsItems.rageLegs, CreepsItems.rageBoots, CreepsItems.ragingBullHide);
    }

    private static void armor(Item helmet, Item body, Item legs, Item boots, Item hide) {
        GameRegistry.addRecipe(new ItemStack(body, 1),
                "* *", "***", "***", '*', hide);
        GameRegistry.addRecipe(new ItemStack(legs, 1),
                "***", "* *", "* *", '*', hide);
        GameRegistry.addRecipe(new ItemStack(helmet, 1),
                "***", "* *", '*', hide);
        GameRegistry.addRecipe(new ItemStack(boots, 1),
                "* *", "* *", '*', hide);
    }
}
