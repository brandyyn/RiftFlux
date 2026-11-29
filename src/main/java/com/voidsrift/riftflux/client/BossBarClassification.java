package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.invasion.wyrm.EntityWormSegment;
import java.util.Locale;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;

/** One bounded last-name cache; BossStatus's public name may be assigned without a setter event. */
public final class BossBarClassification {
    public static final int EYE = 1, VOID_GOD = 2;
    private static String previousName;
    private static int previousGeneration = -1, kind;
    private static String legacyEye, moddedEye;
    private BossBarClassification() {}
    public static int get(String name) {
        int generation = RenderClassificationResources.generation();
        boolean sameName = name == previousName || name != null && name.equals(previousName);
        if (generation == previousGeneration && sameName) return kind;
        if (generation != previousGeneration) {
            legacyEye = normalize(StatCollector.translateToLocal("entity.EyeOfCthulhu.name"));
            moddedEye = normalize(StatCollector.translateToLocal("entity.riftflux.EyeOfCthulhu.name"));
        }
        String current = normalize(name);
        kind = !current.isEmpty() && (current.contains("eye of cthulhu")
                || !legacyEye.isEmpty() && current.equals(legacyEye)
                || !moddedEye.isEmpty() && current.equals(moddedEye)) ? EYE : 0;
        if (EntityWormSegment.isVoidGodBossBarName(name)) kind |= VOID_GOD;
        previousName = name;
        previousGeneration = generation;
        return kind;
    }
    private static String normalize(String text) {
        return text == null ? "" : StringUtils.stripControlCodes(text).trim().toLowerCase(Locale.ROOT);
    }
}
