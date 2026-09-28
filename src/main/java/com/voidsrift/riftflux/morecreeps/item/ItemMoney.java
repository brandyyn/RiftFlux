package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityMoney;
import com.voidsrift.riftflux.morecreeps.entity.EntitySlotMachine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemMoney}: throws a bill. Bills pay down Lawyer fines and hurt Preachers. Not thrown while
 * sitting at a Slot Machine (right click there feeds the machine). The $100/$500/$1000 achievements are checked
 * centrally in {@code MoreCreepsEvents}.
 */
public class ItemMoney extends CreepsItem {
    public ItemMoney() {
        super("money", "money");
        setMaxStackSize(50);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.ridingEntity instanceof EntitySlotMachine) {
            return stack;
        }
        stack.stackSize--;
        player.playSound("random.bow", getSoundVolume(), getSoundPitch());
        if (!world.isRemote) {
            EntityMoney money = new EntityMoney(world, player);
            money.setPickupDelay(20);
            money.setNoDespawn();
            money.setThrower(player.getUniqueID().toString());
            world.spawnEntityInWorld(money);
        }
        return stack;
    }
}
