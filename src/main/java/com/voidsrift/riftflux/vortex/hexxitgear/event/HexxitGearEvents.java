package com.voidsrift.riftflux.vortex.hexxitgear.event;

import com.voidsrift.riftflux.vortex.hexxitgear.HexxitGearContent;
import com.voidsrift.riftflux.vortex.hexxitgear.core.HexxitGearSet;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.List;
import java.util.UUID;

public final class HexxitGearEvents {
    private static final HexxitGearSet[] SETS = HexxitGearSet.values();
    private static final String NBT_ABILITIES = "RiftFluxHexxitAbilities";
    private static final String[] ACTIVE_TAGS = {
            "TribalActiveEnd", "ThiefActiveEnd", "ScaleActiveEnd", "MagicianActiveEnd"
    };
    private static final String[] COOLDOWN_TAGS = {
            "TribalCooldownEnd", "ThiefCooldownEnd", "ScaleCooldownEnd", "MagicianCooldownEnd"
    };
    private static final String NBT_THIEF_MOVEMENT = "RiftFluxHexxitThiefMovement";
    private static final String NBT_OLD_STEP_HEIGHT = "RiftFluxHexxitOldStepHeight";
    private static final String NBT_OLD_JUMP_FACTOR = "RiftFluxHexxitOldJumpFactor";
    private static final UUID THIEF_SPEED_ID = UUID.fromString("8b9a1cb2-3ba1-4de7-a09d-f3fb496915e7");
    private static final AttributeModifier THIEF_SPEED = new AttributeModifier(
            THIEF_SPEED_ID, "Hexxit thief set speed", 0.5D, 2).setSaved(false);
    private static final int THIEF_MASK = 1 << HexxitGearSet.THIEF.ordinal();

    /**
     * Players with a running ability or cooldown. Timers are stored as world-tick deadlines in the player's data, so
     * only these players are looked at each tick; everyone else costs one set lookup.
     */
    private static final ObjectOpenHashSet<UUID> TIMED_PLAYERS = new ObjectOpenHashSet<UUID>();

    /**
     * One pass per player tick, at the end: LivingUpdateEvent is posted before EntityPlayer restores vanilla
     * movement factors, so the thief air momentum and step height are applied after the vanilla update (and
     * inventory swaps take effect immediately). The equipped sets are worked out once and shared.
     */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player == null) {
            return;
        }
        EntityPlayer player = event.player;
        int equippedMask = getEquippedMask(player);
        if (!player.worldObj.isRemote) {
            for (HexxitGearSet set : SETS) {
                if ((equippedMask & (1 << set.ordinal())) != 0) {
                    set.applySetBonus(player);
                }
            }
            if (!TIMED_PLAYERS.isEmpty() && TIMED_PLAYERS.contains(player.getUniqueID())) {
                tickAbility(player);
            }
        }
        updateThiefMovement(player, (equippedMask & THIEF_MASK) != 0);
    }

    /** Resumes timers saved from an earlier session. */
    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player.getEntityData().hasKey(NBT_ABILITIES)) {
            TIMED_PLAYERS.add(event.player.getUniqueID());
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        TIMED_PLAYERS.remove(event.player.getUniqueID());
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (TIMED_PLAYERS.isEmpty() || !(event.entityLiving instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (!TIMED_PLAYERS.contains(player.getUniqueID())) {
            return;
        }
        NBTTagCompound abilities = player.getEntityData().getCompoundTag(NBT_ABILITIES);
        if (player.worldObj.getTotalWorldTime() < getActiveEnd(abilities, HexxitGearSet.SCALE)) {
            event.setCanceled(true);
        }
    }

    public static void activateAbility(EntityPlayer player) {
        if (!HexxitGearContent.isEnabled() || player == null || player.worldObj.isRemote) {
            return;
        }
        NBTTagCompound data = player.getEntityData();
        NBTTagCompound abilities = data.getCompoundTag(NBT_ABILITIES);
        long now = player.worldObj.getTotalWorldTime();
        boolean activated = false;
        for (HexxitGearSet set : SETS) {
            if (!set.isEquipped(player) || now < getCooldownEnd(abilities, set)) {
                continue;
            }
            long activeEnd = now + set.getActiveTicks();
            abilities.setLong(ACTIVE_TAGS[set.ordinal()], activeEnd);
            // The cooldown starts once the ability wears off.
            abilities.setLong(COOLDOWN_TAGS[set.ordinal()], activeEnd + set.getCooldownTicks());
            player.addChatMessage(new ChatComponentTranslation(
                    "ability.hexxitgear.activated",
                    new ChatComponentTranslation(set.getAbilityKey())
            ));
            if (set == HexxitGearSet.TRIBAL) {
                knockBackNearbyMobs(player);
            } else {
                applyActiveAbility(player, set);
            }
            activated = true;
        }
        if (activated) {
            data.setTag(NBT_ABILITIES, abilities);
            TIMED_PLAYERS.add(player.getUniqueID());
        }
    }

    /** Applies running abilities, announces finished cooldowns, and stops tracking the player once all are done. */
    private static void tickAbility(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        NBTTagCompound abilities = data.getCompoundTag(NBT_ABILITIES);
        long now = player.worldObj.getTotalWorldTime();
        boolean anyRunning = false;
        for (HexxitGearSet set : SETS) {
            String cooldownTag = COOLDOWN_TAGS[set.ordinal()];
            if (!abilities.hasKey(cooldownTag)) {
                continue;
            }
            if (now < getActiveEnd(abilities, set)) {
                applyActiveAbility(player, set);
                anyRunning = true;
            } else if (now < abilities.getLong(cooldownTag)) {
                anyRunning = true;
            } else {
                abilities.removeTag(ACTIVE_TAGS[set.ordinal()]);
                abilities.removeTag(cooldownTag);
                player.addChatMessage(new ChatComponentTranslation("ability.hexxitgear.refreshed"));
            }
        }
        if (!anyRunning) {
            data.removeTag(NBT_ABILITIES);
            TIMED_PLAYERS.remove(player.getUniqueID());
        }
    }

    private static void applyActiveAbility(EntityPlayer player, HexxitGearSet set) {
        if (set == HexxitGearSet.THIEF) {
            player.addPotionEffect(new PotionEffect(Potion.invisibility.id, 2, 81));
        } else if (set == HexxitGearSet.MAGICIAN) {
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 2, 81));
        }
    }

    @SuppressWarnings("unchecked")
    private static void knockBackNearbyMobs(EntityPlayer player) {
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(
                player.posX - 5.0D, player.posY, player.posZ - 5.0D,
                player.posX + 5.0D, player.posY + 3.0D, player.posZ + 5.0D
        );
        List<EntityLiving> mobs = player.worldObj.getEntitiesWithinAABB(EntityLiving.class, area);
        for (EntityLiving mob : mobs) {
            double relX = player.posX - mob.posX;
            double relZ = player.posZ - mob.posZ;
            mob.attackEntityFrom(DamageSource.causePlayerDamage(player), 2.0F);
            mob.addVelocity(relX * -0.25D, 0.2D, relZ * -0.25D);
        }
    }

    private static int getEquippedMask(EntityPlayer player) {
        if (!HexxitGearSet.wearsAnyArmorPiece(player)) {
            return 0;
        }
        int mask = 0;
        for (HexxitGearSet set : SETS) {
            if (set.isEquipped(player)) {
                mask |= 1 << set.ordinal();
            }
        }
        return mask;
    }

    private static long getActiveEnd(NBTTagCompound abilities, HexxitGearSet set) {
        return abilities.getLong(ACTIVE_TAGS[set.ordinal()]);
    }

    private static long getCooldownEnd(NBTTagCompound abilities, HexxitGearSet set) {
        return abilities.getLong(COOLDOWN_TAGS[set.ordinal()]);
    }

    private static void updateThiefMovement(EntityPlayer player, boolean active) {
        NBTTagCompound data = player.getEntityData();
        if (!active && !data.getBoolean(NBT_THIEF_MOVEMENT)) {
            // The speed modifier is only ever added together with this flag, so there is nothing to undo.
            return;
        }
        IAttributeInstance speed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (active) {
            if (speed.getModifier(THIEF_SPEED_ID) == null) {
                speed.applyModifier(THIEF_SPEED);
            }
            if (!data.getBoolean(NBT_THIEF_MOVEMENT)) {
                data.setBoolean(NBT_THIEF_MOVEMENT, true);
                data.setFloat(NBT_OLD_STEP_HEIGHT, player.stepHeight);
                data.setFloat(NBT_OLD_JUMP_FACTOR, player.jumpMovementFactor);
            }
            player.stepHeight = 1.003F;
            player.jumpMovementFactor = 0.075F;
            return;
        }

        AttributeModifier modifier = speed.getModifier(THIEF_SPEED_ID);
        if (modifier != null) {
            speed.removeModifier(modifier);
        }
        if (!data.getBoolean(NBT_THIEF_MOVEMENT)) {
            return;
        }
        if (player.stepHeight == 1.003F) {
            player.stepHeight = data.getFloat(NBT_OLD_STEP_HEIGHT);
        }
        if (player.jumpMovementFactor == 0.075F) {
            player.jumpMovementFactor = data.getFloat(NBT_OLD_JUMP_FACTOR);
        }
        data.removeTag(NBT_THIEF_MOVEMENT);
        data.removeTag(NBT_OLD_STEP_HEIGHT);
        data.removeTag(NBT_OLD_JUMP_FACTOR);
    }
}
