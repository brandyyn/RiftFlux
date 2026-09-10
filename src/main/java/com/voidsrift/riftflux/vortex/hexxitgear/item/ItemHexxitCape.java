package com.voidsrift.riftflux.vortex.hexxitgear.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.core.HexxitGearSet;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import java.util.List;
import rpgInventory.item.armor.ItemRpgCape;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.RpgInventoryTooltips;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** RPGInventory-compatible Hexxit cape; equips into its canonical cape slot. */
public final class ItemHexxitCape extends ItemRpgCape {
    private final HexxitGearSet set;

    public ItemHexxitCape(HexxitGearSet set, String capeTexture, String unlocalizedName) {
        super(-1, -1, capeTexture, unlocalizedName);
        this.set = set;
        setCreativeTab(CreativeTabs.tabCombat);
        setMaxStackSize(1);
    }

    /** RPGInventory owns cape storage; leave item in hand when that module is disabled. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player == null || PlayerRpgInventory.get(player) == null) {
            return stack;
        }
        return super.onItemRightClick(stack, world, player);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon(getIconString());
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean advanced) {
        info.add(EnumChatFormatting.BLUE + StatCollector.translateToLocal(set.getTooltipKey()));
        info.add(EnumChatFormatting.DARK_AQUA
                + StatCollector.translateToLocal("tooltip.hexxitgear.set.requirement"));
        info.add(EnumChatFormatting.AQUA + StatCollector.translateToLocal("tooltip.hexxitgear.set.passive"));
        for (String bonusKey : set.getBonusKeys()) {
            info.add(EnumChatFormatting.GRAY + "- " + StatCollector.translateToLocal(bonusKey));
        }
        if (set == HexxitGearSet.MAGICIAN) {
            info.add(EnumChatFormatting.GRAY + "- " + RpgInventoryTooltips.translateFormatted(
                    "tooltip.hexxitgear.set.magician.mana",
                    formatNumber(ModConfig.rpgInventoryMagicianLegendGearManaDiscountPercent)));
            info.add(EnumChatFormatting.GRAY + "- " + RpgInventoryTooltips.translateFormatted(
                    "tooltip.hexxitgear.set.magician.spellDamage",
                    formatNumber(ModConfig.rpgInventoryMagicianLegendGearSpellDamage)));
        }
        info.add(EnumChatFormatting.LIGHT_PURPLE
                + StatCollector.translateToLocal("tooltip.hexxitgear.set.ability"));
        info.add(EnumChatFormatting.GRAY + "- "
                + StatCollector.translateToLocal(set.getAbilityKey()) + ": "
                + StatCollector.translateToLocal(set.getAbilityDescriptionKey()));
        info.add(EnumChatFormatting.DARK_GRAY
                + StatCollector.translateToLocal("tooltip.hexxitgear.set.activation"));
    }

    private static String formatNumber(float value) {
        return value == (int) value ? Integer.toString((int) value) : Float.toString(value);
    }
}
