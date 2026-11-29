package com.voidsrift.riftflux.cardinal;

import com.voidsrift.riftflux.util.ConfigResolver;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.BiomeDictionary.Type;

/**
 * Immutable per-world sector assignment. Every biome the generator can place on land joins every configured group it
 * matches; every group with enough biomes owns one sector, and random lanes keep the generator's own mix. The layout
 * only answers "which sector is this position in" and "may this biome be chosen in that sector's group"; the
 * world generator still makes every choice itself, so sub-biomes, hills, edges, shores, rivers and mod-specific
 * placement run unchanged on whatever biome it picked.
 */
public final class CardinalBiomeLayout {
    /** Distance in blocks between boundary-warp noise lattice points. */
    private static final double WARP_SCALE = 512.0D;
    private static final double TWO_PI = Math.PI * 2.0D;
    private static final int NO_GROUP = -1;
    /** Sector count must fit the compass packet (64) alongside up to 16 random lanes. */
    private static final int MAX_GROUPS = 48;
    private static final String[] LOCK_DIRECTIONS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static final int UNLOCKED = -2;

    private final long seed;
    private final int sectorCount;
    private final double sectorsPerRadian;
    private final double centerRadiusSq;
    private final double warp;
    /** Width in blocks over which neighbouring lanes mix at each border. */
    private final double blend;
    /** Names of groups that own a sector, indexed by group. */
    private final String[] groupNames;
    /** Owning group per sector, NO_GROUP for random lanes. */
    private final int[] sectorGroups;
    /** Membership per group, indexed by biome id; a biome may belong to several groups. */
    private final boolean[][] members;
    /** Sorted biome names per group, for the compass. */
    private final String[][] groupBiomes;
    /** Sorted names of land biomes that join no sector (random lanes and the centre only). */
    private final String[] laneOnlyBiomes;
    /** Sorted names of ocean biomes, never restricted by sectors. */
    private final String[] seaBiomes;

    private CardinalBiomeLayout(long seed, String[] groupNames, int[] sectorGroups, boolean[][] members,
            String[][] groupBiomes, String[] laneOnlyBiomes, String[] seaBiomes) {
        this.groupBiomes = groupBiomes;
        this.laneOnlyBiomes = laneOnlyBiomes;
        this.seaBiomes = seaBiomes;
        this.seed = seed;
        this.sectorCount = sectorGroups.length;
        this.sectorsPerRadian = sectorCount / TWO_PI;
        double radius = CardinalBiomesConfig.centerRadius;
        this.centerRadiusSq = radius * radius;
        this.warp = CardinalBiomesConfig.boundaryWarp;
        this.blend = CardinalBiomesConfig.blendWidth;
        this.groupNames = groupNames;
        this.sectorGroups = sectorGroups;
        this.members = members;
    }

    /**
     * Builds the layout for a world from the biomes its generator actually places, or returns null when no group has
     * enough of them to own a sector.
     *
     * @param generated biome ids the world's generator can choose, indexed by id
     */
    public static CardinalBiomeLayout build(long seed, boolean[] generated) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        Type[] types = Type.values();
        boolean[] excludedTypes = resolveTypes(CardinalBiomesConfig.excludedTypes, types);
        List<Group> groups = parseGroups(CardinalBiomesConfig.groups, types);
        if (groups.size() > MAX_GROUPS) {
            CardinalBiomes.LOG.warn("Cardinal: only the first {} of {} groups are used", MAX_GROUPS, groups.size());
            groups = groups.subList(0, MAX_GROUPS);
        }

        int idLimit = Math.min(generated.length, biomes.length);
        // A biome joins every group it matches, so a direction always holds all biomes of its theme.
        boolean[][] configuredMembers = new boolean[groups.size()][idLimit];
        int[] counts = new int[groups.size()];
        boolean[] land = new boolean[idLimit];
        List<String> unmatched = new ArrayList<String>();
        // Biomes the compass lists outside the groups: lane-only biomes appear only in random lanes and the centre;
        // ocean biomes are never restricted (Climate Control's ocean lists are not filtered).
        List<String> laneOnly = new ArrayList<String>();
        List<String> seas = new ArrayList<String>();
        boolean[] biomeTypes = new boolean[types.length];
        for (int id = 0; id < idLimit; id++) {
            BiomeGenBase biome = biomes[id];
            if (!generated[id] || biome == null) {
                continue;
            }
            Arrays.fill(biomeTypes, false);
            boolean excluded = false;
            for (Type type : BiomeDictionary.getTypesForBiome(biome)) {
                biomeTypes[type.ordinal()] = true;
                excluded |= excludedTypes[type.ordinal()];
            }
            if (biomeTypes[Type.OCEAN.ordinal()]) {
                seas.add(biome.biomeName);
                continue;
            }
            if (excluded || isExcludedBiome(biome)) {
                laneOnly.add(biome.biomeName);
                continue;
            }
            land[id] = true;
            boolean matched = false;
            for (int group = 0; group < groups.size(); group++) {
                if (groups.get(group).matches(biomeTypes)) {
                    configuredMembers[group][id] = true;
                    counts[group]++;
                    matched = true;
                }
            }
            if (!matched) {
                unmatched.add(biome.biomeName);
            }
        }

        // Keep only groups with enough biomes.
        List<String> names = new ArrayList<String>();
        List<boolean[]> kept = new ArrayList<boolean[]>();
        for (int group = 0; group < groups.size(); group++) {
            Group configured = groups.get(group);
            if (counts[group] >= CardinalBiomesConfig.minBiomesPerGroup) {
                names.add(configured.name);
                kept.add(configuredMembers[group]);
                CardinalBiomes.LOG.info("Cardinal group {}: {} biomes", configured.name, counts[group]);
            } else {
                CardinalBiomes.LOG.warn("Cardinal group {} has {} biomes (MinBiomesPerGroup {}); it gets no sector",
                        configured.name, counts[group], CardinalBiomesConfig.minBiomesPerGroup);
            }
        }
        if (!unmatched.isEmpty()) {
            CardinalBiomes.LOG.info("Cardinal: {} land biomes match no group and only appear in random lanes and the "
                    + "centre: {}", unmatched.size(), unmatched);
        }
        logForgeBiomesNotGenerated(generated);
        if (names.isEmpty()) {
            return null;
        }
        boolean[][] members = kept.toArray(new boolean[kept.size()][]);
        String[][] groupBiomes = new String[members.length][];
        List<String> groupList = new ArrayList<String>();
        for (int group = 0; group < members.length; group++) {
            groupList.clear();
            for (int id = 0; id < idLimit; id++) {
                if (members[group][id]) {
                    groupList.add(biomes[id].biomeName);
                }
            }
            groupBiomes[group] = sorted(groupList);
        }
        for (int id = 0; id < idLimit; id++) {
            if (!land[id]) {
                continue;
            }
            boolean inSector = false;
            for (boolean[] group : members) {
                inSector |= group[id];
            }
            if (!inSector) {
                // Matches no group, or only groups too small for a sector.
                laneOnly.add(biomes[id].biomeName);
            }
        }

        int sectorCount = names.size() + CardinalBiomesConfig.randomStrips;
        Random random = new Random(seed ^ 0x43A7D1B5E2F09C61L);
        int[] sectorGroups = new int[sectorCount];
        for (int sector = 0; sector < sectorCount; sector++) {
            sectorGroups[sector] = sector < names.size() ? sector : NO_GROUP;
        }
        // One sector per group plus the random lanes, in a random compass order per seed.
        for (int i = sectorCount - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int value = sectorGroups[i];
            sectorGroups[i] = sectorGroups[j];
            sectorGroups[j] = value;
        }
        applyLaneLocks(names, sectorGroups);
        return new CardinalBiomeLayout(seed, names.toArray(new String[names.size()]), sectorGroups, members, groupBiomes,
                sorted(laneOnly), sorted(seas));
    }

    /**
     * Logs biomes that mods put in Forge's Overworld biome lists but that this world's generator never chooses.
     * Climate Control ignores Forge's lists, so such biomes only generate once a Climate Control biome package or its
     * externalBiomeNames setting declares them. Runs once per world.
     */
    private static void logForgeBiomesNotGenerated(boolean[] generated) {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        boolean[] reported = new boolean[biomes.length];
        List<String> missing = new ArrayList<String>();
        for (BiomeManager.BiomeType type : BiomeManager.BiomeType.values()) {
            for (BiomeManager.BiomeEntry entry : BiomeManager.getBiomes(type)) {
                BiomeGenBase biome = entry.biome;
                if (biome == null || entry.itemWeight <= 0) {
                    continue;
                }
                int id = biome.biomeID;
                if (id < 0 || id >= reported.length || reported[id] || (id < generated.length && generated[id])) {
                    continue;
                }
                reported[id] = true;
                missing.add(biome.biomeName + " (id " + id + ", " + type.name() + ")");
            }
        }
        if (missing.isEmpty()) {
            CardinalBiomes.LOG.info("Cardinal: every biome in Forge's Overworld biome lists is generated");
        } else {
            CardinalBiomes.LOG.warn("Cardinal: {} biomes in Forge's Overworld biome lists are not generated by this "
                    + "world's generator: {}",
                    missing.size(), missing);
        }
    }

    private static void applyLaneLocks(List<String> names, int[] shuffled) {
        String[] entries = CardinalBiomesConfig.laneLocks;
        if (entries.length == 0) {
            return;
        }

        int[] locked = new int[shuffled.length];
        Arrays.fill(locked, UNLOCKED);
        boolean[] lockedGroups = new boolean[names.size()];
        int randomLanes = shuffled.length - names.size();
        for (String entry : entries) {
            int separator = entry == null ? -1 : entry.indexOf('=');
            int sector = separator < 0 ? -1 : lockSector(entry.substring(0, separator).trim(), locked.length);
            if (sector < 0) {
                CardinalBiomes.LOG.warn("Cardinal lane lock '{}' ignored: expected a compass direction or lane number", entry);
                continue;
            }
            if (locked[sector] != UNLOCKED) {
                CardinalBiomes.LOG.warn("Cardinal lane lock '{}' ignored: lane {} is already locked", entry, sector + 1);
                continue;
            }

            String name = entry.substring(separator + 1).trim();
            int group = lockGroup(names, name);
            if (group == UNLOCKED || (group == NO_GROUP ? randomLanes == 0 : lockedGroups[group])) {
                CardinalBiomes.LOG.warn("Cardinal lane lock '{}' ignored: no unused lane for '{}'", entry, name);
                continue;
            }
            locked[sector] = group;
            if (group == NO_GROUP) {
                randomLanes--;
            } else {
                lockedGroups[group] = true;
            }
        }

        int randomLocks = shuffled.length - names.size() - randomLanes;
        int next = 0;
        for (int group : shuffled) {
            if (group == NO_GROUP) {
                if (randomLocks > 0) {
                    randomLocks--;
                    continue;
                }
            } else if (lockedGroups[group]) {
                continue;
            }
            while (locked[next] != UNLOCKED) {
                next++;
            }
            locked[next++] = group;
        }
        System.arraycopy(locked, 0, shuffled, 0, shuffled.length);
    }

    private static int lockGroup(List<String> names, String name) {
        for (int group = 0; group < names.size(); group++) {
            if (names.get(group).equalsIgnoreCase(name)) {
                return group;
            }
        }
        return "Random".equalsIgnoreCase(name) ? NO_GROUP : UNLOCKED;
    }

    private static int lockSector(String direction, int count) {
        for (int i = 0; i < LOCK_DIRECTIONS.length; i++) {
            if (LOCK_DIRECTIONS[i].equalsIgnoreCase(direction)) {
                return (int) Math.round((double) i * count / LOCK_DIRECTIONS.length) % count;
            }
        }
        try {
            int lane = Integer.parseInt(direction);
            return lane >= 1 && lane <= count ? lane - 1 : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String[] sorted(List<String> values) {
        String[] array = values.toArray(new String[values.size()]);
        Arrays.sort(array, String.CASE_INSENSITIVE_ORDER);
        return array;
    }

    private static List<Group> parseGroups(String[] entries, Type[] types) {
        List<Group> groups = new ArrayList<Group>();
        for (String entry : entries) {
            int separator = entry == null ? -1 : entry.indexOf('=');
            String name = separator < 0 ? "" : entry.substring(0, separator).trim();
            if (name.isEmpty()) {
                CardinalBiomes.LOG.warn("Cardinal group entry '{}' ignored: expected Name=TAG,TAG", entry);
                continue;
            }
            List<int[]> patterns = new ArrayList<int[]>();
            for (String pattern : entry.substring(separator + 1).split(",")) {
                String[] parts = pattern.split("\\+");
                int[] required = new int[parts.length];
                boolean resolved = true;
                for (int i = 0; i < parts.length && resolved; i++) {
                    String part = parts[i].trim();
                    boolean negated = part.startsWith("!");
                    int ordinal = typeOrdinal(negated ? part.substring(1).trim() : part, types);
                    resolved = ordinal >= 0;
                    // Negated tags are stored as ~ordinal (always negative), so one int[] carries both kinds.
                    required[i] = negated ? ~ordinal : ordinal;
                }
                if (resolved) {
                    patterns.add(required);
                } else if (!pattern.trim().isEmpty()) {
                    CardinalBiomes.LOG.warn("Cardinal group {}: '{}' has an unknown tag and matches nothing", name,
                            pattern.trim());
                }
            }
            groups.add(new Group(name, patterns.toArray(new int[patterns.size()][])));
        }
        return groups;
    }

    private static int typeOrdinal(String name, Type[] types) {
        for (Type type : types) {
            if (type.name().equalsIgnoreCase(name)) {
                return type.ordinal();
            }
        }
        return -1;
    }

    private static boolean isExcludedBiome(BiomeGenBase biome) {
        for (String entry : CardinalBiomesConfig.excludedBiomes) {
            if (ConfigResolver.matchesBiomeEntry(biome, entry)) {
                return true;
            }
        }
        return false;
    }

    private static boolean[] resolveTypes(String[] names, Type[] types) {
        boolean[] resolved = new boolean[types.length];
        for (String name : names) {
            int ordinal = typeOrdinal(name == null ? "" : name.trim(), types);
            if (ordinal >= 0) {
                resolved[ordinal] = true;
            }
        }
        return resolved;
    }

    /** Whether the generator may choose this biome inside a sector owned by {@code group}. */
    public boolean admits(BiomeGenBase biome, int groupIndex) {
        return admits(biome.biomeID, groupIndex);
    }

    boolean admits(int id, int groupIndex) {
        boolean[] group = members[groupIndex];
        return id >= 0 && id < group.length && group[id];
    }

    /** Sector index at a block position, or -1 inside the unrestricted centre. */
    public int sectorAt(int blockX, int blockZ) {
        double x = blockX;
        double z = blockZ;
        if (warp > 0.0D) {
            x += warp * valueNoise(blockX, blockZ, 0L);
            z += warp * valueNoise(blockX, blockZ, 1L);
        }
        if (x * x + z * z < centerRadiusSq) {
            return -1;
        }
        // Compass angle: 0 at north (-Z), increasing clockwise through east (+X).
        double angle = Math.atan2(x, -z);
        int sector = (int) Math.floor(angle * sectorsPerRadian + 0.5D) % sectorCount;
        return sector < 0 ? sector + sectorCount : sector;
    }

    /**
     * Sector whose biome list a generator cell uses. Within {@code BlendWidth} blocks of a lane border (or of the
     * centre's edge) a cell may take its neighbour's list instead, with a chance rising from 0 at the blend edge to 50%
     * on the border itself, so biomes from both sides interlock instead of meeting on a line. Deterministic per cell.
     *
     * @return sector index, or -1 for an unrestricted cell
     */
    public int blendedSectorAt(int blockX, int blockZ) {
        double x = blockX;
        double z = blockZ;
        if (warp > 0.0D) {
            x += warp * valueNoise(blockX, blockZ, 0L);
            z += warp * valueNoise(blockX, blockZ, 1L);
        }
        double distanceSq = x * x + z * z;
        if (distanceSq < centerRadiusSq) {
            return -1;
        }
        double distance = Math.sqrt(distanceSq);
        double position = Math.atan2(x, -z) * sectorsPerRadian + 0.5D;
        double floor = Math.floor(position);
        int sector = (int) floor % sectorCount;
        if (sector < 0) {
            sector += sectorCount;
        }
        if (blend <= 0.0D) {
            return sector;
        }
        double roll = cellRoll(blockX, blockZ);
        double toCentre = distance - Math.sqrt(centerRadiusSq);
        if (toCentre < blend && roll < 0.5D * (1.0D - toCentre / blend)) {
            return -1;
        }
        // Fraction across the sector: 0 at its anticlockwise border, 1 at its clockwise border.
        double across = position - floor;
        double sectorWidth = distance / sectorsPerRadian;
        boolean clockwise = across > 0.5D;
        double toBorder = (clockwise ? 1.0D - across : across) * sectorWidth;
        // Capped at a quarter of the lane's width at this distance, so the middle half of every lane is always pure.
        // Without the cap, lanes within a few thousand blocks of the centre would be mostly blend zone.
        double borderBlend = Math.min(blend, sectorWidth * 0.25D);
        if (toBorder < borderBlend && roll < 0.5D * (1.0D - toBorder / borderBlend)) {
            int neighbour = sector + (clockwise ? 1 : -1);
            return neighbour < 0 ? neighbour + sectorCount : neighbour % sectorCount;
        }
        return sector;
    }

    /** Uniform value in [0, 1) fixed per block position and seed. */
    private double cellRoll(int blockX, int blockZ) {
        long hash = mix(seed ^ (blockX * 0x632BE59BD9B4E019L) ^ (blockZ * 0x85157AF5L) ^ 0x2545F4914F6CDD1DL);
        return (hash >>> 11) * 0x1.0p-53;
    }

    public long seed() {
        return seed;
    }

    public int sectorCount() {
        return sectorCount;
    }

    public int groupCount() {
        return groupNames.length;
    }

    /** Owning group of a sector, or -1 for a random lane. */
    public int sectorGroup(int sector) {
        return sectorGroups[sector];
    }

    public String groupName(int group) {
        return groupNames[group];
    }

    /** Sorted biome names in a group; callers must not modify the array. */
    public String[] groupBiomes(int group) {
        return groupBiomes[group];
    }

    /** Sorted names of land biomes outside every sector; callers must not modify the array. */
    public String[] laneOnlyBiomes() {
        return laneOnlyBiomes;
    }

    /** Sorted names of ocean biomes; callers must not modify the array. */
    public String[] seaBiomes() {
        return seaBiomes;
    }

    private double valueNoise(int blockX, int blockZ, long channel) {
        double fx = blockX / WARP_SCALE;
        double fz = blockZ / WARP_SCALE;
        int ix = (int) Math.floor(fx);
        int iz = (int) Math.floor(fz);
        double tx = smooth(fx - ix);
        double tz = smooth(fz - iz);
        double a = lattice(ix, iz, channel);
        double b = lattice(ix + 1, iz, channel);
        double c = lattice(ix, iz + 1, channel);
        double d = lattice(ix + 1, iz + 1, channel);
        double top = a + (b - a) * tx;
        double bottom = c + (d - c) * tx;
        return top + (bottom - top) * tz;
    }

    private static double smooth(double t) {
        return t * t * (3.0D - 2.0D * t);
    }

    private double lattice(int x, int z, long channel) {
        long hash = mix(seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL) ^ (channel * 0x165667B19E3779F9L));
        return (hash >>> 11) * 0x1.0p-52 - 1.0D;
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    /** One configured group: a biome matches when it carries every tag of any one pattern. */
    private static final class Group {
        final String name;
        /** Each pattern lists required type ordinals; ~ordinal (negative) means the tag must be absent. */
        final int[][] patterns;

        Group(String name, int[][] patterns) {
            this.name = name;
            this.patterns = patterns;
        }

        boolean matches(boolean[] biomeTypes) {
            for (int[] pattern : patterns) {
                boolean all = true;
                for (int ordinal : pattern) {
                    if (ordinal >= 0 ? !biomeTypes[ordinal] : biomeTypes[~ordinal]) {
                        all = false;
                        break;
                    }
                }
                if (all) {
                    return true;
                }
            }
            return false;
        }
    }
}
