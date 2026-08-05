package net.nmccoy.legendgear.legacy.items;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.util.ForgeDirection;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.ShrubClusterMaker;

public class MysticSeed extends ItemSeeds {
    public MysticSeed() {
        super(LegendGear.mysticShrub, Blocks.grass);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setUnlocalizedName("itemMysticSeed");
        this.setMaxDamage(0);
        this.setHasSubtypes(true);
    }

    @Override
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:itemMysticSeed");
    }

    @Override
    public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
        return EnumPlantType.Plains;
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        super.onUpdate(stack, world, entity, slot, held);
        if (!world.isRemote) {
            boolean thunder = world.isThundering();
            boolean glow = stack.getItemDamage() == 1;
            if (thunder && !glow) {
                stack.setItemDamage(1);
            }
            if (!thunder && glow) {
                stack.setItemDamage(0);
            }
        }
    }

    @Override
    public Block getPlant(IBlockAccess world, int x, int y, int z) {
        return LegendGear.mysticShrub;
    }

    @Override
    public int getPlantMetadata(IBlockAccess world, int x, int y, int z) {
        return 0;
    }

    @Override
    public boolean isDamageable() {
        return false;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (LegendGear.mysticShrub == null
                || side != 1
                || !player.canPlayerEdit(x, y + 1, z, side, stack)
                || !world.isAirBlock(x, y + 1, z)) {
            return false;
        }

        Block soil = world.getBlock(x, y, z);
        if (soil == null || !soil.canSustainPlant(world, x, y, z, ForgeDirection.UP, this)) {
            return false;
        }

        int thunder = world.isThundering() ? 1 : 0;
        if (!world.isRemote) {
            world.setBlock(x, y + 1, z, LegendGear.mysticShrub, thunder, 3);
            ShrubClusterMaker.buildShrubStar(world, x, y + 1, z, thunder);
            --stack.stackSize;
        } else {
            for (int i = 0; i < 12; i++) {
                world.spawnParticle("crit", x + 0.5D, y + 1.5D, z + 0.5D, itemRand.nextGaussian(), 1.0D, itemRand.nextGaussian());
            }
        }
        world.playSound(x, y, z, "dig.grass", 1.0F, 1.0F, true);
        return true;
    }
}
