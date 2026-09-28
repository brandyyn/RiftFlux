package com.voidsrift.riftflux.morecreeps.item;

import com.google.common.collect.Multimap;
import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;

import java.util.List;

/**
 * Sword base for the More Creeps port; see {@link CreepsItem} for naming. The 1.2.5 weapons overrode
 * {@code getDamageVsEntity} with a fixed total hit damage, overrode right click so they never block, and set
 * their own durability; all three are applied here from {@link ItemsConfig}.
 */
public class CreepsItemSword extends ItemSword {
    private final String itemName;
    private final String tooltipKey;
    /** Weapon modifier added to the player's base attack damage of 1, or NaN to keep the material's. */
    private final double weaponModifier;

    public CreepsItemSword(String itemName, String textureName, ToolMaterial material) {
        this(itemName, textureName, material, material.getMaxUses(), Float.NaN);
    }

    /**
     * @param attackDamage total damage of a hit in half-hearts (1.2.5 {@code getDamageVsEntity}); 1.7.10 adds the
     *                     player's base attack damage of 1, so the weapon modifier is one less.
     */
    public CreepsItemSword(String itemName, String textureName, ToolMaterial material, int durability, float attackDamage) {
        super(material);
        this.itemName = itemName;
        this.weaponModifier = Float.isNaN(attackDamage) ? Double.NaN : Math.max(0.0D, attackDamage - 1.0D);
        setMaxDamage(durability);
        setUnlocalizedName(MoreCreeps.MODID + "." + itemName);
        setTextureName(MoreCreeps.prefix(textureName));
        setCreativeTab(MoreCreeps.CREATIVE_TAB);
        tooltipKey = CreepsItem.tooltipKey(this);
    }

    public String getItemName() {
        return itemName;
    }

    public float getSoundVolume() {
        return 0.5F;
    }

    public float getSoundPitch() {
        return 0.4F / ((itemRand.nextFloat() * 0.4F) + 0.8F);
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public Multimap getItemAttributeModifiers() {
        Multimap multimap = super.getItemAttributeModifiers();
        if (!Double.isNaN(weaponModifier)) {
            String attackName = SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName();
            multimap.removeAll(attackName);
            multimap.put(attackName, new AttributeModifier(field_111210_e, "Weapon modifier", weaponModifier, 0));
        }
        return multimap;
    }

    /** 1.2.5 More Creeps weapons returned the stack from right click: they cannot block. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return stack;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.none;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        CreepsItem.addTooltip(tooltipKey, lines);
    }
}
