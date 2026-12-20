package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.combat.torohealth.net.MsgToroHealthDamage;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import terraWorld.terraArts.Network.TAPacketHandler;
import terraWorld.terraArts.Network.TAPacketIMSG;

import java.lang.reflect.Method;

/**
 * Network bootstrap.
 * Registers every RiftFlux message.
 */
public final class RFNetwork {
    public static SimpleNetworkWrapper CH;

    public static void init() {
        if (CH != null) return;
        CH = NetworkRegistry.INSTANCE.newSimpleChannel(Constants.MODID);
        com.voidsrift.riftflux.dualhotbar.DualHotbarNetwork.init();

        // Pickup notifier and pickup star input (IDs 0-1)
        CH.registerMessage(MsgPickup.ClientHandler.class, MsgPickup.class, 0, Side.CLIENT);
        CH.registerMessage(MsgPickupStar.Handler.class, MsgPickupStar.class, 1, Side.CLIENT);

        // Glider sync (IDs 2-3)
        CH.registerMessage(MsgGliderToggle.Handler.class, MsgGliderToggle.class, 2, Side.SERVER);
        CH.registerMessage(MsgGliderState.Handler.class, MsgGliderState.class, 3, Side.CLIENT);

        // Appa control (ID 4)
        CH.registerMessage(MsgAppaControl.Handler.class, MsgAppaControl.class, 4, Side.SERVER);

        // Painting selection (ID 5)
        CH.registerMessage(MsgSetPaintingSelection.Handler.class, MsgSetPaintingSelection.class, 5, Side.SERVER);

        // Glider hover (ID 6)
        CH.registerMessage(MsgGliderHover.Handler.class, MsgGliderHover.class, 6, Side.SERVER);

        // Blessing activate (ID 7)
        CH.registerMessage(MsgActivateBlessing.Handler.class, MsgActivateBlessing.class, 7, Side.SERVER);

        // Blessing sync (ID 8)
        CH.registerMessage(MsgSyncBlessing.Handler.class, MsgSyncBlessing.class, 8, Side.CLIENT);

        // ToroHealth damage sync (ID 9)
        CH.registerMessage(MsgToroHealthDamage.Handler.class, MsgToroHealthDamage.class, 9, Side.CLIENT);

        // Respawn delay sync (ID 10)
        CH.registerMessage(MsgSyncRespawnDelay.Handler.class, MsgSyncRespawnDelay.class, 10, Side.CLIENT);

        // Fence override sync (ID 11)
        CH.registerMessage(MsgSyncFenceOverrides.Handler.class, MsgSyncFenceOverrides.class, 11, Side.CLIENT);

        // Chat bubble color sync (IDs 12-13)
        CH.registerMessage(MsgSetChatBubbleColor.Handler.class, MsgSetChatBubbleColor.class, 12, Side.SERVER);
        CH.registerMessage(MsgSyncChatBubbleColor.Handler.class, MsgSyncChatBubbleColor.class, 13, Side.CLIENT);

        // Chat bubble size sync (ID 14)
        CH.registerMessage(MsgSetChatBubbleSize.Handler.class, MsgSetChatBubbleSize.class, 14, Side.CLIENT);

        // Chat bubble client config sync (ID 15)
        CH.registerMessage(MsgSetChatBubblesConfig.Handler.class, MsgSetChatBubblesConfig.class, 15, Side.CLIENT);

        // Chat bubble text color sync (IDs 16-17)
        CH.registerMessage(MsgSetChatBubbleTextColor.Handler.class, MsgSetChatBubbleTextColor.class, 16, Side.SERVER);
        CH.registerMessage(MsgSyncChatBubbleTextColor.Handler.class, MsgSyncChatBubbleTextColor.class, 17, Side.CLIENT);

        // Nimatin jump charge (ID 18)
        CH.registerMessage(MsgNimatinJump.Handler.class, MsgNimatinJump.class, 18, Side.SERVER);

        // Crossed-plant facing sync (ID 19)
        CH.registerMessage(MsgSyncCrossedPlantFacing.Handler.class, MsgSyncCrossedPlantFacing.class, 19, Side.CLIENT);

        // Server-authoritative celestial fog event sync (ID 20)
        CH.registerMessage(MsgSyncCelestialFogEvents.Handler.class, MsgSyncCelestialFogEvents.class, 20, Side.CLIENT);

        // Rift chest random mob state sync (ID 21)
        CH.registerMessage(MsgSyncRiftChestRandomMobState.Handler.class, MsgSyncRiftChestRandomMobState.class, 21, Side.CLIENT);

        // Generic entity/player sync (IDs 22-23)
        CH.registerMessage(MsgSyncEntityData.Handler.class, MsgSyncEntityData.class, 22, Side.CLIENT);
        CH.registerMessage(MsgSyncPlayerData.Handler.class, MsgSyncPlayerData.class, 23, Side.CLIENT);

        // Starbeam rail jump notice (ID 24)
        CH.registerMessage(MsgStarbeamRailJump.Handler.class, MsgStarbeamRailJump.class, 24, Side.SERVER);

        // Bomb carry air-use throw (ID 25)
        CH.registerMessage(MsgBombCarryUse.Handler.class, MsgBombCarryUse.class, 25, Side.SERVER);

        // Dash ring air jump (ID 26)
        CH.registerMessage(MsgDashRingJump.Handler.class, MsgDashRingJump.class, 26, Side.SERVER);

        // Exact integrated Gravestone location for client waypoint mods (ID 27)
        CH.registerMessage(MsgGravestoneLocation.Handler.class, MsgGravestoneLocation.class, 27, Side.CLIENT);

        // Knocked-down pet revive timeout sync (ID 28)
        CH.registerMessage(MsgSyncPetKnockdownTimeout.Handler.class, MsgSyncPetKnockdownTimeout.class, 28, Side.CLIENT);

        // Persistent pet roster, commands, and teleport visual (IDs 29-32)
        CH.registerMessage(MsgPetRosterRequest.Handler.class, MsgPetRosterRequest.class, 29, Side.SERVER);
        CH.registerMessage(MsgPetRosterSync.Handler.class, MsgPetRosterSync.class, 30, Side.CLIENT);
        CH.registerMessage(MsgPetRosterAction.Handler.class, MsgPetRosterAction.class, 31, Side.SERVER);
        CH.registerMessage(MsgPetTeleportEffect.Handler.class, MsgPetTeleportEffect.class, 32, Side.CLIENT);
        CH.registerMessage(MsgPetRosterUpdate.Handler.class, MsgPetRosterUpdate.class, 33, Side.CLIENT);
        CH.registerMessage(MsgPetPreviewRequest.Handler.class, MsgPetPreviewRequest.class, 34, Side.SERVER);
        CH.registerMessage(MsgPetPreviewSync.Handler.class, MsgPetPreviewSync.class, 35, Side.CLIENT);

        // Persistent ghost-pet render state (ID 36)
        CH.registerMessage(MsgSyncGhostPet.Handler.class, MsgSyncGhostPet.class, 36, Side.CLIENT);

        // Integrated Chronos effective calendar scale (ID 37)
        CH.registerMessage(MsgSyncChronosScale.Handler.class, MsgSyncChronosScale.class, 37, Side.CLIENT);

        // Persistent animated stardust overlays (ID 38)
        CH.registerMessage(MsgSyncStarryBlocks.Handler.class, MsgSyncStarryBlocks.class, 38, Side.CLIENT);

        CH.registerMessage(TAPacketHandler.class, TAPacketIMSG.class, 39, Side.SERVER);

        // Persistent Sparklestone overlays (ID 41)
        CH.registerMessage(MsgSyncSparkleBlocks.Handler.class, MsgSyncSparkleBlocks.class, 41, Side.CLIENT);

        // Toontown-style fishing shadows, cast/pull input, catch presentation, GUI retract,
        // and server-authoritative rod profiles (IDs 42-48)
        CH.registerMessage(MsgFishingState.Handler.class, MsgFishingState.class, 42, Side.CLIENT);
        CH.registerMessage(MsgFishingCatch.Handler.class, MsgFishingCatch.class, 43, Side.CLIENT);
        CH.registerMessage(MsgFishingCast.Handler.class, MsgFishingCast.class, 44, Side.SERVER);
        CH.registerMessage(MsgFishingRetract.Handler.class, MsgFishingRetract.class, 45, Side.SERVER);
        CH.registerMessage(MsgFishingRodProfile.Handler.class, MsgFishingRodProfile.class, 46, Side.CLIENT);
        CH.registerMessage(MsgFishingPull.Handler.class, MsgFishingPull.class, 47, Side.SERVER);
        CH.registerMessage(MsgFishingNotice.Handler.class, MsgFishingNotice.class, 48, Side.CLIENT);

        // Server-authoritative LocalLooks skin selection (ID 49)
        CH.registerMessage(MsgSetLocalLooks.Handler.class, MsgSetLocalLooks.class, 49, Side.SERVER);

        // Optional Hats pet selector bridge (IDs 50-51). Keep these IDs registered
        // on every side so a server/client with different optional-mod sets keeps
        // the same channel layout; the handlers no-op when Hats is absent.
        CH.registerMessage(MsgPetHatSelection.Handler.class, MsgPetHatSelection.class, 50, Side.SERVER);
        CH.registerMessage(MsgPetHatSync.Handler.class, MsgPetHatSync.class, 51, Side.CLIENT);

        CH.registerMessage(MsgBattlegearOffhandAttack.Handler.class, MsgBattlegearOffhandAttack.class, 52, Side.SERVER);

        // Exact per-arrow centering/render-distance state for the firing client (ID 53)
        CH.registerMessage(MsgSyncArrowCentering.Handler.class, MsgSyncArrowCentering.class, 53, Side.CLIENT);

        // Entity size scale (rays, mob sizes) and ridden-mount vertical input (IDs 54, 55)
        CH.registerMessage(MsgEntityScale.Handler.class, MsgEntityScale.class, 54, Side.CLIENT);
        CH.registerMessage(MsgMountVertical.Handler.class, MsgMountVertical.class, 55, Side.SERVER);
        CH.registerMessage(MsgCreativeAccessoryClick.Handler.class, MsgCreativeAccessoryClick.class, 56, Side.SERVER);

        // Cart liveries (IDs 57-58)
        CH.registerMessage(MsgCartPattern.Handler.class, MsgCartPattern.class, 57, Side.CLIENT);
        CH.registerMessage(MsgPatternChoice.Handler.class, MsgPatternChoice.class, 58, Side.SERVER);

        // LocalLooks kill-trophy collection request and entries (IDs 59-60)
        CH.registerMessage(MsgRequestLocalLooksTrophies.Handler.class, MsgRequestLocalLooksTrophies.class, 59, Side.SERVER);
        CH.registerMessage(MsgLocalLooksTrophy.Handler.class, MsgLocalLooksTrophy.class, 60, Side.CLIENT);

        // Fox state sync (ID 61)
        CH.registerMessage(com.voidsrift.riftflux.foxes.MsgFoxState.Handler.class, com.voidsrift.riftflux.foxes.MsgFoxState.class, 61, Side.CLIENT);
        CH.registerMessage(com.voidsrift.riftflux.notenoughpets.MsgShoulderBirds.Handler.class, com.voidsrift.riftflux.notenoughpets.MsgShoulderBirds.class, 62, Side.CLIENT);
        CH.registerMessage(com.voidsrift.riftflux.notenoughpets.MsgPetAppearance.Handler.class, com.voidsrift.riftflux.notenoughpets.MsgPetAppearance.class, 63, Side.CLIENT);

        // Magic Powder solid leaves (ID 64)
        CH.registerMessage(MsgSyncSolidLeaves.Handler.class, MsgSyncSolidLeaves.class, 64, Side.CLIENT);

    }
}
