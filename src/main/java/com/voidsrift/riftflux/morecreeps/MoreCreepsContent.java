package com.voidsrift.riftflux.morecreeps;

import com.voidsrift.riftflux.morecreeps.util.CreepsLootList;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.morecreeps.entity.*;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.world.WorldGenStructures;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Native RiftFlux port of More Creeps and Weirdos Revival 1.0.28 (Minecraft 1.12.2). */
public final class MoreCreepsContent {
    private static final Map<Class<?>, EnumCreatureType> CREATURE_TYPES = new it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap<Class<?>, EnumCreatureType>();
    private static final List<CreepEntry> EGG_ENTRIES = new ArrayList<CreepEntry>();
    private static final Map<Class<?>, CreepsLootList> DROP_LISTS = new it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap<Class<?>, CreepsLootList>();
    private static final Set<Class<?>> DISABLED_ENTITIES = new it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet<Class<?>>();

    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInited;

    private MoreCreepsContent() {
    }

    public static boolean isEnabled() {
        return MoreCreepsConfig.enableModule;
    }

    /** Creatures that have a More Creeps spawn egg, in egg metadata order. */
    public static List<CreepEntry> getEggEntries() {
        return Collections.unmodifiableList(EGG_ENTRIES);
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (preInited) {
            return;
        }
        preInited = true;

        if (!isEnabled()) {
            return;
        }

        CreepsItems.init();
        registerEntities();
        // Every option class is read now so all options and their descriptions are in the saved file, not only
        // the ones the start-up code happened to touch.
        NewMobsConfig.load();
        NewMobsBConfig.load();
        PonyConfig.load();
        PetsConfig.load();
        HostilesConfig.load();
        Hostiles2Config.load();
        ItemsConfig.load();
        com.voidsrift.riftflux.morecreeps.world.LootConfig.load();
        MoreCreepsConfig.saveIfChanged();
    }

    public static void init(FMLInitializationEvent event) {
        if (initialized) {
            return;
        }
        initialized = true;

        if (!isEnabled()) {
            return;
        }

        CreepsNetwork.init();
        MoreCreepsRecipes.register();
        MoreCreepsAchievements.register();
        GameRegistry.registerWorldGenerator(new WorldGenStructures(), 0);

        MoreCreepsEvents events = new MoreCreepsEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
    }

    public static void initClient() {
        if (clientInited) {
            return;
        }
        clientInited = true;

        if (!isEnabled()) {
            return;
        }

        com.voidsrift.riftflux.morecreeps.client.MoreCreepsClient.init();
    }

    // ------------------------------------------------------------------------------------------------
    // Entity table (1.12.2 CreepsEntityHandler)
    // ------------------------------------------------------------------------------------------------

    private static void registerEntities() {
        creature(EntityGuineaPig.class, "guineapig", "Guinea Pig", EnumCreatureType.creature, 0xA38447, 0xF7F0E1);
        creature(EntityTombstone.class, "tombstone", "Tombstone", EnumCreatureType.ambient, 0x7F7F7F, 0x3F3F3F);
        creature(EntityTrophy.class, "trophy", "Trophy", EnumCreatureType.ambient, 0xF6C126, 0xFBD25B);
        creature(EntityBabyMummy.class, "babymummy", "Baby Mummy", EnumCreatureType.monster, 0xDCDEA8, 0xB1F080);
        creature(EntityBlackSoul.class, "blacksoul", "Black Soul", EnumCreatureType.monster, 0x335D29, 0x000000);
        creature(EntityMummy.class, "mummy", "Mummy", EnumCreatureType.monster, 0xD5C76E, 0x756918);
        creature(EntityGooGoat.class, "googoat", "Goo Goat", EnumCreatureType.creature, 0x24F50F, 0xC5FFDE);
        creature(EntityKid.class, "kid", "Kid", EnumCreatureType.creature, 0xFF5B4D, 0x9E9E9E);
        creature(EntityLolliman.class, "lolliman", "Lolliman", EnumCreatureType.creature, 0xFF0000, 0x00FFEC);
        creature(EntityPyramidGuardian.class, "pyramid_guardian", "Pyramid Guardian", EnumCreatureType.creature, 0xC9B26B, 0x5A3C12);
        creature(EntityEvilCreature.class, "evilcreature", "Evil Creature", EnumCreatureType.monster, 0x3BBD62, 0x90702D);
        creature(EntityCastleGuard.class, "castleguard", "Castle Guard", EnumCreatureType.monster, 0xFB91F2, 0xF691FB);
        creature(EntityCastleCritter.class, "castlecritter", "Castle Critter", EnumCreatureType.monster, 0xE32C2C, 0x000000);
        creature(EntityCastleKing.class, "castleking", "Castle King", EnumCreatureType.monster, 0xFFD700, 0x8B0000);
        creature(EntityG.class, "g", "G", EnumCreatureType.monster, 0xFF9700, 0x00FF08);
        creature(EntityRobotTed.class, "robot_ted", "Robot Ted", EnumCreatureType.monster, 0x0068FF, 0xA4A4A4);
        creature(EntityRobotTodd.class, "robot_todd", "Robot Todd", EnumCreatureType.monster, 0xA4A4A4, 0xFFC500);
        creature(EntityLawyerFromHell.class, "lawyer_from_hell", "Lawyer From Hell", EnumCreatureType.monster, 0x7A7D7B, 0x000000);
        projectile(EntityMoney.class, "money", 64, 10);
        creature(EntityBigBaby.class, "bigbaby", "Big Baby", EnumCreatureType.monster, 0xC2B76E, 0xF8A9FF);
        projectile(EntityShrink.class, "shrink", 64, 1);
        creature(EntitySchlump.class, "schlump", "Schlump", EnumCreatureType.creature, 0x69572A, 0x000000);
        creature(EntityThief.class, "thief", "Thief", EnumCreatureType.monster, 0xDC9E22, 0x000000);
        creature(EntityFloob.class, "floob", "Floob", EnumCreatureType.monster, 0x29FF17, 0xE5E7E4);
        projectile(EntityRay.class, "ray", 64, 1);
        creature(EntityFloobShip.class, "floobship", "Floob Ship", EnumCreatureType.monster, 0xF9C41C, 0xEAF72A);
        creature(EntityHorseHead.class, "horsehead", "Horse Head", EnumCreatureType.creature, 0xFF07F3, 0x84653A);
        creature(EntityHotdog.class, "hotdog", "Hotdog", EnumCreatureType.creature, 0x7C5C32, 0x000000);
        creature(EntityDigBug.class, "digbug", "Dig Bug", EnumCreatureType.creature, 0x58BA4C, 0xE6DD58);
        creature(EntityBubbleScum.class, "bubblescum", "Bubble Scum", EnumCreatureType.creature, 0xCE51BE, 0x67E6ED);
        creature(EntitySneakySal.class, "sneakysal", "Sneaky Sal", EnumCreatureType.monster, 0x0E1317, 0x959595);
        creature(EntityRatMan.class, "ratman", "Rat Man", EnumCreatureType.monster, 0x565656, 0xF0A7F1);
        creature(EntityPrisoner.class, "prisoner", "Prisoner", EnumCreatureType.creature, 0xFBFBFB, 0xAAAAAA);
        projectile(EntityBullet.class, "bullet", 64, 1);
        creature(EntitySnowDevil.class, "snowdevil", "Snow Devil", EnumCreatureType.monster, 0xFFFFFF, 0x000000);
        creature(EntityEvilChicken.class, "evilchicken", "Evil Chicken", EnumCreatureType.monster, 0xC9EBAA, 0xE1E8DB);
        creature(EntityEvilPig.class, "evilpig", "Evil Pig", EnumCreatureType.monster, 0x5FDD5F, 0xF4AFFF);
        creature(EntityDogHouse.class, "doghouse", "Dog House", EnumCreatureType.ambient, 0x5EDAEB, 0xDBA0E9);
        creature(EntityBlorp.class, "blorp", "Blorp", EnumCreatureType.monster, 0xCE00FF, 0xFFB200);
        creature(EntityCamel.class, "camel", "Camel", EnumCreatureType.creature, 0xD6BF8C, 0xFFFFFF);
        creature(EntityZebra.class, "zebra", "Zebra", EnumCreatureType.creature, 0xFFFFFF, 0x000000);
        creature(EntityRocketGiraffe.class, "rocketgiraffe", "Rocket Giraffe", EnumCreatureType.creature, 0xFF8E00, 0xFFEF00);
        creature(EntityEvilScientist.class, "evilscientist", "Evil Scientist", EnumCreatureType.monster, 0xD7D7D7, 0x464347);
        // The client flies the frisbee itself (EntityFrisbee spawn data); updates every 10 ticks like vanilla throwables.
        projectile(EntityFrisbee.class, "frisbee", 64, 10);
        creature(EntityManDog.class, "mandog", "Mandog", EnumCreatureType.creature, 0xB36209, 0x0D1D8A);
        creature(EntityCaveman.class, "caveman", "Caveman", EnumCreatureType.creature, 0xC2880C, 0x33D8F0);
        creature(EntityEvilLight.class, "evil_light", "Evil Light", EnumCreatureType.ambient, 0xFFFF55, 0xFF5500);
        projectile(EntityRocket.class, "rocket", 64, 1);
        projectile(EntityEvilEgg.class, "evilegg", 64, 1);
        projectile(EntityGooDonut.class, "goodonut", 64, 1);
        creature(EntityHunchback.class, "hunchback", "Hunchback", EnumCreatureType.creature, 0x00FF1C, 0xFEFFE9);
        creature(EntityHunchbackSkeleton.class, "hunchbackskeleton", "Hunchback Skeleton", EnumCreatureType.monster, 0x00FF1C, 0xFF0000);
        creature(EntityBum.class, "bum", "Bum", EnumCreatureType.monster, 0x2B723D, 0xFFEC15);
        creature(EntityEvilSnowman.class, "evilsnowman", "Evil Snowman", EnumCreatureType.monster, 0xFFFFFF, 0x000000);
        creature(EntityPreacher.class, "preacher", "Preacher", EnumCreatureType.monster, 0x433F3F, 0xFFFFFF);
        creature(EntityGrowbotGregg.class, "growbot_gregg", "Growbot Gregg", EnumCreatureType.creature, 0xFC61FF, 0xFF0000);
        projectile(EntityGrow.class, "grow", 64, 1);
        creature(EntityCamelJockey.class, "cameljockey", "Camel Jockey", EnumCreatureType.monster, 0xD6BF8C, 0x8B4513);
        creature(EntityInvisibleMan.class, "invisible_man", "Invisible Man", EnumCreatureType.monster, 0xFFFFFF, 0xFF0000);
        creature(EntityPonyGirl.class, "ponygirl", "Pony Girl", EnumCreatureType.creature, 0x74706A, 0x373532);
        creature(EntityPony.class, "pony", "Pony", EnumCreatureType.creature, 0xB5651D, 0xFFE4B5);
        // No egg: a Pony Cloud only exists to deliver a bought pony and vanishes on its own without one.
        creature(EntityPonyCloud.class, "ponycloud", "Pony Cloud", EnumCreatureType.ambient, -1, -1);
        creature(EntityRockMonster.class, "rock_monster", "Rock Monster", EnumCreatureType.monster, 0x74706A, 0x373532);
        creature(EntityDesertLizard.class, "desert_lizard", "Desert Lizard", EnumCreatureType.monster, 0x1C5300, 0x609445);
        creature(EntityHippo.class, "hippo", "Hippo", EnumCreatureType.creature, 0x858585, 0x4D4D4D);

        // 1.2.5 creatures the 1.12.2 revival never ported.
        creature(EntityArmyGuy.class, "army_guy", "Army Guy", EnumCreatureType.creature, 0x4B5320, 0x2F3517);
        projectile(EntityArmyGuyArm.class, "army_guy_arm", 64, 3);
        projectile(EntityAtom.class, "atom", 64, 3);
        projectile(EntityBomb.class, "bomb", 64, 1);
        creature(EntityDiscoMole.class, "disco_mole", "Disco Mole", EnumCreatureType.monster, 0x3F2A1D, 0xFF00FF);
        creature(EntityNonSwimmer.class, "non_swimmer", "Non-Swimmer", EnumCreatureType.creature, 0xF1C27D, 0x1E90FF);
        creature(EntityTowel.class, "towel", "Towel", EnumCreatureType.ambient, 0xFF69B4, 0xFFFFFF);
        creature(EntityOldLady.class, "old_lady", "Old Lady", EnumCreatureType.creature, 0xB0A0C8, 0xE8E0D0);
        creature(EntitySlotMachine.class, "slot_machine", "Slot Machine", EnumCreatureType.ambient, 0xC0C0C0, 0xFFD700);
        creature(EntityRagingBull.class, "raging_bull", "Raging Bull", EnumCreatureType.creature, 0x5C3317, 0xCC0000);

        // Spawned in 1.12.2 but never registered there, so clients never saw them.
        projectile(EntityDesertLizardFireball.class, "desert_lizard_fireball", 64, 10);
        projectile(EntityExtinguisherSmoke.class, "extinguisher_smoke", 64, 1);
    }

    /**
     * Registers a creature and its spawn egg. Disabled creatures stay registered, so saved worlds and entity ids keep
     * working, but their egg is hidden and they are refused by {@link MoreCreepsEvents#onEntityJoinWorld}.
     */
    private static void creature(Class<? extends Entity> entityClass, String name, String displayName, EnumCreatureType type,
                                 int primaryColor, int secondaryColor) {
        CreepEntry entry = new CreepEntry(entityClass, name, type, primaryColor, secondaryColor);
        RiftFluxEntityRegistry.registerModEntity(entityClass, MoreCreeps.MODID + "." + name, riftflux.instance, 64, 3, true);
        CREATURE_TYPES.put(entityClass, type);
        // Every creature keeps its egg metadata slot so toggling mobs never changes which egg is which.
        EGG_ENTRIES.add(entry);
        if (!MoreCreepsConfig.isMobEnabled(name, displayName)) {
            DISABLED_ENTITIES.add(entityClass);
        }
        CreepsLootList drops = MoreCreepsConfig.lootList(MoreCreepsConfig.DROPS_CATEGORY, name, new String[0],
                "Replaces the " + displayName + "'s drops. Format: modid:item[@meta]|chance|min-max, one roll per entry "
                        + "(chance 0-1, e.g. 0.5 = half the time). Empty: its normal drops.");
        DROP_LISTS.put(entityClass, drops);
    }

    private static void projectile(Class<? extends Entity> entityClass, String name, int trackingRange, int updateFrequency) {
        RiftFluxEntityRegistry.registerModEntity(entityClass, MoreCreeps.MODID + "." + name, riftflux.instance, trackingRange, updateFrequency, true);
    }

    /**
     * The configured drop list of a creature class (option category mocreeps.drops), or null when it keeps its own
     * drops. Death only; not a hot path.
     */
    public static CreepsLootList getConfiguredDrops(Class<?> entityClass) {
        CreepsLootList drops = DROP_LISTS.get(entityClass);
        return drops == null || drops.isEmpty() ? null : drops;
    }

    /** False for More Creeps creatures switched off in the "mocreeps.mobs" config; true for every other class. */
    public static boolean isEntityEnabled(Class<?> entityClass) {
        return DISABLED_ENTITIES.isEmpty() || !DISABLED_ENTITIES.contains(entityClass);
    }

    /**
     * Natural-spawn creature type of a More Creeps creature (1.12.2 spawn table), or null for other classes.
     * Needed by the mob spawn whitelist because hostile creeps extend EntityCreature without implementing IMob.
     */
    public static EnumCreatureType getCreatureType(Class<?> entityClass) {
        return CREATURE_TYPES.get(entityClass);
    }

    /** One registered creature plus its spawn-egg data. */
    public static final class CreepEntry {
        public final Class<? extends Entity> entityClass;
        public final String name;
        public final EnumCreatureType type;
        public final int primaryColor;
        public final int secondaryColor;

        CreepEntry(Class<? extends Entity> entityClass, String name, EnumCreatureType type, int primaryColor, int secondaryColor) {
            this.entityClass = entityClass;
            this.name = name;
            this.type = type;
            this.primaryColor = primaryColor;
            this.secondaryColor = secondaryColor;
        }

        public boolean hasEgg() {
            return primaryColor > -1 && secondaryColor > -1;
        }

        public String getEntityListName() {
            return "riftflux." + MoreCreeps.MODID + "." + name;
        }
    }
}
