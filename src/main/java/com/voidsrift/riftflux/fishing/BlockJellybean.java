package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.nmccoy.legendgear.legacy.LegendGear;

/**
 * Jellybean block. In its soft form it behaves like a ball pit: entities sink into it, lose horizontal speed, take no
 * fall damage, can climb out by walking into a wall, and sneaking players sink all the way through. Magic Powder turns
 * it into a solid block that can be walked on. {@code JellybeanBlockSolidByDefault} reverses which form is the
 * placed default.
 *
 * <p>Metadata 0 is the placed default form and metadata 1 is the Magic Powder converted form.
 */
public final class BlockJellybean extends Block {
    private static final double SOFT_HEIGHT = 0.3D;

    public BlockJellybean() {
        super(Material.cloth);
        this.setBlockName("riftflux.jellybean_block");
        this.setBlockTextureName("riftflux:jellybean_block");
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setHardness(0.8F);
        this.setStepSound(soundTypeGravel);
    }

    /** True when the block at this position is in its walkable form. */
    public static boolean isSolid(IBlockAccess world, int x, int y, int z) {
        return isSolidMetadata(world.getBlockMetadata(x, y, z));
    }

    /** True when an item or block with this metadata is in its walkable form. */
    public static boolean isSolidMetadata(int metadata) {
        return (metadata != 0) != ModConfig.fishingJellybeanBlockSolidByDefault;
    }

    /** Keeps the Magic Powder conversion when broken, so converted blocks can be placed again as they were. */
    @Override
    public int damageDropped(int metadata) {
        return metadata != 0 ? 1 : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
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
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return isSolid(world, x, y, z);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        double top = isSolid(world, x, y, z) ? 1.0D : SOFT_HEIGHT;
        return AxisAlignedBB.getBoundingBox(x, y, z, x + 1.0D, y + top, z + 1.0D);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void addCollisionBoxesToList(
            World world,
            int x,
            int y,
            int z,
            AxisAlignedBB mask,
            List boxes,
            Entity entity
    ) {
        if (entity instanceof EntityPlayer && entity.isSneaking() && !isSolid(world, x, y, z)) {
            return;
        }
        super.addCollisionBoxesToList(world, x, y, z, mask, boxes, entity);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (isSolid(world, x, y, z)) {
            return;
        }
        if (entity.motionY < 0.0D) {
            entity.motionY *= 0.2D;
        }
        if (entity.motionY <= 0.0D) {
            entity.motionX *= 0.65D;
            entity.motionZ *= 0.65D;
        }
        entity.fallDistance = 0.0F;
    }

    @Override
    public void onFallenUpon(World world, int x, int y, int z, Entity entity, float fallDistance) {
        if (!isSolid(world, x, y, z)) {
            // Entity#updateFallState applies fall damage from this field right after this call.
            entity.fallDistance = 0.0F;
        }
    }

    @Override
    public boolean onBlockActivated(
            World world,
            int x,
            int y,
            int z,
            EntityPlayer player,
            int side,
            float hitX,
            float hitY,
            float hitZ
    ) {
        if (world.getBlockMetadata(x, y, z) != 0 || !MagicPowderBlockHelper.isHoldingMagicPowder(player)) {
            return false;
        }
        if (world.isRemote) {
            // Same transformation burst ItemMagicPowder plays on converted blocks.
            world.spawnParticle("largeexplode", x + 0.5D, y + 0.5D, z + 0.5D, 0.0D, 0.0D, 0.0D);
            for (int i = 0; i < 20; i++) {
                LegendGear.proxy.addSparkleParticle(
                        world,
                        x + 0.5D + world.rand.nextGaussian() * 0.5D,
                        y + 0.5D + world.rand.nextGaussian() * 0.5D,
                        z + 0.5D + world.rand.nextGaussian() * 0.5D,
                        0.0D,
                        -0.02D,
                        0.0D,
                        1.0F
                );
            }
            return true;
        }
        world.setBlockMetadataWithNotify(x, y, z, 1, 3);
        MagicPowderBlockHelper.consume(player);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:sprinkle", 0.2F, 1.0F);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:transform", 1.0F,
                0.7F + world.rand.nextFloat() * 0.5F);
        return true;
    }
}
