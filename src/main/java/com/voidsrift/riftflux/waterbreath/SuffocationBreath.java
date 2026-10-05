package com.voidsrift.riftflux.waterbreath;

import com.voidsrift.riftflux.pets.PetRosterService;
import com.voidsrift.riftflux.util.ConfigResolver;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

/** Suffocation breath per mob, from {@link SuffocationConfig}. Only queried while a mob is inside a block. */
public final class SuffocationBreath {
    private static ConfigResolver.CompiledEntityFilter whitelist;
    private static ConfigResolver.CompiledEntityFilter blacklist;

    private SuffocationBreath() {
    }

    /** Ticks {@code entity} may stay inside blocks before suffocation damage applies; 0 = vanilla. */
    public static int getBreathTicks(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            return 0;
        }
        if (PetRosterService.isOwnedPet(entity)) {
            return SuffocationConfig.petSeconds * 20;
        }
        if (SuffocationConfig.globalSeconds <= 0) {
            return 0;
        }
        if (whitelist == null) {
            whitelist = ConfigResolver.compileEntityFilter(SuffocationConfig.whitelist);
            blacklist = ConfigResolver.compileEntityFilter(SuffocationConfig.blacklist);
        }
        if (blacklist.matches(entity)
                || SuffocationConfig.whitelist.length > 0 && !whitelist.matches(entity)) {
            return 0;
        }
        return SuffocationConfig.globalSeconds * 20;
    }
}
