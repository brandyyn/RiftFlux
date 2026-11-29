package com.voidsrift.riftflux.spawner;

import com.voidsrift.riftflux.kimchi.EntityKimchi;
import com.voidsrift.riftflux.pets.PetKnockdown;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public final class ItemMonsterCage extends ItemBlock {
    private static final String PET_TAG = "Kimchi";

    public ItemMonsterCage(Block block) {
        super(block);
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return containsKimchi(stack) ? 1 : super.getItemStackLimit(stack);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        if (!containsKimchi(stack)) {
            return super.getItemStackDisplayName(stack);
        }
        String petName = stack.getTagCompound().getCompoundTag(PET_TAG).getString("CustomName");
        if (petName.isEmpty()) {
            petName = StatCollector.translateToLocal("entity.riftflux.Kimchi.name");
        }
        return StatCollector.translateToLocalFormatted("item.riftflux.caged_kimchi.name", petName);
    }

    static ItemStack occupiedStack(Block block, NBTTagCompound pet) {
        ItemStack stack = new ItemStack(block);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag(PET_TAG, pet);
        stack.setTagCompound(tag);
        return stack;
    }

    public static boolean containsKimchi(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey(PET_TAG, 10);
    }

    public static boolean capture(EntityKimchi kimchi, EntityPlayer player, ItemStack held) {
        if (held == null || !(held.getItem() instanceof ItemMonsterCage) || containsKimchi(held)
                || !kimchi.isEntityAlive() || !kimchi.func_152114_e(player)
                || kimchi.ridingEntity != null || kimchi.riddenByEntity != null || PetKnockdown.isKnockedDown(kimchi)) {
            return false;
        }
        World world = kimchi.worldObj;
        if (world.isRemote) {
            return true;
        }

        NBTTagCompound pet = new NBTTagCompound();
        kimchi.writeToNBT(pet);
        ItemStack captured = occupiedStack(MonsterCageContent.monsterCage, pet);
        if (held.stackSize > 1) {
            ItemStack remaining = held.copy();
            --remaining.stackSize;
            int emptySlot = player.inventory.getFirstEmptyStack();
            if (emptySlot >= 0) {
                player.inventory.setInventorySlotContents(emptySlot, remaining);
            } else if (!world.spawnEntityInWorld(new EntityItem(world, player.posX, player.posY, player.posZ, remaining))) {
                return false;
            }
        }
        player.inventory.setInventorySlotContents(player.inventory.currentItem, captured);
        player.inventory.markDirty();
        PetRosterService.suspendStoredPet(kimchi);
        kimchi.setDead();
        return true;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ, int metadata) {
        if (!containsKimchi(stack)) {
            return super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata);
        }
        if (!super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, BlockMonsterCage.OCCUPIED)) {
            return false;
        }
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (!(tile instanceof TileKimchiCage)) {
                return false;
            }
            ((TileKimchiCage) tile).store((NBTTagCompound) stack.getTagCompound().getCompoundTag(PET_TAG).copy());
        }
        // Creative mode restores the item count after placement. Clear the payload so that cannot copy the pet.
        stack.getTagCompound().removeTag(PET_TAG);
        if (stack.getTagCompound().hasNoTags()) {
            stack.setTagCompound(null);
        }
        return true;
    }
}
