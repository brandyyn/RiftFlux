package com.voidsrift.riftflux.deepresonance.item;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import com.voidsrift.riftflux.deepresonance.tile.TileTank;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/** Creative tool: injects 100 mB of fresh liquid crystal into a tank. */
public class ItemLiquidInjector extends Item {
    public ItemLiquidInjector() {
        setMaxStackSize(1);
        setUnlocalizedName("riftflux.deepresonance.liquid_injector");
        setTextureName(DeepResonanceContent.tex("liquidInjector"));
        setCreativeTab(DeepResonanceContent.tab);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hx, float hy, float hz) {
        if (!world.isRemote) {
            TileTank tank = TileTank.at(world, x, y, z);
            if (tank != null) {
                tank.fillInternal(LiquidCrystal.make(100, 1.0F, 0.1F, 0.1F, 0.1F), true);
            } else {
                player.addChatComponentMessage(new ChatComponentTranslation("riftflux.deepresonance.injector.not_tank"));
            }
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("riftflux.deepresonance.injector.desc"));
    }
}
