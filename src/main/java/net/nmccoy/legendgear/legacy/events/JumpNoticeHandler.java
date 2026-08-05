package net.nmccoy.legendgear.legacy.events;

import com.voidsrift.riftflux.mixinhooks.EntityLivingBaseJumpAccessor;
import com.voidsrift.riftflux.net.MsgStarbeamRailJump;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.ObfuscationReflectionHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.entities.EntityGrindStar;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;

public class JumpNoticeHandler {
    private static final int STARBEAM_LAUNCH_PARTICLE_MAX_TICKS = 120;
    private static final int STARBEAM_JUMP_DISMOUNT_GRACE_TICKS = 5;
    private static final String CLIENT_JUST_JUMPED = "clientJustJumped";
    private static final String JUST_JUMPED = "justJumped";
    private static final String LAST_JUMP_TICK = "legendgearJumpTick";
    private static final String WAS_JUMPING = "wasJumping";
    private static final String[] PLAYER_JUMPING_FIELDS = new String[]{"isJumping", "field_70703_bu"};
    private static boolean jumpReflectionFailed;

    @SubscribeEvent
    public void handleJump(LivingJumpEvent event) {
        if (event.entityLiving instanceof EntityPlayer) {
            markJustJumped((EntityPlayer) event.entityLiving);
        }
    }

    @SubscribeEvent
    public void HandleJumpEdge(LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        boolean jumping = isPlayerJumping(player);
        boolean justJumped = consumeClientJump(player);

        if (!player.getEntityData().getBoolean(WAS_JUMPING) && jumping) {
            justJumped = true;
            if (player.worldObj.isRemote && player.ridingEntity instanceof EntityGrindStar) {
                this.startStarbeamLaunchParticles(player);
                if (RFNetwork.CH != null) {
                    RFNetwork.CH.sendToServer(new MsgStarbeamRailJump(player.ridingEntity.getEntityId()));
                }
            }
        }

        if (justJumped) {
            markJustJumped(player);
        } else if (player.getEntityData().getBoolean(JUST_JUMPED)
                && player.ticksExisted > player.getEntityData().getInteger(LAST_JUMP_TICK)) {
            player.getEntityData().setBoolean(JUST_JUMPED, false);
        }

        if (player.getEntityData().getBoolean(EntityGrindStar.STARBEAM_NO_FALL_DAMAGE)
                && player.ticksExisted > player.getEntityData().getInteger(EntityGrindStar.STARBEAM_NO_FALL_DAMAGE_START_TICK)
                && (player.onGround || player.isInWater())) {
            clearStarbeamNoFallDamage(player);
        }

        this.updateStarbeamLaunchParticles(player);
        player.getEntityData().setBoolean(WAS_JUMPING, jumping);
    }

    @SubscribeEvent
    public void onStarbeamRailFall(LivingFallEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer) || !LegendGear.starbeamRailNoFallDamage) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (!player.getEntityData().getBoolean(EntityGrindStar.STARBEAM_NO_FALL_DAMAGE)) {
            return;
        }

        player.fallDistance = 0.0F;
        clearStarbeamNoFallDamage(player);
        event.distance = 0.0F;
        event.setCanceled(true);
    }

    private void updateStarbeamLaunchParticles(EntityPlayer player) {
        if (!player.getEntityData().getBoolean(EntityGrindStar.STARBEAM_LAUNCH_PARTICLES)) {
            return;
        }

        int startTick = player.getEntityData().getInteger(EntityGrindStar.STARBEAM_LAUNCH_PARTICLE_START);
        int age = player.ticksExisted - startTick;
        if ((player.onGround && age > 2) || age > STARBEAM_LAUNCH_PARTICLE_MAX_TICKS) {
            player.getEntityData().setBoolean(EntityGrindStar.STARBEAM_LAUNCH_PARTICLES, false);
            return;
        }

        if (player.worldObj.isRemote) {
            for (int i = 0; i < 2; i++) {
                double x = player.posX + (player.getRNG().nextDouble() - 0.5D) * player.width;
                double y = player.boundingBox.minY + 0.05D + player.getRNG().nextDouble() * 0.1D;
                double z = player.posZ + (player.getRNG().nextDouble() - 0.5D) * player.width;
                LegendGear.proxy.addSparkleParticle(player.worldObj, x, y, z, 0.0D, 0.0D, 0.0D, 2.0F);
                LegendGear.proxy.addRuneParticle(player.worldObj, x, y, z, 0.0D, 0.0D, 0.0D, 1.25F);
            }
        }
    }

    private void startStarbeamLaunchParticles(EntityPlayer player) {
        if (player.ridingEntity == null || player.ridingEntity.ticksExisted <= STARBEAM_JUMP_DISMOUNT_GRACE_TICKS) {
            return;
        }

        player.getEntityData().setBoolean(EntityGrindStar.STARBEAM_LAUNCH_PARTICLES, true);
        player.getEntityData().setInteger(EntityGrindStar.STARBEAM_LAUNCH_PARTICLE_START, player.ticksExisted);
    }

    private static boolean consumeClientJump(EntityPlayer player) {
        if (!player.getEntityData().getBoolean(CLIENT_JUST_JUMPED)) {
            return false;
        }

        player.getEntityData().setBoolean(CLIENT_JUST_JUMPED, false);
        return true;
    }

    private static void markJustJumped(EntityPlayer player) {
        player.getEntityData().setBoolean(JUST_JUMPED, true);
        player.getEntityData().setInteger(LAST_JUMP_TICK, player.ticksExisted);
    }

    private static void clearStarbeamNoFallDamage(EntityPlayer player) {
        player.getEntityData().setBoolean(EntityGrindStar.STARBEAM_NO_FALL_DAMAGE, false);
        player.getEntityData().setInteger(EntityGrindStar.STARBEAM_NO_FALL_DAMAGE_START_TICK, -1);
    }

    private static boolean isPlayerJumping(EntityPlayer player) {
        if (player instanceof EntityLivingBaseJumpAccessor) {
            return ((EntityLivingBaseJumpAccessor) player).riftflux$isJumping();
        }
        if (jumpReflectionFailed) {
            return false;
        }

        try {
            Boolean jumping = ObfuscationReflectionHelper.getPrivateValue(
                    EntityLivingBase.class,
                    player,
                    PLAYER_JUMPING_FIELDS
            );
            return jumping != null && jumping.booleanValue();
        } catch (RuntimeException ignored) {
            jumpReflectionFailed = true;
            return false;
        }
    }
}
