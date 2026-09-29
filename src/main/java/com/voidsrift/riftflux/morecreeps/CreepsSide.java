package com.voidsrift.riftflux.morecreeps;

import com.voidsrift.riftflux.morecreeps.client.CreepsCameraShake;
import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityExtinguisherSmoke;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Random;

/**
 * Side bridge replacing the 1.12.2 {@code IProxy}. Client-only work is delegated to
 * {@link CreepsClientEffects}, which is only touched when the calling world is a client world, so dedicated
 * servers never load it.
 */
public final class CreepsSide {
    private CreepsSide() {
    }

    /** True while {@code player} holds the jump key: read locally on the client, reported by packet on the server. */
    public static boolean isJumpKeyDown(EntityPlayer player) {
        if (player.worldObj.isRemote) {
            return CreepsClientEffects.isJumpKeyDown(player);
        }
        return CreepsPlayerData.get(player).getJumping();
    }

    /** True while {@code player} holds the sprint key: read locally on the client, reported by packet on the server. */
    public static boolean isSprintKeyDown(EntityPlayer player) {
        if (player.worldObj.isRemote) {
            return CreepsClientEffects.isSprintKeyDown(player);
        }
        return CreepsPlayerData.get(player).getSprinting();
    }

    static void updateClientJumpState(EntityPlayer player) {
        CreepsClientEffects.updateJumpState(player);
    }

    /** Kicks the local player's camera shake (client only; the caller checks the side). */
    public static void shakeCamera(int direction, Random rand) {
        CreepsCameraShake.kick(direction, rand);
    }

    public static void pee(EntityCreepBase entity) {
        if (entity.worldObj.isRemote) {
            CreepsClientEffects.pee(entity);
        }
    }

    public static void foam(EntityPlayer player) {
        if (player.worldObj.isRemote) {
            CreepsClientEffects.foam(player);
        }
    }

    public static void foam(EntityExtinguisherSmoke smoke) {
        if (smoke.worldObj.isRemote) {
            CreepsClientEffects.foam(smoke);
        }
    }
}
