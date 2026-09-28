package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntitySchlump;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * 1.2.5 {@code CREEPSItemBabyJarFull}. Right-click a block to release the baby as a Schlump (the jar comes back
 * empty); sneak-use to drink it instead, which heals 10 hearts, makes the player throw up and uses up the jar.
 */
public class ItemBabyJarFull extends CreepsItem {
    private static final int healAmount = 20;

    public ItemBabyJarFull() {
        super("baby_jar_full", "babyjarfull");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.isSneaking()) {
            player.playSound(CreepsSounds.barfSound, 1.0F, 1.0F);
            stack.stackSize--;
            if (!world.isRemote) {
                ItemLimbs.barf(world, player);
            }
            player.heal(healAmount);
            return stack;
        }

        // 1.2.5 traced 5 blocks from the eye position, stopping on liquids; the vanilla helper does the same.
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            if (!world.isRemote) {
                EntitySchlump schlump = new EntitySchlump(world);
                schlump.determineBaseTexture();
                schlump.setInitialHealth();
                schlump.setLocationAndAngles(hit.blockX + 0.5D, hit.blockY + 1, hit.blockZ + 0.5D, player.rotationYaw, 0.0F);
                schlump.setOwner(player);
                world.spawnEntityInWorld(schlump);
            }
            return new ItemStack(CreepsItems.babyJarEmpty);
        }

        return stack;
    }
}
