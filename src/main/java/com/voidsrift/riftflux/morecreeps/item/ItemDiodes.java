package com.voidsrift.riftflux.morecreeps.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * 1.2.5 Diodes, dropped by Growbot Gregg and crafted into Bombs. Using one zaps the player: a spark of red dust at
 * head height and one half-heart lost.
 */
public class ItemDiodes extends CreepsItem {
    private static final String SOUND = "morecreeps:diode";

    public ItemDiodes() {
        super("diodes", "diodes");
        setMaxStackSize(36);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.swingItem();
        if (!world.isRemote) {
            world.playSoundAtEntity(player, SOUND, 1.0F, 1.0F);
            if (world instanceof WorldServer) {
                ((WorldServer) world).func_147487_a("reddust", player.posX, player.boundingBox.minY + 1.42D, player.posZ,
                        itemRand.nextInt(15) + 5, 0.2D, 0.0D, 0.2D, 0.0D);
            }
            // 1.2.5 subtracted one health point directly; magic damage ignores armour the same way.
            player.attackEntityFrom(DamageSource.magic, 1.0F);
        }
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        return stack;
    }
}
