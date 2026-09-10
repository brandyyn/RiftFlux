/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.item.EntityXPOrb
 *  net.minecraftforge.event.entity.EntityJoinWorldEvent
 */
package addonMasters;

import addonMasters.entity.BeastMasterPet;
import addonMasters.entity.EntityPetXP;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

public class BeastMasterEvent {
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        BeastMasterPetService.ensureActiveFromInventory(event.player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        BeastMasterPetService.ensureActiveFromInventory(event.player);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        BeastMasterPetService.ensureActiveFromInventory(event.player);
    }

    @SubscribeEvent
    public void onPlayerJoinWorld(EntityJoinWorldEvent event) {
        if (event.entity instanceof EntityPlayer) {
            BeastMasterPetService.ensureActiveFromInventory((EntityPlayer) event.entity);
        }
    }

    @SubscribeEvent
    public void joinWorldEvent(EntityJoinWorldEvent e) {
        if (e.entity instanceof EntityXPOrb && !(e.entity instanceof EntityPetXP)) {
            EntityXPOrb orb = (EntityXPOrb)e.entity;
            List pets = orb.worldObj.getEntitiesWithinAABB(BeastMasterPet.class, orb.boundingBox.expand(3.0, 3.0, 3.0));
            if (pets.size() > 0) {
                orb.worldObj.spawnEntityInWorld((Entity)new EntityPetXP(orb.worldObj, orb.posX, orb.posY, orb.posZ, orb.getXpValue()));
            }
        }
    }
}
