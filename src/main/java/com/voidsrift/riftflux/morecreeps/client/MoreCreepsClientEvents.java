package com.voidsrift.riftflux.morecreeps.client;

import com.voidsrift.riftflux.morecreeps.client.particle.CreepsParticleSprites;
import com.voidsrift.riftflux.morecreeps.entity.EntityBubbleScum;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageDismountEntity;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.TextureStitchEvent;

/** Client event handlers for the More Creeps module; registered on the Forge and FML buses by {@link MoreCreepsClient}. */
@SideOnly(Side.CLIENT)
public final class MoreCreepsClientEvents {
    /** Item-atlas texture type in 1.7.10 {@code TextureMap}. */
    private static final int ITEM_ATLAS = 1;

    /** Right-click shakes off a Bubble Scum riding the player (1.12.2 {@code MoreCreepsAndWeirdos.mouseInputEvent}). */
    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (event.button != 1 || !event.buttonstate) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null) {
            return;
        }

        for (Entity rider = mc.thePlayer.riddenByEntity; rider != null && rider != mc.thePlayer; rider = rider.riddenByEntity) {
            if (rider instanceof EntityBubbleScum && ((EntityBubbleScum) rider).getUnmountTimer() < 1) {
                ((EntityBubbleScum) rider).dismountRidingEntity();
                CreepsNetwork.CHANNEL.sendToServer(new MessageDismountEntity(rider.getEntityId()));
                break;
            }
        }
    }

    /** Stitches the 1.2.5 particle sprites into the item atlas ({@link CreepsParticleSprites}). */
    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() == ITEM_ATLAS) {
            CreepsParticleSprites.registerIcons(event.map);
        }
    }
}
