package com.voidsrift.riftflux.compat.waila;

import java.util.List;

import com.voidsrift.riftflux.legendgear.StarryBlockHelper;
import com.voidsrift.riftflux.legendgear.client.ClientStarryBlockState;
import com.voidsrift.riftflux.sparklestone.SparkleBlockHelper;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/** Supplies Waila with the NBT-backed stack needed to render block overlays. */
@SideOnly(Side.CLIENT)
public final class StarryOverlayWailaProvider implements IWailaDataProvider {
    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        if (accessor == null || accessor.getTileEntity() != null) {
            return null;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        World world = minecraft.theWorld;
        if (world == null || world.provider == null) {
            return null;
        }
        MovingObjectPosition position = minecraft.objectMouseOver;
        if (position == null
                || position.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return null;
        }

        int x = position.blockX;
        int y = position.blockY;
        int z = position.blockZ;
        int dimension = world.provider.dimensionId;
        Block block = world.getBlock(x, y, z);
        if (block == null) {
            return null;
        }
        ItemStack stack = baseStack(block, world.getBlockMetadata(x, y, z));
        if (stack == null) {
            return null;
        }

        if (ClientStarryBlockState.containsSparkle(dimension, x, y, z)) {
            return SparkleBlockHelper.make(
                    stack,
                    ClientStarryBlockState.getSparkleTint(dimension, x, y, z),
                    ClientStarryBlockState.getSparkleVisualSeed(dimension, x, y, z)
            );
        }

        if (ClientStarryBlockState.contains(dimension, x, y, z)) {
            return StarryBlockHelper.makeStarry(
                    stack,
                    ClientStarryBlockState.getTint(dimension, x, y, z)
            );
        }

        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
                                     IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
                                     IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public List<String> getWailaTail(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
                                     IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, net.minecraft.tileentity.TileEntity tile,
                                     NBTTagCompound tag, World world, int x, int y, int z) {
        return tag;
    }

    private static ItemStack baseStack(Block block, int metadata) {
        Item item = Item.getItemFromBlock(block);
        return item == null ? null : new ItemStack(item, 1, metadata);
    }
}
