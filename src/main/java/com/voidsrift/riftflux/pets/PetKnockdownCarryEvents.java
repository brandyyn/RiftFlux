package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.ferrets.EntityFerret;
import com.voidsrift.riftflux.ferrets.ItemFerret;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber
public final class PetKnockdownCarryEvents {
    private PetKnockdownCarryEvents() {
    }

    @SubscribeEvent
    public static void onEntityInteract(EntityInteractEvent event) {
        if (event == null || event.entityPlayer == null) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        if (event.target instanceof EntityFerret
                && ItemFerret.isPickupInteraction((EntityFerret) event.target, player)) {
            // Ferret's empty-hand interaction stores it as an item; generic knockdown
            // carry must not consume that same interaction first.
            return;
        }
        if (player.worldObj.isRemote) {
            // The client sends the interaction packet before posting this event, so cancelling here only stops
            // client-side interaction results (GUIs opened locally) on a downed pet; the server still decides pickup.
            if (blocksDownedInteraction(event.target, player)) {
                event.setCanceled(true);
            }
            return;
        }
        EntityLivingBase carried = getCarriedKnockedDownMob(player);
        if (carried != null) {
            // Throwing, like picking up, needs an empty hand unless petKnockdownCarryRequiresEmptyHand is off.
            // A carried pet is not clickable (see canBeCollidedWith), so only another entity can be hit here. Consume
            // the click so it does not interact with that entity; the throw comes from MsgBombCarryUse.
            if (PetKnockdownCarry.handAllowsCarry(player)) {
                event.setCanceled(true);
            }
            return;
        }

        if (!ModConfig.enablePetKnockdownPickupAndThrow
                || player.riddenByEntity != null
                || !PetKnockdownCarry.handAllowsCarry(player)
                || !(event.target instanceof EntityLivingBase)) {
            if (blocksDownedInteraction(event.target, player)) {
                event.setCanceled(true);
            }
            return;
        }

        EntityLivingBase target = (EntityLivingBase) event.target;
        // A pet still in flight cannot be caught again: thrown straight up it falls back through the crosshair, and
        // the repeating clicks of a held right-click picked it straight back up.
        if (!PetKnockdown.isKnockedDown(target) || target.ridingEntity != null || target.isDead
                || PetKnockdownCarry.isThrown(target)) {
            if (blocksDownedInteraction(target, player)) {
                event.setCanceled(true);
            }
            return;
        }

        PetKnockdownCarry.markCarried(target);
        target.mountEntity(player);
        PetKnockdownCarry.updateCarriedPosition(target, player);
        player.worldObj.playSoundAtEntity(player, "legendgear:lift", 0.2F, 1.2F);
        player.swingItem();
        syncAttachment(player, target, player);
        event.setCanceled(true);
    }

    /**
     * A downed pet ignores empty-hand interactions it was not picked up by: no sit toggle, no pet GUI, no mounting
     * (issue #115). Interactions with a held item still pass, because feeding is how a downed pet is healed and
     * revived, and modded healing items use the same interaction.
     */
    private static boolean blocksDownedInteraction(Entity target, EntityPlayer player) {
        return player.getCurrentEquippedItem() == null
                && target instanceof EntityLivingBase
                && PetKnockdown.isKnockedDown((EntityLivingBase) target);
    }

    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent event) {
        if (event == null
                || event.entityPlayer == null
                || event.entityPlayer.worldObj.isRemote
                || (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR
                        && event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK)) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        EntityLivingBase carried = getCarriedKnockedDownMob(player);
        // Throwing needs an empty hand unless petKnockdownCarryRequiresEmptyHand is off. With an item, right-clicking the air reached this throw through the item-use
        // packet, and pets thrown that way froze in mid-air on the client until a relog.
        if (carried == null || !PetKnockdownCarry.handAllowsCarry(player)) {
            return;
        }

        // The throw comes from MsgBombCarryUse, sent once per press. Item-use packets repeat while the button is held
        // and would throw a just-lifted pet; here they are only consumed so the held item is not used while carrying.
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event == null || event.phase != TickEvent.Phase.END || event.player == null) {
            return;
        }

        // This state belongs to players, so listen to the player tick instead
        // of dispatching a LivingUpdateEvent handler for every mob in the
        // world. The END phase is after riding/passenger updates.
        EntityPlayer player = event.player;
        Entity passenger = player.riddenByEntity;
        if (!(passenger instanceof EntityLivingBase)
                || !PetKnockdownCarry.isCarried((EntityLivingBase) passenger)) {
            // The counter is initialized when a new mob is picked up and
            // cleared when it is thrown. Do not rewrite player NBT every tick
            // while the player is carrying nothing.
            return;
        }

        EntityLivingBase carried = (EntityLivingBase) passenger;
        if (!ModConfig.enablePetKnockdownPickupAndThrow || !PetKnockdown.isKnockedDown(carried)) {
            PetKnockdownCarry.clearState(carried);
            syncAttachment(player, carried, null);
        }
    }

    private static EntityLivingBase getCarriedKnockedDownMob(EntityPlayer player) {
        if (!ModConfig.enablePetKnockdownPickupAndThrow
                || !(player.riddenByEntity instanceof EntityLivingBase)) {
            return null;
        }
        EntityLivingBase entity = (EntityLivingBase) player.riddenByEntity;
        // Same gate as MsgBombCarryUse: the mount relation and knockdown, not the carry-state tag.
        return PetKnockdown.isKnockedDown(entity)
                && !net.nmccoy.legendgear.legacy.items.ItemTitanBand.isTitanBandPassenger(player, entity) ? entity : null;
    }

    public static void throwCarriedMob(EntityPlayer player, EntityLivingBase entity) {
        PetKnockdownCarry.updateCarriedPosition(entity, player);
        entity.mountEntity(null);
        PetKnockdownCarry.markThrown(entity);

        float speed = 0.8F;
        float yawRadians = player.rotationYaw / 180.0F * (float) Math.PI;
        float pitchRadians = player.rotationPitch / 180.0F * (float) Math.PI;
        entity.motionX = -MathHelper.sin(yawRadians) * MathHelper.cos(pitchRadians) * speed;
        entity.motionZ = MathHelper.cos(yawRadians) * MathHelper.cos(pitchRadians) * speed;
        entity.motionY = -MathHelper.sin(pitchRadians) * speed + 0.2D;
        entity.fallDistance = 0.0F;
        entity.onGround = false;
        entity.isAirBorne = true;
        entity.velocityChanged = true;

        player.worldObj.playSoundAtEntity(
                player,
                "random.bow",
                0.5F,
                0.4F / (player.getRNG().nextFloat() * 0.4F + 0.8F)
        );
        player.swingItem();
        syncAttachment(player, entity, null);
        syncThrownMotion(player, entity);
    }

    private static void syncAttachment(EntityPlayer player, EntityLivingBase entity, Entity mount) {
        if (player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(
                    new S1BPacketEntityAttach(0, entity, mount)
            );
        }
    }

    private static void syncThrownMotion(EntityPlayer player, EntityLivingBase entity) {
        if (player instanceof EntityPlayerMP) {
            EntityPlayerMP serverPlayer = (EntityPlayerMP) player;
            serverPlayer.playerNetServerHandler.sendPacket(new S18PacketEntityTeleport(entity));
            serverPlayer.playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(entity));
        }
    }
}
