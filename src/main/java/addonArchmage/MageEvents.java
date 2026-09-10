/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLLog
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingUpdateEvent
 */
package addonArchmage;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

public class MageEvents {
    @SubscribeEvent
    public void PlayerUpdate(LivingEvent.LivingUpdateEvent evt) {
        // Elemental staff effects were removed with the RPGInventory staves.
    }
}
