/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.block.ITileEntityProvider
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 */
package tk.nukeduck.hearts.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.inventorypets.InventoryPetsContent;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.util.MovingObjectPosition;
import com.voidsrift.riftflux.riftflux;
import java.util.ArrayList;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.HeartCrystal;
import tk.nukeduck.hearts.block.TileEntityHeartCrystal;
import tk.nukeduck.hearts.network.ClientProxy;

public class BlockHeartCrystal
extends Block
implements ITileEntityProvider {
    public BlockHeartCrystal() {
        super(Material.glass);
        this.setStepSound(Block.soundTypeGlass);
        this.setBlockBounds(0.125f, 0.0f, 0.125f, 0.875f, 0.9375f, 0.875f);
        this.setLightLevel(0.5f);
    }

    public String getParticle() {
        return "reddust";
    }

    @SideOnly(value=Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        double xRand = (double)x + random.nextDouble();
        double yRand = (double)y + random.nextDouble();
        double zRand = (double)z + random.nextDouble();
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        int color = tileEntity instanceof TileEntityHeartCrystal
                ? ((TileEntityHeartCrystal)tileEntity).getHeartColor()
                : HeartColorData.NO_TINT;
        int particleColor = HeartColorData.getParticleColor(color);
        double brightness = random.nextDouble() * 0.7D + 0.3D;
        world.spawnParticle(this.getParticle(), xRand, yRand, zRand,
                ((particleColor >> 16 & 255) / 255.0D) * brightness,
                ((particleColor >> 8 & 255) / 255.0D) * brightness,
                ((particleColor & 255) / 255.0D) * brightness);
    }

    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityHeartCrystal();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z,
            net.minecraft.entity.player.EntityPlayer player, int side,
            float hitX, float hitY, float hitZ) {
        return tk.nukeduck.hearts.HeartColorInteraction.applyToBlock(world, x, y, z, player);
    }

    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (tileEntity instanceof TileEntityHeartCrystal) {
            ((TileEntityHeartCrystal)tileEntity).setHeartColor(HeartColorData.getColor(stack));
            tileEntity.markDirty();
            world.markBlockForUpdate(x, y, z);
        }
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z,
            EntityPlayer player) {
        return this.getColoredStack(world, x, y, z);
    }

    @Override
    @Deprecated
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return this.getColoredStack(world, x, y, z);
    }

    @SideOnly(value=Side.CLIENT)
    public void registerBlockIcons(IIconRegister icon) {
        this.blockIcon = icon.registerIcon("hearts:heart_crystal");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean addHitEffects(World world, MovingObjectPosition target, EffectRenderer effectRenderer) {
        ItemStack stack = this.getColoredStack(world, target.blockX, target.blockY, target.blockZ);
        if (stack == null) {
            return false;
        }
        double inset = 0.1D;
        double x = target.blockX + world.rand.nextDouble()
                * (this.getBlockBoundsMaxX() - this.getBlockBoundsMinX() - inset * 2.0D)
                + inset + this.getBlockBoundsMinX();
        double y = target.blockY + world.rand.nextDouble()
                * (this.getBlockBoundsMaxY() - this.getBlockBoundsMinY() - inset * 2.0D)
                + inset + this.getBlockBoundsMinY();
        double z = target.blockZ + world.rand.nextDouble()
                * (this.getBlockBoundsMaxZ() - this.getBlockBoundsMinZ() - inset * 2.0D)
                + inset + this.getBlockBoundsMinZ();
        switch (target.sideHit) {
            case 0:
                y = target.blockY + this.getBlockBoundsMinY() - inset;
                break;
            case 1:
                y = target.blockY + this.getBlockBoundsMaxY() + inset;
                break;
            case 2:
                z = target.blockZ + this.getBlockBoundsMinZ() - inset;
                break;
            case 3:
                z = target.blockZ + this.getBlockBoundsMaxZ() + inset;
                break;
            case 4:
                x = target.blockX + this.getBlockBoundsMinX() - inset;
                break;
            case 5:
                x = target.blockX + this.getBlockBoundsMaxX() + inset;
                break;
            default:
                break;
        }
        riftflux.proxy.spawnColoredHeartBlockHitParticle(
                world, x, y, z, 0.0D, 0.0D, 0.0D,
                target.blockX, target.blockY, target.blockZ, stack
        );
        return true;
    }

    /** Sprinting over a heart crystal kicks up particles in its colour (called by MixinEntityLivingBase_NoPlacedItemRunParticles). */
    @SideOnly(Side.CLIENT)
    public boolean addRunningEffects(World world, int x, int y, int z, net.minecraft.entity.Entity entity) {
        ItemStack stack = this.getColoredStack(world, x, y, z);
        if (stack == null) {
            return false;
        }
        riftflux.proxy.spawnColoredHeartBlockParticle(world,
                entity.posX + (world.rand.nextFloat() - 0.5D) * entity.width,
                entity.boundingBox.minY + 0.1D,
                entity.posZ + (world.rand.nextFloat() - 0.5D) * entity.width,
                -entity.motionX * 4.0D, 1.5D, -entity.motionZ * 4.0D, stack);
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean addDestroyEffects(World world, int x, int y, int z, int metadata, EffectRenderer effectRenderer) {
        ItemStack stack = this.getColoredStack(world, x, y, z);
        if (stack == null) {
            return false;
        }
        for (int i = 0; i < 16; ++i) {
            double px = x + world.rand.nextDouble();
            double py = y + world.rand.nextDouble();
            double pz = z + world.rand.nextDouble();
            riftflux.proxy.spawnColoredHeartBlockParticle(
                    world,
                    px,
                    py,
                    pz,
                    px - x - 0.5D,
                    py - y - 0.5D,
                    pz - z - 0.5D,
                    stack
            );
        }
        return true;
    }

    public boolean isOpaqueCube() {
        return false;
    }

    public boolean renderAsNormalBlock() {
        return false;
    }

    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        ArrayList<ItemStack> drops = super.getDrops(world, x, y, z, metadata, fortune);
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (tileEntity instanceof TileEntityHeartCrystal) {
            int color = ((TileEntityHeartCrystal)tileEntity).getHeartColor();
            for (ItemStack drop : drops) {
                if (drop != null && drop.getItem() == Item.getItemFromBlock(this)) {
                    HeartColorData.setColor(drop, color);
                    break;
                }
            }
        }
        return drops;
    }

    public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
        super.breakBlock(world, x, y, z, block, metadata);
        world.removeTileEntity(x, y, z);
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (willHarvest) {
            return true;
        }
        return super.removedByPlayer(world, player, x, y, z, willHarvest);
    }

    public void harvestBlock(World world, net.minecraft.entity.player.EntityPlayer player, int x, int y, int z, int metadata) {
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        boolean naturallyGenerated = tileEntity instanceof TileEntityHeartCrystal
                && ((TileEntityHeartCrystal) tileEntity).isNaturallyGenerated();

        super.harvestBlock(world, player, x, y, z, metadata);

        if (world.isRemote) {
            return;
        }

        if (naturallyGenerated) {
            float chance = Math.max(0.0F, Math.min(1.0F, ModConfig.heartCrystalHeartPetDropChance));
            if (chance > 0.0F && world.rand.nextFloat() < chance) {
                Item heartPet = InventoryPetsContent.getItemByKey("heart");
                if (heartPet != null) {
                    double offset = 0.35D;
                    EntityItem entity = new EntityItem(
                            world,
                            x + 0.5D + (world.rand.nextDouble() - 0.5D) * offset,
                            y + 0.5D,
                            z + 0.5D + (world.rand.nextDouble() - 0.5D) * offset,
                            new ItemStack(heartPet)
                    );
                    entity.delayBeforeCanPickup = 10;
                    world.spawnEntityInWorld(entity);
                }
            }
        }
        world.setBlockToAir(x, y, z);
    }

    public ItemStack getColoredStack(World world, int x, int y, int z) {
        Item item = Item.getItemFromBlock(this);
        if (item == null) {
            return null;
        }
        ItemStack stack = new ItemStack(item, 1, this.damageDropped(world.getBlockMetadata(x, y, z)));
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (tileEntity instanceof TileEntityHeartCrystal) {
            HeartColorData.setColor(stack, ((TileEntityHeartCrystal)tileEntity).getHeartColor());
        }
        return stack;
    }

    @SideOnly(value=Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess iblockaccess, int i, int j, int k, int l) {
        return false;
    }

    @SideOnly(value=Side.CLIENT)
    public int getRenderType() {
        return ClientProxy.renderId;
    }

    @SideOnly(value=Side.CLIENT)
    public int getRenderBlockPass() {
        return 1;
    }
}
