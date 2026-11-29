package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.generator.GeneratorNetwork;
import com.voidsrift.riftflux.deepresonance.generator.TileGenerator;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * Generator block. Metadata: bit 0 running, bit 1 generator above, bit 2 generator below (selects the stacked side
 * texture). A broken block carries its share of the network energy in the item.
 */
public class BlockGenerator extends BlockDRTile {
    private final IIcon[] icons = new IIcon[8];
    private IIcon iconEnds;

    public BlockGenerator() {
        super(Material.iron);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileGenerator();
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        iconEnds = reg.registerIcon(DeepResonanceContent.tex("machineBase"));
        String[] shapes = {"Full", "Bottom", "Top", "Middle"};
        for (int shape = 0; shape < 4; shape++) {
            for (int on = 0; on < 2; on++) {
                icons[(shape << 1) | on] = reg.registerIcon(DeepResonanceContent.tex("generatorSide" + shapes[shape] + (on == 0 ? "Off" : "On")));
            }
        }
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return side < 2 ? iconEnds : icons[meta & 7];
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    private void updateMeta(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z) & TileGenerator.META_ON;
        if (world.getBlock(x, y + 1, z) == this) {
            meta |= TileGenerator.META_HAS_UPPER;
        }
        if (world.getBlock(x, y - 1, z) == this) {
            meta |= TileGenerator.META_HAS_LOWER;
        }
        if (meta != world.getBlockMetadata(x, y, z)) {
            world.setBlockMetadataWithNotify(x, y, z, meta, 2);
        }
    }

    private void updateStack(World world, int x, int y, int z) {
        updateMeta(world, x, y, z);
        if (world.getBlock(x, y + 1, z) == this) {
            updateMeta(world, x, y + 1, z);
        }
        if (world.getBlock(x, y - 1, z) == this) {
            updateMeta(world, x, y - 1, z);
        }
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (world.isRemote) {
            return;
        }
        updateStack(world, x, y, z);
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileGenerator) {
            TileGenerator generator = (TileGenerator) te;
            generator.addBlockToNetwork();
            GeneratorNetwork.Network network = generator.getNetwork();
            if (network != null && stack.getTagCompound() != null) {
                network.energy += stack.getTagCompound().getInteger("energy");
                GeneratorNetwork.get(world).markDirty();
            }
        }
    }

    private static int share(TileEntity te) {
        GeneratorNetwork.Network network = te instanceof TileGenerator ? ((TileGenerator) te).getNetwork() : null;
        return network == null || network.generatorBlocks <= 0 ? 0 : network.energy / network.generatorBlocks;
    }

    @Override
    protected void addDrops(World world, int x, int y, int z, int meta, TileEntity te, ArrayList<ItemStack> drops) {
        ItemStack stack = new ItemStack(this);
        int energy = world.isRemote ? 0 : share(te);
        if (energy > 0) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("energy", energy);
            stack.setTagCompound(tag);
        }
        drops.add(stack);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote) {
            TileEntity te = world.getTileEntity(x, y, z);
            if (te instanceof TileGenerator) {
                GeneratorNetwork.Network network = ((TileGenerator) te).getNetwork();
                if (network != null) {
                    network.energy -= share(te);
                }
                ((TileGenerator) te).removeBlockFromNetwork();
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
        if (!world.isRemote) {
            if (world.getBlock(x, y + 1, z) == this) {
                updateMeta(world, x, y + 1, z);
            }
            if (world.getBlock(x, y - 1, z) == this) {
                updateMeta(world, x, y - 1, z);
            }
        }
    }
}
