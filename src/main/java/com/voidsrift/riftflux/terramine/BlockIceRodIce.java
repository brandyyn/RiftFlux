package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.Random;

public class BlockIceRodIce extends Block {
    private static final int MAX_CRACK_STAGES = 10;
    public static final int PERMANENT_METADATA = 15;

    private final String iconName;

    @SideOnly(Side.CLIENT)
    private IIcon normalIcon;

    public BlockIceRodIce() {
        this("magic_ice_temp", "magic_ice");
    }

    protected BlockIceRodIce(String blockName, String iconName) {
        super(Material.ice);
        this.iconName = iconName;
        this.setBlockName(blockName);
        this.setBlockTextureName("riftflux:" + iconName);
        this.setHardness(0.4F);
        this.setStepSound(soundTypeGlass);
        this.setLightOpacity(0);
        this.setCreativeTab(null);
        this.setTickRandomly(false);
        this.slipperiness = 0.98F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        this.normalIcon = iconRegister.registerIcon("riftflux:" + this.iconName);
        this.blockIcon = this.normalIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.normalIcon;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if (!world.isRemote && !isPermanentMetadata(world.getBlockMetadata(x, y, z))) {
            initializeCrackState(world, x, y, z);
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
        if (isPermanentMetadata(world.getBlockMetadata(x, y, z))
                || !MagicPowderBlockHelper.isHoldingMagicPowder(player)) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }

        Block permanentBlock = getDropBlock();
        if (permanentBlock == null) {
            return false;
        }

        clearCrackProgress(world, x, y, z);
        if (permanentBlock == this) {
            world.setBlockMetadataWithNotify(x, y, z, PERMANENT_METADATA, 3);
        } else {
            world.setBlock(x, y, z, permanentBlock, 0, 3);
        }
        MagicPowderBlockHelper.consume(player);
        world.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(permanentBlock));
        return true;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (world.isRemote) {
            return;
        }

        if (world.getBlock(x, y, z) != this) {
            return;
        }

        if (isPermanentMetadata(world.getBlockMetadata(x, y, z))) {
            clearCrackProgress(world, x, y, z);
            return;
        }

        int crackDuration = getCrackDurationTicks();
        int crackStages = Math.min(MAX_CRACK_STAGES, crackDuration);
        int completedStages = world.getBlockMetadata(x, y, z) & 15;
        if (completedStages >= crackStages) {
            clearCrackProgress(world, x, y, z);
            playExpireEffect(world, x, y, z);
            world.setBlockToAir(x, y, z);
            return;
        }

        int nextStage = completedStages + 1;
        int progress = Math.min(9, (nextStage * MAX_CRACK_STAGES - 1) / crackStages);
        setCrackProgress(world, x, y, z, progress);
        world.setBlockMetadataWithNotify(x, y, z, nextStage, 2);
        world.scheduleBlockUpdate(x, y, z, this, getCrackStageDelay(crackDuration, crackStages, nextStage));
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote) {
            clearCrackProgress(world, x, y, z);
            playBreakSound(world, x, y, z);
        }
        super.breakBlock(world, x, y, z, block, meta);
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
    @SideOnly(Side.CLIENT)
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        if (requiresSilkTouchToDrop()) {
            return null;
        }
        Block dropBlock = getDropBlock();
        return dropBlock == null ? null : Item.getItemFromBlock(dropBlock);
    }

    @Override
    public int quantityDropped(Random random) {
        return 1;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        Block dropBlock = getDropBlock();
        return dropBlock == null
                ? null
                : new ItemStack(dropBlock, 1, isPermanentMetadata(meta) ? PERMANENT_METADATA : 0);
    }

    @Override
    public int damageDropped(int metadata) {
        return isPermanentMetadata(metadata) ? PERMANENT_METADATA : 0;
    }

    protected boolean requiresSilkTouchToDrop() {
        return ModConfig.magicIceRequireSilkTouch;
    }

    protected Block getDropBlock() {
        return TerrariaContent.magicIceBlock;
    }

    protected Block getExpireEffectBlock() {
        return TerrariaContent.magicIceBlock;
    }

    protected String getBreakSound() {
        return null;
    }

    protected void playExpireEffect(World world, int x, int y, int z) {
        Block effectBlock = getExpireEffectBlock();
        if (effectBlock != null) {
            world.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(effectBlock));
        }
    }

    protected int getLifetimeTicks() {
        return TerrariaContent.getIceRodLifetimeTicks();
    }

    private void playBreakSound(World world, int x, int y, int z) {
        String sound = getBreakSound();
        if (sound != null && !sound.isEmpty()) {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound, 1.0F, 1.0F);
        }
    }

    private void initializeCrackState(World world, int x, int y, int z) {
        clearCrackProgress(world, x, y, z);
        int total = getLifetimeTicks();
        int crackDuration = Math.max(1, total / 3);
        world.scheduleBlockUpdate(x, y, z, this, Math.max(1, total - crackDuration));
    }

    private int getCrackDurationTicks() {
        return Math.max(1, getLifetimeTicks() / 3);
    }

    private static int getCrackStageDelay(int crackDuration, int crackStages, int completedStage) {
        int previousOffset = ((completedStage - 1) * crackDuration) / crackStages;
        int nextOffset = (completedStage * crackDuration) / crackStages;
        return Math.max(1, nextOffset - previousOffset);
    }

    private static void setCrackProgress(World world, int x, int y, int z, int progress) {
        world.destroyBlockInWorldPartially(getCrackId(x, y, z), x, y, z, progress);
    }

    private static void clearCrackProgress(World world, int x, int y, int z) {
        world.destroyBlockInWorldPartially(getCrackId(x, y, z), x, y, z, -1);
    }

    private static boolean isPermanentMetadata(int metadata) {
        return metadata == PERMANENT_METADATA;
    }

    private static int getCrackId(int x, int y, int z) {
        int h = 0x5F000000;
        h ^= (x * 73428767);
        h ^= (y * 912931);
        h ^= (z * 4382897);
        return h;
    }

}
