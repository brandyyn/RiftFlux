package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityBomb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 1.2.5 Bomb: thrown when used normally. While sneaking it is not thrown; right-clicking a Goo Goat while sneaking
 * plants it on the goat instead (handled by {@code EntityGooGoat}).
 */
public class ItemBomb extends CreepsItem {
    private static final String THROW_SOUND = "morecreeps:evileggcluck";

    public ItemBomb() {
        super("bomb", "bomb");
        setMaxStackSize(64);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.isSneaking()) {
            return stack;
        }

        player.swingItem();
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        world.playSoundAtEntity(player, THROW_SOUND, 1.0F, 1.0F);
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityBomb(world, player));
        }
        return stack;
    }
}
