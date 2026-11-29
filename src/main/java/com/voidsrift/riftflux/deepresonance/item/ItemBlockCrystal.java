package com.voidsrift.riftflux.deepresonance.item;

import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** Crystal item: damage is the colour, the tag holds strength/power/efficiency/purity (percent) and the star flag. */
public class ItemBlockCrystal extends ItemBlock {
    public ItemBlockCrystal(Block block) {
        super(block);
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public int getMetadata(int damage) {
        return 0;
    }

    /** The crystal grows away from the clicked face: floor, ceiling (upside down) or wall. */
    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, net.minecraft.world.World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ, int metadata) {
        if (!super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata)) {
            return false;
        }
        TileCrystal crystal = TileCrystal.at(world, x, y, z);
        if (crystal != null) {
            crystal.setFacing(side);
            crystal.setColor(stack.getItemDamage());
        }
        return true;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String name = DRColor.isNatural(stack.getItemDamage())
                ? StatCollector.translateToLocal("tile.riftflux.deepresonance.crystal.natural.name")
                : StatCollector.translateToLocalFormatted("tile.riftflux.deepresonance.crystal.name", DRColor.localizedName(stack.getItemDamage()));
        return stack.getTagCompound() != null && stack.getTagCompound().getFloat("strength") > 100.0F
                ? StatCollector.translateToLocalFormatted("riftflux.deepresonance.crystal.overcharged", name) : name;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return DRColor.tint(stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        NBTTagCompound tag = stack.getTagCompound();
        float power = tag == null ? 100.0F : tag.getFloat("power");
        list.add(StatCollector.translateToLocal(power > TileCrystal.MIN_POWER
                ? "riftflux.deepresonance.crystal.charged" : "riftflux.deepresonance.crystal.depleted"));
        if (tag != null) {
            list.add(EnumChatFormatting.GREEN + StatCollector.translateToLocalFormatted("riftflux.deepresonance.crystal.stats",
                    format(tag.getFloat("strength")), format(tag.getFloat("efficiency")), format(tag.getFloat("purity"))));
            list.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocalFormatted("riftflux.deepresonance.crystal.power",
                    format(power)));
            if (tag.getBoolean("starry")) {
                list.add(EnumChatFormatting.LIGHT_PURPLE + StatCollector.translateToLocal("riftflux.deepresonance.crystal.starry"));
            }
        }
    }

    private static String format(float value) {
        return String.format("%.2f", value);
    }
}
