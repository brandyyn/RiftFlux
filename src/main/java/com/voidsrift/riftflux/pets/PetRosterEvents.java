package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.ferrets.EntityFerret;
import com.voidsrift.riftflux.ferrets.ItemFerret;
import com.voidsrift.riftflux.entity.MobSeatDismount;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

public final class PetRosterEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (!ModConfig.enablePetRosterSystem || event.world.isRemote || !(event.entity instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) event.entity;
        if (living.getEntityData().getBoolean(PetRosterService.ENTITY_PROVISIONAL_TELEPORT_TAG)) {
            return;
        }
        if (PetRosterService.isPotentiallyOwnedPet(living)) {
            PetRosterService.track(living, true);
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingUpdateEvent event) {
        EntityLivingBase entity = event.entityLiving;
        if (!ModConfig.enablePetRosterSystem || entity.worldObj.isRemote) {
            return;
        }
        // The event is raised for every living entity. Only tameable/ownable
        // types can ever be roster pets, so reject ordinary mobs before even
        // reading the optional runtime attachment.
        if (!PetRosterService.isPotentiallyOwnedPet(entity)) {
            return;
        }
        PetRosterEntry entry = PetRosterService.getRuntimeEntry(entity);
        if (entry == null) {
            int staggeredTick = entity.ticksExisted + entity.getEntityId();
            if (staggeredTick % 100 != 0) {
                return;
            }
            entry = PetRosterService.track(entity);
        } else {
            int staggeredTick = entity.ticksExisted + entity.getEntityId();
            if (staggeredTick % 100 == 0) {
                PetRosterEntry validated = PetRosterService.track(entity);
                if (validated != null) {
                    entry = validated;
                }
            } else if (staggeredTick % 20 == 0) {
                PetRosterService.refreshTrackedPet(entity, entry);
            }
        }
        PetRosterService.tickBehavior(entity, entry);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDeath(LivingDeathEvent event) {
        if (!event.isCanceled() && event.entityLiving != null
                && (PetRosterService.getRuntimeEntry(event.entityLiving) != null
                || (PetRosterService.isPotentiallyOwnedPet(event.entityLiving)
                && PetRosterService.isOwnedPetAtDeath(event.entityLiving)))) {
            PetRosterService.removeDeadPet(event.entityLiving);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onEntityInteract(EntityInteractEvent event) {
        if (!ModConfig.enablePetRosterSystem
                || event.entityPlayer == null
                || !(event.target instanceof EntityLivingBase)) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        EntityLivingBase pet = (EntityLivingBase) event.target;
        if (pet instanceof EntityFerret
                && ItemFerret.isPickupInteraction((EntityFerret) pet, player)) {
            // Let EntityFerret consume empty-hand pickup before roster mode cycling.
            return;
        }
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
        if (held != null
                || !player.isSneaking()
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
