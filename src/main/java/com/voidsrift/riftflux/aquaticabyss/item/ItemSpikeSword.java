package com.voidsrift.riftflux.aquaticabyss.item;

import com.google.common.collect.Multimap;
import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssContent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Sword made from long billfish spikes (1.1.1 {@code SpikeSword}): 150 uses, +6.5 attack damage. */
public class ItemSpikeSword extends Item {
    public ItemSpikeSword() {
        setTextureName(AquaticAbyssContent.MODID + ":spikesword");
        setMaxDamage(150);
        setMaxStackSize(1);
        setCreativeTab(AquaticAbyssContent.CREATIVE_TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isFull3D() {
        return true;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        return true;
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase living) {
        if (block.getBlockHardness(world, x, y, z) != 0.0F) {
            stack.damageItem(2, living);
        }
        return true;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Multimap getAttributeModifiers(ItemStack stack) {
        Multimap multimap = super.getAttributeModifiers(stack);
        multimap.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
                new AttributeModifier(field_111210_e, "Weapon modifier", 6.5D, 0));
        return multimap;
    }
}
