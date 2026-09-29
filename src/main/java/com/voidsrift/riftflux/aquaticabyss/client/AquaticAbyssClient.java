package com.voidsrift.riftflux.aquaticabyss.client;

import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssContent;
import com.voidsrift.riftflux.aquaticabyss.entity.EntityBillfish;
import com.voidsrift.riftflux.aquaticabyss.entity.EntityBodyPart;
import com.voidsrift.riftflux.aquaticabyss.entity.EntitySeahorse;
import com.voidsrift.riftflux.aquaticabyss.entity.EntitySerpent;
import com.voidsrift.riftflux.aquaticabyss.entity.EntityAquaticCreature;
import com.voidsrift.riftflux.net.MsgMountVertical;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.entity.EntityClientPlayerMP;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityBlockDustFX;
import net.minecraft.client.particle.EntitySplashFX;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;

@SideOnly(Side.CLIENT)
public final class AquaticAbyssClient {
    private AquaticAbyssClient() {
    }

    public static void init() {
        RenderingRegistry.registerEntityRenderingHandler(EntitySerpent.class, new RenderSerpent());
        RenderingRegistry.registerEntityRenderingHandler(EntitySeahorse.class, new RenderSeahorse());
        RenderingRegistry.registerEntityRenderingHandler(EntityBillfish.class, new RenderBillfish());
        RenderingRegistry.registerEntityRenderingHandler(EntityBodyPart.class, new RenderBodyPart());
        AquaticAbyssContent.particles = new ClientParticles();
        FMLCommonHandler.instance().bus().register(new MountInput());
    }

    /** Sends jump (rise) and sprint (dive) to the server while riding a swimming mount, only when it changes. */
    public static final class MountInput {
        private int lastSent;

        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getMinecraft();
            EntityClientPlayerMP player = mc.thePlayer;
            int direction = 0;
            if (player != null && player.ridingEntity instanceof EntityAquaticCreature && mc.currentScreen == null) {
                if (mc.gameSettings.keyBindJump.getIsKeyPressed()) {
                    direction = 1;
                } else if (mc.gameSettings.keyBindSprint.getIsKeyPressed()) {
                    direction = -1;
                }
            }
            if (direction != lastSent && player != null && RFNetwork.CH != null) {
                lastSent = direction;
                RFNetwork.CH.sendToServer(new MsgMountVertical(direction));
            }
        }
    }

    /** Splashes and water droplets from body parts crossing the water surface. */
    private static final class ClientParticles extends AquaticAbyssContent.ParticleSpawner {
        @Override
        public void splash(Entity entity, double x, double y, double z) {
            if (shouldSpawn(entity)) {
                Minecraft.getMinecraft().effectRenderer.addEffect(new EntitySplashFX(entity.worldObj, x, y, z, 0.0D, 0.0D, 0.0D));
            }
        }

        @Override
        public void water(Entity entity, double x, double y, double z, double motionX, double motionY, double motionZ) {
            if (shouldSpawn(entity)) {
                Minecraft.getMinecraft().effectRenderer.addEffect(
                        new EntityBlockDustFX(entity.worldObj, x, y, z, motionX, motionY, motionZ, Blocks.water, 0).applyRenderColor(0));
            }
        }

        /** All particles on "All", three in four on "Decreased", none on "Minimal". */
        private static boolean shouldSpawn(Entity entity) {
            if (!entity.worldObj.isRemote) {
                return false;
            }
            int setting = Minecraft.getMinecraft().gameSettings.particleSetting;
            return setting == 0 || setting == 1 && entity.worldObj.rand.nextInt(4) != 0;
        }
    }
}
