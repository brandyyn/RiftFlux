/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 */
package addonBasic.items;

import addonBasic.RpgBaseAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemRpg
extends Item {
    @SideOnly(value=Side.CLIENT)
    public int getColorFromItemStack(ItemStack is, int par2) {
        if (is.getItem() == RpgBaseAddon.tanHide) {
            return 10633731;
        }
        if (is.getItem() == RpgBaseAddon.alchemistcloth) {
            return 128;
        }
        if (is.getItem() == RpgBaseAddon.animalskin) {
            return 7427151;
        }
        return 0xFFFFFF;
    }

    @SideOnly(value=Side.CLIENT)
    public boolean hasEffect(ItemStack par1ItemStack) {
        return par1ItemStack.getItem() == RpgBaseAddon.alchemistcloth;
    }
}

