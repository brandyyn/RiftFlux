package com.voidsrift.riftflux.deepresonance.item;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** Radiation suit piece; each worn piece raises radiation protection (see SuitProtection config). */
public class ItemRadiationSuit extends ItemArmor {
    private static final String[] NAMES = {"Helmet", "Chest", "Leggings", "Boots"};

    public ItemRadiationSuit(int armorType) {
        super(ArmorMaterial.IRON, 0, armorType);
        setUnlocalizedName("riftflux.deepresonance.radiation_suit_" + NAMES[armorType].toLowerCase());
        setTextureName(DeepResonanceContent.tex("radiationSuit" + NAMES[armorType]));
        setCreativeTab(DeepResonanceContent.tab);
    }

    public static int countPieces(EntityLivingBase entity) {
        int count = 0;
        for (int slot = 1; slot < 5; slot++) {
            ItemStack stack = entity.getEquipmentInSlot(slot);
            if (stack != null && stack.getItem() instanceof ItemRadiationSuit) {
                count++;
            }
        }
        return count;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return "riftflux:textures/models/armor/deepresonance/texture" + NAMES[armorType] + ".png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entity, ItemStack stack, int slot) {
        switch (armorType) {
            case 0: return com.voidsrift.riftflux.deepresonance.client.armor.HelmetModel.helmetModel;
            case 1: return com.voidsrift.riftflux.deepresonance.client.armor.ChestModel.chestModel;
            case 2: return com.voidsrift.riftflux.deepresonance.client.armor.LegsModel.legsModel;
            default: return com.voidsrift.riftflux.deepresonance.client.armor.BootsModel.bootsModel;
        }
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack material) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("riftflux.deepresonance.suit.desc"));
    }
}
