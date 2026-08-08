package invmod.common.util;

import net.minecraft.util.StatCollector;

public final class InvasionNameFormatter {
    public static final String VARIANT_TAR = "invmod.entity.variant.tar";
    public static final String VARIANT_BRUTE = "invmod.entity.variant.brute";
    public static final String VARIANT_BABY = "invmod.entity.variant.baby";
    public static final String VARIANT_JUMPING = "invmod.entity.variant.jumping";
    public static final String VARIANT_MOTHER = "invmod.entity.variant.mother";
    public static final String VARIANT_PIGMAN = "invmod.entity.variant.pigman";

    private InvasionNameFormatter() {
    }

    public static String formatTier(String baseName, int tier) {
        String key;
        switch (tier) {
            case 1:
                key = "invmod.entity.tier.1";
                break;
            case 2:
                key = "invmod.entity.tier.2";
                break;
            case 3:
                key = "invmod.entity.tier.3";
                break;
            default:
                return baseName;
        }
        return StatCollector.translateToLocalFormatted(key, baseName);
    }

    public static String formatVariant(String baseName, String variantKey) {
        return variantKey == null
                ? baseName
                : StatCollector.translateToLocalFormatted(variantKey, baseName);
    }

    public static String getVariantKey(String internalName) {
        if ("Tar Zombie".equals(internalName)) {
            return VARIANT_TAR;
        }
        if ("Zombie Brute".equals(internalName) || "Zombie Pigman Brute".equals(internalName)) {
            return VARIANT_BRUTE;
        }
        if ("Baby-Spider".equals(internalName)) {
            return VARIANT_BABY;
        }
        if ("Jumping-Spider".equals(internalName)) {
            return VARIANT_JUMPING;
        }
        if ("Mother-Spider".equals(internalName)) {
            return VARIANT_MOTHER;
        }
        return null;
    }

    public static String getSpawnEggVariantKey(String registeredDisplayName) {
        if (registeredDisplayName == null) {
            return null;
        }
        if (registeredDisplayName.startsWith("Tar ")) {
            return VARIANT_TAR;
        }
        if (registeredDisplayName.contains("Brute")) {
            return VARIANT_BRUTE;
        }
        if (registeredDisplayName.contains("Baby")) {
            return VARIANT_BABY;
        }
        if (registeredDisplayName.contains("Jumper") || registeredDisplayName.startsWith("Jumping ")) {
            return VARIANT_JUMPING;
        }
        if (registeredDisplayName.contains("Mother")) {
            return VARIANT_MOTHER;
        }
        return null;
    }

    public static int getSpawnEggTier(String registeredDisplayName) {
        if (registeredDisplayName == null) {
            return 0;
        }
        if (registeredDisplayName.contains(" T1")) {
            return 1;
        }
        if (registeredDisplayName.contains(" T2")) {
            return 2;
        }
        if (registeredDisplayName.contains(" T3")) {
            return 3;
        }
        return 0;
    }
}
