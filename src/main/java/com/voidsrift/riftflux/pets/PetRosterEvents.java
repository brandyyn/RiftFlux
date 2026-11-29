package com.voidsrift.riftflux.pets;

import addonMasters.BeastMasterPetService;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.hats.HatsPetService;
import com.voidsrift.riftflux.ferrets.EntityFerret;
import com.voidsrift.riftflux.ferrets.ItemFerret;
import com.voidsrift.riftflux.entity.MobSeatDismount;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.world.WorldEvent;

public final class PetRosterEvents {
    /** Mod presence is fixed after loading; resolved once instead of a map lookup per call. */
    private static final boolean HATS_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("Hats");
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPetTargetOwner(LivingSetAttackTargetEvent event) {
        if (!(event.entityLiving instanceof EntityCreature)
                || !(event.target instanceof EntityPlayer)
                || !BeastMasterPetService.isBeastmasterTamed(event.entityLiving)
                || !PetRosterService.isOwnedBy(event.entityLiving, (EntityPlayer) event.target)) {
            return;
        }
        ((EntityCreature) event.entityLiving).setTarget(null);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (!ModConfig.enablePetRosterSystem || event.world.isRemote || !(event.entity instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) event.entity;
        boolean potentialPet = PetRosterService.isPotentiallyOwnedPet(living);
        if (!potentialPet) {
            return;
        }
        net.minecraft.nbt.NBTTagCompound forgeData = PetRosterService.peekForgeData(living);
        if (forgeData != null && forgeData.getBoolean(PetRosterService.ENTITY_PROVISIONAL_TELEPORT_TAG)) {
            return;
        }
        PetRosterEntry tracked = PetRosterService.track(living, true);
        if (tracked == null) {
            PetRosterService.queuePotentialPetDiscovery(living);
        } else {
            if (HATS_LOADED) {
                HatsPetService.syncLoadedEntity(living);
            }
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event == null
                || event.phase != TickEvent.Phase.END
                || event.world == null
                || event.world.isRemote
                || !ModConfig.enablePetRosterSystem) {
            return;
        }
        PetRosterService.discoverUntrackedPets(event.world);
        PetRosterService.tickLoadedPets(event.world);
    }

    @SubscribeEvent
    public void onWorldSave(WorldEvent.Save event) {
        if (ModConfig.enablePetRosterSystem && event != null) {
            PetRosterService.onWorldSave(event.world);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event != null && event.world != null) {
            PetRosterService.clearWorld(event.world);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDeath(LivingDeathEvent event) {
        if (!event.isCanceled() && event.entityLiving != null
                && (PetRosterService.getRuntimeEntry(event.entityLiving) != null
                || PetRosterService.isOwnedPetAtDeath(event.entityLiving))) {
            BeastMasterPetService.breakCrystalForDeadPet(event.entityLiving);
            PetRosterService.removeDeadPet(event.entityLiving);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onEntityInteract(EntityInteractEvent event) {
        if (event.entityPlayer == null
                || !(com.voidsrift.riftflux.entity.EntityParts.resolve(event.target) instanceof EntityLivingBase)) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        // Long pets (serpents) are clicked through their body-part hitboxes.
        EntityLivingBase pet = (EntityLivingBase) com.voidsrift.riftflux.entity.EntityParts.resolve(event.target);

        // EntityInteractEvent fires before the target's own interact method.
        // Taming handlers therefore have not written ownership yet. Queue the
        // candidate now so the end-of-tick discovery pass can track it after
        // taming completes and push the roster delta without a relog.
        if (!player.worldObj.isRemote
                && ModConfig.enablePetRosterSystem
                && PetRosterService.isPotentiallyOwnedPet(pet)) {
            PetRosterService.queuePotentialPetDiscovery(pet);
        }

        // Avatar seats are an interaction boundary, not a pet-mode control.
        // Do this before the cancelled-event check: another seat/vehicle
        // handler may cancel the interaction first, but crouch-right-clicking
        // a passenger must still eject that passenger instead of cycling its
        // following/sitting/wandering mode.
        if (player.isSneaking()
                && pet.ridingEntity != null
                && MobSeatDismount.isAvatarSeat(pet.ridingEntity)) {
            event.setCanceled(true);
            if (!player.worldObj.isRemote) {
                if (MobSeatDismount.dismount(pet)) {
                    markDismountInteraction(player, pet);
                    player.swingItem();
                }
            }
            return;
        }

        if (event.isCanceled() || !ModConfig.enablePetRosterSystem) {
            return;
        }

        // Owned pets on ordinary mounts (boats, minecarts, etc.) retain the
        // same dismount-first interaction, but ownership is required here so
        // another player's vehicle passenger cannot be forcibly ejected.
        if (player.isSneaking()
                && pet.ridingEntity != null
                && PetRosterService.isOwnedBy(pet, player)) {
            event.setCanceled(true);
            if (!player.worldObj.isRemote) {
                if (MobSeatDismount.dismount(pet)) {
                    markDismountInteraction(player, pet);
                    player.swingItem();
                }
            }
            return;
        }
        if (pet instanceof EntityFerret
                && ItemFerret.isPickupInteraction((EntityFerret) pet, player)) {
            // Let EntityFerret consume empty-hand pickup before roster mode cycling.
            return;
        }
        if (!player.worldObj.isRemote
                && player.isSneaking()
                && wasRecentlyDismounted(player, pet)) {
            event.setCanceled(true);
            return;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() instanceof ItemPetOcarina) {
            if (((ItemPetOcarina) held.getItem()).handlePetInteraction(held, player, pet)) {
                event.setCanceled(true);
            }
            return;
        }
        // Ferret's own interact method toggles its vanilla sit flag whenever
        // an item is held.  For a crouch interaction that must not bypass the
        // roster's three-stage mode cycle.  Keep breeding/feeding items on
        // the native path, then consume every other held-item interaction
        // here just like the empty-hand path.
        if (held != null
                && (!(pet instanceof EntityFerret)
                || ((EntityFerret) pet).isBreedingItem(held))) {
            return;
        }
        if (!player.isSneaking()
                || !PetRosterService.isOwnedBy(pet, player)
                || PetKnockdown.isKnockedDown(pet)) {
            return;
        }
        event.setCanceled(true);
        if (player.worldObj.isRemote) {
            return;
        }
        if (isDuplicateModeInteraction(player, pet)) {
            return;
        }
        PetRosterEntry entry = PetRosterService.track(pet);
        if (entry == null) {
            return;
        }
        PetRosterService.setMode((net.minecraft.entity.player.EntityPlayerMP) player, entry, entry.mode.next());
        player.swingItem();
    }

    private static boolean isDuplicateModeInteraction(EntityPlayer player, EntityLivingBase pet) {
        NBTTagCompound data = player.getEntityData();
        long now = player.worldObj.getTotalWorldTime();
        boolean duplicate = data.getLong("RiftFluxPetModeMost") == pet.getUniqueID().getMostSignificantBits()
                && data.getLong("RiftFluxPetModeLeast") == pet.getUniqueID().getLeastSignificantBits()
                && now - data.getLong("RiftFluxPetModeTick") <= 2L;
        data.setLong("RiftFluxPetModeMost", pet.getUniqueID().getMostSignificantBits());
        data.setLong("RiftFluxPetModeLeast", pet.getUniqueID().getLeastSignificantBits());
        data.setLong("RiftFluxPetModeTick", now);
        return duplicate;
    }

    private static void markDismountInteraction(EntityPlayer player, EntityLivingBase pet) {
        NBTTagCompound data = player.getEntityData();
        data.setLong("RiftFluxPetDismountMost", pet.getUniqueID().getMostSignificantBits());
        data.setLong("RiftFluxPetDismountLeast", pet.getUniqueID().getLeastSignificantBits());
        data.setLong("RiftFluxPetDismountTick", player.worldObj.getTotalWorldTime());
    }

    private static boolean wasRecentlyDismounted(EntityPlayer player, EntityLivingBase pet) {
        NBTTagCompound data = player.getEntityData();
        long now = player.worldObj.getTotalWorldTime();
        return data.getLong("RiftFluxPetDismountMost") == pet.getUniqueID().getMostSignificantBits()
                && data.getLong("RiftFluxPetDismountLeast") == pet.getUniqueID().getLeastSignificantBits()
                && now - data.getLong("RiftFluxPetDismountTick") <= 2L;
    }
}
