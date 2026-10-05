package com.voidsrift.riftflux.enemies;

import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import com.voidsrift.riftflux.pets.PetRosterService;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import java.util.UUID;

/** Enemy health and armor (defense) multipliers ({@link EnemyScalingConfig}) for every hostile mob, vanilla or modded. */
public final class EnemyScaling {
    private static final UUID HEALTH_MODIFIER_ID = UUID.fromString("8e3b2c71-4f1d-4a2e-9b6c-3d5f7a1e0c42");

    public static boolean isEnemy(EntityLivingBase entity) {
        // More Creeps hostiles are not IMob; their spawn table lists them as monsters.
        boolean hostile = entity instanceof IMob
                || com.voidsrift.riftflux.morecreeps.MoreCreepsContent.getCreatureType(entity.getClass())
                == net.minecraft.entity.EnumCreatureType.monster;
        return hostile && !(entity instanceof EntityPlayer) && !PetRosterService.isOwnedPet(entity);
    }

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.world.isRemote || EnemyScalingConfig.healthMultiplier == 1.0D
                || !(event.entity instanceof EntityLivingBase) || !isEnemy((EntityLivingBase) event.entity)) {
            return;
        }
        EntityLivingBase enemy = (EntityLivingBase) event.entity;
        // Only newly spawned enemies: mobs read from saved data keep what they were saved with (a boosted mob saves
        // its modifier), so older mobs are never adjusted after the fact.
        if (enemy instanceof ICreepsScalable && ((ICreepsScalable) enemy).riftflux$wasLoadedFromSave()) {
            return;
        }
        IAttributeInstance maxHealth = enemy.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (maxHealth == null || maxHealth.getModifier(HEALTH_MODIFIER_ID) != null) {
            return;
        }
        maxHealth.applyModifier(new AttributeModifier(HEALTH_MODIFIER_ID, "RiftFlux enemy health",
                EnemyScalingConfig.healthMultiplier - 1.0D, 1));
        enemy.setHealth(enemy.getMaxHealth());
    }

    /**
     * The armor value a mob's damage reduction uses ((25 - armor) / 25): its own total, times the defense multiplier
     * for enemies, capped so it never blocks more than MobArmorCap (80% = 20 points).
     */
    public static int getArmorValue(EntityLivingBase entity, int armor) {
        if (armor <= 0) {
            return armor;
        }
        if (EnemyScalingConfig.defenseMultiplier != 1.0D && isEnemy(entity)) {
            armor = (int) Math.round(armor * EnemyScalingConfig.defenseMultiplier);
        }
        return Math.min(armor, (int) (com.voidsrift.riftflux.ModConfig.mobArmorCap * 25.0F));
    }
}
