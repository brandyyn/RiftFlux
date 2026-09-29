package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntitySlotMachine;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * 1.2.5 Slot Machine item: aimed at stone, cobblestone, mossy cobblestone, gravel, grass or planks within reach, it
 * sets up a Slot Machine on top of that block (facing the player); aimed at anything else it just fizzles.
 */
public class ItemSlotMachine extends CreepsItem {
    public ItemSlotMachine() {
        super("slot_machine", "slotmachine");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.swingItem();
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK || world.isRemote) {
            return stack;
        }

        int x = hit.blockX;
        int y = hit.blockY;
        int z = hit.blockZ;
        Block target = world.getBlock(x, y, z);
        // Tall grass, flowers, snow layers and the like: the machine stands on the block under them (cleared below).
        if (target.isReplaceable(world, x, y, z) && y > 0) {
            y--;
            target = world.getBlock(x, y, z);
        }
        // 1.2.5 only stood on stone, cobblestone, gravel, grass and planks; any block with room above it works now.
        if (!target.getMaterial().isSolid() || !world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z)) {
            world.playSoundAtEntity(player, CreepsSounds.miningGemBadSound, 1.0F, 1.0F);
            return stack;
        }

        world.playSoundAtEntity(player, CreepsSounds.miningGemSound, 1.0F, 1.0F);
        if (world instanceof WorldServer) {
            ((WorldServer) world).func_147487_a("explode", x + 0.75D, y + 1.75D, z + 0.75D, 20, 0.4D, 0.7D, 0.4D, 0.02D);
        }

        if (!world.isAirBlock(x, y + 1, z) && world.getBlock(x, y + 1, z).isReplaceable(world, x, y + 1, z)) {
            world.setBlockToAir(x, y + 1, z);
        }
        EntitySlotMachine machine = new EntitySlotMachine(world);
        // 1.2.5 placed it at the block corner and then turned it to yaw 0; it now stands centred, seat towards the player.
        float yaw = player.rotationYaw + 180.0F;
        machine.setLocationAndAngles(x + 0.5D, y + 1, z + 0.5D, yaw, 0.0F);
        machine.rotationYawHead = yaw;
        machine.renderYawOffset = yaw;
        machine.prevRenderYawOffset = yaw;
        machine.setInitialHealth();
        world.spawnEntityInWorld(machine);

        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
        }
        return stack;
    }
}
