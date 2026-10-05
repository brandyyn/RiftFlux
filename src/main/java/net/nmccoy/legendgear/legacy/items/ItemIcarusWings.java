package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.nmccoy.legendgear.legacy.LegendGear;

public class ItemIcarusWings extends ItemArmor implements com.voidsrift.riftflux.util.PlayerTicks.Ticker {
    private static final String JUST_JUMPED = "justJumped";

    public ItemIcarusWings() {
        super(LegendGear.armorFeathers, 0, 1);
        this.setUnlocalizedName("itemIcarusWings");
        this.setCreativeTab(CreativeTabs.tabTransport);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:" + this.getUnlocalizedName().substring(5));
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    public void HandleAirUpdate(EntityPlayer player) {
        ItemStack chest = player.getCurrentArmor(2);
        if (chest == null || chest.getItem() != this) {
            return;
        }

        if (!player.onGround) {
            player.motionY += 0.015D;
        }
        player.jumpMovementFactor = 0.06F;

        if (player.getEntityData().getBoolean(JUST_JUMPED)) {
            player.motionY *= 0.75D;
            player.motionY += 0.6D;
            player.fallDistance = 0.0F;
        }
    }

    /** Every player on both sides (see {@link com.voidsrift.riftflux.util.PlayerTicks}); replaces LivingUpdateEvent, which fired for every living entity. */
    @Override
    public void tickPlayer(EntityPlayer player) {
        this.HandleAirUpdate(player);
    }
}
