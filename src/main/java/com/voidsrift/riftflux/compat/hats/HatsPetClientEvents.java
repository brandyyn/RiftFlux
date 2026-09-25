package com.voidsrift.riftflux.compat.hats;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.common.MinecraftForge;

/** Client lifecycle bridge for optional Hats pet attachments. */
public final class HatsPetClientEvents {
    private static boolean registered;
    private static final HatsPetClientEvents INSTANCE = new HatsPetClientEvents();

    private HatsPetClientEvents() {
    }

    public static void bootstrap() {
        if (registered) {
            return;
        }
        registered = true;
        FMLCommonHandler.instance().bus().register(INSTANCE);
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event != null && event.phase == TickEvent.Phase.END) {
            HatsPetGuiCompat.tickClient();
        }
    }

    /** Rebind before the first world tick can retire a hat's old parent. */
    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (event != null && event.world != null && event.world.isRemote
                && event.entity instanceof EntityLivingBase) {
            HatsPetGuiCompat.rebindEntity((EntityLivingBase) event.entity);
        }
    }
}
