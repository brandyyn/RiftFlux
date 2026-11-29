package net.nmccoy.legendgear.legacy.blocks;

import java.util.Random;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityGrindStar;

public class BlockGrindNode extends BlockTorch {
    /** Glint Rune metadata of this rail variant, or -1 for the uncoloured rail. Each colour is its own block. */
    public final int glint;
    private final int glintRgb;

    public BlockGrindNode(int par1) {
        this(par1, -1);
    }

    public BlockGrindNode(int par1, int glint) {
        super();
        this.glint = glint;
        this.glintRgb = GlintRuneColors.getRgb(glint);
        this.setBlockName(glint < 0 ? "starRail" : "glint_star_rail_" + glint);
        this.setCreativeTab(LegendGear.creativeTab);
        this.setLightLevel(1.0f);
    }

    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon(this.glint < 0 ? "legendgear:blockStarbeamRail" : "riftflux:glint_star_rail_" + this.glint);
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z) & 7;
        int rgb = this.glintRgb;
        double centerX = x + 0.5F;
        double centerY = y + 0.7F;
        double centerZ = z + 0.5F;
        double offset = 0.22D;
        double sideOffset = 0.27D;

        double ox = random.nextGaussian() * 0.08D;
        double oy = random.nextGaussian() * 0.08D - 0.04D;
        double oz = random.nextGaussian() * 0.08D;

        if (meta == 1) {
            LegendGear.proxy.addSparkleParticle(world, centerX - sideOffset + ox, centerY + offset + oy, centerZ + oz, 0.0D, 0.0D, 0.0D, 0.5f, rgb);
        } else if (meta == 2) {
            LegendGear.proxy.addSparkleParticle(world, centerX + sideOffset + ox, centerY + offset + oy, centerZ + oz, 0.0D, 0.0D, 0.0D, 0.5f, rgb);
        } else if (meta == 3) {
            LegendGear.proxy.addSparkleParticle(world, centerX + ox, centerY + offset + oy, centerZ - sideOffset + oz, 0.0D, 0.0D, 0.0D, 0.5f, rgb);
        } else if (meta == 4) {
            LegendGear.proxy.addSparkleParticle(world, centerX + ox, centerY + offset + oy, centerZ + sideOffset + oz, 0.0D, 0.0D, 0.0D, 0.5f, rgb);
        } else {
            LegendGear.proxy.addSparkleParticle(world, centerX + ox, centerY + oy, centerZ + oz, 0.0D, 0.0D, 0.0D, 0.5f, rgb);
        }
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        if (player.fallDistance > 0.1f && player.ridingEntity == null && !world.isRemote) {
            this.startTravel(world, x, y, z, player);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (!LegendGear.starbeamRailRightClickTravel) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        return this.startTravel(world, x, y, z, player);
    }

    private boolean startTravel(World world, int x, int y, int z, EntityPlayer player) {
        if (player.ridingEntity != null) {
            return false;
        }

        EntityGrindStar star = EntityGrindStar.tryMakingStar(world, x, y, z, player, LegendGear.starbeamRailRightClickAnyDirection);
        if (star == null) {
            return false;
        }

        world.spawnEntityInWorld(star);
        player.mountEntity(star);
        return true;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return this.canSupportRail(world, x - 1, y, z)
                || this.canSupportRail(world, x + 1, y, z)
                || this.canSupportRail(world, x, y, z - 1)
                || this.canSupportRail(world, x, y, z + 1)
                || this.canSupportRail(world, x, y - 1, z);
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        if (side == 1 && this.canSupportRail(world, x, y - 1, z)) {
            return 5;
        }
        if (side == 2 && this.canSupportRail(world, x, y, z + 1)) {
            return 4;
        }
        if (side == 3 && this.canSupportRail(world, x, y, z - 1)) {
            return 3;
        }
        if (side == 4 && this.canSupportRail(world, x + 1, y, z)) {
            return 2;
        }
        if (side == 5 && this.canSupportRail(world, x - 1, y, z)) {
            return 1;
        }
        return meta;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) == 0) {
            int meta = this.findPlacementMeta(world, x, y, z);
            if (meta != 0) {
                world.setBlockMetadataWithNotify(x, y, z, meta, 2);
            }
        }

        this.validatePlacement(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, net.minecraft.block.Block neighbor) {
        this.validatePlacement(world, x, y, z);
    }

    private int findPlacementMeta(World world, int x, int y, int z) {
        if (this.canSupportRail(world, x - 1, y, z)) {
            return 1;
        }
        if (this.canSupportRail(world, x + 1, y, z)) {
            return 2;
        }
        if (this.canSupportRail(world, x, y, z - 1)) {
            return 3;
        }
        if (this.canSupportRail(world, x, y, z + 1)) {
            return 4;
        }
        if (this.canSupportRail(world, x, y - 1, z)) {
            return 5;
        }
        return 0;
    }

    private boolean validatePlacement(World world, int x, int y, int z) {
        if (!this.canPlaceBlockAt(world, x, y, z)) {
            if (world.getBlock(x, y, z) == this) {
                this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
                world.setBlockToAir(x, y, z);
            }
            return false;
        }

        int meta = world.getBlockMetadata(x, y, z) & 7;
        boolean invalid = meta == 1 && !this.canSupportRail(world, x - 1, y, z)
                || meta == 2 && !this.canSupportRail(world, x + 1, y, z)
                || meta == 3 && !this.canSupportRail(world, x, y, z - 1)
                || meta == 4 && !this.canSupportRail(world, x, y, z + 1)
                || meta == 5 && !this.canSupportRail(world, x, y - 1, z);

        if (invalid) {
            int replacementMeta = this.findPlacementMeta(world, x, y, z);
            if (replacementMeta != 0) {
                world.setBlockMetadataWithNotify(x, y, z, replacementMeta, 2);
                return true;
            }

            this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
            return false;
        }

        return true;
    }

    private boolean canSupportRail(World world, int x, int y, int z) {
        net.minecraft.block.Block block = world.getBlock(x, y, z);
        return block != null
                && block != Blocks.air
                && block.getMaterial() != Material.air
                && !block.getMaterial().isLiquid()
                && !block.isReplaceable(world, x, y, z);
    }
}
