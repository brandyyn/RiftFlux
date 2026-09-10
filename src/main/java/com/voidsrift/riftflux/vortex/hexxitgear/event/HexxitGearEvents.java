package com.voidsrift.riftflux.vortex.hexxitgear.event;

import com.voidsrift.riftflux.vortex.hexxitgear.HexxitGearContent;
import com.voidsrift.riftflux.vortex.hexxitgear.core.HexxitGearSet;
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

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.UUID;

public final class HexxitGearEvents {
    private static final String NBT_ABILITIES = "RiftFluxHexxitAbilities";
    private static final String[] ACTIVE_TAGS = {
            "TribalActive", "ThiefActive", "ScaleActive", "MagicianActive"
    };
    private static final String[] COOLDOWN_TAGS = {
            "TribalCooldown", "ThiefCooldown", "ScaleCooldown", "MagicianCooldown"
    };
    private static final String NBT_THIEF_MOVEMENT = "RiftFluxHexxitThiefMovement";
    private static final String NBT_OLD_STEP_HEIGHT = "RiftFluxHexxitOldStepHeight";
    private static final String NBT_OLD_JUMP_FACTOR = "RiftFluxHexxitOldJumpFactor";
    private static final UUID THIEF_SPEED_ID = UUID.fromString("8b9a1cb2-3ba1-4de7-a09d-f3fb496915e7");
    private static final AttributeModifier THIEF_SPEED = new AttributeModifier(
            THIEF_SPEED_ID, "Hexxit thief set speed", 0.5D, 2).setSaved(false);
    private static final int SET_BONUS_REFRESH_TICKS = 10;
    private static final int THIEF_MASK = 1 << HexxitGearSet.THIEF.ordinal();
    private static final Map<EntityPlayer, PlayerGearState> PLAYER_STATES =
            new WeakHashMap<EntityPlayer, PlayerGearState>();

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        PlayerGearState state = PLAYER_STATES.get(player);
        if (state == null) {
            state = new PlayerGearState();
            PLAYER_STATES.put(player, state);
        }

        boolean refreshedGearState = false;
        if (state.mask < 0 || player.ticksExisted >= state.nextRefreshTick) {
            state.mask = getEquippedMask(player);
            state.nextRefreshTick = player.ticksExisted + SET_BONUS_REFRESH_TICKS;
            updateThiefMovement(player, (state.mask & THIEF_MASK) != 0);
            refreshedGearState = true;
        }

        if (player.worldObj.isRemote) {
            return;
        }
        if (refreshedGearState || player.ticksExisted % SET_BONUS_REFRESH_TICKS == 0) {
            for (HexxitGearSet set : HexxitGearSet.values()) {
                if ((state.mask & (1 << set.ordinal())) != 0) {
                    set.applySetBonus(player);
                }
            }
        }
        tickAbility(player);
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        NBTTagCompound data = player.getEntityData();
        if (getActiveTicks(getAbilities(data), HexxitGearSet.SCALE) > 0) {
            event.setCanceled(true);
        }
    }

    public static void activateAbility(EntityPlayer player) {
        if (!HexxitGearContent.isEnabled() || player == null || player.worldObj.isRemote) {
            return;
        }
        NBTTagCompound data = player.getEntityData();
        NBTTagCompound abilities = getAbilities(data);
        boolean activated = false;
        for (HexxitGearSet set : HexxitGearSet.values()) {
            if (!set.isEquipped(player) || getActiveTicks(abilities, set) > 0
                    || getCooldownTicks(abilities, set) > 0) {
                continue;
            }
            setAbilityTimers(abilities, set, set.getActiveTicks(), set.getCooldownTicks());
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
        }
    }

    private static void tickAbility(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        NBTTagCompound abilities = getAbilities(data);
        boolean changed = false;
        for (HexxitGearSet set : HexxitGearSet.values()) {
            int active = getActiveTicks(abilities, set);
            if (active > 0) {
                applyActiveAbility(player, set);
                setActiveTicks(abilities, set, active - 1);
                changed = true;
                continue;
            }
            int cooldown = getCooldownTicks(abilities, set);
            if (cooldown > 0) {
                cooldown--;
                setCooldownTicks(abilities, set, cooldown);
                changed = true;
                if (cooldown == 0) {
                    player.addChatMessage(new ChatComponentTranslation(
                            "ability.hexxitgear.refreshed"));
                }
            }
        }
        if (changed) {
            data.setTag(NBT_ABILITIES, abilities);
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

    private static NBTTagCompound getAbilities(NBTTagCompound data) {
        return data.hasKey(NBT_ABILITIES) ? data.getCompoundTag(NBT_ABILITIES) : new NBTTagCompound();
    }

    private static int getEquippedMask(EntityPlayer player) {
        int mask = 0;
        for (HexxitGearSet set : HexxitGearSet.values()) {
            if (set.isEquipped(player)) {
                mask |= 1 << set.ordinal();
            }
        }
        return mask;
    }

    private static final class PlayerGearState {
        private int mask = -1;
        private int nextRefreshTick;
    }

    private static int getActiveTicks(NBTTagCompound abilities, HexxitGearSet set) {
        return abilities.getInteger(ACTIVE_TAGS[set.ordinal()]);
    }

    private static int getCooldownTicks(NBTTagCompound abilities, HexxitGearSet set) {
        return abilities.getInteger(COOLDOWN_TAGS[set.ordinal()]);
    }

    private static void setAbilityTimers(NBTTagCompound abilities, HexxitGearSet set,
                                         int activeTicks, int cooldownTicks) {
        setActiveTicks(abilities, set, activeTicks);
        setCooldownTicks(abilities, set, cooldownTicks);
    }

    private static void setActiveTicks(NBTTagCompound abilities, HexxitGearSet set, int ticks) {
        abilities.setInteger(ACTIVE_TAGS[set.ordinal()], ticks);
    }

    private static void setCooldownTicks(NBTTagCompound abilities, HexxitGearSet set, int ticks) {
        abilities.setInteger(COOLDOWN_TAGS[set.ordinal()], ticks);
    }

    private static void updateThiefMovement(EntityPlayer player, boolean active) {
        NBTTagCompound data = player.getEntityData();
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
