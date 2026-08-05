package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityShotHook;

public class ItemHookshot extends Item {
    private static final String TAG_HOOK_ENTITY_ID = "RiftFluxHookEntityId";

    @SideOnly(Side.CLIENT)
    public IIcon iconNormal;
    @SideOnly(Side.CLIENT)
    public IIcon iconFired;
    @SideOnly(Side.CLIENT)
    public IIcon iconBarb;

    public ItemHookshot() {
        this.setMaxDamage(getConfiguredDurability());
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setUnlocalizedName("itemHookshot");
        this.setFull3D();
    }

    @Override
    public int getMaxDamage() {
        return getConfiguredDurability();
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return getConfiguredDurability();
    }

    @Override
    public boolean isDamageable() {
        return getConfiguredDurability() > 0 && !this.getHasSubtypes();
    }

    @Override
    public boolean isDamaged(ItemStack stack) {
        return getConfiguredDurability() > 0 && super.isDamaged(stack);
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        if (getConfiguredDurability() > 0) {
            super.setDamage(stack, damage);
        } else {
            super.setDamage(stack, 0);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = this.iconNormal = iconRegister.registerIcon("legendgear:itemHookshot");
        this.iconFired = iconRegister.registerIcon("legendgear:itemHookshot_fired");
        this.iconBarb = iconRegister.registerIcon("legendgear:itemHookshot_barb");
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public boolean isFull3D() {
        return true;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int renderPass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        if (getHookEntityId(stack) > 0) {
            return this.iconFired;
        }
        if (usingItem != null && usingItem.getItem() == this && useRemaining > 0 && useRemaining < this.getMaxItemUseDuration(usingItem) - 3) {
            return this.iconFired;
        }
        return this.iconNormal;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getItemIconForUseDuration(int useRemaining) {
        return this.iconFired;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        super.onUsingTick(stack, player, count);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player == null || stack == null) {
            return stack;
        }

        if (!world.isRemote) {
            int hookId = getHookEntityId(stack);
            if (hookId > 0) {
                EntityShotHook hook = getLiveHook(world, hookId);
                if (hook != null) {
                    hook.setDead();
                    clearHookEntityId(stack);
                    return stack;
                }
                clearHookEntityId(stack);
            }

            EntityShotHook hook = new EntityShotHook(world, player);
            world.spawnEntityInWorld(hook);
            setHookEntityId(stack, hook.getEntityId());
            world.playSoundAtEntity(player, "random.bow", 1.0F, 1.0F);

            if (!player.capabilities.isCreativeMode && getConfiguredDurability() > 0) {
                stack.damageItem(1, player);
            }
            if (stack.stackSize == 0 && player.getCurrentEquippedItem() != null) {
                player.destroyCurrentEquippedItem();
            }
        }
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int useCount) {
        super.onPlayerStoppedUsing(stack, world, player, useCount);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, net.minecraft.entity.Entity entity, int slot, boolean held) {
        super.onUpdate(stack, world, entity, slot, held);
        if (world == null || world.isRemote || stack == null) {
            return;
        }
        int hookId = getHookEntityId(stack);
        if (hookId > 0 && getLiveHook(world, hookId) == null) {
            clearHookEntityId(stack);
        }
    }

    public static boolean stackMatchesHook(ItemStack stack, int hookEntityId) {
        return stack != null && stack.getItem() instanceof ItemHookshot && getHookEntityId(stack) == hookEntityId;
    }

    public static void clearMatchingHook(EntityPlayer player, int hookEntityId) {
        ItemStack stack = findHookStack(player, hookEntityId);
        if (stack != null) {
            clearHookEntityId(stack);
        }
    }

    public static ItemStack findHookStack(EntityPlayer player, int hookEntityId) {
        if (player == null || hookEntityId <= 0) {
            return null;
        }
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stackMatchesHook(stack, hookEntityId)) {
                return stack;
            }
        }
        return null;
    }

    private static EntityShotHook getLiveHook(World world, int hookId) {
        net.minecraft.entity.Entity entity = world.getEntityByID(hookId);
        if (entity instanceof EntityShotHook && !entity.isDead) {
            return (EntityShotHook) entity;
        }
        return null;
    }

    private static int getConfiguredDurability() {
        return Math.max(0, LegendGear.hookshotDurability);
    }

    private static int getHookEntityId(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return 0;
        }
        return stack.getTagCompound().getInteger(TAG_HOOK_ENTITY_ID);
    }

    private static void setHookEntityId(ItemStack stack, int entityId) {
        if (stack == null) {
            return;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setInteger(TAG_HOOK_ENTITY_ID, entityId);
    }

    private static void clearHookEntityId(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return;
        }
        stack.getTagCompound().removeTag(TAG_HOOK_ENTITY_ID);
    }
}
