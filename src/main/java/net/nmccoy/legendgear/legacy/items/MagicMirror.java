package net.nmccoy.legendgear.legacy.items;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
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
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.PlayerStarstatsExtension;

import java.util.List;

public class MagicMirror extends Item {
    private static final String CHARGE_SOUND = "legendgear:sine";
    private static final String NBT_OUTDOORS = "outdoors";
    private static final String NBT_LAST_SKY_X = "lastSkyX";
    private static final String NBT_LAST_SKY_Y = "lastSkyY";
    private static final String NBT_LAST_SKY_Z = "lastSkyZ";
    private static final String NBT_LAST_SKY_DIMENSION = "lastSkyDimension";
    private static final String NBT_LAST_WARP = "lastwarp";
    private static final String NBT_LAST_MAIN_INVENTORY_TICK = "lastMagicMirrorInventoryTick";
    private static final String NBT_MANA_USE_ACTIVE = "magicMirrorManaUseActive";
    private static final String NBT_MANA_USE_TOTAL = "magicMirrorManaUseTotal";
    private static final String NBT_MANA_DRAINED = "magicMirrorManaDrained";
    private static final float MANA_EPSILON = 0.0001F;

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
        CreativeTabs itemTab = this.getCreativeTab();
        return LegendGear.creativeTab == null || LegendGear.creativeTab == itemTab
                ? new CreativeTabs[]{itemTab}
                : new CreativeTabs[]{itemTab, LegendGear.creativeTab};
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
        if (LocalLooksContent.isEnabled() && player.isSneaking()) {
            if (isUsableInventoryStack(player, stack, -1)) {
                if (world.isRemote) {
                    LocalLooksContent.openMirrorGui(player, BackhandCompat.isOffhandStack(player, stack));
                }
                return stack;
            }
            clearPositionData(stack);
            clearManaUse(stack);
            stopUse(world, player);
            return stack;
        }

        if (!isUsableInventoryStack(player, stack, -1)) {
            clearPositionData(stack);
            clearManaUse(stack);
            stopUse(world, player);
            return stack;
        }

        if (stack.hasTagCompound()
                && stack.getTagCompound().hasKey(NBT_LAST_MAIN_INVENTORY_TICK)
                && world.getTotalWorldTime() > stack.getTagCompound().getLong(NBT_LAST_MAIN_INVENTORY_TICK) + 1L) {
            clearPositionData(stack);
            clearManaUse(stack);
        }

        if (!LegendGear.magicMirrorAllowed) {
            clearPositionData(stack);
            clearManaUse(stack);
            stopUse(world, player);
            return stack;
        }

        if (!this.isNBTOutdoors(stack)
                && this.hasUsablePosition(stack, world)
                && world.provider.canRespawnHere()) {
            if (!world.isRemote && !beginManaUse(stack, player)) {
                stopUse(world, player);
                return stack;
            }
            if (!world.isRemote) {
                resetManaUse(stack);
            }
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        } else {
            stopUse(world, player);
        }
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int useRemaining) {
        clearManaUse(stack);
        player.clearItemInUse();
    }

    private boolean isOutdoors(EntityPlayer player, World world) {
        return world.canBlockSeeTheSky(
                (int) Math.floor(player.posX),
                (int) Math.floor(player.posY + 2.1D),
                (int) Math.floor(player.posZ)
        );
    }

    private boolean isNBTOutdoors(ItemStack item) {
        return item != null && item.hasTagCompound() && item.getTagCompound().getBoolean(NBT_OUTDOORS);
    }

    private NBTTagCompound getOrCreateTag(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        return stack.getTagCompound();
    }

    private boolean hasUsablePosition(ItemStack stack, World world) {
        if (stack == null || !stack.hasTagCompound() || world == null || world.provider == null) {
            return false;
        }
        NBTTagCompound nbt = stack.getTagCompound();
        if (!nbt.hasKey(NBT_LAST_SKY_X)
                || !nbt.hasKey(NBT_LAST_SKY_Y)
                || !nbt.hasKey(NBT_LAST_SKY_Z)
                || !nbt.hasKey(NBT_LAST_SKY_DIMENSION)
                || !nbt.hasKey(NBT_LAST_MAIN_INVENTORY_TICK)) {
            return false;
        }
        long tick = world.getTotalWorldTime();
        long lastInventoryTick = nbt.getLong(NBT_LAST_MAIN_INVENTORY_TICK);
        return nbt.getInteger(NBT_LAST_SKY_DIMENSION) == world.provider.dimensionId
                && lastInventoryTick <= tick
                && tick - lastInventoryTick <= 1L;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (!(entity instanceof EntityPlayer) || world.isRemote) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        if (!isUsableInventoryStack(player, stack, slot)) {
            clearPositionData(stack);
            clearManaUse(stack);
            return;
        }

        NBTTagCompound nbt = this.getOrCreateTag(stack);
        long now = world.getTotalWorldTime();
        if (nbt.hasKey(NBT_LAST_MAIN_INVENTORY_TICK)
                && now > nbt.getLong(NBT_LAST_MAIN_INVENTORY_TICK) + 1L) {
            clearPositionData(stack);
        }
        nbt = this.getOrCreateTag(stack);
        nbt.setLong(NBT_LAST_MAIN_INVENTORY_TICK, now);

        if (!LegendGear.magicMirrorAllowed) {
            clearPositionData(stack);
            return;
        }

        if (this.isOutdoors(player, world)) {
            nbt.setDouble(NBT_LAST_SKY_X, player.posX);
            nbt.setDouble(NBT_LAST_SKY_Y, player.posY);
            nbt.setDouble(NBT_LAST_SKY_Z, player.posZ);
            nbt.setInteger(NBT_LAST_SKY_DIMENSION, world.provider.dimensionId);
            nbt.setBoolean(NBT_OUTDOORS, true);
        } else if (world.getTotalWorldTime() < nbt.getLong(NBT_LAST_WARP) + 60L
                && nbt.hasKey(NBT_LAST_SKY_X)
                && nbt.getInteger(NBT_LAST_SKY_DIMENSION) == world.provider.dimensionId) {
            nbt.setBoolean(NBT_OUTDOORS, true);
        } else {
            nbt.setBoolean(NBT_OUTDOORS, false);
        }
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
        int duration = this.getMaxItemUseDuration(stack) - count;
        float progress = duration / (float) this.getMaxItemUseDuration(stack);

        if (player.worldObj.isRemote) {
            double theta = Math.PI * 6.0D * progress;
            double radius = 2.0D * (1.0D - progress);
            for (int i = 0; i < 3; i++) {
                if (LegendGear.proxy != null) {
                    LegendGear.proxy.addRuneParticle(
                            player.worldObj,
                            player.posX + Math.cos(theta) * radius,
                            player.posY - player.yOffset,
                            player.posZ + Math.sin(theta) * radius,
                            0.0D,
                            0.1D,
                            0.0D,
                            1.5F
                    );
                }
                theta += Math.PI * 2.0D / 3.0D;
            }
        }

        if (!player.worldObj.isRemote) {
            if (!isUsableInventoryStack(player, stack, -1)
                    || !drainManaForTick(stack, player, count)) {
                clearManaUse(stack);
                player.clearItemInUse();
                return;
            }
            if (duration % 8 == 0) {
                player.worldObj.playSoundAtEntity(player, CHARGE_SOUND, 0.3F, 0.2F * (2 + duration / 8));
            }
        }
    }

    private boolean beginManaUse(ItemStack stack, EntityPlayer player) {
        if (!ModConfig.legendGearLegacyMagicMirrorManaEnabled
                || ModConfig.legendGearLegacyMagicMirrorManaCost <= 0.0F
                || player.capabilities.isCreativeMode) {
            return true;
        }
        PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
        return stats != null && PlayerStarstatsExtension.availableMana(player) > MANA_EPSILON;
    }

    private boolean drainManaForTick(ItemStack stack, EntityPlayer player, int count) {
        if (!ModConfig.legendGearLegacyMagicMirrorManaEnabled
                || ModConfig.legendGearLegacyMagicMirrorManaCost <= 0.0F
                || player.capabilities.isCreativeMode) {
            return true;
        }

        NBTTagCompound nbt = this.getOrCreateTag(stack);
        float total = nbt.getFloat(NBT_MANA_USE_TOTAL);
        if (!nbt.getBoolean(NBT_MANA_USE_ACTIVE)) {
            return false;
        }

        int elapsed = this.getMaxItemUseDuration(stack) - count;
        if (elapsed < 1) {
            return true;
        }
        if (elapsed > this.getMaxItemUseDuration(stack)) {
            elapsed = this.getMaxItemUseDuration(stack);
        }

        float targetDrained = elapsed >= this.getMaxItemUseDuration(stack)
                ? total
                : total * elapsed / (float) this.getMaxItemUseDuration(stack);
        float alreadyDrained = nbt.getFloat(NBT_MANA_DRAINED);
        float amount = targetDrained - alreadyDrained;
        if (amount <= MANA_EPSILON) {
            return true;
        }

        PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
        if (stats == null) {
            return false;
        }
        float available = Math.max(0.0F, PlayerStarstatsExtension.availableMana(player));
        if (available <= MANA_EPSILON) {
            return false;
        }

        float paid = Math.min(amount, available);
        stats.expendMana(stack, paid);
        nbt.setFloat(NBT_MANA_DRAINED, alreadyDrained + paid);
        return paid + MANA_EPSILON >= amount;
    }

    private boolean isManaUseComplete(ItemStack stack, EntityPlayer player) {
        if (player.worldObj.isRemote) {
            return true;
        }
        if (!ModConfig.legendGearLegacyMagicMirrorManaEnabled
                || ModConfig.legendGearLegacyMagicMirrorManaCost <= 0.0F
                || player.capabilities.isCreativeMode) {
            return true;
        }
        return stack.hasTagCompound()
                && stack.getTagCompound().getBoolean(NBT_MANA_USE_ACTIVE)
                && stack.getTagCompound().getFloat(NBT_MANA_DRAINED)
                + MANA_EPSILON >= stack.getTagCompound().getFloat(NBT_MANA_USE_TOTAL);
    }

    private void resetManaUse(ItemStack stack) {
        NBTTagCompound nbt = this.getOrCreateTag(stack);
        nbt.setBoolean(NBT_MANA_USE_ACTIVE, true);
        nbt.setFloat(NBT_MANA_USE_TOTAL, Math.max(0.0F, ModConfig.legendGearLegacyMagicMirrorManaCost));
        nbt.setFloat(NBT_MANA_DRAINED, 0.0F);
    }

    private void clearManaUse(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return;
        }
        NBTTagCompound nbt = stack.getTagCompound();
        nbt.removeTag(NBT_MANA_USE_ACTIVE);
        nbt.removeTag(NBT_MANA_USE_TOTAL);
        nbt.removeTag(NBT_MANA_DRAINED);
    }

    private void clearPositionData(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) {
            return;
        }
        NBTTagCompound nbt = stack.getTagCompound();
        nbt.removeTag(NBT_OUTDOORS);
        nbt.removeTag(NBT_LAST_SKY_X);
        nbt.removeTag(NBT_LAST_SKY_Y);
        nbt.removeTag(NBT_LAST_SKY_Z);
        nbt.removeTag(NBT_LAST_SKY_DIMENSION);
        nbt.removeTag(NBT_LAST_WARP);
    }

    private void stopUse(World world, EntityPlayer player) {
        if (!world.isRemote) {
            world.playSoundAtEntity(player, "random.fizz", 0.5F, 0.5F);
        }
        player.clearItemInUse();
    }

    private boolean isUsableInventoryStack(EntityPlayer player, ItemStack stack, int slot) {
        if (!ModConfig.legendGearLegacyMagicMirrorInventoryOnly) {
            return true;
        }
        if (player == null || player.inventory == null || stack == null) {
            return false;
        }
        if (slot >= 0
                && slot < player.inventory.mainInventory.length
                && player.inventory.mainInventory[slot] == stack) {
            return true;
        }
        if (player.getHeldItem() == stack) {
            return true;
        }
        return BackhandCompat.getOffhandItem(player) == stack;
    }

    public static boolean isLocalLooksStackActive(EntityPlayer player, boolean offhand) {
        if (player == null || LegendGear.magicMirror == null) {
            return false;
        }
        ItemStack stack = offhand
                ? BackhandCompat.getOffhandItem(player)
                : BackhandCompat.getMainhandItem(player);
        return stack != null && stack.getItem() == LegendGear.magicMirror;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!LegendGear.magicMirrorAllowed
                || !isUsableInventoryStack(player, stack, -1)
                || !this.hasUsablePosition(stack, world)
                || this.isOutdoors(player, world)
                || !world.provider.canRespawnHere()
                || !isManaUseComplete(stack, player)) {
            clearManaUse(stack);
            return stack;
        }

        player.fallDistance = 0.0F;

        if (!stack.hasTagCompound()) {
            clearManaUse(stack);
            return stack;
        }

        NBTTagCompound nbt = stack.getTagCompound();
        double tx = nbt.getDouble(NBT_LAST_SKY_X);
        double ty = nbt.getDouble(NBT_LAST_SKY_Y);
        double tz = nbt.getDouble(NBT_LAST_SKY_Z);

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

        nbt.setLong(NBT_LAST_WARP, world.getTotalWorldTime());
        nbt.setBoolean(NBT_OUTDOORS, true);
        clearManaUse(stack);
        if (!world.isRemote) {
            this.damageMirror(stack, player);
        }
        return stack;
    }

    private void damageMirror(ItemStack stack, EntityPlayer player) {
        if (stack == null || player == null || this.getMaxDamage() <= 0) {
            return;
        }
        stack.damageItem(1, player);
        if (stack.stackSize <= 0 && player.inventory.getCurrentItem() == stack) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (LocalLooksContent.isEnabled()) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("item.magicMirror.localLooks"));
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
