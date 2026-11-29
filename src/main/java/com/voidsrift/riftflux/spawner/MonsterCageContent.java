package com.voidsrift.riftflux.spawner;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;

/** Mob spawners broken by a player drop a decorative {@link BlockMonsterCage}. Registered only when enabled. */
public final class MonsterCageContent {
    public static BlockMonsterCage monsterCage;

    private MonsterCageContent() {
    }

    public static void preInit() {
        if (!ModConfig.mobSpawnerDropsCageBlock || monsterCage != null) {
            return;
        }
        monsterCage = new BlockMonsterCage();
        GameRegistry.registerBlock(monsterCage, ItemMonsterCage.class, "monster_cage");
        GameRegistry.registerTileEntity(TileKimchiCage.class, "riftflux.kimchi_cage");
        MinecraftForge.EVENT_BUS.register(new MonsterCageContent.Drops());
    }

    public static final class Drops {
        @SubscribeEvent
        public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
            // Spawner check first: this event fires for every broken block. Explosions have no harvester and drop nothing,
            // matching vanilla spawners.
            if (event.block != Blocks.mob_spawner || event.harvester == null) {
                return;
            }
            event.drops.add(new ItemStack(monsterCage));
        }
    }
}
