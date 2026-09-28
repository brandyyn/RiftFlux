package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.CreepsSide;
import com.voidsrift.riftflux.morecreeps.entity.EntityExtinguisherSmoke;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class ItemExtinguisher extends CreepsItem {
    /**
     * Players that fired while airborne and keep fall protection until they land. 1.12.2 stored this in one
     * field on the shared item instance, so any player's airborne shot protected every player. One set per
     * logical side because the integrated server and the client tick on different threads.
     */
    private static final Set<EntityPlayer> CLIENT_USED_IN_AIR =
            Collections.newSetFromMap(new WeakHashMap<EntityPlayer, Boolean>());
    private static final Set<EntityPlayer> SERVER_USED_IN_AIR =
            Collections.newSetFromMap(new WeakHashMap<EntityPlayer, Boolean>());

    public ItemExtinguisher() {
        super("extinguisher", "extinguisher");
        setMaxStackSize(1);
        setMaxDamage(ItemsConfig.EXTINGUISHER_DURABILITY);
    }

    private static Set<EntityPlayer> usedInAir(World world) {
        return world.isRemote ? CLIENT_USED_IN_AIR : SERVER_USED_IN_AIR;
    }

    public void generateLift(EntityPlayer player, float gravity, float lift) {
        float armorFactor = player.getTotalArmorValue();
        if (armorFactor == 0.0F) {
            armorFactor = 1.0F;
        }
        lift = lift - (lift * (armorFactor / 100));
        float magY = (((player.rotationPitch * 0.5F) / 90.0F) * lift) / gravity;
        float magX = -Math.abs(((lift * lift) / (0.05F + MathHelper.abs(magY)))
                * (MathHelper.sin(((player.cameraPitch) * 3.1415927F) / 180.0F)) / (gravity));
        moveRelative(player, 0.0F, magY * 2.0F, magX, 1.0F);
    }

    /** 1.12.2 {@code Entity.moveRelative(strafe, up, forward, friction)}; 1.7.10 {@code moveFlying} has no vertical input. */
    private static void moveRelative(Entity entity, float strafe, float up, float forward, float friction) {
        float f = strafe * strafe + up * up + forward * forward;
        if (f >= 1.0E-4F) {
            f = MathHelper.sqrt_float(f);
            if (f < 1.0F) {
                f = 1.0F;
            }
            f = friction / f;
            strafe *= f;
            up *= f;
            forward *= f;
            float sin = MathHelper.sin(entity.rotationYaw * 0.017453292F);
            float cos = MathHelper.cos(entity.rotationYaw * 0.017453292F);
            entity.motionX += strafe * cos - forward * sin;
            entity.motionY += up;
            entity.motionZ += forward * cos + strafe * sin;
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        stack.damageItem(1, player);
        player.playSound(CreepsSounds.extinguisherSound, getSoundVolume(), getSoundPitch());
        CreepsSide.foam(player);

        // 1.12.2 also spawned the smoke on the client, leaving an untracked client-only duplicate; the server
        // entity is tracked to clients.
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityExtinguisherSmoke(world, player));
        } else if (ItemsConfig.EXTINGUISHER_EXTRAS) {
            // 1.12.2 jetpack lift; 1.2.5 had none.
            generateLift(player, 10.0F, 3.0F);
        }

        if (ItemsConfig.EXTINGUISHER_EXTRAS && player.isAirBorne) {
            usedInAir(world).add(player);
        }
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isSelected) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        Set<EntityPlayer> usedInAir = usedInAir(world);
        if (usedInAir.contains(player)) {
            player.fallDistance = -15.0F;
            if (player.onGround) {
                usedInAir.remove(player);
            }
        }
    }

    @Override
    public boolean isFull3D() {
        return true;
    }
}
