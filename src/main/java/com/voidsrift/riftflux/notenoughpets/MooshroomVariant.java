package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.net.RFNetwork;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.world.WorldServer;

/**
 * Brown mooshroom state, added to the vanilla mooshroom by MixinEntityMooshroom_BrownVariant. It is saved in the
 * mooshroom's NBT and sent to clients by {@link MsgPetAppearance} (no extra DataWatcher entry).
 */
public interface MooshroomVariant {
    int RED = 0;
    int BROWN = 1;

    int riftflux$getMooshroomType();

    void riftflux$setMooshroomType(int type);

    /** Server: sets the type and tells clients already tracking the mooshroom. */
    static void set(EntityMooshroom mooshroom, int type) {
        MooshroomVariant variant = (MooshroomVariant) mooshroom;
        if (variant.riftflux$getMooshroomType() == type) return;
        variant.riftflux$setMooshroomType(type);
        if (mooshroom.worldObj instanceof WorldServer) {
            ((WorldServer) mooshroom.worldObj).getEntityTracker().func_151247_a(mooshroom,
                    RFNetwork.CH.getPacketFrom(new MsgPetAppearance(mooshroom.getEntityId(), MsgPetAppearance.MOOSHROOM, type)));
        }
    }
}
