package rpgInventory.item.armor;

import net.minecraft.item.ItemStack;

public class ItemRpgCape extends ItemRpgInvArmor {
    private final String stackUnlocalizedName;

    public ItemRpgCape(int maxDamage, int color, String texture, String stackUnlocalizedName) {
        super(CLOAK, maxDamage, color, texture);
        this.stackUnlocalizedName = stackUnlocalizedName;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return this.stackUnlocalizedName;
    }
}
