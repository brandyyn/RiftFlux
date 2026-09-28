package com.voidsrift.riftflux.morecreeps.client.particle;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;

/**
 * Items-atlas sprites for the 1.2.5 particle {@code part} values. Accepted values:
 * <ul>
 * <li>0-8 and {@link CreepsParticleParts} 256-264: the mod's own sprites in 1.2.5 declaration order (bubble,
 * white, red, black, yellow, blue, shrink, barf, skull), stitched by {@code MoreCreepsClientEvents};</li>
 * <li>9-111: the 1.2.5 {@code /gui/items.png} slot ({@code row * 16 + column}), drawn with the vanilla item that
 * occupied it (13 sugar and 14 snowball for white smoke, 16 leather tunic for dirt, 24 feather, 25 wheat...);</li>
 * <li>{@link #LEGACY_OFFSET} + 0-8: those low 1.2.5 item slots (4 = gold helmet, the Bum's pee).</li>
 * </ul>
 * Anything else (random confetti and atom indices landing on empty slots) is a dye colour picked by the value.
 */
@SideOnly(Side.CLIENT)
public final class CreepsParticleSprites {
    private static final String[] CUSTOM_NAMES = {
            "bubble", "smoke", "red", "black", "yellow", "partblue", "partshrink", "partbarf", "partskull"
    };
    private static final IIcon[] CUSTOM = new IIcon[CUSTOM_NAMES.length];

    /** 1.2.5 items.png slots 0-111; null where the slot was empty (armour slot outlines, unused cells). */
    private static final Item[] LEGACY_ITEMS = new Item[112];
    private static final int[] LEGACY_META = new int[112];

    static {
        Item[] row0 = {Items.leather_helmet, Items.chainmail_helmet, Items.iron_helmet, Items.diamond_helmet,
                Items.golden_helmet, Items.flint_and_steel, Items.flint, Items.coal, Items.string, Items.wheat_seeds,
                Items.apple, Items.golden_apple, Items.egg, Items.sugar, Items.snowball, null};
        Item[] row1 = {Items.leather_chestplate, Items.chainmail_chestplate, Items.iron_chestplate,
                Items.diamond_chestplate, Items.golden_chestplate, Items.bow, Items.brick, Items.iron_ingot,
                Items.feather, Items.wheat, Items.painting, Items.reeds, Items.bone, Items.cake, Items.slime_ball, null};
        Item[] row2 = {Items.leather_leggings, Items.chainmail_leggings, Items.iron_leggings, Items.diamond_leggings,
                Items.golden_leggings, Items.arrow, null, Items.gold_ingot, Items.gunpowder, Items.bread, Items.sign,
                Items.wooden_door, Items.iron_door, Items.bed, Items.fire_charge, null};
        Item[] row3 = {Items.leather_boots, Items.chainmail_boots, Items.iron_boots, Items.diamond_boots,
                Items.golden_boots, Items.stick, Items.compass, Items.diamond, Items.redstone, Items.clay_ball,
                Items.paper, Items.book, Items.filled_map, Items.pumpkin_seeds, Items.melon_seeds, null};
        Item[] row4 = {Items.wooden_sword, Items.stone_sword, Items.iron_sword, Items.diamond_sword,
                Items.golden_sword, Items.fishing_rod, Items.clock, Items.bowl, Items.mushroom_stew,
                Items.glowstone_dust, Items.bucket, Items.water_bucket, Items.lava_bucket, Items.milk_bucket,
                Items.dye, Items.dye};
        Item[] row5 = {Items.wooden_shovel, Items.stone_shovel, Items.iron_shovel, Items.diamond_shovel,
                Items.golden_shovel, Items.fishing_rod, Items.repeater, Items.porkchop, Items.cooked_porkchop,
                Items.fish, Items.cooked_fished, Items.rotten_flesh, Items.cookie, Items.shears, Items.dye, Items.dye};
        Item[] row6 = {Items.wooden_pickaxe, Items.stone_pickaxe, Items.iron_pickaxe, Items.diamond_pickaxe,
                Items.golden_pickaxe, Items.bow, Items.bow, Items.leather, Items.saddle, Items.beef, Items.cooked_beef,
                Items.ender_pearl, Items.blaze_rod, Items.melon, Items.dye, Items.dye};
        Item[][] rows = {row0, row1, row2, row3, row4, row5, row6};
        for (int r = 0; r < rows.length; r++) {
            System.arraycopy(rows[r], 0, LEGACY_ITEMS, r * 16, 16);
        }
        // 1.2.5 dye icons ran down columns 14-15: index 78 + (meta % 8) * 16 + meta / 8.
        LEGACY_META[78] = 0;
        LEGACY_META[79] = 8;
        LEGACY_META[94] = 1;
        LEGACY_META[95] = 9;
        LEGACY_META[110] = 2;
        LEGACY_META[111] = 10;
    }

    /** Added to a 1.2.5 items.png slot 0-8 to address the item instead of the mod sprite of the same number. */
    public static final int LEGACY_OFFSET = 1000;

    private CreepsParticleSprites() {
    }

    /** Called from {@code TextureStitchEvent.Pre} for the items atlas. */
    public static void registerIcons(IIconRegister register) {
        for (int i = 0; i < CUSTOM_NAMES.length; i++) {
            CUSTOM[i] = register.registerIcon(MoreCreeps.prefix(CUSTOM_NAMES[i]));
        }
    }

    /**
     * Sprite for a 1.2.5 {@code part} value. Empty or unknown 1.2.5 slots (random confetti and atom indices can
     * land on them) use a dye colour picked by the index, so every particle stays visible and colourful.
     */
    public static IIcon get(int part) {
        if (part >= CreepsParticleParts.BUBBLE && part < CreepsParticleParts.BUBBLE + CUSTOM.length) {
            return CUSTOM[part - CreepsParticleParts.BUBBLE];
        }
        if (part >= 0 && part < CUSTOM.length) {
            return CUSTOM[part];
        }
        if (part >= LEGACY_OFFSET && part < LEGACY_OFFSET + CUSTOM.length) {
            part -= LEGACY_OFFSET;
        }
        if (part >= 0 && part < LEGACY_ITEMS.length && LEGACY_ITEMS[part] != null) {
            return LEGACY_ITEMS[part].getIconFromDamage(LEGACY_META[part]);
        }
        return Items.dye.getIconFromDamage((part & 0x7FFFFFFF) % 16);
    }
}
