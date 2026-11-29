package terraWorld.terraArts.Utils;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import terraWorld.terraArts.API.IArtifact;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;

public final class TAEventHandler {
    /**
     * Fire immunity cancels the attack itself, before vanilla applies the hurt
     * animation, invulnerability frames, and knockback that a later
     * LivingHurtEvent cancellation would still leave behind.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onAttack(LivingAttackEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer) || event.entityLiving.worldObj.isRemote
                || event.source == null || !event.source.isFireDamage()) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        boolean fireBlock = event.source == DamageSource.inFire || event.source == DamageSource.onFire;
        if (fireBlock && TAUtils.hasFireBlockImmunity(player)) {
            if (player.isBurning()) player.extinguish();
            event.setCanceled(true);
            return;
        }
        if (TAUtils.hasInnateFireResistance(player)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onHurt(LivingHurtEvent event) {
        if (event.entityLiving.worldObj.isRemote) return;
        if (event.source.getEntity() instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) event.source.getEntity();
            InventoryArtifacts inventory = TAUtils.getInventory(attacker);
            AccessoryLoadout loadout = inventory.getLoadout();
            for (int i = 0; i < loadout.artifactCount(); i++) {
                ItemStack stack = loadout.artifactAt(i);
                event.ammount = ((IArtifact) stack.getItem()).setDamageOnAttack(
                        stack, attacker, event.entityLiving, event.ammount);
            }
            if (loadout.has(AccessoryLoadout.MAGMA_STONE) && attacker.getRNG().nextFloat() < 0.25F) {
                event.entityLiving.setFire(4);
            }
        }
        if (event.entityLiving instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.entityLiving;
            AccessoryLoadout loadout = TAUtils.getInventory(player).getLoadout();
            for (int i = 0; i < loadout.artifactCount(); i++) {
                ItemStack stack = loadout.artifactAt(i);
                event.ammount = ((IArtifact) stack.getItem()).setDamage(stack, player, event.ammount);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onFall(LivingFallEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer) || event.entityLiving.worldObj.isRemote) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (TAUtils.consumeDoubleJumpFallProtection(player)) {
            event.distance = 0.0F;
            return;
        }
        AccessoryLoadout loadout = TAUtils.getInventory(player).getLoadout();
        for (int i = 0; i < loadout.artifactCount(); i++) {
            ItemStack stack = loadout.artifactAt(i);
            event.distance = ((IArtifact) stack.getItem()).setFallDistance(stack, player, event.distance);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onJump(LivingJumpEvent event) {
        if (event.entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.entity;
            // A normal jump must remain a vanilla jump when no balloon is
            // equipped.  Sending S12 for every jump made an empty loadout
            // depend on a stale server cache and caused client/server motion
            // corrections that looked like random extra jumps.
            if (TAUtils.hasBalloon(player)) {
                TAUtils.applyBalloonJump(player);
                if (!event.entity.worldObj.isRemote) TAUtils.sendVelocity(player);
            }
        }
    }
}
