package com.voidsrift.riftflux.minecart.pattern;

import com.voidsrift.riftflux.minecart.pattern.client.PatternTextures;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import java.util.List;

/** A Pattern Sticker: a cut pattern with a primary (paint) and secondary (pattern) colour, applied to a cart by sneak-clicking. */
public class ItemPatternSticker extends Item {
    private static final String TAG_PATTERN = "pattern";
    private static final String TAG_PRIMARY = "primaryColor";
    private static final String TAG_SECONDARY = "secondaryColor";
    /** Paint colour of a sticker that leaves the cart's paint as it is. */
    public static final int KEEP_PAINT = -1;
    /** Pattern colour of a sticker cut without a dye: the grey the Pattern Press previews. */
    public static final int DEFAULT_PATTERN_COLOR = 8;

    @SideOnly(Side.CLIENT)
    private IIcon[] passIcons;

    public ItemPatternSticker() {
        setUnlocalizedName("riftflux.pattern_sticker");
        setMaxStackSize(4);
        setCreativeTab(CreativeTabs.tabTransport);
    }

    public static ItemStack create(Item item, String pattern, int primary, int secondary) {
        ItemStack stack = new ItemStack(item);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(TAG_PATTERN, pattern == null ? "" : pattern);
        tag.setInteger(TAG_PRIMARY, primary < 0 ? KEEP_PAINT : primary & 15);
        // -1: cut without a dye; it shows white and applies the default grey.
        tag.setInteger(TAG_SECONDARY, secondary < 0 ? -1 : secondary & 15);
        stack.setTagCompound(tag);
        return stack;
    }

    /** A fresh, undyed sticker that keeps the cart's paint. */
    public static ItemStack create(Item item, String pattern) {
        return create(item, pattern, KEEP_PAINT, -1);
    }

    public static String getPattern(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag == null ? "" : tag.getString(TAG_PATTERN);
    }

    /** Paint colour the sticker applies, or {@link #KEEP_PAINT}. */
    public static int getPrimaryColor(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(TAG_PRIMARY)) {
            return KEEP_PAINT;
        }
        int color = tag.getInteger(TAG_PRIMARY);
        return color < 0 ? KEEP_PAINT : color & 15;
    }

    public static int getSecondaryColor(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return isPatternDyed(stack) ? stack.getTagCompound().getInteger(TAG_SECONDARY) & 15 : DEFAULT_PATTERN_COLOR;
    }

    /** False for a sticker cut without a dye. */
    public static boolean isPatternDyed(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey(TAG_SECONDARY) && tag.getInteger(TAG_SECONDARY) >= 0;
    }

    /** True for a freshly cut, undyed sticker of the given pattern, which stacks with new copies. */
    public static boolean isUndyed(ItemStack stack, String pattern) {
        return pattern.equals(getPattern(stack)) && getPrimaryColor(stack) == KEEP_PAINT && !isPatternDyed(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        // One entry: stickers carry their pattern and colours, and are cut at the Pattern Press.
        list.add(new ItemStack(item));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (stack.getTagCompound() == null) {
            tooltip.add(StatCollector.translateToLocal("riftflux.pattern.blank"));
            return;
        }
        tooltip.add(StatCollector.translateToLocalFormatted("riftflux.pattern.tooltip.pattern",
                PatternTextures.displayName(getPattern(stack))));
        int paint = getPrimaryColor(stack);
        if (paint != KEEP_PAINT) {
            // Only stickers crafted with a paint dye repaint the cart; the rest leave its paint alone.
            tooltip.add(StatCollector.translateToLocalFormatted("riftflux.pattern.tooltip.primary", PatternColors.colorName(paint)));
        }
        tooltip.add(StatCollector.translateToLocalFormatted("riftflux.pattern.tooltip.secondary",
                PatternColors.colorName(getSecondaryColor(stack))));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        passIcons = new IIcon[]{
                register.registerIcon("riftflux:minecart/sticker_primary"),
                register.registerIcon("riftflux:minecart/sticker_secondary"),
                register.registerIcon("riftflux:minecart/sticker_blank")
        };
        itemIcon = passIcons[2];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    public int getRenderPasses(int metadata) {
        return 3;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return passIcons[Math.min(pass, 2)];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        if (pass == 0) {
            return PatternColors.rgb(getPrimaryColor(stack));
        }
        if (pass == 1) {
            // Undyed stickers keep the plain white texture.
            return isPatternDyed(stack) ? PatternColors.rgb(getSecondaryColor(stack)) : 0xFFFFFF;
        }
        return 0xFFFFFF;
    }
}
