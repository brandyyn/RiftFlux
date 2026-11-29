package com.voidsrift.riftflux.deepresonance.item;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Deep Resonance manual; opens the client-side book. */
public class ItemManual extends Item {
    public ItemManual() {
        setMaxStackSize(1);
        setUnlocalizedName("riftflux.deepresonance.manual");
        setTextureName(DeepResonanceContent.tex("deepResonanceManual"));
        setCreativeTab(DeepResonanceContent.tab);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            open();
        }
        return stack;
    }

    @SideOnly(Side.CLIENT)
    private static void open() {
        Minecraft.getMinecraft().displayGuiScreen(new com.voidsrift.riftflux.deepresonance.client.GuiManual());
    }
}
