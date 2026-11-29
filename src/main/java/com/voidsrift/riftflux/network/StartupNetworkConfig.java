package com.voidsrift.riftflux.network;

import net.minecraftforge.common.config.Configuration;

/** Explicit opt-ins for optional third-party network features. All changes require restart. */
public final class StartupNetworkConfig {
    private StartupNetworkConfig() { }

    public static boolean alfheimNames;
    public static boolean alfheimContributors;
    public static boolean dragonVersions;
    public static boolean dragonDonors;
    public static boolean dragonPatrons;
    public static boolean llibraryLanguages;
    public static boolean llibraryVersions;
    public static boolean llibraryPatreon;
    public static boolean developerCapes;
    public static boolean mekanismVersions;
    public static boolean aaVersions;
    public static boolean aaSpecial;
    public static boolean reauthVersions;
    public static boolean signpicInfo;
    public static boolean recordsVersions;
    public static boolean millenaireBonus;
    public static boolean dpuVersions;
    public static boolean evilVersions;
    public static boolean am2Names;
    public static boolean necroDonors;
    public static boolean aoaVersions;
    public static boolean aoaDonors;
    public static boolean ichunVersions;
    public static boolean ichunPatrons;
    public static boolean xaeroVersions;
    public static boolean xaeroPatrons;

    public static boolean automagyVersions;

    public static boolean biblioVersions;

    public static boolean buildcraftVersions;

    public static boolean chocoVersions;

    public static boolean divineVersions;

    public static boolean doggyVersions;

    public static boolean relicVersions;

    public static boolean nepVersions;

    public static boolean mclibVersions;
    public static boolean uniLibVersions;

    public static void load(Configuration config) {
        uniLibVersions = option(config, "unilib", "EnableVersionChecks",
                "Allow UniLib updater requests, including CraftPresence and other UniLib consumers. Discord rich presence remains available.");
        mclibVersions = option(config, "updatechecklib", "EnableVersionChecks",
                "Allow bundled MCLib/UpdateCheckLib version checks, including CoreTweaks, DMod, Et Futurum, Expanded Armory, HogUtils, Netherlicious and WeaponMod copies.");
        nepVersions = option(config, "notenoughpets", "EnableVersionChecks",
                "Allow notenoughpets online version checks and update notifications.");
        relicVersions = option(config, "forgottenrelics", "EnableVersionChecks",
                "Allow forgottenrelics online version checks and update notifications.");
        doggyVersions = option(config, "doggystyle", "EnableVersionChecks",
                "Allow doggystyle online version checks and update notifications.");
        divineVersions = option(config, "divinerpg", "EnableVersionChecks",
                "Allow divinerpg online version checks and update notifications.");
        chocoVersions = option(config, "chococraft", "EnableVersionChecks",
                "Allow chococraft online version checks and update notifications.");
        buildcraftVersions = option(config, "buildcraft", "EnableVersionChecks",
                "Allow buildcraft online version checks and update notifications.");
        biblioVersions = option(config, "bibliocraft", "EnableVersionChecks",
                "Allow bibliocraft online version checks and update notifications.");
        automagyVersions = option(config, "automagy", "EnableVersionChecks",
                "Allow automagy online version checks and update notifications.");
        alfheimNames = option(config, "alfheim", "EnableAttributionNameLookups",
                "Resolve current attribution usernames online. When off, uses the original names for attribution skull recipes, head restrictions and bauble rendering, as on an Alfheim lookup failure.");
        alfheimContributors = option(config, "alfheim", "EnableContributorDownloads",
                "Download contributor authentication hashes, auras, patron shields and wings. When off, retains Alfheim's three built-in offline contributor registrations; remote contributors and cosmetics are unavailable.");
        dragonVersions = option(config, "dragonapi", "EnableVersionChecks",
                "Allow DragonAPI online version checks and related notifications.");
        dragonDonors = option(config, "dragonapi", "EnableDonorDownloads",
                "Download DragonAPI donor lists and related donor recognition.");
        dragonPatrons = option(config, "dragonapi", "EnablePatronDownloads",
                "Download DragonAPI patron lists and related patron recognition.");
        llibraryLanguages = option(config, "llibrary", "EnableRemoteTranslations",
                "Refresh remote translations. When off, retains llibrary/lang cached translations and normal bundled resource languages.");
        llibraryVersions = option(config, "llibrary", "EnableVersionChecks",
                "Allow LLibrary update registration/downloads and version notifications; its own versionCheck setting also applies.");
        llibraryPatreon = option(config, "llibrary", "EnablePatreonEffects",
                "Allow LLibrary patron rendering effects; its own patreonEffects setting also applies.");
        developerCapes = option(config, "mekanism", "EnableDeveloperCapes",
                "Allow DeveloperCapes remote cape configuration registration bundled with Mekanism.");
        mekanismVersions = option(config, "mekanism", "EnableVersionNewsDownloads",
                "Allow Mekanism version and news downloads, separately from its notification settings.");
        aaVersions = option(config, "actuallyadditions", "EnableVersionChecks",
                "Allow Actually Additions version-check worker requests.");
        aaSpecial = option(config, "actuallyadditions", "EnableSpecialPeopleDownloads",
                "Allow Actually Additions special-people cosmetic metadata downloads.");
        reauthVersions = option(config, "reauth", "EnableVersionChecks",
                "Allow ReAuth updater requests. Does not disable authentication or session handling.");
        signpicInfo = option(config, "signpicture", "EnableInformationChecks",
                "Allow SignPicture version/information requests, including its remote private-message request. Sign-image downloads remain available.");
        recordsVersions = option(config, "yourrecords", "EnableVersionChecks",
                "Allow Your Records Mod online version checks.");
        millenaireBonus = option(config, "millenaire", "EnableBonusChecks",
                "Allow Millenaire online bonus-eligibility checks. Existing local bonus state is preserved.");
        dpuVersions = option(config, "dpu", "EnableVersionChecks",
                "Allow DPU online version checks; its own Version Check setting also applies.");
        evilVersions = option(config, "evilcraft", "EnableVersionStats",
                "Allow EvilCraft version/statistics workers and update notifications.");
        am2Names = option(config, "arsmagica2", "EnableSpellNameSuggestions",
                "Allow AM2 online spell-name suggestions; its own SuggestSpellNames setting also applies.");
        necroDonors = option(config, "necromancy", "EnableSpecialFolkDownloads",
                "Download Necromancy special-scythe eligibility names. When off, keeps its built-in names.");
        aoaVersions = option(config, "adventofascension", "EnableVersionChecks",
                "Allow Advent of Ascension online version checks.");
        aoaDonors = option(config, "adventofascension", "EnableDonorSplashDownloads",
                "Allow Advent of Ascension online donor splash selection.");
        ichunVersions = option(config, "ichunutil", "EnableVersionChecks",
                "Allow iChunUtil online mod version checking.");
        ichunPatrons = option(config, "ichunutil", "EnablePatronDownloads",
                "Allow iChunUtil patron-list downloads.");
        xaeroVersions = option(config, "xaero", "EnableVersionChecks",
                "Allow Xaero Minimap and World Map online version checks.");
        xaeroPatrons = option(config, "xaero", "EnablePatronDownloads",
                "Allow Xaero patron-list downloads.");
    }

    private static boolean option(Configuration config, String category, String key, String comment) {
        return config.get(category, key, false, comment + " Default false for offline startup. Requires restart.")
                .setRequiresMcRestart(true).getBoolean(false);
    }
}
