package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.nei.structures.StructurePreviews;
import com.voidsrift.riftflux.nei.structures.StructurePreviews.Layout;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** The preview layouts use the same circle positions as the rites. */
public final class OccultStructurePreviews {
    private static final int[] CROSS = HadesRites.CROSS;
    private static final int[] SMALL = BaphometStatue.RING_OFFSETS;
    private static final int[] TINY = BaphometStatue.BLOOD_RING_OFFSETS;
    private static final int[] MEDIUM = BaphometStatue.MEDIUM_RING_OFFSETS;
    private static final int[] LARGE = BaphometStatue.LARGE_RING_OFFSETS;

    private OccultStructurePreviews() {}

    public static void register(StructurePreviews catalogue) {
        Block chalk = block("chalk_mark");
        Block baphomet = block("baphomet_statue");
        Block altar = block("ritual_altar");
        Block white = block("white_candle");
        Block black = OccultSatanism.blackCandle();
        Block red = OccultMunich.redCandle;
        Block cernunnos = block("cernunnos_statue");
        Block boreas = block("boreas_statue");
        Block hades = block("hades_statue");
        Block abrahamic = block("abrahamic_altar");
        Block ra = block("amun_ra_statue");
        ItemStack knife = item("chthonic_knife");
        ItemStack crook = item("hades_crook");
        ItemStack catalyst = item("ice_catalyst");
        ItemStack rod = item("ice_rod");
        ItemStack ankh = item("solar_ankh");

        add(catalogue, "mystic_knife", baphomet, ring(new Layout().block(0, 0, 0, baphomet).block(1, -1, 0, altar),
                1, -1, 0, chalk, SMALL), knife, new ItemStack(altar));
        add(catalogue, "hell_broth", baphomet, ring(new Layout().block(0, 0, 0, baphomet)
                .block(0, -1, 0, Blocks.stone), 0, -1, 0, Blocks.redstone_wire, TINY), knife, item("hell_broth"));
        Block zeus = block("zeus_statue");
        add(catalogue, "zeus_cloud", zeus, chalkCircle(zeus, chalk, SMALL), knife);
        Block poseidon = block("poseidon_statue");
        add(catalogue, "poseidon_cloud", poseidon, chalkCircle(poseidon, chalk, SMALL), item("triton_trident"));
        Block gaia = block("gaia_statue");
        add(catalogue, "ore_pull", gaia, chalkCircle(gaia, chalk, MEDIUM));
        add(catalogue, "snow_fortitude", boreas, chalkCircle(boreas, chalk, SMALL), catalyst, rod);
        add(catalogue, "snow_grounds", boreas, ring(chalkCircle(boreas, chalk, TINY), 0, 0, 0, chalk, MEDIUM), catalyst, rod);
        add(catalogue, "snow_wrath", boreas, ring(chalkCircle(boreas, chalk, SMALL), 0, 0, 0, chalk, LARGE), catalyst, rod);
        add(catalogue, "snow_guards", altar, chalkCircle(altar, chalk, TINY).floor(-1, 1, -1, -1, 1, Blocks.stone), catalyst, rod);
        add(catalogue, "samhain", cernunnos, chalkCircle(cernunnos, chalk, SMALL), item("grave_dirt"));
        add(catalogue, "cordyceps", cernunnos, ring(new Layout().block(0, 0, 0, cernunnos), 0, 0, 0, Blocks.brown_mushroom, CROSS),
                item("cernunnos_torc"));
        add(catalogue, "ghost_stag", cernunnos, new Layout().block(0, 0, 0, cernunnos)
                .block(0, -1, 0, Blocks.emerald_ore), knife);

        add(catalogue, "abrahamic_blessing", abrahamic, foundation(new Layout().block(0, 0, 0, abrahamic)), item("bible"));
        add(catalogue, "restore_soul", abrahamic, altarCandles(chalkCircle(abrahamic, chalk, SMALL), white), item("gold_cross"));
        add(catalogue, "altar_cleanse", abrahamic, altarCandles(foundation(new Layout().block(0, 0, 0, abrahamic)), white));
        add(catalogue, "altar_guardian", abrahamic, ring(altarCandles(foundation(new Layout().block(0, 0, 0, abrahamic)), white),
                0, -1, 0, chalk, SMALL));
        add(catalogue, "altar_host", abrahamic, ring(altarCandles(foundation(new Layout().block(0, 0, 0, abrahamic)), white),
                0, -1, 0, chalk, LARGE));

        add(catalogue, "munich_restoration", OccultMunich.manual,
                ring(new Layout().block(0, 0, 0, OccultMunich.manual), 0, 0, 0, white, OccultSatanism.CANDLES), item("grave_dirt"));
        catalogue.add("satan_challenge", item("munich_restored"), ring(new Layout().block(0, 0, 0, OccultMunich.restoredBook),
                0, 0, 0, black, OccultSatanism.CANDLES).block(-1, -1, 0, Blocks.netherrack)
                .block(1, -1, 0, Blocks.netherrack).block(-1, 0, 0, Blocks.fire).block(1, 0, 0, Blocks.fire)
                .block(0, -1, -1, Blocks.stone).block(0, -1, 1, Blocks.stone).block(0, 0, -1, red).block(0, 0, 1, red),
                new ItemStack(OccultWhispersContent.NETHER_STAR_FRAGMENT));

        if (OccultWhispersConfig.underworldEnabled) {
            catalogue.add("hades_portal", crook, ring(new Layout().block(0, 0, 0, Blocks.obsidian),
                    0, 1, 0, chalk, SMALL), new ItemStack(hades), item("homeward_bone"));
        }
        ItemStack charm = item("voodoo_soul_charm");
        catalogue.add("bind_ghost", crook, ring(new Layout().block(0, 0, 0, Blocks.obsidian).block(0, 1, 0, Blocks.skull)
                .ring(0, Blocks.skull, CROSS).floor(-1, 1, -1, -1, 1, Blocks.soul_sand), 0, 0, 0, chalk, TINY), charm);
        catalogue.add("bone_core_creation", crook, ring(new Layout().block(0, 0, 0, Blocks.stone).block(0, 1, 0, Blocks.skull),
                0, 0, 0, black, OccultSatanism.CANDLES));
        catalogue.add("bone_core_defense", crook, new Layout().block(0, 0, 0, block("bone_pile")).block(0, 1, 0, Blocks.stone)
                .block(0, 2, 0, Blocks.skull).ring(0, Blocks.stone, CROSS).ring(1, Blocks.skull, CROSS)
                .ring(0, Blocks.skull, HadesRites.OUTER_SKULLS));
        add(catalogue, "hades_lich", hades, ring(new Layout().block(0, 0, 0, hades).block(0, -1, 0, Blocks.chest),
                0, 0, 0, black, OccultSatanism.CANDLES), charm, crook);

        add(catalogue, "ra_decoys", ra, ring(new Layout().block(0, 0, 0, ra), 0, 0, 0, black, CROSS), ankh);
        add(catalogue, "ra_remote_decoys", ra, ring(ring(new Layout().block(0, 0, 0, ra), 0, 0, 0, black, CROSS),
                0, 0, 0, chalk, SMALL).block(2, 0, 0, Blocks.chest).block(-2, 0, 0, red)
                .block(-2, -1, 0, Blocks.stone), ankh, item("waystone_parchment"));
        catalogue.add("ra_fear", ankh, new Layout().floor(0, 1, -1, 0, 0, Blocks.stone)
                .block(0, 0, 0, black).block(1, 0, 0, Blocks.skull));
        catalogue.add("zeus_tornado", knife, new Layout().block(0, 0, 0, Blocks.cauldron)
                .block(0, 1, 0, chalk), new ItemStack(zeus));
        catalogue.add("cernunnos_wither", knife, chalkCircle(Blocks.cauldron, chalk, TINY), new ItemStack(cernunnos));
        catalogue.add("wickerman", item("vele_tome"), new Layout().block(0, 0, 0, Blocks.wool).block(0, 1, 0, Blocks.hay_block)
                .block(0, -1, 0, Blocks.fence).block(-1, 0, 0, Blocks.fence).block(1, 0, 0, Blocks.fence));

        Block generator = block("steam_generator"), pipe = block("steam_pipe");
        Block charger = block("steam_charger"), tank = block("steam_tank");
        add(catalogue, "steam", generator, new Layout().block(0, 0, 0, generator)
                .block(1, 0, 0, pipe).block(2, 0, 0, pipe).block(3, 0, 0, charger)
                .block(1, 0, 1, tank), new ItemStack(charger), new ItemStack(pipe), new ItemStack(tank), item("steam_capsule"));
    }

    private static void add(StructurePreviews catalogue, String name, Block focus, Layout layout, ItemStack... linked) {
        catalogue.add(name, new ItemStack(focus), layout, linked);
    }

    private static Layout chalkCircle(Block focus, Block chalk, int[] positions) {
        return ring(new Layout().block(0, -1, 0, Blocks.stone).block(0, 0, 0, focus), 0, 0, 0, chalk, positions);
    }

    private static Layout ring(Layout layout, int x, int y, int z, Block marker, int[] positions) {
        for (int i = 0; i < positions.length; i += 2) {
            int px = x + positions[i], pz = z + positions[i + 1];
            layout.block(px, y - 1, pz, Blocks.stone).block(px, y, pz, marker);
        }
        return layout;
    }

    private static Layout altarCandles(Layout layout, Block candle) {
        return layout.block(-1, -1, 0, Blocks.stone).block(1, -1, 0, Blocks.stone)
                .block(-1, 0, 0, candle).block(1, 0, 0, candle);
    }

    private static Layout foundation(Layout layout) { return layout.floor(-1, 1, -1, -1, 0, Blocks.stone); }

    private static Block block(String name) {
        return GameRegistry.findBlock("riftflux", "occultwhispers_" + name);
    }

    private static ItemStack item(String name) {
        return new ItemStack(GameRegistry.findItem("riftflux", "occultwhispers_" + name));
    }
}
