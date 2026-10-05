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
    /** Ticks after pickup before a throw: a held right-click repeats every 4 ticks and would throw the pet straight away. */
    public static final int THROW_GRACE_TICKS = 10;
    /** Grace for the throw request the client sends once per fresh right-click (no repeats to guard against). */
    public static final int PRESS_THROW_GRACE_TICKS = 2;

    private PetKnockdownCarryEvents() {
    }

    @SubscribeEvent
    public static void onEntityInteract(EntityInteractEvent event) {
        if (event == null || event.entityPlayer == null || event.entityPlayer.worldObj.isRemote) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        if (event.target instanceof EntityFerret
                && ItemFerret.isPickupInteraction((EntityFerret) event.target, player)) {
            // Ferret's empty-hand interaction stores it as an item; generic knockdown
            // carry must not consume that same interaction first.
            return;
        }
        EntityLivingBase carried = getCarriedKnockedDownMob(player);
        if (carried != null) {
            // Throwing, like picking up, needs an empty hand unless petKnockdownCarryRequiresEmptyHand is off.
            // The grace stops the repeating clicks of a held right-click from throwing a pet just picked up.
            if (getCarryTicks(player) > THROW_GRACE_TICKS && PetKnockdownCarry.handAllowsCarry(player)) {
                throwCarriedMob(player, carried);
                event.setCanceled(true);
            }
            return;
        }

        if (!ModConfig.enablePetKnockdownPickupAndThrow
                || player.riddenByEntity != null
                || !PetKnockdownCarry.handAllowsCarry(player)
                || !(event.target instanceof EntityLivingBase)) {
            return;
        }

        EntityLivingBase target = (EntityLivingBase) event.target;
        // A pet still in flight cannot be caught again: thrown straight up it falls back through the crosshair, and
        // the repeating clicks of a held right-click picked it straight back up.
        if (!PetKnockdown.isKnockedDown(target) || target.ridingEntity != null || target.isDead
                || PetKnockdownCarry.isThrown(target)) {
            return;
        }

        PetKnockdownCarry.markCarried(target);
        target.mountEntity(player);
        PetKnockdownCarry.updateCarriedPosition(target, player);
        player.getEntityData().setInteger(PetKnockdownCarry.PLAYER_CARRY_TICKS_TAG, 0);
        player.worldObj.playSoundAtEntity(player, "legendgear:lift", 0.2F, 1.2F);
        player.swingItem();
        syncAttachment(player, target, player);
        event.setCanceled(true);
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
        if (carried == null || getCarryTicks(player) <= THROW_GRACE_TICKS || !PetKnockdownCarry.handAllowsCarry(player)) {
            return;
        }

        throwCarriedMob(player, carried);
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
            return;
        }

        if (!player.worldObj.isRemote) {
            player.getEntityData().setInteger(
                    PetKnockdownCarry.PLAYER_CARRY_TICKS_TAG,
                    getCarryTicks(player) + 1
            );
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

    private static int getCarryTicks(EntityPlayer player) {
        return player.getEntityData().getInteger(PetKnockdownCarry.PLAYER_CARRY_TICKS_TAG);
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

        player.getEntityData().setInteger(PetKnockdownCarry.PLAYER_CARRY_TICKS_TAG, 0);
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
