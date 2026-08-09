/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemDye
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.util.StatCollector
 *  net.minecraft.world.World
 */
package rpgInventory.item.armor;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.accessory.AccessoryRegistry;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.RpgInventoryTooltips;
import rpgInventory.models.MainShield;

public class ItemRpgInvArmor
extends Item {
    private final int[] maxDamageArray = new int[]{30, 20, 50, 20, 30, 30};
    public static final int NECKLACE = 0;
    public static final int SHIELD = 1;
    public static final int CLOAK = 2;
    public static final int GLOVES = 3;
    public static final int RING = 4;
    public int armorType;
    private final ResourceLocation TEXTURE;
    private final int colorState;

    public ItemRpgInvArmor(int armorType, int maxDamage, int color, String resourcelocation) {
        this.colorState = color;
        this.armorType = armorType;
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setMaxDamage(maxDamage);
        this.TEXTURE = new ResourceLocation(resourcelocation);
    }

    public ItemRpgInvArmor(int armorType) {
        this(armorType, 0, -1, null);
    }

    public ItemRpgInvArmor(int armortype, int maxdamage, String resourcelocation) {
        this(armortype, maxdamage, -1, resourcelocation);
    }

    public void addInformation(ItemStack stack, EntityPlayer p1, List list, boolean yesno) {
        if (this.armorType == SHIELD) {
            RpgInventoryTooltips.addShieldInformation(list, this);
        }
        AccessoryRegistry.addTooltip(stack, list);
    }

    public String bindShieldToArmorClass() {
        return "none";
    }

    @SideOnly(value=Side.CLIENT)
    public int getColorFromItemStack(ItemStack par1ItemStack, int par2) {
        if (this.colorState < 16 && this.colorState >= 0) {
            return ItemDye.field_150922_c[this.colorState];
        }
        return 0xFFFFFF;
    }

    public ResourceLocation getMantleTexture() {
        return null;
    }

    public int getBlockChance() {
        return 0;
    }

    int[] getMaxDamageArray() {
        return this.maxDamageArray;
    }

    public MainShield getShieldModel() {
        return new MainShield();
    }

    public ResourceLocation getTexture() {
        return this.TEXTURE;
    }

    public int getRenderColor() {
        if (this.colorState < 16 && this.colorState >= 0) {
            return ItemDye.field_150922_c[this.colorState];
        }
        return 0xFFFFFF;
    }

    @SideOnly(value=Side.CLIENT)
    public boolean hasEffect(ItemStack par1ItemStack) {
        return par1ItemStack.getItem() == RpgInventoryMod.cloakI;
    }

    public boolean isMantle() {
        return false;
    }

    public ItemStack onItemRightClick(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer) {
        PlayerRpgInventory inv = PlayerRpgInventory.get(par3EntityPlayer);
        for (int i = 0; i < inv.getSizeInventory(); ++i) {
            if (inv.getStackInSlot(i) != null || !inv.isItemValidForSlot(i, par1ItemStack)) continue;
            inv.setInventorySlotContents(i, par1ItemStack);
            par3EntityPlayer.destroyCurrentEquippedItem();
            break;
        }
        return super.onItemRightClick(par1ItemStack, par2World, par3EntityPlayer);
    }

    public String shieldClass() {
        return "none";
    }
}
