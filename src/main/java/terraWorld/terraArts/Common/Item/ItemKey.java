/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.IIcon
 */
package terraWorld.terraArts.Common.Item;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import com.voidsrift.riftflux.terramine.TerraMineChestLockInfo;

public class ItemKey
extends Item {
    public String[] unlocalizedNames = new String[]{"ironKey", "goldKey", "diamondKey", "gemKey", "darknessKey"};
    public IIcon[] icons = new IIcon[5];

    public ItemKey() {
        this.setHasSubtypes(true);
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return ModConfig.getTerraArtsKeyMaxStackSize(stack == null ? 0 : stack.getItemDamage());
    }

    @Override
    public int getItemStackLimit() {
        return ModConfig.getTerraArtsKeyMaxStackSize();
    }

    public String getUnlocalizedName(ItemStack stk) {
        return super.getUnlocalizedName(stk) + ".type." + this.unlocalizedNames[stk.getItemDamage()];
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        int tier = stack == null ? 0 : stack.getItemDamage();
        return TerraMineChestLockInfo.getTierColor(tier)
                + super.getItemStackDisplayName(stack)
                + EnumChatFormatting.RESET;
    }

    @SideOnly(value=Side.CLIENT)
    public IIcon getIconFromDamage(int i) {
        return this.icons[i];
    }

    @SideOnly(value=Side.CLIENT)
    public void registerIcons(IIconRegister p_94581_1_) {
        for (int i = 0; i < this.icons.length; ++i) {
            this.icons[i] = p_94581_1_.registerIcon("terraarts:" + this.unlocalizedNames[i]);
        }
    }

    @SideOnly(value=Side.CLIENT)
    public void getSubItems(Item i, CreativeTabs c, List l) {
        for (int i1 = 0; i1 < this.unlocalizedNames.length; ++i1) {
            l.add(new ItemStack(i, 1, i1));
        }
    }
}
