/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.StatCollector
 */
package addonMasters.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import rpgInventory.item.armor.ItemRpgInvArmor;

public class ItemCrystal
extends ItemRpgInvArmor {
    public ItemCrystal(int armorType, int maxDamage, String name) {
        super(armorType, maxDamage, -1, "");
        this.setHasSubtypes(true);
        this.maxStackSize = 1;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer p1, List list, boolean yesno) {
        NBTTagCompound tags = stack.getTagCompound();
        int var2 = MathHelper.clamp_int((int)stack.getItemDamage(), (int)0, (int)4);
        if (var2 > 0) {
            // empty if block
        }
        if (tags != null) {
            if (tags.hasKey("PetLevel")) {
                list.add(StatCollector.translateToLocal((String)("Level : " + String.valueOf(tags.getInteger("PetLevel")))));
            }
            if (tags.hasKey("PetAttack")) {
                list.add(StatCollector.translateToLocal((String)("ATK : " + String.valueOf(tags.getInteger("PetAttack")))));
            }
            if (tags.hasKey("PetHealth") && tags.hasKey("PetHealth")) {
                list.add(StatCollector.translateToLocal((String)("HP : " + String.valueOf(tags.getFloat("PetHealth") + "/" + String.valueOf(tags.getFloat("PetMaxHealth"))))));
            }
            if (tags.hasKey("PetLevel")) {
                if (tags.getInteger("PetLevel") >= 50) {
                    if (tags.hasKey("isSaddled")) {
                        if (tags.getBoolean("isSaddled")) {
                            list.add(StatCollector.translateToLocal((String)"Saddled"));
                        }
                        if (!tags.getBoolean("isSaddled")) {
                            list.add(StatCollector.translateToLocal((String)"No Saddle"));
                        }
                    }
                } else {
                    list.add(StatCollector.translateToLocal((String)"Levels left to saddle: ") + String.valueOf(50 - tags.getInteger("PetLevel")));
                }
            }
            if (tags.hasKey("OwnerName")) {
                list.add(StatCollector.translateToLocal((String)("Owner :" + tags.getString("OwnerName"))));
            }
        }
    }

    @Override
    public int getColorFromItemStack(ItemStack b2, int par2) {
        if (b2.getItemDamage() == 1) {
            return 12804371;
        }
        if (b2.getItemDamage() == 2) {
            return 688756;
        }
        if (b2.getItemDamage() == 3) {
            return 15144969;
        }
        if (b2.getItemDamage() == 4) {
            return 4320644;
        }
        return 0xFFFFFF;
    }

    public String getItemStackDisplayName(ItemStack par1ItemStack) {
        NBTTagCompound tags;
        int var2 = MathHelper.clamp_int((int)par1ItemStack.getItemDamage(), (int)0, (int)4);
        String itemname = StatCollector.translateToLocal("item.petCrystal." + var2 + ".name");
        if (var2 > 0 && (tags = par1ItemStack.getTagCompound()) != null && tags.hasKey("PetLevel") && tags.hasKey("PetName")) {
            itemname = tags.getString("PetName");
        }
        return itemname;
    }

    public boolean getShareTag() {
        return true;
    }

    public void getSubItems(Item par1, CreativeTabs par2CreativeTabs, List par3List) {
        par3List.add(new ItemStack(par1, 1, 0));
        par3List.add(new ItemStack(par1, 1, 1));
        par3List.add(new ItemStack(par1, 1, 2));
        par3List.add(new ItemStack(par1, 1, 3));
        par3List.add(new ItemStack(par1, 1, 4));
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public boolean hasEffect(ItemStack is) {
        if (is.getItemDamage() > 0) {
            return true;
        }
        return is.isItemEnchanted();
    }

    @SideOnly(value=Side.CLIENT)
    public void registerIcons(IIconRegister par1IconRegister) {
        this.itemIcon = par1IconRegister.registerIcon("rpginventorymod:petCrystal");
    }
}
