/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.StatCollector
 */
package tk.nukeduck.hearts.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.block.ItemBlock16;

public class ItemHeartLantern
extends ItemBlock16 {
    public ItemHeartLantern(Block block) {
        super(block);
        this.setHasSubtypes(true);
    }

    @SideOnly(value=Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("hearts:lantern");
    }

    @SideOnly(value=Side.CLIENT)
    @Override
    public IIcon getIconFromDamage(int damage) {
        Block block = Block.getBlockFromItem(this);
        return block != null ? block.getIcon(1, 0) : this.itemIcon;
    }

    @Override
    public int getMetadata(int damage) {
        return HeartColorData.DEFAULT_ITEM_METADATA;
    }

    @SideOnly(value=Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return HeartColorData.getRenderColor(HeartColorData.getColor(stack));
    }

    @SideOnly(value=Side.CLIENT)
    public void getSubItems(net.minecraft.item.Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item, 1, HeartColorData.DEFAULT_ITEM_METADATA));
        for (int runeMetadata = 0; runeMetadata < GlintRuneColors.BLANK_RUNE_METADATA; ++runeMetadata) {
            ItemStack stack = new ItemStack(item, 1, HeartColorData.DEFAULT_ITEM_METADATA);
            HeartColorData.setColor(stack, HeartColorData.getHeartColorForRuneMetadata(runeMetadata));
            list.add(stack);
        }
    }

    @SideOnly(value=Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sright_click_to_heal_half_a_heart_when_charged", EnumChatFormatting.GRAY));
        tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sslowly_recharges_on_its_own_over_time", EnumChatFormatting.GRAY));
        tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.semits_a_glowing_aura", EnumChatFormatting.GRAY));
    }
}
