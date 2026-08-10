package com.voidsrift.riftflux.invasion.wyrm;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.init.Items;
import net.minecraftforge.common.MinecraftForge;

@SideOnly(Side.CLIENT)
public final class VoidWyrmClient {
    private VoidWyrmClient() {
    }

    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(EntityWormSegment.class, new RenderWormSegment());
        RenderingRegistry.registerEntityRenderingHandler(EntityWormLaser.class, new RenderWormLaser());
        RenderingRegistry.registerEntityRenderingHandler(EntityWyrmSpit.class, new RenderSnowball(Items.slime_ball));
        RenderingRegistry.registerEntityRenderingHandler(EntityMiniWorm.class, new RenderMiniWorm());

        WyrmMusicHandler musicHandler = new WyrmMusicHandler();
        FMLCommonHandler.instance().bus().register(musicHandler);
        MinecraftForge.EVENT_BUS.register(musicHandler);
    }
}
