package com.voidsrift.riftflux.ferrets;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Ferret item behavior ported from the 1.12 procedure-backed item. */
public class ItemFerret extends Item {
    public static final String TAG_ENTITY_DATA = "FerretEntityData";
    private static final String KNOCKDOWN_X = "RiftFluxKnockdownX";
    private static final String KNOCKDOWN_Y = "RiftFluxKnockdownY";
    private static final String KNOCKDOWN_Z = "RiftFluxKnockdownZ";

    public ItemFerret(String unlocalizedName, String textureName) {
        setMaxDamage(0);
        setMaxStackSize(1);
        setUnlocalizedName(unlocalizedName);
        setTextureName(FerretsContent.MODID + ":" + textureName);
        setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public boolean onItemUse(
            ItemStack stack,
            EntityPlayer player,
            World world,
            int x,
            int y,
            int z,
            int side,
            float hitX,
            float hitY,
            float hitZ
    ) {
        double offsetX = 0.0D;
        double offsetY = 0.0D;
        double offsetZ = 0.0D;
        switch (side) {
            case 0:
                offsetY = -1.0D;
                break;
            case 1:
                offsetY = 1.0D;
                break;
            case 2:
                offsetZ = -1.0D;
                break;
            case 3:
                offsetZ = 1.0D;
                break;
            case 4:
                offsetX = -1.0D;
                break;
            case 5:
                offsetX = 1.0D;
                break;
            default:
                break;
        }

        double spawnX = x + 0.5D + offsetX;
        double spawnY = y + 0.5D + offsetY;
        double spawnZ = z + 0.5D + offsetZ;

        if (!world.isRemote) {
            EntityFerret ferret = new EntityFerret(world);
            if (!restoreEntityData(stack, ferret, spawnX, spawnY, spawnZ)) {
                if (this == FerretsContent.ferretItemButtercup) {
                    ferret.setTextureVariant(EntityFerret.TEXTURE_VARIANT_BUTTERCUP);
                }
                if (stack.hasDisplayName()) {
                    ferret.setCustomNameTag(stack.getDisplayName());
                }
            }

            ferret.dimension = world.provider.dimensionId;
            ferret.setLocationAndAngles(spawnX, spawnY, spawnZ, ferret.rotationYaw, ferret.rotationPitch);
            ferret.motionX = 0.0D;
            ferret.motionY = 0.0D;
            ferret.motionZ = 0.0D;
            ferret.fallDistance = 0.0F;
            if (world.spawnEntityInWorld(ferret) && !player.capabilities.isCreativeMode) {
                --stack.stackSize;
            }
        }

        return true;
    }

    public static boolean isPickupInteraction(EntityFerret ferret, EntityPlayer player) {
        return ferret != null
                && player != null
                && !ferret.isDead
                && ferret.isTamed()
                // A knocked-down ferret is carried like any knocked-down pet, not stored as an item.
                && !com.voidsrift.riftflux.pets.PetKnockdown.isKnockedDown(ferret)
                && !player.isSneaking()
                && player.getCurrentEquippedItem() == null;
    }

    /** Capture tamed ferrets with full Forge/vanilla entity NBT, including knockdown anchors. */
    public static boolean tryPickup(EntityFerret ferret, EntityPlayer player) {
        if (!isPickupInteraction(ferret, player)) {
            return false;
        }
        if (ferret.worldObj.isRemote) {
            return true;
        }

        if (ferret.ridingEntity != null) {
            ferret.mountEntity(null);
        }

        NBTTagCompound entityData = new NBTTagCompound();
        if (!ferret.writeToNBTOptional(entityData)) {
            return false;
        }
        entityData.setString("id", FerretsContent.MODID + ".Ferret");

        ItemStack captured = new ItemStack(itemFor(ferret), 1, 0);
        NBTTagCompound stackData = new NBTTagCompound();
        stackData.setTag(TAG_ENTITY_DATA, entityData);
        captured.setTagCompound(stackData);
        if (ferret.hasCustomNameTag()) {
            captured.setStackDisplayName(ferret.getCustomNameTag());
        }

        // Pickup requires the active hand to be empty, so place the captured
        // ferret directly into that same hotbar slot.
        player.inventory.setInventorySlotContents(player.inventory.currentItem, captured);
        ferret.setDead();
        player.inventory.markDirty();
        player.swingItem();
        return true;
    }

    /** Buttercup ferrets are captured as their own item so the inventory icon matches the skin. */
    private static Item itemFor(EntityFerret ferret) {
        return ferret.getTextureVariant() == EntityFerret.TEXTURE_VARIANT_BUTTERCUP
                ? FerretsContent.ferretItemButtercup : FerretsContent.ferretItem;
    }

    private static boolean restoreEntityData(ItemStack stack, EntityFerret ferret,
            double spawnX, double spawnY, double spawnZ) {
        if (stack == null || !stack.hasTagCompound()
                || !stack.getTagCompound().hasKey(TAG_ENTITY_DATA, 10)) {
            return false;
        }

        NBTTagCompound entityData = (NBTTagCompound) stack.getTagCompound()
                .getCompoundTag(TAG_ENTITY_DATA).copy();
        if (entityData.hasKey(KNOCKDOWN_X)) {
            // Knockdown health/pose remains intact, but its anchor must follow new placement.
            entityData.setDouble(KNOCKDOWN_X, spawnX);
            entityData.setDouble(KNOCKDOWN_Y, spawnY);
            entityData.setDouble(KNOCKDOWN_Z, spawnZ);
        }
        entityData.removeTag("Dimension");
        entityData.removeTag("Riding");
        ferret.readFromNBT(entityData);
        ferret.dimension = ferret.worldObj.provider.dimensionId;
        return true;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        super.hitEntity(stack, target, attacker);
        return true;
    }
}
