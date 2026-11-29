package com.voidsrift.riftflux.drawncarts.client;

import com.voidsrift.riftflux.drawncarts.entity.EntitySupplyCart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.item.ItemRecord;

/** A record that follows its supply cart. Port of AstikorCarts' {@code CartingJukeboxSound}. */
public final class CartJukeboxSound extends MovingSound {
    private final EntitySupplyCart cart;
    private final ItemRecord disc;

    private CartJukeboxSound(EntitySupplyCart cart, ItemRecord disc) {
        super(disc.getRecordResource("records." + disc.recordName));
        this.cart = cart;
        this.disc = disc;
        this.volume = 4.0F;
        this.field_147666_i = ISound.AttenuationType.LINEAR;
        this.xPosF = (float) cart.posX;
        this.yPosF = (float) cart.posY;
        this.zPosF = (float) cart.posZ;
    }

    @Override
    public void update() {
        if (!this.cart.isDead && this.cart.getPlayingDisc() == this.disc) {
            this.xPosF = (float) this.cart.posX;
            this.yPosF = (float) this.cart.posY;
            this.zPosF = (float) this.cart.posZ;
        } else {
            this.donePlaying = true;
        }
    }

    public static void play(EntitySupplyCart cart, ItemRecord disc) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null) {
            return;
        }
        mc.getSoundHandler().playSound(new CartJukeboxSound(cart, disc));
        if (cart.getDistanceSqToEntity(player) < 4096.0D) {
            mc.ingameGUI.setRecordPlayingMessage(disc.getRecordNameLocal());
        }
    }
}
