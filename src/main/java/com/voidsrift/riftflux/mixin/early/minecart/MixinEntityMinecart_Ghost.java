package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.mixinhooks.IGhostCart;
import com.voidsrift.riftflux.net.MsgSyncGhostPet;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.pets.GhostPetState;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ghost carts (magic powder), saved only on carts that are ghosts. Clients learn the look through the ghost pet sync
 * message, the same as ghost pets, so the client keeps no state of its own here.
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_Ghost extends Entity implements IGhostCart {
    @Unique
    private static final String RIFTFLUX$GHOST_TAG = "RiftFluxGhost";

    @Unique
    private boolean riftflux$ghost;

    @Unique
    private int riftflux$ghostColor = -1;

    protected MixinEntityMinecart_Ghost(World world) {
        super(world);
    }

    @Override
    public boolean riftflux$isGhost() {
        return worldObj != null && worldObj.isRemote ? GhostPetState.isClientGhost(getEntityId()) : riftflux$ghost;
    }

    @Override
    public int riftflux$getGhostColor() {
        return worldObj != null && worldObj.isRemote ? GhostPetState.getClientGlowColor(getEntityId()) : riftflux$ghostColor;
    }

    @Override
    public void riftflux$setGhost(boolean ghost, int color) {
        riftflux$ghost = ghost;
        riftflux$ghostColor = ghost ? color : -1;
        // Before the cart is in the world, starting to track it sends the look instead.
        if (!worldObj.isRemote && addedToChunk) {
            RFNetwork.CH.sendToAllAround(new MsgSyncGhostPet(getEntityId(), riftflux$ghost, riftflux$ghostColor),
                    new NetworkRegistry.TargetPoint(dimension, posX, posY, posZ, 128.0D));
        }
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void riftflux$saveGhost(NBTTagCompound tag, CallbackInfo ci) {
        if (riftflux$ghost) {
            tag.setInteger(RIFTFLUX$GHOST_TAG, riftflux$ghostColor);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void riftflux$loadGhost(NBTTagCompound tag, CallbackInfo ci) {
        riftflux$ghost = tag.hasKey(RIFTFLUX$GHOST_TAG);
        riftflux$ghostColor = riftflux$ghost ? tag.getInteger(RIFTFLUX$GHOST_TAG) : -1;
    }
}
