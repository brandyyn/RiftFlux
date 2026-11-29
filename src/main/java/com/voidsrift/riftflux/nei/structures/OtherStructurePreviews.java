package com.voidsrift.riftflux.nei.structures;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.blessings.BlessingContent;
import com.voidsrift.riftflux.nei.structures.StructurePreviews.Layout;
import com.voidsrift.riftflux.pistonpress.SmallPlatePresserLogic;
import net.mcft.copy.betterstorage.content.BetterStorageTiles;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.ChunkPosition;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.ritual.RitualGrid;

final class OtherStructurePreviews {
    private OtherStructurePreviews() {}

    static void register(StructurePreviews catalogue) {
        if (ModConfig.enableLegendGearModule && LegendGear2.ritualBlock != null) {
            ItemStack ritual = new ItemStack(LegendGear2.ritualBlock);
            catalogue.add("legendgear_ritual", ritual, ritualGrid(),
                    new ItemStack(LegendGear2.tuningFork));
            catalogue.add("legendgear_phoenix_altar", new ItemStack(LegendGear2.starAltarBlock),
                    ritualGrid().block(0, 1, 0, LegendGear2.starAltarBlock), ritual);
            ItemStack core = new ItemStack(LegendGear2.starwellBlock);
            ItemStack frame = new ItemStack(LegendGear2.starwellFrameBlock);
            catalogue.add("legendgear_starwell", core, starwell(), frame);
            catalogue.add("legendgear_skylens", new ItemStack(LegendGear2.skylensBlock),
                    starwell().block(0, 1, 0, LegendGear2.skylensBlock), core);
        }
        if (ModConfig.enableBetterStorageModule) {
            Block crate = BetterStorageTiles.crate;
            if (crate != null) catalogue.add("storage_crates", new ItemStack(crate),
                    new Layout().floor(0, 1, 0, 0, 1, crate).floor(0, 1, 1, 0, 1, crate));
            stacked(catalogue, "storage_locker", BetterStorageTiles.locker);
            stacked(catalogue, "storage_reinforced_locker", BetterStorageTiles.reinforcedLocker);
            Block chest = BetterStorageTiles.reinforcedChest;
            if (chest != null) catalogue.add("storage_reinforced_chest", new ItemStack(chest),
                    new Layout().block(0, 0, 0, chest, 2).block(1, 0, 0, chest, 2));
        }
        if (ModConfig.enableSmallPlatePresser && SmallPlatePresserLogic.hasRecipes()) {
            SmallPlatePresserLogic.PressRecipe example = SmallPlatePresserLogic.getRecipes().get(0);
            ItemStack input = example.getInputStacks().get(0);
            ItemStack backing = example.getPressingBlock().getDisplayStack();
            catalogue.add("small_plate_presser", new ItemStack(Blocks.piston), new Layout()
                    .block(0, 0, 0, Blocks.piston)
                    .block(0, -1, 0, Block.getBlockFromItem(input.getItem()), input.getItemDamage())
                    .block(0, -2, 0, Block.getBlockFromItem(backing.getItem()), backing.getItemDamage()), backing);
        }
        Block pillar = BlessingContent.blessingPillar;
        if (pillar != null) catalogue.add("blessing_pillar", new ItemStack(pillar),
                new Layout().block(0, -1, 0, Blocks.stone).block(0, 0, 0, pillar).block(0, 1, 0, pillar, 1));
    }

    private static Layout ritualGrid() {
        Layout layout = new Layout().block(0, 0, 0, LegendGear2.ritualBlock);
        for (ChunkPosition point : new RitualGrid(0, 1, 0).places) {
            int x = point.chunkPosX, y = point.chunkPosY, z = point.chunkPosZ;
            layout.block(x, y - 1, z, Blocks.stone).block(x, y, z, Blocks.wool);
        }
        return layout;
    }

    private static Layout starwell() {
        Block frame = LegendGear2.starwellFrameBlock;
        Layout layout = new Layout().block(0, 0, 0, LegendGear2.starwellBlock, 1)
                .block(-1, 0, 0, frame).block(1, 0, 0, frame).block(0, 0, -1, frame).block(0, 0, 1, frame);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            if (x != 0 || z != 0) layout.block(x, 1, z, frame);
        }
        return layout;
    }

    private static void stacked(StructurePreviews catalogue, String name, Block locker) {
        if (locker != null) catalogue.add(name, new ItemStack(locker),
                new Layout().block(0, 0, 0, locker, 2).block(0, 1, 0, locker, 2));
    }
}
