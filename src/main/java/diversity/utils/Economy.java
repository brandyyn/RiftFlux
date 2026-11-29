/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.HashBasedTable
 *  com.google.common.collect.Table
 *  com.google.common.collect.Table$Cell
 *  cpw.mods.fml.common.Loader
 *  net.minecraft.block.Block
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 */
package diversity.utils;

import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraftforge.common.config.Configuration;

public class Economy {
    public static void syncPrices(Configuration config, String category) {
        for (EPrice price : EPrice.values()) {
            price.setPrice(config.getFloat(
                    price.name(),
                    category,
                    price.getDefaultPrice(),
                    0.01F,
                    1048576.0F,
                    "Original Diversity villager economy price, measured in gold nuggets."
            ));
        }
    }

    public static float getPrice(Item item, int metaData) {
        return IPrice.priceMap.get(item).get(metaData).getPrice();
    }

    public static float getPrice(Item item) {
        return Economy.getPrice(item, 0);
    }

    public static Item getItem(IPrice itemPrice) {
        for (Object2ObjectMap.Entry<Item, Int2ObjectLinkedOpenHashMap<IPrice>> row : IPrice.priceMap.object2ObjectEntrySet()) {
            for (IPrice price : row.getValue().values()) {
                if (price.name().equals(itemPrice.name())) return row.getKey();
            }
        }
        return null;
    }

    public static int getMetadata(IPrice itemPrice) {
        for (Int2ObjectLinkedOpenHashMap<IPrice> row : IPrice.priceMap.values()) {
            for (Int2ObjectMap.Entry<IPrice> entry : row.int2ObjectEntrySet()) {
                if (entry.getValue().name().equals(itemPrice.name())) return entry.getIntKey();
            }
        }
        return 0;
    }

    public static enum EPrice implements IPrice,
    IItem
    {
        stone(Blocks.stone, 0, 3.0f),
        grass_block((Block)Blocks.grass, 0, 3.0f),
        dirt(Blocks.dirt, 0, 1.0f),
        coarse_dirt(Blocks.dirt, 1, 4.0f),
        potzol(Blocks.dirt, 2, 4.0f),
        cobblestone(Blocks.cobblestone, 0, 1.0f),
        oak_planks(Blocks.planks, 0, 1.0f),
        spruce_planks(Blocks.planks, 1, 1.0f),
        birch_planks(Blocks.planks, 2, 1.0f),
        jungle_planks(Blocks.planks, 3, 1.0f),
        acacia_planks(Blocks.planks, 4, 1.0f),
        dark_oak_planks(Blocks.planks, 5, 1.0f),
        oak_sapling(Blocks.sapling, 0, 3.0f),
        spruce_sapling(Blocks.sapling, 1, 3.0f),
        birch_sapling(Blocks.sapling, 2, 3.0f),
        jungle_sapling(Blocks.sapling, 3, 3.0f),
        acacia_sapling(Blocks.sapling, 4, 3.0f),
        dark_oak_sapling(Blocks.sapling, 5, 3.0f),
        sand((Block)Blocks.sand, 0, 1.0f),
        red_sand((Block)Blocks.sand, 1, 3.0f),
        gravel(Blocks.gravel, 0, 3.0f),
        oak_wood(Blocks.log, 0, 2.0f),
        spruce_wood(Blocks.log, 1, 2.0f),
        birch_wood(Blocks.log, 2, 2.0f),
        jungle_wood(Blocks.log, 3, 2.0f),
        oak_leaves((Block)Blocks.leaves, 0, 3.0f),
        spruce_leaves((Block)Blocks.leaves, 1, 3.0f),
        birch_leaves((Block)Blocks.leaves, 2, 3.0f),
        jungle_leaves((Block)Blocks.leaves, 3, 3.0f),
        sponge(Blocks.sponge, 0, 60.0f),
        glass(Blocks.glass, 0, 3.0f),
        lapis_lazuli_block(Blocks.lapis_block, 0, 24.0f),
        dispenser(Blocks.dispenser, 0, 12.0f),
        sandstone(Blocks.sandstone, 0, 4.0f),
        chiseled_sandstone(Blocks.sandstone, 1, 30.0f),
        smooth_sandstone(Blocks.sandstone, 2, 4.0f),
        note_block(Blocks.noteblock, 0, 8.0f),
        powered_rail(Blocks.golden_rail, 0, 50.0f),
        detector_rail(Blocks.detector_rail, 0, 28.0f),
        sticky_piston((Block)Blocks.sticky_piston, 0, 14.0f),
        cobweb(Blocks.web, 0, 20.0f),
        dead_shrub((Block)Blocks.tallgrass, 0, 4.0f),
        grass((Block)Blocks.tallgrass, 1, 4.0f),
        fern((Block)Blocks.tallgrass, 2, 4.0f),
        piston((Block)Blocks.piston, 0, 12.0f),
        white_wool(Blocks.wool, 0, 6.0f),
        orange_wool(Blocks.wool, 1, 8.0f),
        magenta_wool(Blocks.wool, 2, 8.0f),
        light_blue_wool(Blocks.wool, 3, 8.0f),
        yellow_wool(Blocks.wool, 4, 8.0f),
        lime_wool(Blocks.wool, 5, 8.0f),
        pink_wool(Blocks.wool, 6, 8.0f),
        gray_wool(Blocks.wool, 7, 7.0f),
        light_gray_wool(Blocks.wool, 8, 7.0f),
        cyan_wool(Blocks.wool, 9, 8.0f),
        purple_wool(Blocks.wool, 10, 8.0f),
        blue_wool(Blocks.wool, 11, 8.0f),
        brown_wool(Blocks.wool, 12, 8.0f),
        green_wool(Blocks.wool, 13, 8.0f),
        red_wool(Blocks.wool, 14, 8.0f),
        black_wool(Blocks.wool, 15, 7.0f),
        dandelion((Block)Blocks.yellow_flower, 0, 4.0f),
        poppy((Block)Blocks.red_flower, 0, 4.0f),
        blue_orchid((Block)Blocks.red_flower, 1, 4.0f),
        allium((Block)Blocks.red_flower, 2, 4.0f),
        azure_bluet((Block)Blocks.red_flower, 3, 4.0f),
        red_tulip((Block)Blocks.red_flower, 4, 4.0f),
        orange_tulip((Block)Blocks.red_flower, 5, 4.0f),
        white_tulip((Block)Blocks.red_flower, 6, 4.0f),
        pink_tulip((Block)Blocks.red_flower, 7, 4.0f),
        oxeye_daisy((Block)Blocks.red_flower, 8, 4.0f),
        brown_mushroom((Block)Blocks.brown_mushroom, 0, 4.0f),
        red_mushroom((Block)Blocks.red_mushroom, 0, 4.0f),
        bricks(Blocks.brick_block, 0, 18.0f),
        tnt(Blocks.tnt, 0, 24.0f),
        bookshelf(Blocks.bookshelf, 0, 38.0f),
        mossy_cobblestone(Blocks.mossy_cobblestone, 0, 12.0f),
        obsidian(Blocks.obsidian, 0, 20.0f),
        torch(Blocks.torch, 0, 1.0f),
        chest((Block)Blocks.chest, 0, 8.0f),
        ladder(Blocks.ladder, 0, 1.0f),
        rail(Blocks.rail, 0, 2.0f),
        lever(Blocks.lever, 0, 2.0f),
        snow(Blocks.snow, 0, 4.0f),
        ice(Blocks.ice, 0, 8.0f),
        cactus(Blocks.cactus, 0, 6.0f),
        jukebox(Blocks.jukebox, 0, 60.0f),
        pumpkin(Blocks.pumpkin, 0, 10.0f),
        netherrack(Blocks.netherrack, 0, 3.0f),
        soul_sand(Blocks.soul_sand, 0, 10.0f),
        glowstone(Blocks.glowstone, 0, 30.0f),
        jack_o_lantern(Blocks.lit_pumpkin, 0, 12.0f),
        white_glass((Block)Blocks.stained_glass, 0, 5.0f),
        orange_glass((Block)Blocks.stained_glass, 1, 7.0f),
        magenta_glass((Block)Blocks.stained_glass, 2, 7.0f),
        light_blue_glass((Block)Blocks.stained_glass, 3, 7.0f),
        yellow_glass((Block)Blocks.stained_glass, 4, 6.0f),
        lime_glass((Block)Blocks.stained_glass, 5, 7.0f),
        pink_glass((Block)Blocks.stained_glass, 6, 7.0f),
        gray_glass((Block)Blocks.stained_glass, 7, 7.0f),
        light_gray_glass((Block)Blocks.stained_glass, 8, 7.0f),
        cyan_glass((Block)Blocks.stained_glass, 9, 7.0f),
        purple_glass((Block)Blocks.stained_glass, 10, 7.0f),
        blue_glass((Block)Blocks.stained_glass, 11, 7.0f),
        brown_glass((Block)Blocks.stained_glass, 12, 7.0f),
        green_glass((Block)Blocks.stained_glass, 13, 7.0f),
        red_glass((Block)Blocks.stained_glass, 14, 6.0f),
        black_glass((Block)Blocks.stained_glass, 15, 5.0f),
        stonebrick(Blocks.stonebrick, 0, 3.0f),
        mossy_stonebrick(Blocks.stonebrick, 1, 8.0f),
        cracked_stonebrick(Blocks.stonebrick, 2, 8.0f),
        chiseled_stonebrick(Blocks.stonebrick, 3, 8.0f),
        melon_block(Blocks.melon_block, 0, 10.0f),
        vines(Blocks.vine, 0, 8.0f),
        mycelium((Block)Blocks.mycelium, 0, 24.0f),
        lily_pad(Blocks.waterlily, 0, 10.0f),
        nether_brick_block(Blocks.nether_brick, 0, 20.0f),
        cocoa(Blocks.cocoa, 0, 14.0f),
        quartz_block(Blocks.quartz_block, 0, 32.0f),
        white_clay(Blocks.stained_hardened_clay, 0, 6.0f),
        orange_clay(Blocks.stained_hardened_clay, 1, 6.0f),
        magenta_clay(Blocks.stained_hardened_clay, 2, 6.0f),
        light_blue_clay(Blocks.stained_hardened_clay, 3, 6.0f),
        yellow_clay(Blocks.stained_hardened_clay, 4, 6.0f),
        lime_clay(Blocks.stained_hardened_clay, 5, 6.0f),
        pink_clay(Blocks.stained_hardened_clay, 6, 6.0f),
        gray_clau(Blocks.stained_hardened_clay, 7, 6.0f),
        light_gray_clay(Blocks.stained_hardened_clay, 8, 6.0f),
        cyan_clay(Blocks.stained_hardened_clay, 9, 6.0f),
        purple_clay(Blocks.stained_hardened_clay, 10, 6.0f),
        blue_clay(Blocks.stained_hardened_clay, 11, 6.0f),
        brown_clay(Blocks.stained_hardened_clay, 12, 6.0f),
        green_clay(Blocks.stained_hardened_clay, 13, 6.0f),
        red_clay(Blocks.stained_hardened_clay, 14, 6.0f),
        black_clay(Blocks.stained_hardened_clay, 15, 6.0f),
        accacia_leaves((Block)Blocks.leaves2, 0, 3.0f),
        dark_oak_leaves((Block)Blocks.leaves2, 1, 3.0f),
        accacia_wood(Blocks.log2, 0, 2.0f),
        dark_oak_wood(Blocks.log2, 0, 2.0f),
        hay_bale(Blocks.hay_block, 0, 16.0f),
        hardened_clay(Blocks.hardened_clay, 0, 5.0f),
        packed_ice(Blocks.packed_ice, 0, 24.0f),
        sunflower((Block)Blocks.double_plant, 0, 6.0f),
        lilac((Block)Blocks.double_plant, 1, 6.0f),
        double_tallgrass((Block)Blocks.double_plant, 2, 6.0f),
        large_fern((Block)Blocks.double_plant, 3, 6.0f),
        rose_bush((Block)Blocks.double_plant, 4, 6.0f),
        peony((Block)Blocks.double_plant, 5, 6.0f),
        iron_shovel(Items.iron_shovel, 0, 5.0f),
        iron_pickaxe(Items.iron_pickaxe, 0, 10.0f),
        iron_axe(Items.iron_axe, 0, 10.0f),
        flint_and_steel(Items.flint_and_steel, 0, 8.0f),
        apple(Items.apple, 0, 6.0f),
        bow((Item)Items.bow, 0, 6.0f),
        arrow(Items.arrow, 0, 1.0f),
        coal(Items.coal, 0, 3.0f),
        charcoal(Items.coal, 1, 3.0f),
        diamond(Items.diamond, 0, 60.0f),
        iron_ingot(Items.iron_ingot, 0, 4.0f),
        gold_ingot(Items.gold_ingot, 0, 8.0f),
        iron_sword(Items.iron_sword, 0, 9.0f),
        wooden_sword(Items.wooden_sword, 0, 1.0f),
        wooden_shovel(Items.wooden_shovel, 0, 1.0f),
        wooden_pickaxe(Items.wooden_pickaxe, 0, 2.0f),
        wooden_axe(Items.wooden_axe, 0, 2.0f),
        stone_sword(Items.stone_sword, 0, 3.0f),
        stone_shovel(Items.stone_shovel, 0, 2.0f),
        stone_pickaxe(Items.stone_pickaxe, 0, 4.0f),
        stone_axe(Items.stone_axe, 0, 4.0f),
        diamond_sword(Items.diamond_sword, 0, 120.0f),
        diamond_shovel(Items.diamond_shovel, 0, 60.0f),
        diamond_pickaxe(Items.diamond_pickaxe, 0, 180.0f),
        diamond_axe(Items.diamond_axe, 0, 180.0f),
        stick(Items.stick, 0, 0.1f),
        bowl(Items.bowl, 0, 4.0f),
        mushroom_stew(Items.mushroom_stew, 0, 12.0f),
        golden_sword(Items.golden_sword, 0, 16.0f),
        golden_shovel(Items.golden_shovel, 0, 8.0f),
        golden_pickaxe(Items.golden_pickaxe, 0, 24.0f),
        golden_axe(Items.golden_axe, 0, 24.0f),
        string(Items.string, 0, 0.9f),
        feather(Items.feather, 0, 1.0f),
        gunpowder(Items.gunpowder, 0, 4.0f),
        wooden_hoe(Items.wooden_hoe, 0, 1.0f),
        stone_hoe(Items.stone_hoe, 0, 3.0f),
        iron_hoe(Items.iron_hoe, 0, 9.0f),
        diamond_hoe(Items.diamond_hoe, 0, 120.0f),
        golden_hoe(Items.golden_hoe, 0, 16.0f),
        wheat_seeds(Items.wheat_seeds, 0, 0.5f),
        wheat(Items.wheat, 0, 2.0f),
        bread(Items.bread, 0, 6.0f),
        leather_helmet((Item)Items.leather_helmet, 0, 15.0f),
        leather_tunic((Item)Items.leather_chestplate, 0, 24.0f),
        leather_pants((Item)Items.leather_leggings, 0, 21.0f),
        leather_boots((Item)Items.leather_boots, 0, 12.0f),
        chainmail_helmet((Item)Items.chainmail_helmet, 0, 30.0f),
        chainmail_chestplate((Item)Items.chainmail_chestplate, 0, 48.0f),
        chainmail_leggings((Item)Items.chainmail_leggings, 0, 42.0f),
        chainmail_boots((Item)Items.chainmail_boots, 0, 24.0f),
        iron_helmet((Item)Items.iron_helmet, 0, 20.0f),
        iron_chestplate((Item)Items.iron_chestplate, 0, 32.0f),
        iron_leggings((Item)Items.iron_leggings, 0, 28.0f),
        iron_boots((Item)Items.iron_boots, 0, 16.0f),
        diamond_helmet((Item)Items.diamond_helmet, 0, 300.0f),
        diamond_chestplate((Item)Items.diamond_chestplate, 0, 480.0f),
        diamond_leggings((Item)Items.diamond_leggings, 0, 420.0f),
        diamond_boots((Item)Items.diamond_boots, 0, 240.0f),
        golden_helmet((Item)Items.golden_helmet, 0, 40.0f),
        golden_chesplate((Item)Items.golden_chestplate, 0, 64.0f),
        golden_leggings((Item)Items.golden_leggings, 0, 56.0f),
        golden_boots((Item)Items.golden_boots, 0, 32.0f),
        flint(Items.flint, 0, 4.0f),
        raw_porkchop(Items.porkchop, 0, 3.0f),
        cooked_porkchop(Items.cooked_porkchop, 0, 5.0f),
        painting(Items.painting, 0, 8.0f),
        golden_apple(Items.golden_apple, 0, 70.0f),
        enchanted_golden_apple(Items.golden_apple, 1, 582.0f),
        sign(Items.sign, 0, 2.0f),
        bucket(Items.bucket, 0, 12.0f),
        minecart(Items.minecart, 0, 20.0f),
        saddle(Items.saddle, 0, 32.0f),
        redstone(Items.redstone, 0, 4.0f),
        snowball(Items.snowball, 0, 0.1f),
        boat(Items.boat, 0, 10.0f),
        leather(Items.leather, 0, 3.0f),
        brick(Items.brick, 0, 4.5f),
        clay(Items.clay_ball, 0, 3.0f),
        sugar_canes(Items.reeds, 0, 3.0f),
        paper(Items.paper, 0, 3.0f),
        book(Items.book, 0, 12.0f),
        slimeball(Items.slime_ball, 0, 5.0f),
        egg(Items.egg, 0, 3.0f),
        compass(Items.compass, 0, 20.0f),
        fishing_rod((Item)Items.fishing_rod, 0, 1.0f),
        clock(Items.clock, 0, 36.0f),
        glowstone_dust(Items.glowstone_dust, 0, 7.5f),
        raw_fish(Items.fish, 0, 5.0f),
        raw_salmon(Items.fish, 1, 5.0f),
        clownfish(Items.fish, 2, 5.0f),
        pufferfish(Items.fish, 3, 5.0f),
        cooked_fish(Items.cooked_fished, 0, 7.0f),
        cooked_salmon(Items.cooked_fished, 1, 7.0f),
        ink(Items.dye, 0, 3.0f),
        rose_red(Items.dye, 1, 4.0f),
        cactus_green(Items.dye, 2, 4.0f),
        coco_beans(Items.dye, 3, 4.0f),
        lapis_lazuli(Items.dye, 4, 4.0f),
        purple_dye(Items.dye, 5, 4.0f),
        cyan_dye(Items.dye, 6, 4.0f),
        light_gray_dye(Items.dye, 7, 4.0f),
        gray_dye(Items.dye, 8, 4.0f),
        pink_dye(Items.dye, 9, 4.0f),
        lime_dye(Items.dye, 10, 4.0f),
        dandelion_yellow(Items.dye, 11, 4.0f),
        light_blue_dye(Items.dye, 12, 4.0f),
        magenta_dye(Items.dye, 13, 4.0f),
        orange_dye(Items.dye, 14, 4.0f),
        bone_meal(Items.dye, 15, 1.0f),
        bone(Items.bone, 0, 3.0f),
        sugar(Items.sugar, 0, 3.0f),
        cake(Items.cake, 0, 15.0f),
        cookie(Items.cookie, 0, 1.0f),
        map((Item)Items.filled_map, 0, 60.0f),
        shears((Item)Items.shears, 0, 8.0f),
        melon(Items.melon, 0, 1.5f),
        pumpkin_seeds(Items.pumpkin_seeds, 0, 2.0f),
        melon_seeds(Items.melon_seeds, 0, 2.0f),
        raw_beef(Items.beef, 0, 4.0f),
        steak(Items.cooked_beef, 0, 6.0f),
        raw_chicken(Items.chicken, 0, 4.0f),
        cooked_chicken(Items.cooked_chicken, 0, 6.0f),
        rotten_flesh(Items.rotten_flesh, 0, 0.5f),
        ender_pearl(Items.ender_pearl, 0, 80.0f),
        blaze_rod(Items.blaze_rod, 0, 30.0f),
        ghast_tear(Items.ghast_tear, 0, 80.0f),
        nether_wart(Items.nether_wart, 0, 32.0f),
        potion_speed((Item)Items.potionitem, 1, 30.0f),
        potion_slowness((Item)Items.potionitem, 2, 30.0f),
        potion_haste((Item)Items.potionitem, 3, 30.0f),
        potion_mining_fatigue((Item)Items.potionitem, 4, 30.0f),
        potion_strength((Item)Items.potionitem, 5, 30.0f),
        potion_instant_health((Item)Items.potionitem, 6, 30.0f),
        potion_instant_damage((Item)Items.potionitem, 7, 30.0f),
        potion_jump_boost((Item)Items.potionitem, 8, 30.0f),
        potion_nausea((Item)Items.potionitem, 9, 30.0f),
        potion_renegeration((Item)Items.potionitem, 10, 30.0f),
        potion_resistance((Item)Items.potionitem, 11, 30.0f),
        potion_fire_resistance((Item)Items.potionitem, 12, 30.0f),
        potion_water_breathing((Item)Items.potionitem, 13, 30.0f),
        potion_invisibility((Item)Items.potionitem, 14, 30.0f),
        potion_blindness((Item)Items.potionitem, 15, 30.0f),
        potion_night_vision((Item)Items.potionitem, 16, 30.0f),
        potion_hunger((Item)Items.potionitem, 17, 30.0f),
        potion_weakness((Item)Items.potionitem, 18, 30.0f),
        potion_poison((Item)Items.potionitem, 19, 30.0f),
        potion_wither((Item)Items.potionitem, 20, 30.0f),
        potion_health_boost((Item)Items.potionitem, 21, 30.0f),
        potion_absorption((Item)Items.potionitem, 22, 30.0f),
        potion_saturation((Item)Items.potionitem, 23, 30.0f),
        glass_bottle(Items.glass_bottle, 0, 9.0f),
        spider_eye(Items.spider_eye, 0, 3.0f),
        fermented_spider_eye(Items.fermented_spider_eye, 0, 11.0f),
        blaze_powder(Items.blaze_powder, 0, 30.0f),
        magma_cream(Items.magma_cream, 0, 20.0f),
        glistering_melon(Items.speckled_melon, 0, 11.0f),
        bottle_o_enchanting(Items.experience_bottle, 0, 20.0f),
        fire_charge(Items.fire_charge, 0, 13.0f),
        book_and_quill(Items.writable_book, 0, 15.0f),
        written_book(Items.written_book, 0, 25.0f),
        emerald(Items.emerald, 0, 72.0f),
        item_frame(Items.item_frame, 0, 5.0f),
        flower_pot(Items.flower_pot, 0, 13.0f),
        carrot(Items.carrot, 0, 3.0f),
        potato(Items.potato, 0, 3.0f),
        baked_potato(Items.baked_potato, 0, 5.0f),
        poisonous_potato(Items.poisonous_potato, 0, 3.0f),
        empty_map((Item)Items.map, 0, 44.0f),
        golden_carrot(Items.golden_carrot, 0, 11.0f),
        carrot_on_a_stick(Items.carrot_on_a_stick, 0, 4.0f),
        pumpkin_pie(Items.pumpkin_pie, 0, 8.0f),
        enchanted_book_protection((Item)Items.enchanted_book, 0, 80.0f),
        enchanted_book_fire_protection((Item)Items.enchanted_book, 1, 80.0f),
        enchanted_book_feather_falling((Item)Items.enchanted_book, 2, 80.0f),
        enchanted_book_blast_protection((Item)Items.enchanted_book, 3, 80.0f),
        enchanted_book_projectile_protection((Item)Items.enchanted_book, 4, 80.0f),
        enchanted_book_respiration((Item)Items.enchanted_book, 5, 80.0f),
        enchanted_book_aqua_affinity((Item)Items.enchanted_book, 6, 80.0f),
        enchanted_book_thorns((Item)Items.enchanted_book, 7, 80.0f),
        enchanted_book_depth_strider((Item)Items.enchanted_book, 8, 80.0f),
        enchanted_book_sharpness((Item)Items.enchanted_book, 16, 80.0f),
        enchanted_book_smite((Item)Items.enchanted_book, 17, 80.0f),
        enchanted_book_bane_of_arthropods((Item)Items.enchanted_book, 18, 80.0f),
        enchanted_book_knockback((Item)Items.enchanted_book, 19, 80.0f),
        enchanted_book_fire_aspect((Item)Items.enchanted_book, 20, 80.0f),
        enchanted_book_looting((Item)Items.enchanted_book, 21, 80.0f),
        enchanted_book_efficiency((Item)Items.enchanted_book, 32, 80.0f),
        enchanted_book_silk_touch((Item)Items.enchanted_book, 33, 80.0f),
        enchanted_book_unbreaking((Item)Items.enchanted_book, 34, 80.0f),
        enchanted_book_fortune((Item)Items.enchanted_book, 35, 80.0f),
        enchanted_book_power((Item)Items.enchanted_book, 48, 80.0f),
        enchanted_book_punch((Item)Items.enchanted_book, 49, 80.0f),
        enchanted_book_flame((Item)Items.enchanted_book, 50, 80.0f),
        enchanted_book_infinity((Item)Items.enchanted_book, 51, 80.0f),
        enchanted_book_luck_of_the_sea((Item)Items.enchanted_book, 61, 80.0f),
        enchanted_book_lure((Item)Items.enchanted_book, 62, 80.0f),
        nether_brick(Items.netherbrick, 0, 5.0f),
        quartz(Items.quartz, 0, 8.0f),
        iron_horse_armor(Items.iron_horse_armor, 0, 80.0f),
        golden_horse_armor(Items.golden_horse_armor, 0, 160.0f),
        diamond_horse_armor(Items.diamond_horse_armor, 0, 1200.0f),
        lead(Items.lead, 0, 6.0f);

        private final float defaultPrice;
        private float price;

        private EPrice(Block block, int metadataId, float price) {
            this(Item.getItemFromBlock((Block)block), metadataId, price);
        }

        private EPrice(Item item, int metadataId, float price) {
            this.defaultPrice = price;
            this.price = price;
            Int2ObjectLinkedOpenHashMap<IPrice> row = priceMap.get(item);
            if (row == null) {
                row = new Int2ObjectLinkedOpenHashMap<>();
                priceMap.put(item, row);
            }
            row.put(metadataId, this);
        }

        public float getDefaultPrice() {
            return this.defaultPrice;
        }

        @Override
        public float getPrice() {
            return this.price;
        }

        @Override
        public void setPrice(float price) {
            this.price = price;
        }
    }

    public static enum GPrice implements IItem
    {
        wool(Blocks.wool),
        dye(Items.dye),
        potionitem((Item)Items.potionitem),
        echantmentbook((Item)Items.enchanted_book);

        Item item;

        private GPrice(Block block) {
            this(Item.getItemFromBlock((Block)block));
        }

        private GPrice(Item item) {
            this.item = item;
        }

        public IItem[] getIPrices() {
            Int2ObjectLinkedOpenHashMap<IPrice> map = IPrice.priceMap.get(this.item);
            if (map == null) return new IItem[0];
            IItem[] prices = new IItem[map.size()];
            int index = 0;
            for (IPrice price : map.values()) {
                prices[index++] = (IItem)price;
            }
            return prices;
        }
    }

    public static interface IItem {
    }

    public static interface IPrice {
        // Linked maps preserve Guava HashBasedTable's row and metadata insertion order.
        public static final Object2ObjectLinkedOpenHashMap<Item, Int2ObjectLinkedOpenHashMap<IPrice>> priceMap =
                new Object2ObjectLinkedOpenHashMap<>();

        public String name();

        public float getPrice();

        public void setPrice(float var1);
    }
}
