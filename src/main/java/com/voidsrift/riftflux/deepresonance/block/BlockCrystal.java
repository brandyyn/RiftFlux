package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.CrystalRecolor;
import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.radiation.RadiationEvents;
import com.voidsrift.riftflux.deepresonance.radiation.RadiationManager;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Resonating crystal. Metadata is the colour; drawn by the module ISBRH, no TESR. */
public class BlockCrystal extends BlockDRTile {
    public IIcon iconFull;
    public IIcon iconEmpty;
    public IIcon iconFullGrey;
    public IIcon iconEmptyGrey;

    public BlockCrystal() {
        super(Material.glass);
        setHardness(3.0F);
        setResistance(5.0F);
        setHarvestLevel("pickaxe", 2);
        setStepSound(soundTypeGlass);
        setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, 1.0F, 0.9F);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        switch (te instanceof TileCrystal ? ((TileCrystal) te).getFacing() : 1) {
            case 0: setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, 1.0F, 0.9F); break;
            case 2: case 3: setBlockBounds(0.1F, 0.1F, 0.0F, 0.9F, 0.9F, 1.0F); break;
            case 4: case 5: setBlockBounds(0.0F, 0.1F, 0.1F, 1.0F, 0.9F, 0.9F); break;
            default: setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, 1.0F, 0.9F); break;
        }
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, 1.0F, 0.9F);
    }

    @Override
    public net.minecraft.util.AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileCrystal();
    }

    @Override
    public int getRenderType() {
        return DeepResonanceContent.renderId;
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
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public boolean canRenderInPass(int pass) {
        return pass == 1;
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        iconFull = reg.registerIcon(DeepResonanceContent.tex("crystal"));
        iconEmpty = reg.registerIcon(DeepResonanceContent.tex("emptycrystal"));
        iconFullGrey = reg.registerIcon(DeepResonanceContent.tex("crystal_grey"));
        iconEmptyGrey = reg.registerIcon(DeepResonanceContent.tex("emptycrystal_grey"));
        blockIcon = iconFull;
    }

    public IIcon icon(int color, boolean empty) {
        boolean natural = DRColor.clamp(color) == DRColor.NATURAL;
        return empty ? natural ? iconEmpty : iconEmptyGrey : natural ? iconFull : iconFullGrey;
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        return icon(DRColor.NATURAL, false);
    }

    /** Break and hit particles use the crystal's own texture (colour lives on the tile). */
    @Override
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof TileCrystal ? icon(((TileCrystal) te).getColor(), ((TileCrystal) te).isEmpty()) : getIcon(side, 0);
    }

    @Override
    public int damageDropped(int meta) {
        return DRColor.NATURAL;
    }

    /** Overcharged crystals crackle with sparks in their colour. */
    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, java.util.Random random) {
        TileCrystal crystal = TileCrystal.at(world, x, y, z);
        if (crystal == null || !crystal.isOverchargedClient()) {
            return;
        }
        int rgb = DRColor.beam(crystal.getColor());
        for (int i = 0; i < 3; i++) {
            double px = x + 0.2D + random.nextDouble() * 0.6D;
            double py = y + 0.1D + random.nextDouble() * 0.8D;
            double pz = z + 0.2D + random.nextDouble() * 0.6D;
            if (net.nmccoy.legendgear.legacy.LegendGear.proxy != null) {
                net.nmccoy.legendgear.legacy.LegendGear.proxy.addSparkleParticle(world, px, py, pz,
                        random.nextGaussian() * 0.03D, random.nextDouble() * 0.04D, random.nextGaussian() * 0.03D, 1.2F, rgb);
            } else {
                world.spawnParticle("reddust", px, py, pz, Math.max(0.001D, (rgb >> 16 & 255) / 255.0D),
                        (rgb >> 8 & 255) / 255.0D, (rgb & 255) / 255.0D);
            }
        }
    }

    /** Break particles in the crystal's own texture and colour (vanilla only knows the default look). */
    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public boolean addDestroyEffects(World world, int x, int y, int z, int meta, net.minecraft.client.particle.EffectRenderer effects) {
        int color = DRColor.NATURAL;
        boolean empty = false;
        TileCrystal crystal = TileCrystal.at(world, x, y, z);
        if (crystal != null) {
            color = crystal.getColor();
            empty = crystal.isEmpty();
        } else if (TileCrystal.lastRemovedX == x && TileCrystal.lastRemovedY == y && TileCrystal.lastRemovedZ == z) {
            color = TileCrystal.lastRemovedColor;
            empty = TileCrystal.lastRemovedEmpty;
        }
        IIcon particleIcon = icon(color, empty);
        int rgb = DRColor.tint(color);
        // A full block spawns a 4x4x4 grid; the crystal only fills part of its block and its tinted dust is bright,
        // so a 3x3x3 grid inside its own bounds matches how much a normal block visibly throws off.
        if (crystal != null) {
            setBlockBoundsBasedOnState(world, x, y, z);
        }
        double w = maxX - minX, h = maxY - minY, d = maxZ - minZ;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 3; k++) {
                    double px = x + minX + (i + 0.5D) / 3.0D * w;
                    double py = y + minY + (j + 0.5D) / 3.0D * h;
                    double pz = z + minZ + (k + 0.5D) / 3.0D * d;
                    effects.addEffect(particle(world, px, py, pz, px - x - 0.5D, py - y - 0.5D, pz - z - 0.5D, particleIcon, rgb));
                }
            }
        }
        return true;
    }

    /** Hit particles in the crystal's own texture and colour. */
    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public boolean addHitEffects(World world, net.minecraft.util.MovingObjectPosition target, net.minecraft.client.particle.EffectRenderer effects) {
        int x = target.blockX, y = target.blockY, z = target.blockZ;
        TileCrystal crystal = TileCrystal.at(world, x, y, z);
        if (crystal == null) {
            return false;
        }
        setBlockBoundsBasedOnState(world, x, y, z);
        java.util.Random random = world.rand;
        double f = 0.1D;
        double px = x + random.nextDouble() * (maxX - minX - f * 2) + f + minX;
        double py = y + random.nextDouble() * (maxY - minY - f * 2) + f + minY;
        double pz = z + random.nextDouble() * (maxZ - minZ - f * 2) + f + minZ;
        switch (target.sideHit) {
            case 0: py = y + minY - f; break;
            case 1: py = y + maxY + f; break;
            case 2: pz = z + minZ - f; break;
            case 3: pz = z + maxZ + f; break;
            case 4: px = x + minX - f; break;
            case 5: px = x + maxX + f; break;
            default: break;
        }
        net.minecraft.client.particle.EntityFX fx = particle(world, px, py, pz, 0.0D, 0.0D, 0.0D,
                icon(crystal.getColor(), crystal.isEmpty()), DRColor.tint(crystal.getColor()));
        effects.addEffect(fx.multiplyVelocity(0.2F).multipleParticleScaleBy(0.6F));
        return true;
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    private net.minecraft.client.particle.EntityFX particle(World world, double x, double y, double z, double vx, double vy,
            double vz, IIcon particleIcon, int rgb) {
        net.minecraft.client.particle.EntityDiggingFX fx = new net.minecraft.client.particle.EntityDiggingFX(
                world, x, y, z, vx, vy, vz, this, 0, 0);
        fx.setParticleIcon(particleIcon);
        // Vanilla digging particles are drawn at 60% brightness.
        fx.setRBGColorF((rgb >> 16 & 255) / 255.0F * 0.6F, (rgb >> 8 & 255) / 255.0F * 0.6F, (rgb & 255) / 255.0F * 0.6F);
        return fx;
    }

    /** Pick block (and WAILA) keep the crystal's colour. */
    @Override
    public ItemStack getPickBlock(net.minecraft.util.MovingObjectPosition target, World world, int x, int y, int z) {
        TileCrystal crystal = TileCrystal.at(world, x, y, z);
        return new ItemStack(this, 1, crystal == null ? DRColor.NATURAL : crystal.getColor());
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int color = 0; color < DRColor.COUNT; color++) {
            ItemStack stack = new ItemStack(item, 1, color);
            net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
            tag.setFloat("strength", 100.0F);
            tag.setFloat("power", 100.0F);
            tag.setFloat("efficiency", 100.0F);
            tag.setFloat("purity", 100.0F);
            stack.setTagCompound(tag);
            list.add(stack);
        }
    }

    @Override
    protected void addDrops(World world, int x, int y, int z, int meta, TileEntity te, ArrayList<ItemStack> drops) {
        drops.add(te instanceof TileCrystal ? DeepResonanceContent.crystalStack((TileCrystal) te)
                : new ItemStack(this, 1, damageDropped(meta)));
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        TileCrystal crystal = TileCrystal.at(world, x, y, z);
        if (crystal != null && stack.getTagCompound() != null) {
            crystal.readStats(stack.getTagCompound());
            crystal.markDirty();
            crystal.syncNow();
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
        return CrystalRecolor.apply(world, x, y, z, player);
    }

    /** A crystal caught in an explosion explodes itself (scaled by power and strength) and leaves radiation. */
    @Override
    public void onBlockExploded(World world, int x, int y, int z, net.minecraft.world.Explosion explosion) {
        TileCrystal crystal = TileCrystal.at(world, x, y, z);
        if (!world.isRemote && crystal != null && DeepResonanceConfig.absoluteMaxExplosion > 0.0F) {
            float scale = crystal.getPower() * crystal.getStrength() / 10000.0F;
            float power = Math.min(DeepResonanceConfig.absoluteMaxExplosion,
                    scale * (DeepResonanceConfig.maxExplosion - DeepResonanceConfig.minExplosion) + DeepResonanceConfig.minExplosion);
            if (power > 0.001F) {
                float factor = DeepResonanceConfig.explosionRadiationFactor;
                RadiationManager.feed(world, x, y, z,
                        RadiationManager.radiusFor(crystal.getEfficiency(), crystal.getPurity()) * factor,
                        RadiationManager.strengthFor(crystal.getStrength(), crystal.getPurity()) / factor, 1000);
                RadiationEvents.queueExplosion(world, x, y, z, power);
            }
        }
        super.onBlockExploded(world, x, y, z, explosion);
    }
}
