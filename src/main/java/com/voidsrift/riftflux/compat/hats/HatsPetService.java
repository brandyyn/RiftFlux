package com.voidsrift.riftflux.compat.hats;

import com.voidsrift.riftflux.net.MsgPetHatSync;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.pets.PetRosterData;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.network.NetworkRegistry;
import hats.common.Hats;
import hats.common.core.CommonProxy;
import hats.common.core.HatHandler;
import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.MathHelper;

/** Server-side Hats bridge for pet hat selection and persistence. */
public final class HatsPetService {
    /** Mod presence is fixed after loading; resolved once instead of a map lookup per call. */
    private static final boolean HATS_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("Hats");
    public static final String PET_HAT_COLOUR_R = "RiftFluxHatsColourR";
    public static final String PET_HAT_COLOUR_G = "RiftFluxHatsColourG";
    public static final String PET_HAT_COLOUR_B = "RiftFluxHatsColourB";
    public static final String PET_HAT_ALPHA = "RiftFluxHatsAlpha";

    private HatsPetService() {
    }

    public static void apply(EntityPlayerMP owner, UUID petUuid, String requestedHat, int colourR, int colourG,
                             int colourB, int alpha) {
        if (!HATS_LOADED || owner == null || petUuid == null) {
            return;
        }
        PetRosterData data = PetRosterData.get(owner.worldObj);
        PetRosterEntry entry = data == null ? null : data.get(petUuid);
        if (entry == null || !PetRosterService.owns(owner, entry)) {
            return;
        }
        EntityLivingBase pet = PetRosterService.findEntity(entry, true);
        if (pet == null || pet.isDead) {
            return;
        }

        String hatName = requestedHat == null ? "" : requestedHat.trim().toLowerCase();
        if (!hatName.isEmpty() && !HatHandler.hasHat(hatName)) {
            return;
        }
        colourR = clampColour(colourR);
        colourG = clampColour(colourG);
        colourB = clampColour(colourB);
        alpha = clampColour(alpha);

        pet.getEntityData().setString("Hats_hatInfo", hatName);
        pet.getEntityData().setInteger(PET_HAT_COLOUR_R, colourR);
        pet.getEntityData().setInteger(PET_HAT_COLOUR_G, colourG);
        pet.getEntityData().setInteger(PET_HAT_COLOUR_B, colourB);
        pet.getEntityData().setInteger(PET_HAT_ALPHA, alpha);
        if (CommonProxy.tickHandlerServer != null) {
            if (hatName.isEmpty()) {
                CommonProxy.tickHandlerServer.mobHats.remove(pet);
            } else {
                CommonProxy.tickHandlerServer.mobHats.put(pet, hatName);
            }
        }
        PetRosterService.captureEntitySnapshot(entry, pet);
        if (data != null) {
            data.put(entry);
        }

        MsgPetHatSync sync = new MsgPetHatSync(
                pet.getEntityId(),
                pet.dimension,
                hatName,
                colourR,
                colourG,
                colourB,
                alpha
        );
        if (RFNetwork.CH != null) {
            RFNetwork.CH.sendTo(sync, owner);
            RFNetwork.CH.sendToAllAround(
                    sync,
                    new NetworkRegistry.TargetPoint(
                            pet.dimension,
                            pet.posX,
                            pet.posY,
                            pet.posZ,
                            160.0D
                    )
            );
        }
    }

    /** Sends saved colour values for loaded roster pets when the roster opens. */
    public static void syncLoadedPets(EntityPlayerMP owner) {
        if (!HATS_LOADED || owner == null || RFNetwork.CH == null) {
            return;
        }
        PetRosterData data = PetRosterData.get(owner.worldObj);
        if (data == null) {
            return;
        }
        for (PetRosterEntry entry : data.getForOwner(owner.getUniqueID())) {
            EntityLivingBase pet = PetRosterService.findEntity(entry, false);
            if (pet == null || pet.isDead || pet.worldObj == null) {
                continue;
            }
            String hatName = storedHatName(pet);
            if (hatName == null || hatName.isEmpty()) {
                continue;
            }
            RFNetwork.CH.sendTo(
                    new MsgPetHatSync(
                            pet.getEntityId(),
                            pet.dimension,
                            hatName,
                            getStoredColour(pet, PET_HAT_COLOUR_R),
                            getStoredColour(pet, PET_HAT_COLOUR_G),
                            getStoredColour(pet, PET_HAT_COLOUR_B),
                            getStoredColour(pet, PET_HAT_ALPHA)
                    ),
                    owner
            );
        }
    }

    /**
     * Replays a loaded pet's persisted hat as soon as its spawn reaches a
     * client.  The normal roster-open sync remains useful for owners who are
     * far from the pet; this nearby replay prevents a spawn-order gap from
     * leaving the live Hats cache empty.
     */
    public static void syncLoadedEntity(EntityLivingBase pet) {
        if (!HATS_LOADED || pet == null || pet.worldObj == null || RFNetwork.CH == null) {
            return;
        }
        String hatName = storedHatName(pet);
        MsgPetHatSync sync = new MsgPetHatSync(
                pet.getEntityId(),
                pet.dimension,
                hatName,
                getStoredColour(pet, PET_HAT_COLOUR_R),
                getStoredColour(pet, PET_HAT_COLOUR_G),
                getStoredColour(pet, PET_HAT_COLOUR_B),
                getStoredColour(pet, PET_HAT_ALPHA)
        );
        RFNetwork.CH.sendToAllAround(
                sync,
                new NetworkRegistry.TargetPoint(
                        pet.dimension,
                        pet.posX,
                        pet.posY,
                        pet.posZ,
                        160.0D
                )
        );
    }

    /** Read without creating Forge data on pets that never wore a hat. */
    private static String storedHatName(EntityLivingBase pet) {
        net.minecraft.nbt.NBTTagCompound data = com.voidsrift.riftflux.pets.PetRosterService.peekForgeData(pet);
        return data == null ? "" : data.getString("Hats_hatInfo");
    }

    private static int getStoredColour(EntityLivingBase pet, String key) {
        net.minecraft.nbt.NBTTagCompound data = com.voidsrift.riftflux.pets.PetRosterService.peekForgeData(pet);
        return data != null && data.hasKey(key, 3) ? clampColour(data.getInteger(key)) : 255;
    }

    private static int clampColour(int value) {
        return MathHelper.clamp_int(value, 0, 255);
    }
}
