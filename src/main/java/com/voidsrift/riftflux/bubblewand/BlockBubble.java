package com.voidsrift.riftflux.bubblewand;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public final class BlockBubble extends Block {
    private static final SoundType SILENT_SOUND = new SoundType("riftflux.silent_bubble", 0.0F, 1.0F);

    public BlockBubble() {
        super(Material.glass);
        this.setBlockName("riftflux.bubble_block");
        this.setBlockTextureName("riftflux:bubble_block");
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setHardness(0.0F);
        this.setResistance(0.0F);
        this.setLightOpacity(0);
        this.setStepSound(SILENT_SOUND);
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
        return 0;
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
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return new TileEntityBubble();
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
        if (world.getBlockMetadata(x, y, z) != 0
                || !MagicPowderBlockHelper.isHoldingMagicPowder(player)) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }

        world.setBlockMetadataWithNotify(x, y, z, 1, 3);
        MagicPowderBlockHelper.consume(player);
        playPlacementParticles(world, x, y, z);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "riftflux:bubble_place", 1.0F, 0.8F);
        return true;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addCollisionBoxesToList(
            World world,
            int x,
            int y,
            int z,
            AxisAlignedBB mask,
            List boxes,
            Entity entity
    ) {
        if (!(entity instanceof EntityLivingBase) || entity.boundingBox.minY < y + 0.999D) {
            return;
        }
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D);
        if (mask.intersectsWith(box)) {
            boxes.add(box);
        }
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && world.getBlockMetadata(x, y, z) == 0 && canPopBubble(entity)) {
            breakBubble(world, x, y, z);
        }
    }

    @Override
    public void onFallenUpon(World world, int x, int y, int z, Entity entity, float fallDistance) {
        super.onFallenUpon(world, x, y, z, entity, fallDistance);
        if (world.isRemote || world.getBlockMetadata(x, y, z) != 0 || !canPopBubble(entity)) {
            return;
        }
        if (fallDistance > 3.0F) {
            breakBubble(world, x, y, z);
        } else {
            int delay = Math.max(1, Math.min(5, (int) (7.0F - fallDistance / 2.0F)));
            world.scheduleBlockUpdate(x, y, z, this, delay);
        }
    }

    private boolean canPopBubble(Entity entity) {
        if (!(entity instanceof EntityLivingBase)) {
            return true;
        }
        EntityLivingBase living = (EntityLivingBase) entity;
        return EnchantmentHelper.getMaxEnchantmentLevel(
                Enchantment.featherFalling.effectId,
                living.getLastActiveItems()
        ) == 0;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (!world.isRemote && world.getBlock(x, y, z) == this && world.getBlockMetadata(x, y, z) == 0) {
            breakBubble(world, x, y, z);
        }
    }

    @Override
    public void onBlockHarvested(World world, int x, int y, int z, int metadata, EntityPlayer player) {
        if (!world.isRemote) {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "riftflux:bubble_pop", 1.0F, 0.8F);
        }
        super.onBlockHarvested(world, x, y, z, metadata, player);
    }

    @Override
    public void onBlockPlacedBy(
            World world,
            int x,
            int y,
            int z,
            EntityLivingBase placer,
            net.minecraft.item.ItemStack stack
    ) {
        if (!world.isRemote) {
            // Item-placed bubbles are permanent; wand placement bypasses this hook and stays metadata 0.
            world.setBlockMetadataWithNotify(x, y, z, 1, 2);
            playPlacementParticles(world, x, y, z);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "riftflux:bubble_place", 1.0F, 0.8F);
        }
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
    }

    @Override
    public int quantityDropped(Random random) {
        return ModConfig.bubbleBlocksDropWhenBroken ? 1 : 0;
    }

    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        if (!ModConfig.bubbleBlocksDropWhenBroken || ModConfig.bubbleBlocksRequireSilkTouch) {
            return null;
        }
        return Item.getItemFromBlock(this);
    }

    @Override
    protected boolean canSilkHarvest() {
        return ModConfig.bubbleBlocksDropWhenBroken;
    }

    @Override
    protected net.minecraft.item.ItemStack createStackedBlock(int metadata) {
        return ModConfig.bubbleBlocksDropWhenBroken
                ? new net.minecraft.item.ItemStack(this, 1, 1)
                : null;
    }

    @Override
    public int damageDropped(int metadata) {
        return 1;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return world.isAirBlock(x, y, z);
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addHitEffects(World world, MovingObjectPosition target, EffectRenderer effectRenderer) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addDestroyEffects(World world, int x, int y, int z, int metadata, EffectRenderer effectRenderer) {
        // Use the same floating suds that soap produces. The normal block
        // destroy path is suppressed here, so this remains the only visual
        // effect for a broken bubble block.
        BlockSoap.spawnBubbleParticles(world, x, y, z);
        return true;
    }

    public static void playPlacementParticles(World world, int x, int y, int z) {
        int data = Block.getIdFromBlock(BubbleWandContent.bubbleBlock)
                | world.getBlockMetadata(x, y, z) << 12;
        world.playAuxSFX(2001, x, y, z, data);
    }

    public static void breakBubble(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (world.isRemote || block != BubbleWandContent.bubbleBlock) {
            return;
        }
        int data = Block.getIdFromBlock(block) | world.getBlockMetadata(x, y, z) << 12;
        world.playAuxSFX(2001, x, y, z, data);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "riftflux:bubble_pop", 1.0F, 0.8F);
        world.setBlockToAir(x, y, z);
    }
}
