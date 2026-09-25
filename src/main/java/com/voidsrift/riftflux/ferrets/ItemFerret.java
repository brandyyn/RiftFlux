package com.voidsrift.riftflux.ferrets;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** Ferret item behavior ported from the 1.12 procedure-backed item. */
public class ItemFerret extends Item {
    public static final String TAG_ENTITY_DATA = "FerretEntityData";
    private static final String KNOCKDOWN_X = "RiftFluxKnockdownX";
    private static final String KNOCKDOWN_Y = "RiftFluxKnockdownY";
    private static final String KNOCKDOWN_Z = "RiftFluxKnockdownZ";

    @SideOnly(Side.CLIENT)
    private IIcon defaultIcon;
    @SideOnly(Side.CLIENT)
    private IIcon buttercupIcon;

    public ItemFerret() {
        setMaxDamage(0);
        setMaxStackSize(1);
        setUnlocalizedName("ferretitem");
        setTextureName(FerretsContent.MODID + ":ferret_item");
        setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        // Keep Item.itemIcon initialized for legacy inventory/model render paths.
        // The stack-sensitive getIcon method still selects the Buttercup icon when
        // the captured entity NBT contains that variant.
        super.registerIcons(iconRegister);
        defaultIcon = itemIcon;
        buttercupIcon = iconRegister.registerIcon(FerretsContent.MODID + ":ferret_item_buttercup");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return isButtercupStack(stack) ? buttercupIcon : defaultIcon;
    }

    private static boolean isButtercupStack(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()
                || !stack.getTagCompound().hasKey(TAG_ENTITY_DATA, 10)) {
            return false;
        }
        NBTTagCompound entityData = stack.getTagCompound().getCompoundTag(TAG_ENTITY_DATA);
        return entityData.getByte(EntityFerret.NBT_TEXTURE_VARIANT)
                == EntityFerret.TEXTURE_VARIANT_BUTTERCUP;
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
                String displayName = stack.getDisplayName();
                if (!"Ferret".equals(displayName)) {
                    ferret.setCustomNameTag(displayName);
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

        ItemStack captured = new ItemStack(FerretsContent.ferretItem, 1, 0);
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
