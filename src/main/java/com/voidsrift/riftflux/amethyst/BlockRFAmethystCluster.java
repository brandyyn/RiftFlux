package com.voidsrift.riftflux.amethyst;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Amethyst buds and clusters of one colour (ported from Et Futurum Requiem). Pair 0 holds the small (metadata 0-5) and
 * medium (6-11) buds, pair 1 the large bud (0-5) and the cluster (6-11); metadata % 6 is the facing. One block per
 * colour and pair because facing and stage already use the metadata.
 */
public class BlockRFAmethystCluster extends Block {
    final int pair;
    final int color;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockRFAmethystCluster(int pair, int color) {
        super(Material.glass);
        this.pair = pair;
        this.color = color;
        setHardness(1.5F);
        setResistance(1.5F);
        setStepSound(pair == 0 ? AmethystSounds.BUD : AmethystSounds.CLUSTER);
        setHarvestLevel("pickaxe", 0);
        // Base light value 1; getLightValue adds the stage (small 1, medium 2, large 4, cluster 5), as in Et Futurum.
        setLightLevel(0.07F);
        setCreativeTab(CreativeTabs.tabDecorations);
    }

    public int getColor() {
        return color;
    }

    /** Stage 0 small bud, 1 medium bud, 2 large bud, 3 cluster. */
    public static int stage(int pair, int meta) {
        return pair * 2 + (meta < 6 ? 0 : 1);
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return getLightValue() + pair * 3 + world.getBlockMetadata(x, y, z) / 6;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return AmethystContent.shard;
    }

    @Override
    public int damageDropped(int meta) {
        return color;
    }

    @Override
    public int quantityDropped(int meta, int fortune, Random random) {
        if (pair != 1 || meta < 6) {
            return 0;
        }
        boolean pickaxe = harvestingWithPickaxe();
        int drop = pickaxe ? 4 : 2;
        if (fortune > 0 && pickaxe && random.nextInt(2 + fortune) == 0) {
            drop += 4 * fortune;
        }
        return drop;
    }

    private boolean harvestingWithPickaxe() {
        EntityPlayer player = harvesters.get();
        ItemStack held = player == null ? null : player.getCurrentEquippedItem();
        return held != null && held.getItem().getToolClasses(held).contains("pickaxe");
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(Item.getItemFromBlock(this), 1, meta < 6 ? 0 : 6);
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) < 6 ? 0 : 6;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side + meta;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        return AmethystRecolor.apply(world, x, y, z, player);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return AxisAlignedBB.getBoundingBox(x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        float height = (meta < 6 ? 0.125F : 0.1875F) + (pair == 1 ? 0.1875F : 0.0625F);
        float inset = meta < 6 && pair == 0 ? 0.25F : 0.1875F;
        if (meta >= 6 && pair == 1) {
            height += 0.0625F;
        }
        switch (meta % 6) {
            case 0:
                setBlockBounds(inset, 1.0F - height, inset, 1.0F - inset, 1.0F, 1.0F - inset);
                break;
            case 1:
                setBlockBounds(inset, 0.0F, inset, 1.0F - inset, height, 1.0F - inset);
                break;
            case 2:
                setBlockBounds(inset, inset, 1.0F - height, 1.0F - inset, 1.0F - inset, 1.0F);
                break;
            case 3:
                setBlockBounds(inset, inset, 0.0F, 1.0F - inset, 1.0F - inset, height);
                break;
            case 4:
                setBlockBounds(1.0F - height, inset, inset, 1.0F, 1.0F - inset, 1.0F - inset);
                break;
            default:
                setBlockBounds(0.0F, inset, inset, height, 1.0F - inset, 1.0F - inset);
                break;
        }
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canBlockStay(world, x, y, z)) {
            dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return canPlaceBlockOnSide(world, x, y, z, world.getBlockMetadata(x, y, z) % 6);
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        ForgeDirection dir = ForgeDirection.getOrientation(side);
        int ox = x - dir.offsetX;
        int oy = y - dir.offsetY;
        int oz = z - dir.offsetZ;
        return world.getBlock(ox, oy, oz).isSideSolid(world, ox, oy, oz, dir);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return AmethystContent.clusterRenderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        String suffix = AmethystColor.isNatural(color) ? "" : "_grey";
        icons = new IIcon[2];
        icons[0] = register.registerIcon("riftflux:amethyst/" + (pair == 0 ? "small_amethyst_bud" : "large_amethyst_bud") + suffix);
        icons[1] = register.registerIcon("riftflux:amethyst/" + (pair == 0 ? "medium_amethyst_bud" : "amethyst_cluster") + suffix);
        blockIcon = icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icons[meta < 6 ? 0 : 1];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int meta) {
        return AmethystColor.tint(color);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return AmethystColor.tint(color);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 6));
    }
}
