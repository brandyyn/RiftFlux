package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.PrimedTntCarry;
import com.voidsrift.riftflux.entity.PrimedTntCarryEvents;
import com.voidsrift.riftflux.pets.PetKnockdown;
import net.nmccoy.legendgear.legacy.items.ItemTitanBand;
import com.voidsrift.riftflux.pets.PetKnockdownCarryEvents;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayerMP;
import net.nmccoy.legendgear.legacy.entities.EntityBomb;

public class MsgBombCarryUse implements IMessage {
    private int entityId;

    public MsgBombCarryUse() {
    }

    public MsgBombCarryUse(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
    }

    public static class Handler implements IMessageHandler<MsgBombCarryUse, IMessage> {
        @Override
        public IMessage onMessage(MsgBombCarryUse msg, MessageContext ctx) {
            if (msg == null || ctx == null || ctx.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) {
                return null;
            }
            final int entityId = msg.entityId;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    useCarriedEntity(player, entityId);
                }
            });
            return null;
        }

        private void useCarriedEntity(EntityPlayerMP player, int entityId) {
            Entity carried = resolveCarriedEntity(player, entityId);
            if (carried instanceof EntityBomb
                    && player.getEntityData().getInteger(EntityBomb.PLAYER_BOMB_CARRYING_TIME_TAG) > 2) {
                ((EntityBomb) carried).throwFromPlayer(player);
            } else if (carried instanceof EntityTNTPrimed
                    && ModConfig.enablePrimedTntPickupAndThrow
                    && PrimedTntCarry.isCarried((EntityTNTPrimed) carried)
                    && player.getEntityData().getInteger(PrimedTntCarry.PLAYER_CARRY_TICKS_TAG) > 2) {
                PrimedTntCarryEvents.throwCarriedTnt(player, (EntityTNTPrimed) carried);
            } else if (carried instanceof EntityLivingBase
                    && ModConfig.enablePetKnockdownPickupAndThrow
                    // Only what decides a pet carry: a knocked-down pet riding this player that is not a Titan Band
                    // lift, and a hand the empty-hand setting allows (petKnockdownCarryRequiresEmptyHand).
                    // This request is sent once per fresh right-click, so a short grace is enough to keep the click
                    // that picked the pet up from also throwing it.
                    && carried.ridingEntity == player
                    && PetKnockdown.isKnockedDown((EntityLivingBase) carried)
                    && !ItemTitanBand.isTitanBandPassenger(player, carried)
                    && com.voidsrift.riftflux.pets.PetKnockdownCarry.handAllowsCarry(player)
                    && player.getEntityData().getInteger(com.voidsrift.riftflux.pets.PetKnockdownCarry.PLAYER_CARRY_TICKS_TAG)
                            > PetKnockdownCarryEvents.PRESS_THROW_GRACE_TICKS) {
                PetKnockdownCarryEvents.throwCarriedMob(player, (EntityLivingBase) carried);
            }
        }

        private Entity resolveCarriedEntity(EntityPlayerMP player, int entityId) {
            if (player.riddenByEntity != null) {
                return player.riddenByEntity;
            }

            Entity entity = player.worldObj.getEntityByID(entityId);
            if (entity != null && entity.ridingEntity == player) {
                return entity;
            }
            return null;
        }
    }
}
