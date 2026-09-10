package com.voidsrift.riftflux.pets;

import addonMasters.BeastMasterPetService;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.ferrets.EntityFerret;
import com.voidsrift.riftflux.ferrets.ItemFerret;
import com.voidsrift.riftflux.entity.MobSeatDismount;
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

public final class PetRosterEvents {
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
        if (living.getEntityData().getBoolean(PetRosterService.ENTITY_PROVISIONAL_TELEPORT_TAG)) {
            return;
        }
        if (PetRosterService.track(living, true) == null) {
            PetRosterService.queuePotentialPetDiscovery(living);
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
