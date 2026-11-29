package com.voidsrift.riftflux.amethyst;

import com.voidsrift.riftflux.util.ModPresence;
import net.minecraft.block.Block;

/**
 * Amethyst block sounds. The sound files ship with Et Futurum Requiem ("minecraft_1.21" domain), so without it the
 * blocks use glass sounds instead of naming sounds that do not exist.
 */
public final class AmethystSounds {
    public static final boolean AVAILABLE = ModPresence.isLoaded("etfuturum");

    public static final Block.SoundType BLOCK = sound("amethyst_block", null);
    public static final Block.SoundType CLUSTER = sound("amethyst_cluster", null);
    /** Buds step like clusters, as in Et Futurum. */
    public static final Block.SoundType BUD = sound("medium_amethyst_bud", "amethyst_cluster");

    private AmethystSounds() {
    }

    private static Block.SoundType sound(String name, String stepName) {
        return AVAILABLE ? new Sound(name, stepName == null ? name : stepName) : Block.soundTypeGlass;
    }

    private static final class Sound extends Block.SoundType {
        private final String step;

        Sound(String name, String stepName) {
            super(name, 1.0F, 1.0F);
            this.step = "minecraft_1.21:block." + stepName + ".step";
        }

        @Override
        public String getBreakSound() {
            return "minecraft_1.21:block." + soundName + ".break";
        }

        @Override
        public String getStepResourcePath() {
            return step;
        }

        @Override
        public String func_150496_b() {
            return "minecraft_1.21:block." + soundName + ".place";
        }
    }
}
