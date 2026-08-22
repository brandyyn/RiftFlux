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
import java.util.UUID;

public final class HexxitGearEvents {
    private static final String NBT_ACTIVE = "RiftFluxHexxitActive";
    private static final String NBT_COOLDOWN = "RiftFluxHexxitCooldown";
    private static final String NBT_ABILITY_SET = "RiftFluxHexxitAbilitySet";
    private static final String NBT_THIEF_MOVEMENT = "RiftFluxHexxitThiefMovement";
    private static final String NBT_OLD_STEP_HEIGHT = "RiftFluxHexxitOldStepHeight";
    private static final String NBT_OLD_JUMP_FACTOR = "RiftFluxHexxitOldJumpFactor";
    private static final UUID THIEF_SPEED_ID = UUID.fromString("8b9a1cb2-3ba1-4de7-a09d-f3fb496915e7");
    private static final AttributeModifier THIEF_SPEED = new AttributeModifier(
            THIEF_SPEED_ID, "Hexxit thief set speed", 0.5D, 2).setSaved(false);

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        HexxitGearSet equippedSet = HexxitGearSet.find(player);
        updateThiefMovement(player, equippedSet == HexxitGearSet.THIEF);

        if (player.worldObj.isRemote) {
            return;
        }
        if (equippedSet != null) {
            equippedSet.applySetBonus(player);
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
        if (data.getInteger(NBT_ACTIVE) > 0 && getAbilitySet(data) == HexxitGearSet.SCALE) {
            event.setCanceled(true);
        }
    }

    public static void activateAbility(EntityPlayer player) {
        if (!HexxitGearContent.isEnabled() || player == null || player.worldObj.isRemote) {
            return;
        }
        NBTTagCompound data = player.getEntityData();
        if (data.getInteger(NBT_ACTIVE) > 0 || data.getInteger(NBT_COOLDOWN) > 0) {
            return;
        }

        HexxitGearSet set = HexxitGearSet.find(player);
        if (set == null) {
            return;
        }
        data.setByte(NBT_ABILITY_SET, (byte) (set.ordinal() + 1));
        data.setInteger(NBT_ACTIVE, set.getActiveTicks());
        data.setInteger(NBT_COOLDOWN, set.getCooldownTicks());
        player.addChatMessage(new ChatComponentTranslation(
                "ability.hexxitgear.activated",
                new ChatComponentTranslation(set.getAbilityKey())
        ));

        if (set == HexxitGearSet.TRIBAL) {
            knockBackNearbyMobs(player);
        } else {
            applyActiveAbility(player, set);
        }
    }

    private static void tickAbility(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        int active = data.getInteger(NBT_ACTIVE);
        if (active > 0) {
            HexxitGearSet set = getAbilitySet(data);
            if (set != null) {
                applyActiveAbility(player, set);
            }
            data.setInteger(NBT_ACTIVE, active - 1);
            return;
        }

        int cooldown = data.getInteger(NBT_COOLDOWN);
        if (cooldown <= 0) {
            return;
        }
        cooldown--;
        data.setInteger(NBT_COOLDOWN, cooldown);
        if (cooldown == 0) {
            data.removeTag(NBT_ABILITY_SET);
            player.addChatMessage(new ChatComponentTranslation("ability.hexxitgear.refreshed"));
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

    private static HexxitGearSet getAbilitySet(NBTTagCompound data) {
        int id = data.getByte(NBT_ABILITY_SET) - 1;
        HexxitGearSet[] values = HexxitGearSet.values();
        return id >= 0 && id < values.length ? values[id] : null;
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
