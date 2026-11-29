/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 */
package goki.stats.stats;

import goki.stats.lib.Helper;
import goki.stats.lib.Reference;
import goki.stats.stats.Stat;
import net.minecraft.entity.player.EntityPlayer;

public class StatClimbing
extends Stat {
    public StatClimbing(int id, String key, String name, int limit) {
        super(id, key, name, limit);
    }

    @Override
    public float getBonus(int level) {
        return StatClimbing.getFinalBonus((float)Math.pow(level, 1.1) * 0.029f);
    }

    @Override
    public String getAppliedDescriptionString(EntityPlayer player) {
        if (Reference.isPlayerAPILoaded) {
            return net.minecraft.util.StatCollector.translateToLocal("stat.gokistats.playerapi_disabled");
        }
        return net.minecraft.util.StatCollector.translateToLocalFormatted("stat.gokistats.climbing.description", Helper.trimDecimals(this.getBonus(this.getPlayerStatLevel(player)) * 100.0f, 1));
    }
}

