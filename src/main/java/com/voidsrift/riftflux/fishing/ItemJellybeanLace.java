package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.renderer.texture.IIconRegister;
import com.voidsrift.riftflux.fishing.client.FishingClientController;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.common.util.EnumHelper;

/** A candy fishing rod with strawberry-lace line. */
public final class ItemJellybeanLace extends ItemFishingRod {
    private static final EnumRarity JELLYBEAN_RARITY = EnumHelper.addRarity(
            "RIFTFLUX_JELLYBEAN_LACE",
            EnumChatFormatting.RED,
            "Jellybean Lace"
    );

    @SideOnly(Side.CLIENT)
    private IIcon castIcon;

    public ItemJellybeanLace() {
        this.setMaxDamage(Math.max(0, ModConfig.fishingJellybeanLaceDurability));
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setUnlocalizedName("riftflux.jellybean_lace");
        this.setTextureName("riftflux:jellybean_lace");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isFull3D() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldRotateAroundWhenRendering() {
        return true;
    }

    @Override
    public int getItemEnchantability() {
        return 1;
    }

    /**
     * This rod is cast by RiftFlux's charge path. Do not let an interaction
     * fall through to ItemFishingRod's one-vanilla-hook implementation.
     */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        // This is also the fallback when Backhand or another interaction
        // handler consumes/uncancels PlayerInteractEvent.  Start the same
        // client charge state here, but never call ItemFishingRod's native
        // implementation, which would create one vanilla bobber.
        if (world != null && world.isRemote) {
            FishingClientController.beginCharge(stack);
        }
        return stack;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return JELLYBEAN_RARITY;
    }

    /** Keep the supplied full lace texture for the uncast state and load its rod-only cast state. */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon(this.getIconString());
        this.castIcon = iconRegister.registerIcon(this.getIconString() + "_cast");
    }

    /** Used by vanilla-style rod renderers once a bobber exists. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon func_94597_g() {
        return this.castIcon == null ? this.itemIcon : this.castIcon;
    }

    /** Select the cast icon while RiftFlux owns a live bobber. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(
            ItemStack stack,
            int renderPass,
            EntityPlayer player,
            ItemStack usingItem,
            int useRemaining
    ) {
        if (player != null && FishingClientController.hasActiveHooks(player)) {
            return this.castIcon == null ? this.itemIcon : this.castIcon;
        }
        return this.itemIcon;
    }
}
