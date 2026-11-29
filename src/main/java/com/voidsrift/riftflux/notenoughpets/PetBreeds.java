package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.util.CaseInsensitiveString;
import java.util.Random;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Texture variants from NotEnoughPets, applied to the vanilla ocelot and wolf (and RiftFlux parrots and crows) instead
 * of NotEnoughPets' replacement entities. Ids are saved in NBT and synced, so entries are only ever appended.
 */
public final class PetBreeds {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/NotEnoughPets");
    private static final String DIR = "textures/entity/pets/";

    private PetBreeds() {
    }

    /** Cat breeds; the id is the vanilla ocelot tame skin, so 0-3 keep their vanilla meaning. */
    public enum Cat {
        OCELOT("ocelot", "ocelot"),
        TUXEDO("tuxedo", "black"),
        RED_TABBY("red_tabby", "red"),
        SIAMESE("siamese", "siamese"),
        BRITISH_SHORTHAIR("british_shorthair", "british_shorthair"),
        CALICO("calico", "calico"),
        PERSIAN("persian", "persian"),
        RAGDOLL("ragdoll", "ragdoll"),
        WHITE("white", "white"),
        JELLIE("jellie", "jellie"),
        BLACK("black", "all_black"),
        BROWN_TABBY("brown_tabby", "tabby"),
        GRAY_TABBY("gray_tabby", "gray_tabby"),
        JUNO("juno", "juno"),
        WILLIE("willie", "willie"),
        LILY("lily", "lily"),
        BOO("boo", "boo"),
        WINSLOW("winslow", "winslow"),
        BLITZKRIEG("blitzkrieg", "blitzkrieg"),
        PRINCESS("princess", "princess"),
        COCOA("cocoa", "cocoa");

        static final Cat[] VALUES = values();
        public final String configName;
        public final ResourceLocation wild;
        public final ResourceLocation tame;

        Cat(String configName, String texture) {
            this.configName = configName;
            this.wild = new ResourceLocation("riftflux", DIR + "cat/" + texture + ".png");
            this.tame = new ResourceLocation("riftflux", DIR + "cat/" + texture + "_tame.png");
        }

        public static Cat byId(int id) {
            return id >= 0 && id < VALUES.length ? VALUES[id] : null;
        }
    }

    /** Wolf colours and dog breeds; id 0 is the normal pale wolf. Stored in the wolf's flag byte, so at most 32. */
    public enum Dog {
        PALE_WOLF("pale", "wolf/wolf", true, 1.00F),
        BLOCCO("blocco", "dog/blocco", false, 0.90F),
        RUSTY_WOLF("rusty", "wolf/wolf_rusty", true, 1.00F),
        CHESTNUT_WOLF("chestnut", "wolf/wolf_chestnut", true, 1.00F),
        WHITE_TERRIER("white_terrier", "dog/white_terrier", false, 0.80F),
        RED_SHIBA_INU("red_shiba_inu", "dog/red_shiba_inu", false, 0.81F),
        BEAGLE("beagle", "dog/beagle", false, 0.79F),
        PUG("pug", "dog/pug", false, 0.75F),
        BORDER_COLLIE("border_collie", "dog/border_collie", false, 0.88F),
        BOSTON_TERRIER("boston_terrier", "dog/boston_terrier", false, 0.81F),
        ST_BERNARD("st_bernard", "dog/st_bernard", false, 1.08F),
        GOLDEN_RETRIEVER("golden_retriever", "dog/golden_retriever", false, 0.91F),
        SIBERIAN_HUSKY("siberian_husky", "dog/siberian_husky", false, 0.90F),
        BLACK_MOUNTAIN_FEIST("black_mountain_feist", "dog/black_mountain_feist", false, 0.84F),
        ASHEN_WOLF("ashen", "wolf/wolf_ashen", true, 1.00F),
        BLACK_WOLF("black", "wolf/wolf_black", true, 1.00F),
        SNOWY_WOLF("snowy", "wolf/wolf_snowy", true, 1.00F),
        SPOTTED_WOLF("spotted", "wolf/wolf_spotted", true, 1.00F),
        STRIPED_WOLF("striped", "wolf/wolf_striped", true, 1.00F),
        WOODS_WOLF("woods", "wolf/wolf_woods", true, 1.00F);

        static final Dog[] VALUES = values();
        public final String configName;
        public final boolean wolf;
        public final float scale;
        public final ResourceLocation wild;
        public final ResourceLocation angry;
        public final ResourceLocation tame;

        Dog(String configName, String texture, boolean wolf, float scale) {
            this.configName = configName;
            this.wolf = wolf;
            this.scale = scale;
            this.wild = new ResourceLocation("riftflux", DIR + texture + ".png");
            this.angry = new ResourceLocation("riftflux", DIR + texture + "_angry.png");
            this.tame = new ResourceLocation("riftflux", DIR + texture + "_tame.png");
        }

        public static Dog byId(int id) {
            return id >= 0 && id < VALUES.length ? VALUES[id] : null;
        }
    }

    /** Parrot and crow variants share ids; crows only have the first five (the 1.12 parrot slots). */
    public enum Bird {
        RED_BLUE("red_blue"),
        BLUE("blue"),
        GREEN("green"),
        YELLOW_BLUE("yellow_blue"),
        GREY("grey"),
        GOLDEN("golden"),
        WHITE("white"),
        BLACK("black"),
        ROSY_FACED("rosy_faced"),
        DUSKY("dusky"),
        AFRICAN_GREY("african_grey"),
        GALAH("galah"),
        RAINBOW("rainbow");

        static final Bird[] VALUES = values();
        public static final int CROW_VARIANTS = 5;
        public final String configName;
        public final ResourceLocation parrot;
        public final ResourceLocation crow;

        Bird(String configName) {
            this.configName = configName;
            this.parrot = new ResourceLocation("riftflux", DIR + "parrot/parrot_" + configName + ".png");
            this.crow = ordinal() < CROW_VARIANTS
                    ? new ResourceLocation("riftflux", DIR + "crow/crow_" + configName + ".png") : null;
        }

        /** The variant with this id, or the first one for an unknown id. */
        public static Bird byId(int id) {
            return id >= 0 && id < VALUES.length ? VALUES[id] : VALUES[0];
        }
    }

    public static final ResourceLocation BROWN_MOOSHROOM = new ResourceLocation("riftflux", DIR + "cow/brown_mooshroom.png");

    // Enabled id pools, built once from config. Picks read these arrays without allocation.
    private static int[] strayCats = new int[0];
    private static int[] strayDogs = new int[0];
    private static int[] wildWolfColours = new int[0];
    private static int[] parrots = new int[0];
    private static int[] crows = new int[0];

    static void resolve(String[] disabledCats, String[] disabledDogs, String[] disabledWolves,
            String[] disabledParrots, String[] disabledCrows) {
        String[] catNames = new String[Cat.VALUES.length];
        for (Cat cat : Cat.VALUES) catNames[cat.ordinal()] = cat == Cat.OCELOT ? null : cat.configName;
        String[] dogNames = new String[Dog.VALUES.length];
        String[] wolfNames = new String[Dog.VALUES.length];
        for (Dog dog : Dog.VALUES) {
            if (dog.wolf) {
                wolfNames[dog.ordinal()] = dog == Dog.PALE_WOLF ? null : dog.configName;
            } else {
                dogNames[dog.ordinal()] = dog.configName;
            }
        }
        String[] parrotNames = new String[Bird.VALUES.length];
        String[] crowNames = new String[Bird.VALUES.length];
        for (Bird bird : Bird.VALUES) {
            parrotNames[bird.ordinal()] = bird.configName;
            crowNames[bird.ordinal()] = bird.crow == null ? null : bird.configName;
        }
        boolean[] cats = disabled(catNames, disabledCats, "DisabledCatBreeds");
        boolean[] dogs = disabled(dogNames, disabledDogs, "DisabledDogBreeds");
        boolean[] wolves = disabled(wolfNames, disabledWolves, "DisabledWolfColours");
        int[] stray = new int[Cat.VALUES.length];
        int n = 0;
        for (Cat cat : Cat.VALUES) {
            if (cat != Cat.OCELOT && !cats[cat.ordinal()]) stray[n++] = cat.ordinal();
        }
        strayCats = trim(stray, n);
        int[] dogPool = new int[Dog.VALUES.length];
        int[] wolfPool = new int[Dog.VALUES.length];
        int d = 0;
        int w = 0;
        for (Dog dog : Dog.VALUES) {
            if (dog.wolf) {
                if (dog != Dog.PALE_WOLF && !wolves[dog.ordinal()]) wolfPool[w++] = dog.ordinal();
            } else if (!dogs[dog.ordinal()]) {
                dogPool[d++] = dog.ordinal();
            }
        }
        strayDogs = trim(dogPool, d);
        wildWolfColours = trim(wolfPool, w);
        parrots = birdPool(Bird.VALUES.length, disabled(parrotNames, disabledParrots, "DisabledParrotVariants"));
        crows = birdPool(Bird.CROW_VARIANTS, disabled(crowNames, disabledCrows, "DisabledCrowVariants"));
    }

    private static int[] birdPool(int count, boolean[] disabled) {
        int[] pool = new int[count];
        int n = 0;
        for (int i = 0; i < count; i++) {
            if (!disabled[i]) pool[n++] = i;
        }
        return trim(pool, n);
    }

    /**
     * Marks configured names as disabled. Names are matched once here; an unknown name is logged and ignored so it
     * never disables (or enables) anything else.
     */
    private static boolean[] disabled(String[] configNames, String[] names, String key) {
        boolean[] out = new boolean[configNames.length];
        if (names == null) return out;
        for (String raw : names) {
            String name = raw == null ? "" : raw.trim();
            if (name.isEmpty()) continue;
            int id = -1;
            for (int i = 0; i < configNames.length && id < 0; i++) {
                if (configNames[i] != null && CaseInsensitiveString.equals(name, configNames[i])) id = i;
            }
            if (id < 0) {
                LOG.warn("notenoughpets.{}: unknown name '{}' ignored", key, name);
            } else {
                out[id] = true;
            }
        }
        return out;
    }

    private static int[] trim(int[] pool, int n) {
        int[] out = new int[n];
        System.arraycopy(pool, 0, out, 0, n);
        return out;
    }

    private static int pick(int[] pool, Random random, int fallback) {
        return pool.length == 0 ? fallback : pool[random.nextInt(pool.length)];
    }

    static boolean hasCats() {
        return strayCats.length > 0;
    }

    static boolean hasDogs() {
        return strayDogs.length > 0;
    }

    /** A random enabled non-ocelot cat breed, or -1 when every breed is disabled. */
    public static int randomCat(Random random) {
        return pick(strayCats, random, -1);
    }

    /** A random enabled dog breed, or -1 when every breed is disabled. */
    public static int randomDog(Random random) {
        return pick(strayDogs, random, -1);
    }

    /** A wild wolf colour: the normal pale wolf by chance, else a random enabled colour. */
    public static int randomWildWolf(Random random, int normalChancePercent) {
        if (wildWolfColours.length == 0 || random.nextInt(100) < normalChancePercent) return Dog.PALE_WOLF.ordinal();
        return wildWolfColours[random.nextInt(wildWolfColours.length)];
    }

    public static int randomParrot(Random random) {
        return pick(parrots, random, 0);
    }

    public static int randomCrow(Random random) {
        return pick(crows, random, 0);
    }
}
