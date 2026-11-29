package net.nmccoy.legendgear.legacy.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.BlockBush;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemShears;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityBomb;

public class BlockBombFlower extends BlockBush implements IShearable {
    /** Positions harvested intact, per dimension (packed coordinates; entries are consumed on the drop). */
    private static final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D> INTACT_HARVESTS =
            new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D>();
    @SideOnly(Side.CLIENT)
    private IIcon bombFlowerIcon;
    @SideOnly(Side.CLIENT)
    private IIcon bombFlowerSpentIcon;

    public BlockBombFlower(int par1, Material par2Material) {
        super(par2Material);
        this.setTickRandomly(true);
        this.setCreativeTab(LegendGear.creativeTab);
        this.setBlockName("bombFlower");
        this.setStepSound(soundTypeGrass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.bombFlowerIcon = register.registerIcon("legendgear:bomb_flower");
        this.bombFlowerSpentIcon = register.registerIcon("legendgear:bomb_flower_spent");
        this.blockIcon = this.bombFlowerIcon;
    }

    @Override
    public IIcon getIcon(int side, int metadata) {
        return metadata == 1 ? this.bombFlowerSpentIcon : this.bombFlowerIcon;
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 1 ? 1.0f : 0.0f;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) == 1) {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 3.0f / 16.0f, 1.0f);
        } else {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 14.0f / 16.0f, 1.0f);
        }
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
        return 1;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        if (!this.hasOpenAirAbove(world, x, y, z)) {
            return false;
        }

        net.minecraft.block.Block support = world.getBlock(x, y - 1, z);
        if (!this.hasValidSupportBlock(support)) {
            return false;
        }

        if (LegendGear.bombFlowerPlaceAnywhere) {
            return true;
        }
        return this.hasAdjacentLava(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, net.minecraft.block.Block neighbor) {
        super.onNeighborBlockChange(world, x, y, z, neighbor);
        this.checkFlowerChange(world, x, y, z);
    }

    protected final void checkFlowerChange(World world, int x, int y, int z) {
        if (!this.canBlockStay(world, x, y, z)) {
            if (!world.isRemote && world.getBlockMetadata(x, y, z) == 0) {
                EntityBomb bomb = new EntityBomb(world, x + 0.5, y + 0.5, z + 0.5, EntityBomb.getConfiguredLongFuseTime());
                bomb.fuse -= world.rand.nextInt(5);
                bomb.motionY = 0.1;
                bomb.markNoInterpolation();
                world.spawnEntityInWorld(bomb);
            }
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int meta) {
        if (consumeIntactHarvest(world, x, y, z)) {
            return;
        }
        if (meta == 0) {
            world.setBlock(x, y, z, this, 1, 3);
            if (!world.isRemote) {
                EntityBomb bomb = new EntityBomb(world, x + 0.5, y + 0.5, z + 0.5, EntityBomb.getConfiguredLongFuseTime());
                bomb.fuse -= world.rand.nextInt(5);
                bomb.motionY = 0.1;
                bomb.markNoInterpolation();
                world.spawnEntityInWorld(bomb);
            }
        }
    }

    @Override
    public void onBlockDestroyedByExplosion(World world, int x, int y, int z, net.minecraft.world.Explosion explosion) {
        if (world.getBlockMetadata(x, y, z) == 0) {
            world.setBlock(x, y, z, this, 1, 3);
            if (!world.isRemote) {
                EntityBomb bomb = new EntityBomb(world, x + 0.5, y + 0.5, z + 0.5, EntityBomb.getConfiguredShortFuseTime());
                bomb.motionY = 0.1;
                bomb.markNoInterpolation();
                world.spawnEntityInWorld(bomb);
            }
        }
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, net.minecraft.entity.Entity entity) {
        boolean arrowTrigger = entity instanceof net.minecraft.entity.projectile.EntityArrow;
        boolean mobTrigger = LegendGear.bombFlowerMobTrigger
                && entity instanceof net.minecraft.entity.EntityLivingBase
                && !(entity instanceof net.minecraft.entity.player.EntityPlayer);
        if (world.isRemote || world.getBlockMetadata(x, y, z) != 0 || (!arrowTrigger && !mobTrigger)) {
            return;
        }

        this.markSpentInPlace(world, x, y, z);
        EntityBomb bomb = new EntityBomb(world, x + 0.5D, y + 0.5D, z + 0.5D, EntityBomb.getConfiguredLongFuseTime());
        bomb.fuse -= world.rand.nextInt(5);
        bomb.motionY = 0.1D;
        bomb.markNoInterpolation();
        world.spawnEntityInWorld(bomb);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        return new ArrayList<ItemStack>();
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
        return LegendGear.bombFlowerPickupWithShears
                && item != null
                && item.getItem() == Items.shears
                && world.getBlock(x, y, z) == this;
    }

    @Override
    public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
        ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
        ret.add(new ItemStack(this));
        if (world instanceof World) {
            ((World) world).setBlockToAir(x, y, z);
        }
        return ret;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        this.checkFlowerChange(world, x, y, z);
        if (world.getBlock(x, y, z) == this && world.getBlockMetadata(x, y, z) == 1 && random.nextInt(5) == 0) {
            world.setBlockMetadataWithNotify(x, y, z, 0, 2);
        }
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return null;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public boolean removedByPlayer(World world, net.minecraft.entity.player.EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (world != null && player != null && this.shouldHarvestIntact(player)) {
            markIntactHarvest(world, x, y, z);
            return world.setBlockToAir(x, y, z);
        }
        return super.removedByPlayer(world, player, x, y, z, willHarvest);
    }

    @Override
    public void harvestBlock(World world, net.minecraft.entity.player.EntityPlayer player, int x, int y, int z, int meta) {
        if (world == null || world.isRemote || player == null) {
            return;
        }

        player.addStat(net.minecraft.stats.StatList.mineBlockStatArray[net.minecraft.block.Block.getIdFromBlock(this)], 1);
        player.addExhaustion(0.025F);

        ItemStack held = player.getCurrentEquippedItem();
        boolean usingShears = held != null && held.getItem() instanceof ItemShears;
        if (LegendGear.bombFlowerPickupWithShears && usingShears) {
            this.dropBlockAsItem(world, x, y, z, new ItemStack(this));
            return;
        }
        if (LegendGear.bombFlowerPickupWithSilkTouch && EnchantmentHelper.getSilkTouchModifier(player)) {
            this.dropBlockAsItem(world, x, y, z, new ItemStack(this));
        }
    }

    private boolean hasOpenAirAbove(World world, int x, int y, int z) {
        return world.getBlock(x, y + 1, z).getMaterial() == Material.air;
    }

    private boolean hasValidSupportBlock(net.minecraft.block.Block support) {
        if (support == null) {
            return false;
        }
        if (LegendGear.bombFlowerPlaceAnywhere) {
            return support.getMaterial() != Material.air && !support.getMaterial().isLiquid();
        }
        if (LegendGear.bombFlowerPlaceOnAnyBlockNearLava) {
            return support.getMaterial() != Material.air && !support.getMaterial().isLiquid();
        }
        return support == Blocks.stone || support == Blocks.netherrack;
    }

    private boolean hasAdjacentLava(World world, int x, int y, int z) {
        for (int scanX = x - 1; scanX <= x + 1; ++scanX) {
            for (int scanZ = z - 1; scanZ <= z + 1; ++scanZ) {
                if (world.getBlock(scanX, y, scanZ).getMaterial() == Material.air
                        && world.getBlock(scanX, y - 1, scanZ).getMaterial() == Material.lava) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean shouldHarvestIntact(net.minecraft.entity.player.EntityPlayer player) {
        if (player == null) {
            return false;
        }
        ItemStack held = player.getCurrentEquippedItem();
        boolean usingShears = held != null && held.getItem() instanceof ItemShears;
        return (LegendGear.bombFlowerPickupWithShears && usingShears)
                || (LegendGear.bombFlowerPickupWithSilkTouch && EnchantmentHelper.getSilkTouchModifier(player));
    }

    private void markSpentInPlace(World world, int x, int y, int z) {
        // Only the flower's lifecycle state changed; avoid waking neighboring blocks.
        world.setBlockMetadataWithNotify(x, y, z, 1, 2);
    }

    private static void markIntactHarvest(World world, int x, int y, int z) {
        int dimension = dimensionOf(world);
        com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D set = INTACT_HARVESTS.get(dimension);
        if (set == null) {
            set = new com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D();
            INTACT_HARVESTS.put(dimension, set);
        }
        set.add(x, y, z);
    }

    private static boolean consumeIntactHarvest(World world, int x, int y, int z) {
        com.gtnewhorizon.gtnhlib.datastructs.space.HashSet3D set = INTACT_HARVESTS.get(dimensionOf(world));
        return set != null && set.remove(x, y, z);
    }

    private static int dimensionOf(World world) {
        return world == null || world.provider == null ? 0 : world.provider.dimensionId;
    }
}
