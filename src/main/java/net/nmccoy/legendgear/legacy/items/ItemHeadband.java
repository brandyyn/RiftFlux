package net.nmccoy.legendgear.legacy.items;

import baubles.api.BaubleType;
import baubles.api.BaublesApi;
import baubles.api.IBauble;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.nmccoy.legendgear.legacy.CommonProxy;
import net.nmccoy.legendgear.legacy.LegendGear;

@Optional.InterfaceList({
        @Optional.Interface(iface = "baubles.api.IBauble", modid = "Baubles"),
        @Optional.Interface(iface = "baubles.api.expanded.IBaubleExpanded", modid = "Baubles")
})
public class ItemHeadband extends ItemArmor implements IBaubleExpanded, IBauble {
    /** Mod presence is fixed after loading; resolved once instead of a map lookup per call. */
    private static final boolean BAUBLES_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("Baubles");
    public ItemHeadband(int par1) {
        super(LegendGear.armorHeadband, 0, 0);
        this.setUnlocalizedName("itemHeadband");
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setNoRepair();
        this.setMaxDamage(Math.max(0, LegendGear.headbandOfValorDurability));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:" + this.getUnlocalizedName().substring(5));
    }

    @Override
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(LegendGear.itemHeadband, 1, 0));
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    public static boolean isNaked(EntityPlayer player) {
        return player.getTotalArmorValue() == 0;
    }

    @Override
    public int getMaxDamage() {
        return Math.max(0, LegendGear.headbandOfValorDurability);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return this.getMaxDamage();
    }

    @Override
    public boolean isDamageable() {
        return this.getMaxDamage() > 0 && !this.getHasSubtypes();
    }

    @Override
    public boolean isDamaged(ItemStack stack) {
        return this.getMaxDamage() > 0 && super.isDamaged(stack);
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        if (this.getMaxDamage() > 0) {
            super.setDamage(stack, damage);
        }
    }

    public float getBonus(ItemStack item, float amount) {
        if (item.hasTagCompound() && item.getTagCompound().hasKey("valorBonus")) {
            return amount + item.getTagCompound().getFloat("valorBonus");
        }
        return amount + LegendGear.headbandOfValorBonusDamage;
    }

    @SubscribeEvent
    public void applyDamageBoost(LivingHurtEvent lhe) {
        if (!(lhe.source.getEntity() instanceof EntityPlayer) || !"player".equals(lhe.source.damageType)) {
            return;
        }

        EntityPlayer ep = (EntityPlayer) lhe.source.getEntity();
        ItemStack headslot = ep.getCurrentArmor(3);
        ItemStack poweredHeadband = null;
        int baubleSlot = -1;
        boolean fromBaubleSlot = false;

        if (headslot != null
                && headslot.getItem() == LegendGear.itemHeadband
                && (LegendGear.headbandOfValorDamageBonusWithArmor || ItemHeadband.isNaked(ep))) {
            poweredHeadband = headslot;
        } else if (LegendGear.headbandOfValorHeadBaubleDamageBonus && BAUBLES_LOADED) {
            baubleSlot = this.findHeadBaubleSlot(ep);
            poweredHeadband = baubleSlot >= 0 ? this.getBaubleStack(ep, baubleSlot) : null;
            fromBaubleSlot = poweredHeadband != null;
        }

        if (poweredHeadband == null) {
            return;
        }

        float newDamage = this.getBonus(poweredHeadband, lhe.ammount);
        lhe.entity.worldObj.playSoundAtEntity(lhe.entity, "assets.escalate", 0.5f, 0.8f + itemRand.nextFloat() * 0.4f);
        lhe.ammount = newDamage;
        poweredHeadband.damageItem(1, (EntityLivingBase) ep);
        if (poweredHeadband.stackSize <= 0) {
            if (fromBaubleSlot) {
                this.clearBaubleStack(ep, baubleSlot);
            } else {
                ep.inventory.armorInventory[3] = null;
            }
        }
    }

    @Override
    public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
        return armorType == 0;
    }

    @Override
    public String getArmorTexture(ItemStack itemstack, Entity entity, int slot, String type) {
        return CommonProxy.RED_HEADBAND_PNG;
    }

    @Optional.Method(modid = "Baubles")
    public BaubleType getBaubleType(ItemStack itemstack) {
        return BaubleType.UNIVERSAL;
    }

    @Optional.Method(modid = "Baubles")
    public String[] getBaubleTypes(ItemStack stack) {
        if (!LegendGear.headbandOfValorHeadBaubleDamageBonus) {
            return new String[]{BaubleExpandedSlots.invalidType};
        }
        return new String[]{BaubleExpandedSlots.headType};
    }

    @Optional.Method(modid = "Baubles")
    public void onWornTick(ItemStack itemstack, EntityLivingBase player) {
    }

    @Optional.Method(modid = "Baubles")
    public void onEquipped(ItemStack itemstack, EntityLivingBase player) {
    }

    @Optional.Method(modid = "Baubles")
    public void onUnequipped(ItemStack itemstack, EntityLivingBase player) {
    }

    @Optional.Method(modid = "Baubles")
    public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
        return LegendGear.headbandOfValorHeadBaubleDamageBonus;
    }

    @Optional.Method(modid = "Baubles")
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
        return true;
    }

    @Optional.Method(modid = "Baubles")
    private int findHeadBaubleSlot(EntityPlayer player) {
        IInventory baubles = BaublesApi.getBaubles(player);
        if (baubles == null) {
            return -1;
        }

        for (int i = 0; i < baubles.getSizeInventory(); i++) {
            if (!BaubleExpandedSlots.headType.equals(BaubleExpandedSlots.getSlotType(i))) {
                continue;
            }
            ItemStack stack = baubles.getStackInSlot(i);
            if (stack != null && stack.getItem() == LegendGear.itemHeadband) {
                return i;
            }
        }
        return -1;
    }

    @Optional.Method(modid = "Baubles")
    private ItemStack getBaubleStack(EntityPlayer player, int slot) {
        IInventory baubles = BaublesApi.getBaubles(player);
        return baubles == null || slot < 0 || slot >= baubles.getSizeInventory() ? null : baubles.getStackInSlot(slot);
    }

    @Optional.Method(modid = "Baubles")
    private void clearBaubleStack(EntityPlayer player, int slot) {
        IInventory baubles = BaublesApi.getBaubles(player);
        if (baubles == null || slot < 0 || slot >= baubles.getSizeInventory()) {
            return;
        }
        baubles.setInventorySlotContents(slot, null);
        baubles.markDirty();
    }
}
