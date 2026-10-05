package com.voidsrift.riftflux.morecreeps.entity;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Desert Lizard fireball. Vanilla fireballs get their acceleration from the vanilla spawn packet; this mod
 * entity sends it (and the shooter id) as spawn data so the client flies it the same way.
 *
 * <p>1.2.5 impact: 2 damage to the entity hit and a power-1 explosion that starts fires. With
 * {@link HostilesConfig#desertLizardRevivalFireball} it is the 1.12.2 fireball: 6 damage and no blast.</p>
 */
public class EntityDesertLizardFireball extends EntityFireball implements IEntityAdditionalSpawnData {
    public EntityDesertLizardFireball(World worldin) {
        super(worldin);
    }

    @SideOnly(Side.CLIENT)
    public EntityDesertLizardFireball(World worldIn, double x, double y, double z, double accelX, double accelY, double accelZ) {
        super(worldIn, x, y, z, accelX, accelY, accelZ);
    }

    public EntityDesertLizardFireball(World worldIn, EntityLivingBase shooter, double accelX, double accelY, double accelZ) {
        super(worldIn, shooter, accelX, accelY, accelZ);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt(shootingEntity == null ? -1 : shootingEntity.getEntityId());
        buffer.writeDouble(accelerationX);
        buffer.writeDouble(accelerationY);
        buffer.writeDouble(accelerationZ);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        int shooterId = buffer.readInt();
        Entity shooter = shooterId < 0 ? null : worldObj.getEntityByID(shooterId);
        shootingEntity = shooter instanceof EntityLivingBase ? (EntityLivingBase) shooter : null;
        accelerationX = buffer.readDouble();
        accelerationY = buffer.readDouble();
        accelerationZ = buffer.readDouble();
    }

    @Override
    protected void onImpact(MovingObjectPosition result) {
        if (!worldObj.isRemote) {
            boolean revival = HostilesConfig.desertLizardRevivalFireball;

            if (result.entityHit != null) {
                result.entityHit.attackEntityFrom(DamageSource.causeFireballDamage(this, shootingEntity), revival ? 6.0F : 2.0F);
                applyEnchantments(shootingEntity, result.entityHit);
            }

            boolean mobGriefing = worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
            worldObj.newExplosion(null, posX, posY, posZ, revival ? 0.0F : 1.0F,
                    GriefingConfig.desertLizardFireballFire && mobGriefing,
                    GriefingConfig.desertLizardFireballBreaksBlocks && mobGriefing);
            setDead();
        }
    }

    /** 1.12.2 {@code Entity.applyEnchantments}: thorns on the target, arthropod bonuses from the shooter. */
    private static void applyEnchantments(EntityLivingBase shooter, Entity target) {
        if (shooter == null) {
            return;
        }
        if (target instanceof EntityLivingBase) {
            EnchantmentHelper.func_151384_a((EntityLivingBase) target, shooter);
        }
        EnchantmentHelper.func_151385_b(shooter, target);
    }
}
