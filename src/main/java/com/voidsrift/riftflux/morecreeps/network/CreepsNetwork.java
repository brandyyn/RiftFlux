package com.voidsrift.riftflux.morecreeps.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * Dedicated channel for the More Creeps module so its message IDs stay independent of {@code RFNetwork}.
 * Server-bound handlers hop to the server thread through {@code ServerPacketScheduler}; client-bound
 * handlers through {@code ClientPacketScheduler}.
 */
public final class CreepsNetwork {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("rf_morecreeps");

    private static boolean registered;
    private static int nextId;

    private CreepsNetwork() {
    }

    public static void init() {
        if (registered) {
            return;
        }
        registered = true;

        CHANNEL.registerMessage(MessageOpenGuiTamableEntity.Handler.class, MessageOpenGuiTamableEntity.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageOpenGuiTamableEntityTraining.Handler.class, MessageOpenGuiTamableEntityTraining.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageChangeTamedEntityName.Handler.class, MessageChangeTamedEntityName.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessageSetEntityWanderState.Handler.class, MessageSetEntityWanderState.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessageSendBloodEffect.Handler.class, MessageSendBloodEffect.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessagePlayWelcomeSound.Handler.class, MessagePlayWelcomeSound.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageLevelUpTamedEntity.Handler.class, MessageLevelUpTamedEntity.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessageLevelUpGuineaPigSkill.Handler.class, MessageLevelUpGuineaPigSkill.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessagePlayPyramidDiscoveredSound.Handler.class, MessagePlayPyramidDiscoveredSound.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessagePlayBattleCastleSound.Handler.class, MessagePlayBattleCastleSound.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageLevelUpHotdogSkill.Handler.class, MessageLevelUpHotdogSkill.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessageDismountEntity.ServerHandler.class, MessageDismountEntity.class, nextId, Side.SERVER);
        CHANNEL.registerMessage(MessageDismountEntity.ClientHandler.class, MessageDismountEntity.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageOpenGuiSneakySal.Handler.class, MessageOpenGuiSneakySal.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageRipOffSal.Handler.class, MessageRipOffSal.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessageBuyItemFromSal.Handler.class, MessageBuyItemFromSal.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessageSetLawyerFine.Handler.class, MessageSetLawyerFine.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageOpenGuiTamableEntityName.Handler.class, MessageOpenGuiTamableEntityName.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageSetJumping.Handler.class, MessageSetJumping.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessageCreepsEffect.Handler.class, MessageCreepsEffect.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageFallingStarGrowth.Handler.class, MessageFallingStarGrowth.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessageOpenGuiPony.Handler.class, MessageOpenGuiPony.class, nextId++, Side.CLIENT);
        CHANNEL.registerMessage(MessagePonyCommand.Handler.class, MessagePonyCommand.class, nextId++, Side.SERVER);
        CHANNEL.registerMessage(MessagePonyTrain.Handler.class, MessagePonyTrain.class, nextId++, Side.SERVER);
    }
}
