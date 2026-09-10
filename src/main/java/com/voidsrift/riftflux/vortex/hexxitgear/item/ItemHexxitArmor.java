package com.voidsrift.riftflux.vortex.hexxitgear.item;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.client.model.ModelHoodHelmet;
import com.voidsrift.riftflux.vortex.hexxitgear.client.model.ModelSageHood;
import com.voidsrift.riftflux.vortex.hexxitgear.client.model.ModelScaleHelmet;
import com.voidsrift.riftflux.vortex.hexxitgear.client.model.ModelSkullHelmet;
import com.voidsrift.riftflux.vortex.hexxitgear.core.HexxitGearSet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.ISpecialArmor;
import rpgInventory.item.RpgInventoryTooltips;

import java.util.List;

public final class ItemHexxitArmor extends ItemArmor implements ISpecialArmor {
    private final HexxitGearSet set;

    @SideOnly(Side.CLIENT)
    private ModelBiped helmetModel;

    public ItemHexxitArmor(HexxitGearSet set, int armorType) {
        this(set, armorType, ArmorMaterial.DIAMOND);
    }

    public ItemHexxitArmor(HexxitGearSet set, int armorType, ArmorMaterial material) {
        super(material, 0, armorType);
        this.set = set;
        setCreativeTab(CreativeTabs.tabCombat);
    }

    public HexxitGearSet getSet() {
        return set;
    }

    @Override
    public ArmorProperties getProperties(EntityLivingBase player, ItemStack armor, DamageSource source,
                                         double damage, int slot) {
        return new ArmorProperties(1, damageReduceAmount / 22.0D, armor.getMaxDamage() + 1);
    }

    @Override
    public int getArmorDisplay(EntityPlayer player, ItemStack armor, int slot) {
        return damageReduceAmount;
    }

    @Override
    public void damageArmor(EntityLivingBase entity, ItemStack stack, DamageSource source, int damage, int slot) {
        if (entity instanceof EntityPlayer
                && !((EntityPlayer) entity).capabilities.isCreativeMode
                && stack.getItemDamage() < stack.getMaxDamage()) {
            stack.setItemDamage(stack.getItemDamage() + 1);
        }
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        if ((set == HexxitGearSet.THIEF || set == HexxitGearSet.MAGICIAN)
                && entity instanceof EntityPlayer
                && ((EntityPlayer) entity).isPotionActive(Potion.invisibility)) {
            return "riftflux:textures/armor/hexxitgear/invisible.png";
        }
        if (slot == 0) {
            return "riftflux:textures/armor/hexxitgear/" + helmetTexture();
        }
        return "riftflux:textures/armor/hexxitgear/" + armorTexture(stack.getItem() == leggingsItem());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int armorSlot) {
        if (armorSlot != 0) {
            return null;
        }
        if (helmetModel == null) {
            switch (set) {
                case TRIBAL: helmetModel = new ModelSkullHelmet(); break;
                case THIEF: helmetModel = new ModelHoodHelmet(); break;
                case SCALE: helmetModel = new ModelScaleHelmet(); break;
                case MAGICIAN: helmetModel = new ModelSageHood(); break;
                default: throw new IllegalStateException(set.name());
            }
        }
        helmetModel.isSneak = entity.isSneaking();
        return helmetModel;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        info.add(EnumChatFormatting.BLUE + StatCollector.translateToLocal(set.getTooltipKey()));
        info.add(EnumChatFormatting.DARK_AQUA
                + StatCollector.translateToLocal("tooltip.hexxitgear.set.requirement"));
        info.add(EnumChatFormatting.AQUA + StatCollector.translateToLocal("tooltip.hexxitgear.set.passive"));
        for (String bonusKey : set.getBonusKeys()) {
            info.add(EnumChatFormatting.GRAY + "- " + StatCollector.translateToLocal(bonusKey));
        }
        if (set == HexxitGearSet.MAGICIAN) {
            info.add(EnumChatFormatting.GRAY + "- " + RpgInventoryTooltips.translateFormatted(
                    "tooltip.hexxitgear.set.magician.mana",
                    formatNumber(ModConfig.rpgInventoryMagicianLegendGearManaDiscountPercent)));
            info.add(EnumChatFormatting.GRAY + "- " + RpgInventoryTooltips.translateFormatted(
                    "tooltip.hexxitgear.set.magician.spellDamage",
                    formatNumber(ModConfig.rpgInventoryMagicianLegendGearSpellDamage)));
        }
        info.add(EnumChatFormatting.LIGHT_PURPLE
                + StatCollector.translateToLocal("tooltip.hexxitgear.set.ability"));
        info.add(EnumChatFormatting.GRAY + "- "
                + StatCollector.translateToLocal(set.getAbilityKey()) + ": "
                + StatCollector.translateToLocal(set.getAbilityDescriptionKey()));
        info.add(EnumChatFormatting.DARK_GRAY
                + StatCollector.translateToLocal("tooltip.hexxitgear.set.activation"));
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return EnumChatFormatting.YELLOW + super.getItemStackDisplayName(stack);
    }

    private static String formatNumber(float value) {
        return value == (int)value ? Integer.toString((int)value) : Float.toString(value);
    }

    private ItemArmor leggingsItem() {
        switch (set) {
            case TRIBAL: return (ItemArmor) HexxitGearItems.tribalLeggings;
            case THIEF: return (ItemArmor) HexxitGearItems.thiefLeggings;
            case SCALE: return (ItemArmor) HexxitGearItems.scaleLeggings;
            case MAGICIAN: return (ItemArmor) HexxitGearItems.magicLeggings;
            default: throw new IllegalStateException(set.name());
        }
    }

    private String helmetTexture() {
        switch (set) {
            case TRIBAL: return "SkullHelmet.png";
            case THIEF: return "HoodHelmet.png";
            case SCALE: return "ScaleHelmet.png";
            case MAGICIAN: return "SageHood.png";
            default: throw new IllegalStateException(set.name());
        }
    }

    private String armorTexture(boolean leggings) {
        String base;
        switch (set) {
            case TRIBAL: base = "tribal"; break;
            case THIEF: base = "thief"; break;
            case SCALE: base = "scale"; break;
            case MAGICIAN: base = "sage"; break;
            default: throw new IllegalStateException(set.name());
        }
        return base + (leggings ? "2" : "") + ".png";
    }
}
