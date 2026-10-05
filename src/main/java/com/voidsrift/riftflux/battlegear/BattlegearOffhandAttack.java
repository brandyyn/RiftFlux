package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.net.MsgBattlegearOffhandAttack;
import com.voidsrift.riftflux.net.RFNetwork;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Client input only; damage and weapon selection are checked on the server. */
public final class BattlegearOffhandAttack {
    private static final ThreadLocal<Boolean> REPEATED_USE_CLICK = new ThreadLocal<>();

    private BattlegearOffhandAttack() {}

    public static void setRepeatedUseClick(boolean repeatedUseClick) {
        if (repeatedUseClick) {
            REPEATED_USE_CLICK.set(Boolean.TRUE);
        } else {
            REPEATED_USE_CLICK.remove();
        }
    }

    public static boolean isRepeatedUseClick() {
        return Boolean.TRUE.equals(REPEATED_USE_CLICK.get());
    }

    public static void clearRepeatedUseClick() {
        REPEATED_USE_CLICK.remove();
    }

    public static boolean tryRightClickAttack(Minecraft minecraft, boolean repeatedUseClick) {
        EntityClientPlayerMP player = minecraft.thePlayer;
        if (minecraft.currentScreen != null || player == null
                || !BattlegearDualWieldAttack.hasRightClickAttackWeapons(player)) return false;

        // Match Backhand's held-use handling: consume repeated right-click
        // callbacks while the button stays down, but only attack on its press edge.
        if (repeatedUseClick) return true;

        // Do not swap inventory slots or run the entity's interaction/use action.
        player.clearItemInUse();
        BattlegearUtils.sendOffSwingEvent(new PlayerEvent(player),
                ((IInventoryPlayerBattle) player.inventory).battlegear2$getCurrentOffhandWeapon());
        MovingObjectPosition hit = minecraft.objectMouseOver;
        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && hit.entityHit != null) {
            RFNetwork.CH.sendToServer(new MsgBattlegearOffhandAttack(
                    player.dimension, player.inventory.currentItem, hit.entityHit.getEntityId()));
        }
        return true;
    }
}
