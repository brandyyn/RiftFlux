package com.voidsrift.riftflux.dimensiontransition;

import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.world.WorldServer;

final class DimensionTransferService {
    private DimensionTransferService() {
    }

    static void transfer(
            EntityPlayerMP player,
            WorldServer destinationWorld,
            SafeDestinationFinder.Destination destination
    ) {
        dismount(player);
        float yaw = player.rotationYaw;
        float pitch = player.rotationPitch;

        if (player.dimension == destinationWorld.provider.dimensionId) {
            resetMotion(player);
            player.playerNetServerHandler.setPlayerLocation(
                    destination.centerX(),
                    destination.y,
                    destination.centerZ(),
                    yaw,
                    pitch
            );
            return;
        }

        // Vanilla Teleporter special-cases The End and can skip custom placement when leaving it.
        // This follows its normal server synchronization path without portal or End coordinate rules.
        MinecraftServer server = MinecraftServer.getServer();
        ServerConfigurationManager manager = server.getConfigurationManager();
        WorldServer sourceWorld = (WorldServer) player.worldObj;
        int sourceDimension = player.dimension;
        int destinationDimension = destinationWorld.provider.dimensionId;

        player.dimension = destinationDimension;
        player.playerNetServerHandler.sendPacket(new S07PacketRespawn(
                destinationDimension,
                destinationWorld.difficultySetting,
                destinationWorld.getWorldInfo().getTerrainType(),
                player.theItemInWorldManager.getGameType()
        ));
        sourceWorld.removePlayerEntityDangerously(player);
        player.isDead = false;
        player.setLocationAndAngles(
                destination.centerX(),
                destination.y,
                destination.centerZ(),
                yaw,
                pitch
        );
        resetMotion(player);
        destinationWorld.spawnEntityInWorld(player);
        destinationWorld.updateEntityWithOptionalForce(player, false);
        player.setWorld(destinationWorld);

        manager.func_72375_a(player, sourceWorld);
        player.playerNetServerHandler.setPlayerLocation(
                destination.centerX(),
                destination.y,
                destination.centerZ(),
                yaw,
                pitch
        );
        player.theItemInWorldManager.setWorld(destinationWorld);
        manager.updateTimeAndWeatherForPlayer(player, destinationWorld);
        manager.syncPlayerInventory(player);
        for (Object effect : player.getActivePotionEffects()) {
            player.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(
                    player.getEntityId(),
                    (PotionEffect) effect
            ));
        }
        FMLCommonHandler.instance().firePlayerChangedDimensionEvent(
                player,
                sourceDimension,
                destinationDimension
        );
    }

    private static void dismount(EntityPlayerMP player) {
        Entity passenger = player.riddenByEntity;
        if (passenger != null) {
            passenger.mountEntity(null);
        }
        if (player.ridingEntity != null) {
            player.mountEntity(null);
        }
    }

    private static void resetMotion(EntityPlayerMP player) {
        player.motionX = 0.0D;
        player.motionY = 0.0D;
        player.motionZ = 0.0D;
        player.fallDistance = 0.0F;
    }
}
