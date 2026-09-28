package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Armor base for the More Creeps port. {@code armorType} uses 1.7.10 slot indices (0 helmet, 1 chest,
 * 2 legs, 3 boots); {@code armorTexturePrefix} selects {@code textures/models/armor/<prefix>_layer_1/2.png}.
 */
public class CreepsItemArmor extends ItemArmor {
    private final String itemName;
    private final String armorTexture1;
    private final String armorTexture2;
    private final String tooltipKey;

    public CreepsItemArmor(String itemName, String textureName, ArmorMaterial material, int renderIndex, int armorType, String armorTexturePrefix) {
        super(material, renderIndex, armorType);
        this.itemName = itemName;
        String base = MoreCreeps.MODID + ":textures/models/armor/" + armorTexturePrefix;
        this.armorTexture1 = base + "_layer_1.png";
        this.armorTexture2 = base + "_layer_2.png";
        setUnlocalizedName(MoreCreeps.MODID + "." + itemName);
        setTextureName(MoreCreeps.prefix(textureName));
        setCreativeTab(MoreCreeps.CREATIVE_TAB);
        tooltipKey = CreepsItem.tooltipKey(this);
    }

    /** Same as the other constructor with a configured durability instead of the material's per-slot value. */
    public CreepsItemArmor(String itemName, String textureName, ArmorMaterial material, int renderIndex, int armorType,
                           String armorTexturePrefix, int durability) {
        this(itemName, textureName, material, renderIndex, armorType, armorTexturePrefix);
        setMaxDamage(durability);
    }

    public String getItemName() {
        return itemName;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return slot == 2 ? armorTexture2 : armorTexture1;
    }

    public float getSoundVolume() {
        return 0.5F;
    }

    public float getSoundPitch() {
        return 0.4F / ((itemRand.nextFloat() * 0.4F) + 0.8F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        CreepsItem.addTooltip(tooltipKey, lines);
    }
}
