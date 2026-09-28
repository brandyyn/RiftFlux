package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/**
 * Icon-only item for the 1.2.5 achievement page and the creative tab (1.2.5 {@code CREEPSItemAchievements}).
 * Not in any creative tab; one metadata value per icon.
 */
public class ItemAchievementIcon extends Item {
    public static final int FLOOB = 0;
    public static final int HELL = 1;
    public static final int PIG = 2;
    public static final int PYRAMID = 3;
    public static final int ROCK_MONSTER = 4;
    public static final int BUBBLE = 5;
    public static final int HOTDOG = 6;
    public static final int CAMEL = 7;
    public static final int ZEBRA = 8;
    public static final int NON_SWIMMER = 9;
    public static final int CAVEMAN = 10;
    public static final int HORSE = 11;

    private static final String[] TEXTURES = {
            "a-floob", "a-hell", "a-pig", "a-pyramid", "a-rockmonster", "a-bubble",
            "a-hotdog1", "a-camel", "a-zebra", "a-nonswimmer", "a-caveman", "a-horse"
    };

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemAchievementIcon() {
        setHasSubtypes(true);
        setMaxDamage(0);
        setUnlocalizedName(MoreCreeps.MODID + ".achievement_icon");
    }

    public static ItemStack stack(int icon) {
        return new ItemStack(CreepsItems.achievementIcon, 1, icon);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return icons[damage >= 0 && damage < icons.length ? damage : 0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[TEXTURES.length];
        for (int i = 0; i < TEXTURES.length; i++) {
            icons[i] = register.registerIcon(MoreCreeps.prefix(TEXTURES[i]));
        }
    }
}
