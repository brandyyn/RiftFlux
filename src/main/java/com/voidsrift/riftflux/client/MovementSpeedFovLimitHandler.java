package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import java.util.UUID;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.FOVUpdateEvent;

@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class MovementSpeedFovLimitHandler {
    private static final UUID SPRINTING_SPEED_BOOST_UUID =
            UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");

    private MovementSpeedFovLimitHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFovUpdate(FOVUpdateEvent event) {
        if (event == null || event.entity == null) {
            return;
        }

        float speedFov = getMovementSpeedFov(event.entity);
        if (speedFov <= 0.0F) {
            return;
        }

        // Forge calculates this event from EntityPlayerSP.getFOVMultiplier(),
        // before the recovery lock can always clear a stale sprint attribute.
        // Remove only vanilla's sprint modifier here, preserving flying and
        // other movement/FOV modifiers instead of masking the stale attribute.
        if (isDssRecovery(event.entity)) {
            float recoverySpeedFov = getMovementSpeedFov(event.entity, true);
            if (recoverySpeedFov != speedFov) {
                event.newfov = replaceSpeedMultiplier(event.newfov, speedFov, recoverySpeedFov);
                speedFov = recoverySpeedFov;
            }
        }

        if (ModConfig.movementSpeedFovFactorMax <= 0.0F) {
            return;
        }

        float clampedSpeedFov = MathHelper.clamp_float(speedFov, 0.0F, ModConfig.movementSpeedFovFactorMax);
        if (clampedSpeedFov == speedFov) {
            return;
        }

        float nonSpeedMultiplier = event.newfov / speedFov;
        if (Float.isNaN(nonSpeedMultiplier) || Float.isInfinite(nonSpeedMultiplier) || nonSpeedMultiplier <= 0.0F) {
            nonSpeedMultiplier = 1.0F;
        }

        event.newfov = clampedSpeedFov * nonSpeedMultiplier;
    }

    private static float getMovementSpeedFov(EntityPlayerSP player) {
        return getMovementSpeedFov(player, false);
    }

    private static float getMovementSpeedFov(EntityPlayerSP player, boolean removeSprintingBoost) {
        float fov = 1.0F;
        if (player.capabilities.isFlying) {
            fov *= 1.1F;
        }

        IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        float walkSpeed = player.capabilities.getWalkSpeed();
        if (attribute == null || walkSpeed == 0.0F) {
            return 1.0F;
        }

        double attributeValue = attribute.getAttributeValue();
        if (removeSprintingBoost) {
            AttributeModifier sprintingBoost = attribute.getModifier(SPRINTING_SPEED_BOOST_UUID);
            if (sprintingBoost != null && sprintingBoost.getOperation() == 2) {
                double sprintFactor = 1.0D + sprintingBoost.getAmount();
                if (Math.abs(sprintFactor) > 1.0E-8D) {
                    attributeValue /= sprintFactor;
                }
            }
        }
        fov = (float) ((double) fov * ((attributeValue / (double) walkSpeed + 1.0D) / 2.0D));
        if (Float.isNaN(fov) || Float.isInfinite(fov)) {
            return 1.0F;
        }

        return fov;
    }

    private static float replaceSpeedMultiplier(float fov, float currentSpeedFov,
            float replacementSpeedFov) {
        float nonSpeedMultiplier = fov / currentSpeedFov;
        if (Float.isNaN(nonSpeedMultiplier) || Float.isInfinite(nonSpeedMultiplier)
                || nonSpeedMultiplier <= 0.0F) {
            nonSpeedMultiplier = 1.0F;
        }
        return replacementSpeedFov * nonSpeedMultiplier;
    }

    private static boolean isDssRecovery(EntityPlayerSP player) {
        if (player.capabilities.isCreativeMode || !ModConfig.dssEnabled) {
            return false;
        }
        RINPlayer2 props = RINPlayer2.get(player);
        return props != null && (props.isOvercharged() || props.getRetime() > 0.0D);
    }
}
