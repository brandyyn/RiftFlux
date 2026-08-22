package com.voidsrift.riftflux.vortex.hexxitgear.item;

import com.voidsrift.riftflux.vortex.client.texture.StarmetalTexture;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;

/** Void materials use the same animated field overlay as RiftFlux starmetal. */
public final class ItemVoidMaterial extends Item {
    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = StarmetalTexture.register(register, getIconString());
    }
}
