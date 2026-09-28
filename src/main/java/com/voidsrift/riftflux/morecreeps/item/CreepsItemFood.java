package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

import java.util.List;

/** Always-edible food base for the More Creeps port; see {@link CreepsItem} for naming. */
public abstract class CreepsItemFood extends ItemFood {
    private final String itemName;
    private final String tooltipKey;

    public CreepsItemFood(String itemName, String textureName, int amount, float saturation, boolean wolfFood) {
        super(amount, saturation, wolfFood);
        this.itemName = itemName;
        setAlwaysEdible();
        setUnlocalizedName(MoreCreeps.MODID + "." + itemName);
        setTextureName(MoreCreeps.prefix(textureName));
        setCreativeTab(MoreCreeps.CREATIVE_TAB);
        tooltipKey = CreepsItem.tooltipKey(this);
    }

    public CreepsItemFood(String itemName, String textureName, int amount, float saturation) {
        this(itemName, textureName, amount, saturation, false);
    }

    public CreepsItemFood(String itemName, String textureName, int amount) {
        this(itemName, textureName, amount, 0.6F);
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
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        CreepsItem.addTooltip(tooltipKey, lines);
    }
}
