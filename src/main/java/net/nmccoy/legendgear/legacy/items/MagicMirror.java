package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

public class MagicMirror extends Item {
    private static final String CHARGE_SOUND = "legendgear:sine";
    private static final String NBT_OUTDOORS = "outdoors";
    @SideOnly(Side.CLIENT)
    private IIcon dimIcon;
    @SideOnly(Side.CLIENT)
    private IIcon litIcon;
    @SideOnly(Side.CLIENT)
    private IIcon activeIcon;

    public MagicMirror() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTransport);
        this.setUnlocalizedName("magicMirror");
        this.setMaxDamage(Math.max(0, LegendGear.magicMirrorDurability));
        this.setFull3D();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.dimIcon = iconRegister.registerIcon("legendgear:itemMirror_dim");
        this.litIcon = iconRegister.registerIcon("legendgear:itemMirror_lit");
        this.activeIcon = iconRegister.registerIcon("legendgear:itemMirror_active");
        this.itemIcon = this.dimIcon;
    }

    @Override
    public boolean isDamageable() {
        return this.getMaxDamage() > 0;
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 70;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!this.isNBTOutdoors(stack) && stack.hasTagCompound() && stack.getTagCompound().hasKey("lastSkyX") && world.provider.canRespawnHere()) {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        } else {
            world.playSoundAtEntity(player, "random.fizz", 0.5F, 0.5F);
        }
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int useRemaining) {
        player.clearItemInUse();
    }

    private boolean isOutdoors(EntityPlayer player, World world) {
        return world.canBlockSeeTheSky((int) Math.floor(player.posX), (int) Math.floor(player.posY + 2.1D), (int) Math.floor(player.posZ));
    }

    private boolean isNBTOutdoors(ItemStack item) {
        return item != null && item.hasTagCompound() && item.getTagCompound().getBoolean(NBT_OUTDOORS);
    }

    private void setNBTOutdoors(ItemStack stack, boolean outdoors) {
        if (stack == null) {
            return;
        }
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        stack.getTagCompound().setBoolean(NBT_OUTDOORS, outdoors);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (!(entity instanceof EntityPlayer) || world.isRemote) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }

        NBTTagCompound nbt = stack.getTagCompound();
        if (this.isOutdoors(player, world)) {
            nbt.setDouble("lastSkyX", player.posX);
            nbt.setDouble("lastSkyY", player.posY);
            nbt.setDouble("lastSkyZ", player.posZ);
            this.setNBTOutdoors(stack, true);
        } else if (world.getTotalWorldTime() < nbt.getLong("lastwarp") + 60L && nbt.hasKey("lastSkyX")) {
            this.setNBTOutdoors(stack, true);
        } else {
            this.setNBTOutdoors(stack, false);
        }
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        int duration = stack.getMaxItemUseDuration() - count;
        float progress = duration / (float) stack.getMaxItemUseDuration();

        if (player.worldObj.isRemote) {
            double theta = Math.PI * 6.0D * progress;
            double radius = 2.0D * (1.0D - progress);
            for (int i = 0; i < 3; i++) {
                LegendGear.proxy.addRuneParticle(player.worldObj, player.posX + Math.cos(theta) * radius, player.posY - player.yOffset, player.posZ + Math.sin(theta) * radius, 0.0D, 0.1D, 0.0D, 1.5F);
                theta += Math.PI * 2.0D / 3.0D;
            }
        }

        if (duration % 8 == 0 && !player.worldObj.isRemote) {
            player.worldObj.playSoundAtEntity(player, CHARGE_SOUND, 0.3F, 0.2F * (2 + duration / 8));
        }
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!this.isOutdoors(player, world) && world.provider.canRespawnHere()) {
            player.fallDistance = 0.0F;

            if (!stack.hasTagCompound()) {
                return stack;
            }

            NBTTagCompound nbt = stack.getTagCompound();
            double tx = nbt.getDouble("lastSkyX");
            double ty = nbt.getDouble("lastSkyY");
            double tz = nbt.getDouble("lastSkyZ");

            if (world.isRemote) {
                world.spawnParticle("hugeexplosion", player.posX, player.posY, player.posZ, 0.0D, 0.0D, 0.0D);
            }

            player.setPositionAndUpdate(tx, ty, tz);
            while (player.isEntityInsideOpaqueBlock()) {
                player.setPositionAndUpdate(player.posX, player.posY + 2.0D, player.posZ);
            }

            world.playSoundAtEntity(player, "portal.travel", 1.0F, 1.0F);
            if (world.isRemote) {
                world.spawnParticle("hugeexplosion", tx, ty, tz, 0.0D, 0.0D, 0.0D);
            }

            nbt.setLong("lastwarp", world.getTotalWorldTime());
            this.setNBTOutdoors(stack, true);
            if (!world.isRemote) {
                this.damageMirror(stack, player);
            }
        }

        return stack;
    }

    private void damageMirror(ItemStack stack, EntityPlayer player) {
        if (stack == null || player == null || this.getMaxDamage() <= 0) {
            return;
        }
        stack.damageItem(1, player);
        if (stack.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.dimIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return this.isNBTOutdoors(stack) ? this.litIcon : this.dimIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return this.getIconIndex(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int renderPass, EntityPlayer player, ItemStack usingItem, int useRemaining) {
        if (usingItem == stack) {
            return this.activeIcon;
        }
        return this.isNBTOutdoors(stack) ? this.litIcon : this.dimIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getItemIconForUseDuration(int useRemaining) {
        return this.activeIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack) {
        return false;
    }
}
