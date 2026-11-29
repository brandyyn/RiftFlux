package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** Event handlers of the NotEnoughPets module, each registered only when its feature is enabled. */
public final class NepEvents {
    private NepEvents() {
    }

    /** Shoulder perching (Forge bus). */
    public static final class Shoulders {
        @SubscribeEvent
        public void onConstructing(EntityEvent.EntityConstructing event) {
            if (event.entity instanceof EntityPlayer) {
                ShoulderBirds birds = new ShoulderBirds();
                ((ShoulderBirdsHolder) event.entity).riftflux$setShoulderBirds(birds);
                event.entity.registerExtendedProperties(ShoulderBirds.KEY, birds);
            }
        }

        @SubscribeEvent
        public void onHurt(LivingHurtEvent event) {
            if (event.ammount > 0.0F && event.entityLiving instanceof EntityPlayerMP) {
                ShoulderBirds.dismountAll((EntityPlayer) event.entityLiving);
            }
        }

        @SubscribeEvent
        public void onDeath(LivingDeathEvent event) {
            if (event.entityLiving instanceof EntityPlayerMP) {
                ShoulderBirds.dismountAll((EntityPlayer) event.entityLiving);
            }
        }

        @SubscribeEvent
        public void onClone(PlayerEvent.Clone event) {
            // Travelling between dimensions replaces the player object; birds ride along. After a death they have
            // already hopped off.
            if (event.wasDeath) return;
            ShoulderBirds from = ShoulderBirds.get(event.original);
            ShoulderBirds to = ShoulderBirds.get(event.entityPlayer);
            if (from != null && to != null) to.copyFrom(from);
        }

        @SubscribeEvent
        public void onStartTracking(PlayerEvent.StartTracking event) {
            if (!(event.target instanceof EntityPlayer) || !(event.entityPlayer instanceof EntityPlayerMP)) return;
            ShoulderBirds data = ShoulderBirds.get((EntityPlayer) event.target);
            if (data != null && data.hasBirds()) {
                RFNetwork.CH.sendTo(new MsgShoulderBirds((EntityPlayer) event.target, data), (EntityPlayerMP) event.entityPlayer);
            }
        }
    }

    /** Shoulder perching (FML bus): hop-off checks and syncing the player's own shoulders. */
    public static final class ShoulderTicks {
        @SubscribeEvent
        public void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || event.player.worldObj.isRemote) return;
            EntityPlayer player = event.player;
            ShoulderBirds data = ShoulderBirds.get(player);
            if (data == null || !data.hasBirds()) return;
            if (player.fallDistance > ModConfig.nepShoulderDismountFallHeight || player.isInWater()
                    || player.ridingEntity != null || player.capabilities.isFlying || player.isPlayerSleeping()) {
                ShoulderBirds.dismountAll(player);
            }
        }

        @SubscribeEvent
        public void onLoggedIn(PlayerLoggedInEvent event) {
            syncIfPerched(event.player);
        }

        @SubscribeEvent
        public void onChangedDimension(PlayerChangedDimensionEvent event) {
            syncIfPerched(event.player);
        }

        @SubscribeEvent
        public void onRespawn(PlayerRespawnEvent event) {
            syncIfPerched(event.player);
        }

        private static void syncIfPerched(EntityPlayer player) {
            ShoulderBirds data = ShoulderBirds.get(player);
            if (data != null && data.hasBirds()) ShoulderBirds.sync(player);
        }
    }

    /** Brown mooshroom and cat collar colours: tell a player when they start seeing a non-default one. */
    public static final class Appearance {
        @SubscribeEvent
        public void onStartTracking(PlayerEvent.StartTracking event) {
            if (!(event.entityPlayer instanceof EntityPlayerMP)) return;
            int kind;
            int value;
            if (ModConfig.nepBrownMooshrooms && event.target instanceof EntityMooshroom) {
                kind = MsgPetAppearance.MOOSHROOM;
                value = ((MooshroomVariant) event.target).riftflux$getMooshroomType();
                if (value == MooshroomVariant.RED) return;
            } else if (ModConfig.nepCatBreeds && ModConfig.nepCatCollars && event.target instanceof EntityOcelot) {
                if (!((EntityOcelot) event.target).isTamed()) return;
                kind = MsgPetAppearance.CAT_COLLAR;
                value = ((CatCollar) event.target).riftflux$getCollarColor();
                if (value == CatCollar.DEFAULT_COLOR) return;
            } else {
                return;
            }
            RFNetwork.CH.sendTo(new MsgPetAppearance(event.target.getEntityId(), kind, value), (EntityPlayerMP) event.entityPlayer);
        }
    }

    /** Village strays (FML bus). */
    public static final class Strays {
        @SubscribeEvent
        public void onWorldTick(TickEvent.WorldTickEvent event) {
            if (event.phase == TickEvent.Phase.END && !event.world.isRemote) {
                VillageStrays.tick(event.world);
            }
        }
    }
}
