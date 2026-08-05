package net.nmccoy.legendgear.legacy.items;

import net.minecraft.block.BlockDispenser;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityBomb;

public class ItemBomb extends Item implements IBehaviorDispenseItem {

    public ItemBomb() {
        this.setMaxStackSize(getConfiguredStackLimit());
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("itemBomb");
        this.setTextureName("legendgear:bomb");
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return getConfiguredStackLimit();
    }

    @Override
    public int getItemStackLimit() {
        return getConfiguredStackLimit();
    }

    private static int getConfiguredStackLimit() {
        return Math.max(1, Math.min(64, LegendGear.bombMaxStackSize));
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }

        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));

        if (!world.isRemote) {
            EntityBomb bomb = new EntityBomb(world);
            bomb.fuse = EntityBomb.getConfiguredLongFuseTime();
            bomb.unblastable = bomb.fuse <= EntityBomb.SHORT_FUSE_TIME;
            bomb.prepareThrownFromBombBag(player);
            world.spawnEntityInWorld(bomb);
        }
        player.swingItem();

        return stack;
    }

    @Override
    public ItemStack dispense(IBlockSource source, ItemStack stack) {
        World world = source.getWorld();
        IPosition position = BlockDispenser.func_149939_a(source);
        EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
        EntityBomb bomb = new EntityBomb(world, position.getX(), position.getY(), position.getZ(), EntityBomb.getConfiguredLongFuseTime());
        bomb.setThrowableHeading(facing.getFrontOffsetX(), 0.10000000149011612D, facing.getFrontOffsetZ(), 0.2F, 0.2F);
        world.spawnEntityInWorld(bomb);
        stack.splitStack(1);
        return stack;
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }
}
