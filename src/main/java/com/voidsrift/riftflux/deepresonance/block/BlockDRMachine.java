package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.tile.TileDRInventory;
import java.util.concurrent.Callable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Orientable machine. Metadata bits 0-1 hold the horizontal facing (or bits 0-2 the full facing when {@code full}),
 * bit 2 the active/powered state of horizontal machines. The front shows {@code frontOn} while active.
 */
public class BlockDRMachine extends BlockDRTile {
    private final Callable<TileEntity> factory;
    private final String frontOff;
    private final String frontOn;
    private final String sideName;
    private final boolean full;
    private final boolean gui;
    protected IIcon iconFrontOff;
    protected IIcon iconFrontOn;
    protected IIcon iconSide;
    protected IIcon iconTop;
    protected IIcon iconBottom;

    public BlockDRMachine(Callable<TileEntity> factory, String frontOff, String frontOn, String sideName, boolean full, boolean gui) {
        super(Material.iron);
        this.factory = factory;
        this.frontOff = frontOff;
        this.frontOn = frontOn;
        this.sideName = sideName;
        this.full = full;
        this.gui = gui;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        try {
            return factory.call();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int meta;
        if (full) {
            meta = net.minecraft.block.BlockPistonBase.determineOrientation(world, x, y, z, placer);
        } else {
            int rot = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
            // The front faces the player; meta indexes {north, south, west, east}.
            meta = rot == 0 ? 0 : rot == 1 ? 3 : rot == 2 ? 1 : 2;
        }
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        if (!gui || player.isSneaking()) {
            return false;
        }
        if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileDRInventory) {
            player.openGui(com.voidsrift.riftflux.riftflux.instance, DeepResonanceContent.GUI_ID, world, x, y, z);
        }
        return true;
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        iconFrontOff = reg.registerIcon(DeepResonanceContent.tex(frontOff));
        iconFrontOn = frontOn == null ? iconFrontOff : reg.registerIcon(DeepResonanceContent.tex(frontOn));
        iconSide = reg.registerIcon(DeepResonanceContent.tex(sideName));
        iconTop = reg.registerIcon(DeepResonanceContent.tex("machineTop"));
        iconBottom = reg.registerIcon(DeepResonanceContent.tex("machineBottom"));
    }

    protected ForgeDirection front(int meta) {
        return full ? DeepResonanceContent.facingFull(meta) : DeepResonanceContent.facing(meta);
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        ForgeDirection front = front(meta);
        if (side == front.ordinal()) {
            return !full && (meta & 4) != 0 ? iconFrontOn : iconFrontOff;
        }
        if (side == 1) {
            return iconTop;
        }
        if (side == 0) {
            return iconBottom;
        }
        return sideIcon(meta);
    }

    protected IIcon sideIcon(int meta) {
        return iconSide;
    }
}
