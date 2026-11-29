package com.voidsrift.riftflux.minecart.item;

import com.voidsrift.riftflux.minecart.entity.EntityRailRoller;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.minecart.CartLooks;
import com.voidsrift.riftflux.minecart.MinecartConfig;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

/** Places a Rail Roller on any block, like a boat. Metadata 1 is the faster Powered Rail Roller. */
public class ItemRailRoller extends Item {
    /** Speed tooltip lines per variant, built once: speeds only change on restart. */
    @SideOnly(Side.CLIENT)
    private String[] speedLines;

    public ItemRailRoller() {
        setUnlocalizedName("riftflux.rail_roller");
        setTextureName("riftflux:minecart/rail_roller");
        setMaxStackSize(1);
        setHasSubtypes(true);
        setCreativeTab(CreativeTabs.tabTransport);
    }

    public static boolean isPowered(ItemStack stack) {
        return stack.getItemDamage() == 1;
    }

    /** Whether this variant is turned on in the config. */
    private static boolean isEnabled(ItemStack stack) {
        return isPowered(stack) ? MinecartConfig.enablePoweredRailRoller : MinecartConfig.enableRailRoller;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return isPowered(stack) ? "item.riftflux.powered_rail_roller" : super.getUnlocalizedName(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        if (MinecartConfig.enableRailRoller) {
            list.add(new ItemStack(item, 1, 0));
        }
        if (MinecartConfig.enablePoweredRailRoller) {
            list.add(new ItemStack(item, 1, 1));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        if (speedLines == null) {
            speedLines = new String[]{speedLine(MinecartConfig.railRollerSpeed), speedLine(MinecartConfig.poweredRailRollerSpeed)};
        }
        list.add(speedLines[isPowered(stack) ? 1 : 0]);
        CartLooks.addTooltip(stack, list);
    }

    @SideOnly(Side.CLIENT)
    private static String speedLine(float speed) {
        String formatted = speed == Math.rint(speed) ? Integer.toString((int) speed) : String.format("%.1f", speed);
        return EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("riftflux.minecart.tooltip.speed", formatted);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hitX, float hitY, float hitZ) {
        if (side != 1 || !isEnabled(stack)) {
            // Only on top of a block, so the wheel has ground to stand on.
            return false;
        }
        if (!world.isRemote) {
            EntityRailRoller roller = new EntityRailRoller(world, x + 0.5D, y + 1.0D, z + 0.5D, isPowered(stack));
            roller.rotationYaw = player.rotationYaw;
            if (!world.getCollidingBoundingBoxes(roller, roller.boundingBox.contract(0.1D, 0.1D, 0.1D)).isEmpty()) {
                return false;
            }
            if (stack.hasTagCompound() && stack.getTagCompound().hasKey(EntityRailRoller.GHOST_ITEM_TAG)) {
                // Before spawning, so the spawn data already carries the look.
                roller.setGhost(true, stack.getTagCompound().getInteger(EntityRailRoller.GHOST_ITEM_TAG));
            }
            world.spawnEntityInWorld(roller);
            CartLooks.apply(roller.addCart(), CartLooks.read(stack));
            if (!player.capabilities.isCreativeMode) {
                --stack.stackSize;
            }
        }
        return true;
    }
}
