package com.voidsrift.riftflux.vortex.hellforge;

import com.voidsrift.riftflux.optimization.ItemDropSpreadController;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import java.util.Random;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import rpgInventory.block.te.TEMold;

/** Hellforge block owned by the Vortex module. */
public class BlockHellForge extends BlockContainer {
    private final Random dropRandom = new Random();

    public BlockHellForge() {
        super(Material.rock);
        setBlockName("hellforge");
        setBlockTextureName("riftflux:hellforge");
        setStepSound(soundTypeStone);
        setHardness(3.5F);
        setResistance(17.5F);
        setLightOpacity(0);
        setLightLevel(0.875F);
        setCreativeTab(CreativeTabs.tabDecorations);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.8F, 1.0F);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (placer == null) {
            return;
        }
        switch (MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3) {
            case 0:
                world.setBlockMetadataWithNotify(x, y, z, 2, 2);
                break;
            case 1:
                world.setBlockMetadataWithNotify(x, y, z, 5, 2);
                break;
            case 2:
                world.setBlockMetadataWithNotify(x, y, z, 3, 2);
                break;
            default:
                world.setBlockMetadataWithNotify(x, y, z, 4, 2);
                break;
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityHellForge();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        FMLNetworkHandler.openGui(player, riftflux.instance, HellforgeContent.GUI_ID, world, x, y, z);
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, net.minecraft.block.Block block, int metadata) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!world.isRemote && tile instanceof TEMold) {
            TEMold forge = (TEMold) tile;
            for (int slot = 0; slot < forge.getSizeInventory(); ++slot) {
                ItemStack stored = forge.getStackInSlot(slot);
                if (stored == null) {
                    continue;
                }
                ItemStack dropped = stored.copy();
                forge.setInventorySlotContents(slot, null);
                EntityItem entity = new EntityItem(
                        world,
                        x + 0.1F + ItemDropSpreadController.compressHorizontalRandom(dropRandom.nextFloat()) * 0.8F,
                        y + 0.1F + ItemDropSpreadController.compressVerticalRandom(dropRandom.nextFloat()) * 0.8F,
                        z + 0.1F + ItemDropSpreadController.compressHorizontalRandom(dropRandom.nextFloat()) * 0.8F,
                        dropped
                );
                if (stored.hasTagCompound()) {
                    entity.getEntityItem().setTagCompound((NBTTagCompound) stored.getTagCompound().copy());
                }
                entity.motionX = dropRandom.nextGaussian() * 0.05D;
                entity.motionY = dropRandom.nextGaussian() * 0.05D + 0.2D;
                entity.motionZ = dropRandom.nextGaussian() * 0.05D;
                ItemDropSpreadController.applyBlockDropMotion(entity);
                world.spawnEntityInWorld((Entity) entity);
            }
        }
        super.breakBlock(world, x, y, z, block, metadata);
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TEMold) || !((TEMold) tile).isActive()) {
            return;
        }
        int facing = world.getBlockMetadata(x, y, z);
        double px = x + 0.5D;
        double py = y + 0.48D + random.nextFloat() * 0.22D;
        double pz = z + 0.5D;
        double sideOffset = random.nextFloat() * 0.6D - 0.3D;
        if (facing == 4) {
            px -= 0.34D;
        } else if (facing == 5) {
            px += 0.34D;
        } else if (facing == 2) {
            pz -= 0.34D;
        } else {
            pz += 0.34D;
        }
        if (facing == 4 || facing == 5) {
            pz += sideOffset;
        } else {
            px += sideOffset;
        }
        world.spawnParticle("smoke", px, py, pz, 0.0D, 0.0D, 0.0D);
        world.spawnParticle("flame", px, py, pz, 0.0D, 0.0D, 0.0D);
    }
}
