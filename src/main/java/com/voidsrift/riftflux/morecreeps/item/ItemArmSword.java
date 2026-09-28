package com.voidsrift.riftflux.morecreeps.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/** 1.2.5 {@code CREEPSItemArmSword}: diamond-grade sword with 64 uses and a fixed 5 damage. */
public class ItemArmSword extends CreepsItemSword {
    public ItemArmSword() {
        super("arm_sword", "armsword", ToolMaterial.EMERALD, ItemsConfig.ARM_SWORD_DURABILITY, ItemsConfig.ARM_SWORD_DAMAGE);
    }

    /** 1.2.5 dug every block at speed 3. */
    @Override
    public float func_150893_a(ItemStack stack, Block block) {
        return 3.0F;
    }

    /** The arm sword harvests nothing, not even cobwebs. */
    @Override
    public boolean func_150897_b(Block block) {
        return false;
    }
}
