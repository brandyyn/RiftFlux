package com.voidsrift.riftflux.combat;

import com.voidsrift.riftflux.util.CaseInsensitiveString;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Arrays;
import net.minecraft.entity.EntityList;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

/** Applies configurable DamageSource filters to configured living entity types. */
public final class ProtectedEntityDamageEvents {
    private final String[] protectedEntityIds;
    private final String[] damageSourceBlacklist;
    private final String[] damageSourceWhitelist;

    public ProtectedEntityDamageEvents(
            String[] protectedEntityIds,
            String[] damageSourceBlacklist,
            String[] damageSourceWhitelist
    ) {
        this.protectedEntityIds = compact(protectedEntityIds);
        this.damageSourceBlacklist = compact(damageSourceBlacklist);
        this.damageSourceWhitelist = compact(damageSourceWhitelist);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingAttack(LivingAttackEvent event) {
        String entityId = EntityList.getEntityString(event.entityLiving);
        if (!matches(entityId, protectedEntityIds)) {
            return;
        }

        String damageType = event.source.getDamageType();
        if (matches(damageType, damageSourceBlacklist)
                || damageSourceWhitelist.length > 0 && !matches(damageType, damageSourceWhitelist)) {
            event.setCanceled(true);
        }
    }

    private static boolean matches(String value, String[] configuredValues) {
        for (String configuredValue : configuredValues) {
            if (CaseInsensitiveString.equals(value, configuredValue)) {
                return true;
            }
        }
        return false;
    }

    private static String[] compact(String[] values) {
        if (values == null || values.length == 0) {
            return new String[0];
        }
        String[] compacted = new String[values.length];
        int size = 0;
        for (String value : values) {
            if (value != null) {
                String trimmed = value.trim();
                if (!trimmed.isEmpty() && !matches(trimmed, compacted, size)) {
                    compacted[size++] = trimmed;
                }
            }
        }
        return size == compacted.length ? compacted : Arrays.copyOf(compacted, size);
    }

    private static boolean matches(String value, String[] configuredValues, int length) {
        for (int i = 0; i < length; i++) {
            if (CaseInsensitiveString.equals(value, configuredValues[i])) {
                return true;
            }
        }
        return false;
    }
}
