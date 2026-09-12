package com.voidsrift.riftflux.client.hud;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import zelda.Config;
import zelda.ExtendedPlayerProperties;

public final class HudHealthRowHelper {
    private HudHealthRowHelper() {
    }

    public static int getHealthRows(EntityPlayer player) {
        if (player == null) {
            return 1;
        }

        if (Config.HEARTS_ENABLED && Config.HEART_COLOR_TIERS_ENABLED) {
            int configuredRows = Math.max(1, Config.HEART_COLOR_OVERLAY_ROWS);
            int maxHealth = getHudMaxHealth(player);
            int absorption = MathHelper.ceiling_float_int(player.getAbsorptionAmount());
            int baseHearts = MathHelper.ceiling_float_int((float)maxHealth / 4.0F);
            int absorptionHearts = MathHelper.ceiling_float_int((float)absorption / 4.0F);
            int normalRows = Math.max(1, Math.min(configuredRows,
                    MathHelper.ceiling_float_int((float)baseHearts / 10.0F)));
            int absorptionStartSlot = Math.min(baseHearts, normalRows * 10);
            int totalRows = MathHelper.ceiling_float_int(
                    (float)(absorptionStartSlot + absorptionHearts) / 10.0F
            );
            return Math.max(normalRows, totalRows);
        }

        int maxHealth = getHudMaxHealth(player);
        int absorption = MathHelper.ceiling_float_int(player.getAbsorptionAmount());
        float healthPerRow = Config.HEARTS_ENABLED ? 40.0F : 20.0F;
        int healthRows = MathHelper.ceiling_float_int((maxHealth + absorption) / healthPerRow);
        return Math.max(1, healthRows);
    }

    public static int getHudMaxHealth(EntityPlayer player) {
        if (player == null) {
            return 20;
        }

        double maxHealth = 20.0D;
        IAttributeInstance maxHealthAttribute = player.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (maxHealthAttribute != null) {
            maxHealth = maxHealthAttribute.getAttributeValue();

            if (Config.HEARTS_ENABLED) {
                ExtendedPlayerProperties properties = ExtendedPlayerProperties.get(player);
                if (properties != null) {
                    double currentBase = maxHealthAttribute.getBaseValue();
                    boolean clientHeartStateReady = properties.hasReceivedClientHeartSync();
                    boolean attributeStillVanilla = Math.abs(currentBase - 20.0D) < 0.01D;
                    if (!properties.hasManagedHealthModifier()
                            && (clientHeartStateReady || attributeStillVanilla)) {
                        double configuredBase = properties.getMaxHearts() * 4.0D;
                        maxHealth = configuredBase + (maxHealth - currentBase);
                    }
                }
            }
        }
        return Math.max(1, MathHelper.ceiling_float_int((float) maxHealth));
    }
}
